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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.LeaderboardEntry
import com.example.data.MatchResult
import com.example.data.TournamentMode
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ChampionshipGoldBright
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.ObsidianCard

private enum class RanksTab(val label: String) {
    LEADERBOARD("All-India Leaderboard"),
    WINNERS("Published Winners")
}

@Composable
fun LeaderboardScreen(
    leaderboardState: UiState<List<LeaderboardEntry>>,
    matchResultsState: UiState<List<MatchResult>>
) {
    var activeTab by remember { mutableStateOf(RanksTab.LEADERBOARD) }
    var modeFilter by remember { mutableStateOf<TournamentMode?>(null) }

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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RanksTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampionshipGold.copy(alpha = 0.25f),
                            selectedLabelColor = ChampionshipGoldBright
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = modeFilter == null,
                    onClick = { modeFilter = null },
                    label = { Text("All Modes") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                        selectedLabelColor = NeonPurpleBright
                    )
                )
                TournamentMode.entries.forEach { mode ->
                    FilterChip(
                        selected = modeFilter == mode,
                        onClick = { modeFilter = mode },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                            selectedLabelColor = NeonPurpleBright
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    RanksTab.LEADERBOARD -> {
                        when (leaderboardState) {
                            is UiState.Loading -> {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = ChampionshipGoldBright)
                                    }
                                }
                            }

                            is UiState.Error -> {
                                item {
                                    EmptyArenaCard(
                                        title = "Leaderboard Error",
                                        message = leaderboardState.message
                                    )
                                }
                            }

                            is UiState.Success -> {
                                val filtered = leaderboardState.data.filter {
                                    modeFilter == null || it.modeEnum == modeFilter
                                }
                                if (filtered.isEmpty()) {
                                    item {
                                        EmptyArenaCard(
                                            title = "No Leaderboard Entries Yet",
                                            message = "Standings update automatically whenever ADILgamer@# publishes match winners."
                                        )
                                    }
                                } else {
                                    items(filtered.size, key = { idx -> filtered[idx].id }) { idx ->
                                        LeaderboardRowCard(rank = idx + 1, entry = filtered[idx])
                                    }
                                }
                            }
                        }
                    }

                    RanksTab.WINNERS -> {
                        when (matchResultsState) {
                            is UiState.Loading -> {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = ChampionshipGoldBright)
                                    }
                                }
                            }

                            is UiState.Error -> {
                                item {
                                    EmptyArenaCard(
                                        title = "Results Error",
                                        message = matchResultsState.message
                                    )
                                }
                            }

                            is UiState.Success -> {
                                val filtered = matchResultsState.data.filter {
                                    modeFilter == null || it.modeEnum == modeFilter
                                }
                                if (filtered.isEmpty()) {
                                    item {
                                        EmptyArenaCard(
                                            title = "No Published Winners Yet",
                                            message = "Official Booyah results and MVP records appear here after tournaments conclude."
                                        )
                                    }
                                } else {
                                    items(filtered, key = { it.id }) { result ->
                                        WinnerShowcaseCard(result = result)
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
