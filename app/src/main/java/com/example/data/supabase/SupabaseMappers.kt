package com.example.data.supabase

import com.example.data.repository.RepoResult
import com.example.data.repository.UserProfile
import com.example.model.Business
import com.example.model.BusinessOrder
import com.example.model.BusinessOrderStatus
import com.example.model.CouponItem
import com.example.model.DeliveryZone
import com.example.model.GoPlusPlan
import com.example.model.GoPlusState
import com.example.model.KitchenLoad
import com.example.model.MenuItem
import com.example.model.OrderRecord
import com.example.model.RiderOffer
import com.example.model.RiderOfferType
import com.example.model.ServiceType
import com.example.model.UserRole
import java.util.Locale

internal fun String.toUserRole(): UserRole = when (lowercase(Locale.ROOT)) {
    "local" -> UserRole.LOCAL
    "repartidor" -> UserRole.REPARTIDOR
    else -> UserRole.CLIENTE
}

internal fun String.toKitchenLoad(): KitchenLoad = when (lowercase(Locale.ROOT)) {
    "lleno" -> KitchenLoad.LLENO
    "saturado" -> KitchenLoad.SATURADO
    else -> KitchenLoad.NORMAL
}

internal fun KitchenLoad.toDbValue(): String = when (this) {
    KitchenLoad.NORMAL -> "normal"
    KitchenLoad.LLENO -> "lleno"
    KitchenLoad.SATURADO -> "saturado"
}

internal fun ProfileDto.toDomain(): UserProfile = UserProfile(
    id = id,
    role = role.toUserRole(),
    fullName = fullName,
    phone = phone,
    emergencyContact = emergencyContact
)

internal fun MenuItemDto.toDomain(): MenuItem = MenuItem(
    id = id,
    businessId = businessId,
    name = name,
    description = description,
    shortNote = shortNote.ifBlank { description.take(28) },
    price = price,
    imageUrl = imageUrl,
    available = available,
    featured = featured,
    featuredLabel = featuredLabel
)

internal fun BusinessDto.toDomain(menu: List<MenuItem>): Business = Business(
    id = id,
    name = name,
    categoryKey = categoryKey,
    address = address,
    description = description,
    rating = rating,
    reviewCount = reviewCount,
    hoursLabel = hoursLabel,
    kitchenNote = kitchenNote,
    etaLabel = etaLabel,
    zoneLabel = zoneLabel,
    zoneFee = zoneFee,
    minOrder = minOrder,
    imageUrl = imageUrl,
    isBoosted = isBoosted,
    isOpen = isOpen,
    isPaused = pausedUntil != null || !isOpen,
    kitchenLoad = kitchenLoad.toKitchenLoad(),
    searchKeywords = searchKeywords,
    menu = menu
)

internal fun CouponDto.toDomain(): CouponItem = CouponItem(
    id = id,
    title = title,
    subtitle = subtitle,
    code = code,
    isBakery = isBakery,
    discountAmount = discountAmount,
    minOrder = minOrder,
    appliesToShipping = appliesToShipping,
    allowedZone = DeliveryZone.entries.firstOrNull { it.id == allowedZone },
    requiredBusinessId = requiredBusinessId,
    applied = false,
    used = used
)

internal fun GoPlusDto.toDomain(): GoPlusState = GoPlusState(
    isActive = isActive,
    plan = if (plan.equals("anual", ignoreCase = true)) GoPlusPlan.ANUAL else GoPlusPlan.MENSUAL,
    paymentMethod = paymentMethod,
    freeDeliveriesTotal = freeDeliveriesTotal,
    freeDeliveriesRemaining = freeDeliveriesRemaining,
    monthlySavings = monthlySavings,
    renewalDate = renewalDate.take(10).ifBlank { "Próximo corte" }
)

internal fun OrderDto.toCustomerOrderRecord(): OrderRecord {
    val type = when (serviceType.uppercase(Locale.ROOT)) {
        "MANDADO" -> ServiceType.MANDADO
        "MOTOTAXI" -> ServiceType.MOTOTAXI
        else -> ServiceType.ORDER
    }
    val active = status !in setOf("ENTREGADO", "COMPLETADO", "CANCELADO")
    val badge = when (status) {
        "RECIBIDO" -> "Recibido"
        "PREPARANDO" -> "Preparando"
        "LISTO" -> "Listo"
        "BUSCANDO_REPARTIDOR" -> "Buscando repartidor"
        "REPARTIDOR", "EN_CAMINO" -> "En camino"
        "ENTREGADO" -> if (!evidenceImageUrl.isNullOrBlank()) "Evidencia ✓" else "Entregado"
        "COMPLETADO" -> "Completado"
        "CANCELADO" -> "Cancelado"
        else -> status
    }
    return OrderRecord(
        id = id,
        serviceType = type,
        title = when (type) {
            ServiceType.MOTOTAXI -> "Viaje $id"
            ServiceType.MANDADO -> "Mandado $id"
            ServiceType.ORDER -> "Pedido $id"
        },
        subtitle = "$badge · ${String.format(Locale.US, "$%.2f MXN", total)}",
        itemsSummary = itemsSummary.ifBlank { "$pickupAddress → $dropoffAddress" },
        total = total,
        statusBadge = badge,
        isActive = active,
        hasEvidence = !evidenceImageUrl.isNullOrBlank(),
        evidenceImageUrl = evidenceImageUrl,
        evidenceNote = deliveryNote.ifBlank { null },
        rating = rating?.toDouble(),
        reviewSubmitted = rating != null
    )
}

internal fun OrderDto.toBusinessOrder(): BusinessOrder {
    val bizStatus = when (status) {
        "PREPARANDO", "LISTO" -> BusinessOrderStatus.PREPARANDO
        "REPARTIDOR" -> BusinessOrderStatus.REPARTIDOR
        "EN_CAMINO", "ENTREGADO", "COMPLETADO" -> BusinessOrderStatus.EN_CAMINO
        else -> BusinessOrderStatus.RECIBIDO
    }
    return BusinessOrder(
        id = id,
        customerName = "Cliente",
        amount = subtotal,
        status = bizStatus,
        timestampLabel = when (bizStatus) {
            BusinessOrderStatus.RECIBIDO -> "¡NUEVO PEDIDO! · Ahora"
            BusinessOrderStatus.PREPARANDO -> "En preparación · $prepMinutes min"
            BusinessOrderStatus.REPARTIDOR -> "Repartidor en el establecimiento"
            BusinessOrderStatus.EN_CAMINO -> "Salió"
        },
        itemsLines = itemsSummary.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        note = notes,
        prepMinutes = prepMinutes,
        deliveryCode = if (deliveryPin.isNotBlank()) "#$deliveryPin" else null,
        paymentLabel = if (paymentMethod.equals("SPEI", ignoreCase = true)) "SPEI" else "Efectivo",
        isDispatchedToday = bizStatus == BusinessOrderStatus.EN_CAMINO
    )
}

internal fun OrderDto.toRiderOffer(): RiderOffer {
    val isMototaxi = serviceType.equals("MOTOTAXI", ignoreCase = true)
    val zone = DeliveryZone.entries.firstOrNull { it.id == deliveryZone } ?: DeliveryZone.ZONE_1
    val payout = when (zone) {
        DeliveryZone.ZONE_1 -> if (isMototaxi) 20.0 else 18.0
        DeliveryZone.ZONE_2 -> 22.0
        DeliveryZone.ZONE_3 -> 30.0
    }
    return RiderOffer(
        id = id,
        orderId = id,
        type = if (isMototaxi) RiderOfferType.MOTOTAXI else RiderOfferType.DELIVERY,
        badgeLabel = if (isMototaxi) "Viaje Moto-taxi · ${zone.title}" else zone.title,
        payoutLabel = String.format(Locale.US, "+$%.2f MXN", payout),
        ctaLabel = if (isMototaxi) {
            String.format(Locale.US, "Aceptar viaje ($%.0f MXN)", payout)
        } else {
            String.format(Locale.US, "Aceptar envío ($%.0f MXN)", payout)
        },
        routeTitle = "$pickupAddress → $dropoffAddress",
        detailSubtitle = "${if (paymentMethod == "SPEI") "Pagado por SPEI" else "Efectivo $${total.toInt()}"} · $id",
        isHighlighted = isMototaxi || zone == DeliveryZone.ZONE_1,
        highlightGreen = isMototaxi
    )
}

internal fun Throwable.toRepoError(): RepoResult.Error {
    val raw = message.orEmpty()
    val expired = raw.contains("JWT expired", ignoreCase = true) ||
        raw.contains("UNAUTHENTICATED", ignoreCase = true) ||
        raw.contains("401", ignoreCase = true) ||
        raw.contains("invalid_grant", ignoreCase = true)
    val friendly = when {
        expired -> "Tu sesión expiró. Vuelve a iniciar sesión."
        raw.contains("ORDER_ALREADY_CLAIMED", ignoreCase = true) ->
            "Otro repartidor ya aceptó este pedido."
        raw.contains("INVALID_PIN", ignoreCase = true) ->
            "El PIN ingresado no coincide con el pedido."
        raw.contains("EVIDENCE_PHOTO_REQUIRED", ignoreCase = true) ->
            "Debes subir una foto de evidencia antes de confirmar."
        raw.contains("BUSINESS_PAUSED", ignoreCase = true) ->
            "Este local pausó temporalmente la recepción de pedidos."
        raw.contains("ITEM_UNAVAILABLE", ignoreCase = true) ->
            "Uno de los platillos se agotó. Actualiza tu carrito."
        raw.contains("FORBIDDEN_ROLE", ignoreCase = true) ->
            "Tu cuenta no tiene permisos para realizar esta acción."
        raw.contains("Unacceptable audience", ignoreCase = true) ->
            "GOOGLE_WEB_CLIENT_ID no coincide con el Client ID Web (.apps.googleusercontent.com) registrado en Supabase."
        raw.contains("nonce", ignoreCase = true) ->
            "Error de verificación de sesión con Google (nonce). Intenta de nuevo."
        raw.contains("Unsupported phone provider", ignoreCase = true) ||
            raw.contains("phone_provider_disabled", ignoreCase = true) ||
            raw.contains("sms", ignoreCase = true) && raw.contains("disabled", ignoreCase = true) ->
            "El inicio de sesión por SMS no está activado en tu proyecto de Supabase."
        raw.contains("Unable to resolve host", ignoreCase = true) ||
            raw.contains("Failed to connect", ignoreCase = true) ||
            raw.contains("timeout", ignoreCase = true) ->
            "Sin conexión a internet. Revisa tu red e intenta de nuevo."
        raw.isNotBlank() -> raw.take(160)
        else -> "Error inesperado de red. Intenta nuevamente."
    }
    return RepoResult.Error(
        message = friendly,
        isSessionExpired = expired,
        isNetworkError = !raw.contains("INVALID_PIN") && !raw.contains("ORDER_ALREADY_CLAIMED")
    )
}
