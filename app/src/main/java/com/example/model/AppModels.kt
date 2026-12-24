package com.example.model

enum class UserRole(val label: String) {
    CLIENTE("Cliente"),
    LOCAL("Local / Negocio"),
    REPARTIDOR("Repartidor")
}

enum class DeliveryZone(
    val id: Int,
    val title: String,
    val subtitle: String,
    val dropdownLabel: String,
    val shortLabel: String,
    val shippingFee: Double,
    val feeRangeLabel: String,
    val transitLabel: String,
    val transitTime: String,
    val totalTime: String,
    val motoTaxiTotalLabel: String
) {
    ZONE_1(
        id = 1,
        title = "Zona 1 Centro",
        subtitle = "Centro histórico y colonias aledañas",
        dropdownLabel = "Zona 1 Centro (Col. Centro) — Envío \$25 MXN",
        shortLabel = "Zona 1",
        shippingFee = 25.0,
        feeRangeLabel = "\$25.00 MXN",
        transitLabel = "Traslado del repartidor (Zona 1 Centro)",
        transitTime = "10–15 min",
        totalTime = "25–35 min",
        motoTaxiTotalLabel = "\$30.00 MXN"
    ),
    ZONE_2(
        id = 2,
        title = "Zona 2 Cercanas",
        subtitle = "Las Malayas, Velasco Ibarra, La Loma",
        dropdownLabel = "Zona 2 Cercanas (Las Malayas / Loma Bonita) — Envío \$30 MXN",
        shortLabel = "Zona 2",
        shippingFee = 30.0,
        feeRangeLabel = "\$30.00 MXN",
        transitLabel = "Traslado del repartidor (Zona 2 Cercanas)",
        transitTime = "15–20 min",
        totalTime = "30–40 min",
        motoTaxiTotalLabel = "\$35.00 MXN"
    ),
    ZONE_3(
        id = 3,
        title = "Zona 3 Alejadas",
        subtitle = "San Isidro y comunidades (cotizado)",
        dropdownLabel = "Zona 3 Alejadas (San Isidro / Velasco Ibarra) — Envío \$35–\$40 MXN",
        shortLabel = "Zona 3",
        shippingFee = 35.0,
        feeRangeLabel = "\$35–\$40 MXN",
        transitLabel = "Traslado del repartidor (Zona 3 Alejadas)",
        transitTime = "20–25 min",
        totalTime = "35–45 min",
        motoTaxiTotalLabel = "\$40–\$45 MXN"
    )
}

enum class PaymentMethod(val title: String, val subtitle: String) {
    EFECTIVO("Efectivo al recibir", "Paga directo al repartidor"),
    TARJETA("Tarjeta / Mercado Pago", "Débito, crédito o pago digital seguro"),
    SPEI("Transferencia SPEI", "Te mostramos la CLABE al confirmar")
}

enum class GoPlusPlan(val label: String, val price: Double, val periodLabel: String, val formattedPrice: String) {
    MENSUAL("Plan Mensual", 99.0, "/mes", "\$99.00 MXN"),
    ANUAL("Plan Anual", 990.0, "/año", "\$990.00 MXN")
}

enum class ServiceType(val label: String) {
    ORDER("Pedido"),
    MANDADO("Mandado"),
    MOTOTAXI("Moto-taxi")
}

data class MenuItem(
    val id: String,
    val businessId: String,
    val name: String,
    val description: String,
    val shortNote: String,
    val price: Double,
    val imageUrl: String,
    val available: Boolean = true,
    val featured: Boolean = false,
    val featuredLabel: String = "Destacado"
)

data class Business(
    val id: String,
    val name: String,
    val categoryKey: String,
    val address: String,
    val description: String,
    val rating: Double,
    val reviewCount: Int,
    val hoursLabel: String,
    val kitchenNote: String,
    val etaLabel: String,
    val zoneLabel: String,
    val zoneFee: Double,
    val minOrder: Double,
    val imageUrl: String,
    val isBoosted: Boolean = false,
    val isOpen: Boolean = true,
    val isPaused: Boolean = false,
    val kitchenLoad: KitchenLoad = KitchenLoad.NORMAL,
    val searchKeywords: String,
    val menu: List<MenuItem>
)

data class CartEntry(
    val item: MenuItem,
    val quantity: Int
)

data class OrderRecord(
    val id: String,
    val serviceType: ServiceType,
    val title: String,
    val subtitle: String,
    val itemsSummary: String,
    val total: Double,
    val statusBadge: String,
    val isActive: Boolean = false,
    val hasEvidence: Boolean = false,
    val evidenceImageUrl: String? = null,
    val evidenceTitle: String? = null,
    val evidenceNote: String? = null,
    val rating: Double? = null,
    val reviewSubmitted: Boolean = false
)

data class CouponItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val code: String,
    val isBakery: Boolean = false,
    val discountAmount: Double = 0.0,
    val minOrder: Double = 0.0,
    val appliesToShipping: Boolean = false,
    val allowedZone: DeliveryZone? = null,
    val requiredBusinessId: String? = null,
    val applied: Boolean = false,
    val used: Boolean = false
)

data class MandadoState(
    val description: String = "",
    val pickupAddress: String = "Papelería El Águila, Calle Zaragoza #45",
    val extraStops: List<String> = listOf("Tortillería La Esperanza, Av. 1ro de Mayo"),
    val dropoffAddress: String = "Calle Hidalgo #142, Zona 1 Centro",
    val baseFee: Double = 25.0,
    val extraKmFee: Double = 5.0,
    val stopFee: Double = 10.0,
    val serviceFee: Double = 5.0
) {
    val totalEstimate: Double
        get() = baseFee + extraKmFee + (extraStops.size * stopFee) + serviceFee
}

data class ActiveOrderTracking(
    val orderNumber: String = "#AG-1042",
    val businessName: String = "Taquería El Portal",
    val itemsSummary: String = "1x Orden de 5 Tacos al Pastor, 1x Gringa de Pastor · Pago en efectivo",
    val totalAmount: Double = 170.0,
    val isDelivered: Boolean = false,
    val riderName: String = "Carlos Mendoza",
    val riderRating: String = "4.9",
    val riderPlate: String = "GUA-482-M",
    val etaText: String = "Llega en aprox. 12 min",
    val selectedStars: Int = 5,
    val selectedTip: Int = 10,
    val ratingSubmitted: Boolean = false,
    val evidenceImageUrl: String = "",
    val deliveryPin: String = ""
)

data class ActiveMototaxiRide(
    val folio: String = "#MT-2084",
    val zoneTitle: String = "Zona 1 Centro",
    val pickup: String = "Calle Hidalgo #142, Zona 1 Centro",
    val destination: String = "Jardín Principal, Acámbaro Centro",
    val distanceLabel: String = "1.4 km",
    val etaBadge: String = "Llega en 3 min",
    val pin: String = "",
    val fareAmount: Double = 25.0,
    val serviceFee: Double = 5.0,
    val paymentLabel: String = "Efectivo"
)

data class GoPlusState(
    val isActive: Boolean = true,
    val plan: GoPlusPlan = GoPlusPlan.MENSUAL,
    val paymentMethod: String = "SPEI",
    val freeDeliveriesTotal: Int = 4,
    val freeDeliveriesRemaining: Int = 2,
    val monthlySavings: Double = 75.0,
    val renewalDate: String = "23 ene 2027"
) {
    val isFreeDeliveryExhausted: Boolean
        get() = isActive && freeDeliveriesRemaining <= 0
}

data class AcambaroUiState(
    val userName: String = "Mariana",
    val userFullName: String = "Mariana López",
    val userPhone: String = "417 104 8290",
    val userAddress: String = "Calle Hidalgo #142",
    val userAddressDetail: String = "Calle Hidalgo #142, Col. Centro",
    val userAddressRef: String = "Portón verde frente a la papelería",
    val trustedContact: String = "Ana López · 417 109 3341 (Moto-taxi)",
    val selectedRole: UserRole = UserRole.CLIENTE,
    val notificationsEnabled: Boolean = true,
    val selectedZone: DeliveryZone = DeliveryZone.ZONE_1,
    val selectedPayment: PaymentMethod = PaymentMethod.EFECTIVO,
    val orderNotes: String = "",
    val businesses: List<Business> = emptyList(),
    val selectedBusinessId: String = "biz_portal",
    val cart: List<CartEntry> = emptyList(),
    val orders: List<OrderRecord> = emptyList(),
    val activeTracking: ActiveOrderTracking = ActiveOrderTracking(),
    val mandado: MandadoState = MandadoState(),
    val mototaxiZone: DeliveryZone = DeliveryZone.ZONE_1,
    val mototaxiPickup: String = "Calle Hidalgo #142, Zona 1 Centro",
    val mototaxiDestination: String = "Jardín Principal, Acámbaro Centro",
    val mototaxiPayment: PaymentMethod = PaymentMethod.EFECTIVO,
    val activeRide: ActiveMototaxiRide = ActiveMototaxiRide(),
    val goPlus: GoPlusState = GoPlusState(),
    val rewardPoints: Int = 320,
    val scratchRevealed: Boolean = false,
    val coupons: List<CouponItem> = emptyList(),
    val appliedCouponId: String? = null,
    val businessPanel: BusinessPanelState = BusinessPanelState(),
    val riderPanel: RiderPanelState = RiderPanelState(),
    // Backend / Auth / Realtime / Network states
    val userId: String? = null,
    val isBackendConfigured: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isAuthenticating: Boolean = false,
    val otpSent: Boolean = false,
    val otpError: String? = null,
    val authError: String? = null,
    val isLoadingData: Boolean = false,
    val networkError: String? = null,
    val sessionExpired: Boolean = false,
    val isUploadingPhoto: Boolean = false,
    val photoUploadError: String? = null,
    // Production: Payments, Live GPS, Account Deletion
    val isProcessingPayment: Boolean = false,
    val pendingPaymentCheckoutUrl: String? = null,
    val paymentFeedbackMessage: String? = null,
    val liveRiderLat: Double? = null,
    val liveRiderLng: Double? = null,
    val pickupLat: Double? = null,
    val pickupLng: Double? = null,
    val dropoffLat: Double? = null,
    val dropoffLng: Double? = null,
    val isRiderGpsActive: Boolean = false,
    val isDeletingAccount: Boolean = false
) {
    val cartItemCount: Int get() = cart.sumOf { it.quantity }
    val cartSubtotal: Double get() = cart.sumOf { it.item.price * it.quantity }
    val currentBusiness: Business
        get() = businesses.firstOrNull { it.id == selectedBusinessId }
            ?: businesses.firstOrNull()
            ?: Business(
                id = selectedBusinessId,
                name = "Cargando local…",
                categoryKey = "antojitos",
                address = "",
                description = "",
                rating = 0.0,
                reviewCount = 0,
                hoursLabel = "",
                kitchenNote = "",
                etaLabel = "",
                zoneLabel = "",
                zoneFee = selectedZone.shippingFee,
                minOrder = 0.0,
                imageUrl = "",
                searchKeywords = "",
                menu = emptyList()
            )
    val cartBusiness: Business?
        get() = cart.firstOrNull()?.let { entry -> businesses.firstOrNull { it.id == entry.item.businessId } }

    val canUseGoPlusFreeDelivery: Boolean
        get() = goPlus.isActive &&
            goPlus.freeDeliveriesRemaining > 0 &&
            selectedZone != DeliveryZone.ZONE_3 &&
            cartSubtotal >= 120.0

    val appliedCoupon: CouponItem?
        get() = appliedCouponId?.let { id -> coupons.firstOrNull { it.id == id && !it.used } }

    val couponIneligibilityReason: String?
        get() {
            val coupon = appliedCoupon ?: return null
            if (cart.isEmpty()) return "Agrega productos al carrito para aplicar ${coupon.code}."
            if (coupon.requiredBusinessId != null && cartBusiness?.id != coupon.requiredBusinessId) {
                val targetName = businesses.firstOrNull { it.id == coupon.requiredBusinessId }?.name ?: "ese local"
                return "El cupón ${coupon.code} aplica solo en $targetName."
            }
            if (cartSubtotal < coupon.minOrder) {
                val missing = coupon.minOrder - cartSubtotal
                return "Te faltan $${String.format(java.util.Locale.US, "%.2f", missing)} para usar ${coupon.code}."
            }
            if (coupon.allowedZone != null && selectedZone != coupon.allowedZone) {
                return "El cupón ${coupon.code} aplica solo en ${coupon.allowedZone.title}."
            }
            if (coupon.appliesToShipping && canUseGoPlusFreeDelivery) {
                return "Tu envío ya es gratis con Go Plus; este cupón quedará disponible para otro pedido."
            }
            return null
        }

    val isCouponEligible: Boolean
        get() = appliedCoupon != null && couponIneligibilityReason == null

    val deliveryFeeBeforeCoupon: Double
        get() = if (canUseGoPlusFreeDelivery) 0.0 else selectedZone.shippingFee

    val couponShippingDiscount: Double
        get() {
            val coupon = appliedCoupon ?: return 0.0
            if (!coupon.appliesToShipping || !isCouponEligible) return 0.0
            return coupon.discountAmount.coerceAtMost(deliveryFeeBeforeCoupon)
        }

    val couponSubtotalDiscount: Double
        get() {
            val coupon = appliedCoupon ?: return 0.0
            if (coupon.appliesToShipping || !isCouponEligible) return 0.0
            return coupon.discountAmount.coerceAtMost(cartSubtotal)
        }

    val couponDiscount: Double
        get() = couponShippingDiscount + couponSubtotalDiscount

    val deliveryFee: Double
        get() = (deliveryFeeBeforeCoupon - couponShippingDiscount).coerceAtLeast(0.0)

    val serviceFee: Double
        get() = if (goPlus.isActive) 0.0 else 5.0

    val goPlusSavings: Double
        get() = (if (canUseGoPlusFreeDelivery) selectedZone.shippingFee else 0.0) +
            (if (goPlus.isActive) 5.0 else 0.0)

    val cartSavings: Double
        get() = goPlusSavings + couponDiscount

    val cartTotal: Double
        get() = (cartSubtotal - couponSubtotalDiscount).coerceAtLeast(0.0) + deliveryFee + serviceFee
}

// Local / Negocio Panel Models
enum class BusinessOrderStatus(val label: String) {
    RECIBIDO("Recibidos"),
    PREPARANDO("Preparando"),
    REPARTIDOR("Repartidor aquí"),
    EN_CAMINO("Enviados hoy")
}

enum class KitchenLoad(val chipLabel: String, val badgeLabel: String, val mins: Int) {
    NORMAL("Normal (15m)", "Normal · 15 min", 15),
    LLENO("Lleno (+10m)", "Concurrido · +10 min", 25),
    SATURADO("Saturado (+20m)", "Saturado · +20 min", 35)
}

data class BusinessOrder(
    val id: String,
    val customerName: String,
    val amount: Double,
    val status: BusinessOrderStatus,
    val timestampLabel: String,
    val itemsLines: List<String>,
    val note: String = "",
    val prepMinutes: Int = 15,
    val riderName: String? = null,
    val deliveryCode: String? = null,
    val paymentLabel: String = "Efectivo",
    val isDispatchedToday: Boolean = false
)

data class BusinessMenuProduct(
    val id: String,
    val name: String,
    val price: Double,
    val category: String,
    val prepTime: String,
    val description: String,
    val imageUrl: String,
    val available: Boolean = true
)

data class DeliveredOrderEntry(
    val id: String,
    val customerName: String,
    val timeLabel: String,
    val riderName: String,
    val amount: Double,
    val paymentType: String, // "Efectivo" or "SPEI"
    val hasEvidence: Boolean = true
)

data class SettlementRecord(
    val id: String,
    val periodTitle: String,
    val depositSubtitle: String,
    val amount: Double,
    val statusLabel: String = "Pagado"
)

data class BusinessPanelState(
    val businessName: String = "Taquería El Portal",
    val soundAlertsEnabled: Boolean = true,
    val isKitchenPaused: Boolean = false,
    val kitchenLoad: KitchenLoad = KitchenLoad.NORMAL,
    val orders: List<BusinessOrder> = emptyList(),
    val menuProducts: List<BusinessMenuProduct> = emptyList(),
    val weeklySales: Double = 8450.0,
    val weeklyOrderCount: Int = 46,
    val pendingDepositAmount: Double = 2140.0,
    val clabeEnding: String = "•••• 4821",
    val bankName: String = "BBVA",
    val deliveredToday: List<DeliveredOrderEntry> = emptyList(),
    val settlements: List<SettlementRecord> = emptyList()
)

// Repartidor Panel Models
enum class RiderOfferType {
    MOTOTAXI,
    DELIVERY
}

data class RiderOffer(
    val id: String,
    val type: RiderOfferType,
    val badgeLabel: String,
    val payoutLabel: String,
    val ctaLabel: String,
    val routeTitle: String,
    val detailSubtitle: String,
    val isHighlighted: Boolean = false,
    val highlightGreen: Boolean = false,
    val orderId: String? = null
)

data class RiderWalletEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountLabel: String,
    val isMototaxi: Boolean = false
)

data class RiderPanelState(
    val riderName: String = "Carlos",
    val vehiclePlate: String = "GUA-482-M",
    val isOnline: Boolean = true,
    val ratingLabel: String = "4.9 (112)",
    val earningsToday: Double = 184.0,
    val servicesToday: Int = 9,
    val weeklyBalance: Double = 1280.0,
    val nextPayoutDate: String = "Lunes 28 dic",
    val clabeEnding: String = "•••• 9104",
    val deliveryWeeklyCount: Int = 38,
    val deliveryWeeklyAmount: Double = 940.0,
    val mototaxiWeeklyCount: Int = 17,
    val mototaxiWeeklyAmount: Double = 340.0,
    val offers: List<RiderOffer> = emptyList(),
    val walletHistory: List<RiderWalletEntry> = emptyList(),
    val activeServiceIsMototaxi: Boolean = false,
    val activeDeliveryOrderNumber: String = "#AG-1042",
    val expectedDeliveryPin: String = "",
    val deliveryPinInput: String = "",
    val deliveryPinVerified: Boolean = false,
    val deliveryPhotoCaptured: Boolean = false,
    val deliveryPhotoUri: String = "",
    val deliveryPhotoTimestamp: String = "Registrada hoy · Ubicación verificada",
    val deliveryNote: String = "",
    val deliveryConfirmed: Boolean = false,
    val helmetHandedOver: Boolean = true,
    val activeMototaxiFolio: String = "#MT-2084",
    val expectedBoardingPin: String = "",
    val boardingPinInput: String = "",
    val boardingPinVerified: Boolean = false,
    val mototaxiRideCompleted: Boolean = false
)
