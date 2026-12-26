package com.example

import com.example.data.model.GIFT_CARD_ALPHABET
import com.example.data.model.GIFT_CARD_CODE_LENGTH
import com.example.data.model.GIFT_CARD_SALE_SOURCE
import com.example.data.model.GiftCardRecord
import com.example.data.model.GiftCardRedemptionCheck
import com.example.data.model.GiftCardStatus
import com.example.data.model.InstallmentFilter
import com.example.data.model.InstallmentFrequency
import com.example.data.model.InstallmentStatus
import com.example.data.model.ClosingPeriod
import com.example.data.model.KazitaReturnResolution
import com.example.data.model.KazitaSale
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentRecord
import com.example.data.model.SalePaymentStatus
import com.example.data.model.SaleReceiptLine
import com.example.data.model.StorePaymentInfo
import com.example.data.model.buildInstallmentPlan
import com.example.data.model.buildInstallmentReminderWhatsappText
import com.example.data.model.computeDailyClosingSummary
import com.example.data.model.computeInstallmentDashboardAlert
import com.example.data.model.computeSaleReturnOrExchange
import com.example.data.model.computeStoreInstallmentEntries
import com.example.data.model.effectiveGiftCardStatus
import com.example.data.model.evaluateInstallmentStatuses
import com.example.data.model.generateGiftCardCode
import com.example.data.model.nextUnpaidInstallment
import com.example.data.model.validateGiftCardRedemption
import com.example.data.model.validateInstallmentPlan
import com.example.data.model.validateStorePaymentInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class InstallmentsQuickPayGiftCardsTest {

    private fun epochFor(year: Int, monthZeroBased: Int, day: Int, hour: Int = 12): Long =
        Calendar.getInstance().apply {
            set(year, monthZeroBased, day, hour, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun installmentPlan_splitsExactTotalWithNoRoundingDrift() {
        val firstDue = epochFor(2026, Calendar.JANUARY, 15)
        val plan = buildInstallmentPlan(
            saleBalance = 10000.0,
            count = 3,
            firstDueAtMs = firstDue,
            frequency = InstallmentFrequency.MONTHLY,
            downPayment = 0.0,
            surchargeAmount = 0.0
        )
        assertEquals(3, plan.count)
        assertEquals(3, plan.items.size)
        assertEquals(10000.0, plan.totalScheduledAmount, 0.001)
        assertTrue(plan.items[1].dueAtMs > plan.items[0].dueAtMs)
        assertTrue(plan.items[2].dueAtMs > plan.items[1].dueAtMs)
        assertNull(validateInstallmentPlan(plan, expectedBalance = 10000.0))
    }

    @Test
    fun installmentPlan_appliesDownPaymentAndManualSurcharge() {
        val firstDue = epochFor(2026, Calendar.FEBRUARY, 1)
        val plan = buildInstallmentPlan(
            saleBalance = 20000.0,
            count = 4,
            firstDueAtMs = firstDue,
            frequency = InstallmentFrequency.BIWEEKLY,
            downPayment = 4000.0,
            surchargeAmount = 1000.0
        )
        assertEquals(17000.0, plan.totalScheduledAmount, 0.001)
        assertNull(validateInstallmentPlan(plan, expectedBalance = 16000.0))
    }

    @Test
    fun installmentPlan_validationRejectsBadSumOrCount() {
        val firstDue = epochFor(2026, Calendar.MARCH, 1)
        val plan = buildInstallmentPlan(
            saleBalance = 10000.0,
            count = 2,
            firstDueAtMs = firstDue,
            frequency = InstallmentFrequency.WEEKLY
        )
        assertNotNull(validateInstallmentPlan(plan, expectedBalance = 12000.0))
        val badOrder = plan.copy(
            items = listOf(plan.items[0], plan.items[1].copy(dueAtMs = plan.items[0].dueAtMs - 1000))
        )
        assertNotNull(validateInstallmentPlan(badOrder, expectedBalance = 10000.0))
    }

    @Test
    fun evaluateInstallmentStatuses_appliesChronologicalPaymentsAndIgnoresVoids() {
        val day1 = epochFor(2026, Calendar.JANUARY, 10)
        val plan = buildInstallmentPlan(
            saleBalance = 9000.0,
            count = 3,
            firstDueAtMs = day1,
            frequency = InstallmentFrequency.MONTHLY
        )
        val payments = listOf(
            SalePaymentRecord(id = "p1", saleId = "s1", amount = 3000.0, entryType = "PAYMENT", createdAtMs = day1 - 1000),
            SalePaymentRecord(id = "p2", saleId = "s1", amount = 1000.0, entryType = "PAYMENT", createdAtMs = day1),
            SalePaymentRecord(id = "p3", saleId = "s1", amount = 2000.0, entryType = "PAYMENT", createdAtMs = day1 + 1000),
            SalePaymentRecord(id = "v3", saleId = "s1", amount = 2000.0, entryType = "VOID", voidedPaymentId = "p3", createdAtMs = day1 + 2000)
        )
        // Evaluating on Jan 20: cuota 1 (Jan 10) PAID, cuota 2 (Feb 10) PARTIAL ($1000/$3000), cuota 3 PENDING
        val nowMid = epochFor(2026, Calendar.JANUARY, 20)
        val eval = evaluateInstallmentStatuses(plan, payments, nowMs = nowMid)
        assertEquals(InstallmentStatus.PAID, eval[0].status)
        assertEquals(InstallmentStatus.PARTIAL, eval[1].status)
        assertEquals(2000.0, eval[1].remainingAmount, 0.01)
        assertEquals(InstallmentStatus.PENDING, eval[2].status)

        // Evaluating on Feb 20: cuota 2 is now OVERDUE
        val nowLate = epochFor(2026, Calendar.FEBRUARY, 20)
        val evalLate = evaluateInstallmentStatuses(plan, payments, nowMs = nowLate)
        assertEquals(InstallmentStatus.OVERDUE, evalLate[1].status)
    }

    @Test
    fun installmentDashboardAlert_andReminderMessage_workProperly() {
        val today = epochFor(2026, Calendar.APRIL, 10)
        val past = epochFor(2026, Calendar.APRIL, 1)
        val overduePlan = buildInstallmentPlan(10000.0, 2, past, InstallmentFrequency.MONTHLY)
        val todayPlan = buildInstallmentPlan(6000.0, 2, today, InstallmentFrequency.MONTHLY)

        val sale1 = KazitaSale(
            id = "s_overdue",
            storeId = "st1",
            clientName = "Ana Pérez",
            totalAmount = 10000.0,
            amountPaid = 0.0,
            balancePending = 10000.0,
            paymentStatusRaw = SalePaymentStatus.PENDIENTE.name,
            installmentPlan = overduePlan
        )
        val sale2 = KazitaSale(
            id = "s_today",
            storeId = "st1",
            clientName = "Luis Gómez",
            totalAmount = 6000.0,
            amountPaid = 0.0,
            balancePending = 6000.0,
            paymentStatusRaw = SalePaymentStatus.PENDIENTE.name,
            installmentPlan = todayPlan
        )
        val alert = computeInstallmentDashboardAlert(listOf(sale1, sale2), emptyList(), nowMs = today)
        assertEquals(1, alert.overdueCount)
        assertEquals(5000.0, alert.overdueAmount, 0.01)
        assertEquals(1, alert.dueTodayCount)
        assertEquals(3000.0, alert.dueTodayAmount, 0.01)

        val next = nextUnpaidInstallment(sale2, emptyList(), nowMs = today)
        assertNotNull(next)
        assertEquals(3000.0, next!!.remainingAmount, 0.01)

        val entries = computeStoreInstallmentEntries(listOf(sale1, sale2), emptyList(), InstallmentFilter.TODAY, nowMs = today)
        assertEquals(1, entries.size)
        assertEquals("s_today", entries.first().sale.id)

        val msg = buildInstallmentReminderWhatsappText(
            clientName = "Ana Pérez",
            installmentNumber = 1,
            totalInstallments = 2,
            dueAtMs = past,
            amount = 5000.0,
            storeName = "Kazita Demo"
        )
        assertTrue(msg.contains("Ana"))
        assertTrue(msg.contains("1"))
        assertTrue(msg.contains("2"))
        assertTrue(msg.contains("Kazita Demo"))
    }

    @Test
    fun quickPay_validatesMercadoPagoLinkHttps() {
        val bad = StorePaymentInfo(storeId = "st1", mercadoPagoLink = "http://insecure.example")
        assertNotNull(validateStorePaymentInfo(bad))

        val ok = StorePaymentInfo(storeId = "st1", alias = "mi.tienda.mp", mercadoPagoLink = "https://mpago.la/abc123")
        assertNull(validateStorePaymentInfo(ok))
        assertTrue(ok.hasAnyPaymentData())
    }

    @Test
    fun giftCardCode_usesUnambiguous10CharAlphabet() {
        repeat(25) {
            val code = generateGiftCardCode()
            assertEquals(GIFT_CARD_CODE_LENGTH, code.length)
            assertTrue(code.all { it in GIFT_CARD_ALPHABET })
            assertFalse(code.contains('0'))
            assertFalse(code.contains('O'))
            assertFalse(code.contains('1'))
            assertFalse(code.contains('I'))
            assertFalse(code.contains('L'))
        }
    }

    @Test
    fun giftCardRedemption_validatesOnlineBalanceExpiryAndVoid() {
        val now = epochFor(2026, Calendar.MAY, 1)
        val activeCard = GiftCardRecord(
            code = "9K4M2P7X8R",
            storeId = "st1",
            amount = 10000.0,
            balance = 10000.0,
            expiresAtMs = now + 86_400_000L * 30,
            statusRaw = GiftCardStatus.ACTIVE.name
        )

        // Offline blocked
        assertTrue(validateGiftCardRedemption(activeCard, 5000.0, now, isOnline = false) is GiftCardRedemptionCheck.Invalid)

        // Partial redeem leaves balance and ACTIVE
        val partial = validateGiftCardRedemption(activeCard, 4000.0, now, isOnline = true)
        assertTrue(partial is GiftCardRedemptionCheck.Valid)
        partial as GiftCardRedemptionCheck.Valid
        assertEquals(4000.0, partial.appliedAmount, 0.01)
        assertEquals(6000.0, partial.remainingBalance, 0.01)
        assertEquals(GiftCardStatus.ACTIVE, partial.nextStatus)

        // Full redeem > balance applies only balance and becomes USED
        val full = validateGiftCardRedemption(activeCard, 15000.0, now, isOnline = true)
        assertTrue(full is GiftCardRedemptionCheck.Valid)
        full as GiftCardRedemptionCheck.Valid
        assertEquals(10000.0, full.appliedAmount, 0.01)
        assertEquals(0.0, full.remainingBalance, 0.01)
        assertEquals(GiftCardStatus.USED, full.nextStatus)

        // Expired
        val expiredCard = activeCard.copy(expiresAtMs = now - 1000L)
        assertEquals(GiftCardStatus.EXPIRED, effectiveGiftCardStatus(expiredCard, now))
        assertTrue(validateGiftCardRedemption(expiredCard, 1000.0, now, isOnline = true) is GiftCardRedemptionCheck.Invalid)

        // Voided
        val voidedCard = activeCard.copy(statusRaw = GiftCardStatus.VOIDED.name)
        assertEquals(GiftCardStatus.VOIDED, effectiveGiftCardStatus(voidedCard, now))
        assertTrue(validateGiftCardRedemption(voidedCard, 1000.0, now, isOnline = true) is GiftCardRedemptionCheck.Invalid)
    }

    @Test
    fun dailyClosing_separatesGiftCardsSoldFromProductSales() {
        val now = System.currentTimeMillis()
        val productSale = KazitaSale(
            id = "s_prod",
            storeId = "st1",
            totalAmount = 12000.0,
            amountPaid = 12000.0,
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            paymentStatusRaw = SalePaymentStatus.PAGADA.name,
            giftCardCode = "9K4M2P7X8R",
            giftCardAppliedAmount = 5000.0,
            createdAtMs = now
        )
        val giftCardSale = KazitaSale(
            id = "sale_gc_1",
            storeId = "st1",
            totalAmount = 10000.0,
            amountPaid = 10000.0,
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            paymentStatusRaw = SalePaymentStatus.PAGADA.name,
            source = GIFT_CARD_SALE_SOURCE,
            sourceRef = "9K4M2P7X8R",
            createdAtMs = now
        )
        val summary = computeDailyClosingSummary(
            period = ClosingPeriod.TODAY,
            allStoreSales = listOf(productSale, giftCardSale),
            allStoreProducts = emptyList(),
            isSellerOnly = false,
            currentUserEmail = "owner@test.com",
            nowMs = now
        )
        assertEquals(1, summary.salesCount)
        assertEquals(12000.0, summary.totalSold, 0.01)
        assertEquals(1, summary.giftCardsSoldCount)
        assertEquals(10000.0, summary.giftCardsSoldTotal, 0.01)
        assertEquals(5000.0, summary.paymentMethodBreakdown[SalePaymentMethod.VALE] ?: 0.0, 0.01)
        assertEquals(17000.0, summary.paymentMethodBreakdown[SalePaymentMethod.EFECTIVO] ?: 0.0, 0.01)
    }

    @Test
    fun returnOfGiftCardPaidSale_neverRefundsCash() {
        val sale = KazitaSale(
            id = "s_gc_paid",
            storeId = "st1",
            lineItems = listOf(
                SaleReceiptLine(
                    productId = "p1",
                    productName = "Remera",
                    quantity = 1,
                    unitPrice = 8000.0,
                    subtotal = 8000.0
                )
            ),
            totalAmount = 8000.0,
            amountPaid = 8000.0,
            balancePending = 0.0,
            paymentMethodRaw = SalePaymentMethod.VALE.name,
            paymentStatusRaw = SalePaymentStatus.PAGADA.name,
            giftCardCode = "9K4M2P7X8R",
            giftCardAppliedAmount = 8000.0
        )
        val calc = computeSaleReturnOrExchange(
            sale = sale,
            products = emptyList(),
            returnedQtyByLineIndex = mapOf(0 to 1),
            returnToStockByLineIndex = mapOf(0 to true),
            resolution = KazitaReturnResolution.VALE
        )
        assertEquals(0.0, calc.cashRefundAmount, 0.001)
        assertEquals(8000.0, calc.giftCardRefundAmount, 0.01)

        val calcIfReembolso = computeSaleReturnOrExchange(
            sale = sale,
            products = emptyList(),
            returnedQtyByLineIndex = mapOf(0 to 1),
            returnToStockByLineIndex = mapOf(0 to true),
            resolution = KazitaReturnResolution.REEMBOLSO
        )
        assertEquals(0.0, calcIfReembolso.cashRefundAmount, 0.001)
        assertEquals(8000.0, calcIfReembolso.giftCardRefundAmount, 0.01)
    }
}
