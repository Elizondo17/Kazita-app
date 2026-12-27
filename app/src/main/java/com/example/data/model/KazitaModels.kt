package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.io.ByteArrayInputStream
import java.io.StringReader
import java.math.BigDecimal
import java.math.RoundingMode
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.Normalizer
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipInputStream
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

const val GENERAL_POOL_SELLER_ID = "GENERAL_POOL"
const val BLOCKED_REASON_PAYMENT = "PAYMENT"
const val MILLIS_PER_DAY = 86_400_000L
private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
private val secureCodeRandom = SecureRandom()

fun generateRandomCode(length: Int = 7): String {
    val safeLen = length.coerceIn(4, 12)
    return buildString(safeLen) {
        repeat(safeLen) {
            append(CODE_ALPHABET[secureCodeRandom.nextInt(CODE_ALPHABET.length)])
        }
    }
}

enum class KazitaRole(val label: String) {
    SUPERUSER("Super Usuario"),
    OWNER("Dueño"),
    ADMIN("Administrador"),
    SELLER("Vendedor");

    val isStoreManager: Boolean
        get() = this == SUPERUSER || this == OWNER || this == ADMIN

    val canManageOwnersAndAdmins: Boolean
        get() = this == SUPERUSER || this == OWNER
}

enum class StartScreenOption(val label: String) {
    AUTO("Automática"),
    NEW_SALE("Vender"),
    DASHBOARD("Resumen"),
    CATALOG("Catálogo");

    companion object {
        fun fromRaw(raw: String?): StartScreenOption =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: AUTO

        fun allowedForRole(role: KazitaRole): List<StartScreenOption> =
            if (role.isStoreManager) entries.toList()
            else listOf(AUTO, NEW_SALE, CATALOG)

        fun resolveTargetTabName(role: KazitaRole, preferred: StartScreenOption): String {
            return when (preferred) {
                AUTO -> if (role.isStoreManager) "DASHBOARD" else "NEW_SALE"
                NEW_SALE -> "NEW_SALE"
                DASHBOARD -> if (role.isStoreManager) "DASHBOARD" else "NEW_SALE"
                CATALOG -> "CATALOG"
            }
        }
    }
}

enum class StoreMemberRole(val label: String) {
    OWNER("Dueño"),
    ADMIN("Administrador"),
    SELLER("Vendedor");

    companion object {
        fun fromRaw(raw: String?): StoreMemberRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SELLER
    }
}

enum class SolicitudStatus(val raw: String, val label: String) {
    PENDIENTE("pendiente", "Pendiente de revisión"),
    APROBADA("aprobada", "Aprobada"),
    RECHAZADA("rechazada", "Rechazada");

    companion object {
        fun fromRaw(raw: String?): SolicitudStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: PENDIENTE
    }
}

enum class AnnouncementLevel(val label: String) {
    INFORMATIVO("Informativo"),
    RECOMENDADA("Recomendada"),
    OBLIGATORIA("Obligatoria");

    companion object {
        fun fromRaw(raw: String?): AnnouncementLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INFORMATIVO
    }
}

enum class AnnouncementScope(val label: String) {
    ALL("Todas las tiendas"),
    OWNERS_ADMINS("Solo dueños y admins"),
    STORE("Una tienda específica");

    companion object {
        fun fromRaw(raw: String?): AnnouncementScope =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ALL
    }
}

enum class PreOrderStatus(val label: String, val badgeColorHex: Long) {
    PENDIENTE_SENA("Pendiente de seña", 0xFFD97706),
    SENADO_EN_CONSULTA("Señado / En consulta con admin", 0xFF475569),
    STOCK_DISPONIBLE_AVISAR("¡Stock disponible! Avisar al cliente", 0xFFF97316),
    ENTREGADO("Entregado / Completado", 0xFF059669);

    companion object {
        fun fromRaw(raw: String?): PreOrderStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDIENTE_SENA
    }
}

enum class StoreLogoPreset(
    val id: String,
    val label: String,
    val defaultPrimaryHex: Long,
    val defaultAccentHex: Long
) {
    KAZITA_DEFAULT("kazita_default", "Kazita Clásico", 0xFF064E3B, 0xFFF97316),
    BOUTIQUE_BAG("boutique_bag", "Tienda & Moda", 0xFF881337, 0xFFF59E0B),
    BAZAR_HOME("bazar_home", "Bazar & Hogar", 0xFF1E3A8A, 0xFFEA580C),
    TECH_GADGET("tech_gadget", "Tech & Accesorios", 0xFF0F172A, 0xFF06B6D4),
    COFFEE_MARKET("coffee_market", "Almacén & Café", 0xFF422006, 0xFF16A34A);

    companion object {
        fun fromId(id: String?): StoreLogoPreset =
            entries.firstOrNull { it.id == id } ?: KAZITA_DEFAULT
    }
}

data class StorePaletteOption(
    val id: String,
    val name: String,
    val subtitle: String,
    val primaryHex: Long,
    val accentHex: Long,
    val secondaryHex: Long = 0xFF475569
)

object KazitaPalettes {
    val MODELO_5 = StorePaletteOption(
        id = "modelo_5",
        name = "Modelo 5 (Esmeralda + Coral)",
        subtitle = "Identidad oficial Kazita",
        primaryHex = 0xFF064E3B,
        accentHex = 0xFFF97316,
        secondaryHex = 0xFF475569
    )

    val MARINO_AMBAR = StorePaletteOption(
        id = "marino_ambar",
        name = "Azul Marino + Ámbar",
        subtitle = "Clásico comercial",
        primaryHex = 0xFF1E3A8A,
        accentHex = 0xFFF59E0B,
        secondaryHex = 0xFF475569
    )

    val VINO_DORADO = StorePaletteOption(
        id = "vino_dorado",
        name = "Bordó + Coral Dorado",
        subtitle = "Boutique & indumentaria",
        primaryHex = 0xFF881337,
        accentHex = 0xFFFB923C,
        secondaryHex = 0xFF52525B
    )

    val GRAFITO_TURQUESA = StorePaletteOption(
        id = "grafito_turquesa",
        name = "Grafito + Turquesa",
        subtitle = "Tecnología & bazar",
        primaryHex = 0xFF1E293B,
        accentHex = 0xFF0EA5E9,
        secondaryHex = 0xFF475569
    )

    val BOSQUE_TERRACOTA = StorePaletteOption(
        id = "bosque_terracota",
        name = "Oliva + Terracota",
        subtitle = "Natural & deco",
        primaryHex = 0xFF365314,
        accentHex = 0xFFEA580C,
        secondaryHex = 0xFF57534E
    )

    val ALL = listOf(MODELO_5, MARINO_AMBAR, VINO_DORADO, GRAFITO_TURQUESA, BOSQUE_TERRACOTA)

    fun byId(id: String?): StorePaletteOption =
        ALL.firstOrNull { it.id == id } ?: MODELO_5
}

@Keep
@IgnoreExtraProperties
data class StoreSummary(
    @DocumentId val id: String = "",
    val name: String = "Kazita",
    val storeCode: String = "",
    val ownerEmail: String = "",
    val ownerName: String = "",
    val ownerUid: String = "",
    val active: Boolean = true,
    val publicCatalogEnabled: Boolean = true,
    val maxOwners: Int = 2,
    val maxAdmins: Int = 2,
    val maxSellers: Int = 5,
    val currentOwnersCount: Int = 1,
    val currentAdminsCount: Int = 0,
    val currentSellersCount: Int = 0,
    val ownerEmails: List<String> = emptyList(),
    val adminEmails: List<String> = emptyList(),
    val sellerEmails: List<String> = emptyList(),
    val memberEmails: List<String> = emptyList(),
    val expiresAtMs: Long = 0L,
    val expiryNotice5dSentForMs: Long = 0L,
    val expiryNotice3dSentForMs: Long = 0L,
    val blockedReason: String = "",
    val blockedAtMs: Long = 0L,
    val blockMessage: String = "",
    val lastPaymentAtMs: Long = 0L,
    val lastPaymentAmount: Double = 0.0,
    val logoPresetId: String = StoreLogoPreset.KAZITA_DEFAULT.id,
    val customLogoUri: String = "",
    val paletteId: String = KazitaPalettes.MODELO_5.id,
    val primaryColorHex: Long = KazitaPalettes.MODELO_5.primaryHex,
    val accentColorHex: Long = KazitaPalettes.MODELO_5.accentHex,
    val useLogoColors: Boolean = false,
    val kazitaBrandHidden: Boolean = false,
    val sellersCanRegisterReturns: Boolean = false,
    val returnWindowDays: Int = 30,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isPaymentBlocked(): Boolean =
        !active && blockedReason.equals(BLOCKED_REASON_PAYMENT, ignoreCase = true)

    fun isArchivedOnly(): Boolean =
        !active && !isPaymentBlocked()

    fun isExpiredAt(nowMs: Long = System.currentTimeMillis()): Boolean =
        expiresAtMs > 0L && nowMs > expiresAtMs

    fun isPlanBlockedAt(nowMs: Long = System.currentTimeMillis()): Boolean =
        !active || isExpiredAt(nowMs)

    fun isExpiringWithinDaysAt(days: Long = 7L, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!active || expiresAtMs <= 0L || isExpiredAt(nowMs)) return false
        val remaining = remainingDaysAt(nowMs) ?: return false
        return remaining in 0L..days
    }

    fun remainingDaysAt(nowMs: Long = System.currentTimeMillis()): Long? {
        if (expiresAtMs <= 0L) return null
        val diff = expiresAtMs - nowMs
        return if (diff <= 0L) 0L else ((diff + 86_399_999L) / 86_400_000L)
    }

    /**
     * Hito de aviso de vencimiento sin Cloud Scheduler:
     * - 3 días si faltan entre 1 y 3 días (y aún no venció).
     * - 5 días si faltan entre 4 y 5 días.
     * - `null` si no tiene vencimiento, está suspendida, ya venció o faltan > 5 días.
     */
    fun expiryAlertMilestoneDaysAt(nowMs: Long = System.currentTimeMillis()): Int? {
        if (!active || expiresAtMs <= 0L || isExpiredAt(nowMs)) return null
        val daysLeft = remainingDaysAt(nowMs) ?: return null
        return when {
            daysLeft in 1L..3L -> 3
            daysLeft in 4L..5L -> 5
            else -> null
        }
    }

    fun resolvedOwnerEmails(): List<String> =
        (ownerEmails + ownerEmail).map { it.trim().lowercase() }.filter { it.isNotBlank() }.distinct()

    fun effectiveStoreCode(): String {
        val cleaned = storeCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
        if (cleaned.length >= 4) return cleaned
        return id.uppercase().filter { it.isLetterOrDigit() }.takeLast(6).padStart(6, 'K')
    }
}

@Keep
@IgnoreExtraProperties
data class StorePayment(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val amount: Double = 0.0,
    val paidAtMs: Long = System.currentTimeMillis(),
    val days: Int = 30,
    val newExpiresAtMs: Long = 0L,
    val note: String = "",
    val recordedByUid: String = "",
    val recordedByEmail: String = "",
    val receiptNumber: String = "",
    val storeName: String = "",
    val ownerName: String = "",
    val concept: String = "Renovación de plan",
    val periodStartMs: Long = 0L,
    val periodEndMs: Long = 0L,
    val paymentMethod: String = "",
    val issuerName: String = "",
    val issuerContact: String = "",
    val kazitaBrandHidden: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun effectiveReceiptNumber(): String =
        receiptNumber.trim().ifBlank { buildStorePaymentReceiptNumber(paidAtMs, id) }

    fun effectivePeriodEndMs(): Long =
        if (periodEndMs > 0L) periodEndMs else newExpiresAtMs

    fun effectivePeriodStartMs(): Long =
        when {
            periodStartMs > 0L -> periodStartMs
            effectivePeriodEndMs() > 0L && days > 0 ->
                (effectivePeriodEndMs() - days.toLong() * 86_400_000L).coerceAtLeast(0L)
            else -> paidAtMs
        }
}

data class StoreExpiryWarning(
    val storeId: String,
    val storeName: String,
    val storeCode: String,
    val expiresAtMs: Long,
    val remainingDays: Long,
    val milestoneDays: Int,
    val primaryOwnerEmail: String = ""
) {
    val dedupeKey: String get() = "exp_${storeId}_${milestoneDays}_${expiresAtMs}"
}

@Keep
@IgnoreExtraProperties
data class StorePrivateData(
    @DocumentId val id: String = "data",
    val pinCode: String = "1234",
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Keep
@IgnoreExtraProperties
data class StoreMember(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val roleRaw: String = StoreMemberRole.SELLER.name,
    val whatsappPhone: String = "",
    val showContactInCatalog: Boolean = false,
    val hideProfitInUi: Boolean = false,
    val sellerCode: String = "",
    val catalogCode: String = "",
    val active: Boolean = true,
    val enabled: Boolean = true,
    val todaySalesTotal: Double = 0.0,
    val todayFixedProfitTotal: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val role: StoreMemberRole get() = StoreMemberRole.fromRaw(roleRaw)
    fun effectiveSellerCode(): String = sellerCode.ifBlank { catalogCode }
}

enum class CommissionType(val label: String) {
    FIXED("Fija ($)"),
    PERCENT("Porcentual (%)")
}

/**
 * Ganancia habilitada para vendedores por producto.
 * Documentación de base de cálculo: cuando `type == "PERCENT"`, el porcentaje se calcula
 * sobre el **costo base** (`unitCost`, almacenado en `stores/{storeId}/products/{id}/private/data`).
 */
@Keep
@IgnoreExtraProperties
data class SellerCommission(
    val type: String = CommissionType.FIXED.name,
    val value: Double = 0.0,
    val enabled: Boolean = false
) {
    val isPercent: Boolean get() = type.equals("PERCENT", ignoreCase = true)
    fun normalizedType(): String = if (isPercent) "PERCENT" else "FIXED"
}

@Keep
@IgnoreExtraProperties
data class ProductPrivateData(
    @DocumentId val id: String = "data",
    val unitCost: Double = 0.0,
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicCatalogOrder(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val storeCode: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val customerName: String = "",
    val customerPhone: String = "",
    val sellerCode: String = "",
    val notes: String = "",
    val statusRaw: String = "PENDIENTE",
    val sourceRaw: String = "PUBLIC_WEB",
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PublicCatalogSellerInfo(
    val sellerCode: String = "",
    val sellerId: String = "",
    val name: String = "",
    val waDigits: String = ""
)

enum class ProductOfferType(val label: String) {
    PERCENT("Porcentaje (%)"),
    FIXED_AMOUNT("Descuento fijo ($)"),
    PROMO_PRICE("Precio promocional");

    companion object {
        fun fromRaw(raw: String?): ProductOfferType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PERCENT
    }
}

@Keep
@IgnoreExtraProperties
data class ProductOffer(
    val type: String = ProductOfferType.PERCENT.name,
    val value: Double = 0.0,
    val endsAtMs: Long = 0L,
    val label: String = ""
) {
    fun offerType(): ProductOfferType = ProductOfferType.fromRaw(type)
    fun resolvedLabel(): String = label.trim().ifBlank { "OFERTA" }
}

data class ProductEffectivePrice(
    val basePrice: Double,
    val effectivePrice: Double,
    val hasActiveOffer: Boolean,
    val discountPercent: Int,
    val activeLabel: String,
    val endsAtMs: Long
)

fun resolveEffectivePriceForOffer(
    basePrice: Double,
    offer: ProductOffer?,
    nowMs: Long = System.currentTimeMillis()
): ProductEffectivePrice {
    val safeBase = basePrice.coerceAtLeast(0.0)
    if (offer == null || safeBase <= 0.0 || offer.value <= 0.0) {
        return ProductEffectivePrice(safeBase, safeBase, false, 0, "", 0L)
    }
    if (offer.endsAtMs > 0L && nowMs > offer.endsAtMs) {
        return ProductEffectivePrice(safeBase, safeBase, false, 0, "", 0L)
    }
    val rawCandidate = when (offer.offerType()) {
        ProductOfferType.PERCENT -> {
            if (offer.value >= 100.0) 0.0 else safeBase * (1.0 - offer.value / 100.0)
        }
        ProductOfferType.FIXED_AMOUNT -> safeBase - offer.value
        ProductOfferType.PROMO_PRICE -> offer.value
    }
    val rounded = kotlin.math.round(rawCandidate * 100.0) / 100.0
    if (rounded <= 0.0 || rounded >= safeBase - 0.005) {
        return ProductEffectivePrice(safeBase, safeBase, false, 0, "", 0L)
    }
    val pct = kotlin.math.round(((safeBase - rounded) / safeBase) * 100.0).toInt().coerceIn(1, 99)
    return ProductEffectivePrice(
        basePrice = safeBase,
        effectivePrice = rounded,
        hasActiveOffer = true,
        discountPercent = pct,
        activeLabel = offer.resolvedLabel(),
        endsAtMs = offer.endsAtMs
    )
}

data class PublicPhotoRef(
    val pack: String = "",
    val key: String = "",
    val v: String = ""
) {
    val isValid: Boolean
        get() = pack.isNotBlank() && key.isNotBlank() && v.isNotBlank()
}

const val MAX_PRODUCT_DESCRIPTION_CHARS = 300

data class PublicCatalogSnapshotItem(
    val id: String = "",
    val name: String = "",
    val category: String = "General",
    val description: String = "",
    val photoUrl: String = "",
    val photoVersion: String = "",
    val photoRef: PublicPhotoRef? = null,
    val lqip: String = "",
    val salePrice: Double = 0.0,
    val stock: Int = 0,
    val availabilityStatus: String = "DISPONIBLE",
    val visible: Boolean = true,
    val allowPreOrderWithoutStock: Boolean = false,
    val originalPrice: Double = 0.0,
    val offerLabel: String = "",
    val offerEndsAtMs: Long = 0L,
    val isCombo: Boolean = false,
    val comboPromoId: String = "",
    val comboComponents: List<PromotionComboItem> = emptyList(),
    val promoTag: String = "",
    val hasVariants: Boolean = false,
    val variantAttributes: List<VariantAttributeDef> = emptyList(),
    val variants: List<PublicCatalogVariantItem> = emptyList()
) {
    val isOutOfStock: Boolean get() = stock <= 0
    val isLowStock: Boolean get() = availabilityStatus == "POCO_STOCK"

    fun availabilityLabel(): String = when (availabilityStatus) {
        "POR_ENCARGO" -> "Por encargo"
        "AGOTADO" -> "Agotado"
        "POCO_STOCK" -> "Poco stock"
        else -> if (stock > 0) "Disponible" else "Agotado"
    }

    fun resolveCatalogEffectivePrice(nowMs: Long = System.currentTimeMillis()): ProductEffectivePrice {
        val hasOfferBase = originalPrice > salePrice + 0.005 && salePrice > 0.0
        if (!hasOfferBase) {
            return ProductEffectivePrice(salePrice, salePrice, false, 0, "", 0L)
        }
        if (offerEndsAtMs > 0L && nowMs > offerEndsAtMs) {
            return ProductEffectivePrice(originalPrice, originalPrice, false, 0, "", 0L)
        }
        val pct = kotlin.math.round(((originalPrice - salePrice) / originalPrice) * 100.0).toInt().coerceIn(1, 99)
        return ProductEffectivePrice(
            basePrice = originalPrice,
            effectivePrice = salePrice,
            hasActiveOffer = true,
            discountPercent = pct,
            activeLabel = offerLabel.trim().ifBlank { "OFERTA" },
            endsAtMs = offerEndsAtMs
        )
    }
}

data class PublicCatalogSnapshot(
    val storeId: String = "",
    val storeCode: String = "",
    val name: String = "",
    val active: Boolean = true,
    val publicCatalogEnabled: Boolean = true,
    val expiresAtMs: Long = 0L,
    val ownerWhatsapp: String = "",
    val publicSellers: Map<String, PublicCatalogSellerInfo> = emptyMap(),
    val items: List<PublicCatalogSnapshotItem> = emptyList(),
    val promotions: List<KazitaPromotion> = emptyList(),
    val previousCodes: List<String> = emptyList(),
    val watermarkEnabled: Boolean = false,
    val publicLogo: String = "",
    val watermark: Map<String, Any?> = emptyMap(),
    val paymentBenefits: List<PublicPaymentBenefit> = emptyList(),
    val updatedAtMs: Long = 0L,
    val isFromLegacySubcollection: Boolean = false
)

data class CatalogPublishResult(
    val snapshot: PublicCatalogSnapshot,
    val estimatedBytes: Int,
    val photosStripped: Boolean = false,
    val truncatedItems: Boolean = false,
    val warningMessage: String? = null,
    val photoPacksWritten: Int = 0,
    val photoPacksDeleted: Int = 0,
    val photosRegenerated: Int = 0,
    val photosReused: Int = 0,
    val totalPhotoBytes: Int = 0,
    val quotaExceeded: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class KazitaProduct(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val name: String = "",
    val category: String = "General",
    val description: String = "",
    val photoUrl: String = "",
    val photoVersion: String = "",
    val galleryPhotos: List<String> = emptyList(),
    val detectedColors: List<String> = emptyList(),
    val stock: Int = 0,
    val minStock: Int = 3,
    val salePrice: Double = 0.0,
    val unitCost: Double = 0.0,
    val fixedSellerProfit: Double = 0.0,
    val visible: Boolean = true,
    val allowPreOrderWithoutStock: Boolean = false,
    val preOrderDepositAmount: Double = 0.0,
    val lowStockAlertSent: Boolean = false,
    val active: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val inStock: Boolean = stock > 0,
    val commission: SellerCommission = if (fixedSellerProfit > 0.0) {
        SellerCommission(type = CommissionType.FIXED.name, value = fixedSellerProfit, enabled = true)
    } else {
        SellerCommission()
    },
    val offer: ProductOffer? = null,
    val importId: String = "",
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = "",
    val effectsReverted: TrashEffectsReverted? = null,
    val effectsSummary: String = "",
    val hasVariants: Boolean = false,
    val variantAttributes: List<VariantAttributeDef> = emptyList(),
    val variantCount: Int = 0
) {
    val isOutOfStock: Boolean get() = stock <= 0
    val isLowStock: Boolean get() = stock in 1..minStock

    fun resolveEffectivePrice(nowMs: Long = System.currentTimeMillis()): ProductEffectivePrice =
        resolveEffectivePriceForOffer(salePrice, offer, nowMs)

    fun effectiveSalePrice(nowMs: Long = System.currentTimeMillis()): Double =
        resolveEffectivePrice(nowMs).effectivePrice

    fun resolveEffectivePriceWithOverride(
        overrideOffer: ProductOffer?,
        nowMs: Long = System.currentTimeMillis()
    ): ProductEffectivePrice = resolveEffectivePriceForOffer(salePrice, overrideOffer ?: offer, nowMs)

    /**
     * Ganancia unitaria del vendedor:
     * - Si `commission.enabled == false` -> 0.0.
     * - Si `commission.type == "FIXED"` -> `commission.value`.
     * - Si `commission.type == "PERCENT"` -> porcentaje sobre el costo base (`unitCost`).
     *   Para sesiones de vendedor que no tienen acceso a `private/data` (`unitCost`), usa el
     *   monto precalculado almacenado en `fixedSellerProfit` sin exponer `unitCost`.
     */
    fun effectiveSellerProfitPerUnit(): Double {
        if (!commission.enabled) return 0.0
        return if (commission.isPercent) {
            if (unitCost > 0.0) {
                (unitCost * commission.value / 100.0).coerceAtLeast(0.0)
            } else {
                fixedSellerProfit.coerceAtLeast(0.0)
            }
        } else {
            commission.value.coerceAtLeast(0.0)
        }
    }

    fun availabilityStatusLabel(): String = when {
        isOutOfStock && allowPreOrderWithoutStock -> "Por encargo (seña ${formatCurrency(preOrderDepositAmount)})"
        isOutOfStock -> "Agotado"
        isLowStock -> "Poco stock"
        else -> "Disponible"
    }

    fun publicAvailabilityStatusCode(): String = when {
        isOutOfStock && allowPreOrderWithoutStock -> "POR_ENCARGO"
        isOutOfStock -> "AGOTADO"
        isLowStock -> "POCO_STOCK"
        else -> "DISPONIBLE"
    }
}

enum class SalePaymentMethod(val label: String) {
    EFECTIVO("Efectivo"),
    TRANSFERENCIA("Transferencia"),
    TARJETA("Tarjeta"),
    OTRO("Otro"),
    VALE("Vale");

    companion object {
        fun fromRaw(raw: String?): SalePaymentMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: EFECTIVO
    }
}

enum class SalePaymentStatus(val label: String) {
    PAGADA("Pagada"),
    PARCIAL("Pago parcial"),
    PENDIENTE("A cuenta");

    companion object {
        fun fromRaw(raw: String?): SalePaymentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PAGADA
    }
}

@Keep
@IgnoreExtraProperties
data class SaleReceiptLine(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val subtotal: Double = unitPrice * quantity,
    val promoId: String = "",
    val promoDiscount: Double = 0.0,
    val returnedQuantity: Int = 0,
    val commissionAmount: Double = 0.0,
    val variantId: String = "",
    val variantLabel: String = "",
    val lineAdjustment: Double = 0.0
) {
    fun remainingReturnableQuantity(): Int = (quantity - returnedQuantity).coerceAtLeast(0)
    fun displayNameWithVariant(): String =
        if (variantLabel.isNotBlank() && !productName.contains(variantLabel, ignoreCase = true)) {
            ProductVariantMath.formatProductWithVariant(productName, variantLabel)
        } else productName
}

@Keep
@IgnoreExtraProperties
data class KazitaSale(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val sellerId: String = "",
    val sellerEmail: String = "",
    val sellerName: String = "",
    val itemsSummary: String = "",
    val lineItems: List<SaleReceiptLine> = emptyList(),
    val totalAmount: Double = 0.0,
    val paymentMethodRaw: String = SalePaymentMethod.EFECTIVO.name,
    val paymentStatusRaw: String = SalePaymentStatus.PAGADA.name,
    val amountPaid: Double = totalAmount,
    val balancePending: Double = 0.0,
    val clientId: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val sellerProfitEarned: Double = 0.0,
    val discountCode: String = "",
    val discountAmount: Double = 0.0,
    val promoDiscountAmount: Double = 0.0,
    val promoSummary: String = "",
    val source: String = "",
    val sourceRef: String = "",
    val returnedTotal: Double = 0.0,
    val returnStatusRaw: String = KazitaReturnStatus.NINGUNA.name,
    val commissionTotal: Double = 0.0,
    val hasCommissionSnapshot: Boolean = false,
    val commissionPayoutId: String = "",
    val commissionPaidAtMs: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = createdAtMs,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = "",
    val effectsReverted: TrashEffectsReverted? = null,
    val effectsSummary: String = "",
    val installmentPlan: InstallmentPlan? = null,
    val giftCardCode: String = "",
    val giftCardAppliedAmount: Double = 0.0,
    val paymentMethodId: String = "",
    val paymentMethodLabel: String = "",
    val paymentAdjustment: Double = 0.0
) {
    fun resolvedPaymentMethod(): SalePaymentMethod = SalePaymentMethod.fromRaw(paymentMethodRaw)
    fun resolvedReturnStatus(): KazitaReturnStatus = KazitaReturnStatus.fromRaw(returnStatusRaw)
    fun isCommissionSettled(): Boolean = commissionPayoutId.isNotBlank()
    fun hasReturnableItems(): Boolean =
        resolvedLineItems().any { it.remainingReturnableQuantity() > 0 } &&
            resolvedReturnStatus() != KazitaReturnStatus.TOTAL
    fun remainingReturnableAmount(): Double =
        (totalAmount.coerceAtLeast(0.0) - returnedTotal.coerceAtLeast(0.0)).coerceAtLeast(0.0)

    fun resolvedAmountPaid(): Double {
        if (paymentStatusRaw.isBlank() && balancePending <= 0.0 && amountPaid <= 0.0) {
            return totalAmount.coerceAtLeast(0.0)
        }
        return amountPaid.coerceIn(0.0, totalAmount.coerceAtLeast(0.0))
    }

    fun resolvedBalancePending(): Double {
        if (paymentStatusRaw == SalePaymentStatus.PAGADA.name && balancePending <= 0.0) {
            return 0.0
        }
        if (paymentStatusRaw.isBlank() && balancePending <= 0.0 && amountPaid <= 0.0) {
            return 0.0
        }
        val computed = (totalAmount.coerceAtLeast(0.0) - returnedTotal.coerceAtLeast(0.0) - resolvedAmountPaid()).coerceAtLeast(0.0)
        return if (balancePending > 0.0) minOf(balancePending, totalAmount.coerceAtLeast(0.0)) else computed
    }

    fun resolvedPaymentStatus(): SalePaymentStatus {
        val pending = resolvedBalancePending()
        val paid = resolvedAmountPaid()
        return when {
            pending <= 0.01 -> SalePaymentStatus.PAGADA
            paid > 0.01 -> SalePaymentStatus.PARCIAL
            else -> SalePaymentStatus.PENDIENTE
        }
    }

    fun shortReceiptCode(): String {
        val dateStamp = formatShortCodeDateStamp(createdAtMs)
        val suffix = id.uppercase().filter { it.isLetterOrDigit() }.takeLast(4).padStart(4, '0')
        return "V-$dateStamp-$suffix"
    }

    fun resolvedLineItems(): List<SaleReceiptLine> {
        if (lineItems.isNotEmpty()) return lineItems
        if (itemsSummary.isBlank()) return emptyList()
        val parts = itemsSummary.split(",").map { it.trim() }.filter { it.isNotBlank() }
        if (parts.isEmpty()) return emptyList()
        return parts.mapIndexed { idx, part ->
            val match = Regex("^(\\d+)\\s*[xX]\\s*(.+)$").find(part)
            val qty = match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val name = match?.groupValues?.getOrNull(2)?.trim()?.ifBlank { part } ?: part
            val estSubtotal = if (parts.size == 1) totalAmount.coerceAtLeast(0.0) else 0.0
            val estUnit = if (parts.size == 1 && qty > 0) estSubtotal / qty else 0.0
            SaleReceiptLine(
                productId = "",
                productName = name,
                quantity = qty,
                unitPrice = estUnit,
                subtotal = estSubtotal
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class KazitaPreOrder(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val fixedSellerProfitPerUnit: Double = 0.0,
    val customerName: String = "",
    val customerPhone: String = "",
    val depositAmount: Double = 0.0,
    val totalOrderAmount: Double = 0.0,
    val vendedorId: String = "",
    val sellerId: String = "",
    val sellerCode: String = "",
    val sellerEmail: String = "",
    val sellerName: String = "",
    val sellerWhatsapp: String = "",
    val statusRaw: String = PreOrderStatus.PENDIENTE_SENA.name,
    val sourceRaw: String = "APP",
    val source: String = "",
    val sourceRef: String = "",
    val reassignedBy: String = "",
    val reassignedAtMs: Long = 0L,
    val notes: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = "",
    val effectsReverted: TrashEffectsReverted? = null,
    val effectsSummary: String = ""
) {
    val status: PreOrderStatus get() = PreOrderStatus.fromRaw(statusRaw)
    val remainingBalance: Double get() = (totalOrderAmount - depositAmount).coerceAtLeast(0.0)
    val isGeneralPool: Boolean get() = sellerId == GENERAL_POOL_SELLER_ID
}

@Keep
@IgnoreExtraProperties
data class StoreClient(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val createdBy: String = "",
    val vendedorId: String = "",
    val sellerId: String = "",
    val sellerEmail: String = "",
    val sellerName: String = "",
    val name: String = "",
    val contact: String = "",
    val notes: String = "",
    val preOrderCount: Int = 0,
    val creditBalance: Double = 0.0,
    val storeCreditBalance: Double = 0.0,
    val lastOrderAtMs: Long = System.currentTimeMillis(),
    val lastPurchaseAtMs: Long = 0L,
    val purchaseCount: Int = 0,
    val totalSpent: Double = 0.0,
    val lastProductName: String = "",
    val lastContactedAtMs: Long = 0L,
    val reassignedBy: String = "",
    val reassignedAtMs: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = "",
    val effectsReverted: TrashEffectsReverted? = null,
    val effectsSummary: String = ""
)

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val actorRole: String = "",
    val actionType: String = "",
    val targetId: String = "",
    val summary: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreCodeLookup(
    @DocumentId val id: String = "",
    val storeCode: String = "",
    val storeId: String = "",
    val storeName: String = "",
    val ownerEmails: List<String> = emptyList(),
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAccessDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val storeId: String = "",
    val roleRaw: String = "",
    val memberId: String = "",
    val active: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AccessSolicitud(
    @DocumentId val id: String = "",
    val correo: String = "",
    val nombre: String = "",
    val uid: String = "",
    val codigoTienda: String = "",
    val targetStoreId: String = "",
    val targetOwnerEmails: List<String> = emptyList(),
    val estado: String = SolicitudStatus.PENDIENTE.raw,
    val assignedStoreId: String = "",
    val motivoRechazo: String = "",
    val fechaMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val status: SolicitudStatus get() = SolicitudStatus.fromRaw(estado)
}

@Keep
@IgnoreExtraProperties
data class KazitaHierarchyRequest(
    @DocumentId val id: String = "",
    val requestType: String = "NEW_SUB_USER",
    val requestedParentEmail: String = "",
    val requestedParentName: String = "",
    val targetEmail: String = "",
    val targetUsername: String = "",
    val suggestedDays: Int = 30,
    val maxDevices: Int = 1,
    val notes: String = "",
    val requestedByUid: String = "",
    val requestedByEmail: String = "",
    val targetStoreId: String = "",
    val status: String = "PENDING",
    val resolvedByEmail: String = "",
    val approvedBy: String = "",
    val approvedAtMs: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KazitaTeamNotification(
    @DocumentId val id: String = "",
    val type: String = "SUPERUSER_DIRECT",
    val priority: String = "INFO",
    val targetMode: String = "USER",
    val targetEmail: String = "",
    val senderEmail: String = "",
    val senderName: String = "",
    val senderUid: String = "",
    val title: String = "",
    val body: String = "",
    val actionUrl: String = "",
    val requiredVersionCode: Int = 0,
    val read: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SuperuserInboxNotice(
    @DocumentId val id: String = "",
    val type: String = "NEW_REQUEST",
    val title: String = "",
    val body: String = "",
    val relatedId: String = "",
    val relatedEmail: String = "",
    val read: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppAnnouncementConfig(
    @DocumentId val id: String = "current",
    val active: Boolean = false,
    val levelRaw: String = AnnouncementLevel.INFORMATIVO.name,
    val targetScope: String = AnnouncementScope.ALL.name,
    val targetStoreId: String = "",
    val recommendedVersionName: String = "",
    val recommendedVersionCode: Int = 0,
    val minimumVersionName: String = "",
    val minimumVersionCode: Int = 0,
    val title: String = "",
    val message: String = "",
    val downloadUrl: String = "",
    val publishedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val level: AnnouncementLevel get() = AnnouncementLevel.fromRaw(levelRaw)
    val scope: AnnouncementScope get() = AnnouncementScope.fromRaw(targetScope)
}

sealed class AppUpdateGateState {
    data object None : AppUpdateGateState()
    data class MandatoryBlocked(val announcement: AppAnnouncementConfig) : AppUpdateGateState()
    data class RecommendedPrompt(val announcement: AppAnnouncementConfig) : AppUpdateGateState()
    data class InformativeBanner(val announcement: AppAnnouncementConfig) : AppUpdateGateState()
}

data class CartLineItem(
    val product: KazitaProduct,
    val quantity: Int,
    val variantId: String = "",
    val variantLabel: String = "",
    val variantPriceOverride: Double? = null,
    val variantPhotoUrl: String = "",
    val variantStock: Int? = null
) {
    val cartKey: String get() = if (variantId.isBlank()) product.id else "${product.id}:$variantId"

    val displayName: String
        get() = ProductVariantMath.formatProductWithVariant(product.name, variantLabel)

    val availableStock: Int
        get() = variantStock ?: product.stock

    fun effectiveUnitPrice(nowMs: Long = System.currentTimeMillis()): Double {
        val base = variantPriceOverride?.takeIf { it > 0.0 } ?: product.salePrice
        return resolveEffectivePriceForOffer(base, product.offer, nowMs).effectivePrice
    }

    val subtotal: Double get() = effectiveUnitPrice() * quantity
    val sellerProfitSubtotal: Double get() = product.effectiveSellerProfitPerUnit() * quantity
}

data class KazitaSessionUser(
    val email: String,
    val displayName: String,
    val uid: String = "",
    val role: KazitaRole,
    val activeStoreId: String,
    val activeMemberId: String = "",
    val isCloudAuthenticated: Boolean = false,
    val isPendingAccessReview: Boolean = false,
    val isRejectedAccess: Boolean = false
)

object AppVersionUtils {
    fun announcementDismissKey(ann: AppAnnouncementConfig): String =
        "${ann.id}_${ann.publishedAtMs}_${ann.recommendedVersionCode}_${ann.minimumVersionCode}"

    fun matchesAnnouncementScope(
        ann: AppAnnouncementConfig,
        activeStoreId: String?,
        userRole: KazitaRole?
    ): Boolean = when (ann.scope) {
        AnnouncementScope.ALL -> true
        AnnouncementScope.OWNERS_ADMINS ->
            userRole == KazitaRole.OWNER || userRole == KazitaRole.ADMIN
        AnnouncementScope.STORE ->
            !activeStoreId.isNullOrBlank() && ann.targetStoreId == activeStoreId
    }

    fun evaluateAnnouncementGate(
        announcements: List<AppAnnouncementConfig>,
        activeStoreId: String?,
        userRole: KazitaRole? = null,
        isSuperuserInMaster: Boolean = false,
        installedVersionCode: Int,
        installedVersionName: String = "",
        dismissedKeys: Set<String>
    ): AppUpdateGateState {
        // El superusuario nunca queda bloqueado por avisos ni recibe alertas de actualización.
        if (userRole == KazitaRole.SUPERUSER || isSuperuserInMaster) return AppUpdateGateState.None
        val matching = announcements
            .filter { it.active }
            .filter { ann -> matchesAnnouncementScope(ann, activeStoreId, userRole) }
            .sortedByDescending { it.publishedAtMs }

        for (ann in matching) {
            if (ann.level == AnnouncementLevel.OBLIGATORIA) {
                val mustUpdate = ann.minimumVersionCode > 0 && installedVersionCode < ann.minimumVersionCode
                if (mustUpdate) {
                    return AppUpdateGateState.MandatoryBlocked(ann)
                }
            }
        }

        for (ann in matching) {
            val dismissKey = announcementDismissKey(ann)
            val legacyDismissKey = "${ann.id}_${ann.publishedAtMs}"
            if (dismissKey in dismissedKeys || legacyDismissKey in dismissedKeys) continue
            // Comparación estrictamente numérica por versionCode; si la instalada es >= a la del aviso, no se muestra.
            if (ann.recommendedVersionCode > 0 && installedVersionCode >= ann.recommendedVersionCode) {
                continue
            }
            if (ann.level == AnnouncementLevel.RECOMENDADA) {
                return AppUpdateGateState.RecommendedPrompt(ann)
            } else if (ann.level == AnnouncementLevel.INFORMATIVO) {
                return AppUpdateGateState.InformativeBanner(ann)
            }
        }

        return AppUpdateGateState.None
    }

    fun formatWhatsAppAnnouncementMessage(
        summary: String,
        downloadUrl: String
    ): String {
        val cleanSummary = summary.trim().trimEnd('.').ifBlank { "mejoras y novedades importantes" }
        val cleanUrl = downloadUrl.trim().ifBlank { KazitaSampleData.effectiveHostingBaseUrl() }
        return "¡Hola! 😊 Salió una nueva versión de Kazita: $cleanSummary. Descargala acá: $cleanUrl. Se instala encima, no perdés nada."
    }
}

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-AR")).apply {
        maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        minimumFractionDigits = 0
    }
    return "$${formatter.format(amount)}"
}

private val PARENTHESIZED_ROLE_REGEX = Regex("\\s*\\([^)]*\\)")
private val TRAILING_ROLE_SUFFIX_REGEX = Regex(
    "(?i)\\s*(?:[-–—•|/:]+\\s*)\\b(super\\s*usuario|superusuario|superuser|dueñ[oa]|administrador[a]?|admin|vendedor[a]?)\\s*$"
)
private val PURE_ROLE_LABEL_REGEX = Regex(
    "(?i)^(super\\s*usuario|superusuario|superuser|dueñ[oa]|administrador[a]?|admin|vendedor[a]?)$"
)
private val FORBIDDEN_ROLE_WORDS_IN_NAME_REGEX = Regex(
    "(?i)\\b(dueñ[oa]|administrador[a]?|admin|vendedor[a]?|super\\s*usuario|superusuario|superuser)\\b"
)

/**
 * Limpia un nombre de persona quitando paréntesis y etiquetas de rol embebidas
 * (ej: "Leo Elizondo (Dueño)" -> "Leo Elizondo").
 */
fun sanitizeMemberDisplayName(rawName: String, fallback: String = ""): String {
    var cleaned = PARENTHESIZED_ROLE_REGEX.replace(rawName, " ")
        .replace(Regex("\\s+"), " ")
        .trim()
    val withoutTrailing = TRAILING_ROLE_SUFFIX_REGEX.replace(cleaned, "").trim()
    if (withoutTrailing.isNotBlank()) {
        cleaned = withoutTrailing
    }
    cleaned = cleaned.trim(',', '.', ':', ';', '-', '–', '—', '•', '|')
        .replace(Regex("\\s+"), " ")
        .trim()
    if (cleaned.isBlank() || (fallback.isNotBlank() && PURE_ROLE_LABEL_REGEX.matches(cleaned))) {
        val cleanFallback = PARENTHESIZED_ROLE_REGEX.replace(fallback, " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return cleanFallback.take(60)
    }
    return cleaned.take(60)
}

fun isValidEditableMemberName(rawName: String): Boolean {
    val trimmed = rawName.trim().replace(Regex("\\s+"), " ")
    if (trimmed.length !in 2..60) return false
    if ('(' in trimmed || ')' in trimmed) return false
    if (FORBIDDEN_ROLE_WORDS_IN_NAME_REGEX.containsMatchIn(trimmed)) return false
    return true
}

/**
 * Devuelve solo el primer nombre de pila de quien atiende, eliminando cualquier
 * texto entre paréntesis (como "(Dueño)", "(Administrador)", "(Dueño) (Administrador)").
 */
fun extractAttendantFirstName(rawName: String, fallback: String = "equipo"): String {
    val cleaned = sanitizeMemberDisplayName(rawName)
    val firstWord = cleaned
        .split(Regex("\\s+"))
        .firstOrNull { it.isNotBlank() }
        .orEmpty()
        .trim(',', '.', ':', ';', '-')
    return firstWord.ifBlank { fallback }
}

fun formatShortDate(epochMs: Long): String {
    if (epochMs <= 0L) return "Sin vencimiento"
    return SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-AR")).format(Date(epochMs))
}

fun formatDateTimeShort(epochMs: Long): String {
    if (epochMs <= 0L) return "Sin publicar aún"
    return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-AR")).format(Date(epochMs))
}

fun formatTimeShort(epochMs: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMs))

fun formatShortCodeDateStamp(epochMs: Long): String =
    SimpleDateFormat("yyMMdd", Locale.US).format(Date(epochMs.coerceAtLeast(1L)))

fun sanitizeWhatsappNumber(rawPhone: String): String =
    rawPhone.filter { it.isDigit() }.take(20)

sealed class WhatsappNormalizationResult {
    data class Valid(val digits: String) : WhatsappNormalizationResult()
    data class MissingCountryCode(val message: String) : WhatsappNormalizationResult()
    data class Invalid(val message: String) : WhatsappNormalizationResult()
}

/**
 * Normaliza `whatsappPhone` a solo dígitos con código de país (sin `+`, espacios ni guiones),
 * máximo 20 caracteres (y vacío permitido porque es opcional).
 * Si parece faltar código de país (empieza con `0`, tiene menos de 11 dígitos sin `+`, o < 10 dígitos),
 * solicita explícitamente incluir el código de país.
 */
fun normalizeAndValidateWhatsappPhone(rawPhone: String): WhatsappNormalizationResult {
    val trimmed = rawPhone.trim()
    if (trimmed.isEmpty()) return WhatsappNormalizationResult.Valid("")
    val digits = trimmed.filter { it.isDigit() }
    if (digits.isEmpty()) {
        return WhatsappNormalizationResult.Invalid("Ingresa solo números con código de país (ej: 5491155551234) o déjalo vacío.")
    }
    if (digits.length > 15) {
        return WhatsappNormalizationResult.Invalid("El número de WhatsApp es demasiado largo (máximo 15 dígitos).")
    }
    if (digits.startsWith("0") || digits.length < 10 || (digits.length == 10 && !trimmed.startsWith("+"))) {
        return WhatsappNormalizationResult.MissingCountryCode(
            "Parece faltar el código de país (sin 0 inicial ni signos, ej: 5491155551234 o 5215512345678)."
        )
    }
    return WhatsappNormalizationResult.Valid(digits)
}

fun hasValidWhatsappNumber(rawPhone: String): Boolean =
    normalizeAndValidateWhatsappPhone(rawPhone).let {
        it is WhatsappNormalizationResult.Valid && it.digits.isNotEmpty()
    }

private val GOOGLE_EMAIL_REGEX = Regex("^[a-z0-9._%+\\-]+@[a-z0-9.\\-]+\\.[a-z]{2,}$")

fun normalizeGoogleEmail(raw: String): String =
    raw.filterNot { it.isWhitespace() }.lowercase()

fun isValidGoogleEmail(raw: String): Boolean {
    val clean = normalizeGoogleEmail(raw)
    return clean.length in 5..120 && GOOGLE_EMAIL_REGEX.matches(clean)
}

data class MemberInviteWhatsappPayload(
    val memberName: String,
    val memberEmail: String,
    val storeName: String,
    val role: StoreMemberRole
)

fun buildTeamInviteWhatsappMessage(
    storeName: String,
    memberEmail: String,
    downloadUrl: String = KazitaSampleData.effectiveHostingBaseUrl()
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val cleanEmail = normalizeGoogleEmail(memberEmail)
    val cleanUrl = downloadUrl.trim().ifBlank { KazitaSampleData.effectiveHostingBaseUrl() }
    return "¡Hola! 😊 Te sumé a *$cleanStore* en Kazita. Descargá la app acá: $cleanUrl y entrá con Google usando $cleanEmail."
}

fun buildTeamInviteWhatsappUrl(
    storeName: String,
    memberEmail: String,
    downloadUrl: String = KazitaSampleData.effectiveHostingBaseUrl()
): String {
    val message = buildTeamInviteWhatsappMessage(
        storeName = storeName,
        memberEmail = memberEmail,
        downloadUrl = downloadUrl
    )
    val encoded = java.net.URLEncoder.encode(message, "UTF-8").replace("+", "%20")
    return "https://wa.me/?text=$encoded"
}

fun buildPendingReviewWhatsappMessage(name: String, email: String): String {
    val cleanEmail = normalizeGoogleEmail(email)
    val cleanName = name.trim().ifBlank { cleanEmail.substringBefore("@").ifBlank { "Usuario" } }
    return "¡Hola! 😊 Soy $cleanName ($cleanEmail) y pedí acceso a Kazita. ¿Me ayudás a habilitarlo?"
}

fun buildPendingReviewWhatsappUrl(rawPhone: String, name: String, email: String): String? {
    val digits = sanitizeWhatsappNumber(rawPhone)
    if (!hasValidWhatsappNumber(digits)) return null
    val message = buildPendingReviewWhatsappMessage(name, email)
    val encoded = java.net.URLEncoder.encode(message, "UTF-8").replace("+", "%20")
    return "https://wa.me/$digits?text=$encoded"
}

fun calculateRenewalExpiresAtMs(
    currentExpiresAtMs: Long,
    addDays: Int,
    nowMs: Long = System.currentTimeMillis()
): Long {
    val safeDays = addDays.coerceAtLeast(1).toLong()
    val baseMs = maxOf(nowMs, currentExpiresAtMs)
    return baseMs + safeDays * MILLIS_PER_DAY
}

fun buildPaymentReminderWhatsappMessage(
    ownerName: String,
    storeName: String,
    expiresAtMs: Long,
    ownerEmailFallback: String = ""
): String {
    val rawName = ownerName.trim().ifBlank { ownerEmailFallback.substringBefore("@").trim() }
    val firstName = extractAttendantFirstName(rawName, fallback = "equipo")
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val dateLabel = if (expiresAtMs > 0L) formatShortDate(expiresAtMs) else "pronto"
    return "¡Hola $firstName! 😊 Te escribo por la renovación de *$cleanStore* en Kazita, que vence el $dateLabel. ¿Coordinamos el pago?"
}

fun buildPaymentReminderWhatsappUrl(
    ownerPhone: String,
    ownerName: String,
    storeName: String,
    expiresAtMs: Long,
    ownerEmailFallback: String = ""
): String {
    val message = buildPaymentReminderWhatsappMessage(
        ownerName = ownerName,
        storeName = storeName,
        expiresAtMs = expiresAtMs,
        ownerEmailFallback = ownerEmailFallback
    )
    val encoded = java.net.URLEncoder.encode(message, "UTF-8").replace("+", "%20")
    val digits = sanitizeWhatsappNumber(ownerPhone)
    return if (hasValidWhatsappNumber(digits)) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
}

fun buildBlockedStoreWhatsappMessage(
    storeName: String,
    ownerName: String,
    email: String
): String {
    val cleanEmail = normalizeGoogleEmail(email)
    val rawName = ownerName.trim().ifBlank { cleanEmail.substringBefore("@").ifBlank { "Usuario" } }
    val firstName = extractAttendantFirstName(rawName, fallback = "Usuario")
    val cleanStore = storeName.trim().ifBlank { "mi tienda" }
    return "¡Hola! 😊 Soy $firstName ($cleanEmail) de *$cleanStore*. Quiero coordinar el pago para reactivar mi tienda en Kazita."
}

fun buildBlockedStoreWhatsappUrl(
    rawPhone: String,
    storeName: String,
    ownerName: String,
    email: String
): String? {
    val digits = sanitizeWhatsappNumber(rawPhone)
    if (!hasValidWhatsappNumber(digits)) return null
    val message = buildBlockedStoreWhatsappMessage(
        storeName = storeName,
        ownerName = ownerName,
        email = email
    )
    val encoded = java.net.URLEncoder.encode(message, "UTF-8").replace("+", "%20")
    return "https://wa.me/$digits?text=$encoded"
}

fun emailToClaimDocId(email: String): String {
    // ID de owner_claims: ^[a-zA-Z0-9_-]{5,260}$.
    // Normaliza correo y reemplaza @ y . por _; también sanitiza cualquier otro
    // carácter no permitido para que el ID sea siempre válido y consistente.
    val normalized = normalizeGoogleEmail(email)
    val sanitized = normalized
        .replace('@', '_')
        .replace('.', '_')
        .replace(Regex("[^a-z0-9_-]"), "_")
    return "oc_$sanitized"
}

const val MAX_DELETE_BATCH_OPS = 400

data class StoreDeletionImpact(
    val storeId: String,
    val storeName: String,
    val isCurrentlyActive: Boolean,
    val membersCount: Int = 0,
    val activeOwnersCount: Int = 0,
    val activeAdminsCount: Int = 0,
    val activeSellersCount: Int = 0,
    val productsCount: Int = 0,
    val productPrivateDocsCount: Int = 0,
    val clientsCount: Int = 0,
    val salesCount: Int = 0,
    val preOrdersCount: Int = 0,
    val auditLogsCount: Int = 0,
    val paymentsCount: Int = 0,
    val storePrivateDocsCount: Int = 0,
    val storeCodesCount: Int = 0,
    val publicCatalogDocsCount: Int = 0,
    val ownerClaimsCount: Int = 0,
    val userAccessDocsCount: Int = 0,
    val storeDocCount: Int = 1,
    val estimatedPeopleAffected: Int = 0
) {
    val totalDocuments: Int
        get() = productPrivateDocsCount +
            productsCount +
            membersCount +
            clientsCount +
            salesCount +
            preOrdersCount +
            auditLogsCount +
            paymentsCount +
            storePrivateDocsCount +
            storeCodesCount +
            publicCatalogDocsCount +
            ownerClaimsCount +
            userAccessDocsCount +
            storeDocCount

    val hasActiveOwnersOrSellers: Boolean
        get() = activeOwnersCount > 0 || activeSellersCount > 0
}

sealed class StoreDeletionState {
    data object Idle : StoreDeletionState()
    data class PreparingImpact(val storeId: String, val storeName: String) : StoreDeletionState()
    data class ReadyToConfirm(val impact: StoreDeletionImpact) : StoreDeletionState()
    data class Deleting(
        val storeId: String,
        val storeName: String,
        val stageLabel: String,
        val deletedDocs: Int,
        val totalDocsEstimate: Int
    ) : StoreDeletionState()
    data class Failed(
        val storeId: String,
        val storeName: String,
        val stageLabel: String,
        val failedPath: String,
        val errorMessage: String,
        val deletedDocs: Int,
        val totalDocsEstimate: Int
    ) : StoreDeletionState()
}

data class StoreDeletionStage<out T>(
    val stageLabel: String,
    val items: List<T>
)

data class StoreDeletionRunFailure(
    val stageLabel: String,
    val failedPath: String,
    val message: String,
    val deletedCount: Int
)

class StoreDeletionStageException(
    val failure: StoreDeletionRunFailure,
    cause: Throwable? = null
) : RuntimeException(failure.message, cause)

fun <T> chunkDeleteOperations(
    items: List<T>,
    maxBatchSize: Int = MAX_DELETE_BATCH_OPS
): List<List<T>> {
    val safeSize = maxBatchSize.coerceIn(1, MAX_DELETE_BATCH_OPS)
    if (items.isEmpty()) return emptyList()
    return items.chunked(safeSize)
}

suspend fun <T> executeStagedBatchDeletes(
    stages: List<StoreDeletionStage<T>>,
    maxBatchSize: Int = MAX_DELETE_BATCH_OPS,
    pathOf: (T) -> String,
    onProgress: (stageLabel: String, deletedSoFar: Int, totalCount: Int) -> Unit = { _, _, _ -> },
    commitBatch: suspend (List<T>) -> Unit
): Result<Int> {
    val totalCount = stages.sumOf { it.items.size }
    var deletedSoFar = 0
    for (stage in stages) {
        if (stage.items.isEmpty()) continue
        val chunks = chunkDeleteOperations(stage.items, maxBatchSize)
        for (chunk in chunks) {
            onProgress(stage.stageLabel, deletedSoFar, totalCount)
            try {
                commitBatch(chunk)
                deletedSoFar += chunk.size
                onProgress(stage.stageLabel, deletedSoFar, totalCount)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val samplePath = pathOf(chunk.first())
                val detail = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
                val errMsg = "Error en etapa '${stage.stageLabel}' (ruta: $samplePath): $detail"
                return Result.failure(
                    StoreDeletionStageException(
                        failure = StoreDeletionRunFailure(
                            stageLabel = stage.stageLabel,
                            failedPath = samplePath,
                            message = errMsg,
                            deletedCount = deletedSoFar
                        ),
                        cause = e
                    )
                )
            }
        }
    }
    return Result.success(deletedSoFar)
}

sealed class SolicitudStepActionResult {
    data object Success : SolicitudStepActionResult()
    data class StepFailed(
        val stepNumber: Int,
        val stepName: String,
        val operation: String,
        val path: String,
        val detail: String
    ) : SolicitudStepActionResult() {
        fun formattedMessage(): String =
            "Falló Paso $stepNumber ($stepName) en $operation (ruta: $path): $detail"
    }
}

sealed class SolicitudActionRetryState {
    data object Idle : SolicitudActionRetryState()

    data class ApprovalStep1Failed(
        val solicitud: AccessSolicitud,
        val candidateStore: StoreSummary,
        val initialOwner: StoreMember,
        val stepLabel: String,
        val exactError: String
    ) : SolicitudActionRetryState()

    data class ApprovalStep2Failed(
        val solicitud: AccessSolicitud,
        val createdStore: StoreSummary,
        val initialOwner: StoreMember,
        val stepLabel: String,
        val exactError: String
    ) : SolicitudActionRetryState()

    data class RejectionStep1Failed(
        val solicitudId: String,
        val targetEmail: String,
        val applicantName: String,
        val reason: String,
        val storeIdForOwnerScope: String? = null,
        val stepLabel: String,
        val exactError: String
    ) : SolicitudActionRetryState()
}

enum class GettingStartedStepId {
    SAVE_PHONE,
    ADD_PRODUCT,
    PUBLISH_CATALOG,
    SHARE_CATALOG,
    ADD_SELLER
}

data class GettingStartedStep(
    val id: GettingStartedStepId,
    val completed: Boolean
)

data class GettingStartedChecklistState(
    val steps: List<GettingStartedStep>,
    val isDismissed: Boolean = false
) {
    val totalCount: Int get() = steps.size
    val completedCount: Int get() = steps.count { it.completed }
    val isAllCompleted: Boolean get() = totalCount > 0 && completedCount == totalCount
    val shouldShowCard: Boolean get() = steps.isNotEmpty() && !isDismissed && !isAllCompleted
}

fun computeGettingStartedChecklist(
    role: KazitaRole,
    member: StoreMember?,
    products: List<KazitaProduct>,
    members: List<StoreMember>,
    hasPublishedCatalog: Boolean,
    hasSharedCatalog: Boolean,
    isDismissed: Boolean
): GettingStartedChecklistState? {
    val hasPhone = hasValidWhatsappNumber(member?.whatsappPhone.orEmpty())
    val steps = when (role) {
        KazitaRole.OWNER, KazitaRole.ADMIN -> listOf(
            GettingStartedStep(GettingStartedStepId.SAVE_PHONE, hasPhone),
            GettingStartedStep(GettingStartedStepId.ADD_PRODUCT, products.any { it.active }),
            GettingStartedStep(GettingStartedStepId.PUBLISH_CATALOG, hasPublishedCatalog),
            GettingStartedStep(GettingStartedStepId.SHARE_CATALOG, hasSharedCatalog),
            GettingStartedStep(
                GettingStartedStepId.ADD_SELLER,
                members.any { it.role == StoreMemberRole.SELLER && it.active }
            )
        )
        KazitaRole.SELLER -> listOf(
            GettingStartedStep(GettingStartedStepId.SAVE_PHONE, hasPhone),
            GettingStartedStep(GettingStartedStepId.SHARE_CATALOG, hasSharedCatalog)
        )
        KazitaRole.SUPERUSER -> return null
    }
    return GettingStartedChecklistState(steps = steps, isDismissed = isDismissed)
}

enum class WhatsNewAudience {
    ALL,
    OWNER_ADMIN,
    SELLER,
    SUPERUSER;

    fun matchesRole(role: KazitaRole): Boolean = when (this) {
        ALL -> true
        OWNER_ADMIN -> role == KazitaRole.OWNER || role == KazitaRole.ADMIN
        SELLER -> role == KazitaRole.SELLER
        SUPERUSER -> role == KazitaRole.SUPERUSER
    }

    companion object {
        fun fromRaw(raw: String?): WhatsNewAudience =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: ALL
    }
}

enum class WhatsNewDestination {
    NONE,
    DASHBOARD,
    NEW_SALE,
    STOCK,
    CATALOG,
    PRE_ORDERS,
    CLIENTS,
    SOCIAL_POST,
    ACCOUNTS_RECEIVABLE,
    CLIENT_REACTIVATION,
    DAILY_CLOSING,
    EXPENSES_CASH,
    DISCOUNT_CODES,
    QR_POSTER,
    WAITLIST,
    STORE_CARD,
    TRASH,
    BRANDING,
    INSTALLMENTS,
    PAYMENT_INFO,
    GIFT_CARDS,
    SETTINGS,
    SUPERUSER_PANEL;

    fun isAllowedFor(role: KazitaRole): Boolean = when (this) {
        NONE -> false
        DASHBOARD, DAILY_CLOSING, EXPENSES_CASH, DISCOUNT_CODES, STORE_CARD, TRASH, BRANDING, PAYMENT_INFO -> role.isStoreManager
        SUPERUSER_PANEL -> role == KazitaRole.SUPERUSER
        NEW_SALE, STOCK, CATALOG, PRE_ORDERS, CLIENTS, SOCIAL_POST,
        ACCOUNTS_RECEIVABLE, CLIENT_REACTIVATION, QR_POSTER, WAITLIST, INSTALLMENTS, GIFT_CARDS, SETTINGS -> true
    }

    companion object {
        fun fromRaw(raw: String?): WhatsNewDestination {
            val clean = raw?.trim().orEmpty()
            if (clean.isBlank()) return NONE
            return entries.firstOrNull { it.name.equals(clean, ignoreCase = true) } ?: NONE
        }
    }
}

data class WhatsNewEntry(
    val icon: String = "campaign",
    val title: String = "",
    val text: String = "",
    val audience: WhatsNewAudience = WhatsNewAudience.ALL,
    val destination: WhatsNewDestination = WhatsNewDestination.NONE
)

data class WhatsNewVersion(
    val releaseSeq: Int = 0,
    val versionName: String = "",
    val fecha: String = "",
    val important: Boolean = false,
    val entries: List<WhatsNewEntry> = emptyList()
)

data class WhatsNewPresentation(
    val installedVersionCode: Int,
    val installedVersionName: String,
    val entries: List<WhatsNewEntry>,
    val includedVersions: List<WhatsNewVersion>,
    val targetRole: KazitaRole,
    val isPreview: Boolean = false
)

data class WhatsNewEvaluationOutcome(
    val presentation: WhatsNewPresentation? = null,
    val maxReleaseSeqToSeed: Int? = null
)

object WhatsNewParser {
    const val MAX_TITLE_LENGTH = 40
    const val MAX_TEXT_LENGTH = 140
    const val MAX_MERGED_VERSIONS = 3
    const val MAX_CARDS = 6

    fun parseEntriesArray(arr: org.json.JSONArray?): List<WhatsNewEntry> {
        if (arr == null) return emptyList()
        val list = mutableListOf<WhatsNewEntry>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val title = obj.optString("title", "").trim().take(MAX_TITLE_LENGTH)
            val text = obj.optString("text", "").trim().take(MAX_TEXT_LENGTH)
            if (title.isBlank() || text.isBlank()) continue
            val icon = obj.optString("icon", "campaign").trim().ifBlank { "campaign" }
            val audience = WhatsNewAudience.fromRaw(obj.optString("audience", "ALL"))
            val destination = WhatsNewDestination.fromRaw(obj.optString("destination", ""))
            list += WhatsNewEntry(
                icon = icon,
                title = title,
                text = text,
                audience = audience,
                destination = destination
            )
        }
        return list
    }

    fun parseVersions(rawJson: String?): List<WhatsNewVersion> {
        val clean = rawJson?.trim().orEmpty()
        if (clean.isBlank()) return emptyList()
        return runCatching {
            val array = if (clean.startsWith("[")) {
                org.json.JSONArray(clean)
            } else {
                val root = org.json.JSONObject(clean)
                root.optJSONArray("versions") ?: org.json.JSONArray()
            }
            val result = mutableListOf<WhatsNewVersion>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val releaseSeq = obj.optInt("releaseSeq", 0).coerceAtLeast(0)
                val versionName = obj.optString("versionName", "").trim()
                val important = obj.optBoolean("important", false)
                if (versionName.isBlank()) continue
                if (important && releaseSeq <= 0) continue
                val fecha = obj.optString("fecha", "").ifBlank { obj.optString("date", "") }.trim()
                val entries = parseEntriesArray(obj.optJSONArray("entries"))
                result += WhatsNewVersion(
                    releaseSeq = releaseSeq,
                    versionName = versionName,
                    fecha = fecha,
                    important = important,
                    entries = entries
                )
            }
            result.sortedByDescending { it.releaseSeq }
        }.getOrDefault(emptyList())
    }

    fun loadFromAssets(context: android.content.Context, assetName: String = "whats_new.json"): List<WhatsNewVersion> {
        val raw = runCatching {
            context.assets.open(assetName).bufferedReader().use { it.readText() }
        }.getOrNull()
        return parseVersions(raw)
    }
}

fun filterWhatsNewHistoryForRole(
    versions: List<WhatsNewVersion>,
    role: KazitaRole
): List<WhatsNewVersion> = versions
    .filter { it.important && it.releaseSeq > 0 }
    .sortedByDescending { it.releaseSeq }
    .mapNotNull { ver ->
        val filteredEntries = ver.entries.filter { it.audience.matchesRole(role) }
        if (filteredEntries.isEmpty()) null else ver.copy(entries = filteredEntries)
    }

fun buildWhatsNewHighlightsEntries(
    versions: List<WhatsNewVersion>,
    role: KazitaRole? = null,
    maxItems: Int = 3
): List<WhatsNewEntry> {
    val latestImportant = versions
        .filter { it.important && it.releaseSeq > 0 }
        .sortedByDescending { it.releaseSeq }
    val pool = latestImportant.flatMap { ver ->
        ver.entries.filter { entry ->
            if (role != null) entry.audience.matchesRole(role)
            else entry.audience != WhatsNewAudience.SUPERUSER
        }
    }
    return pool.distinctBy { it.title }.take(maxItems.coerceAtLeast(1))
}

fun buildDefaultAnnouncementMessageFromWhatsNew(
    versions: List<WhatsNewVersion>
): String {
    val highlights = buildWhatsNewHighlightsEntries(versions, role = null, maxItems = 3)
    if (highlights.isEmpty()) return ""
    return highlights.joinToString(" · ") { it.title }
}

fun evaluateWhatsNewPresentation(
    versions: List<WhatsNewVersion>,
    installedVersionCode: Int,
    installedVersionName: String,
    lastSeenReleaseSeq: Int?,
    hasSeenOnboarding: Boolean,
    role: KazitaRole
): WhatsNewEvaluationOutcome {
    val importantVersions = versions.filter { it.important && it.releaseSeq > 0 }
    val maxSeq = importantVersions.maxOfOrNull { it.releaseSeq }
        ?: versions.maxOfOrNull { it.releaseSeq }
        ?: 0

    // Instalación nueva: guarda el releaseSeq máximo sin mostrar el modal de novedades.
    if (lastSeenReleaseSeq == null && !hasSeenOnboarding) {
        return WhatsNewEvaluationOutcome(presentation = null, maxReleaseSeqToSeed = maxSeq)
    }

    val baseline = lastSeenReleaseSeq ?: 0
    if (maxSeq <= baseline) {
        return WhatsNewEvaluationOutcome(presentation = null, maxReleaseSeqToSeed = null)
    }

    val matchingVersions = importantVersions
        .asSequence()
        .filter { it.releaseSeq > baseline }
        .sortedByDescending { it.releaseSeq }
        .mapNotNull { ver ->
            val roleEntries = ver.entries.filter { it.audience.matchesRole(role) }
            if (roleEntries.isEmpty()) null else ver.copy(entries = roleEntries)
        }
        .take(WhatsNewParser.MAX_MERGED_VERSIONS)
        .toList()

    if (matchingVersions.isEmpty()) {
        return WhatsNewEvaluationOutcome(presentation = null, maxReleaseSeqToSeed = null)
    }

    val mergedCards = mutableListOf<WhatsNewEntry>()
    val usedVersions = mutableListOf<WhatsNewVersion>()
    for (ver in matchingVersions) {
        if (mergedCards.size >= WhatsNewParser.MAX_CARDS) break
        val remaining = WhatsNewParser.MAX_CARDS - mergedCards.size
        val slice = ver.entries.take(remaining)
        if (slice.isNotEmpty()) {
            mergedCards += slice
            usedVersions += ver.copy(entries = slice)
        }
    }

    if (mergedCards.isEmpty()) {
        return WhatsNewEvaluationOutcome(presentation = null, maxReleaseSeqToSeed = null)
    }

    val displayVersionName = installedVersionName.trim().ifBlank {
        usedVersions.firstOrNull()?.versionName.orEmpty().ifBlank { installedVersionCode.toString() }
    }
    return WhatsNewEvaluationOutcome(
        presentation = WhatsNewPresentation(
            installedVersionCode = installedVersionCode,
            installedVersionName = displayVersionName,
            entries = mergedCards,
            includedVersions = usedVersions,
            targetRole = role,
            isPreview = false
        ),
        maxReleaseSeqToSeed = null
    )
}

fun buildWhatsNewPreviewPresentation(
    versions: List<WhatsNewVersion>,
    installedVersionCode: Int,
    installedVersionName: String,
    role: KazitaRole
): WhatsNewPresentation? {
    val roleHistory = filterWhatsNewHistoryForRole(versions, role)
        .take(WhatsNewParser.MAX_MERGED_VERSIONS)
    if (roleHistory.isEmpty()) return null
    val mergedCards = mutableListOf<WhatsNewEntry>()
    val usedVersions = mutableListOf<WhatsNewVersion>()
    for (ver in roleHistory) {
        if (mergedCards.size >= WhatsNewParser.MAX_CARDS) break
        val remaining = WhatsNewParser.MAX_CARDS - mergedCards.size
        val slice = ver.entries.take(remaining)
        if (slice.isNotEmpty()) {
            mergedCards += slice
            usedVersions += ver.copy(entries = slice)
        }
    }
    if (mergedCards.isEmpty()) return null
    val displayVersionName = installedVersionName.trim().ifBlank {
        usedVersions.firstOrNull()?.versionName.orEmpty().ifBlank { installedVersionCode.toString() }
    }
    return WhatsNewPresentation(
        installedVersionCode = installedVersionCode,
        installedVersionName = displayVersionName,
        entries = mergedCards,
        includedVersions = usedVersions,
        targetRole = role,
        isPreview = true
    )
}

// ---------------------------------------------------------------------------
// Workstreams A, B, C, D: Comprobantes, Cierre, Cuentas por cobrar y Offline
// ---------------------------------------------------------------------------

data class PartialPaymentAllocation(
    val totalAmount: Double,
    val paidAmount: Double,
    val remainingBalance: Double,
    val isFullyPaid: Boolean,
    val isValidPartial: Boolean
)

/**
 * Cálculo compartido entre "Registrar Seña" (encargos) y "Pago parcial / A cuenta" (ventas).
 */
fun computePartialPaymentAllocation(
    totalAmount: Double,
    paidAmount: Double
): PartialPaymentAllocation {
    val safeTotal = totalAmount.coerceAtLeast(0.0)
    val safePaid = paidAmount.coerceIn(0.0, safeTotal)
    val remaining = (safeTotal - safePaid).coerceAtLeast(0.0)
    return PartialPaymentAllocation(
        totalAmount = safeTotal,
        paidAmount = safePaid,
        remainingBalance = remaining,
        isFullyPaid = remaining <= 0.01,
        isValidPartial = paidAmount >= -0.01 && paidAmount <= safeTotal + 0.01
    )
}

const val SALE_PAYMENT_ENTRY_PAYMENT = "PAYMENT"
const val SALE_PAYMENT_ENTRY_VOID = "VOID"

@Keep
@IgnoreExtraProperties
data class SalePaymentRecord(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val saleId: String = "",
    val clientId: String = "",
    val saleSellerEmail: String = "",
    val entryType: String = SALE_PAYMENT_ENTRY_PAYMENT,
    val amount: Double = 0.0,
    val paymentMethodRaw: String = SalePaymentMethod.EFECTIVO.name,
    val note: String = "",
    val voidedPaymentId: String = "",
    val recordedByUid: String = "",
    val recordedByEmail: String = "",
    val recordedByName: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val paymentMethod: SalePaymentMethod get() = SalePaymentMethod.fromRaw(paymentMethodRaw)
    val isVoidEntry: Boolean get() = entryType.equals(SALE_PAYMENT_ENTRY_VOID, ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class StoreDailySummary(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val dayKey: String = "",
    val salesCount: Long = 0L,
    val totalSold: Double = 0.0,
    val totalCollected: Double = 0.0,
    val totalCreditCreated: Double = 0.0,
    val collectionsRecovered: Double = 0.0,
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun formatDayKey(epochMs: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(epochMs.coerceAtLeast(1L)))

data class PendingOfflineSaleLine(
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val sellerProfitPerUnit: Double,
    val variantId: String = "",
    val variantLabel: String = ""
) {
    val subtotal: Double get() = unitPrice * quantity
}

data class PendingOfflineSaleRecord(
    val localId: String,
    val storeId: String,
    val clientId: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val paymentMethodRaw: String = SalePaymentMethod.EFECTIVO.name,
    val paymentStatusRaw: String = SalePaymentStatus.PAGADA.name,
    val amountPaid: Double = 0.0,
    val lines: List<PendingOfflineSaleLine> = emptyList(),
    val sellerId: String = "",
    val sellerEmail: String = "",
    val sellerName: String = "",
    val totalAmount: Double = 0.0,
    val sellerProfitEarned: Double = 0.0,
    val discountCode: String = "",
    val discountAmount: Double = 0.0,
    val promoDiscountAmount: Double = 0.0,
    val promoSummary: String = "",
    val source: String = "",
    val sourceRef: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val errorMessage: String = "",
    val retryCount: Int = 0
)

/**
 * Construye el texto de comprobante para WhatsApp en tono rioplatense cercano.
 * NUNCA incluye roles (Dueño/Admin/Vendedor), costos, ganancia ni comisión.
 */
fun buildSaleReceiptWhatsappText(
    sale: KazitaSale,
    storeName: String,
    fallbackAttendant: String = "equipo",
    paymentInfo: StorePaymentInfo? = null,
    bankInfoVisibility: ReceiptBankInfoVisibility = ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val firstName = extractAttendantFirstName(sale.sellerName, fallback = fallbackAttendant)
    val lines = sale.resolvedLineItems()
    val pending = sale.resolvedBalancePending()
    val paid = sale.resolvedAmountPaid()
    val sb = StringBuilder()
    sb.append("¡Gracias por tu compra en *").append(cleanStore).append("*! 😊 Te dejo el detalle:\n")
    sb.append("Comprobante: ").append(sale.shortReceiptCode()).append("\n")
    sb.append("Fecha: ").append(formatDateTimeShort(sale.createdAtMs)).append("\n")
    if (sale.clientName.isNotBlank()) {
        sb.append("Cliente: ").append(sale.clientName.trim()).append("\n")
    }
    if (lines.isNotEmpty()) {
        lines.forEach { line ->
            val pricePart = if (line.subtotal > 0.0) " – ${formatCurrency(line.subtotal)}" else ""
            val promoPart = if (line.promoDiscount > 0.01) " (promo -${formatCurrency(line.promoDiscount)})" else ""
            sb.append("• ").append(line.quantity).append(" x ").append(line.productName).append(pricePart).append(promoPart).append("\n")
        }
    } else if (sale.itemsSummary.isNotBlank()) {
        sb.append("• ").append(sale.itemsSummary.trim()).append("\n")
    }
    val totalLinePromos = lines.sumOf { it.promoDiscount.coerceAtLeast(0.0) }
    val resolvedPromoDiscount = maxOf(sale.promoDiscountAmount, totalLinePromos)
    if (resolvedPromoDiscount > 0.01) {
        val label = sale.promoSummary.trim().ifBlank { "aplicadas" }
        sb.append("Promociones (").append(label).append("): -").append(formatCurrency(resolvedPromoDiscount)).append("\n")
    }
    if (sale.discountAmount > 0.01) {
        val codeLabel = sale.discountCode.trim().ifBlank { "PROMO" }
        sb.append("Descuento (").append(codeLabel).append("): -").append(formatCurrency(sale.discountAmount)).append("\n")
    }
    val methodLabel = sale.paymentMethodLabel.trim().ifBlank { sale.resolvedPaymentMethod().label }
    if (kotlin.math.abs(sale.paymentAdjustment) >= 0.5) {
        val lower = methodLabel.lowercase()
        if (sale.paymentAdjustment < 0.0) {
            sb.append("Descuento por ").append(lower).append(": −")
                .append(formatCurrency(kotlin.math.abs(sale.paymentAdjustment))).append("\n")
        } else {
            sb.append("Recargo por ").append(lower).append(": +")
                .append(formatCurrency(sale.paymentAdjustment)).append("\n")
        }
    }
    sb.append("Total: *").append(formatCurrency(sale.totalAmount)).append("*\n")
    sb.append("Forma de pago: ").append(methodLabel).append("\n")
    if (pending > 0.01) {
        sb.append("Pagado: ").append(formatCurrency(paid))
            .append(" • Saldo pendiente: *").append(formatCurrency(pending)).append("*\n")
    }
    sale.installmentPlan?.let { plan ->
        val nextItem = evaluateSaleInstallments(sale, emptyList()).firstOrNull { it.status != InstallmentStatus.PAID }
        sb.append("Plan de cuotas: ").append(plan.count).append(" cuotas (").append(plan.frequency.label).append(")")
        if (nextItem != null) {
            sb.append(" • Próxima: #").append(nextItem.item.number)
                .append(" vence ").append(formatShortDate(nextItem.item.dueAtMs))
                .append(" (").append(formatCurrency(nextItem.remainingAmount)).append(")")
        }
        sb.append("\n")
    }
    if (sale.giftCardCode.isNotBlank() && sale.giftCardAppliedAmount > 0.01) {
        sb.append("Vale ").append(sale.giftCardCode).append(": -")
            .append(formatCurrency(sale.giftCardAppliedAmount)).append("\n")
    }
    if (paymentInfo != null && shouldShowBankInfoOnReceipt(bankInfoVisibility, pending, paymentInfo)) {
        sb.append("\n*Datos para transferir:*\n")
        if (paymentInfo.alias.isNotBlank()) sb.append("Alias: ").append(paymentInfo.alias.trim()).append("\n")
        if (paymentInfo.holderName.isNotBlank()) sb.append("Titular: ").append(paymentInfo.holderName.trim()).append("\n")
        if (paymentInfo.bankName.isNotBlank()) sb.append("Banco: ").append(paymentInfo.bankName.trim()).append("\n")
        if (paymentInfo.cbuCvu.isNotBlank()) sb.append("CBU/CVU: ").append(paymentInfo.cbuCvu.trim()).append("\n")
    }
    sb.append("Te atendió: ").append(firstName)
    return sb.toString().trim()
}

fun buildDebtReminderWhatsappText(
    clientName: String,
    pendingBalance: Double,
    storeName: String,
    bankAlias: String = "",
    holderName: String = ""
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val firstName = extractAttendantFirstName(clientName, fallback = "ahí")
    val bankPart = buildString {
        if (bankAlias.trim().isNotBlank()) {
            append(" Podés transferir al alias *").append(bankAlias.trim()).append("*")
            if (holderName.trim().isNotBlank()) append(" (").append(holderName.trim()).append(")")
            append(".")
        }
    }
    return "¡Hola $firstName! 😊 Te recuerdo que tenés un saldo de ${formatCurrency(pendingBalance)} en *$cleanStore*.$bankPart ¿Cuándo coordinamos?"
}

fun buildDebtReminderWhatsappUrl(
    rawPhone: String,
    clientName: String,
    pendingBalance: Double,
    storeName: String,
    bankAlias: String = "",
    holderName: String = ""
): String {
    val text = buildDebtReminderWhatsappText(clientName, pendingBalance, storeName, bankAlias, holderName)
    val encoded = java.net.URLEncoder.encode(text, "UTF-8").replace("+", "%20")
    val digits = sanitizeWhatsappNumber(rawPhone)
    return if (hasValidWhatsappNumber(digits)) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
}

enum class ClosingPeriod(val label: String, val isLargeRange: Boolean = false) {
    TODAY("Hoy", false),
    YESTERDAY("Ayer", false),
    WEEK("Esta semana", true),
    MONTH("Este mes", true)
}

fun closingPeriodRangeMs(
    period: ClosingPeriod,
    nowMs: Long = System.currentTimeMillis()
): Pair<Long, Long> {
    val cal = java.util.Calendar.getInstance(Locale.forLanguageTag("es-AR")).apply {
        firstDayOfWeek = java.util.Calendar.MONDAY
        timeInMillis = nowMs
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val endOfToday = java.util.Calendar.getInstance(Locale.forLanguageTag("es-AR")).apply {
        timeInMillis = nowMs
        set(java.util.Calendar.HOUR_OF_DAY, 23)
        set(java.util.Calendar.MINUTE, 59)
        set(java.util.Calendar.SECOND, 59)
        set(java.util.Calendar.MILLISECOND, 999)
    }.timeInMillis

    return when (period) {
        ClosingPeriod.TODAY -> cal.timeInMillis to endOfToday
        ClosingPeriod.YESTERDAY -> {
            val endYesterday = cal.timeInMillis - 1L
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            cal.timeInMillis to endYesterday
        }
        ClosingPeriod.WEEK -> {
            val dow = cal.get(java.util.Calendar.DAY_OF_WEEK)
            val diffToMonday = if (dow == java.util.Calendar.SUNDAY) 6 else (dow - java.util.Calendar.MONDAY)
            cal.add(java.util.Calendar.DAY_OF_YEAR, -diffToMonday)
            cal.timeInMillis to endOfToday
        }
        ClosingPeriod.MONTH -> {
            cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
            cal.timeInMillis to endOfToday
        }
    }
}

fun closingPreviousPeriodRangeMs(
    period: ClosingPeriod,
    nowMs: Long = System.currentTimeMillis()
): Pair<Long, Long> {
    val (curStart, _) = closingPeriodRangeMs(period, nowMs)
    val cal = java.util.Calendar.getInstance(Locale.forLanguageTag("es-AR")).apply {
        firstDayOfWeek = java.util.Calendar.MONDAY
        timeInMillis = curStart
    }
    return when (period) {
        ClosingPeriod.TODAY, ClosingPeriod.YESTERDAY -> {
            val prevEnd = curStart - 1L
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            cal.timeInMillis to prevEnd
        }
        ClosingPeriod.WEEK -> {
            val prevEnd = curStart - 1L
            cal.add(java.util.Calendar.WEEK_OF_YEAR, -1)
            cal.timeInMillis to prevEnd
        }
        ClosingPeriod.MONTH -> {
            val prevEnd = curStart - 1L
            cal.add(java.util.Calendar.MONTH, -1)
            cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
            cal.timeInMillis to prevEnd
        }
    }
}

data class TopSoldProductStat(
    val productId: String,
    val productName: String,
    val unitsSold: Int,
    val revenue: Double
)

data class SellerClosingStats(
    val sellerKey: String,
    val sellerName: String,
    val salesCount: Int,
    val totalSold: Double,
    val collected: Double,
    val onCredit: Double,
    val commissionEarned: Double,
    val netProfitContribution: Double
)

data class ClosingBarChartBucket(
    val label: String,
    val salesTotal: Double,
    val expensesTotal: Double,
    val netProfitTotal: Double
)

data class DailyClosingSummary(
    val period: ClosingPeriod,
    val startMs: Long,
    val endMs: Long,
    val salesCount: Int,
    val totalSold: Double,
    val totalCollected: Double,
    val totalOnCredit: Double,
    val estimatedCostTotal: Double,
    val totalSellerCommissions: Double,
    val totalExpenses: Double = 0.0,
    val grossProfitBeforeExpenses: Double = 0.0,
    val netProfit: Double,
    val paymentMethodBreakdown: Map<SalePaymentMethod, Double>,
    val expensesByCategory: Map<ExpenseCategory, Double> = emptyMap(),
    val previousPeriodSold: Double = 0.0,
    val previousPeriodExpenses: Double = 0.0,
    val previousPeriodNetProfit: Double = 0.0,
    val chartBuckets: List<ClosingBarChartBucket> = emptyList(),
    val topProducts: List<TopSoldProductStat>,
    val sellerStats: List<SellerClosingStats>,
    val noRotationProducts: List<KazitaProduct>,
    val returnsCount: Int = 0,
    val totalReturns: Double = 0.0,
    val netSales: Double = totalSold,
    val giftCardsSoldCount: Int = 0,
    val giftCardsSoldTotal: Double = 0.0,
    val paymentMethodDiscountsTotal: Double = 0.0,
    val paymentMethodSurchargesTotal: Double = 0.0
)

fun computeDailyClosingSummary(
    period: ClosingPeriod,
    allStoreSales: List<KazitaSale>,
    allStoreProducts: List<KazitaProduct>,
    isSellerOnly: Boolean,
    currentUserEmail: String,
    allStoreExpenses: List<KazitaExpense> = emptyList(),
    allStoreReturns: List<KazitaReturn> = emptyList(),
    nowMs: Long = System.currentTimeMillis()
): DailyClosingSummary {
    val (startMs, endMs) = closingPeriodRangeMs(period, nowMs)
    val (prevStartMs, prevEndMs) = closingPreviousPeriodRangeMs(period, nowMs)
    val cleanUserEmail = normalizeGoogleEmail(currentUserEmail)
    val scopedAllSales = if (isSellerOnly) {
        allStoreSales.filter { normalizeGoogleEmail(it.sellerEmail) == cleanUserEmail }
    } else {
        allStoreSales
    }
    val scopedAllReturns = if (isSellerOnly) {
        allStoreReturns.filter { normalizeGoogleEmail(it.sellerEmail) == cleanUserEmail }
    } else {
        allStoreReturns
    }
    val periodSales = scopedAllSales.filter { it.createdAtMs in startMs..endMs }
    val prevPeriodSales = scopedAllSales.filter { it.createdAtMs in prevStartMs..prevEndMs }
    val periodReturns = scopedAllReturns.filter { it.createdAtMs in startMs..endMs }
    val prevPeriodReturns = scopedAllReturns.filter { it.createdAtMs in prevStartMs..prevEndMs }
    val productsById = allStoreProducts.associateBy { it.id }

    var totalSold = 0.0
    var totalCollected = 0.0
    var totalOnCredit = 0.0
    var estimatedCostTotal = 0.0
    var totalSellerCommissions = 0.0
    val methodTotals = SalePaymentMethod.entries.associateWith { 0.0 }.toMutableMap()

    data class ProdAccum(val id: String, val name: String, var qty: Int = 0, var rev: Double = 0.0)
    val productMap = linkedMapOf<String, ProdAccum>()

    data class SellerAccum(
        val key: String,
        val name: String,
        var count: Int = 0,
        var sold: Double = 0.0,
        var collected: Double = 0.0,
        var credit: Double = 0.0,
        var comm: Double = 0.0,
        var net: Double = 0.0
    )
    val sellerMap = linkedMapOf<String, SellerAccum>()

    var productSalesCount = 0
    var giftCardsSoldCount = 0
    var giftCardsSoldTotal = 0.0
    var paymentMethodDiscountsTotal = 0.0
    var paymentMethodSurchargesTotal = 0.0

    periodSales.forEach { sale ->
        val soldAmt = sale.totalAmount.coerceAtLeast(0.0)
        val paidAmt = sale.resolvedAmountPaid()
        val pendingAmt = sale.resolvedBalancePending()
        val method = sale.resolvedPaymentMethod()
        if (isGiftCardSale(sale)) {
            giftCardsSoldCount += 1
            giftCardsSoldTotal += soldAmt
            if (paidAmt > 0.0) {
                methodTotals[method] = (methodTotals[method] ?: 0.0) + paidAmt
            }
            return@forEach
        }
        productSalesCount += 1
        totalSold += soldAmt
        totalCollected += paidAmt
        totalOnCredit += pendingAmt
        totalSellerCommissions += sale.sellerProfitEarned.coerceAtLeast(0.0)
        if (sale.paymentAdjustment < -0.01) {
            paymentMethodDiscountsTotal += kotlin.math.abs(sale.paymentAdjustment)
        } else if (sale.paymentAdjustment > 0.01) {
            paymentMethodSurchargesTotal += sale.paymentAdjustment
        }
        if (sale.giftCardAppliedAmount > 0.01) {
            val valePart = minOf(paidAmt, sale.giftCardAppliedAmount)
            val otherPart = (paidAmt - valePart).coerceAtLeast(0.0)
            methodTotals[SalePaymentMethod.VALE] = (methodTotals[SalePaymentMethod.VALE] ?: 0.0) + valePart
            if (otherPart > 0.01) {
                methodTotals[method] = (methodTotals[method] ?: 0.0) + otherPart
            }
        } else if (paidAmt > 0.0) {
            methodTotals[method] = (methodTotals[method] ?: 0.0) + paidAmt
        }

        val lines = sale.resolvedLineItems()
        var saleCost = 0.0
        lines.forEach { line ->
            val pKey = line.productId.ifBlank { line.productName.trim().lowercase() }
            if (pKey.isNotBlank()) {
                val acc = productMap.getOrPut(pKey) {
                    ProdAccum(id = line.productId, name = line.productName.ifBlank { "Producto" })
                }
                acc.qty += line.quantity.coerceAtLeast(1)
                acc.rev += line.subtotal.coerceAtLeast(0.0)
            }
            if (!isSellerOnly) {
                val matchedProd = if (line.productId.isNotBlank()) productsById[line.productId]
                else allStoreProducts.firstOrNull { it.name.equals(line.productName, ignoreCase = true) }
                if (matchedProd != null && matchedProd.unitCost > 0.0) {
                    saleCost += matchedProd.unitCost * line.quantity.coerceAtLeast(1)
                }
            }
        }
        estimatedCostTotal += saleCost

        val sKey = normalizeGoogleEmail(sale.sellerEmail).ifBlank { sale.sellerId.ifBlank { sale.sellerName } }
        val sAcc = sellerMap.getOrPut(sKey) {
            SellerAccum(
                key = sKey,
                name = extractAttendantFirstName(sale.sellerName.ifBlank { sale.sellerEmail.substringBefore("@") }, "Equipo")
            )
        }
        sAcc.count += 1
        sAcc.sold += soldAmt
        sAcc.collected += paidAmt
        sAcc.credit += pendingAmt
        sAcc.comm += sale.sellerProfitEarned.coerceAtLeast(0.0)
        sAcc.net += (soldAmt - saleCost - sale.sellerProfitEarned.coerceAtLeast(0.0))
    }

    val totalReturns = periodReturns.sumOf { it.totalReturnedAmount.coerceAtLeast(0.0) }
    val totalExchangeRevenue = periodReturns.sumOf { it.exchangeTotalAmount.coerceAtLeast(0.0) }
    val totalCommissionsReversed = periodReturns.sumOf { it.commissionReversed.coerceAtLeast(0.0) }
    val netSales = (totalSold - totalReturns + totalExchangeRevenue).coerceAtLeast(0.0)
    val effectiveSellerCommissions = (totalSellerCommissions - totalCommissionsReversed).coerceAtLeast(0.0)

    val scopedExpenses = if (isSellerOnly) emptyList() else allStoreExpenses
    val periodExpenses = scopedExpenses.filter { it.expenseDateMs in startMs..endMs }
    val prevPeriodExpensesList = scopedExpenses.filter { it.expenseDateMs in prevStartMs..prevEndMs }
    val totalExpenses = periodExpenses.sumOf { it.amount.coerceAtLeast(0.0) }
    val expensesByCategory = periodExpenses
        .groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount.coerceAtLeast(0.0) } }
        .filter { it.value > 0.0 }

    val grossProfitBeforeExpenses = if (isSellerOnly) 0.0 else (netSales - estimatedCostTotal - effectiveSellerCommissions)
    val netProfit = if (isSellerOnly) 0.0 else (grossProfitBeforeExpenses - totalExpenses)

    val prevSold = prevPeriodSales.sumOf { it.totalAmount.coerceAtLeast(0.0) }
    val prevReturnsTotal = prevPeriodReturns.sumOf { it.totalReturnedAmount.coerceAtLeast(0.0) }
    val prevExchangeTotal = prevPeriodReturns.sumOf { it.exchangeTotalAmount.coerceAtLeast(0.0) }
    val prevNetSales = (prevSold - prevReturnsTotal + prevExchangeTotal).coerceAtLeast(0.0)
    val prevExpensesTotal = prevPeriodExpensesList.sumOf { it.amount.coerceAtLeast(0.0) }
    val prevEstimatedCost = if (isSellerOnly) 0.0 else prevPeriodSales.sumOf { sale ->
        sale.resolvedLineItems().sumOf { line ->
            val matched = if (line.productId.isNotBlank()) productsById[line.productId]
            else allStoreProducts.firstOrNull { it.name.equals(line.productName, ignoreCase = true) }
            (matched?.unitCost?.takeIf { it > 0.0 } ?: 0.0) * line.quantity.coerceAtLeast(1)
        }
    }
    val prevCommissions = (prevPeriodSales.sumOf { it.sellerProfitEarned.coerceAtLeast(0.0) } -
        prevPeriodReturns.sumOf { it.commissionReversed.coerceAtLeast(0.0) }).coerceAtLeast(0.0)
    val prevNetProfit = if (isSellerOnly) 0.0 else (prevNetSales - prevEstimatedCost - prevCommissions - prevExpensesTotal)

    val chartBuckets = listOf(
        ClosingBarChartBucket(
            label = "Anterior",
            salesTotal = prevNetSales,
            expensesTotal = if (isSellerOnly) 0.0 else prevExpensesTotal,
            netProfitTotal = prevNetProfit
        ),
        ClosingBarChartBucket(
            label = period.label,
            salesTotal = netSales,
            expensesTotal = if (isSellerOnly) 0.0 else totalExpenses,
            netProfitTotal = netProfit
        )
    )

    val noRotation = if (isSellerOnly) {
        emptyList()
    } else {
        val cutoff30d = nowMs - 30L * MILLIS_PER_DAY
        val recentSales = allStoreSales.filter { it.createdAtMs >= cutoff30d }
        val soldProductIds = hashSetOf<String>()
        val soldProductNames = hashSetOf<String>()
        recentSales.forEach { s ->
            s.resolvedLineItems().forEach { line ->
                if (line.productId.isNotBlank()) soldProductIds.add(line.productId)
                if (line.productName.isNotBlank()) soldProductNames.add(line.productName.trim().lowercase())
            }
        }
        allStoreProducts.filter { prod ->
            prod.active &&
                prod.id !in soldProductIds &&
                prod.name.trim().lowercase() !in soldProductNames
        }.sortedBy { it.name.lowercase() }
    }

    return DailyClosingSummary(
        period = period,
        startMs = startMs,
        endMs = endMs,
        salesCount = productSalesCount,
        totalSold = totalSold,
        totalCollected = totalCollected,
        totalOnCredit = totalOnCredit,
        estimatedCostTotal = estimatedCostTotal,
        totalSellerCommissions = effectiveSellerCommissions,
        totalExpenses = totalExpenses,
        grossProfitBeforeExpenses = grossProfitBeforeExpenses,
        netProfit = netProfit,
        paymentMethodBreakdown = methodTotals,
        expensesByCategory = expensesByCategory,
        previousPeriodSold = prevNetSales,
        previousPeriodExpenses = prevExpensesTotal,
        previousPeriodNetProfit = prevNetProfit,
        chartBuckets = chartBuckets,
        topProducts = productMap.values
            .sortedWith(compareByDescending<ProdAccum> { it.qty }.thenByDescending { it.rev })
            .take(5)
            .map { TopSoldProductStat(it.id, it.name, it.qty, it.rev) },
        sellerStats = sellerMap.values
            .sortedByDescending { it.sold }
            .map {
                SellerClosingStats(
                    sellerKey = it.key,
                    sellerName = it.name,
                    salesCount = it.count,
                    totalSold = it.sold,
                    collected = it.collected,
                    onCredit = it.credit,
                    commissionEarned = it.comm,
                    netProfitContribution = it.net
                )
            },
        noRotationProducts = noRotation,
        returnsCount = periodReturns.size,
        totalReturns = totalReturns,
        netSales = netSales,
        giftCardsSoldCount = giftCardsSoldCount,
        giftCardsSoldTotal = giftCardsSoldTotal,
        paymentMethodDiscountsTotal = paymentMethodDiscountsTotal,
        paymentMethodSurchargesTotal = paymentMethodSurchargesTotal
    )
}

/**
 * Texto resumen de Cierre del día para WhatsApp.
 * Nunca incluye costos/ganancia/gastos si es vendedor o si la visibilidad de valores está oculta.
 */
fun buildDailyClosingWhatsappText(
    summary: DailyClosingSummary,
    storeName: String,
    isSellerOnly: Boolean,
    hideSensitiveValues: Boolean
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val sb = StringBuilder()
    sb.append("📊 *Cierre de ${summary.period.label} - $cleanStore*\n")
    sb.append("Ventas: ${summary.salesCount}\n")
    sb.append("Total vendido: *${formatCurrency(summary.totalSold)}*\n")
    if (summary.returnsCount > 0 || summary.totalReturns > 0.01) {
        sb.append("Devoluciones (${summary.returnsCount}): −${formatCurrency(summary.totalReturns)}\n")
        sb.append("Ventas netas: *${formatCurrency(summary.netSales)}*\n")
    }
    sb.append("Cobrado: ${formatCurrency(summary.totalCollected)} • A cuenta: ${formatCurrency(summary.totalOnCredit)}\n")
    val nonZeroMethods = summary.paymentMethodBreakdown.filter { it.value > 0.01 }
    if (nonZeroMethods.isNotEmpty()) {
        sb.append("Formas de pago:\n")
        nonZeroMethods.forEach { (method, amt) ->
            sb.append("• ${method.label}: ${formatCurrency(amt)}\n")
        }
    }
    if (!isSellerOnly && !hideSensitiveValues) {
        if (summary.totalExpenses > 0.01) {
            sb.append("Gastos del período: ${formatCurrency(summary.totalExpenses)}\n")
        }
        sb.append("Ganancia neta: *${formatCurrency(summary.netProfit)}*\n")
    } else if (isSellerOnly && !hideSensitiveValues && summary.totalSellerCommissions > 0.0) {
        sb.append("Tu comisión estimada: *${formatCurrency(summary.totalSellerCommissions)}*\n")
    }
    if (summary.topProducts.isNotEmpty()) {
        sb.append("Más vendidos:\n")
        summary.topProducts.take(3).forEach { p ->
            sb.append("• ${p.unitsSold} x ${p.productName}\n")
        }
    }
    return sb.toString().trim()
}

enum class ReceivableSortOrder(val label: String) {
    HIGHEST_BALANCE("Mayor saldo"),
    OLDEST_DEBT("Más antiguo")
}

data class ReceivableClientRow(
    val client: StoreClient,
    val totalPendingBalance: Double,
    val unpaidSales: List<KazitaSale>,
    val oldestUnpaidAtMs: Long
)

// ---------------------------------------------------------------------------
// Workstream C: Códigos de descuento
// ---------------------------------------------------------------------------

enum class DiscountCodeType(val label: String) {
    PERCENT("Porcentaje (%)"),
    FIXED("Monto fijo ($)");

    companion object {
        fun fromRaw(raw: String?): DiscountCodeType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PERCENT
    }
}

enum class DiscountScopeType(val label: String) {
    ALL("Toda la tienda"),
    SELECTED_PRODUCTS("Productos elegidos");

    companion object {
        fun fromRaw(raw: String?): DiscountScopeType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ALL
    }
}

@Keep
@IgnoreExtraProperties
data class DiscountCode(
    @DocumentId val code: String = "",
    val storeId: String = "",
    val typeRaw: String = DiscountCodeType.PERCENT.name,
    val value: Double = 0.0,
    val active: Boolean = true,
    val startsAtMs: Long = 0L,
    val endsAtMs: Long = 0L,
    val maxUses: Int = 0,
    val usedCount: Int = 0,
    val minPurchase: Double = 0.0,
    val scopeRaw: String = DiscountScopeType.ALL.name,
    val productIds: List<String> = emptyList(),
    val allowStacking: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = createdAtMs,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = "",
    val effectsReverted: TrashEffectsReverted? = null,
    val effectsSummary: String = ""
) {
    val type: DiscountCodeType get() = DiscountCodeType.fromRaw(typeRaw)
    val scope: DiscountScopeType get() = DiscountScopeType.fromRaw(scopeRaw)

    fun valueSummary(): String = when (type) {
        DiscountCodeType.PERCENT -> "${value.toInt()}% OFF"
        DiscountCodeType.FIXED -> "${formatCurrency(value)} OFF"
    }
}

fun normalizeDiscountCode(raw: String): String =
    raw.trim().uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(12)

fun isValidDiscountCodeFormat(raw: String): Boolean =
    raw.length in 4..12 && raw.all { it in 'A'..'Z' || it in '0'..'9' }

fun suggestDiscountCodeFromStoreName(storeName: String, suffix: String = "10"): String {
    val letters = java.text.Normalizer.normalize(storeName, java.text.Normalizer.Form.NFD)
        .replace(Regex("[^\\p{ASCII}]"), "")
        .uppercase()
        .filter { it in 'A'..'Z' }
        .take(5)
        .ifBlank { "KAZ" }
    val digits = suffix.filter { it.isDigit() }.ifBlank { "10" }
    val combined = (letters + digits).take(12)
    return if (combined.length >= 4) combined else combined.padEnd(4, '0')
}

sealed class DiscountEvaluationResult {
    data class Applied(
        val discountCode: DiscountCode,
        val discountAmount: Double,
        val finalTotal: Double,
        val eligibleSubtotal: Double
    ) : DiscountEvaluationResult()

    data class Invalid(val reason: String) : DiscountEvaluationResult()
}

fun evaluateDiscountCodeForCart(
    rawInput: String,
    codes: List<DiscountCode>,
    cartLines: List<CartLineItem>,
    nowMs: Long = System.currentTimeMillis()
): DiscountEvaluationResult {
    val normalized = normalizeDiscountCode(rawInput)
    if (normalized.isBlank()) {
        return DiscountEvaluationResult.Invalid("Ingresá un código de descuento.")
    }
    if (cartLines.isEmpty()) {
        return DiscountEvaluationResult.Invalid("Agregá productos antes de aplicar un código.")
    }
    val matched = codes.firstOrNull { normalizeDiscountCode(it.code) == normalized }
        ?: return DiscountEvaluationResult.Invalid("No encontramos el código $normalized en esta tienda.")
    if (!matched.active) {
        return DiscountEvaluationResult.Invalid("El código $normalized está desactivado.")
    }
    if (matched.startsAtMs > 0L && nowMs < matched.startsAtMs) {
        return DiscountEvaluationResult.Invalid("El código $normalized recién entra en vigencia el ${formatShortDate(matched.startsAtMs)}.")
    }
    if (matched.endsAtMs > 0L && nowMs > matched.endsAtMs) {
        return DiscountEvaluationResult.Invalid("El código $normalized venció el ${formatShortDate(matched.endsAtMs)}.")
    }
    if (matched.maxUses > 0 && matched.usedCount >= matched.maxUses) {
        return DiscountEvaluationResult.Invalid("El código $normalized ya alcanzó su límite de usos (${matched.maxUses}).")
    }

    val cartSubtotal = cartLines.sumOf { line -> line.effectiveUnitPrice(nowMs) * line.quantity }.coerceAtLeast(0.0)
    if (matched.minPurchase > 0.0 && cartSubtotal + 0.005 < matched.minPurchase) {
        return DiscountEvaluationResult.Invalid("Requiere compra mínima de ${formatCurrency(matched.minPurchase)}.")
    }

    val scopedLines = if (matched.scope == DiscountScopeType.SELECTED_PRODUCTS && matched.productIds.isNotEmpty()) {
        cartLines.filter { it.product.id in matched.productIds }
    } else {
        cartLines
    }
    if (scopedLines.isEmpty()) {
        return DiscountEvaluationResult.Invalid("El código $normalized no aplica a los productos elegidos.")
    }

    val eligibleLines = if (matched.allowStacking) {
        scopedLines
    } else {
        scopedLines.filterNot { it.product.resolveEffectivePrice(nowMs).hasActiveOffer }
    }
    if (eligibleLines.isEmpty()) {
        return DiscountEvaluationResult.Invalid("El código $normalized no se combina con productos que ya tienen oferta.")
    }

    val eligibleSubtotal = eligibleLines.sumOf { line -> line.effectiveUnitPrice(nowMs) * line.quantity }.coerceAtLeast(0.0)
    if (eligibleSubtotal <= 0.0) {
        return DiscountEvaluationResult.Invalid("El subtotal elegible es $0.")
    }

    val rawDiscount = when (matched.type) {
        DiscountCodeType.PERCENT -> eligibleSubtotal * (matched.value.coerceIn(0.0, 100.0) / 100.0)
        DiscountCodeType.FIXED -> minOf(matched.value.coerceAtLeast(0.0), eligibleSubtotal)
    }
    val roundedDiscount = (kotlin.math.round(rawDiscount * 100.0) / 100.0).coerceIn(0.0, cartSubtotal)
    if (roundedDiscount <= 0.0) {
        return DiscountEvaluationResult.Invalid("El código no genera descuento sobre esta compra.")
    }
    val finalTotal = (kotlin.math.round((cartSubtotal - roundedDiscount) * 100.0) / 100.0).coerceAtLeast(0.0)
    return DiscountEvaluationResult.Applied(
        discountCode = matched,
        discountAmount = roundedDiscount,
        finalTotal = finalTotal,
        eligibleSubtotal = eligibleSubtotal
    )
}

// ---------------------------------------------------------------------------
// Combos y Promociones (Motor unificado: Vender, Web, Comprobantes, Redes, Devoluciones, Comisiones)
// ---------------------------------------------------------------------------

const val MAX_PUBLIC_CATALOG_PROMOTIONS = 20

enum class PromotionType(val label: String) {
    COMBO("Combo fijo"),
    BUY_X_PAY_Y("Llevá más, pagá menos"),
    SECOND_UNIT_DISCOUNT("2da unidad con descuento"),
    QUANTITY_PRICE("Precio por cantidad");

    companion object {
        fun fromRaw(raw: String?): PromotionType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BUY_X_PAY_Y
    }
}

enum class PromotionScope(val label: String) {
    PRODUCTS("Productos elegidos"),
    CATEGORY("Categoría");

    companion object {
        fun fromRaw(raw: String?): PromotionScope =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PRODUCTS
    }
}

@Keep
@IgnoreExtraProperties
data class PromotionComboItem(
    val productId: String = "",
    val quantity: Int = 1,
    val productName: String = "",
    val variantId: String = "",
    val variantLabel: String = ""
)

@Keep
@IgnoreExtraProperties
data class KazitaPromotion(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val name: String = "",
    val typeRaw: String = PromotionType.BUY_X_PAY_Y.name,
    val scopeRaw: String = PromotionScope.PRODUCTS.name,
    val productIds: List<String> = emptyList(),
    val category: String = "",
    val comboItems: List<PromotionComboItem> = emptyList(),
    val buyQuantity: Int = 2,
    val payQuantity: Int = 1,
    val fixedPrice: Double = 0.0,
    val secondUnitDiscountPercent: Double = 50.0,
    val active: Boolean = true,
    val startsAtMs: Long = 0L,
    val endsAtMs: Long = 0L,
    val maxUses: Int = 0,
    val usedCount: Int = 0,
    val allowDiscountCode: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = createdAtMs,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = "",
    val effectsReverted: TrashEffectsReverted? = null,
    val effectsSummary: String = ""
) {
    val type: PromotionType get() = PromotionType.fromRaw(typeRaw)
    val scope: PromotionScope get() = PromotionScope.fromRaw(scopeRaw)

    fun isCurrentlyValid(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!active) return false
        if (startsAtMs > 0L && nowMs < startsAtMs) return false
        if (endsAtMs > 0L && nowMs > endsAtMs) return false
        if (maxUses > 0 && usedCount >= maxUses) return false
        return true
    }

    fun shortBadgeLabel(): String = when (type) {
        PromotionType.COMBO -> "COMBO"
        PromotionType.BUY_X_PAY_Y -> "${buyQuantity.coerceAtLeast(2)}x${payQuantity.coerceAtLeast(1)}"
        PromotionType.SECOND_UNIT_DISCOUNT -> "2da al ${kotlin.math.round(secondUnitDiscountPercent).toInt().coerceIn(1, 99)}%"
        PromotionType.QUANTITY_PRICE -> "${buyQuantity.coerceAtLeast(2)} por ${formatCurrency(kotlin.math.round(fixedPrice).coerceAtLeast(0.0))}"
    }

    fun scopeLabel(): String = when {
        type == PromotionType.COMBO -> {
            val count = comboItems.sumOf { it.quantity.coerceAtLeast(1) }
            if (count > 0) "$count u." else "Combo"
        }
        scope == PromotionScope.CATEGORY && category.isNotBlank() -> category.trim()
        productIds.size == 1 -> "1 producto"
        productIds.isNotEmpty() -> "${productIds.size} productos"
        else -> "Productos"
    }

    fun ruleSummary(products: List<KazitaProduct> = emptyList()): String = when (type) {
        PromotionType.COMBO -> {
            val byId = products.associateBy { it.id }
            val parts = comboItems.mapNotNull { item ->
                val pname = item.productName.ifBlank { byId[item.productId]?.name.orEmpty() }.ifBlank { "Producto" }
                "${item.quantity.coerceAtLeast(1)} $pname"
            }
            val joined = if (parts.isNotEmpty()) parts.joinToString(" + ") else "Sin productos"
            "$joined = ${formatCurrency(kotlin.math.round(fixedPrice).coerceAtLeast(0.0))}"
        }
        PromotionType.BUY_X_PAY_Y -> "${buyQuantity.coerceAtLeast(2)}x${payQuantity.coerceAtLeast(1)} en ${scopeLabel()}"
        PromotionType.SECOND_UNIT_DISCOUNT ->
            "2da unidad al ${kotlin.math.round(secondUnitDiscountPercent).toInt().coerceIn(1, 99)}% en ${scopeLabel()}"
        PromotionType.QUANTITY_PRICE ->
            "${buyQuantity.coerceAtLeast(2)} por ${formatCurrency(kotlin.math.round(fixedPrice).coerceAtLeast(0.0))} en ${scopeLabel()}"
    }

    fun matchesProduct(product: KazitaProduct): Boolean = when (type) {
        PromotionType.COMBO -> comboItems.any { it.productId == product.id }
        else -> when (scope) {
            PromotionScope.CATEGORY ->
                category.isNotBlank() && product.category.trim().equals(category.trim(), ignoreCase = true)
            PromotionScope.PRODUCTS ->
                product.id in productIds
        }
    }
}

fun availableComboUnits(
    promo: KazitaPromotion,
    products: List<KazitaProduct>
): Int {
    if (promo.type != PromotionType.COMBO || promo.comboItems.isEmpty()) return 0
    val neededByProduct = linkedMapOf<String, Int>()
    promo.comboItems.forEach { item ->
        val pid = item.productId.trim()
        val qty = item.quantity.coerceAtLeast(0)
        if (pid.isBlank() || qty <= 0) return 0
        neededByProduct[pid] = (neededByProduct[pid] ?: 0) + qty
    }
    if (neededByProduct.isEmpty()) return 0
    val byId = products.filter { it.active }.associateBy { it.id }
    var minCombos = Int.MAX_VALUE
    for ((pid, reqQty) in neededByProduct) {
        val prod = byId[pid] ?: return 0
        val setsForProd = prod.stock.coerceAtLeast(0) / reqQty
        if (setsForProd < minCombos) minCombos = setsForProd
    }
    return if (minCombos == Int.MAX_VALUE) 0 else minCombos.coerceAtLeast(0)
}

fun comboRegularPrice(
    promo: KazitaPromotion,
    products: List<KazitaProduct>,
    nowMs: Long = System.currentTimeMillis()
): Double {
    if (promo.type != PromotionType.COMBO) return 0.0
    val byId = products.associateBy { it.id }
    return promo.comboItems.sumOf { item ->
        val prod = byId[item.productId]
        val unit = prod?.effectiveSalePrice(nowMs) ?: 0.0
        unit * item.quantity.coerceAtLeast(1)
    }.coerceAtLeast(0.0)
}

data class AppliedPromotionSummary(
    val promo: KazitaPromotion,
    val timesApplied: Int,
    val discountAmount: Double,
    val label: String
)

data class PromotionUpsellHint(
    val promo: KazitaPromotion,
    val missingUnits: Int,
    val message: String
)

data class CartLinePricingResult(
    val line: CartLineItem,
    val prePromoUnitPrice: Double,
    val prePromoSubtotal: Double,
    val promoId: String,
    val promoDiscount: Double,
    val netSubtotalBeforeCode: Double,
    val appliedPromoIds: Set<String>,
    val allowDiscountCodeByPromos: Boolean,
    val usedProductOfferWithoutPromo: Boolean
)

data class CartPricingSummary(
    val lines: List<CartLinePricingResult>,
    val prePromoSubtotal: Double,
    val promoDiscountTotal: Double,
    val subtotalAfterPromos: Double,
    val appliedPromotions: List<AppliedPromotionSummary>,
    val upsellHints: List<PromotionUpsellHint>,
    val discountEvaluation: DiscountEvaluationResult?,
    val appliedDiscountCode: String,
    val codeDiscountAmount: Double,
    val finalTotal: Double,
    val appliedPromoUsageCounts: Map<String, Int>
) {
    fun toReceiptLines(): List<SaleReceiptLine> {
        val codeRatio = if (subtotalAfterPromos > 0.01 && codeDiscountAmount > 0.01) {
            (finalTotal / subtotalAfterPromos).coerceIn(0.0, 1.0)
        } else 1.0
        return lines.map { priced ->
            val rawLineProfit = priced.line.sellerProfitSubtotal.coerceAtLeast(0.0)
            val promoRatio = if (priced.prePromoSubtotal > 0.01) {
                (priced.netSubtotalBeforeCode / priced.prePromoSubtotal).coerceIn(0.0, 1.0)
            } else 1.0
            val lineCommission = (kotlin.math.round((rawLineProfit * promoRatio * codeRatio) * 100.0) / 100.0)
                .coerceAtLeast(0.0)
            SaleReceiptLine(
                productId = priced.line.product.id,
                productName = priced.line.displayName,
                quantity = priced.line.quantity,
                unitPrice = priced.prePromoUnitPrice,
                subtotal = priced.netSubtotalBeforeCode,
                promoId = priced.promoId,
                promoDiscount = priced.promoDiscount,
                returnedQuantity = 0,
                commissionAmount = lineCommission,
                variantId = priced.line.variantId,
                variantLabel = priced.line.variantLabel
            )
        }
    }
}

private data class PromoCandidateGroup(
    val promo: KazitaPromotion,
    val unitIndices: List<Int>,
    val groupBaseSum: Double,
    val groupPromoTotal: Double,
    val groupOfferSum: Double,
    val customerSavingsVsOffer: Double
)

/**
 * Motor único de cálculo de precio efectivo:
 * - Redondeo de descuentos/precios promocionales a pesos enteros.
 * - Cuando coinciden una oferta de producto y una promoción, se aplica la que más le conviene
 *   al cliente (menor precio final), sin sumarlas.
 * - El descuento se reparte proporcionalmente entre las líneas participantes (con ajuste exacto de peso).
 * - Por defecto las promociones no se acumulan con códigos de descuento (`allowDiscountCode == false`).
 */
fun evaluateCartPricing(
    cartLines: List<CartLineItem>,
    promotions: List<KazitaPromotion>,
    discountCodes: List<DiscountCode> = emptyList(),
    discountCodeInput: String = "",
    nowMs: Long = System.currentTimeMillis()
): CartPricingSummary {
    if (cartLines.isEmpty()) {
        val emptyEval = if (discountCodeInput.isNotBlank()) {
            DiscountEvaluationResult.Invalid("Agregá productos antes de aplicar un código.")
        } else null
        return CartPricingSummary(
            lines = emptyList(),
            prePromoSubtotal = 0.0,
            promoDiscountTotal = 0.0,
            subtotalAfterPromos = 0.0,
            appliedPromotions = emptyList(),
            upsellHints = emptyList(),
            discountEvaluation = emptyEval,
            appliedDiscountCode = "",
            codeDiscountAmount = 0.0,
            finalTotal = 0.0,
            appliedPromoUsageCounts = emptyMap()
        )
    }

    data class CartUnit(
        val unitIndex: Int,
        val lineIndex: Int,
        val product: KazitaProduct,
        val basePrice: Double,
        val offerPrice: Double,
        val hasOffer: Boolean
    )

    val units = mutableListOf<CartUnit>()
    cartLines.forEachIndexed { lineIdx, line ->
        val baseP = (line.variantPriceOverride?.takeIf { it > 0.0 } ?: line.product.salePrice).coerceAtLeast(0.0)
        val eff = resolveEffectivePriceForOffer(baseP, line.product.offer, nowMs)
        val offerP = eff.effectivePrice.coerceAtLeast(0.0)
        repeat(line.quantity.coerceAtLeast(0)) {
            units += CartUnit(
                unitIndex = units.size,
                lineIndex = lineIdx,
                product = line.product,
                basePrice = baseP,
                offerPrice = offerP,
                hasOffer = eff.hasActiveOffer
            )
        }
    }

    val activePromos = promotions
        .filter { it.isCurrentlyValid(nowMs) }
        .sortedWith(
            compareBy<KazitaPromotion>(
                { if (it.type == PromotionType.COMBO) 0 else 1 },
                { it.createdAtMs },
                { it.id }
            )
        )

    val consumedUnitIndices = mutableSetOf<Int>()
    val promoUsesThisCart = mutableMapOf<String, Int>()
    val linePromoDiscountMap = DoubleArray(cartLines.size)
    val linePromoDiscountByPromo = Array(cartLines.size) { linkedMapOf<String, Double>() }
    val lineConsumedUnitCount = IntArray(cartLines.size)
    val lineAppliedPromos = Array(cartLines.size) { linkedSetOf<KazitaPromotion>() }
    val promoSavingsTotalMap = linkedMapOf<String, Double>()
    val promoTimesMap = linkedMapOf<String, Int>()
    val promoById = activePromos.associateBy { it.id }

    fun canUsePromoAgain(promo: KazitaPromotion): Boolean {
        if (promo.maxUses <= 0) return true
        val used = promo.usedCount + (promoUsesThisCart[promo.id] ?: 0)
        return used < promo.maxUses
    }

    while (true) {
        var bestCandidate: PromoCandidateGroup? = null
        val remainingUnits = units.filter { it.unitIndex !in consumedUnitIndices }
        if (remainingUnits.isEmpty()) break

        for (promo in activePromos) {
            if (!canUsePromoAgain(promo)) continue
            val candidate: PromoCandidateGroup? = when (promo.type) {
                PromotionType.COMBO -> {
                    val reqItems = promo.comboItems
                    if (reqItems.isEmpty() || promo.fixedPrice < 0.0) {
                        null
                    } else {
                        val chosen = mutableListOf<CartUnit>()
                        val usedLocal = mutableSetOf<Int>()
                        var missing = false
                        for (req in reqItems) {
                            val reqQty = req.quantity.coerceAtLeast(0)
                            if (req.productId.isBlank() || reqQty <= 0) {
                                missing = true
                                break
                            }
                            val matches = remainingUnits
                                .filter { it.product.id == req.productId && it.unitIndex !in usedLocal }
                                .sortedByDescending { it.offerPrice }
                                .take(reqQty)
                            if (matches.size < reqQty) {
                                missing = true
                                break
                            }
                            matches.forEach {
                                chosen += it
                                usedLocal += it.unitIndex
                            }
                        }
                        if (missing || chosen.isEmpty()) null else {
                            val baseSum = chosen.sumOf { it.basePrice }
                            val offerSum = chosen.sumOf { it.offerPrice }
                            val promoTot = kotlin.math.round(promo.fixedPrice).coerceAtLeast(0.0)
                            val savingsVsOffer = offerSum - promoTot
                            if (baseSum > promoTot + 0.005 && savingsVsOffer > 0.005) {
                                PromoCandidateGroup(
                                    promo = promo,
                                    unitIndices = chosen.map { it.unitIndex },
                                    groupBaseSum = baseSum,
                                    groupPromoTotal = promoTot,
                                    groupOfferSum = offerSum,
                                    customerSavingsVsOffer = savingsVsOffer
                                )
                            } else null
                        }
                    }
                }
                PromotionType.BUY_X_PAY_Y -> {
                    val buyQ = promo.buyQuantity.coerceAtLeast(2)
                    val payQ = promo.payQuantity.coerceIn(1, buyQ - 1)
                    val eligible = remainingUnits
                        .filter { promo.matchesProduct(it.product) }
                        .sortedByDescending { it.basePrice }
                    if (eligible.size < buyQ) null else {
                        val chosen = eligible.take(buyQ)
                        val baseSum = chosen.sumOf { it.basePrice }
                        val offerSum = chosen.sumOf { it.offerPrice }
                        val paySum = chosen.take(payQ).sumOf { it.basePrice }
                        val rawDisc = (baseSum - paySum).coerceAtLeast(0.0)
                        val discWhole = kotlin.math.round(rawDisc)
                        val promoTot = (baseSum - discWhole).coerceAtLeast(0.0)
                        val savingsVsOffer = offerSum - promoTot
                        if (discWhole >= 1.0 && savingsVsOffer > 0.005) {
                            PromoCandidateGroup(
                                promo = promo,
                                unitIndices = chosen.map { it.unitIndex },
                                groupBaseSum = baseSum,
                                groupPromoTotal = promoTot,
                                groupOfferSum = offerSum,
                                customerSavingsVsOffer = savingsVsOffer
                            )
                        } else null
                    }
                }
                PromotionType.SECOND_UNIT_DISCOUNT -> {
                    val pct = promo.secondUnitDiscountPercent.coerceIn(1.0, 99.0)
                    val eligible = remainingUnits
                        .filter { promo.matchesProduct(it.product) }
                        .sortedByDescending { it.basePrice }
                    if (eligible.size < 2) null else {
                        val chosen = eligible.take(2)
                        val baseSum = chosen.sumOf { it.basePrice }
                        val offerSum = chosen.sumOf { it.offerPrice }
                        val secondUnitBase = chosen[1].basePrice
                        val discWhole = kotlin.math.round(secondUnitBase * (pct / 100.0))
                        val promoTot = (baseSum - discWhole).coerceAtLeast(0.0)
                        val savingsVsOffer = offerSum - promoTot
                        if (discWhole >= 1.0 && savingsVsOffer > 0.005) {
                            PromoCandidateGroup(
                                promo = promo,
                                unitIndices = chosen.map { it.unitIndex },
                                groupBaseSum = baseSum,
                                groupPromoTotal = promoTot,
                                groupOfferSum = offerSum,
                                customerSavingsVsOffer = savingsVsOffer
                            )
                        } else null
                    }
                }
                PromotionType.QUANTITY_PRICE -> {
                    val bundleQty = promo.buyQuantity.coerceAtLeast(2)
                    val eligible = remainingUnits
                        .filter { promo.matchesProduct(it.product) }
                        .sortedByDescending { it.basePrice }
                    if (eligible.size < bundleQty || promo.fixedPrice < 0.0) null else {
                        val chosen = eligible.take(bundleQty)
                        val baseSum = chosen.sumOf { it.basePrice }
                        val offerSum = chosen.sumOf { it.offerPrice }
                        val promoTot = kotlin.math.round(promo.fixedPrice).coerceAtLeast(0.0)
                        val savingsVsOffer = offerSum - promoTot
                        if (baseSum > promoTot + 0.005 && savingsVsOffer > 0.005) {
                            PromoCandidateGroup(
                                promo = promo,
                                unitIndices = chosen.map { it.unitIndex },
                                groupBaseSum = baseSum,
                                groupPromoTotal = promoTot,
                                groupOfferSum = offerSum,
                                customerSavingsVsOffer = savingsVsOffer
                            )
                        } else null
                    }
                }
            }

            if (candidate != null) {
                val replace = if (bestCandidate == null) {
                    true
                } else {
                    val diff = candidate.customerSavingsVsOffer - bestCandidate.customerSavingsVsOffer
                    when {
                        diff > 0.005 -> true
                        diff < -0.005 -> false
                        candidate.promo.type == PromotionType.COMBO && bestCandidate.promo.type != PromotionType.COMBO -> true
                        candidate.promo.type != PromotionType.COMBO && bestCandidate.promo.type == PromotionType.COMBO -> false
                        else -> candidate.promo.id < bestCandidate.promo.id
                    }
                }
                if (replace) {
                    bestCandidate = candidate
                }
            }
        }

        if (bestCandidate == null) break

        val winner = bestCandidate
        consumedUnitIndices.addAll(winner.unitIndices)
        promoUsesThisCart[winner.promo.id] = (promoUsesThisCart[winner.promo.id] ?: 0) + 1

        val groupDiscountWhole = kotlin.math.round(winner.groupBaseSum - winner.groupPromoTotal)
            .toInt()
            .coerceAtLeast(0)

        // Reparto proporcional en pesos enteros entre las líneas participantes
        val chosenUnits = winner.unitIndices.map { units[it] }
        val baseWeightByLine = linkedMapOf<Int, Double>()
        chosenUnits.forEach { u ->
            lineConsumedUnitCount[u.lineIndex] += 1
            lineAppliedPromos[u.lineIndex] += winner.promo
            baseWeightByLine[u.lineIndex] = (baseWeightByLine[u.lineIndex] ?: 0.0) + u.basePrice
        }
        val totalWeight = baseWeightByLine.values.sum()
        if (groupDiscountWhole > 0 && totalWeight > 0.0) {
            data class ShareEntry(val lineIndex: Int, val floorShare: Int, val frac: Double)
            val rawShares = baseWeightByLine.entries.map { (lIdx, w) ->
                val exact = groupDiscountWhole.toDouble() * (w / totalWeight)
                val fl = kotlin.math.floor(exact).toInt()
                ShareEntry(lIdx, fl, exact - fl.toDouble())
            }
            var assigned = rawShares.sumOf { it.floorShare }
            val distributed = rawShares.associate { it.lineIndex to it.floorShare }.toMutableMap()
            var rem = (groupDiscountWhole - assigned).coerceAtLeast(0)
            if (rem > 0) {
                val sortedForRem = rawShares.sortedWith(
                    compareByDescending<ShareEntry> { it.frac }.thenBy { it.lineIndex }
                )
                for (entry in sortedForRem) {
                    if (rem <= 0) break
                    distributed[entry.lineIndex] = (distributed[entry.lineIndex] ?: 0) + 1
                    rem--
                }
            }
            distributed.forEach { (lIdx, sharePesos) ->
                val pDouble = sharePesos.toDouble()
                linePromoDiscountMap[lIdx] += pDouble
                val perPromoMap = linePromoDiscountByPromo[lIdx]
                perPromoMap[winner.promo.id] = (perPromoMap[winner.promo.id] ?: 0.0) + pDouble
            }
        }
        promoSavingsTotalMap[winner.promo.id] =
            (promoSavingsTotalMap[winner.promo.id] ?: 0.0) + groupDiscountWhole.toDouble()
        promoTimesMap[winner.promo.id] = (promoTimesMap[winner.promo.id] ?: 0) + 1
    }

    val pricedLines = cartLines.mapIndexed { lIdx, line ->
        val eff = line.product.resolveEffectivePrice(nowMs)
        val promoQty = lineConsumedUnitCount[lIdx]
        val leftoverQty = (line.quantity - promoQty).coerceAtLeast(0)
        val basePrice = line.product.salePrice.coerceAtLeast(0.0)
        val offerPrice = eff.effectivePrice.coerceAtLeast(0.0)
        val prePromoSub = if (promoQty > 0) {
            val rawPre = promoQty * basePrice + leftoverQty * offerPrice
            kotlin.math.round(rawPre * 100.0) / 100.0
        } else {
            kotlin.math.round(line.quantity * offerPrice * 100.0) / 100.0
        }
        val prePromoUnit = if (line.quantity > 0) {
            if (promoQty == line.quantity) basePrice
            else if (promoQty == 0) offerPrice
            else kotlin.math.round((prePromoSub / line.quantity) * 100.0) / 100.0
        } else offerPrice
        val promoDisc = kotlin.math.round(linePromoDiscountMap[lIdx]).coerceIn(0.0, prePromoSub)
        val netSub = if (promoDisc > 0.0) {
            kotlin.math.round((prePromoSub - promoDisc).coerceAtLeast(0.0))
        } else {
            prePromoSub
        }
        val primaryPromoId = linePromoDiscountByPromo[lIdx].maxByOrNull { it.value }?.key
            ?: lineAppliedPromos[lIdx].firstOrNull()?.id.orEmpty()
        val allowCodeByPromos = if (lineAppliedPromos[lIdx].isEmpty()) {
            true
        } else {
            lineAppliedPromos[lIdx].all { it.allowDiscountCode }
        }
        CartLinePricingResult(
            line = line,
            prePromoUnitPrice = prePromoUnit,
            prePromoSubtotal = prePromoSub,
            promoId = primaryPromoId,
            promoDiscount = promoDisc,
            netSubtotalBeforeCode = netSub,
            appliedPromoIds = lineAppliedPromos[lIdx].map { it.id }.toSet(),
            allowDiscountCodeByPromos = allowCodeByPromos,
            usedProductOfferWithoutPromo = leftoverQty > 0 && eff.hasActiveOffer
        )
    }

    val prePromoSubtotal = pricedLines.sumOf { it.prePromoSubtotal }.coerceAtLeast(0.0)
    val promoDiscountTotal = kotlin.math.round(pricedLines.sumOf { it.promoDiscount }).coerceAtLeast(0.0)
    val subtotalAfterPromos = pricedLines.sumOf { it.netSubtotalBeforeCode }.coerceAtLeast(0.0)

    val appliedPromotions = promoSavingsTotalMap.entries.mapNotNull { (pid, discAmt) ->
        val p = promoById[pid] ?: return@mapNotNull null
        val times = promoTimesMap[pid] ?: 1
        val label = "${p.shortBadgeLabel()} en ${p.scopeLabel()}: −${formatCurrency(discAmt)}"
        AppliedPromotionSummary(
            promo = p,
            timesApplied = times,
            discountAmount = discAmt,
            label = label
        )
    }

    // Sugerencias ("Agregá 1 más y pagás 2x1") sobre unidades restantes sin promo
    val upsellHints = mutableListOf<PromotionUpsellHint>()
    val leftoverUnits = units.filter { it.unitIndex !in consumedUnitIndices }
    if (leftoverUnits.isNotEmpty()) {
        for (promo in activePromos) {
            if (!canUsePromoAgain(promo)) continue
            when (promo.type) {
                PromotionType.BUY_X_PAY_Y -> {
                    val buyQ = promo.buyQuantity.coerceAtLeast(2)
                    val payQ = promo.payQuantity.coerceIn(1, buyQ - 1)
                    val matchingLeft = leftoverUnits.count { promo.matchesProduct(it.product) }
                    val missing = buyQ - (matchingLeft % buyQ)
                    if (matchingLeft > 0 && missing in 1..2 && missing < buyQ) {
                        val badge = "${buyQ}x${payQ}"
                        val msg = if (missing == 1) {
                            "Agregá 1 más y pagás $badge"
                        } else {
                            "Agregá $missing más y pagás $badge"
                        }
                        upsellHints += PromotionUpsellHint(promo, missing, msg)
                    }
                }
                PromotionType.SECOND_UNIT_DISCOUNT -> {
                    val matchingLeft = leftoverUnits.count { promo.matchesProduct(it.product) }
                    if (matchingLeft % 2 == 1) {
                        val pct = kotlin.math.round(promo.secondUnitDiscountPercent).toInt().coerceIn(1, 99)
                        upsellHints += PromotionUpsellHint(
                            promo = promo,
                            missingUnits = 1,
                            message = "Agregá 1 más y llevás la 2da al $pct%"
                        )
                    }
                }
                PromotionType.QUANTITY_PRICE -> {
                    val bundleQ = promo.buyQuantity.coerceAtLeast(2)
                    val matchingLeft = leftoverUnits.count { promo.matchesProduct(it.product) }
                    val missing = bundleQ - (matchingLeft % bundleQ)
                    if (matchingLeft > 0 && missing in 1..2 && missing < bundleQ) {
                        val priceLabel = formatCurrency(kotlin.math.round(promo.fixedPrice).coerceAtLeast(0.0))
                        val msg = if (missing == 1) {
                            "Agregá 1 más y pagás $bundleQ por $priceLabel"
                        } else {
                            "Agregá $missing más y pagás $bundleQ por $priceLabel"
                        }
                        upsellHints += PromotionUpsellHint(promo, missing, msg)
                    }
                }
                PromotionType.COMBO -> Unit
            }
        }
    }

    // Evaluación de código de descuento respetando `allowDiscountCode` de promos y `allowStacking` del código
    val discountEvaluation: DiscountEvaluationResult? = if (discountCodeInput.isNotBlank()) {
        val normalized = normalizeDiscountCode(discountCodeInput)
        if (normalized.isBlank()) {
            DiscountEvaluationResult.Invalid("Ingresá un código de descuento.")
        } else {
            val matched = discountCodes.firstOrNull { normalizeDiscountCode(it.code) == normalized }
            when {
                matched == null -> DiscountEvaluationResult.Invalid("No encontramos el código $normalized en esta tienda.")
                !matched.active -> DiscountEvaluationResult.Invalid("El código $normalized está desactivado.")
                matched.startsAtMs > 0L && nowMs < matched.startsAtMs ->
                    DiscountEvaluationResult.Invalid("El código $normalized recién entra en vigencia el ${formatShortDate(matched.startsAtMs)}.")
                matched.endsAtMs > 0L && nowMs > matched.endsAtMs ->
                    DiscountEvaluationResult.Invalid("El código $normalized venció el ${formatShortDate(matched.endsAtMs)}.")
                matched.maxUses > 0 && matched.usedCount >= matched.maxUses ->
                    DiscountEvaluationResult.Invalid("El código $normalized ya alcanzó su límite de usos (${matched.maxUses}).")
                matched.minPurchase > 0.0 && subtotalAfterPromos + 0.005 < matched.minPurchase ->
                    DiscountEvaluationResult.Invalid("Requiere compra mínima de ${formatCurrency(matched.minPurchase)}.")
                else -> {
                    val scoped = if (matched.scope == DiscountScopeType.SELECTED_PRODUCTS && matched.productIds.isNotEmpty()) {
                        pricedLines.filter { it.line.product.id in matched.productIds }
                    } else {
                        pricedLines
                    }
                    if (scoped.isEmpty()) {
                        DiscountEvaluationResult.Invalid("El código $normalized no aplica a los productos elegidos.")
                    } else {
                        val blockedOnlyByPromo = scoped.filter {
                            it.appliedPromoIds.isNotEmpty() && !it.allowDiscountCodeByPromos
                        }
                        val eligible = scoped.filter { priced ->
                            val promoBlocks = priced.appliedPromoIds.isNotEmpty() && !priced.allowDiscountCodeByPromos
                            val offerBlocks = priced.usedProductOfferWithoutPromo && !matched.allowStacking
                            !promoBlocks && !offerBlocks
                        }
                        if (eligible.isEmpty()) {
                            val msg = if (blockedOnlyByPromo.isNotEmpty()) {
                                "El código $normalized no se acumula con las promociones aplicadas."
                            } else {
                                "El código $normalized no se combina con productos que ya tienen oferta."
                            }
                            DiscountEvaluationResult.Invalid(msg)
                        } else {
                            val eligibleSub = eligible.sumOf { it.netSubtotalBeforeCode }.coerceAtLeast(0.0)
                            if (eligibleSub <= 0.0) {
                                DiscountEvaluationResult.Invalid("El subtotal elegible es $0.")
                            } else {
                                val rawDisc = when (matched.type) {
                                    DiscountCodeType.PERCENT -> eligibleSub * (matched.value.coerceIn(0.0, 100.0) / 100.0)
                                    DiscountCodeType.FIXED -> minOf(matched.value.coerceAtLeast(0.0), eligibleSub)
                                }
                                val roundedDisc = (kotlin.math.round(rawDisc * 100.0) / 100.0).coerceIn(0.0, subtotalAfterPromos)
                                if (roundedDisc <= 0.0) {
                                    DiscountEvaluationResult.Invalid("El código no genera descuento sobre esta compra.")
                                } else {
                                    val finalAfterCode = (kotlin.math.round((subtotalAfterPromos - roundedDisc) * 100.0) / 100.0).coerceAtLeast(0.0)
                                    DiscountEvaluationResult.Applied(
                                        discountCode = matched,
                                        discountAmount = roundedDisc,
                                        finalTotal = finalAfterCode,
                                        eligibleSubtotal = eligibleSub
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else null

    val appliedCode = (discountEvaluation as? DiscountEvaluationResult.Applied)?.discountCode?.let {
        normalizeDiscountCode(it.code)
    }.orEmpty()
    val codeDiscountAmount = (discountEvaluation as? DiscountEvaluationResult.Applied)?.discountAmount ?: 0.0
    val finalTotal = (discountEvaluation as? DiscountEvaluationResult.Applied)?.finalTotal ?: subtotalAfterPromos

    return CartPricingSummary(
        lines = pricedLines,
        prePromoSubtotal = prePromoSubtotal,
        promoDiscountTotal = promoDiscountTotal,
        subtotalAfterPromos = subtotalAfterPromos,
        appliedPromotions = appliedPromotions,
        upsellHints = upsellHints.distinctBy { it.promo.id }.take(2),
        discountEvaluation = discountEvaluation,
        appliedDiscountCode = appliedCode,
        codeDiscountAmount = codeDiscountAmount,
        finalTotal = finalTotal,
        appliedPromoUsageCounts = promoUsesThisCart
    )
}

/**
 * Calcula la comisión del vendedor prorrateada por descuentos de promociones y códigos.
 */
fun computeProratedSellerProfit(pricing: CartPricingSummary): Double {
    val rawSellerProfit = pricing.lines.sumOf { it.line.sellerProfitSubtotal }.coerceAtLeast(0.0)
    if (rawSellerProfit <= 0.0) return 0.0
    val preTotal = pricing.prePromoSubtotal.coerceAtLeast(0.0)
    if (preTotal <= 0.01) return rawSellerProfit
    if (pricing.promoDiscountTotal <= 0.01 && pricing.codeDiscountAmount <= 0.01) {
        return (kotlin.math.round(rawSellerProfit * 100.0) / 100.0).coerceAtLeast(0.0)
    }
    val codeRatio = if (pricing.subtotalAfterPromos > 0.01 && pricing.codeDiscountAmount > 0.01) {
        (pricing.finalTotal / pricing.subtotalAfterPromos).coerceIn(0.0, 1.0)
    } else 1.0
    val proratedSum = pricing.lines.sumOf { priced ->
        val rawLineProfit = priced.line.sellerProfitSubtotal.coerceAtLeast(0.0)
        val promoRatio = if (priced.prePromoSubtotal > 0.01) {
            (priced.netSubtotalBeforeCode / priced.prePromoSubtotal).coerceIn(0.0, 1.0)
        } else 1.0
        rawLineProfit * promoRatio * codeRatio
    }
    return (kotlin.math.round(proratedSum * 100.0) / 100.0).coerceAtLeast(0.0)
}

data class SaleLineReturnSummary(
    val lineIndex: Int,
    val line: SaleReceiptLine,
    val returnQuantity: Int,
    val refundAmount: Double,
    val sellerProfitDelta: Double
)

data class SaleReturnCalculation(
    val lineSummaries: List<SaleLineReturnSummary>,
    val totalRefundAmount: Double,
    val totalSellerProfitDelta: Double,
    val remainingTotalAmount: Double,
    val remainingSellerProfit: Double,
    val remainingLines: List<SaleReceiptLine>,
    val isFullReturn: Boolean
)

/**
 * Calcula el reintegro prorrateado por línea en devoluciones parciales o totales,
 * respetando el `promoDiscount` guardado en cada `SaleReceiptLine` y cualquier
 * descuento adicional por código en la venta.
 */
fun computeProratedSaleReturn(
    sale: KazitaSale,
    returnedQtyByLineIndex: Map<Int, Int>
): SaleReturnCalculation {
    val resolvedLines = sale.resolvedLineItems()
    val linesSubtotal = resolvedLines.sumOf { it.subtotal.coerceAtLeast(0.0) }.coerceAtLeast(0.0)
    val effectiveSaleNet = if (sale.discountAmount > 0.01 && linesSubtotal > 0.01) {
        (linesSubtotal - sale.discountAmount).coerceAtLeast(0.0)
    } else {
        sale.totalAmount.coerceAtLeast(0.0)
    }
    val saleCodeRatio = if (linesSubtotal > 0.01) {
        (effectiveSaleNet / linesSubtotal).coerceIn(0.0, 1.0)
    } else 1.0

    val summaries = mutableListOf<SaleLineReturnSummary>()
    val nextLines = mutableListOf<SaleReceiptLine>()
    var refundSum = 0.0
    var profitDeltaSum = 0.0
    var allReturned = resolvedLines.isNotEmpty()

    resolvedLines.forEachIndexed { idx, line ->
        val origQty = line.quantity.coerceAtLeast(1)
        val reqReturn = (returnedQtyByLineIndex[idx] ?: 0).coerceIn(0, origQty)
        val linePaidTotal = (line.subtotal.coerceAtLeast(0.0) * saleCodeRatio).coerceAtLeast(0.0)
        val lineWeightShare = if (linesSubtotal > 0.01) {
            (line.subtotal.coerceAtLeast(0.0) / linesSubtotal).coerceIn(0.0, 1.0)
        } else 0.0
        val lineCommissionTotal = sale.sellerProfitEarned.coerceAtLeast(0.0) * lineWeightShare

        val refundForLine = if (reqReturn > 0) {
            val rawRef = linePaidTotal * (reqReturn.toDouble() / origQty.toDouble())
            if (line.promoDiscount > 0.01 || sale.promoDiscountAmount > 0.01) {
                kotlin.math.round(rawRef)
            } else {
                kotlin.math.round(rawRef * 100.0) / 100.0
            }
        } else 0.0
        val profitDelta = if (reqReturn > 0) {
            kotlin.math.round((lineCommissionTotal * (reqReturn.toDouble() / origQty.toDouble())) * 100.0) / 100.0
        } else 0.0

        if (reqReturn > 0) {
            summaries += SaleLineReturnSummary(
                lineIndex = idx,
                line = line,
                returnQuantity = reqReturn,
                refundAmount = refundForLine,
                sellerProfitDelta = profitDelta
            )
            refundSum += refundForLine
            profitDeltaSum += profitDelta
        }

        val remQty = origQty - reqReturn
        if (remQty > 0) {
            allReturned = false
            val remRatio = remQty.toDouble() / origQty.toDouble()
            val nextPromoDisc = if (line.promoDiscount > 0.01) {
                kotlin.math.round(line.promoDiscount * remRatio)
            } else 0.0
            val nextSub = if (line.promoDiscount > 0.01) {
                kotlin.math.round((line.subtotal * remRatio).coerceAtLeast(0.0))
            } else {
                kotlin.math.round((line.subtotal * remRatio) * 100.0) / 100.0
            }
            nextLines += line.copy(
                quantity = remQty,
                subtotal = nextSub,
                promoDiscount = nextPromoDisc
            )
        }
    }

    val safeRefund = minOf(refundSum, sale.totalAmount.coerceAtLeast(0.0))
    val remTotal = (sale.totalAmount.coerceAtLeast(0.0) - safeRefund).coerceAtLeast(0.0)
    val remProfit = (sale.sellerProfitEarned.coerceAtLeast(0.0) - profitDeltaSum).coerceAtLeast(0.0)
    return SaleReturnCalculation(
        lineSummaries = summaries,
        totalRefundAmount = safeRefund,
        totalSellerProfitDelta = profitDeltaSum,
        remainingTotalAmount = if (allReturned) 0.0 else remTotal,
        remainingSellerProfit = if (allReturned) 0.0 else remProfit,
        remainingLines = nextLines,
        isFullReturn = allReturned
    )
}

// ---------------------------------------------------------------------------
// Workstream A: Publicaciones para estados y redes
// ---------------------------------------------------------------------------

enum class SocialPostFormat(val label: String, val widthPx: Int, val heightPx: Int) {
    STORY_9_16("Estado 9:16", 1080, 1920),
    SQUARE_1_1("Cuadrado 1:1", 1080, 1080),
    PORTRAIT_4_5("Vertical 4:5", 1080, 1350);

    companion object {
        fun fromRaw(raw: String?): SocialPostFormat =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: STORY_9_16
    }
}

enum class SocialPostTemplate(val label: String) {
    CLASICA("Clásica"),
    MODERNA("Moderna"),
    OSCURA("Oscura"),
    VIBRANTE("Vibrante");

    companion object {
        fun fromRaw(raw: String?): SocialPostTemplate =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CLASICA
    }
}

enum class SocialStockDisplay(val label: String) {
    NONE("Ninguno"),
    AVAILABLE("Disponible"),
    LAST_UNITS("Últimas unidades");

    companion object {
        fun fromRaw(raw: String?): SocialStockDisplay =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: LAST_UNITS
    }
}

const val MAX_SOCIAL_POST_PRODUCTS = 36
const val SOFT_WARN_SOCIAL_POST_PRODUCTS = 24

enum class SocialPostGridOption(
    val label: String,
    val cols: Int,
    val rows: Int
) {
    AUTO("Automático", 0, 0),
    ONE_1X1("1", 1, 1),
    TWO_2X1("2 lado", 2, 1),
    TWO_1X2("2 apil.", 1, 2),
    GRID_2X2("2x2", 2, 2),
    GRID_3X2("3x2", 3, 2),
    GRID_2X3("2x3", 2, 3),
    GRID_3X3("3x3", 3, 3),
    GRID_2X4("2x4", 2, 4),
    GRID_3X4("3x4", 3, 4);

    val capacity: Int get() = if (this == AUTO) 0 else cols * rows

    companion object {
        fun fromRaw(raw: String?): SocialPostGridOption =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: AUTO
    }
}

enum class SocialPriceTagStyle(val label: String) {
    TAG("Etiqueta"),
    PILL("Píldora"),
    CIRCLE("Sello redondo");

    companion object {
        fun fromRaw(raw: String?): SocialPriceTagStyle =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TAG
    }
}

enum class SocialPhotoFraming(val label: String) {
    FILL("Llenar"),
    FIT("Entera");

    companion object {
        fun fromRaw(raw: String?): SocialPhotoFraming =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FILL
    }
}

enum class SocialWatermarkSize(val label: String, val widthFraction: Float) {
    SMALL("Pequeño", 0.14f),
    MEDIUM("Mediano", 0.20f);

    companion object {
        fun fromRaw(raw: String?): SocialWatermarkSize =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SMALL
    }
}

enum class WatermarkCorner {
    TOP_RIGHT,
    TOP_LEFT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

data class SocialPostPreferences(
    val formatName: String = SocialPostFormat.STORY_9_16.name,
    val templateName: String = SocialPostTemplate.CLASICA.name,
    val gridOptionName: String = SocialPostGridOption.AUTO.name,
    val headline: String = "Disponibles ahora",
    val showNames: Boolean = true,
    val showPrices: Boolean = true,
    val priceTagStyleName: String = SocialPriceTagStyle.TAG.name,
    val photoFramingName: String = SocialPhotoFraming.FILL.name,
    val stockDisplayName: String = SocialStockDisplay.LAST_UNITS.name,
    val ctaText: String = "Consultá por WhatsApp 📲",
    val includePhone: Boolean = true,
    val includeQr: Boolean = true,
    val includeLink: Boolean = true,
    val promoValidity: String = "",
    val promoCodeNote: String = "",
    val watermarkEnabled: Boolean = true,
    val watermarkSizeName: String = SocialWatermarkSize.SMALL.name,
    val watermarkOpacity: Float = 0.55f,
    val diagonalWatermark: Boolean = false,
    val fillEmptyWithBrand: Boolean = true
) {
    fun format(): SocialPostFormat = SocialPostFormat.fromRaw(formatName)
    fun template(): SocialPostTemplate = SocialPostTemplate.fromRaw(templateName)
    fun gridOption(): SocialPostGridOption = SocialPostGridOption.fromRaw(gridOptionName)
    fun priceTagStyle(): SocialPriceTagStyle = SocialPriceTagStyle.fromRaw(priceTagStyleName)
    fun photoFraming(): SocialPhotoFraming = SocialPhotoFraming.fromRaw(photoFramingName)
    fun stockDisplay(): SocialStockDisplay = SocialStockDisplay.fromRaw(stockDisplayName)
    fun watermarkSize(): SocialWatermarkSize = SocialWatermarkSize.fromRaw(watermarkSizeName)
    fun clampedWatermarkOpacity(): Float = watermarkOpacity.coerceIn(0.30f, 0.80f)
}

data class SocialPostGridSpec(val columns: Int, val rows: Int)

data class CollageLayoutFrame(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val cellWidth: Float,
    val cellHeight: Float
)

fun computeSocialPostGridSpec(itemCount: Int): SocialPostGridSpec = when (itemCount.coerceIn(1, 9)) {
    1 -> SocialPostGridSpec(columns = 1, rows = 1)
    2 -> SocialPostGridSpec(columns = 1, rows = 2)
    3 -> SocialPostGridSpec(columns = 1, rows = 3)
    4 -> SocialPostGridSpec(columns = 2, rows = 2)
    5, 6 -> SocialPostGridSpec(columns = 2, rows = 3)
    else -> SocialPostGridSpec(columns = 3, rows = 3)
}

fun resolveCollageGridForPage(
    itemCount: Int,
    format: SocialPostFormat,
    chosenOption: SocialPostGridOption = SocialPostGridOption.AUTO
): SocialPostGridSpec {
    if (chosenOption != SocialPostGridOption.AUTO) {
        return SocialPostGridSpec(columns = chosenOption.cols, rows = chosenOption.rows)
    }
    return when (itemCount.coerceIn(1, 12)) {
        1 -> SocialPostGridSpec(1, 1)
        2 -> if (format == SocialPostFormat.STORY_9_16) SocialPostGridSpec(1, 2) else SocialPostGridSpec(2, 1)
        3, 4 -> SocialPostGridSpec(2, 2)
        5, 6 -> if (format == SocialPostFormat.SQUARE_1_1) SocialPostGridSpec(3, 2) else SocialPostGridSpec(2, 3)
        7, 8 -> if (format == SocialPostFormat.STORY_9_16) SocialPostGridSpec(2, 4) else SocialPostGridSpec(3, 3)
        9 -> SocialPostGridSpec(3, 3)
        else -> if (format == SocialPostFormat.STORY_9_16) SocialPostGridSpec(3, 4) else SocialPostGridSpec(3, 3)
    }
}

fun chunkSocialPostPages(
    products: List<KazitaProduct>,
    maxTotal: Int = 12,
    maxPerPage: Int = 9
): List<List<KazitaProduct>> {
    val capped = products.take(maxTotal.coerceAtLeast(1))
    if (capped.isEmpty()) return emptyList()
    if (capped.size <= maxPerPage) return listOf(capped)
    val pageCount = (capped.size + maxPerPage - 1) / maxPerPage
    val perPage = (capped.size + pageCount - 1) / pageCount
    return capped.chunked(perPage)
}

fun chunkCollagePages(
    products: List<KazitaProduct>,
    format: SocialPostFormat,
    chosenOption: SocialPostGridOption,
    maxTotal: Int = MAX_SOCIAL_POST_PRODUCTS
): List<List<KazitaProduct>> {
    val capped = products.take(maxTotal.coerceAtLeast(1))
    if (capped.isEmpty()) return emptyList()
    if (chosenOption != SocialPostGridOption.AUTO) {
        return capped.chunked(chosenOption.capacity.coerceAtLeast(1))
    }
    val maxAutoPerPage = if (format == SocialPostFormat.STORY_9_16) 12 else 9
    if (capped.size <= maxAutoPerPage) return listOf(capped)
    val pageCount = (capped.size + maxAutoPerPage - 1) / maxAutoPerPage
    val perPage = (capped.size + pageCount - 1) / pageCount
    return capped.chunked(perPage)
}

fun recommendGridFormatHint(
    chosenOption: SocialPostGridOption,
    format: SocialPostFormat
): String? {
    if (chosenOption == SocialPostGridOption.AUTO) return null
    return when (format) {
        SocialPostFormat.STORY_9_16 -> when (chosenOption) {
            SocialPostGridOption.TWO_2X1,
            SocialPostGridOption.GRID_3X2 -> "Para Estado conviene 2x3 o 2x4."
            else -> null
        }
        SocialPostFormat.SQUARE_1_1 -> when (chosenOption) {
            SocialPostGridOption.TWO_1X2,
            SocialPostGridOption.GRID_2X3,
            SocialPostGridOption.GRID_2X4,
            SocialPostGridOption.GRID_3X4 -> "Para Cuadrado conviene 2x2 o 3x3."
            else -> null
        }
        SocialPostFormat.PORTRAIT_4_5 -> when (chosenOption) {
            SocialPostGridOption.TWO_2X1 -> "Para Vertical conviene 2x2 o 2x3."
            else -> null
        }
    }
}

/**
 * Calcula celdas entre cuadradas (1:1) y 4:5 (aspect 0.80..1.0), sin separación entre ellas,
 * centradas dentro del área disponible entre encabezado y pie.
 */
fun computeCollageFrame(
    availWidth: Float,
    availHeight: Float,
    cols: Int,
    rows: Int
): CollageLayoutFrame {
    val safeCols = cols.coerceAtLeast(1)
    val safeRows = rows.coerceAtLeast(1)
    val safeW = availWidth.coerceAtLeast(1f)
    val safeH = availHeight.coerceAtLeast(1f)
    val maxCellW = safeW / safeCols
    val maxCellH = safeH / safeRows
    val cellW: Float
    val cellH: Float
    if (maxCellH < maxCellW) {
        cellW = maxCellH
        cellH = maxCellH
    } else {
        cellW = maxCellW
        cellH = minOf(maxCellH, maxCellW / 0.80f).coerceAtLeast(cellW)
    }
    val totalW = cellW * safeCols
    val totalH = cellH * safeRows
    return CollageLayoutFrame(
        left = ((safeW - totalW) / 2f).coerceAtLeast(0f),
        top = ((safeH - totalH) / 2f).coerceAtLeast(0f),
        width = totalW,
        height = totalH,
        cellWidth = cellW,
        cellHeight = cellH
    )
}

fun chooseWatermarkCorner(
    hasStockTopLeft: Boolean,
    hasOfferTopRight: Boolean,
    hasPriceBottomRight: Boolean,
    hasNameBottom: Boolean
): WatermarkCorner = when {
    !hasOfferTopRight -> WatermarkCorner.TOP_RIGHT
    !hasStockTopLeft -> WatermarkCorner.TOP_LEFT
    !hasNameBottom && !hasPriceBottomRight -> WatermarkCorner.BOTTOM_RIGHT
    !hasNameBottom -> WatermarkCorner.BOTTOM_LEFT
    else -> WatermarkCorner.TOP_RIGHT
}

/**
 * Nunca expone la cantidad numérica exacta de stock por defecto.
 */
fun resolveSocialStockBadgeText(product: KazitaProduct, display: SocialStockDisplay): String? =
    when (display) {
        SocialStockDisplay.NONE -> null
        SocialStockDisplay.AVAILABLE -> when {
            product.stock > 0 -> "Disponible"
            product.allowPreOrderWithoutStock -> "Por encargo"
            else -> "Agotado"
        }
        SocialStockDisplay.LAST_UNITS -> when {
            product.stock <= 0 -> if (product.allowPreOrderWithoutStock) "Por encargo" else "Agotado"
            product.stock <= product.minStock -> "Últimas unidades"
            else -> "Disponible"
        }
    }

/**
 * Construye el texto de acompañamiento para WhatsApp / redes.
 * Nunca expone costos, ganancias, comisiones ni roles.
 */
fun buildSocialPostWhatsappText(
    storeName: String,
    products: List<KazitaProduct>,
    catalogUrl: String,
    showPrices: Boolean = true,
    promoCodeNote: String = "",
    offerOverrides: Map<String, ProductOffer> = emptyMap(),
    featuredPromotion: KazitaPromotion? = null,
    allProductsForPromo: List<KazitaProduct> = emptyList(),
    nowMs: Long = System.currentTimeMillis()
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val cleanUrl = catalogUrl.trim()
    val sb = StringBuilder()
    sb.append("¡Hola! 😊 Mirá lo que tenemos en *").append(cleanStore).append("*:\n")
    if (featuredPromotion != null) {
        sb.append("🔥 *").append(featuredPromotion.shortBadgeLabel()).append("*: ")
            .append(featuredPromotion.name.trim().ifBlank { featuredPromotion.ruleSummary(allProductsForPromo.ifEmpty { products }) })
            .append(" (").append(featuredPromotion.ruleSummary(allProductsForPromo.ifEmpty { products })).append(")\n")
    }
    products.take(MAX_SOCIAL_POST_PRODUCTS).forEach { prod ->
        val eff = prod.resolveEffectivePriceWithOverride(offerOverrides[prod.id], nowMs)
        sb.append("• ").append(prod.name.trim())
        if (showPrices && eff.effectivePrice > 0.0) {
            if (eff.hasActiveOffer) {
                sb.append(" – Antes ").append(formatCurrency(eff.basePrice))
                    .append(", ahora *").append(formatCurrency(eff.effectivePrice)).append("* (-").append(eff.discountPercent).append("%)")
            } else {
                sb.append(" – *").append(formatCurrency(eff.effectivePrice)).append("*")
            }
        }
        sb.append("\n")
    }
    if (promoCodeNote.isNotBlank()) {
        sb.append(promoCodeNote.trim()).append("\n")
    }
    sb.append("Consultame y te cuento.")
    if (cleanUrl.isNotBlank()) {
        sb.append(" ").append(cleanUrl)
    }
    return sb.toString().trim()
}

// ---------------------------------------------------------------------------
// Fase 3: Helpers puros para Stock compacto, Vender ágil y Catálogo hub
// ---------------------------------------------------------------------------

const val UNASSIGNED_RECEIVABLE_PREFIX = "unassigned_sale_"

enum class StockFilterOption(val label: String) {
    ALL("Todos"),
    LOW_STOCK("Poco stock"),
    OUT_OF_STOCK("Sin stock"),
    WITH_VARIANTS("Con variantes"),
    HIDDEN("Ocultos")
}

enum class StockSortOption(val label: String) {
    NAME("Nombre"),
    STOCK("Stock"),
    PRICE("Precio"),
    RECENT("Recientes")
}

fun filterAndSortStockProducts(
    products: List<KazitaProduct>,
    query: String,
    filter: StockFilterOption,
    categoryFilter: String = "",
    sort: StockSortOption = StockSortOption.NAME,
    includeHiddenFilter: Boolean = true,
    nowMs: Long = System.currentTimeMillis(),
    variantsByProductId: Map<String, List<ProductVariant>> = emptyMap()
): List<KazitaProduct> {
    val q = query.trim()
    val cat = categoryFilter.trim()
    val effectiveFilter = if (!includeHiddenFilter && filter == StockFilterOption.HIDDEN) {
        StockFilterOption.ALL
    } else {
        filter
    }
    return products
        .filter { prod ->
            val cachedVars = variantsByProductId[prod.id].orEmpty().filterNot { it.deleted }
            val matchesQuery = q.isBlank() ||
                prod.name.contains(q, ignoreCase = true) ||
                prod.category.contains(q, ignoreCase = true) ||
                prod.detectedColors.any { it.contains(q, ignoreCase = true) } ||
                prod.variantAttributes.any { attr ->
                    attr.name.contains(q, ignoreCase = true) ||
                        attr.values.any { it.contains(q, ignoreCase = true) }
                } ||
                cachedVars.any { v ->
                    v.label.contains(q, ignoreCase = true) ||
                        v.attrs.values.any { it.contains(q, ignoreCase = true) }
                }
            val matchesCategory = cat.isBlank() || prod.category.trim().equals(cat, ignoreCase = true)
            val matchesFilter = when (effectiveFilter) {
                StockFilterOption.ALL -> true
                StockFilterOption.LOW_STOCK -> prod.isLowStock
                StockFilterOption.OUT_OF_STOCK -> prod.isOutOfStock
                StockFilterOption.WITH_VARIANTS -> prod.hasVariants
                StockFilterOption.HIDDEN -> !prod.visible
            }
            matchesQuery && matchesCategory && matchesFilter
        }
        .sortedWith(
            when (sort) {
                StockSortOption.NAME -> compareBy<KazitaProduct> { it.name.lowercase() }
                StockSortOption.STOCK -> compareBy<KazitaProduct> { it.stock }.thenBy { it.name.lowercase() }
                StockSortOption.PRICE -> compareByDescending<KazitaProduct> {
                    it.resolveEffectivePrice(nowMs).effectivePrice
                }.thenBy { it.name.lowercase() }
                StockSortOption.RECENT -> compareByDescending<KazitaProduct> { it.updatedAtMs }.thenBy { it.name.lowercase() }
            }
        )
}

fun sortProductsRecentlySoldFirst(
    products: List<KazitaProduct>,
    sales: List<KazitaSale>,
    query: String = "",
    categoryFilter: String = ""
): List<KazitaProduct> {
    val lastSoldByProductId = HashMap<String, Long>()
    val lastSoldByName = HashMap<String, Long>()
    for (sale in sales) {
        val ts = sale.createdAtMs
        if (ts <= 0L) continue
        for (line in sale.lineItems) {
            if (line.productId.isNotBlank()) {
                val prev = lastSoldByProductId[line.productId] ?: 0L
                if (ts > prev) lastSoldByProductId[line.productId] = ts
            }
            val cleanName = line.productName.trim().lowercase()
            if (cleanName.isNotBlank()) {
                val prevName = lastSoldByName[cleanName] ?: 0L
                if (ts > prevName) lastSoldByName[cleanName] = ts
            }
        }
    }
    val q = query.trim()
    val cat = categoryFilter.trim()
    return products
        .filter { prod ->
            val matchesQuery = q.isBlank() ||
                prod.name.contains(q, ignoreCase = true) ||
                prod.category.contains(q, ignoreCase = true) ||
                prod.detectedColors.any { it.contains(q, ignoreCase = true) }
            val matchesCat = cat.isBlank() || prod.category.trim().equals(cat, ignoreCase = true)
            matchesQuery && matchesCat
        }
        .sortedWith(
            compareBy<KazitaProduct> { it.isOutOfStock }
                .thenByDescending { prod ->
                    val byId = lastSoldByProductId[prod.id] ?: 0L
                    val byName = lastSoldByName[prod.name.trim().lowercase()] ?: 0L
                    maxOf(byId, byName)
                }
                .thenBy { it.name.lowercase() }
        )
}

fun formatCompactSaleStockLabel(
    stock: Int,
    minStock: Int,
    allowPreOrderWithoutStock: Boolean
): String = when {
    stock <= 0 && allowPreOrderWithoutStock -> "Por encargo"
    stock <= 0 -> "Sin stock"
    stock == 1 -> "Último"
    stock <= minStock -> "Poco ($stock)"
    else -> "$stock disp."
}

fun countUnpublishedCatalogChanges(
    products: List<KazitaProduct>,
    snapshot: PublicCatalogSnapshot?,
    nowMs: Long = System.currentTimeMillis()
): Int {
    val visibleActive = products.filter { it.active && it.visible && !it.deleted }
    if (snapshot == null) return visibleActive.size
    val snapshotById = snapshot.items.associateBy { it.id }
    val visibleById = visibleActive.associateBy { it.id }
    val modifiedOrAdded = visibleActive.count { prod ->
        val snapItem = snapshotById[prod.id]
        if (snapItem == null) {
            true
        } else {
            val eff = prod.resolveEffectivePrice(nowMs)
            prod.updatedAtMs > snapshot.updatedAtMs ||
                kotlin.math.abs(eff.effectivePrice - snapItem.salePrice) > 0.01 ||
                prod.stock.coerceAtLeast(0) != snapItem.stock ||
                prod.name.trim().take(80) != snapItem.name.trim() ||
                prod.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS) != snapItem.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS) ||
                (prod.photoVersion.isNotBlank() && prod.photoVersion != snapItem.photoVersion) ||
                prod.allowPreOrderWithoutStock != snapItem.allowPreOrderWithoutStock
        }
    }
    val removedOrHidden = snapshotById.keys.count { it !in visibleById }
    return modifiedOrAdded + removedOrHidden
}

fun formatCatalogAgeLabel(updatedAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    if (updatedAtMs <= 0L) return "Sin publicar todavía"
    val diffMins = ((nowMs - updatedAtMs).coerceAtLeast(0L)) / 60_000L
    return when {
        diffMins < 1L -> "Actualizado hace un momento"
        diffMins < 60L -> "Actualizado hace $diffMins min"
        diffMins < 24L * 60L -> "Actualizado hace ${diffMins / 60L} h"
        else -> "Actualizado hace ${diffMins / (24L * 60L)} d"
    }
}

// ---------------------------------------------------------------------------
// Fase 6.1: Reactivar clientes
// ---------------------------------------------------------------------------

const val CLIENT_REACTIVATION_COOLDOWN_MS = 7L * MILLIS_PER_DAY

enum class ClientReactivationRange(val label: String, val days: Int) {
    DAYS_15("15 días", 15),
    DAYS_30("30 días", 30),
    DAYS_60("60 días", 60),
    DAYS_90("90 días", 90),
    NEVER("Nunca compraron", -1)
}

data class ReactivationClientItem(
    val client: StoreClient,
    val daysSinceLastPurchase: Int?,
    val isNeverPurchased: Boolean
)

fun computeReactivationCandidates(
    clients: List<StoreClient>,
    range: ClientReactivationRange,
    nowMs: Long = System.currentTimeMillis()
): List<ReactivationClientItem> {
    val activeThresholdMs = if (range.days > 0) range.days.toLong() * MILLIS_PER_DAY else 0L
    return clients
        .asSequence()
        .filter { cli ->
            cli.lastContactedAtMs <= 0L || (nowMs - cli.lastContactedAtMs) >= CLIENT_REACTIVATION_COOLDOWN_MS
        }
        .mapNotNull { cli ->
            val neverBought = cli.lastPurchaseAtMs <= 0L && cli.purchaseCount <= 0
            when (range) {
                ClientReactivationRange.NEVER -> {
                    if (neverBought) ReactivationClientItem(cli, daysSinceLastPurchase = null, isNeverPurchased = true)
                    else null
                }
                else -> {
                    if (!neverBought && cli.lastPurchaseAtMs > 0L) {
                        val elapsed = (nowMs - cli.lastPurchaseAtMs).coerceAtLeast(0L)
                        if (elapsed >= activeThresholdMs) {
                            ReactivationClientItem(
                                client = cli,
                                daysSinceLastPurchase = (elapsed / MILLIS_PER_DAY).toInt(),
                                isNeverPurchased = false
                            )
                        } else null
                    } else null
                }
            }
        }
        .sortedWith(
            compareBy<ReactivationClientItem> {
                if (it.isNeverPurchased) it.client.createdAtMs else it.client.lastPurchaseAtMs
            }.thenBy { it.client.name.lowercase() }
        )
        .toList()
}

/**
 * Mensaje cercano para reactivar un cliente por WhatsApp.
 * Nunca incluye roles, costos, ganancias ni comisiones.
 */
fun buildClientReactivationWhatsappMessage(
    clientName: String,
    storeName: String,
    catalogUrl: String,
    activeOfferSummary: String = "",
    discountCode: String = ""
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val firstName = extractAttendantFirstName(clientName, fallback = "ahí")
    val sb = StringBuilder()
    sb.append("¡Hola ").append(firstName).append("! 😊 Hace un tiempo que no nos vemos en *").append(cleanStore).append("*. Tenemos novedades, ¿te cuento?")
    if (activeOfferSummary.isNotBlank()) {
        sb.append("\n🔥 ").append(activeOfferSummary.trim())
    }
    val cleanCode = normalizeDiscountCode(discountCode)
    if (cleanCode.isNotBlank()) {
        sb.append("\n🎟️ Código especial: *").append(cleanCode).append("*")
    }
    if (catalogUrl.isNotBlank()) {
        sb.append("\n").append(catalogUrl.trim())
    }
    return sb.toString()
}

fun buildClientReactivationWhatsappUrl(
    rawPhone: String,
    clientName: String,
    storeName: String,
    catalogUrl: String,
    activeOfferSummary: String = "",
    discountCode: String = ""
): String {
    val msg = buildClientReactivationWhatsappMessage(
        clientName = clientName,
        storeName = storeName,
        catalogUrl = catalogUrl,
        activeOfferSummary = activeOfferSummary,
        discountCode = discountCode
    )
    val encoded = java.net.URLEncoder.encode(msg, "UTF-8").replace("+", "%20")
    val digits = sanitizeWhatsappNumber(rawPhone)
    return if (hasValidWhatsappNumber(digits)) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
}

// ---------------------------------------------------------------------------
// Fase 6.2: Gastos y caja (Solo Dueño / Admin / Superusuario)
// ---------------------------------------------------------------------------

enum class ExpenseCategory(val label: String) {
    ALQUILER("Alquiler"),
    MERCADERIA("Mercadería"),
    SUELDOS("Sueldos"),
    SERVICIOS("Servicios"),
    TRANSPORTE("Transporte"),
    IMPUESTOS("Impuestos"),
    OTROS("Otros");

    companion object {
        fun fromRaw(raw: String?): ExpenseCategory =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true)
            } ?: OTROS
    }
}

@Keep
@IgnoreExtraProperties
data class KazitaExpense(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val amount: Double = 0.0,
    val categoryRaw: String = ExpenseCategory.OTROS.name,
    val paymentMethodRaw: String = SalePaymentMethod.EFECTIVO.name,
    val expenseDateMs: Long = System.currentTimeMillis(),
    val note: String = "",
    val recordedByUid: String = "",
    val recordedByEmail: String = "",
    val recordedByName: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = createdAtMs,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val deleted: Boolean = false,
    val deletedAtMs: Long = 0L,
    val deletedBy: String = "",
    val effectsReverted: TrashEffectsReverted? = null,
    val effectsSummary: String = ""
) {
    val category: ExpenseCategory get() = ExpenseCategory.fromRaw(categoryRaw)
    val paymentMethod: SalePaymentMethod get() = SalePaymentMethod.fromRaw(paymentMethodRaw)
}

enum class CashMovementType(val label: String) {
    INGRESO("Ingreso"),
    RETIRO("Retiro");

    companion object {
        fun fromRaw(raw: String?): CashMovementType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INGRESO
    }
}

@Keep
@IgnoreExtraProperties
data class CashMovement(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val sessionId: String = "",
    val typeRaw: String = CashMovementType.INGRESO.name,
    val amount: Double = 0.0,
    val note: String = "",
    val recordedByUid: String = "",
    val recordedByEmail: String = "",
    val recordedByName: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val type: CashMovementType get() = CashMovementType.fromRaw(typeRaw)
}

enum class CashSessionStatus(val label: String) {
    OPEN("Abierta"),
    CLOSED("Cerrada");

    companion object {
        fun fromRaw(raw: String?): CashSessionStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class CashSession(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val statusRaw: String = CashSessionStatus.OPEN.name,
    val openingCash: Double = 0.0,
    val closingCountedCash: Double = 0.0,
    val expectedCashAtClose: Double = 0.0,
    val cashDifference: Double = 0.0,
    val discrepancyNote: String = "",
    val openedByUid: String = "",
    val openedByEmail: String = "",
    val openedByName: String = "",
    val closedByUid: String = "",
    val closedByEmail: String = "",
    val closedByName: String = "",
    val openedAtMs: Long = System.currentTimeMillis(),
    val closedAtMs: Long = 0L,
    val updatedAtMs: Long = openedAtMs,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val status: CashSessionStatus get() = CashSessionStatus.fromRaw(statusRaw)
    val isOpen: Boolean get() = status == CashSessionStatus.OPEN
}

data class CashRegisterBreakdown(
    val openingCash: Double,
    val cashSales: Double,
    val cashCollections: Double,
    val cashInflows: Double,
    val cashExpenses: Double,
    val cashWithdrawals: Double,
    val expectedCash: Double
)

fun computeCashRegisterBreakdown(
    openingCash: Double,
    sales: List<KazitaSale>,
    collections: List<SalePaymentRecord>,
    movements: List<CashMovement>,
    expenses: List<KazitaExpense>,
    sessionOpenedAtMs: Long,
    sessionClosedAtMs: Long = 0L,
    nowMs: Long = System.currentTimeMillis()
): CashRegisterBreakdown {
    val endMs = if (sessionClosedAtMs > 0L) sessionClosedAtMs else nowMs
    val cashSales = sales
        .filter { it.createdAtMs in sessionOpenedAtMs..endMs && it.resolvedPaymentMethod() == SalePaymentMethod.EFECTIVO }
        .sumOf { it.resolvedAmountPaid() }
    val cashCollections = collections
        .filter { !it.isVoidEntry && it.createdAtMs in sessionOpenedAtMs..endMs && it.paymentMethod == SalePaymentMethod.EFECTIVO }
        .sumOf { it.amount.coerceAtLeast(0.0) }
    val cashInflows = movements
        .filter { it.createdAtMs in sessionOpenedAtMs..endMs && it.type == CashMovementType.INGRESO }
        .sumOf { it.amount.coerceAtLeast(0.0) }
    val cashWithdrawals = movements
        .filter { it.createdAtMs in sessionOpenedAtMs..endMs && it.type == CashMovementType.RETIRO }
        .sumOf { it.amount.coerceAtLeast(0.0) }
    val cashExpenses = expenses
        .filter { it.expenseDateMs in sessionOpenedAtMs..endMs && it.paymentMethod == SalePaymentMethod.EFECTIVO }
        .sumOf { it.amount.coerceAtLeast(0.0) }
    val expected = openingCash.coerceAtLeast(0.0) + cashSales + cashCollections + cashInflows - cashExpenses - cashWithdrawals
    return CashRegisterBreakdown(
        openingCash = openingCash.coerceAtLeast(0.0),
        cashSales = cashSales,
        cashCollections = cashCollections,
        cashInflows = cashInflows,
        cashExpenses = cashExpenses,
        cashWithdrawals = cashWithdrawals,
        expectedCash = expected
    )
}

fun computeCashDifference(countedCash: Double, expectedCash: Double): Double =
    countedCash.coerceAtLeast(0.0) - expectedCash

// ==================== G. LIMPIEZA DE ENCARGOS NO VENDIDOS Y VENTAS INCOMPLETAS ====================

enum class PreOrderCleanupAgeFilter(val label: String, val minDays: Int) {
    ALL("Todos", 0),
    DAYS_7("7+ días", 7),
    DAYS_15("15+ días", 15),
    DAYS_30("30+ días", 30),
    DAYS_60("60+ días", 60)
}

enum class PreOrderDepositDisposition(val label: String) {
    RETURN_TO_CLIENT("Devolver la seña"),
    KEEP_AS_INCOME("Conservar la seña como ingreso")
}

enum class IncompleteSaleCategory(val label: String) {
    FAILED_OFFLINE("Falló al sincronizar"),
    BROKEN_OR_EMPTY("Venta incompleta o dañada"),
    ON_CREDIT_BALANCE("Con saldo pendiente (A cuenta)")
}

data class CleanupSaleCandidate(
    val id: String,
    val category: IncompleteSaleCategory,
    val title: String,
    val subtitle: String,
    val totalAmount: Double,
    val amountPaid: Double,
    val balancePending: Double,
    val createdAtMs: Long,
    val isOfflinePending: Boolean,
    val hasRecordedPayments: Boolean,
    val cloudSale: KazitaSale? = null,
    val failedOfflineSale: PendingOfflineSaleRecord? = null
) {
    val isSafeToPreselect: Boolean
        get() = category != IncompleteSaleCategory.ON_CREDIT_BALANCE
}

data class CleanupOperationChunk<out T>(
    val chunkIndex: Int,
    val totalChunks: Int,
    val estimatedOps: Int,
    val items: List<T>
)

data class PendingCleanupRequest(
    val storeId: String,
    val preOrderIds: List<String>,
    val cloudSaleIds: List<String>,
    val failedOfflineSaleIds: List<String>,
    val depositDisposition: PreOrderDepositDisposition,
    val returnStockToInventory: Boolean
)

sealed class PendingCleanupState {
    data object Idle : PendingCleanupState()
    data class Running(
        val processedCount: Int,
        val totalCount: Int,
        val currentBatchIndex: Int,
        val totalBatches: Int
    ) : PendingCleanupState()

    data class Failed(
        val errorMessage: String,
        val failedBatchIndex: Int,
        val totalBatches: Int,
        val remainingPreOrderIds: List<String>,
        val remainingCloudSaleIds: List<String>,
        val remainingFailedOfflineSaleIds: List<String>,
        val depositDisposition: PreOrderDepositDisposition,
        val returnStockToInventory: Boolean
    ) : PendingCleanupState()

    data class Success(
        val deletedPreOrders: Int,
        val deletedCloudSales: Int,
        val deletedOfflineSales: Int,
        val returnedDepositsTotal: Double,
        val keptDepositsTotal: Double
    ) : PendingCleanupState()
}

fun requiresTypedCleanupConfirmation(selectedCount: Int): Boolean = selectedCount > 10

fun isValidCleanupConfirmationText(input: String): Boolean = input.trim() == "ELIMINAR"

fun filterUnsoldPreOrdersForCleanup(
    preOrders: List<KazitaPreOrder>,
    ageFilter: PreOrderCleanupAgeFilter = PreOrderCleanupAgeFilter.ALL,
    onlyWithoutDeposit: Boolean = false,
    query: String = "",
    nowMs: Long = System.currentTimeMillis()
): List<KazitaPreOrder> {
    val q = query.trim().lowercase()
    val minAgeMs = ageFilter.minDays.toLong() * MILLIS_PER_DAY
    return preOrders
        .filter { po ->
            if (po.status == PreOrderStatus.ENTREGADO) return@filter false
            if (onlyWithoutDeposit && po.depositAmount > 0.01) return@filter false
            if (minAgeMs > 0L) {
                val ageMs = (nowMs - po.createdAtMs).coerceAtLeast(0L)
                if (ageMs < minAgeMs) return@filter false
            }
            if (q.isNotBlank()) {
                val matches = po.productName.lowercase().contains(q) ||
                    po.customerName.lowercase().contains(q) ||
                    po.customerPhone.lowercase().contains(q) ||
                    po.sellerName.lowercase().contains(q)
                if (!matches) return@filter false
            }
            true
        }
        .sortedBy { it.createdAtMs }
}

fun isBrokenOrMalformedSale(sale: KazitaSale): Boolean {
    val hasNoItems = sale.lineItems.isEmpty() && sale.itemsSummary.isBlank()
    val hasNonPositiveTotal = sale.totalAmount <= 0.01 || sale.totalAmount.isNaN() || sale.totalAmount.isInfinite()
    val hasBrokenAmounts = sale.amountPaid.isNaN() || sale.balancePending.isNaN() ||
        sale.amountPaid < -0.01 || sale.balancePending < -0.01
    val hasMissingMeta = sale.sellerEmail.isBlank() && sale.sellerName.isBlank()
    return hasNoItems || hasNonPositiveTotal || hasBrokenAmounts || hasMissingMeta
}

fun classifySalesForCleanup(
    sales: List<KazitaSale>,
    failedOfflineSales: List<PendingOfflineSaleRecord>,
    includeOnCreditBalanceSales: Boolean = false,
    query: String = ""
): List<CleanupSaleCandidate> {
    val q = query.trim().lowercase()
    val candidates = mutableListOf<CleanupSaleCandidate>()

    failedOfflineSales.forEach { offline ->
        val summary = offline.lines
            .joinToString(", ") { "${it.quantity}x ${it.productName}" }
            .ifBlank { "Venta sin detalle" }
        val subtitle = buildString {
            append(IncompleteSaleCategory.FAILED_OFFLINE.label)
            if (offline.clientName.isNotBlank()) append(" · ${offline.clientName}")
            if (offline.errorMessage.isNotBlank()) append(" · ${offline.errorMessage.take(60)}")
        }
        candidates += CleanupSaleCandidate(
            id = "offline:${offline.localId}",
            category = IncompleteSaleCategory.FAILED_OFFLINE,
            title = summary,
            subtitle = subtitle,
            totalAmount = offline.totalAmount.coerceAtLeast(0.0),
            amountPaid = offline.amountPaid.coerceAtLeast(0.0),
            balancePending = (offline.totalAmount - offline.amountPaid).coerceAtLeast(0.0),
            createdAtMs = offline.createdAtMs,
            isOfflinePending = true,
            hasRecordedPayments = false,
            failedOfflineSale = offline
        )
    }

    sales.forEach { sale ->
        val broken = isBrokenOrMalformedSale(sale)
        val status = sale.resolvedPaymentStatus()
        val balancePending = sale.resolvedBalancePending()
        val amountPaid = sale.resolvedAmountPaid()
        val category = when {
            broken -> IncompleteSaleCategory.BROKEN_OR_EMPTY
            status == SalePaymentStatus.PENDIENTE || status == SalePaymentStatus.PARCIAL -> {
                if (!includeOnCreditBalanceSales) return@forEach
                IncompleteSaleCategory.ON_CREDIT_BALANCE
            }
            else -> return@forEach
        }
        val title = sale.itemsSummary.ifBlank {
            sale.resolvedLineItems().joinToString(", ") { "${it.quantity}x ${it.productName}" }
        }.ifBlank { "${sale.shortReceiptCode()} (Sin detalle)" }
        val subtitle = buildString {
            append(sale.shortReceiptCode())
            append(" · ")
            append(category.label)
            if (sale.clientName.isNotBlank()) append(" · ${sale.clientName}")
            if (balancePending > 0.01) append(" · Resta ${formatCurrency(balancePending)}")
        }
        candidates += CleanupSaleCandidate(
            id = "sale:${sale.id}",
            category = category,
            title = title,
            subtitle = subtitle,
            totalAmount = sale.totalAmount.coerceAtLeast(0.0),
            amountPaid = amountPaid,
            balancePending = balancePending,
            createdAtMs = sale.createdAtMs,
            isOfflinePending = false,
            hasRecordedPayments = amountPaid > 0.01,
            cloudSale = sale
        )
    }

    return candidates
        .filter { item ->
            if (q.isBlank()) true
            else item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                (item.cloudSale?.clientName?.lowercase()?.contains(q) == true) ||
                (item.cloudSale?.sellerName?.lowercase()?.contains(q) == true) ||
                (item.failedOfflineSale?.clientName?.lowercase()?.contains(q) == true)
        }
        .sortedWith(
            compareBy<CleanupSaleCandidate> {
                when (it.category) {
                    IncompleteSaleCategory.FAILED_OFFLINE -> 0
                    IncompleteSaleCategory.BROKEN_OR_EMPTY -> 1
                    IncompleteSaleCategory.ON_CREDIT_BALANCE -> 2
                }
            }.thenByDescending { it.createdAtMs }
        )
}

fun <T> chunkCleanupItemsByOpCost(
    items: List<T>,
    opCostOf: (T) -> Int,
    maxOpsPerBatch: Int = MAX_DELETE_BATCH_OPS
): List<CleanupOperationChunk<T>> {
    if (items.isEmpty()) return emptyList()
    val safeLimit = maxOpsPerBatch.coerceIn(1, MAX_DELETE_BATCH_OPS)
    val rawGroups = mutableListOf<Pair<Int, List<T>>>()
    var currentGroup = mutableListOf<T>()
    var currentOps = 0
    for (item in items) {
        val cost = opCostOf(item).coerceIn(1, safeLimit)
        if (currentGroup.isNotEmpty() && currentOps + cost > safeLimit) {
            rawGroups += currentOps to currentGroup.toList()
            currentGroup = mutableListOf()
            currentOps = 0
        }
        currentGroup += item
        currentOps += cost
    }
    if (currentGroup.isNotEmpty()) {
        rawGroups += currentOps to currentGroup.toList()
    }
    val total = rawGroups.size
    return rawGroups.mapIndexed { idx, (ops, group) ->
        CleanupOperationChunk(
            chunkIndex = idx,
            totalChunks = total,
            estimatedOps = ops,
            items = group
        )
    }
}

fun buildCleanupAuditSummary(
    deletedPreOrdersCount: Int,
    deletedSalesCount: Int,
    deletedOfflineSalesCount: Int,
    depositsTotal: Double,
    depositDisposition: PreOrderDepositDisposition,
    stockReturned: Boolean,
    actorEmail: String
): String {
    val parts = mutableListOf<String>()
    if (deletedPreOrdersCount > 0) {
        val depNote = if (depositsTotal > 0.01) {
            val action = if (depositDisposition == PreOrderDepositDisposition.RETURN_TO_CLIENT) {
                "señas devueltas"
            } else {
                "señas conservadas como ingreso"
            }
            " (${formatCurrency(depositsTotal)} $action)"
        } else ""
        parts += "$deletedPreOrdersCount encargo(s)$depNote"
    }
    val totalSales = deletedSalesCount + deletedOfflineSalesCount
    if (totalSales > 0) {
        val stockNote = if (stockReturned) " con devolución de stock" else " sin devolver stock"
        parts += "$totalSales venta(s)$stockNote"
    }
    val body = parts.joinToString(" y ").ifBlank { "0 elementos" }
    return "Limpieza de pendientes: $body por ${actorEmail.trim().lowercase()}.".take(300)
}

// ==================== IMPORTACIÓN MASIVA DE PRODUCTOS (CSV / XLSX) ====================

const val MAX_IMPORT_FILE_BYTES = 5 * 1024 * 1024
const val MAX_IMPORT_ROWS = 2_000
const val SPARK_QUOTA_WARNING_PRODUCTS = 1_000
const val MAX_PRODUCT_IMPORT_BATCH_OPS = 400
const val IMPORT_UNDO_WINDOW_MS = 24L * 60L * 60L * 1000L
private const val MAX_IMPORT_ZIP_ENTRY_BYTES = 20 * 1024 * 1024

enum class ProductImportFileFormat(val label: String) {
    CSV("CSV"),
    XLSX("Excel (.xlsx)")
}

enum class ProductImportField(val label: String) {
    IGNORE("Ignorar"),
    NAME("Nombre *"),
    CATEGORY("Categoría"),
    SALE_PRICE("Precio de venta *"),
    UNIT_COST("Costo"),
    STOCK("Stock"),
    MIN_STOCK("Stock mínimo"),
    VISIBLE("Visible"),
    ALLOW_PREORDER("Encargo sin stock"),
    PHOTO_URL("Foto URL"),
    SIZE("Talle"),
    COLOR("Color"),
    VARIANT("Variante")
}

enum class ProductImportMode(val label: String, val subtitle: String) {
    CREATE_ONLY(
        label = "Solo crear nuevos",
        subtitle = "Crea productos nuevos y omite los que ya existen"
    ),
    CREATE_AND_UPDATE(
        label = "Crear nuevos y actualizar",
        subtitle = "Crea nuevos y actualiza precio, costo, stock, mínimo y categoría"
    ),
    UPDATE_STOCK_AND_PRICES(
        label = "Solo actualizar stock y precios",
        subtitle = "Actualiza stock, precio y costo en existentes; omite los nuevos"
    )
}

enum class ImportRowSeverity {
    VALID,
    WARNING,
    ERROR
}

enum class ImportRowAction {
    CREATE,
    UPDATE,
    SKIP,
    ERROR
}

data class ImportSheetData(
    val name: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val detectedDelimiter: Char? = null,
    val detectedEncoding: String = "UTF-8"
)

data class ParsedProductImportWorkbook(
    val fileName: String,
    val format: ProductImportFileFormat,
    val sheets: List<ImportSheetData>,
    val rawByteSize: Int
)

data class ParsedProductValues(
    val name: String,
    val category: String,
    val salePrice: Double,
    val unitCost: Double,
    val stock: Int,
    val minStock: Int,
    val visible: Boolean,
    val allowPreOrderWithoutStock: Boolean,
    val photoUrl: String,
    val size: String = "",
    val color: String = "",
    val variantLabel: String = ""
)

data class ProductImportRowPreview(
    val rowNumber: Int,
    val rawCells: List<String>,
    val parsed: ParsedProductValues,
    val action: ImportRowAction,
    val severity: ImportRowSeverity,
    val statusMessage: String,
    val matchedProductId: String? = null,
    val defaultSelected: Boolean = severity != ImportRowSeverity.ERROR && action != ImportRowAction.SKIP
)

data class ProductImportPreviewSummary(
    val rows: List<ProductImportRowPreview>,
    val validCount: Int,
    val warningCount: Int,
    val errorCount: Int,
    val createCount: Int,
    val updateCount: Int,
    val skipCount: Int
) {
    val totalRows: Int get() = rows.size
}

data class ProductImportPreparedItem(
    val rowNumber: Int,
    val product: KazitaProduct,
    val isNew: Boolean,
    val updateStockAndPricesOnly: Boolean,
    val variantAttributes: List<VariantAttributeDef> = emptyList(),
    val variants: List<ProductVariant> = emptyList()
)

data class ProductImportChunk(
    val chunkIndex: Int,
    val totalChunks: Int,
    val estimatedOps: Int,
    val items: List<ProductImportPreparedItem>
)

data class ProductImportUndoRecord(
    val importId: String,
    val storeId: String,
    val createdProductIds: List<String>,
    val createdAtMs: Long,
    val expiresAtMs: Long,
    val createdCount: Int
) {
    fun isExpired(nowMs: Long = System.currentTimeMillis()): Boolean = nowMs > expiresAtMs
}

data class ProductImportExecutionResult(
    val importId: String,
    val createdCount: Int,
    val updatedCount: Int,
    val skippedCount: Int,
    val errorRows: List<ProductImportRowPreview>,
    val createdProductIds: List<String>,
    val unpublishedHintCount: Int,
    val undoRecord: ProductImportUndoRecord?
)

sealed class ProductImportSessionState {
    data object Idle : ProductImportSessionState()
    data class Parsing(val fileName: String) : ProductImportSessionState()
    data class LoadError(val message: String) : ProductImportSessionState()
    data class Ready(
        val workbook: ParsedProductImportWorkbook,
        val selectedSheetIndex: Int,
        val columnMapping: Map<Int, ProductImportField>,
        val mode: ProductImportMode,
        val preview: ProductImportPreviewSummary,
        val selectedRowNumbers: Set<Int>
    ) : ProductImportSessionState() {
        val currentSheet: ImportSheetData
            get() = workbook.sheets[selectedSheetIndex.coerceIn(0, workbook.sheets.lastIndex)]
    }
    data class Running(
        val processedCount: Int,
        val totalCount: Int,
        val currentBatch: Int,
        val totalBatches: Int
    ) : ProductImportSessionState()
    data class PausedWithError(
        val errorMessage: String,
        val failedBatchIndex: Int,
        val totalBatches: Int,
        val completedCount: Int,
        val totalCount: Int,
        val pendingChunks: List<ProductImportChunk>,
        val accumulatedCreatedIds: List<String>,
        val accumulatedCreatedCount: Int,
        val accumulatedUpdatedCount: Int,
        val skippedCount: Int,
        val errorRows: List<ProductImportRowPreview>,
        val headers: List<String>,
        val importId: String
    ) : ProductImportSessionState()
    data class Completed(
        val result: ProductImportExecutionResult,
        val headers: List<String>
    ) : ProductImportSessionState()
}

private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
private val MULTI_SPACE_REGEX = Regex("\\s+")
private val HEADER_PUNCT_REGEX = Regex("[_\\-./:()\\[\\]]+")
private val THOUSANDS_DOT_ONLY_REGEX = Regex("^\\d{1,3}(\\.\\d{3})+$")
private val THOUSANDS_COMMA_ONLY_REGEX = Regex("^\\d{1,3}(,\\d{3})+$")
private val CURRENCY_STRIP_REGEX = Regex("(?i)(ars|usd|u\\\$s|us\\$|\\$|\\s|\\u00A0)")

fun normalizeProductLookupKey(raw: String): String {
    val decomposed = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD)
    val withoutMarks = COMBINING_MARKS_REGEX.replace(decomposed, "")
    return MULTI_SPACE_REGEX.replace(withoutMarks.lowercase(Locale.ROOT), " ").trim()
}

fun normalizeImportHeader(raw: String): String {
    val clean = normalizeProductLookupKey(raw)
    val noPunct = HEADER_PUNCT_REGEX.replace(clean, " ")
    return MULTI_SPACE_REGEX.replace(noPunct, " ").trim()
}

private val IMPORT_HEADER_SYNONYMS: List<Pair<ProductImportField, List<String>>> = listOf(
    ProductImportField.NAME to listOf(
        "nombre", "nombre del producto", "producto", "articulo", "detalle", "descripcion", "item", "titulo"
    ),
    ProductImportField.CATEGORY to listOf(
        "categoria", "rubro", "tipo", "linea", "familia", "seccion"
    ),
    ProductImportField.SALE_PRICE to listOf(
        "precio de venta", "precio venta", "precio", "pvp", "venta", "precio unitario", "precio lista", "valor"
    ),
    ProductImportField.UNIT_COST to listOf(
        "costo", "precio de costo", "costo unitario", "costo base", "precio costo", "compra", "precio compra"
    ),
    ProductImportField.STOCK to listOf(
        "stock", "cantidad", "existencia", "existencias", "unidades", "stock actual", "disponible"
    ),
    ProductImportField.MIN_STOCK to listOf(
        "stock minimo", "minimo", "stock min", "min", "alerta stock", "stock de alerta"
    ),
    ProductImportField.VISIBLE to listOf(
        "visible", "en catalogo", "publicado", "mostrar", "catalogo"
    ),
    ProductImportField.ALLOW_PREORDER to listOf(
        "encargo sin stock", "encargo", "por encargo", "permite encargo", "permitir encargo", "se encarga"
    ),
    ProductImportField.PHOTO_URL to listOf(
        "foto", "foto url", "url foto", "imagen", "url imagen", "link foto", "url"
    ),
    ProductImportField.SIZE to listOf(
        "talle", "talla", "size", "numero", "medida"
    ),
    ProductImportField.COLOR to listOf(
        "color", "colour", "tono"
    ),
    ProductImportField.VARIANT to listOf(
        "variante", "variant", "opcion"
    )
)

fun autoMapImportColumns(headers: List<String>): Map<Int, ProductImportField> {
    val result = linkedMapOf<Int, ProductImportField>()
    val assignedFields = mutableSetOf<ProductImportField>()
    val normalizedHeaders = headers.map { normalizeImportHeader(it) }

    // Pass 1: exact normalized match
    normalizedHeaders.forEachIndexed { colIdx, norm ->
        if (norm.isBlank()) {
            result[colIdx] = ProductImportField.IGNORE
            return@forEachIndexed
        }
        val exact = IMPORT_HEADER_SYNONYMS.firstOrNull { (field, syns) ->
            field !in assignedFields && syns.any { it == norm }
        }?.first
        if (exact != null) {
            assignedFields += exact
            result[colIdx] = exact
        }
    }

    // Pass 2: prefix/contains heuristic for remaining columns
    normalizedHeaders.forEachIndexed { colIdx, norm ->
        if (colIdx in result) return@forEachIndexed
        if (norm.isBlank()) {
            result[colIdx] = ProductImportField.IGNORE
            return@forEachIndexed
        }
        val partial = IMPORT_HEADER_SYNONYMS.firstOrNull { (field, syns) ->
            field !in assignedFields && syns.any { syn ->
                norm.startsWith("$syn ") || norm.endsWith(" $syn") || (syn.length >= 5 && norm.contains(syn))
            }
        }?.first
        if (partial != null) {
            assignedFields += partial
            result[colIdx] = partial
        } else {
            result[colIdx] = ProductImportField.IGNORE
        }
    }
    return result
}

fun parseArgentineNumber(raw: String): Double? {
    val trimmed = CURRENCY_STRIP_REGEX.replace(raw, "").trim()
    if (trimmed.isEmpty()) return null
    val negative = trimmed.startsWith("-")
    val body = if (negative || trimmed.startsWith("+")) trimmed.substring(1) else trimmed
    if (body.isEmpty()) return null
    if (!body.all { it.isDigit() || it == '.' || it == ',' }) return null
    if (!body.any { it.isDigit() }) return null

    val hasDot = '.' in body
    val hasComma = ',' in body
    val normalized: String = when {
        hasDot && hasComma -> {
            val lastDot = body.lastIndexOf('.')
            val lastComma = body.lastIndexOf(',')
            if (lastComma > lastDot) {
                // Format like 10.000,50 -> strip dots, comma becomes decimal
                val intPart = body.substring(0, lastComma)
                val decPart = body.substring(lastComma + 1)
                if (',' in intPart || '.' in decPart || decPart.isEmpty()) return null
                intPart.replace(".", "") + "." + decPart
            } else {
                // Format like 10,000.50 -> strip commas, dot remains decimal
                val intPart = body.substring(0, lastDot)
                val decPart = body.substring(lastDot + 1)
                if ('.' in intPart || ',' in decPart || decPart.isEmpty()) return null
                intPart.replace(",", "") + "." + decPart
            }
        }
        hasComma -> {
            val commaCount = body.count { it == ',' }
            if (commaCount > 1) {
                if (THOUSANDS_COMMA_ONLY_REGEX.matches(body)) body.replace(",", "") else return null
            } else {
                val idx = body.indexOf(',')
                val before = body.substring(0, idx)
                val after = body.substring(idx + 1)
                if (before.isEmpty() || after.isEmpty()) return null
                "$before.$after"
            }
        }
        hasDot -> {
            val dotCount = body.count { it == '.' }
            if (dotCount > 1) {
                if (THOUSANDS_DOT_ONLY_REGEX.matches(body)) body.replace(".", "") else return null
            } else {
                val idx = body.indexOf('.')
                val before = body.substring(0, idx)
                val after = body.substring(idx + 1)
                if (before.isEmpty() || after.isEmpty()) return null
                // Argentine rule: "10.000" / "1.500" -> 10000 / 1500, while "0.500" / "10.50" -> decimal
                if (before != "0" && after.length == 3) {
                    before + after
                } else {
                    "$before.$after"
                }
            }
        }
        else -> body
    }
    val value = normalized.toDoubleOrNull() ?: return null
    if (!value.isFinite()) return null
    return if (negative) -value else value
}

fun parseSpanishBoolean(raw: String, defaultValue: Boolean): Pair<Boolean, Boolean> {
    val clean = normalizeProductLookupKey(raw)
    if (clean.isEmpty()) return defaultValue to true
    return when (clean) {
        "si", "s", "true", "1", "yes", "y", "activo", "activa", "visible", "x" -> true to true
        "no", "n", "false", "0", "oculto", "oculta", "inactivo" -> false to true
        else -> defaultValue to false
    }
}

fun decodeCsvBytesWithEncoding(bytes: ByteArray): Pair<String, String> {
    if (bytes.size >= 3 &&
        bytes[0] == 0xEF.toByte() &&
        bytes[1] == 0xBB.toByte() &&
        bytes[2] == 0xBF.toByte()
    ) {
        val text = String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        return text to "UTF-8 (BOM)"
    }
    if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
        val text = String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        return text to "UTF-16LE"
    }
    if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
        val text = String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        return text to "UTF-16BE"
    }
    return try {
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val decoded = decoder.decode(ByteBuffer.wrap(bytes)).toString()
        decoded to "UTF-8"
    } catch (_: Exception) {
        val win1252 = Charset.forName("windows-1252")
        String(bytes, win1252) to "Windows-1252"
    }
}

fun detectCsvDelimiter(text: String): Char {
    val candidates = listOf(';', ',', '\t')
    val sampleLines = text.lineSequence()
        .filter { it.trim().isNotEmpty() }
        .take(15)
        .toList()
    if (sampleLines.isEmpty()) return ';'

    var bestChar = ';'
    var bestScore = -1
    for (delim in candidates) {
        val counts = sampleLines.map { line ->
            var cols = 1
            var inQuotes = false
            var i = 0
            while (i < line.length) {
                val c = line[i]
                if (c == '"') {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                } else if (c == delim && !inQuotes) {
                    cols++
                }
                i++
            }
            cols
        }
        val firstCols = counts.firstOrNull() ?: 1
        if (firstCols <= 1 && counts.max() <= 1) continue
        val consistentLines = counts.count { it == firstCols && it > 1 }
        val score = consistentLines * 100 + counts.sum() + if (delim == ';') 1 else 0
        if (score > bestScore) {
            bestScore = score
            bestChar = delim
        }
    }
    return bestChar
}

fun parseCsvGrid(text: String, delimiter: Char): List<List<String>> {
    val rows = mutableListOf<List<String>>()
    var currentRow = mutableListOf<String>()
    val cell = StringBuilder()
    var inQuotes = false
    var i = 0
    val len = text.length

    while (i < len) {
        val ch = text[i]
        if (inQuotes) {
            if (ch == '"') {
                if (i + 1 < len && text[i + 1] == '"') {
                    cell.append('"')
                    i += 2
                    continue
                } else {
                    inQuotes = false
                }
            } else {
                cell.append(ch)
            }
        } else {
            when (ch) {
                '"' -> {
                    if (cell.isEmpty()) {
                        inQuotes = true
                    } else {
                        cell.append(ch)
                    }
                }
                delimiter -> {
                    currentRow.add(cell.toString().trim())
                    cell.clear()
                }
                '\r' -> {
                    currentRow.add(cell.toString().trim())
                    cell.clear()
                    if (currentRow.any { it.isNotBlank() }) {
                        rows.add(currentRow)
                    }
                    currentRow = mutableListOf()
                    if (i + 1 < len && text[i + 1] == '\n') {
                        i++
                    }
                }
                '\n' -> {
                    currentRow.add(cell.toString().trim())
                    cell.clear()
                    if (currentRow.any { it.isNotBlank() }) {
                        rows.add(currentRow)
                    }
                    currentRow = mutableListOf()
                }
                else -> cell.append(ch)
            }
        }
        i++
    }
    if (cell.isNotEmpty() || currentRow.isNotEmpty()) {
        currentRow.add(cell.toString().trim())
        if (currentRow.any { it.isNotBlank() }) {
            rows.add(currentRow)
        }
    }
    return rows
}

fun parseCsvImportBytes(
    bytes: ByteArray,
    fileName: String = "productos.csv"
): Result<ParsedProductImportWorkbook> {
    if (bytes.size > MAX_IMPORT_FILE_BYTES) {
        return Result.failure(IllegalArgumentException("El archivo supera el límite de 5 MB."))
    }
    if (bytes.isEmpty()) {
        return Result.failure(IllegalArgumentException("El archivo está vacío."))
    }
    val (decodedText, encodingName) = decodeCsvBytesWithEncoding(bytes)
    val delimiter = detectCsvDelimiter(decodedText)
    val grid = parseCsvGrid(decodedText, delimiter)
    if (grid.isEmpty()) {
        return Result.failure(IllegalArgumentException("No se encontraron filas con datos en el archivo CSV."))
    }
    val headers = grid.first().mapIndexed { idx, value ->
        value.trim().ifBlank { "Columna ${idx + 1}" }
    }
    val dataRows = grid.drop(1)
    if (dataRows.size > MAX_IMPORT_ROWS) {
        return Result.failure(
            IllegalArgumentException(
                "El archivo tiene ${dataRows.size} filas de datos y supera el límite de $MAX_IMPORT_ROWS filas por archivo."
            )
        )
    }
    val normalizedRows = dataRows.map { row ->
        val padded = row.toMutableList()
        while (padded.size < headers.size) padded.add("")
        padded
    }
    return Result.success(
        ParsedProductImportWorkbook(
            fileName = fileName,
            format = ProductImportFileFormat.CSV,
            sheets = listOf(
                ImportSheetData(
                    name = "CSV",
                    headers = headers,
                    rows = normalizedRows,
                    detectedDelimiter = delimiter,
                    detectedEncoding = encodingName
                )
            ),
            rawByteSize = bytes.size
        )
    )
}

private fun parseExcelColumnRef(cellRef: String): Int {
    if (cellRef.isBlank()) return -1
    var col = 0
    var hasLetter = false
    for (ch in cellRef) {
        if (ch in 'A'..'Z') {
            hasLetter = true
            col = col * 26 + (ch - 'A' + 1)
        } else if (ch in 'a'..'z') {
            hasLetter = true
            col = col * 26 + (ch - 'a' + 1)
        } else if (ch.isDigit()) {
            break
        }
    }
    return if (hasLetter) col - 1 else -1
}

private fun normalizeZipEntryPath(rawPath: String): String {
    val clean = rawPath.replace('\\', '/').trimStart('/')
    return if (clean.startsWith("xl/", ignoreCase = true) || clean.startsWith("_rels/", ignoreCase = true)) {
        clean
    } else if (clean.startsWith("../")) {
        clean.removePrefix("../")
    } else {
        "xl/$clean"
    }
}

private fun formatXlsxNumericCachedValue(rawValue: String): String {
    val clean = rawValue.trim()
    if (clean.isEmpty()) return ""
    val dec = try {
        BigDecimal(clean)
    } catch (_: Exception) {
        return clean
    }
    val rounded = dec.setScale(4, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain = rounded.toPlainString()
    val dotIdx = plain.indexOf('.')
    if (dotIdx > 0) {
        val after = plain.substring(dotIdx + 1)
        // Preserve 3-digit fractional numbers unambiguously as comma-decimal for Argentine parser
        if (after.length == 3) {
            return plain.replace('.', ',')
        }
    }
    return plain
}

private fun parseXlsxSharedStrings(xmlBytes: ByteArray): List<String> {
    val list = mutableListOf<String>()
    val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
    val parser = factory.newPullParser()
    parser.setInput(StringReader(String(xmlBytes, Charsets.UTF_8)))
    var inSi = false
    var inT = false
    var rPhDepth = 0
    val sb = StringBuilder()
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        when (event) {
            XmlPullParser.START_TAG -> {
                val tag = parser.name?.substringAfter(':')
                when (tag) {
                    "si" -> {
                        inSi = true
                        sb.clear()
                    }
                    "rPh" -> if (inSi) rPhDepth++
                    "t" -> if (inSi && rPhDepth == 0) inT = true
                }
            }
            XmlPullParser.TEXT -> {
                if (inSi && inT && rPhDepth == 0) {
                    sb.append(parser.text ?: "")
                }
            }
            XmlPullParser.END_TAG -> {
                val tag = parser.name?.substringAfter(':')
                when (tag) {
                    "t" -> inT = false
                    "rPh" -> if (rPhDepth > 0) rPhDepth--
                    "si" -> {
                        if (inSi) {
                            list.add(sb.toString())
                            inSi = false
                        }
                    }
                }
            }
        }
        event = parser.next()
    }
    return list
}

private fun parseXlsxWorkbookRels(xmlBytes: ByteArray): Map<String, String> {
    val rels = linkedMapOf<String, String>()
    val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
    val parser = factory.newPullParser()
    parser.setInput(StringReader(String(xmlBytes, Charsets.UTF_8)))
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        if (event == XmlPullParser.START_TAG && parser.name?.substringAfter(':') == "Relationship") {
            var id = ""
            var target = ""
            for (idx in 0 until parser.attributeCount) {
                when (parser.getAttributeName(idx).substringAfter(':')) {
                    "Id" -> id = parser.getAttributeValue(idx)
                    "Target" -> target = parser.getAttributeValue(idx)
                }
            }
            if (id.isNotBlank() && target.isNotBlank()) {
                rels[id] = normalizeZipEntryPath(target)
            }
        }
        event = parser.next()
    }
    return rels
}

private fun parseXlsxWorkbookSheets(
    workbookBytes: ByteArray,
    rels: Map<String, String>
): List<Pair<String, String>> {
    val sheets = mutableListOf<Pair<String, String>>()
    val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
    val parser = factory.newPullParser()
    parser.setInput(StringReader(String(workbookBytes, Charsets.UTF_8)))
    var event = parser.eventType
    var seq = 1
    while (event != XmlPullParser.END_DOCUMENT) {
        if (event == XmlPullParser.START_TAG && parser.name?.substringAfter(':') == "sheet") {
            var name = ""
            var rId = ""
            for (idx in 0 until parser.attributeCount) {
                val attrName = parser.getAttributeName(idx)
                when {
                    attrName == "name" -> name = parser.getAttributeValue(idx)
                    attrName == "r:id" || attrName.endsWith(":id") || attrName == "id" -> {
                        if (rId.isBlank() || attrName == "r:id" || attrName.endsWith(":id")) {
                            rId = parser.getAttributeValue(idx)
                        }
                    }
                }
            }
            val resolvedPath = rels[rId] ?: "xl/worksheets/sheet$seq.xml"
            sheets += (name.ifBlank { "Hoja $seq" }) to resolvedPath
            seq++
        }
        event = parser.next()
    }
    return sheets
}

private fun parseExcelRowRef(cellRef: String): Int {
    var row = 0
    var hasDigit = false
    for (ch in cellRef) {
        if (ch in '0'..'9') {
            hasDigit = true
            row = row * 10 + (ch - '0')
        }
    }
    return if (hasDigit) row else -1
}

private fun parseXlsxSheetRows(
    sheetBytes: ByteArray,
    sharedStrings: List<String>
): List<List<String>> {
    data class MergeRegion(val startRow: Int, val endRow: Int, val startCol: Int, val endCol: Int)
    data class IndexedRow(val excelRow: Int, val cells: MutableMap<Int, String>)

    val rawRows = mutableListOf<IndexedRow>()
    val mergeRegions = mutableListOf<MergeRegion>()
    var maxColIdx = 0
    val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
    val parser = factory.newPullParser()
    parser.setInput(StringReader(String(sheetBytes, Charsets.UTF_8)))

    var inSheetData = false
    var inMergeCells = false
    var inRow = false
    var inCell = false
    var cellType = ""
    var cellColIdx = -1
    var nextSequentialCol = 0
    var currentRowNum = 0
    var nextSequentialRow = 1
    var inV = false
    var inIs = false
    var inT = false
    var inF = false
    val vBuffer = StringBuilder()
    val isBuffer = StringBuilder()
    var currentRowCells = sortedMapOf<Int, String>()

    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        when (event) {
            XmlPullParser.START_TAG -> {
                val tag = parser.name?.substringAfter(':')
                when (tag) {
                    "sheetData" -> inSheetData = true
                    "mergeCells" -> inMergeCells = true
                    "mergeCell" -> if (inMergeCells) {
                        var refAttr = ""
                        for (idx in 0 until parser.attributeCount) {
                            if (parser.getAttributeName(idx).substringAfter(':') == "ref") {
                                refAttr = parser.getAttributeValue(idx)
                            }
                        }
                        val parts = refAttr.split(':')
                        if (parts.size == 2) {
                            val c1 = parseExcelColumnRef(parts[0])
                            val r1 = parseExcelRowRef(parts[0])
                            val c2 = parseExcelColumnRef(parts[1])
                            val r2 = parseExcelRowRef(parts[1])
                            if (c1 >= 0 && r1 >= 1 && c2 >= c1 && r2 >= r1) {
                                mergeRegions += MergeRegion(r1, r2, c1, c2)
                            }
                        }
                    }
                    "row" -> if (inSheetData && !inMergeCells) {
                        inRow = true
                        nextSequentialCol = 0
                        currentRowCells = sortedMapOf()
                        var parsedRow = -1
                        for (idx in 0 until parser.attributeCount) {
                            if (parser.getAttributeName(idx).substringAfter(':') == "r") {
                                parsedRow = parser.getAttributeValue(idx).toIntOrNull() ?: -1
                            }
                        }
                        currentRowNum = if (parsedRow >= 1) parsedRow else nextSequentialRow
                        nextSequentialRow = currentRowNum + 1
                    }
                    "c" -> if (inRow) {
                        inCell = true
                        cellType = ""
                        var colFromRef = -1
                        for (idx in 0 until parser.attributeCount) {
                            when (parser.getAttributeName(idx).substringAfter(':')) {
                                "r" -> colFromRef = parseExcelColumnRef(parser.getAttributeValue(idx))
                                "t" -> cellType = parser.getAttributeValue(idx)
                            }
                        }
                        cellColIdx = if (colFromRef >= 0) colFromRef else nextSequentialCol
                        nextSequentialCol = cellColIdx + 1
                        vBuffer.clear()
                        isBuffer.clear()
                    }
                    "f" -> if (inCell) inF = true
                    "v" -> if (inCell && !inF) inV = true
                    "is" -> if (inCell) inIs = true
                    "t" -> if (inCell && inIs) inT = true
                }
            }
            XmlPullParser.TEXT -> {
                if (inCell && !inF) {
                    if (inV) vBuffer.append(parser.text ?: "")
                    if (inIs && inT) isBuffer.append(parser.text ?: "")
                }
            }
            XmlPullParser.END_TAG -> {
                val tag = parser.name?.substringAfter(':')
                when (tag) {
                    "t" -> inT = false
                    "is" -> inIs = false
                    "v" -> inV = false
                    "f" -> inF = false
                    "c" -> if (inCell) {
                        val rawV = vBuffer.toString()
                        val resolved = when (cellType) {
                            "s" -> {
                                val ssIdx = rawV.trim().toIntOrNull()
                                if (ssIdx != null && ssIdx in sharedStrings.indices) sharedStrings[ssIdx].trim() else ""
                            }
                            "inlineStr" -> isBuffer.toString().trim()
                            "str" -> rawV.trim()
                            "b" -> if (rawV.trim() == "1" || rawV.trim().equals("true", ignoreCase = true)) "Sí" else "No"
                            "e" -> rawV.trim()
                            else -> {
                                if (rawV.isNotBlank()) formatXlsxNumericCachedValue(rawV) else isBuffer.toString().trim()
                            }
                        }
                        if (resolved.isNotBlank()) {
                            currentRowCells[cellColIdx] = resolved
                            if (cellColIdx > maxColIdx) maxColIdx = cellColIdx
                        }
                        inCell = false
                    }
                    "row" -> if (inRow) {
                        if (currentRowCells.values.any { it.isNotBlank() }) {
                            rawRows.add(IndexedRow(currentRowNum, currentRowCells.toMutableMap()))
                        }
                        inRow = false
                    }
                    "mergeCells" -> inMergeCells = false
                    "sheetData" -> inSheetData = false
                }
            }
        }
        event = parser.next()
    }

    val filteredRows = if (mergeRegions.isEmpty()) {
        rawRows
    } else {
        rawRows.mapNotNull { indexed ->
            val r = indexed.excelRow
            val cleaned = indexed.cells.filterKeys { c ->
                val childOfMerge = mergeRegions.any { m ->
                    r in m.startRow..m.endRow && c in m.startCol..m.endCol && !(r == m.startRow && c == m.startCol)
                }
                !childOfMerge
            }.toMutableMap()
            if (cleaned.values.none { it.isNotBlank() }) return@mapNotNull null
            val horizMergesOnRow = mergeRegions.filter { r in it.startRow..it.endRow && it.endCol > it.startCol }
            val onlyMergedBannerCells = horizMergesOnRow.isNotEmpty() && cleaned.entries.all { (col, valStr) ->
                valStr.isBlank() || horizMergesOnRow.any { col in it.startCol..it.endCol }
            }
            if (onlyMergedBannerCells) null else IndexedRow(r, cleaned)
        }
    }

    if (filteredRows.isEmpty()) return emptyList()
    val effectiveMaxCol = filteredRows.maxOfOrNull { row -> row.cells.keys.maxOrNull() ?: 0 } ?: maxColIdx
    val colCount = (effectiveMaxCol + 1).coerceAtLeast(1)
    return filteredRows.map { row ->
        List(colCount) { idx -> row.cells[idx]?.trim().orEmpty() }
    }
}

fun parseXlsxImportBytes(
    bytes: ByteArray,
    fileName: String = "productos.xlsx"
): Result<ParsedProductImportWorkbook> {
    if (bytes.size > MAX_IMPORT_FILE_BYTES) {
        return Result.failure(IllegalArgumentException("El archivo supera el límite de 5 MB."))
    }
    if (bytes.isEmpty()) {
        return Result.failure(IllegalArgumentException("El archivo está vacío."))
    }
    val entries = linkedMapOf<String, ByteArray>()
    try {
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            val buf = ByteArray(8192)
            while (true) {
                val entry = zis.nextEntry ?: break
                val normName = entry.name.replace('\\', '/').trimStart('/')
                val lowerName = normName.lowercase(Locale.ROOT)
                val shouldRead = !entry.isDirectory && (
                    lowerName == "xl/workbook.xml" ||
                        lowerName == "xl/_rels/workbook.xml.rels" ||
                        lowerName == "xl/sharedstrings.xml" ||
                        (lowerName.startsWith("xl/worksheets/") && lowerName.endsWith(".xml"))
                    )
                if (shouldRead) {
                    val out = java.io.ByteArrayOutputStream()
                    var totalRead = 0
                    while (true) {
                        val n = zis.read(buf)
                        if (n <= 0) break
                        totalRead += n
                        if (totalRead > MAX_IMPORT_ZIP_ENTRY_BYTES) {
                            return Result.failure(IllegalArgumentException("La hoja Excel es demasiado pesada para procesarse."))
                        }
                        out.write(buf, 0, n)
                    }
                    entries[lowerName] = out.toByteArray()
                }
                zis.closeEntry()
            }
        }
    } catch (e: Exception) {
        return Result.failure(IllegalArgumentException("No se pudo leer el archivo Excel (.xlsx). Verificá que no esté dañado."))
    }

    if (entries.isEmpty()) {
        return Result.failure(IllegalArgumentException("El archivo no parece un Excel (.xlsx) válido."))
    }

    val sharedStrings = entries["xl/sharedstrings.xml"]?.let { parseXlsxSharedStrings(it) } ?: emptyList()
    val rels = entries["xl/_rels/workbook.xml.rels"]?.let { parseXlsxWorkbookRels(it) } ?: emptyMap()
    val declaredSheets = entries["xl/workbook.xml"]?.let { parseXlsxWorkbookSheets(it, rels) }
        .orEmpty()
        .ifEmpty {
            entries.keys
                .filter { it.startsWith("xl/worksheets/") && it.endsWith(".xml") }
                .sorted()
                .mapIndexed { idx, path -> "Hoja ${idx + 1}" to path }
        }

    val parsedSheets = mutableListOf<ImportSheetData>()
    for ((sheetName, path) in declaredSheets) {
        val sheetBytes = entries[path.lowercase(Locale.ROOT)] ?: continue
        val grid = parseXlsxSheetRows(sheetBytes, sharedStrings)
        if (grid.isEmpty()) continue
        val headers = grid.first().mapIndexed { idx, h -> h.trim().ifBlank { "Columna ${idx + 1}" } }
        val dataRows = grid.drop(1)
        if (dataRows.size > MAX_IMPORT_ROWS) {
            return Result.failure(
                IllegalArgumentException(
                    "La hoja '$sheetName' tiene ${dataRows.size} filas de datos y supera el límite de $MAX_IMPORT_ROWS filas por archivo."
                )
            )
        }
        val normalizedRows = dataRows.map { row ->
            val padded = row.toMutableList()
            while (padded.size < headers.size) padded.add("")
            padded
        }
        parsedSheets += ImportSheetData(
            name = sheetName,
            headers = headers,
            rows = normalizedRows,
            detectedDelimiter = null,
            detectedEncoding = "XLSX"
        )
    }

    if (parsedSheets.isEmpty()) {
        return Result.failure(IllegalArgumentException("No se encontraron filas con datos en las hojas del Excel."))
    }
    return Result.success(
        ParsedProductImportWorkbook(
            fileName = fileName,
            format = ProductImportFileFormat.XLSX,
            sheets = parsedSheets,
            rawByteSize = bytes.size
        )
    )
}

fun parseProductImportBytes(
    bytes: ByteArray,
    fileName: String,
    mimeType: String = ""
): Result<ParsedProductImportWorkbook> {
    if (bytes.size > MAX_IMPORT_FILE_BYTES) {
        return Result.failure(IllegalArgumentException("El archivo supera el límite máximo de 5 MB."))
    }
    val lowerName = fileName.lowercase(Locale.ROOT)
    val lowerMime = mimeType.lowercase(Locale.ROOT)
    val isZipMagic = bytes.size >= 4 &&
        bytes[0] == 0x50.toByte() &&
        bytes[1] == 0x4B.toByte() &&
        bytes[2] == 0x03.toByte() &&
        bytes[3] == 0x04.toByte()
    return when {
        lowerName.endsWith(".xlsx") || lowerMime.contains("spreadsheetml") || isZipMagic ->
            parseXlsxImportBytes(bytes, fileName)
        lowerName.endsWith(".xls") ->
            Result.failure(IllegalArgumentException("El formato antiguo .xls no es compatible. Guardalo como .xlsx o .csv desde Excel."))
        lowerName.endsWith(".csv") || lowerName.endsWith(".txt") || lowerMime.contains("csv") || lowerMime.contains("text") ->
            parseCsvImportBytes(bytes, fileName)
        else -> Result.failure(IllegalArgumentException("Formato no compatible. Elegí un archivo .xlsx o .csv."))
    }
}

fun evaluateProductImportPreview(
    sheet: ImportSheetData,
    columnMapping: Map<Int, ProductImportField>,
    mode: ProductImportMode,
    existingProducts: List<KazitaProduct>,
    callerIsOwner: Boolean
): ProductImportPreviewSummary {
    val existingByNormName = linkedMapOf<String, KazitaProduct>()
    val existingCategories = mutableSetOf<String>()
    existingProducts.forEach { prod ->
        val norm = normalizeProductLookupKey(prod.name)
        if (norm.isNotBlank() && norm !in existingByNormName) {
            existingByNormName[norm] = prod
        }
        val catNorm = normalizeProductLookupKey(prod.category)
        if (catNorm.isNotBlank()) existingCategories += catNorm
    }

    val fieldToColIdx = mutableMapOf<ProductImportField, Int>()
    columnMapping.forEach { (idx, field) ->
        if (field != ProductImportField.IGNORE && field !in fieldToColIdx) {
            fieldToColIdx[field] = idx
        }
    }

    fun cellFor(row: List<String>, field: ProductImportField): String {
        val idx = fieldToColIdx[field] ?: return ""
        return row.getOrNull(idx)?.trim().orEmpty()
    }

    val seenFileKeys = mutableSetOf<String>()
    val previews = mutableListOf<ProductImportRowPreview>()

    sheet.rows.forEachIndexed { idx, rawRow ->
        val rowNum = idx + 2 // 1-based Excel/CSV row (header = row 1)
        val rawName = cellFor(rawRow, ProductImportField.NAME).trim()
        val rawCategory = cellFor(rawRow, ProductImportField.CATEGORY).trim()
        val rawPrice = cellFor(rawRow, ProductImportField.SALE_PRICE).trim()
        val rawCost = cellFor(rawRow, ProductImportField.UNIT_COST).trim()
        val rawStock = cellFor(rawRow, ProductImportField.STOCK).trim()
        val rawMinStock = cellFor(rawRow, ProductImportField.MIN_STOCK).trim()
        val rawVisible = cellFor(rawRow, ProductImportField.VISIBLE).trim()
        val rawPreOrder = cellFor(rawRow, ProductImportField.ALLOW_PREORDER).trim()
        val rawPhoto = cellFor(rawRow, ProductImportField.PHOTO_URL).trim()
        val rawSize = cellFor(rawRow, ProductImportField.SIZE).trim().take(MAX_VARIANT_VALUE_CHARS)
        val rawColor = cellFor(rawRow, ProductImportField.COLOR).trim().take(MAX_VARIANT_VALUE_CHARS)
        val rawVariant = cellFor(rawRow, ProductImportField.VARIANT).trim().take(MAX_VARIANT_LABEL_CHARS)

        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        if (rawName.length < 2 || rawName.length > 80) {
            errors += if (rawName.isBlank()) "Falta el nombre" else "El nombre debe tener entre 2 y 80 caracteres"
        }

        val normName = normalizeProductLookupKey(rawName)
        val hasVariantValues = rawSize.isNotBlank() || rawColor.isNotBlank() || rawVariant.isNotBlank()
        val variantDedupKey = if (hasVariantValues) {
            "$normName|${normalizeProductLookupKey(rawSize)}|${normalizeProductLookupKey(rawColor)}|${normalizeProductLookupKey(rawVariant)}"
        } else {
            normName
        }
        val matchedExisting = if (normName.isNotBlank()) existingByNormName[normName] else null
        val isDuplicateInFile = normName.isNotBlank() && !seenFileKeys.add(variantDedupKey)

        // Price evaluation
        val parsedPrice: Double = if (rawPrice.isBlank()) {
            when {
                mode == ProductImportMode.UPDATE_STOCK_AND_PRICES && matchedExisting != null ->
                    matchedExisting.salePrice
                mode == ProductImportMode.UPDATE_STOCK_AND_PRICES && matchedExisting == null ->
                    0.0 // will be SKIP below
                else -> {
                    errors += "Falta precio de venta"
                    0.0
                }
            }
        } else {
            val n = parseArgentineNumber(rawPrice)
            if (n == null || n <= 0.0) {
                errors += "Precio de venta inválido ($rawPrice)"
                0.0
            } else n
        }

        // Cost evaluation
        val parsedCost: Double = if (rawCost.isBlank()) {
            if (matchedExisting != null && fieldToColIdx[ProductImportField.UNIT_COST] == null) {
                matchedExisting.unitCost
            } else {
                0.0
            }
        } else {
            val n = parseArgentineNumber(rawCost)
            if (n == null || n < 0.0) {
                errors += "Costo inválido ($rawCost)"
                0.0
            } else n
        }

        // Stock evaluation
        val parsedStock: Int = if (rawStock.isBlank()) {
            if (matchedExisting != null && fieldToColIdx[ProductImportField.STOCK] == null) {
                matchedExisting.stock
            } else {
                0
            }
        } else {
            val n = parseArgentineNumber(rawStock)
            if (n == null || n < 0.0 || n > 1_000_000.0 || kotlin.math.abs(n - n.toInt()) > 0.001) {
                errors += "Stock inválido ($rawStock)"
                0
            } else n.toInt()
        }

        // Min stock evaluation
        val parsedMinStock: Int = if (rawMinStock.isBlank()) {
            matchedExisting?.minStock ?: 3
        } else {
            val n = parseArgentineNumber(rawMinStock)
            if (n == null || n < 0.0 || n > 100_000.0 || kotlin.math.abs(n - n.toInt()) > 0.001) {
                errors += "Stock mínimo inválido ($rawMinStock)"
                3
            } else n.toInt()
        }

        val resolvedCategory = rawCategory.take(40).ifBlank {
            matchedExisting?.category?.ifBlank { "General" } ?: "General"
        }
        val catNorm = normalizeProductLookupKey(resolvedCategory)
        if (catNorm.isNotBlank() && catNorm != "general" && catNorm !in existingCategories) {
            warnings += "Categoría nueva: $resolvedCategory"
        }

        val (parsedVisible, visibleValid) = parseSpanishBoolean(
            rawVisible,
            defaultValue = matchedExisting?.visible ?: true
        )
        if (!visibleValid) {
            warnings += "Visible '$rawVisible' no reconocido (se usará ${if (parsedVisible) "Sí" else "No"})"
        }

        val (requestedPreOrder, preOrderValid) = parseSpanishBoolean(
            rawPreOrder,
            defaultValue = matchedExisting?.allowPreOrderWithoutStock ?: false
        )
        if (!preOrderValid) {
            warnings += "Encargo '$rawPreOrder' no reconocido"
        }
        val resolvedAllowPreOrder = if (callerIsOwner) {
            requestedPreOrder
        } else {
            if (matchedExisting != null) {
                if (rawPreOrder.isNotBlank() && requestedPreOrder != matchedExisting.allowPreOrderWithoutStock) {
                    warnings += "Encargo sin stock solo puede cambiarlo el dueño"
                }
                matchedExisting.allowPreOrderWithoutStock
            } else {
                if (requestedPreOrder) {
                    warnings += "Encargo sin stock quedó en No (solo dueño)"
                }
                false
            }
        }

        val resolvedPhotoUrl = when {
            rawPhoto.isBlank() -> matchedExisting?.photoUrl.orEmpty()
            rawPhoto.startsWith("http://", ignoreCase = true) || rawPhoto.startsWith("https://", ignoreCase = true) -> {
                if (rawPhoto.length > 600) {
                    warnings += "URL de foto supera 600 caracteres (se recortará)"
                }
                rawPhoto.take(600)
            }
            else -> {
                warnings += "Foto '$rawPhoto' no es una URL http/https (se omitió)"
                matchedExisting?.photoUrl.orEmpty()
            }
        }

        val action: ImportRowAction = when {
            errors.isNotEmpty() -> ImportRowAction.ERROR
            matchedExisting != null -> when (mode) {
                ProductImportMode.CREATE_ONLY -> ImportRowAction.SKIP
                ProductImportMode.CREATE_AND_UPDATE,
                ProductImportMode.UPDATE_STOCK_AND_PRICES -> ImportRowAction.UPDATE
            }
            else -> when (mode) {
                ProductImportMode.UPDATE_STOCK_AND_PRICES -> ImportRowAction.SKIP
                ProductImportMode.CREATE_ONLY,
                ProductImportMode.CREATE_AND_UPDATE -> ImportRowAction.CREATE
            }
        }

        if (matchedExisting != null && action == ImportRowAction.SKIP) {
            warnings += "Ya existe en el stock (se omitirá)"
        } else if (matchedExisting != null && action == ImportRowAction.UPDATE) {
            warnings += "Ya existe: se actualizará"
        } else if (matchedExisting == null && action == ImportRowAction.SKIP) {
            warnings += "No existe en la tienda (se omitirá)"
        }
        val variantDisplayParts = listOfNotNull(
            rawColor.takeIf { it.isNotBlank() },
            rawSize.takeIf { it.isNotBlank() },
            rawVariant.takeIf { it.isNotBlank() }
        )
        val variantSummaryText = variantDisplayParts.joinToString(" · ")
        if (isDuplicateInFile && errors.isEmpty() && action != ImportRowAction.SKIP) {
            warnings += if (hasVariantValues) {
                "Variante repetida en el archivo ($variantSummaryText)"
            } else {
                "Nombre repetido en el archivo (no se duplicará)"
            }
        }

        val severity = when {
            errors.isNotEmpty() -> ImportRowSeverity.ERROR
            warnings.isNotEmpty() -> ImportRowSeverity.WARNING
            else -> ImportRowSeverity.VALID
        }
        val statusMsg = when {
            errors.isNotEmpty() -> errors.joinToString(" · ")
            warnings.isNotEmpty() -> warnings.joinToString(" · ")
            hasVariantValues && action == ImportRowAction.CREATE -> "Variante $variantSummaryText (se agrupa)"
            hasVariantValues && action == ImportRowAction.UPDATE -> "Variante $variantSummaryText (actualiza)"
            action == ImportRowAction.CREATE -> "Listo para crear"
            action == ImportRowAction.UPDATE -> "Listo para actualizar"
            else -> "Omitido"
        }

        previews += ProductImportRowPreview(
            rowNumber = rowNum,
            rawCells = rawRow,
            parsed = ParsedProductValues(
                name = rawName.take(80),
                category = resolvedCategory,
                salePrice = parsedPrice,
                unitCost = parsedCost,
                stock = parsedStock,
                minStock = parsedMinStock,
                visible = parsedVisible,
                allowPreOrderWithoutStock = resolvedAllowPreOrder,
                photoUrl = resolvedPhotoUrl,
                size = rawSize,
                color = rawColor,
                variantLabel = rawVariant
            ),
            action = action,
            severity = severity,
            statusMessage = statusMsg,
            matchedProductId = matchedExisting?.id
        )
    }

    return ProductImportPreviewSummary(
        rows = previews,
        validCount = previews.count { it.severity == ImportRowSeverity.VALID },
        warningCount = previews.count { it.severity == ImportRowSeverity.WARNING },
        errorCount = previews.count { it.severity == ImportRowSeverity.ERROR },
        createCount = previews.count { it.action == ImportRowAction.CREATE },
        updateCount = previews.count { it.action == ImportRowAction.UPDATE },
        skipCount = previews.count { it.action == ImportRowAction.SKIP }
    )
}

fun buildProductImportChunks(
    items: List<ProductImportPreparedItem>,
    maxOpsPerBatch: Int = MAX_PRODUCT_IMPORT_BATCH_OPS
): List<ProductImportChunk> {
    if (items.isEmpty()) return emptyList()
    val safeLimit = maxOpsPerBatch.coerceIn(2, MAX_PRODUCT_IMPORT_BATCH_OPS)
    val grouped = mutableListOf<Pair<List<ProductImportPreparedItem>, Int>>()
    var currentItems = mutableListOf<ProductImportPreparedItem>()
    var currentOps = 0
    items.forEach { item ->
        val variantOps = item.variants.sumOf { v ->
            if (v.unitCostOverride != null && v.unitCostOverride >= 0.0) 2 else 1
        }
        val opsForItem = (2 + variantOps).coerceAtLeast(2)
        if (currentItems.isNotEmpty() && currentOps + opsForItem > safeLimit) {
            grouped += currentItems to currentOps
            currentItems = mutableListOf()
            currentOps = 0
        }
        currentItems += item
        currentOps += opsForItem
    }
    if (currentItems.isNotEmpty()) {
        grouped += currentItems to currentOps
    }
    val total = grouped.size
    return grouped.mapIndexed { idx, (group, ops) ->
        ProductImportChunk(
            chunkIndex = idx,
            totalChunks = total,
            estimatedOps = ops,
            items = group
        )
    }
}

private fun escapeCsvSemicolonCell(value: String): String {
    val needsQuotes = value.contains(';') || value.contains('"') || value.contains('\n') || value.contains('\r')
    if (!needsQuotes) return value
    return "\"" + value.replace("\"", "\"\"") + "\""
}

fun buildImportTemplateCsv(): ByteArray {
    val sb = StringBuilder("\uFEFF")
    sb.append("Nombre;Categoría;Precio de venta;Costo;Stock;Stock mínimo;Visible;Encargo sin stock;Foto URL;Talle;Color\r\n")
    val sampleRows = listOf(
        listOf("Remera Oversize Algodón", "Indumentaria", "18500", "9200", "6", "3", "Sí", "No", "", "M", "Negro"),
        listOf("Remera Oversize Algodón", "Indumentaria", "18500", "9200", "4", "3", "Sí", "No", "", "L", "Negro"),
        listOf("Remera Oversize Algodón", "Indumentaria", "18500", "9200", "5", "3", "Sí", "No", "", "M", "Blanco"),
        listOf("Gorra Gabardina Clásica", "Accesorios", "12.500", "5.800", "24", "5", "Sí", "Sí", "", "", ""),
        listOf("Buzo Canguro Friza", "Indumentaria", "34.900,50", "19.500", "8", "2", "Sí", "No", "", "", "")
    )
    sampleRows.forEach { row ->
        sb.append(row.joinToString(";") { escapeCsvSemicolonCell(it) }).append("\r\n")
    }
    return sb.toString().toByteArray(Charsets.UTF_8)
}

fun buildImportErrorsCsv(
    headers: List<String>,
    errorRows: List<ProductImportRowPreview>
): ByteArray {
    val sb = StringBuilder("\uFEFF")
    val finalHeaders = headers + "Motivo de error"
    sb.append(finalHeaders.joinToString(";") { escapeCsvSemicolonCell(it) }).append("\r\n")
    errorRows.forEach { row ->
        val padded = row.rawCells.toMutableList()
        while (padded.size < headers.size) padded.add("")
        val fullRow = padded.take(headers.size) + row.statusMessage
        sb.append(fullRow.joinToString(";") { escapeCsvSemicolonCell(it) }).append("\r\n")
    }
    return sb.toString().toByteArray(Charsets.UTF_8)
}

// ---------------------------------------------------------------------------
// Superusuario Pro (Partes A-E): Alertas, Filtros/Masivos, Salud, Alta Guiada, Notas y Plantillas
// ---------------------------------------------------------------------------

const val MAX_BULK_STORE_BATCH_OPS = 400
const val STORE_STATS_RETENTION_DAYS = 14
const val APP_CONFIG_PLANS_DOC = "plans"
const val APP_CONFIG_MESSAGE_TEMPLATES_DOC = "message_templates"
const val APP_CONFIG_ISSUER_DOC = "issuer"
const val APP_CONFIG_PAYMENT_INFO_DOC = "payment_info"
const val PLATFORM_STORE_NOTES_COLLECTION = "platform_store_notes"
const val PAYMENT_RECEIPT_FOOTER_LEGAL = "Comprobante de pago. No válido como factura."
const val MERCADOPAGO_FIXED_LINK_NOTICE =
    "Un enlace de Mercado Pago fijo no cobra un monto automático; el monto lo acuerdan por WhatsApp."
val STORE_PAYMENT_METHODS = listOf("Transferencia", "Efectivo", "Mercado Pago", "Otro")

@Keep
@IgnoreExtraProperties
data class AppContactConfig(
    val superuserWhatsapp: String = "",
    val paymentAlias: String = "",
    val paymentLink: String = "",
    val updatedAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class IssuerConfig(
    val name: String = "Kazita",
    val contact: String = "",
    val updatedAtMs: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class PaymentInfoConfig(
    val alias: String = "",
    val cbuCvu: String = "",
    val holderName: String = "",
    val bankName: String = "",
    val paymentLink: String = "",
    val showOnBlockedScreen: Boolean = false,
    val updatedAtMs: Long = 0L
) {
    fun hasAnyPaymentDetail(): Boolean =
        alias.isNotBlank() || cbuCvu.isNotBlank() || holderName.isNotBlank() ||
            bankName.isNotBlank() || paymentLink.isNotBlank()
}

fun buildStorePaymentReceiptNumber(paidAtMs: Long, seed: String = ""): String {
    val safeTime = if (paidAtMs > 0L) paidAtMs else System.currentTimeMillis()
    val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("America/Argentina/Buenos_Aires")).apply {
        timeInMillis = safeTime
    }
    val yy = (cal.get(java.util.Calendar.YEAR) % 100).toString().padStart(2, '0')
    val mm = (cal.get(java.util.Calendar.MONTH) + 1).toString().padStart(2, '0')
    val dd = cal.get(java.util.Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
    val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    val suffix = if (seed.isNotBlank()) {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(seed.toByteArray(Charsets.UTF_8))
        buildString {
            for (i in 0 until 4) {
                val idx = (digest[i].toInt() and 0xFF) % alphabet.length
                append(alphabet[idx])
            }
        }
    } else {
        val rnd = java.security.SecureRandom()
        buildString {
            repeat(4) { append(alphabet[rnd.nextInt(alphabet.length)]) }
        }
    }
    return "R-$yy$mm$dd-$suffix"
}

fun buildStorePaymentReceiptWhatsappText(
    payment: StorePayment,
    storeNameFallback: String = "",
    ownerNameFallback: String = "",
    issuerNameFallback: String = "",
    issuerContactFallback: String = ""
): String {
    val receiptCode = payment.effectiveReceiptNumber()
    val store = payment.storeName.trim().ifBlank { storeNameFallback.trim().ifBlank { "tu tienda" } }
    val owner = payment.ownerName.trim().ifBlank { ownerNameFallback.trim() }
    val greetingName = owner.substringBefore(" ").trim().ifBlank { "hola" }
    val concept = payment.concept.trim().ifBlank { "Renovación de plan" }
    val periodStart = formatShortDate(payment.effectivePeriodStartMs())
    val periodEnd = formatShortDate(payment.effectivePeriodEndMs())
    val method = payment.paymentMethod.trim()
    val issuerName = payment.issuerName.trim().ifBlank { issuerNameFallback.trim().ifBlank { "Kazita" } }
    val issuerContact = payment.issuerContact.trim().ifBlank { issuerContactFallback.trim() }
    val paidDate = formatShortDate(payment.paidAtMs)

    return buildString {
        if (greetingName.equals("hola", ignoreCase = true)) {
            appendLine("¡Hola! Te enviamos el recibo de pago de *$store*.")
        } else {
            appendLine("¡Hola $greetingName! Te enviamos el recibo de pago de *$store*.")
        }
        appendLine()
        appendLine("Recibo: *$receiptCode*")
        appendLine("Concepto: $concept")
        appendLine("Tienda: $store")
        if (owner.isNotBlank()) appendLine("Titular / Dueño: $owner")
        appendLine("Período: $periodStart al $periodEnd (+${payment.days} días)")
        appendLine("Monto: *${formatCurrency(payment.amount)}*")
        if (method.isNotBlank()) appendLine("Forma de pago: $method")
        appendLine("Fecha de pago: $paidDate")
        if (payment.note.isNotBlank()) appendLine("Nota: ${payment.note.trim()}")
        appendLine()
        appendLine("Emisor: $issuerName" + if (issuerContact.isNotBlank()) " · $issuerContact" else "")
        if (!payment.kazitaBrandHidden) appendLine("Hecho con Kazita")
        append(PAYMENT_RECEIPT_FOOTER_LEGAL)
    }.trim()
}

enum class SuperuserStoreFilter(val label: String, val tagKey: String) {
    ALL("Todas", "all"),
    ACTIVE("Activas", "active"),
    EXPIRING("Por vencer", "expiring"),
    EXPIRED("Vencidas", "expired"),
    BLOCKED("Bloqueadas", "blocked"),
    ARCHIVED("Archivadas", "archived"),
    QUOTA_FULL("Cupo lleno", "quota_full"),
    INACTIVE("Sin actividad", "inactive"),
    OLD_VERSION("Versión vieja", "old_version")
}

enum class SuperuserStoreSort(val label: String) {
    NAME("Nombre"),
    EXPIRATION("Vencimiento"),
    ACTIVITY("Actividad"),
    CREATED_AT("Creación")
}

@Keep
@IgnoreExtraProperties
data class StoreDayStats(
    val count: Int = 0,
    val total: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class StoreMemberTelemetry(
    val v: Int = 0,
    val vn: String = "",
    val seen: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class StoreStatsSummary(
    @DocumentId val storeId: String = "",
    val lastActivityAtMs: Long = 0L,
    val lastSaleAtMs: Long = 0L,
    val lastDayKey: String = "",
    val days: Map<String, StoreDayStats> = emptyMap(),
    val members: Map<String, StoreMemberTelemetry> = emptyMap(),
    val updatedAtMs: Long = 0L,
    val fetchedAtMs: Long = 0L
) {
    fun recentDayKeys(daysCount: Int = 7, nowMs: Long = System.currentTimeMillis()): Set<String> {
        val safeCount = daysCount.coerceIn(1, 60)
        return buildSet {
            for (i in 0 until safeCount) {
                add(formatDayKey((nowMs - i.toLong() * MILLIS_PER_DAY).coerceAtLeast(1L)))
            }
        }
    }

    fun salesLast7Days(nowMs: Long = System.currentTimeMillis()): Pair<Int, Double> {
        val keys = recentDayKeys(7, nowMs)
        var countSum = 0
        var totalSum = 0.0
        days.forEach { (key, day) ->
            if (key in keys) {
                countSum += day.count.coerceAtLeast(0)
                totalSum += day.total.coerceAtLeast(0.0)
            }
        }
        return countSum to totalSum
    }

    fun activeMembersLast7DaysCount(nowMs: Long = System.currentTimeMillis()): Int {
        val cutoff = nowMs - 7L * MILLIS_PER_DAY
        return members.values.count { it.seen >= cutoff && it.seen > 0L }
    }

    fun staleDayKeys(
        retentionDays: Int = STORE_STATS_RETENTION_DAYS,
        nowMs: Long = System.currentTimeMillis()
    ): List<String> {
        val keepKeys = recentDayKeys(retentionDays, nowMs)
        return days.keys.filter { it !in keepKeys }
    }

    fun versionAdoptionCounts(latestVersionCode: Int): Pair<Int, Int> {
        val known = members.values.filter { it.v > 0 }
        if (known.isEmpty()) return 0 to 0
        val upToDate = known.count { it.v >= latestVersionCode }
        return upToDate to known.size
    }

    fun hasOutdatedMembers(latestVersionCode: Int): Boolean {
        if (latestVersionCode <= 0) return false
        return members.values.any { it.v in 1 until latestVersionCode }
    }

    fun latestSeenVersionCode(): Int =
        members.values.maxOfOrNull { it.v } ?: 0

    fun effectiveActivityMs(): Long = maxOf(lastActivityAtMs, lastSaleAtMs)

    fun isInactiveSince(
        days: Int,
        storeCreatedAtMs: Long = 0L,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        val refMs = effectiveActivityMs().takeIf { it > 0L } ?: storeCreatedAtMs
        if (refMs <= 0L) return false
        return (nowMs - refMs) >= days.coerceAtLeast(1).toLong() * MILLIS_PER_DAY
    }
}

fun resolveLatestKnownAppVersionCode(
    announcements: List<AppAnnouncementConfig>,
    statsByStore: Map<String, StoreStatsSummary>,
    currentAppVersionCode: Int
): Int {
    val fromAnn = announcements
        .filter { it.active }
        .maxOfOrNull { maxOf(it.recommendedVersionCode, it.minimumVersionCode) } ?: 0
    val fromStats = statsByStore.values.maxOfOrNull { it.latestSeenVersionCode() } ?: 0
    return maxOf(currentAppVersionCode, fromAnn, fromStats).coerceAtLeast(1)
}

fun StoreSummary.hasQuotaNearFull(ratio: Double = 0.80): Boolean {
    val ownerFull = maxOwners > 0 && currentOwnersCount.toDouble() / maxOwners.toDouble() >= ratio
    val adminFull = maxAdmins > 0 && currentAdminsCount.toDouble() / maxAdmins.toDouble() >= ratio
    val sellerFull = maxSellers > 0 && currentSellersCount.toDouble() / maxSellers.toDouble() >= ratio
    return ownerFull || adminFull || sellerFull
}

fun StoreSummary.isAnyQuotaFull(): Boolean {
    val ownerFull = maxOwners > 0 && currentOwnersCount >= maxOwners
    val adminFull = maxAdmins > 0 && currentAdminsCount >= maxAdmins
    val sellerFull = maxSellers > 0 && currentSellersCount >= maxSellers
    return ownerFull || adminFull || sellerFull
}

enum class StoreHealthTrafficLight(val label: String) {
    GREEN("Verde"),
    AMBER("Ámbar"),
    RED("Rojo")
}

fun evaluateStoreHealthTrafficLight(
    store: StoreSummary,
    stats: StoreStatsSummary?,
    nowMs: Long = System.currentTimeMillis()
): StoreHealthTrafficLight {
    if (!store.active || store.isExpiredAt(nowMs)) return StoreHealthTrafficLight.RED
    if (stats != null && stats.isInactiveSince(14, store.createdAtMs, nowMs)) {
        return StoreHealthTrafficLight.RED
    }
    if (store.isExpiringWithinDaysAt(7L, nowMs) || store.hasQuotaNearFull(0.80)) {
        return StoreHealthTrafficLight.AMBER
    }
    if (stats != null && stats.isInactiveSince(7, store.createdAtMs, nowMs)) {
        return StoreHealthTrafficLight.AMBER
    }
    return StoreHealthTrafficLight.GREEN
}

@Keep
@IgnoreExtraProperties
data class StorePlanTemplate(
    val id: String = "",
    val name: String = "",
    val maxOwners: Int = 1,
    val maxAdmins: Int = 1,
    val maxSellers: Int = 3,
    val durationDays: Int = 30
)

val DEFAULT_STORE_PLANS: List<StorePlanTemplate> = listOf(
    StorePlanTemplate(
        id = "basico",
        name = "Básico",
        maxOwners = 1,
        maxAdmins = 1,
        maxSellers = 3,
        durationDays = 30
    ),
    StorePlanTemplate(
        id = "estandar",
        name = "Estándar",
        maxOwners = 2,
        maxAdmins = 2,
        maxSellers = 6,
        durationDays = 30
    ),
    StorePlanTemplate(
        id = "personalizado",
        name = "Personalizado",
        maxOwners = 2,
        maxAdmins = 3,
        maxSellers = 10,
        durationDays = 30
    )
)

@Keep
@IgnoreExtraProperties
data class SuperuserStoreNote(
    @DocumentId val storeId: String = "",
    val notes: String = "",
    val contactName: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val nextContactAtMs: Long = 0L,
    val nextContactNote: String = "",
    val tags: List<String> = emptyList(),
    val updatedAtMs: Long = 0L
) {
    fun hasContent(): Boolean =
        notes.isNotBlank() ||
            contactName.isNotBlank() ||
            contactPhone.isNotBlank() ||
            contactEmail.isNotBlank() ||
            nextContactAtMs > 0L ||
            nextContactNote.isNotBlank() ||
            tags.isNotEmpty()
}

enum class SuperuserMessageTemplateKey(val fieldKey: String, val label: String) {
    WELCOME("welcome", "Bienvenida"),
    PAYMENT_REMINDER("paymentReminder", "Recordatorio de pago"),
    EXPIRING_SOON("expiringSoon", "Por vencer"),
    NEW_VERSION("newVersion", "Nueva versión"),
    PAYMENT_BLOCKED("paymentBlocked", "Bloqueo por falta de pago")
}

@Keep
@IgnoreExtraProperties
data class SuperuserMessageTemplatesConfig(
    val welcome: String = defaultTemplateFor(SuperuserMessageTemplateKey.WELCOME),
    val paymentReminder: String = defaultTemplateFor(SuperuserMessageTemplateKey.PAYMENT_REMINDER),
    val expiringSoon: String = defaultTemplateFor(SuperuserMessageTemplateKey.EXPIRING_SOON),
    val newVersion: String = defaultTemplateFor(SuperuserMessageTemplateKey.NEW_VERSION),
    val paymentBlocked: String = defaultTemplateFor(SuperuserMessageTemplateKey.PAYMENT_BLOCKED),
    val updatedAtMs: Long = 0L
) {
    fun textFor(key: SuperuserMessageTemplateKey): String = when (key) {
        SuperuserMessageTemplateKey.WELCOME -> welcome
        SuperuserMessageTemplateKey.PAYMENT_REMINDER -> paymentReminder
        SuperuserMessageTemplateKey.EXPIRING_SOON -> expiringSoon
        SuperuserMessageTemplateKey.NEW_VERSION -> newVersion
        SuperuserMessageTemplateKey.PAYMENT_BLOCKED -> paymentBlocked
    }

    fun withUpdated(key: SuperuserMessageTemplateKey, newText: String): SuperuserMessageTemplatesConfig =
        when (key) {
            SuperuserMessageTemplateKey.WELCOME -> copy(welcome = newText)
            SuperuserMessageTemplateKey.PAYMENT_REMINDER -> copy(paymentReminder = newText)
            SuperuserMessageTemplateKey.EXPIRING_SOON -> copy(expiringSoon = newText)
            SuperuserMessageTemplateKey.NEW_VERSION -> copy(newVersion = newText)
            SuperuserMessageTemplateKey.PAYMENT_BLOCKED -> copy(paymentBlocked = newText)
        }

    companion object {
        fun defaultTemplateFor(key: SuperuserMessageTemplateKey): String = when (key) {
            SuperuserMessageTemplateKey.WELCOME ->
                "¡Hola {dueno}! Ya quedó lista tu tienda *{tienda}* en Kazita (código {codigo}). Descargá la app acá: {enlace} y entrá con tu Google. Cualquier duda me escribís."
            SuperuserMessageTemplateKey.PAYMENT_REMINDER ->
                "¡Hola {dueno}! Te escribo por la renovación de *{tienda}* en Kazita (vence {fecha}, monto {monto}). Podés abonar con Alias: {alias} · CBU/CVU: {cbu} · Titular: {titular} · Link: {linkpago}. ¿Coordinamos el pago así sigue activa sin cortes?"
            SuperuserMessageTemplateKey.EXPIRING_SOON ->
                "¡Hola {dueno}! Te aviso que tu tienda *{tienda}* vence el {fecha}. Si querés renovarla antes de que se corte, podés transferir a Alias: {alias} · CBU/CVU: {cbu} · Titular: {titular} · Link: {linkpago} y avisarme por acá."
            SuperuserMessageTemplateKey.NEW_VERSION ->
                "¡Hola {dueno}! Hay una nueva versión de Kazita para *{tienda}* con mejoras importantes. Descargala acá: {enlace} (se instala encima y no perdés nada)."
            SuperuserMessageTemplateKey.PAYMENT_BLOCKED ->
                "¡Hola {dueno}! Tu tienda *{tienda}* quedó pausada por pago pendiente desde el {fecha} (monto {monto}). Para reactivarla podés abonar con Alias: {alias} · CBU/CVU: {cbu} · Titular: {titular} · Link: {linkpago} y enviarme el comprobante."
        }

        fun defaults(): SuperuserMessageTemplatesConfig = SuperuserMessageTemplatesConfig()
    }
}

fun renderSuperuserMessageTemplate(
    templateText: String,
    dueno: String,
    tienda: String,
    fecha: String = "",
    monto: String = "",
    enlace: String = KazitaSampleData.effectiveHostingBaseUrl(),
    codigo: String = "",
    alias: String = "",
    cbu: String = "",
    titular: String = "",
    linkpago: String = ""
): String {
    val safeDueno = dueno.trim().ifBlank { "equipo" }
    val safeTienda = tienda.trim().ifBlank { "Kazita" }
    val safeFecha = fecha.trim().ifBlank { "pronto" }
    val safeMonto = monto.trim().ifBlank { "a confirmar" }
    val safeEnlace = enlace.trim().ifBlank { KazitaSampleData.effectiveHostingBaseUrl() }
    val safeCodigo = codigo.trim()
    val safeAlias = alias.trim()
    val safeCbu = cbu.trim()
    val safeTitular = titular.trim()
    val safeLinkPago = linkpago.trim()
    return templateText
        .replace("{dueno}", safeDueno)
        .replace("{tienda}", safeTienda)
        .replace("{fecha}", safeFecha)
        .replace("{monto}", safeMonto)
        .replace("{enlace}", safeEnlace)
        .replace("{codigo}", safeCodigo)
        .replace("{alias}", safeAlias)
        .replace("{cbu}", safeCbu)
        .replace("{titular}", safeTitular)
        .replace("{linkpago}", safeLinkPago)
        .replace(Regex(" {2,}"), " ")
        .trim()
}

fun buildWhatsappUrlForMessage(rawPhone: String, message: String): String {
    val encoded = java.net.URLEncoder.encode(message, "UTF-8").replace("+", "%20")
    val digits = sanitizeWhatsappNumber(rawPhone)
    return if (hasValidWhatsappNumber(digits)) {
        "https://wa.me/$digits?text=$encoded"
    } else {
        "https://wa.me/?text=$encoded"
    }
}

enum class SuperuserAlertType(val label: String, val priority: Int) {
    PAYMENT_BLOCKED("Bloqueada por pago", 10),
    EXPIRED("Plan vencido", 9),
    EXPIRING_3D("Vence en 3 días o menos", 8),
    SCHEDULED_CONTACT("Contacto programado", 7),
    PENDING_SOLICITUD("Solicitud pendiente", 6),
    EXPIRING_7D("Vence en 7 días", 5),
    QUOTA_NEAR_FULL("Cupo casi lleno (80%+)", 4),
    INACTIVE_14D("Sin actividad (14+ días)", 3),
    INACTIVE_7D("Sin actividad (7+ días)", 2),
    OLD_VERSION("App desactualizada", 1)
}

data class SuperuserAlertItem(
    val id: String,
    val type: SuperuserAlertType,
    val title: String,
    val subtitle: String,
    val storeId: String = "",
    val solicitudId: String = "",
    val defaultTemplateKey: SuperuserMessageTemplateKey = SuperuserMessageTemplateKey.PAYMENT_REMINDER,
    val priority: Int = type.priority
)

fun computeSuperuserAlerts(
    stores: List<StoreSummary>,
    solicitudes: List<AccessSolicitud>,
    statsByStore: Map<String, StoreStatsSummary>,
    notesByStore: Map<String, SuperuserStoreNote>,
    snoozedUntilById: Map<String, Long>,
    latestVersionCode: Int,
    nowMs: Long = System.currentTimeMillis()
): List<SuperuserAlertItem> {
    val raw = mutableListOf<SuperuserAlertItem>()

    stores.forEach { store ->
        val stats = statsByStore[store.id]
        val note = notesByStore[store.id]

        when {
            store.isPaymentBlocked() -> {
                raw += SuperuserAlertItem(
                    id = "alert_blocked_${store.id}",
                    type = SuperuserAlertType.PAYMENT_BLOCKED,
                    title = "${store.name} · Bloqueada por pago",
                    subtitle = "Bloqueada${if (store.blockedAtMs > 0L) " el ${formatShortDate(store.blockedAtMs)}" else ""}. Contactá a ${store.ownerName.ifBlank { store.ownerEmail }}.",
                    storeId = store.id,
                    defaultTemplateKey = SuperuserMessageTemplateKey.PAYMENT_BLOCKED
                )
            }
            store.active && store.isExpiredAt(nowMs) -> {
                raw += SuperuserAlertItem(
                    id = "alert_expired_${store.id}",
                    type = SuperuserAlertType.EXPIRED,
                    title = "${store.name} · Vencida",
                    subtitle = "Venció el ${formatShortDate(store.expiresAtMs)}. Conviene renovar o pausar.",
                    storeId = store.id,
                    defaultTemplateKey = SuperuserMessageTemplateKey.PAYMENT_REMINDER
                )
            }
            store.isExpiringWithinDaysAt(3L, nowMs) -> {
                val rem = store.remainingDaysAt(nowMs) ?: 0L
                raw += SuperuserAlertItem(
                    id = "alert_exp3_${store.id}",
                    type = SuperuserAlertType.EXPIRING_3D,
                    title = "${store.name} · Vence en ${if (rem <= 0L) "hoy" else "$rem d"}",
                    subtitle = "Fecha límite ${formatShortDate(store.expiresAtMs)}. Mandale recordatorio hoy.",
                    storeId = store.id,
                    defaultTemplateKey = SuperuserMessageTemplateKey.EXPIRING_SOON
                )
            }
            store.isExpiringWithinDaysAt(7L, nowMs) -> {
                val rem = store.remainingDaysAt(nowMs) ?: 0L
                raw += SuperuserAlertItem(
                    id = "alert_exp7_${store.id}",
                    type = SuperuserAlertType.EXPIRING_7D,
                    title = "${store.name} · Vence en $rem días",
                    subtitle = "Vence el ${formatShortDate(store.expiresAtMs)}.",
                    storeId = store.id,
                    defaultTemplateKey = SuperuserMessageTemplateKey.EXPIRING_SOON
                )
            }
        }

        if (store.active && store.hasQuotaNearFull(0.80)) {
            val parts = buildList {
                if (store.maxOwners > 0 && store.currentOwnersCount.toDouble() / store.maxOwners >= 0.80) {
                    add("Dueños ${store.currentOwnersCount}/${store.maxOwners}")
                }
                if (store.maxAdmins > 0 && store.currentAdminsCount.toDouble() / store.maxAdmins >= 0.80) {
                    add("Admins ${store.currentAdminsCount}/${store.maxAdmins}")
                }
                if (store.maxSellers > 0 && store.currentSellersCount.toDouble() / store.maxSellers >= 0.80) {
                    add("Vendedores ${store.currentSellersCount}/${store.maxSellers}")
                }
            }
            raw += SuperuserAlertItem(
                id = "alert_quota_${store.id}",
                type = SuperuserAlertType.QUOTA_NEAR_FULL,
                title = "${store.name} · Cupo al 80%+",
                subtitle = parts.joinToString(" · "),
                storeId = store.id,
                defaultTemplateKey = SuperuserMessageTemplateKey.PAYMENT_REMINDER
            )
        }

        if (store.active && stats != null) {
            when {
                stats.isInactiveSince(14, store.createdAtMs, nowMs) -> {
                    raw += SuperuserAlertItem(
                        id = "alert_inact14_${store.id}",
                        type = SuperuserAlertType.INACTIVE_14D,
                        title = "${store.name} · Sin actividad hace 14+ días",
                        subtitle = if (stats.effectiveActivityMs() > 0L) {
                            "Último movimiento ${formatShortDate(stats.effectiveActivityMs())}."
                        } else {
                            "Todavía no registró ventas ni actividad reciente."
                        },
                        storeId = store.id,
                        defaultTemplateKey = SuperuserMessageTemplateKey.WELCOME
                    )
                }
                stats.isInactiveSince(7, store.createdAtMs, nowMs) -> {
                    raw += SuperuserAlertItem(
                        id = "alert_inact7_${store.id}",
                        type = SuperuserAlertType.INACTIVE_7D,
                        title = "${store.name} · Sin actividad hace 7+ días",
                        subtitle = if (stats.effectiveActivityMs() > 0L) {
                            "Último movimiento ${formatShortDate(stats.effectiveActivityMs())}."
                        } else {
                            "Sin ventas en los últimos 7 días."
                        },
                        storeId = store.id,
                        defaultTemplateKey = SuperuserMessageTemplateKey.WELCOME
                    )
                }
            }
            if (stats.hasOutdatedMembers(latestVersionCode)) {
                val (up, total) = stats.versionAdoptionCounts(latestVersionCode)
                raw += SuperuserAlertItem(
                    id = "alert_oldver_${store.id}",
                    type = SuperuserAlertType.OLD_VERSION,
                    title = "${store.name} · App desactualizada",
                    subtitle = "$up de $total con la última versión.",
                    storeId = store.id,
                    defaultTemplateKey = SuperuserMessageTemplateKey.NEW_VERSION
                )
            }
        }

        if (note != null && note.nextContactAtMs > 0L && note.nextContactAtMs <= nowMs) {
            raw += SuperuserAlertItem(
                id = "alert_contact_${store.id}",
                type = SuperuserAlertType.SCHEDULED_CONTACT,
                title = "${store.name} · Contacto programado",
                subtitle = note.nextContactNote.ifBlank {
                    "Agendado para el ${formatShortDate(note.nextContactAtMs)}."
                },
                storeId = store.id,
                defaultTemplateKey = SuperuserMessageTemplateKey.PAYMENT_REMINDER
            )
        }
    }

    solicitudes
        .filter { it.status == SolicitudStatus.PENDIENTE }
        .forEach { sol ->
            raw += SuperuserAlertItem(
                id = "alert_sol_${sol.id}",
                type = SuperuserAlertType.PENDING_SOLICITUD,
                title = "Solicitud de ${sol.nombre.ifBlank { sol.correo }}",
                subtitle = "${sol.correo}${if (sol.codigoTienda.isNotBlank()) " · Código ${sol.codigoTienda}" else ""}",
                storeId = sol.targetStoreId,
                solicitudId = sol.id,
                defaultTemplateKey = SuperuserMessageTemplateKey.WELCOME
            )
        }

    return raw
        .filter { item ->
            val until = snoozedUntilById[item.id] ?: 0L
            until <= nowMs
        }
        .sortedWith(compareByDescending<SuperuserAlertItem> { it.priority }.thenBy { it.title.lowercase() })
}

fun filterAndSortSuperuserStores(
    stores: List<StoreSummary>,
    query: String,
    filter: SuperuserStoreFilter,
    sort: SuperuserStoreSort,
    statsByStore: Map<String, StoreStatsSummary>,
    notesByStore: Map<String, SuperuserStoreNote>,
    latestVersionCode: Int,
    nowMs: Long = System.currentTimeMillis()
): List<StoreSummary> {
    val q = query.trim().lowercase()
    return stores
        .filter { store ->
            val note = notesByStore[store.id]
            val matchesQuery = q.isBlank() ||
                store.name.lowercase().contains(q) ||
                store.effectiveStoreCode().lowercase().contains(q) ||
                store.storeCode.lowercase().contains(q) ||
                store.resolvedOwnerEmails().any { it.contains(q) } ||
                store.ownerName.lowercase().contains(q) ||
                (note?.contactPhone?.lowercase()?.contains(q) == true) ||
                (note?.contactName?.lowercase()?.contains(q) == true) ||
                (note?.contactEmail?.lowercase()?.contains(q) == true)

            val stats = statsByStore[store.id]
            val matchesFilter = when (filter) {
                SuperuserStoreFilter.ALL -> true
                SuperuserStoreFilter.ACTIVE -> store.active && !store.isExpiredAt(nowMs)
                SuperuserStoreFilter.EXPIRING -> store.isExpiringWithinDaysAt(7L, nowMs)
                SuperuserStoreFilter.EXPIRED -> store.active && store.isExpiredAt(nowMs)
                SuperuserStoreFilter.BLOCKED -> store.isPaymentBlocked()
                SuperuserStoreFilter.ARCHIVED -> store.isArchivedOnly()
                SuperuserStoreFilter.QUOTA_FULL -> store.isAnyQuotaFull()
                SuperuserStoreFilter.INACTIVE -> stats != null && stats.isInactiveSince(7, store.createdAtMs, nowMs)
                SuperuserStoreFilter.OLD_VERSION -> stats != null && stats.hasOutdatedMembers(latestVersionCode)
            }
            matchesQuery && matchesFilter
        }
        .sortedWith(
            when (sort) {
                SuperuserStoreSort.NAME -> compareBy<StoreSummary> { it.name.lowercase() }
                SuperuserStoreSort.EXPIRATION -> compareBy<StoreSummary> {
                    if (it.expiresAtMs > 0L) it.expiresAtMs else Long.MAX_VALUE
                }.thenBy { it.name.lowercase() }
                SuperuserStoreSort.ACTIVITY -> compareByDescending<StoreSummary> {
                    val s = statsByStore[it.id]
                    maxOf(s?.lastActivityAtMs ?: 0L, s?.lastSaleAtMs ?: 0L, it.updatedAtMs)
                }.thenBy { it.name.lowercase() }
                SuperuserStoreSort.CREATED_AT -> compareByDescending<StoreSummary> {
                    it.createdAtMs
                }.thenBy { it.name.lowercase() }
            }
        )
}

enum class BulkStoreActionType(val label: String) {
    RENEW("Renovar"),
    BLOCK("Bloquear por pago"),
    UNBLOCK("Desbloquear"),
    ARCHIVE("Archivar"),
    CHANGE_PLAN("Cambiar plan o cupos"),
    WHATSAPP("Avisar por WhatsApp"),
    SEND_VERSION_NOTICE("Enviar aviso de versión")
}

data class BulkStoreChunkPlan<T>(
    val chunkIndex: Int,
    val totalChunks: Int,
    val estimatedOps: Int,
    val items: List<T>
)

fun <T> chunkBulkStoreActions(
    items: List<T>,
    opsPerStore: Int,
    maxOps: Int = MAX_BULK_STORE_BATCH_OPS
): List<BulkStoreChunkPlan<T>> {
    if (items.isEmpty()) return emptyList()
    val safeOpsPerStore = opsPerStore.coerceAtLeast(1)
    val safeMaxOps = maxOps.coerceIn(safeOpsPerStore, MAX_BULK_STORE_BATCH_OPS)
    val maxStoresPerBatch = (safeMaxOps / safeOpsPerStore).coerceAtLeast(1)
    val grouped = items.chunked(maxStoresPerBatch)
    val total = grouped.size
    return grouped.mapIndexed { idx, group ->
        BulkStoreChunkPlan(
            chunkIndex = idx,
            totalChunks = total,
            estimatedOps = group.size * safeOpsPerStore,
            items = group
        )
    }
}

data class BulkStoreFailureItem(
    val storeId: String,
    val storeName: String,
    val errorMessage: String
)

data class BulkStoreActionResultSummary(
    val actionLabel: String,
    val succeededCount: Int,
    val failures: List<BulkStoreFailureItem>
) {
    val failedCount: Int get() = failures.size
}

const val MAX_WHATSAPP_ORDER_LINES = 50
const val ORDER_SOURCE_WHATSAPP = "WHATSAPP"

enum class WhatsappLineMatchStatus {
    CONFIDENT,
    DOUBTFUL,
    UNRECOGNIZED
}

enum class WhatsappLineDestination {
    SALE,
    PRE_ORDER
}

data class WhatsappParsedOrderLine(
    val localKey: String,
    val rawLine: String,
    val parsedName: String,
    val parsedQty: Int,
    val catalogLineSubtotal: Double? = null,
    val catalogUnitPrice: Double? = null,
    val matchedProductId: String? = null,
    val matchStatus: WhatsappLineMatchStatus = WhatsappLineMatchStatus.UNRECOGNIZED,
    val suggestionProductIds: List<String> = emptyList(),
    val destination: WhatsappLineDestination = WhatsappLineDestination.SALE,
    val variantId: String = "",
    val variantLabel: String = ""
)

data class WhatsappParsedOrder(
    val rawText: String,
    val hasRefLine: Boolean,
    val refStoreCode: String = "",
    val storeCodeMismatch: Boolean = false,
    val sourceRef: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val matchedClientId: String? = null,
    val discountCodeInput: String = "",
    val note: String = "",
    val statedTotal: Double? = null,
    val lines: List<WhatsappParsedOrderLine> = emptyList(),
    val truncatedToMaxLines: Boolean = false
)

data class WhatsappDuplicateMatch(
    val isPreOrder: Boolean,
    val recordId: String,
    val summaryLabel: String,
    val createdAtMs: Long
)

private val WA_REF_REGEX = Regex("""(?i)(?:^|\s)Ref:\s*K1[·|]([^\r\n]+)""")
private val WA_WAITLIST_REF_REGEX = Regex("""(?i)(?:^|\s)Ref:\s*K1W[·|]([^\r\n]+)""")
private val WA_REF_ITEM_REGEX = Regex("""^(.+?)[×xX*](\d+)$""")
private val WA_LEADING_BULLET_REGEX = Regex("""^(?:[•\-–—*·▪▸✅👉]+|\d{1,2}[.)])\s*""")
private val WA_TRAILING_PRICE_REGEX = Regex("""(?i)\s*(?:[—\-–|]+\s*)?(?:\$\s*|ARS\s*)([0-9][0-9.,]*)\)?\s*$""")
private val WA_LEADING_QTY_WITH_X_REGEX = Regex("""(?i)^(\d{1,3})\s*(?:[×xX*]|unidades?|unids?\.?|u\.?)\s+(.+)$""")
private val WA_LEADING_QTY_SPACE_REGEX = Regex("""^(\d{1,3})\s+([A-Za-zÁÉÍÓÚÜÑáéíóúüñ].+)$""")
private val WA_TRAILING_QTY_REGEX = Regex("""(?i)^(.+?)\s*(?:[×xX*]\s*(\d{1,3})|\(\s*(\d{1,3})\s*(?:u\.?|unid\.?)?\s*\))$""")
private val WA_INTRO_BUYER_REGEX = Regex("""(?i)\bSoy\s+([^\n!¡,😊*]+?)(?:\s+(?:Te|te)\s+escribo|\s*[!¡,😊]|$)""")
private val WA_PHONE_LINE_REGEX = Regex("""(?i)^(?:Tel[eé]?fono|Tel|Cel(?:ular)?|WhatsApp|WA)\s*[:\-]\s*(.+)$""")
private val WA_CLIENT_LINE_REGEX = Regex("""(?i)^(?:Cliente|Nombre)\s*[:\-]\s*(.+)$""")
private val WA_CODE_LINE_REGEX = Regex("""(?i)^(?:C[oó]digo(?:\s+de\s+descuento)?|Cup[oó]n|Descuento)\s*[:\-]\s*([A-Za-z0-9_-]{3,20})""")
private val WA_NOTE_LINE_REGEX = Regex("""(?i)^(?:Nota|Notas|Aclaraci[oó]n(?:es)?)\s*[:\-]\s*(.+)$""")
private val WA_TOTAL_LINE_REGEX = Regex("""(?i)^[*_\s]*Total(?:\s+estimado)?\s*:\s*(?:\$\s*|ARS\s*)?([0-9][0-9.,]*)[*_\s]*$""")
private val WA_IGNORE_CHAT_PREFIXES = listOf(
    "hola", "buen dia", "buenos dias", "buenas", "muchas gracias", "gracias",
    "te escribo", "confirmamos", "queria saber", "me pasas", "podras", "dale",
    "genial", "perfecto", "saludos", "ok", "okay", "si ", "no "
)

private fun parseWhatsappMoneyValue(raw: String): Double? {
    val clean = raw.trim().replace(CURRENCY_STRIP_REGEX, "")
    if (clean.isBlank()) return null
    val normalized = when {
        THOUSANDS_DOT_ONLY_REGEX.matches(clean) -> clean.replace(".", "")
        THOUSANDS_COMMA_ONLY_REGEX.matches(clean) -> clean.replace(",", "")
        clean.contains(",") && clean.contains(".") -> {
            if (clean.lastIndexOf(',') > clean.lastIndexOf('.')) {
                clean.replace(".", "").replace(",", ".")
            } else {
                clean.replace(",", "")
            }
        }
        clean.contains(",") -> {
            val parts = clean.split(",")
            if (parts.size == 2 && parts[1].length <= 2) {
                clean.replace(",", ".")
            } else {
                clean.replace(",", "")
            }
        }
        else -> clean
    }
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }
}

private fun stripEmojisAndDecorations(raw: String): String {
    val sb = StringBuilder(raw.length)
    var i = 0
    while (i < raw.length) {
        val cp = raw.codePointAt(i)
        val charCount = Character.charCount(cp)
        val type = Character.getType(cp)
        val isAllowedSymbol = cp == '×'.code || cp == '$'.code || cp == '.'.code || cp == ','.code ||
            cp == '-'.code || cp == '/'.code || cp == '('.code || cp == ')'.code ||
            cp == '%'.code || cp == '+'.code || cp == '*'.code || cp == '—'.code || cp == '–'.code
        if (Character.isLetterOrDigit(cp) || Character.isWhitespace(cp) || isAllowedSymbol) {
            sb.appendCodePoint(cp)
        } else if (type != Character.OTHER_SYMBOL.toInt() && type != Character.SURROGATE.toInt()) {
            sb.append(' ')
        }
        i += charCount
    }
    return MULTI_SPACE_REGEX.replace(sb.toString(), " ").trim()
}

private fun singularizeSpanishToken(token: String): String = when {
    token.length > 4 && token.endsWith("es") -> token.dropLast(2)
    token.length > 3 && token.endsWith("s") -> token.dropLast(1)
    else -> token
}

private fun levenshteinDistance(a: String, b: String): Int {
    if (a == b) return 0
    if (a.isEmpty()) return b.length
    if (b.isEmpty()) return a.length
    val prev = IntArray(b.length + 1) { it }
    val curr = IntArray(b.length + 1)
    for (i in 1..a.length) {
        curr[0] = i
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            curr[j] = minOf(curr[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
        }
        curr.copyInto(prev)
    }
    return prev[b.length]
}

private fun tokenSimilarity(qToken: String, pToken: String): Double {
    if (qToken == pToken) return 1.0
    val qSing = singularizeSpanishToken(qToken)
    val pSing = singularizeSpanishToken(pToken)
    if (qSing == pSing) return 0.96
    if (qSing.length >= 3 && pSing.length >= 3 && (pSing.startsWith(qSing) || qSing.startsWith(pSing))) {
        val ratio = minOf(qSing.length, pSing.length).toDouble() / maxOf(qSing.length, pSing.length).toDouble()
        return 0.80 + 0.15 * ratio
    }
    val maxLen = maxOf(qSing.length, pSing.length)
    if (maxLen >= 4) {
        val dist = levenshteinDistance(qSing, pSing)
        val sim = 1.0 - dist.toDouble() / maxLen.toDouble()
        if (sim >= 0.72) return sim * 0.92
    }
    return 0.0
}

private fun scoreWhatsappProductNameMatch(queryRaw: String, productName: String): Double {
    val qNorm = normalizeProductLookupKey(queryRaw)
    val pNorm = normalizeProductLookupKey(productName)
    if (qNorm.isBlank() || pNorm.isBlank()) return 0.0
    if (qNorm == pNorm) return 1.0
    if (qNorm.split(" ").joinToString(" ") { singularizeSpanishToken(it) } ==
        pNorm.split(" ").joinToString(" ") { singularizeSpanishToken(it) }
    ) {
        return 0.97
    }

    val qTokens = qNorm.split(" ").filter { it.length >= 2 }.ifEmpty { listOf(qNorm) }
    val pTokens = pNorm.split(" ").filter { it.length >= 2 }.ifEmpty { listOf(pNorm) }

    var qMatchedSum = 0.0
    for (qt in qTokens) {
        var best = 0.0
        for (pt in pTokens) {
            val s = tokenSimilarity(qt, pt)
            if (s > best) best = s
        }
        qMatchedSum += best
    }
    val qCoverage = qMatchedSum / qTokens.size.toDouble()

    var pMatchedSum = 0.0
    for (pt in pTokens) {
        var best = 0.0
        for (qt in qTokens) {
            val s = tokenSimilarity(qt, pt)
            if (s > best) best = s
        }
        pMatchedSum += best
    }
    val pCoverage = pMatchedSum / pTokens.size.toDouble()
    var combined = (qCoverage * 0.62) + (pCoverage * 0.38)

    if (qNorm.length >= 4 && (pNorm.startsWith(qNorm) || qNorm.startsWith(pNorm))) {
        val ratio = minOf(qNorm.length, pNorm.length).toDouble() / maxOf(qNorm.length, pNorm.length).toDouble()
        combined = maxOf(combined, 0.76 + 0.18 * ratio)
    } else if (qNorm.length >= 4 && (pNorm.contains(qNorm) || qNorm.contains(pNorm))) {
        val ratio = minOf(qNorm.length, pNorm.length).toDouble() / maxOf(qNorm.length, pNorm.length).toDouble()
        combined = maxOf(combined, 0.64 + 0.20 * ratio)
    }
    return combined.coerceIn(0.0, 1.0)
}

fun matchWhatsappProductByName(
    queryName: String,
    products: List<KazitaProduct>
): Triple<String?, WhatsappLineMatchStatus, List<String>> {
    val active = products.filter { it.active }
    val cleanQuery = normalizeProductLookupKey(queryName)
    if (cleanQuery.isBlank() || active.isEmpty()) {
        return Triple(null, WhatsappLineMatchStatus.UNRECOGNIZED, emptyList())
    }
    val exactMatches = active.filter { normalizeProductLookupKey(it.name) == cleanQuery }
    if (exactMatches.size == 1) {
        return Triple(exactMatches.first().id, WhatsappLineMatchStatus.CONFIDENT, listOf(exactMatches.first().id))
    }
    if (exactMatches.size > 1) {
        val ids = exactMatches.take(3).map { it.id }
        return Triple(ids.first(), WhatsappLineMatchStatus.DOUBTFUL, ids)
    }

    val scored = active.map { prod ->
        prod.id to scoreWhatsappProductNameMatch(cleanQuery, prod.name)
    }.sortedByDescending { it.second }

    val best = scored.firstOrNull() ?: return Triple(null, WhatsappLineMatchStatus.UNRECOGNIZED, emptyList())
    val secondScore = scored.getOrNull(1)?.second ?: 0.0
    val suggestions = scored.filter { it.second >= 0.32 }.take(3).map { it.first }

    return when {
        best.second >= 0.80 && (best.second - secondScore >= 0.12 || scored.size == 1) -> {
            Triple(best.first, WhatsappLineMatchStatus.CONFIDENT, suggestions)
        }
        best.second >= 0.42 -> {
            Triple(best.first, WhatsappLineMatchStatus.DOUBTFUL, suggestions)
        }
        else -> {
            Triple(null, WhatsappLineMatchStatus.UNRECOGNIZED, suggestions)
        }
    }
}

fun matchClientForWhatsappOrder(
    customerName: String,
    customerPhone: String,
    clients: List<StoreClient>
): StoreClient? {
    val phoneDigits = sanitizeWhatsappNumber(customerPhone)
    if (phoneDigits.length >= 6) {
        val tail = phoneDigits.takeLast(8)
        val phoneMatch = clients.firstOrNull { cli ->
            val cliDigits = sanitizeWhatsappNumber(cli.contact)
            cliDigits.length >= 6 && (cliDigits == phoneDigits || cliDigits.endsWith(tail) || phoneDigits.endsWith(cliDigits.takeLast(8)))
        }
        if (phoneMatch != null) return phoneMatch
    }
    val cleanName = normalizeProductLookupKey(customerName)
    if (cleanName.length >= 2) {
        return clients.firstOrNull { normalizeProductLookupKey(it.name) == cleanName }
            ?: clients.firstOrNull {
                val cliNorm = normalizeProductLookupKey(it.name)
                cliNorm.length >= 3 && (cliNorm.startsWith(cleanName) || cleanName.startsWith(cliNorm))
            }
    }
    return null
}

fun computeWhatsappOrderSourceRef(
    rawText: String,
    refLinePayload: String = "",
    customerIdentity: String = ""
): String {
    val canonical = if (refLinePayload.isNotBlank()) {
        val cleanRef = MULTI_SPACE_REGEX.replace(refLinePayload.trim().uppercase(Locale.ROOT), "")
        val cleanIdentity = normalizeProductLookupKey(customerIdentity)
        if (cleanIdentity.isNotBlank()) "ref|$cleanRef|$cleanIdentity" else "ref|$cleanRef"
    } else {
        rawText.replace("\r\n", "\n")
            .replace("\r", "\n")
            .split("\n")
            .take(MAX_WHATSAPP_ORDER_LINES)
            .map { normalizeProductLookupKey(it) }
            .filter { it.isNotBlank() }
            .joinToString("\n")
    }
    val bytes = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
    val hex = bytes.joinToString("") { b -> "%02x".format(Locale.US, b) }
    return "wa_${hex.take(32)}"
}

private data class ParsedItemFragment(
    val rawLine: String,
    val name: String,
    val qty: Int,
    val subtotal: Double?
)

private fun parseWhatsappCandidateLine(rawLine: String): ParsedItemFragment? {
    val withoutBullet = WA_LEADING_BULLET_REGEX.replace(rawLine.trim(), "").trim()
    val cleaned = stripEmojisAndDecorations(withoutBullet)
    if (cleaned.isBlank()) return null

    var working = cleaned
    var parsedSubtotal: Double? = null
    val priceMatch = WA_TRAILING_PRICE_REGEX.find(working)
    if (priceMatch != null) {
        parsedSubtotal = parseWhatsappMoneyValue(priceMatch.groupValues[1])
        working = working.substring(0, priceMatch.range.first).trim()
    }
    working = working.trimEnd('-', '–', '—', '|', '*', ' ').trim()
    if (working.isBlank()) return null

    var qty = 1
    var namePart = working
    val leadWithX = WA_LEADING_QTY_WITH_X_REGEX.find(working)
    val leadSpace = if (leadWithX == null) WA_LEADING_QTY_SPACE_REGEX.find(working) else null
    val trailQty = if (leadWithX == null && leadSpace == null) WA_TRAILING_QTY_REGEX.find(working) else null

    when {
        leadWithX != null -> {
            qty = leadWithX.groupValues[1].toIntOrNull()?.coerceIn(1, 9999) ?: 1
            namePart = leadWithX.groupValues[2].trim()
        }
        leadSpace != null -> {
            qty = leadSpace.groupValues[1].toIntOrNull()?.coerceIn(1, 9999) ?: 1
            namePart = leadSpace.groupValues[2].trim()
        }
        trailQty != null -> {
            namePart = trailQty.groupValues[1].trim()
            val numStr = trailQty.groupValues[2].ifBlank { trailQty.groupValues[3] }
            qty = numStr.toIntOrNull()?.coerceIn(1, 9999) ?: 1
        }
    }
    val cleanName = MULTI_SPACE_REGEX.replace(namePart.replace("*", ""), " ").trim()
    if (cleanName.length < 2) return null
    return ParsedItemFragment(
        rawLine = rawLine.trim(),
        name = cleanName,
        qty = qty,
        subtotal = parsedSubtotal
    )
}

fun parseWhatsappCatalogOrder(
    rawText: String,
    products: List<KazitaProduct>,
    clients: List<StoreClient>,
    discountCodes: List<DiscountCode>,
    currentStoreCode: String = "",
    promotions: List<KazitaPromotion> = emptyList(),
    nowMs: Long = System.currentTimeMillis()
): WhatsappParsedOrder {
    val allLines = rawText.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    val truncated = allLines.size > MAX_WHATSAPP_ORDER_LINES
    val boundedLines = allLines.take(MAX_WHATSAPP_ORDER_LINES)
    val activeProducts = products.filter { it.active }

    var refPayload = ""
    var refStoreCode = ""
    var refDiscountCode = ""
    val refPairs = mutableListOf<Pair<String, Int>>()

    var customerName = ""
    var customerPhone = ""
    var textDiscountCode = ""
    var note = ""
    var statedTotal: Double? = null
    val parsedFragments = mutableListOf<ParsedItemFragment>()

    for (line in boundedLines) {
        val trimmed = line.trim()
        if (trimmed.isBlank()) continue

        val refMatch = WA_REF_REGEX.find(trimmed)
        if (refMatch != null) {
            refPayload = refMatch.groupValues[1].trim()
            val parts = refPayload.split('·', '|').map { it.trim() }.filter { it.isNotBlank() }
            parts.forEachIndexed { idx, token ->
                when {
                    idx == 0 -> {
                        if (token != "-") refStoreCode = token.uppercase(Locale.ROOT)
                    }
                    token.startsWith("D:", ignoreCase = true) -> {
                        refDiscountCode = normalizeDiscountCode(token.substring(2))
                    }
                    else -> {
                        val itemMatch = WA_REF_ITEM_REGEX.find(token)
                        if (itemMatch != null) {
                            val pid = itemMatch.groupValues[1].trim()
                            val qty = itemMatch.groupValues[2].toIntOrNull()?.coerceIn(1, 9999) ?: 1
                            if (pid.isNotBlank()) {
                                val comboPromo = if (pid.startsWith("combo_")) {
                                    val cid = pid.removePrefix("combo_")
                                    promotions.firstOrNull { it.type == PromotionType.COMBO && it.id == cid }
                                } else null
                                if (comboPromo != null && comboPromo.comboItems.isNotEmpty()) {
                                    comboPromo.comboItems.forEach { ci ->
                                        if (ci.productId.isNotBlank() && ci.quantity > 0) {
                                            refPairs += ci.productId to (ci.quantity * qty)
                                        }
                                    }
                                } else {
                                    refPairs += pid to qty
                                }
                            }
                        }
                    }
                }
            }
            continue
        }

        if (customerName.isBlank()) {
            WA_INTRO_BUYER_REGEX.find(trimmed)?.let { introMatch ->
                customerName = stripEmojisAndDecorations(introMatch.groupValues[1]).trim()
            }
        }
        val cleanNoBullet = WA_LEADING_BULLET_REGEX.replace(trimmed, "").trim()
        val hasExplicitBullet = cleanNoBullet.length < trimmed.length

        val totalMatch = WA_TOTAL_LINE_REGEX.find(trimmed)
        if (totalMatch != null) {
            statedTotal = parseWhatsappMoneyValue(totalMatch.groupValues[1]) ?: statedTotal
            continue
        }
        val phoneMatch = WA_PHONE_LINE_REGEX.find(cleanNoBullet)
        if (phoneMatch != null) {
            if (customerPhone.isBlank()) {
                customerPhone = phoneMatch.groupValues[1].trim().take(40)
            }
            continue
        }
        val clientMatch = WA_CLIENT_LINE_REGEX.find(cleanNoBullet)
        if (clientMatch != null) {
            if (customerName.isBlank()) {
                customerName = stripEmojisAndDecorations(clientMatch.groupValues[1]).trim().take(80)
            }
            continue
        }
        val codeMatch = WA_CODE_LINE_REGEX.find(cleanNoBullet)
        if (codeMatch != null) {
            if (textDiscountCode.isBlank()) {
                textDiscountCode = normalizeDiscountCode(codeMatch.groupValues[1])
            }
            continue
        }
        val noteMatch = WA_NOTE_LINE_REGEX.find(cleanNoBullet)
        if (noteMatch != null) {
            val n = noteMatch.groupValues[1].trim()
            note = if (note.isBlank()) n else "$note; $n"
            continue
        }

        val lowerClean = normalizeProductLookupKey(cleanNoBullet)
        val isGreetingOrQuestion = !hasExplicitBullet && (
            trimmed.endsWith("?") ||
                WA_IGNORE_CHAT_PREFIXES.any { lowerClean.startsWith(it) } ||
                lowerClean.contains("te escribo desde el catalogo")
            )
        if (isGreetingOrQuestion) continue

        val fragment = parseWhatsappCandidateLine(trimmed) ?: continue
        val hasExplicitQty = WA_LEADING_QTY_WITH_X_REGEX.containsMatchIn(stripEmojisAndDecorations(cleanNoBullet)) ||
            WA_LEADING_QTY_SPACE_REGEX.containsMatchIn(stripEmojisAndDecorations(cleanNoBullet)) ||
            WA_TRAILING_QTY_REGEX.containsMatchIn(stripEmojisAndDecorations(cleanNoBullet))
        if (hasExplicitBullet || hasExplicitQty) {
            parsedFragments += fragment
        } else {
            val probe = matchWhatsappProductByName(fragment.name, activeProducts)
            val wordCount = fragment.name.split(" ").count { it.isNotBlank() }
            if (probe.second != WhatsappLineMatchStatus.UNRECOGNIZED || (wordCount in 1..4 && fragment.name.length <= 40)) {
                parsedFragments += fragment
            }
        }
    }

    val effectiveDiscount = refDiscountCode.ifBlank { textDiscountCode }
    val validDiscountInput = if (effectiveDiscount.isNotBlank()) {
        discountCodes.firstOrNull { normalizeDiscountCode(it.code) == effectiveDiscount }?.code
            ?: effectiveDiscount
    } else ""

    val resultingLines = if (refPairs.isNotEmpty()) {
        val usedFragmentIndices = mutableSetOf<Int>()
        refPairs.mapIndexed { idx, (rawPidToken, qty) ->
            val (pid, vid) = ProductVariantMath.parseRefTokenWithVariant(rawPidToken)
            val matchedById = activeProducts.firstOrNull { it.id == pid }
            val matchedFragmentIdx = if (matchedById != null) {
                val targetNorm = normalizeProductLookupKey(matchedById.name)
                parsedFragments.indices.firstOrNull { fIdx ->
                    fIdx !in usedFragmentIndices &&
                        normalizeProductLookupKey(parsedFragments[fIdx].name) == targetNorm
                } ?: if (idx in parsedFragments.indices && idx !in usedFragmentIndices && parsedFragments.size == refPairs.size) idx else null
            } else {
                if (idx in parsedFragments.indices && idx !in usedFragmentIndices && parsedFragments.size == refPairs.size) idx else null
            }
            val fragment = matchedFragmentIdx?.let {
                usedFragmentIndices.add(it)
                parsedFragments[it]
            }
            val catalogUnit = fragment?.subtotal?.let { sub ->
                if (qty > 0) (kotlin.math.round((sub / qty) * 100.0) / 100.0) else null
            }
            if (matchedById != null) {
                WhatsappParsedOrderLine(
                    localKey = if (vid.isNotBlank()) "ref_${idx}_${matchedById.id}_$vid" else "ref_${idx}_${matchedById.id}",
                    rawLine = fragment?.rawLine ?: "$qty × ${matchedById.name}",
                    parsedName = fragment?.name ?: matchedById.name,
                    parsedQty = qty,
                    catalogLineSubtotal = fragment?.subtotal,
                    catalogUnitPrice = catalogUnit,
                    matchedProductId = matchedById.id,
                    matchStatus = WhatsappLineMatchStatus.CONFIDENT,
                    suggestionProductIds = listOf(matchedById.id),
                    destination = if (matchedById.stock <= 0 && matchedById.allowPreOrderWithoutStock) {
                        WhatsappLineDestination.PRE_ORDER
                    } else {
                        WhatsappLineDestination.SALE
                    },
                    variantId = vid,
                    variantLabel = if (vid.isNotBlank()) {
                        fragment?.name?.substringAfter("·", "")?.trim().orEmpty()
                    } else ""
                )
            } else {
                val fallbackMatch = fragment?.let { matchWhatsappProductByName(it.name, activeProducts) }
                    ?: Triple(null, WhatsappLineMatchStatus.UNRECOGNIZED, emptyList())
                val fallbackProd = fallbackMatch.first?.let { fId -> activeProducts.firstOrNull { it.id == fId } }
                WhatsappParsedOrderLine(
                    localKey = "ref_missing_${idx}_$pid",
                    rawLine = fragment?.rawLine ?: "$qty × $pid",
                    parsedName = fragment?.name ?: pid,
                    parsedQty = qty,
                    catalogLineSubtotal = fragment?.subtotal,
                    catalogUnitPrice = catalogUnit,
                    matchedProductId = fallbackMatch.first,
                    matchStatus = if (fallbackMatch.first != null) WhatsappLineMatchStatus.DOUBTFUL else WhatsappLineMatchStatus.UNRECOGNIZED,
                    suggestionProductIds = fallbackMatch.third,
                    destination = if (fallbackProd != null && fallbackProd.stock <= 0 && fallbackProd.allowPreOrderWithoutStock) {
                        WhatsappLineDestination.PRE_ORDER
                    } else {
                        WhatsappLineDestination.SALE
                    }
                )
            }
        }
    } else {
        parsedFragments.mapIndexed { idx, frag ->
            val (matchedId, status, suggestions) = matchWhatsappProductByName(frag.name, activeProducts)
            val matchedProd = matchedId?.let { mid -> activeProducts.firstOrNull { it.id == mid } }
            val catalogUnit = frag.subtotal?.let { sub ->
                if (frag.qty > 0) (kotlin.math.round((sub / frag.qty) * 100.0) / 100.0) else null
            }
            WhatsappParsedOrderLine(
                localKey = "txt_$idx",
                rawLine = frag.rawLine,
                parsedName = frag.name,
                parsedQty = frag.qty,
                catalogLineSubtotal = frag.subtotal,
                catalogUnitPrice = catalogUnit,
                matchedProductId = matchedId,
                matchStatus = status,
                suggestionProductIds = suggestions,
                destination = if (matchedProd != null && matchedProd.stock <= 0 && matchedProd.allowPreOrderWithoutStock && status == WhatsappLineMatchStatus.CONFIDENT) {
                    WhatsappLineDestination.PRE_ORDER
                } else {
                    WhatsappLineDestination.SALE
                }
            )
        }
    }

    val matchedClient = matchClientForWhatsappOrder(customerName, customerPhone, clients)
    val resolvedName = customerName.ifBlank { matchedClient?.name.orEmpty() }
    val resolvedPhone = customerPhone.ifBlank { matchedClient?.contact.orEmpty() }
    val cleanCurrentCode = currentStoreCode.trim().uppercase(Locale.ROOT)
    val mismatch = refStoreCode.isNotBlank() && cleanCurrentCode.isNotBlank() && refStoreCode != cleanCurrentCode
    val identityForHash = sanitizeWhatsappNumber(resolvedPhone).ifBlank { resolvedName }
    val sourceRef = computeWhatsappOrderSourceRef(
        rawText = rawText,
        refLinePayload = if (refPairs.isNotEmpty()) refPayload else "",
        customerIdentity = identityForHash
    )

    return WhatsappParsedOrder(
        rawText = rawText,
        hasRefLine = refPairs.isNotEmpty(),
        refStoreCode = refStoreCode,
        storeCodeMismatch = mismatch,
        sourceRef = sourceRef,
        customerName = resolvedName,
        customerPhone = resolvedPhone,
        matchedClientId = matchedClient?.id,
        discountCodeInput = validDiscountInput,
        note = note,
        statedTotal = statedTotal,
        lines = resultingLines,
        truncatedToMaxLines = truncated
    )
}

fun buildWhatsappOrderReplyMessage(
    customerName: String,
    itemsListText: String,
    totalFormatted: String
): String {
    val cleanClient = customerName.trim()
    val cleanItems = itemsListText.trim().ifBlank { "productos seleccionados" }
    val greeting = if (cleanClient.isNotBlank()) "¡Perfecto $cleanClient!" else "¡Perfecto!"
    return "$greeting Tu pedido: $cleanItems. Total $totalFormatted. ¿Te lo preparo? Te paso el alias para la seña."
}

// ---------------------------------------------------------------------------
// Devoluciones y cambios + Liquidación de comisiones (Plan Spark)
// ---------------------------------------------------------------------------

enum class KazitaReturnReason(val label: String) {
    TALLE("Talle"),
    FALLA("Falla"),
    ARREPENTIMIENTO("Arrepentimiento"),
    OTRO("Otro");

    companion object {
        fun fromRaw(raw: String?): KazitaReturnReason =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) } ?: TALLE
    }
}

enum class KazitaReturnResolution(val label: String) {
    REEMBOLSO("Reembolso"),
    SALDO_A_FAVOR("Saldo a favor"),
    CAMBIO("Cambio por otro producto"),
    VALE("Nuevo vale de regalo");

    companion object {
        fun fromRaw(raw: String?): KazitaReturnResolution =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) } ?: REEMBOLSO
    }
}

enum class KazitaReturnStatus(val label: String) {
    NINGUNA("Sin devoluciones"),
    PARCIAL("Devolución parcial"),
    TOTAL("Devuelta total");

    companion object {
        fun fromRaw(raw: String?): KazitaReturnStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NINGUNA
    }
}

@Keep
@IgnoreExtraProperties
data class KazitaReturnLine(
    val lineIndex: Int = 0,
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val unitPricePaid: Double = 0.0,
    val paidSubtotal: Double = 0.0,
    val commissionReversed: Double = 0.0,
    val returnToStock: Boolean = true,
    val variantId: String = "",
    val variantLabel: String = ""
)

@Keep
@IgnoreExtraProperties
data class KazitaExchangeLine(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val subtotal: Double = unitPrice * quantity,
    val variantId: String = "",
    val variantLabel: String = ""
)

@Keep
@IgnoreExtraProperties
data class KazitaReturn(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val saleId: String = "",
    val saleReceiptCode: String = "",
    val sellerId: String = "",
    val sellerEmail: String = "",
    val sellerName: String = "",
    val clientId: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val lines: List<KazitaReturnLine> = emptyList(),
    val exchangeLines: List<KazitaExchangeLine> = emptyList(),
    val totalReturnedAmount: Double = 0.0,
    val exchangeTotalAmount: Double = 0.0,
    val netDifference: Double = 0.0,
    val receivableReductionAmount: Double = 0.0,
    val storeCreditGranted: Double = 0.0,
    val cashRefundAmount: Double = 0.0,
    val customerChargeAmount: Double = 0.0,
    val resolutionRaw: String = KazitaReturnResolution.REEMBOLSO.name,
    val paymentMethodRaw: String = SalePaymentMethod.EFECTIVO.name,
    val reasonRaw: String = KazitaReturnReason.TALLE.name,
    val reasonNote: String = "",
    val returnToStock: Boolean = true,
    val commissionReversed: Double = 0.0,
    val commissionPayoutId: String = "",
    val commissionPaidAtMs: Long = 0L,
    val exceededReturnWindow: Boolean = false,
    val recordedByUid: String = "",
    val recordedByEmail: String = "",
    val recordedByName: String = "",
    val giftCardRefundCode: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val resolution: KazitaReturnResolution get() = KazitaReturnResolution.fromRaw(resolutionRaw)
    val paymentMethod: SalePaymentMethod get() = SalePaymentMethod.fromRaw(paymentMethodRaw)
    val reason: KazitaReturnReason get() = KazitaReturnReason.fromRaw(reasonRaw)
    val isCommissionSettled: Boolean get() = commissionPayoutId.isNotBlank()

    fun shortReturnCode(): String {
        val dateStamp = formatShortCodeDateStamp(createdAtMs)
        val suffix = id.uppercase().filter { it.isLetterOrDigit() }.takeLast(4).padStart(4, '0')
        return "D-$dateStamp-$suffix"
    }
}

data class ResolvedSaleCommission(
    val totalCommission: Double,
    val isEstimated: Boolean,
    val lineCommissions: List<Double>
)

fun resolveSaleCommission(
    sale: KazitaSale,
    products: List<KazitaProduct>
): ResolvedSaleCommission {
    val lines = sale.resolvedLineItems()
    if (sale.hasCommissionSnapshot || sale.lineItems.any { it.commissionAmount > 0.001 } || sale.commissionTotal > 0.001) {
        val lineAmounts = if (lines.isEmpty()) {
            emptyList()
        } else if (lines.any { it.commissionAmount > 0.001 }) {
            lines.map { it.commissionAmount.coerceAtLeast(0.0) }
        } else {
            val totalWeight = lines.sumOf { it.subtotal.coerceAtLeast(0.0) }
            val baseTotal = if (sale.hasCommissionSnapshot) sale.commissionTotal else sale.sellerProfitEarned
            lines.map { line ->
                val share = if (totalWeight > 0.01) line.subtotal.coerceAtLeast(0.0) / totalWeight else (1.0 / lines.size.coerceAtLeast(1))
                kotlin.math.round((baseTotal.coerceAtLeast(0.0) * share) * 100.0) / 100.0
            }
        }
        val total = if (sale.hasCommissionSnapshot) {
            sale.commissionTotal.coerceAtLeast(0.0)
        } else {
            lineAmounts.sum().coerceAtLeast(sale.sellerProfitEarned.coerceAtLeast(0.0))
        }
        return ResolvedSaleCommission(
            totalCommission = kotlin.math.round(total * 100.0) / 100.0,
            isEstimated = !sale.hasCommissionSnapshot,
            lineCommissions = lineAmounts
        )
    }

    // Venta antigua sin snapshot explícito: se estima una vez con reglas actuales de producto
    // prorrateando sobre el precio final después de promociones y códigos.
    val byId = products.associateBy { it.id }
    val linesSubtotal = lines.sumOf { it.subtotal.coerceAtLeast(0.0) }
    val codeRatio = if (linesSubtotal > 0.01 && sale.totalAmount < linesSubtotal - 0.01) {
        (sale.totalAmount.coerceAtLeast(0.0) / linesSubtotal).coerceIn(0.0, 1.0)
    } else 1.0

    val rawLineComms = lines.map { line ->
        val prod = if (line.productId.isNotBlank()) byId[line.productId]
        else products.firstOrNull { it.name.equals(line.productName, ignoreCase = true) }
        val perUnit = prod?.effectiveSellerProfitPerUnit()?.coerceAtLeast(0.0) ?: 0.0
        val preSub = (line.unitPrice.coerceAtLeast(0.0) * line.quantity.coerceAtLeast(1))
        val promoRatio = if (preSub > 0.01 && line.promoDiscount > 0.01) {
            (line.subtotal.coerceAtLeast(0.0) / preSub).coerceIn(0.0, 1.0)
        } else 1.0
        val rawComm = perUnit * line.quantity.coerceAtLeast(1) * promoRatio * codeRatio
        kotlin.math.round(rawComm * 100.0) / 100.0
    }
    val computedTotal = kotlin.math.round(rawLineComms.sum() * 100.0) / 100.0
    if (computedTotal > 0.005 || sale.sellerProfitEarned <= 0.005) {
        return ResolvedSaleCommission(
            totalCommission = computedTotal,
            isEstimated = true,
            lineCommissions = rawLineComms
        )
    }
    val fallbackTotal = sale.sellerProfitEarned.coerceAtLeast(0.0)
    val fallbackLines = if (lines.isEmpty()) emptyList() else lines.map { line ->
        val share = if (linesSubtotal > 0.01) line.subtotal.coerceAtLeast(0.0) / linesSubtotal else (1.0 / lines.size)
        kotlin.math.round((fallbackTotal * share) * 100.0) / 100.0
    }
    return ResolvedSaleCommission(
        totalCommission = kotlin.math.round(fallbackTotal * 100.0) / 100.0,
        isEstimated = true,
        lineCommissions = fallbackLines
    )
}

data class SaleReturnOrExchangeLineCalc(
    val lineIndex: Int,
    val originalLine: SaleReceiptLine,
    val returnQuantity: Int,
    val paidAmountForReturnedQty: Double,
    val commissionReversed: Double,
    val returnToStock: Boolean
)

data class SaleReturnOrExchangeCalculation(
    val lineCalcs: List<SaleReturnOrExchangeLineCalc>,
    val exchangeLines: List<KazitaExchangeLine>,
    val updatedSaleLines: List<SaleReceiptLine>,
    val totalReturnedAmount: Double,
    val exchangeTotalAmount: Double,
    val receivableReductionAmount: Double,
    val cashRefundAmount: Double,
    val storeCreditGranted: Double,
    val customerChargeAmount: Double,
    val netDifference: Double,
    val totalCommissionReversed: Double,
    val nextSaleReturnedTotal: Double,
    val nextSaleReturnStatus: KazitaReturnStatus,
    val nextSaleBalancePending: Double,
    val nextSalePaymentStatus: SalePaymentStatus,
    val daysSinceSale: Int,
    val exceededReturnWindow: Boolean,
    val giftCardRefundAmount: Double = 0.0
)

fun computeSaleReturnOrExchange(
    sale: KazitaSale,
    products: List<KazitaProduct>,
    returnedQtyByLineIndex: Map<Int, Int>,
    returnToStockByLineIndex: Map<Int, Boolean>,
    resolution: KazitaReturnResolution,
    exchangeLines: List<KazitaExchangeLine> = emptyList(),
    returnWindowDays: Int = 30,
    nowMs: Long = System.currentTimeMillis()
): SaleReturnOrExchangeCalculation {
    val lines = sale.resolvedLineItems()
    val resolvedComm = resolveSaleCommission(sale, products)
    val linesSubtotal = lines.sumOf { it.subtotal.coerceAtLeast(0.0) }.coerceAtLeast(0.0)
    val codeRatio = if (linesSubtotal > 0.01 && sale.discountAmount > 0.01) {
        ((linesSubtotal - sale.discountAmount).coerceAtLeast(0.0) / linesSubtotal).coerceIn(0.0, 1.0)
    } else if (linesSubtotal > 0.01 && sale.totalAmount < linesSubtotal - 0.01) {
        (sale.totalAmount.coerceAtLeast(0.0) / linesSubtotal).coerceIn(0.0, 1.0)
    } else 1.0

    val updatedLines = mutableListOf<SaleReceiptLine>()
    val calcs = mutableListOf<SaleReturnOrExchangeLineCalc>()
    var rawReturnedSum = 0.0
    var rawCommRevSum = 0.0
    var allLinesFullyReturned = lines.isNotEmpty()

    lines.forEachIndexed { idx, line ->
        val origQty = line.quantity.coerceAtLeast(1)
        val alreadyRet = line.returnedQuantity.coerceIn(0, origQty)
        val maxReturnable = (origQty - alreadyRet).coerceAtLeast(0)
        val reqQty = (returnedQtyByLineIndex[idx] ?: 0).coerceIn(0, maxReturnable)
        val nextReturnedQty = (alreadyRet + reqQty).coerceIn(0, origQty)
        if (nextReturnedQty < origQty) {
            allLinesFullyReturned = false
        }
        updatedLines += line.copy(returnedQuantity = nextReturnedQty)

        if (reqQty > 0) {
            val baseLinePaid = if (linesSubtotal > 0.01 && sale.discountAmount > 0.01) {
                line.subtotal.coerceAtLeast(0.0) * codeRatio
            } else if (kotlin.math.abs(sale.paymentAdjustment) >= 0.5) {
                line.subtotal.coerceAtLeast(0.0)
            } else {
                line.subtotal.coerceAtLeast(0.0) * codeRatio
            }
            val linePaidTotal = (baseLinePaid + line.lineAdjustment).coerceAtLeast(0.0)
            val paidForQty = if (nextReturnedQty == origQty && alreadyRet == 0) {
                kotlin.math.round(linePaidTotal)
            } else {
                val unitPaid = linePaidTotal / origQty.toDouble()
                kotlin.math.round(unitPaid * reqQty.toDouble())
            }
            val lineCommTotal = resolvedComm.lineCommissions.getOrElse(idx) { 0.0 }.coerceAtLeast(0.0)
            val commRev = kotlin.math.round((lineCommTotal * (reqQty.toDouble() / origQty.toDouble())) * 100.0) / 100.0
            val toStock = returnToStockByLineIndex[idx] ?: true
            calcs += SaleReturnOrExchangeLineCalc(
                lineIndex = idx,
                originalLine = line,
                returnQuantity = reqQty,
                paidAmountForReturnedQty = paidForQty.coerceAtLeast(0.0),
                commissionReversed = commRev.coerceAtLeast(0.0),
                returnToStock = toStock
            )
            rawReturnedSum += paidForQty.coerceAtLeast(0.0)
            rawCommRevSum += commRev.coerceAtLeast(0.0)
        }
    }

    val remainingReturnableSaleCap = (sale.totalAmount.coerceAtLeast(0.0) - sale.returnedTotal.coerceAtLeast(0.0)).coerceAtLeast(0.0)
    val totalReturnedAmount = if (calcs.isEmpty()) {
        0.0
    } else if (allLinesFullyReturned) {
        remainingReturnableSaleCap
    } else {
        minOf(kotlin.math.round(rawReturnedSum), remainingReturnableSaleCap).coerceAtLeast(0.0)
    }

    val cleanExchange = exchangeLines.filter { it.productId.isNotBlank() && it.quantity > 0 }.map { ex ->
        val safeSub = kotlin.math.round(ex.unitPrice.coerceAtLeast(0.0) * ex.quantity.coerceAtLeast(1))
        ex.copy(subtotal = safeSub)
    }
    val exchangeTotal = if (resolution == KazitaReturnResolution.CAMBIO) {
        cleanExchange.sumOf { it.subtotal.coerceAtLeast(0.0) }
    } else 0.0

    val pendingSaleDebt = sale.resolvedBalancePending().coerceAtLeast(0.0)
    val paidWithGiftCard = sale.resolvedPaymentMethod() == SalePaymentMethod.VALE ||
        sale.giftCardAppliedAmount > 0.01
    var receivableReduction = 0.0
    var cashRefund = 0.0
    var storeCredit = 0.0
    var giftCardRefund = 0.0
    var customerCharge = 0.0

    when (resolution) {
        KazitaReturnResolution.REEMBOLSO -> {
            receivableReduction = minOf(pendingSaleDebt, totalReturnedAmount)
            val refundPart = (totalReturnedAmount - receivableReduction).coerceAtLeast(0.0)
            if (paidWithGiftCard) {
                // Ventas pagadas con vale NO devuelven efectivo: se emite un nuevo vale
                giftCardRefund = refundPart
            } else {
                cashRefund = refundPart
            }
        }
        KazitaReturnResolution.SALDO_A_FAVOR -> {
            receivableReduction = minOf(pendingSaleDebt, totalReturnedAmount)
            storeCredit = (totalReturnedAmount - receivableReduction).coerceAtLeast(0.0)
        }
        KazitaReturnResolution.VALE -> {
            receivableReduction = minOf(pendingSaleDebt, totalReturnedAmount)
            giftCardRefund = (totalReturnedAmount - receivableReduction).coerceAtLeast(0.0)
        }
        KazitaReturnResolution.CAMBIO -> {
            val diff = exchangeTotal - totalReturnedAmount
            if (diff >= 0.0) {
                customerCharge = diff
            } else {
                val netCredit = -diff
                receivableReduction = minOf(pendingSaleDebt, netCredit)
                val refundPart = (netCredit - receivableReduction).coerceAtLeast(0.0)
                if (paidWithGiftCard) {
                    giftCardRefund = refundPart
                } else {
                    cashRefund = refundPart
                }
            }
        }
    }

    val nextSaleReturnedTotal = minOf(
        sale.totalAmount.coerceAtLeast(0.0),
        sale.returnedTotal.coerceAtLeast(0.0) + totalReturnedAmount
    )
    val nextReturnStatus = when {
        calcs.isEmpty() && sale.returnedTotal <= 0.01 -> KazitaReturnStatus.NINGUNA
        allLinesFullyReturned || nextSaleReturnedTotal >= sale.totalAmount - 0.01 -> KazitaReturnStatus.TOTAL
        else -> KazitaReturnStatus.PARCIAL
    }
    val nextPending = (pendingSaleDebt - receivableReduction).coerceAtLeast(0.0)
    val curPaid = sale.resolvedAmountPaid()
    val nextPayStatus = when {
        nextPending <= 0.01 -> SalePaymentStatus.PAGADA
        curPaid > 0.01 -> SalePaymentStatus.PARCIAL
        else -> SalePaymentStatus.PENDIENTE
    }
    val daysSince = ((nowMs - sale.createdAtMs).coerceAtLeast(0L) / MILLIS_PER_DAY).toInt()
    val safeWindow = returnWindowDays.coerceIn(1, 365)

    return SaleReturnOrExchangeCalculation(
        lineCalcs = calcs,
        exchangeLines = cleanExchange,
        updatedSaleLines = updatedLines,
        totalReturnedAmount = totalReturnedAmount,
        exchangeTotalAmount = exchangeTotal,
        receivableReductionAmount = receivableReduction,
        cashRefundAmount = cashRefund,
        storeCreditGranted = storeCredit,
        customerChargeAmount = customerCharge,
        netDifference = exchangeTotal - totalReturnedAmount,
        totalCommissionReversed = kotlin.math.round(rawCommRevSum * 100.0) / 100.0,
        nextSaleReturnedTotal = nextSaleReturnedTotal,
        nextSaleReturnStatus = nextReturnStatus,
        nextSaleBalancePending = nextPending,
        nextSalePaymentStatus = nextPayStatus,
        daysSinceSale = daysSince,
        exceededReturnWindow = daysSince > safeWindow,
        giftCardRefundAmount = giftCardRefund
    )
}

/**
 * Comprobante de devolución o cambio para WhatsApp.
 * Nunca expone costos de tienda, márgenes ni ganancias internas.
 */
fun buildReturnReceiptWhatsappText(
    returnRecord: KazitaReturn,
    storeName: String
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val sb = StringBuilder()
    sb.append("🧾 *Comprobante de ").append(
        if (returnRecord.resolution == KazitaReturnResolution.CAMBIO) "cambio" else "devolución"
    ).append(" — $cleanStore*\n")
    sb.append("N° ${returnRecord.shortReturnCode()} • Venta ${returnRecord.saleReceiptCode}\n")
    if (returnRecord.clientName.isNotBlank()) {
        sb.append("Cliente: ${returnRecord.clientName.trim()}\n")
    }
    sb.append("Motivo: ${returnRecord.reason.label}\n")
    sb.append("\n*Devuelto:*\n")
    returnRecord.lines.forEach { line ->
        sb.append("• ${line.quantity} x ${line.productName} (${formatCurrency(line.paidSubtotal)})\n")
    }
    if (returnRecord.exchangeLines.isNotEmpty()) {
        sb.append("\n*Se lleva:*\n")
        returnRecord.exchangeLines.forEach { ex ->
            sb.append("• ${ex.quantity} x ${ex.productName} (${formatCurrency(ex.subtotal)})\n")
        }
    }
    sb.append("\nResolución: *${returnRecord.resolution.label}*\n")
    if (returnRecord.receivableReductionAmount > 0.01) {
        sb.append("Descontado de saldo a cuenta: ${formatCurrency(returnRecord.receivableReductionAmount)}\n")
    }
    if (returnRecord.cashRefundAmount > 0.01) {
        sb.append("Reembolso (${returnRecord.paymentMethod.label}): *${formatCurrency(returnRecord.cashRefundAmount)}*\n")
    }
    if (returnRecord.storeCreditGranted > 0.01) {
        sb.append("Saldo a favor acreditado: *${formatCurrency(returnRecord.storeCreditGranted)}*\n")
    }
    if (returnRecord.customerChargeAmount > 0.01) {
        sb.append("Diferencia abonada (${returnRecord.paymentMethod.label}): *${formatCurrency(returnRecord.customerChargeAmount)}*\n")
    }
    return sb.toString().trim()
}

// ---------------------------------------------------------------------------
// Liquidación de comisiones
// ---------------------------------------------------------------------------

enum class CommissionPeriodOption(val label: String) {
    WEEK("Semana"),
    MONTH("Mes"),
    CUSTOM("Personalizado")
}

@Keep
@IgnoreExtraProperties
data class CommissionPayout(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val sellerId: String = "",
    val sellerEmail: String = "",
    val sellerName: String = "",
    val periodStartMs: Long = 0L,
    val periodEndMs: Long = 0L,
    val periodLabel: String = "",
    val saleIds: List<String> = emptyList(),
    val returnIds: List<String> = emptyList(),
    val grossCommission: Double = 0.0,
    val returnsDeduction: Double = 0.0,
    val netAmount: Double = 0.0,
    val paymentMethodRaw: String = SalePaymentMethod.EFECTIVO.name,
    val note: String = "",
    val paidAtMs: Long = System.currentTimeMillis(),
    val recordedByUid: String = "",
    val recordedByEmail: String = "",
    val recordedByName: String = "",
    val createdAtMs: Long = paidAtMs,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val paymentMethod: SalePaymentMethod get() = SalePaymentMethod.fromRaw(paymentMethodRaw)

    fun shortPayoutCode(): String {
        val dateStamp = formatShortCodeDateStamp(paidAtMs)
        val suffix = id.uppercase().filter { it.isLetterOrDigit() }.takeLast(4).padStart(4, '0')
        return "LC-$dateStamp-$suffix"
    }
}

sealed interface SellerCommissionEntry {
    val id: String
    val dateMs: Long
    val signedCommission: Double

    data class SaleEntry(
        val sale: KazitaSale,
        val commissionAmount: Double,
        val isEstimated: Boolean
    ) : SellerCommissionEntry {
        override val id: String get() = sale.id
        override val dateMs: Long get() = sale.createdAtMs
        override val signedCommission: Double get() = commissionAmount
    }

    data class ReturnEntry(
        val returnRecord: KazitaReturn,
        val reversedAmount: Double
    ) : SellerCommissionEntry {
        override val id: String get() = returnRecord.id
        override val dateMs: Long get() = returnRecord.createdAtMs
        override val signedCommission: Double get() = -reversedAmount
    }
}

data class SellerCommissionSettlementSummary(
    val sellerEmail: String,
    val sellerName: String,
    val entries: List<SellerCommissionEntry>,
    val unsettledSales: List<SellerCommissionEntry.SaleEntry>,
    val unsettledReturns: List<SellerCommissionEntry.ReturnEntry>,
    val grossCommission: Double,
    val returnsDeduction: Double,
    val netToPay: Double,
    val hasEstimatedLegacySales: Boolean
)

fun commissionPeriodRangeMs(
    option: CommissionPeriodOption,
    customStartMs: Long = 0L,
    customEndMs: Long = 0L,
    nowMs: Long = System.currentTimeMillis()
): Pair<Long, Long> {
    return when (option) {
        CommissionPeriodOption.WEEK -> closingPeriodRangeMs(ClosingPeriod.WEEK, nowMs)
        CommissionPeriodOption.MONTH -> closingPeriodRangeMs(ClosingPeriod.MONTH, nowMs)
        CommissionPeriodOption.CUSTOM -> {
            val s = if (customStartMs > 0L) customStartMs else (nowMs - 30L * MILLIS_PER_DAY)
            val e = if (customEndMs >= s) customEndMs else nowMs
            s to e
        }
    }
}

fun computeSellerCommissionSettlement(
    sellerEmail: String,
    sellerName: String,
    sellerId: String = "",
    sales: List<KazitaSale>,
    returns: List<KazitaReturn>,
    products: List<KazitaProduct>,
    startMs: Long,
    endMs: Long,
    payouts: List<CommissionPayout> = emptyList()
): SellerCommissionSettlementSummary {
    val cleanEmail = normalizeGoogleEmail(sellerEmail)
    val settledSaleIds = payouts.flatMap { it.saleIds }.toSet()
    val settledReturnIds = payouts.flatMap { it.returnIds }.toSet()
    val matchesSeller: (String, String) -> Boolean = { docEmail, docId ->
        (cleanEmail.isNotBlank() && normalizeGoogleEmail(docEmail) == cleanEmail) ||
            (sellerId.isNotBlank() && docId == sellerId)
    }

    val unsettledSales = sales
        .filter { sale ->
            !sale.isCommissionSettled() &&
                sale.id !in settledSaleIds &&
                sale.createdAtMs in startMs..endMs &&
                matchesSeller(sale.sellerEmail, sale.sellerId)
        }
        .mapNotNull { sale ->
            val resolved = resolveSaleCommission(sale, products)
            if (resolved.totalCommission > 0.005) {
                SellerCommissionEntry.SaleEntry(
                    sale = sale,
                    commissionAmount = resolved.totalCommission,
                    isEstimated = resolved.isEstimated
                )
            } else null
        }

    val unsettledReturns = returns
        .filter { ret ->
            !ret.isCommissionSettled &&
                ret.id !in settledReturnIds &&
                ret.commissionReversed > 0.005 &&
                ret.createdAtMs in startMs..endMs &&
                matchesSeller(ret.sellerEmail, ret.sellerId)
        }
        .map { ret ->
            SellerCommissionEntry.ReturnEntry(
                returnRecord = ret,
                reversedAmount = kotlin.math.round(ret.commissionReversed * 100.0) / 100.0
            )
        }

    val gross = kotlin.math.round(unsettledSales.sumOf { it.commissionAmount } * 100.0) / 100.0
    val deduction = kotlin.math.round(unsettledReturns.sumOf { it.reversedAmount } * 100.0) / 100.0
    val net = kotlin.math.round((gross - deduction) * 100.0) / 100.0
    val entries = (unsettledSales + unsettledReturns).sortedByDescending { it.dateMs }

    return SellerCommissionSettlementSummary(
        sellerEmail = cleanEmail,
        sellerName = sanitizeMemberDisplayName(sellerName, fallback = cleanEmail.substringBefore("@").ifBlank { "Equipo" }),
        entries = entries,
        unsettledSales = unsettledSales,
        unsettledReturns = unsettledReturns,
        grossCommission = gross,
        returnsDeduction = deduction,
        netToPay = net,
        hasEstimatedLegacySales = unsettledSales.any { it.isEstimated }
    )
}

/**
 * Recibo de liquidación de comisiones para WhatsApp.
 * Solo incluye las ventas/devoluciones de la liquidación, el neto abonado y la firma de la tienda.
 * Nunca expone costos ni ganancias de la tienda.
 */
fun buildCommissionPayoutWhatsappText(
    payout: CommissionPayout,
    storeName: String,
    settledSales: List<KazitaSale>,
    settledReturns: List<KazitaReturn>
): String {
    val cleanStore = storeName.trim().ifBlank { "Kazita" }
    val cleanSeller = sanitizeMemberDisplayName(payout.sellerName, fallback = payout.sellerEmail.substringBefore("@"))
    val sb = StringBuilder()
    sb.append("💸 *Recibo de comisiones — $cleanStore*\n")
    sb.append("Comprobante: ${payout.shortPayoutCode()} • ${formatDateTimeShort(payout.paidAtMs)}\n")
    sb.append("Vendedor/a: *$cleanSeller*\n")
    if (payout.periodLabel.isNotBlank()) {
        sb.append("Período: ${payout.periodLabel}\n")
    }
    if (settledSales.isNotEmpty()) {
        sb.append("\n*Ventas incluidas (${settledSales.size}):*\n")
        settledSales.take(25).forEach { s ->
            val comm = if (s.hasCommissionSnapshot) s.commissionTotal else s.sellerProfitEarned
            sb.append("• ${s.shortReceiptCode()} (${formatShortDate(s.createdAtMs)}): +${formatCurrency(comm)}\n")
        }
    }
    if (settledReturns.isNotEmpty()) {
        sb.append("\n*Devoluciones descontadas (${settledReturns.size}):*\n")
        settledReturns.take(15).forEach { r ->
            sb.append("• ${r.shortReturnCode()} (${r.saleReceiptCode}): −${formatCurrency(r.commissionReversed)}\n")
        }
    }
    sb.append("\nComisión bruta: ${formatCurrency(payout.grossCommission)}\n")
    if (payout.returnsDeduction > 0.01) {
        sb.append("Descuentos por devoluciones: −${formatCurrency(payout.returnsDeduction)}\n")
    }
    sb.append("*Neto pagado (${payout.paymentMethod.label}): ${formatCurrency(payout.netAmount)}*\n")
    if (payout.note.isNotBlank()) {
        sb.append("Nota: ${payout.note.trim()}\n")
    }
    sb.append("Firma de conformidad: $cleanStore")
    return sb.toString().trim()
}

// ==================== CARTEL CON QR IMPRIMIBLE ====================

const val MAX_PREVIOUS_STORE_CODES = 5
const val POSTER_HEADLINE_DEFAULT = "Mirá nuestro catálogo"
const val POSTER_HEADLINE_ALT = "Escaneá y pedí por WhatsApp"
const val POSTER_MARGIN_MM = 10.0
const val POSTER_MIN_QR_A4_MM = 60.0
const val POSTER_MIN_QR_A5_MM = 40.0
const val POSTER_DPI = 300
const val MM_PER_INCH = 25.4
const val PT_PER_INCH = 72.0
const val POSTER_SETTINGS_DOC_ID = "poster"

enum class QrPosterFormat(
    val label: String,
    val widthMmPortrait: Double,
    val heightMmPortrait: Double,
    val minQrMm: Double
) {
    A4("A4", 210.0, 297.0, POSTER_MIN_QR_A4_MM),
    A5("A5", 148.0, 210.0, POSTER_MIN_QR_A5_MM);

    companion object {
        fun fromRaw(raw: String?): QrPosterFormat =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: A4
    }
}

enum class QrPosterOrientation(val label: String) {
    VERTICAL("Vertical"),
    HORIZONTAL("Horizontal");

    companion object {
        fun fromRaw(raw: String?): QrPosterOrientation =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: VERTICAL
    }
}

enum class QrPosterStyle(val label: String) {
    CLASICO("Clásico"),
    MODERNO("Moderno"),
    OSCURO("Oscuro");

    companion object {
        fun fromRaw(raw: String?): QrPosterStyle =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: CLASICO
    }
}

enum class QrPosterTarget(val label: String) {
    CATALOGO("Catálogo"),
    TARJETA("Tarjeta");

    companion object {
        fun fromRaw(raw: String?): QrPosterTarget =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: CATALOGO
    }
}

@Keep
@IgnoreExtraProperties
data class StoreQrPosterSettings(
    val storeId: String = "",
    val headline: String = POSTER_HEADLINE_DEFAULT,
    val formatRaw: String = QrPosterFormat.A4.name,
    val orientationRaw: String = QrPosterOrientation.VERTICAL.name,
    val styleRaw: String = QrPosterStyle.CLASICO.name,
    val targetRaw: String = QrPosterTarget.CATALOGO.name,
    val showWhatsapp: Boolean = false,
    val whatsappPhone: String = "",
    val customNote: String = "",
    val showWhatsappQr: Boolean = false,
    val updatedAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val format: QrPosterFormat get() = QrPosterFormat.fromRaw(formatRaw)
    val orientation: QrPosterOrientation get() = QrPosterOrientation.fromRaw(orientationRaw)
    val style: QrPosterStyle get() = QrPosterStyle.fromRaw(styleRaw)
    val target: QrPosterTarget get() = QrPosterTarget.fromRaw(targetRaw)

    fun sanitized(targetStoreId: String = storeId): StoreQrPosterSettings = copy(
        storeId = targetStoreId,
        headline = headline.trim().ifBlank { POSTER_HEADLINE_DEFAULT }.take(80),
        formatRaw = format.name,
        orientationRaw = orientation.name,
        styleRaw = style.name,
        targetRaw = target.name,
        whatsappPhone = sanitizeWhatsappNumber(whatsappPhone).take(20),
        customNote = customNote.replace("\r", "")
            .split("\n")
            .take(2)
            .joinToString("\n") { it.trim() }
            .trim()
            .take(120)
    )
}

/**
 * URL permanente y determinística del catálogo para el QR imprimible.
 * No incluye vendedor, fechas, versiones ni ningún parámetro variable.
 */
fun buildPermanentCatalogQrUrl(
    baseUrl: String,
    storeCode: String
): String {
    val cleanBase = baseUrl.trim().trimEnd('/').ifBlank {
        KazitaSampleData.effectiveHostingBaseUrl().trimEnd('/')
    }
    val cleanCode = storeCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
    return "$cleanBase/c/$cleanCode"
}

/**
 * URL directa de chat de WhatsApp sin parámetros variables.
 */
fun buildWhatsappChatQrUrl(phoneRaw: String): String {
    val digits = sanitizeWhatsappNumber(phoneRaw)
    return if (digits.length >= 8) "https://wa.me/$digits" else ""
}

/**
 * Agrega un código anterior a la lista de alias `previousCodes` (máximo 5, sin duplicados
 * y sin incluir el código nuevo actual).
 */
fun appendPreviousStoreCode(
    existing: List<String>,
    oldCode: String,
    newCode: String
): List<String> {
    val cleanNew = newCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
    val cleanOld = oldCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
    val ordered = buildList {
        if (cleanOld.length >= 4 && cleanOld != cleanNew) add(cleanOld)
        existing.forEach { raw ->
            val clean = raw.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
            if (clean.length >= 4 && clean != cleanNew && clean !in this) {
                add(clean)
            }
        }
    }
    return ordered.take(MAX_PREVIOUS_STORE_CODES)
}

data class QrPosterLayoutMetrics(
    val pageWidthMm: Double,
    val pageHeightMm: Double,
    val marginMm: Double,
    val logoSizeMm: Double,
    val mainQrSizeMm: Double,
    val whatsappQrSizeMm: Double
) {
    val contentWidthMm: Double get() = pageWidthMm - marginMm * 2.0
    val contentHeightMm: Double get() = pageHeightMm - marginMm * 2.0
    val pageWidthPt: Int get() = kotlin.math.round(pageWidthMm * PT_PER_INCH / MM_PER_INCH).toInt()
    val pageHeightPt: Int get() = kotlin.math.round(pageHeightMm * PT_PER_INCH / MM_PER_INCH).toInt()
    val pageWidthPx300: Int get() = kotlin.math.round(pageWidthMm * POSTER_DPI / MM_PER_INCH).toInt()
    val pageHeightPx300: Int get() = kotlin.math.round(pageHeightMm * POSTER_DPI / MM_PER_INCH).toInt()
    val aspectRatio: Float get() = (pageWidthMm / pageHeightMm).toFloat()
}

/**
 * Calcula las medidas exactas del cartel en milímetros respetando márgenes seguros de 10 mm
 * y tamaños mínimos del QR principal: 60 mm en A4 y 40 mm en A5.
 */
fun computeQrPosterLayout(
    format: QrPosterFormat,
    orientation: QrPosterOrientation,
    hasWhatsappQr: Boolean
): QrPosterLayoutMetrics {
    val pageW = if (orientation == QrPosterOrientation.VERTICAL) format.widthMmPortrait else format.heightMmPortrait
    val pageH = if (orientation == QrPosterOrientation.VERTICAL) format.heightMmPortrait else format.widthMmPortrait
    val minQr = format.minQrMm
    val margin = POSTER_MARGIN_MM

    val isA4 = format == QrPosterFormat.A4
    val isPortrait = orientation == QrPosterOrientation.VERTICAL

    val mainQr = when {
        isA4 && isPortrait -> if (hasWhatsappQr) 92.0 else 112.0
        isA4 && !isPortrait -> if (hasWhatsappQr) 82.0 else 96.0
        !isA4 && isPortrait -> if (hasWhatsappQr) 64.0 else 78.0
        else -> if (hasWhatsappQr) 58.0 else 68.0
    }.coerceAtLeast(minQr)

    val waQr = if (hasWhatsappQr) {
        when {
            isA4 && isPortrait -> 36.0
            isA4 && !isPortrait -> 38.0
            !isA4 && isPortrait -> 28.0
            else -> 30.0
        }
    } else 0.0

    val logoMm = when {
        isA4 && isPortrait -> 38.0
        isA4 && !isPortrait -> 32.0
        !isA4 && isPortrait -> 28.0
        else -> 24.0
    }

    return QrPosterLayoutMetrics(
        pageWidthMm = pageW,
        pageHeightMm = pageH,
        marginMm = margin,
        logoSizeMm = logoMm,
        mainQrSizeMm = mainQr,
        whatsappQrSizeMm = waQr
    )
}

// =========================================================================
// A. LISTA DE ESPERA ("AVISAME CUANDO LLEGUÉ")
// =========================================================================

enum class WaitlistStatus(val label: String) {
    ESPERANDO("Esperando"),
    AVISADO("Avisado"),
    COMPRO("Compró"),
    CANCELADO("Cancelado");

    companion object {
        fun fromRaw(raw: String?): WaitlistStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: ESPERANDO
    }
}

@Keep
@IgnoreExtraProperties
data class WaitlistEntry(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val productId: String = "",
    val productNameSnapshot: String = "",
    val clientId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val quantity: Int = 1,
    val statusRaw: String = WaitlistStatus.ESPERANDO.name,
    val note: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val notifiedAtMs: Long = 0L,
    val updatedAtMs: Long = createdAtMs,
    val recordedByUid: String = "",
    val recordedByEmail: String = "",
    val recordedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val status: WaitlistStatus get() = WaitlistStatus.fromRaw(statusRaw)
}

data class RestockWaitlistAlert(
    val productId: String,
    val productName: String,
    val entries: List<WaitlistEntry>
) {
    val waitingCount: Int get() = entries.size
}

data class WhatsappWaitlistParsed(
    val rawText: String,
    val refStoreCode: String = "",
    val storeCodeMismatch: Boolean = false,
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val customerName: String = "",
    val customerPhone: String = "",
    val matchedClientId: String? = null,
    val rawRef: String = ""
)

fun detectProductRestockCrossing(previousStock: Int, newStock: Int): Boolean =
    previousStock <= 0 && newStock > 0

fun parseWhatsappWaitlistMessage(
    rawText: String,
    products: List<KazitaProduct>,
    clients: List<StoreClient>,
    currentStoreCode: String = ""
): WhatsappWaitlistParsed? {
    val match = WA_WAITLIST_REF_REGEX.find(rawText) ?: return null
    val refPayload = match.groupValues[1].trim()
    val parts = refPayload.split('·', '|').map { it.trim() }.filter { it.isNotBlank() }
    if (parts.isEmpty()) return null

    val refStoreCode = if (parts[0] != "-") parts[0].uppercase(Locale.ROOT) else ""
    var parsedPid = ""
    var parsedQty = 1
    if (parts.size >= 2) {
        val itemMatch = WA_REF_ITEM_REGEX.find(parts[1])
        if (itemMatch != null) {
            parsedPid = itemMatch.groupValues[1].trim()
            parsedQty = itemMatch.groupValues[2].toIntOrNull()?.coerceIn(1, 999) ?: 1
        } else {
            parsedPid = parts[1].trim()
        }
    }

    val cleanCurrentCode = currentStoreCode.trim().uppercase(Locale.ROOT)
    val mismatch = cleanCurrentCode.isNotBlank() && refStoreCode.isNotBlank() && cleanCurrentCode != refStoreCode

    var customerName = ""
    var customerPhone = ""
    for (line in rawText.replace("\r\n", "\n").split("\n").take(30)) {
        val trimmed = line.trim()
        if (trimmed.isBlank()) continue
        if (customerName.isBlank()) {
            WA_INTRO_BUYER_REGEX.find(trimmed)?.let {
                customerName = stripEmojisAndDecorations(it.groupValues[1]).trim().take(80)
            }
        }
        val noBullet = WA_LEADING_BULLET_REGEX.replace(trimmed, "").trim()
        if (customerPhone.isBlank()) {
            WA_PHONE_LINE_REGEX.find(noBullet)?.let {
                customerPhone = it.groupValues[1].trim().take(30)
            }
        }
        if (customerName.isBlank()) {
            WA_CLIENT_LINE_REGEX.find(noBullet)?.let {
                customerName = stripEmojisAndDecorations(it.groupValues[1]).trim().take(80)
            }
        }
    }

    val matchedProduct = products.firstOrNull { it.id == parsedPid }
        ?: products.firstOrNull { it.id.equals(parsedPid, ignoreCase = true) }
    val matchedClient = matchClientForWhatsappOrder(customerName, customerPhone, clients)
    val resolvedName = matchedProduct?.name?.takeIf { it.isNotBlank() }
        ?: Regex("""\*([^*]+)\*""").findAll(rawText).map { it.groupValues[1].trim() }.firstOrNull().orEmpty()

    return WhatsappWaitlistParsed(
        rawText = rawText,
        refStoreCode = refStoreCode,
        storeCodeMismatch = mismatch,
        productId = matchedProduct?.id ?: parsedPid,
        productName = resolvedName.take(120),
        quantity = parsedQty,
        customerName = (customerName.ifBlank { matchedClient?.name.orEmpty() }).take(80),
        customerPhone = (customerPhone.ifBlank { matchedClient?.contact.orEmpty() }).take(30),
        matchedClientId = matchedClient?.id,
        rawRef = "K1W·$refPayload"
    )
}

fun buildWaitlistArrivalWhatsappMessage(
    entry: WaitlistEntry,
    storeName: String,
    currentProductName: String = entry.productNameSnapshot
): String {
    val firstName = entry.customerName.trim().substringBefore(" ").ifBlank { "cómo estás" }
    val cleanStore = storeName.trim().ifBlank { "la tienda" }
    val cleanProd = currentProductName.trim().ifBlank { "el producto" }
    return "¡Hola $firstName! 😊 Te avisamos desde *$cleanStore* que ya llegó *$cleanProd* que nos habías pedido. ¿Querés que te lo separemos?"
}

// =========================================================================
// B. TARJETA DIGITAL DE LA TIENDA (/t/CODIGO -> public_profiles/{storeId})
// =========================================================================

const val STORE_CARD_TAGLINE_MAX = 160
const val STORE_CARD_ADDRESS_MAX = 200
const val STORE_CARD_URL_MAX = 300
const val STORE_CARD_MAX_FEATURED_PRODUCTS = 6
const val STORE_CARD_MAX_PAYMENT_METHODS = 10

val STORE_CARD_PAYMENT_METHOD_OPTIONS = listOf(
    "Efectivo",
    "Transferencia",
    "Mercado Pago",
    "Débito",
    "Crédito",
    "QR",
    "Cuenta corriente"
)

val STORE_CARD_TIMEZONES = listOf(
    "America/Argentina/Buenos_Aires",
    "America/Argentina/Cordoba",
    "America/Argentina/Mendoza",
    "America/Montevideo",
    "America/Santiago",
    "America/Asuncion",
    "America/Sao_Paulo",
    "America/Bogota",
    "America/Lima",
    "America/Mexico_City",
    "Europe/Madrid"
)

val DAY_OF_WEEK_LABELS_ES = mapOf(
    1 to "Lunes",
    2 to "Martes",
    3 to "Miércoles",
    4 to "Jueves",
    5 to "Viernes",
    6 to "Sábado",
    7 to "Domingo"
)

/**
 * Permite únicamente URLs https:// válidas sin espacios ni esquemas peligrosos.
 */
fun sanitizeHttpsUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return ""
    if (trimmed.length > STORE_CARD_URL_MAX) return ""
    if (trimmed.any { it.isWhitespace() || it.isISOControl() }) return ""
    if (!trimmed.startsWith("https://", ignoreCase = true)) return ""
    val afterScheme = trimmed.substring(8)
    val host = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
    if (host.isBlank() || !host.contains('.')) return ""
    return "https://$afterScheme"
}

/**
 * URL permanente y determinística de la tarjeta digital (/t/CODIGO).
 */
fun buildPermanentStoreCardQrUrl(
    baseUrl: String,
    storeCode: String
): String {
    val cleanBase = baseUrl.trim().trimEnd('/').ifBlank {
        KazitaSampleData.effectiveHostingBaseUrl().trimEnd('/')
    }
    val cleanCode = storeCode.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(12)
    return "$cleanBase/t/$cleanCode"
}

fun buildPermanentQrUrlForTarget(
    baseUrl: String,
    storeCode: String,
    target: QrPosterTarget
): String = when (target) {
    QrPosterTarget.CATALOGO -> buildPermanentCatalogQrUrl(baseUrl, storeCode)
    QrPosterTarget.TARJETA -> buildPermanentStoreCardQrUrl(baseUrl, storeCode)
}

@Keep
@IgnoreExtraProperties
data class DayScheduleSlot(
    val open: String = "09:00",
    val close: String = "18:00"
)

@Keep
@IgnoreExtraProperties
data class DayBusinessHours(
    val dayOfWeek: Int = 1, // 1 = Lunes .. 7 = Domingo
    val closed: Boolean = false,
    val slots: List<DayScheduleSlot> = listOf(DayScheduleSlot("09:00", "18:00"))
)

fun defaultBusinessHours(): List<DayBusinessHours> = (1..7).map { day ->
    when (day) {
        6 -> DayBusinessHours(dayOfWeek = day, closed = false, slots = listOf(DayScheduleSlot("09:00", "13:00")))
        7 -> DayBusinessHours(dayOfWeek = day, closed = true, slots = emptyList())
        else -> DayBusinessHours(dayOfWeek = day, closed = false, slots = listOf(DayScheduleSlot("09:00", "18:00")))
    }
}

@Keep
@IgnoreExtraProperties
data class StoreFeaturedProduct(
    val productId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val photoUrl: String = ""
)

@Keep
@IgnoreExtraProperties
data class StorePublicProfile(
    @DocumentId val storeId: String = "",
    val storeCode: String = "",
    val previousCodes: List<String> = emptyList(),
    val published: Boolean = false,
    val storeName: String = "",
    val tagline: String = "",
    val logoUrl: String = "",
    val primaryColorHex: String = "#064E3B",
    val accentColorHex: String = "#10B981",
    val whatsappPhone: String = "",
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val tiktokUrl: String = "",
    val websiteUrl: String = "",
    val address: String = "",
    val timeZoneId: String = "America/Argentina/Buenos_Aires",
    val hours: List<DayBusinessHours> = defaultBusinessHours(),
    val paymentMethods: List<String> = listOf("Efectivo", "Transferencia"),
    val reviewsUrl: String = "",
    val featuredProducts: List<StoreFeaturedProduct> = emptyList(),
    val kazitaBrandHidden: Boolean = false,
    val active: Boolean = true,
    val expiresAtMs: Long = 0L,
    val updatedAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun sanitized(targetStoreId: String = storeId): StorePublicProfile {
        val cleanHex: (String, String) -> String = { raw, fallback ->
            val t = raw.trim().uppercase(Locale.ROOT)
            if (Regex("^#[0-9A-F]{6}$").matches(t)) t else fallback
        }
        val cleanTz = timeZoneId.trim().take(64).ifBlank { "America/Argentina/Buenos_Aires" }
        val normalizedHours = hours
            .filter { it.dayOfWeek in 1..7 }
            .distinctBy { it.dayOfWeek }
            .sortedBy { it.dayOfWeek }
            .take(7)
            .map { day ->
                val validSlots = if (day.closed) {
                    emptyList()
                } else {
                    day.slots.take(4).mapNotNull { slot ->
                        val o = slot.open.trim()
                        val c = slot.close.trim()
                        if (TIME_HHMM_REGEX.matches(o) && TIME_HHMM_REGEX.matches(c)) DayScheduleSlot(o, c) else null
                    }
                }
                day.copy(closed = day.closed || validSlots.isEmpty(), slots = validSlots)
            }
        return copy(
            storeId = targetStoreId,
            storeCode = storeCode.trim().uppercase(Locale.ROOT).filter { it.isLetterOrDigit() || it == '-' }.take(12),
            previousCodes = previousCodes.map { it.trim().uppercase(Locale.ROOT).filter { c -> c.isLetterOrDigit() || c == '-' }.take(12) }
                .filter { it.length >= 4 }
                .distinct()
                .take(5),
            storeName = storeName.trim().take(80),
            tagline = tagline.trim().take(STORE_CARD_TAGLINE_MAX),
            logoUrl = sanitizeHttpsUrl(logoUrl),
            primaryColorHex = cleanHex(primaryColorHex, "#064E3B"),
            accentColorHex = cleanHex(accentColorHex, "#10B981"),
            whatsappPhone = sanitizeWhatsappNumber(whatsappPhone).take(20),
            instagramUrl = sanitizeHttpsUrl(instagramUrl),
            facebookUrl = sanitizeHttpsUrl(facebookUrl),
            tiktokUrl = sanitizeHttpsUrl(tiktokUrl),
            websiteUrl = sanitizeHttpsUrl(websiteUrl),
            address = address.trim().take(STORE_CARD_ADDRESS_MAX),
            timeZoneId = cleanTz,
            hours = normalizedHours.ifEmpty { defaultBusinessHours() },
            paymentMethods = paymentMethods.map { it.trim().take(32) }.filter { it.isNotBlank() }.distinct().take(STORE_CARD_MAX_PAYMENT_METHODS),
            reviewsUrl = sanitizeHttpsUrl(reviewsUrl),
            featuredProducts = featuredProducts.take(STORE_CARD_MAX_FEATURED_PRODUCTS).map { fp ->
                fp.copy(
                    productId = fp.productId.trim().take(100),
                    name = fp.name.trim().take(100),
                    price = fp.price.coerceAtLeast(0.0),
                    photoUrl = sanitizeHttpsUrl(fp.photoUrl)
                )
            }
        )
    }
}

private val TIME_HHMM_REGEX = Regex("""^([01]\d|2[0-3]):([0-5]\d)$""")

private fun parseMinutesOfDay(hhmm: String): Int? {
    val m = TIME_HHMM_REGEX.matchEntire(hhmm.trim()) ?: return null
    val h = m.groupValues[1].toIntOrNull() ?: return null
    val min = m.groupValues[2].toIntOrNull() ?: return null
    return h * 60 + min
}

data class StoreOpenStatusResult(
    val isOpen: Boolean,
    val label: String
)

/**
 * Calcula "Abierto ahora" / "Cerrado, abre..." usando la zona horaria guardada
 * de la tienda, múltiples tramos por día y tramos que cruzan la medianoche (ej. 22:00 a 02:00).
 */
fun evaluateStoreOpenStatus(
    hours: List<DayBusinessHours>,
    timeZoneId: String,
    nowMs: Long = System.currentTimeMillis()
): StoreOpenStatusResult {
    if (hours.isEmpty()) return StoreOpenStatusResult(false, "Horario no configurado")
    val tz = runCatching {
        val candidate = java.util.TimeZone.getTimeZone(timeZoneId.ifBlank { "America/Argentina/Buenos_Aires" })
        if (candidate.id == "GMT" && !timeZoneId.equals("GMT", ignoreCase = true) && !timeZoneId.equals("UTC", ignoreCase = true)) {
            java.util.TimeZone.getTimeZone("America/Argentina/Buenos_Aires")
        } else candidate
    }.getOrElse { java.util.TimeZone.getTimeZone("America/Argentina/Buenos_Aires") }

    val cal = java.util.Calendar.getInstance(tz).apply { timeInMillis = nowMs }
    val isoDayToday = when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
        java.util.Calendar.MONDAY -> 1
        java.util.Calendar.TUESDAY -> 2
        java.util.Calendar.WEDNESDAY -> 3
        java.util.Calendar.THURSDAY -> 4
        java.util.Calendar.FRIDAY -> 5
        java.util.Calendar.SATURDAY -> 6
        else -> 7
    }
    val nowMin = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
    val byDay = hours.associateBy { it.dayOfWeek }

    // 1) Check overnight slot started yesterday (e.g. 22:00 -> 02:00)
    val prevIsoDay = if (isoDayToday == 1) 7 else isoDayToday - 1
    byDay[prevIsoDay]?.takeIf { !it.closed }?.slots?.forEach { slot ->
        val start = parseMinutesOfDay(slot.open) ?: return@forEach
        val end = parseMinutesOfDay(slot.close) ?: return@forEach
        if (end <= start && nowMin < end) {
            return StoreOpenStatusResult(true, "Abierto ahora · cierra a las ${slot.close}")
        }
    }

    // 2) Check today's slots (normal and overnight starting today)
    byDay[isoDayToday]?.takeIf { !it.closed }?.slots?.forEach { slot ->
        val start = parseMinutesOfDay(slot.open) ?: return@forEach
        val end = parseMinutesOfDay(slot.close) ?: return@forEach
        val openNow = if (end > start) {
            nowMin in start until end
        } else {
            nowMin >= start
        }
        if (openNow) {
            return StoreOpenStatusResult(true, "Abierto ahora · cierra a las ${slot.close}")
        }
    }

    // 3) Find next opening slot (later today, tomorrow, or next days)
    for (offset in 0..7) {
        val targetDay = ((isoDayToday - 1 + offset) % 7) + 1
        val dayCfg = byDay[targetDay]?.takeIf { !it.closed } ?: continue
        val sortedStarts = dayCfg.slots
            .mapNotNull { slot -> parseMinutesOfDay(slot.open)?.let { it to slot.open } }
            .sortedBy { it.first }
        val next = sortedStarts.firstOrNull { (startMin, _) -> offset > 0 || startMin > nowMin }
        if (next != null) {
            val whenLabel = when (offset) {
                0 -> "hoy"
                1 -> "mañana"
                else -> "el ${DAY_OF_WEEK_LABELS_ES[targetDay].orEmpty().lowercase(Locale.ROOT)}"
            }
            return StoreOpenStatusResult(false, "Cerrado · abre $whenLabel a las ${next.second}")
        }
    }
    return StoreOpenStatusResult(false, "Cerrado")
}

// ==================== PAPELERA DE RECUPERACIÓN (30 DÍAS) ====================

const val TRASH_RETENTION_DAYS = 30
const val TRASH_DAY_MS = 24L * 60L * 60L * 1000L
const val TRASH_RETENTION_MS = TRASH_RETENTION_DAYS.toLong() * TRASH_DAY_MS
const val TRASH_AUTO_CLEANUP_INTERVAL_MS = TRASH_DAY_MS
const val TRASH_DELETE_BATCH_LIMIT = 400
const val TRASH_CONFIRM_KEYWORD = "ELIMINAR"

enum class TrashItemType(val label: String, val pluralLabel: String) {
    PRODUCT("Producto", "Productos"),
    CLIENT("Cliente", "Clientes"),
    PRE_ORDER("Encargo", "Encargos"),
    SALE("Venta", "Ventas"),
    PROMOTION("Promoción", "Promociones"),
    DISCOUNT_CODE("Código", "Códigos"),
    EXPENSE("Gasto", "Gastos")
}

@Keep
@IgnoreExtraProperties
data class TrashEffectsReverted(
    val stockRestored: Map<String, Int> = emptyMap(),
    val clientId: String = "",
    val clientCreditSubtracted: Double = 0.0,
    val clientPurchaseCountSubtracted: Int = 0,
    val clientTotalSpentSubtracted: Double = 0.0,
    val depositDisposition: String = "",
    val depositAmount: Double = 0.0,
    val summary: String = ""
) {
    fun hasAnyEffect(): Boolean =
        stockRestored.values.any { it > 0 } ||
            clientCreditSubtracted > 0.01 ||
            clientPurchaseCountSubtracted > 0 ||
            clientTotalSpentSubtracted > 0.01 ||
            depositAmount > 0.01

    fun toFirestoreMap(): Map<String, Any> = buildMap {
        if (stockRestored.isNotEmpty()) {
            put("stockRestored", stockRestored.filterValues { it > 0 }.toMap())
        }
        if (clientId.isNotBlank()) {
            put("clientId", clientId.trim().take(120))
        }
        if (clientCreditSubtracted > 0.0) {
            put("clientCreditSubtracted", clientCreditSubtracted.coerceAtLeast(0.0))
        }
        if (clientPurchaseCountSubtracted > 0) {
            put("clientPurchaseCountSubtracted", clientPurchaseCountSubtracted.coerceAtLeast(0))
        }
        if (clientTotalSpentSubtracted > 0.0) {
            put("clientTotalSpentSubtracted", clientTotalSpentSubtracted.coerceAtLeast(0.0))
        }
        if (depositDisposition.isNotBlank()) {
            put("depositDisposition", depositDisposition.trim().take(32))
        }
        if (depositAmount > 0.0) {
            put("depositAmount", depositAmount.coerceAtLeast(0.0))
        }
        if (summary.isNotBlank()) {
            put("summary", summary.trim().take(240))
        }
    }

    companion object {
        fun fromFirestoreMap(raw: Map<*, *>?): TrashEffectsReverted? {
            if (raw == null || raw.isEmpty()) return null
            val rawStock = (raw["stockRestored"] as? Map<*, *>).orEmpty()
            val stockMap = linkedMapOf<String, Int>()
            rawStock.forEach { (k, v) ->
                val key = k?.toString()?.trim().orEmpty()
                val qty = (v as? Number)?.toInt() ?: 0
                if (key.isNotBlank() && qty > 0) stockMap[key] = qty
            }
            return TrashEffectsReverted(
                stockRestored = stockMap,
                clientId = raw["clientId"]?.toString()?.trim().orEmpty(),
                clientCreditSubtracted = (raw["clientCreditSubtracted"] as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
                clientPurchaseCountSubtracted = (raw["clientPurchaseCountSubtracted"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                clientTotalSpentSubtracted = (raw["clientTotalSpentSubtracted"] as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
                depositDisposition = raw["depositDisposition"]?.toString()?.trim().orEmpty(),
                depositAmount = (raw["depositAmount"] as? Number)?.toDouble()?.coerceAtLeast(0.0) ?: 0.0,
                summary = raw["summary"]?.toString()?.trim()?.take(240).orEmpty()
            )
        }
    }
}

data class TrashEntryItem(
    val type: TrashItemType,
    val id: String,
    val storeId: String,
    val title: String,
    val subtitle: String,
    val deletedAtMs: Long,
    val deletedBy: String,
    val effectsSummary: String,
    val daysRemaining: Int,
    val searchText: String
)

sealed class TrashRestoreOutcome {
    data class Success(val message: String) : TrashRestoreOutcome()
    data class Blocked(
        val type: TrashItemType,
        val id: String,
        val title: String,
        val reason: String,
        val canRestoreWithoutStock: Boolean = false,
        val canRestoreWithoutClient: Boolean = false
    ) : TrashRestoreOutcome()
}

fun trashDaysRemaining(deletedAtMs: Long, nowMs: Long = System.currentTimeMillis()): Int {
    if (deletedAtMs <= 0L) return TRASH_RETENTION_DAYS
    val expiresAtMs = deletedAtMs + TRASH_RETENTION_MS
    val remainingMs = (expiresAtMs - nowMs).coerceAtLeast(0L)
    if (remainingMs == 0L) return 0
    return ((remainingMs + TRASH_DAY_MS - 1L) / TRASH_DAY_MS).toInt().coerceIn(1, TRASH_RETENTION_DAYS)
}

fun buildTrashEffectsSummary(effects: TrashEffectsReverted?): String {
    if (effects == null) return ""
    if (effects.summary.isNotBlank()) return effects.summary.trim().take(240)
    val parts = mutableListOf<String>()
    val totalStock = effects.stockRestored.values.sum()
    if (totalStock > 0) {
        parts += "Stock devuelto (+$totalStock u.)"
    }
    if (effects.clientCreditSubtracted > 0.01) {
        parts += "Saldo cliente (-${formatCurrency(effects.clientCreditSubtracted)})"
    }
    if (effects.depositAmount > 0.01) {
        parts += if (effects.depositDisposition == "KEEP_AS_INCOME") {
            "Seña conservada (${formatCurrency(effects.depositAmount)})"
        } else {
            "Seña devuelta (${formatCurrency(effects.depositAmount)})"
        }
    }
    return parts.joinToString(" · ").take(240)
}

fun buildTrashEntryItems(
    storeId: String,
    products: List<KazitaProduct>,
    clients: List<StoreClient>,
    preOrders: List<KazitaPreOrder>,
    sales: List<KazitaSale>,
    promotions: List<KazitaPromotion>,
    discountCodes: List<DiscountCode>,
    expenses: List<KazitaExpense>,
    nowMs: Long = System.currentTimeMillis()
): List<TrashEntryItem> {
    val result = mutableListOf<TrashEntryItem>()
    products.filter { it.storeId == storeId && it.deleted }.forEach { p ->
        result += TrashEntryItem(
            type = TrashItemType.PRODUCT,
            id = p.id,
            storeId = storeId,
            title = p.name.ifBlank { "Producto" },
            subtitle = "${p.category.ifBlank { "General" }} · ${formatCurrency(p.salePrice)} · Stock: ${p.stock}",
            deletedAtMs = p.deletedAtMs,
            deletedBy = p.deletedBy,
            effectsSummary = p.effectsSummary.ifBlank { buildTrashEffectsSummary(p.effectsReverted) },
            daysRemaining = trashDaysRemaining(p.deletedAtMs, nowMs),
            searchText = "${p.name} ${p.category} ${p.deletedBy}".lowercase()
        )
    }
    clients.filter { it.storeId == storeId && it.deleted }.forEach { c ->
        result += TrashEntryItem(
            type = TrashItemType.CLIENT,
            id = c.id,
            storeId = storeId,
            title = c.name.ifBlank { "Cliente" },
            subtitle = c.contact.ifBlank { "Sin contacto" },
            deletedAtMs = c.deletedAtMs,
            deletedBy = c.deletedBy,
            effectsSummary = c.effectsSummary.ifBlank { buildTrashEffectsSummary(c.effectsReverted) },
            daysRemaining = trashDaysRemaining(c.deletedAtMs, nowMs),
            searchText = "${c.name} ${c.contact} ${c.deletedBy}".lowercase()
        )
    }
    preOrders.filter { it.storeId == storeId && it.deleted }.forEach { po ->
        result += TrashEntryItem(
            type = TrashItemType.PRE_ORDER,
            id = po.id,
            storeId = storeId,
            title = "${po.quantity}x ${po.productName.ifBlank { "Encargo" }}",
            subtitle = "${po.customerName.ifBlank { "Sin cliente" }} · ${formatCurrency(po.totalOrderAmount)}",
            deletedAtMs = po.deletedAtMs,
            deletedBy = po.deletedBy,
            effectsSummary = po.effectsSummary.ifBlank { buildTrashEffectsSummary(po.effectsReverted) },
            daysRemaining = trashDaysRemaining(po.deletedAtMs, nowMs),
            searchText = "${po.productName} ${po.customerName} ${po.customerPhone} ${po.deletedBy}".lowercase()
        )
    }
    sales.filter { it.storeId == storeId && it.deleted }.forEach { s ->
        result += TrashEntryItem(
            type = TrashItemType.SALE,
            id = s.id,
            storeId = storeId,
            title = s.itemsSummary.ifBlank { s.shortReceiptCode() },
            subtitle = "${formatCurrency(s.totalAmount)} · ${s.clientName.ifBlank { s.sellerName }}",
            deletedAtMs = s.deletedAtMs,
            deletedBy = s.deletedBy,
            effectsSummary = s.effectsSummary.ifBlank { buildTrashEffectsSummary(s.effectsReverted) },
            daysRemaining = trashDaysRemaining(s.deletedAtMs, nowMs),
            searchText = "${s.itemsSummary} ${s.clientName} ${s.sellerName} ${s.deletedBy} ${s.shortReceiptCode()}".lowercase()
        )
    }
    promotions.filter { it.storeId == storeId && it.deleted }.forEach { pr ->
        result += TrashEntryItem(
            type = TrashItemType.PROMOTION,
            id = pr.id,
            storeId = storeId,
            title = pr.name.ifBlank { "Promoción" },
            subtitle = pr.shortBadgeLabel(),
            deletedAtMs = pr.deletedAtMs,
            deletedBy = pr.deletedBy,
            effectsSummary = pr.effectsSummary.ifBlank { buildTrashEffectsSummary(pr.effectsReverted) },
            daysRemaining = trashDaysRemaining(pr.deletedAtMs, nowMs),
            searchText = "${pr.name} ${pr.category} ${pr.deletedBy}".lowercase()
        )
    }
    discountCodes.filter { it.storeId == storeId && it.deleted }.forEach { dc ->
        result += TrashEntryItem(
            type = TrashItemType.DISCOUNT_CODE,
            id = dc.code,
            storeId = storeId,
            title = dc.code,
            subtitle = dc.valueSummary(),
            deletedAtMs = dc.deletedAtMs,
            deletedBy = dc.deletedBy,
            effectsSummary = dc.effectsSummary.ifBlank { buildTrashEffectsSummary(dc.effectsReverted) },
            daysRemaining = trashDaysRemaining(dc.deletedAtMs, nowMs),
            searchText = "${dc.code} ${dc.deletedBy}".lowercase()
        )
    }
    expenses.filter { it.storeId == storeId && it.deleted }.forEach { ex ->
        result += TrashEntryItem(
            type = TrashItemType.EXPENSE,
            id = ex.id,
            storeId = storeId,
            title = "${ex.category.label} · ${formatCurrency(ex.amount)}",
            subtitle = ex.note.ifBlank { ex.paymentMethod.label },
            deletedAtMs = ex.deletedAtMs,
            deletedBy = ex.deletedBy,
            effectsSummary = ex.effectsSummary.ifBlank { buildTrashEffectsSummary(ex.effectsReverted) },
            daysRemaining = trashDaysRemaining(ex.deletedAtMs, nowMs),
            searchText = "${ex.category.label} ${ex.note} ${ex.deletedBy}".lowercase()
        )
    }
    return result.sortedByDescending { it.deletedAtMs }
}


