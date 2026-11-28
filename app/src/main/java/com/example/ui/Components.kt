package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.IndianRegions
import com.example.data.LeaderboardEntry
import com.example.data.MatchResult
import com.example.data.PlayerProfile
import com.example.data.Registration
import com.example.data.RoomCredentials
import com.example.data.TicketType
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
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdilGamerBrandHeader(
    isAdmin: Boolean,
    playerProfile: PlayerProfile?,
    onTopUpClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ObsidianSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(NeonPurpleBright, ChampionshipGoldBright, CrimsonRedBright)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_adilgamer_emblem),
                        contentDescription = "ADILgamer@#thir Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "ADILgamer@#thir",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ChampionshipGoldBright)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isAdmin) "OWNER • ${TournamentRepository.ADMIN_DISPLAY_NAME}" else "FREE FIRE INDIA ARENA",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAdmin) CrimsonRedBright else ChampionshipGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onTopUpClick,
                    color = ChampionshipGold.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, ChampionshipGoldBright.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("header_topup_wallet_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Arena Tokens Wallet",
                            tint = ChampionshipGoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${playerProfile?.tokenBalance ?: 0L} T",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGoldBright,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onProfileClick,
                    color = ObsidianCard,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("header_profile_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Player Account",
                            tint = NeonPurpleBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = playerProfile?.playerName?.take(8) ?: "Setup",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(status: TournamentStatus, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    val (bgColor, borderColor, textColor, label) = when (status) {
        TournamentStatus.LIVE -> listOf(
            CrimsonRedBright.copy(alpha = 0.22f),
            CrimsonRedBright,
            Color(0xFFFFB4C0),
            "LIVE NOW"
        )
        TournamentStatus.UPCOMING -> listOf(
            ChampionshipGold.copy(alpha = 0.18f),
            ChampionshipGold,
            ChampionshipGoldBright,
            "UPCOMING"
        )
        TournamentStatus.COMPLETED -> listOf(
            NeonPurple.copy(alpha = 0.18f),
            NeonPurple,
            NeonPurpleBright,
            "COMPLETED"
        )
    }

    Surface(
        color = bgColor as Color,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, (borderColor as Color).copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (status == TournamentStatus.LIVE) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CrimsonRedBright.copy(alpha = pulseAlpha))
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label as String,
                style = MaterialTheme.typography.labelSmall,
                color = textColor as Color
            )
        }
    }
}

@Composable
fun ModePill(mode: TournamentMode, modifier: Modifier = Modifier) {
    val accent = when (mode) {
        TournamentMode.SOLO -> CrimsonRedBright
        TournamentMode.DUO -> ChampionshipGoldBright
        TournamentMode.SQUAD -> NeonPurpleBright
    }
    Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Text(
            text = mode.label,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TournamentCard(
    tournament: Tournament,
    isRegistered: Boolean,
    registration: Registration? = null,
    onRegisterClick: () -> Unit,
    onAudienceTicketClick: (() -> Unit)? = null,
    onViewRoomClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bannerRes = when (tournament.bannerKey.uppercase()) {
        "SOLO" -> R.drawable.img_banner_solo
        "SQUAD" -> R.drawable.img_banner_squad
        else -> R.drawable.img_hero_battle
    }
    val fillFraction by animateFloatAsState(
        targetValue = if (tournament.maxPlayers > 0) {
            (tournament.registeredCount.toFloat() / tournament.maxPlayers.toFloat()).coerceIn(0f, 1f)
        } else 0f,
        animationSpec = spring(),
        label = "slot_fill"
    )
    val isPaid = tournament.ticketCostTokens > 0L

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                tournament.statusEnum == TournamentStatus.LIVE -> CrimsonRedBright.copy(alpha = 0.7f)
                isRegistered -> EmeraldReady.copy(alpha = 0.7f)
                else -> ObsidianBorder
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Image(
                    painter = painterResource(id = bannerRes),
                    contentDescription = "${tournament.title} banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianCard
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ModePill(mode = tournament.modeEnum)
                        Surface(
                            color = if (isPaid) ChampionshipGold.copy(alpha = 0.22f) else EmeraldReady.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isPaid) ChampionshipGoldBright.copy(alpha = 0.75f) else EmeraldReady.copy(alpha = 0.6f)
                            )
                        ) {
                            Text(
                                text = if (isPaid) "${tournament.ticketCostTokens} TOKENS" else "FREE",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPaid) ChampionshipGoldBright else Color(0xFF6EE7B7),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    StatusPill(status = tournament.statusEnum)
                }

                if (isRegistered) {
                    val isAudience = registration?.ticketTypeEnum == TicketType.AUDIENCE
                    Surface(
                        color = if (isAudience) ChampionshipGold.copy(alpha = 0.94f) else EmeraldReady.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isAudience) Icons.Default.Visibility else Icons.Default.CheckCircle,
                                contentDescription = "Ticket Confirmed",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAudience) "AUDIENCE PASS" else "TICKET PAID",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianBlack
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Match Date",
                            tint = NeonPurpleBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tournament.matchDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Match Time",
                            tint = ChampionshipGoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tournament.matchTime,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Map & Region",
                            tint = CrimsonRedBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${tournament.mapName} • ${tournament.regionTag}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Prize",
                            tint = ChampionshipGoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = tournament.prizePool,
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGoldBright
                        )
                    }
                }

                if (tournament.audienceTicketTokens > 0L) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Audience Ticket: ${tournament.audienceTicketTokens} Tokens (₹${tournament.audienceTicketTokens}) • ${tournament.audienceCount} watching",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonPurpleBright
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tournament.registeredCount}/${tournament.maxPlayers} Players",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = if (tournament.availableSlots > 0) "${tournament.availableSlots} slots left" else "FULL",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tournament.availableSlots > 0) EmeraldReady else CrimsonRedBright
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { fillFraction },
                    color = if (tournament.statusEnum == TournamentStatus.LIVE) CrimsonRedBright else NeonPurpleBright,
                    trackColor = ObsidianElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

                when {
                    isRegistered -> {
                        val canRevealRoom = tournament.roomReady ||
                            tournament.statusEnum == TournamentStatus.LIVE ||
                            (tournament.scheduledAtMillis > 0 && System.currentTimeMillis() >= tournament.scheduledAtMillis)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onViewRoomClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canRevealRoom) ChampionshipGold else ObsidianElevated,
                                    contentColor = if (canRevealRoom) ObsidianBlack else TextPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("view_room_button_${tournament.id}")
                            ) {
                                Icon(
                                    imageVector = if (canRevealRoom) Icons.Default.Key else Icons.Default.Lock,
                                    contentDescription = "Map Code & Password",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (canRevealRoom) "Map Code & Pass" else "Map Room Locked",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            if (tournament.statusEnum == TournamentStatus.UPCOMING) {
                                OutlinedButton(
                                    onClick = onCancelClick,
                                    border = BorderStroke(1.dp, CrimsonRedBright.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("leave_match_button_${tournament.id}")
                                ) {
                                    Text(
                                        text = if ((registration?.ticketPaidTokens ?: 0L) > 0L) "Refund" else "Leave",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CrimsonRedBright
                                    )
                                }
                            }
                        }
                    }

                    tournament.statusEnum == TournamentStatus.UPCOMING &&
                        tournament.registrationOpen &&
                        tournament.availableSlots > 0 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onRegisterClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPaid) ChampionshipGold else NeonPurple,
                                    contentColor = if (isPaid) ObsidianBlack else Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("register_match_button_${tournament.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPaid) Icons.Default.ConfirmationNumber else Icons.Default.SportsEsports,
                                    contentDescription = "Match Ticket",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPaid) {
                                        "Buy Ticket • ${tournament.ticketCostTokens} Tokens (${tournament.modeEnum.label})"
                                    } else {
                                        "Register Free (${tournament.modeEnum.label})"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            if (onAudienceTicketClick != null && tournament.audienceTicketTokens > 0L) {
                                OutlinedButton(
                                    onClick = onAudienceTicketClick,
                                    border = BorderStroke(1.dp, NeonPurpleBright.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("audience_ticket_button_${tournament.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = "Audience Ticket",
                                        tint = NeonPurpleBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Audience Ticket • ${tournament.audienceTicketTokens} Tokens",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonPurpleBright
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = ObsidianElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when {
                                            tournament.statusEnum == TournamentStatus.COMPLETED -> "Match Completed — Check Winners"
                                            tournament.statusEnum == TournamentStatus.LIVE -> "Match Live — Player Entry Closed"
                                            tournament.availableSlots == 0L -> "Player Lobby Full"
                                            else -> "Registration Closed"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            if (onAudienceTicketClick != null &&
                                tournament.audienceTicketTokens > 0L &&
                                (tournament.statusEnum == TournamentStatus.UPCOMING || tournament.statusEnum == TournamentStatus.LIVE)
                            ) {
                                OutlinedButton(
                                    onClick = onAudienceTicketClick,
                                    border = BorderStroke(1.dp, ChampionshipGoldBright.copy(alpha = 0.8f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                        .testTag("audience_ticket_button_${tournament.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = "Audience Ticket",
                                        tint = ChampionshipGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Buy Audience Pass • ${tournament.audienceTicketTokens} Tokens",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampionshipGoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoomCredentialsDialog(
    tournament: Tournament,
    credentialsState: UiState<RoomCredentials?>,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copiedLabel by remember { mutableStateOf<String?>(null) }
    val isUnlocked = tournament.roomReady ||
        tournament.statusEnum == TournamentStatus.LIVE ||
        (tournament.scheduledAtMillis > 0 && System.currentTimeMillis() >= tournament.scheduledAtMillis)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ChampionshipGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Default.Key else Icons.Default.Lock,
                            contentDescription = "Room Credentials",
                            tint = ChampionshipGoldBright
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Map Code & Password",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${tournament.title} • Map: ${tournament.mapName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampionshipGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isUnlocked) {
                    Surface(
                        color = ObsidianElevated,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked",
                                tint = ChampionshipGoldBright,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Map Code & Password Locked",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your match ticket is confirmed! Map Code & Password unlock automatically at ${tournament.matchDate} • ${tournament.matchTime} or when ADILgamer@# starts the game.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    when (credentialsState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = ChampionshipGoldBright)
                            }
                        }

                        is UiState.Error -> {
                            Text(
                                text = credentialsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrimsonRedBright
                            )
                        }

                        is UiState.Success -> {
                            val creds = credentialsState.data
                            if (creds == null) {
                                Text(
                                    text = "Admin ADILgamer@# is setting up the custom map room now. Refresh in a moment!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            } else {
                                CredentialCopyRow(
                                    label = "MAP CODE (ROOM ID)",
                                    value = creds.roomId,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(creds.roomId))
                                        copiedLabel = "Map Code copied!"
                                    }
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                CredentialCopyRow(
                                    label = "ROOM PASSWORD",
                                    value = creds.roomPassword,
                                    onCopy = {
                                        clipboard.setText(AnnotatedString(creds.roomPassword))
                                        copiedLabel = "Password copied!"
                                    }
                                )
                                if (creds.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Host Note: ${creds.notes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampionshipGoldBright
                                    )
                                }
                                AnimatedVisibility(visible = copiedLabel != null) {
                                    Text(
                                        text = copiedLabel ?: "",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldReady,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Close", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun CredentialCopyRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(value, style = MaterialTheme.typography.titleLarge, color = ChampionshipGoldBright)
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = NeonPurpleBright
                )
            }
        }
    }
}

@Composable
fun RegisterTournamentDialog(
    tournament: Tournament,
    profile: PlayerProfile?,
    ticketType: TicketType = TicketType.PLAYER,
    isBusy: Boolean,
    onOpenTopUpCenter: () -> Unit,
    onConfirm: (playerName: String, ffUid: String, region: String, teamName: String) -> Unit,
    onDismiss: () -> Unit
) {
    var playerName by remember(profile) { mutableStateOf(profile?.playerName ?: "") }
    var ffUid by remember(profile) { mutableStateOf(profile?.ffUid ?: "") }
    var region by remember(profile) { mutableStateOf(profile?.region ?: "All India") }
    var teamName by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val ticketCost = if (ticketType == TicketType.AUDIENCE) {
        tournament.audienceTicketTokens
    } else {
        tournament.ticketCostTokens
    }
    val walletBalance = profile?.tokenBalance ?: 0L
    val hasEnoughTokens = walletBalance >= ticketCost
    val isAudience = ticketType == TicketType.AUDIENCE

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, if (ticketCost > 0) ChampionshipGold.copy(alpha = 0.7f) else NeonPurple.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isAudience) "Buy Audience Ticket" else "Join ${tournament.modeEnum.label} Match",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "${tournament.title} • ${tournament.mapName} • ${tournament.matchDate} ${tournament.matchTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampionshipGoldBright
                )

                Surface(
                    color = ObsidianElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (hasEnoughTokens) EmeraldReady.copy(alpha = 0.55f) else CrimsonRedBright.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ticket Cost", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = if (ticketCost > 0L) "$ticketCost Tokens (₹$ticketCost)" else "FREE",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (ticketCost > 0L) ChampionshipGoldBright else EmeraldReady
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Your Arena Wallet", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = "$walletBalance Tokens",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (hasEnoughTokens) EmeraldReady else CrimsonRedBright
                            )
                        }
                        if (!hasEnoughTokens) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Need ${ticketCost - walletBalance} more Tokens from Top-Up-In Center to unlock this match.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFECACA)
                            )
                        }
                    }
                }

                EsportsTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = "In-Game Player Name",
                    placeholder = "e.g. ADIL_SnipeR",
                    modifier = Modifier.testTag("reg_player_name_input")
                )

                EsportsTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { ch -> ch.isDigit() } },
                    label = "Free Fire UID",
                    placeholder = "e.g. 2849103845",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.testTag("reg_ff_uid_input")
                )

                if (!isAudience && tournament.modeEnum != TournamentMode.SOLO) {
                    EsportsTextField(
                        value = teamName,
                        onValueChange = { teamName = it },
                        label = tournament.modeEnum.teamHint,
                        placeholder = if (tournament.modeEnum == TournamentMode.DUO) "e.g. Bharat Duo" else "e.g. Team Rudra",
                        modifier = Modifier.testTag("reg_team_name_input")
                    )
                }

                Text(
                    text = "India State / Region",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IndianRegions.forEach { state ->
                        FilterChip(
                            selected = region == state,
                            onClick = { region = state },
                            label = { Text(state, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = NeonPurpleBright
                            )
                        )
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonRedBright
                    )
                }

                if (!hasEnoughTokens) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenTopUpCenter()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionshipGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("insufficient_tokens_topup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Top Up Tokens",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Top-Up-In Center (₹ INR)", style = MaterialTheme.typography.labelLarge)
                    }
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
                            val cleanName = playerName.trim()
                            val cleanUid = ffUid.trim()
                            val cleanTeam = teamName.trim()
                            when {
                                !hasEnoughTokens -> errorText = "Top up Tokens in Top-Up-In Center first."
                                cleanName.length < 2 -> errorText = "Enter a valid Free Fire player name."
                                cleanUid.length < 5 -> errorText = "Enter a valid Free Fire UID (min 5 digits)."
                                !isAudience && tournament.modeEnum != TournamentMode.SOLO && cleanTeam.length < 2 ->
                                    errorText = "Enter your ${tournament.modeEnum.teamHint}."
                                else -> {
                                    errorText = null
                                    onConfirm(cleanName, cleanUid, region, cleanTeam)
                                }
                            }
                        },
                        enabled = !isBusy && hasEnoughTokens,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (ticketCost > 0) ChampionshipGold else NeonPurple,
                            contentColor = if (ticketCost > 0) ObsidianBlack else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("confirm_registration_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (ticketCost > 0L) "Pay $ticketCost Tokens" else "Confirm Slot",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerProfileEditorDialog(
    existingProfile: PlayerProfile?,
    isBusy: Boolean,
    onSave: (playerName: String, ffUid: String, mode: TournamentMode, region: String) -> Unit,
    onDismiss: () -> Unit
) {
    var playerName by remember(existingProfile) { mutableStateOf(existingProfile?.playerName ?: "") }
    var ffUid by remember(existingProfile) { mutableStateOf(existingProfile?.ffUid ?: "") }
    var selectedMode by remember(existingProfile) {
        mutableStateOf(existingProfile?.modeEnum ?: TournamentMode.SQUAD)
    }
    var region by remember(existingProfile) { mutableStateOf(existingProfile?.region ?: "All India") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianCard,
            border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Player ID",
                        tint = ChampionshipGoldBright
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (existingProfile == null) "Create Player Account" else "Edit Player Account",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
                Text(
                    text = "Set your Free Fire ID for instant Solo, Duo & Squad match entries across India.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                EsportsTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = "Player Name (IGN)",
                    placeholder = "e.g. ADIL_King99",
                    modifier = Modifier.testTag("profile_name_input")
                )

                EsportsTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { ch -> ch.isDigit() } },
                    label = "Free Fire UID",
                    placeholder = "e.g. 2849103845",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.testTag("profile_uid_input")
                )

                Text(
                    text = "Preferred Match Mode",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TournamentMode.entries.forEach { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampionshipGold.copy(alpha = 0.25f),
                                selectedLabelColor = ChampionshipGoldBright
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "State / Region (India)",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IndianRegions.forEach { state ->
                        FilterChip(
                            selected = region == state,
                            onClick = { region = state },
                            label = { Text(state, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                                selectedLabelColor = NeonPurpleBright
                            )
                        )
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonRedBright
                    )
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
                        Text("Later", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            val cleanName = playerName.trim()
                            val cleanUid = ffUid.trim()
                            when {
                                cleanName.length < 2 -> errorText = "Player name must be at least 2 characters."
                                cleanUid.length < 5 -> errorText = "Free Fire UID must be at least 5 digits."
                                else -> {
                                    errorText = null
                                    onSave(cleanName, cleanUid, selectedMode, region)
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
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("save_profile_button")
                    ) {
                        Text("Save Player ID", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun WinnerShowcaseCard(result: MatchResult, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, ChampionshipGoldBright.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_trophy_arena),
                    contentDescription = "Booyah Winner Trophy",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = result.winnerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionshipGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ModePill(mode = result.modeEnum)
                }
                Text(
                    text = "${result.tournamentTitle} • ${result.matchDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Booyah Kills: ${result.winnerKills} • MVP: ${result.mvpName} (${result.mvpKills}K)",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonPurpleBright
                )
                if (result.runnerUpName.isNotBlank()) {
                    Text(
                        text = "#2 ${result.runnerUpName}" +
                            if (result.thirdPlaceName.isNotBlank()) "  •  #3 ${result.thirdPlaceName}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun LeaderboardRowCard(
    rank: Int,
    entry: LeaderboardEntry,
    modifier: Modifier = Modifier
) {
    val rankColor = when (rank) {
        1 -> ChampionshipGoldBright
        2 -> Color(0xFFE2E8F0)
        3 -> Color(0xFFFB923C)
        else -> NeonPurpleBright
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (rank <= 3) rankColor.copy(alpha = 0.55f) else ObsidianBorder
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.18f))
                    .border(1.dp, rankColor.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rank",
                    style = MaterialTheme.typography.labelLarge,
                    color = rankColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.playerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (rank == 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Top Rank",
                            tint = ChampionshipGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "UID ${entry.ffUid} • ${entry.region} • ${entry.modeEnum.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.totalPoints} PTS",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampionshipGoldBright
                )
                Text(
                    text = "${entry.booyahWins}W • ${entry.totalKills}K",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonRedBright
                )
            }
        }
    }
}

@Composable
fun EsportsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = { Text(placeholder, color = TextSecondary.copy(alpha = 0.55f)) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonPurpleBright,
            unfocusedBorderColor = ObsidianBorder,
            focusedLabelColor = NeonPurpleBright,
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = ObsidianElevated,
            unfocusedContainerColor = ObsidianElevated
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampionshipGoldBright
                )
            }
        }
    }
}

@Composable
fun EmptyArenaCard(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MilitaryTech,
                contentDescription = title,
                tint = NeonPurpleBright,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
