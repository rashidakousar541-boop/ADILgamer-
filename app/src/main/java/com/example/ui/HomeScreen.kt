package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LeaderboardEntry
import com.example.data.MatchResult
import com.example.data.PlayerProfile
import com.example.data.Registration
import com.example.data.Tournament
import com.example.data.TournamentMode
import com.example.data.TournamentStatus
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionshipGoldBright
import com.example.ui.theme.CrimsonRedBright
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    isAdmin: Boolean,
    playerProfile: PlayerProfile?,
    tournamentsState: UiState<List<Tournament>>,
    registrations: List<Registration>,
    matchResultsState: UiState<List<MatchResult>>,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    selectedModeFilter: TournamentMode?,
    onModeFilterChange: (TournamentMode?) -> Unit,
    onRegisterClick: (Tournament) -> Unit,
    onAudienceTicketClick: (Tournament) -> Unit,
    onViewRoomClick: (Tournament) -> Unit,
    onCancelRegistration: (Tournament) -> Unit,
    onOpenProfileSetup: () -> Unit,
    onNavigateToTopUp: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToMatches: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val regMap = registrations.associateBy { it.tournamentId }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Hero Banner with ADILgamer@#thir logo & Registration / Top-Up CTA
            item {
                HeroEsportsBanner(
                    isAdmin = isAdmin,
                    playerProfile = playerProfile,
                    onPrimaryRegisterClick = {
                        val openUpcoming = (tournamentsState as? UiState.Success)?.data
                            ?.firstOrNull {
                                it.statusEnum == TournamentStatus.UPCOMING &&
                                    it.registrationOpen &&
                                    it.availableSlots > 0 &&
                                    !regMap.containsKey(it.id)
                            }
                        if (playerProfile == null) {
                            onOpenProfileSetup()
                        } else if (openUpcoming != null) {
                            onRegisterClick(openUpcoming)
                        } else {
                            onNavigateToMatches()
                        }
                    },
                    onNavigateToTopUp = onNavigateToTopUp,
                    onOpenProfileSetup = onOpenProfileSetup,
                    onNavigateToAdmin = onNavigateToAdmin
                )
            }

            // 2. Live Matches Section
            if (tournamentsState is UiState.Success) {
                val liveMatches = tournamentsState.data.filter { it.statusEnum == TournamentStatus.LIVE }
                if (liveMatches.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Live Matches",
                            subtitle = "Active custom rooms — ticketed players & audience unlock Map Code & Pass",
                            actionLabel = "My Matches",
                            onActionClick = onNavigateToMatches
                        )
                    }
                    items(liveMatches, key = { "live_${it.id}" }) { tournament ->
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

            // 3. Daily Tournaments & Upcoming Matches
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Daily Tournaments",
                        subtitle = "Free & Token-ticket Free Fire lobbies across India",
                        actionLabel = "Top-Up-In",
                        onActionClick = onNavigateToTopUp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedModeFilter == null,
                            onClick = { onModeFilterChange(null) },
                            label = { Text("All Modes") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = NeonPurpleBright
                            )
                        )
                        TournamentMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedModeFilter == mode,
                                onClick = { onModeFilterChange(mode) },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampionshipGold.copy(alpha = 0.25f),
                                    selectedLabelColor = ChampionshipGoldBright
                                )
                            )
                        }
                    }
                }
            }

            when (tournamentsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonPurpleBright)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        EmptyArenaCard(
                            title = "Unable to load tournaments",
                            message = tournamentsState.message
                        )
                    }
                }

                is UiState.Success -> {
                    val upcoming = tournamentsState.data
                        .filter { it.statusEnum == TournamentStatus.UPCOMING }
                        .filter { selectedModeFilter == null || it.modeEnum == selectedModeFilter }

                    if (upcoming.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Upcoming Matches Yet",
                                message = if (isAdmin) {
                                    "Create a daily Solo, Duo, or Squad Free Fire tournament in the Admin Panel."
                                } else {
                                    "Daily Free Fire matches by ADILgamer@# will appear here as soon as they open."
                                },
                                actionLabel = if (isAdmin) "Open Admin Panel" else null,
                                onAction = if (isAdmin) onNavigateToAdmin else null
                            )
                        }
                    } else {
                        items(upcoming, key = { "upcoming_${it.id}" }) { tournament ->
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
            }

            // 4. Recent Winners
            item {
                SectionHeader(
                    title = "Recent Winners",
                    subtitle = "Verified Booyah champions",
                    actionLabel = "All Results",
                    onActionClick = onNavigateToLeaderboard
                )
            }

            when (matchResultsState) {
                is UiState.Loading -> {}
                is UiState.Error -> {
                    item {
                        EmptyArenaCard(
                            title = "Results Unavailable",
                            message = matchResultsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val recent = matchResultsState.data.take(3)
                    if (recent.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "No Winners Published Yet",
                                message = "Official match winners and MVP kill leaders will be showcased here after each tournament."
                            )
                        }
                    } else {
                        items(recent, key = { "winner_${it.id}" }) { result ->
                            WinnerShowcaseCard(result = result)
                        }
                    }
                }
            }

            // 5. Tournament Leaderboard Preview
            item {
                SectionHeader(
                    title = "India Leaderboard",
                    subtitle = "Top ranked players & squads",
                    actionLabel = "Full Table",
                    onActionClick = onNavigateToLeaderboard
                )
            }

            when (leaderboardState) {
                is UiState.Loading -> {}
                is UiState.Error -> {
                    item {
                        EmptyArenaCard(
                            title = "Leaderboard Unavailable",
                            message = leaderboardState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val topPlayers = leaderboardState.data.take(5)
                    if (topPlayers.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = "Leaderboard Awaiting Season Results",
                                message = "Compete in daily ADILgamer@#thir tournaments to climb the All-India rankings."
                            )
                        }
                    } else {
                        items(topPlayers.size, key = { idx -> "lb_${topPlayers[idx].id}" }) { index ->
                            LeaderboardRowCard(rank = index + 1, entry = topPlayers[index])
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HeroEsportsBanner(
    isAdmin: Boolean,
    playerProfile: PlayerProfile?,
    onPrimaryRegisterClick: () -> Unit,
    onNavigateToTopUp: () -> Unit,
    onOpenProfileSetup: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianCard,
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                listOf(NeonPurpleBright, ChampionshipGoldBright, CrimsonRedBright)
            )
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Image(
                painter = painterResource(id = R.drawable.img_hero_battle),
                contentDescription = "ADILgamer@#thir Battle Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBlack.copy(alpha = 0.25f),
                                ObsidianBlack.copy(alpha = 0.85f),
                                ObsidianCard
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_adilgamer_emblem),
                        contentDescription = "ADILgamer@#thir emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, ChampionshipGoldBright, RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "ADILgamer@#thir",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "ALL-INDIA DAILY FREE FIRE SERIES",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGoldBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Join Solo, Duo & Squad matches with Free or Token Tickets & Audience Passes. Top up ₹ INR in Top-Up-In Center to unlock Map Code & Password when the game starts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary.copy(alpha = 0.9f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPrimaryRegisterClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_register_button")
                    ) {
                        Icon(
                            imageVector = if (playerProfile == null) Icons.Default.PersonAdd else Icons.Default.FlashOn,
                            contentDescription = "Register",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (playerProfile == null) "Player Setup" else "Join Match",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToTopUp,
                        border = BorderStroke(1.dp, ChampionshipGoldBright),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_topup_button")
                    ) {
                        Text(
                            text = "Top-Up ₹ (${playerProfile?.tokenBalance ?: 0L}T)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGoldBright
                        )
                    }

                    if (isAdmin) {
                        OutlinedButton(
                            onClick = onNavigateToAdmin,
                            border = BorderStroke(1.dp, CrimsonRedBright),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircle,
                                contentDescription = "Create Match",
                                tint = CrimsonRedBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else if (playerProfile != null) {
                        OutlinedButton(
                            onClick = onOpenProfileSetup,
                            border = BorderStroke(1.dp, NeonPurpleBright),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_edit_uid_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = "Edit UID",
                                tint = NeonPurpleBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
