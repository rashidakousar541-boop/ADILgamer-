package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TournamentMode(val label: String, val teamHint: String) {
    SOLO("SOLO", "Solo Player"),
    DUO("DUO", "Duo Partner / Team Name"),
    SQUAD("SQUAD", "4-Player Squad Name");

    companion object {
        fun fromRaw(raw: String?): TournamentMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SQUAD
    }
}

enum class TournamentStatus(val label: String) {
    UPCOMING("UPCOMING"),
    LIVE("LIVE"),
    COMPLETED("COMPLETED");

    companion object {
        fun fromRaw(raw: String?): TournamentStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

enum class RegistrationStatus(val label: String) {
    CONFIRMED("CONFIRMED"),
    CHECKED_IN("CHECKED_IN"),
    REMOVED("REMOVED");

    companion object {
        fun fromRaw(raw: String?): RegistrationStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: CONFIRMED
    }
}

enum class TicketType(val label: String) {
    PLAYER("PLAYER"),
    AUDIENCE("AUDIENCE");

    companion object {
        fun fromRaw(raw: String?): TicketType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PLAYER
    }
}

enum class TopUpStatus(val label: String) {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED");

    companion object {
        fun fromRaw(raw: String?): TopUpStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class WalletTxType(val label: String) {
    TOPUP_CREDIT("Top-Up-In Credit"),
    MATCH_TICKET("Match Ticket"),
    AUDIENCE_TICKET("Audience Ticket"),
    TICKET_REFUND("Ticket Refund"),
    ADMIN_CREDIT("Admin Credit"),
    ADMIN_DEBIT("Admin Debit");

    companion object {
        fun fromRaw(raw: String?): WalletTxType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TOPUP_CREDIT
    }
}

data class TopUpPack(
    val amountInr: Int,
    val tokens: Int
) {
    val bonusTokens: Int get() = (tokens - amountInr).coerceAtLeast(0)
}

fun parseTopUpPacks(spec: String): List<TopUpPack> {
    val parsed = spec.split(",")
        .mapNotNull { entry ->
            val parts = entry.trim().split(":")
            if (parts.size == 2) {
                val inr = parts[0].trim().toIntOrNull()
                val toks = parts[1].trim().toIntOrNull()
                if (inr != null && toks != null && inr > 0 && toks > 0) {
                    TopUpPack(inr, toks)
                } else null
            } else null
        }
    return parsed.ifEmpty {
        listOf(
            TopUpPack(10, 10),
            TopUpPack(25, 25),
            TopUpPack(50, 52),
            TopUpPack(100, 105),
            TopUpPack(250, 270),
            TopUpPack(500, 560)
        )
    }
}

val IndianRegions = listOf(
    "All India",
    "Delhi NCR",
    "Maharashtra",
    "Uttar Pradesh",
    "West Bengal",
    "Tamil Nadu",
    "Karnataka",
    "Gujarat",
    "Rajasthan",
    "Bihar",
    "Kerala",
    "Telangana",
    "Andhra Pradesh",
    "Punjab",
    "Haryana",
    "Madhya Pradesh",
    "Assam",
    "Odisha",
    "Jharkhand"
)

val FreeFireMaps = listOf("Bermuda", "Purgatory", "Kalahari", "Alpine", "NeXTerra")

val UpiPaymentApps = listOf("Google Pay", "PhonePe", "Paytm", "BHIM UPI", "Other UPI")

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val ffUid: String = "",
    val preferredMode: String = TournamentMode.SQUAD.name,
    val region: String = "All India",
    val email: String? = null,
    val matchesJoined: Long = 0L,
    val tokenBalance: Long = 0L,
    val lastTicketTournamentId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: TournamentMode get() = TournamentMode.fromRaw(preferredMode)
}

@Keep
@IgnoreExtraProperties
data class Tournament(
    @DocumentId val id: String = "",
    val title: String = "",
    val mode: String = TournamentMode.SQUAD.name,
    val mapName: String = "Bermuda",
    val matchDate: String = "",
    val matchTime: String = "",
    val scheduledAtMillis: Long = 0L,
    val entryFee: String = "FREE",
    val ticketCostTokens: Long = 0L,
    val audienceTicketTokens: Long = 0L,
    val audienceCount: Long = 0L,
    val prizePool: String = "Glory Cup",
    val maxPlayers: Long = 48L,
    val registeredCount: Long = 0L,
    val status: String = TournamentStatus.UPCOMING.name,
    val registrationOpen: Boolean = true,
    val roomReady: Boolean = false,
    val regionTag: String = "All India",
    val bannerKey: String = "SQUAD",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: TournamentMode get() = TournamentMode.fromRaw(mode)
    val statusEnum: TournamentStatus get() = TournamentStatus.fromRaw(status)
    val availableSlots: Long get() = (maxPlayers - registeredCount).coerceAtLeast(0L)
    val ticketDisplayLabel: String
        get() = if (ticketCostTokens > 0L) "$ticketCostTokens Tokens (₹$ticketCostTokens)" else "FREE"
}

@Keep
@IgnoreExtraProperties
data class RoomCredentials(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val releaseTimeMillis: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Registration(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val userId: String = "",
    val playerName: String = "",
    val ffUid: String = "",
    val mode: String = TournamentMode.SQUAD.name,
    val teamName: String = "",
    val region: String = "All India",
    val ticketType: String = TicketType.PLAYER.name,
    val ticketPaidTokens: Long = 0L,
    val status: String = RegistrationStatus.CONFIRMED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: TournamentMode get() = TournamentMode.fromRaw(mode)
    val statusEnum: RegistrationStatus get() = RegistrationStatus.fromRaw(status)
    val ticketTypeEnum: TicketType get() = TicketType.fromRaw(ticketType)
}

@Keep
@IgnoreExtraProperties
data class TopUpSettings(
    @DocumentId val id: String = "",
    val upiId: String = "",
    val merchantName: String = "ADILgamer@#",
    val tokenRateNote: String = "1 Token = ₹1 INR • Real Indian Rupee UPI Top-Up-In",
    val packsSpec: String = "10:10,25:25,50:52,100:105,250:270,500:560",
    val instructions: String = "Pay INR via GPay, PhonePe, Paytm, or BHIM UPI, then submit your 12-digit UTR / Ref ID for Admin verification.",
    val supportContact: String = "",
    val minInr: Long = 10L,
    val maxInr: Long = 10000L,
    val topUpEnabled: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val packs: List<TopUpPack> get() = parseTopUpPacks(packsSpec)
}

@Keep
@IgnoreExtraProperties
data class TopUpRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "",
    val playerEmail: String = "",
    val ffUid: String = "",
    val amountInr: Long = 0L,
    val tokensRequested: Long = 0L,
    val paymentApp: String = "Google Pay",
    val upiRefId: String = "",
    val upiIdPaidTo: String = "",
    val status: String = TopUpStatus.PENDING.name,
    val adminNote: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: TopUpStatus get() = TopUpStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = WalletTxType.TOPUP_CREDIT.name,
    val amountTokens: Long = 0L,
    val amountInr: Long = 0L,
    val title: String = "",
    val referenceId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val typeEnum: WalletTxType get() = WalletTxType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class MatchResult(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val mode: String = TournamentMode.SQUAD.name,
    val matchDate: String = "",
    val winnerName: String = "",
    val winnerFfUid: String = "",
    val winnerKills: Long = 0L,
    val runnerUpName: String = "",
    val thirdPlaceName: String = "",
    val mvpName: String = "",
    val mvpKills: Long = 0L,
    val summaryNotes: String = "",
    val publishedBy: String = "ADILgamer@#",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: TournamentMode get() = TournamentMode.fromRaw(mode)
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val playerName: String = "",
    val ffUid: String = "",
    val region: String = "All India",
    val mode: String = TournamentMode.SQUAD.name,
    val matchesPlayed: Long = 0L,
    val booyahWins: Long = 0L,
    val totalKills: Long = 0L,
    val totalPoints: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: TournamentMode get() = TournamentMode.fromRaw(mode)
}
