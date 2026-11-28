package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.example.auth.signOut
import com.example.data.RegistrationStatus
import com.example.data.TicketType
import com.example.data.Tournament
import com.example.data.TournamentRepository
import com.example.data.TournamentStatus
import com.example.ui.AdilGamerBrandHeader
import com.example.ui.AdminDashboardScreen
import com.example.ui.AuthScreen
import com.example.ui.HomeScreen
import com.example.ui.LeaderboardScreen
import com.example.ui.MyMatchesScreen
import com.example.ui.PlayerProfileEditorDialog
import com.example.ui.ProfileScreen
import com.example.ui.RegisterTournamentDialog
import com.example.ui.RoomCredentialsDialog
import com.example.ui.TopUpCenterScreen
import com.example.ui.TournamentViewModel
import com.example.ui.UiState
import com.example.ui.theme.AdilGamerTheme
import com.example.ui.theme.ChampionshipGoldBright
import com.example.ui.theme.CrimsonRedBright
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_MATCHES = "matches"
const val ROUTE_TOPUP = "topup"
const val ROUTE_LEADERBOARD = "leaderboard"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ADMIN = "admin"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdilGamerTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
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
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            MainTournamentApp(currentUserId = user.uid)
        }
    }
}

@Composable
fun MainTournamentApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: TournamentViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TournamentViewModel(TournamentRepository(db), currentUserId)
            }
        }
    )

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val playerProfileState by viewModel.playerProfileState.collectAsStateWithLifecycle()
    val tournamentsState by viewModel.tournamentsState.collectAsStateWithLifecycle()
    val myRegistrationsState by viewModel.myRegistrationsState.collectAsStateWithLifecycle()
    val topUpSettingsState by viewModel.topUpSettingsState.collectAsStateWithLifecycle()
    val myTopUpRequestsState by viewModel.myTopUpRequestsState.collectAsStateWithLifecycle()
    val myWalletTransactionsState by viewModel.myWalletTransactionsState.collectAsStateWithLifecycle()
    val matchResultsState by viewModel.matchResultsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val selectedModeFilter by viewModel.selectedModeFilter.collectAsStateWithLifecycle()
    val roomCredentialsState by viewModel.selectedRoomCredentialsState.collectAsStateWithLifecycle()
    val adminRegistrationsState by viewModel.adminTournamentRegistrationsState.collectAsStateWithLifecycle()
    val allAdminRegistrationsState by viewModel.allAdminRegistrationsState.collectAsStateWithLifecycle()
    val allAdminTopUpRequestsState by viewModel.allAdminTopUpRequestsState.collectAsStateWithLifecycle()
    val allAdminPlayersState by viewModel.allAdminPlayersState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isActionBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()

    val playerProfile = (playerProfileState as? UiState.Success)?.data
    val registrations = (myRegistrationsState as? UiState.Success)?.data ?: emptyList()

    var showProfileDialog by remember { mutableStateOf(false) }
    var hasAutoPromptedProfile by remember(currentUserId) { mutableStateOf(false) }
    var registerDialogState by remember { mutableStateOf<Pair<Tournament, TicketType>?>(null) }
    var roomDialogTournament by remember { mutableStateOf<Tournament?>(null) }

    LaunchedEffect(playerProfileState) {
        if (!hasAutoPromptedProfile && playerProfileState is UiState.Success && (playerProfileState as UiState.Success).data == null) {
            hasAutoPromptedProfile = true
            showProfileDialog = true
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val bottomDestinations = remember(isAdmin) {
        buildList {
            add(NavDestinationItem(ROUTE_HOME, "Arena", Icons.Default.Home))
            add(NavDestinationItem(ROUTE_MATCHES, "Matches", Icons.Default.SportsEsports))
            add(NavDestinationItem(ROUTE_TOPUP, "Top-Up", Icons.Default.AccountBalanceWallet))
            if (isAdmin) {
                add(NavDestinationItem(ROUTE_ADMIN, "Admin", Icons.Default.AdminPanelSettings))
            } else {
                add(NavDestinationItem(ROUTE_LEADERBOARD, "Ranks", Icons.Default.EmojiEvents))
            }
            add(NavDestinationItem(ROUTE_PROFILE, "Account", Icons.Default.Person))
        }
    }

    val railDestinations = remember(isAdmin) {
        buildList {
            add(NavDestinationItem(ROUTE_HOME, "Arena", Icons.Default.Home))
            add(NavDestinationItem(ROUTE_MATCHES, "Matches", Icons.Default.SportsEsports))
            add(NavDestinationItem(ROUTE_TOPUP, "Top-Up", Icons.Default.AccountBalanceWallet))
            add(NavDestinationItem(ROUTE_LEADERBOARD, "Ranks", Icons.Default.EmojiEvents))
            add(NavDestinationItem(ROUTE_PROFILE, "Account", Icons.Default.Person))
            if (isAdmin) {
                add(NavDestinationItem(ROUTE_ADMIN, "Admin", Icons.Default.AdminPanelSettings))
            }
        }
    }

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openRoomDialog(tourn: Tournament) {
        roomDialogTournament = tourn
        val myReg = registrations.firstOrNull { it.tournamentId == tourn.id }
        val notRemoved = myReg == null || myReg.statusEnum != RegistrationStatus.REMOVED
        val unlocked = isAdmin || (notRemoved && (
            tourn.roomReady ||
                tourn.statusEnum == TournamentStatus.LIVE ||
                (tourn.scheduledAtMillis > 0 && System.currentTimeMillis() >= tourn.scheduledAtMillis)
            ))
        if (unlocked) {
            viewModel.selectRoomTournament(tourn.id)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                AdilGamerBrandHeader(
                    isAdmin = isAdmin,
                    playerProfile = playerProfile,
                    onTopUpClick = { navigateToRoute(ROUTE_TOPUP) },
                    onProfileClick = { navigateToRoute(ROUTE_PROFILE) }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        contentColor = TextPrimary
                    ) {
                        bottomDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val accent = when (dest.route) {
                                ROUTE_ADMIN -> CrimsonRedBright
                                ROUTE_TOPUP -> ChampionshipGoldBright
                                else -> NeonPurpleBright
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToRoute(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.18f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        railDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val accent = when (dest.route) {
                                ROUTE_ADMIN -> CrimsonRedBright
                                ROUTE_TOPUP -> ChampionshipGoldBright
                                else -> NeonPurpleBright
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToRoute(dest.route) },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.18f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                isAdmin = isAdmin,
                                playerProfile = playerProfile,
                                tournamentsState = tournamentsState,
                                registrations = registrations,
                                matchResultsState = matchResultsState,
                                leaderboardState = leaderboardState,
                                selectedModeFilter = selectedModeFilter,
                                onModeFilterChange = viewModel::setModeFilter,
                                onRegisterClick = { registerDialogState = it to TicketType.PLAYER },
                                onAudienceTicketClick = { registerDialogState = it to TicketType.AUDIENCE },
                                onViewRoomClick = ::openRoomDialog,
                                onCancelRegistration = viewModel::cancelRegistration,
                                onOpenProfileSetup = { showProfileDialog = true },
                                onNavigateToTopUp = { navigateToRoute(ROUTE_TOPUP) },
                                onNavigateToLeaderboard = { navigateToRoute(ROUTE_LEADERBOARD) },
                                onNavigateToMatches = { navigateToRoute(ROUTE_MATCHES) },
                                onNavigateToAdmin = { navigateToRoute(ROUTE_ADMIN) }
                            )
                        }

                        composable(ROUTE_MATCHES) {
                            MyMatchesScreen(
                                tournamentsState = tournamentsState,
                                myRegistrationsState = myRegistrationsState,
                                onRegisterClick = { registerDialogState = it to TicketType.PLAYER },
                                onAudienceTicketClick = { registerDialogState = it to TicketType.AUDIENCE },
                                onViewRoomClick = ::openRoomDialog,
                                onCancelRegistration = viewModel::cancelRegistration
                            )
                        }

                        composable(ROUTE_TOPUP) {
                            TopUpCenterScreen(
                                isAdmin = isAdmin,
                                playerProfile = playerProfile,
                                topUpSettingsState = topUpSettingsState,
                                myTopUpRequestsState = myTopUpRequestsState,
                                myWalletTransactionsState = myWalletTransactionsState,
                                isBusy = isActionBusy,
                                onSubmitTopUpRequest = viewModel::submitTopUpRequest,
                                onNavigateToAdmin = { navigateToRoute(ROUTE_ADMIN) }
                            )
                        }

                        composable(ROUTE_LEADERBOARD) {
                            LeaderboardScreen(
                                leaderboardState = leaderboardState,
                                matchResultsState = matchResultsState
                            )
                        }

                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                isAdmin = isAdmin,
                                playerProfile = playerProfile,
                                registrations = registrations,
                                onEditProfile = { showProfileDialog = true },
                                onOpenTopUpCenter = { navigateToRoute(ROUTE_TOPUP) },
                                onOpenAdminPanel = { navigateToRoute(ROUTE_ADMIN) },
                                onSignOut = {
                                    signOut(credentialManager = credentialManager, scope = scope)
                                }
                            )
                        }

                        composable(ROUTE_ADMIN) {
                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                tournamentsState = tournamentsState,
                                managedRegistrationsState = adminRegistrationsState,
                                allRegistrationsState = allAdminRegistrationsState,
                                matchResultsState = matchResultsState,
                                topUpSettingsState = topUpSettingsState,
                                allTopUpRequestsState = allAdminTopUpRequestsState,
                                allPlayersState = allAdminPlayersState,
                                isBusy = isActionBusy,
                                onCreateTournament = viewModel::createTournament,
                                onUpdateTournamentPricing = viewModel::updateTournamentPricing,
                                onUpdateTournamentControls = viewModel::updateTournamentControls,
                                onSaveRoomCredentials = viewModel::upsertRoomCredentials,
                                onSelectManagedTournament = viewModel::selectAdminManagedTournament,
                                onUpdateRegistrationStatus = viewModel::updateRegistrationStatus,
                                onRemoveRegistration = viewModel::removeRegistrationAsAdmin,
                                onPublishWinners = viewModel::publishMatchResultAndLeaderboard,
                                onUpsertLeaderboardEntry = viewModel::upsertLeaderboardEntry,
                                onSaveTopUpSettings = viewModel::saveTopUpSettings,
                                onReviewTopUpRequest = viewModel::reviewTopUpRequest,
                                onAdjustPlayerTokens = viewModel::adjustPlayerTokens,
                                onDeleteTournament = viewModel::deleteTournament
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        PlayerProfileEditorDialog(
            existingProfile = playerProfile,
            isBusy = isActionBusy,
            onSave = { name, uid, mode, region ->
                viewModel.savePlayerProfile(name, uid, mode, region, playerProfile)
                showProfileDialog = false
            },
            onDismiss = { showProfileDialog = false }
        )
    }

    registerDialogState?.let { (tournament, ticketType) ->
        RegisterTournamentDialog(
            tournament = tournament,
            profile = playerProfile,
            ticketType = ticketType,
            isBusy = isActionBusy,
            onOpenTopUpCenter = { navigateToRoute(ROUTE_TOPUP) },
            onConfirm = { name, uid, region, teamName ->
                viewModel.registerForTournament(
                    tournament = tournament,
                    playerName = name,
                    ffUid = uid,
                    region = region,
                    teamName = teamName,
                    ticketType = ticketType
                )
                registerDialogState = null
            },
            onDismiss = { registerDialogState = null }
        )
    }

    roomDialogTournament?.let { tournament ->
        RoomCredentialsDialog(
            tournament = tournament,
            credentialsState = roomCredentialsState,
            onDismiss = {
                roomDialogTournament = null
                viewModel.selectRoomTournament(null)
            }
        )
    }
}
