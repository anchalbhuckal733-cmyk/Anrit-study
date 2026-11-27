package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.core.isVerifiedAdmin
import com.google.firebase.Firebase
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

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync to the cloud.")
    }

    private fun requireAdmin() {
        check(auth.currentUser.isVerifiedAdmin()) {
            "Admin privileges required (Anchal Datoli verified account)."
        }
    }

    // --- User Bookmarks ---
    fun observeUserBookmarks(userId: String): Flow<List<FsBookmark>> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snap -> snap.toObjects(FsBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapFirestoreStreamError(error, OperationType.LIST, path, userId)
                }
        )
    }

    suspend fun upsertBookmark(bookmarkId: String, type: String, title: String, subtitle: String, content: String, sourceUrl: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/bookmarks/$bookmarkId"
        return try {
            val payload = mutableMapOf<String, Any>(
                "type" to type,
                "title" to title.take(200),
                "subtitle" to subtitle.take(300),
                "content" to content.take(10000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!sourceUrl.isNullOrBlank()) {
                payload["sourceUrl"] = sourceUrl.take(500)
            }
            db.document(path).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBookmark(bookmarkId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/bookmarks/$bookmarkId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- User Progress Sync ---
    suspend fun syncProgress(
        xp: Int,
        streakDays: Int,
        questionsSolved: Int,
        correctAnswers: Int,
        mockTestsCompleted: Int,
        lastActiveDate: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/progress/summary"
        return try {
            val docRef = db.document(path)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "xp" to xp.toLong(),
                        "streakDays" to streakDays.toLong(),
                        "questionsSolved" to questionsSolved.toLong(),
                        "correctAnswers" to correctAnswers.toLong(),
                        "mockTestsCompleted" to mockTestsCompleted.toLong(),
                        "lastActiveDate" to lastActiveDate.take(30),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "xp" to xp.toLong(),
                        "streakDays" to streakDays.toLong(),
                        "questionsSolved" to questionsSolved.toLong(),
                        "correctAnswers" to correctAnswers.toLong(),
                        "mockTestsCompleted" to mockTestsCompleted.toLong(),
                        "lastActiveDate" to lastActiveDate.take(30),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- User Feedback ---
    fun observeMyFeedback(userId: String): Flow<List<FsFeedback>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("feedback")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { it.toObjects(FsFeedback::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "feedback", userId) }
        )
    }

    fun observeAllFeedbackAdmin(): Flow<List<FsFeedback>> = flow {
        requireAdmin()
        val uid = requireUserId()
        emitAll(
            db.collection("feedback")
                .snapshots()
                .map { it.toObjects(FsFeedback::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "feedback", uid) }
        )
    }

    suspend fun submitFeedback(authorName: String, category: String, message: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sign in to send cloud feedback"))
        val docRef = db.collection("feedback").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.ifBlank { "Student" }.take(100),
                    "category" to category,
                    "message" to message.take(2000),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resolveFeedbackAdmin(feedbackId: String, status: String, adminReply: String): Result<Unit> {
        val path = "feedback/$feedbackId"
        return try {
            requireAdmin()
            val updates = mutableMapOf<String, Any>(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (adminReply.isNotBlank()) {
                updates["adminReply"] = adminReply.take(2000)
            }
            db.document(path).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Published Public Catalog Streams (Only observed when signed in!) ---
    fun observePublishedMaterials(userId: String): Flow<List<FsStudyMaterial>> = flow {
        emitAll(
            db.collection("study_materials")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(FsStudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "study_materials", userId) }
        )
    }

    fun observePublishedQuestions(userId: String): Flow<List<FsPracticeQuestion>> = flow {
        emitAll(
            db.collection("practice_questions")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(FsPracticeQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "practice_questions", userId) }
        )
    }

    fun observePublishedYouTube(userId: String): Flow<List<FsYouTubeResource>> = flow {
        emitAll(
            db.collection("youtube_resources")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(FsYouTubeResource::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "youtube_resources", userId) }
        )
    }

    fun observePublishedNotifications(userId: String): Flow<List<FsAppNotification>> = flow {
        emitAll(
            db.collection("app_notifications")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(FsAppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "app_notifications", userId) }
        )
    }

    fun observePublishedCuratedNews(userId: String): Flow<List<FsCuratedNews>> = flow {
        emitAll(
            db.collection("curated_news")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(FsCuratedNews::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "curated_news", userId) }
        )
    }

    fun observeAppConfig(userId: String): Flow<List<FsAppConfig>> = flow {
        emitAll(
            db.collection("app_config")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(FsAppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapFirestoreStreamError(error, OperationType.LIST, "app_config", userId) }
        )
    }

    // --- Admin Publishing Actions ---
    suspend fun publishCuratedNews(title: String, summary: String, category: String, language: String, sourceName: String, sourceUrl: String, breaking: Boolean): Result<Unit> {
        val docRef = db.collection("curated_news").document()
        return try {
            requireAdmin()
            docRef.set(
                mapOf(
                    "title" to title.take(300),
                    "summary" to summary.take(3000),
                    "category" to category.take(60),
                    "language" to language,
                    "sourceName" to sourceName.take(120),
                    "sourceUrl" to sourceUrl.take(500),
                    "breaking" to breaking,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun publishStudyMaterial(title: String, examOrClass: String, subject: String, language: String, content: String): Result<Unit> {
        val docRef = db.collection("study_materials").document()
        return try {
            requireAdmin()
            docRef.set(
                mapOf(
                    "title" to title.take(250),
                    "examOrClass" to examOrClass.take(80),
                    "subject" to subject.take(80),
                    "language" to language,
                    "content" to content.take(20000),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun publishPracticeQuestion(exam: String, subject: String, language: String, question: String, options: List<String>, correctIndex: Int, explanation: String, pyqYear: String?): Result<Unit> {
        val docRef = db.collection("practice_questions").document()
        return try {
            requireAdmin()
            val payload = mutableMapOf<String, Any>(
                "exam" to exam.take(80),
                "subject" to subject.take(80),
                "language" to language,
                "question" to question.take(1500),
                "options" to options.take(4),
                "correctIndex" to correctIndex.coerceIn(0, 3).toLong(),
                "explanation" to explanation.take(3000),
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!pyqYear.isNullOrBlank()) {
                payload["pyqYear"] = pyqYear.take(40)
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun publishYouTubeResource(title: String, channelName: String, videoId: String, examOrClass: String, subject: String): Result<Unit> {
        val docRef = db.collection("youtube_resources").document()
        return try {
            requireAdmin()
            docRef.set(
                mapOf(
                    "title" to title.take(250),
                    "channelName" to channelName.take(120),
                    "videoId" to videoId.take(64),
                    "examOrClass" to examOrClass.take(80),
                    "subject" to subject.take(80),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun publishNotification(title: String, body: String, tag: String): Result<Unit> {
        val docRef = db.collection("app_notifications").document()
        return try {
            requireAdmin()
            docRef.set(
                mapOf(
                    "title" to title.take(200),
                    "body" to body.take(1500),
                    "tag" to tag.take(60),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateAppConfig(banner: String, quote: String, creatorMessage: String): Result<Unit> {
        val path = "app_config/main"
        return try {
            requireAdmin()
            db.document(path).set(
                mapOf(
                    "announcementBanner" to banner.take(500),
                    "dailyQuote" to quote.take(500),
                    "creatorMessage" to creatorMessage.take(1000),
                    "published" to true,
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

    suspend fun deleteDocument(collection: String, docId: String): Result<Unit> {
        val path = "$collection/$docId"
        return try {
            requireAdmin()
            db.collection(collection).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun unwrapFirestoreStreamError(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw firestoreError ?: error
    }
}
