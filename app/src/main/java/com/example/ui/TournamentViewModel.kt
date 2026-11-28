package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LeaderboardEntry
import com.example.data.MatchResult
import com.example.data.PlayerProfile
import com.example.data.Registration
import com.example.data.RegistrationStatus
import com.example.data.RoomCredentials
import com.example.data.Tournament
import com.example.data.TournamentMode
import com.example.data.TournamentRepository
import com.example.data.TournamentStatus
import com.example.data.extractFirestoreErrorMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class TournamentViewModel(
    private val repository: TournamentRepository,
    val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "TournamentVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(extractFirestoreErrorMessage(rootError, "Failed to load $label")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            emit(false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = false
        )

    val playerProfileState: StateFlow<UiState<PlayerProfile?>> =
        repository.observePlayerProfile(currentUserId).toUiState("player profile")

    val tournamentsState: StateFlow<UiState<List<Tournament>>> =
        repository.observeTournaments().toUiState("tournaments")

    val myRegistrationsState: StateFlow<UiState<List<Registration>>> =
        repository.observeMyRegistrations(currentUserId).toUiState("your registrations")

    val matchResultsState: StateFlow<UiState<List<MatchResult>>> =
        repository.observeMatchResults().toUiState("match results")

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard().toUiState("leaderboard")

    private val _selectedModeFilter = MutableStateFlow<TournamentMode?>(null)
    val selectedModeFilter: StateFlow<TournamentMode?> = _selectedModeFilter.asStateFlow()

    private val _selectedRoomTournamentId = MutableStateFlow<String?>(null)
    val selectedRoomTournamentId: StateFlow<String?> = _selectedRoomTournamentId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedRoomCredentialsState: StateFlow<UiState<RoomCredentials?>> =
        _selectedRoomTournamentId
            .flatMapLatest { tournId ->
                if (tournId.isNullOrBlank()) {
                    flowOf<UiState<RoomCredentials?>>(UiState.Success(null))
                } else {
                    repository.observeRoomCredentials(tournId)
                        .map<RoomCredentials?, UiState<RoomCredentials?>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            emit(
                                UiState.Error(
                                    extractFirestoreErrorMessage(
                                        rootError,
                                        "Room credentials unlock at the scheduled match time."
                                    )
                                )
                            )
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(null)
            )

    private val _adminManagedTournamentId = MutableStateFlow<String?>(null)
    val adminManagedTournamentId: StateFlow<String?> = _adminManagedTournamentId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminTournamentRegistrationsState: StateFlow<UiState<List<Registration>>> =
        _adminManagedTournamentId
            .flatMapLatest { tournId ->
                if (tournId.isNullOrBlank()) {
                    flowOf<UiState<List<Registration>>>(UiState.Success(emptyList()))
                } else {
                    repository.observeTournamentRegistrations(tournId)
                        .map<List<Registration>, UiState<List<Registration>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            emit(
                                UiState.Error(
                                    extractFirestoreErrorMessage(
                                        firestoreError ?: error,
                                        "Failed to load registrations"
                                    )
                                )
                            )
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allAdminRegistrationsState: StateFlow<UiState<List<Registration>>> =
        isAdmin
            .flatMapLatest { admin ->
                if (!admin) {
                    flowOf<UiState<List<Registration>>>(UiState.Success(emptyList()))
                } else {
                    repository.observeAllRegistrations()
                        .map<List<Registration>, UiState<List<Registration>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            emit(
                                UiState.Error(
                                    extractFirestoreErrorMessage(
                                        firestoreError ?: error,
                                        "Failed to load all registrations"
                                    )
                                )
                            )
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    fun setModeFilter(mode: TournamentMode?) {
        _selectedModeFilter.value = mode
    }

    fun selectRoomTournament(tournamentId: String?) {
        _selectedRoomTournamentId.value = tournamentId
    }

    fun selectAdminManagedTournament(tournamentId: String?) {
        _adminManagedTournamentId.value = tournamentId
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun runAction(successMessage: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = block()
            _isActionBusy.value = false
            result.fold(
                onSuccess = { _feedbackMessage.value = successMessage },
                onFailure = { error ->
                    _feedbackMessage.value = extractFirestoreErrorMessage(
                        error,
                        error.message ?: "Action failed. Please check your inputs."
                    )
                }
            )
        }
    }

    fun savePlayerProfile(
        playerName: String,
        ffUid: String,
        preferredMode: TournamentMode,
        region: String,
        existingProfile: PlayerProfile?
    ) {
        runAction("Player profile saved!") {
            repository.savePlayerProfile(playerName, ffUid, preferredMode, region, existingProfile)
        }
    }

    fun registerForTournament(
        tournament: Tournament,
        playerName: String,
        ffUid: String,
        region: String,
        teamName: String
    ) {
        runAction("Registered for ${tournament.title}!") {
            repository.registerForTournament(tournament, playerName, ffUid, region, teamName)
        }
    }

    fun cancelRegistration(tournament: Tournament) {
        runAction("Registration cancelled.") {
            repository.cancelRegistration(tournament)
        }
    }

    fun createTournament(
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
    ) {
        runAction("Tournament created & published!") {
            repository.createTournament(
                title = title,
                mode = mode,
                mapName = mapName,
                matchDate = matchDate,
                matchTime = matchTime,
                scheduledAtMillis = scheduledAtMillis,
                prizePool = prizePool,
                maxPlayers = maxPlayers,
                regionTag = regionTag,
                initialRoomId = initialRoomId,
                initialRoomPassword = initialRoomPassword,
                roomNotes = roomNotes
            )
        }
    }

    fun updateTournamentControls(
        tournamentId: String,
        status: TournamentStatus,
        registrationOpen: Boolean,
        roomReady: Boolean
    ) {
        runAction("Match status updated.") {
            repository.updateTournamentControls(tournamentId, status, registrationOpen, roomReady)
        }
    }

    fun upsertRoomCredentials(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        releaseTimeMillis: Long,
        notes: String,
        publishImmediately: Boolean
    ) {
        runAction(
            if (publishImmediately) "Room ID & Password released to registered players!"
            else "Room credentials saved."
        ) {
            repository.upsertRoomCredentials(
                tournamentId = tournamentId,
                roomId = roomId,
                roomPassword = roomPassword,
                releaseTimeMillis = releaseTimeMillis,
                notes = notes,
                publishImmediately = publishImmediately
            )
        }
    }

    fun updateRegistrationStatus(regId: String, status: RegistrationStatus) {
        runAction("Player status updated to ${status.label}.") {
            repository.updateRegistrationStatus(regId, status)
        }
    }

    fun removeRegistrationAsAdmin(regId: String, tournamentId: String) {
        runAction("Registration removed.") {
            repository.removeRegistrationAsAdmin(regId, tournamentId)
        }
    }

    fun publishMatchResultAndLeaderboard(
        tournament: Tournament,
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
    ) {
        runAction("Winners & Leaderboard published!") {
            repository.publishMatchResultAndLeaderboard(
                tournament = tournament,
                winnerName = winnerName,
                winnerFfUid = winnerFfUid,
                winnerKills = winnerKills,
                winnerRegion = winnerRegion,
                runnerUpName = runnerUpName,
                thirdPlaceName = thirdPlaceName,
                mvpName = mvpName,
                mvpKills = mvpKills,
                summaryNotes = summaryNotes,
                awardPoints = awardPoints
            )
        }
    }

    fun upsertLeaderboardEntry(
        playerName: String,
        ffUid: String,
        region: String,
        mode: TournamentMode,
        matchesPlayed: Int,
        booyahWins: Int,
        totalKills: Int,
        totalPoints: Int
    ) {
        runAction("Leaderboard entry saved!") {
            repository.upsertLeaderboardEntry(
                playerName = playerName,
                ffUid = ffUid,
                region = region,
                mode = mode,
                matchesPlayed = matchesPlayed,
                booyahWins = booyahWins,
                totalKills = totalKills,
                totalPoints = totalPoints
            )
        }
    }

    fun deleteTournament(tournamentId: String) {
        runAction("Tournament deleted.") {
            repository.deleteTournament(tournamentId)
        }
    }
}
