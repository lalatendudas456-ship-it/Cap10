package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.Cap10ViewModel
import com.example.ui.components.Cap10TopHeader
import com.example.ui.screens.EarningsScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.RidesScreen
import com.example.ui.screens.SafetyScreen
import com.example.ui.screens.WelfareScreen
import com.example.ui.theme.Amber400
import com.example.ui.theme.Cap10Theme
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Obsidian900

const val ROUTE_RIDES = "rides"
const val ROUTE_SAFETY = "safety"
const val ROUTE_EARNINGS = "earnings"
const val ROUTE_WELFARE = "welfare"
const val ROUTE_EVENTS = "events"

private data class Cap10Destination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val headerTitle: String,
    val headerSubtitle: String
)

private val CAP10_DESTINATIONS = listOf(
    Cap10Destination(
        route = ROUTE_RIDES,
        labelRes = R.string.nav_rides,
        selectedIcon = Icons.Filled.DirectionsCar,
        unselectedIcon = Icons.Outlined.DirectionsCar,
        headerTitle = "CAP10 Driver",
        headerSubtitle = "All-in-one dispatch cockpit"
    ),
    Cap10Destination(
        route = ROUTE_SAFETY,
        labelRes = R.string.nav_safety,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        headerTitle = "Safety Center",
        headerSubtitle = "One-tap SOS & live GPS shield"
    ),
    Cap10Destination(
        route = ROUTE_EARNINGS,
        labelRes = R.string.nav_earnings,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        headerTitle = "Earnings & Payout",
        headerSubtitle = "Transparent fare & instant IMPS"
    ),
    Cap10Destination(
        route = ROUTE_WELFARE,
        labelRes = R.string.nav_welfare,
        selectedIcon = Icons.Filled.WorkspacePremium,
        unselectedIcon = Icons.Outlined.WorkspacePremium,
        headerTitle = "Welfare & KYC",
        headerSubtitle = "Tiers, rewards & auto-approval"
    ),
    Cap10Destination(
        route = ROUTE_EVENTS,
        labelRes = R.string.nav_events,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        headerTitle = "Community Events",
        headerSubtitle = "Annual programs & workshops"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Cap10DriverApp()
            }
        }
    }
}

@Composable
fun Cap10DriverApp(vm: Cap10ViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_RIDES
    val currentDest = CAP10_DESTINATIONS.firstOrNull { it.route == currentRoute } ?: CAP10_DESTINATIONS.first()
    val snackbarHostState = remember { SnackbarHostState() }
    val ext = Cap10Theme.colors

    LaunchedEffect(Unit) {
        vm.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val hasActiveSos = state.activeAlerts.isNotEmpty()
    val subtitle = if (currentRoute == ROUTE_RIDES && state.profile != null) {
        "${state.profile?.name} • ${state.profile?.city}"
    } else {
        currentDest.headerSubtitle
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        CAP10_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val isSafety = dest.route == ROUTE_SAFETY
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (isSafety && hasActiveSos) {
                                                Badge(containerColor = ext.sos) {
                                                    Text("!")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (isSafety) Color.White else Obsidian900,
                                    selectedTextColor = if (isSafety) ext.sos else MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = if (isSafety) ext.sos else Amber400.copy(alpha = 0.45f),
                                    unselectedIconColor = ext.mutedText,
                                    unselectedTextColor = ext.mutedText
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        CAP10_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val isSafety = dest.route == ROUTE_SAFETY
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = if (isSafety) Color.White else Obsidian900,
                                    indicatorColor = if (isSafety) ext.sos else Amber400.copy(alpha = 0.45f),
                                    unselectedIconColor = ext.mutedText
                                )
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Cap10TopHeader(
                        title = currentDest.headerTitle,
                        subtitle = subtitle,
                        hasActiveSos = hasActiveSos,
                        showSosPill = currentRoute != ROUTE_SAFETY,
                        onSosClick = { navigateTo(ROUTE_SAFETY) },
                        onAvatarClick = { navigateTo(ROUTE_WELFARE) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_RIDES,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ROUTE_RIDES) {
                                RidesScreen(
                                    state = state,
                                    onToggleOnline = vm::toggleOnlineStatus,
                                    onSelectCategory = vm::selectCategory,
                                    onAcceptRide = vm::acceptRide,
                                    onDeclineRide = vm::declineRide,
                                    onCompleteRide = vm::completeRide,
                                    onNavigateToEarnings = { navigateTo(ROUTE_EARNINGS) }
                                )
                            }
                            composable(ROUTE_SAFETY) {
                                SafetyScreen(
                                    state = state,
                                    onTriggerSos = vm::triggerSosAlert,
                                    onResolveAlert = vm::resolveSafetyAlert,
                                    onToggleLiveLocation = vm::toggleLiveLocationSharing
                                )
                            }
                            composable(ROUTE_EARNINGS) {
                                EarningsScreen(
                                    state = state,
                                    onWithdrawInstant = vm::withdrawInstantPayout,
                                    onRequestAdvance = vm::requestEmergencyAdvance
                                )
                            }
                            composable(ROUTE_WELFARE) {
                                WelfareScreen(
                                    state = state,
                                    onUploadKycDoc = vm::uploadKycDocument
                                )
                            }
                            composable(ROUTE_EVENTS) {
                                EventsScreen(
                                    state = state,
                                    onToggleRsvp = vm::toggleEventRsvp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
