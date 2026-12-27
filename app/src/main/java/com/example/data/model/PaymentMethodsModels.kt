package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlin.math.abs
import kotlin.math.round

// ---------------------------------------------------------------------------
// Medios de pago, descuentos/recargos por medio y alias en comprobante
// Documento por tienda: stores/{storeId}/settings/paymentMethods
// ---------------------------------------------------------------------------

const val STORE_PAYMENT_METHODS_DOC_ID = "paymentMethods"
const val MAX_PAYMENT_METHODS_CONFIG = 10
const val MAX_PAYMENT_BENEFITS_PUBLIC = 6
const val MAX_PAYMENT_METHOD_PERCENT = 50.0
const val MAX_PAYMENT_METHOD_LABEL_CHARS = 40
const val MAX_PAYMENT_METHOD_NAME_CHARS = 32

enum class PaymentAdjustmentType(val label: String) {
    NONE("Sin ajuste"),
    DISCOUNT("Descuento"),
    SURCHARGE("Recargo");

    companion object {
        fun fromRaw(raw: String?): PaymentAdjustmentType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class ReceiptBankInfoVisibility(val label: String) {
    ALWAYS("Siempre"),
    ONLY_IF_BALANCE_PENDING("Solo si hay saldo pendiente"),
    NEVER("Nunca");

    companion object {
        fun fromRaw(raw: String?): ReceiptBankInfoVisibility =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ONLY_IF_BALANCE_PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentMethodRule(
    val id: String = "EFECTIVO",
    val name: String = "Efectivo",
    val baseMethodRaw: String = SalePaymentMethod.EFECTIVO.name,
    val enabled: Boolean = true,
    val adjustmentTypeRaw: String = PaymentAdjustmentType.NONE.name,
    val percent: Double = 0.0,
    val minPurchase: Double = 0.0,
    val label: String = "",
    val stackableWithPromos: Boolean = true
) {
    val baseMethod: SalePaymentMethod get() = SalePaymentMethod.fromRaw(baseMethodRaw)
    val adjustmentType: PaymentAdjustmentType get() = PaymentAdjustmentType.fromRaw(adjustmentTypeRaw)

    fun effectiveLabel(): String {
        val clean = label.trim().take(MAX_PAYMENT_METHOD_LABEL_CHARS)
        if (clean.isNotBlank()) return clean
        val pct = formatAdjustmentPercent(percent)
        return when (adjustmentType) {
            PaymentAdjustmentType.DISCOUNT ->
                if (percent > 0.0) "$pct% de descuento en ${name.lowercase()}" else ""
            PaymentAdjustmentType.SURCHARGE ->
                if (percent > 0.0) "$pct% de recargo en ${name.lowercase()}" else ""
            PaymentAdjustmentType.NONE -> ""
        }.take(MAX_PAYMENT_METHOD_LABEL_CHARS)
    }

    fun normalized(): PaymentMethodRule = copy(
        id = id.trim().uppercase().filter { it.isLetterOrDigit() || it == '_' }.take(24).ifBlank { "OTRO" },
        name = name.trim().take(MAX_PAYMENT_METHOD_NAME_CHARS).ifBlank { baseMethod.label },
        baseMethodRaw = baseMethod.name,
        percent = percent.coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT),
        minPurchase = minPurchase.coerceAtLeast(0.0),
        label = label.trim().take(MAX_PAYMENT_METHOD_LABEL_CHARS)
    )

    fun toFirestoreMap(): Map<String, Any> {
        val c = normalized()
        return mapOf(
            "id" to c.id,
            "name" to c.name,
            "baseMethodRaw" to c.baseMethodRaw,
            "enabled" to c.enabled,
            "adjustmentTypeRaw" to c.adjustmentType.name,
            "percent" to roundMoney(c.percent),
            "minPurchase" to roundMoney(c.minPurchase),
            "label" to c.label,
            "stackableWithPromos" to c.stackableWithPromos
        )
    }

    companion object {
        fun fromFirestoreMap(raw: Any?): PaymentMethodRule? {
            val map = raw as? Map<*, *> ?: return null
            val id = (map["id"] as? String).orEmpty().trim()
            if (id.isBlank()) return null
            val baseRaw = (map["baseMethodRaw"] as? String).orEmpty().ifBlank { SalePaymentMethod.OTRO.name }
            return PaymentMethodRule(
                id = id,
                name = (map["name"] as? String).orEmpty().ifBlank { SalePaymentMethod.fromRaw(baseRaw).label },
                baseMethodRaw = SalePaymentMethod.fromRaw(baseRaw).name,
                enabled = (map["enabled"] as? Boolean) ?: true,
                adjustmentTypeRaw = PaymentAdjustmentType.fromRaw(map["adjustmentTypeRaw"] as? String).name,
                percent = ((map["percent"] as? Number)?.toDouble() ?: 0.0).coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT),
                minPurchase = ((map["minPurchase"] as? Number)?.toDouble() ?: 0.0).coerceAtLeast(0.0),
                label = (map["label"] as? String).orEmpty().take(MAX_PAYMENT_METHOD_LABEL_CHARS),
                stackableWithPromos = (map["stackableWithPromos"] as? Boolean) ?: true
            ).normalized()
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PublicPaymentBenefit(
    val id: String = "",
    val method: String = "",
    val type: String = PaymentAdjustmentType.DISCOUNT.name,
    val percent: Double = 0.0,
    val minPurchase: Double = 0.0,
    val label: String = ""
) {
    fun toFirestoreMap(): Map<String, Any> = buildMap {
        put("id", id.trim().take(24))
        put("method", method.trim().take(MAX_PAYMENT_METHOD_NAME_CHARS))
        put("type", PaymentAdjustmentType.fromRaw(type).name)
        put("percent", roundMoney(percent.coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT)))
        if (minPurchase > 0.0) put("minPurchase", roundMoney(minPurchase))
        put("label", label.trim().take(MAX_PAYMENT_METHOD_LABEL_CHARS))
    }

    companion object {
        fun fromFirestoreMap(raw: Any?): PublicPaymentBenefit? {
            val map = raw as? Map<*, *> ?: return null
            val method = (map["method"] as? String).orEmpty().trim()
            val label = (map["label"] as? String).orEmpty().trim()
            if (method.isBlank() && label.isBlank()) return null
            return PublicPaymentBenefit(
                id = (map["id"] as? String).orEmpty().trim(),
                method = method,
                type = PaymentAdjustmentType.fromRaw(map["type"] as? String).name,
                percent = ((map["percent"] as? Number)?.toDouble() ?: 0.0).coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT),
                minPurchase = ((map["minPurchase"] as? Number)?.toDouble() ?: 0.0).coerceAtLeast(0.0),
                label = label
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentMethodsSettings(
    val storeId: String = "",
    val methods: List<PaymentMethodRule> = defaultPaymentMethodRules(),
    val includeAdjustmentInCommission: Boolean = false,
    val receiptBankInfoVisibilityRaw: String = ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING.name,
    val updatedAtMs: Long = 0L
) {
    val receiptBankInfoVisibility: ReceiptBankInfoVisibility
        get() = ReceiptBankInfoVisibility.fromRaw(receiptBankInfoVisibilityRaw)

    fun enabledMethods(): List<PaymentMethodRule> =
        methods.ifEmpty { defaultPaymentMethodRules() }.filter { it.enabled }

    fun findRule(idOrBase: String): PaymentMethodRule? {
        val clean = idOrBase.trim()
        if (clean.isBlank()) return null
        val list = methods.ifEmpty { defaultPaymentMethodRules() }
        return list.firstOrNull { it.id.equals(clean, ignoreCase = true) }
            ?: list.firstOrNull { it.baseMethodRaw.equals(clean, ignoreCase = true) }
    }

    fun maxConfiguredPercent(): Double =
        methods.filter { it.enabled && it.adjustmentType != PaymentAdjustmentType.NONE }
            .maxOfOrNull { it.percent.coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT) } ?: 0.0

    fun toFirestoreMap(storeIdOverride: String = storeId): Map<String, Any> {
        val cleanMethods = methods.take(MAX_PAYMENT_METHODS_CONFIG).map { it.toFirestoreMap() }
        return mapOf(
            "storeId" to storeIdOverride,
            "methods" to cleanMethods,
            "includeAdjustmentInCommission" to includeAdjustmentInCommission,
            "receiptBankInfoVisibilityRaw" to receiptBankInfoVisibility.name,
            "updatedAtMs" to updatedAtMs.coerceAtLeast(System.currentTimeMillis())
        )
    }

    companion object {
        fun fromFirestoreMap(storeId: String, map: Map<String, Any?>?): PaymentMethodsSettings? {
            if (map == null) return null
            val rawMethods = map["methods"] as? List<*>
            val parsedMethods = rawMethods?.mapNotNull { PaymentMethodRule.fromFirestoreMap(it) }
                ?.take(MAX_PAYMENT_METHODS_CONFIG)
                .orEmpty()
            return PaymentMethodsSettings(
                storeId = (map["storeId"] as? String).orEmpty().ifBlank { storeId },
                methods = parsedMethods.ifEmpty { defaultPaymentMethodRules() },
                includeAdjustmentInCommission = (map["includeAdjustmentInCommission"] as? Boolean) ?: false,
                receiptBankInfoVisibilityRaw = ReceiptBankInfoVisibility.fromRaw(
                    map["receiptBankInfoVisibilityRaw"] as? String
                ).name,
                updatedAtMs = (map["updatedAtMs"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}

fun defaultPaymentMethodRules(): List<PaymentMethodRule> = listOf(
    PaymentMethodRule(id = "EFECTIVO", name = "Efectivo", baseMethodRaw = SalePaymentMethod.EFECTIVO.name, enabled = true),
    PaymentMethodRule(id = "TRANSFERENCIA", name = "Transferencia", baseMethodRaw = SalePaymentMethod.TRANSFERENCIA.name, enabled = true),
    PaymentMethodRule(id = "DEBITO", name = "Débito", baseMethodRaw = SalePaymentMethod.TARJETA.name, enabled = true),
    PaymentMethodRule(id = "CREDITO", name = "Crédito", baseMethodRaw = SalePaymentMethod.TARJETA.name, enabled = true),
    PaymentMethodRule(id = "MERCADO_PAGO", name = "Mercado Pago", baseMethodRaw = SalePaymentMethod.TRANSFERENCIA.name, enabled = true),
    PaymentMethodRule(id = "QR", name = "QR", baseMethodRaw = SalePaymentMethod.TRANSFERENCIA.name, enabled = true),
    PaymentMethodRule(id = "VALE", name = "Vale de regalo", baseMethodRaw = SalePaymentMethod.VALE.name, enabled = true),
    PaymentMethodRule(id = "OTRO", name = "Otro", baseMethodRaw = SalePaymentMethod.OTRO.name, enabled = false)
)

fun formatAdjustmentPercent(percent: Double): String {
    val clean = percent.coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT)
    return if (abs(clean - round(clean)) < 0.01) clean.toInt().toString()
    else String.format(java.util.Locale.US, "%.1f", clean).replace('.', ',')
}

fun validatePaymentMethodsSettings(settings: PaymentMethodsSettings): String? {
    if (settings.methods.size > MAX_PAYMENT_METHODS_CONFIG) {
        return "Podés configurar hasta $MAX_PAYMENT_METHODS_CONFIG medios de pago."
    }
    settings.methods.forEach { rule ->
        if (rule.name.trim().isEmpty()) return "Cada medio de pago necesita un nombre."
        if (rule.name.trim().length > MAX_PAYMENT_METHOD_NAME_CHARS) {
            return "El nombre de '${rule.name}' supera los $MAX_PAYMENT_METHOD_NAME_CHARS caracteres."
        }
        if (rule.percent < 0.0 || rule.percent > MAX_PAYMENT_METHOD_PERCENT) {
            return "El porcentaje de '${rule.name}' debe estar entre 0% y ${MAX_PAYMENT_METHOD_PERCENT.toInt()}%."
        }
        if (rule.minPurchase < 0.0) {
            return "La compra mínima de '${rule.name}' no puede ser negativa."
        }
        if (rule.label.trim().length > MAX_PAYMENT_METHOD_LABEL_CHARS) {
            return "La etiqueta de '${rule.name}' no puede superar $MAX_PAYMENT_METHOD_LABEL_CHARS caracteres."
        }
    }
    return null
}

/**
 * Calcula el ajuste por medio de pago redondeado a pesos enteros:
 * - Negativo = descuento
 * - Positivo = recargo
 * - 0 = sin ajuste (desactivado, no cumple mínimo, o no acumulable con promos/códigos ya aplicados)
 */
fun computePaymentAdjustment(
    subtotalAfterPromos: Double,
    rule: PaymentMethodRule?,
    hasPromosOrCodeApplied: Boolean = false
): Double {
    if (rule == null || !rule.enabled) return 0.0
    val safeSub = subtotalAfterPromos.coerceAtLeast(0.0)
    if (safeSub <= 0.01) return 0.0
    val pct = rule.percent.coerceIn(0.0, MAX_PAYMENT_METHOD_PERCENT)
    if (pct <= 0.0 || rule.adjustmentType == PaymentAdjustmentType.NONE) return 0.0
    if (rule.minPurchase > 0.0 && safeSub + 0.01 < rule.minPurchase) return 0.0
    if (!rule.stackableWithPromos && hasPromosOrCodeApplied) return 0.0
    val absAdj = round(safeSub * (pct / 100.0))
    return when (rule.adjustmentType) {
        PaymentAdjustmentType.DISCOUNT -> -minOf(absAdj, round(safeSub))
        PaymentAdjustmentType.SURCHARGE -> absAdj
        PaymentAdjustmentType.NONE -> 0.0
    }
}

fun formatPaymentAdjustmentLine(rule: PaymentMethodRule?, adjustmentAmount: Double): String {
    if (abs(adjustmentAmount) < 0.5) return ""
    val methodName = rule?.name?.trim()?.lowercase()?.ifBlank { "medio de pago" } ?: "medio de pago"
    return if (adjustmentAmount < 0.0) {
        "Descuento por $methodName −${formatCurrency(abs(adjustmentAmount))}"
    } else {
        "Recargo por $methodName +${formatCurrency(adjustmentAmount)}"
    }
}

/**
 * Prorratea el ajuste por medio de pago entre las líneas de la venta (en pesos enteros),
 * asegurando que la suma de lineAdjustment sea EXACTAMENTE igual a totalAdjustment.
 */
fun prorateLineAdjustments(lineBases: List<Double>, totalAdjustment: Double): List<Double> {
    if (lineBases.isEmpty() || abs(totalAdjustment) < 0.5) {
        return List(lineBases.size) { 0.0 }
    }
    val roundedTotal = round(totalAdjustment)
    val baseSum = lineBases.sumOf { it.coerceAtLeast(0.0) }
    if (baseSum <= 0.01) {
        return List(lineBases.size) { 0.0 }
    }
    val lastPositiveIdx = lineBases.indexOfLast { it > 0.0 }.takeIf { it >= 0 } ?: return List(lineBases.size) { 0.0 }
    val result = MutableList(lineBases.size) { 0.0 }
    var assigned = 0.0
    lineBases.forEachIndexed { idx, base ->
        if (base <= 0.0) return@forEachIndexed
        if (idx == lastPositiveIdx) {
            result[idx] = roundedTotal - assigned
        } else {
            val part = round(roundedTotal * (base / baseSum))
            result[idx] = part
            assigned += part
        }
    }
    return result
}

fun shouldShowBankInfoOnReceipt(
    visibility: ReceiptBankInfoVisibility,
    pendingBalance: Double,
    paymentInfo: StorePaymentInfo
): Boolean {
    if (paymentInfo.alias.isBlank() && paymentInfo.holderName.isBlank() && paymentInfo.cbuCvu.isBlank()) {
        return false
    }
    return when (visibility) {
        ReceiptBankInfoVisibility.ALWAYS -> true
        ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING -> pendingBalance > 0.01
        ReceiptBankInfoVisibility.NEVER -> false
    }
}

fun buildPublicPaymentBenefits(settings: PaymentMethodsSettings): List<PublicPaymentBenefit> =
    settings.methods
        .filter { it.enabled && it.adjustmentType != PaymentAdjustmentType.NONE && it.percent > 0.0 }
        .take(MAX_PAYMENT_BENEFITS_PUBLIC)
        .map { rule ->
            PublicPaymentBenefit(
                id = rule.id,
                method = rule.name,
                type = rule.adjustmentType.name,
                percent = rule.percent,
                minPurchase = rule.minPurchase,
                label = rule.effectiveLabel()
            )
        }
