package com.example.data

import android.content.Context
import com.example.R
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

class StudentPortalRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    // --- REALTIME STREAMS ---

    fun observeApplications(userId: String): Flow<List<AdmissionApplication>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val path = "users/$uid/admissionApplications"
        emitAll(
            userDoc(uid).collection("admissionApplications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AdmissionApplication::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    fun observeTestSchedules(userId: String): Flow<List<TestSchedule>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val path = "users/$uid/testSchedules"
        emitAll(
            userDoc(uid).collection("testSchedules")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TestSchedule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy<TestSchedule> { it.completed }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    fun observeStudyNotes(userId: String): Flow<List<StudyNote>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val path = "users/$uid/studyNotes"
        emitAll(
            userDoc(uid).collection("studyNotes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareByDescending<StudyNote> { it.bookmarked }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    fun observeProgressRecords(userId: String): Flow<List<ProgressRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val path = "users/$uid/progressRecords"
        emitAll(
            userDoc(uid).collection("progressRecords")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ProgressRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfActive(error: Throwable, uid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
    }

    // --- ADMISSION APPLICATIONS MUTATIONS ---

    suspend fun submitAdmissionApplication(app: AdmissionApplication): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/admissionApplications"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("admissionApplications").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "referenceCode" to app.referenceCode.trim().take(40),
                "studentName" to app.studentName.trim().take(100),
                "dob" to app.dob.trim().take(30),
                "studentPhone" to app.studentPhone.trim().take(20),
                "email" to app.email.trim().take(120),
                "currentSchool" to app.currentSchool.trim().take(120),
                "courseName" to app.courseName.trim().take(120),
                "currentClass" to app.currentClass.trim().take(60),
                "preferredBatch" to app.preferredBatch.trim(),
                "goals" to app.goals.trim().take(500),
                "guardianName" to app.guardianName.trim().take(100),
                "guardianPhone" to app.guardianPhone.trim().take(20),
                "address" to app.address.trim().take(250),
                "referralSource" to app.referralSource.trim().take(80),
                "status" to "Submitted",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun withdrawApplication(applicationId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/admissionApplications/$applicationId"
        return try {
            val uid = requireUserId()
            require(applicationId.isNotBlank()) { "Application ID must not be blank." }
            val docRef = userDoc(uid).collection("admissionApplications").document(applicationId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to "Withdrawn",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- TEST SCHEDULES MUTATIONS ---

    suspend fun addTestSchedule(test: TestSchedule): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/testSchedules"
        return try {
            val uid = requireUserId()
            val title = test.title.trim().take(120)
            val subject = test.subject.trim().take(80)
            val dateLabel = test.examDateLabel.trim().take(40)
            val timeSlot = test.timeSlot.trim().take(40)
            require(title.length >= 2) { "Test title must be at least 2 characters." }
            require(subject.length >= 2) { "Subject must be at least 2 characters." }
            require(dateLabel.length >= 2) { "Exam date must be at least 2 characters." }
            require(timeSlot.length >= 2) { "Time slot must be at least 2 characters." }

            val docRef = userDoc(uid).collection("testSchedules").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title,
                "subject" to subject,
                "examDateLabel" to dateLabel,
                "timeSlot" to timeSlot,
                "syllabus" to test.syllabus.trim().take(500),
                "completed" to test.completed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleTestCompletion(testId: String, completed: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/testSchedules/$testId"
        return try {
            val uid = requireUserId()
            require(testId.isNotBlank()) { "Test ID must not be blank." }
            val docRef = userDoc(uid).collection("testSchedules").document(testId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTestSchedule(testId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/testSchedules/$testId"
        return try {
            val uid = requireUserId()
            require(testId.isNotBlank()) { "Test ID must not be blank." }
            val docRef = userDoc(uid).collection("testSchedules").document(testId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- STUDY NOTES MUTATIONS ---

    suspend fun addStudyNote(note: StudyNote): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studyNotes"
        return try {
            val uid = requireUserId()
            val title = note.title.trim().take(120)
            val subject = note.subject.trim().take(80)
            val chapter = note.chapter.trim().take(100)
            val contentBody = note.contentBody.trim().take(8000)
            val fileTag = note.fileTag.trim().ifBlank { "Revision Sheet" }.take(40)
            require(title.length >= 2) { "Note title must be at least 2 characters." }
            require(subject.length >= 2) { "Subject must be at least 2 characters." }
            require(chapter.isNotEmpty()) { "Chapter label is required." }
            require(contentBody.length >= 5) { "Note content must be at least 5 characters." }

            val docRef = userDoc(uid).collection("studyNotes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title,
                "subject" to subject,
                "chapter" to chapter,
                "contentBody" to contentBody,
                "fileTag" to fileTag,
                "bookmarked" to note.bookmarked,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleNoteBookmark(noteId: String, bookmarked: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studyNotes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank()) { "Note ID must not be blank." }
            val docRef = userDoc(uid).collection("studyNotes").document(noteId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "bookmarked" to bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studyNotes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank()) { "Note ID must not be blank." }
            val docRef = userDoc(uid).collection("studyNotes").document(noteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- PROGRESS RECORDS MUTATIONS ---

    suspend fun addProgressRecord(record: ProgressRecord): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/progressRecords"
        return try {
            val uid = requireUserId()
            val subject = record.subject.trim().take(80)
            val testName = record.testName.trim().take(120)
            val dateLabel = record.dateLabel.trim().take(40)
            require(subject.length >= 2) { "Subject must be at least 2 characters." }
            require(testName.length >= 2) { "Test name must be at least 2 characters." }
            require(record.maxScore > 0.0 && record.maxScore <= 1000.0) { "Max score must be between 1 and 1000." }
            require(record.scoreObtained >= 0.0 && record.scoreObtained <= record.maxScore) {
                "Score obtained cannot exceed max score."
            }
            require(dateLabel.length >= 2) { "Date label must be at least 2 characters." }

            val docRef = userDoc(uid).collection("progressRecords").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subject" to subject,
                "testName" to testName,
                "scoreObtained" to record.scoreObtained,
                "maxScore" to record.maxScore,
                "dateLabel" to dateLabel,
                "remarks" to record.remarks.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProgressRecord(recordId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/progressRecords/$recordId"
        return try {
            val uid = requireUserId()
            require(recordId.isNotBlank()) { "Record ID must not be blank." }
            val docRef = userDoc(uid).collection("progressRecords").document(recordId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Loads clearly labeled editable starter templates into the signed-in student's portal.
     */
    suspend fun seedStarterTemplates(): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid/starterTemplates"
        return try {
            val batch = db.batch()
            PortalStarterTemplates.sampleTests.forEach { test ->
                val ref = userDoc(uid).collection("testSchedules").document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "title" to test.title,
                        "subject" to test.subject,
                        "examDateLabel" to test.examDateLabel,
                        "timeSlot" to test.timeSlot,
                        "syllabus" to test.syllabus,
                        "completed" to test.completed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            PortalStarterTemplates.sampleNotes.forEach { note ->
                val ref = userDoc(uid).collection("studyNotes").document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "title" to note.title,
                        "subject" to note.subject,
                        "chapter" to note.chapter,
                        "contentBody" to note.contentBody,
                        "fileTag" to note.fileTag,
                        "bookmarked" to note.bookmarked,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            PortalStarterTemplates.sampleProgress.forEach { rec ->
                val ref = userDoc(uid).collection("progressRecords").document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "subject" to rec.subject,
                        "testName" to rec.testName,
                        "scoreObtained" to rec.scoreObtained,
                        "maxScore" to rec.maxScore,
                        "dateLabel" to rec.dateLabel,
                        "remarks" to rec.remarks,
                        "createdAt" to FieldValue.serverTimestamp(),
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
}
