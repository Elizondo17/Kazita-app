package com.example

import com.example.data.model.CartLineItem
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaPromotion
import com.example.data.model.MAX_PRODUCT_VARIANTS
import com.example.data.model.ProductImportField
import com.example.data.model.ProductImportMode
import com.example.data.model.ProductVariant
import com.example.data.model.ProductVariantMath
import com.example.data.model.PromotionType
import com.example.data.model.PublicCatalogVariantItem
import com.example.data.model.VariantAttributeDef
import com.example.data.model.autoMapImportColumns
import com.example.data.model.buildImportTemplateCsv
import com.example.data.model.buildProductImportChunks
import com.example.data.model.evaluateCartPricing
import com.example.data.model.evaluateProductImportPreview
import com.example.data.model.parseCsvImportBytes
import com.example.data.model.parseWhatsappCatalogOrder
import com.example.data.model.ProductImportPreparedItem
import com.example.data.model.ImportRowAction
import com.example.data.model.ImportRowSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductVariantsTest {

    @Test
    fun generateCombinations_enforcesMax60AndPreservesExisting() {
        val sizes = (1..10).map { "T$it" }
        val colors = (1..8).map { "C$it" }
        val attrs = listOf(VariantAttributeDef("Talle", sizes), VariantAttributeDef("Color", colors))

        val firstPass = ProductVariantMath.generateCombinations(
            productId = "prod_1",
            storeId = "store_1",
            attributes = attrs
        )
        assertEquals(MAX_PRODUCT_VARIANTS, firstPass.size)

        val existing = listOf(
            firstPass.first().copy(stock = 9, priceOverride = 21000.0)
        )
        val secondPass = ProductVariantMath.generateCombinations(
            productId = "prod_1",
            storeId = "store_1",
            attributes = attrs,
            existing = existing
        )
        assertEquals(MAX_PRODUCT_VARIANTS, secondPass.size)
        assertEquals(9, secondPass.first().stock)
        assertEquals(21000.0, secondPass.first().priceOverride ?: 0.0, 0.001)
    }

    @Test
    fun stockSum_andConvertStockToVariant_workAccurately() {
        val attrs = listOf(
            VariantAttributeDef("Talle", listOf("S", "M", "L")),
            VariantAttributeDef("Color", listOf("Negro"))
        )
        val combos = ProductVariantMath.generateCombinations("p1", "s1", attrs)
        assertEquals(3, combos.size)

        val converted = ProductVariantMath.convertStockToVariant(
            variants = combos,
            targetVariantId = combos[1].id,
            currentProductStock = 14
        )
        assertEquals(0, converted[0].stock)
        assertEquals(14, converted[1].stock)
        assertEquals(0, converted[2].stock)
        assertEquals(14, ProductVariantMath.computeTotalStock(converted))

        val adjusted = listOf(
            converted[0].copy(stock = 3),
            converted[1].copy(stock = 10),
            converted[2].copy(stock = 2, deleted = true)
        )
        assertEquals(13, ProductVariantMath.computeTotalStock(adjusted))
        assertEquals(2, ProductVariantMath.activeVariantCount(adjusted))
    }

    @Test
    fun mixedVariants_countTowardSameProduct2x1Promotion() {
        val prod = KazitaProduct(
            id = "prod_remera",
            storeId = "store_1",
            name = "Remera Oversize",
            salePrice = 10000.0,
            stock = 10,
            hasVariants = true,
            variantAttributes = listOf(VariantAttributeDef("Talle", listOf("M", "L")))
        )
        val promo = KazitaPromotion(
            id = "promo_2x1",
            storeId = "store_1",
            name = "2x1 Remeras",
            typeRaw = PromotionType.BUY_X_PAY_Y.name,
            buyQuantity = 2,
            payQuantity = 1,
            productIds = listOf("prod_remera"),
            active = true
        )
        val lines = listOf(
            CartLineItem(product = prod, quantity = 1, variantId = "v_m", variantLabel = "Negro · M"),
            CartLineItem(product = prod, quantity = 1, variantId = "v_l", variantLabel = "Negro · L")
        )
        val eval = evaluateCartPricing(lines, listOf(promo), nowMs = System.currentTimeMillis())
        assertEquals(20000.0, eval.prePromoSubtotal, 0.01)
        assertEquals(10000.0, eval.promoDiscountTotal, 0.01)
        assertEquals(10000.0, eval.finalTotal, 0.01)
    }

    @Test
    fun compactPublicVariantMap_roundTripsPriceAndPhoto() {
        val item = PublicCatalogVariantItem(
            id = "v_negro_m",
            attrs = linkedMapOf("Color" to "Negro", "Talle" to "M"),
            label = "Negro · M",
            stock = 7,
            priceOverride = 22500.0,
            photoUrl = "https://example.com/remera-negra.jpg"
        )
        val compact = ProductVariantMath.buildPublicVariantMap(item)
        assertEquals("v_negro_m", compact["id"])
        assertEquals("Negro · M", compact["l"])
        assertEquals(7, compact["s"])
        assertEquals(22500.0, compact["p"])
        assertEquals("https://example.com/remera-negra.jpg", compact["ph"])

        val parsed = ProductVariantMath.parsePublicVariantMap(compact)
        assertNotNull(parsed)
        assertEquals(item.id, parsed!!.id)
        assertEquals(item.attrs, parsed.attrs)
        assertEquals(item.label, parsed.label)
        assertEquals(item.stock, parsed.stock)
        assertEquals(item.priceOverride, parsed.priceOverride)
        assertEquals(item.photoUrl, parsed.photoUrl)
    }

    @Test
    fun whatsappRefToken_parsesProductAndVariantIds() {
        val token = ProductVariantMath.buildRefToken("prod_remera", "v_negro_m", 3)
        assertEquals("prod_remera:v_negro_m×3", token)

        val (pid, vid) = ProductVariantMath.parseRefTokenWithVariant("prod_remera:v_negro_m")
        assertEquals("prod_remera", pid)
        assertEquals("v_negro_m", vid)

        val (plainPid, plainVid) = ProductVariantMath.parseRefTokenWithVariant("prod_gorra")
        assertEquals("prod_gorra", plainPid)
        assertEquals("", plainVid)

        val products = listOf(
            KazitaProduct(id = "prod_remera", name = "Remera Oversize", salePrice = 18500.0, stock = 10, hasVariants = true),
            KazitaProduct(id = "prod_gorra", name = "Gorra Clásica", salePrice = 12500.0, stock = 5)
        )
        val orderMsg = """
            Hola! Quiero hacer este pedido en Kazita:
            • 2x Remera Oversize (Negro · M)
            • 1x Gorra Clásica
            Ref: K1·MODA·prod_remera:v_negro_m×2·prod_gorra×1
        """.trimIndent()
        val parsed = parseWhatsappCatalogOrder(
            rawText = orderMsg,
            products = products,
            clients = emptyList(),
            discountCodes = emptyList()
        )
        assertEquals(2, parsed.lines.size)
        assertEquals("prod_remera", parsed.lines[0].matchedProductId)
        assertEquals("v_negro_m", parsed.lines[0].variantId)
        assertEquals(2, parsed.lines[0].parsedQty)
        assertEquals("prod_gorra", parsed.lines[1].matchedProductId)
        assertEquals("", parsed.lines[1].variantId)
        assertEquals(1, parsed.lines[1].parsedQty)
    }

    @Test
    fun csvImport_autoMapsAndGroupsVariantRowsWithoutDuplicateWarning() {
        val templateCsv = buildImportTemplateCsv()
        val workbook = parseCsvImportBytes(templateCsv, "plantilla.csv").getOrThrow()
        val sheet = workbook.sheets.first()
        val mapping = autoMapImportColumns(sheet.headers)

        assertEquals(ProductImportField.SIZE, mapping[9])
        assertEquals(ProductImportField.COLOR, mapping[10])

        val preview = evaluateProductImportPreview(
            sheet = sheet,
            columnMapping = mapping,
            mode = ProductImportMode.CREATE_AND_UPDATE,
            existingProducts = listOf(
                KazitaProduct(id = "cat_seed_1", name = "Seed Ind", category = "Indumentaria"),
                KazitaProduct(id = "cat_seed_2", name = "Seed Acc", category = "Accesorios")
            ),
            callerIsOwner = true
        )
        assertEquals(5, preview.rows.size)
        assertEquals(0, preview.errorCount)
        assertEquals(0, preview.warningCount)
        assertEquals(ImportRowSeverity.VALID, preview.rows[0].severity)
        assertEquals(ImportRowAction.CREATE, preview.rows[0].action)
        assertEquals("M", preview.rows[0].parsed.size)
        assertEquals("Negro", preview.rows[0].parsed.color)
        assertEquals("L", preview.rows[1].parsed.size)
        assertEquals("Blanco", preview.rows[2].parsed.color)
        assertEquals("", preview.rows[3].parsed.size)
        assertTrue(preview.rows[0].statusMessage.contains("agrupa"))

        val variantProd = KazitaProduct(
            id = "p_rem",
            name = "Remera",
            hasVariants = true,
            variantCount = 2
        )
        val chunks = buildProductImportChunks(
            listOf(
                ProductImportPreparedItem(
                    rowNumber = 2,
                    product = variantProd,
                    isNew = true,
                    updateStockAndPricesOnly = false,
                    variantAttributes = listOf(VariantAttributeDef("Talle", listOf("M", "L"))),
                    variants = listOf(
                        ProductVariant(id = "v_m", attrs = mapOf("Talle" to "M"), stock = 5),
                        ProductVariant(id = "v_l", attrs = mapOf("Talle" to "L"), stock = 4, unitCostOverride = 9500.0)
                    )
                )
            )
        )
        assertEquals(1, chunks.size)
        assertEquals(5, chunks.first().estimatedOps) // 2 parent + 1 v_m + 2 v_l (with private cost)
    }

    @Test
    fun colorHexAndOutOfStockAlerts_workCorrectly() {
        assertEquals("#18181B", ProductVariantMath.resolveVariantColorHex("Negro"))
        assertEquals("#DC2626", ProductVariantMath.resolveVariantColorHex("rojo intenso"))
        assertNull(ProductVariantMath.resolveVariantColorHex("Estampado Galaxia"))

        val prod = KazitaProduct(
            id = "p1",
            storeId = "s1",
            name = "Buzo",
            stock = 4,
            active = true,
            deleted = false,
            hasVariants = true,
            variantAttributes = listOf(VariantAttributeDef("Talle", listOf("S", "M")))
        )
        val variants = mapOf(
            "p1" to listOf(
                ProductVariant(id = "v_s", productId = "p1", label = "S", stock = 0, visible = true),
                ProductVariant(id = "v_m", productId = "p1", label = "M", stock = 4, visible = true),
                ProductVariant(id = "v_hid", productId = "p1", label = "XS", stock = 0, visible = false),
                ProductVariant(id = "v_del", productId = "p1", label = "XL", stock = 0, visible = true, deleted = true)
            )
        )
        val alerts = ProductVariantMath.findOutOfStockVariantAlerts(listOf(prod), variants)
        assertEquals(1, alerts.size)
        assertEquals("v_s", alerts.first().variantId)
        assertFalse(alerts.any { it.variantId == "v_hid" || it.variantId == "v_del" })
    }
}
