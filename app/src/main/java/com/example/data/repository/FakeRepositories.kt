package com.example.data.repository

import com.example.data.SampleData
import com.example.model.Business
import com.example.model.BusinessOrder
import com.example.model.BusinessOrderStatus
import com.example.model.CartEntry
import com.example.model.CouponItem
import com.example.model.DeliveryZone
import com.example.model.GoPlusPlan
import com.example.model.GoPlusState
import com.example.model.KitchenLoad
import com.example.model.MenuItem
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.RiderOffer
import com.example.model.ServiceType
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class FakeAuthRepository(
    override val isConfigured: Boolean = false,
    private var profile: UserProfile? = UserProfile(
        id = "local-demo-user",
        role = UserRole.CLIENTE,
        fullName = "Mariana López",
        phone = "4171048290",
        emergencyContact = "Ana López · 417 109 3341"
    ),
    private val failWithError: String? = null
) : AuthRepository {

    private val _sessionExpired = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    override val sessionExpiredFlow: Flow<Boolean> = _sessionExpired.asSharedFlow()

    fun emitSessionExpired() {
        _sessionExpired.tryEmit(true)
    }

    fun setMockRole(role: UserRole) {
        profile = profile?.copy(role = role)
    }

    override suspend fun currentProfile(): RepoResult<UserProfile?> =
        failWithError?.let { RepoResult.Error(it, isSessionExpired = false) }
            ?: RepoResult.Success(profile)

    override suspend fun signInWithGoogleIdToken(
        idToken: String,
        rawNonce: String?
    ): RepoResult<UserProfile> =
        failWithError?.let { RepoResult.Error(it) }
            ?: RepoResult.Success(profile ?: UserProfile("u1", UserRole.CLIENTE, "Mariana López", "", ""))

    override suspend fun signInWithEmail(
        email: String,
        password: String
    ): RepoResult<UserProfile> {
        failWithError?.let { return RepoResult.Error(it) }
        if (email.isBlank() || password.length < 6) {
            return RepoResult.Error("Correo o contraseña inválidos.", isNetworkError = false)
        }
        return RepoResult.Success(profile ?: UserProfile("u1", UserRole.CLIENTE, email.substringBefore("@"), "", ""))
    }

    override suspend fun sendPhoneOtp(phoneE164: String): RepoResult<Unit> =
        failWithError?.let { RepoResult.Error(it) } ?: RepoResult.Success(Unit)

    override suspend fun verifyPhoneOtp(
        phoneE164: String,
        otpCode: String
    ): RepoResult<UserProfile> {
        failWithError?.let { return RepoResult.Error(it) }
        if (otpCode.length < 4) return RepoResult.Error("Código OTP inválido.", isNetworkError = false)
        val user = (profile ?: UserProfile("u1", UserRole.CLIENTE, "Mariana López", phoneE164, ""))
            .copy(phone = phoneE164)
        profile = user
        return RepoResult.Success(user)
    }

    override suspend fun updateProfile(
        fullName: String,
        phone: String,
        emergencyContact: String
    ): RepoResult<UserProfile> {
        val updated = (profile ?: UserProfile("u1", UserRole.CLIENTE, fullName, phone, emergencyContact))
            .copy(fullName = fullName, phone = phone, emergencyContact = emergencyContact)
        profile = updated
        return RepoResult.Success(updated)
    }

    override suspend fun signOut(): RepoResult<Unit> = RepoResult.Success(Unit)
}

class FakeBusinessRepository(
    initialBusinesses: List<Business> = SampleData.businesses
) : BusinessRepository {

    private val _businesses = MutableStateFlow(initialBusinesses)
    private val updates = MutableSharedFlow<BusinessRealtimeUpdate>(extraBufferCapacity = 4)

    fun pushRealtimeBusinesses(list: List<Business>) {
        _businesses.value = list
        updates.tryEmit(BusinessRealtimeUpdate(list))
    }

    override suspend fun fetchBusinesses(): RepoResult<List<Business>> =
        RepoResult.Success(_businesses.value)

    override suspend fun toggleBusinessPause(businessId: String, paused: Boolean): RepoResult<Unit> {
        val next = _businesses.value.map {
            if (it.id == businessId) it.copy(isPaused = paused) else it
        }
        pushRealtimeBusinesses(next)
        return RepoResult.Success(Unit)
    }

    override suspend fun updateKitchenLoad(businessId: String, load: KitchenLoad): RepoResult<Unit> {
        val next = _businesses.value.map {
            if (it.id == businessId) it.copy(kitchenLoad = load, kitchenNote = "Carga ${load.badgeLabel}") else it
        }
        pushRealtimeBusinesses(next)
        return RepoResult.Success(Unit)
    }

    override suspend fun toggleMenuItemAvailability(itemId: String, available: Boolean): RepoResult<Unit> {
        val next = _businesses.value.map { biz ->
            biz.copy(menu = biz.menu.map { if (it.id == itemId) it.copy(available = available) else it })
        }
        pushRealtimeBusinesses(next)
        return RepoResult.Success(Unit)
    }

    override suspend fun upsertMenuItem(
        businessId: String,
        editingId: String?,
        name: String,
        price: Double,
        prepTime: String,
        category: String,
        imageUrl: String,
        description: String
    ): RepoResult<MenuItem> {
        val id = editingId ?: "item_${System.currentTimeMillis()}"
        val saved = MenuItem(
            id = id,
            businessId = businessId,
            name = name,
            description = description,
            shortNote = description.take(28),
            price = price,
            imageUrl = imageUrl,
            available = true
        )
        val next = _businesses.value.map { biz ->
            if (biz.id != businessId) biz
            else {
                val updatedMenu = if (editingId != null) {
                    biz.menu.map { if (it.id == editingId) saved else it }
                } else {
                    listOf(saved) + biz.menu
                }
                biz.copy(menu = updatedMenu)
            }
        }
        pushRealtimeBusinesses(next)
        return RepoResult.Success(saved)
    }

    override suspend fun uploadMenuImage(
        fileName: String,
        bytes: ByteArray,
        mimeType: String
    ): RepoResult<String> = RepoResult.Success("local:tacos_pastor")

    override fun observeBusinesses(): Flow<BusinessRealtimeUpdate> = updates.asSharedFlow()
}

class FakeOrderRepository(
    private val pinGenerator: () -> String = { Random.nextInt(1000, 10000).toString() },
    initialCustomerOrders: List<OrderRecord> = SampleData.initialOrders,
    initialBusinessOrders: List<BusinessOrder> = SampleData.initialBusinessPanel.orders,
    initialOffers: List<RiderOffer> = SampleData.initialRiderPanel.offers
) : OrderRepository {

    private var customerOrders = initialCustomerOrders
    private var businessOrders = initialBusinessOrders
    private var riderOffers = initialOffers
    private val claimedOrderIds = mutableSetOf<String>()
    private val updates = MutableSharedFlow<OrdersRealtimeUpdate>(extraBufferCapacity = 4)

    fun pushRealtimeOrders(
        customer: List<OrderRecord>? = null,
        business: List<BusinessOrder>? = null,
        offers: List<RiderOffer>? = null
    ) {
        if (customer != null) customerOrders = customer
        if (business != null) businessOrders = business
        if (offers != null) riderOffers = offers
        updates.tryEmit(OrdersRealtimeUpdate(customerOrders, businessOrders, riderOffers))
    }

    override suspend fun fetchCustomerOrders(): RepoResult<List<OrderRecord>> =
        RepoResult.Success(customerOrders)

    override suspend fun fetchBusinessOrders(businessId: String): RepoResult<List<BusinessOrder>> =
        RepoResult.Success(businessOrders)

    override suspend fun fetchRiderOffers(): RepoResult<List<RiderOffer>> =
        RepoResult.Success(riderOffers)

    override suspend fun placeFoodOrder(
        businessId: String,
        cart: List<CartEntry>,
        zone: DeliveryZone,
        dropoffAddress: String,
        paymentMethod: PaymentMethod,
        notes: String,
        couponId: String?
    ): RepoResult<PlacedOrderResult> {
        val pin = pinGenerator()
        val id = "#AG-${1043 + customerOrders.size}"
        val subtotal = cart.sumOf { it.item.price * it.quantity }
        return RepoResult.Success(
            PlacedOrderResult(
                orderId = id,
                deliveryPin = pin,
                total = subtotal + zone.shippingFee,
                deliveryFee = zone.shippingFee,
                serviceFee = 0.0,
                discountAmount = 0.0,
                usedCouponId = couponId,
                usedGoPlusFree = false
            )
        )
    }

    override suspend fun placeServiceOrder(
        serviceType: ServiceType,
        zone: DeliveryZone,
        pickupAddress: String,
        dropoffAddress: String,
        itemsSummary: String,
        paymentMethod: PaymentMethod,
        extraStops: Int
    ): RepoResult<PlacedOrderResult> {
        val pin = pinGenerator()
        val prefix = if (serviceType == ServiceType.MOTOTAXI) "#MT-" else "#MN-"
        val id = "$prefix${2085 + customerOrders.size}"
        return RepoResult.Success(
            PlacedOrderResult(
                orderId = id,
                deliveryPin = pin,
                total = zone.shippingFee + 5.0 + (extraStops * 10.0),
                deliveryFee = 0.0,
                serviceFee = 5.0,
                discountAmount = 0.0,
                usedCouponId = null,
                usedGoPlusFree = false
            )
        )
    }

    override suspend fun advanceBusinessOrderStatus(
        orderId: String,
        status: BusinessOrderStatus,
        prepMinutes: Int
    ): RepoResult<Unit> = RepoResult.Success(Unit)

    override suspend fun rejectBusinessOrder(orderId: String): RepoResult<Unit> =
        RepoResult.Success(Unit)

    override suspend fun claimOrder(orderId: String): RepoResult<String> {
        synchronized(claimedOrderIds) {
            if (!claimedOrderIds.add(orderId)) {
                return RepoResult.Error(
                    message = "Otro repartidor ya aceptó este pedido.",
                    isNetworkError = false
                )
            }
        }
        riderOffers = riderOffers.filterNot { it.id == orderId || it.orderId == orderId }
        updates.tryEmit(OrdersRealtimeUpdate(riderOffers = riderOffers))
        return RepoResult.Success(orderId)
    }

    override suspend fun completeOrderWithPin(
        orderId: String,
        pin: String,
        evidenceUrl: String?,
        deliveryNote: String
    ): RepoResult<String> = RepoResult.Success("ENTREGADO")

    override suspend fun uploadDeliveryEvidence(
        orderId: String,
        bytes: ByteArray,
        mimeType: String
    ): RepoResult<String> = RepoResult.Success("https://storage.example/delivery-evidence/$orderId.jpg")

    override suspend fun submitOrderReview(
        orderId: String,
        stars: Int,
        tipAmount: Double
    ): RepoResult<Unit> = RepoResult.Success(Unit)

    override fun observeOrders(businessId: String): Flow<OrdersRealtimeUpdate> =
        updates.asSharedFlow()
}

class FakePromoRepository(
    initialCoupons: List<CouponItem> = SampleData.initialCoupons,
    initialGoPlus: GoPlusState = GoPlusState()
) : PromoRepository {

    private val coupons = MutableStateFlow(initialCoupons)
    private val goPlus = MutableStateFlow(initialGoPlus)

    override suspend fun fetchCoupons(): RepoResult<List<CouponItem>> =
        RepoResult.Success(coupons.value)

    override suspend fun revealScratchCoupon(): RepoResult<CouponItem> {
        val created = CouponItem(
            id = "cpn_acambaro25",
            title = "Premio: \$25 MXN de envío",
            subtitle = "Válido en Zona 1 Centro · Código: ACAMBARO25",
            code = "ACAMBARO25",
            discountAmount = 25.0,
            minOrder = 0.0,
            appliesToShipping = true,
            allowedZone = DeliveryZone.ZONE_1
        )
        coupons.value = listOf(created) + coupons.value
        return RepoResult.Success(created)
    }

    override suspend fun fetchGoPlus(): RepoResult<GoPlusState> =
        RepoResult.Success(goPlus.asStateFlow().value)

    override suspend fun activateGoPlus(
        plan: GoPlusPlan,
        paymentMethod: String
    ): RepoResult<GoPlusState> {
        val next = goPlus.value.copy(
            isActive = true,
            plan = plan,
            paymentMethod = paymentMethod,
            freeDeliveriesRemaining = if (!goPlus.value.isActive) 4 else goPlus.value.freeDeliveriesRemaining
        )
        goPlus.value = next
        return RepoResult.Success(next)
    }

    override suspend fun pauseGoPlus(): RepoResult<GoPlusState> {
        val next = goPlus.value.copy(isActive = false)
        goPlus.value = next
        return RepoResult.Success(next)
    }
}
