package com.example.data

import com.example.model.ActiveOrderTracking
import com.example.model.Business
import com.example.model.BusinessMenuProduct
import com.example.model.BusinessOrder
import com.example.model.BusinessOrderStatus
import com.example.model.BusinessPanelState
import com.example.model.CartEntry
import com.example.model.CouponItem
import com.example.model.DeliveredOrderEntry
import com.example.model.DeliveryZone
import com.example.model.MenuItem
import com.example.model.OrderRecord
import com.example.model.RiderOffer
import com.example.model.RiderOfferType
import com.example.model.RiderPanelState
import com.example.model.RiderWalletEntry
import com.example.model.ServiceType
import com.example.model.SettlementRecord

object DesignAssets {
    const val LOGO_URL = "local:logo_acambaro_go"
    const val ONBOARDING_STREET_URL = "local:mototaxi_acambaro"
    const val PROMO_PRICE_URL = "local:banner_acambaro_go"
    const val FOOD_TACOS_URL = "local:tacos_pastor"
    const val FOOD_PAN_URL = "local:pan_acambaro"
    const val FOOD_POZOLE_URL = "local:pozole_fonda"
    const val MAP_CENTRO_URL = "local:mapa_centro"
    const val AVATAR_CARLOS_URL = "local:avatar_repartidor"
}

object SampleData {
    val tacosPastor = MenuItem(
        id = "item_tacos_5",
        businessId = "biz_portal",
        name = "Orden de 5 Tacos al Pastor",
        description = "Con piña, cilantro, cebolla y salsa roja",
        shortNote = "Con piña y salsa roja",
        price = 85.0,
        imageUrl = DesignAssets.FOOD_TACOS_URL,
        available = true,
        featured = true
    )

    val gringaPastor = MenuItem(
        id = "item_gringa",
        businessId = "biz_portal",
        name = "Gringa de Pastor",
        description = "Tortilla de harina grande con queso Oaxaca",
        shortNote = "Queso Oaxaca",
        price = 55.0,
        imageUrl = DesignAssets.FOOD_POZOLE_URL,
        available = true
    )

    val volcanBistec = MenuItem(
        id = "item_volcan",
        businessId = "biz_portal",
        name = "Volcán de Bistec",
        description = "Tostada dorada con queso fundido y bistec",
        shortNote = "Tostada dorada",
        price = 45.0,
        imageUrl = DesignAssets.FOOD_TACOS_URL,
        available = false
    )

    val panGrande = MenuItem(
        id = "item_pan_grande",
        businessId = "biz_espiga",
        name = "Pan Grande Tradicional",
        description = "Pan Grande de Acámbaro recién horneado con ajonjolí",
        shortNote = "Recién horneado",
        price = 38.0,
        imageUrl = DesignAssets.FOOD_PAN_URL,
        available = true,
        featured = true
    )

    val conchasPack = MenuItem(
        id = "item_conchas",
        businessId = "biz_espiga",
        name = "Paquete de 4 Conchas",
        description = "Vainilla y chocolate calientitas del horno",
        shortNote = "Vainilla y chocolate",
        price = 40.0,
        imageUrl = DesignAssets.FOOD_PAN_URL,
        available = true
    )

    val bolilloPack = MenuItem(
        id = "item_bolillo",
        businessId = "biz_espiga",
        name = "Bolillo Calientito (6 pzas)",
        description = "Crujiente por fuera, suave por dentro",
        shortNote = "6 piezas",
        price = 24.0,
        imageUrl = DesignAssets.FOOD_PAN_URL,
        available = true
    )

    val comidaCorrida = MenuItem(
        id = "item_corrida",
        businessId = "biz_lupita",
        name = "Comida Corrida del Día",
        description = "Sopa casera, arroz, guisado, frijoles y tortillas a mano",
        shortNote = "Menú casero completo",
        price = 95.0,
        imageUrl = DesignAssets.FOOD_POZOLE_URL,
        available = true
    )

    val pozoleRojo = MenuItem(
        id = "item_pozole",
        businessId = "biz_lupita",
        name = "Pozole Rojo Tradicional",
        description = "Con maciza, lechuga, rábano, orégano y tostadas",
        shortNote = "Estilo Guanajuato",
        price = 90.0,
        imageUrl = DesignAssets.FOOD_POZOLE_URL,
        available = true
    )

    val aguaJamaica = MenuItem(
        id = "item_jamaica",
        businessId = "biz_lupita",
        name = "Agua de Jamaica (1 Litro)",
        description = "Natural y bien fría",
        shortNote = "1 litro natural",
        price = 35.0,
        imageUrl = DesignAssets.FOOD_POZOLE_URL,
        available = true
    )

    val businesses = listOf(
        Business(
            id = "biz_portal",
            name = "Taquería El Portal",
            categoryKey = "antojitos",
            address = "Portal Sámano #18, Zona 1 Centro",
            description = "Tacos al pastor, gringas y aguas frescas · Mismo precio que en el local",
            rating = 4.9,
            reviewCount = 148,
            hoursLabel = "Abierto 13:00–23:30",
            kitchenNote = "Cocina con pedidos presenciales · Prep. 15–20 min",
            etaLabel = "20–30 min",
            zoneLabel = "Envío Zona 1: \$25 MXN",
            zoneFee = 25.0,
            minOrder = 80.0,
            imageUrl = DesignAssets.FOOD_TACOS_URL,
            isBoosted = true,
            searchKeywords = "taqueria el portal tacos pastor gringas aguas comida antojitos",
            menu = listOf(tacosPastor, gringaPastor, volcanBistec)
        ),
        Business(
            id = "biz_espiga",
            name = "Panadería La Espiga",
            categoryKey = "panaderia",
            address = "Av. 1ro de Mayo #64, Zona 1 Centro",
            description = "Pan Grande de Acámbaro, conchas y bolillos recién horneados",
            rating = 4.8,
            reviewCount = 212,
            hoursLabel = "Abierto 07:00–21:00",
            kitchenNote = "Horneado continuo · Prep. 10–15 min",
            etaLabel = "15–25 min",
            zoneLabel = "Envío Zona 1: \$25 MXN",
            zoneFee = 25.0,
            minOrder = 60.0,
            imageUrl = DesignAssets.FOOD_PAN_URL,
            isBoosted = false,
            searchKeywords = "panaderia la espiga pan grande acambaro conchas bolillos",
            menu = listOf(panGrande, conchasPack, bolilloPack)
        ),
        Business(
            id = "biz_lupita",
            name = "Fonda Doña Lupita",
            categoryKey = "antojitos",
            address = "Calle Morelos #112, Zona 2 Cercanas",
            description = "Enchiladas, comida corrida casera y pozole",
            rating = 4.9,
            reviewCount = 96,
            hoursLabel = "Abierto 09:00–18:30",
            kitchenNote = "Cocina concurrida · Prep. 20–25 min",
            etaLabel = "25–35 min (cocina concurrida)",
            zoneLabel = "Envío Zona 2: \$30 MXN",
            zoneFee = 30.0,
            minOrder = 80.0,
            imageUrl = DesignAssets.FOOD_POZOLE_URL,
            isBoosted = false,
            searchKeywords = "fonda dona lupita enchiladas comida corrida pozole jamaica",
            menu = listOf(comidaCorrida, pozoleRojo, aguaJamaica)
        )
    )

    val initialCart = listOf(
        CartEntry(item = tacosPastor, quantity = 1),
        CartEntry(item = gringaPastor, quantity = 1)
    )

    val initialOrders = listOf(
        OrderRecord(
            id = "#AG-1042",
            serviceType = ServiceType.ORDER,
            title = "Taquería El Portal",
            subtitle = "Pedido #AG-1042 · Hoy 19:40",
            itemsSummary = "1x Orden de 5 Tacos al Pastor, 1x Gringa de Pastor",
            total = 170.0,
            statusBadge = "En camino",
            isActive = true
        ),
        OrderRecord(
            id = "#MT-2084",
            serviceType = ServiceType.MOTOTAXI,
            title = "Viaje #MT-2084",
            subtitle = "Completado · Hoy 16:05 · \$30.00 MXN",
            itemsSummary = "Calle Hidalgo #142 → Jardín Principal (Zona 1 Centro) · Carlos Mendoza",
            total = 30.0,
            statusBadge = "Completado",
            rating = 5.0
        ),
        OrderRecord(
            id = "#MN-0419",
            serviceType = ServiceType.MANDADO,
            title = "Farmacia San José",
            subtitle = "Entregado · Ayer 11:20 · \$35.00 MXN",
            itemsSummary = "Recoger receta en Hidalgo #88 → Entregar en Col. Las Malvinas",
            total = 35.0,
            statusBadge = "Evidencia ✓",
            hasEvidence = true
        ),
        OrderRecord(
            id = "#AG-1035",
            serviceType = ServiceType.ORDER,
            title = "Panadería La Espiga",
            subtitle = "Entregado · 20 dic · \$115.00 MXN",
            itemsSummary = "2x Pan Grande de Acámbaro, 4x Conchas de vainilla",
            total = 115.0,
            statusBadge = "Evidencia ✓",
            hasEvidence = true,
            evidenceImageUrl = DesignAssets.FOOD_PAN_URL,
            evidenceTitle = "Foto de entrega verificada",
            evidenceNote = "Entregado en mano · 20 dic 14:22"
        ),
        OrderRecord(
            id = "#AG-1028",
            serviceType = ServiceType.ORDER,
            title = "Fonda Doña Lupita",
            subtitle = "Entregado · 17 dic · \$155.00 MXN",
            itemsSummary = "1x Comida corrida del día, 1x Agua de jamaica",
            total = 155.0,
            statusBadge = "Entregado",
            rating = 5.0
        )
    )

    val initialCoupons = listOf(
        CouponItem(
            id = "cpn_envio",
            title = "\$25 MXN en envío Zona 1",
            subtitle = "Vence el 31 dic · Compra mín. \$100",
            code = "ZONA1FREE",
            isBakery = false,
            discountAmount = 25.0,
            minOrder = 100.0,
            appliesToShipping = true,
            allowedZone = DeliveryZone.ZONE_1
        ),
        CouponItem(
            id = "cpn_conchas",
            title = "2 conchas gratis en La Espiga",
            subtitle = "Vence el 28 dic · En pedidos desde \$90",
            code = "ESPIGA2",
            isBakery = true,
            discountAmount = 20.0,
            minOrder = 90.0,
            appliesToShipping = false,
            requiredBusinessId = "biz_espiga"
        )
    )

    val initialTracking = ActiveOrderTracking(
        evidenceImageUrl = DesignAssets.FOOD_TACOS_URL
    )

    val initialBusinessPanel = BusinessPanelState(
        orders = listOf(
            BusinessOrder(
                id = "#AG-1043",
                customerName = "Mariana L.",
                amount = 140.0,
                status = BusinessOrderStatus.RECIBIDO,
                timestampLabel = "¡NUEVO PEDIDO! · Hace 1 min",
                itemsLines = listOf("1x Orden de 5 Tacos al Pastor ($85)", "1x Gringa de Pastor ($55)"),
                note = "Nota: \"Salsa aparte, por favor\" · Pago en efectivo",
                prepMinutes = 15,
                paymentLabel = "Efectivo"
            ),
            BusinessOrder(
                id = "#AG-1041",
                customerName = "José R.",
                amount = 215.0,
                status = BusinessOrderStatus.REPARTIDOR,
                timestampLabel = "Repartidor en el establecimiento",
                itemsLines = listOf("2x Orden de 5 Tacos al Pastor, 1x Agua de Horchata"),
                riderName = "Carlos Mendoza",
                deliveryCode = null,
                paymentLabel = "Efectivo"
            ),
            BusinessOrder(
                id = "#AG-1042",
                customerName = "Sofía M.",
                amount = 165.0,
                status = BusinessOrderStatus.PREPARANDO,
                timestampLabel = "En preparación · 12 min",
                itemsLines = listOf("3x Quesadillas de Bistec, 1x Refresco · Repartidor en camino al local (4 min)"),
                prepMinutes = 12,
                paymentLabel = "Efectivo"
            ),
            BusinessOrder(
                id = "#AG-1039",
                customerName = "Luis G.",
                amount = 190.0,
                status = BusinessOrderStatus.EN_CAMINO,
                timestampLabel = "Salió 13:18",
                itemsLines = listOf("Repartidor: Carlos Mendoza · 2x Gringa de Pastor"),
                riderName = "Carlos Mendoza",
                paymentLabel = "SPEI",
                isDispatchedToday = true
            ),
            BusinessOrder(
                id = "#AG-1038",
                customerName = "Ana P.",
                amount = 125.0,
                status = BusinessOrderStatus.EN_CAMINO,
                timestampLabel = "Salió 12:42",
                itemsLines = listOf("Repartidor: Luis Vega · 1x Orden de 5 Tacos"),
                riderName = "Luis Vega",
                paymentLabel = "Efectivo",
                isDispatchedToday = true
            )
        ),
        menuProducts = listOf(tacosPastor, gringaPastor, volcanBistec).map { item ->
            BusinessMenuProduct(
                id = item.id,
                name = item.name,
                price = item.price,
                category = "Tacos y Antojitos",
                prepTime = "10–15 min",
                description = item.description,
                imageUrl = item.imageUrl,
                available = item.available
            )
        },
        deliveredToday = listOf(
            DeliveredOrderEntry(
                id = "#AG-1041",
                customerName = "José R.",
                timeLabel = "Entregado 13:45",
                riderName = "Carlos Mendoza",
                amount = 215.0,
                paymentType = "Efectivo"
            ),
            DeliveredOrderEntry(
                id = "#AG-1039",
                customerName = "Luis G.",
                timeLabel = "Entregado 13:18",
                riderName = "Carlos Mendoza",
                amount = 190.0,
                paymentType = "SPEI"
            ),
            DeliveredOrderEntry(
                id = "#AG-1038",
                customerName = "Ana P.",
                timeLabel = "Entregado 12:42",
                riderName = "Luis Vega",
                amount = 125.0,
                paymentType = "Efectivo"
            )
        ),
        settlements = listOf(
            SettlementRecord(
                id = "set_14_20",
                periodTitle = "Semana 14–20 dic",
                depositSubtitle = "Depositado el lunes 21 dic · SPEI",
                amount = 7820.0
            ),
            SettlementRecord(
                id = "set_07_13",
                periodTitle = "Semana 7–13 dic",
                depositSubtitle = "Depositado el lunes 14 dic · SPEI",
                amount = 6940.0
            )
        )
    )

    val initialRiderPanel = RiderPanelState(
        offers = listOf(
            RiderOffer(
                id = "off_mt_1",
                type = RiderOfferType.MOTOTAXI,
                badgeLabel = "Viaje Moto-taxi · Zona 1 Centro",
                payoutLabel = "+\$20.00 MXN",
                ctaLabel = "Aceptar viaje (\$20 MXN)",
                routeTitle = "Calle Hidalgo #142 → Jardín Principal",
                detailSubtitle = "1 pasajero · Casco extra · 1.4 km · Efectivo \$30",
                isHighlighted = true,
                highlightGreen = true
            ),
            RiderOffer(
                id = "off_del_1",
                type = RiderOfferType.DELIVERY,
                badgeLabel = "Zona 1 Centro",
                payoutLabel = "+\$18.00 MXN",
                ctaLabel = "Aceptar envío (\$18 MXN)",
                routeTitle = "Taquería El Portal → Calle Hidalgo #142",
                detailSubtitle = "Distancia aprox. 1.2 km · Cobro en efectivo \$170",
                isHighlighted = true,
                highlightGreen = false
            ),
            RiderOffer(
                id = "off_del_2",
                type = RiderOfferType.DELIVERY,
                badgeLabel = "Zona 2 Cercanas",
                payoutLabel = "+\$22.00 MXN",
                ctaLabel = "Aceptar envío (\$22 MXN)",
                routeTitle = "Panadería La Espiga → Col. Las Malayas",
                detailSubtitle = "Distancia aprox. 2.4 km · Pagado por SPEI"
            ),
            RiderOffer(
                id = "off_del_3",
                type = RiderOfferType.DELIVERY,
                badgeLabel = "Zona 3 Alejadas",
                payoutLabel = "+\$28–\$32 MXN",
                ctaLabel = "Aceptar envío (\$30 MXN)",
                routeTitle = "Mandado Farmacia → Col. San Isidro",
                detailSubtitle = "Distancia aprox. 4.1 km · Pago garantizado: \$30 MXN"
            )
        ),
        walletHistory = listOf(
            RiderWalletEntry(
                id = "wh_1",
                title = "Hidalgo → Jardín · Zona 1",
                subtitle = "Hoy 16:05 · ★ 5.0 · PIN verificado",
                amountLabel = "+\$20.00",
                isMototaxi = true
            ),
            RiderWalletEntry(
                id = "wh_2",
                title = "Fonda Doña Lupita · Zona 2",
                subtitle = "Hoy 15:20 · ★ 5.0",
                amountLabel = "+\$22.00"
            ),
            RiderWalletEntry(
                id = "wh_3",
                title = "Panadería La Espiga · Zona 1",
                subtitle = "Hoy 13:05 · ★ 5.0",
                amountLabel = "+\$18.00"
            ),
            RiderWalletEntry(
                id = "wh_4",
                title = "Mandado San Isidro · Zona 3",
                subtitle = "Ayer 18:40 · ★ 4.8",
                amountLabel = "+\$30.00"
            )
        )
    )
}
