package com.example

import com.example.data.SampleData
import com.example.model.DeliveryZone
import com.example.model.GoPlusPlan
import com.example.viewmodel.AcambaroViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AcambaroViewModelTest {

    private fun createViewModelWithPins(vararg pins: String): AcambaroViewModel {
        var idx = 0
        val generator: () -> String = {
            val pin = pins[idx % pins.size]
            idx++
            pin
        }
        return AcambaroViewModel(pinGenerator = generator)
    }

    @Test
    fun confirmFoodOrder_clearsCartAndResetsItemCountAndNotes() {
        val vm = createViewModelWithPins("1111", "2222", "7342")
        assertTrue(vm.uiState.value.cart.isNotEmpty())
        assertTrue(vm.uiState.value.cartItemCount > 0)

        vm.updateOrderNotes("Sin cebolla")
        val placed = vm.confirmFoodOrder()

        assertTrue(placed)
        val after = vm.uiState.value
        assertTrue("Expected cart to be cleared", after.cart.isEmpty())
        assertEquals(0, after.cartItemCount)
        assertEquals("", after.orderNotes)
        assertEquals("7342", after.activeTracking.deliveryPin)
        assertEquals("7342", after.riderPanel.expectedDeliveryPin)

        // Confirming again with an empty cart must be rejected
        assertFalse(vm.confirmFoodOrder())
    }

    @Test
    fun scratchCoupon_appliesShippingDiscountMarksUsedAndBlocksReuse() {
        val vm = createViewModelWithPins("1234", "5678", "9012")
        // Pause Go Plus so shipping is normally charged ($25 Zona 1 + $5 service)
        vm.pauseGoPlus()
        vm.revealScratchPrize()

        val initialSubtotal = vm.uiState.value.cartSubtotal // 140.0
        assertEquals(25.0, vm.uiState.value.deliveryFee, 0.001)
        assertEquals(5.0, vm.uiState.value.serviceFee, 0.001)
        assertEquals(initialSubtotal + 30.0, vm.uiState.value.cartTotal, 0.001)

        // Apply revealed scratch coupon ACAMBARO25 ($25 off Zona 1 shipping)
        vm.toggleCouponApplied("cpn_acambaro25")
        val withCoupon = vm.uiState.value
        assertTrue(withCoupon.isCouponEligible)
        assertEquals(25.0, withCoupon.couponShippingDiscount, 0.001)
        assertEquals(0.0, withCoupon.deliveryFee, 0.001)
        assertEquals(initialSubtotal + 5.0, withCoupon.cartTotal, 0.001)

        // Confirm order redeems coupon and prevents reuse
        assertTrue(vm.confirmFoodOrder())
        val afterOrder = vm.uiState.value
        val redeemed = afterOrder.coupons.first { it.id == "cpn_acambaro25" }
        assertTrue(redeemed.used)
        assertFalse(redeemed.applied)
        assertNull(afterOrder.appliedCouponId)

        // Re-applying used coupon must be ignored
        vm.toggleCouponApplied("cpn_acambaro25")
        assertNull(vm.uiState.value.appliedCouponId)
    }

    @Test
    fun bakeryCoupon_appliesSubtotalDiscountOnlyInLaEspiga() {
        val vm = createViewModelWithPins("1234", "5678", "9012")
        // Default cart is Taquería El Portal -> coupon ESPIGA2 is ineligible
        vm.toggleCouponApplied("cpn_conchas")
        assertFalse(vm.uiState.value.isCouponEligible)
        assertEquals(0.0, vm.uiState.value.couponDiscount, 0.001)

        // Switch cart to Panadería La Espiga with subtotal >= $90 (3 x $38 = $114)
        val pan = SampleData.panGrande
        vm.addToCart(pan)
        vm.addToCart(pan)
        vm.addToCart(pan)
        val withEspiga = vm.uiState.value
        assertTrue(withEspiga.isCouponEligible)
        assertEquals(20.0, withEspiga.couponSubtotalDiscount, 0.001)
        assertEquals(114.0 - 20.0 + withEspiga.deliveryFee + withEspiga.serviceFee, withEspiga.cartTotal, 0.001)
    }

    @Test
    fun goPlus_enforcesFourFreeDeliveriesCapAndChargesNormalShippingWhenExhausted() {
        val vm = createViewModelWithPins("1111", "2222", "3333", "4444", "5555", "6666")
        // Initial state has 2 of 4 remaining, cart subtotal = 140 (>= 120), Zona 1 -> free delivery
        assertTrue(vm.uiState.value.canUseGoPlusFreeDelivery)
        assertEquals(0.0, vm.uiState.value.deliveryFee, 0.001)

        // Order #1 consumes 1 (2 -> 1 remaining)
        assertTrue(vm.confirmFoodOrder())
        assertEquals(1, vm.uiState.value.goPlus.freeDeliveriesRemaining)

        // Order #2 consumes last free delivery (1 -> 0 remaining)
        vm.addToCart(SampleData.tacosPastor)
        vm.addToCart(SampleData.gringaPastor)
        assertTrue(vm.uiState.value.canUseGoPlusFreeDelivery)
        assertTrue(vm.confirmFoodOrder())
        assertEquals(0, vm.uiState.value.goPlus.freeDeliveriesRemaining)
        assertTrue(vm.uiState.value.goPlus.isFreeDeliveryExhausted)

        // Order #3 with Go Plus active but 0 remaining -> must charge normal shipping ($25)
        vm.addToCart(SampleData.tacosPastor)
        vm.addToCart(SampleData.gringaPastor)
        assertFalse(vm.uiState.value.canUseGoPlusFreeDelivery)
        assertEquals(DeliveryZone.ZONE_1.shippingFee, vm.uiState.value.deliveryFee, 0.001)
        assertEquals(0.0, vm.uiState.value.serviceFee, 0.001)

        // Reactivating after pause simulates renewal and restores 4 free deliveries
        vm.pauseGoPlus()
        vm.activateGoPlus(GoPlusPlan.MENSUAL, "SPEI")
        assertEquals(4, vm.uiState.value.goPlus.freeDeliveriesRemaining)
        assertFalse(vm.uiState.value.goPlus.isFreeDeliveryExhausted)
    }

    @Test
    fun goPlus_requiresMinimum120AndExcludesZone3() {
        val vm = createViewModelWithPins("1001", "2002")
        // Remove gringa ($55) leaving only tacos ($85 < $120)
        vm.decrementCartItem(SampleData.gringaPastor.id)
        assertEquals(85.0, vm.uiState.value.cartSubtotal, 0.001)
        assertFalse(vm.uiState.value.canUseGoPlusFreeDelivery)
        assertEquals(25.0, vm.uiState.value.deliveryFee, 0.001)

        // Restore gringa ($140 >= $120) but switch to Zone 3 -> excluded
        vm.addToCart(SampleData.gringaPastor)
        vm.selectZone(DeliveryZone.ZONE_3)
        assertFalse(vm.uiState.value.canUseGoPlusFreeDelivery)
        assertEquals(DeliveryZone.ZONE_3.shippingFee, vm.uiState.value.deliveryFee, 0.001)
    }

    @Test
    fun businessMenuMutations_syncToClientBusinessesAndCart() {
        val vm = createViewModelWithPins("1111", "2222")

        // Edit price of tacos al pastor ($85 -> $99)
        vm.saveBusinessProduct(
            editingId = SampleData.tacosPastor.id,
            name = "Orden de 5 Tacos al Pastor",
            price = 99.0,
            prepTime = "10–15 min",
            category = "Tacos y Antojitos",
            imageUrl = SampleData.tacosPastor.imageUrl,
            description = "Con piña y salsa especial"
        )

        val portalMenuAfterEdit = vm.uiState.value.businesses.first { it.id == "biz_portal" }.menu
        val updatedTacos = portalMenuAfterEdit.first { it.id == SampleData.tacosPastor.id }
        assertEquals(99.0, updatedTacos.price, 0.001)
        // Price in active cart also updated
        val cartTacos = vm.uiState.value.cart.first { it.item.id == SampleData.tacosPastor.id }
        assertEquals(99.0, cartTacos.item.price, 0.001)

        // Add new product
        vm.saveBusinessProduct(
            editingId = null,
            name = "Agua de Horchata 1L",
            price = 40.0,
            prepTime = "Listo al momento",
            category = "Bebidas",
            imageUrl = SampleData.tacosPastor.imageUrl,
            description = "Bien fría"
        )
        val portalMenuAfterAdd = vm.uiState.value.businesses.first { it.id == "biz_portal" }.menu
        assertTrue(portalMenuAfterAdd.any { it.name == "Agua de Horchata 1L" && it.price == 40.0 })

        // Pause tacos al pastor -> paused on client side AND removed from cart
        vm.toggleBusinessProductAvailability(SampleData.tacosPastor.id)
        val portalMenuAfterPause = vm.uiState.value.businesses.first { it.id == "biz_portal" }.menu
        assertFalse(portalMenuAfterPause.first { it.id == SampleData.tacosPastor.id }.available)
        assertTrue(vm.uiState.value.cart.none { it.item.id == SampleData.tacosPastor.id })
        // Cannot re-add paused item
        vm.addToCart(portalMenuAfterPause.first { it.id == SampleData.tacosPastor.id })
        assertTrue(vm.uiState.value.cart.none { it.item.id == SampleData.tacosPastor.id })
    }

    @Test
    fun dynamicPins_generatedPerOrderAndEnforcedBeforeCompletion() {
        val vm = createViewModelWithPins("3141", "2718", "5926", "8844")
        assertNotEquals("4829", vm.uiState.value.activeTracking.deliveryPin)
        assertNotEquals("4829", vm.uiState.value.activeRide.pin)

        // Food order generates PIN 5926
        assertTrue(vm.confirmFoodOrder())
        assertEquals("5926", vm.uiState.value.activeTracking.deliveryPin)
        assertEquals("5926", vm.uiState.value.riderPanel.expectedDeliveryPin)

        // Rider captures photo but enters wrong PIN -> cannot confirm
        vm.captureDeliveryPhoto("content://test/photo.jpg")
        vm.updateRiderDeliveryPinInput("4829")
        assertFalse(vm.verifyRiderDeliveryPin())
        assertFalse(vm.confirmRiderDelivery())
        assertFalse(vm.uiState.value.riderPanel.deliveryConfirmed)

        // Correct PIN allows delivery completion and updates client tracking
        vm.updateRiderDeliveryPinInput("5926")
        assertTrue(vm.verifyRiderDeliveryPin())
        assertTrue(vm.confirmRiderDelivery())
        assertTrue(vm.uiState.value.riderPanel.deliveryConfirmed)
        assertTrue(vm.uiState.value.activeTracking.isDelivered)

        // Mototaxi ride generates fresh PIN 8844 and enforces it before completion
        vm.requestMototaxiRide()
        assertEquals("8844", vm.uiState.value.activeRide.pin)
        assertEquals("8844", vm.uiState.value.riderPanel.expectedBoardingPin)

        vm.updateRiderPinInput("4829")
        assertFalse(vm.verifyRiderPin())
        assertFalse(vm.completeRiderMototaxiRide())

        vm.updateRiderPinInput("8844")
        assertTrue(vm.verifyRiderPin())
        assertTrue(vm.completeRiderMototaxiRide())
        assertTrue(vm.uiState.value.riderPanel.mototaxiRideCompleted)
    }
}
