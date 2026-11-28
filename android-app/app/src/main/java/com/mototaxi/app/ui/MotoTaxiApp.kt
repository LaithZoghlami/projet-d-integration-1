package com.mototaxi.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.mototaxi.app.data.local.SessionDataStore
import com.mototaxi.app.data.model.Role
import com.mototaxi.app.data.repository.MotoTaxiRepository
import com.mototaxi.app.ui.components.MotoTaxiTopBar
import com.mototaxi.app.ui.components.ServerSettingsDialog
import com.mototaxi.app.ui.screens.admin.*
import com.mototaxi.app.ui.screens.auth.*
import com.mototaxi.app.ui.screens.client.*
import com.mototaxi.app.ui.screens.driver.*
import com.mototaxi.app.ui.screens.shared.ChatScreen
import com.mototaxi.app.ui.screens.shared.RideDetailScreen
import com.mototaxi.app.ui.theme.*
import kotlinx.coroutines.launch

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun MotoTaxiApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessionDataStore = remember { SessionDataStore(context) }
    val session by sessionDataStore.sessionFlow.collectAsState(initial = null)
    val baseUrl by sessionDataStore.baseUrlFlow.collectAsState(initial = SessionDataStore.DEFAULT_BASE_URL)

    val navController = rememberNavController()
    var showServerDialog by remember { mutableStateOf(false) }

    val repository = remember {
        MotoTaxiRepository(sessionDataStore) {
            scope.launch {
                navController.navigate("auth/login") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val authViewModel = remember { AuthViewModel(repository) }
    val clientViewModel = remember { ClientViewModel(repository) }
    val driverViewModel = remember { DriverViewModel(repository) }
    val adminViewModel = remember { AdminViewModel(repository) }

    val currentSession = session ?: return

    val startRoute = remember(currentSession.isLoggedIn, currentSession.role) {
        if (!currentSession.isLoggedIn) "auth/login"
        else when (currentSession.role) {
            Role.CUSTOMER -> "client/home"
            Role.DRIVER -> "driver/dashboard"
            Role.ADMIN -> "admin/dashboard"
            null -> "auth/login"
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route.orEmpty()

    val isAuthRoute = currentRoute.startsWith("auth/")
    val isFullscreenSubRoute = currentRoute.startsWith("ride/") || currentRoute.startsWith("client/tracking/")

    val tabs = when (currentSession.role) {
        Role.CUSTOMER -> listOf(
            NavTab("client/home", "Commander", Icons.Default.Explore),
            NavTab("client/history", "Historique", Icons.Default.History),
            NavTab("client/profile", "Profil", Icons.Default.Person)
        )
        Role.DRIVER -> listOf(
            NavTab("driver/dashboard", "Dashboard", Icons.Default.Dashboard),
            NavTab("driver/requests", "Demandes", Icons.Default.Notifications),
            NavTab("driver/earnings", "Gains", Icons.Default.Payments),
            NavTab("driver/history", "Courses", Icons.Default.History)
        )
        Role.ADMIN -> listOf(
            NavTab("admin/dashboard", "Dashboard", Icons.Default.Dashboard),
            NavTab("admin/drivers", "Chauffeurs", Icons.Default.Badge),
            NavTab("admin/rides", "Courses", Icons.Default.Route),
            NavTab("admin/tariffs", "Tarifs", Icons.Default.Payments),
            NavTab("admin/accounts", "Comptes", Icons.Default.Group)
        )
        null -> emptyList()
    }

    val logoutAction: () -> Unit = {
        scope.launch {
            repository.logout()
            navController.navigate("auth/login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        containerColor = LightBg,
        topBar = {
            if (!isAuthRoute && !isFullscreenSubRoute && currentSession.role != null) {
                val roleLabel = when (currentSession.role) {
                    Role.CUSTOMER -> "Client"
                    Role.DRIVER -> "Chauffeur"
                    Role.ADMIN -> "Admin"
                    null -> ""
                }
                MotoTaxiTopBar(
                    roleLabel = roleLabel,
                    darkTheme = currentSession.role != Role.CUSTOMER,
                    onRefresh = {
                        when (currentSession.role) {
                            Role.CUSTOMER -> clientViewModel.loadHistory(currentSession.userId)
                            Role.DRIVER -> driverViewModel.loadDriverData(currentSession.userId)
                            Role.ADMIN -> adminViewModel.loadAll()
                            null -> {}
                        }
                    },
                    onOpenServerSettings = { showServerDialog = true },
                    onLogout = logoutAction
                )
            }
        },
        bottomBar = {
            if (!isAuthRoute && !isFullscreenSubRoute && tabs.isNotEmpty()) {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    tab.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DarkBg,
                                selectedTextColor = DarkBg,
                                indicatorColor = PrimaryYellow.copy(alpha = 0.35f),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            modifier = Modifier.padding(padding)
        ) {
            // --- Auth ---
            composable("auth/login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { role ->
                        val target = when (role) {
                            Role.CUSTOMER -> "client/home"
                            Role.DRIVER -> "driver/dashboard"
                            Role.ADMIN -> "admin/dashboard"
                        }
                        navController.navigate(target) {
                            popUpTo("auth/login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate("auth/register") },
                    onOpenServerSettings = { showServerDialog = true }
                )
            }

            composable("auth/register") {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = { role ->
                        val target = when (role) {
                            Role.CUSTOMER -> "client/home"
                            Role.DRIVER -> "driver/dashboard"
                            Role.ADMIN -> "admin/dashboard"
                        }
                        navController.navigate(target) {
                            popUpTo("auth/login") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            // --- Client ---
            composable("client/home") {
                ClientHomeScreen(
                    viewModel = clientViewModel,
                    customerId = currentSession.userId,
                    onRideCreated = { rideId -> navController.navigate("client/tracking/$rideId") }
                )
            }
            composable(
                route = "client/tracking/{rideId}",
                arguments = listOf(navArgument("rideId") { type = NavType.LongType })
            ) { entry ->
                val rideId = entry.arguments?.getLong("rideId") ?: 0L
                ClientTrackingScreen(
                    rideId = rideId,
                    viewModel = clientViewModel,
                    onOpenChat = { id, peer ->
                        navController.navigate("ride/chat/$id/${Uri.encode(peer)}")
                    },
                    onBackHome = {
                        navController.navigate("client/home") {
                            popUpTo("client/home") { inclusive = true }
                        }
                    }
                )
            }
            composable("client/history") {
                ClientHistoryScreen(
                    viewModel = clientViewModel,
                    customerId = currentSession.userId,
                    onRideClick = { rideId -> navController.navigate("ride/detail/$rideId") }
                )
            }
            composable("client/profile") {
                ClientProfileScreen(viewModel = clientViewModel, onLogout = logoutAction)
            }

            // --- Driver ---
            composable("driver/dashboard") {
                DriverDashboardScreen(
                    viewModel = driverViewModel,
                    userId = currentSession.userId,
                    onOpenChat = { id, peer ->
                        navController.navigate("ride/chat/$id/${Uri.encode(peer)}")
                    }
                )
            }
            composable("driver/requests") {
                DriverRequestsScreen(viewModel = driverViewModel, userId = currentSession.userId)
            }
            composable("driver/earnings") {
                DriverEarningsScreen(viewModel = driverViewModel, userId = currentSession.userId)
            }
            composable("driver/history") {
                DriverHistoryScreen(
                    viewModel = driverViewModel,
                    userId = currentSession.userId,
                    onRideClick = { rideId -> navController.navigate("ride/detail/$rideId") }
                )
            }

            // --- Admin ---
            composable("admin/dashboard") { AdminDashboardScreen(adminViewModel) }
            composable("admin/drivers") { AdminDriversScreen(adminViewModel) }
            composable("admin/rides") {
                AdminRidesScreen(adminViewModel) { rideId -> navController.navigate("ride/detail/$rideId") }
            }
            composable("admin/tariffs") { AdminTariffsScreen(adminViewModel) }
            composable("admin/accounts") { AdminAccountsScreen(adminViewModel) }

            // --- Shared Ride Detail & Chat (Parameter Passing) ---
            composable(
                route = "ride/detail/{rideId}",
                arguments = listOf(navArgument("rideId") { type = NavType.LongType })
            ) { entry ->
                val rideId = entry.arguments?.getLong("rideId") ?: 0L
                RideDetailScreen(
                    rideId = rideId,
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    onOpenChat = { id, peer ->
                        navController.navigate("ride/chat/$id/${Uri.encode(peer)}")
                    }
                )
            }

            composable(
                route = "ride/chat/{rideId}/{peerName}",
                arguments = listOf(
                    navArgument("rideId") { type = NavType.LongType },
                    navArgument("peerName") { type = NavType.StringType }
                )
            ) { entry ->
                val rideId = entry.arguments?.getLong("rideId") ?: 0L
                val peerName = Uri.decode(entry.arguments?.getString("peerName").orEmpty())
                ChatScreen(
                    rideId = rideId,
                    peerName = peerName,
                    session = currentSession,
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    if (showServerDialog) {
        ServerSettingsDialog(
            currentUrl = baseUrl,
            onDismiss = { showServerDialog = false },
            onSave = { newUrl ->
                scope.launch {
                    sessionDataStore.saveBaseUrl(newUrl)
                    showServerDialog = false
                }
            }
        )
    }
}
