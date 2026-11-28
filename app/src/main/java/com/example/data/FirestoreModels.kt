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
    val status: String = RegistrationStatus.CONFIRMED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val modeEnum: TournamentMode get() = TournamentMode.fromRaw(mode)
    val statusEnum: RegistrationStatus get() = RegistrationStatus.fromRaw(status)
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
