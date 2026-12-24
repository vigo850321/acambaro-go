package com.example.data.supabase

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    val role: String = "cliente",
    @SerialName("full_name") val fullName: String = "",
    val phone: String = "",
    @SerialName("emergency_contact") val emergencyContact: String = ""
)

@Serializable
data class BusinessDto(
    val id: String,
    @SerialName("owner_id") val ownerId: String? = null,
    val name: String,
    @SerialName("category_key") val categoryKey: String = "antojitos",
    val address: String = "",
    val description: String = "",
    val rating: Double = 5.0,
    @SerialName("review_count") val reviewCount: Int = 0,
    @SerialName("hours_label") val hoursLabel: String = "",
    @SerialName("kitchen_note") val kitchenNote: String = "",
    @SerialName("eta_label") val etaLabel: String = "20–30 min",
    @SerialName("zone_label") val zoneLabel: String = "Envío Zona 1: \$25 MXN",
    @SerialName("zone_fee") val zoneFee: Double = 25.0,
    @SerialName("min_order") val minOrder: Double = 60.0,
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("is_boosted") val isBoosted: Boolean = false,
    @SerialName("is_open") val isOpen: Boolean = true,
    @SerialName("paused_until") val pausedUntil: String? = null,
    @SerialName("kitchen_load") val kitchenLoad: String = "normal",
    @SerialName("search_keywords") val searchKeywords: String = ""
)

@Serializable
data class MenuItemDto(
    val id: String,
    @SerialName("business_id") val businessId: String,
    val name: String,
    val description: String = "",
    @SerialName("short_note") val shortNote: String = "",
    val category: String = "Tacos y Antojitos",
    @SerialName("prep_time") val prepTime: String = "10–15 min",
    val price: Double = 0.0,
    @SerialName("image_url") val imageUrl: String = "",
    val available: Boolean = true,
    val featured: Boolean = false,
    @SerialName("featured_label") val featuredLabel: String = "Destacado"
)

@Serializable
data class OrderDto(
    val id: String,
    @SerialName("customer_id") val customerId: String = "",
    @SerialName("business_id") val businessId: String? = null,
    @SerialName("rider_id") val riderId: String? = null,
    @SerialName("service_type") val serviceType: String = "ORDER",
    val status: String = "RECIBIDO",
    @SerialName("delivery_zone") val deliveryZone: Int = 1,
    @SerialName("pickup_address") val pickupAddress: String = "",
    @SerialName("dropoff_address") val dropoffAddress: String = "",
    @SerialName("items_summary") val itemsSummary: String = "",
    val notes: String = "",
    @SerialName("payment_method") val paymentMethod: String = "EFECTIVO",
    val subtotal: Double = 0.0,
    @SerialName("delivery_fee") val deliveryFee: Double = 0.0,
    @SerialName("service_fee") val serviceFee: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    val total: Double = 0.0,
    @SerialName("coupon_id") val couponId: String? = null,
    @SerialName("delivery_pin") val deliveryPin: String = "",
    @SerialName("evidence_image_url") val evidenceImageUrl: String? = null,
    @SerialName("delivery_note") val deliveryNote: String = "",
    @SerialName("prep_minutes") val prepMinutes: Int = 15,
    val rating: Int? = null,
    @SerialName("tip_amount") val tipAmount: Double = 0.0,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class CouponDto(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String = "",
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("min_order") val minOrder: Double = 0.0,
    @SerialName("applies_to_shipping") val appliesToShipping: Boolean = false,
    @SerialName("allowed_zone") val allowedZone: Int? = null,
    @SerialName("required_business_id") val requiredBusinessId: String? = null,
    @SerialName("is_bakery") val isBakery: Boolean = false,
    val used: Boolean = false
)

@Serializable
data class GoPlusDto(
    @SerialName("user_id") val userId: String,
    @SerialName("is_active") val isActive: Boolean = false,
    val plan: String = "mensual",
    @SerialName("payment_method") val paymentMethod: String = "SPEI",
    @SerialName("free_deliveries_total") val freeDeliveriesTotal: Int = 4,
    @SerialName("free_deliveries_remaining") val freeDeliveriesRemaining: Int = 4,
    @SerialName("monthly_savings") val monthlySavings: Double = 0.0,
    @SerialName("renewal_date") val renewalDate: String = ""
)

@Serializable
data class OrderCartItemParam(
    @SerialName("menu_item_id") val menuItemId: String,
    val quantity: Int
)

@Serializable
data class PlaceFoodOrderParams(
    @SerialName("p_business_id") val businessId: String,
    @SerialName("p_items") val items: List<OrderCartItemParam>,
    @SerialName("p_delivery_zone") val deliveryZone: Int,
    @SerialName("p_dropoff_address") val dropoffAddress: String,
    @SerialName("p_payment_method") val paymentMethod: String,
    @SerialName("p_notes") val notes: String,
    @SerialName("p_coupon_id") val couponId: String? = null
)

@Serializable
data class PlaceFoodOrderResponseDto(
    @SerialName("order_id") val orderId: String,
    @SerialName("delivery_pin") val deliveryPin: String,
    val total: Double,
    @SerialName("delivery_fee") val deliveryFee: Double = 0.0,
    @SerialName("service_fee") val serviceFee: Double = 0.0,
    @SerialName("discount_amount") val discountAmount: Double = 0.0,
    @SerialName("used_coupon_id") val usedCouponId: String? = null,
    @SerialName("used_go_plus_free") val usedGoPlusFree: Boolean = false
)

@Serializable
data class PlaceServiceOrderParams(
    @SerialName("p_service_type") val serviceType: String,
    @SerialName("p_delivery_zone") val deliveryZone: Int,
    @SerialName("p_pickup_address") val pickupAddress: String,
    @SerialName("p_dropoff_address") val dropoffAddress: String,
    @SerialName("p_items_summary") val itemsSummary: String,
    @SerialName("p_payment_method") val paymentMethod: String,
    @SerialName("p_extra_stops") val extraStops: Int = 0
)

@Serializable
data class PlaceServiceOrderResponseDto(
    @SerialName("order_id") val orderId: String,
    @SerialName("delivery_pin") val deliveryPin: String,
    val total: Double
)

@Serializable
data class ClaimOrderParams(
    @SerialName("p_order_id") val orderId: String
)

@Serializable
data class ClaimOrderResponseDto(
    @SerialName("order_id") val orderId: String,
    @SerialName("service_type") val serviceType: String,
    val status: String,
    @SerialName("rider_id") val riderId: String? = null
)

@Serializable
data class CompleteOrderParams(
    @SerialName("p_order_id") val orderId: String,
    @SerialName("p_pin") val pin: String,
    @SerialName("p_evidence_url") val evidenceUrl: String? = null,
    @SerialName("p_delivery_note") val deliveryNote: String = ""
)

@Serializable
data class CompleteOrderResponseDto(
    @SerialName("order_id") val orderId: String,
    val status: String
)

@Serializable
data class ActivateGoPlusParams(
    @SerialName("p_plan") val plan: String,
    @SerialName("p_payment_method") val paymentMethod: String
)
