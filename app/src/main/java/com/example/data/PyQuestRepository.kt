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

class PyQuestRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeChallengeProgress(userId: String): Flow<List<ChallengeProgress>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/challenge_progress"
        emitAll(
            db.collection("users").document(userId).collection("challenge_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChallengeProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeQuizResults(userId: String): Flow<List<QuizResult>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/quiz_results"
        emitAll(
            db.collection("users").document(userId).collection("quiz_results")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSnippets(userId: String): Flow<List<PlaygroundSnippet>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$userId/snippets"
        emitAll(
            db.collection("users").document(userId).collection("snippets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PlaygroundSnippet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = displayName.trim().ifBlank { "Python Learner" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "xp" to 0L,
                    "streakDays" to 1L,
                    "completedChallengeIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordChallengeAttempt(
        userId: String,
        challengeId: String,
        code: String,
        passed: Boolean,
        xpReward: Int,
        displayName: String,
    ): Result<Int> {
        val progressPath = "users/$userId/challenge_progress/$challengeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(challengeId.isNotBlank() && challengeId.length <= 64) { "Invalid challengeId" }
            val safeCode = code.take(10_000)

            val progressRef = db.collection("users").document(uid)
                .collection("challenge_progress").document(challengeId)
            val existingProgress = progressRef.get().await()

            var newlyAwardedXp = 0
            if (!existingProgress.exists()) {
                val earned = if (passed) xpReward.toLong() else 0L
                if (passed) newlyAwardedXp = xpReward
                val payload = mapOf(
                    "userId" to uid,
                    "challengeId" to challengeId,
                    "code" to safeCode,
                    "passed" to passed,
                    "attempts" to 1L,
                    "xpEarned" to earned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                progressRef.set(payload).await()
            } else {
                val prevPassed = existingProgress.getBoolean("passed") ?: false
                val prevAttempts = existingProgress.getLong("attempts") ?: 0L
                val prevXp = existingProgress.getLong("xpEarned") ?: 0L
                val nowPassed = prevPassed || passed
                val newXpEarned = if (!prevPassed && passed) {
                    newlyAwardedXp = xpReward
                    xpReward.toLong()
                } else {
                    prevXp
                }
                progressRef.update(
                    mapOf(
                        "code" to safeCode,
                        "passed" to nowPassed,
                        "attempts" to (prevAttempts + 1L).coerceAtMost(10_000L),
                        "xpEarned" to newXpEarned,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            if (passed) {
                val userRef = db.collection("users").document(uid)
                val userSnap = userRef.get().await()
                if (!userSnap.exists()) {
                    val cleanName = displayName.trim().ifBlank { "Python Learner" }.take(80)
                    userRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to cleanName,
                            "xp" to newlyAwardedXp.toLong(),
                            "streakDays" to 1L,
                            "completedChallengeIds" to listOf(challengeId),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                } else {
                    val currentXp = userSnap.getLong("xp") ?: 0L
                    val existingIds = (userSnap.get("completedChallengeIds") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?: emptyList()
                    val updatedIds = if (challengeId in existingIds) existingIds else (existingIds + challengeId).take(100)
                    userRef.update(
                        mapOf(
                            "xp" to (currentXp + newlyAwardedXp).coerceAtMost(1_000_000L),
                            "completedChallengeIds" to updatedIds,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            Result.success(newlyAwardedXp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, progressPath)
            Result.failure(e)
        }
    }

    suspend fun recordQuizResult(
        userId: String,
        topicId: String,
        correctCount: Int,
        totalQuestions: Int,
        displayName: String,
    ): Result<Int> {
        val quizPath = "users/$userId/quiz_results/$topicId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(topicId.isNotBlank() && topicId.length <= 64) { "Invalid topicId" }
            val safeTotal = totalQuestions.coerceIn(1, 50)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val pct = ((safeCorrect.toDouble() / safeTotal) * 100).toInt().coerceIn(0, 100)

            val quizRef = db.collection("users").document(uid)
                .collection("quiz_results").document(topicId)
            val existing = quizRef.get().await()

            var xpBonus = safeCorrect * 10
            if (!existing.exists()) {
                quizRef.set(
                    mapOf(
                        "userId" to uid,
                        "topicId" to topicId,
                        "bestScore" to pct.toLong(),
                        "totalQuestions" to safeTotal.toLong(),
                        "correctCount" to safeCorrect.toLong(),
                        "attempts" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val prevBest = (existing.getLong("bestScore") ?: 0L).toInt()
                val prevCorrect = (existing.getLong("correctCount") ?: 0L).toInt()
                val prevAttempts = existing.getLong("attempts") ?: 0L
                val newBest = maxOf(prevBest, pct)
                val newCorrect = maxOf(prevCorrect, safeCorrect)
                if (pct <= prevBest) {
                    xpBonus = 10 // Participation XP on repeat attempt
                }
                quizRef.update(
                    mapOf(
                        "bestScore" to newBest.toLong(),
                        "totalQuestions" to safeTotal.toLong(),
                        "correctCount" to newCorrect.toLong(),
                        "attempts" to (prevAttempts + 1L).coerceAtMost(10_000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (!userSnap.exists()) {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName.trim().ifBlank { "Python Learner" }.take(80),
                        "xp" to xpBonus.toLong(),
                        "streakDays" to 1L,
                        "completedChallengeIds" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val currentXp = userSnap.getLong("xp") ?: 0L
                userRef.update(
                    mapOf(
                        "xp" to (currentXp + xpBonus).coerceAtMost(1_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            Result.success(xpBonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, quizPath)
            Result.failure(e)
        }
    }

    suspend fun saveSnippet(
        userId: String,
        snippetId: String?,
        title: String,
        code: String,
        lastOutput: String,
    ): Result<String> {
        val cleanTitle = title.trim().ifBlank { "Untitled Snippet" }.take(80)
        val cleanCode = code.ifBlank { "# empty\n" }.take(10_000)
        val cleanOut = lastOutput.take(10_000)
        val docPath = "users/$userId/snippets/${snippetId ?: "new"}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val collectionRef = db.collection("users").document(uid).collection("snippets")
            val docRef = if (snippetId.isNullOrBlank()) collectionRef.document() else collectionRef.document(snippetId)

            if (snippetId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "code" to cleanCode,
                        "lastOutput" to cleanOut,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "code" to cleanCode,
                        "lastOutput" to cleanOut,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSnippet(userId: String, snippetId: String): Result<Unit> {
        val docPath = "users/$userId/snippets/$snippetId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(snippetId.isNotBlank()) { "Snippet ID must not be blank" }
            db.collection("users").document(uid).collection("snippets").document(snippetId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
