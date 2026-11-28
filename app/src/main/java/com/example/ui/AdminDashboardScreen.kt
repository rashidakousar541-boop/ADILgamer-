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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.data.Registration
import com.example.data.RegistrationStatus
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
    isBusy: Boolean,
    onCreateTournament: (
        title: String,
        mode: TournamentMode,
        mapName: String,
        matchDate: String,
        matchTime: String,
        scheduledAtMillis: Long,
        prizePool: String,
        maxPlayers: Int,
        regionTag: String,
        initialRoomId: String,
        initialRoomPassword: String,
        roomNotes: String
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
                message = "Only verified owner ${TournamentRepository.ADMIN_DISPLAY_NAME} can access tournament creation, match results, and registration management."
            )
        }
        return
    }

    var activeSection by remember { mutableStateOf(AdminSectionTab.TOURNAMENTS) }
    var regSearchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showLeaderboardDialog by remember { mutableStateOf(false) }
    var roomEditorTarget by remember { mutableStateOf<Tournament?>(null) }
    var winnersTarget by remember { mutableStateOf<Tournament?>(null) }
    var registrationsTarget by remember { mutableStateOf<Tournament?>(null) }

    val tournaments = (tournamentsState as? UiState.Success)?.data ?: emptyList()
    val allRegistrations = (allRegistrationsState as? UiState.Success)?.data ?: emptyList()
    val matchResults = (matchResultsState as? UiState.Success)?.data ?: emptyList()
    val resultsByTournament = remember(matchResults) { matchResults.associateBy { it.tournamentId } }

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
                                    text = "${tournaments.size} Matches • ${allRegistrations.size} Regs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminSectionTab.entries.forEach { tab ->
                                FilterChip(
                                    selected = activeSection == tab,
                                    onClick = { activeSection = tab },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CrimsonRedBright.copy(alpha = 0.24f),
                                        selectedLabelColor = CrimsonRedBright
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_tab_${tab.name.lowercase()}")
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
            onCreate = { title, mode, map, date, time, schedMs, prize, maxP, regTag, rId, rPass, notes ->
                onCreateTournament(title, mode, map, date, time, schedMs, prize, maxP, regTag, rId, rPass, notes)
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
private fun AdminTournamentManageCard(
    tournament: Tournament,
    hasPublishedResult: Boolean,
    onToggleRegistration: (Boolean) -> Unit,
    onChangeStatus: (TournamentStatus) -> Unit,
    onEditRoom: () -> Unit,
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
                        text = "Slots: ${tournament.registeredCount}/${tournament.maxPlayers} • Room Ready: ${if (tournament.roomReady) "YES" else "NO"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tournament.roomReady) EmeraldReady else ChampionshipGoldBright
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
                    Icon(Icons.Default.Key, contentDescription = "Room", tint = ChampionshipGoldBright, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Room ID", color = ChampionshipGoldBright, style = MaterialTheme.typography.labelSmall)
                }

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
                    text = "FF UID: ${registration.ffUid} • ${registration.region} • ${registration.modeEnum.label}",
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
