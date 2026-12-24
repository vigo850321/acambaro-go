package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.example.data.AppContainer
import com.example.data.DesignAssets
import com.example.data.SampleData
import com.example.data.repository.RepoResult
import com.example.data.repository.UserProfile
import com.example.data.repository.toBusinessMenuProduct
import com.example.data.supabase.ProductionServices
import com.example.location.GeoPoint
import com.example.location.LocationTracker
import com.example.notifications.AcambaroFirebaseMessagingService
import com.example.model.AcambaroUiState
import com.example.model.ActiveMototaxiRide
import com.example.model.ActiveOrderTracking
import com.example.model.Business
import com.example.model.BusinessMenuProduct
import com.example.model.BusinessOrder
import com.example.model.BusinessOrderStatus
import com.example.model.CartEntry
import com.example.model.CouponItem
import com.example.model.DeliveredOrderEntry
import com.example.model.DeliveryZone
import com.example.model.GoPlusPlan
import com.example.model.KitchenLoad
import com.example.model.MenuItem
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.RiderOffer
import com.example.model.RiderOfferType
import com.example.model.RiderWalletEntry
import com.example.model.ServiceType
import com.example.model.UserRole
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

class AcambaroViewModel(
    private val container: AppContainer,
    private val pinGenerator: () -> String = { Random.nextInt(1000, 10000).toString() }
) : ViewModel() {

    constructor() : this(
        container = AppContainer.default(),
        pinGenerator = { Random.nextInt(1000, 10000).toString() }
    )

    constructor(pinGenerator: () -> String) : this(
        container = AppContainer.fake(),
        pinGenerator = pinGenerator
    )

    private val initialDeliveryPin = pinGenerator()
    private val initialMototaxiPin = pinGenerator()

    private val _uiState = MutableStateFlow(
        if (container.isSupabaseEnabled) {
            AcambaroUiState(
                isBackendConfigured = true,
                isLoadingData = true
            )
        } else {
            AcambaroUiState(
                isBackendConfigured = false,
                businesses = SampleData.businesses,
                cart = SampleData.initialCart,
                orders = SampleData.initialOrders,
                coupons = SampleData.initialCoupons,
                activeTracking = SampleData.initialTracking.copy(deliveryPin = initialDeliveryPin),
                activeRide = ActiveMototaxiRide(pin = initialMototaxiPin),
                businessPanel = SampleData.initialBusinessPanel.copy(
                    orders = SampleData.initialBusinessPanel.orders.map { order ->
                        if (order.id == "#AG-1041" && order.deliveryCode == null) {
                            order.copy(deliveryCode = "#$initialDeliveryPin")
                        } else {
                            order
                        }
                    }
                ),
                riderPanel = SampleData.initialRiderPanel.copy(
                    activeDeliveryOrderNumber = SampleData.initialTracking.orderNumber,
                    expectedDeliveryPin = initialDeliveryPin,
                    activeMototaxiFolio = "#MT-2084",
                    expectedBoardingPin = initialMototaxiPin
                )
            )
        }
    )
    val uiState: StateFlow<AcambaroUiState> = _uiState.asStateFlow()

    private var sessionJob: Job? = null
    private var businessRealtimeJob: Job? = null
    private var ordersRealtimeJob: Job? = null
    private var riderLocationPushJob: Job? = null
    private var riderLocationObserveJob: Job? = null
    private var realtimePausedInBackground: Boolean = false

    init {
        if (container.isSupabaseEnabled) {
            observeSessionStatus()
            refreshFromBackend()
            startBusinessRealtimeSubscription()
        }
    }

    private fun observeSessionStatus() {
        sessionJob?.cancel()
        sessionJob = viewModelScope.launch {
            container.authRepository.sessionExpiredFlow.collect { expired ->
                if (expired && _uiState.value.isAuthenticated) {
                    stopOrdersRealtimeSubscription()
                    _uiState.update {
                        it.copy(
                            isAuthenticated = false,
                            sessionExpired = true,
                            networkError = "Tu sesión expiró. Vuelve a iniciar sesión."
                        )
                    }
                }
            }
        }
    }

    fun startRealtimeSubscriptions() {
        if (!container.isSupabaseEnabled) return
        startBusinessRealtimeSubscription()
        if (_uiState.value.isAuthenticated) {
            startOrdersRealtimeSubscription()
        }
    }

    fun pauseRealtimeSubscriptions() {
        if (!container.isSupabaseEnabled) return
        realtimePausedInBackground = true
        businessRealtimeJob?.cancel()
        businessRealtimeJob = null
        stopOrdersRealtimeSubscription()
    }

    fun resumeRealtimeSubscriptions() {
        if (!container.isSupabaseEnabled) return
        val shouldRefresh = realtimePausedInBackground
        realtimePausedInBackground = false
        startRealtimeSubscriptions()
        if (shouldRefresh) {
            refreshFromBackend()
        }
    }

    private fun startBusinessRealtimeSubscription() {
        if (!container.isSupabaseEnabled || businessRealtimeJob?.isActive == true) return
        businessRealtimeJob = viewModelScope.launch {
            container.businessRepository.observeBusinesses().collect { update ->
                applyBusinessesUpdate(update.businesses)
            }
        }
    }

    private fun startOrdersRealtimeSubscription() {
        if (!container.isSupabaseEnabled || ordersRealtimeJob?.isActive == true) return
        ordersRealtimeJob = viewModelScope.launch {
            container.orderRepository.observeOrders("biz_portal").collect { update ->
                _uiState.update { state ->
                    state.copy(
                        orders = update.customerOrders ?: state.orders,
                        businessPanel = if (update.businessOrders != null) {
                            state.businessPanel.copy(orders = update.businessOrders)
                        } else {
                            state.businessPanel
                        },
                        riderPanel = if (update.riderOffers != null) {
                            state.riderPanel.copy(offers = update.riderOffers)
                        } else {
                            state.riderPanel
                        }
                    )
                }
            }
        }
    }

    private fun stopOrdersRealtimeSubscription() {
        ordersRealtimeJob?.cancel()
        ordersRealtimeJob = null
    }

    fun refreshFromBackend() {
        if (!container.isSupabaseEnabled) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingData = true, networkError = null) }
            val profileRes = container.authRepository.currentProfile()
            val bizRes = container.businessRepository.fetchBusinesses()
            val custOrdersRes = container.orderRepository.fetchCustomerOrders()
            val bizOrdersRes = container.orderRepository.fetchBusinessOrders("biz_portal")
            val offersRes = container.orderRepository.fetchRiderOffers()
            val couponsRes = container.promoRepository.fetchCoupons()
            val goPlusRes = container.promoRepository.fetchGoPlus()

            val firstError = listOf(profileRes, bizRes, custOrdersRes, couponsRes, goPlusRes)
                .filterIsInstance<RepoResult.Error>()
                .firstOrNull()

            _uiState.update { state ->
                val profile = (profileRes as? RepoResult.Success)?.data
                val loadedBusinesses = (bizRes as? RepoResult.Success)?.data ?: state.businesses
                val portalMenu = loadedBusinesses.firstOrNull { it.id == "biz_portal" }?.menu
                    ?.map { it.toBusinessMenuProduct() } ?: state.businessPanel.menuProducts
                val portalBiz = loadedBusinesses.firstOrNull { it.id == "biz_portal" }
                val resolvedAuthenticated = when (profileRes) {
                    is RepoResult.Success -> profileRes.data != null
                    is RepoResult.Error -> if (profileRes.isSessionExpired) false else state.isAuthenticated
                }
                state.copy(
                    isLoadingData = false,
                    userId = profile?.id ?: state.userId,
                    userFullName = profile?.fullName?.ifBlank { state.userFullName } ?: state.userFullName,
                    userName = profile?.fullName?.substringBefore(" ")?.ifBlank { state.userName } ?: state.userName,
                    userPhone = profile?.phone?.ifBlank { state.userPhone } ?: state.userPhone,
                    trustedContact = profile?.emergencyContact?.ifBlank { state.trustedContact } ?: state.trustedContact,
                    selectedRole = profile?.role ?: state.selectedRole,
                    isAuthenticated = resolvedAuthenticated,
                    businesses = loadedBusinesses,
                    orders = (custOrdersRes as? RepoResult.Success)?.data ?: state.orders,
                    coupons = (couponsRes as? RepoResult.Success)?.data ?: state.coupons,
                    goPlus = (goPlusRes as? RepoResult.Success)?.data ?: state.goPlus,
                    businessPanel = state.businessPanel.copy(
                        isKitchenPaused = portalBiz?.isPaused ?: state.businessPanel.isKitchenPaused,
                        kitchenLoad = portalBiz?.kitchenLoad ?: state.businessPanel.kitchenLoad,
                        menuProducts = portalMenu,
                        orders = (bizOrdersRes as? RepoResult.Success)?.data ?: state.businessPanel.orders
                    ),
                    riderPanel = state.riderPanel.copy(
                        offers = (offersRes as? RepoResult.Success)?.data ?: state.riderPanel.offers
                    ),
                    networkError = firstError?.message,
                    sessionExpired = firstError?.isSessionExpired == true
                )
            }
            if (_uiState.value.isAuthenticated) {
                startOrdersRealtimeSubscription()
            } else {
                stopOrdersRealtimeSubscription()
            }
        }
    }

    private fun applyBusinessesUpdate(businesses: List<Business>) {
        _uiState.update { state ->
            val portal = businesses.firstOrNull { it.id == "biz_portal" }
            val updatedCart = state.cart.mapNotNull { entry ->
                val fresh = businesses.flatMap { it.menu }.firstOrNull { it.id == entry.item.id }
                if (fresh == null || !fresh.available) null else entry.copy(item = fresh)
            }
            state.copy(
                businesses = businesses,
                cart = updatedCart,
                businessPanel = state.businessPanel.copy(
                    isKitchenPaused = portal?.isPaused ?: state.businessPanel.isKitchenPaused,
                    kitchenLoad = portal?.kitchenLoad ?: state.businessPanel.kitchenLoad,
                    menuProducts = portal?.menu?.map { it.toBusinessMenuProduct() } ?: state.businessPanel.menuProducts
                )
            )
        }
    }

    fun dismissNetworkError() {
        _uiState.update { it.copy(networkError = null, photoUploadError = null) }
    }

    fun clearSessionExpiredFlag() {
        _uiState.update { it.copy(sessionExpired = false) }
    }

    // -------------------------------------------------------------------------
    // Authentication (Google Sign-In IDToken & Phone OTP via Supabase Auth)
    // -------------------------------------------------------------------------
    fun signInWithGoogleIdToken(
        idToken: String,
        rawNonce: String? = null,
        onAuthenticated: (UserRole) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true, authError = null, sessionExpired = false) }
            when (val res = container.authRepository.signInWithGoogleIdToken(idToken, rawNonce)) {
                is RepoResult.Success -> {
                    applySignedInProfile(res.data)
                    if (container.isSupabaseEnabled) refreshFromBackend()
                    onAuthenticated(res.data.role)
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isAuthenticating = false, authError = res.message) }
                }
            }
        }
    }

    fun signInWithEmail(
        email: String,
        password: String,
        onAuthenticated: (UserRole) -> Unit
    ) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(authError = "Ingresa un correo electrónico válido.") }
            return
        }
        if (password.isBlank()) {
            _uiState.update { it.copy(authError = "Ingresa tu contraseña.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true, authError = null, otpError = null, sessionExpired = false) }
            when (val res = container.authRepository.signInWithEmail(cleanEmail, password)) {
                is RepoResult.Success -> {
                    applySignedInProfile(res.data)
                    if (container.isSupabaseEnabled) refreshFromBackend()
                    onAuthenticated(res.data.role)
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isAuthenticating = false, authError = res.message) }
                }
            }
        }
    }

    fun sendPhoneOtp(phoneInput: String) {
        val digits = phoneInput.filter { it.isDigit() }.take(10)
        if (digits.length < 10) {
            _uiState.update { it.copy(otpError = "Ingresa un número válido de 10 dígitos.") }
            return
        }
        val phoneE164 = "+52$digits"
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true, otpError = null, authError = null) }
            when (val res = container.authRepository.sendPhoneOtp(phoneE164)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            userPhone = digits,
                            isAuthenticating = false,
                            otpSent = true,
                            otpError = null
                        )
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isAuthenticating = false, otpError = res.message) }
                }
            }
        }
    }

    fun verifyPhoneOtp(otpCode: String, onAuthenticated: (UserRole) -> Unit) {
        val digits = _uiState.value.userPhone.filter { it.isDigit() }
        val cleanOtp = otpCode.filter { it.isDigit() }.take(6)
        if (cleanOtp.length < 4) {
            _uiState.update { it.copy(otpError = "Ingresa el código OTP de 6 dígitos.") }
            return
        }
        val phoneE164 = "+52$digits"
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthenticating = true, otpError = null, authError = null) }
            when (val res = container.authRepository.verifyPhoneOtp(phoneE164, cleanOtp)) {
                is RepoResult.Success -> {
                    applySignedInProfile(res.data)
                    if (container.isSupabaseEnabled) refreshFromBackend()
                    onAuthenticated(res.data.role)
                }
                is RepoResult.Error -> {
                    _uiState.update { it.copy(isAuthenticating = false, otpError = res.message) }
                }
            }
        }
    }

    fun resetOtpFlow() {
        _uiState.update { it.copy(otpSent = false, otpError = null, authError = null) }
    }

    fun signOut(onSignedOut: () -> Unit = {}) {
        viewModelScope.launch {
            stopOrdersRealtimeSubscription()
            container.authRepository.signOut()
            _uiState.update {
                it.copy(
                    isAuthenticated = false,
                    userId = null,
                    otpSent = false,
                    sessionExpired = false,
                    authError = null
                )
            }
            onSignedOut()
        }
    }

    private fun applySignedInProfile(profile: UserProfile) {
        _uiState.update {
            it.copy(
                userId = profile.id,
                selectedRole = profile.role,
                userFullName = profile.fullName.ifBlank { it.userFullName },
                userName = profile.fullName.substringBefore(" ").ifBlank { it.userName },
                userPhone = profile.phone.removePrefix("+52").ifBlank { it.userPhone },
                trustedContact = profile.emergencyContact.ifBlank { it.trustedContact },
                isAuthenticated = true,
                isAuthenticating = false,
                otpSent = false,
                otpError = null,
                authError = null,
                sessionExpired = false
            )
        }
    }

    // -------------------------------------------------------------------------
    // Core Customer Actions
    // -------------------------------------------------------------------------
    fun selectRole(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role) }
    }

    fun updateUserPhone(phone: String) {
        val digits = phone.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(userPhone = digits, otpError = null) }
    }

    fun selectZone(zone: DeliveryZone) {
        _uiState.update { it.copy(selectedZone = zone) }
    }

    fun selectPayment(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPayment = method) }
    }

    fun updateOrderNotes(notes: String) {
        _uiState.update { it.copy(orderNotes = notes) }
    }

    fun selectBusiness(businessId: String) {
        _uiState.update { it.copy(selectedBusinessId = businessId) }
    }

    fun addToCart(item: MenuItem) {
        if (!item.available) return
        _uiState.update { state ->
            val currentBizId = state.cart.firstOrNull()?.item?.businessId
            val baseCart = if (currentBizId != null && currentBizId != item.businessId) {
                emptyList()
            } else {
                state.cart
            }
            val existing = baseCart.firstOrNull { it.item.id == item.id }
            val updatedCart = if (existing != null) {
                baseCart.map {
                    if (it.item.id == item.id) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                baseCart + CartEntry(item = item, quantity = 1)
            }
            state.copy(cart = updatedCart)
        }
    }

    fun decrementCartItem(itemId: String) {
        _uiState.update { state ->
            val updated = state.cart.mapNotNull { entry ->
                if (entry.item.id == itemId) {
                    if (entry.quantity > 1) entry.copy(quantity = entry.quantity - 1) else null
                } else {
                    entry
                }
            }
            state.copy(cart = updated)
        }
    }

    fun incrementCartItem(itemId: String) {
        _uiState.update { state ->
            val updated = state.cart.map { entry ->
                if (entry.item.id == itemId) entry.copy(quantity = entry.quantity + 1) else entry
            }
            state.copy(cart = updated)
        }
    }

    fun confirmFoodOrder(): Boolean {
        val snapshot = _uiState.value
        if (snapshot.cart.isEmpty()) return false
        val biz = snapshot.cartBusiness ?: snapshot.currentBusiness
        if (biz.isPaused) {
            _uiState.update {
                it.copy(networkError = "${biz.name} pausó temporalmente la recepción de pedidos.")
            }
            return false
        }

        val summary = snapshot.cart.joinToString(", ") { "${it.quantity}x ${it.item.name}" }
        val payLabel = if (snapshot.selectedPayment == PaymentMethod.EFECTIVO) "Pago en efectivo" else "Transferencia SPEI"
        val newId = "#AG-${1043 + snapshot.orders.size}"
        val total = snapshot.cartTotal
        val pin = pinGenerator()
        val couponWasRedeemed = snapshot.appliedCoupon != null && snapshot.couponDiscount > 0.0
        val redeemedCouponId = if (couponWasRedeemed) snapshot.appliedCouponId else null
        val usedFreeDelivery = snapshot.canUseGoPlusFreeDelivery
        val cartCopy = snapshot.cart
        val zoneCopy = snapshot.selectedZone
        val paymentCopy = snapshot.selectedPayment
        val notesCopy = snapshot.orderNotes
        val dropoffCopy = snapshot.userAddressDetail

        _uiState.update { state ->
            val updatedCoupons = state.coupons.map { coupon ->
                when {
                    coupon.id == redeemedCouponId -> coupon.copy(used = true, applied = false)
                    coupon.id == state.appliedCouponId -> coupon.copy(applied = false)
                    else -> coupon
                }
            }
            val newOrder = OrderRecord(
                id = newId,
                serviceType = ServiceType.ORDER,
                title = biz.name,
                subtitle = "Pedido $newId · Ahora",
                itemsSummary = summary,
                total = total,
                statusBadge = "En camino",
                isActive = true
            )
            val newTracking = ActiveOrderTracking(
                orderNumber = newId,
                businessName = biz.name,
                itemsSummary = "$summary · $payLabel",
                totalAmount = total,
                isDelivered = false,
                etaText = "Llega en aprox. ${zoneCopy.transitTime}",
                evidenceImageUrl = biz.imageUrl,
                deliveryPin = pin
            )
            val remaining = if (usedFreeDelivery) {
                (state.goPlus.freeDeliveriesRemaining - 1).coerceAtLeast(0)
            } else {
                state.goPlus.freeDeliveriesRemaining
            }
            val newBusinessOrder = if (biz.id == "biz_portal") {
                BusinessOrder(
                    id = newId,
                    customerName = state.userName,
                    amount = state.cartSubtotal,
                    status = BusinessOrderStatus.RECIBIDO,
                    timestampLabel = "¡NUEVO PEDIDO! · Ahora",
                    itemsLines = cartCopy.map { "${it.quantity}x ${it.item.name} ($${it.item.price.toInt()})" },
                    note = notesCopy.ifBlank { "Pago: $payLabel" },
                    prepMinutes = state.businessPanel.kitchenLoad.mins,
                    deliveryCode = "#$pin",
                    paymentLabel = if (paymentCopy == PaymentMethod.EFECTIVO) "Efectivo" else "SPEI"
                )
            } else null
            state.copy(
                cart = emptyList(),
                orderNotes = "",
                coupons = updatedCoupons,
                appliedCouponId = null,
                activeTracking = newTracking,
                orders = listOf(newOrder) + state.orders.map { it.copy(isActive = false) },
                goPlus = state.goPlus.copy(
                    freeDeliveriesRemaining = remaining,
                    monthlySavings = state.goPlus.monthlySavings + state.cartSavings
                ),
                businessPanel = if (newBusinessOrder != null) {
                    state.businessPanel.copy(orders = listOf(newBusinessOrder) + state.businessPanel.orders)
                } else {
                    state.businessPanel
                },
                riderPanel = state.riderPanel.copy(
                    activeDeliveryOrderNumber = newId,
                    expectedDeliveryPin = pin,
                    deliveryPinInput = "",
                    deliveryPinVerified = false,
                    deliveryPhotoCaptured = false,
                    deliveryPhotoUri = "",
                    deliveryConfirmed = false
                )
            )
        }

        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                when (
                    val res = container.orderRepository.placeFoodOrder(
                        businessId = biz.id,
                        cart = cartCopy,
                        zone = zoneCopy,
                        dropoffAddress = dropoffCopy,
                        paymentMethod = paymentCopy,
                        notes = notesCopy,
                        couponId = redeemedCouponId
                    )
                ) {
                    is RepoResult.Success -> {
                        val server = res.data
                        _uiState.update { state ->
                            state.copy(
                                activeTracking = state.activeTracking.copy(
                                    orderNumber = server.orderId,
                                    deliveryPin = server.deliveryPin,
                                    totalAmount = server.total
                                ),
                                riderPanel = state.riderPanel.copy(
                                    activeDeliveryOrderNumber = server.orderId,
                                    expectedDeliveryPin = server.deliveryPin
                                )
                            )
                        }
                        refreshFromBackend()
                    }
                    is RepoResult.Error -> {
                        _uiState.update {
                            it.copy(
                                networkError = res.message,
                                sessionExpired = res.isSessionExpired
                            )
                        }
                    }
                }
            }
        }
        return true
    }

    fun setTrackingDelivered(isDelivered: Boolean) {
        _uiState.update { state ->
            state.copy(
                activeTracking = state.activeTracking.copy(
                    isDelivered = isDelivered,
                    etaText = if (isDelivered) "Entregado hoy · 19:58" else "Llega en aprox. 12 min"
                )
            )
        }
    }

    fun selectTrackingStars(stars: Int) {
        _uiState.update { it.copy(activeTracking = it.activeTracking.copy(selectedStars = stars)) }
    }

    fun selectTrackingTip(tip: Int) {
        _uiState.update { it.copy(activeTracking = it.activeTracking.copy(selectedTip = tip)) }
    }

    fun submitTrackingRating() {
        val current = _uiState.value.activeTracking
        _uiState.update { it.copy(activeTracking = it.activeTracking.copy(ratingSubmitted = true)) }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.orderRepository.submitOrderReview(
                    orderId = current.orderNumber,
                    stars = current.selectedStars,
                    tipAmount = current.selectedTip.toDouble()
                )
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    // Mandado actions
    fun updateMandadoDescription(text: String) {
        _uiState.update { it.copy(mandado = it.mandado.copy(description = text)) }
    }

    fun updateMandadoPickup(text: String) {
        _uiState.update { it.copy(mandado = it.mandado.copy(pickupAddress = text)) }
    }

    fun updateMandadoDropoff(text: String) {
        _uiState.update { it.copy(mandado = it.mandado.copy(dropoffAddress = text)) }
    }

    fun updateMandadoStop(index: Int, text: String) {
        _uiState.update { state ->
            val updated = state.mandado.extraStops.toMutableList()
            if (index in updated.indices) updated[index] = text
            state.copy(mandado = state.mandado.copy(extraStops = updated))
        }
    }

    fun addMandadoStop() {
        _uiState.update { state ->
            if (state.mandado.extraStops.size >= 4) return@update state
            state.copy(mandado = state.mandado.copy(extraStops = state.mandado.extraStops + ""))
        }
    }

    fun removeMandadoStop(index: Int) {
        _uiState.update { state ->
            val updated = state.mandado.extraStops.toMutableList()
            if (index in updated.indices) updated.removeAt(index)
            state.copy(mandado = state.mandado.copy(extraStops = updated))
        }
    }

    fun confirmMandadoOrder() {
        val m = _uiState.value.mandado
        val newId = "#MN-${420 + _uiState.value.orders.size}"
        val desc = m.description.ifBlank { "Mandado personalizado en Acámbaro" }
        val pin = pinGenerator()
        _uiState.update { state ->
            val newOrder = OrderRecord(
                id = newId,
                serviceType = ServiceType.MANDADO,
                title = "Mandado $newId",
                subtitle = "En curso · Ahora · ${String.format(Locale.US, "$%.2f MXN", m.totalEstimate)}",
                itemsSummary = "${m.pickupAddress} → ${m.dropoffAddress}",
                total = m.totalEstimate,
                statusBadge = "En camino",
                isActive = true
            )
            val newTracking = ActiveOrderTracking(
                orderNumber = newId,
                businessName = "Servicio de Mandados",
                itemsSummary = "$desc · Pago en efectivo",
                totalAmount = m.totalEstimate,
                isDelivered = false,
                etaText = "Llega en aprox. 18 min",
                evidenceImageUrl = DesignAssets.ONBOARDING_STREET_URL,
                deliveryPin = pin
            )
            state.copy(
                activeTracking = newTracking,
                orders = listOf(newOrder) + state.orders.map { it.copy(isActive = false) },
                riderPanel = state.riderPanel.copy(
                    activeDeliveryOrderNumber = newId,
                    expectedDeliveryPin = pin,
                    deliveryPinInput = "",
                    deliveryPinVerified = false,
                    deliveryPhotoCaptured = false,
                    deliveryPhotoUri = "",
                    deliveryConfirmed = false
                )
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.orderRepository.placeServiceOrder(
                    serviceType = ServiceType.MANDADO,
                    zone = _uiState.value.selectedZone,
                    pickupAddress = m.pickupAddress,
                    dropoffAddress = m.dropoffAddress,
                    itemsSummary = desc,
                    paymentMethod = _uiState.value.selectedPayment,
                    extraStops = m.extraStops.size
                )
                if (res is RepoResult.Success) {
                    _uiState.update { state ->
                        state.copy(
                            activeTracking = state.activeTracking.copy(
                                orderNumber = res.data.orderId,
                                deliveryPin = res.data.deliveryPin,
                                totalAmount = res.data.total
                            ),
                            riderPanel = state.riderPanel.copy(
                                activeDeliveryOrderNumber = res.data.orderId,
                                expectedDeliveryPin = res.data.deliveryPin
                            )
                        )
                    }
                } else if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun submitOrderReview(orderId: String) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.map {
                    if (it.id == orderId) it.copy(reviewSubmitted = true, rating = 5.0) else it
                }
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.orderRepository.submitOrderReview(orderId, 5, 0.0)
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    // Moto-taxi actions
    fun updateMototaxiPickup(text: String) {
        _uiState.update { it.copy(mototaxiPickup = text) }
    }

    fun updateMototaxiDestination(text: String) {
        _uiState.update { it.copy(mototaxiDestination = text) }
    }

    fun selectMototaxiZone(zone: DeliveryZone) {
        _uiState.update { it.copy(mototaxiZone = zone) }
    }

    fun selectMototaxiPayment(method: PaymentMethod) {
        _uiState.update { it.copy(mototaxiPayment = method) }
    }

    fun requestMototaxiRide() {
        val snap = _uiState.value
        val zone = snap.mototaxiZone
        val newFolio = "#MT-${2085 + snap.orders.size}"
        val payLabel = if (snap.mototaxiPayment == PaymentMethod.EFECTIVO) "Efectivo" else "SPEI"
        val pin = pinGenerator()
        val pickup = snap.mototaxiPickup.ifBlank { "Calle Hidalgo #142, Zona 1 Centro" }
        val destination = snap.mototaxiDestination.ifBlank { "Jardín Principal, Acámbaro Centro" }

        _uiState.update { state ->
            val newRide = ActiveMototaxiRide(
                folio = newFolio,
                zoneTitle = zone.title,
                pickup = pickup,
                destination = destination,
                distanceLabel = when (zone) {
                    DeliveryZone.ZONE_1 -> "1.4 km"
                    DeliveryZone.ZONE_2 -> "2.8 km"
                    DeliveryZone.ZONE_3 -> "4.6 km"
                },
                etaBadge = "Llega en 3 min",
                pin = pin,
                fareAmount = zone.shippingFee,
                serviceFee = 5.0,
                paymentLabel = payLabel
            )
            val newRecord = OrderRecord(
                id = newFolio,
                serviceType = ServiceType.MOTOTAXI,
                title = "Viaje $newFolio",
                subtitle = "En camino · Ahora · ${String.format(Locale.US, "$%.2f MXN", zone.shippingFee + 5.0)}",
                itemsSummary = "${newRide.pickup} → ${newRide.destination} · Carlos Mendoza",
                total = zone.shippingFee + 5.0,
                statusBadge = "En camino"
            )
            state.copy(
                activeRide = newRide,
                orders = listOf(newRecord) + state.orders,
                riderPanel = state.riderPanel.copy(
                    activeMototaxiFolio = newFolio,
                    expectedBoardingPin = pin,
                    boardingPinInput = "",
                    boardingPinVerified = false,
                    mototaxiRideCompleted = false
                )
            )
        }

        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.orderRepository.placeServiceOrder(
                    serviceType = ServiceType.MOTOTAXI,
                    zone = zone,
                    pickupAddress = pickup,
                    dropoffAddress = destination,
                    itemsSummary = "Viaje Moto-taxi ($pickup → $destination)",
                    paymentMethod = snap.mototaxiPayment
                )
                if (res is RepoResult.Success) {
                    _uiState.update { state ->
                        state.copy(
                            activeRide = state.activeRide.copy(
                                folio = res.data.orderId,
                                pin = res.data.deliveryPin
                            ),
                            riderPanel = state.riderPanel.copy(
                                activeMototaxiFolio = res.data.orderId,
                                expectedBoardingPin = res.data.deliveryPin
                            )
                        )
                    }
                } else if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    // Rasca y Gana
    fun revealScratchPrize() {
        if (_uiState.value.scratchRevealed) return
        val localCoupon = CouponItem(
            id = "cpn_acambaro25",
            title = "Premio: \$25 MXN de envío",
            subtitle = "Válido en Zona 1 Centro · Código: ACAMBARO25",
            code = "ACAMBARO25",
            discountAmount = 25.0,
            minOrder = 0.0,
            appliesToShipping = true,
            allowedZone = DeliveryZone.ZONE_1
        )
        _uiState.update { state ->
            state.copy(
                scratchRevealed = true,
                rewardPoints = state.rewardPoints + 50,
                coupons = listOf(localCoupon) + state.coupons
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                when (val res = container.promoRepository.revealScratchCoupon()) {
                    is RepoResult.Success -> {
                        _uiState.update { state ->
                            val filtered = state.coupons.filterNot { it.id == "cpn_acambaro25" || it.id == res.data.id }
                            state.copy(coupons = listOf(res.data) + filtered)
                        }
                    }
                    is RepoResult.Error -> {
                        _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                    }
                }
            }
        }
    }

    fun toggleCouponApplied(couponId: String) {
        _uiState.update { state ->
            val target = state.coupons.firstOrNull { it.id == couponId } ?: return@update state
            if (target.used) return@update state
            val nextAppliedId = if (state.appliedCouponId == couponId) null else couponId
            state.copy(
                appliedCouponId = nextAppliedId,
                coupons = state.coupons.map { coupon ->
                    coupon.copy(applied = !coupon.used && coupon.id == nextAppliedId)
                }
            )
        }
    }

    fun clearAppliedCoupon() {
        _uiState.update { state ->
            state.copy(
                appliedCouponId = null,
                coupons = state.coupons.map { it.copy(applied = false) }
            )
        }
    }

    // Profile & Go Plus
    fun toggleNotifications(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun activateGoPlus(plan: GoPlusPlan, paymentLabel: String) {
        _uiState.update { state ->
            val newRemaining = if (!state.goPlus.isActive) {
                state.goPlus.freeDeliveriesTotal
            } else {
                state.goPlus.freeDeliveriesRemaining
            }
            state.copy(
                goPlus = state.goPlus.copy(
                    isActive = true,
                    plan = plan,
                    paymentMethod = paymentLabel,
                    freeDeliveriesRemaining = newRemaining
                )
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                when (val res = container.promoRepository.activateGoPlus(plan, paymentLabel)) {
                    is RepoResult.Success -> _uiState.update { it.copy(goPlus = res.data) }
                    is RepoResult.Error -> _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun switchGoPlusToAnnual() {
        activateGoPlus(GoPlusPlan.ANUAL, _uiState.value.goPlus.paymentMethod)
    }

    fun pauseGoPlus() {
        _uiState.update { state ->
            state.copy(goPlus = state.goPlus.copy(isActive = false))
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                when (val res = container.promoRepository.pauseGoPlus()) {
                    is RepoResult.Success -> _uiState.update { it.copy(goPlus = res.data) }
                    is RepoResult.Error -> _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    // Local / Business Panel actions
    fun toggleBusinessSoundAlerts() {
        val nextEnabled = !_uiState.value.businessPanel.soundAlertsEnabled
        _uiState.update { state ->
            state.copy(
                businessPanel = state.businessPanel.copy(
                    soundAlertsEnabled = nextEnabled
                )
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                ProductionServices.syncSoundPreference(nextEnabled)
            }
        }
    }

    fun startCardPayment(
        targetType: String,
        targetId: String,
        onCheckoutUrl: (String) -> Unit
    ) {
        if (!container.isSupabaseEnabled) {
            _uiState.update {
                it.copy(paymentFeedbackMessage = "Configura Supabase y las Edge Functions de Mercado Pago/Stripe para pagos con tarjeta.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingPayment = true, paymentFeedbackMessage = null, networkError = null) }
            when (val res = ProductionServices.createPaymentIntent(targetType, targetId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isProcessingPayment = false,
                            pendingPaymentCheckoutUrl = res.data.checkoutUrl,
                            paymentFeedbackMessage = "Completa el pago en la ventana segura. Tus beneficios se activarán automáticamente al confirmarse."
                        )
                    }
                    if (res.data.checkoutUrl.startsWith("https://")) {
                        onCheckoutUrl(res.data.checkoutUrl)
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isProcessingPayment = false,
                            networkError = res.message,
                            sessionExpired = res.isSessionExpired
                        )
                    }
                }
            }
        }
    }

    fun clearPendingPaymentUrl() {
        _uiState.update { it.copy(pendingPaymentCheckoutUrl = null) }
    }

    fun setPickupGeoPoint(point: GeoPoint) {
        _uiState.update { it.copy(pickupLat = point.lat, pickupLng = point.lng) }
    }

    fun startRiderGpsTracking(context: Context, activeOrderId: String? = null) {
        if (riderLocationPushJob?.isActive == true) return
        val appContext = context.applicationContext
        if (!LocationTracker.hasLocationPermission(appContext)) return
        _uiState.update { it.copy(isRiderGpsActive = true) }
        riderLocationPushJob = viewModelScope.launch {
            LocationTracker.foregroundLocationUpdates(appContext, intervalMs = 5_000L).collect { point ->
                _uiState.update { it.copy(liveRiderLat = point.lat, liveRiderLng = point.lng) }
                if (container.isSupabaseEnabled) {
                    ProductionServices.pushRiderLocation(point, activeOrderId)
                }
            }
        }
    }

    fun stopRiderGpsTracking() {
        riderLocationPushJob?.cancel()
        riderLocationPushJob = null
        _uiState.update { it.copy(isRiderGpsActive = false) }
    }

    fun startObservingRiderLocation(activeOrderId: String? = null) {
        if (!container.isSupabaseEnabled || riderLocationObserveJob?.isActive == true) return
        riderLocationObserveJob = viewModelScope.launch {
            ProductionServices.observeRiderLocations(activeOrderId).collect { point ->
                _uiState.update { it.copy(liveRiderLat = point.lat, liveRiderLng = point.lng) }
            }
        }
    }

    fun stopObservingRiderLocation() {
        riderLocationObserveJob?.cancel()
        riderLocationObserveJob = null
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingAccount = true, networkError = null) }
            if (container.isSupabaseEnabled) {
                val res = ProductionServices.deleteAccount()
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(isDeletingAccount = false, networkError = res.message) }
                    return@launch
                }
                stopOrdersRealtimeSubscription()
                stopRiderGpsTracking()
                stopObservingRiderLocation()
                container.authRepository.signOut()
            }
            _uiState.update {
                it.copy(
                    isDeletingAccount = false,
                    isAuthenticated = false,
                    userId = null,
                    otpSent = false,
                    sessionExpired = false,
                    authError = null
                )
            }
            onDeleted()
        }
    }

    fun toggleBusinessKitchenPause() {
        val nextPaused = !_uiState.value.businessPanel.isKitchenPaused
        _uiState.update { state ->
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == "biz_portal") it.copy(isPaused = nextPaused) else it
                },
                businessPanel = state.businessPanel.copy(isKitchenPaused = nextPaused)
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.businessRepository.toggleBusinessPause("biz_portal", nextPaused)
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun setBusinessKitchenLoad(load: KitchenLoad) {
        _uiState.update { state ->
            val updatedOrders = state.businessPanel.orders.map { order ->
                if (order.status == BusinessOrderStatus.RECIBIDO) {
                    order.copy(prepMinutes = load.mins)
                } else {
                    order
                }
            }
            state.copy(
                businesses = state.businesses.map {
                    if (it.id == "biz_portal") it.copy(kitchenLoad = load, kitchenNote = "Carga ${load.badgeLabel}") else it
                },
                businessPanel = state.businessPanel.copy(
                    kitchenLoad = load,
                    orders = updatedOrders
                )
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.businessRepository.updateKitchenLoad("biz_portal", load)
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun setBusinessOrderPrepMinutes(orderId: String, minutes: Int) {
        _uiState.update { state ->
            val updatedOrders = state.businessPanel.orders.map { order ->
                if (order.id == orderId) order.copy(prepMinutes = minutes) else order
            }
            state.copy(businessPanel = state.businessPanel.copy(orders = updatedOrders))
        }
    }

    fun rejectBusinessOrder(orderId: String) {
        _uiState.update { state ->
            state.copy(
                businessPanel = state.businessPanel.copy(
                    orders = state.businessPanel.orders.filterNot { it.id == orderId }
                )
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.orderRepository.rejectBusinessOrder(orderId)
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun advanceBusinessOrder(orderId: String) {
        var nextStatusToSync: BusinessOrderStatus? = null
        var prepToSync = 15
        _uiState.update { state ->
            val currentOrders = state.businessPanel.orders
            val target = currentOrders.firstOrNull { it.id == orderId } ?: return@update state
            val nextStatus = when (target.status) {
                BusinessOrderStatus.RECIBIDO -> BusinessOrderStatus.PREPARANDO
                BusinessOrderStatus.PREPARANDO -> BusinessOrderStatus.REPARTIDOR
                BusinessOrderStatus.REPARTIDOR -> BusinessOrderStatus.EN_CAMINO
                BusinessOrderStatus.EN_CAMINO -> BusinessOrderStatus.EN_CAMINO
            }
            nextStatusToSync = nextStatus
            prepToSync = target.prepMinutes
            val updatedTarget = target.copy(
                status = nextStatus,
                timestampLabel = when (nextStatus) {
                    BusinessOrderStatus.RECIBIDO -> target.timestampLabel
                    BusinessOrderStatus.PREPARANDO -> "En preparación · ${target.prepMinutes} min"
                    BusinessOrderStatus.REPARTIDOR -> "Repartidor en el establecimiento"
                    BusinessOrderStatus.EN_CAMINO -> "Salió ahora"
                },
                riderName = target.riderName ?: if (nextStatus == BusinessOrderStatus.REPARTIDOR || nextStatus == BusinessOrderStatus.EN_CAMINO) "Carlos Mendoza" else null,
                deliveryCode = target.deliveryCode ?: if (nextStatus == BusinessOrderStatus.REPARTIDOR) "#${pinGenerator()}" else null,
                isDispatchedToday = nextStatus == BusinessOrderStatus.EN_CAMINO
            )
            val rest = currentOrders.filterNot { it.id == orderId }
            val reordered = if (nextStatus == BusinessOrderStatus.EN_CAMINO) {
                listOf(updatedTarget) + rest
            } else {
                currentOrders.map { if (it.id == orderId) updatedTarget else it }
            }
            val updatedDelivered = if (nextStatus == BusinessOrderStatus.EN_CAMINO && target.status != BusinessOrderStatus.EN_CAMINO) {
                listOf(
                    DeliveredOrderEntry(
                        id = target.id,
                        customerName = target.customerName,
                        timeLabel = "En camino ahora",
                        riderName = updatedTarget.riderName ?: "Carlos Mendoza",
                        amount = target.amount,
                        paymentType = target.paymentLabel,
                        hasEvidence = true
                    )
                ) + state.businessPanel.deliveredToday
            } else {
                state.businessPanel.deliveredToday
            }
            state.copy(
                businessPanel = state.businessPanel.copy(
                    orders = reordered,
                    deliveredToday = updatedDelivered
                )
            )
        }
        val statusSync = nextStatusToSync
        if (container.isSupabaseEnabled && statusSync != null) {
            viewModelScope.launch {
                val res = container.orderRepository.advanceBusinessOrderStatus(orderId, statusSync, prepToSync)
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun toggleBusinessProductAvailability(productId: String) {
        var newAvailability = true
        _uiState.update { state ->
            val updatedProducts = state.businessPanel.menuProducts.map { product ->
                if (product.id == productId) {
                    newAvailability = !product.available
                    product.copy(available = newAvailability)
                } else {
                    product
                }
            }
            val toggledProduct = updatedProducts.firstOrNull { it.id == productId }
            val updatedBusinesses = state.businesses.map { biz ->
                if (biz.id != "biz_portal") biz
                else biz.copy(
                    menu = biz.menu.map { item ->
                        if (item.id == productId && toggledProduct != null) {
                            item.copy(available = toggledProduct.available)
                        } else {
                            item
                        }
                    }
                )
            }
            val updatedCart = if (toggledProduct != null && !toggledProduct.available) {
                state.cart.filterNot { it.item.id == productId }
            } else {
                state.cart
            }
            state.copy(
                businesses = updatedBusinesses,
                cart = updatedCart,
                businessPanel = state.businessPanel.copy(menuProducts = updatedProducts)
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.businessRepository.toggleMenuItemAvailability(productId, newAvailability)
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun saveBusinessProduct(
        editingId: String?,
        name: String,
        price: Double,
        prepTime: String,
        category: String,
        imageUrl: String,
        description: String
    ) {
        val productId = editingId ?: "item_${System.currentTimeMillis()}"
        _uiState.update { state ->
            val products = state.businessPanel.menuProducts
            val updatedProducts = if (editingId != null) {
                products.map { p ->
                    if (p.id == editingId) {
                        p.copy(
                            name = name,
                            price = price,
                            prepTime = prepTime,
                            category = category,
                            imageUrl = imageUrl,
                            description = description
                        )
                    } else {
                        p
                    }
                }
            } else {
                val newProduct = BusinessMenuProduct(
                    id = productId,
                    name = name,
                    price = price,
                    category = category,
                    prepTime = prepTime,
                    description = description,
                    imageUrl = imageUrl,
                    available = true
                )
                listOf(newProduct) + products
            }

            val updatedBusinesses = state.businesses.map { biz ->
                if (biz.id != "biz_portal") biz
                else {
                    val updatedMenu = if (editingId != null) {
                        biz.menu.map { item ->
                            if (item.id == editingId) {
                                item.copy(
                                    name = name,
                                    price = price,
                                    description = description,
                                    shortNote = description.take(28),
                                    imageUrl = imageUrl
                                )
                            } else {
                                item
                            }
                        }
                    } else {
                        val newMenuItem = MenuItem(
                            id = productId,
                            businessId = "biz_portal",
                            name = name,
                            description = description,
                            shortNote = description.take(28),
                            price = price,
                            imageUrl = imageUrl,
                            available = true,
                            featured = false
                        )
                        listOf(newMenuItem) + biz.menu
                    }
                    biz.copy(menu = updatedMenu)
                }
            }

            val updatedCart = if (editingId != null) {
                state.cart.map { entry ->
                    if (entry.item.id == editingId) {
                        entry.copy(
                            item = entry.item.copy(
                                name = name,
                                price = price,
                                description = description,
                                shortNote = description.take(28),
                                imageUrl = imageUrl
                            )
                        )
                    } else {
                        entry
                    }
                }
            } else {
                state.cart
            }

            state.copy(
                businesses = updatedBusinesses,
                cart = updatedCart,
                businessPanel = state.businessPanel.copy(menuProducts = updatedProducts)
            )
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.businessRepository.upsertMenuItem(
                    businessId = "biz_portal",
                    editingId = editingId ?: productId,
                    name = name,
                    price = price,
                    prepTime = prepTime,
                    category = category,
                    imageUrl = imageUrl,
                    description = description
                )
                if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
        }
    }

    fun uploadMenuPhoto(
        bytes: ByteArray,
        mimeType: String,
        onResult: (String?) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingPhoto = true, photoUploadError = null) }
            val fileName = "dish_${System.currentTimeMillis()}.jpg"
            when (val res = container.businessRepository.uploadMenuImage(fileName, bytes, mimeType)) {
                is RepoResult.Success -> {
                    _uiState.update { it.copy(isUploadingPhoto = false) }
                    onResult(res.data)
                }
                is RepoResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isUploadingPhoto = false,
                            photoUploadError = res.message,
                            networkError = res.message,
                            sessionExpired = res.isSessionExpired
                        )
                    }
                    onResult(null)
                }
            }
        }
    }

    // Rider Panel actions
    fun toggleRiderOnline(online: Boolean) {
        _uiState.update { state ->
            state.copy(riderPanel = state.riderPanel.copy(isOnline = online))
        }
    }

    fun acceptRiderOffer(offerType: RiderOfferType) {
        _uiState.update { state ->
            state.copy(
                riderPanel = state.riderPanel.copy(
                    activeServiceIsMototaxi = offerType == RiderOfferType.MOTOTAXI
                )
            )
        }
    }

    fun acceptRiderOffer(offer: RiderOffer, onClaimed: (Boolean) -> Unit = {}) {
        val targetOrderId = offer.orderId ?: offer.id
        viewModelScope.launch {
            if (!container.isSupabaseEnabled) {
                acceptRiderOffer(offer.type)
                onClaimed(true)
                return@launch
            }
            when (val res = container.orderRepository.claimOrder(targetOrderId)) {
                is RepoResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            riderPanel = state.riderPanel.copy(
                                activeServiceIsMototaxi = offer.type == RiderOfferType.MOTOTAXI,
                                activeDeliveryOrderNumber = if (offer.type == RiderOfferType.DELIVERY) res.data else state.riderPanel.activeDeliveryOrderNumber,
                                activeMototaxiFolio = if (offer.type == RiderOfferType.MOTOTAXI) res.data else state.riderPanel.activeMototaxiFolio,
                                offers = state.riderPanel.offers.filterNot { it.id == offer.id }
                            )
                        )
                    }
                    onClaimed(true)
                }
                is RepoResult.Error -> {
                    _uiState.update {
                        it.copy(
                            networkError = res.message,
                            sessionExpired = res.isSessionExpired
                        )
                    }
                    onClaimed(false)
                }
            }
        }
    }

    fun setRiderActiveServiceTab(isMototaxi: Boolean) {
        _uiState.update { state ->
            state.copy(riderPanel = state.riderPanel.copy(activeServiceIsMototaxi = isMototaxi))
        }
    }

    fun captureDeliveryPhoto(uri: String) {
        _uiState.update { state ->
            state.copy(
                riderPanel = state.riderPanel.copy(
                    deliveryPhotoCaptured = true,
                    deliveryPhotoUri = uri,
                    deliveryPhotoTimestamp = "Registrada hoy · Ubicación verificada"
                )
            )
        }
    }

    fun uploadDeliveryEvidencePhoto(
        bytes: ByteArray,
        mimeType: String,
        fallbackLocalUri: String
    ) {
        val orderId = _uiState.value.riderPanel.activeDeliveryOrderNumber
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingPhoto = true, photoUploadError = null) }
            when (val res = container.orderRepository.uploadDeliveryEvidence(orderId, bytes, mimeType)) {
                is RepoResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isUploadingPhoto = false,
                            riderPanel = state.riderPanel.copy(
                                deliveryPhotoCaptured = true,
                                deliveryPhotoUri = res.data,
                                deliveryPhotoTimestamp = "Subida a la nube · Ubicación verificada"
                            )
                        )
                    }
                }
                is RepoResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isUploadingPhoto = false,
                            photoUploadError = res.message,
                            riderPanel = state.riderPanel.copy(
                                deliveryPhotoCaptured = !container.isSupabaseEnabled,
                                deliveryPhotoUri = if (!container.isSupabaseEnabled) fallbackLocalUri else state.riderPanel.deliveryPhotoUri
                            ),
                            networkError = res.message,
                            sessionExpired = res.isSessionExpired
                        )
                    }
                }
            }
        }
    }

    fun updateRiderDeliveryNote(note: String) {
        _uiState.update { state ->
            state.copy(riderPanel = state.riderPanel.copy(deliveryNote = note))
        }
    }

    fun updateRiderDeliveryPinInput(pin: String) {
        val digits = pin.filter { it.isDigit() }.take(4)
        _uiState.update { state ->
            state.copy(
                riderPanel = state.riderPanel.copy(
                    deliveryPinInput = digits,
                    deliveryPinVerified = digits.length == 4 && digits == state.riderPanel.expectedDeliveryPin
                )
            )
        }
    }

    fun verifyRiderDeliveryPin(): Boolean {
        val rider = _uiState.value.riderPanel
        val valid = rider.expectedDeliveryPin.length == 4 && rider.deliveryPinInput == rider.expectedDeliveryPin
        _uiState.update { state ->
            state.copy(riderPanel = state.riderPanel.copy(deliveryPinVerified = valid))
        }
        return valid
    }

    fun confirmRiderDelivery(): Boolean {
        val snapshot = _uiState.value.riderPanel
        if (snapshot.deliveryConfirmed || !snapshot.deliveryPhotoCaptured || !snapshot.deliveryPinVerified) {
            return false
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.orderRepository.completeOrderWithPin(
                    orderId = snapshot.activeDeliveryOrderNumber,
                    pin = snapshot.deliveryPinInput,
                    evidenceUrl = snapshot.deliveryPhotoUri,
                    deliveryNote = snapshot.deliveryNote
                )
                if (res is RepoResult.Success) {
                    markRiderDeliveryCompletedLocally()
                } else if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
            return true
        }
        markRiderDeliveryCompletedLocally()
        return true
    }

    private fun markRiderDeliveryCompletedLocally() {
        _uiState.update { state ->
            val rider = state.riderPanel
            val newEntry = RiderWalletEntry(
                id = "wh_del_${System.currentTimeMillis()}",
                title = "Taquería El Portal · ${rider.activeDeliveryOrderNumber}",
                subtitle = "Hoy · Entrega con PIN y evidencia ✓",
                amountLabel = "+\$25.00"
            )
            state.copy(
                activeTracking = state.activeTracking.copy(
                    isDelivered = true,
                    etaText = "Entregado hoy"
                ),
                riderPanel = rider.copy(
                    deliveryConfirmed = true,
                    earningsToday = rider.earningsToday + 25.0,
                    servicesToday = rider.servicesToday + 1,
                    weeklyBalance = rider.weeklyBalance + 25.0,
                    deliveryWeeklyCount = rider.deliveryWeeklyCount + 1,
                    deliveryWeeklyAmount = rider.deliveryWeeklyAmount + 25.0,
                    walletHistory = listOf(newEntry) + rider.walletHistory
                )
            )
        }
    }

    fun toggleRiderHelmet(handedOver: Boolean) {
        _uiState.update { state ->
            state.copy(riderPanel = state.riderPanel.copy(helmetHandedOver = handedOver))
        }
    }

    fun updateRiderPinInput(pin: String) {
        val digits = pin.filter { it.isDigit() }.take(4)
        _uiState.update { state ->
            state.copy(
                riderPanel = state.riderPanel.copy(
                    boardingPinInput = digits,
                    boardingPinVerified = digits.length == 4 && digits == state.riderPanel.expectedBoardingPin
                )
            )
        }
    }

    fun verifyRiderPin(): Boolean {
        val rider = _uiState.value.riderPanel
        val valid = rider.expectedBoardingPin.length == 4 && rider.boardingPinInput == rider.expectedBoardingPin
        _uiState.update { state ->
            state.copy(riderPanel = state.riderPanel.copy(boardingPinVerified = valid))
        }
        return valid
    }

    fun completeRiderMototaxiRide(): Boolean {
        val snapshot = _uiState.value.riderPanel
        if (snapshot.mototaxiRideCompleted || !snapshot.boardingPinVerified) {
            return false
        }
        if (container.isSupabaseEnabled) {
            viewModelScope.launch {
                val res = container.orderRepository.completeOrderWithPin(
                    orderId = snapshot.activeMototaxiFolio,
                    pin = snapshot.boardingPinInput,
                    evidenceUrl = null,
                    deliveryNote = if (snapshot.helmetHandedOver) "Casco extra entregado" else ""
                )
                if (res is RepoResult.Success) {
                    markMototaxiCompletedLocally()
                } else if (res is RepoResult.Error) {
                    _uiState.update { it.copy(networkError = res.message, sessionExpired = res.isSessionExpired) }
                }
            }
            return true
        }
        markMototaxiCompletedLocally()
        return true
    }

    private fun markMototaxiCompletedLocally() {
        _uiState.update { state ->
            val rider = state.riderPanel
            val newEntry = RiderWalletEntry(
                id = "wh_mt_${System.currentTimeMillis()}",
                title = "Hidalgo → Jardín · ${rider.activeMototaxiFolio}",
                subtitle = "Hoy · PIN verificado · Casco extra",
                amountLabel = "+\$20.00",
                isMototaxi = true
            )
            state.copy(
                riderPanel = rider.copy(
                    mototaxiRideCompleted = true,
                    earningsToday = rider.earningsToday + 20.0,
                    servicesToday = rider.servicesToday + 1,
                    weeklyBalance = rider.weeklyBalance + 20.0,
                    mototaxiWeeklyCount = rider.mototaxiWeeklyCount + 1,
                    mototaxiWeeklyAmount = rider.mototaxiWeeklyAmount + 20.0,
                    walletHistory = listOf(newEntry) + rider.walletHistory
                )
            )
        }
    }

    override fun onCleared() {
        sessionJob?.cancel()
        sessionJob = null
        businessRealtimeJob?.cancel()
        businessRealtimeJob = null
        ordersRealtimeJob?.cancel()
        ordersRealtimeJob = null
        riderLocationPushJob?.cancel()
        riderLocationPushJob = null
        riderLocationObserveJob?.cancel()
        riderLocationObserveJob = null
        super.onCleared()
    }
}
