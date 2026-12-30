package com.example.data.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Firestore DTO for the `candidates` collection, mirroring the exact fields requested:
 * agama, alamatLengkap, alasanKaigofukushishi, alasanKeJepang, alasanMelamarBidang,
 * alergi, beratBadan, bidangKerja, bidangKerjaLainnya, butaWarna, cvRirekisho.
 *
 * Uses @DocumentId so `id` is populated from the document key and never stored in the body.
 */
@Keep
@IgnoreExtraProperties
data class FsCandidate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val namaLengkap: String = "",
    val agama: String = "",
    val alamatLengkap: String = "",
    val alasanKaigofukushishi: String = "",
    val alasanKeJepang: String = "",
    val alasanMelamarBidang: String = "",
    val alergi: String = "",
    val beratBadan: Long = 0L,
    val bidangKerja: String = "",
    val bidangKerjaLainnya: String = "",
    val butaWarna: String = "",
    val cvRirekisho: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun FsCandidate.toCreateMap(userId: String): Map<String, Any> = buildMap<String, Any?> {
    put("userId", userId)
    put("namaLengkap", namaLengkap.trim().ifBlank { "Kandidat Baru" }.take(150))
    if (agama.isNotBlank()) put("agama", agama.trim().take(60))
    if (alamatLengkap.isNotBlank()) put("alamatLengkap", alamatLengkap.trim().take(500))
    if (alasanKaigofukushishi.isNotBlank()) put("alasanKaigofukushishi", alasanKaigofukushishi.trim().take(600))
    if (alasanKeJepang.isNotBlank()) put("alasanKeJepang", alasanKeJepang.trim().take(600))
    if (alasanMelamarBidang.isNotBlank()) put("alasanMelamarBidang", alasanMelamarBidang.trim().take(600))
    if (alergi.isNotBlank()) put("alergi", alergi.trim().take(200))
    put("beratBadan", beratBadan.coerceIn(0L, 300L))
    if (bidangKerja.isNotBlank()) put("bidangKerja", bidangKerja.trim().take(120))
    if (bidangKerjaLainnya.isNotBlank()) put("bidangKerjaLainnya", bidangKerjaLainnya.trim().take(150))
    if (butaWarna.isNotBlank()) put("butaWarna", butaWarna.trim().take(60))
    if (cvRirekisho.isNotBlank()) put("cvRirekisho", cvRirekisho.trim().take(500))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

fun FsCandidate.toUpdateMap(): Map<String, Any> = buildMap<String, Any?> {
    put("namaLengkap", namaLengkap.trim().ifBlank { "Kandidat Baru" }.take(150))
    put("agama", agama.trim().take(60))
    put("alamatLengkap", alamatLengkap.trim().take(500))
    put("alasanKaigofukushishi", alasanKaigofukushishi.trim().take(600))
    put("alasanKeJepang", alasanKeJepang.trim().take(600))
    put("alasanMelamarBidang", alasanMelamarBidang.trim().take(600))
    put("alergi", alergi.trim().take(200))
    put("beratBadan", beratBadan.coerceIn(0L, 300L))
    put("bidangKerja", bidangKerja.trim().take(120))
    put("bidangKerjaLainnya", bidangKerjaLainnya.trim().take(150))
    put("butaWarna", butaWarna.trim().take(60))
    put("cvRirekisho", cvRirekisho.trim().take(500))
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

/**
 * Android Kotlin equivalent of `firebase.ts` CRUD for the `candidates` collection,
 * always bound to the provisioned named Firestore database (`R.string.firestore_database_id`).
 */
class CandidateFirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")
    }

    private fun candidatesCollection(uid: String) =
        db.collection("users").document(uid).collection("candidates")

    fun observeCandidates(uid: String): Flow<List<FsCandidate>> = flow {
        val path = "users/$uid/candidates"
        emitAll(
            candidatesCollection(uid)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(FsCandidate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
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

    suspend fun createCandidate(candidate: FsCandidate): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/candidates"
        return try {
            val uid = requireUserId()
            val docId = if (candidate.id.isNotBlank()) sanitizeDocId(candidate.id)
            else "CND-${System.currentTimeMillis()}"
            val docRef = candidatesCollection(uid).document(docId)
            path = docRef.path
            docRef.set(candidate.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCandidate(candidate: FsCandidate): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/candidates/${candidate.id}"
        return try {
            val uid = requireUserId()
            require(candidate.id.isNotBlank()) { "ID kandidat wajib diisi untuk pembaruan." }
            val docRef = candidatesCollection(uid).document(sanitizeDocId(candidate.id))
            path = docRef.path
            docRef.update(candidate.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCandidate(candidateId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/candidates/$candidateId"
        return try {
            val uid = requireUserId()
            require(candidateId.isNotBlank()) { "ID kandidat wajib diisi untuk penghapusan." }
            val docRef = candidatesCollection(uid).document(sanitizeDocId(candidateId))
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
