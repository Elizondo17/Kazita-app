package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import java.io.File
import java.util.WeakHashMap
import com.example.data.model.AccessSolicitud
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AuditLogEntry
import com.example.data.model.CashMovement
import com.example.data.model.CashMovementType
import com.example.data.model.CashSession
import com.example.data.model.CashSessionStatus
import com.example.data.model.CommissionPayout
import com.example.data.model.DEFAULT_STORE_PLANS
import com.example.data.model.DiscountCode
import com.example.data.model.DiscountCodeType
import com.example.data.model.DiscountScopeType
import com.example.data.model.MAX_PRODUCT_DESCRIPTION_CHARS
import com.example.data.model.ExpenseCategory
import com.example.data.model.KazitaExchangeLine
import com.example.data.model.KazitaExpense
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaReturn
import com.example.data.model.KazitaReturnLine
import com.example.data.model.KazitaReturnReason
import com.example.data.model.KazitaReturnResolution
import com.example.data.model.KazitaReturnStatus
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.PendingOfflineSaleLine
import com.example.data.model.PendingOfflineSaleRecord
import com.example.data.model.ProductOffer
import com.example.data.model.ProductOfferType
import com.example.data.model.KazitaPromotion
import com.example.data.model.PromotionComboItem
import com.example.data.model.PromotionScope
import com.example.data.model.PromotionType
import com.example.data.model.SALE_PAYMENT_ENTRY_PAYMENT
import com.example.data.model.SalePaymentMethod
import com.example.data.model.SalePaymentRecord
import com.example.data.model.SalePaymentStatus
import com.example.data.model.SaleReceiptLine
import com.example.data.model.SocialPostFormat
import com.example.data.model.SocialPostPreferences
import com.example.data.model.SocialPostTemplate
import com.example.data.model.SocialStockDisplay
import com.example.data.model.StartScreenOption
import com.example.data.model.StoreClient
import com.example.data.model.StoreDayStats
import com.example.data.model.StoreMember
import com.example.data.model.StoreMemberTelemetry
import com.example.data.model.StorePayment
import com.example.data.model.StorePlanTemplate
import com.example.data.model.StoreStatsSummary
import com.example.data.model.StoreSummary
import com.example.data.model.IssuerConfig
import com.example.data.model.PaymentInfoConfig
import com.example.data.model.SuperuserInboxNotice
import com.example.data.model.SuperuserMessageTemplatesConfig
import com.example.data.model.SuperuserStoreNote
import com.example.data.model.TrashEffectsReverted
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private object KazitaUserPrefsDataStoreRegistry {
    private val stores = WeakHashMap<Context, DataStore<Preferences>>()

    @Synchronized
    fun forContext(context: Context): DataStore<Preferences> {
        val appCtx = context.applicationContext ?: context
        return stores.getOrPut(appCtx) {
            PreferenceDataStoreFactory.create(
                produceFile = { File(appCtx.filesDir, "datastore/kazita_user_prefs_v1.preferences_pb") }
            )
        }
    }
}

private val Context.kazitaUserPrefsDataStore: DataStore<Preferences>
    get() = KazitaUserPrefsDataStoreRegistry.forContext(this)

data class SandboxSnapshot(
    val stores: List<StoreSummary>,
    val members: List<StoreMember>,
    val products: List<KazitaProduct>,
    val sales: List<KazitaSale>,
    val preOrders: List<KazitaPreOrder>,
    val clients: List<StoreClient> = emptyList(),
    val auditLogs: List<AuditLogEntry> = emptyList(),
    val solicitudes: List<AccessSolicitud> = emptyList(),
    val inboxNotices: List<SuperuserInboxNotice> = emptyList(),
    val announcements: List<AppAnnouncementConfig> = emptyList(),
    val storePayments: List<StorePayment> = emptyList(),
    val salePayments: List<SalePaymentRecord> = emptyList(),
    val pendingOfflineSales: List<PendingOfflineSaleRecord> = emptyList(),
    val discountCodes: List<DiscountCode> = emptyList(),
    val promotions: List<KazitaPromotion> = emptyList(),
    val expenses: List<KazitaExpense> = emptyList(),
    val cashMovements: List<CashMovement> = emptyList(),
    val cashSessions: List<CashSession> = emptyList(),
    val returns: List<KazitaReturn> = emptyList(),
    val commissionPayouts: List<CommissionPayout> = emptyList()
)

class KazitaLocalSandboxStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("kazita_sandbox_v2", Context.MODE_PRIVATE)

    fun loadFontScale(): FontScaleLevel {
        val raw = prefs.getString("font_scale", FontScaleLevel.NORMAL.name)
        return FontScaleLevel.entries.firstOrNull { it.name == raw } ?: FontScaleLevel.NORMAL
    }

    fun saveFontScale(level: FontScaleLevel) {
        prefs.edit().putString("font_scale", level.name).apply()
    }

    fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString("theme_mode", ThemeMode.LIGHT.name)
        return ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.LIGHT
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun loadSensitiveValuesHidden(): Boolean =
        prefs.getBoolean("sensitive_values_hidden", false)

    fun saveSensitiveValuesHidden(hidden: Boolean) {
        prefs.edit().putBoolean("sensitive_values_hidden", hidden).apply()
    }

    fun loadLastTrashCleanupMs(storeId: String): Long {
        if (storeId.isBlank()) return 0L
        return prefs.getLong("last_trash_cleanup_ms_${storeId.trim()}", 0L)
    }

    fun saveLastTrashCleanupMs(storeId: String, timestampMs: Long) {
        if (storeId.isBlank()) return
        prefs.edit().putLong("last_trash_cleanup_ms_${storeId.trim()}", timestampMs.coerceAtLeast(0L)).apply()
    }

    private fun writeTrashFields(
        obj: JSONObject,
        deleted: Boolean,
        deletedAtMs: Long,
        deletedBy: String,
        effectsReverted: TrashEffectsReverted?,
        effectsSummary: String
    ) {
        if (deleted) obj.put("deleted", true)
        if (deletedAtMs > 0L) obj.put("deletedAtMs", deletedAtMs)
        if (deletedBy.isNotBlank()) obj.put("deletedBy", deletedBy)
        if (effectsSummary.isNotBlank()) obj.put("effectsSummary", effectsSummary)
        if (effectsReverted != null) {
            obj.put("effectsReverted", JSONObject().apply {
                if (effectsReverted.stockRestored.isNotEmpty()) {
                    put("stockRestored", JSONObject().apply {
                        effectsReverted.stockRestored.forEach { (k, v) ->
                            if (k.isNotBlank() && v > 0) put(k, v)
                        }
                    })
                }
                if (effectsReverted.clientId.isNotBlank()) put("clientId", effectsReverted.clientId)
                if (effectsReverted.clientCreditSubtracted > 0.0) put("clientCreditSubtracted", effectsReverted.clientCreditSubtracted)
                if (effectsReverted.clientPurchaseCountSubtracted > 0) put("clientPurchaseCountSubtracted", effectsReverted.clientPurchaseCountSubtracted)
                if (effectsReverted.clientTotalSpentSubtracted > 0.0) put("clientTotalSpentSubtracted", effectsReverted.clientTotalSpentSubtracted)
                if (effectsReverted.depositDisposition.isNotBlank()) put("depositDisposition", effectsReverted.depositDisposition)
                if (effectsReverted.depositAmount > 0.0) put("depositAmount", effectsReverted.depositAmount)
                if (effectsReverted.summary.isNotBlank()) put("summary", effectsReverted.summary)
            })
        }
    }

    private fun readEffectsReverted(o: JSONObject?): TrashEffectsReverted? {
        if (o == null) return null
        val stockObj = o.optJSONObject("stockRestored")
        val stockMap = linkedMapOf<String, Int>()
        if (stockObj != null) {
            val keys = stockObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = stockObj.optInt(k, 0)
                if (k.isNotBlank() && v > 0) stockMap[k] = v
            }
        }
        return TrashEffectsReverted(
            stockRestored = stockMap,
            clientId = o.optString("clientId", ""),
            clientCreditSubtracted = o.optDouble("clientCreditSubtracted", 0.0).coerceAtLeast(0.0),
            clientPurchaseCountSubtracted = o.optInt("clientPurchaseCountSubtracted", 0).coerceAtLeast(0),
            clientTotalSpentSubtracted = o.optDouble("clientTotalSpentSubtracted", 0.0).coerceAtLeast(0.0),
            depositDisposition = o.optString("depositDisposition", ""),
            depositAmount = o.optDouble("depositAmount", 0.0).coerceAtLeast(0.0),
            summary = o.optString("summary", "")
        )
    }

    fun hasDeliveredLocalNotification(key: String): Boolean {
        val keys = prefs.getStringSet("delivered_local_notif_keys", emptySet()) ?: emptySet()
        return key in keys
    }

    fun markLocalNotificationDelivered(key: String) {
        val existing = prefs.getStringSet("delivered_local_notif_keys", emptySet())?.toList() ?: emptyList()
        val next = (existing.takeLast(199) + key).distinct().toSet()
        prefs.edit().putStringSet("delivered_local_notif_keys", next).apply()
    }

    fun loadNotifiedSolicitudIds(): Set<String> =
        prefs.getStringSet("notified_solicitud_ids", emptySet())?.toSet() ?: emptySet()

    fun hasNotifiedSolicitud(solicitudId: String): Boolean =
        solicitudId.isNotBlank() && solicitudId in loadNotifiedSolicitudIds()

    fun markSolicitudNotified(solicitudId: String) {
        if (solicitudId.isBlank()) return
        val existing = prefs.getStringSet("notified_solicitud_ids", emptySet())?.toList() ?: emptyList()
        if (solicitudId in existing) return
        val next = (existing.takeLast(499) + solicitudId).distinct().toSet()
        prefs.edit().putStringSet("notified_solicitud_ids", next).apply()
    }

    fun clearLowStockNotificationHistory(storeId: String, productId: String) {
        val prefix = "low_${storeId}_${productId}_"
        val existing = prefs.getStringSet("delivered_local_notif_keys", emptySet()) ?: return
        val filtered = existing.filterNot { it.startsWith(prefix) }.toSet()
        if (filtered.size != existing.size) {
            prefs.edit().putStringSet("delivered_local_notif_keys", filtered).apply()
        }
    }

    private fun dismissedLowStockSessionKey(userEmail: String, storeId: String): String =
        "${userEmail.trim().lowercase().ifBlank { "anon" }}|${storeId.trim()}"

    fun loadDismissedLowStockMap(userEmail: String, storeId: String): Map<String, Int> {
        if (storeId.isBlank()) return emptyMap()
        val raw = prefs.getString("dismissed_low_stock_json", null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val sessionObj = root.optJSONObject(dismissedLowStockSessionKey(userEmail, storeId))
                ?: return emptyMap()
            buildMap {
                val keys = sessionObj.keys()
                while (keys.hasNext()) {
                    val prodId = keys.next()
                    val stockAtDismiss = sessionObj.optInt(prodId, -1)
                    if (prodId.isNotBlank() && stockAtDismiss >= 0) {
                        put(prodId, stockAtDismiss)
                    }
                }
            }
        }.getOrElse { emptyMap() }
    }

    fun dismissLowStockProduct(userEmail: String, storeId: String, productId: String, stock: Int) {
        if (storeId.isBlank() || productId.isBlank() || stock <= 0) return
        dismissAllLowStockProducts(userEmail, storeId, mapOf(productId to stock))
    }

    fun dismissAllLowStockProducts(userEmail: String, storeId: String, items: Map<String, Int>) {
        if (storeId.isBlank() || items.isEmpty()) return
        val sessionKey = dismissedLowStockSessionKey(userEmail, storeId)
        val root = runCatching {
            val raw = prefs.getString("dismissed_low_stock_json", null)
            if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
        }.getOrElse { JSONObject() }

        val sessionObj = root.optJSONObject(sessionKey) ?: JSONObject()
        items.forEach { (prodId, stock) ->
            if (prodId.isNotBlank() && stock > 0) {
                sessionObj.put(prodId, stock)
            }
        }
        // Keep per-session map bounded (max 100 entries) and total sessions bounded (max 15)
        while (sessionObj.length() > 100) {
            val firstKey = sessionObj.keys().next()
            sessionObj.remove(firstKey)
        }
        root.put(sessionKey, sessionObj)
        while (root.length() > 15) {
            val firstSession = root.keys().next()
            if (firstSession == sessionKey) break
            root.remove(firstSession)
        }
        prefs.edit().putString("dismissed_low_stock_json", root.toString()).apply()
    }

    fun clearDismissedLowStockForProduct(userEmail: String, storeId: String, productId: String) {
        if (storeId.isBlank() || productId.isBlank()) return
        val raw = prefs.getString("dismissed_low_stock_json", null) ?: return
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return
        val sessionKey = dismissedLowStockSessionKey(userEmail, storeId)
        val sessionObj = root.optJSONObject(sessionKey) ?: return
        if (!sessionObj.has(productId)) return
        sessionObj.remove(productId)
        if (sessionObj.length() == 0) {
            root.remove(sessionKey)
        } else {
            root.put(sessionKey, sessionObj)
        }
        prefs.edit().putString("dismissed_low_stock_json", root.toString()).apply()
    }

    fun saveLastNotificationSession(email: String, roleName: String, activeStoreId: String, isCloud: Boolean) {
        prefs.edit()
            .putString("last_notif_email", email.trim().lowercase())
            .putString("last_notif_role", roleName)
            .putString("last_notif_store_id", activeStoreId)
            .putBoolean("last_notif_cloud", isCloud)
            .apply()
    }

    fun loadLastNotificationSession(): Triple<String, String, String> {
        val email = prefs.getString("last_notif_email", "").orEmpty()
        val role = prefs.getString("last_notif_role", "").orEmpty()
        val storeId = prefs.getString("last_notif_store_id", "").orEmpty()
        return Triple(email, role, storeId)
    }

    fun isLastNotificationSessionCloud(): Boolean =
        prefs.getBoolean("last_notif_cloud", false)

    fun loadReadTeamNotificationIds(): Set<String> =
        prefs.getStringSet("read_team_notif_ids", emptySet())?.toSet() ?: emptySet()

    fun markTeamNotificationReadLocally(notifId: String) {
        val existing = prefs.getStringSet("read_team_notif_ids", emptySet())?.toList() ?: emptyList()
        val next = (existing.takeLast(199) + notifId).distinct().toSet()
        prefs.edit().putStringSet("read_team_notif_ids", next).apply()
    }

    fun loadSnapshot(): SandboxSnapshot {
        val json = prefs.getString("snapshot_json", null)
        if (json.isNullOrBlank()) {
            return defaultSnapshot()
        }
        return runCatching { decodeSnapshot(json) }.getOrElse { defaultSnapshot() }
    }

    private fun defaultSnapshot() = SandboxSnapshot(
        stores = KazitaSampleData.initialStores(),
        members = KazitaSampleData.initialMembers(),
        products = KazitaSampleData.initialProducts(),
        sales = KazitaSampleData.initialSales(),
        preOrders = KazitaSampleData.initialPreOrders(),
        clients = KazitaSampleData.initialClients(),
        auditLogs = KazitaSampleData.initialAuditLogs(),
        solicitudes = emptyList(),
        inboxNotices = emptyList(),
        announcements = emptyList(),
        storePayments = emptyList(),
        salePayments = emptyList(),
        pendingOfflineSales = emptyList(),
        discountCodes = emptyList()
    )

    fun saveSnapshot(snapshot: SandboxSnapshot) {
        runCatching {
            val encoded = encodeSnapshot(snapshot)
            prefs.edit().putString("snapshot_json", encoded).apply()
        }
    }

    fun savePendingOfflineSales(items: List<PendingOfflineSaleRecord>) {
        runCatching {
            val arr = JSONArray().apply {
                items.forEach { rec ->
                    put(encodePendingOfflineSale(rec))
                }
            }
            prefs.edit().putString("pending_offline_sales_json", arr.toString()).apply()
        }
    }

    fun loadPendingOfflineSales(): List<PendingOfflineSaleRecord> {
        val raw = prefs.getString("pending_offline_sales_json", null) ?: return emptyList()
        return runCatching { decodePendingOfflineSales(JSONArray(raw)) }.getOrElse { emptyList() }
    }

    fun resetToSampleData(): SandboxSnapshot {
        val fresh = defaultSnapshot()
        prefs.edit().clear().commit()
        return fresh
    }

    private fun encodePendingOfflineSale(rec: PendingOfflineSaleRecord): JSONObject =
        JSONObject().apply {
            put("localId", rec.localId)
            put("storeId", rec.storeId)
            put("clientId", rec.clientId)
            put("clientName", rec.clientName)
            put("clientPhone", rec.clientPhone)
            put("paymentMethodRaw", rec.paymentMethodRaw)
            put("paymentStatusRaw", rec.paymentStatusRaw)
            put("amountPaid", rec.amountPaid)
            put("sellerId", rec.sellerId)
            put("sellerEmail", rec.sellerEmail)
            put("sellerName", rec.sellerName)
            put("totalAmount", rec.totalAmount)
            put("sellerProfitEarned", rec.sellerProfitEarned)
            put("discountCode", rec.discountCode)
            put("discountAmount", rec.discountAmount)
            put("promoDiscountAmount", rec.promoDiscountAmount)
            put("promoSummary", rec.promoSummary)
            put("source", rec.source)
            put("sourceRef", rec.sourceRef)
            put("createdAtMs", rec.createdAtMs)
            put("errorMessage", rec.errorMessage)
            put("retryCount", rec.retryCount)
            put("lines", JSONArray().apply {
                rec.lines.forEach { line ->
                    put(JSONObject().apply {
                        put("productId", line.productId)
                        put("productName", line.productName)
                        put("quantity", line.quantity)
                        put("unitPrice", line.unitPrice)
                        put("sellerProfitPerUnit", line.sellerProfitPerUnit)
                    })
                }
            })
        }

    private fun decodePendingOfflineSales(arr: JSONArray): List<PendingOfflineSaleRecord> =
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val linesArr = o.optJSONArray("lines") ?: JSONArray()
            val lines = (0 until linesArr.length()).mapNotNull { li ->
                val lo = linesArr.optJSONObject(li) ?: return@mapNotNull null
                PendingOfflineSaleLine(
                    productId = lo.optString("productId", ""),
                    productName = lo.optString("productName", ""),
                    quantity = lo.optInt("quantity", 1),
                    unitPrice = lo.optDouble("unitPrice", 0.0),
                    sellerProfitPerUnit = lo.optDouble("sellerProfitPerUnit", 0.0)
                )
            }
            PendingOfflineSaleRecord(
                localId = o.optString("localId", ""),
                storeId = o.optString("storeId", ""),
                clientId = o.optString("clientId", ""),
                clientName = o.optString("clientName", ""),
                clientPhone = o.optString("clientPhone", ""),
                paymentMethodRaw = o.optString("paymentMethodRaw", SalePaymentMethod.EFECTIVO.name),
                paymentStatusRaw = o.optString("paymentStatusRaw", SalePaymentStatus.PAGADA.name),
                amountPaid = o.optDouble("amountPaid", 0.0),
                lines = lines,
                sellerId = o.optString("sellerId", ""),
                sellerEmail = o.optString("sellerEmail", ""),
                sellerName = o.optString("sellerName", ""),
                totalAmount = o.optDouble("totalAmount", 0.0),
                sellerProfitEarned = o.optDouble("sellerProfitEarned", 0.0),
                discountCode = o.optString("discountCode", ""),
                discountAmount = o.optDouble("discountAmount", 0.0),
                promoDiscountAmount = o.optDouble("promoDiscountAmount", 0.0),
                promoSummary = o.optString("promoSummary", ""),
                source = o.optString("source", ""),
                sourceRef = o.optString("sourceRef", ""),
                createdAtMs = o.optLong("createdAtMs", 0L),
                errorMessage = o.optString("errorMessage", ""),
                retryCount = o.optInt("retryCount", 0)
            )
        }

    private fun encodeSnapshot(s: SandboxSnapshot): String {
        val root = JSONObject()
        root.put("stores", JSONArray().apply {
            s.stores.forEach { st ->
                put(JSONObject().apply {
                    put("id", st.id)
                    put("name", st.name)
                    put("storeCode", st.storeCode)
                    put("ownerEmail", st.ownerEmail)
                    put("ownerName", st.ownerName)
                    put("ownerUid", st.ownerUid)
                    put("active", st.active)
                    put("publicCatalogEnabled", st.publicCatalogEnabled)
                    put("maxOwners", st.maxOwners)
                    put("maxAdmins", st.maxAdmins)
                    put("maxSellers", st.maxSellers)
                    put("currentOwnersCount", st.currentOwnersCount)
                    put("currentAdminsCount", st.currentAdminsCount)
                    put("currentSellersCount", st.currentSellersCount)
                    put("ownerEmails", JSONArray(st.ownerEmails))
                    put("adminEmails", JSONArray(st.adminEmails))
                    put("sellerEmails", JSONArray(st.sellerEmails))
                    put("memberEmails", JSONArray(st.memberEmails))
                    put("expiresAtMs", st.expiresAtMs)
                    put("expiryNotice5dSentForMs", st.expiryNotice5dSentForMs)
                    put("expiryNotice3dSentForMs", st.expiryNotice3dSentForMs)
                    put("blockedReason", st.blockedReason)
                    put("blockedAtMs", st.blockedAtMs)
                    put("blockMessage", st.blockMessage)
                    put("lastPaymentAtMs", st.lastPaymentAtMs)
                    put("lastPaymentAmount", st.lastPaymentAmount)
                    put("logoPresetId", st.logoPresetId)
                    put("customLogoUri", st.customLogoUri)
                    put("paletteId", st.paletteId)
                    put("primaryColorHex", st.primaryColorHex)
                    put("accentColorHex", st.accentColorHex)
                    put("useLogoColors", st.useLogoColors)
                    put("kazitaBrandHidden", st.kazitaBrandHidden)
                    put("sellersCanRegisterReturns", st.sellersCanRegisterReturns)
                    put("returnWindowDays", st.returnWindowDays)
                    put("createdAtMs", st.createdAtMs)
                    put("updatedAtMs", st.updatedAtMs)
                })
            }
        })
        root.put("members", JSONArray().apply {
            s.members.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("storeId", m.storeId)
                    put("uid", m.uid)
                    put("name", m.name)
                    put("email", m.email)
                    put("roleRaw", m.roleRaw)
                    put("whatsappPhone", m.whatsappPhone)
                    put("showContactInCatalog", m.showContactInCatalog)
                    put("hideProfitInUi", m.hideProfitInUi)
                    put("sellerCode", m.sellerCode)
                    put("catalogCode", m.catalogCode)
                    put("active", m.active)
                    put("enabled", m.enabled)
                    put("todaySalesTotal", m.todaySalesTotal)
                    put("todayFixedProfitTotal", m.todayFixedProfitTotal)
                })
            }
        })
        root.put("products", JSONArray().apply {
            s.products.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("storeId", p.storeId)
                    put("name", p.name)
                    put("category", p.category)
                    put("description", p.description.trim().take(MAX_PRODUCT_DESCRIPTION_CHARS))
                    put("photoUrl", p.photoUrl)
                    put("detectedColors", JSONArray(p.detectedColors))
                    put("stock", p.stock)
                    put("minStock", p.minStock)
                    put("salePrice", p.salePrice)
                    put("unitCost", p.unitCost)
                    put("fixedSellerProfit", p.fixedSellerProfit)
                    put("visible", p.visible)
                    put("allowPreOrderWithoutStock", p.allowPreOrderWithoutStock)
                    put("preOrderDepositAmount", p.preOrderDepositAmount)
                    put("lowStockAlertSent", p.lowStockAlertSent)
                    put("active", p.active)
                    put("updatedAtMs", p.updatedAtMs)
                    put("inStock", !p.isOutOfStock)
                    put("commission", JSONObject().apply {
                        put("type", p.commission.normalizedType())
                        put("value", p.commission.value)
                        put("enabled", p.commission.enabled)
                    })
                    p.offer?.let { off ->
                        put("offer", JSONObject().apply {
                            put("type", off.offerType().name)
                            put("value", off.value)
                            put("endsAtMs", off.endsAtMs)
                            put("label", off.label)
                        })
                    }
                    put("importId", p.importId)
                    writeTrashFields(this, p.deleted, p.deletedAtMs, p.deletedBy, p.effectsReverted, p.effectsSummary)
                })
            }
        })
        root.put("sales", JSONArray().apply {
            s.sales.forEach { sa ->
                put(JSONObject().apply {
                    put("id", sa.id)
                    put("storeId", sa.storeId)
                    put("sellerId", sa.sellerId)
                    put("sellerEmail", sa.sellerEmail)
                    put("sellerName", sa.sellerName)
                    put("itemsSummary", sa.itemsSummary)
                    put("lineItems", JSONArray().apply {
                        sa.lineItems.forEach { li ->
                            put(JSONObject().apply {
                                put("productId", li.productId)
                                put("productName", li.productName)
                                put("quantity", li.quantity)
                                put("unitPrice", li.unitPrice)
                                put("subtotal", li.subtotal)
                                if (li.promoId.isNotBlank()) put("promoId", li.promoId)
                                if (li.promoDiscount > 0.0) put("promoDiscount", li.promoDiscount)
                                if (li.returnedQuantity > 0) put("returnedQuantity", li.returnedQuantity)
                                if (li.commissionAmount > 0.0) put("commissionAmount", li.commissionAmount)
                                if (kotlin.math.abs(li.lineAdjustment) >= 0.01) put("lineAdjustment", li.lineAdjustment)
                            })
                        }
                    })
                    put("totalAmount", sa.totalAmount)
                    put("paymentMethodRaw", sa.paymentMethodRaw)
                    put("paymentStatusRaw", sa.paymentStatusRaw)
                    put("amountPaid", sa.amountPaid)
                    put("balancePending", sa.balancePending)
                    put("clientId", sa.clientId)
                    put("clientName", sa.clientName)
                    put("clientPhone", sa.clientPhone)
                    put("sellerProfitEarned", sa.sellerProfitEarned)
                    put("discountCode", sa.discountCode)
                    put("discountAmount", sa.discountAmount)
                    put("promoDiscountAmount", sa.promoDiscountAmount)
                    put("promoSummary", sa.promoSummary)
                    put("source", sa.source)
                    put("sourceRef", sa.sourceRef)
                    put("returnedTotal", sa.returnedTotal)
                    put("returnStatusRaw", sa.returnStatusRaw)
                    put("commissionTotal", sa.commissionTotal)
                    put("hasCommissionSnapshot", sa.hasCommissionSnapshot)
                    put("commissionPayoutId", sa.commissionPayoutId)
                    put("commissionPaidAtMs", sa.commissionPaidAtMs)
                    put("createdAtMs", sa.createdAtMs)
                    put("updatedAtMs", sa.updatedAtMs)
                    writeTrashFields(this, sa.deleted, sa.deletedAtMs, sa.deletedBy, sa.effectsReverted, sa.effectsSummary)
                    if (sa.giftCardCode.isNotBlank()) put("giftCardCode", sa.giftCardCode)
                    if (sa.giftCardAppliedAmount > 0.0) put("giftCardAppliedAmount", sa.giftCardAppliedAmount)
                    if (sa.paymentMethodId.isNotBlank()) put("paymentMethodId", sa.paymentMethodId)
                    if (sa.paymentMethodLabel.isNotBlank()) put("paymentMethodLabel", sa.paymentMethodLabel)
                    if (kotlin.math.abs(sa.paymentAdjustment) >= 0.01) put("paymentAdjustment", sa.paymentAdjustment)
                    sa.installmentPlan?.let { plan ->
                        put("installmentPlan", JSONObject().apply {
                            put("count", plan.count)
                            put("frequencyRaw", plan.frequency.name)
                            put("downPayment", plan.downPayment)
                            put("surchargeAmount", plan.surchargeAmount)
                            put("firstDueAtMs", plan.firstDueAtMs)
                            put("createdAtMs", plan.createdAtMs)
                            put("createdBy", plan.createdBy)
                            put("items", JSONArray().apply {
                                plan.items.forEach { itItem ->
                                    put(JSONObject().apply {
                                        put("number", itItem.number)
                                        put("dueAtMs", itItem.dueAtMs)
                                        put("amount", itItem.amount)
                                    })
                                }
                            })
                        })
                    }
                })
            }
        })
        root.put("preOrders", JSONArray().apply {
            s.preOrders.forEach { po ->
                put(JSONObject().apply {
                    put("id", po.id)
                    put("storeId", po.storeId)
                    put("productId", po.productId)
                    put("productName", po.productName)
                    put("quantity", po.quantity)
                    put("unitPrice", po.unitPrice)
                    put("fixedSellerProfitPerUnit", po.fixedSellerProfitPerUnit)
                    put("customerName", po.customerName)
                    put("customerPhone", po.customerPhone)
                    put("depositAmount", po.depositAmount)
                    put("totalOrderAmount", po.totalOrderAmount)
                    put("vendedorId", po.vendedorId)
                    put("sellerId", po.sellerId)
                    put("sellerCode", po.sellerCode)
                    put("sellerEmail", po.sellerEmail)
                    put("sellerName", po.sellerName)
                    put("sellerWhatsapp", po.sellerWhatsapp)
                    put("statusRaw", po.statusRaw)
                    put("sourceRaw", po.sourceRaw)
                    put("source", po.source)
                    put("sourceRef", po.sourceRef)
                    put("reassignedBy", po.reassignedBy)
                    put("reassignedAtMs", po.reassignedAtMs)
                    put("notes", po.notes)
                    put("createdAtMs", po.createdAtMs)
                    put("updatedAtMs", po.updatedAtMs)
                    writeTrashFields(this, po.deleted, po.deletedAtMs, po.deletedBy, po.effectsReverted, po.effectsSummary)
                })
            }
        })
        root.put("clients", JSONArray().apply {
            s.clients.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("storeId", c.storeId)
                    put("createdBy", c.createdBy)
                    put("vendedorId", c.vendedorId)
                    put("sellerId", c.sellerId)
                    put("sellerEmail", c.sellerEmail)
                    put("sellerName", c.sellerName)
                    put("name", c.name)
                    put("contact", c.contact)
                    put("notes", c.notes)
                    put("preOrderCount", c.preOrderCount)
                    put("creditBalance", c.creditBalance)
                    put("storeCreditBalance", c.storeCreditBalance)
                    put("lastOrderAtMs", c.lastOrderAtMs)
                    put("lastPurchaseAtMs", c.lastPurchaseAtMs)
                    put("purchaseCount", c.purchaseCount)
                    put("totalSpent", c.totalSpent)
                    put("lastProductName", c.lastProductName)
                    put("lastContactedAtMs", c.lastContactedAtMs)
                    put("reassignedBy", c.reassignedBy)
                    put("reassignedAtMs", c.reassignedAtMs)
                    put("createdAtMs", c.createdAtMs)
                    put("updatedAtMs", c.updatedAtMs)
                    writeTrashFields(this, c.deleted, c.deletedAtMs, c.deletedBy, c.effectsReverted, c.effectsSummary)
                })
            }
        })
        root.put("auditLogs", JSONArray().apply {
            s.auditLogs.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("storeId", a.storeId)
                    put("actorUid", a.actorUid)
                    put("actorEmail", a.actorEmail)
                    put("actorRole", a.actorRole)
                    put("actionType", a.actionType)
                    put("targetId", a.targetId)
                    put("summary", a.summary)
                    put("createdAtMs", a.createdAtMs)
                })
            }
        })
        root.put("solicitudes", JSONArray().apply {
            s.solicitudes.forEach { sol ->
                put(JSONObject().apply {
                    put("id", sol.id)
                    put("correo", sol.correo)
                    put("nombre", sol.nombre)
                    put("uid", sol.uid)
                    put("codigoTienda", sol.codigoTienda)
                    put("targetStoreId", sol.targetStoreId)
                    put("targetOwnerEmails", JSONArray(sol.targetOwnerEmails))
                    put("estado", sol.estado)
                    put("assignedStoreId", sol.assignedStoreId)
                    put("motivoRechazo", sol.motivoRechazo)
                    put("fechaMs", sol.fechaMs)
                })
            }
        })
        root.put("inboxNotices", JSONArray().apply {
            s.inboxNotices.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("type", n.type)
                    put("title", n.title)
                    put("body", n.body)
                    put("relatedId", n.relatedId)
                    put("relatedEmail", n.relatedEmail)
                    put("read", n.read)
                    put("createdAtMs", n.createdAtMs)
                })
            }
        })
        root.put("announcements", JSONArray().apply {
            s.announcements.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("active", a.active)
                    put("levelRaw", a.levelRaw)
                    put("targetScope", a.targetScope)
                    put("targetStoreId", a.targetStoreId)
                    put("recommendedVersionName", a.recommendedVersionName)
                    put("recommendedVersionCode", a.recommendedVersionCode)
                    put("minimumVersionName", a.minimumVersionName)
                    put("minimumVersionCode", a.minimumVersionCode)
                    put("title", a.title)
                    put("message", a.message)
                    put("downloadUrl", a.downloadUrl)
                    put("publishedAtMs", a.publishedAtMs)
                })
            }
        })
        root.put("storePayments", JSONArray().apply {
            s.storePayments.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("storeId", p.storeId)
                    put("amount", p.amount)
                    put("paidAtMs", p.paidAtMs)
                    put("days", p.days)
                    put("newExpiresAtMs", p.newExpiresAtMs)
                    put("note", p.note)
                    put("recordedByUid", p.recordedByUid)
                    put("recordedByEmail", p.recordedByEmail)
                    put("receiptNumber", p.receiptNumber)
                    put("storeName", p.storeName)
                    put("ownerName", p.ownerName)
                    put("concept", p.concept)
                    put("periodStartMs", p.periodStartMs)
                    put("periodEndMs", p.periodEndMs)
                    put("paymentMethod", p.paymentMethod)
                    put("issuerName", p.issuerName)
                    put("issuerContact", p.issuerContact)
                    put("kazitaBrandHidden", p.kazitaBrandHidden)
                })
            }
        })
        root.put("salePayments", JSONArray().apply {
            s.salePayments.forEach { sp ->
                put(JSONObject().apply {
                    put("id", sp.id)
                    put("storeId", sp.storeId)
                    put("saleId", sp.saleId)
                    put("clientId", sp.clientId)
                    put("saleSellerEmail", sp.saleSellerEmail)
                    put("entryType", sp.entryType)
                    put("amount", sp.amount)
                    put("paymentMethodRaw", sp.paymentMethodRaw)
                    put("note", sp.note)
                    put("voidedPaymentId", sp.voidedPaymentId)
                    put("recordedByUid", sp.recordedByUid)
                    put("recordedByEmail", sp.recordedByEmail)
                    put("recordedByName", sp.recordedByName)
                    put("createdAtMs", sp.createdAtMs)
                })
            }
        })
        root.put("pendingOfflineSales", JSONArray().apply {
            s.pendingOfflineSales.forEach { po -> put(encodePendingOfflineSale(po)) }
        })
        root.put("discountCodes", JSONArray().apply {
            s.discountCodes.forEach { dc ->
                put(JSONObject().apply {
                    put("code", dc.code)
                    put("storeId", dc.storeId)
                    put("typeRaw", dc.typeRaw)
                    put("value", dc.value)
                    put("active", dc.active)
                    put("startsAtMs", dc.startsAtMs)
                    put("endsAtMs", dc.endsAtMs)
                    put("maxUses", dc.maxUses)
                    put("usedCount", dc.usedCount)
                    put("minPurchase", dc.minPurchase)
                    put("scopeRaw", dc.scopeRaw)
                    put("productIds", JSONArray(dc.productIds))
                    put("allowStacking", dc.allowStacking)
                    put("createdAtMs", dc.createdAtMs)
                    put("updatedAtMs", dc.updatedAtMs)
                    writeTrashFields(this, dc.deleted, dc.deletedAtMs, dc.deletedBy, dc.effectsReverted, dc.effectsSummary)
                })
            }
        })
        root.put("promotions", JSONArray().apply {
            s.promotions.forEach { pr ->
                put(JSONObject().apply {
                    put("id", pr.id)
                    put("storeId", pr.storeId)
                    put("name", pr.name)
                    put("typeRaw", pr.typeRaw)
                    put("scopeRaw", pr.scopeRaw)
                    put("productIds", JSONArray(pr.productIds))
                    put("category", pr.category)
                    put("comboItems", JSONArray().apply {
                        pr.comboItems.forEach { ci ->
                            put(JSONObject().apply {
                                put("productId", ci.productId)
                                put("quantity", ci.quantity)
                                put("productName", ci.productName)
                            })
                        }
                    })
                    put("buyQuantity", pr.buyQuantity)
                    put("payQuantity", pr.payQuantity)
                    put("fixedPrice", pr.fixedPrice)
                    put("secondUnitDiscountPercent", pr.secondUnitDiscountPercent)
                    put("active", pr.active)
                    put("startsAtMs", pr.startsAtMs)
                    put("endsAtMs", pr.endsAtMs)
                    put("maxUses", pr.maxUses)
                    put("usedCount", pr.usedCount)
                    put("allowDiscountCode", pr.allowDiscountCode)
                    put("createdAtMs", pr.createdAtMs)
                    put("updatedAtMs", pr.updatedAtMs)
                    writeTrashFields(this, pr.deleted, pr.deletedAtMs, pr.deletedBy, pr.effectsReverted, pr.effectsSummary)
                })
            }
        })
        root.put("expenses", JSONArray().apply {
            s.expenses.forEach { ex ->
                put(JSONObject().apply {
                    put("id", ex.id)
                    put("storeId", ex.storeId)
                    put("amount", ex.amount)
                    put("categoryRaw", ex.categoryRaw)
                    put("paymentMethodRaw", ex.paymentMethodRaw)
                    put("expenseDateMs", ex.expenseDateMs)
                    put("note", ex.note)
                    put("recordedByUid", ex.recordedByUid)
                    put("recordedByEmail", ex.recordedByEmail)
                    put("recordedByName", ex.recordedByName)
                    put("createdAtMs", ex.createdAtMs)
                    put("updatedAtMs", ex.updatedAtMs)
                    writeTrashFields(this, ex.deleted, ex.deletedAtMs, ex.deletedBy, ex.effectsReverted, ex.effectsSummary)
                })
            }
        })
        root.put("cashMovements", JSONArray().apply {
            s.cashMovements.forEach { cm ->
                put(JSONObject().apply {
                    put("id", cm.id)
                    put("storeId", cm.storeId)
                    put("sessionId", cm.sessionId)
                    put("typeRaw", cm.typeRaw)
                    put("amount", cm.amount)
                    put("note", cm.note)
                    put("recordedByUid", cm.recordedByUid)
                    put("recordedByEmail", cm.recordedByEmail)
                    put("recordedByName", cm.recordedByName)
                    put("createdAtMs", cm.createdAtMs)
                })
            }
        })
        root.put("cashSessions", JSONArray().apply {
            s.cashSessions.forEach { cs ->
                put(JSONObject().apply {
                    put("id", cs.id)
                    put("storeId", cs.storeId)
                    put("statusRaw", cs.statusRaw)
                    put("openingCash", cs.openingCash)
                    put("closingCountedCash", cs.closingCountedCash)
                    put("expectedCashAtClose", cs.expectedCashAtClose)
                    put("cashDifference", cs.cashDifference)
                    put("discrepancyNote", cs.discrepancyNote)
                    put("openedByUid", cs.openedByUid)
                    put("openedByEmail", cs.openedByEmail)
                    put("openedByName", cs.openedByName)
                    put("closedByUid", cs.closedByUid)
                    put("closedByEmail", cs.closedByEmail)
                    put("closedByName", cs.closedByName)
                    put("openedAtMs", cs.openedAtMs)
                    put("closedAtMs", cs.closedAtMs)
                    put("updatedAtMs", cs.updatedAtMs)
                })
            }
        })
        root.put("returns", JSONArray().apply {
            s.returns.forEach { ret ->
                put(JSONObject().apply {
                    put("id", ret.id)
                    put("storeId", ret.storeId)
                    put("saleId", ret.saleId)
                    put("saleReceiptCode", ret.saleReceiptCode)
                    put("sellerId", ret.sellerId)
                    put("sellerEmail", ret.sellerEmail)
                    put("sellerName", ret.sellerName)
                    put("clientId", ret.clientId)
                    put("clientName", ret.clientName)
                    put("clientPhone", ret.clientPhone)
                    put("lines", JSONArray().apply {
                        ret.lines.forEach { rl ->
                            put(JSONObject().apply {
                                put("lineIndex", rl.lineIndex)
                                put("productId", rl.productId)
                                put("productName", rl.productName)
                                put("quantity", rl.quantity)
                                put("unitPricePaid", rl.unitPricePaid)
                                put("paidSubtotal", rl.paidSubtotal)
                                put("commissionReversed", rl.commissionReversed)
                                put("returnToStock", rl.returnToStock)
                            })
                        }
                    })
                    put("exchangeLines", JSONArray().apply {
                        ret.exchangeLines.forEach { el ->
                            put(JSONObject().apply {
                                put("productId", el.productId)
                                put("productName", el.productName)
                                put("quantity", el.quantity)
                                put("unitPrice", el.unitPrice)
                                put("subtotal", el.subtotal)
                            })
                        }
                    })
                    put("totalReturnedAmount", ret.totalReturnedAmount)
                    put("exchangeTotalAmount", ret.exchangeTotalAmount)
                    put("netDifference", ret.netDifference)
                    put("receivableReductionAmount", ret.receivableReductionAmount)
                    put("storeCreditGranted", ret.storeCreditGranted)
                    put("cashRefundAmount", ret.cashRefundAmount)
                    put("customerChargeAmount", ret.customerChargeAmount)
                    put("resolutionRaw", ret.resolutionRaw)
                    put("paymentMethodRaw", ret.paymentMethodRaw)
                    put("reasonRaw", ret.reasonRaw)
                    put("reasonNote", ret.reasonNote)
                    put("returnToStock", ret.returnToStock)
                    put("commissionReversed", ret.commissionReversed)
                    put("commissionPayoutId", ret.commissionPayoutId)
                    put("commissionPaidAtMs", ret.commissionPaidAtMs)
                    put("exceededReturnWindow", ret.exceededReturnWindow)
                    put("recordedByUid", ret.recordedByUid)
                    put("recordedByEmail", ret.recordedByEmail)
                    put("recordedByName", ret.recordedByName)
                    put("createdAtMs", ret.createdAtMs)
                })
            }
        })
        root.put("commissionPayouts", JSONArray().apply {
            s.commissionPayouts.forEach { cp ->
                put(JSONObject().apply {
                    put("id", cp.id)
                    put("storeId", cp.storeId)
                    put("sellerId", cp.sellerId)
                    put("sellerEmail", cp.sellerEmail)
                    put("sellerName", cp.sellerName)
                    put("periodStartMs", cp.periodStartMs)
                    put("periodEndMs", cp.periodEndMs)
                    put("periodLabel", cp.periodLabel)
                    put("saleIds", JSONArray(cp.saleIds))
                    put("returnIds", JSONArray(cp.returnIds))
                    put("grossCommission", cp.grossCommission)
                    put("returnsDeduction", cp.returnsDeduction)
                    put("netAmount", cp.netAmount)
                    put("paymentMethodRaw", cp.paymentMethodRaw)
                    put("note", cp.note)
                    put("paidAtMs", cp.paidAtMs)
                    put("recordedByUid", cp.recordedByUid)
                    put("recordedByEmail", cp.recordedByEmail)
                    put("recordedByName", cp.recordedByName)
                    put("createdAtMs", cp.createdAtMs)
                })
            }
        })
        return root.toString()
    }

    private fun readStringList(arr: JSONArray?): List<String> =
        if (arr == null) emptyList() else (0 until arr.length()).map { arr.getString(it) }

    private fun decodeSnapshot(raw: String): SandboxSnapshot {
        val root = JSONObject(raw)
        val storesArr = root.getJSONArray("stores")
        val stores = (0 until storesArr.length()).map { i ->
            val o = storesArr.getJSONObject(i)
            val ownerEmail = o.getString("ownerEmail")
            val ownerEmails = readStringList(o.optJSONArray("ownerEmails")).ifEmpty { listOf(ownerEmail) }
            StoreSummary(
                id = o.getString("id"),
                name = o.getString("name"),
                storeCode = o.optString("storeCode", ""),
                ownerEmail = ownerEmail,
                ownerName = com.example.data.model.sanitizeMemberDisplayName(o.optString("ownerName", "")),
                ownerUid = o.optString("ownerUid", ""),
                active = o.optBoolean("active", true),
                publicCatalogEnabled = o.optBoolean("publicCatalogEnabled", true),
                maxOwners = o.optInt("maxOwners", 2),
                maxAdmins = o.optInt("maxAdmins", 2),
                maxSellers = o.optInt("maxSellers", 5),
                currentOwnersCount = o.optInt("currentOwnersCount", ownerEmails.size),
                currentAdminsCount = o.optInt("currentAdminsCount", 0),
                currentSellersCount = o.optInt("currentSellersCount", 0),
                ownerEmails = ownerEmails,
                adminEmails = readStringList(o.optJSONArray("adminEmails")),
                sellerEmails = readStringList(o.optJSONArray("sellerEmails")),
                memberEmails = readStringList(o.optJSONArray("memberEmails")),
                expiresAtMs = o.optLong("expiresAtMs", 0L),
                expiryNotice5dSentForMs = o.optLong("expiryNotice5dSentForMs", 0L),
                expiryNotice3dSentForMs = o.optLong("expiryNotice3dSentForMs", 0L),
                blockedReason = o.optString("blockedReason", ""),
                blockedAtMs = o.optLong("blockedAtMs", 0L),
                blockMessage = o.optString("blockMessage", ""),
                lastPaymentAtMs = o.optLong("lastPaymentAtMs", 0L),
                lastPaymentAmount = o.optDouble("lastPaymentAmount", 0.0),
                logoPresetId = o.optString("logoPresetId", "kazita_default"),
                customLogoUri = o.optString("customLogoUri", ""),
                paletteId = o.optString("paletteId", "modelo_5"),
                primaryColorHex = o.optLong("primaryColorHex", 0xFF064E3B),
                accentColorHex = o.optLong("accentColorHex", 0xFFF97316),
                useLogoColors = o.optBoolean("useLogoColors", false),
                kazitaBrandHidden = o.optBoolean("kazitaBrandHidden", false),
                sellersCanRegisterReturns = o.optBoolean("sellersCanRegisterReturns", false),
                returnWindowDays = o.optInt("returnWindowDays", 30).coerceIn(1, 365),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }

        val membersArr = root.getJSONArray("members")
        val members = (0 until membersArr.length()).map { i ->
            val o = membersArr.getJSONObject(i)
            StoreMember(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                uid = o.optString("uid", ""),
                name = com.example.data.model.sanitizeMemberDisplayName(o.getString("name")),
                email = o.optString("email", ""),
                roleRaw = o.optString("roleRaw", "SELLER"),
                whatsappPhone = o.optString("whatsappPhone", ""),
                showContactInCatalog = o.optBoolean("showContactInCatalog", false),
                hideProfitInUi = o.optBoolean("hideProfitInUi", false),
                sellerCode = o.optString("sellerCode", ""),
                catalogCode = o.optString("catalogCode", ""),
                active = o.optBoolean("active", true),
                enabled = o.optBoolean("enabled", true),
                todaySalesTotal = o.optDouble("todaySalesTotal", 0.0),
                todayFixedProfitTotal = o.optDouble("todayFixedProfitTotal", 0.0)
            )
        }

        val productsArr = root.getJSONArray("products")
        val products = (0 until productsArr.length()).map { i ->
            val o = productsArr.getJSONObject(i)
            val fixedProfit = o.optDouble("fixedSellerProfit", 0.0)
            val commObj = o.optJSONObject("commission")
            val commission = if (commObj != null) {
                com.example.data.model.SellerCommission(
                    type = commObj.optString("type", "FIXED"),
                    value = commObj.optDouble("value", 0.0),
                    enabled = commObj.optBoolean("enabled", false)
                )
            } else if (fixedProfit > 0.0) {
                com.example.data.model.SellerCommission(type = "FIXED", value = fixedProfit, enabled = true)
            } else {
                com.example.data.model.SellerCommission()
            }
            val loadedStock = o.optInt("stock", 0)
            val offerObj = o.optJSONObject("offer")
            val parsedOffer = if (offerObj != null) {
                ProductOffer(
                    type = offerObj.optString("type", ProductOfferType.PERCENT.name),
                    value = offerObj.optDouble("value", 0.0),
                    endsAtMs = offerObj.optLong("endsAtMs", 0L),
                    label = offerObj.optString("label", "")
                )
            } else null
            KazitaProduct(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                name = o.getString("name"),
                category = o.optString("category", "General"),
                description = o.optString("description", "").trim().take(MAX_PRODUCT_DESCRIPTION_CHARS),
                photoUrl = o.optString("photoUrl", ""),
                detectedColors = readStringList(o.optJSONArray("detectedColors")),
                stock = loadedStock,
                minStock = o.optInt("minStock", 3),
                salePrice = o.optDouble("salePrice", 0.0),
                unitCost = o.optDouble("unitCost", 0.0),
                fixedSellerProfit = fixedProfit,
                visible = o.optBoolean("visible", true),
                allowPreOrderWithoutStock = o.optBoolean("allowPreOrderWithoutStock", false),
                preOrderDepositAmount = o.optDouble("preOrderDepositAmount", 0.0),
                lowStockAlertSent = o.optBoolean("lowStockAlertSent", false),
                active = o.optBoolean("active", true),
                updatedAtMs = o.optLong("updatedAtMs", 0L),
                inStock = o.optBoolean("inStock", loadedStock > 0),
                commission = commission,
                offer = parsedOffer,
                importId = o.optString("importId", ""),
                deleted = o.optBoolean("deleted", false),
                deletedAtMs = o.optLong("deletedAtMs", 0L),
                deletedBy = o.optString("deletedBy", ""),
                effectsReverted = readEffectsReverted(o.optJSONObject("effectsReverted")),
                effectsSummary = o.optString("effectsSummary", "")
            )
        }

        val salesArr = root.getJSONArray("sales")
        val sales = (0 until salesArr.length()).map { i ->
            val o = salesArr.getJSONObject(i)
            val totalAmt = o.optDouble("totalAmount", 0.0)
            val hasStatus = o.has("paymentStatusRaw")
            val amountPaid = if (hasStatus) o.optDouble("amountPaid", totalAmt) else totalAmt
            val balancePending = if (hasStatus) o.optDouble("balancePending", 0.0) else 0.0
            val linesArr = o.optJSONArray("lineItems") ?: JSONArray()
            val lines = (0 until linesArr.length()).mapNotNull { li ->
                val lo = linesArr.optJSONObject(li) ?: return@mapNotNull null
                SaleReceiptLine(
                    productId = lo.optString("productId", ""),
                    productName = lo.optString("productName", ""),
                    quantity = lo.optInt("quantity", 1),
                    unitPrice = lo.optDouble("unitPrice", 0.0),
                    subtotal = lo.optDouble("subtotal", 0.0),
                    promoId = lo.optString("promoId", ""),
                    promoDiscount = lo.optDouble("promoDiscount", 0.0),
                    returnedQuantity = lo.optInt("returnedQuantity", 0),
                    commissionAmount = lo.optDouble("commissionAmount", 0.0),
                    lineAdjustment = lo.optDouble("lineAdjustment", 0.0)
                )
            }
            val createdMs = o.optLong("createdAtMs", 0L)
            KazitaSale(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                sellerId = o.optString("sellerId", ""),
                sellerEmail = o.optString("sellerEmail", ""),
                sellerName = com.example.data.model.sanitizeMemberDisplayName(o.optString("sellerName", "")),
                itemsSummary = o.optString("itemsSummary", ""),
                lineItems = lines,
                totalAmount = totalAmt,
                paymentMethodRaw = o.optString("paymentMethodRaw", SalePaymentMethod.EFECTIVO.name),
                paymentStatusRaw = o.optString("paymentStatusRaw", SalePaymentStatus.PAGADA.name),
                amountPaid = amountPaid,
                balancePending = balancePending,
                clientId = o.optString("clientId", ""),
                clientName = o.optString("clientName", ""),
                clientPhone = o.optString("clientPhone", ""),
                sellerProfitEarned = o.optDouble("sellerProfitEarned", 0.0),
                discountCode = o.optString("discountCode", ""),
                discountAmount = o.optDouble("discountAmount", 0.0),
                promoDiscountAmount = o.optDouble("promoDiscountAmount", 0.0),
                promoSummary = o.optString("promoSummary", ""),
                source = o.optString("source", ""),
                sourceRef = o.optString("sourceRef", ""),
                returnedTotal = o.optDouble("returnedTotal", 0.0),
                returnStatusRaw = o.optString("returnStatusRaw", KazitaReturnStatus.NINGUNA.name),
                commissionTotal = o.optDouble("commissionTotal", 0.0),
                hasCommissionSnapshot = o.optBoolean("hasCommissionSnapshot", false),
                commissionPayoutId = o.optString("commissionPayoutId", ""),
                commissionPaidAtMs = o.optLong("commissionPaidAtMs", 0L),
                createdAtMs = createdMs,
                updatedAtMs = o.optLong("updatedAtMs", createdMs),
                deleted = o.optBoolean("deleted", false),
                deletedAtMs = o.optLong("deletedAtMs", 0L),
                deletedBy = o.optString("deletedBy", ""),
                effectsReverted = readEffectsReverted(o.optJSONObject("effectsReverted")),
                effectsSummary = o.optString("effectsSummary", ""),
                installmentPlan = o.optJSONObject("installmentPlan")?.let { po ->
                    val arr = po.optJSONArray("items") ?: JSONArray()
                    val items = (0 until arr.length()).mapNotNull { idx ->
                        val io = arr.optJSONObject(idx) ?: return@mapNotNull null
                        com.example.data.model.InstallmentItem(
                            number = io.optInt("number", idx + 1),
                            dueAtMs = io.optLong("dueAtMs", 0L),
                            amount = io.optDouble("amount", 0.0)
                        )
                    }
                    if (items.isEmpty()) null else com.example.data.model.InstallmentPlan(
                        count = po.optInt("count", items.size),
                        frequencyRaw = po.optString("frequencyRaw", com.example.data.model.InstallmentFrequency.MONTHLY.name),
                        downPayment = po.optDouble("downPayment", 0.0),
                        surchargeAmount = po.optDouble("surchargeAmount", 0.0),
                        firstDueAtMs = po.optLong("firstDueAtMs", items.first().dueAtMs),
                        items = items,
                        createdAtMs = po.optLong("createdAtMs", 0L),
                        createdBy = po.optString("createdBy", "")
                    )
                },
                giftCardCode = o.optString("giftCardCode", ""),
                giftCardAppliedAmount = o.optDouble("giftCardAppliedAmount", 0.0),
                paymentMethodId = o.optString("paymentMethodId", ""),
                paymentMethodLabel = o.optString("paymentMethodLabel", ""),
                paymentAdjustment = o.optDouble("paymentAdjustment", 0.0)
            )
        }

        val poArr = root.getJSONArray("preOrders")
        val preOrders = (0 until poArr.length()).map { i ->
            val o = poArr.getJSONObject(i)
            KazitaPreOrder(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                productId = o.optString("productId", ""),
                productName = o.optString("productName", ""),
                quantity = o.optInt("quantity", 1),
                unitPrice = o.optDouble("unitPrice", 0.0),
                fixedSellerProfitPerUnit = o.optDouble("fixedSellerProfitPerUnit", 0.0),
                customerName = o.optString("customerName", ""),
                customerPhone = o.optString("customerPhone", ""),
                depositAmount = o.optDouble("depositAmount", 0.0),
                totalOrderAmount = o.optDouble("totalOrderAmount", 0.0),
                vendedorId = o.optString("vendedorId", ""),
                sellerId = o.optString("sellerId", ""),
                sellerCode = o.optString("sellerCode", ""),
                sellerEmail = o.optString("sellerEmail", ""),
                sellerName = o.optString("sellerName", ""),
                sellerWhatsapp = o.optString("sellerWhatsapp", ""),
                statusRaw = o.optString("statusRaw", "PENDIENTE_SENA"),
                sourceRaw = o.optString("sourceRaw", "APP"),
                source = o.optString("source", ""),
                sourceRef = o.optString("sourceRef", ""),
                reassignedBy = o.optString("reassignedBy", ""),
                reassignedAtMs = o.optLong("reassignedAtMs", 0L),
                notes = o.optString("notes", ""),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L),
                deleted = o.optBoolean("deleted", false),
                deletedAtMs = o.optLong("deletedAtMs", 0L),
                deletedBy = o.optString("deletedBy", ""),
                effectsReverted = readEffectsReverted(o.optJSONObject("effectsReverted")),
                effectsSummary = o.optString("effectsSummary", "")
            )
        }

        val clientsArr = root.optJSONArray("clients") ?: JSONArray()
        val clients = (0 until clientsArr.length()).map { i ->
            val o = clientsArr.getJSONObject(i)
            StoreClient(
                id = o.getString("id"),
                storeId = o.optString("storeId", ""),
                createdBy = o.optString("createdBy", "").ifBlank { o.optString("vendedorId", "") },
                vendedorId = o.optString("vendedorId", ""),
                sellerId = o.optString("sellerId", ""),
                sellerEmail = o.optString("sellerEmail", ""),
                sellerName = o.optString("sellerName", ""),
                name = o.optString("name", ""),
                contact = o.optString("contact", ""),
                notes = o.optString("notes", ""),
                preOrderCount = o.optInt("preOrderCount", 0),
                creditBalance = o.optDouble("creditBalance", 0.0),
                storeCreditBalance = o.optDouble("storeCreditBalance", 0.0),
                lastOrderAtMs = o.optLong("lastOrderAtMs", 0L),
                lastPurchaseAtMs = o.optLong("lastPurchaseAtMs", 0L),
                purchaseCount = o.optInt("purchaseCount", 0),
                totalSpent = o.optDouble("totalSpent", 0.0),
                lastProductName = o.optString("lastProductName", ""),
                lastContactedAtMs = o.optLong("lastContactedAtMs", 0L),
                reassignedBy = o.optString("reassignedBy", ""),
                reassignedAtMs = o.optLong("reassignedAtMs", 0L),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L),
                deleted = o.optBoolean("deleted", false),
                deletedAtMs = o.optLong("deletedAtMs", 0L),
                deletedBy = o.optString("deletedBy", ""),
                effectsReverted = readEffectsReverted(o.optJSONObject("effectsReverted")),
                effectsSummary = o.optString("effectsSummary", "")
            )
        }

        val auditArr = root.optJSONArray("auditLogs") ?: JSONArray()
        val auditLogs = (0 until auditArr.length()).map { i ->
            val o = auditArr.getJSONObject(i)
            AuditLogEntry(
                id = o.getString("id"),
                storeId = o.optString("storeId", ""),
                actorUid = o.optString("actorUid", ""),
                actorEmail = o.optString("actorEmail", ""),
                actorRole = o.optString("actorRole", ""),
                actionType = o.optString("actionType", ""),
                targetId = o.optString("targetId", ""),
                summary = o.optString("summary", ""),
                createdAtMs = o.optLong("createdAtMs", 0L)
            )
        }

        val solArr = root.optJSONArray("solicitudes") ?: JSONArray()
        val solicitudes = (0 until solArr.length()).map { i ->
            val o = solArr.getJSONObject(i)
            AccessSolicitud(
                id = o.getString("id"),
                correo = o.optString("correo", ""),
                nombre = o.optString("nombre", ""),
                uid = o.optString("uid", ""),
                codigoTienda = o.optString("codigoTienda", ""),
                targetStoreId = o.optString("targetStoreId", ""),
                targetOwnerEmails = readStringList(o.optJSONArray("targetOwnerEmails")),
                estado = o.optString("estado", "pendiente"),
                assignedStoreId = o.optString("assignedStoreId", ""),
                motivoRechazo = o.optString("motivoRechazo", ""),
                fechaMs = o.optLong("fechaMs", 0L)
            )
        }

        val inboxArr = root.optJSONArray("inboxNotices") ?: JSONArray()
        val inbox = (0 until inboxArr.length()).map { i ->
            val o = inboxArr.getJSONObject(i)
            SuperuserInboxNotice(
                id = o.getString("id"),
                type = o.optString("type", "NEW_REQUEST"),
                title = o.optString("title", ""),
                body = o.optString("body", ""),
                relatedId = o.optString("relatedId", ""),
                relatedEmail = o.optString("relatedEmail", ""),
                read = o.optBoolean("read", false),
                createdAtMs = o.optLong("createdAtMs", 0L)
            )
        }

        val annArr = root.optJSONArray("announcements") ?: JSONArray()
        val announcements = (0 until annArr.length()).map { i ->
            val o = annArr.getJSONObject(i)
            AppAnnouncementConfig(
                id = o.optString("id", "current"),
                active = o.optBoolean("active", false),
                levelRaw = o.optString("levelRaw", "INFORMATIVO"),
                targetScope = o.optString("targetScope", "ALL"),
                targetStoreId = o.optString("targetStoreId", ""),
                recommendedVersionName = o.optString("recommendedVersionName", ""),
                recommendedVersionCode = o.optInt("recommendedVersionCode", 0),
                minimumVersionName = o.optString("minimumVersionName", ""),
                minimumVersionCode = o.optInt("minimumVersionCode", 0),
                title = o.optString("title", ""),
                message = o.optString("message", ""),
                downloadUrl = o.optString("downloadUrl", ""),
                publishedAtMs = o.optLong("publishedAtMs", 0L)
            )
        }

        val payArr = root.optJSONArray("storePayments") ?: JSONArray()
        val storePayments = (0 until payArr.length()).map { i ->
            val o = payArr.getJSONObject(i)
            StorePayment(
                id = o.getString("id"),
                storeId = o.optString("storeId", ""),
                amount = o.optDouble("amount", 0.0),
                paidAtMs = o.optLong("paidAtMs", 0L),
                days = o.optInt("days", 30),
                newExpiresAtMs = o.optLong("newExpiresAtMs", 0L),
                note = o.optString("note", ""),
                recordedByUid = o.optString("recordedByUid", ""),
                recordedByEmail = o.optString("recordedByEmail", ""),
                receiptNumber = o.optString("receiptNumber", ""),
                storeName = o.optString("storeName", ""),
                ownerName = o.optString("ownerName", ""),
                concept = o.optString("concept", "Renovación de plan").ifBlank { "Renovación de plan" },
                periodStartMs = o.optLong("periodStartMs", 0L),
                periodEndMs = o.optLong("periodEndMs", 0L),
                paymentMethod = o.optString("paymentMethod", ""),
                issuerName = o.optString("issuerName", ""),
                issuerContact = o.optString("issuerContact", ""),
                kazitaBrandHidden = o.optBoolean("kazitaBrandHidden", false)
            )
        }

        val salePayArr = root.optJSONArray("salePayments") ?: JSONArray()
        val salePayments = (0 until salePayArr.length()).map { i ->
            val o = salePayArr.getJSONObject(i)
            SalePaymentRecord(
                id = o.getString("id"),
                storeId = o.optString("storeId", ""),
                saleId = o.optString("saleId", ""),
                clientId = o.optString("clientId", ""),
                saleSellerEmail = o.optString("saleSellerEmail", ""),
                entryType = o.optString("entryType", SALE_PAYMENT_ENTRY_PAYMENT),
                amount = o.optDouble("amount", 0.0),
                paymentMethodRaw = o.optString("paymentMethodRaw", SalePaymentMethod.EFECTIVO.name),
                note = o.optString("note", ""),
                voidedPaymentId = o.optString("voidedPaymentId", ""),
                recordedByUid = o.optString("recordedByUid", ""),
                recordedByEmail = o.optString("recordedByEmail", ""),
                recordedByName = o.optString("recordedByName", ""),
                createdAtMs = o.optLong("createdAtMs", 0L)
            )
        }

        val pendingOfflineArr = root.optJSONArray("pendingOfflineSales") ?: JSONArray()
        val pendingOfflineSales = decodePendingOfflineSales(pendingOfflineArr)

        val codesArr = root.optJSONArray("discountCodes") ?: JSONArray()
        val discountCodes = (0 until codesArr.length()).mapNotNull { i ->
            val o = codesArr.optJSONObject(i) ?: return@mapNotNull null
            val code = o.optString("code", "").trim()
            if (code.isBlank()) return@mapNotNull null
            DiscountCode(
                code = code,
                storeId = o.optString("storeId", ""),
                typeRaw = o.optString("typeRaw", DiscountCodeType.PERCENT.name),
                value = o.optDouble("value", 0.0),
                active = o.optBoolean("active", true),
                startsAtMs = o.optLong("startsAtMs", 0L),
                endsAtMs = o.optLong("endsAtMs", 0L),
                maxUses = o.optInt("maxUses", 0),
                usedCount = o.optInt("usedCount", 0),
                minPurchase = o.optDouble("minPurchase", 0.0),
                scopeRaw = o.optString("scopeRaw", DiscountScopeType.ALL.name),
                productIds = readStringList(o.optJSONArray("productIds")),
                allowStacking = o.optBoolean("allowStacking", false),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L),
                deleted = o.optBoolean("deleted", false),
                deletedAtMs = o.optLong("deletedAtMs", 0L),
                deletedBy = o.optString("deletedBy", ""),
                effectsReverted = readEffectsReverted(o.optJSONObject("effectsReverted")),
                effectsSummary = o.optString("effectsSummary", "")
            )
        }

        val promosArr = root.optJSONArray("promotions") ?: JSONArray()
        val promotions = (0 until promosArr.length()).mapNotNull { i ->
            val o = promosArr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id", "").trim()
            val name = o.optString("name", "").trim()
            if (id.isBlank() || name.isBlank()) return@mapNotNull null
            val comboArr = o.optJSONArray("comboItems") ?: JSONArray()
            val comboItems = (0 until comboArr.length()).mapNotNull { ci ->
                val co = comboArr.optJSONObject(ci) ?: return@mapNotNull null
                val pid = co.optString("productId", "").trim()
                if (pid.isBlank()) return@mapNotNull null
                PromotionComboItem(
                    productId = pid,
                    quantity = co.optInt("quantity", 1).coerceAtLeast(1),
                    productName = co.optString("productName", "")
                )
            }
            KazitaPromotion(
                id = id,
                storeId = o.optString("storeId", ""),
                name = name,
                typeRaw = PromotionType.fromRaw(o.optString("typeRaw", PromotionType.BUY_X_PAY_Y.name)).name,
                scopeRaw = PromotionScope.fromRaw(o.optString("scopeRaw", PromotionScope.PRODUCTS.name)).name,
                productIds = readStringList(o.optJSONArray("productIds")),
                category = o.optString("category", ""),
                comboItems = comboItems,
                buyQuantity = o.optInt("buyQuantity", 2),
                payQuantity = o.optInt("payQuantity", 1),
                fixedPrice = o.optDouble("fixedPrice", 0.0),
                secondUnitDiscountPercent = o.optDouble("secondUnitDiscountPercent", 50.0),
                active = o.optBoolean("active", true),
                startsAtMs = o.optLong("startsAtMs", 0L),
                endsAtMs = o.optLong("endsAtMs", 0L),
                maxUses = o.optInt("maxUses", 0),
                usedCount = o.optInt("usedCount", 0),
                allowDiscountCode = o.optBoolean("allowDiscountCode", false),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L),
                deleted = o.optBoolean("deleted", false),
                deletedAtMs = o.optLong("deletedAtMs", 0L),
                deletedBy = o.optString("deletedBy", ""),
                effectsReverted = readEffectsReverted(o.optJSONObject("effectsReverted")),
                effectsSummary = o.optString("effectsSummary", "")
            )
        }

        val expensesArr = root.optJSONArray("expenses") ?: JSONArray()
        val expenses = (0 until expensesArr.length()).mapNotNull { i ->
            val o = expensesArr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id", "").trim()
            if (id.isBlank()) return@mapNotNull null
            KazitaExpense(
                id = id,
                storeId = o.optString("storeId", ""),
                amount = o.optDouble("amount", 0.0),
                categoryRaw = o.optString("categoryRaw", ExpenseCategory.OTROS.name),
                paymentMethodRaw = o.optString("paymentMethodRaw", SalePaymentMethod.EFECTIVO.name),
                expenseDateMs = o.optLong("expenseDateMs", 0L),
                note = o.optString("note", ""),
                recordedByUid = o.optString("recordedByUid", ""),
                recordedByEmail = o.optString("recordedByEmail", ""),
                recordedByName = o.optString("recordedByName", ""),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L),
                deleted = o.optBoolean("deleted", false),
                deletedAtMs = o.optLong("deletedAtMs", 0L),
                deletedBy = o.optString("deletedBy", ""),
                effectsReverted = readEffectsReverted(o.optJSONObject("effectsReverted")),
                effectsSummary = o.optString("effectsSummary", "")
            )
        }

        val cashMovArr = root.optJSONArray("cashMovements") ?: JSONArray()
        val cashMovements = (0 until cashMovArr.length()).mapNotNull { i ->
            val o = cashMovArr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id", "").trim()
            if (id.isBlank()) return@mapNotNull null
            CashMovement(
                id = id,
                storeId = o.optString("storeId", ""),
                sessionId = o.optString("sessionId", ""),
                typeRaw = o.optString("typeRaw", CashMovementType.INGRESO.name),
                amount = o.optDouble("amount", 0.0),
                note = o.optString("note", ""),
                recordedByUid = o.optString("recordedByUid", ""),
                recordedByEmail = o.optString("recordedByEmail", ""),
                recordedByName = o.optString("recordedByName", ""),
                createdAtMs = o.optLong("createdAtMs", 0L)
            )
        }

        val cashSesArr = root.optJSONArray("cashSessions") ?: JSONArray()
        val cashSessions = (0 until cashSesArr.length()).mapNotNull { i ->
            val o = cashSesArr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id", "").trim()
            if (id.isBlank()) return@mapNotNull null
            CashSession(
                id = id,
                storeId = o.optString("storeId", ""),
                statusRaw = o.optString("statusRaw", CashSessionStatus.OPEN.name),
                openingCash = o.optDouble("openingCash", 0.0),
                closingCountedCash = o.optDouble("closingCountedCash", 0.0),
                expectedCashAtClose = o.optDouble("expectedCashAtClose", 0.0),
                cashDifference = o.optDouble("cashDifference", 0.0),
                discrepancyNote = o.optString("discrepancyNote", ""),
                openedByUid = o.optString("openedByUid", ""),
                openedByEmail = o.optString("openedByEmail", ""),
                openedByName = o.optString("openedByName", ""),
                closedByUid = o.optString("closedByUid", ""),
                closedByEmail = o.optString("closedByEmail", ""),
                closedByName = o.optString("closedByName", ""),
                openedAtMs = o.optLong("openedAtMs", 0L),
                closedAtMs = o.optLong("closedAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }

        val returnsArr = root.optJSONArray("returns") ?: JSONArray()
        val returns = (0 until returnsArr.length()).mapNotNull { i ->
            val o = returnsArr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id", "").trim()
            if (id.isBlank()) return@mapNotNull null
            val rLinesArr = o.optJSONArray("lines") ?: JSONArray()
            val rLines = (0 until rLinesArr.length()).mapNotNull { li ->
                val lo = rLinesArr.optJSONObject(li) ?: return@mapNotNull null
                KazitaReturnLine(
                    lineIndex = lo.optInt("lineIndex", 0),
                    productId = lo.optString("productId", ""),
                    productName = lo.optString("productName", ""),
                    quantity = lo.optInt("quantity", 1),
                    unitPricePaid = lo.optDouble("unitPricePaid", 0.0),
                    paidSubtotal = lo.optDouble("paidSubtotal", 0.0),
                    commissionReversed = lo.optDouble("commissionReversed", 0.0),
                    returnToStock = lo.optBoolean("returnToStock", true)
                )
            }
            val exLinesArr = o.optJSONArray("exchangeLines") ?: JSONArray()
            val exLines = (0 until exLinesArr.length()).mapNotNull { ei ->
                val eo = exLinesArr.optJSONObject(ei) ?: return@mapNotNull null
                KazitaExchangeLine(
                    productId = eo.optString("productId", ""),
                    productName = eo.optString("productName", ""),
                    quantity = eo.optInt("quantity", 1),
                    unitPrice = eo.optDouble("unitPrice", 0.0),
                    subtotal = eo.optDouble("subtotal", 0.0)
                )
            }
            KazitaReturn(
                id = id,
                storeId = o.optString("storeId", ""),
                saleId = o.optString("saleId", ""),
                saleReceiptCode = o.optString("saleReceiptCode", ""),
                sellerId = o.optString("sellerId", ""),
                sellerEmail = o.optString("sellerEmail", ""),
                sellerName = o.optString("sellerName", ""),
                clientId = o.optString("clientId", ""),
                clientName = o.optString("clientName", ""),
                clientPhone = o.optString("clientPhone", ""),
                lines = rLines,
                exchangeLines = exLines,
                totalReturnedAmount = o.optDouble("totalReturnedAmount", 0.0),
                exchangeTotalAmount = o.optDouble("exchangeTotalAmount", 0.0),
                netDifference = o.optDouble("netDifference", 0.0),
                receivableReductionAmount = o.optDouble("receivableReductionAmount", 0.0),
                storeCreditGranted = o.optDouble("storeCreditGranted", 0.0),
                cashRefundAmount = o.optDouble("cashRefundAmount", 0.0),
                customerChargeAmount = o.optDouble("customerChargeAmount", 0.0),
                resolutionRaw = o.optString("resolutionRaw", KazitaReturnResolution.REEMBOLSO.name),
                paymentMethodRaw = o.optString("paymentMethodRaw", SalePaymentMethod.EFECTIVO.name),
                reasonRaw = o.optString("reasonRaw", KazitaReturnReason.TALLE.name),
                reasonNote = o.optString("reasonNote", ""),
                returnToStock = o.optBoolean("returnToStock", true),
                commissionReversed = o.optDouble("commissionReversed", 0.0),
                commissionPayoutId = o.optString("commissionPayoutId", ""),
                commissionPaidAtMs = o.optLong("commissionPaidAtMs", 0L),
                exceededReturnWindow = o.optBoolean("exceededReturnWindow", false),
                recordedByUid = o.optString("recordedByUid", ""),
                recordedByEmail = o.optString("recordedByEmail", ""),
                recordedByName = o.optString("recordedByName", ""),
                createdAtMs = o.optLong("createdAtMs", 0L)
            )
        }

        val payoutsArr = root.optJSONArray("commissionPayouts") ?: JSONArray()
        val commissionPayouts = (0 until payoutsArr.length()).mapNotNull { i ->
            val o = payoutsArr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id", "").trim()
            if (id.isBlank()) return@mapNotNull null
            CommissionPayout(
                id = id,
                storeId = o.optString("storeId", ""),
                sellerId = o.optString("sellerId", ""),
                sellerEmail = o.optString("sellerEmail", ""),
                sellerName = o.optString("sellerName", ""),
                periodStartMs = o.optLong("periodStartMs", 0L),
                periodEndMs = o.optLong("periodEndMs", 0L),
                periodLabel = o.optString("periodLabel", ""),
                saleIds = readStringList(o.optJSONArray("saleIds")),
                returnIds = readStringList(o.optJSONArray("returnIds")),
                grossCommission = o.optDouble("grossCommission", 0.0),
                returnsDeduction = o.optDouble("returnsDeduction", 0.0),
                netAmount = o.optDouble("netAmount", 0.0),
                paymentMethodRaw = o.optString("paymentMethodRaw", SalePaymentMethod.EFECTIVO.name),
                note = o.optString("note", ""),
                paidAtMs = o.optLong("paidAtMs", 0L),
                recordedByUid = o.optString("recordedByUid", ""),
                recordedByEmail = o.optString("recordedByEmail", ""),
                recordedByName = o.optString("recordedByName", ""),
                createdAtMs = o.optLong("createdAtMs", 0L)
            )
        }

        return SandboxSnapshot(
            stores = stores,
            members = members,
            products = products,
            sales = sales,
            preOrders = preOrders,
            clients = clients,
            auditLogs = auditLogs,
            solicitudes = solicitudes,
            inboxNotices = inbox,
            announcements = announcements,
            storePayments = storePayments,
            salePayments = salePayments,
            pendingOfflineSales = pendingOfflineSales,
            discountCodes = discountCodes,
            promotions = promotions,
            expenses = expenses,
            cashMovements = cashMovements,
            cashSessions = cashSessions,
            returns = returns,
            commissionPayouts = commissionPayouts
        )
    }

    fun saveProductImportUndoRecord(record: com.example.data.model.ProductImportUndoRecord?) {
        val storeId = record?.storeId?.trim().orEmpty()
        if (record == null || storeId.isBlank()) return
        val rawMap = runCatching {
            JSONObject(prefs.getString("product_import_undo_map", "{}") ?: "{}")
        }.getOrElse { JSONObject() }
        rawMap.put(
            storeId,
            JSONObject().apply {
                put("importId", record.importId)
                put("storeId", record.storeId)
                put("createdProductIds", JSONArray(record.createdProductIds))
                put("createdAtMs", record.createdAtMs)
                put("expiresAtMs", record.expiresAtMs)
                put("createdCount", record.createdCount)
            }
        )
        prefs.edit().putString("product_import_undo_map", rawMap.toString()).apply()
    }

    fun loadProductImportUndoRecord(
        storeId: String,
        nowMs: Long = System.currentTimeMillis()
    ): com.example.data.model.ProductImportUndoRecord? {
        if (storeId.isBlank()) return null
        val rawMap = runCatching {
            JSONObject(prefs.getString("product_import_undo_map", "{}") ?: "{}")
        }.getOrNull() ?: return null
        val obj = rawMap.optJSONObject(storeId) ?: return null
        val ids = readStringList(obj.optJSONArray("createdProductIds")).filter { it.isNotBlank() }
        val expiresAtMs = obj.optLong("expiresAtMs", 0L)
        if (ids.isEmpty() || nowMs > expiresAtMs) {
            rawMap.remove(storeId)
            prefs.edit().putString("product_import_undo_map", rawMap.toString()).apply()
            return null
        }
        return com.example.data.model.ProductImportUndoRecord(
            importId = obj.optString("importId", ""),
            storeId = storeId,
            createdProductIds = ids,
            createdAtMs = obj.optLong("createdAtMs", 0L),
            expiresAtMs = expiresAtMs,
            createdCount = obj.optInt("createdCount", ids.size)
        )
    }

    fun clearProductImportUndoRecord(storeId: String) {
        if (storeId.isBlank()) return
        val rawMap = runCatching {
            JSONObject(prefs.getString("product_import_undo_map", "{}") ?: "{}")
        }.getOrNull() ?: return
        if (rawMap.has(storeId)) {
            rawMap.remove(storeId)
            prefs.edit().putString("product_import_undo_map", rawMap.toString()).apply()
        }
    }

    // ---- Superusuario Pro: posponer alertas, caché de salud, notas, planes y plantillas ----

    fun loadSuperuserAlertSnoozes(nowMs: Long = System.currentTimeMillis()): Map<String, Long> {
        val raw = prefs.getString("superuser_alert_snoozes_json", null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = linkedMapOf<String, Long>()
            var changed = false
            val keys = obj.keys().asSequence().toList()
            keys.forEach { key ->
                val until = obj.optLong(key, 0L)
                if (until > nowMs) {
                    result[key] = until
                } else {
                    obj.remove(key)
                    changed = true
                }
            }
            if (changed) {
                prefs.edit().putString("superuser_alert_snoozes_json", obj.toString()).apply()
            }
            result
        }.getOrElse { emptyMap() }
    }

    fun saveSuperuserAlertSnooze(alertId: String, snoozedUntilMs: Long): Map<String, Long> {
        val nowMs = System.currentTimeMillis()
        val current = loadSuperuserAlertSnoozes(nowMs).toMutableMap()
        if (alertId.isNotBlank() && snoozedUntilMs > nowMs) {
            current[alertId] = snoozedUntilMs
        } else {
            current.remove(alertId)
        }
        val obj = JSONObject()
        current.entries.toList().takeLast(200).forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString("superuser_alert_snoozes_json", obj.toString()).apply()
        return current
    }

    fun loadSuperuserStoreStatsMap(): Map<String, StoreStatsSummary> {
        val raw = prefs.getString("superuser_store_stats_cache_json", null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                root.keys().forEach { storeId ->
                    val o = root.optJSONObject(storeId) ?: return@forEach
                    val daysObj = o.optJSONObject("days")
                    val days = buildMap {
                        daysObj?.keys()?.forEach { dayKey ->
                            val d = daysObj.optJSONObject(dayKey) ?: return@forEach
                            put(
                                dayKey,
                                StoreDayStats(
                                    count = d.optInt("count", 0),
                                    total = d.optDouble("total", 0.0)
                                )
                            )
                        }
                    }
                    val membersObj = o.optJSONObject("members")
                    val members = buildMap {
                        membersObj?.keys()?.forEach { uid ->
                            val m = membersObj.optJSONObject(uid) ?: return@forEach
                            put(
                                uid,
                                StoreMemberTelemetry(
                                    v = m.optInt("v", 0),
                                    vn = m.optString("vn", ""),
                                    seen = m.optLong("seen", 0L)
                                )
                            )
                        }
                    }
                    put(
                        storeId,
                        StoreStatsSummary(
                            storeId = storeId,
                            lastActivityAtMs = o.optLong("lastActivityAtMs", 0L),
                            lastSaleAtMs = o.optLong("lastSaleAtMs", 0L),
                            lastDayKey = o.optString("lastDayKey", ""),
                            days = days,
                            members = members,
                            updatedAtMs = o.optLong("updatedAtMs", 0L),
                            fetchedAtMs = o.optLong("fetchedAtMs", 0L)
                        )
                    )
                }
            }
        }.getOrElse { emptyMap() }
    }

    fun saveSuperuserStoreStatsMap(statsMap: Map<String, StoreStatsSummary>) {
        val root = JSONObject()
        statsMap.forEach { (storeId, stats) ->
            if (storeId.isBlank()) return@forEach
            val daysObj = JSONObject()
            stats.days.forEach { (dayKey, day) ->
                daysObj.put(
                    dayKey,
                    JSONObject().apply {
                        put("count", day.count)
                        put("total", day.total)
                    }
                )
            }
            val membersObj = JSONObject()
            stats.members.forEach { (uid, m) ->
                membersObj.put(
                    uid,
                    JSONObject().apply {
                        put("v", m.v)
                        put("vn", m.vn)
                        put("seen", m.seen)
                    }
                )
            }
            root.put(
                storeId,
                JSONObject().apply {
                    put("lastActivityAtMs", stats.lastActivityAtMs)
                    put("lastSaleAtMs", stats.lastSaleAtMs)
                    put("lastDayKey", stats.lastDayKey)
                    put("days", daysObj)
                    put("members", membersObj)
                    put("updatedAtMs", stats.updatedAtMs)
                    put("fetchedAtMs", stats.fetchedAtMs)
                }
            )
        }
        prefs.edit().putString("superuser_store_stats_cache_json", root.toString()).apply()
    }

    fun loadSuperuserStoreNotesMap(): Map<String, SuperuserStoreNote> {
        val raw = prefs.getString("superuser_store_notes_cache_json", null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                root.keys().forEach { storeId ->
                    val o = root.optJSONObject(storeId) ?: return@forEach
                    put(
                        storeId,
                        SuperuserStoreNote(
                            storeId = storeId,
                            notes = o.optString("notes", ""),
                            contactName = o.optString("contactName", ""),
                            contactPhone = o.optString("contactPhone", ""),
                            contactEmail = o.optString("contactEmail", ""),
                            nextContactAtMs = o.optLong("nextContactAtMs", 0L),
                            nextContactNote = o.optString("nextContactNote", ""),
                            tags = readStringList(o.optJSONArray("tags")),
                            updatedAtMs = o.optLong("updatedAtMs", 0L)
                        )
                    )
                }
            }
        }.getOrElse { emptyMap() }
    }

    fun saveSuperuserStoreNotesMap(notesMap: Map<String, SuperuserStoreNote>) {
        val root = JSONObject()
        notesMap.forEach { (storeId, note) ->
            if (storeId.isBlank()) return@forEach
            root.put(
                storeId,
                JSONObject().apply {
                    put("notes", note.notes)
                    put("contactName", note.contactName)
                    put("contactPhone", note.contactPhone)
                    put("contactEmail", note.contactEmail)
                    put("nextContactAtMs", note.nextContactAtMs)
                    put("nextContactNote", note.nextContactNote)
                    put("tags", JSONArray(note.tags))
                    put("updatedAtMs", note.updatedAtMs)
                }
            )
        }
        prefs.edit().putString("superuser_store_notes_cache_json", root.toString()).apply()
    }

    fun loadSuperuserPlans(): List<StorePlanTemplate> {
        val raw = prefs.getString("superuser_plans_cache_json", null) ?: return DEFAULT_STORE_PLANS
        return runCatching {
            val arr = JSONArray(raw)
            val list = (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val id = o.optString("id", "").trim()
                val name = o.optString("name", "").trim()
                if (id.isBlank() || name.isBlank()) return@mapNotNull null
                StorePlanTemplate(
                    id = id,
                    name = name,
                    maxOwners = o.optInt("maxOwners", 1).coerceIn(1, 20),
                    maxAdmins = o.optInt("maxAdmins", 1).coerceIn(0, 50),
                    maxSellers = o.optInt("maxSellers", 3).coerceIn(0, 200),
                    durationDays = o.optInt("durationDays", 30).coerceIn(1, 3650)
                )
            }
            if (list.isEmpty()) DEFAULT_STORE_PLANS else list
        }.getOrElse { DEFAULT_STORE_PLANS }
    }

    fun saveSuperuserPlans(plans: List<StorePlanTemplate>) {
        val arr = JSONArray()
        plans.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("maxOwners", p.maxOwners)
                    put("maxAdmins", p.maxAdmins)
                    put("maxSellers", p.maxSellers)
                    put("durationDays", p.durationDays)
                }
            )
        }
        prefs.edit().putString("superuser_plans_cache_json", arr.toString()).apply()
    }

    fun loadSuperuserMessageTemplates(): SuperuserMessageTemplatesConfig {
        val raw = prefs.getString("superuser_message_templates_cache_json", null)
            ?: return SuperuserMessageTemplatesConfig.defaults()
        return runCatching {
            val o = JSONObject(raw)
            val defaults = SuperuserMessageTemplatesConfig.defaults()
            SuperuserMessageTemplatesConfig(
                welcome = o.optString("welcome", defaults.welcome).ifBlank { defaults.welcome },
                paymentReminder = o.optString("paymentReminder", defaults.paymentReminder).ifBlank { defaults.paymentReminder },
                expiringSoon = o.optString("expiringSoon", defaults.expiringSoon).ifBlank { defaults.expiringSoon },
                newVersion = o.optString("newVersion", defaults.newVersion).ifBlank { defaults.newVersion },
                paymentBlocked = o.optString("paymentBlocked", defaults.paymentBlocked).ifBlank { defaults.paymentBlocked },
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }.getOrElse { SuperuserMessageTemplatesConfig.defaults() }
    }

    fun saveSuperuserMessageTemplates(config: SuperuserMessageTemplatesConfig) {
        val obj = JSONObject().apply {
            put("welcome", config.welcome)
            put("paymentReminder", config.paymentReminder)
            put("expiringSoon", config.expiringSoon)
            put("newVersion", config.newVersion)
            put("paymentBlocked", config.paymentBlocked)
            put("updatedAtMs", config.updatedAtMs)
        }
        prefs.edit().putString("superuser_message_templates_cache_json", obj.toString()).apply()
    }

    fun loadIssuerConfig(): IssuerConfig {
        val raw = prefs.getString("issuer_config_cache_json", null) ?: return IssuerConfig()
        return runCatching {
            val o = JSONObject(raw)
            IssuerConfig(
                name = o.optString("name", "Kazita").ifBlank { "Kazita" },
                contact = o.optString("contact", ""),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }.getOrElse { IssuerConfig() }
    }

    fun saveIssuerConfig(config: IssuerConfig) {
        val obj = JSONObject().apply {
            put("name", config.name)
            put("contact", config.contact)
            put("updatedAtMs", config.updatedAtMs)
        }
        prefs.edit().putString("issuer_config_cache_json", obj.toString()).apply()
    }

    fun loadPaymentInfoConfig(): PaymentInfoConfig {
        val raw = prefs.getString("payment_info_cache_json", null) ?: return PaymentInfoConfig()
        return runCatching {
            val o = JSONObject(raw)
            PaymentInfoConfig(
                alias = o.optString("alias", ""),
                cbuCvu = o.optString("cbuCvu", ""),
                holderName = o.optString("holderName", ""),
                bankName = o.optString("bankName", ""),
                paymentLink = o.optString("paymentLink", ""),
                showOnBlockedScreen = o.optBoolean("showOnBlockedScreen", false),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }.getOrElse { PaymentInfoConfig() }
    }

    fun savePaymentInfoConfig(config: PaymentInfoConfig) {
        val obj = JSONObject().apply {
            put("alias", config.alias)
            put("cbuCvu", config.cbuCvu)
            put("holderName", config.holderName)
            put("bankName", config.bankName)
            put("paymentLink", config.paymentLink)
            put("showOnBlockedScreen", config.showOnBlockedScreen)
            put("updatedAtMs", config.updatedAtMs)
        }
        prefs.edit().putString("payment_info_cache_json", obj.toString()).apply()
    }
}

class KazitaUserPreferencesDataStore(context: Context) {
    private val appContext = context.applicationContext

    private fun onboardingKey(uidOrEmail: String): Preferences.Key<Boolean> =
        booleanPreferencesKey("onboarding_seen_${sanitizeKeyPart(uidOrEmail)}")

    private fun checklistDismissedKey(uidOrEmail: String, storeId: String): Preferences.Key<Boolean> =
        booleanPreferencesKey("checklist_dismissed_${sanitizeKeyPart(uidOrEmail)}_${sanitizeKeyPart(storeId)}")

    private fun catalogPublishedKey(storeId: String): Preferences.Key<Boolean> =
        booleanPreferencesKey("catalog_published_${sanitizeKeyPart(storeId)}")

    private fun catalogSharedKey(uidOrEmail: String, storeId: String): Preferences.Key<Boolean> =
        booleanPreferencesKey("catalog_shared_${sanitizeKeyPart(uidOrEmail)}_${sanitizeKeyPart(storeId)}")

    private fun sanitizeKeyPart(raw: String): String =
        raw.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_").ifBlank { "anon" }

    suspend fun hasSeenOnboarding(uidOrEmail: String): Boolean {
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[onboardingKey(uidOrEmail)] == true
    }

    suspend fun markOnboardingSeen(uidOrEmail: String) {
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[onboardingKey(uidOrEmail)] = true
        }
    }

    suspend fun isChecklistDismissed(uidOrEmail: String, storeId: String): Boolean {
        if (storeId.isBlank()) return false
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[checklistDismissedKey(uidOrEmail, storeId)] == true
    }

    suspend fun dismissChecklist(uidOrEmail: String, storeId: String) {
        if (storeId.isBlank()) return
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[checklistDismissedKey(uidOrEmail, storeId)] = true
        }
    }

    suspend fun hasPublishedCatalog(storeId: String): Boolean {
        if (storeId.isBlank()) return false
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[catalogPublishedKey(storeId)] == true
    }

    suspend fun markCatalogPublished(storeId: String) {
        if (storeId.isBlank()) return
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[catalogPublishedKey(storeId)] = true
        }
    }

    suspend fun hasSharedCatalog(uidOrEmail: String, storeId: String): Boolean {
        if (storeId.isBlank()) return false
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[catalogSharedKey(uidOrEmail, storeId)] == true
    }

    suspend fun markCatalogShared(uidOrEmail: String, storeId: String) {
        if (storeId.isBlank()) return
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[catalogSharedKey(uidOrEmail, storeId)] = true
        }
    }

    private fun dismissedAnnouncementsKey(uidOrEmail: String): Preferences.Key<Set<String>> =
        stringSetPreferencesKey("dismissed_announcements_${sanitizeKeyPart(uidOrEmail)}")

    suspend fun loadDismissedAnnouncementKeys(uidOrEmail: String): Set<String> {
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[dismissedAnnouncementsKey(uidOrEmail)] ?: emptySet()
    }

    suspend fun addDismissedAnnouncementKey(uidOrEmail: String, key: String) {
        if (key.isBlank()) return
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            val current = prefs[dismissedAnnouncementsKey(uidOrEmail)] ?: emptySet()
            prefs[dismissedAnnouncementsKey(uidOrEmail)] = (current.toList().takeLast(99) + key).toSet()
        }
    }

    private val socialPostPrefsKey = stringPreferencesKey("social_post_prefs_json")

    suspend fun loadSocialPostPreferences(): SocialPostPreferences {
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        val raw = prefs[socialPostPrefsKey] ?: return SocialPostPreferences()
        return runCatching {
            val o = JSONObject(raw)
            SocialPostPreferences(
                formatName = o.optString("formatName", SocialPostFormat.STORY_9_16.name),
                templateName = o.optString("templateName", SocialPostTemplate.CLASICA.name),
                gridOptionName = o.optString("gridOptionName", com.example.data.model.SocialPostGridOption.AUTO.name),
                headline = o.optString("headline", "Disponibles ahora"),
                showNames = o.optBoolean("showNames", true),
                showPrices = o.optBoolean("showPrices", true),
                priceTagStyleName = o.optString("priceTagStyleName", com.example.data.model.SocialPriceTagStyle.TAG.name),
                photoFramingName = o.optString("photoFramingName", com.example.data.model.SocialPhotoFraming.FILL.name),
                stockDisplayName = o.optString("stockDisplayName", SocialStockDisplay.LAST_UNITS.name),
                ctaText = o.optString("ctaText", "Consultá por WhatsApp 📲"),
                includePhone = o.optBoolean("includePhone", true),
                includeQr = o.optBoolean("includeQr", true),
                includeLink = o.optBoolean("includeLink", true),
                promoValidity = o.optString("promoValidity", ""),
                promoCodeNote = o.optString("promoCodeNote", ""),
                watermarkEnabled = o.optBoolean("watermarkEnabled", true),
                watermarkSizeName = o.optString("watermarkSizeName", com.example.data.model.SocialWatermarkSize.SMALL.name),
                watermarkOpacity = o.optDouble("watermarkOpacity", 0.55).toFloat().coerceIn(0.30f, 0.80f),
                diagonalWatermark = o.optBoolean("diagonalWatermark", false),
                fillEmptyWithBrand = o.optBoolean("fillEmptyWithBrand", true)
            )
        }.getOrElse { SocialPostPreferences() }
    }

    suspend fun saveSocialPostPreferences(sp: SocialPostPreferences) {
        val encoded = JSONObject().apply {
            put("formatName", sp.formatName)
            put("templateName", sp.templateName)
            put("gridOptionName", sp.gridOptionName)
            put("headline", sp.headline)
            put("showNames", sp.showNames)
            put("showPrices", sp.showPrices)
            put("priceTagStyleName", sp.priceTagStyleName)
            put("photoFramingName", sp.photoFramingName)
            put("stockDisplayName", sp.stockDisplayName)
            put("ctaText", sp.ctaText)
            put("includePhone", sp.includePhone)
            put("includeQr", sp.includeQr)
            put("includeLink", sp.includeLink)
            put("promoValidity", sp.promoValidity)
            put("promoCodeNote", sp.promoCodeNote)
            put("watermarkEnabled", sp.watermarkEnabled)
            put("watermarkSizeName", sp.watermarkSizeName)
            put("watermarkOpacity", sp.clampedWatermarkOpacity().toDouble())
            put("diagonalWatermark", sp.diagonalWatermark)
            put("fillEmptyWithBrand", sp.fillEmptyWithBrand)
        }.toString()
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[socialPostPrefsKey] = encoded
        }
    }

    private fun startScreenKey(uidOrEmail: String): Preferences.Key<String> =
        stringPreferencesKey("start_screen_${sanitizeKeyPart(uidOrEmail)}")

    private fun keepDrawerVisibleKey(uidOrEmail: String): Preferences.Key<Boolean> =
        booleanPreferencesKey("keep_drawer_visible_${sanitizeKeyPart(uidOrEmail)}")

    suspend fun loadStartScreenOption(uidOrEmail: String): StartScreenOption {
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return StartScreenOption.fromRaw(prefs[startScreenKey(uidOrEmail)])
    }

    suspend fun saveStartScreenOption(uidOrEmail: String, option: StartScreenOption) {
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[startScreenKey(uidOrEmail)] = option.name
        }
    }

    suspend fun loadKeepDrawerVisible(uidOrEmail: String): Boolean {
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[keepDrawerVisibleKey(uidOrEmail)] == true
    }

    suspend fun saveKeepDrawerVisible(uidOrEmail: String, visible: Boolean) {
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[keepDrawerVisibleKey(uidOrEmail)] = visible
        }
    }

    private fun lastSeenWhatsNewSeqKey(uidOrEmail: String): Preferences.Key<Int> =
        intPreferencesKey("whats_new_last_seen_seq_${sanitizeKeyPart(uidOrEmail)}")

    suspend fun loadLastSeenWhatsNewReleaseSeq(uidOrEmail: String): Int? {
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[lastSeenWhatsNewSeqKey(uidOrEmail)]
    }

    suspend fun saveLastSeenWhatsNewReleaseSeq(uidOrEmail: String, releaseSeq: Int) {
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[lastSeenWhatsNewSeqKey(uidOrEmail)] = releaseSeq.coerceAtLeast(0)
        }
    }

    suspend fun resetAllWhatsNewSeenSeqs(currentUidOrEmail: String = "") {
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            val keysToReset = prefs.asMap().keys
                .filter { it.name.startsWith("whats_new_last_seen_seq_") || it.name.startsWith("whats_new_last_seen_") }
            keysToReset.forEach { key ->
                @Suppress("UNCHECKED_CAST")
                prefs[key as Preferences.Key<Int>] = 0
            }
            if (currentUidOrEmail.isNotBlank()) {
                prefs[lastSeenWhatsNewSeqKey(currentUidOrEmail)] = 0
            }
        }
    }

    private fun dailyTelemetryKey(uid: String, storeId: String): Preferences.Key<String> =
        stringPreferencesKey("daily_telemetry_day_${sanitizeKeyPart(uid)}_${sanitizeKeyPart(storeId)}")

    suspend fun shouldRecordDailyTelemetry(uid: String, storeId: String, dayKey: String): Boolean {
        if (uid.isBlank() || storeId.isBlank() || dayKey.isBlank()) return false
        val prefs = appContext.kazitaUserPrefsDataStore.data.first()
        return prefs[dailyTelemetryKey(uid, storeId)] != dayKey
    }

    suspend fun markDailyTelemetryRecorded(uid: String, storeId: String, dayKey: String) {
        if (uid.isBlank() || storeId.isBlank() || dayKey.isBlank()) return
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[dailyTelemetryKey(uid, storeId)] = dayKey
        }
    }

    private fun posterSettingsKey(storeId: String): Preferences.Key<String> =
        stringPreferencesKey("poster_settings_${sanitizeKeyPart(storeId)}")

    suspend fun loadPosterSettings(storeId: String): com.example.data.model.StoreQrPosterSettings {
        if (storeId.isBlank()) return com.example.data.model.StoreQrPosterSettings()
        val raw = appContext.kazitaUserPrefsDataStore.data.first()[posterSettingsKey(storeId)]
        if (raw.isNullOrBlank()) return com.example.data.model.StoreQrPosterSettings(storeId = storeId)
        return runCatching {
            val o = JSONObject(raw)
            com.example.data.model.StoreQrPosterSettings(
                storeId = storeId,
                headline = o.optString("headline", com.example.data.model.POSTER_HEADLINE_DEFAULT),
                formatRaw = o.optString("formatRaw", com.example.data.model.QrPosterFormat.A4.name),
                orientationRaw = o.optString("orientationRaw", com.example.data.model.QrPosterOrientation.VERTICAL.name),
                styleRaw = o.optString("styleRaw", com.example.data.model.QrPosterStyle.CLASICO.name),
                targetRaw = o.optString("targetRaw", com.example.data.model.QrPosterTarget.CATALOGO.name),
                showWhatsapp = o.optBoolean("showWhatsapp", false),
                whatsappPhone = o.optString("whatsappPhone", ""),
                customNote = o.optString("customNote", ""),
                showWhatsappQr = o.optBoolean("showWhatsappQr", false),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            ).sanitized(storeId)
        }.getOrElse { com.example.data.model.StoreQrPosterSettings(storeId = storeId) }
    }

    suspend fun savePosterSettings(storeId: String, settings: com.example.data.model.StoreQrPosterSettings) {
        if (storeId.isBlank()) return
        val clean = settings.sanitized(storeId)
        val json = JSONObject().apply {
            put("headline", clean.headline)
            put("formatRaw", clean.formatRaw)
            put("orientationRaw", clean.orientationRaw)
            put("styleRaw", clean.styleRaw)
            put("targetRaw", clean.targetRaw)
            put("showWhatsapp", clean.showWhatsapp)
            put("whatsappPhone", clean.whatsappPhone)
            put("customNote", clean.customNote)
            put("showWhatsappQr", clean.showWhatsappQr)
            put("updatedAtMs", clean.updatedAtMs)
        }
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[posterSettingsKey(storeId)] = json.toString()
        }
    }

    private fun brandingSettingsKey(storeId: String): Preferences.Key<String> =
        stringPreferencesKey("branding_settings_${sanitizeKeyPart(storeId)}")

    suspend fun loadBrandingSettings(storeId: String): com.example.data.model.StoreBrandingConfig? {
        if (storeId.isBlank()) return null
        val raw = appContext.kazitaUserPrefsDataStore.data.first()[brandingSettingsKey(storeId)]
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            val map = buildMap<String, Any?> {
                val keys = o.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, o.get(k))
                }
            }
            com.example.data.model.StoreBrandingConfig.fromFirestoreMap(storeId, map)
        }.getOrNull()
    }

    suspend fun saveBrandingSettings(storeId: String, config: com.example.data.model.StoreBrandingConfig) {
        if (storeId.isBlank()) return
        val map = config.toFirestoreMap(storeId)
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k, v) }
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[brandingSettingsKey(storeId)] = json.toString()
        }
    }

    private fun paymentInfoKey(storeId: String): Preferences.Key<String> =
        stringPreferencesKey("store_payment_info_${sanitizeKeyPart(storeId)}")

    suspend fun loadStorePaymentInfo(storeId: String): com.example.data.model.StorePaymentInfo? {
        if (storeId.isBlank()) return null
        val raw = appContext.kazitaUserPrefsDataStore.data.first()[paymentInfoKey(storeId)]
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            com.example.data.model.StorePaymentInfo(
                storeId = o.optString("storeId", storeId),
                alias = o.optString("alias", ""),
                holderName = o.optString("holderName", ""),
                bankName = o.optString("bankName", ""),
                cbuCvu = o.optString("cbuCvu", ""),
                mercadoPagoLink = o.optString("mercadoPagoLink", ""),
                qrImageUri = o.optString("qrImageUri", ""),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }.getOrNull()
    }

    suspend fun saveStorePaymentInfo(storeId: String, info: com.example.data.model.StorePaymentInfo) {
        if (storeId.isBlank()) return
        val json = JSONObject().apply {
            info.toFirestoreMap(storeId).forEach { (k, v) -> put(k, v) }
        }
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[paymentInfoKey(storeId)] = json.toString()
        }
    }

    private fun paymentMethodsSettingsKey(storeId: String): Preferences.Key<String> =
        stringPreferencesKey("store_payment_methods_${sanitizeKeyPart(storeId)}")

    suspend fun loadPaymentMethodsSettings(storeId: String): com.example.data.model.PaymentMethodsSettings? {
        if (storeId.isBlank()) return null
        val raw = appContext.kazitaUserPrefsDataStore.data.first()[paymentMethodsSettingsKey(storeId)]
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val o = JSONObject(raw)
            val arr = o.optJSONArray("methods") ?: JSONArray()
            val methods = (0 until arr.length()).mapNotNull { idx ->
                val mo = arr.optJSONObject(idx) ?: return@mapNotNull null
                val id = mo.optString("id", "").trim()
                if (id.isBlank()) return@mapNotNull null
                com.example.data.model.PaymentMethodRule(
                    id = id,
                    name = mo.optString("name", ""),
                    baseMethodRaw = mo.optString("baseMethodRaw", SalePaymentMethod.OTRO.name),
                    enabled = mo.optBoolean("enabled", true),
                    adjustmentTypeRaw = mo.optString("adjustmentTypeRaw", com.example.data.model.PaymentAdjustmentType.NONE.name),
                    percent = mo.optDouble("percent", 0.0),
                    minPurchase = mo.optDouble("minPurchase", 0.0),
                    label = mo.optString("label", ""),
                    stackableWithPromos = mo.optBoolean("stackableWithPromos", true)
                ).normalized()
            }.take(com.example.data.model.MAX_PAYMENT_METHODS_CONFIG)
            com.example.data.model.PaymentMethodsSettings(
                storeId = o.optString("storeId", storeId),
                methods = methods.ifEmpty { com.example.data.model.defaultPaymentMethodRules() },
                includeAdjustmentInCommission = o.optBoolean("includeAdjustmentInCommission", false),
                receiptBankInfoVisibilityRaw = o.optString(
                    "receiptBankInfoVisibilityRaw",
                    com.example.data.model.ReceiptBankInfoVisibility.ONLY_IF_BALANCE_PENDING.name
                ),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }.getOrNull()
    }

    suspend fun savePaymentMethodsSettings(
        storeId: String,
        settings: com.example.data.model.PaymentMethodsSettings
    ) {
        if (storeId.isBlank()) return
        val json = JSONObject().apply {
            put("storeId", storeId)
            put("includeAdjustmentInCommission", settings.includeAdjustmentInCommission)
            put("receiptBankInfoVisibilityRaw", settings.receiptBankInfoVisibility.name)
            put("updatedAtMs", settings.updatedAtMs)
            put("methods", JSONArray().apply {
                settings.methods.take(com.example.data.model.MAX_PAYMENT_METHODS_CONFIG).forEach { r ->
                    val c = r.normalized()
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("baseMethodRaw", c.baseMethodRaw)
                        put("enabled", c.enabled)
                        put("adjustmentTypeRaw", c.adjustmentType.name)
                        put("percent", c.percent)
                        put("minPurchase", c.minPurchase)
                        put("label", c.label)
                        put("stackableWithPromos", c.stackableWithPromos)
                    })
                }
            })
        }
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[paymentMethodsSettingsKey(storeId)] = json.toString()
        }
    }

    private fun giftCardsKey(storeId: String): Preferences.Key<String> =
        stringPreferencesKey("store_gift_cards_${sanitizeKeyPart(storeId)}")

    suspend fun loadGiftCards(storeId: String): List<com.example.data.model.GiftCardRecord> {
        if (storeId.isBlank()) return emptyList()
        val raw = appContext.kazitaUserPrefsDataStore.data.first()[giftCardsKey(storeId)]
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                val code = o.optString("code", "").trim().uppercase()
                if (code.isBlank()) return@mapNotNull null
                com.example.data.model.GiftCardRecord(
                    code = code,
                    storeId = o.optString("storeId", storeId),
                    amount = o.optDouble("amount", 0.0),
                    balance = o.optDouble("balance", 0.0),
                    expiresAtMs = o.optLong("expiresAtMs", 0L),
                    statusRaw = o.optString("statusRaw", com.example.data.model.GiftCardStatus.ACTIVE.name),
                    originSaleId = o.optString("originSaleId", ""),
                    buyerName = o.optString("buyerName", ""),
                    recipientName = o.optString("recipientName", ""),
                    createdByUid = o.optString("createdByUid", ""),
                    createdByEmail = o.optString("createdByEmail", ""),
                    createdByName = o.optString("createdByName", ""),
                    createdAtMs = o.optLong("createdAtMs", 0L),
                    updatedAtMs = o.optLong("updatedAtMs", 0L),
                    voidedAtMs = o.optLong("voidedAtMs", 0L),
                    voidedBy = o.optString("voidedBy", ""),
                    voidReason = o.optString("voidReason", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveGiftCards(storeId: String, cards: List<com.example.data.model.GiftCardRecord>) {
        if (storeId.isBlank()) return
        val arr = JSONArray()
        cards.forEach { c ->
            arr.put(JSONObject().apply {
                put("code", c.code)
                put("storeId", c.storeId.ifBlank { storeId })
                put("amount", c.amount)
                put("balance", c.balance)
                put("expiresAtMs", c.expiresAtMs)
                put("statusRaw", c.statusRaw)
                put("originSaleId", c.originSaleId)
                put("buyerName", c.buyerName)
                put("recipientName", c.recipientName)
                put("createdByUid", c.createdByUid)
                put("createdByEmail", c.createdByEmail)
                put("createdByName", c.createdByName)
                put("createdAtMs", c.createdAtMs)
                put("updatedAtMs", c.updatedAtMs)
                put("voidedAtMs", c.voidedAtMs)
                put("voidedBy", c.voidedBy)
                put("voidReason", c.voidReason)
            })
        }
        appContext.kazitaUserPrefsDataStore.edit { prefs ->
            prefs[giftCardsKey(storeId)] = arr.toString()
        }
    }

    suspend fun clearAllForTesting() {
        appContext.kazitaUserPrefsDataStore.edit { it.clear() }
    }
}
