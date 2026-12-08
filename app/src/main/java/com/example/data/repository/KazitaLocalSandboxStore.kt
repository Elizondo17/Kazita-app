package com.example.data.repository

import android.content.Context
import com.example.data.model.AccessSolicitud
import com.example.data.model.AppAnnouncementConfig
import com.example.data.model.AuditLogEntry
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.StoreClient
import com.example.data.model.StoreMember
import com.example.data.model.StorePayment
import com.example.data.model.StoreSummary
import com.example.data.model.SuperuserInboxNotice
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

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
    val storePayments: List<StorePayment> = emptyList()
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

    fun loadDismissedAnnouncementKeys(): Set<String> =
        prefs.getStringSet("dismissed_announcements", emptySet())?.toSet() ?: emptySet()

    fun addDismissedAnnouncementKey(key: String) {
        val next = loadDismissedAnnouncementKeys() + key
        prefs.edit().putStringSet("dismissed_announcements", next).apply()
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
        announcements = emptyList()
    )

    fun saveSnapshot(snapshot: SandboxSnapshot) {
        runCatching {
            val encoded = encodeSnapshot(snapshot)
            prefs.edit().putString("snapshot_json", encoded).apply()
        }
    }

    fun resetToSampleData(): SandboxSnapshot {
        val fresh = defaultSnapshot()
        prefs.edit().clear().commit()
        return fresh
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
                    put("totalAmount", sa.totalAmount)
                    put("sellerProfitEarned", sa.sellerProfitEarned)
                    put("createdAtMs", sa.createdAtMs)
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
                    put("reassignedBy", po.reassignedBy)
                    put("reassignedAtMs", po.reassignedAtMs)
                    put("notes", po.notes)
                    put("createdAtMs", po.createdAtMs)
                    put("updatedAtMs", po.updatedAtMs)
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
                    put("lastOrderAtMs", c.lastOrderAtMs)
                    put("reassignedBy", c.reassignedBy)
                    put("reassignedAtMs", c.reassignedAtMs)
                    put("createdAtMs", c.createdAtMs)
                    put("updatedAtMs", c.updatedAtMs)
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
                ownerName = o.optString("ownerName", ""),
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
                name = o.getString("name"),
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
            KazitaProduct(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                name = o.getString("name"),
                category = o.optString("category", "General"),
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
                commission = commission
            )
        }

        val salesArr = root.getJSONArray("sales")
        val sales = (0 until salesArr.length()).map { i ->
            val o = salesArr.getJSONObject(i)
            KazitaSale(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                sellerId = o.optString("sellerId", ""),
                sellerEmail = o.optString("sellerEmail", ""),
                sellerName = o.optString("sellerName", ""),
                itemsSummary = o.optString("itemsSummary", ""),
                totalAmount = o.optDouble("totalAmount", 0.0),
                sellerProfitEarned = o.optDouble("sellerProfitEarned", 0.0),
                createdAtMs = o.optLong("createdAtMs", 0L)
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
                reassignedBy = o.optString("reassignedBy", ""),
                reassignedAtMs = o.optLong("reassignedAtMs", 0L),
                notes = o.optString("notes", ""),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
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
                lastOrderAtMs = o.optLong("lastOrderAtMs", 0L),
                reassignedBy = o.optString("reassignedBy", ""),
                reassignedAtMs = o.optLong("reassignedAtMs", 0L),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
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
                recordedByEmail = o.optString("recordedByEmail", "")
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
            storePayments = storePayments
        )
    }
}
