package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.DailyReviewRecord
import com.example.data.model.DistractionLog
import com.example.data.model.FocusSession
import com.example.data.model.PlannerActivity
import com.example.data.model.ProposedActivityItem
import com.example.data.model.ScheduleProposal
import com.example.data.model.StudyRecord
import com.example.data.model.StudySubject
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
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

class FocusMitraRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing your FocusMitra data.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.handleListenError(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Profile ---

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleListenError(uid, OperationType.GET, path)
        )
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snapshot = ref.get().await()
            val safeName = profile.fullName.trim().ifBlank {
                auth.currentUser?.displayName?.take(100) ?: "FocusMitra Student"
            }.take(100)
            val fields = linkedMapOf<String, Any>(
                "fullName" to safeName,
                "email" to profile.email.take(160),
                "college" to profile.college.take(120),
                "educationLevel" to profile.educationLevel.take(80),
                "course" to profile.course.take(80),
                "branch" to profile.branch.take(80),
                "academicYear" to profile.academicYear.take(40),
                "semester" to profile.semester.take(40),
                "wakeTime" to profile.wakeTime.take(10),
                "sleepTime" to profile.sleepTime.take(10),
                "collegeStart" to profile.collegeStart.take(10),
                "collegeEnd" to profile.collegeEnd.take(10),
                "commuteMinutes" to profile.commuteMinutes.coerceIn(0, 360),
                "mealTimes" to profile.mealTimes.take(200),
                "personalTime" to profile.personalTime.take(100),
                "goals" to profile.goals.take(20),
                "focusDurationMinutes" to profile.focusDurationMinutes.coerceIn(5, 180),
                "breakDurationMinutes" to profile.breakDurationMinutes.coerceIn(1, 60),
                "dailyFocusTargetMinutes" to profile.dailyFocusTargetMinutes.coerceIn(15, 960),
                "dailyReviewTime" to profile.dailyReviewTime.take(10),
                "themeMode" to profile.themeMode,
                "remindersEnabled" to profile.remindersEnabled,
                "focusCheckInsEnabled" to profile.focusCheckInsEnabled,
                "reviewRemindersEnabled" to profile.reviewRemindersEnabled,
                "aiApprovalRequired" to profile.aiApprovalRequired,
                "aiUseHistory" to profile.aiUseHistory,
                "onboardingDone" to profile.onboardingDone,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (snapshot.exists()) {
                ref.update(fields).await()
            } else {
                fields["userId"] = uid
                fields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateThemeMode(themeMode: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snapshot = ref.get().await()
            if (snapshot.exists()) {
                ref.update(
                    mapOf(
                        "themeMode" to themeMode,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val displayName = (auth.currentUser?.displayName ?: "FocusMitra Student").take(100)
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to displayName,
                        "email" to (auth.currentUser?.email ?: "").take(160),
                        "themeMode" to themeMode,
                        "onboardingDone" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Activities (24-Hour Timeline) ---

    fun observeActivities(): Flow<List<PlannerActivity>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/activities"
        emitAll(
            userDoc(uid).collection("activities").snapshots()
                .map { snap ->
                    snap.toObjects(PlannerActivity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.dateKey }, { it.startMinute }))
                }
                .handleListenError(uid, OperationType.LIST, path)
        )
    }

    suspend fun addActivity(activity: PlannerActivity): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/activities"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("activities").document()
            path = ref.path
            val start = activity.startMinute.coerceIn(0, 1439)
            val end = activity.endMinute.coerceIn(start + 1, 1440)
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to activity.dateKey,
                "title" to activity.title.trim().take(120).ifBlank { "Planned Activity" },
                "description" to activity.description.take(500),
                "category" to activity.category,
                "startMinute" to start,
                "endMinute" to end,
                "plannedMinutes" to (end - start).coerceIn(1, 1440),
                "actualMinutes" to activity.actualMinutes.coerceIn(0, 1440),
                "priority" to activity.priority,
                "status" to activity.status,
                "commitmentType" to activity.commitmentType,
                "aiPlanned" to activity.aiPlanned,
                "aiExplanation" to activity.aiExplanation.take(500),
                "checklist" to activity.checklist.take(20),
                "completedChecklist" to activity.completedChecklist.take(20),
                "subjectName" to activity.subjectName.take(80),
                "notes" to activity.notes.take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateActivity(activityId: String, updates: Map<String, Any>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/activities/$activityId"
        return try {
            val uid = requireUserId()
            require(activityId.isNotBlank()) { "Activity ID is required" }
            val ref = userDoc(uid).collection("activities").document(activityId)
            path = ref.path
            val payload = updates.toMutableMap().apply {
                remove("id")
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteActivity(activityId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/activities/$activityId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("activities").document(activityId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- AI Schedule Proposals ---

    fun observeProposals(): Flow<List<ScheduleProposal>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/proposals"
        emitAll(
            userDoc(uid).collection("proposals").snapshots()
                .map { snap ->
                    snap.toObjects(ScheduleProposal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleListenError(uid, OperationType.LIST, path)
        )
    }

    suspend fun createProposal(
        dateKey: String,
        title: String,
        explanation: String,
        conflictWarning: String,
        items: List<ProposedActivityItem>,
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/proposals"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("proposals").document()
            path = ref.path
            val itemMaps = items.take(30).map { item ->
                mapOf(
                    "title" to item.title.take(120),
                    "category" to item.category,
                    "startMinute" to item.startMinute.coerceIn(0, 1439),
                    "endMinute" to item.endMinute.coerceIn(item.startMinute.coerceIn(0, 1439) + 1, 1440),
                    "priority" to item.priority,
                    "commitmentType" to item.commitmentType,
                    "reason" to item.reason.take(400),
                    "subjectName" to item.subjectName.take(80),
                    "checklist" to item.checklist.take(10),
                )
            }
            ref.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "title" to title.trim().take(120).ifBlank { "Proposed Daily Plan" },
                    "explanation" to explanation.take(1000),
                    "conflictWarning" to conflictWarning.take(500),
                    "status" to "PENDING",
                    "items" to itemMaps,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun approveProposal(proposal: ScheduleProposal, items: List<ProposedActivityItem>, replaceExisting: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/proposals/${proposal.id}"
        return try {
            val uid = requireUserId()
            val activitiesRef = userDoc(uid).collection("activities")
            val batch = db.batch()
            if (replaceExisting) {
                val existing = activitiesRef.whereEqualTo("dateKey", proposal.dateKey).get().await()
                existing.documents.forEach { doc -> batch.delete(doc.reference) }
            }
            items.take(30).forEach { item ->
                val start = item.startMinute.coerceIn(0, 1439)
                val end = item.endMinute.coerceIn(start + 1, 1440)
                val docRef = activitiesRef.document()
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "dateKey" to proposal.dateKey,
                        "title" to item.title.trim().take(120).ifBlank { "Planned Activity" },
                        "description" to "",
                        "category" to item.category,
                        "startMinute" to start,
                        "endMinute" to end,
                        "plannedMinutes" to (end - start).coerceIn(1, 1440),
                        "actualMinutes" to 0,
                        "priority" to item.priority,
                        "status" to "PLANNED",
                        "commitmentType" to item.commitmentType,
                        "aiPlanned" to true,
                        "aiExplanation" to item.reason.take(500),
                        "checklist" to item.checklist.take(20),
                        "completedChecklist" to emptyList<String>(),
                        "subjectName" to item.subjectName.take(80),
                        "notes" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            if (proposal.id.isNotBlank()) {
                val propRef = userDoc(uid).collection("proposals").document(proposal.id)
                path = propRef.path
                batch.update(
                    propRef,
                    mapOf(
                        "status" to "APPROVED",
                        "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun updateProposalStatus(proposalId: String, status: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/proposals/$proposalId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("proposals").document(proposalId)
            path = ref.path
            ref.update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Focus Sessions ---

    fun observeFocusSessions(): Flow<List<FocusSession>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/focusSessions"
        emitAll(
            userDoc(uid).collection("focusSessions").snapshots()
                .map { snap ->
                    snap.toObjects(FocusSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.startedAtMs }
                }
                .handleListenError(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveFocusSession(session: FocusSession): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/focusSessions"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("focusSessions").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to session.dateKey,
                    "activityId" to session.activityId.take(128),
                    "activityTitle" to session.activityTitle.trim().take(120).ifBlank { "Focus Session" },
                    "category" to session.category.take(30),
                    "startedAtMs" to session.startedAtMs.coerceAtLeast(0L),
                    "endedAtMs" to session.endedAtMs.coerceAtLeast(0L),
                    "durationMinutes" to session.durationMinutes.coerceIn(0, 1440),
                    "status" to session.status,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Distractions ---

    fun observeDistractions(): Flow<List<DistractionLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/distractions"
        emitAll(
            userDoc(uid).collection("distractions").snapshots()
                .map { snap ->
                    snap.toObjects(DistractionLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleListenError(uid, OperationType.LIST, path)
        )
    }

    suspend fun logDistraction(log: DistractionLog): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/distractions"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("distractions").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to log.dateKey,
                    "activityId" to log.activityId.take(128),
                    "activityTitle" to log.activityTitle.take(120),
                    "category" to log.category,
                    "durationMinutes" to log.durationMinutes.coerceIn(1, 600),
                    "reason" to log.reason.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Study Subjects ---

    fun observeSubjects(): Flow<List<StudySubject>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/subjects"
        emitAll(
            userDoc(uid).collection("subjects").snapshots()
                .map { snap ->
                    snap.toObjects(StudySubject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .handleListenError(uid, OperationType.LIST, path)
        )
    }

    suspend fun addSubject(subject: StudySubject): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/subjects"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("subjects").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to subject.name.trim().take(80).ifBlank { "New Subject" },
                    "description" to subject.description.take(300),
                    "categoryKey" to subject.categoryKey.take(40),
                    "priority" to subject.priority,
                    "topicCount" to subject.topicCount.coerceIn(0, 500),
                    "completedCount" to subject.completedCount.coerceIn(0, 500),
                    "latestActivity" to subject.latestActivity.take(160),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Study Records ---

    fun observeStudyRecords(): Flow<List<StudyRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/studyRecords"
        emitAll(
            userDoc(uid).collection("studyRecords").snapshots()
                .map { snap ->
                    snap.toObjects(StudyRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleListenError(uid, OperationType.LIST, path)
        )
    }

    suspend fun addStudyRecord(record: StudyRecord): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studyRecords"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("studyRecords").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to record.dateKey,
                    "subjectId" to record.subjectId.take(128),
                    "subjectName" to record.subjectName.trim().take(80).ifBlank { "General Study" },
                    "topicName" to record.topicName.trim().take(120).ifBlank { "Untitled Topic" },
                    "resourceName" to record.resourceName.take(160),
                    "resourceUrl" to record.resourceUrl.take(500),
                    "plannedMinutes" to record.plannedMinutes.coerceIn(0, 1440),
                    "actualMinutes" to record.actualMinutes.coerceIn(0, 1440),
                    "notes" to record.notes.take(2000),
                    "problemsSolved" to record.problemsSolved.coerceIn(0, 500),
                    "leetcodeUrl" to record.leetcodeUrl.take(500),
                    "understandingRating" to record.understandingRating.coerceIn(1, 5),
                    "revisionRequired" to record.revisionRequired,
                    "status" to record.status,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            // Increment subject counters if linked
            if (record.subjectId.isNotBlank()) {
                val subRef = userDoc(uid).collection("subjects").document(record.subjectId)
                val isCompleted = record.status == "UNDERSTOOD"
                val snap = subRef.get().await()
                if (snap.exists()) {
                    val curTopics = (snap.getLong("topicCount") ?: 0L).toInt()
                    val curDone = (snap.getLong("completedCount") ?: 0L).toInt()
                    subRef.update(
                        mapOf(
                            "topicCount" to (curTopics + 1).coerceAtMost(500),
                            "completedCount" to (curDone + if (isCompleted) 1 else 0).coerceAtMost(500),
                            "latestActivity" to record.topicName.take(160),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStudyRecordStatus(recordId: String, status: String, revisionRequired: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studyRecords/$recordId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("studyRecords").document(recordId)
            path = ref.path
            ref.update(
                mapOf(
                    "status" to status,
                    "revisionRequired" to revisionRequired,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    // --- Daily Reviews ---

    fun observeDailyReviews(): Flow<List<DailyReviewRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/dailyReviews"
        emitAll(
            userDoc(uid).collection("dailyReviews").snapshots()
                .map { snap ->
                    snap.toObjects(DailyReviewRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .handleListenError(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveDailyReview(review: DailyReviewRecord): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dailyReviews/${review.dateKey}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("dailyReviews").document(review.dateKey)
            path = ref.path
            val snap = ref.get().await()
            val fields = linkedMapOf<String, Any>(
                "completedReflection" to review.completedReflection.take(1000),
                "difficultReflection" to review.difficultReflection.take(1000),
                "postponedReason" to review.postponedReason.take(1000),
                "focusRating" to review.focusRating,
                "dsaTimeEnough" to review.dsaTimeEnough,
                "improveTomorrow" to review.improveTomorrow.take(1000),
                "aiSummary" to review.aiSummary.take(2000),
                "aiTomorrowSuggestions" to review.aiTomorrowSuggestions.take(10),
                "aiGenerated" to review.aiGenerated,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (snap.exists()) {
                ref.update(fields).await()
            } else {
                fields["userId"] = uid
                fields["dateKey"] = review.dateKey
                fields["createdAt"] = FieldValue.serverTimestamp()
                ref.set(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- One-Tap Starter Template (explicit user action only, never silent mock data) ---

    suspend fun seedStarterSubjectsIfEmpty(existingSubjects: List<StudySubject>): Result<Unit> {
        if (existingSubjects.isNotEmpty()) return Result.success(Unit)
        val defaults = listOf(
            StudySubject(name = "Java & DSA", description = "Algorithms, data structures & LeetCode practice", categoryKey = "DSA", priority = "HIGH"),
            StudySubject(name = "Aptitude", description = "Quantitative & logical reasoning", categoryKey = "STUDY", priority = "MEDIUM"),
            StudySubject(name = "Core Computer Science", description = "DBMS, OS, CN & OOP fundamentals", categoryKey = "COLLEGE", priority = "MEDIUM"),
            StudySubject(name = "Web Development", description = "Frontend, backend & APIs", categoryKey = "CODING", priority = "MEDIUM"),
            StudySubject(name = "Projects", description = "Portfolio builds & capstone work", categoryKey = "PROJECT", priority = "HIGH"),
            StudySubject(name = "Other Skills", description = "Communication, writing & electives", categoryKey = "OTHER", priority = "LOW"),
        )
        var lastError: Throwable? = null
        defaults.forEach { subject ->
            addSubject(subject).onFailure { lastError = it }
        }
        return if (lastError == null) Result.success(Unit) else Result.failure(lastError!!)
    }

    suspend fun seedSampleDayTemplate(dateKey: String, existingForDay: List<PlannerActivity>): Result<Unit> {
        if (existingForDay.isNotEmpty()) return Result.success(Unit)
        val template = listOf(
            PlannerActivity(dateKey = dateKey, title = "Sleep & Recovery", category = "SLEEP", startMinute = 0, endMinute = 390, plannedMinutes = 390, commitmentType = "FIXED", priority = "LOW"),
            PlannerActivity(dateKey = dateKey, title = "Wake up & Morning routine", category = "PERSONAL", startMinute = 390, endMinute = 450, plannedMinutes = 60, commitmentType = "FIXED", priority = "MEDIUM"),
            PlannerActivity(dateKey = dateKey, title = "Breakfast & Prep", category = "MEAL", startMinute = 450, endMinute = 480, plannedMinutes = 30, commitmentType = "FIXED", priority = "LOW"),
            PlannerActivity(dateKey = dateKey, title = "Commute to College", category = "COMMUTE", startMinute = 480, endMinute = 540, plannedMinutes = 60, commitmentType = "FIXED", priority = "LOW"),
            PlannerActivity(dateKey = dateKey, title = "College Lectures & Labs", category = "COLLEGE", startMinute = 540, endMinute = 960, plannedMinutes = 420, commitmentType = "FIXED", priority = "HIGH", subjectName = "Academics"),
            PlannerActivity(dateKey = dateKey, title = "Commute Home", category = "COMMUTE", startMinute = 960, endMinute = 1020, plannedMinutes = 60, commitmentType = "FIXED", priority = "LOW"),
            PlannerActivity(dateKey = dateKey, title = "Rest & Evening Snack", category = "BREAK", startMinute = 1020, endMinute = 1080, plannedMinutes = 60, commitmentType = "FREE", priority = "LOW"),
            PlannerActivity(dateKey = dateKey, title = "Planning & Quick Setup", category = "PLANNING", startMinute = 1080, endMinute = 1140, plannedMinutes = 60, commitmentType = "FLEXIBLE", priority = "MEDIUM", aiPlanned = true, aiExplanation = "Buffer before deep DSA focus."),
            PlannerActivity(
                dateKey = dateKey,
                title = "Java DSA — Hashing",
                description = "Focused learning session with Kunal Kushwaha playlist",
                category = "DSA",
                startMinute = 1140,
                endMinute = 1230,
                plannedMinutes = 90,
                commitmentType = "FLEXIBLE",
                priority = "HIGH",
                aiPlanned = true,
                aiExplanation = "Scheduled during your calm evening window with buffer after college.",
                subjectName = "Java & DSA",
                checklist = listOf("Watch lesson", "Write notes", "Revise", "Solve LeetCode problem"),
            ),
            PlannerActivity(dateKey = dateKey, title = "Dinner", category = "MEAL", startMinute = 1230, endMinute = 1275, plannedMinutes = 45, commitmentType = "FIXED", priority = "LOW"),
            PlannerActivity(dateKey = dateKey, title = "Spaced Revision", category = "REVISION", startMinute = 1275, endMinute = 1320, plannedMinutes = 45, commitmentType = "FLEXIBLE", priority = "MEDIUM", aiPlanned = true, aiExplanation = "Reinforces key hashing concepts before sleep."),
            PlannerActivity(dateKey = dateKey, title = "Personal Time & Reflection", category = "PERSONAL", startMinute = 1320, endMinute = 1380, plannedMinutes = 60, commitmentType = "FREE", priority = "LOW"),
            PlannerActivity(dateKey = dateKey, title = "Sleep", category = "SLEEP", startMinute = 1380, endMinute = 1440, plannedMinutes = 60, commitmentType = "FIXED", priority = "LOW"),
        )
        var lastError: Throwable? = null
        template.forEach { addActivity(it).onFailure { err -> lastError = err } }
        return if (lastError == null) Result.success(Unit) else Result.failure(lastError!!)
    }
}
