package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.FreeFireMaps
import com.example.data.IndianRegions
import com.example.data.Registration
import com.example.data.RegistrationStatus
import com.example.data.Tournament
import com.example.data.TournamentMode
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CreateTournamentDialog(
    isBusy: Boolean,
    onCreate: (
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
    onDismiss: () -> Unit
) {
    val defaultDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 3600_000L))
    }
    var title by remember { mutableStateOf("ADILgamer Daily Clash") }
    var mode by remember { mutableStateOf(TournamentMode.SQUAD) }
    var mapName by remember { mutableStateOf("Bermuda") }
    var matchDate by remember { mutableStateOf(defaultDate) }
    var matchTime by remember { mutableStateOf("08:00 PM IST") }
    var releaseMinutesFromNow by remember { mutableStateOf("60") }
    var ticketCostTokens by remember { mutableStateOf("20") }
    var audienceTicketTokens by remember { mutableStateOf("10") }
    var prizePool by remember { mutableStateOf("₹500 INR + Booyah Crown") }
    var maxPlayers by remember { mutableStateOf("48") }
    var regionTag by remember { mutableStateOf("All India") }
    var initialRoomId by remember { mutableStateOf("") }
    var initialRoomPassword by remember { mutableStateOf("") }
    var roomNotes by remember { mutableStateOf("Join lobby 10 mins before match start.") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, CrimsonRedBright.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Create Daily Tournament",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )

                EsportsTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Tournament Title",
                    modifier = Modifier.testTag("admin_create_title")
                )

                Text("Match Mode", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TournamentMode.entries.forEach { item ->
                        FilterChip(
                            selected = mode == item,
                            onClick = {
                                mode = item
                                maxPlayers = when (item) {
                                    TournamentMode.SOLO -> "48"
                                    TournamentMode.DUO -> "48"
                                    TournamentMode.SQUAD -> "48"
                                }
                            },
                            label = { Text(item.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampionshipGold.copy(alpha = 0.25f),
                                selectedLabelColor = ChampionshipGoldBright
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("Free Fire Map", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FreeFireMaps.forEach { map ->
                        FilterChip(
                            selected = mapName == map,
                            onClick = { mapName = map },
                            label = { Text(map) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = NeonPurpleBright
                            )
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EsportsTextField(
                        value = matchDate,
                        onValueChange = { matchDate = it },
                        label = "Match Date",
                        placeholder = "2026-11-28",
                        modifier = Modifier.weight(1f)
                    )
                    EsportsTextField(
                        value = matchTime,
                        onValueChange = { matchTime = it },
                        label = "Match Time",
                        placeholder = "08:00 PM IST",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EsportsTextField(
                        value = maxPlayers,
                        onValueChange = { maxPlayers = it.filter { c -> c.isDigit() } },
                        label = "Player Limit (2-100)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    EsportsTextField(
                        value = releaseMinutesFromNow,
                        onValueChange = { releaseMinutesFromNow = it.filter { c -> c.isDigit() } },
                        label = "Unlock In (mins)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Match Ticket & Audience Pass (Tokens)", style = MaterialTheme.typography.labelMedium, color = ChampionshipGoldBright)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EsportsTextField(
                        value = ticketCostTokens,
                        onValueChange = { ticketCostTokens = it.filter { c -> c.isDigit() } },
                        label = "Player Ticket (0=Free)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_create_ticket_cost")
                    )
                    EsportsTextField(
                        value = audienceTicketTokens,
                        onValueChange = { audienceTicketTokens = it.filter { c -> c.isDigit() } },
                        label = "Audience Pass (0=Off)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_create_audience_cost")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("0", "10", "20", "50", "100").forEach { preset ->
                        FilterChip(
                            selected = ticketCostTokens == preset,
                            onClick = { ticketCostTokens = preset },
                            label = { Text(if (preset == "0") "Free" else "$preset T", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                EsportsTextField(
                    value = prizePool,
                    onValueChange = { prizePool = it },
                    label = "Prize Pool / Rewards"
                )

                EsportsTextField(
                    value = regionTag,
                    onValueChange = { regionTag = it },
                    label = "Region Scope",
                    placeholder = "All India"
                )

                EsportsTextField(
                    value = initialRoomId,
                    onValueChange = { initialRoomId = it },
                    label = "Map Code / Room ID (Optional now)",
                    placeholder = "Add now or when game starts"
                )

                EsportsTextField(
                    value = initialRoomPassword,
                    onValueChange = { initialRoomPassword = it },
                    label = "Room Password (Optional now)"
                )

                EsportsTextField(
                    value = roomNotes,
                    onValueChange = { roomNotes = it },
                    label = "Host Instructions"
                )

                if (errorText != null) {
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = CrimsonRedBright)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            val limit = maxPlayers.toIntOrNull() ?: 0
                            val mins = releaseMinutesFromNow.toLongOrNull() ?: 60L
                            val playerTok = ticketCostTokens.toIntOrNull() ?: 0
                            val audTok = audienceTicketTokens.toIntOrNull() ?: 0
                            when {
                                title.trim().length < 3 -> errorText = "Title must be at least 3 characters."
                                limit !in 2..100 -> errorText = "Player limit must be 2 to 100."
                                playerTok !in 0..100000 || audTok !in 0..100000 ->
                                    errorText = "Ticket cost must be 0 to 1,00,000 tokens."
                                matchDate.trim().length < 4 || matchTime.trim().length < 3 ->
                                    errorText = "Enter valid match date and time."
                                else -> {
                                    errorText = null
                                    val scheduledMillis = System.currentTimeMillis() + (mins * 60_000L)
                                    onCreate(
                                        title,
                                        mode,
                                        mapName,
                                        matchDate,
                                        matchTime,
                                        scheduledMillis,
                                        playerTok,
                                        audTok,
                                        prizePool,
                                        limit,
                                        regionTag,
                                        initialRoomId,
                                        initialRoomPassword,
                                        roomNotes
                                    )
                                }
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRedBright),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("admin_submit_tournament")
                    ) {
                        Text("Publish Match", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun RoomCredentialsEditorDialog(
    tournament: Tournament,
    isBusy: Boolean,
    onSave: (roomId: String, roomPass: String, notes: String, releaseNow: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var roomId by remember { mutableStateOf("") }
    var roomPass by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("No teaming or hacking. Join 10 mins early.") }
    var releaseNow by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Room ID & Password",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGoldBright
                )

                EsportsTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = "Custom Room ID",
                    placeholder = "e.g. 99481203"
                )
                EsportsTextField(
                    value = roomPass,
                    onValueChange = { roomPass = it },
                    label = "Room Password",
                    placeholder = "e.g. ADIL26"
                )
                EsportsTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Lobby Rules / Notes"
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = releaseNow,
                        onCheckedChange = { releaseNow = it },
                        colors = CheckboxDefaults.colors(checkedColor = ChampionshipGoldBright)
                    )
                    Text(
                        text = "Release Room ID & Pass to registered players immediately",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }

                if (errorText != null) {
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = CrimsonRedBright)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            if (roomId.trim().length < 2 || roomPass.trim().isEmpty()) {
                                errorText = "Enter valid Room ID and Password."
                            } else {
                                errorText = null
                                onSave(roomId, roomPass, notes, releaseNow)
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        Text("Save Credentials", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun PublishWinnersDialog(
    tournament: Tournament,
    existingResult: com.example.data.MatchResult? = null,
    isBusy: Boolean,
    onPublish: (
        winnerName: String,
        winnerFfUid: String,
        winnerKills: Int,
        winnerRegion: String,
        runnerUpName: String,
        thirdPlaceName: String,
        mvpName: String,
        mvpKills: Int,
        summaryNotes: String,
        awardPoints: Int
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var winnerName by remember(existingResult) { mutableStateOf(existingResult?.winnerName ?: "") }
    var winnerFfUid by remember(existingResult) { mutableStateOf(existingResult?.winnerFfUid ?: "") }
    var winnerKills by remember(existingResult) { mutableStateOf((existingResult?.winnerKills ?: 14L).toString()) }
    var winnerRegion by remember { mutableStateOf("All India") }
    var runnerUpName by remember(existingResult) { mutableStateOf(existingResult?.runnerUpName ?: "") }
    var thirdPlaceName by remember(existingResult) { mutableStateOf(existingResult?.thirdPlaceName ?: "") }
    var mvpName by remember(existingResult) { mutableStateOf(existingResult?.mvpName ?: "") }
    var mvpKills by remember(existingResult) { mutableStateOf((existingResult?.mvpKills ?: 8L).toString()) }
    var awardPoints by remember { mutableStateOf("100") }
    var summaryNotes by remember(existingResult) {
        mutableStateOf(existingResult?.summaryNotes ?: "Official Booyah verified by ADILgamer@#")
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, NeonPurpleBright.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existingResult == null) "Publish Match Winners" else "Update Match Result",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = if (existingResult == null) {
                        "Marks ${tournament.title} COMPLETED and updates the All-India Leaderboard."
                    } else {
                        "Update verified winners & MVP stats for ${tournament.title}."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGoldBright
                )

                EsportsTextField(value = winnerName, onValueChange = { winnerName = it }, label = "#1 Booyah Winner Name")
                EsportsTextField(
                    value = winnerFfUid,
                    onValueChange = { winnerFfUid = it.filter { c -> c.isDigit() } },
                    label = "Winner Free Fire UID",
                    keyboardType = KeyboardType.Number
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EsportsTextField(
                        value = winnerKills,
                        onValueChange = { winnerKills = it.filter { c -> c.isDigit() } },
                        label = "Winner Kills",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    EsportsTextField(
                        value = awardPoints,
                        onValueChange = { awardPoints = it.filter { c -> c.isDigit() } },
                        label = "Leaderboard Pts",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IndianRegions.forEach { state ->
                        FilterChip(
                            selected = winnerRegion == state,
                            onClick = { winnerRegion = state },
                            label = { Text(state, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                EsportsTextField(value = runnerUpName, onValueChange = { runnerUpName = it }, label = "#2 Runner-Up (Optional)")
                EsportsTextField(value = thirdPlaceName, onValueChange = { thirdPlaceName = it }, label = "#3 Third Place (Optional)")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EsportsTextField(
                        value = mvpName,
                        onValueChange = { mvpName = it },
                        label = "MVP Player",
                        modifier = Modifier.weight(1.3f)
                    )
                    EsportsTextField(
                        value = mvpKills,
                        onValueChange = { mvpKills = it.filter { c -> c.isDigit() } },
                        label = "MVP Kills",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(0.7f)
                    )
                }

                EsportsTextField(value = summaryNotes, onValueChange = { summaryNotes = it }, label = "Match Summary")

                if (errorText != null) {
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = CrimsonRedBright)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            when {
                                winnerName.trim().length < 2 -> errorText = "Enter Winner Name."
                                winnerFfUid.trim().length < 5 -> errorText = "Enter Winner Free Fire UID (min 5 digits)."
                                else -> {
                                    errorText = null
                                    onPublish(
                                        winnerName,
                                        winnerFfUid,
                                        winnerKills.toIntOrNull() ?: 0,
                                        winnerRegion,
                                        runnerUpName,
                                        thirdPlaceName,
                                        mvpName,
                                        mvpKills.toIntOrNull() ?: 0,
                                        summaryNotes,
                                        awardPoints.toIntOrNull() ?: 100
                                    )
                                }
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                    ) {
                        Text("Publish Winners", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun ManageRegistrationsDialog(
    tournament: Tournament,
    registrationsState: UiState<List<Registration>>,
    onUpdateStatus: (regId: String, status: RegistrationStatus) -> Unit,
    onRemoveRegistration: (regId: String, tournamentId: String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, NeonPurple.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Registered Players (${tournament.registeredCount}/${tournament.maxPlayers})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGoldBright
                )
                Spacer(modifier = Modifier.height(12.dp))

                when (registrationsState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonPurpleBright)
                        }
                    }

                    is UiState.Error -> {
                        Text(registrationsState.message, color = CrimsonRedBright)
                    }

                    is UiState.Success -> {
                        val list = registrationsState.data
                        if (list.isEmpty()) {
                            Text(
                                text = "No players have registered for this tournament yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 360.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(list, key = { it.id }) { reg ->
                                    Surface(
                                        color = ObsidianElevated,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ObsidianBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = reg.playerName + if (reg.teamName.isNotBlank()) " (${reg.teamName})" else "",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "UID: ${reg.ffUid} • ${reg.region} • ${reg.statusEnum.label}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val next = if (reg.statusEnum == RegistrationStatus.CHECKED_IN) {
                                                        RegistrationStatus.CONFIRMED
                                                    } else {
                                                        RegistrationStatus.CHECKED_IN
                                                    }
                                                    onUpdateStatus(reg.id, next)
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Check In",
                                                    tint = if (reg.statusEnum == RegistrationStatus.CHECKED_IN) {
                                                        EmeraldReady
                                                    } else TextSecondary
                                                )
                                            }
                                            IconButton(
                                                onClick = { onRemoveRegistration(reg.id, tournament.id) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Remove Player",
                                                    tint = CrimsonRedBright
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Done", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
