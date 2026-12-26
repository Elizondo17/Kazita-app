package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.Normalizer
import java.util.Locale

const val MAX_PRODUCT_VARIANTS = 60
const val MAX_VARIANT_ATTRIBUTES = 3
const val MAX_VARIANT_VALUES_PER_ATTR = 20
const val MAX_VARIANT_ATTR_NAME_CHARS = 24
const val MAX_VARIANT_VALUE_CHARS = 24
const val MAX_VARIANT_LABEL_CHARS = 60

val DEFAULT_VARIANT_ATTR_NAMES = listOf("Talle", "Color")

data class VariantColorPreset(val name: String, val hex: String)

val VARIANT_LETTER_SIZE_PRESET = listOf("S", "M", "L", "XL", "XXL")
val VARIANT_NUMERIC_SIZE_PRESET = listOf("36", "38", "40", "42", "44", "46")
val VARIANT_UNIQUE_SIZE_PRESET = listOf("Único")

val VARIANT_COMMON_COLORS = listOf(
    VariantColorPreset("Negro", "#18181B"),
    VariantColorPreset("Blanco", "#F8FAFC"),
    VariantColorPreset("Gris", "#94A3B8"),
    VariantColorPreset("Rojo", "#DC2626"),
    VariantColorPreset("Azul", "#2563EB"),
    VariantColorPreset("Celeste", "#38BDF8"),
    VariantColorPreset("Verde", "#16A34A"),
    VariantColorPreset("Beige", "#D6C5A9"),
    VariantColorPreset("Marrón", "#78350F"),
    VariantColorPreset("Rosa", "#EC4899"),
    VariantColorPreset("Amarillo", "#EAB308"),
    VariantColorPreset("Bordo", "#7F1D1D")
)

@Keep
@IgnoreExtraProperties
data class VariantAttributeDef(
    val name: String = "",
    val values: List<String> = emptyList()
) {
    fun cleaned(): VariantAttributeDef = copy(
        name = name.trim().take(MAX_VARIANT_ATTR_NAME_CHARS),
        values = values.map { it.trim().take(MAX_VARIANT_VALUE_CHARS) }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .take(MAX_VARIANT_VALUES_PER_ATTR)
    )
}

@Keep
@IgnoreExtraProperties
data class ProductVariant(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val productId: String = "",
    val attrs: Map<String, String> = emptyMap(),
    val label: String = "",
    val stock: Int = 0,
    val minStock: Int? = null,
    val visible: Boolean = true,
    val priceOverride: Double? = null,
    val photoUrl: String = "",
    val unitCostOverride: Double? = null,
    val hasPrivateCostOverride: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = ""
) {
    fun effectivePrice(productSalePrice: Double): Double =
        priceOverride?.takeIf { it > 0.0 } ?: productSalePrice.coerceAtLeast(0.0)

    fun effectivePriceWithOffer(
        productSalePrice: Double,
        offer: ProductOffer?,
        nowMs: Long = System.currentTimeMillis()
    ): ProductEffectivePrice = resolveEffectivePriceForOffer(effectivePrice(productSalePrice), offer, nowMs)

    fun effectiveMinStock(productMinStock: Int): Int =
        (minStock ?: productMinStock).coerceAtLeast(0)

    fun effectivePhotoUrl(productPhotoUrl: String): String =
        photoUrl.trim().ifBlank { productPhotoUrl.trim() }

    fun effectiveUnitCost(productUnitCost: Double): Double =
        unitCostOverride?.takeIf { it >= 0.0 } ?: productUnitCost.coerceAtLeast(0.0)

    fun resolvedLabel(attrOrder: List<String> = emptyList()): String =
        label.trim().ifBlank { ProductVariantMath.formatVariantLabel(attrs, attrOrder) }

    fun isOutOfStock(): Boolean = !deleted && visible && stock <= 0

    fun isLowStock(productMinStock: Int): Boolean =
        !deleted && visible && stock in 1..effectiveMinStock(productMinStock)

    fun matchesSearch(query: String): Boolean {
        val q = ProductVariantMath.normalizeSearchToken(query)
        if (q.isEmpty()) return true
        val haystack = ProductVariantMath.normalizeSearchToken(
            (listOf(label) + attrs.values + attrs.keys).joinToString(" ")
        )
        return haystack.contains(q)
    }

    fun toPublicItem(): PublicCatalogVariantItem = PublicCatalogVariantItem(
        id = id,
        attrs = attrs,
        label = resolvedLabel(),
        stock = stock.coerceAtLeast(0),
        priceOverride = priceOverride?.takeIf { it > 0.0 },
        photoUrl = photoUrl.trim().takeIf { it.startsWith("https://") || it.startsWith("http://") }.orEmpty()
    )
}

@Keep
@IgnoreExtraProperties
data class PublicCatalogVariantItem(
    val id: String = "",
    val attrs: Map<String, String> = emptyMap(),
    val label: String = "",
    val stock: Int = 0,
    val priceOverride: Double? = null,
    val photoUrl: String = ""
)

data class VariantOutOfStockAlert(
    val productId: String,
    val productName: String,
    val variantId: String,
    val variantLabel: String,
    val stock: Int
)

data class ProductImportVariantRow(
    val size: String = "",
    val color: String = "",
    val variantLabel: String = "",
    val stock: Int = 0,
    val salePrice: Double? = null,
    val unitCost: Double? = null
)

object ProductVariantMath {
    private val NON_ALNUM_REGEX = Regex("[^a-z0-9]+")
    private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun normalizeSearchToken(raw: String): String {
        val decomposed = Normalizer.normalize(raw.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        return COMBINING_MARKS_REGEX.replace(decomposed, "").trim()
    }

    private fun slugPart(raw: String): String {
        val norm = normalizeSearchToken(raw)
        return NON_ALNUM_REGEX.replace(norm, "_").trim('_').take(16)
    }

    fun normalizeVariantId(attrs: Map<String, String>, attrOrder: List<String> = emptyList()): String {
        val orderedKeys = (attrOrder + attrs.keys.sortedBy { it.lowercase(Locale.ROOT) })
            .map { it.trim() }
            .filter { it.isNotEmpty() && attrs.containsKey(it) }
            .distinct()
        val slug = orderedKeys
            .mapNotNull { key -> attrs[key]?.let { slugPart(it) }?.takeIf { it.isNotEmpty() } }
            .joinToString("_")
            .take(54)
        return if (slug.isNotEmpty()) "v_$slug" else "v_default"
    }

    fun formatVariantLabel(attrs: Map<String, String>, attrOrder: List<String> = emptyList()): String {
        if (attrs.isEmpty()) return ""
        val keys = if (attrOrder.isNotEmpty()) {
            val preferred = attrOrder.filter { attrs.containsKey(it) }
            val extras = attrs.keys.filterNot { it in preferred }.sortedBy { it.lowercase(Locale.ROOT) }
            // Mostrar primero color y luego talle si existen ambos para lectura natural ("Negro · M")
            val colorKey = preferred.firstOrNull { it.equals("Color", ignoreCase = true) }
            val sizeKey = preferred.firstOrNull { it.equals("Talle", ignoreCase = true) }
            val rest = preferred.filterNot { it == colorKey || it == sizeKey } + extras
            listOfNotNull(colorKey, sizeKey) + rest
        } else {
            val colorKey = attrs.keys.firstOrNull { it.equals("Color", ignoreCase = true) }
            val sizeKey = attrs.keys.firstOrNull { it.equals("Talle", ignoreCase = true) }
            val rest = attrs.keys.filterNot { it == colorKey || it == sizeKey }.sortedBy { it.lowercase(Locale.ROOT) }
            listOfNotNull(colorKey, sizeKey) + rest
        }
        return keys.mapNotNull { attrs[it]?.trim()?.takeIf { v -> v.isNotEmpty() } }
            .joinToString(" · ")
            .take(MAX_VARIANT_LABEL_CHARS)
    }

    fun formatProductWithVariant(productName: String, variantLabel: String): String {
        val p = productName.trim()
        val v = variantLabel.trim()
        return if (v.isEmpty()) p else "$p · $v"
    }

    fun sanitizeAttributes(raw: List<VariantAttributeDef>): List<VariantAttributeDef> =
        raw.map { it.cleaned() }
            .filter { it.name.isNotEmpty() && it.values.isNotEmpty() }
            .distinctBy { it.name.lowercase(Locale.ROOT) }
            .take(MAX_VARIANT_ATTRIBUTES)

    fun attrComboKey(attrs: Map<String, String>): String =
        attrs.entries
            .sortedBy { it.key.trim().lowercase(Locale.ROOT) }
            .joinToString("|") { "${normalizeSearchToken(it.key)}=${normalizeSearchToken(it.value)}" }

    fun generateCombinations(
        productId: String,
        storeId: String,
        attributes: List<VariantAttributeDef>,
        existing: List<ProductVariant> = emptyList(),
        maxVariants: Int = MAX_PRODUCT_VARIANTS,
        nowMs: Long = System.currentTimeMillis()
    ): List<ProductVariant> {
        val cleanAttrs = sanitizeAttributes(attributes)
        if (cleanAttrs.isEmpty()) return emptyList()
        val attrOrder = cleanAttrs.map { it.name }
        val existingByKey = existing.associateBy { attrComboKey(it.attrs) }

        var combos: List<LinkedHashMap<String, String>> = listOf(linkedMapOf())
        for (attr in cleanAttrs) {
            val next = mutableListOf<LinkedHashMap<String, String>>()
            for (partial in combos) {
                for (value in attr.values) {
                    if (next.size >= maxVariants) break
                    val copy = LinkedHashMap(partial)
                    copy[attr.name] = value
                    next.add(copy)
                }
                if (next.size >= maxVariants) break
            }
            combos = next
        }

        val usedIds = mutableSetOf<String>()
        return combos.mapIndexed { idx, map ->
            val key = attrComboKey(map)
            val prev = existingByKey[key]
            val candidateId = prev?.id?.takeIf { it.isNotBlank() }
                ?: normalizeVariantId(map, attrOrder)
            val uniqueId = if (usedIds.add(candidateId)) {
                candidateId
            } else {
                var suffix = idx + 1
                while (!usedIds.add("${candidateId}_$suffix")) suffix++
                "${candidateId}_$suffix"
            }
            ProductVariant(
                id = uniqueId,
                storeId = storeId.ifBlank { prev?.storeId.orEmpty() },
                productId = productId.ifBlank { prev?.productId.orEmpty() },
                attrs = map,
                label = formatVariantLabel(map, attrOrder),
                stock = (prev?.stock ?: 0).coerceAtLeast(0),
                minStock = prev?.minStock,
                visible = prev?.visible ?: true,
                priceOverride = prev?.priceOverride?.takeIf { it > 0.0 },
                photoUrl = prev?.photoUrl.orEmpty(),
                unitCostOverride = prev?.unitCostOverride,
                hasPrivateCostOverride = prev?.hasPrivateCostOverride ?: false,
                updatedAtMs = nowMs,
                deleted = false
            )
        }
    }

    fun computeTotalStock(variants: List<ProductVariant>): Int =
        variants.filter { !it.deleted }.sumOf { it.stock.coerceAtLeast(0) }

    fun activeVariantCount(variants: List<ProductVariant>): Int =
        variants.count { !it.deleted }

    fun hasAnyAvailableVariant(variants: List<ProductVariant>): Boolean =
        variants.any { !it.deleted && it.visible && it.stock > 0 }

    fun convertStockToVariant(
        variants: List<ProductVariant>,
        targetVariantId: String,
        currentProductStock: Int
    ): List<ProductVariant> {
        val safeStock = currentProductStock.coerceAtLeast(0)
        return variants.map { v ->
            if (v.id == targetVariantId) {
                v.copy(stock = safeStock, visible = true)
            } else {
                v.copy(stock = 0)
            }
        }
    }

    fun applyBulkValues(
        variants: List<ProductVariant>,
        targetVariantIds: Set<String>,
        setStock: Int? = null,
        setPriceOverride: Double? = null,
        clearPriceOverride: Boolean = false,
        setMinStock: Int? = null,
        clearMinStock: Boolean = false,
        nowMs: Long = System.currentTimeMillis()
    ): List<ProductVariant> = variants.map { v ->
        if (v.id !in targetVariantIds) v
        else v.copy(
            stock = setStock?.coerceAtLeast(0) ?: v.stock,
            priceOverride = when {
                clearPriceOverride -> null
                setPriceOverride != null -> setPriceOverride.takeIf { it > 0.0 }
                else -> v.priceOverride
            },
            minStock = when {
                clearMinStock -> null
                setMinStock != null -> setMinStock.coerceAtLeast(0)
                else -> v.minStock
            },
            updatedAtMs = nowMs
        )
    }

    fun propagatePhotoToColor(
        variants: List<ProductVariant>,
        colorAttrName: String,
        colorValue: String,
        photoUrl: String,
        nowMs: Long = System.currentTimeMillis()
    ): List<ProductVariant> {
        val targetNorm = normalizeSearchToken(colorValue)
        return variants.map { v ->
            val vColor = v.attrs.entries.firstOrNull { it.key.equals(colorAttrName, ignoreCase = true) }?.value
            if (vColor != null && normalizeSearchToken(vColor) == targetNorm) {
                v.copy(photoUrl = photoUrl.trim(), updatedAtMs = nowMs)
            } else v
        }
    }

    fun findOutOfStockVariantAlerts(
        products: List<KazitaProduct>,
        variantsByProduct: Map<String, List<ProductVariant>>
    ): List<VariantOutOfStockAlert> {
        val alerts = mutableListOf<VariantOutOfStockAlert>()
        for (prod in products) {
            if (prod.deleted || !prod.active || !prod.hasVariants) continue
            val variants = variantsByProduct[prod.id].orEmpty()
            val attrOrder = prod.variantAttributes.map { it.name }
            variants.filter { !it.deleted && it.visible && it.stock <= 0 }
                .forEach { v ->
                    alerts.add(
                        VariantOutOfStockAlert(
                            productId = prod.id,
                            productName = prod.name,
                            variantId = v.id,
                            variantLabel = v.resolvedLabel(attrOrder),
                            stock = v.stock
                        )
                    )
                }
        }
        return alerts
    }

    fun resolveVariantColorHex(colorName: String): String? {
        val norm = normalizeSearchToken(colorName)
        if (norm.isEmpty()) return null
        return VARIANT_COMMON_COLORS.firstOrNull { normalizeSearchToken(it.name) == norm }?.hex
            ?: VARIANT_COMMON_COLORS.firstOrNull {
                val preset = normalizeSearchToken(it.name)
                norm.contains(preset) || preset.contains(norm)
            }?.hex
    }

    fun parseRefTokenWithVariant(rawId: String): Pair<String, String> {
        val clean = rawId.trim()
        val colonIdx = clean.indexOf(':')
        return if (colonIdx > 0 && colonIdx < clean.lastIndex) {
            clean.substring(0, colonIdx).trim() to clean.substring(colonIdx + 1).trim()
        } else {
            clean to ""
        }
    }

    fun buildRefToken(productId: String, variantId: String, quantity: Int): String {
        val safeQty = quantity.coerceAtLeast(1)
        return if (variantId.isNotBlank()) {
            "${productId.trim()}:${variantId.trim()}×$safeQty"
        } else {
            "${productId.trim()}×$safeQty"
        }
    }

    /**
     * Serializa una variante pública en formato compacto (`id`, `a`, `l`, `s`, opcional `p`, `ph`)
     * para cuidar el tamaño del documento único `public_catalog`.
     */
    fun buildPublicVariantMap(v: PublicCatalogVariantItem): Map<String, Any> = buildMap {
        put("id", v.id.trim().take(64))
        put("a", v.attrs.entries.take(MAX_VARIANT_ATTRIBUTES).associate { (k, vl) ->
            k.trim().take(MAX_VARIANT_ATTR_NAME_CHARS) to vl.trim().take(MAX_VARIANT_VALUE_CHARS)
        })
        put("l", v.label.trim().take(MAX_VARIANT_LABEL_CHARS))
        put("s", v.stock.coerceIn(0, 1_000_000))
        val p = v.priceOverride
        if (p != null && p > 0.0) {
            put("p", p)
        }
        val ph = v.photoUrl.trim()
        if (ph.startsWith("https://") || ph.startsWith("http://")) {
            put("ph", ph.take(600))
        }
    }

    fun parsePublicVariantMap(raw: Map<*, *>): PublicCatalogVariantItem? {
        val id = raw["id"]?.toString()?.trim().orEmpty()
        if (id.isBlank()) return null
        val rawAttrs = (raw["a"] ?: raw["attrs"]) as? Map<*, *>
        val attrs = rawAttrs?.entries?.mapNotNull { (k, v) ->
            val ks = k?.toString()?.trim().orEmpty()
            val vs = v?.toString()?.trim().orEmpty()
            if (ks.isNotEmpty() && vs.isNotEmpty()) ks to vs else null
        }?.toMap().orEmpty()
        val stock = ((raw["s"] ?: raw["stock"]) as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
        val label = (raw["l"] ?: raw["label"])?.toString()?.trim().orEmpty()
            .ifBlank { formatVariantLabel(attrs) }
        val priceOverride = ((raw["p"] ?: raw["priceOverride"]) as? Number)?.toDouble()?.takeIf { it > 0.0 }
        val photoUrl = (raw["ph"] ?: raw["photoUrl"])?.toString()?.trim().orEmpty()
        return PublicCatalogVariantItem(
            id = id,
            attrs = attrs,
            label = label,
            stock = stock,
            priceOverride = priceOverride,
            photoUrl = photoUrl
        )
    }

    /**
     * Genera etiquetas de talles disponibles y hex de colores disponibles para publicaciones/PDF/tarjeta.
     */
    fun extractAvailableSizes(variants: List<PublicCatalogVariantItem>): List<String> =
        variants.filter { it.stock > 0 }
            .mapNotNull { v ->
                v.attrs.entries.firstOrNull { it.key.equals("Talle", ignoreCase = true) }?.value?.trim()
            }
            .filter { it.isNotEmpty() }
            .distinct()

    fun extractAvailableColors(variants: List<PublicCatalogVariantItem>): List<Pair<String, String?>> =
        variants.filter { it.stock > 0 }
            .mapNotNull { v ->
                v.attrs.entries.firstOrNull { it.key.equals("Color", ignoreCase = true) }?.value?.trim()
            }
            .filter { it.isNotEmpty() }
            .distinct()
            .map { colorName -> colorName to resolveVariantColorHex(colorName) }

    fun estimateJsonBytes(value: Any?): Int = when (value) {
        null -> 4
        is String -> value.toByteArray(Charsets.UTF_8).size + 2
        is Number, is Boolean -> value.toString().length + 1
        is Map<*, *> -> value.entries.sumOf { (k, v) -> estimateJsonBytes(k.toString()) + estimateJsonBytes(v) + 2 } + 2
        is Iterable<*> -> value.sumOf { estimateJsonBytes(it) + 1 } + 2
        else -> value.toString().toByteArray(Charsets.UTF_8).size + 2
    }

    fun formatCompactAttributesSummary(
        attributes: List<VariantAttributeDef>,
        variants: List<PublicCatalogVariantItem> = emptyList()
    ): String {
        if (variants.isNotEmpty()) {
            val sizes = extractAvailableSizes(variants)
            val colors = extractAvailableColors(variants).map { it.first }
            val parts = buildList {
                if (sizes.isNotEmpty()) add("Talles: ${sizes.joinToString(", ")}")
                if (colors.isNotEmpty()) add("Colores: ${colors.joinToString(", ")}")
            }
            if (parts.isNotEmpty()) return parts.joinToString(" • ")
        }
        return attributes.filter { it.name.isNotBlank() && it.values.isNotEmpty() }
            .joinToString(" • ") { "${it.name}: ${it.values.joinToString(", ")}" }
    }
}
