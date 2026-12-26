package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.net.URLEncoder
import java.security.SecureRandom
import java.util.Calendar
import java.util.Random

// ---------------------------------------------------------------------------
// Vales de regalo (stores/{storeId}/gift_cards/{CODE} + /redemptions/{id})
// ---------------------------------------------------------------------------

const val GIFT_CARD_CODE_LENGTH = 10
const val GIFT_CARD_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
const val GIFT_CARD_SALE_SOURCE = "GIFT_CARD"
const val DEFAULT_GIFT_CARD_MONTHS = 12

enum class GiftCardStatus(val label: String) {
    ACTIVE("Activo"),
    USED("Usado"),
    EXPIRED("Vencido"),
    VOIDED("Anulado");

    companion object {
        fun fromRaw(raw: String?): GiftCardStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

@Keep
@IgnoreExtraProperties
data class GiftCardRecord(
    @DocumentId val code: String = "",
    val storeId: String = "",
    val amount: Double = 0.0,
    val balance: Double = amount,
    val expiresAtMs: Long = 0L,
    val statusRaw: String = GiftCardStatus.ACTIVE.name,
    val originSaleId: String = "",
    val buyerName: String = "",
    val recipientName: String = "",
    val createdByUid: String = "",
    val createdByEmail: String = "",
    val createdByName: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = createdAtMs,
    val voidedAtMs: Long = 0L,
    val voidedBy: String = "",
    val voidReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val rawStatus: GiftCardStatus get() = GiftCardStatus.fromRaw(statusRaw)
}

@Keep
@IgnoreExtraProperties
data class GiftCardRedemptionRecord(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val code: String = "",
    val saleId: String = "",
    val amount: Double = 0.0,
    val balanceAfter: Double = 0.0,
    val redeemedByUid: String = "",
    val redeemedByEmail: String = "",
    val redeemedByName: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed class GiftCardRedemptionCheck {
    data class Valid(
        val card: GiftCardRecord,
        val appliedAmount: Double,
        val remainingBalance: Double,
        val nextStatus: GiftCardStatus
    ) : GiftCardRedemptionCheck()

    data class Invalid(val reason: String) : GiftCardRedemptionCheck()
}

/**
 * Genera un código de 10 caracteres sin letras ambiguas (sin 0, O, 1, I, L)
 * usando SecureRandom para que sea difícil de adivinar.
 */
fun generateGiftCardCode(random: Random = SecureRandom()): String {
    val chars = CharArray(GIFT_CARD_CODE_LENGTH) {
        GIFT_CARD_ALPHABET[random.nextInt(GIFT_CARD_ALPHABET.length)]
    }
    return String(chars)
}

fun normalizeGiftCardCode(raw: String): String =
    raw.trim().uppercase().filter { it.isLetterOrDigit() }.take(GIFT_CARD_CODE_LENGTH)

fun defaultGiftCardExpiryMs(fromMs: Long = System.currentTimeMillis(), months: Int = DEFAULT_GIFT_CARD_MONTHS): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = fromMs
    cal.add(Calendar.MONTH, months.coerceAtLeast(1))
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    return cal.timeInMillis
}

fun effectiveGiftCardStatus(card: GiftCardRecord, nowMs: Long = System.currentTimeMillis()): GiftCardStatus {
    val raw = card.rawStatus
    if (raw == GiftCardStatus.VOIDED) return GiftCardStatus.VOIDED
    if (raw == GiftCardStatus.USED || card.balance <= 0.01) return GiftCardStatus.USED
    if (card.expiresAtMs > 0L && nowMs > card.expiresAtMs) return GiftCardStatus.EXPIRED
    return GiftCardStatus.ACTIVE
}

fun validateGiftCardRedemption(
    card: GiftCardRecord?,
    saleTotal: Double,
    nowMs: Long = System.currentTimeMillis(),
    isOnline: Boolean
): GiftCardRedemptionCheck {
    if (!isOnline) {
        return GiftCardRedemptionCheck.Invalid(
            "Necesitás conexión a internet para canjear un vale de regalo y evitar que se use dos veces."
        )
    }
    if (card == null || card.code.isBlank()) {
        return GiftCardRedemptionCheck.Invalid("No encontramos ningún vale con ese código.")
    }
    if (saleTotal <= 0.01) {
        return GiftCardRedemptionCheck.Invalid("El total de la venta tiene que ser mayor a $0.")
    }
    return when (effectiveGiftCardStatus(card, nowMs)) {
        GiftCardStatus.VOIDED ->
            GiftCardRedemptionCheck.Invalid("Este vale fue anulado y no se puede usar.")
        GiftCardStatus.EXPIRED ->
            GiftCardRedemptionCheck.Invalid("Este vale venció el ${formatShortDate(card.expiresAtMs)}.")
        GiftCardStatus.USED ->
            GiftCardRedemptionCheck.Invalid("Este vale ya no tiene saldo disponible.")
        GiftCardStatus.ACTIVE -> {
            val applied = roundMoney(minOf(card.balance.coerceAtLeast(0.0), saleTotal.coerceAtLeast(0.0)))
            val remaining = roundMoney((card.balance - applied).coerceAtLeast(0.0))
            val nextStatus = if (remaining <= 0.01) GiftCardStatus.USED else GiftCardStatus.ACTIVE
            GiftCardRedemptionCheck.Valid(
                card = card,
                appliedAmount = applied,
                remainingBalance = remaining,
                nextStatus = nextStatus
            )
        }
    }
}

fun isGiftCardSale(sale: KazitaSale): Boolean =
    sale.source.equals(GIFT_CARD_SALE_SOURCE, ignoreCase = true)

fun buildGiftCardWhatsappText(
    card: GiftCardRecord,
    storeName: String
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val sb = StringBuilder()
    sb.append("🎁 *¡Vale de regalo de ").append(cleanStore).append("!*\n")
    if (card.recipientName.isNotBlank()) {
        sb.append("Para: ").append(card.recipientName.trim()).append("\n")
    }
    if (card.buyerName.isNotBlank()) {
        sb.append("De parte de: ").append(card.buyerName.trim()).append("\n")
    }
    sb.append("Monto: *").append(formatCurrency(card.balance.coerceAtLeast(0.0))).append("*\n")
    sb.append("Código: *").append(card.code.trim().uppercase()).append("*\n")
    if (card.expiresAtMs > 0L) {
        sb.append("Válido hasta: ").append(formatShortDate(card.expiresAtMs)).append("\n")
    }
    sb.append("Mostrá este código al pagar en el local.")
    return sb.toString().trim()
}

fun buildGiftCardWhatsappUrl(
    card: GiftCardRecord,
    storeName: String,
    rawPhone: String = ""
): String {
    val text = buildGiftCardWhatsappText(card, storeName)
    val encoded = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
    val digits = sanitizeWhatsappNumber(rawPhone)
    return if (hasValidWhatsappNumber(digits)) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
}
