package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

enum class KazitaRole(val label: String) {
    SUPERUSER("Super Usuario"),
    OWNER_ADMIN("Dueño / Admin"),
    SELLER("Vendedor")
}

enum class StoreMemberRole(val label: String) {
    ADMIN("Administrador"),
    SELLER("Vendedor");

    companion object {
        fun fromRaw(raw: String?): StoreMemberRole =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SELLER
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
    val ownerEmail: String = "",
    val ownerName: String = "",
    val ownerUid: String = "",
    val active: Boolean = true,
    val maxAdmins: Int = 2,
    val maxSellers: Int = 5,
    val currentAdminsCount: Int = 1,
    val currentSellersCount: Int = 1,
    val memberEmails: List<String> = emptyList(),
    val logoPresetId: String = StoreLogoPreset.KAZITA_DEFAULT.id,
    val customLogoUri: String = "",
    val paletteId: String = KazitaPalettes.MODELO_5.id,
    val primaryColorHex: Long = KazitaPalettes.MODELO_5.primaryHex,
    val accentColorHex: Long = KazitaPalettes.MODELO_5.accentHex,
    val useLogoColors: Boolean = false,
    val pinCode: String = "1234",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreMember(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val name: String = "",
    val email: String = "",
    val roleRaw: String = StoreMemberRole.SELLER.name,
    val whatsappPhone: String = "",
    val catalogCode: String = "",
    val active: Boolean = true,
    val todaySalesTotal: Double = 0.0,
    val todayFixedProfitTotal: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val role: StoreMemberRole get() = StoreMemberRole.fromRaw(roleRaw)
}

@Keep
@IgnoreExtraProperties
data class KazitaProduct(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val name: String = "",
    val category: String = "General",
    val stock: Int = 0,
    val minStock: Int = 3,
    val salePrice: Double = 0.0,
    val unitCost: Double = 0.0,
    val fixedSellerProfit: Double = 0.0,
    val active: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isOutOfStock: Boolean get() = stock <= 0
    val isLowStock: Boolean get() = stock in 1..minStock
}

@Keep
@IgnoreExtraProperties
data class KazitaSale(
    @DocumentId val id: String = "",
    val storeId: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val itemsSummary: String = "",
    val totalAmount: Double = 0.0,
    val sellerProfitEarned: Double = 0.0,
    val createdAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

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
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerWhatsapp: String = "",
    val statusRaw: String = PreOrderStatus.PENDIENTE_SENA.name,
    val notes: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val status: PreOrderStatus get() = PreOrderStatus.fromRaw(statusRaw)
    val remainingBalance: Double get() = (totalOrderAmount - depositAmount).coerceAtLeast(0.0)
}

data class CartLineItem(
    val product: KazitaProduct,
    val quantity: Int
) {
    val subtotal: Double get() = product.salePrice * quantity
    val sellerProfitSubtotal: Double get() = product.fixedSellerProfit * quantity
}

data class KazitaSessionUser(
    val email: String,
    val displayName: String,
    val role: KazitaRole,
    val activeStoreId: String,
    val activeMemberId: String = "",
    val isCloudAuthenticated: Boolean = false
)

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-AR")).apply {
        maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
        minimumFractionDigits = 0
    }
    return "$${formatter.format(amount)}"
}

fun sanitizeWhatsappNumber(rawPhone: String): String =
    rawPhone.filter { it.isDigit() }
