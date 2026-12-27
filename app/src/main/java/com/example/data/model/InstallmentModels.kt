package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties
import java.net.URLEncoder
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.roundToLong

const val MIN_INSTALLMENT_COUNT = 2
const val MAX_INSTALLMENT_COUNT = 24
const val RULES_MIN_INSTALLMENT_COUNT = 1
const val DEFAULT_INSTALLMENT_REMINDER_TEMPLATE =
    "¡Hola {cliente}! 😊 Te recordamos tu cuota {cuota} de {total} en *{tienda}* (vence el {fecha}) por *{monto}*. {alias}¡Avisanos cuando la abones!"

enum class InstallmentFrequency(val label: String) {
    WEEKLY("Semanal"),
    BIWEEKLY("Quincenal"),
    MONTHLY("Mensual");

    companion object {
        fun fromRaw(raw: String?): InstallmentFrequency =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MONTHLY
    }
}

enum class InstallmentStatus(val label: String) {
    PAID("Pagada"),
    PARTIAL("Parcial"),
    PENDING("Pendiente"),
    OVERDUE("Atrasada")
}

@Keep
@IgnoreExtraProperties
data class InstallmentItem(
    val number: Int = 1,
    val dueAtMs: Long = 0L,
    val amount: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class InstallmentPlan(
    val count: Int = 2,
    val frequencyRaw: String = InstallmentFrequency.MONTHLY.name,
    val downPayment: Double = 0.0,
    val surchargeAmount: Double = 0.0,
    val firstDueAtMs: Long = 0L,
    val items: List<InstallmentItem> = emptyList(),
    val createdAtMs: Long = 0L,
    val createdBy: String = ""
) {
    val frequency: InstallmentFrequency get() = InstallmentFrequency.fromRaw(frequencyRaw)
    val totalScheduledAmount: Double get() = items.sumOf { it.amount.coerceAtLeast(0.0) }

    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "count" to count,
        "frequencyRaw" to frequency.name,
        "downPayment" to roundMoney(downPayment.coerceAtLeast(0.0)),
        "surchargeAmount" to roundMoney(surchargeAmount.coerceAtLeast(0.0)),
        "firstDueAtMs" to firstDueAtMs.coerceAtLeast(0L),
        "items" to items.map { item ->
            mapOf(
                "number" to item.number,
                "dueAtMs" to item.dueAtMs.coerceAtLeast(0L),
                "amount" to roundMoney(item.amount.coerceAtLeast(0.0))
            )
        },
        "createdAtMs" to createdAtMs.coerceAtLeast(0L),
        "createdBy" to createdBy.trim().take(120)
    )

    companion object {
        fun fromFirestoreMap(raw: Any?): InstallmentPlan? {
            val map = raw as? Map<*, *> ?: return null
            val rawItems = (map["items"] as? List<*>) ?: return null
            val parsedItems = rawItems.mapNotNull { entry ->
                val im = entry as? Map<*, *> ?: return@mapNotNull null
                val num = (im["number"] as? Number)?.toInt() ?: return@mapNotNull null
                val due = (im["dueAtMs"] as? Number)?.toLong() ?: return@mapNotNull null
                val amt = (im["amount"] as? Number)?.toDouble() ?: return@mapNotNull null
                InstallmentItem(number = num, dueAtMs = due, amount = amt)
            }.sortedBy { it.number }
            if (parsedItems.isEmpty()) return null
            return InstallmentPlan(
                count = (map["count"] as? Number)?.toInt() ?: parsedItems.size,
                frequencyRaw = (map["frequencyRaw"] as? String).orEmpty().ifBlank { InstallmentFrequency.MONTHLY.name },
                downPayment = (map["downPayment"] as? Number)?.toDouble() ?: 0.0,
                surchargeAmount = (map["surchargeAmount"] as? Number)?.toDouble() ?: 0.0,
                firstDueAtMs = (map["firstDueAtMs"] as? Number)?.toLong() ?: parsedItems.first().dueAtMs,
                items = parsedItems,
                createdAtMs = (map["createdAtMs"] as? Number)?.toLong() ?: 0L,
                createdBy = (map["createdBy"] as? String).orEmpty()
            )
        }
    }
}

data class EvaluatedInstallment(
    val item: InstallmentItem,
    val paidAmount: Double,
    val remainingAmount: Double,
    val status: InstallmentStatus
)

enum class InstallmentFilter(val label: String) {
    ALL("Todas"),
    TODAY("Hoy"),
    NEXT_7_DAYS("Próximos 7 días"),
    OVERDUE("Atrasadas")
}

data class StoreInstallmentEntry(
    val sale: KazitaSale,
    val installment: EvaluatedInstallment,
    val totalInstallments: Int
)

data class InstallmentDashboardAlert(
    val dueTodayCount: Int = 0,
    val dueTodayAmount: Double = 0.0,
    val overdueCount: Int = 0,
    val overdueAmount: Double = 0.0
)

fun roundMoney(value: Double): Double = (value * 100.0).roundToLong() / 100.0

fun startOfLocalDayMs(epochMs: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = epochMs
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun endOfLocalDayMs(epochMs: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = epochMs
    cal.set(Calendar.HOUR_OF_DAY, 23)
    cal.set(Calendar.MINUTE, 59)
    cal.set(Calendar.SECOND, 59)
    cal.set(Calendar.MILLISECOND, 999)
    return cal.timeInMillis
}

fun advanceInstallmentDueDate(firstDueAtMs: Long, indexZeroBased: Int, frequency: InstallmentFrequency): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = firstDueAtMs
    when (frequency) {
        InstallmentFrequency.WEEKLY -> cal.add(Calendar.DAY_OF_YEAR, indexZeroBased * 7)
        InstallmentFrequency.BIWEEKLY -> cal.add(Calendar.DAY_OF_YEAR, indexZeroBased * 15)
        InstallmentFrequency.MONTHLY -> cal.add(Calendar.MONTH, indexZeroBased)
    }
    return cal.timeInMillis
}

/**
 * Arma un plan de cuotas exacto (sin diferencias de redondeo).
 * El ajuste de centavos se aplica en la última cuota para que la suma sea igual al saldo + recargo.
 */
fun buildInstallmentPlan(
    saleBalance: Double,
    count: Int,
    firstDueAtMs: Long,
    frequency: InstallmentFrequency,
    downPayment: Double = 0.0,
    surchargeAmount: Double = 0.0,
    createdBy: String = "",
    createdAtMs: Long = System.currentTimeMillis()
): InstallmentPlan {
    val safeCount = count.coerceIn(MIN_INSTALLMENT_COUNT, MAX_INSTALLMENT_COUNT)
    val safeBalance = saleBalance.coerceAtLeast(0.0)
    val safeDown = downPayment.coerceIn(0.0, safeBalance)
    val safeSurcharge = surchargeAmount.coerceAtLeast(0.0)
    val financeTotal = roundMoney((safeBalance - safeDown).coerceAtLeast(0.0) + safeSurcharge)
    val totalCents = (financeTotal * 100.0).roundToLong()
    val baseCents = totalCents / safeCount
    val remainderCents = totalCents - (baseCents * safeCount)
    val normalizedFirstDue = endOfLocalDayMs(firstDueAtMs)

    val items = (0 until safeCount).map { idx ->
        val cents = if (idx == safeCount - 1) baseCents + remainderCents else baseCents
        InstallmentItem(
            number = idx + 1,
            dueAtMs = advanceInstallmentDueDate(normalizedFirstDue, idx, frequency),
            amount = cents / 100.0
        )
    }

    return InstallmentPlan(
        count = safeCount,
        frequencyRaw = frequency.name,
        downPayment = roundMoney(safeDown),
        surchargeAmount = roundMoney(safeSurcharge),
        firstDueAtMs = normalizedFirstDue,
        items = items,
        createdAtMs = createdAtMs,
        createdBy = createdBy.trim().take(120)
    )
}

/**
 * Valida reglas del plan: cantidad 1..24, vencimientos crecientes, suma igual al saldo financiado.
 */
fun validateInstallmentPlan(plan: InstallmentPlan, expectedBalance: Double): String? {
    if (plan.count !in RULES_MIN_INSTALLMENT_COUNT..MAX_INSTALLMENT_COUNT) {
        return "La cantidad de cuotas debe estar entre 1 y $MAX_INSTALLMENT_COUNT."
    }
    if (plan.items.size != plan.count) {
        return "La lista de cuotas no coincide con la cantidad indicada."
    }
    if (plan.downPayment < 0.0 || plan.surchargeAmount < 0.0) {
        return "El anticipo y el recargo no pueden ser negativos."
    }
    for (i in plan.items.indices) {
        val it = plan.items[i]
        if (it.amount <= 0.0) return "Todas las cuotas deben ser mayores a $0."
        if (it.number != i + 1) return "La numeración de cuotas debe ser consecutiva."
        if (i > 0 && it.dueAtMs <= plan.items[i - 1].dueAtMs) {
            return "Los vencimientos deben ser crecientes."
        }
    }
    val expected = roundMoney(expectedBalance.coerceAtLeast(0.0) + plan.surchargeAmount.coerceAtLeast(0.0))
    val scheduled = roundMoney(plan.totalScheduledAmount)
    if (abs(scheduled - expected) > 0.02) {
        return "La suma de las cuotas (${formatCurrency(scheduled)}) debe coincidir con el saldo (${formatCurrency(expected)})."
    }
    return null
}

/**
 * Calcula el estado de cada cuota aplicando en orden los cobros ya registrados (sin escrituras extra).
 * Ignora cobros anulados (VOID). Si la subcolección no fue cargada todavía, usa `fallbackPaidTowardsPlan`.
 */
fun evaluateInstallmentStatuses(
    plan: InstallmentPlan,
    payments: List<SalePaymentRecord>,
    nowMs: Long = System.currentTimeMillis(),
    fallbackPaidTowardsPlan: Double = 0.0
): List<EvaluatedInstallment> {
    val voidedIds = payments
        .filter { it.isVoidEntry && it.voidedPaymentId.isNotBlank() }
        .map { it.voidedPaymentId }
        .toSet()

    val validPaymentsSum = payments
        .filter { !it.isVoidEntry && it.id !in voidedIds && it.amount > 0.0 }
        .sortedBy { it.createdAtMs }
        .sumOf { it.amount }

    var pool = maxOf(validPaymentsSum, fallbackPaidTowardsPlan).coerceAtLeast(0.0)
    val todayStart = startOfLocalDayMs(nowMs)

    return plan.items.sortedBy { it.number }.map { item ->
        val due = item.amount.coerceAtLeast(0.0)
        val applied = minOf(pool, due)
        pool = (pool - applied).coerceAtLeast(0.0)
        val remaining = (due - applied).coerceAtLeast(0.0)
        val isPastDue = item.dueAtMs < todayStart
        val status = when {
            remaining <= 0.01 -> InstallmentStatus.PAID
            isPastDue -> InstallmentStatus.OVERDUE
            applied > 0.01 -> InstallmentStatus.PARTIAL
            else -> InstallmentStatus.PENDING
        }
        EvaluatedInstallment(
            item = item,
            paidAmount = roundMoney(applied),
            remainingAmount = roundMoney(remaining),
            status = status
        )
    }
}

fun evaluateSaleInstallments(
    sale: KazitaSale,
    allPayments: List<SalePaymentRecord>,
    nowMs: Long = System.currentTimeMillis()
): List<EvaluatedInstallment> {
    val plan = sale.installmentPlan ?: return emptyList()
    val salePayments = allPayments.filter { it.saleId == sale.id }
    val paidFromSale = (sale.resolvedAmountPaid() - plan.downPayment).coerceAtLeast(0.0)
    return evaluateInstallmentStatuses(
        plan = plan,
        payments = salePayments,
        nowMs = nowMs,
        fallbackPaidTowardsPlan = paidFromSale
    )
}

fun nextUnpaidInstallment(
    sale: KazitaSale,
    allPayments: List<SalePaymentRecord>,
    nowMs: Long = System.currentTimeMillis()
): EvaluatedInstallment? =
    evaluateSaleInstallments(sale, allPayments, nowMs).firstOrNull { it.status != InstallmentStatus.PAID }

fun computeStoreInstallmentEntries(
    sales: List<KazitaSale>,
    allPayments: List<SalePaymentRecord>,
    filter: InstallmentFilter = InstallmentFilter.ALL,
    nowMs: Long = System.currentTimeMillis()
): List<StoreInstallmentEntry> {
    val todayStart = startOfLocalDayMs(nowMs)
    val todayEnd = endOfLocalDayMs(nowMs)
    val next7End = todayEnd + (7L * 86_400_000L)

    return sales
        .filter { !it.deleted && it.installmentPlan != null }
        .flatMap { sale ->
            val plan = sale.installmentPlan!!
            evaluateSaleInstallments(sale, allPayments, nowMs)
                .filter { it.status != InstallmentStatus.PAID }
                .map { ev ->
                    StoreInstallmentEntry(
                        sale = sale,
                        installment = ev,
                        totalInstallments = plan.count
                    )
                }
        }
        .filter { entry ->
            val due = entry.installment.item.dueAtMs
            when (filter) {
                InstallmentFilter.ALL -> true
                InstallmentFilter.TODAY -> due in todayStart..todayEnd
                InstallmentFilter.NEXT_7_DAYS -> due in todayStart..next7End
                InstallmentFilter.OVERDUE -> entry.installment.status == InstallmentStatus.OVERDUE
            }
        }
        .sortedBy { it.installment.item.dueAtMs }
}

fun computeInstallmentDashboardAlert(
    sales: List<KazitaSale>,
    allPayments: List<SalePaymentRecord>,
    nowMs: Long = System.currentTimeMillis()
): InstallmentDashboardAlert {
    val todayEntries = computeStoreInstallmentEntries(sales, allPayments, InstallmentFilter.TODAY, nowMs)
    val overdueEntries = computeStoreInstallmentEntries(sales, allPayments, InstallmentFilter.OVERDUE, nowMs)
    return InstallmentDashboardAlert(
        dueTodayCount = todayEntries.size,
        dueTodayAmount = todayEntries.sumOf { it.installment.remainingAmount },
        overdueCount = overdueEntries.size,
        overdueAmount = overdueEntries.sumOf { it.installment.remainingAmount }
    )
}

fun buildInstallmentReminderWhatsappText(
    clientName: String,
    installmentNumber: Int,
    totalInstallments: Int,
    dueAtMs: Long,
    amount: Double,
    storeName: String,
    template: String = DEFAULT_INSTALLMENT_REMINDER_TEMPLATE,
    bankAlias: String = ""
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val firstName = extractAttendantFirstName(clientName, fallback = "ahí")
    val base = template.trim().ifBlank { DEFAULT_INSTALLMENT_REMINDER_TEMPLATE }
    val aliasSnippet = if (bankAlias.trim().isNotBlank()) "Alias para transferir: *${bankAlias.trim()}*. " else ""
    return base
        .replace("{cliente}", firstName)
        .replace("{cuota}", installmentNumber.toString())
        .replace("{total}", totalInstallments.toString())
        .replace("{fecha}", formatShortDate(dueAtMs))
        .replace("{monto}", formatCurrency(amount))
        .replace("{tienda}", cleanStore)
        .replace("{alias}", aliasSnippet)
        .replace("  ", " ")
        .trim()
}

fun buildInstallmentReminderWhatsappUrl(
    rawPhone: String,
    clientName: String,
    installmentNumber: Int,
    totalInstallments: Int,
    dueAtMs: Long,
    amount: Double,
    storeName: String,
    template: String = DEFAULT_INSTALLMENT_REMINDER_TEMPLATE,
    bankAlias: String = ""
): String {
    val text = buildInstallmentReminderWhatsappText(
        clientName = clientName,
        installmentNumber = installmentNumber,
        totalInstallments = totalInstallments,
        dueAtMs = dueAtMs,
        amount = amount,
        storeName = storeName,
        template = template,
        bankAlias = bankAlias
    )
    val encoded = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
    val digits = sanitizeWhatsappNumber(rawPhone)
    return if (hasValidWhatsappNumber(digits)) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
}
