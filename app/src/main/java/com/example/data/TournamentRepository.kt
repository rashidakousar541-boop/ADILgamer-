package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class TournamentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val OWNER_ADMIN_EMAIL = "shakilakhanam50@gmail.com"
        const val ADMIN_DISPLAY_NAME = "ADILgamer@#"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun isOwnerEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = false)
    }

    fun observeIsAdmin(uid: String): Flow<Boolean> = flow {
        if (uid.isBlank()) {
            emit(false)
            return@flow
        }
        if (isOwnerEmail()) {
            emit(true)
            return@flow
        }
        val docPath = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { snapshot -> snapshot.exists() || isOwnerEmail() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, docPath)
                    }
                    emit(isOwnerEmail())
                }
        )
    }

    fun observePlayerProfile(uid: String): Flow<PlayerProfile?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            PlayerProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllPlayerProfiles(): Flow<List<PlayerProfile>> {
        val path = "users"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PlayerProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.tokenBalance }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeTournaments(): Flow<List<Tournament>> {
        val path = "tournaments"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    Tournament::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<Tournament> {
                        when (it.statusEnum) {
                            TournamentStatus.LIVE -> 0
                            TournamentStatus.UPCOMING -> 1
                            TournamentStatus.COMPLETED -> 2
                        }
                    }.thenBy { it.scheduledAtMillis }
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeMyRegistrations(uid: String): Flow<List<Registration>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Registration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTournamentRegistrations(tournamentId: String): Flow<List<Registration>> = flow {
        if (tournamentId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("tournamentId", tournamentId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Registration::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllRegistrations(): Flow<List<Registration>> {
        val path = "registrations"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    Registration::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeTopUpSettings(): Flow<TopUpSettings> {
        val path = "app_config/topup_settings"
        return db.collection("app_config").document("topup_settings")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        TopUpSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: TopUpSettings()
                } else {
                    TopUpSettings()
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                }
                throw error
            }
    }

    fun observeMyTopUpRequests(uid: String): Flow<List<TopUpRequest>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "topup_requests"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TopUpRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllTopUpRequests(): Flow<List<TopUpRequest>> {
        val path = "topup_requests"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    TopUpRequest::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<TopUpRequest> {
                        when (it.statusEnum) {
                            TopUpStatus.PENDING -> 0
                            TopUpStatus.APPROVED -> 1
                            TopUpStatus.REJECTED -> 2
                        }
                    }.thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeMyWalletTransactions(uid: String): Flow<List<WalletTransaction>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "wallet_transactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WalletTransaction::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoomCredentials(tournamentId: String): Flow<RoomCredentials?> = flow {
        if (tournamentId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "tournaments/$tournamentId/room_credentials/access"
        emitAll(
            db.collection("tournaments")
                .document(tournamentId)
                .collection("room_credentials")
                .document("access")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            RoomCredentials::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeMatchResults(): Flow<List<MatchResult>> {
        val path = "match_results"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MatchResult::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> {
        val path = "leaderboard"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LeaderboardEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.totalPoints }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser != null) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    // --- PLAYER & TOP-UP-IN MUTATIONS ---

    suspend fun savePlayerProfile(
        playerName: String,
        ffUid: String,
        preferredMode: TournamentMode,
        region: String,
        existingProfile: PlayerProfile?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = playerName.trim()
            val cleanFfUid = ffUid.trim()
            val cleanRegion = region.trim()
            require(cleanName.length in 2..30) { "Player name must be 2 to 30 characters." }
            require(cleanFfUid.length in 5..20) { "Free Fire UID must be 5 to 20 characters." }
            require(cleanRegion.length in 2..40) { "Please choose a valid Indian state/region." }

            val docRef = db.collection("users").document(uid)
            val email = auth.currentUser?.email?.takeIf { it.isNotBlank() && it.length <= 120 }
            if (existingProfile == null) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "playerName" to cleanName,
                    "ffUid" to cleanFfUid,
                    "preferredMode" to preferredMode.name,
                    "region" to cleanRegion,
                    "matchesJoined" to 0L,
                    "tokenBalance" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (email != null) payload["email"] = email
                docRef.set(payload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "playerName" to cleanName,
                    "ffUid" to cleanFfUid,
                    "preferredMode" to preferredMode.name,
                    "region" to cleanRegion,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (email != null) updatePayload["email"] = email
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun registerForTournament(
        tournament: Tournament,
        playerName: String,
        ffUid: String,
        region: String,
        teamName: String,
        ticketType: TicketType = TicketType.PLAYER
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val regId = "${tournament.id}_$uid"
        val path = "registrations/$regId"
        return try {
            require(tournament.id.isNotBlank()) { "Invalid tournament ID." }

            val costTokens = if (ticketType == TicketType.AUDIENCE) {
                tournament.audienceTicketTokens
            } else {
                tournament.ticketCostTokens
            }

            if (ticketType == TicketType.PLAYER) {
                require(tournament.registrationOpen && tournament.statusEnum == TournamentStatus.UPCOMING) {
                    "Registration is closed for this match."
                }
                require(tournament.registeredCount < tournament.maxPlayers) {
                    "Tournament slots are full."
                }
            } else {
                require(tournament.statusEnum == TournamentStatus.UPCOMING || tournament.statusEnum == TournamentStatus.LIVE) {
                    "Audience tickets are only available for upcoming or live matches."
                }
                require(costTokens > 0L) {
                    "Audience tickets are not enabled for this match."
                }
            }

            val cleanName = playerName.trim()
            val cleanFfUid = ffUid.trim()
            val cleanRegion = region.trim()
            val cleanTeam = if (ticketType == TicketType.AUDIENCE) {
                "Audience Pass"
            } else {
                teamName.trim().take(40)
            }
            require(cleanName.length in 2..30) { "Player name must be 2 to 30 characters." }
            require(cleanFfUid.length in 5..20) { "Free Fire UID must be 5 to 20 characters." }
            require(cleanRegion.length in 2..40) { "Please select your state/region." }
            if (ticketType == TicketType.PLAYER && tournament.modeEnum != TournamentMode.SOLO) {
                require(cleanTeam.length >= 2) { "Please enter your ${tournament.modeEnum.teamHint}." }
            }

            val tournRef = db.collection("tournaments").document(tournament.id)
            val regRef = db.collection("registrations").document(regId)
            val userRef = db.collection("users").document(uid)

            val batch = db.batch()
            if (costTokens > 0L) {
                val userSnap = userRef.get().await()
                val currentBalance = (userSnap.get("tokenBalance") as? Number)?.toLong() ?: 0L
                val currentJoined = (userSnap.get("matchesJoined") as? Number)?.toLong() ?: 0L
                require(userSnap.exists() && currentBalance >= costTokens) {
                    "Insufficient Arena Tokens! Need $costTokens Tokens (₹$costTokens). Top up in Top-Up-In Center."
                }

                batch.update(
                    userRef,
                    mapOf(
                        "tokenBalance" to (currentBalance - costTokens),
                        "matchesJoined" to (currentJoined + 1L),
                        "lastTicketTournamentId" to tournament.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val txId = "tx_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                batch.set(
                    db.collection("wallet_transactions").document(txId),
                    mapOf(
                        "userId" to uid,
                        "type" to if (ticketType == TicketType.AUDIENCE) WalletTxType.AUDIENCE_TICKET.name else WalletTxType.MATCH_TICKET.name,
                        "amountTokens" to -costTokens,
                        "amountInr" to 0L,
                        "title" to "${if (ticketType == TicketType.AUDIENCE) "Audience Ticket" else "Match Ticket"}: ${tournament.title}".take(100),
                        "referenceId" to tournament.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val regPayload = mapOf(
                "tournamentId" to tournament.id,
                "tournamentTitle" to tournament.title.take(80),
                "userId" to uid,
                "playerName" to cleanName,
                "ffUid" to cleanFfUid,
                "mode" to tournament.modeEnum.name,
                "teamName" to cleanTeam,
                "region" to cleanRegion,
                "ticketType" to ticketType.name,
                "ticketPaidTokens" to costTokens,
                "status" to RegistrationStatus.CONFIRMED.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(regRef, regPayload)

            val tournCountField = if (ticketType == TicketType.AUDIENCE) "audienceCount" else "registeredCount"
            batch.update(
                tournRef,
                mapOf(
                    tournCountField to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelRegistration(tournament: Tournament): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val regId = "${tournament.id}_$uid"
        val path = "registrations/$regId"
        return try {
            require(tournament.statusEnum == TournamentStatus.UPCOMING) {
                "Cannot leave a match that is already live or completed."
            }
            val tournRef = db.collection("tournaments").document(tournament.id)
            val regRef = db.collection("registrations").document(regId)
            val userRef = db.collection("users").document(uid)

            val regSnap = regRef.get().await()
            require(regSnap.exists()) { "Registration not found." }
            val ticketType = TicketType.fromRaw(regSnap.getString("ticketType"))
            val paidTokens = (regSnap.get("ticketPaidTokens") as? Number)?.toLong() ?: 0L

            val batch = db.batch()
            batch.delete(regRef)

            val tournCountField = if (ticketType == TicketType.AUDIENCE) "audienceCount" else "registeredCount"
            batch.update(
                tournRef,
                mapOf(
                    tournCountField to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (paidTokens > 0L) {
                val userSnap = userRef.get().await()
                if (userSnap.exists()) {
                    val currentBalance = (userSnap.get("tokenBalance") as? Number)?.toLong() ?: 0L
                    val currentJoined = (userSnap.get("matchesJoined") as? Number)?.toLong() ?: 0L
                    batch.update(
                        userRef,
                        mapOf(
                            "tokenBalance" to (currentBalance + paidTokens),
                            "matchesJoined" to (currentJoined - 1L).coerceAtLeast(0L),
                            "lastTicketTournamentId" to tournament.id,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val txId = "tx_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                    batch.set(
                        db.collection("wallet_transactions").document(txId),
                        mapOf(
                            "userId" to uid,
                            "type" to WalletTxType.TICKET_REFUND.name,
                            "amountTokens" to paidTokens,
                            "amountInr" to 0L,
                            "title" to "Ticket Refund: ${tournament.title}".take(100),
                            "referenceId" to tournament.id,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitTopUpRequest(
        amountInr: Int,
        tokensRequested: Int,
        paymentApp: String,
        upiRefId: String,
        upiIdPaidTo: String,
        existingProfile: PlayerProfile?
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val reqId = "topup_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "topup_requests/$reqId"
        return try {
            val cleanRef = upiRefId.trim()
            val cleanUpi = upiIdPaidTo.trim()
            val cleanApp = paymentApp.trim()
            require(amountInr in 1..100000) { "Enter a valid Indian Rupee amount (₹1 to ₹1,00,000)." }
            require(tokensRequested in 1..200000) { "Invalid token amount." }
            require(cleanRef.length in 6..40) { "Enter a valid UPI UTR / Reference ID (6 to 40 characters)." }
            require(cleanUpi.length in 3..100) { "Admin UPI ID is not configured yet." }
            require(cleanApp.length in 2..30) { "Select the UPI app used." }

            val authUser = auth.currentUser
            val userRef = db.collection("users").document(uid)
            val playerName = existingProfile?.playerName?.takeIf { it.length >= 2 }
                ?: authUser?.displayName?.trim()?.take(30)?.takeIf { it.length >= 2 }
                ?: "ArenaPlayer"
            val ffUid = existingProfile?.ffUid?.takeIf { it.length >= 5 } ?: "00000"
            val email = (existingProfile?.email ?: authUser?.email ?: "").take(120)

            val batch = db.batch()
            if (existingProfile == null) {
                val userSnap = userRef.get().await()
                if (!userSnap.exists()) {
                    val starterProfile = mutableMapOf<String, Any>(
                        "userId" to uid,
                        "playerName" to playerName.take(30),
                        "ffUid" to ffUid,
                        "preferredMode" to TournamentMode.SQUAD.name,
                        "region" to "All India",
                        "matchesJoined" to 0L,
                        "tokenBalance" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (email.isNotBlank()) starterProfile["email"] = email
                    batch.set(userRef, starterProfile)
                }
            }

            batch.set(
                db.collection("topup_requests").document(reqId),
                mapOf(
                    "userId" to uid,
                    "playerName" to playerName.take(40),
                    "playerEmail" to email,
                    "ffUid" to ffUid.take(20),
                    "amountInr" to amountInr.toLong(),
                    "tokensRequested" to tokensRequested.toLong(),
                    "paymentApp" to cleanApp,
                    "upiRefId" to cleanRef,
                    "upiIdPaidTo" to cleanUpi,
                    "status" to TopUpStatus.PENDING.name,
                    "adminNote" to "",
                    "reviewedBy" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(reqId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN MUTATIONS (ADILgamer@#) ---

    suspend fun saveTopUpSettings(
        upiId: String,
        merchantName: String,
        tokenRateNote: String,
        packsSpec: String,
        instructions: String,
        supportContact: String,
        minInr: Int,
        maxInr: Int,
        topUpEnabled: Boolean
    ): Result<Unit> {
        requireUserId()
        val path = "app_config/topup_settings"
        return try {
            val cleanUpi = upiId.trim()
            val cleanMerchant = merchantName.trim()
            val cleanRate = tokenRateNote.trim()
            val cleanPacks = packsSpec.trim()
            require(cleanUpi.length <= 100) { "UPI ID is too long." }
            require(cleanMerchant.length in 2..60) { "Merchant name must be 2 to 60 characters." }
            require(cleanRate.length in 2..120) { "Token rate note must be 2 to 120 characters." }
            require(cleanPacks.length in 3..300) { "Provide at least one INR:Tokens pack (e.g. 10:10,50:52)." }
            require(minInr in 1..50000) { "Minimum INR must be between 1 and 50,000." }
            require(maxInr in minInr..100000) { "Maximum INR must be >= min INR and <= 1,00,000." }

            db.collection("app_config").document("topup_settings").set(
                mapOf(
                    "upiId" to cleanUpi,
                    "merchantName" to cleanMerchant,
                    "tokenRateNote" to cleanRate,
                    "packsSpec" to cleanPacks,
                    "instructions" to instructions.trim().take(300),
                    "supportContact" to supportContact.trim().take(100),
                    "minInr" to minInr.toLong(),
                    "maxInr" to maxInr.toLong(),
                    "topUpEnabled" to topUpEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewTopUpRequest(
        request: TopUpRequest,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        requireUserId()
        val path = "topup_requests/${request.id}"
        return try {
            val reqRef = db.collection("topup_requests").document(request.id)
            val reqSnap = reqRef.get().await()
            require(reqSnap.exists()) { "Top-up request not found." }
            require(reqSnap.getString("status") == TopUpStatus.PENDING.name) {
                "This request has already been reviewed."
            }

            val cleanNote = adminNote.trim().take(200)
            val batch = db.batch()
            batch.update(
                reqRef,
                mapOf(
                    "status" to if (approve) TopUpStatus.APPROVED.name else TopUpStatus.REJECTED.name,
                    "adminNote" to cleanNote.ifBlank {
                        if (approve) "UPI INR payment verified by ADILgamer@#" else "UTR could not be verified"
                    },
                    "reviewedBy" to ADMIN_DISPLAY_NAME,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (approve) {
                val userRef = db.collection("users").document(request.userId)
                val userSnap = userRef.get().await()
                require(userSnap.exists()) { "Player wallet document not found." }
                val currentBalance = (userSnap.get("tokenBalance") as? Number)?.toLong() ?: 0L
                batch.update(
                    userRef,
                    mapOf(
                        "tokenBalance" to (currentBalance + request.tokensRequested),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val txId = "tx_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                batch.set(
                    db.collection("wallet_transactions").document(txId),
                    mapOf(
                        "userId" to request.userId,
                        "type" to WalletTxType.TOPUP_CREDIT.name,
                        "amountTokens" to request.tokensRequested,
                        "amountInr" to request.amountInr,
                        "title" to "Top-Up-In ₹${request.amountInr} INR (${request.paymentApp})".take(100),
                        "referenceId" to request.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adjustPlayerTokens(
        targetUserId: String,
        deltaTokens: Long,
        reason: String
    ): Result<Unit> {
        requireUserId()
        val path = "users/$targetUserId"
        return try {
            require(deltaTokens != 0L) { "Token adjustment cannot be zero." }
            val userRef = db.collection("users").document(targetUserId)
            val userSnap = userRef.get().await()
            require(userSnap.exists()) { "Player account not found." }
            val currentBalance = (userSnap.get("tokenBalance") as? Number)?.toLong() ?: 0L
            val nextBalance = (currentBalance + deltaTokens).coerceAtLeast(0L)
            val actualDelta = nextBalance - currentBalance

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "tokenBalance" to nextBalance,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val txId = "tx_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            batch.set(
                db.collection("wallet_transactions").document(txId),
                mapOf(
                    "userId" to targetUserId,
                    "type" to if (actualDelta >= 0L) WalletTxType.ADMIN_CREDIT.name else WalletTxType.ADMIN_DEBIT.name,
                    "amountTokens" to actualDelta,
                    "amountInr" to 0L,
                    "title" to reason.trim().ifBlank { "Admin Token Adjustment" }.take(100),
                    "referenceId" to "admin_${ADMIN_DISPLAY_NAME}",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createTournament(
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
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val tournId = "tourn_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "tournaments/$tournId"
        return try {
            val cleanTitle = title.trim()
            val cleanMap = mapName.trim()
            val cleanDate = matchDate.trim()
            val cleanTime = matchTime.trim()
            val cleanPrize = prizePool.trim()
            val cleanRegion = regionTag.trim()
            require(cleanTitle.length in 3..80) { "Title must be 3 to 80 characters." }
            require(cleanMap.length in 2..30) { "Map name must be 2 to 30 characters." }
            require(cleanDate.length in 4..20) { "Match date is required." }
            require(cleanTime.length in 3..20) { "Match time is required." }
            require(cleanPrize.length in 2..60) { "Prize / reward description is required." }
            require(maxPlayers in 2..100) { "Player limit must be between 2 and 100." }
            require(ticketCostTokens in 0..100000) { "Ticket cost must be 0 to 1,00,000 tokens." }
            require(audienceTicketTokens in 0..100000) { "Audience ticket must be 0 to 1,00,000 tokens." }

            val entryFeeLabel = if (ticketCostTokens > 0) "$ticketCostTokens Tokens" else "FREE"
            val hasRoom = initialRoomId.trim().length >= 2 && initialRoomPassword.trim().isNotEmpty()
            val bannerKey = when (mode) {
                TournamentMode.SOLO -> "SOLO"
                TournamentMode.DUO -> "HERO"
                TournamentMode.SQUAD -> "SQUAD"
            }

            val tournPayload = mapOf(
                "title" to cleanTitle,
                "mode" to mode.name,
                "mapName" to cleanMap,
                "matchDate" to cleanDate,
                "matchTime" to cleanTime,
                "scheduledAtMillis" to scheduledAtMillis.coerceAtLeast(0L),
                "entryFee" to entryFeeLabel,
                "ticketCostTokens" to ticketCostTokens.toLong(),
                "audienceTicketTokens" to audienceTicketTokens.toLong(),
                "audienceCount" to 0L,
                "prizePool" to cleanPrize,
                "maxPlayers" to maxPlayers.toLong(),
                "registeredCount" to 0L,
                "status" to TournamentStatus.UPCOMING.name,
                "registrationOpen" to true,
                "roomReady" to false,
                "regionTag" to cleanRegion.ifBlank { "All India" }.take(30),
                "bannerKey" to bannerKey,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            val tournRef = db.collection("tournaments").document(tournId)
            batch.set(tournRef, tournPayload)

            if (hasRoom) {
                val roomRef = tournRef.collection("room_credentials").document("access")
                batch.set(
                    roomRef,
                    mapOf(
                        "roomId" to initialRoomId.trim().take(40),
                        "roomPassword" to initialRoomPassword.trim().take(40),
                        "releaseTimeMillis" to scheduledAtMillis.coerceAtLeast(0L),
                        "notes" to roomNotes.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(tournId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTournamentPricing(
        tournamentId: String,
        ticketCostTokens: Int,
        audienceTicketTokens: Int,
        prizePool: String
    ): Result<Unit> {
        requireUserId()
        val path = "tournaments/$tournamentId"
        return try {
            require(ticketCostTokens in 0..100000) { "Ticket cost must be 0 to 1,00,000 tokens." }
            require(audienceTicketTokens in 0..100000) { "Audience ticket must be 0 to 1,00,000 tokens." }
            val cleanPrize = prizePool.trim()
            require(cleanPrize.length in 2..60) { "Prize pool must be 2 to 60 characters." }
            val entryFeeLabel = if (ticketCostTokens > 0) "$ticketCostTokens Tokens" else "FREE"

            db.collection("tournaments").document(tournamentId).update(
                mapOf(
                    "entryFee" to entryFeeLabel,
                    "ticketCostTokens" to ticketCostTokens.toLong(),
                    "audienceTicketTokens" to audienceTicketTokens.toLong(),
                    "prizePool" to cleanPrize,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTournamentControls(
        tournamentId: String,
        status: TournamentStatus,
        registrationOpen: Boolean,
        roomReady: Boolean
    ): Result<Unit> {
        requireUserId()
        val path = "tournaments/$tournamentId"
        return try {
            db.collection("tournaments").document(tournamentId).update(
                mapOf(
                    "status" to status.name,
                    "registrationOpen" to registrationOpen,
                    "roomReady" to roomReady,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertRoomCredentials(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        releaseTimeMillis: Long,
        notes: String,
        publishImmediately: Boolean
    ): Result<Unit> {
        requireUserId()
        val path = "tournaments/$tournamentId/room_credentials/access"
        return try {
            val cleanRoomId = roomId.trim()
            val cleanPass = roomPassword.trim()
            require(cleanRoomId.length in 2..40) { "Room ID must be 2 to 40 characters." }
            require(cleanPass.length in 1..40) { "Room Password must be 1 to 40 characters." }

            val tournRef = db.collection("tournaments").document(tournamentId)
            val roomRef = tournRef.collection("room_credentials").document("access")
            val batch = db.batch()
            batch.set(
                roomRef,
                mapOf(
                    "roomId" to cleanRoomId,
                    "roomPassword" to cleanPass,
                    "releaseTimeMillis" to releaseTimeMillis.coerceAtLeast(0L),
                    "notes" to notes.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (publishImmediately) {
                batch.update(
                    tournRef,
                    mapOf(
                        "roomReady" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRegistrationStatus(
        regId: String,
        status: RegistrationStatus
    ): Result<Unit> {
        requireUserId()
        val path = "registrations/$regId"
        return try {
            db.collection("registrations").document(regId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeRegistrationAsAdmin(
        regId: String,
        tournamentId: String
    ): Result<Unit> {
        requireUserId()
        val path = "registrations/$regId"
        return try {
            val regRef = db.collection("registrations").document(regId)
            val tournRef = db.collection("tournaments").document(tournamentId)
            val regSnap = regRef.get().await()
            val ticketType = TicketType.fromRaw(regSnap.getString("ticketType"))
            val tournCountField = if (ticketType == TicketType.AUDIENCE) "audienceCount" else "registeredCount"

            val batch = db.batch()
            batch.delete(regRef)
            batch.update(
                tournRef,
                mapOf(
                    tournCountField to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishMatchResultAndLeaderboard(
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
    ): Result<Unit> {
        requireUserId()
        val resultId = "res_${tournament.id}"
        val path = "match_results/$resultId"
        return try {
            val cleanWinner = winnerName.trim()
            val cleanUid = winnerFfUid.trim()
            require(cleanWinner.length in 2..40) { "Winner name must be 2 to 40 characters." }
            require(cleanUid.length in 5..20) { "Winner Free Fire UID must be 5 to 20 characters." }
            require(winnerKills in 0..100) { "Winner kills must be between 0 and 100." }
            require(mvpKills in 0..100) { "MVP kills must be between 0 and 100." }

            val resultRef = db.collection("match_results").document(resultId)
            val existingResult = resultRef.get().await()
            val updatePayload = mutableMapOf<String, Any>(
                "tournamentTitle" to tournament.title.take(80),
                "mode" to tournament.modeEnum.name,
                "matchDate" to tournament.matchDate.take(20),
                "winnerName" to cleanWinner,
                "winnerFfUid" to cleanUid,
                "winnerKills" to winnerKills.toLong(),
                "runnerUpName" to runnerUpName.trim().take(40),
                "thirdPlaceName" to thirdPlaceName.trim().take(40),
                "mvpName" to mvpName.trim().ifBlank { cleanWinner }.take(40),
                "mvpKills" to mvpKills.toLong(),
                "summaryNotes" to summaryNotes.trim().take(300),
                "publishedBy" to ADMIN_DISPLAY_NAME,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            if (existingResult.exists()) {
                batch.update(resultRef, updatePayload)
            } else {
                val createPayload = updatePayload.toMutableMap().apply {
                    put("tournamentId", tournament.id)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                batch.set(resultRef, createPayload)

                val lbId = "lb_${cleanUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"
                val lbRef = db.collection("leaderboard").document(lbId)
                val existingLb = lbRef.get().await()
                if (existingLb.exists()) {
                    batch.update(
                        lbRef,
                        mapOf(
                            "playerName" to cleanWinner,
                            "region" to winnerRegion.trim().ifBlank { "All India" }.take(40),
                            "mode" to tournament.modeEnum.name,
                            "matchesPlayed" to FieldValue.increment(1L),
                            "booyahWins" to FieldValue.increment(1L),
                            "totalKills" to FieldValue.increment(winnerKills.toLong()),
                            "totalPoints" to FieldValue.increment(awardPoints.coerceAtLeast(10).toLong()),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.set(
                        lbRef,
                        mapOf(
                            "playerName" to cleanWinner,
                            "ffUid" to cleanUid,
                            "region" to winnerRegion.trim().ifBlank { "All India" }.take(40),
                            "mode" to tournament.modeEnum.name,
                            "matchesPlayed" to 1L,
                            "booyahWins" to 1L,
                            "totalKills" to winnerKills.toLong(),
                            "totalPoints" to awardPoints.coerceAtLeast(10).toLong(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.update(
                db.collection("tournaments").document(tournament.id),
                mapOf(
                    "status" to TournamentStatus.COMPLETED.name,
                    "registrationOpen" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertLeaderboardEntry(
        playerName: String,
        ffUid: String,
        region: String,
        mode: TournamentMode,
        matchesPlayed: Int,
        booyahWins: Int,
        totalKills: Int,
        totalPoints: Int
    ): Result<Unit> {
        requireUserId()
        val cleanUid = ffUid.trim()
        val lbId = "lb_${cleanUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"
        val path = "leaderboard/$lbId"
        return try {
            require(playerName.trim().length in 2..40) { "Player name must be 2 to 40 characters." }
            require(cleanUid.length in 5..20) { "Free Fire UID must be 5 to 20 characters." }

            val lbRef = db.collection("leaderboard").document(lbId)
            val existing = lbRef.get().await()
            val payload = mutableMapOf<String, Any>(
                "playerName" to playerName.trim(),
                "ffUid" to cleanUid,
                "region" to region.trim().ifBlank { "All India" }.take(40),
                "mode" to mode.name,
                "matchesPlayed" to matchesPlayed.coerceAtLeast(0).toLong(),
                "booyahWins" to booyahWins.coerceAtLeast(0).toLong(),
                "totalKills" to totalKills.coerceAtLeast(0).toLong(),
                "totalPoints" to totalPoints.coerceAtLeast(0).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                lbRef.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                lbRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTournament(tournamentId: String): Result<Unit> {
        requireUserId()
        val path = "tournaments/$tournamentId"
        return try {
            db.collection("tournaments").document(tournamentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
