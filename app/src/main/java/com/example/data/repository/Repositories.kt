package com.example.data.repository

import com.example.model.Business
import com.example.model.BusinessMenuProduct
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

sealed class RepoResult<out T> {
    data class Success<T>(val data: T) : RepoResult<T>()
    data class Error(
        val message: String,
        val isSessionExpired: Boolean = false,
        val isNetworkError: Boolean = true
    ) : RepoResult<Nothing>()
}

data class UserProfile(
    val id: String,
    val role: UserRole,
    val fullName: String,
    val phone: String,
    val emergencyContact: String
)

data class PlacedOrderResult(
    val orderId: String,
    val deliveryPin: String,
    val total: Double,
    val deliveryFee: Double,
    val serviceFee: Double,
    val discountAmount: Double,
    val usedCouponId: String?,
    val usedGoPlusFree: Boolean
)

data class BusinessRealtimeUpdate(
    val businesses: List<Business>
)

data class OrdersRealtimeUpdate(
    val customerOrders: List<OrderRecord>? = null,
    val businessOrders: List<BusinessOrder>? = null,
    val riderOffers: List<RiderOffer>? = null
)

interface AuthRepository {
    val isConfigured: Boolean
    val sessionExpiredFlow: Flow<Boolean>
    suspend fun currentProfile(): RepoResult<UserProfile?>
    suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String? = null): RepoResult<UserProfile>
    suspend fun signInWithEmail(email: String, password: String): RepoResult<UserProfile>
    suspend fun sendPhoneOtp(phoneE164: String): RepoResult<Unit>
    suspend fun verifyPhoneOtp(phoneE164: String, otpCode: String): RepoResult<UserProfile>
    suspend fun updateProfile(fullName: String, phone: String, emergencyContact: String): RepoResult<UserProfile>
    suspend fun signOut(): RepoResult<Unit>
}

interface BusinessRepository {
    suspend fun fetchBusinesses(): RepoResult<List<Business>>
    suspend fun toggleBusinessPause(businessId: String, paused: Boolean): RepoResult<Unit>
    suspend fun updateKitchenLoad(businessId: String, load: KitchenLoad): RepoResult<Unit>
    suspend fun toggleMenuItemAvailability(itemId: String, available: Boolean): RepoResult<Unit>
    suspend fun upsertMenuItem(
        businessId: String,
        editingId: String?,
        name: String,
        price: Double,
        prepTime: String,
        category: String,
        imageUrl: String,
        description: String
    ): RepoResult<MenuItem>
    suspend fun uploadMenuImage(fileName: String, bytes: ByteArray, mimeType: String): RepoResult<String>
    fun observeBusinesses(): Flow<BusinessRealtimeUpdate>
}

interface OrderRepository {
    suspend fun fetchCustomerOrders(): RepoResult<List<OrderRecord>>
    suspend fun fetchBusinessOrders(businessId: String): RepoResult<List<BusinessOrder>>
    suspend fun fetchRiderOffers(): RepoResult<List<RiderOffer>>
    suspend fun placeFoodOrder(
        businessId: String,
        cart: List<CartEntry>,
        zone: DeliveryZone,
        dropoffAddress: String,
        paymentMethod: PaymentMethod,
        notes: String,
        couponId: String?
    ): RepoResult<PlacedOrderResult>
    suspend fun placeServiceOrder(
        serviceType: ServiceType,
        zone: DeliveryZone,
        pickupAddress: String,
        dropoffAddress: String,
        itemsSummary: String,
        paymentMethod: PaymentMethod,
        extraStops: Int = 0
    ): RepoResult<PlacedOrderResult>
    suspend fun advanceBusinessOrderStatus(
        orderId: String,
        status: BusinessOrderStatus,
        prepMinutes: Int
    ): RepoResult<Unit>
    suspend fun rejectBusinessOrder(orderId: String): RepoResult<Unit>
    suspend fun claimOrder(orderId: String): RepoResult<String>
    suspend fun completeOrderWithPin(
        orderId: String,
        pin: String,
        evidenceUrl: String?,
        deliveryNote: String
    ): RepoResult<String>
    suspend fun uploadDeliveryEvidence(orderId: String, bytes: ByteArray, mimeType: String): RepoResult<String>
    suspend fun submitOrderReview(orderId: String, stars: Int, tipAmount: Double): RepoResult<Unit>
    fun observeOrders(businessId: String): Flow<OrdersRealtimeUpdate>
}

interface PromoRepository {
    suspend fun fetchCoupons(): RepoResult<List<CouponItem>>
    suspend fun revealScratchCoupon(): RepoResult<CouponItem>
    suspend fun fetchGoPlus(): RepoResult<GoPlusState>
    suspend fun activateGoPlus(plan: GoPlusPlan, paymentMethod: String): RepoResult<GoPlusState>
    suspend fun pauseGoPlus(): RepoResult<GoPlusState>
}

fun MenuItem.toBusinessMenuProduct(
    category: String = "Tacos y Antojitos",
    prepTime: String = "10–15 min"
): BusinessMenuProduct = BusinessMenuProduct(
    id = id,
    name = name,
    price = price,
    category = category,
    prepTime = prepTime,
    description = description,
    imageUrl = imageUrl,
    available = available
)
