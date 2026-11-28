package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.Registration
import com.example.data.Tournament
import com.example.data.TournamentStatus
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionshipGoldBright
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class MatchesSubTab(val label: String) {
    REGISTERED("My Registered"),
    SCHEDULE("Match Schedule"),
    HISTORY("Match History")
}

@Composable
fun MyMatchesScreen(
    tournamentsState: UiState<List<Tournament>>,
    myRegistrationsState: UiState<List<Registration>>,
    onRegisterClick: (Tournament) -> Unit,
    onAudienceTicketClick: (Tournament) -> Unit,
    onViewRoomClick: (Tournament) -> Unit,
    onCancelRegistration: (Tournament) -> Unit
) {
    var selectedTab by remember { mutableStateOf(MatchesSubTab.REGISTERED) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchesSubTab.entries.forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                            selectedLabelColor = NeonPurpleBright
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (tournamentsState is UiState.Loading || myRegistrationsState is UiState.Loading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NeonPurpleBright)
                }
                return@Column
            }

            val tournaments = (tournamentsState as? UiState.Success)?.data ?: emptyList()
            val registrations = (myRegistrationsState as? UiState.Success)?.data ?: emptyList()
            val regMap = registrations.associateBy { it.tournamentId }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    MatchesSubTab.REGISTERED -> {
                        val activeJoined = tournaments.filter {
                            regMap.containsKey(it.id) && it.statusEnum != TournamentStatus.COMPLETED
                        }
                        if (activeJoined.isEmpty()) {
                            item {
                                EmptyArenaCard(
                                    title = "No Active Registered Matches",
                                    message = "Buy a Match Ticket or Audience Pass for an upcoming match to unlock Map Code & Password when the game starts.",
                                    actionLabel = "Browse Schedule",
                                    onAction = { selectedTab = MatchesSubTab.SCHEDULE }
                                )
                            }
                        } else {
                            items(activeJoined, key = { "my_${it.id}" }) { tournament ->
                                val reg = regMap[tournament.id]
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (reg != null) {
                                        RegistrationBadgeStrip(registration = reg)
                                    }
                                    TournamentCard(
                                        tournament = tournament,
                                        isRegistered = true,
                                        registration = reg,
                                        onRegisterClick = {},
                                        onAudienceTicketClick = null,
                                        onViewRoomClick = { onViewRoomClick(tournament) },
                                        onCancelClick = { onCancelRegistration(tournament) }
                                    )
                                }
                            }
                        }
                    }

                    MatchesSubTab.SCHEDULE -> {
                        val scheduled = tournaments.filter { it.statusEnum != TournamentStatus.COMPLETED }
                        if (scheduled.isEmpty()) {
                            item {
                                EmptyArenaCard(
                                    title = "No Scheduled Matches",
                                    message = "Daily Free Fire schedules are posted by ADILgamer@#."
                                )
                            }
                        } else {
                            items(scheduled, key = { "sched_${it.id}" }) { tournament ->
                                val reg = regMap[tournament.id]
                                TournamentCard(
                                    tournament = tournament,
                                    isRegistered = reg != null,
                                    registration = reg,
                                    onRegisterClick = { onRegisterClick(tournament) },
                                    onAudienceTicketClick = { onAudienceTicketClick(tournament) },
                                    onViewRoomClick = { onViewRoomClick(tournament) },
                                    onCancelClick = { onCancelRegistration(tournament) }
                                )
                            }
                        }
                    }

                    MatchesSubTab.HISTORY -> {
                        val completed = tournaments.filter { it.statusEnum == TournamentStatus.COMPLETED }
                        if (completed.isEmpty()) {
                            item {
                                EmptyArenaCard(
                                    title = "No Completed Match History Yet",
                                    message = "Finished tournaments you played or followed will appear here."
                                )
                            }
                        } else {
                            items(completed, key = { "hist_${it.id}" }) { tournament ->
                                val reg = regMap[tournament.id]
                                TournamentCard(
                                    tournament = tournament,
                                    isRegistered = reg != null,
                                    registration = reg,
                                    onRegisterClick = {},
                                    onAudienceTicketClick = null,
                                    onViewRoomClick = { onViewRoomClick(tournament) },
                                    onCancelClick = {}
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun RegistrationBadgeStrip(registration: Registration) {
    Surface(
        color = ObsidianCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${registration.ticketTypeEnum.label} • IGN: ${registration.playerName} • UID: ${registration.ffUid}" +
                    if (registration.ticketPaidTokens > 0L) " • ${registration.ticketPaidTokens}T" else "",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = registration.statusEnum.label,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldReady
            )
        }
    }
}
