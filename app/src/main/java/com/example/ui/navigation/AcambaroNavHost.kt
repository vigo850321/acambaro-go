package com.example.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.BuildConfig
import com.example.notifications.AcambaroFirebaseMessagingService
import com.example.util.LegalConfig
import com.example.model.UserRole
import com.example.ui.components.BusinessTab
import com.example.ui.components.CustomerTab
import com.example.ui.components.RiderTab
import com.example.ui.screens.ActiveDeliveryScreen
import com.example.ui.screens.AvailableServicesScreen
import com.example.ui.screens.BusinessBalanceScreen
import com.example.ui.screens.BusinessDashboardScreen
import com.example.ui.screens.BusinessDetailScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.GoPlusActiveScreen
import com.example.ui.screens.GoPlusCheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MandadoScreen
import com.example.ui.screens.MenuManagerScreen
import com.example.ui.screens.MototaxiBookingScreen
import com.example.ui.screens.MototaxiRideScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.OrdersHistoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RascaYGanaScreen
import com.example.ui.screens.RiderOffersScreen
import com.example.ui.screens.RiderWalletScreen
import com.example.ui.screens.RoleSelectorScreen
import com.example.ui.screens.SplashOnboardingScreen
import com.example.ui.screens.SystemStatesScreen
import com.example.viewmodel.AcambaroViewModel

object AppRoutes {
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val ROLE_SELECTOR = "role_selector"
    const val HOME = "home"
    const val BUSINESS_DETAIL = "business_detail"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDER_TRACKING = "order_tracking"
    const val MANDADO = "mandado"
    const val ORDERS = "orders"
    const val REWARDS = "rewards"
    const val PROFILE = "profile"
    const val MOTOTAXI_BOOKING = "mototaxi_booking"
    const val MOTOTAXI_RIDE = "mototaxi_ride"
    const val GO_PLUS_CHECKOUT = "go_plus_checkout"
    const val GO_PLUS_ACTIVE = "go_plus_active"
    const val BUSINESS_DASHBOARD = "business_dashboard"
    const val BUSINESS_MENU = "business_menu"
    const val BUSINESS_BALANCE = "business_balance"
    const val RIDER_OFFERS = "rider_offers"
    const val RIDER_ACTIVE = "rider_active"
    const val RIDER_WALLET = "rider_wallet"
    const val AVAILABLE_SERVICES = "available_services"
    const val SYSTEM_STATES = "system_states"
}

@Composable
fun AcambaroNavHost(
    viewModel: AcambaroViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            AcambaroFirebaseMessagingService.fetchAndSyncToken(context, coroutineScope)
        }
    }

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            AcambaroFirebaseMessagingService.fetchAndSyncToken(context, coroutineScope)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(uiState.businessPanel.soundAlertsEnabled) {
        AcambaroFirebaseMessagingService.saveSoundEnabled(context, uiState.businessPanel.soundAlertsEnabled)
    }

    LaunchedEffect(uiState.riderPanel.isOnline) {
        if (uiState.riderPanel.isOnline) {
            viewModel.startRiderGpsTracking(context, uiState.riderPanel.activeDeliveryOrderNumber)
        } else {
            viewModel.stopRiderGpsTracking()
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.resumeRealtimeSubscriptions()
                Lifecycle.Event.ON_STOP -> {
                    viewModel.pauseRealtimeSubscriptions()
                    viewModel.stopRiderGpsTracking()
                    viewModel.stopObservingRiderLocation()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val routeAfterAuth: (UserRole) -> Unit = { role ->
        val destination = if (BuildConfig.DEBUG && !uiState.isBackendConfigured) {
            AppRoutes.ROLE_SELECTOR
        } else if (BuildConfig.DEBUG) {
            AppRoutes.ROLE_SELECTOR
        } else {
            when (role) {
                UserRole.CLIENTE -> AppRoutes.HOME
                UserRole.LOCAL -> AppRoutes.BUSINESS_DASHBOARD
                UserRole.REPARTIDOR -> AppRoutes.RIDER_OFFERS
            }
        }
        navController.navigate(destination) {
            popUpTo(AppRoutes.LOGIN) { inclusive = true }
        }
    }

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) {
            navController.navigate(AppRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val navigateToTab: (CustomerTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(AppRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToBusinessTab: (BusinessTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(AppRoutes.BUSINESS_DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToRiderTab: (RiderTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(AppRoutes.RIDER_OFFERS) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.ONBOARDING,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(AppRoutes.ONBOARDING) {
            SplashOnboardingScreen(
                onFinished = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.LOGIN) {
            LoginScreen(
                phone = uiState.userPhone,
                isBackendConfigured = uiState.isBackendConfigured,
                isAuthenticating = uiState.isAuthenticating,
                otpSent = uiState.otpSent,
                otpError = uiState.otpError,
                authError = uiState.authError,
                sessionExpired = uiState.sessionExpired,
                onPhoneChange = viewModel::updateUserPhone,
                onGoogleIdToken = { idToken, nonce ->
                    viewModel.signInWithGoogleIdToken(idToken, nonce, routeAfterAuth)
                },
                onEmailSignIn = { email, password ->
                    viewModel.signInWithEmail(email, password, routeAfterAuth)
                },
                onSendOtp = viewModel::sendPhoneOtp,
                onVerifyOtp = { otp -> viewModel.verifyPhoneOtp(otp, routeAfterAuth) },
                onContinueToRoles = {
                    navController.navigate(AppRoutes.ROLE_SELECTOR) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.ROLE_SELECTOR) {
            RoleSelectorScreen(
                userName = uiState.userName,
                selectedRole = uiState.selectedRole,
                onSelectRole = viewModel::selectRole,
                onEnterRole = { role ->
                    val target = when (role) {
                        UserRole.CLIENTE -> AppRoutes.HOME
                        UserRole.LOCAL -> AppRoutes.BUSINESS_DASHBOARD
                        UserRole.REPARTIDOR -> AppRoutes.RIDER_OFFERS
                    }
                    navController.navigate(target) {
                        popUpTo(AppRoutes.ROLE_SELECTOR) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.HOME) {
            HomeScreen(
                uiState = uiState,
                onSelectZone = viewModel::selectZone,
                onOpenCart = { navController.navigate(AppRoutes.CART) },
                onOpenBusiness = { businessId ->
                    viewModel.selectBusiness(businessId)
                    navController.navigate(AppRoutes.BUSINESS_DETAIL)
                },
                onOpenMandado = { navigateToTab(CustomerTab.MANDADOS) },
                onOpenMototaxi = { navController.navigate(AppRoutes.MOTOTAXI_BOOKING) },
                onNavigateTab = navigateToTab,
                onRetrySync = viewModel::refreshFromBackend,
                onDismissError = viewModel::dismissNetworkError
            )
        }

        composable(AppRoutes.BUSINESS_DETAIL) {
            BusinessDetailScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onAddItem = viewModel::addToCart,
                onOpenCart = { navController.navigate(AppRoutes.CART) }
            )
        }

        composable(AppRoutes.CART) {
            CartScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onIncrement = viewModel::incrementCartItem,
                onDecrement = viewModel::decrementCartItem,
                onContinueToCheckout = { navController.navigate(AppRoutes.CHECKOUT) },
                onExploreHome = { navigateToTab(CustomerTab.HOME) },
                onRemoveCoupon = viewModel::clearAppliedCoupon
            )
        }

        composable(AppRoutes.CHECKOUT) {
            CheckoutScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onSelectZone = viewModel::selectZone,
                onSelectPayment = viewModel::selectPayment,
                onOrderNotesChange = viewModel::updateOrderNotes,
                onConfirmOrder = {
                    val paidByCard = uiState.selectedPayment == com.example.model.PaymentMethod.TARJETA
                    if (viewModel.confirmFoodOrder()) {
                        if (paidByCard) {
                            viewModel.startCardPayment("ORDER", uiState.activeTracking.orderNumber) { checkoutUrl ->
                                LegalConfig.openSafeHttpsUrl(context, checkoutUrl)
                            }
                        }
                        navController.navigate(AppRoutes.ORDER_TRACKING) {
                            popUpTo(AppRoutes.HOME)
                        }
                    }
                }
            )
        }

        composable(AppRoutes.ORDER_TRACKING) {
            DisposableEffect(uiState.activeTracking.orderNumber) {
                viewModel.startObservingRiderLocation(uiState.activeTracking.orderNumber)
                onDispose { viewModel.stopObservingRiderLocation() }
            }
            OrderTrackingScreen(
                tracking = uiState.activeTracking,
                onBack = { navigateToTab(CustomerTab.ORDERS) },
                onToggleDelivered = viewModel::setTrackingDelivered,
                onSelectStars = viewModel::selectTrackingStars,
                onSelectTip = viewModel::selectTrackingTip,
                onSubmitRating = viewModel::submitTrackingRating,
                onReorder = { navController.navigate(AppRoutes.BUSINESS_DETAIL) },
                onOpenSupport = { navigateToTab(CustomerTab.PROFILE) },
                liveRiderLat = uiState.liveRiderLat,
                liveRiderLng = uiState.liveRiderLng
            )
        }

        composable(AppRoutes.MANDADO) {
            MandadoScreen(
                mandado = uiState.mandado,
                onDescriptionChange = viewModel::updateMandadoDescription,
                onPickupChange = viewModel::updateMandadoPickup,
                onDropoffChange = viewModel::updateMandadoDropoff,
                onStopChange = viewModel::updateMandadoStop,
                onAddStop = viewModel::addMandadoStop,
                onRemoveStop = viewModel::removeMandadoStop,
                onConfirmMandado = {
                    viewModel.confirmMandadoOrder()
                    navController.navigate(AppRoutes.ORDER_TRACKING)
                },
                onNavigateTab = navigateToTab
            )
        }

        composable(AppRoutes.ORDERS) {
            OrdersHistoryScreen(
                orders = uiState.orders,
                onOpenTracking = { navController.navigate(AppRoutes.ORDER_TRACKING) },
                onReorderBusiness = { navController.navigate(AppRoutes.BUSINESS_DETAIL) },
                onOpenMandado = { navigateToTab(CustomerTab.MANDADOS) },
                onOpenMototaxi = { navController.navigate(AppRoutes.MOTOTAXI_BOOKING) },
                onSubmitReview = viewModel::submitOrderReview,
                onNavigateTab = navigateToTab
            )
        }

        composable(AppRoutes.REWARDS) {
            RascaYGanaScreen(
                points = uiState.rewardPoints,
                scratchRevealed = uiState.scratchRevealed,
                coupons = uiState.coupons,
                onRevealPrize = viewModel::revealScratchPrize,
                onUseCoupon = { id ->
                    viewModel.toggleCouponApplied(id)
                    navigateToTab(CustomerTab.HOME)
                },
                onNavigateTab = navigateToTab
            )
        }

        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                uiState = uiState,
                onChangeRole = { navController.navigate(AppRoutes.ROLE_SELECTOR) },
                onToggleNotifications = viewModel::toggleNotifications,
                onOpenGoPlus = {
                    if (uiState.goPlus.isActive) {
                        navController.navigate(AppRoutes.GO_PLUS_ACTIVE)
                    } else {
                        navController.navigate(AppRoutes.GO_PLUS_CHECKOUT)
                    }
                },
                onOpenAvailableServices = { navController.navigate(AppRoutes.AVAILABLE_SERVICES) },
                onOpenSystemStates = { navController.navigate(AppRoutes.SYSTEM_STATES) },
                onDeleteAccount = {
                    viewModel.deleteAccount {
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onNavigateTab = navigateToTab
            )
        }

        composable(AppRoutes.MOTOTAXI_BOOKING) {
            MototaxiBookingScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onPickupChange = viewModel::updateMototaxiPickup,
                onDestinationChange = viewModel::updateMototaxiDestination,
                onSelectZone = viewModel::selectMototaxiZone,
                onSelectPayment = viewModel::selectMototaxiPayment,
                onRequestRide = {
                    viewModel.requestMototaxiRide()
                    navController.navigate(AppRoutes.MOTOTAXI_RIDE)
                },
                onPickupGeoCaptured = viewModel::setPickupGeoPoint,
                onNavigateTab = navigateToTab
            )
        }

        composable(AppRoutes.MOTOTAXI_RIDE) {
            DisposableEffect(uiState.activeRide.folio) {
                viewModel.startObservingRiderLocation(uiState.activeRide.folio)
                onDispose { viewModel.stopObservingRiderLocation() }
            }
            MototaxiRideScreen(
                ride = uiState.activeRide,
                onBack = { navController.popBackStack() },
                liveRiderLat = uiState.liveRiderLat,
                liveRiderLng = uiState.liveRiderLng
            )
        }

        composable(AppRoutes.GO_PLUS_CHECKOUT) {
            GoPlusCheckoutScreen(
                onBack = { navController.popBackStack() },
                onActivatePlan = { plan, paymentLabel ->
                    viewModel.activateGoPlus(plan, paymentLabel)
                    navController.navigate(AppRoutes.GO_PLUS_ACTIVE) {
                        popUpTo(AppRoutes.PROFILE)
                    }
                },
                onPayWithCard = { plan ->
                    val targetType = if (plan == com.example.model.GoPlusPlan.ANUAL) "GO_PLUS_ANUAL" else "GO_PLUS_MENSUAL"
                    viewModel.startCardPayment(targetType, plan.name) { checkoutUrl ->
                        LegalConfig.openSafeHttpsUrl(context, checkoutUrl)
                    }
                },
                isProcessingPayment = uiState.isProcessingPayment,
                onNavigateTab = navigateToTab
            )
        }

        composable(AppRoutes.GO_PLUS_ACTIVE) {
            GoPlusActiveScreen(
                goPlus = uiState.goPlus,
                onBack = { navController.popBackStack() },
                onOpenRewards = { navigateToTab(CustomerTab.REWARDS) },
                onSwitchToAnnual = viewModel::switchGoPlusToAnnual,
                onPauseMembership = {
                    viewModel.pauseGoPlus()
                    navController.navigate(AppRoutes.GO_PLUS_CHECKOUT) {
                        popUpTo(AppRoutes.PROFILE)
                    }
                },
                onNavigateTab = navigateToTab
            )
        }

        // Local / Negocio Panel
        composable(AppRoutes.BUSINESS_DASHBOARD) {
            BusinessDashboardScreen(
                state = uiState.businessPanel,
                onToggleSound = viewModel::toggleBusinessSoundAlerts,
                onTogglePause = viewModel::toggleBusinessKitchenPause,
                onSelectKitchenLoad = viewModel::setBusinessKitchenLoad,
                onSelectOrderPrep = viewModel::setBusinessOrderPrepMinutes,
                onRejectOrder = viewModel::rejectBusinessOrder,
                onAdvanceOrder = viewModel::advanceBusinessOrder,
                onOpenTracking = { navController.navigate(AppRoutes.ORDER_TRACKING) },
                onSwitchRole = { navController.navigate(AppRoutes.ROLE_SELECTOR) },
                onNavigateTab = navigateToBusinessTab,
                isLoadingData = uiState.isLoadingData,
                networkError = uiState.networkError,
                onRetrySync = viewModel::refreshFromBackend,
                onDismissError = viewModel::dismissNetworkError
            )
        }

        composable(AppRoutes.BUSINESS_MENU) {
            MenuManagerScreen(
                state = uiState.businessPanel,
                onToggleAvailability = viewModel::toggleBusinessProductAvailability,
                onSaveProduct = viewModel::saveBusinessProduct,
                onNavigateTab = navigateToBusinessTab,
                isUploadingPhoto = uiState.isUploadingPhoto,
                onUploadDishPhoto = viewModel::uploadMenuPhoto
            )
        }

        composable(AppRoutes.BUSINESS_BALANCE) {
            BusinessBalanceScreen(
                state = uiState.businessPanel,
                onBuyBoostPackage = { pkgId ->
                    viewModel.startCardPayment("BOOST_PACKAGE", pkgId) { checkoutUrl ->
                        LegalConfig.openSafeHttpsUrl(context, checkoutUrl)
                    }
                },
                isProcessingPayment = uiState.isProcessingPayment,
                onNavigateTab = navigateToBusinessTab
            )
        }

        // Repartidor Panel
        composable(AppRoutes.RIDER_OFFERS) {
            RiderOffersScreen(
                state = uiState.riderPanel,
                onToggleOnline = viewModel::toggleRiderOnline,
                onAcceptOffer = { offerType ->
                    viewModel.acceptRiderOffer(offerType)
                    navigateToRiderTab(RiderTab.ACTIVA)
                },
                onSwitchRole = { navController.navigate(AppRoutes.ROLE_SELECTOR) },
                onNavigateTab = navigateToRiderTab,
                isLoadingData = uiState.isLoadingData,
                networkError = uiState.networkError,
                onRetrySync = viewModel::refreshFromBackend,
                onDismissError = viewModel::dismissNetworkError,
                onAcceptOfferItem = { offer ->
                    viewModel.acceptRiderOffer(offer) { claimed ->
                        if (claimed) navigateToRiderTab(RiderTab.ACTIVA)
                    }
                }
            )
        }

        composable(AppRoutes.RIDER_ACTIVE) {
            ActiveDeliveryScreen(
                state = uiState.riderPanel,
                onSelectServiceTab = viewModel::setRiderActiveServiceTab,
                onPhotoCaptured = viewModel::captureDeliveryPhoto,
                onDeliveryNoteChange = viewModel::updateRiderDeliveryNote,
                onConfirmDelivery = { viewModel.confirmRiderDelivery() },
                onToggleHelmet = viewModel::toggleRiderHelmet,
                onPinChange = viewModel::updateRiderPinInput,
                onVerifyPin = viewModel::verifyRiderPin,
                onCompleteMototaxi = { viewModel.completeRiderMototaxiRide() },
                onNavigateTab = navigateToRiderTab,
                onDeliveryPinChange = viewModel::updateRiderDeliveryPinInput,
                onVerifyDeliveryPin = viewModel::verifyRiderDeliveryPin,
                onUploadEvidenceBytes = viewModel::uploadDeliveryEvidencePhoto
            )
        }

        composable(AppRoutes.RIDER_WALLET) {
            RiderWalletScreen(
                state = uiState.riderPanel,
                onNavigateTab = navigateToRiderTab
            )
        }

        // Active Services (Screen 12) & System States (Screen 20)
        composable(AppRoutes.AVAILABLE_SERVICES) {
            AvailableServicesScreen(
                goPlus = uiState.goPlus,
                rewardPoints = uiState.rewardPoints,
                onBack = { navController.popBackStack() },
                onOpenMototaxi = { navController.navigate(AppRoutes.MOTOTAXI_BOOKING) },
                onOpenGoPlus = {
                    if (uiState.goPlus.isActive) {
                        navController.navigate(AppRoutes.GO_PLUS_ACTIVE)
                    } else {
                        navController.navigate(AppRoutes.GO_PLUS_CHECKOUT)
                    }
                },
                onOpenRewards = { navigateToTab(CustomerTab.REWARDS) }
            )
        }

        composable(AppRoutes.SYSTEM_STATES) {
            SystemStatesScreen(
                onBack = { navController.popBackStack() },
                onExploreHome = { navigateToTab(CustomerTab.HOME) }
            )
        }
    }
}
