package com.example.data.model

object KazitaSampleData {
    const val SUPERUSER_EMAIL = "leonelizondo16@gmail.com"
    const val SUPERUSER_STORE_ID = "store_kazita_central"
    const val MODA_SUR_STORE_ID = "store_moda_sur"
    const val BAZAR_NORTE_STORE_ID = "store_bazar_norte"

    fun initialStores(): List<StoreSummary> {
        val now = System.currentTimeMillis()
        return listOf(
            StoreSummary(
                id = SUPERUSER_STORE_ID,
                name = "Kazita Central",
                ownerEmail = SUPERUSER_EMAIL,
                ownerName = "Leo Elizondo",
                ownerUid = "demo_uid_super",
                active = true,
                maxAdmins = 3,
                maxSellers = 6,
                currentAdminsCount = 1,
                currentSellersCount = 3,
                memberEmails = listOf(
                    SUPERUSER_EMAIL,
                    "sofia.ventas@gmail.com",
                    "lucas.ventas@gmail.com",
                    "camila.ventas@gmail.com"
                ),
                logoPresetId = StoreLogoPreset.KAZITA_DEFAULT.id,
                paletteId = KazitaPalettes.MODELO_5.id,
                primaryColorHex = KazitaPalettes.MODELO_5.primaryHex,
                accentColorHex = KazitaPalettes.MODELO_5.accentHex,
                useLogoColors = false,
                pinCode = "1234",
                createdAtMs = now - 86_400_000L * 15,
                updatedAtMs = now
            ),
            StoreSummary(
                id = MODA_SUR_STORE_ID,
                name = "Moda Sur",
                ownerEmail = "carla.modasur@gmail.com",
                ownerName = "Carla Méndez",
                ownerUid = "demo_uid_carla",
                active = true,
                maxAdmins = 3,
                maxSellers = 5,
                currentAdminsCount = 2,
                currentSellersCount = 4,
                memberEmails = listOf("carla.modasur@gmail.com", "diego.modasur@gmail.com"),
                logoPresetId = StoreLogoPreset.BOUTIQUE_BAG.id,
                paletteId = KazitaPalettes.VINO_DORADO.id,
                primaryColorHex = KazitaPalettes.VINO_DORADO.primaryHex,
                accentColorHex = KazitaPalettes.VINO_DORADO.accentHex,
                useLogoColors = false,
                pinCode = "1234",
                createdAtMs = now - 86_400_000L * 10,
                updatedAtMs = now
            ),
            StoreSummary(
                id = BAZAR_NORTE_STORE_ID,
                name = "Bazar Norte",
                ownerEmail = "martin.bazar@gmail.com",
                ownerName = "Martín Vega",
                ownerUid = "demo_uid_martin",
                active = true,
                maxAdmins = 2,
                maxSellers = 3,
                currentAdminsCount = 1,
                currentSellersCount = 3, // Al tope para probar bloqueo de cupo
                memberEmails = listOf("martin.bazar@gmail.com", "ana.bazar@gmail.com"),
                logoPresetId = StoreLogoPreset.BAZAR_HOME.id,
                paletteId = KazitaPalettes.MARINO_AMBAR.id,
                primaryColorHex = KazitaPalettes.MARINO_AMBAR.primaryHex,
                accentColorHex = KazitaPalettes.MARINO_AMBAR.accentHex,
                useLogoColors = false,
                pinCode = "1234",
                createdAtMs = now - 86_400_000L * 7,
                updatedAtMs = now
            )
        )
    }

    fun initialMembers(): List<StoreMember> = listOf(
        // Kazita Central (Superuser's own store)
        StoreMember(
            id = "mem_leo",
            storeId = SUPERUSER_STORE_ID,
            name = "Leo Elizondo (Dueño)",
            email = SUPERUSER_EMAIL,
            roleRaw = StoreMemberRole.ADMIN.name,
            whatsappPhone = "+5491155550001",
            catalogCode = "KAZ-ADMIN",
            todaySalesTotal = 42500.0,
            todayFixedProfitTotal = 0.0
        ),
        StoreMember(
            id = "mem_sofia",
            storeId = SUPERUSER_STORE_ID,
            name = "Sofía Paredes",
            email = "sofia.ventas@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "+5491155551101",
            catalogCode = "KAZ-SOFIA",
            todaySalesTotal = 68400.0,
            todayFixedProfitTotal = 11200.0
        ),
        StoreMember(
            id = "mem_lucas",
            storeId = SUPERUSER_STORE_ID,
            name = "Lucas Ferreyra",
            email = "lucas.ventas@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "+5491155552202",
            catalogCode = "KAZ-LUCAS",
            todaySalesTotal = 39000.0,
            todayFixedProfitTotal = 6500.0
        ),
        StoreMember(
            id = "mem_camila",
            storeId = SUPERUSER_STORE_ID,
            name = "Camila Rojas",
            email = "camila.ventas@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "+5491155553303",
            catalogCode = "KAZ-CAMI",
            todaySalesTotal = 24900.0,
            todayFixedProfitTotal = 4100.0
        ),
        // Moda Sur (private third-party store - never visible to Superuser)
        StoreMember(
            id = "mem_carla",
            storeId = MODA_SUR_STORE_ID,
            name = "Carla Méndez",
            email = "carla.modasur@gmail.com",
            roleRaw = StoreMemberRole.ADMIN.name,
            whatsappPhone = "+5491166661100",
            catalogCode = "MS-CARLA",
            todaySalesTotal = 54000.0
        ),
        StoreMember(
            id = "mem_diego",
            storeId = MODA_SUR_STORE_ID,
            name = "Diego Gómez",
            email = "diego.modasur@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "+5491166662200",
            catalogCode = "MS-DIEGO",
            todaySalesTotal = 31500.0,
            todayFixedProfitTotal = 5200.0
        ),
        // Bazar Norte (private third-party store - never visible to Superuser)
        StoreMember(
            id = "mem_martin",
            storeId = BAZAR_NORTE_STORE_ID,
            name = "Martín Vega",
            email = "martin.bazar@gmail.com",
            roleRaw = StoreMemberRole.ADMIN.name,
            whatsappPhone = "+5491177771100",
            catalogCode = "BN-MARTIN",
            todaySalesTotal = 29800.0
        ),
        StoreMember(
            id = "mem_ana",
            storeId = BAZAR_NORTE_STORE_ID,
            name = "Ana Quiroga",
            email = "ana.bazar@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "+5491177772201",
            catalogCode = "BN-ANA",
            todaySalesTotal = 19800.0,
            todayFixedProfitTotal = 2500.0
        ),
        StoreMember(
            id = "mem_bruno",
            storeId = BAZAR_NORTE_STORE_ID,
            name = "Bruno Silva",
            email = "bruno.bazar@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "+5491177772202",
            catalogCode = "BN-BRUNO",
            todaySalesTotal = 0.0
        ),
        StoreMember(
            id = "mem_valen_bn",
            storeId = BAZAR_NORTE_STORE_ID,
            name = "Valentina Cruz",
            email = "valen.bazar@gmail.com",
            roleRaw = StoreMemberRole.SELLER.name,
            whatsappPhone = "+5491177772203",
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
            stock = 14,
            minStock = 4,
            salePrice = 32500.0,
            unitCost = 19000.0,
            fixedSellerProfit = 4500.0
        ),
        KazitaProduct(
            id = "prod_auris",
            storeId = SUPERUSER_STORE_ID,
            name = "Auriculares TWS Pro ANC",
            category = "Tecnología",
            stock = 2, // Stock bajo alerta
            minStock = 4,
            salePrice = 28900.0,
            unitCost = 16500.0,
            fixedSellerProfit = 3800.0
        ),
        KazitaProduct(
            id = "prod_zapa",
            storeId = SUPERUSER_STORE_ID,
            name = "Zapatillas Urban Runner",
            category = "Calzado",
            stock = 0, // Agotado para encargo
            minStock = 3,
            salePrice = 64000.0,
            unitCost = 39000.0,
            fixedSellerProfit = 8000.0
        ),
        KazitaProduct(
            id = "prod_mochi",
            storeId = SUPERUSER_STORE_ID,
            name = "Mochila Porta Notebook 15.6\"",
            category = "Accesorios",
            stock = 9,
            minStock = 3,
            salePrice = 41000.0,
            unitCost = 24000.0,
            fixedSellerProfit = 5500.0
        ),
        KazitaProduct(
            id = "prod_mate",
            storeId = SUPERUSER_STORE_ID,
            name = "Set Matero Cuero + Bombilla",
            category = "Bazar & Mate",
            stock = 6, // Recién repuesto para encargo listo para avisar!
            minStock = 3,
            salePrice = 24500.0,
            unitCost = 14000.0,
            fixedSellerProfit = 3500.0
        ),
        KazitaProduct(
            id = "prod_lampara",
            storeId = SUPERUSER_STORE_ID,
            name = "Lámpara LED Táctil Escritorio",
            category = "Hogar",
            stock = 0, // Agotado para encargo
            minStock = 2,
            salePrice = 18500.0,
            unitCost = 10200.0,
            fixedSellerProfit = 2600.0
        ),
        // Moda Sur isolated products
        KazitaProduct(
            id = "prod_ms_campera",
            storeId = MODA_SUR_STORE_ID,
            name = "Campera Puffer Liviana",
            category = "Abrigos",
            stock = 7,
            minStock = 2,
            salePrice = 79000.0,
            unitCost = 45000.0,
            fixedSellerProfit = 9500.0
        ),
        KazitaProduct(
            id = "prod_ms_jean",
            storeId = MODA_SUR_STORE_ID,
            name = "Jean Mom Tiro Alto",
            category = "Pantalones",
            stock = 0,
            minStock = 3,
            salePrice = 49500.0,
            unitCost = 28000.0,
            fixedSellerProfit = 6000.0
        ),
        // Bazar Norte isolated products
        KazitaProduct(
            id = "prod_bn_vasos",
            storeId = BAZAR_NORTE_STORE_ID,
            name = "Set x6 Vasos Cristal",
            category = "Cristalería",
            stock = 11,
            minStock = 4,
            salePrice = 19800.0,
            unitCost = 11000.0,
            fixedSellerProfit = 2500.0
        )
    )

    fun initialSales(): List<KazitaSale> {
        val now = System.currentTimeMillis()
        return listOf(
            KazitaSale(
                id = "sale_1",
                storeId = SUPERUSER_STORE_ID,
                sellerId = "mem_sofia",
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
                sellerId = "mem_sofia",
                sellerName = "Sofía Paredes",
                sellerWhatsapp = "+5491155551101",
                statusRaw = PreOrderStatus.STOCK_DISPONIBLE_AVISAR.name,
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
                sellerId = "mem_lucas",
                sellerName = "Lucas Ferreyra",
                sellerWhatsapp = "+5491155552202",
                statusRaw = PreOrderStatus.SENADO_EN_CONSULTA.name,
                notes = "Talle 42 reservado con seña.",
                createdAtMs = now - 86_400_000L,
                updatedAtMs = now - 7_200_000L
            ),
            KazitaPreOrder(
                id = "po_3",
                storeId = SUPERUSER_STORE_ID,
                productId = "prod_lampara",
                productName = "Lámpara LED Táctil Escritorio",
                quantity = 2,
                unitPrice = 18500.0,
                fixedSellerProfitPerUnit = 2600.0,
                customerName = "Lucía Giménez",
                customerPhone = "+5491144443322",
                depositAmount = 0.0,
                totalOrderAmount = 37000.0,
                sellerId = "mem_camila",
                sellerName = "Camila Rojas",
                sellerWhatsapp = "+5491155553303",
                statusRaw = PreOrderStatus.PENDIENTE_SENA.name,
                notes = "Pidió desde catálogo web, confirmar seña.",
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
                sellerId = "mem_diego",
                sellerName = "Diego Gómez",
                sellerWhatsapp = "+5491166662200",
                statusRaw = PreOrderStatus.SENADO_EN_CONSULTA.name,
                notes = "Talle 38.",
                createdAtMs = now - 86_400_000L,
                updatedAtMs = now - 86_400_000L
            )
        )
    }
}
