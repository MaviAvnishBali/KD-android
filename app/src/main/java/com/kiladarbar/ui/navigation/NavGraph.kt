package com.kiladarbar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.kiladarbar.data.local.SessionManager
import com.kiladarbar.notifications.DeepLinks
import com.kiladarbar.ui.screens.auth.AuthViewModel
import com.kiladarbar.ui.screens.auth.LoginScreen
import com.kiladarbar.ui.screens.auth.OtpScreen
import com.kiladarbar.ui.screens.home.HomeScreen
import com.kiladarbar.ui.screens.splash.SplashScreen
import com.kiladarbar.ui.screens.menu.MenuScreen
import com.kiladarbar.ui.screens.menu.ItemDetailScreen
import com.kiladarbar.ui.screens.cart.CartScreen
import com.kiladarbar.ui.screens.checkout.CheckoutScreen
import com.kiladarbar.ui.screens.checkout.OrderConfirmationScreen
import com.kiladarbar.ui.screens.orders.OrdersScreen
import com.kiladarbar.ui.screens.orders.OrderTrackingScreen
import com.kiladarbar.ui.screens.partyhall.PartyHallScreen
import com.kiladarbar.ui.screens.profile.ProfileScreen
import com.kiladarbar.ui.screens.web.WebViewScreen
import kotlinx.coroutines.launch

/** Hosted legal pages (GitHub Pages, MaviAvnishBali/KD-docs). */
const val PRIVACY_POLICY_URL = "https://maviavnishbali.github.io/KD-docs/privacy-policy.html"

sealed class Screen(val route: String) {
    object Splash        : Screen("splash")
    // Nested graph wrapping Login + Otp so they share one AuthViewModel (verificationId).
    object AuthGraph     : Screen("auth_graph")
    object Login         : Screen("login")
    object Otp           : Screen("otp/{phone}") {
        fun createRoute(phone: String) = "otp/$phone"
    }
    object Home          : Screen("home")
    object Menu          : Screen("menu?categoryId={categoryId}") {
        fun createRoute(categoryId: Int? = null) = if (categoryId != null) "menu?categoryId=$categoryId" else "menu"
    }
    object ItemDetail    : Screen("item/{itemId}") {
        fun createRoute(itemId: String) = "item/$itemId"
    }
    object Cart          : Screen("cart")
    object Checkout      : Screen("checkout")
    object OrderConfirmation : Screen("order-confirmation/{orderId}") {
        fun createRoute(orderId: String) = "order-confirmation/$orderId"
    }
    object Orders        : Screen("orders")
    object OrderTracking : Screen("orders/{orderId}/track") {
        fun createRoute(orderId: String) = "orders/$orderId/track"
    }
    object Reservations  : Screen("reservations")
    object PartyHall     : Screen("party-hall")
    object Profile       : Screen("profile")
    object PrivacyPolicy : Screen("privacy-policy")
    object Loyalty       : Screen("loyalty")
    object Offers        : Screen("offers")
}

@Composable
fun KilaDarbarNavGraph(
    navController: NavHostController = rememberNavController(),
    sessionManager: SessionManager,
) {
    val scope = rememberCoroutineScope()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                onFinished = {
                    scope.launch {
                        val destination = if (sessionManager.isLoggedIn()) Screen.Home.route else Screen.Login.route
                        navController.navigate(destination) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Auth flow — Login and Otp share a single AuthViewModel scoped to this
        // nested graph's back stack entry, so the verificationId set during
        // "Get OTP" is visible on the OTP screen. The graph entry is cleared when
        // the user leaves auth (popUpTo Login inclusive), giving a fresh VM next time.
        navigation(startDestination = Screen.Login.route, route = Screen.AuthGraph.route) {

            composable(Screen.Login.route) { entry ->
                val authEntry = remember(entry) { navController.getBackStackEntry(Screen.AuthGraph.route) }
                val authViewModel: AuthViewModel = hiltViewModel(authEntry)
                LoginScreen(
                    onOtpSent = { phone ->
                        navController.navigate(Screen.Otp.createRoute(phone))
                    },
                    onLoggedIn = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    viewModel = authViewModel,
                )
            }

            composable(Screen.Otp.route) { entry ->
                val authEntry = remember(entry) { navController.getBackStackEntry(Screen.AuthGraph.route) }
                val authViewModel: AuthViewModel = hiltViewModel(authEntry)
                val phone = entry.arguments?.getString("phone") ?: ""
                OtpScreen(
                    phone = phone,
                    onVerified = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onBack = {
                        // Clear otpSent so LoginScreen doesn't immediately re-navigate here
                        // (the shared VM keeps otpSent=true otherwise).
                        authViewModel.resetOtpSent()
                        navController.popBackStack()
                    },
                    viewModel = authViewModel,
                )
            }
        }

        composable(
            Screen.Home.route,
            deepLinks = listOf(navDeepLink { uriPattern = DeepLinks.home() }),
        ) {
            HomeScreen(
                onMenuClick     = { navController.navigate(Screen.Menu.createRoute()) },
                onCategoryClick = { id -> navController.navigate(Screen.Menu.createRoute(id)) },
                onItemClick     = { id -> navController.navigate(Screen.ItemDetail.createRoute(id)) },
                onCartClick     = { navController.navigate(Screen.Cart.route) },
                onOrdersClick   = { navController.navigate(Screen.Orders.route) },
                onProfileClick  = { navController.navigate(Screen.Profile.route) },
                onPartyHallClick = { navController.navigate(Screen.PartyHall.route) },
            )
        }

        composable(
            Screen.PartyHall.route,
            deepLinks = listOf(navDeepLink { uriPattern = DeepLinks.partyHall() }),
        ) {
            PartyHallScreen(onBack = { navController.popBackStack() })
        }

        composable(
            Screen.Menu.route,
            deepLinks = listOf(navDeepLink { uriPattern = "kiladarbar://menu?categoryId={categoryId}" }),
        ) { backStack ->
            val categoryId = backStack.arguments?.getString("categoryId")?.toIntOrNull()
            MenuScreen(
                initialCategoryId = categoryId,
                onItemClick = { id -> navController.navigate(Screen.ItemDetail.createRoute(id)) },
                onCartClick = { navController.navigate(Screen.Cart.route) },
                onBack      = { navController.popBackStack() },
            )
        }

        composable(
            Screen.ItemDetail.route,
            deepLinks = listOf(navDeepLink { uriPattern = "kiladarbar://item/{itemId}" }),
        ) { backStack ->
            val itemId = backStack.arguments?.getString("itemId") ?: ""
            ItemDetailScreen(
                itemId      = itemId,
                onBack      = { navController.popBackStack() },
                onCartClick = { navController.navigate(Screen.Cart.route) },
            )
        }

        composable(
            Screen.Cart.route,
            deepLinks = listOf(navDeepLink { uriPattern = DeepLinks.cart() }),
        ) {
            CartScreen(
                onBack             = { navController.popBackStack() },
                onCheckout         = { navController.navigate(Screen.Checkout.route) },
                onContinueShopping = { navController.navigate(Screen.Menu.createRoute()) },
                onLoginRequired    = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Cart.route) { saveState = true }
                    }
                },
            )
        }

        composable(Screen.Checkout.route) {
            CheckoutScreen(
                onBack = { navController.popBackStack() },
                onOrderPlaced = { orderId ->
                    navController.navigate(Screen.OrderConfirmation.createRoute(orderId)) {
                        // Cart & checkout leave the stack — back goes home
                        popUpTo(Screen.Home.route)
                    }
                },
            )
        }

        composable(Screen.OrderConfirmation.route) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: ""
            OrderConfirmationScreen(
                orderId = orderId,
                onTrackOrder = { id ->
                    navController.navigate(Screen.OrderTracking.createRoute(id)) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onContinueShopping = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
            )
        }

        composable(
            Screen.Orders.route,
            deepLinks = listOf(navDeepLink { uriPattern = DeepLinks.orders() }),
        ) {
            OrdersScreen(
                onOrderClick = { orderId -> navController.navigate(Screen.OrderTracking.createRoute(orderId)) },
                onBack       = { navController.popBackStack() },
                onOrderNow   = { navController.navigate(Screen.Menu.createRoute()) },
            )
        }

        composable(
            Screen.OrderTracking.route,
            deepLinks = listOf(navDeepLink { uriPattern = "kiladarbar://order/{orderId}/track" }),
        ) { backStack ->
            val orderId = backStack.arguments?.getString("orderId") ?: ""
            OrderTrackingScreen(
                orderId = orderId,
                onBack  = { navController.popBackStack() },
            )
        }

        composable(
            Screen.Profile.route,
            deepLinks = listOf(navDeepLink { uriPattern = DeepLinks.profile() }),
        ) {
            ProfileScreen(
                onBack         = { navController.popBackStack() },
                onOrdersClick  = { navController.navigate(Screen.Orders.route) },
                onLoyaltyClick = { navController.navigate(Screen.Loyalty.route) },
                onLogout       = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onPrivacyPolicy = { navController.navigate(Screen.PrivacyPolicy.route) },
                onAccountDeleted = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.PrivacyPolicy.route) {
            WebViewScreen(
                url    = PRIVACY_POLICY_URL,
                title  = "PRIVACY POLICY",
                onBack = { navController.popBackStack() },
            )
        }
    }
}
