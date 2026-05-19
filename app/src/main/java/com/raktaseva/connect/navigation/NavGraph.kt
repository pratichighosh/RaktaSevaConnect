package com.raktaseva.connect.navigation

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.raktaseva.connect.ui.screens.*
import com.raktaseva.connect.ui.viewmodel.*

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CREATE_REQUEST = "create_request"
    const val ALERTS = "alerts"
    const val REQUEST_DETAIL = "request_detail/{requestId}"
    const val PROFILE = "profile"

    fun requestDetail(requestId: String) = "request_detail/$requestId"
}

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(
                isLoggedIn = authState.isLoggedIn,
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                },
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = authState,
                onSignIn = { email, pwd -> authViewModel.signIn(email, pwd) },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onClearError = { authViewModel.clearError() }
            )
            LaunchedEffect(authState.signInSuccess) {
                if (authState.signInSuccess) {
                    authViewModel.resetNavigation()
                    navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                }
            }
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = authState,
                onSignUp = { name, email, pwd, phone, bg, date ->
                    authViewModel.signUp(name, email, pwd, phone, bg, date)
                },
                onNavigateBack = { navController.popBackStack() },
                onClearError = { authViewModel.clearError() }
            )
            LaunchedEffect(authState.signUpSuccess) {
                if (authState.signUpSuccess) {
                    authViewModel.resetNavigation()
                    navController.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } }
                }
            }
        }

        composable(Routes.HOME) {
            val homeViewModel: HomeViewModel = hiltViewModel()
            val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
            HomeScreen(
                uiState = homeState,
                onNavigateToAlerts = { navController.navigate(Routes.ALERTS) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onNavigateToCreateRequest = { navController.navigate(Routes.CREATE_REQUEST) },
                onNavigateToRequestDetail = { id -> navController.navigate(Routes.requestDetail(id)) },
                onToggleAvailability = { homeViewModel.toggleAvailability() },
                onRefresh = { homeViewModel.refresh() }
            )
        }

        composable(Routes.CREATE_REQUEST) {
            val requestViewModel: RequestViewModel = hiltViewModel()
            val requestState by requestViewModel.uiState.collectAsStateWithLifecycle()
            CreateRequestScreen(
                uiState = requestState,
                onCreate = { hospital, patient, bg, units, urgency, phone, notes ->
                    requestViewModel.createRequest(hospital, patient, bg, units, urgency, phone, notes)
                },
                onNavigateBack = { navController.popBackStack() },
                onClearError = { requestViewModel.clearError() }
            )
        }

        composable(Routes.ALERTS) {
            val homeViewModel: HomeViewModel = hiltViewModel()
            val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
            AlertsScreen(
                nearbyRequests = homeState.nearbyRequests,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRequestDetail = { id -> navController.navigate(Routes.requestDetail(id)) }
            )
        }

        composable(
            route = Routes.REQUEST_DETAIL,
            arguments = listOf(navArgument("requestId") { type = NavType.StringType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getString("requestId") ?: return@composable
            val requestViewModel: RequestViewModel = hiltViewModel()
            val requestState by requestViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(requestId) { requestViewModel.loadRequest(requestId) }

            RequestDetailScreen(
                uiState = requestState,
                onAccept = { requestViewModel.acceptRequest(it) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROFILE) {
            val profileViewModel: ProfileViewModel = hiltViewModel()
            val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
            ProfileScreen(
                uiState = profileState,
                onUpdateDonationDate = { profileViewModel.updateLastDonationDate(it) },
                onSignOut = {
                    profileViewModel.signOut()
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
