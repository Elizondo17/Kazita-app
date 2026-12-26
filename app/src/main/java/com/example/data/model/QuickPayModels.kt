package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import java.net.URLEncoder

// ---------------------------------------------------------------------------
// Cobro rápido por tienda (stores/{storeId}/settings/paymentInfo)
// Sin claves, tokens ni credenciales de ningún medio de pago.
// ---------------------------------------------------------------------------

const val STORE_PAYMENT_INFO_DOC_ID = "paymentInfo"

@Keep
@IgnoreExtraProperties
data class StorePaymentInfo(
    val storeId: String = "",
    val alias: String = "",
    val holderName: String = "",
    val bankName: String = "",
    val cbuCvu: String = "",
    val mercadoPagoLink: String = "",
    val qrImageUri: String = "",
    val updatedAtMs: Long = 0L
) {
    fun hasAnyPaymentData(): Boolean =
        alias.isNotBlank() ||
            cbuCvu.isNotBlank() ||
            mercadoPagoLink.isNotBlank() ||
            qrImageUri.isNotBlank()

    fun normalized(): StorePaymentInfo = copy(
        alias = alias.trim().take(80),
        holderName = holderName.trim().take(80),
        bankName = bankName.trim().take(80),
        cbuCvu = cbuCvu.trim().filter { it.isDigit() || it == ' ' || it == '-' }.take(32),
        mercadoPagoLink = mercadoPagoLink.trim().take(300),
        qrImageUri = qrImageUri.trim().take(400)
    )

    fun toFirestoreMap(storeIdOverride: String = storeId): Map<String, Any> {
        val clean = normalized()
        return mapOf(
            "storeId" to storeIdOverride,
            "alias" to clean.alias,
            "holderName" to clean.holderName,
            "bankName" to clean.bankName,
            "cbuCvu" to clean.cbuCvu,
            "mercadoPagoLink" to clean.mercadoPagoLink,
            "qrImageUri" to clean.qrImageUri,
            "updatedAtMs" to clean.updatedAtMs.coerceAtLeast(System.currentTimeMillis())
        )
    }

    companion object {
        fun fromFirestoreMap(storeId: String, map: Map<String, Any?>?): StorePaymentInfo? {
            if (map == null) return null
            return StorePaymentInfo(
                storeId = (map["storeId"] as? String).orEmpty().ifBlank { storeId },
                alias = (map["alias"] as? String).orEmpty(),
                holderName = (map["holderName"] as? String).orEmpty(),
                bankName = (map["bankName"] as? String).orEmpty(),
                cbuCvu = (map["cbuCvu"] as? String).orEmpty(),
                mercadoPagoLink = (map["mercadoPagoLink"] as? String).orEmpty(),
                qrImageUri = (map["qrImageUri"] as? String).orEmpty(),
                updatedAtMs = (map["updatedAtMs"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}

fun validateStorePaymentInfo(info: StorePaymentInfo): String? {
    val clean = info.normalized()
    if (clean.mercadoPagoLink.isNotBlank() &&
        !clean.mercadoPagoLink.startsWith("https://", ignoreCase = true)
    ) {
        return "El enlace de Mercado Pago tiene que empezar con https://."
    }
    return null
}

fun buildQuickPayWhatsappText(
    info: StorePaymentInfo,
    storeName: String,
    amount: Double,
    referenceLabel: String = ""
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val sb = StringBuilder()
    sb.append("¡Hola! Te paso los datos para pagar en *").append(cleanStore).append("*:\n")
    if (amount > 0.01) {
        sb.append("Monto: *").append(formatCurrency(amount)).append("*\n")
    }
    if (referenceLabel.isNotBlank()) {
        sb.append("Detalle: ").append(referenceLabel.trim()).append("\n")
    }
    if (info.alias.isNotBlank()) {
        sb.append("Alias: *").append(info.alias.trim()).append("*\n")
    }
    if (info.holderName.isNotBlank()) {
        sb.append("Titular: ").append(info.holderName.trim()).append("\n")
    }
    if (info.bankName.isNotBlank()) {
        sb.append("Banco/Billetera: ").append(info.bankName.trim()).append("\n")
    }
    if (info.cbuCvu.isNotBlank()) {
        sb.append("CBU/CVU: ").append(info.cbuCvu.trim()).append("\n")
    }
    if (info.mercadoPagoLink.isNotBlank()) {
        sb.append("Link de pago: ").append(info.mercadoPagoLink.trim()).append("\n")
    }
    sb.append("Cuando transfieras, mandanos el comprobante por acá. ¡Gracias!")
    return sb.toString().trim()
}

fun buildQuickPayWhatsappUrl(
    rawPhone: String,
    info: StorePaymentInfo,
    storeName: String,
    amount: Double,
    referenceLabel: String = ""
): String {
    val text = buildQuickPayWhatsappText(info, storeName, amount, referenceLabel)
    val encoded = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
    val digits = sanitizeWhatsappNumber(rawPhone)
    return if (hasValidWhatsappNumber(digits)) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
}
