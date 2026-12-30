package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CalonSiswa
import com.example.data.model.HasilKesehatan
import com.example.data.model.JobApplication
import com.example.data.model.JobPosting
import com.example.data.model.MarketingLead
import com.example.data.model.MitraApprovalSubmission
import com.example.data.model.PortalMode
import com.example.data.model.SimantapSnapshot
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

class FirestoreSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private fun <T> safeCollectionFlow(
        uid: String,
        collectionName: String,
        mapper: (List<DocumentSnapshot>) -> List<T>
    ): Flow<List<T>> = flow {
        val path = "users/$uid/$collectionName"
        emitAll(
            userRoot(uid).collection(collectionName)
                .snapshots()
                .map { snapshot -> mapper(snapshot.documents) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeStudents(uid: String): Flow<List<FsStudent>> =
        safeCollectionFlow(uid, "students") { docs ->
            docs.mapNotNull { doc ->
                doc.toObject(FsStudent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeJobs(uid: String): Flow<List<FsJob>> =
        safeCollectionFlow(uid, "jobs") { docs ->
            docs.mapNotNull { doc ->
                doc.toObject(FsJob::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeApplications(uid: String): Flow<List<FsApplication>> =
        safeCollectionFlow(uid, "applications") { docs ->
            docs.mapNotNull { doc ->
                doc.toObject(FsApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeLeads(uid: String): Flow<List<FsLead>> =
        safeCollectionFlow(uid, "leads") { docs ->
            docs.mapNotNull { doc ->
                doc.toObject(FsLead::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeSubmissions(uid: String): Flow<List<FsMitraSubmission>> =
        safeCollectionFlow(uid, "submissions") { docs ->
            docs.mapNotNull { doc ->
                doc.toObject(FsMitraSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeHealthRecords(uid: String): Flow<List<FsHealthRecord>> =
        safeCollectionFlow(uid, "health_records") { docs ->
            docs.mapNotNull { doc ->
                doc.toObject(FsHealthRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    suspend fun ensureUserProfile(
        email: String,
        displayName: String,
        activePortal: PortalMode
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val path = "users/$uid"
        return try {
            val docRef = userRoot(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to email.ifBlank { "user@ijefcorp.com" }.take(200),
                        "displayName" to displayName.ifBlank { "Pengguna SIMANTAP" }.take(120),
                        "activePortal" to activePortal.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "email" to email.ifBlank { "user@ijefcorp.com" }.take(200),
                        "displayName" to displayName.ifBlank { "Pengguna SIMANTAP" }.take(120),
                        "activePortal" to activePortal.name,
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

    suspend fun updateActivePortal(activePortal: PortalMode): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val path = "users/$uid"
        return try {
            userRoot(uid).update(
                mapOf(
                    "activePortal" to activePortal.name,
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

    /** Seeds an empty user workspace with the initial SIMANTAP dataset once. */
    suspend fun seedWorkspaceIfEmpty(snapshot: SimantapSnapshot): Result<Boolean> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students"
        return try {
            val uid = requireUserId()
            val existingStudents = userRoot(uid).collection("students").limit(1).get().await()
            val existingJobs = userRoot(uid).collection("jobs").limit(1).get().await()
            if (!existingStudents.isEmpty || !existingJobs.isEmpty) {
                return Result.success(false)
            }

            val batch = db.batch()
            snapshot.students.forEach { student ->
                val docRef = userRoot(uid).collection("students").document(sanitizeDocId(student.id))
                batch.set(docRef, student.toFirestoreCreateMap(uid))
            }
            snapshot.jobs.forEach { job ->
                val docRef = userRoot(uid).collection("jobs").document(sanitizeDocId(job.id))
                batch.set(docRef, job.toFirestoreCreateMap(uid))
            }
            snapshot.applications.forEach { app ->
                val docRef = userRoot(uid).collection("applications").document(sanitizeDocId(app.id))
                batch.set(docRef, app.toFirestoreCreateMap(uid))
            }
            snapshot.leads.forEach { lead ->
                val docRef = userRoot(uid).collection("leads").document(sanitizeDocId(lead.id))
                batch.set(docRef, lead.toFirestoreCreateMap(uid))
            }
            snapshot.mitraSubmissions.forEach { sub ->
                val docRef = userRoot(uid).collection("submissions").document(sanitizeDocId(sub.id))
                batch.set(docRef, sub.toFirestoreCreateMap(uid))
            }
            snapshot.healthRecords.values.forEach { rec ->
                val docRef = userRoot(uid).collection("health_records").document(sanitizeDocId(rec.siswaId))
                batch.set(docRef, rec.toFirestoreCreateMap(uid))
            }
            path = "users/$uid/batch_seed"
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStudent(student: CalonSiswa): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/students"
        return try {
            val uid = requireUserId()
            val docId = sanitizeDocId(student.id)
            val docRef = userRoot(uid).collection("students").document(docId)
            path = docRef.path
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(student.toFirestoreUpdateMap()).await()
            } else {
                docRef.set(student.toFirestoreCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertJob(job: JobPosting): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/jobs"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("jobs").document(sanitizeDocId(job.id))
            path = docRef.path
            docRef.set(job.toFirestoreCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createApplication(app: JobApplication): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/applications"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("applications").document(sanitizeDocId(app.id))
            path = docRef.path
            docRef.set(app.toFirestoreCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateApplicationStatus(
        appId: String,
        newStatus: String,
        schedule: String = "",
        note: String = ""
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/applications/$appId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("applications").document(sanitizeDocId(appId))
            path = docRef.path
            val updates = buildMap<String, Any> {
                put("statusLamaran", newStatus.take(100))
                if (schedule.isNotBlank()) put("jadwalInterview", schedule.take(120))
                if (note.isNotBlank()) put("catatanPerusahaan", note.take(500))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertLead(lead: MarketingLead): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/leads"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("leads").document(sanitizeDocId(lead.id))
            path = docRef.path
            val exists = docRef.get().await().exists()
            if (exists) {
                val updates = buildMap<String, Any> {
                    put("statusLead", lead.statusLead.take(60))
                    put("integratedToAdmin1", lead.integratedToAdmin1)
                    if (lead.tahapFollowUp.isNotBlank()) put("tahapFollowUp", lead.tahapFollowUp.take(300))
                    if (!lead.integratedStudentId.isNullOrBlank()) {
                        put("integratedStudentId", lead.integratedStudentId.take(128))
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            } else {
                docRef.set(lead.toFirestoreCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertSubmission(submission: MitraApprovalSubmission): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/submissions"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("submissions").document(sanitizeDocId(submission.id))
            path = docRef.path
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "status" to submission.status.take(60),
                        "reviewedBy" to submission.reviewedBy.take(150),
                        "catatanApproval" to submission.catatanApproval.take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(submission.toFirestoreCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertHealthRecord(record: HasilKesehatan): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/health_records"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("health_records").document(sanitizeDocId(record.siswaId))
            path = docRef.path
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "namaSiswa" to record.namaSiswa.take(150),
                        "tinggiBadan" to record.tinggiBadan.coerceIn(50, 250).toLong(),
                        "beratBadan" to record.beratBadan.coerceIn(20, 250).toLong(),
                        "bmiIndex" to record.bmiIndex.coerceIn(0.0, 100.0),
                        "tekananDarah" to record.tekananDarah.take(40),
                        "butaWarna" to record.butaWarna.take(60),
                        "statusFit" to record.statusFit.take(60),
                        "catatanDokter" to record.catatanDokter.take(600),
                        "evaluatorName" to record.evaluatorName.take(150),
                        "checkedDate" to record.updatedAt.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(record.toFirestoreCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
