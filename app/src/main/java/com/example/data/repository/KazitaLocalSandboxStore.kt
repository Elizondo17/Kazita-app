package com.example.data.repository

import android.content.Context
import com.example.data.model.KazitaPreOrder
import com.example.data.model.KazitaProduct
import com.example.data.model.KazitaSale
import com.example.data.model.KazitaSampleData
import com.example.data.model.StoreMember
import com.example.data.model.StoreSummary
import com.example.ui.theme.FontScaleLevel
import com.example.ui.theme.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

data class SandboxSnapshot(
    val stores: List<StoreSummary>,
    val members: List<StoreMember>,
    val products: List<KazitaProduct>,
    val sales: List<KazitaSale>,
    val preOrders: List<KazitaPreOrder>
)

class KazitaLocalSandboxStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("kazita_sandbox_v1", Context.MODE_PRIVATE)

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

    fun loadSnapshot(): SandboxSnapshot {
        val json = prefs.getString("snapshot_json", null)
        if (json.isNullOrBlank()) {
            return SandboxSnapshot(
                stores = KazitaSampleData.initialStores(),
                members = KazitaSampleData.initialMembers(),
                products = KazitaSampleData.initialProducts(),
                sales = KazitaSampleData.initialSales(),
                preOrders = KazitaSampleData.initialPreOrders()
            )
        }
        return runCatching { decodeSnapshot(json) }.getOrElse {
            SandboxSnapshot(
                stores = KazitaSampleData.initialStores(),
                members = KazitaSampleData.initialMembers(),
                products = KazitaSampleData.initialProducts(),
                sales = KazitaSampleData.initialSales(),
                preOrders = KazitaSampleData.initialPreOrders()
            )
        }
    }

    fun saveSnapshot(snapshot: SandboxSnapshot) {
        runCatching {
            val encoded = encodeSnapshot(snapshot)
            prefs.edit().putString("snapshot_json", encoded).apply()
        }
    }

    fun resetToSampleData(): SandboxSnapshot {
        val fresh = SandboxSnapshot(
            stores = KazitaSampleData.initialStores(),
            members = KazitaSampleData.initialMembers(),
            products = KazitaSampleData.initialProducts(),
            sales = KazitaSampleData.initialSales(),
            preOrders = KazitaSampleData.initialPreOrders()
        )
        saveSnapshot(fresh)
        return fresh
    }

    private fun encodeSnapshot(s: SandboxSnapshot): String {
        val root = JSONObject()
        root.put("stores", JSONArray().apply {
            s.stores.forEach { st ->
                put(JSONObject().apply {
                    put("id", st.id)
                    put("name", st.name)
                    put("ownerEmail", st.ownerEmail)
                    put("ownerName", st.ownerName)
                    put("ownerUid", st.ownerUid)
                    put("active", st.active)
                    put("maxAdmins", st.maxAdmins)
                    put("maxSellers", st.maxSellers)
                    put("currentAdminsCount", st.currentAdminsCount)
                    put("currentSellersCount", st.currentSellersCount)
                    put("memberEmails", JSONArray(st.memberEmails))
                    put("logoPresetId", st.logoPresetId)
                    put("customLogoUri", st.customLogoUri)
                    put("paletteId", st.paletteId)
                    put("primaryColorHex", st.primaryColorHex)
                    put("accentColorHex", st.accentColorHex)
                    put("useLogoColors", st.useLogoColors)
                    put("pinCode", st.pinCode)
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
                    put("name", m.name)
                    put("email", m.email)
                    put("roleRaw", m.roleRaw)
                    put("whatsappPhone", m.whatsappPhone)
                    put("catalogCode", m.catalogCode)
                    put("active", m.active)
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
                    put("stock", p.stock)
                    put("minStock", p.minStock)
                    put("salePrice", p.salePrice)
                    put("unitCost", p.unitCost)
                    put("fixedSellerProfit", p.fixedSellerProfit)
                    put("active", p.active)
                    put("updatedAtMs", p.updatedAtMs)
                })
            }
        })
        root.put("sales", JSONArray().apply {
            s.sales.forEach { sa ->
                put(JSONObject().apply {
                    put("id", sa.id)
                    put("storeId", sa.storeId)
                    put("sellerId", sa.sellerId)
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
                    put("sellerId", po.sellerId)
                    put("sellerName", po.sellerName)
                    put("sellerWhatsapp", po.sellerWhatsapp)
                    put("statusRaw", po.statusRaw)
                    put("notes", po.notes)
                    put("createdAtMs", po.createdAtMs)
                    put("updatedAtMs", po.updatedAtMs)
                })
            }
        })
        return root.toString()
    }

    private fun decodeSnapshot(raw: String): SandboxSnapshot {
        val root = JSONObject(raw)
        val storesArr = root.getJSONArray("stores")
        val stores = (0 until storesArr.length()).map { i ->
            val o = storesArr.getJSONObject(i)
            val emailsArr = o.optJSONArray("memberEmails")
            val emails = if (emailsArr != null) {
                (0 until emailsArr.length()).map { idx -> emailsArr.getString(idx) }
            } else emptyList()
            StoreSummary(
                id = o.getString("id"),
                name = o.getString("name"),
                ownerEmail = o.getString("ownerEmail"),
                ownerName = o.optString("ownerName", ""),
                ownerUid = o.optString("ownerUid", ""),
                active = o.optBoolean("active", true),
                maxAdmins = o.optInt("maxAdmins", 2),
                maxSellers = o.optInt("maxSellers", 5),
                currentAdminsCount = o.optInt("currentAdminsCount", 1),
                currentSellersCount = o.optInt("currentSellersCount", 1),
                memberEmails = emails,
                logoPresetId = o.optString("logoPresetId", "kazita_default"),
                customLogoUri = o.optString("customLogoUri", ""),
                paletteId = o.optString("paletteId", "modelo_5"),
                primaryColorHex = o.optLong("primaryColorHex", 0xFF064E3B),
                accentColorHex = o.optLong("accentColorHex", 0xFFF97316),
                useLogoColors = o.optBoolean("useLogoColors", false),
                pinCode = o.optString("pinCode", "1234"),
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
                name = o.getString("name"),
                email = o.optString("email", ""),
                roleRaw = o.optString("roleRaw", "SELLER"),
                whatsappPhone = o.optString("whatsappPhone", ""),
                catalogCode = o.optString("catalogCode", ""),
                active = o.optBoolean("active", true),
                todaySalesTotal = o.optDouble("todaySalesTotal", 0.0),
                todayFixedProfitTotal = o.optDouble("todayFixedProfitTotal", 0.0)
            )
        }

        val productsArr = root.getJSONArray("products")
        val products = (0 until productsArr.length()).map { i ->
            val o = productsArr.getJSONObject(i)
            KazitaProduct(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                name = o.getString("name"),
                category = o.optString("category", "General"),
                stock = o.optInt("stock", 0),
                minStock = o.optInt("minStock", 3),
                salePrice = o.optDouble("salePrice", 0.0),
                unitCost = o.optDouble("unitCost", 0.0),
                fixedSellerProfit = o.optDouble("fixedSellerProfit", 0.0),
                active = o.optBoolean("active", true),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }

        val salesArr = root.getJSONArray("sales")
        val sales = (0 until salesArr.length()).map { i ->
            val o = salesArr.getJSONObject(i)
            KazitaSale(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                sellerId = o.optString("sellerId", ""),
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
                sellerId = o.optString("sellerId", ""),
                sellerName = o.optString("sellerName", ""),
                sellerWhatsapp = o.optString("sellerWhatsapp", ""),
                statusRaw = o.optString("statusRaw", "PENDIENTE_SENA"),
                notes = o.optString("notes", ""),
                createdAtMs = o.optLong("createdAtMs", 0L),
                updatedAtMs = o.optLong("updatedAtMs", 0L)
            )
        }

        return SandboxSnapshot(
            stores = stores,
            members = members,
            products = products,
            sales = sales,
            preOrders = preOrders
        )
    }
}
