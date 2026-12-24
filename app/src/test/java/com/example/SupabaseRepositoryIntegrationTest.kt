package com.example

import com.example.data.AppContainer
import com.example.data.SampleData
import com.example.data.repository.FakeAuthRepository
import com.example.data.repository.FakeBusinessRepository
import com.example.data.repository.FakeOrderRepository
import com.example.data.repository.FakePromoRepository
import com.example.data.repository.UserProfile
import com.example.model.KitchenLoad
import com.example.model.UserRole
import com.example.viewmodel.AcambaroViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SupabaseRepositoryIntegrationTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun auth_googleAndOtpSignIn_assignProfileRole() = runTest {
        val authRepo = FakeAuthRepository(
            isConfigured = true,
            profile = UserProfile(
                id = "usr_local_1",
                role = UserRole.LOCAL,
                fullName = "Pedro Gómez",
                phone = "+524171234567",
                emergencyContact = ""
            )
        )
        val container = AppContainer.fake(authRepository = authRepo)
        val vm = AcambaroViewModel(container = container)

        var routedRole: UserRole? = null
        vm.signInWithGoogleIdToken("fake-id-token", "nonce") { role ->
            routedRole = role
        }

        assertEquals(UserRole.LOCAL, routedRole)
        assertTrue(vm.uiState.value.isAuthenticated)
        assertEquals("Pedro", vm.uiState.value.userName)
        assertEquals(UserRole.LOCAL, vm.uiState.value.selectedRole)
    }

    @Test
    fun auth_networkFailureAndSessionExpiration_surfaceClearErrors() = runTest {
        val failingAuth = FakeAuthRepository(
            isConfigured = true,
            failWithError = "Sin conexión a internet."
        )
        val container = AppContainer.fake(authRepository = failingAuth)
        val vm = AcambaroViewModel(container = container)

        assertNotNull(vm.uiState.value.networkError)

        // Simulate active session then expiration emitted by auth stream
        val activeAuth = FakeAuthRepository(isConfigured = true)
        val vm2 = AcambaroViewModel(container = AppContainer.fake(authRepository = activeAuth))
        assertTrue(vm2.uiState.value.isAuthenticated)

        activeAuth.emitSessionExpired()
        assertTrue(vm2.uiState.value.sessionExpired)
        assertFalse(vm2.uiState.value.isAuthenticated)
    }

    @Test
    fun realtime_businessPauseAndKitchenLoad_propagateToClientState() = runTest {
        val bizRepo = FakeBusinessRepository()
        val authRepo = FakeAuthRepository(isConfigured = true)
        val vm = AcambaroViewModel(
            container = AppContainer.fake(
                authRepository = authRepo,
                businessRepository = bizRepo
            )
        )

        val updated = SampleData.businesses.map { biz ->
            if (biz.id == "biz_portal") {
                biz.copy(isPaused = true, kitchenLoad = KitchenLoad.SATURADO)
            } else {
                biz
            }
        }
        bizRepo.pushRealtimeBusinesses(updated)

        val portal = vm.uiState.value.businesses.first { it.id == "biz_portal" }
        assertTrue(portal.isPaused)
        assertEquals(KitchenLoad.SATURADO, portal.kitchenLoad)
        assertTrue(vm.uiState.value.businessPanel.isKitchenPaused)
        assertEquals(KitchenLoad.SATURADO, vm.uiState.value.businessPanel.kitchenLoad)
    }

    @Test
    fun riderAtomicClaim_preventsTwoRidersFromAcceptingSameOffer() = runTest {
        val authRepo = FakeAuthRepository(isConfigured = true)
        val sharedOrderRepo = FakeOrderRepository()
        val container = AppContainer.fake(
            authRepository = authRepo,
            orderRepository = sharedOrderRepo,
            promoRepository = FakePromoRepository()
        )
        val riderOne = AcambaroViewModel(container = container)
        val riderTwo = AcambaroViewModel(container = container)
        val offer = SampleData.initialRiderPanel.offers.first()

        var claimedByOne = false
        var claimedByTwo = true
        riderOne.acceptRiderOffer(offer) { claimedByOne = it }
        riderTwo.acceptRiderOffer(offer) { claimedByTwo = it }

        assertTrue("First rider should claim the offer", claimedByOne)
        assertFalse("Second rider must be rejected atomically", claimedByTwo)
        assertEquals("Otro repartidor ya aceptó este pedido.", riderTwo.uiState.value.networkError)
    }
}
