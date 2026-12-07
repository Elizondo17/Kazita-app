package com.example.data.model

object KazitaSampleData {
    const val SUPERUSER_EMAIL = "leonelizondo16@gmail.com"
    const val SUPERUSER_STORE_ID = "store_kazita_central"
    const val MODA_SUR_STORE_ID = "store_moda_sur"
    const val BAZAR_NORTE_STORE_ID = "store_bazar_norte"
    // Única fuente del enlace público de Kazita. Fallback offline; se puede
    // sobrescribir en runtime desde Firestore (app_config/kazita.publicBaseUrl)
    // sin recompilar la app. Valor actualizado a GitHub Pages.
    const val HOSTING_BASE_URL = "https://elizondo17.github.io/Kazita-app/"
    const val PUBLIC_CATALOG_BASE_URL = HOSTING_BASE_URL + "catalogo"
    const val DEFAULT_DOWNLOAD_URL = HOSTING_BASE_URL

    // Configuración remota (Firestore) del enlace público y contacto de soporte.
    const val APP_CONFIG_COLLECTION = "app_config"
    const val APP_CONFIG_DOC = "kazita"
    const val PUBLIC_BASE_URL_FIELD = "publicBaseUrl"
    const val APP_CONFIG_CONTACT_DOC = "contact"
    const val SUPERUSER_WHATSAPP_FIELD = "superuserWhatsapp"

    @Volatile
    private var remoteHostingBaseUrl: String? = null

    /** Enlace público efectivo: override remoto de Firestore o [HOSTING_BASE_URL]. */
    fun effectiveHostingBaseUrl(): String =
        remoteHostingBaseUrl?.takeIf { it.isNotBlank() } ?: HOSTING_BASE_URL

    /** URL base del catálogo público efectiva (`<base>/catalogo`). */
    fun effectivePublicCatalogBaseUrl(): String =
        effectiveHostingBaseUrl().trimEnd('/') + "/catalogo"

    /** Aplica el override remoto; `null`/blank restaura el fallback [HOSTING_BASE_URL]. */
    fun updateRemoteHostingBaseUrl(url: String?) {
        remoteHostingBaseUrl = url
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { if (it.endsWith("/")) it else "$it/" }
    }

    fun resetRemoteHostingBaseUrl() { remoteHostingBaseUrl = null }

    fun initialStores(): List<StoreSummary> {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        return listOf(
            StoreSummary(
                id = SUPERUSER_STORE_ID,
                name = "Kazita Central",
                storeCode = "KZ8M4P",
                ownerEmail = SUPERUSER_EMAIL,
                ownerName = "Leo Elizondo",
                ownerUid = "demo_uid_super",
                active = true,
                publicCatalogEnabled = true,
                maxOwners = 2,
                maxAdmins = 3,
                maxSellers = 6,
                currentOwnersCount = 1,
                currentAdminsCount = 0,
                currentSellersCount = 3,
                ownerEmails = listOf(SUPERUSER_EMAIL),
                adminEmails = emptyList(),
                sellerEmails = listOf(
                    "sofia.ventas@gmail.com",
                    "lucas.ventas@gmail.com",
                    "camila.ventas@gmail.com"
                ),
                memberEmails = listOf(
                    SUPERUSER_EMAIL,
                    "sofia.ventas@gmail.com",
                    "lucas.ventas@gmail.com",
                    "camila.ventas@gmail.com"
                ),
                expiresAtMs = 0L,
                logoPresetId = StoreLogoPreset.KAZITA_DEFAULT.id,
                paletteId = KazitaPalettes.MODELO_5.id,
                primaryColorHex = KazitaPalettes.MODELO_5.primaryHex,
                accentColorHex = KazitaPalettes.MODELO_5.accentHex,
                useLogoColors = false,
                createdAtMs = now - dayMs * 15,
                updatedAtMs = now
            ),
            StoreSummary(
                id = MODA_SUR_STORE_ID,
                name = "Moda Sur",
                storeCode = "MS4K9R",
                ownerEmail = "carla.modasur@gmail.com",
                ownerName = "Carla Méndez",
                ownerUid = "demo_uid_carla",
                active = true,
                publicCatalogEnabled = true,
                maxOwners = 2,
                maxAdmins = 2,
                maxSellers = 5,
                currentOwnersCount = 1,
                currentAdminsCount = 1,
                currentSellersCount = 1,
                ownerEmails = listOf("carla.modasur@gmail.com"),
                adminEmails = listOf("laura.modasur@gmail.com"),
                sellerEmails = listOf("diego.modasur@gmail.com"),
                memberEmails = listOf(
                    "carla.modasur@gmail.com",
                    "laura.modasur@gmail.com",
                    "diego.modasur@gmail.com"
                ),
                expiresAtMs = now + dayMs * 30,
                logoPresetId = StoreLogoPreset.BOUTIQUE_BAG.id,
                paletteId = KazitaPalettes.VINO_DORADO.id,
                primaryColorHex = KazitaPalettes.VINO_DORADO.primaryHex,
                accentColorHex = KazitaPalettes.VINO_DORADO.accentHex,
                useLogoColors = false,
                createdAtMs = now - dayMs * 10,
                updatedAtMs = now
            ),
            StoreSummary(
                id = BAZAR_NORTE_STORE_ID,
                name = "Bazar Norte",
                storeCode = "BN2W8T",
                ownerEmail = "martin.bazar@gmail.com",
                ownerName = "Martín Vega",
                ownerUid = "demo_uid_martin",
                active = true,
                publicCatalogEnabled = true,
                maxOwners = 1,
                maxAdmins = 2,
                maxSellers = 3,
                currentOwnersCount = 1,
                currentAdminsCount = 1,
                currentSellersCount = 3, // Al tope para probar bloqueo de cupo
                ownerEmails = listOf("martin.bazar@gmail.com"),
                adminEmails = listOf("paula.bazar@gmail.com"),
                sellerEmails = listOf(
                    "ana.bazar@gmail.com",
                    "bruno.bazar@gmail.com",
                    "valen.bazar@gmail.com"
                ),
                memberEmails = listOf(
                    "martin.bazar@gmail.com",
                    "paula.bazar@gmail.com",
                    "ana.bazar@gmail.com",
                    "bruno.bazar@gmail.com",
                    "valen.bazar@gmail.com"
                ),
                expiresAtMs = now + dayMs * 4, // Próximo a vencer (alerta 5 días)
                logoPresetId = StoreLogoPreset.BAZAR_HOME.id,
                paletteId = KazitaPalettes.MARINO_AMBAR.id,
                primaryColorHex = KazitaPalettes.MARINO_AMBAR.primaryHex,
                accentColorHex = KazitaPalettes.MARINO_AMBAR.accentHex,
                useLogoColors = false,
                createdAtMs = now - dayMs * 7,
                updatedAtMs = now
            )
        )
    }

    fun initialMembers(): List<StoreMember> = listOf(
        // Kazita Central (Superuser's own store)
        StoreMember(
            id = "mem_leo",
            storeId = SUPERUSER_STORE_ID,
            uid = "demo_uid_super",
            name = "Leo Elizondo (Dueño)",
            email = SUPERUSER_EMAIL,
            roleRaw = StoreMemberRole.OWNER.name,
            whatsappPhone = "5491155550001",
            sellerCode = "KZL9M2P",
            catalogCode = "KAZ-OWNER",
            todaySalesTotal = 42500.0,
            todayFixedProfitTotal = 0.0
        ),
        StoreMember(
            id = "mem_sofia",
            storeId = SUPERUSER_STORE_ID,
            uid = "demo_uid_sofia",
            name = "Sofía Paredes",
            email = "sofia.ventas@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "5491155551101",
            sellerCode = "SOF7K3X",
            catalogCode = "KAZ-SOFIA",
            todaySalesTotal = 68400.0,
            todayFixedProfitTotal = 11200.0
        ),
        StoreMember(
            id = "mem_lucas",
            storeId = SUPERUSER_STORE_ID,
            uid = "demo_uid_lucas",
            name = "Lucas Ferreyra",
            email = "lucas.ventas@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "5491155552202",
            sellerCode = "LUC4R8W",
            catalogCode = "KAZ-LUCAS",
            todaySalesTotal = 39000.0,
            todayFixedProfitTotal = 6500.0
        ),
        StoreMember(
            id = "mem_camila",
            storeId = SUPERUSER_STORE_ID,
            uid = "demo_uid_camila",
            name = "Camila Rojas",
            email = "camila.ventas@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "5491155553303",
            sellerCode = "CAM5N9Q",
            catalogCode = "KAZ-CAMI",
            todaySalesTotal = 24900.0,
            todayFixedProfitTotal = 4100.0
        ),
        // Moda Sur
        StoreMember(
            id = "mem_carla",
            storeId = MODA_SUR_STORE_ID,
            uid = "demo_uid_carla",
            name = "Carla Méndez",
            email = "carla.modasur@gmail.com",
            roleRaw = StoreMemberRole.OWNER.name,
            whatsappPhone = "5491166661100",
            sellerCode = "MSC3P7V",
            catalogCode = "MS-CARLA",
            todaySalesTotal = 54000.0
        ),
        StoreMember(
            id = "mem_laura_ms",
            storeId = MODA_SUR_STORE_ID,
            uid = "demo_uid_laura",
            name = "Laura Quiroga",
            email = "laura.modasur@gmail.com",
            roleRaw = StoreMemberRole.ADMIN.name,
            whatsappPhone = "5491166661155",
            sellerCode = "MSL8B2T",
            catalogCode = "MS-LAURA",
            todaySalesTotal = 18000.0
        ),
        StoreMember(
            id = "mem_diego",
            storeId = MODA_SUR_STORE_ID,
            uid = "demo_uid_diego",
            name = "Diego Gómez",
            email = "diego.modasur@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "5491166662200",
            sellerCode = "DIE6H4N",
            catalogCode = "MS-DIEGO",
            todaySalesTotal = 31500.0,
            todayFixedProfitTotal = 5200.0
        ),
        // Bazar Norte
        StoreMember(
            id = "mem_martin",
            storeId = BAZAR_NORTE_STORE_ID,
            uid = "demo_uid_martin",
            name = "Martín Vega",
            email = "martin.bazar@gmail.com",
            roleRaw = StoreMemberRole.OWNER.name,
            whatsappPhone = "5491177771100",
            sellerCode = "BNM2Z9K",
            catalogCode = "BN-MARTIN",
            todaySalesTotal = 29800.0
        ),
        StoreMember(
            id = "mem_paula_bn",
            storeId = BAZAR_NORTE_STORE_ID,
            uid = "demo_uid_paula",
            name = "Paula Benítez",
            email = "paula.bazar@gmail.com",
            roleRaw = StoreMemberRole.ADMIN.name,
            whatsappPhone = "5491177771199",
            sellerCode = "BNP5Y7C",
            catalogCode = "BN-PAULA",
            todaySalesTotal = 14000.0
        ),
        StoreMember(
            id = "mem_ana",
            storeId = BAZAR_NORTE_STORE_ID,
            uid = "demo_uid_ana",
            name = "Ana Quiroga",
            email = "ana.bazar@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "5491177772201",
            sellerCode = "ANA4G8J",
            catalogCode = "BN-ANA",
            todaySalesTotal = 19800.0,
            todayFixedProfitTotal = 2500.0
        ),
        StoreMember(
            id = "mem_bruno",
            storeId = BAZAR_NORTE_STORE_ID,
            uid = "demo_uid_bruno",
            name = "Bruno Silva",
            email = "bruno.bazar@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "5491177772202",
            sellerCode = "BRU9D3M",
            catalogCode = "BN-BRUNO",
            todaySalesTotal = 0.0
        ),
        StoreMember(
            id = "mem_valen_bn",
            storeId = BAZAR_NORTE_STORE_ID,
            uid = "demo_uid_valen",
            name = "Valentina Cruz",
            email = "valen.bazar@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "5491177772203",
            sellerCode = "VAL7F6W",
            catalogCode = "BN-VALEN",
            todaySalesTotal = 0.0
        )
    )

    fun initialProducts(): List<KazitaProduct> = listOf(
        KazitaProduct(
            id = "prod_termo",
            storeId = SUPERUSER_STORE_ID,
            name = "Termo Acero 1L Térmico",
            category = "Bazar & Mate",
            detectedColors = listOf("Verde", "Gris"),
            stock = 14,
            minStock = 4,
            salePrice = 32500.0,
            unitCost = 19000.0,
            fixedSellerProfit = 4500.0,
            visible = true,
            allowPreOrderWithoutStock = true
        ),
        KazitaProduct(
            id = "prod_auris",
            storeId = SUPERUSER_STORE_ID,
            name = "Auriculares TWS Pro ANC",
            category = "Tecnología",
            detectedColors = listOf("Negro", "Azul"),
            stock = 2,
            minStock = 4,
            salePrice = 28900.0,
            unitCost = 16500.0,
            fixedSellerProfit = 3800.0,
            visible = true,
            allowPreOrderWithoutStock = true
        ),
        KazitaProduct(
            id = "prod_zapa",
            storeId = SUPERUSER_STORE_ID,
            name = "Zapatillas Urban Runner",
            category = "Calzado",
            detectedColors = listOf("Blanco", "Naranja"),
            stock = 0,
            minStock = 3,
            salePrice = 64000.0,
            unitCost = 39000.0,
            fixedSellerProfit = 8000.0,
            visible = true,
            allowPreOrderWithoutStock = true
        ),
        KazitaProduct(
            id = "prod_mochi",
            storeId = SUPERUSER_STORE_ID,
            name = "Mochila Porta Notebook 15.6\"",
            category = "Accesorios",
            detectedColors = listOf("Negro", "Gris"),
            stock = 9,
            minStock = 3,
            salePrice = 41000.0,
            unitCost = 24000.0,
            fixedSellerProfit = 5500.0,
            visible = true,
            allowPreOrderWithoutStock = false
        ),
        KazitaProduct(
            id = "prod_mate",
            storeId = SUPERUSER_STORE_ID,
            name = "Set Matero Cuero + Bombilla",
            category = "Bazar & Mate",
            detectedColors = listOf("Marrón", "Beige"),
            stock = 6,
            minStock = 3,
            salePrice = 24500.0,
            unitCost = 14000.0,
            fixedSellerProfit = 3500.0,
            visible = true,
            allowPreOrderWithoutStock = true
        ),
        KazitaProduct(
            id = "prod_lampara",
            storeId = SUPERUSER_STORE_ID,
            name = "Lámpara LED Táctil Escritorio",
            category = "Hogar",
            detectedColors = listOf("Blanco", "Amarillo"),
            stock = 0,
            minStock = 2,
            salePrice = 18500.0,
            unitCost = 10200.0,
            fixedSellerProfit = 2600.0,
            visible = true,
            allowPreOrderWithoutStock = false
        ),
        KazitaProduct(
            id = "prod_ms_campera",
            storeId = MODA_SUR_STORE_ID,
            name = "Campera Puffer Liviana",
            category = "Abrigos",
            detectedColors = listOf("Negro", "Bordó"),
            stock = 7,
            minStock = 2,
            salePrice = 79000.0,
            unitCost = 45000.0,
            fixedSellerProfit = 9500.0,
            visible = true,
            allowPreOrderWithoutStock = true
        ),
        KazitaProduct(
            id = "prod_ms_jean",
            storeId = MODA_SUR_STORE_ID,
            name = "Jean Mom Tiro Alto",
            category = "Pantalones",
            detectedColors = listOf("Azul", "Celeste"),
            stock = 0,
            minStock = 3,
            salePrice = 49500.0,
            unitCost = 28000.0,
            fixedSellerProfit = 6000.0,
            visible = true,
            allowPreOrderWithoutStock = true
        ),
        KazitaProduct(
            id = "prod_bn_vasos",
            storeId = BAZAR_NORTE_STORE_ID,
            name = "Set x6 Vasos Cristal",
            category = "Cristalería",
            detectedColors = listOf("Celeste", "Blanco"),
            stock = 11,
            minStock = 4,
            salePrice = 19800.0,
            unitCost = 11000.0,
            fixedSellerProfit = 2500.0,
            visible = true,
            allowPreOrderWithoutStock = false
        )
    )

    fun initialSales(): List<KazitaSale> {
        val now = System.currentTimeMillis()
        return listOf(
            KazitaSale(
                id = "sale_1",
                storeId = SUPERUSER_STORE_ID,
                sellerId = "mem_sofia",
                sellerEmail = "sofia.ventas@gmail.com",
                sellerName = "Sofía Paredes",
                itemsSummary = "2x Termo Acero 1L Térmico",
                totalAmount = 65000.0,
                sellerProfitEarned = 9000.0,
                createdAtMs = now - 3_600_000L * 3
            ),
            KazitaSale(
                id = "sale_2",
                storeId = SUPERUSER_STORE_ID,
                sellerId = "mem_lucas",
                sellerEmail = "lucas.ventas@gmail.com",
                sellerName = "Lucas Ferreyra",
                itemsSummary = "1x Mochila Porta Notebook 15.6\"",
                totalAmount = 41000.0,
                sellerProfitEarned = 5500.0,
                createdAtMs = now - 3_600_000L * 1
            ),
            KazitaSale(
                id = "sale_ms_1",
                storeId = MODA_SUR_STORE_ID,
                sellerId = "mem_diego",
                sellerEmail = "diego.modasur@gmail.com",
                sellerName = "Diego Gómez",
                itemsSummary = "1x Campera Puffer Liviana",
                totalAmount = 79000.0,
                sellerProfitEarned = 9500.0,
                createdAtMs = now - 3_600_000L * 2
            )
        )
    }

    fun initialPreOrders(): List<KazitaPreOrder> {
        val now = System.currentTimeMillis()
        return listOf(
            KazitaPreOrder(
                id = "po_1",
                storeId = SUPERUSER_STORE_ID,
                productId = "prod_mate",
                productName = "Set Matero Cuero + Bombilla",
                quantity = 1,
                unitPrice = 24500.0,
                fixedSellerProfitPerUnit = 3500.0,
                customerName = "Valentina Sosa",
                customerPhone = "+5491144447788",
                depositAmount = 10000.0,
                totalOrderAmount = 24500.0,
                vendedorId = "demo_uid_sofia",
                sellerId = "mem_sofia",
                sellerCode = "SOF7K3X",
                sellerEmail = "sofia.ventas@gmail.com",
                sellerName = "Sofía Paredes",
                sellerWhatsapp = "+5491155551101",
                statusRaw = PreOrderStatus.STOCK_DISPONIBLE_AVISAR.name,
                sourceRaw = "APP",
                notes = "Stock repuesto hoy a la mañana, avisar por WhatsApp.",
                createdAtMs = now - 86_400_000L * 2,
                updatedAtMs = now - 1_800_000L
            ),
            KazitaPreOrder(
                id = "po_2",
                storeId = SUPERUSER_STORE_ID,
                productId = "prod_zapa",
                productName = "Zapatillas Urban Runner",
                quantity = 1,
                unitPrice = 64000.0,
                fixedSellerProfitPerUnit = 8000.0,
                customerName = "Mateo Benítez",
                customerPhone = "+5491144449911",
                depositAmount = 20000.0,
                totalOrderAmount = 64000.0,
                vendedorId = "demo_uid_lucas",
                sellerId = "mem_lucas",
                sellerCode = "LUC4R8W",
                sellerEmail = "lucas.ventas@gmail.com",
                sellerName = "Lucas Ferreyra",
                sellerWhatsapp = "+5491155552202",
                statusRaw = PreOrderStatus.SENADO_EN_CONSULTA.name,
                sourceRaw = "PUBLIC_WEB",
                notes = "Talle 42 reservado con seña.",
                createdAtMs = now - 86_400_000L,
                updatedAtMs = now - 7_200_000L
            ),
            KazitaPreOrder(
                id = "po_3",
                storeId = SUPERUSER_STORE_ID,
                productId = "prod_zapa",
                productName = "Zapatillas Urban Runner",
                quantity = 1,
                unitPrice = 64000.0,
                fixedSellerProfitPerUnit = 8000.0,
                customerName = "Lucía Giménez",
                customerPhone = "+5491144443322",
                depositAmount = 0.0,
                totalOrderAmount = 64000.0,
                vendedorId = "",
                sellerId = GENERAL_POOL_SELLER_ID,
                sellerCode = "",
                sellerEmail = "general@kazita.local",
                sellerName = "Grupo General",
                sellerWhatsapp = "",
                statusRaw = PreOrderStatus.PENDIENTE_SENA.name,
                sourceRaw = "PUBLIC_WEB",
                notes = "Pidió desde catálogo web general sin código, pendiente asignar.",
                createdAtMs = now - 3_600_000L * 4,
                updatedAtMs = now - 3_600_000L * 4
            ),
            KazitaPreOrder(
                id = "po_ms_1",
                storeId = MODA_SUR_STORE_ID,
                productId = "prod_ms_jean",
                productName = "Jean Mom Tiro Alto",
                quantity = 1,
                unitPrice = 49500.0,
                fixedSellerProfitPerUnit = 6000.0,
                customerName = "Romina Díaz",
                customerPhone = "+5491166669988",
                depositAmount = 15000.0,
                totalOrderAmount = 49500.0,
                vendedorId = "demo_uid_diego",
                sellerId = "mem_diego",
                sellerCode = "DIE6H4N",
                sellerEmail = "diego.modasur@gmail.com",
                sellerName = "Diego Gómez",
                sellerWhatsapp = "+5491166662200",
                statusRaw = PreOrderStatus.SENADO_EN_CONSULTA.name,
                sourceRaw = "APP",
                notes = "Talle 38.",
                createdAtMs = now - 86_400_000L,
                updatedAtMs = now - 86_400_000L
            )
        )
    }

    fun initialClients(): List<StoreClient> {
        val now = System.currentTimeMillis()
        return listOf(
            StoreClient(
                id = "cli_sofia_1",
                storeId = SUPERUSER_STORE_ID,
                createdBy = "demo_uid_sofia",
                vendedorId = "demo_uid_sofia",
                sellerId = "mem_sofia",
                sellerEmail = "sofia.ventas@gmail.com",
                sellerName = "Sofía Paredes",
                name = "Valentina Sosa",
                contact = "+5491144447788",
                notes = "Prefiere retirar por la tarde.",
                preOrderCount = 1,
                lastOrderAtMs = now - 86_400_000L * 2,
                createdAtMs = now - 86_400_000L * 5,
                updatedAtMs = now - 1_800_000L
            ),
            StoreClient(
                id = "cli_lucas_1",
                storeId = SUPERUSER_STORE_ID,
                createdBy = "demo_uid_lucas",
                vendedorId = "demo_uid_lucas",
                sellerId = "mem_lucas",
                sellerEmail = "lucas.ventas@gmail.com",
                sellerName = "Lucas Ferreyra",
                name = "Mateo Benítez",
                contact = "+5491144449911",
                notes = "Busca calzado talle 42.",
                preOrderCount = 1,
                lastOrderAtMs = now - 86_400_000L,
                createdAtMs = now - 86_400_000L * 3,
                updatedAtMs = now - 7_200_000L
            ),
            StoreClient(
                id = "cli_diego_1",
                storeId = MODA_SUR_STORE_ID,
                createdBy = "demo_uid_diego",
                vendedorId = "demo_uid_diego",
                sellerId = "mem_diego",
                sellerEmail = "diego.modasur@gmail.com",
                sellerName = "Diego Gómez",
                name = "Romina Díaz",
                contact = "+5491166669988",
                notes = "Cliente frecuente Moda Sur.",
                preOrderCount = 1,
                lastOrderAtMs = now - 86_400_000L,
                createdAtMs = now - 86_400_000L * 4,
                updatedAtMs = now - 86_400_000L
            )
        )
    }

    fun initialAuditLogs(): List<AuditLogEntry> {
        val now = System.currentTimeMillis()
        return listOf(
            AuditLogEntry(
                id = "aud_init_1",
                storeId = SUPERUSER_STORE_ID,
                actorUid = "demo_uid_super",
                actorEmail = SUPERUSER_EMAIL,
                actorRole = "OWNER",
                actionType = "PUBLIC_CATALOG_ENABLED",
                targetId = SUPERUSER_STORE_ID,
                summary = "Catálogo público web activado para Kazita Central (KZ8M4P).",
                createdAtMs = now - 86_400_000L
            )
        )
    }
}
