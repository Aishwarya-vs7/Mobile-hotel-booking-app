package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.data.StayEaseRepository
import com.example.data.UiState
import com.example.ui.components.BottomTab
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.QuickMenuBottomSheet
import com.example.ui.components.StayEaseBottomNavBar
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HotelDetailsScreen
import com.example.ui.screens.MyTripsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.theme.StayEaseTheme
import com.example.viewmodel.StayEaseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object StayEaseRoutes {
    const val HOME = "home"
    const val SEARCH_RESULTS = "search_results"
    const val HOTEL_DETAILS = "hotel_details"
    const val CHECKOUT = "checkout"
    const val MY_TRIPS = "my_trips"
    const val SAVED = "saved"
    const val PROFILE = "profile"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StayEaseTheme {
                StayEaseAppRoot()
            }
        }
    }
}

@Composable
fun StayEaseAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        )
    } else {
        key(user.uid) {
            AuthenticatedStayEaseShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName,
                userEmail = user.email,
            )
        }
    }
}

@Composable
private fun AuthenticatedStayEaseShell(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StayEaseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StayEaseViewModel(
                    repository = StayEaseRepository(db),
                    currentUserId = currentUserId,
                    authDisplayName = userDisplayName,
                    authEmail = userEmail,
                )
            }
        },
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: StayEaseRoutes.HOME

    val searchParams by viewModel.searchParams.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val searchResults by viewModel.filteredSearchResults.collectAsStateWithLifecycle()
    val selectedHotelId by viewModel.selectedHotelId.collectAsStateWithLifecycle()
    val selectedRoomId by viewModel.selectedRoomId.collectAsStateWithLifecycle()
    val checkoutForm by viewModel.checkoutForm.collectAsStateWithLifecycle()
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val savedHotelsState by viewModel.savedHotelsState.collectAsStateWithLifecycle()
    val savedHotelIds by viewModel.savedHotelIds.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val latestConfirmedBooking by viewModel.latestConfirmedBooking.collectAsStateWithLifecycle()
    val selectedTripTab by viewModel.selectedTripTab.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showMenuSheet by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    val showBottomBar = currentRoute in setOf(
        StayEaseRoutes.HOME,
        StayEaseRoutes.SEARCH_RESULTS,
        StayEaseRoutes.MY_TRIPS,
        StayEaseRoutes.SAVED,
        StayEaseRoutes.PROFILE,
    )

    val activeBottomTab = when (currentRoute) {
        StayEaseRoutes.SEARCH_RESULTS -> BottomTab.SEARCH
        StayEaseRoutes.MY_TRIPS -> BottomTab.TRIPS
        StayEaseRoutes.SAVED -> BottomTab.SAVED
        StayEaseRoutes.PROFILE -> BottomTab.PROFILE
        else -> BottomTab.EXPLORE
    }

    val navigateToTab: (BottomTab) -> Unit = { tab ->
        val targetRoute = when (tab) {
            BottomTab.EXPLORE -> StayEaseRoutes.HOME
            BottomTab.SEARCH -> StayEaseRoutes.SEARCH_RESULTS
            BottomTab.TRIPS -> StayEaseRoutes.MY_TRIPS
            BottomTab.SAVED -> StayEaseRoutes.SAVED
            BottomTab.PROFILE -> StayEaseRoutes.PROFILE
        }
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val performSignOut: () -> Unit = {
        signOut(
            credentialManager = credentialManager,
            scope = scope,
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                StayEaseBottomNavBar(
                    activeTab = activeBottomTab,
                    showSearchTab = currentRoute == StayEaseRoutes.SEARCH_RESULTS || currentRoute == StayEaseRoutes.MY_TRIPS,
                    onSelectTab = navigateToTab,
                )
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            NavHost(
                navController = navController,
                startDestination = StayEaseRoutes.HOME,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(StayEaseRoutes.HOME) {
                    HomeScreen(
                        searchParams = searchParams,
                        currency = currency,
                        savedHotelIds = savedHotelIds,
                        hasUnreadNotifications = notifications.any { it.unread },
                        onDestinationChange = viewModel::updateDestination,
                        onUpdateDates = viewModel::updateDates,
                        onUpdateGuestsRooms = viewModel::updateGuestsAndRooms,
                        onSearchClick = {
                            navController.navigate(StayEaseRoutes.SEARCH_RESULTS)
                        },
                        onSelectDestination = { dest ->
                            viewModel.updateDestination(dest.fullQuery)
                            navController.navigate(StayEaseRoutes.SEARCH_RESULTS)
                        },
                        onSeeAllDestinations = {
                            viewModel.updateDestination("")
                            navController.navigate(StayEaseRoutes.SEARCH_RESULTS)
                        },
                        onCopyPromoCode = { promo ->
                            viewModel.applyPromoCode(promo.code)
                        },
                        onToggleSaveHotel = viewModel::toggleSavedHotel,
                        onOpenHotelDetails = { hotel ->
                            viewModel.selectHotel(hotel.id)
                            navController.navigate(StayEaseRoutes.HOTEL_DETAILS)
                        },
                        onToggleCurrency = viewModel::toggleCurrency,
                        onOpenMenu = { showMenuSheet = true },
                        onOpenNotifications = { showNotificationsSheet = true },
                    )
                }

                composable(StayEaseRoutes.SEARCH_RESULTS) {
                    SearchResultsScreen(
                        searchParams = searchParams,
                        filterState = filterState,
                        hotels = searchResults,
                        currency = currency,
                        savedHotelIds = savedHotelIds,
                        onBack = { navController.popBackStack() },
                        onOpenNotifications = { showNotificationsSheet = true },
                        onUpdateDestination = viewModel::updateDestination,
                        onUpdateSort = viewModel::updateSortOption,
                        onUpdateMaxPriceInr = viewModel::updateMaxPriceInr,
                        onUpdateMinStarRating = viewModel::updateMinStarRating,
                        onToggleFreeCancellation = viewModel::toggleFreeCancellationFilter,
                        onToggleBreakfast = viewModel::toggleBreakfastIncludedFilter,
                        onToggleMapView = viewModel::toggleMapView,
                        onResetFilters = viewModel::resetFilters,
                        onToggleSaveHotel = viewModel::toggleSavedHotel,
                        onViewRooms = { hotel ->
                            viewModel.selectHotel(hotel.id)
                            navController.navigate(StayEaseRoutes.HOTEL_DETAILS)
                        },
                    )
                }

                composable(StayEaseRoutes.HOTEL_DETAILS) {
                    val hotel = remember(selectedHotelId) { viewModel.getSelectedHotel() }
                    val room = remember(selectedHotelId, selectedRoomId) { viewModel.getSelectedRoom(hotel) }
                    HotelDetailsScreen(
                        hotel = hotel,
                        selectedRoom = room,
                        searchParams = searchParams,
                        currency = currency,
                        saved = savedHotelIds.contains(hotel.id),
                        onBack = { navController.popBackStack() },
                        onToggleSave = { viewModel.toggleSavedHotel(hotel) },
                        onSelectRoom = { chosen -> viewModel.selectRoom(chosen.id) },
                        onContinueToCheckout = {
                            navController.navigate(StayEaseRoutes.CHECKOUT)
                        },
                    )
                }

                composable(StayEaseRoutes.CHECKOUT) {
                    val hotel = remember(selectedHotelId) { viewModel.getSelectedHotel() }
                    val room = remember(selectedHotelId, selectedRoomId) { viewModel.getSelectedRoom(hotel) }
                    val breakdown = remember(room, searchParams, checkoutForm.appliedPromo, currency) {
                        viewModel.calculatePriceBreakdown(room, searchParams, checkoutForm.appliedPromo, currency)
                    }
                    CheckoutScreen(
                        hotel = hotel,
                        room = room,
                        searchParams = searchParams,
                        formState = checkoutForm,
                        breakdown = breakdown,
                        onBack = { navController.popBackStack() },
                        onTitleChange = viewModel::updateGuestTitle,
                        onFullNameChange = viewModel::updateGuestFullName,
                        onEmailChange = viewModel::updateGuestEmail,
                        onCountryCodeChange = viewModel::updateCountryCode,
                        onPhoneChange = viewModel::updatePhoneNumber,
                        onToggleSpecialRequest = viewModel::toggleSpecialRequest,
                        onPromoInputChange = viewModel::updatePromoInput,
                        onApplyPromo = { viewModel.applyPromoCode() },
                        onRemovePromo = viewModel::removePromoCode,
                        onProceedToPayment = {
                            viewModel.submitBooking(
                                onSuccess = {
                                    navController.navigate(StayEaseRoutes.MY_TRIPS) {
                                        popUpTo(StayEaseRoutes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        },
                    )
                }

                composable(StayEaseRoutes.MY_TRIPS) {
                    MyTripsScreen(
                        bookingsState = bookingsState,
                        latestConfirmedBooking = latestConfirmedBooking,
                        selectedTab = selectedTripTab,
                        onSelectTab = viewModel::selectTripTab,
                        onOpenMenu = { showMenuSheet = true },
                        onOpenNotifications = { showNotificationsSheet = true },
                        onModifyBooking = viewModel::modifyUpcomingBooking,
                        onCancelBooking = viewModel::cancelUpcomingBooking,
                        onExploreHotels = { navigateToTab(BottomTab.EXPLORE) },
                    )
                }

                composable(StayEaseRoutes.SAVED) {
                    SavedScreen(
                        savedState = savedHotelsState,
                        currency = currency,
                        onRemoveSaved = viewModel::toggleSavedHotel,
                        onOpenHotel = { hotel ->
                            viewModel.selectHotel(hotel.id)
                            navController.navigate(StayEaseRoutes.HOTEL_DETAILS)
                        },
                        onExploreClick = { navigateToTab(BottomTab.EXPLORE) },
                    )
                }

                composable(StayEaseRoutes.PROFILE) {
                    val tripsCount = (bookingsState as? UiState.Success)?.data?.size ?: 0
                    val savedCount = (savedHotelsState as? UiState.Success)?.data?.size ?: 0
                    ProfileScreen(
                        profileState = profileState,
                        currency = currency,
                        tripsCount = tripsCount,
                        savedCount = savedCount,
                        fallbackName = userDisplayName ?: "StayEase Traveler",
                        fallbackEmail = userEmail ?: "",
                        onSaveProfile = viewModel::saveUserProfile,
                        onSignOut = performSignOut,
                    )
                }
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            notifications = notifications,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onDismiss = { showNotificationsSheet = false },
        )
    }

    if (showMenuSheet) {
        val profile = (profileState as? UiState.Success)?.data
        QuickMenuBottomSheet(
            userName = profile?.fullName?.ifBlank { userDisplayName ?: "StayEase Guest" } ?: (userDisplayName ?: "StayEase Guest"),
            userEmail = profile?.email?.ifBlank { userEmail ?: "" } ?: (userEmail ?: ""),
            currency = currency,
            onToggleCurrency = viewModel::toggleCurrency,
            onNavigate = navigateToTab,
            onSignOut = performSignOut,
            onDismiss = { showMenuSheet = false },
        )
    }
}
