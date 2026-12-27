package com.example

import com.example.data.model.ClosingPeriod
import com.example.data.model.GIFT_CARD_CODE_LENGTH
import com.example.data.model.GiftCardRecord
import com.example.data.model.GiftCardRedemptionCheck
import com.example.data.model.GiftCardStatus
import com.example.data.model.InstallmentFrequency
import com.example.data.model.InstallmentStatus
import com.example.data.model.KazitaReturnResolution
import com.example.data.model.KazitaSale
import com.example.data.model.PaymentAdjustmentType
import com.example.data.model.PaymentMethodRule
import com.example.data.model.PaymentMethodsSettings
import com.example.data.model.ReceiptBankInfoVisibility
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentRecord
import com.example.data.model.SaleReceiptLine
import com.example.data.model.StorePaymentInfo
import com.example.data.model.buildInstallmentPlan
import com.example.data.model.buildInstallmentReminderWhatsappText
import com.example.data.model.buildPublicPaymentBenefits
import com.example.data.model.buildSaleReceiptWhatsappText
import com.example.data.model.computeDailyClosingSummary
import com.example.data.model.computePaymentAdjustment
import com.example.data.model.computeSaleReturnOrExchange
import com.example.data.model.evaluateSaleInstallments
import com.example.data.model.generateGiftCardCode
import com.example.data.model.normalizeGiftCardCode
import com.example.data.model.prorateLineAdjustments
import com.example.data.model.shouldShowBankInfoOnReceipt
import com.example.data.model.validateGiftCardRedemption
import com.example.data.model.validatePaymentMethodsSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentMethodsAndExtrasTest {

    @Test
    fun paymentAdjustment_discountSurchargeMinPurchaseAndStacking() {
        val cashDiscount = PaymentMethodRule(
            id = "EFECTIVO",
            name = "Efectivo",
            baseMethodRaw = SalePaymentMethod.EFECTIVO.name,
            enabled = true,
            adjustmentTypeRaw = PaymentAdjustmentType.DISCOUNT.name,
            percent = 10.0,
            minPurchase = 5_000.0,
            stackableWithPromos = false
        )
        assertEquals(-1_000.0, computePaymentAdjustment(10_000.0, cashDiscount, hasPromosOrCodeApplied = false), 0.001)
        // Below minPurchase -> 0
        assertEquals(0.0, computePaymentAdjustment(4_000.0, cashDiscount, hasPromosOrCodeApplied = false), 0.001)
        // Not stackable with promos/codes -> 0
        assertEquals(0.0, computePaymentAdjustment(10_000.0, cashDiscount, hasPromosOrCodeApplied = true), 0.001)

        val creditSurcharge = PaymentMethodRule(
            id = "CREDITO",
            name = "Crédito",
            baseMethodRaw = SalePaymentMethod.TARJETA.name,
            enabled = true,
            adjustmentTypeRaw = PaymentAdjustmentType.SURCHARGE.name,
            percent = 15.0,
            stackableWithPromos = true
        )
        assertEquals(1_500.0, computePaymentAdjustment(10_000.0, creditSurcharge, hasPromosOrCodeApplied = true), 0.001)

        // Whole-peso rounding
        val rounded = computePaymentAdjustment(333.0, cashDiscount.copy(minPurchase = 0.0), hasPromosOrCodeApplied = false)
        assertEquals(-33.0, rounded, 0.001)
    }

    @Test
    fun prorateLineAdjustments_sumsExactlyToTotalAdjustment() {
        val bases = listOf(1_000.0, 1_000.0, 1_000.0)
        val adj = prorateLineAdjustments(bases, -100.0)
        assertEquals(3, adj.size)
        assertEquals(-100.0, adj.sum(), 0.001)

        val surchargeAdj = prorateLineAdjustments(listOf(2_500.0, 7_500.0), 1_001.0)
        assertEquals(1_001.0, surchargeAdj.sum(), 0.001)
    }

    @Test
    fun returnWithPaymentAdjustment_refundsExactNetLinePaidAmount() {
        val sale = KazitaSale(
            id = "sale_adj_1",
            storeId = "s1",
            lineItems = listOf(
                SaleReceiptLine(
                    productId = "p1",
                    productName = "Remera",
                    quantity = 2,
                    unitPrice = 5_000.0,
                    subtotal = 10_000.0,
                    lineAdjustment = -1_000.0
                ),
                SaleReceiptLine(
                    productId = "p2",
                    productName = "Gorra",
                    quantity = 1,
                    unitPrice = 5_000.0,
                    subtotal = 5_000.0,
                    lineAdjustment = -500.0
                )
            ),
            totalAmount = 13_500.0,
            amountPaid = 13_500.0,
            balancePending = 0.0,
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            paymentMethodId = "EFECTIVO",
            paymentMethodLabel = "Efectivo",
            paymentAdjustment = -1_500.0
        )
        val calc = computeSaleReturnOrExchange(
            sale = sale,
            products = emptyList(),
            returnedQtyByLineIndex = mapOf(0 to 1),
            returnToStockByLineIndex = mapOf(0 to true),
            resolution = KazitaReturnResolution.REEMBOLSO
        )
        // Returning 1 of 2 shirts -> half of (10000 - 1000) = 4500
        assertEquals(4_500.0, calc.totalReturnedAmount, 0.01)
        assertEquals(4_500.0, calc.cashRefundAmount, 0.01)
    }

    @Test
    fun closingSummary_separatesPaymentDiscountsAndSurcharges() {
        val now = 1_700_000_000_000L
        val s1 = KazitaSale(
            id = "s1",
            storeId = "st1",
            totalAmount = 9_000.0,
            amountPaid = 9_000.0,
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            paymentAdjustment = -1_000.0,
            createdAtMs = now - 1_000L
        )
        val s2 = KazitaSale(
            id = "s2",
            storeId = "st1",
            totalAmount = 11_500.0,
            amountPaid = 11_500.0,
            paymentMethodRaw = SalePaymentMethod.TARJETA.name,
            paymentAdjustment = 1_500.0,
            createdAtMs = now - 500L
        )
        val closing = computeDailyClosingSummary(
            period = ClosingPeriod.TODAY,
            allStoreSales = listOf(s1, s2),
            allStoreProducts = emptyList(),
            isSellerOnly = false,
            currentUserEmail = "owner@kazita.app",
            nowMs = now
        )
        assertEquals(1_000.0, closing.paymentMethodDiscountsTotal, 0.01)
        assertEquals(1_500.0, closing.paymentMethodSurchargesTotal, 0.01)
    }

    @Test
    fun receiptBankInfoVisibility_andWhatsappReceiptText() {
        val payInfo = StorePaymentInfo(
            storeId = "st1",
            alias = "mi.tienda.mp",
            holderName = "Ana Perez",
            bankName = "Mercado Pago",
            cbuCvu = "0000003100012345678901"
        )
        assertTrue(shouldShowBankInfoOnReceipt(ReceiptBankInfoVisibility.ALWAYS, 0.0, payInfo))
        assertFalse(shouldShowBankInfoOnReceipt(ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING, 0.0, payInfo))
        assertTrue(shouldShowBankInfoOnReceipt(ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING, 2_500.0, payInfo))
        assertFalse(shouldShowBankInfoOnReceipt(ReceiptBankInfoVisibility.NEVER, 2_500.0, payInfo))

        val sale = KazitaSale(
            id = "s_wa",
            storeId = "st1",
            itemsSummary = "1x Jean",
            totalAmount = 9_000.0,
            amountPaid = 4_000.0,
            balancePending = 5_000.0,
            paymentMethodRaw = SalePaymentMethod.EFECTIVO.name,
            paymentMethodLabel = "Efectivo",
            paymentAdjustment = -1_000.0
        )
        val text = buildSaleReceiptWhatsappText(
            sale = sale,
            storeName = "Kazita Demo",
            paymentInfo = payInfo,
            bankInfoVisibility = ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING
        )
        assertTrue(text.contains("mi.tienda.mp"))
        assertTrue(text.contains("Ana Perez"))
        assertTrue(text.contains("Descuento por efectivo"))
    }

    @Test
    fun paymentMethodsValidation_andPublicBenefitsLimit() {
        val invalidPct = PaymentMethodsSettings(
            storeId = "st1",
            methods = listOf(PaymentMethodRule(id = "EF", name = "Ef", percent = 60.0))
        )
        assertNotNull(validatePaymentMethodsSettings(invalidPct))

        val validRules = (1..8).map { i ->
            PaymentMethodRule(
                id = "M$i",
                name = "Medio $i",
                enabled = true,
                adjustmentTypeRaw = PaymentAdjustmentType.DISCOUNT.name,
                percent = 5.0
            )
        }
        val settings = PaymentMethodsSettings(storeId = "st1", methods = validRules)
        assertNull(validatePaymentMethodsSettings(settings))
        val publicBenefits = buildPublicPaymentBenefits(settings)
        assertEquals(6, publicBenefits.size)
    }

    @Test
    fun installments_splitEqualToBalance_paymentOrder_andAliasReminder() {
        val now = 1_700_000_000_000L
        val plan = buildInstallmentPlan(
            saleBalance = 10_000.0,
            count = 3,
            firstDueAtMs = now - 86_400_000L, // overdue first installment
            frequency = InstallmentFrequency.MONTHLY,
            downPayment = 0.0,
            surchargeAmount = 0.0,
            createdBy = "owner@kazita.app",
            createdAtMs = now
        )
        val items = plan.items
        assertEquals(10_000.0, items.sumOf { it.amount }, 0.001)

        val sale = KazitaSale(
            id = "s_inst",
            storeId = "st1",
            totalAmount = 10_000.0,
            amountPaid = items[0].amount,
            balancePending = 10_000.0 - items[0].amount,
            installmentPlan = plan
        )
        val payments = listOf(
            SalePaymentRecord(
                id = "pay1",
                storeId = "st1",
                saleId = "s_inst",
                amount = items[0].amount,
                createdAtMs = now
            )
        )
        val evals = evaluateSaleInstallments(sale, payments, nowMs = now)
        assertEquals(InstallmentStatus.PAID, evals[0].status)
        assertEquals(InstallmentStatus.PENDING, evals[1].status)

        val reminder = buildInstallmentReminderWhatsappText(
            clientName = "Carla",
            installmentNumber = evals[1].item.number,
            totalInstallments = 3,
            dueAtMs = evals[1].item.dueAtMs,
            amount = evals[1].remainingAmount,
            storeName = "Mi Local",
            bankAlias = "mi.local.alias"
        )
        assertTrue(reminder.contains("mi.local.alias"))
        assertTrue(reminder.contains("Carla"))
    }

    @Test
    fun giftCardValidation_checksCodeStatusBalanceExpiryAndOffline() {
        val now = 1_700_000_000_000L
        val generated = generateGiftCardCode()
        assertEquals(GIFT_CARD_CODE_LENGTH, generated.length)
        assertEquals("ABCD1234EF", normalizeGiftCardCode("  ab-cd 1234 ef!! "))

        val activeCard = GiftCardRecord(
            code = "ABCDEFGHJK",
            storeId = "st1",
            amount = 10_000.0,
            balance = 6_000.0,
            expiresAtMs = now + 86_400_000L,
            statusRaw = GiftCardStatus.ACTIVE.name
        )
        assertTrue(
            validateGiftCardRedemption(activeCard, saleTotal = 4_000.0, nowMs = now, isOnline = true)
                is GiftCardRedemptionCheck.Valid
        )
        assertTrue(
            validateGiftCardRedemption(activeCard, saleTotal = 4_000.0, nowMs = now, isOnline = false)
                is GiftCardRedemptionCheck.Invalid
        )
        val expiredCard = activeCard.copy(expiresAtMs = now - 1_000L)
        assertTrue(
            validateGiftCardRedemption(expiredCard, saleTotal = 4_000.0, nowMs = now, isOnline = true)
                is GiftCardRedemptionCheck.Invalid
        )
        val voidedCard = activeCard.copy(statusRaw = GiftCardStatus.VOIDED.name)
        assertTrue(
            validateGiftCardRedemption(voidedCard, saleTotal = 4_000.0, nowMs = now, isOnline = true)
                is GiftCardRedemptionCheck.Invalid
        )
        val emptyCard = activeCard.copy(balance = 0.0, statusRaw = GiftCardStatus.USED.name)
        assertTrue(
            validateGiftCardRedemption(emptyCard, saleTotal = 4_000.0, nowMs = now, isOnline = true)
                is GiftCardRedemptionCheck.Invalid
        )
    }
}
