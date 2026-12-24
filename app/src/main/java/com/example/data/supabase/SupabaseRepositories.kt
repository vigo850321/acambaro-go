package com.example.data.supabase

import com.example.data.repository.AuthRepository
import com.example.data.repository.BusinessRealtimeUpdate
import com.example.data.repository.BusinessRepository
import com.example.data.repository.OrderRepository
import com.example.data.repository.OrdersRealtimeUpdate
import com.example.data.repository.PlacedOrderResult
import com.example.data.repository.PromoRepository
import com.example.data.repository.RepoResult
import com.example.data.repository.UserProfile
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
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class SupabaseAuthRepository(
    private val client: SupabaseClient
) : AuthRepository {

    override val isConfigured: Boolean = true

    override val sessionExpiredFlow: Flow<Boolean> = client.auth.sessionStatus
        .map { status -> status is SessionStatus.NotAuthenticated }

    override suspend fun currentProfile(): RepoResult<UserProfile?> = runCatching {
        val user = client.auth.currentUserOrNull() ?: return@runCatching null
        loadProfileOrFallback(user.id)
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun signInWithGoogleIdToken(
        idToken: String,
        rawNonce: String?
    ): RepoResult<UserProfile> = runCatching {
        client.auth.signInWith(IDToken) {
            this.idToken = idToken
            provider = Google
            if (!rawNonce.isNullOrBlank()) {
                nonce = rawNonce
            }
        }
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("UNAUTHENTICATED")
        loadProfileOrFallback(userId)
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun signInWithEmail(
        email: String,
        password: String
    ): RepoResult<UserProfile> = runCatching {
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("UNAUTHENTICATED")
        loadProfileOrFallback(userId)
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun sendPhoneOtp(phoneE164: String): RepoResult<Unit> = runCatching {
        client.auth.signInWith(OTP) {
            phone = phoneE164
        }
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun verifyPhoneOtp(
        phoneE164: String,
        otpCode: String
    ): RepoResult<UserProfile> = runCatching {
        client.auth.verifyPhoneOtp(
            type = OtpType.Phone.SMS,
            phone = phoneE164,
            token = otpCode
        )
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("UNAUTHENTICATED")
        loadProfileOrFallback(userId)
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    private suspend fun loadProfileOrFallback(userId: String): UserProfile {
        val existing = runCatching {
            client.postgrest.from("profiles")
                .select {
                    filter { eq("id", userId) }
                }
                .decodeSingleOrNull<ProfileDto>()
        }.getOrNull()
        if (existing != null) {
            return existing.toDomain()
        }
        val authUser = client.auth.currentUserOrNull()
        val meta = authUser?.userMetadata
        val fallbackName = meta?.get("full_name")?.toString()?.trim('"')
            ?: meta?.get("name")?.toString()?.trim('"')
            ?: authUser?.email?.substringBefore("@")
            ?: ""
        val fallbackPhone = authUser?.phone.orEmpty()
        return UserProfile(
            id = userId,
            role = com.example.model.UserRole.CLIENTE,
            fullName = fallbackName,
            phone = fallbackPhone,
            emergencyContact = ""
        )
    }

    override suspend fun updateProfile(
        fullName: String,
        phone: String,
        emergencyContact: String
    ): RepoResult<UserProfile> = runCatching {
        val userId = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("UNAUTHENTICATED")
        client.postgrest.from("profiles")
            .update({
                set("full_name", fullName)
                set("phone", phone)
                set("emergency_contact", emergencyContact)
            }) {
                filter { eq("id", userId) }
                select()
            }
            .decodeSingle<ProfileDto>()
            .toDomain()
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun signOut(): RepoResult<Unit> = runCatching {
        client.auth.signOut()
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )
}

class SupabaseBusinessRepository(
    private val client: SupabaseClient
) : BusinessRepository {

    override suspend fun fetchBusinesses(): RepoResult<List<Business>> = runCatching {
        val bizDtos = client.postgrest.from("businesses")
            .select {
                order("is_boosted", order = Order.DESCENDING)
            }
            .decodeList<BusinessDto>()
        val itemDtos = client.postgrest.from("menu_items")
            .select()
            .decodeList<MenuItemDto>()
        val menuByBiz = itemDtos.groupBy { it.businessId }
            .mapValues { (_, items) -> items.map { it.toDomain() } }
        bizDtos.map { it.toDomain(menuByBiz[it.id].orEmpty()) }
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun toggleBusinessPause(
        businessId: String,
        paused: Boolean
    ): RepoResult<Unit> = runCatching {
        val pausedUntilValue = if (paused) {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            fmt.format(Date(System.currentTimeMillis() + 30L * 60L * 1000L))
        } else {
            null
        }
        client.postgrest.from("businesses")
            .update({
                set("paused_until", pausedUntilValue)
                set("is_open", true)
            }) {
                filter { eq("id", businessId) }
            }
        Unit
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun updateKitchenLoad(
        businessId: String,
        load: KitchenLoad
    ): RepoResult<Unit> = runCatching {
        client.postgrest.from("businesses")
            .update({
                set("kitchen_load", load.toDbValue())
                set("kitchen_note", "Carga ${load.badgeLabel}")
            }) {
                filter { eq("id", businessId) }
            }
        Unit
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun toggleMenuItemAvailability(
        itemId: String,
        available: Boolean
    ): RepoResult<Unit> = runCatching {
        client.postgrest.from("menu_items")
            .update({
                set("available", available)
            }) {
                filter { eq("id", itemId) }
            }
        Unit
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun upsertMenuItem(
        businessId: String,
        editingId: String?,
        name: String,
        price: Double,
        prepTime: String,
        category: String,
        imageUrl: String,
        description: String
    ): RepoResult<MenuItem> = runCatching {
        val itemId = editingId ?: "item_${System.currentTimeMillis()}"
        val payload = MenuItemDto(
            id = itemId,
            businessId = businessId,
            name = name,
            description = description,
            shortNote = description.take(28),
            category = category,
            prepTime = prepTime,
            price = price,
            imageUrl = imageUrl,
            available = true
        )
        client.postgrest.from("menu_items")
            .upsert(payload) {
                select()
            }
            .decodeSingle<MenuItemDto>()
            .toDomain()
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun uploadMenuImage(
        fileName: String,
        bytes: ByteArray,
        mimeType: String
    ): RepoResult<String> = runCatching {
        val uid = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("UNAUTHENTICATED")
        val path = "$uid/$fileName"
        val bucket = client.storage.from("menu-images")
        bucket.upload(path = path, data = bytes) {
            upsert = true
            contentType = ContentType.parse(mimeType)
        }
        bucket.publicUrl(path)
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override fun observeBusinesses(): Flow<BusinessRealtimeUpdate> = channelFlow {
        val bizChannel = client.realtime.channel("businesses-live")
        val itemChannel = client.realtime.channel("menu-items-live")

        val bizChanges = bizChannel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "businesses"
        }
        val itemChanges = itemChannel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "menu_items"
        }

        val job1 = launch {
            bizChanges
                .catch { /* Table may not be enabled in supabase_realtime yet */ }
                .collect {
                    val refreshed = fetchBusinesses()
                    if (refreshed is RepoResult.Success) {
                        send(BusinessRealtimeUpdate(refreshed.data))
                    }
                }
        }
        val job2 = launch {
            itemChanges
                .catch { /* Table may not be enabled in supabase_realtime yet */ }
                .collect {
                    val refreshed = fetchBusinesses()
                    if (refreshed is RepoResult.Success) {
                        send(BusinessRealtimeUpdate(refreshed.data))
                    }
                }
        }

        // Subscribe each channel independently so one unpublished table never blocks the other
        launch {
            runCatching { bizChannel.subscribe(blockUntilSubscribed = false) }
        }
        launch {
            runCatching { itemChannel.subscribe(blockUntilSubscribed = false) }
        }

        awaitCloseOrCleanup {
            job1.cancel()
            job2.cancel()
            runCatching { withTimeoutOrNull(2_000L) { bizChannel.unsubscribe() } }
            runCatching { client.realtime.removeChannel(bizChannel) }
            runCatching { withTimeoutOrNull(2_000L) { itemChannel.unsubscribe() } }
            runCatching { client.realtime.removeChannel(itemChannel) }
            if (client.realtime.subscriptions.isEmpty()) {
                runCatching { client.realtime.disconnect() }
            }
        }
    }.catch { /* Realtime errors handled via explicit refresh */ }
}

class SupabaseOrderRepository(
    private val client: SupabaseClient
) : OrderRepository {

    override suspend fun fetchCustomerOrders(): RepoResult<List<OrderRecord>> = runCatching {
        val uid = client.auth.currentUserOrNull()?.id ?: return@runCatching emptyList()
        client.postgrest.from("orders")
            .select {
                filter { eq("customer_id", uid) }
                order("created_at", order = Order.DESCENDING)
            }
            .decodeList<OrderDto>()
            .map { it.toCustomerOrderRecord() }
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun fetchBusinessOrders(businessId: String): RepoResult<List<BusinessOrder>> = runCatching {
        client.postgrest.from("orders")
            .select {
                filter { eq("business_id", businessId) }
                order("created_at", order = Order.DESCENDING)
            }
            .decodeList<OrderDto>()
            .map { it.toBusinessOrder() }
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun fetchRiderOffers(): RepoResult<List<RiderOffer>> = runCatching {
        client.postgrest.from("orders")
            .select {
                filter {
                    exact("rider_id", null)
                    isIn("status", listOf("PREPARANDO", "LISTO", "BUSCANDO_REPARTIDOR"))
                }
                order("created_at", order = Order.DESCENDING)
            }
            .decodeList<OrderDto>()
            .map { it.toRiderOffer() }
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun placeFoodOrder(
        businessId: String,
        cart: List<CartEntry>,
        zone: DeliveryZone,
        dropoffAddress: String,
        paymentMethod: PaymentMethod,
        notes: String,
        couponId: String?
    ): RepoResult<PlacedOrderResult> = runCatching {
        val params = PlaceFoodOrderParams(
            businessId = businessId,
            items = cart.map { OrderCartItemParam(it.item.id, it.quantity) },
            deliveryZone = zone.id,
            dropoffAddress = dropoffAddress,
            paymentMethod = paymentMethod.name,
            notes = notes,
            couponId = couponId
        )
        val res = client.postgrest.rpc(
            function = "place_food_order",
            parameters = Json.encodeToJsonElement(params).jsonObject
        ).decodeAs<PlaceFoodOrderResponseDto>()
        PlacedOrderResult(
            orderId = res.orderId,
            deliveryPin = res.deliveryPin,
            total = res.total,
            deliveryFee = res.deliveryFee,
            serviceFee = res.serviceFee,
            discountAmount = res.discountAmount,
            usedCouponId = res.usedCouponId,
            usedGoPlusFree = res.usedGoPlusFree
        )
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun placeServiceOrder(
        serviceType: ServiceType,
        zone: DeliveryZone,
        pickupAddress: String,
        dropoffAddress: String,
        itemsSummary: String,
        paymentMethod: PaymentMethod,
        extraStops: Int
    ): RepoResult<PlacedOrderResult> = runCatching {
        val params = PlaceServiceOrderParams(
            serviceType = serviceType.name,
            deliveryZone = zone.id,
            pickupAddress = pickupAddress,
            dropoffAddress = dropoffAddress,
            itemsSummary = itemsSummary,
            paymentMethod = paymentMethod.name,
            extraStops = extraStops
        )
        val res = client.postgrest.rpc(
            function = "place_service_order",
            parameters = Json.encodeToJsonElement(params).jsonObject
        ).decodeAs<PlaceServiceOrderResponseDto>()
        PlacedOrderResult(
            orderId = res.orderId,
            deliveryPin = res.deliveryPin,
            total = res.total,
            deliveryFee = 0.0,
            serviceFee = 5.0,
            discountAmount = 0.0,
            usedCouponId = null,
            usedGoPlusFree = false
        )
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun advanceBusinessOrderStatus(
        orderId: String,
        status: BusinessOrderStatus,
        prepMinutes: Int
    ): RepoResult<Unit> = runCatching {
        val dbStatus = when (status) {
            BusinessOrderStatus.RECIBIDO -> "RECIBIDO"
            BusinessOrderStatus.PREPARANDO -> "PREPARANDO"
            BusinessOrderStatus.REPARTIDOR -> "REPARTIDOR"
            BusinessOrderStatus.EN_CAMINO -> "EN_CAMINO"
        }
        client.postgrest.from("orders")
            .update({
                set("status", dbStatus)
                set("prep_minutes", prepMinutes)
            }) {
                filter { eq("id", orderId) }
            }
        Unit
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun rejectBusinessOrder(orderId: String): RepoResult<Unit> = runCatching {
        client.postgrest.from("orders")
            .update({
                set("status", "CANCELADO")
            }) {
                filter { eq("id", orderId) }
            }
        Unit
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun claimOrder(orderId: String): RepoResult<String> = runCatching {
        val res = client.postgrest.rpc(
            function = "claim_order",
            parameters = Json.encodeToJsonElement(ClaimOrderParams(orderId)).jsonObject
        ).decodeAs<ClaimOrderResponseDto>()
        res.orderId
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun completeOrderWithPin(
        orderId: String,
        pin: String,
        evidenceUrl: String?,
        deliveryNote: String
    ): RepoResult<String> = runCatching {
        val res = client.postgrest.rpc(
            function = "complete_order_with_pin",
            parameters = Json.encodeToJsonElement(
                CompleteOrderParams(
                    orderId = orderId,
                    pin = pin,
                    evidenceUrl = evidenceUrl,
                    deliveryNote = deliveryNote
                )
            ).jsonObject
        ).decodeAs<CompleteOrderResponseDto>()
        res.status
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun uploadDeliveryEvidence(
        orderId: String,
        bytes: ByteArray,
        mimeType: String
    ): RepoResult<String> = runCatching {
        val uid = client.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("UNAUTHENTICATED")
        val sanitizedId = orderId.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
        val path = "$uid/${sanitizedId}_${System.currentTimeMillis()}.jpg"
        val bucket = client.storage.from("delivery-evidence")
        bucket.upload(path = path, data = bytes) {
            upsert = true
            contentType = ContentType.parse(mimeType)
        }
        bucket.publicUrl(path)
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun submitOrderReview(
        orderId: String,
        stars: Int,
        tipAmount: Double
    ): RepoResult<Unit> = runCatching {
        client.postgrest.from("orders")
            .update(
                buildJsonObject {
                    put("rating", stars.coerceIn(1, 5))
                    put("tip_amount", tipAmount.coerceAtLeast(0.0))
                }
            ) {
                filter { eq("id", orderId) }
            }
        Unit
    }.fold(
        onSuccess = { RepoResult.Success(Unit) },
        onFailure = { it.toRepoError() }
    )

    override fun observeOrders(businessId: String): Flow<OrdersRealtimeUpdate> = channelFlow {
        // orders table is protected by authenticated-only RLS; do not subscribe anonymously
        if (client.auth.currentUserOrNull() == null) {
            return@channelFlow
        }
        val channel = client.realtime.channel("orders-live")
        val orderChanges = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "orders"
        }
        val job = launch {
            orderChanges
                .catch { /* Table may not be enabled in supabase_realtime yet */ }
                .collect {
                    val cust = (fetchCustomerOrders() as? RepoResult.Success)?.data
                    val biz = (fetchBusinessOrders(businessId) as? RepoResult.Success)?.data
                    val offers = (fetchRiderOffers() as? RepoResult.Success)?.data
                    send(
                        OrdersRealtimeUpdate(
                            customerOrders = cust,
                            businessOrders = biz,
                            riderOffers = offers
                        )
                    )
                }
        }
        runCatching { channel.subscribe(blockUntilSubscribed = false) }
        awaitCloseOrCleanup {
            job.cancel()
            runCatching { withTimeoutOrNull(2_000L) { channel.unsubscribe() } }
            runCatching { client.realtime.removeChannel(channel) }
            if (client.realtime.subscriptions.isEmpty()) {
                runCatching { client.realtime.disconnect() }
            }
        }
    }.catch { /* Realtime disconnect handled on next refresh */ }
}

class SupabasePromoRepository(
    private val client: SupabaseClient
) : PromoRepository {

    override suspend fun fetchCoupons(): RepoResult<List<CouponItem>> = runCatching {
        val uid = client.auth.currentUserOrNull()?.id ?: return@runCatching emptyList()
        client.postgrest.from("coupons")
            .select {
                filter { eq("user_id", uid) }
                order("created_at", order = Order.DESCENDING)
            }
            .decodeList<CouponDto>()
            .map { it.toDomain() }
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun revealScratchCoupon(): RepoResult<CouponItem> = runCatching {
        client.postgrest.rpc("reveal_scratch_coupon")
            .decodeAs<CouponDto>()
            .toDomain()
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun fetchGoPlus(): RepoResult<GoPlusState> = runCatching {
        val uid = client.auth.currentUserOrNull()?.id
            ?: return@runCatching GoPlusState(isActive = false, freeDeliveriesRemaining = 0, monthlySavings = 0.0)
        val dto = client.postgrest.from("go_plus_subscriptions")
            .select {
                filter { eq("user_id", uid) }
            }
            .decodeSingleOrNull<GoPlusDto>()
        dto?.toDomain() ?: GoPlusState(isActive = false, freeDeliveriesRemaining = 0, monthlySavings = 0.0)
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun activateGoPlus(
        plan: GoPlusPlan,
        paymentMethod: String
    ): RepoResult<GoPlusState> = runCatching {
        val params = ActivateGoPlusParams(
            plan = if (plan == GoPlusPlan.ANUAL) "anual" else "mensual",
            paymentMethod = paymentMethod
        )
        client.postgrest.rpc(
            function = "activate_go_plus",
            parameters = Json.encodeToJsonElement(params).jsonObject
        ).decodeAs<GoPlusDto>()
            .toDomain()
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )

    override suspend fun pauseGoPlus(): RepoResult<GoPlusState> = runCatching {
        client.postgrest.rpc("pause_go_plus")
            .decodeAs<GoPlusDto>()
            .toDomain()
    }.fold(
        onSuccess = { RepoResult.Success(it) },
        onFailure = { it.toRepoError() }
    )
}

private suspend fun kotlinx.coroutines.channels.ProducerScope<*>.awaitCloseOrCleanup(
    cleanup: suspend () -> Unit
) {
    try {
        kotlinx.coroutines.awaitCancellation()
    } finally {
        kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
            cleanup()
        }
    }
}
