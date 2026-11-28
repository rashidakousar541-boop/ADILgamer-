package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.IndianRegions
import com.example.data.MatchResult
import com.example.data.PlayerProfile
import com.example.data.Registration
import com.example.data.RegistrationStatus
import com.example.data.TopUpRequest
import com.example.data.TopUpSettings
import com.example.data.TopUpStatus
import com.example.data.Tournament
import com.example.data.TournamentMode
import com.example.data.TournamentRepository
import com.example.data.TournamentStatus
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionshipGoldBright
import com.example.ui.theme.CrimsonRedBright
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class AdminSectionTab(val label: String) {
    TOURNAMENTS("Tournaments"),
    TOPUP("Top-Up-In"),
    REGISTRATIONS("Registrations"),
    RESULTS("Results & Ranks")
}

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    tournamentsState: UiState<List<Tournament>>,
    managedRegistrationsState: UiState<List<Registration>>,
    allRegistrationsState: UiState<List<Registration>>,
    matchResultsState: UiState<List<MatchResult>>,
    topUpSettingsState: UiState<TopUpSettings>,
    allTopUpRequestsState: UiState<List<TopUpRequest>>,
    allPlayersState: UiState<List<PlayerProfile>>,
    isBusy: Boolean,
    onCreateTournament: (
        title: String,
        mode: TournamentMode,
        mapName: String,
        matchDate: String,
        matchTime: String,
        scheduledAtMillis: Long,
        ticketCostTokens: Int,
        audienceTicketTokens: Int,
        prizePool: String,
        maxPlayers: Int,
        regionTag: String,
        initialRoomId: String,
        initialRoomPassword: String,
        roomNotes: String
    ) -> Unit,
    onUpdateTournamentPricing: (
        tournamentId: String,
        ticketCostTokens: Int,
        audienceTicketTokens: Int,
        prizePool: String
    ) -> Unit,
    onUpdateTournamentControls: (String, TournamentStatus, Boolean, Boolean) -> Unit,
    onSaveRoomCredentials: (String, String, String, Long, String, Boolean) -> Unit,
    onSelectManagedTournament: (String?) -> Unit,
    onUpdateRegistrationStatus: (String, RegistrationStatus) -> Unit,
    onRemoveRegistration: (String, String) -> Unit,
    onPublishWinners: (
        Tournament,
        String,
        String,
        Int,
        String,
        String,
        String,
        String,
        Int,
        String,
        Int
    ) -> Unit,
    onUpsertLeaderboardEntry: (String, String, String, TournamentMode, Int, Int, Int, Int) -> Unit,
    onSaveTopUpSettings: (
        upiId: String,
        merchantName: String,
        tokenRateNote: String,
        packsSpec: String,
        instructions: String,
        supportContact: String,
        minInr: Int,
        maxInr: Int,
        topUpEnabled: Boolean
    ) -> Unit,
    onReviewTopUpRequest: (TopUpRequest, Boolean, String) -> Unit,
    onAdjustPlayerTokens: (String, Long, String) -> Unit,
    onDeleteTournament: (String) -> Unit
) {
    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyArenaCard(
                title = "Admin Access Restricted",
                message = "Only verified owner ${TournamentRepository.ADMIN_DISPLAY_NAME} can access tournament creation, Top-Up-In controls, match results, and registration management."
            )
        }
        return
    }

    var activeSection by remember { mutableStateOf(AdminSectionTab.TOURNAMENTS) }
    var regSearchQuery by remember { mutableStateOf("") }
    var showPendingTopUpsOnly by remember { mutableStateOf(true) }
    var playerSearchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showLeaderboardDialog by remember { mutableStateOf(false) }
    var roomEditorTarget by remember { mutableStateOf<Tournament?>(null) }
    var pricingEditorTarget by remember { mutableStateOf<Tournament?>(null) }
    var winnersTarget by remember { mutableStateOf<Tournament?>(null) }
    var registrationsTarget by remember { mutableStateOf<Tournament?>(null) }
    var adjustTokensTarget by remember { mutableStateOf<PlayerProfile?>(null) }

    val tournaments = (tournamentsState as? UiState.Success)?.data ?: emptyList()
    val allRegistrations = (allRegistrationsState as? UiState.Success)?.data ?: emptyList()
    val matchResults = (matchResultsState as? UiState.Success)?.data ?: emptyList()
    val resultsByTournament = remember(matchResults) { matchResults.associateBy { it.tournamentId } }
    val topUpSettings = (topUpSettingsState as? UiState.Success)?.data ?: TopUpSettings()
    val allTopUpRequests = (allTopUpRequestsState as? UiState.Success)?.data ?: emptyList()
    val pendingTopUpCount = remember(allTopUpRequests) {
        allTopUpRequests.count { it.statusEnum == TopUpStatus.PENDING }
    }
    val allPlayers = (allPlayersState as? UiState.Success)?.data ?: emptyList()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.5.dp, CrimsonRedBright.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin Dashboard",
                                    tint = CrimsonRedBright,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Admin Control Center",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Owner: ${TournamentRepository.ADMIN_DISPLAY_NAME}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampionshipGoldBright
                                    )
                                }
                            }
                            Surface(
                                color = ObsidianElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ObsidianBorder)
                            ) {
                                Text(
                                    text = "${tournaments.size} Matches • $pendingTopUpCount TopUp",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pendingTopUpCount > 0) ChampionshipGoldBright else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRedBright),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("admin_create_match_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Create Match", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Create Match", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { showLeaderboardDialog = true },
                                border = BorderStroke(1.dp, ChampionshipGoldBright),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_update_leaderboard_button")
                            ) {
                                Icon(
                                    Icons.Default.Leaderboard,
                                    contentDescription = "Leaderboard",
                                    tint = ChampionshipGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Rankings", color = ChampionshipGoldBright, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminSectionTab.entries.forEach { tab ->
                                val labelText = if (tab == AdminSectionTab.TOPUP && pendingTopUpCount > 0) {
                                    "${tab.label} ($pendingTopUpCount)"
                                } else {
                                    tab.label
                                }
                                FilterChip(
                                    selected = activeSection == tab,
                                    onClick = { activeSection = tab },
                                    label = { Text(labelText, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CrimsonRedBright.copy(alpha = 0.24f),
                                        selectedLabelColor = CrimsonRedBright
                                    ),
                                    modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            when (activeSection) {
                AdminSectionTab.TOURNAMENTS -> {
                    if (tournamentsState is UiState.Loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CrimsonRedBright)
                            }
                        }
                    } else if (tournaments.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Tournaments Created",
                                message = "Tap 'Create Match' above to publish your first daily Free Fire tournament.",
                                actionLabel = "Create First Match",
                                onAction = { showCreateDialog = true }
                            )
                        }
                    } else {
                        items(tournaments, key = { "admin_${it.id}" }) { tournament ->
                            AdminTournamentManageCard(
                                tournament = tournament,
                                hasPublishedResult = resultsByTournament.containsKey(tournament.id),
                                onToggleRegistration = { open ->
                                    onUpdateTournamentControls(
                                        tournament.id,
                                        tournament.statusEnum,
                                        open,
                                        tournament.roomReady
                                    )
                                },
                                onChangeStatus = { nextStatus ->
                                    onUpdateTournamentControls(
                                        tournament.id,
                                        nextStatus,
                                        if (nextStatus == TournamentStatus.UPCOMING) tournament.registrationOpen else false,
                                        if (nextStatus == TournamentStatus.LIVE) true else tournament.roomReady
                                    )
                                },
                                onEditRoom = { roomEditorTarget = tournament },
                                onEditPricing = { pricingEditorTarget = tournament },
                                onManagePlayers = {
                                    onSelectManagedTournament(tournament.id)
                                    registrationsTarget = tournament
                                },
                                onPublishWinners = { winnersTarget = tournament },
                                onDelete = { onDeleteTournament(tournament.id) }
                            )
                        }
                    }
                }

                AdminSectionTab.TOPUP -> {
                    item {
                        AdminTopUpSettingsCard(
                            settings = topUpSettings,
                            isBusy = isBusy,
                            onSave = onSaveTopUpSettings
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "₹ INR Top-Up-In Requests",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = showPendingTopUpsOnly,
                                    onClick = { showPendingTopUpsOnly = true },
                                    label = { Text("Pending ($pendingTopUpCount)", style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = !showPendingTopUpsOnly,
                                    onClick = { showPendingTopUpsOnly = false },
                                    label = { Text("All (${allTopUpRequests.size})", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    val displayedRequests = if (showPendingTopUpsOnly) {
                        allTopUpRequests.filter { it.statusEnum == TopUpStatus.PENDING }
                    } else {
                        allTopUpRequests
                    }

                    if (displayedRequests.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = if (showPendingTopUpsOnly) "No Pending Top-Up-In Requests" else "No Top-Up-In Requests Yet",
                                message = "When players submit ₹ INR UPI payments and UTR numbers, verify and approve them here."
                            )
                        }
                    } else {
                        items(displayedRequests, key = { "ad_topup_${it.id}" }) { req ->
                            AdminTopUpRequestCard(
                                request = req,
                                isBusy = isBusy,
                                onApprove = { note -> onReviewTopUpRequest(req, true, note) },
                                onReject = { note -> onReviewTopUpRequest(req, false, note) }
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Player Token Wallets (${allPlayers.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            EsportsTextField(
                                value = playerSearchQuery,
                                onValueChange = { playerSearchQuery = it },
                                label = "Search Player IGN, FF UID, or Email",
                                placeholder = "Find player wallet..."
                            )
                        }
                    }

                    val filteredPlayers = allPlayers.filter { p ->
                        val q = playerSearchQuery.trim()
                        q.isBlank() ||
                            p.playerName.contains(q, ignoreCase = true) ||
                            p.ffUid.contains(q, ignoreCase = true) ||
                            (p.email ?: "").contains(q, ignoreCase = true)
                    }

                    if (filteredPlayers.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Player Wallets Found",
                                message = "Players appear here after creating their profile or submitting a Top-Up-In request."
                            )
                        }
                    } else {
                        items(filteredPlayers, key = { "wallet_${it.userId.ifBlank { it.id }}" }) { player ->
                            AdminPlayerWalletRow(
                                player = player,
                                onAdjustTokens = { adjustTokensTarget = player }
                            )
                        }
                    }
                }

                AdminSectionTab.REGISTRATIONS -> {
                    item {
                        EsportsTextField(
                            value = regSearchQuery,
                            onValueChange = { regSearchQuery = it },
                            label = "Search Player Name, FF UID, or Match",
                            placeholder = "Filter registrations..."
                        )
                    }
                    val filteredRegs = allRegistrations.filter { reg ->
                        val q = regSearchQuery.trim()
                        q.isBlank() ||
                            reg.playerName.contains(q, ignoreCase = true) ||
                            reg.ffUid.contains(q, ignoreCase = true) ||
                            reg.tournamentTitle.contains(q, ignoreCase = true) ||
                            reg.teamName.contains(q, ignoreCase = true)
                    }
                    if (filteredRegs.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Player Registrations Found",
                                message = if (allRegistrations.isEmpty()) {
                                    "Registered players across all tournaments will appear here."
                                } else {
                                    "No registrations match \"$regSearchQuery\"."
                                }
                            )
                        }
                    } else {
                        items(filteredRegs, key = { "allreg_${it.id}" }) { reg ->
                            AdminGlobalRegistrationRow(
                                registration = reg,
                                onToggleCheckIn = {
                                    val next = if (reg.statusEnum == RegistrationStatus.CHECKED_IN) {
                                        RegistrationStatus.CONFIRMED
                                    } else {
                                        RegistrationStatus.CHECKED_IN
                                    }
                                    onUpdateRegistrationStatus(reg.id, next)
                                },
                                onRemove = { onRemoveRegistration(reg.id, reg.tournamentId) }
                            )
                        }
                    }
                }

                AdminSectionTab.RESULTS -> {
                    if (tournaments.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Matches to Score",
                                message = "Create a tournament first, then publish or update match results here."
                            )
                        }
                    } else {
                        items(tournaments, key = { "res_tourn_${it.id}" }) { tournament ->
                            val existing = resultsByTournament[tournament.id]
                            AdminResultControlCard(
                                tournament = tournament,
                                existingResult = existing,
                                onEditResult = { winnersTarget = tournament }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCreateDialog) {
        CreateTournamentDialog(
            isBusy = isBusy,
            onCreate = { title, mode, map, date, time, schedMs, playerTok, audTok, prize, maxP, regTag, rId, rPass, notes ->
                onCreateTournament(title, mode, map, date, time, schedMs, playerTok, audTok, prize, maxP, regTag, rId, rPass, notes)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    roomEditorTarget?.let { target ->
        RoomCredentialsEditorDialog(
            tournament = target,
            isBusy = isBusy,
            onSave = { roomId, pass, notes, releaseNow ->
                onSaveRoomCredentials(
                    target.id,
                    roomId,
                    pass,
                    target.scheduledAtMillis,
                    notes,
                    releaseNow
                )
                roomEditorTarget = null
            },
            onDismiss = { roomEditorTarget = null }
        )
    }

    pricingEditorTarget?.let { target ->
        EditTournamentPricingDialog(
            tournament = target,
            isBusy = isBusy,
            onSave = { ticketCost, audienceCost, prizePool ->
                onUpdateTournamentPricing(target.id, ticketCost, audienceCost, prizePool)
                pricingEditorTarget = null
            },
            onDismiss = { pricingEditorTarget = null }
        )
    }

    winnersTarget?.let { target ->
        PublishWinnersDialog(
            tournament = target,
            existingResult = resultsByTournament[target.id],
            isBusy = isBusy,
            onPublish = { wName, wUid, wKills, wRegion, rUp, third, mvp, mKills, notes, pts ->
                onPublishWinners(target, wName, wUid, wKills, wRegion, rUp, third, mvp, mKills, notes, pts)
                winnersTarget = null
            },
            onDismiss = { winnersTarget = null }
        )
    }

    registrationsTarget?.let { target ->
        ManageRegistrationsDialog(
            tournament = target,
            registrationsState = managedRegistrationsState,
            onUpdateStatus = onUpdateRegistrationStatus,
            onRemoveRegistration = onRemoveRegistration,
            onDismiss = {
                registrationsTarget = null
                onSelectManagedTournament(null)
            }
        )
    }

    adjustTokensTarget?.let { target ->
        AdjustTokensDialog(
            player = target,
            isBusy = isBusy,
            onConfirm = { delta, reason ->
                val targetUid = target.userId.ifBlank { target.id }
                onAdjustPlayerTokens(targetUid, delta, reason)
                adjustTokensTarget = null
            },
            onDismiss = { adjustTokensTarget = null }
        )
    }

    if (showLeaderboardDialog) {
        UpsertLeaderboardDialog(
            isBusy = isBusy,
            onSave = { name, uid, region, mode, played, wins, kills, pts ->
                onUpsertLeaderboardEntry(name, uid, region, mode, played, wins, kills, pts)
                showLeaderboardDialog = false
            },
            onDismiss = { showLeaderboardDialog = false }
        )
    }
}

@Composable
private fun AdminTopUpSettingsCard(
    settings: TopUpSettings,
    isBusy: Boolean,
    onSave: (String, String, String, String, String, String, Int, Int, Boolean) -> Unit
) {
    var upiId by remember(settings.upiId) { mutableStateOf(settings.upiId) }
    var merchantName by remember(settings.merchantName) { mutableStateOf(settings.merchantName) }
    var tokenRateNote by remember(settings.tokenRateNote) { mutableStateOf(settings.tokenRateNote) }
    var packsSpec by remember(settings.packsSpec) { mutableStateOf(settings.packsSpec) }
    var instructions by remember(settings.instructions) { mutableStateOf(settings.instructions) }
    var supportContact by remember(settings.supportContact) { mutableStateOf(settings.supportContact) }
    var minInr by remember(settings.minInr) { mutableStateOf(settings.minInr.toString()) }
    var maxInr by remember(settings.maxInr) { mutableStateOf(settings.maxInr.toString()) }
    var topUpEnabled by remember(settings.topUpEnabled) { mutableStateOf(settings.topUpEnabled) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(settings) {
        upiId = settings.upiId
        merchantName = settings.merchantName
        tokenRateNote = settings.tokenRateNote
        packsSpec = settings.packsSpec
        instructions = settings.instructions
        supportContact = settings.supportContact
        minInr = settings.minInr.toString()
        maxInr = settings.maxInr.toString()
        topUpEnabled = settings.topUpEnabled
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Top-Up-In Payment Controls (₹ INR)",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionshipGoldBright
                    )
                    Text(
                        text = if (topUpEnabled) "Top-Up-In: ENABLED" else "Top-Up-In: PAUSED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (topUpEnabled) EmeraldReady else CrimsonRedBright
                    )
                }
                Switch(
                    checked = topUpEnabled,
                    onCheckedChange = { topUpEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = EmeraldReady)
                )
            }

            EsportsTextField(
                value = upiId,
                onValueChange = { upiId = it },
                label = "Owner UPI ID (GPay / PhonePe / Paytm)",
                placeholder = "e.g. adilgamer@okicici",
                modifier = Modifier.testTag("admin_topup_upi_input")
            )
            EsportsTextField(
                value = merchantName,
                onValueChange = { merchantName = it },
                label = "UPI Merchant / Payee Name"
            )
            EsportsTextField(
                value = packsSpec,
                onValueChange = { packsSpec = it },
                label = "INR:Tokens Packs (comma separated)",
                placeholder = "10:10,25:25,50:52,100:105,250:270,500:560"
            )
            EsportsTextField(
                value = tokenRateNote,
                onValueChange = { tokenRateNote = it },
                label = "Rate Banner Note"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EsportsTextField(
                    value = minInr,
                    onValueChange = { minInr = it.filter { c -> c.isDigit() } },
                    label = "Min ₹ INR",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                EsportsTextField(
                    value = maxInr,
                    onValueChange = { maxInr = it.filter { c -> c.isDigit() } },
                    label = "Max ₹ INR",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
            EsportsTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = "Player Payment Instructions",
                singleLine = false
            )
            EsportsTextField(
                value = supportContact,
                onValueChange = { supportContact = it },
                label = "Support Contact (Optional)"
            )

            if (validationError != null) {
                Text(validationError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonRedBright)
            }

            Button(
                onClick = {
                    val minVal = minInr.toIntOrNull() ?: 10
                    val maxVal = maxInr.toIntOrNull() ?: 10000
                    when {
                        merchantName.trim().length < 2 -> validationError = "Merchant name is required."
                        minVal !in 1..50000 || maxVal !in minVal..100000 ->
                            validationError = "Check Min/Max INR limits."
                        else -> {
                            validationError = null
                            onSave(
                                upiId,
                                merchantName,
                                tokenRateNote,
                                packsSpec,
                                instructions,
                                supportContact,
                                minVal,
                                maxVal,
                                topUpEnabled
                            )
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampionshipGold,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_save_topup_settings")
            ) {
                Text("Save Top-Up-In Settings", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun AdminTopUpRequestCard(
    request: TopUpRequest,
    isBusy: Boolean,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit
) {
    var note by remember(request.id) { mutableStateOf("") }
    val statusColor = when (request.statusEnum) {
        TopUpStatus.APPROVED -> EmeraldReady
        TopUpStatus.REJECTED -> CrimsonRedBright
        TopUpStatus.PENDING -> ChampionshipGoldBright
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${request.playerName} • ₹${request.amountInr} INR -> ${request.tokensRequested} Tokens",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "${request.paymentApp} • UTR: ${request.upiRefId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampionshipGoldBright
                    )
                    Text(
                        text = "UID: ${request.ffUid} • ${request.playerEmail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Text(
                    text = request.statusEnum.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }

            if (request.statusEnum == TopUpStatus.PENDING) {
                EsportsTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Verification Note (Optional)",
                    placeholder = "UTR verified / invalid ref"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onReject(note) },
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, CrimsonRedBright),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("admin_reject_topup_${request.id}")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Reject", tint = CrimsonRedBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", color = CrimsonRedBright, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { onApprove(note) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldReady, contentColor = ObsidianBlack),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp)
                            .testTag("admin_approve_topup_${request.id}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Approve", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve & Credit", style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else if (request.adminNote.isNotBlank()) {
                Text(
                    text = "Note: ${request.adminNote} (${request.reviewedBy})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun AdminPlayerWalletRow(
    player: PlayerProfile,
    onAdjustTokens: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.playerName.ifBlank { "Player" },
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "FF UID: ${player.ffUid} • ${player.email ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "Wallet: ${player.tokenBalance} Tokens (₹${player.tokenBalance})",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionshipGoldBright
                )
            }
            OutlinedButton(
                onClick = onAdjustTokens,
                border = BorderStroke(1.dp, NeonPurpleBright),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = "Adjust Tokens",
                    tint = NeonPurpleBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ / -", color = NeonPurpleBright, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun AdminTournamentManageCard(
    tournament: Tournament,
    hasPublishedResult: Boolean,
    onToggleRegistration: (Boolean) -> Unit,
    onChangeStatus: (TournamentStatus) -> Unit,
    onEditRoom: () -> Unit,
    onEditPricing: () -> Unit,
    onManagePlayers: () -> Unit,
    onPublishWinners: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${tournament.modeEnum.label} • ${tournament.mapName} • ${tournament.matchDate} ${tournament.matchTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Slots: ${tournament.registeredCount}/${tournament.maxPlayers} • Ticket: ${tournament.ticketDisplayLabel} • Aud: ${tournament.audienceTicketTokens}T (${tournament.audienceCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampionshipGoldBright
                    )
                    Text(
                        text = "Room Ready: ${if (tournament.roomReady) "YES (Map Code & Pass Visible)" else "LOCKED"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tournament.roomReady) EmeraldReady else TextSecondary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Tournament",
                        tint = CrimsonRedBright
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (tournament.registrationOpen) "Registration: OPEN" else "Registration: CLOSED",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (tournament.registrationOpen) EmeraldReady else TextSecondary
                )
                Switch(
                    checked = tournament.registrationOpen,
                    onCheckedChange = onToggleRegistration,
                    colors = SwitchDefaults.colors(checkedThumbColor = EmeraldReady)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TournamentStatus.entries.forEach { st ->
                    FilterChip(
                        selected = tournament.statusEnum == st,
                        onClick = { onChangeStatus(st) },
                        label = { Text(st.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.28f),
                            selectedLabelColor = NeonPurpleBright
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEditRoom,
                    border = BorderStroke(1.dp, ChampionshipGoldBright.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.Key, contentDescription = "Map Code", tint = ChampionshipGoldBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Map Code", color = ChampionshipGoldBright, style = MaterialTheme.typography.labelSmall)
                }

                OutlinedButton(
                    onClick = onEditPricing,
                    border = BorderStroke(1.dp, EmeraldReady.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.ConfirmationNumber, contentDescription = "Tickets", tint = EmeraldReady, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tickets", color = EmeraldReady, style = MaterialTheme.typography.labelSmall)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onManagePlayers,
                    border = BorderStroke(1.dp, NeonPurpleBright.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.Groups, contentDescription = "Players", tint = NeonPurpleBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Players", color = NeonPurpleBright, style = MaterialTheme.typography.labelSmall)
                }

                Button(
                    onClick = onPublishWinners,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = if (hasPublishedResult) Icons.Default.Edit else Icons.Default.EmojiEvents,
                        contentDescription = "Results",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hasPublishedResult) "Edit Result" else "Winners",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun EditTournamentPricingDialog(
    tournament: Tournament,
    isBusy: Boolean,
    onSave: (ticketCostTokens: Int, audienceTicketTokens: Int, prizePool: String) -> Unit,
    onDismiss: () -> Unit
) {
    var ticketCost by remember(tournament) { mutableStateOf(tournament.ticketCostTokens.toString()) }
    var audienceCost by remember(tournament) { mutableStateOf(tournament.audienceTicketTokens.toString()) }
    var prizePool by remember(tournament) { mutableStateOf(tournament.prizePool) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, EmeraldReady.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Edit Match Tickets & Prize", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(tournament.title, style = MaterialTheme.typography.bodySmall, color = ChampionshipGoldBright)
                EsportsTextField(
                    value = ticketCost,
                    onValueChange = { ticketCost = it.filter { c -> c.isDigit() } },
                    label = "Player Ticket Cost (Tokens, 0 = Free)",
                    keyboardType = KeyboardType.Number
                )
                EsportsTextField(
                    value = audienceCost,
                    onValueChange = { audienceCost = it.filter { c -> c.isDigit() } },
                    label = "Audience Ticket Cost (Tokens, 0 = Off)",
                    keyboardType = KeyboardType.Number
                )
                EsportsTextField(
                    value = prizePool,
                    onValueChange = { prizePool = it },
                    label = "Prize Pool / Rewards"
                )
                if (errorText != null) {
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = CrimsonRedBright)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            val pTok = ticketCost.toIntOrNull() ?: -1
                            val aTok = audienceCost.toIntOrNull() ?: -1
                            when {
                                pTok !in 0..100000 || aTok !in 0..100000 ->
                                    errorText = "Ticket cost must be 0 to 1,00,000."
                                prizePool.trim().length < 2 ->
                                    errorText = "Enter valid prize pool."
                                else -> {
                                    errorText = null
                                    onSave(pTok, aTok, prizePool)
                                }
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldReady, contentColor = ObsidianBlack),
                        modifier = Modifier.weight(1.3f).height(48.dp)
                    ) {
                        Text("Update", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdjustTokensDialog(
    player: PlayerProfile,
    isBusy: Boolean,
    onConfirm: (deltaTokens: Long, reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    var isAdd by remember { mutableStateOf(true) }
    var amountInput by remember { mutableStateOf("50") }
    var reason by remember { mutableStateOf("Admin Top-Up Credit") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, NeonPurpleBright.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Adjust Player Wallet", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    text = "${player.playerName} • Current Balance: ${player.tokenBalance} Tokens",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGoldBright
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = isAdd,
                        onClick = { isAdd = true },
                        label = { Text("+ Credit Tokens") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isAdd,
                        onClick = { isAdd = false },
                        label = { Text("- Deduct Tokens") },
                        modifier = Modifier.weight(1f)
                    )
                }
                EsportsTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter { c -> c.isDigit() } },
                    label = "Token Amount",
                    keyboardType = KeyboardType.Number
                )
                EsportsTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = "Reason / Note"
                )
                if (errorText != null) {
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = CrimsonRedBright)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            val amt = amountInput.toLongOrNull() ?: 0L
                            if (amt <= 0L) {
                                errorText = "Enter amount > 0."
                            } else {
                                errorText = null
                                onConfirm(if (isAdd) amt else -amt, reason)
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAdd) EmeraldReady else CrimsonRedBright,
                            contentColor = if (isAdd) ObsidianBlack else TextPrimary
                        ),
                        modifier = Modifier.weight(1.3f).height(48.dp)
                    ) {
                        Text(if (isAdd) "Credit" else "Deduct", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminGlobalRegistrationRow(
    registration: Registration,
    onToggleCheckIn: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = registration.playerName + if (registration.teamName.isNotBlank()) " • ${registration.teamName}" else "",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "FF UID: ${registration.ffUid} • ${registration.ticketTypeEnum.label} (${registration.ticketPaidTokens}T) • ${registration.region}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGoldBright
                )
                Text(
                    text = "${registration.tournamentTitle} (${registration.statusEnum.label})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onToggleCheckIn) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Toggle Check-In",
                    tint = if (registration.statusEnum == RegistrationStatus.CHECKED_IN) EmeraldReady else TextSecondary
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove Registration",
                    tint = CrimsonRedBright
                )
            }
        }
    }
}

@Composable
private fun AdminResultControlCard(
    tournament: Tournament,
    existingResult: MatchResult?,
    onEditResult: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (existingResult != null) ChampionshipGold.copy(alpha = 0.5f) else ObsidianBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tournament.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = "${tournament.modeEnum.label} • ${tournament.matchDate} • ${tournament.statusEnum.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = onEditResult,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (existingResult != null) ChampionshipGold else NeonPurple,
                        contentColor = if (existingResult != null) ObsidianBlack else TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = if (existingResult != null) "Update Result" else "Publish Result",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            if (existingResult != null) {
                Text(
                    text = "Winner: ${existingResult.winnerName} (UID ${existingResult.winnerFfUid}, ${existingResult.winnerKills} Kills) • MVP: ${existingResult.mvpName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGoldBright
                )
            }
        }
    }
}

@Composable
private fun UpsertLeaderboardDialog(
    isBusy: Boolean,
    onSave: (String, String, String, TournamentMode, Int, Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("All India") }
    var mode by remember { mutableStateOf(TournamentMode.SQUAD) }
    var played by remember { mutableStateOf("1") }
    var wins by remember { mutableStateOf("1") }
    var kills by remember { mutableStateOf("10") }
    var points by remember { mutableStateOf("100") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Update Leaderboard Player", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                EsportsTextField(value = name, onValueChange = { name = it }, label = "Player / Squad Name")
                EsportsTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { c -> c.isDigit() } },
                    label = "Free Fire UID",
                    keyboardType = KeyboardType.Number
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TournamentMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IndianRegions.forEach { st ->
                        FilterChip(selected = region == st, onClick = { region = st }, label = { Text(st) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EsportsTextField(
                        value = wins,
                        onValueChange = { wins = it.filter { c -> c.isDigit() } },
                        label = "Booyahs",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    EsportsTextField(
                        value = kills,
                        onValueChange = { kills = it.filter { c -> c.isDigit() } },
                        label = "Kills",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    EsportsTextField(
                        value = points,
                        onValueChange = { points = it.filter { c -> c.isDigit() } },
                        label = "Points",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            if (name.trim().length >= 2 && ffUid.trim().length >= 5) {
                                onSave(
                                    name,
                                    ffUid,
                                    region,
                                    mode,
                                    played.toIntOrNull() ?: 1,
                                    wins.toIntOrNull() ?: 0,
                                    kills.toIntOrNull() ?: 0,
                                    points.toIntOrNull() ?: 0
                                )
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = ObsidianBlack),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text("Save Rank", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
