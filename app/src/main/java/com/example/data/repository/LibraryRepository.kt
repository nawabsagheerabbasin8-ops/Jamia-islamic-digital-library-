package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.R
import com.example.data.model.AdminSecurityConfig
import com.example.data.model.Announcement
import com.example.data.model.BookChunk
import com.example.data.model.HomeConfig
import com.example.data.model.IslamicArticle
import com.example.data.model.LibraryBook
import com.example.data.model.LibrarySection
import com.example.data.model.MasnoonDua
import com.example.data.model.QuranBookmark
import com.example.data.model.SeedCatalog
import com.example.data.model.TasbeehLog
import com.example.data.model.TasbeehPreset
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

class LibraryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "nawabsagheerabbasin8@gmail.com"
        private const val RAW_PDF_CHUNK_BYTES = 400_000 // ~533 KB base64 per chunk (< 750KB rule cap)
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    fun isBootstrapAdminEmail(): Boolean {
        val u = auth.currentUser ?: return false
        return u.isEmailVerified && u.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
    }

    // --- User Profile & Auth ---

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                }
        )
    }

    suspend fun getUserProfileOnce(uid: String): UserProfile? {
        return try {
            db.collection("users").document(uid).get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid")
            null
        }
    }

    suspend fun registerCurrentUserProfile(
        displayName: String,
        selectedRole: UserRole,
        city: String,
        languageCode: String
    ): Result<UserProfile> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val isAdmin = isBootstrapAdminEmail()
            val safeRole = if (isAdmin) UserRole.SUPER_ADMIN else {
                if (selectedRole == UserRole.SUPER_ADMIN) UserRole.GENERAL else selectedRole
            }
            val safeName = displayName.trim().ifBlank { user.displayName ?: "جامعہ صارف" }.take(80)
            val safeEmail = (user.email ?: "user@example.com").take(120)
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "email" to safeEmail,
                "role" to safeRole.wireValue,
                "blocked" to false,
                "preferredCity" to city.take(60),
                "preferredLanguage" to languageCode,
                "duroodCount" to 0L,
                "lastReadSurah" to 1L,
                "lastReadAyah" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(payload).await()
            val saved = getUserProfileOnce(uid) ?: UserProfile(
                id = uid,
                userId = uid,
                displayName = safeName,
                email = safeEmail,
                role = safeRole.wireValue
            )
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOwnPreferences(
        preferredCity: String? = null,
        preferredLanguage: String? = null,
        duroodCount: Long? = null,
        lastReadSurah: Long? = null,
        lastReadAyah: Long? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (preferredCity != null) updates["preferredCity"] = preferredCity.take(60)
            if (preferredLanguage != null && preferredLanguage in listOf("ur", "ar", "en")) {
                updates["preferredLanguage"] = preferredLanguage
            }
            if (duroodCount != null && duroodCount >= 0L) updates["duroodCount"] = duroodCount
            if (lastReadSurah != null && lastReadSurah in 1L..114L) updates["lastReadSurah"] = lastReadSurah
            if (lastReadAyah != null && lastReadAyah in 1L..286L) updates["lastReadAyah"] = lastReadAyah

            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin User Management ---

    fun observeAllUsers(uid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminSetUserBlocked(targetUserId: String, blocked: Boolean): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "blocked" to blocked,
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

    suspend fun adminUpdateUserRole(targetUserId: String, role: UserRole): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "role" to role.wireValue,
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

    suspend fun adminRegisterUser(
        displayName: String,
        email: String,
        role: UserRole
    ): Result<Unit> {
        val docId = "reg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "users/$docId"
        return try {
            requireUserId()
            val payload = mapOf(
                "userId" to docId,
                "displayName" to displayName.trim().take(80),
                "email" to email.trim().take(120),
                "role" to role.wireValue,
                "blocked" to false,
                "preferredCity" to "Karachi",
                "preferredLanguage" to "ur",
                "duroodCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 9 Library Sections ---

    fun observeSections(uid: String): Flow<List<LibrarySection>> = flow {
        val path = "library_sections"
        emitAll(
            db.collection("library_sections")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LibrarySection::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminSaveSection(section: LibrarySection): Result<Unit> {
        val path = "library_sections/${section.id}"
        return try {
            requireUserId()
            val docRef = db.collection("library_sections").document(section.id)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "orderIndex" to section.orderIndex,
                        "titleUrdu" to section.titleUrdu.trim().take(120),
                        "titleArabic" to section.titleArabic.trim().take(120),
                        "titleEnglish" to section.titleEnglish.trim().take(120),
                        "descriptionUrdu" to section.descriptionUrdu.trim().take(500),
                        "published" to section.published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "orderIndex" to section.orderIndex,
                        "titleUrdu" to section.titleUrdu.trim().take(120),
                        "titleArabic" to section.titleArabic.trim().take(120),
                        "titleEnglish" to section.titleEnglish.trim().take(120),
                        "descriptionUrdu" to section.descriptionUrdu.trim().take(500),
                        "published" to section.published,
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

    // --- Books (Upload PDF, Edit, Delete, Read Online, Download) ---

    fun observeBooks(uid: String): Flow<List<LibraryBook>> = flow {
        val path = "books"
        emitAll(
            db.collection("books")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LibraryBook::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminUploadOrCreateBook(
        context: Context,
        sectionId: String,
        titleUrdu: String,
        authorUrdu: String,
        descriptionUrdu: String,
        categoryTag: String,
        pdfUri: Uri?,
        pdfUrl: String?,
        coverUri: Uri?,
        rawPdfBytesOverride: ByteArray? = null
    ): Result<String> {
        val bookId = "book_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "books/$bookId"
        return try {
            requireUserId()
            val pdfBytes = withContext(Dispatchers.IO) {
                when {
                    rawPdfBytesOverride != null -> rawPdfBytesOverride
                    pdfUri != null -> context.contentResolver.openInputStream(pdfUri)?.use { it.readBytes() }
                    else -> null
                }
            }
            val coverBase64 = withContext(Dispatchers.IO) {
                coverUri?.let { compressCoverToBase64(context, it) }
            }

            val chunks: List<String> = if (pdfBytes != null && pdfBytes.isNotEmpty()) {
                val list = mutableListOf<String>()
                var offset = 0
                while (offset < pdfBytes.size) {
                    val end = minOf(offset + RAW_PDF_CHUNK_BYTES, pdfBytes.size)
                    val slice = pdfBytes.copyOfRange(offset, end)
                    list.add(Base64.encodeToString(slice, Base64.NO_WRAP))
                    offset = end
                }
                list
            } else {
                emptyList()
            }

            val payload = mutableMapOf<String, Any?>(
                "sectionId" to sectionId,
                "titleUrdu" to titleUrdu.trim().take(150),
                "authorUrdu" to authorUrdu.trim().ifBlank { "مؤلف جامعہ" }.take(120),
                "descriptionUrdu" to descriptionUrdu.trim().take(2000),
                "categoryTag" to categoryTag.trim().ifBlank { "درسی کتاب" }.take(80),
                "coverBase64" to coverBase64,
                "pdfUrl" to pdfUrl?.trim()?.takeIf { it.isNotBlank() }?.take(1000),
                "hasEmbeddedPdf" to chunks.isNotEmpty(),
                "chunkCount" to chunks.size.toLong(),
                "fileSizeBytes" to (pdfBytes?.size?.toLong() ?: 0L),
                "downloadCount" to 0L,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val bookRef = db.collection("books").document(bookId)
            bookRef.set(payload).await()

            chunks.forEachIndexed { idx, base64 ->
                val chunkPayload = mapOf(
                    "bookId" to bookId,
                    "chunkIndex" to idx.toLong(),
                    "dataBase64" to base64,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                bookRef.collection("chunks").document("chunk_$idx").set(chunkPayload).await()
            }

            // Broadcast notification entry for the newly uploaded book
            adminCreateAnnouncement(
                titleUrdu = "نئی کتاب شامل ہو گئی: ${titleUrdu.trim().take(80)}",
                messageUrdu = "کتب خانے میں '${titleUrdu.trim()}' (${authorUrdu.trim()}) اپ لوڈ کر دی گئی ہے۔ اب آپ اسے آن لائن پڑھ سکتے ہیں یا PDF ڈاؤن لوڈ کر سکتے ہیں۔",
                type = "book"
            )

            Result.success(bookId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateBookMetadata(
        bookId: String,
        sectionId: String,
        titleUrdu: String,
        authorUrdu: String,
        descriptionUrdu: String,
        categoryTag: String,
        pdfUrl: String?
    ): Result<Unit> {
        val path = "books/$bookId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "sectionId" to sectionId,
                "titleUrdu" to titleUrdu.trim().take(150),
                "authorUrdu" to authorUrdu.trim().take(120),
                "descriptionUrdu" to descriptionUrdu.trim().take(2000),
                "categoryTag" to categoryTag.trim().take(80),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!pdfUrl.isNullOrBlank()) {
                updates["pdfUrl"] = pdfUrl.trim().take(1000)
            }
            db.collection("books").document(bookId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteBook(bookId: String): Result<Unit> {
        val path = "books/$bookId"
        return try {
            requireUserId()
            val chunksSnap = db.collection("books").document(bookId).collection("chunks")
                .whereEqualTo("published", true).get().await()
            chunksSnap.documents.forEach { it.reference.delete().await() }
            db.collection("books").document(bookId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchOrAssembleBookPdf(
        context: Context,
        book: LibraryBook,
        incrementDownloadStat: Boolean
    ): Result<File> {
        return try {
            val booksDir = File(context.filesDir, "books").apply { mkdirs() }
            val targetFile = File(booksDir, "${book.id}.pdf")

            if (!targetFile.exists() || targetFile.length() == 0L) {
                val bytes: ByteArray? = if (book.hasEmbeddedPdf && book.chunkCount > 0L) {
                    val snap = db.collection("books").document(book.id).collection("chunks")
                        .whereEqualTo("published", true)
                        .get()
                        .await()
                    val chunks = snap.toObjects(BookChunk::class.java).sortedBy { it.chunkIndex }
                    val out = ByteArrayOutputStream()
                    chunks.forEach { chunk ->
                        out.write(Base64.decode(chunk.dataBase64, Base64.DEFAULT))
                    }
                    out.toByteArray()
                } else if (!book.pdfUrl.isNullOrBlank()) {
                    withContext(Dispatchers.IO) {
                        val client = OkHttpClient()
                        val req = Request.Builder().url(book.pdfUrl).build()
                        client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) error("HTTP ${resp.code}")
                            resp.body?.bytes()
                        }
                    }
                } else {
                    // Generate a clean offline curriculum summary PDF if no binary was attached
                    SeedCatalog.createSampleCurriculumPdfBytes(
                        titleUrdu = book.titleUrdu,
                        authorUrdu = book.authorUrdu,
                        sectionTitle = book.categoryTag,
                        summaryLines = listOf(book.descriptionUrdu)
                    )
                }

                if (bytes == null || bytes.isEmpty()) {
                    return Result.failure(IllegalStateException("PDF file data could not be loaded"))
                }
                withContext(Dispatchers.IO) {
                    targetFile.writeBytes(bytes)
                }
            }

            if (incrementDownloadStat) {
                incrementBookDownloadCount(book.id)
            }
            Result.success(targetFile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "books/${book.id}/chunks")
            Result.failure(e)
        }
    }

    private suspend fun incrementBookDownloadCount(bookId: String) {
        val path = "books/$bookId"
        try {
            db.collection("books").document(bookId).update(
                mapOf(
                    "downloadCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
        }
    }

    private fun compressCoverToBase64(context: Context, uri: Uri): String? {
        return try {
            val stream = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(stream)
            stream.close()
            if (bitmap == null) return null
            val maxDim = 420
            val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
            val scaled = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
                true
            )
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 72, out)
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    // --- Masnoon Duas ---

    fun observeDuas(uid: String): Flow<List<MasnoonDua>> = flow {
        val path = "duas"
        emitAll(
            db.collection("duas")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(MasnoonDua::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminSaveDua(dua: MasnoonDua): Result<Unit> {
        val docId = dua.id.ifBlank { "dua_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        val path = "duas/$docId"
        return try {
            requireUserId()
            val ref = db.collection("duas").document(docId)
            val exists = ref.get().await().exists()
            if (exists) {
                val updates = mutableMapOf<String, Any?>(
                    "titleUrdu" to dua.titleUrdu.trim().take(150),
                    "titleEnglish" to dua.titleEnglish?.trim()?.take(150),
                    "arabicText" to dua.arabicText.trim().take(2500),
                    "urduTranslation" to dua.urduTranslation.trim().take(2500),
                    "reference" to dua.reference.trim().take(300),
                    "methodUrdu" to dua.methodUrdu.trim().take(1000),
                    "category" to dua.category.trim().take(60),
                    "published" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                ref.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "titleUrdu" to dua.titleUrdu.trim().take(150),
                    "titleEnglish" to dua.titleEnglish?.trim()?.take(150),
                    "arabicText" to dua.arabicText.trim().take(2500),
                    "urduTranslation" to dua.urduTranslation.trim().take(2500),
                    "reference" to dua.reference.trim().take(300),
                    "methodUrdu" to dua.methodUrdu.trim().take(1000),
                    "category" to dua.category.trim().take(60),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
                adminCreateAnnouncement(
                    titleUrdu = "نئی مسنون دعا شامل کی گئی: ${dua.titleUrdu.trim()}",
                    messageUrdu = "${dua.titleUrdu.trim()} حوالہ و طریقہ کے ساتھ دعاؤں کے سیکشن میں شامل کر دی گئی ہے۔",
                    type = "dua"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteDua(duaId: String): Result<Unit> {
        val path = "duas/$duaId"
        return try {
            requireUserId()
            db.collection("duas").document(duaId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Tasbeeh Presets & User Logs ---

    fun observeTasbeehPresets(uid: String): Flow<List<TasbeehPreset>> = flow {
        val path = "tasbeeh_presets"
        emitAll(
            db.collection("tasbeeh_presets")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(TasbeehPreset::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminAddTasbeehPreset(preset: TasbeehPreset): Result<Unit> {
        val docId = preset.id.ifBlank { "tasbeeh_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        val path = "tasbeeh_presets/$docId"
        return try {
            requireUserId()
            db.collection("tasbeeh_presets").document(docId).set(
                mapOf(
                    "titleUrdu" to preset.titleUrdu.trim().take(120),
                    "arabicPhrase" to preset.arabicPhrase.trim().take(500),
                    "urduTranslation" to preset.urduTranslation.trim().take(500),
                    "defaultTarget" to preset.defaultTarget.coerceIn(1L, 100000L),
                    "category" to preset.category.trim().take(60),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    fun observeUserTasbeehLogs(uid: String): Flow<List<TasbeehLog>> = flow {
        val path = "users/$uid/tasbeeh_logs"
        emitAll(
            db.collection("users").document(uid).collection("tasbeeh_logs")
                .snapshots()
                .map { snap -> snap.toObjects(TasbeehLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun saveUserTasbeehProgress(
        tasbeehId: String,
        titleUrdu: String,
        arabicPhrase: String,
        count: Long,
        target: Long,
        totalAllTime: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = tasbeehId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val path = "users/$uid/tasbeeh_logs/$safeId"
        return try {
            val ref = db.collection("users").document(uid).collection("tasbeeh_logs").document(safeId)
            val exists = ref.get().await().exists()
            if (exists) {
                ref.update(
                    mapOf(
                        "count" to count.coerceIn(0L, 1_000_000L),
                        "target" to target.coerceIn(1L, 1_000_000L),
                        "totalAllTime" to totalAllTime.coerceIn(0L, 100_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "titleUrdu" to titleUrdu.take(120),
                        "arabicPhrase" to arabicPhrase.take(500),
                        "count" to count.coerceIn(0L, 1_000_000L),
                        "target" to target.coerceIn(1L, 1_000_000L),
                        "totalAllTime" to totalAllTime.coerceIn(0L, 100_000_000L),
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

    // --- Quran Bookmarks ---

    fun observeBookmarks(uid: String): Flow<List<QuranBookmark>> = flow {
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuranBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun addQuranBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameArabic: String,
        surahNameUrdu: String,
        ayahText: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = "bm_${surahNumber}_$ayahNumber"
        val path = "users/$uid/bookmarks/$docId"
        return try {
            db.collection("users").document(uid).collection("bookmarks").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "surahNumber" to surahNumber.toLong(),
                    "ayahNumber" to ayahNumber.toLong(),
                    "surahNameArabic" to surahNameArabic.take(100),
                    "surahNameUrdu" to surahNameUrdu.take(100),
                    "ayahText" to ayahText.take(2000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun removeQuranBookmark(bookmarkId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/bookmarks/$bookmarkId"
        return try {
            db.collection("users").document(uid).collection("bookmarks").document(bookmarkId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Islamic Articles & Announcements & Home Config ---

    fun observeArticles(uid: String): Flow<List<IslamicArticle>> = flow {
        val path = "articles"
        emitAll(
            db.collection("articles")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(IslamicArticle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminCreateArticle(article: IslamicArticle): Result<Unit> {
        val docId = article.id.ifBlank { "art_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        val path = "articles/$docId"
        return try {
            requireUserId()
            db.collection("articles").document(docId).set(
                mapOf(
                    "titleUrdu" to article.titleUrdu.trim().take(200),
                    "summaryUrdu" to article.summaryUrdu.trim().take(500),
                    "bodyUrdu" to article.bodyUrdu.trim().take(20000),
                    "authorName" to article.authorName.trim().ifBlank { "ادارہ جامعہ" }.take(120),
                    "category" to article.category.trim().take(60),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            adminCreateAnnouncement(
                titleUrdu = "نیا اسلامی مضمون: ${article.titleUrdu.trim().take(80)}",
                messageUrdu = article.summaryUrdu.trim().take(300),
                type = "article"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteArticle(articleId: String): Result<Unit> {
        val path = "articles/$articleId"
        return try {
            requireUserId()
            db.collection("articles").document(articleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAnnouncements(uid: String): Flow<List<Announcement>> = flow {
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminCreateAnnouncement(
        titleUrdu: String,
        messageUrdu: String,
        type: String
    ): Result<Unit> {
        val docId = "ann_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "announcements/$docId"
        val safeType = if (type in listOf("book", "dua", "article", "prayer", "general")) type else "general"
        return try {
            requireUserId()
            db.collection("announcements").document(docId).set(
                mapOf(
                    "titleUrdu" to titleUrdu.trim().take(150),
                    "messageUrdu" to messageUrdu.trim().take(1500),
                    "type" to safeType,
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun adminDeleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeHomeConfig(uid: String): Flow<HomeConfig> = flow {
        val path = "app_settings/home_config"
        emitAll(
            db.collection("app_settings")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(HomeConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull() ?: HomeConfig()
                }
                .catch { error -> handleFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun adminSaveHomeConfig(config: HomeConfig): Result<Unit> {
        val path = "app_settings/home_config"
        return try {
            requireUserId()
            val ref = db.collection("app_settings").document("home_config")
            val exists = ref.get().await().exists()
            if (exists) {
                ref.update(
                    mapOf(
                        "bannerTitleUrdu" to config.bannerTitleUrdu.trim().take(150),
                        "bannerSubtitleUrdu" to config.bannerSubtitleUrdu.trim().take(300),
                        "featuredNoticeUrdu" to config.featuredNoticeUrdu.trim().take(500),
                        "ramadanModeEnabled" to config.ramadanModeEnabled,
                        "fridayReminderEnabled" to config.fridayReminderEnabled,
                        "defaultCity" to config.defaultCity.trim().take(60),
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "bannerTitleUrdu" to config.bannerTitleUrdu.trim().take(150),
                        "bannerSubtitleUrdu" to config.bannerSubtitleUrdu.trim().take(300),
                        "featuredNoticeUrdu" to config.featuredNoticeUrdu.trim().take(500),
                        "ramadanModeEnabled" to config.ramadanModeEnabled,
                        "fridayReminderEnabled" to config.fridayReminderEnabled,
                        "defaultCity" to config.defaultCity.trim().take(60),
                        "published" to true,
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

    // --- Admin Secondary Passcode Security ---

    suspend fun getAdminSecurityConfig(): AdminSecurityConfig? {
        return try {
            db.collection("admin_security").document("config").get().await()
                .toObject(AdminSecurityConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admin_security/config")
            null
        }
    }

    suspend fun saveAdminPasscode(passcode: String): Result<Unit> {
        if (passcode.length < 6) {
            return Result.failure(IllegalArgumentException("پاس ورڈ کم از کم 6 حروف یا ہندسوں کا ہونا چاہیے"))
        }
        val path = "admin_security/config"
        return try {
            requireUserId()
            val saltBytes = ByteArray(16)
            SecureRandom().nextBytes(saltBytes)
            val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
            val hash = sha256Hex("$saltHex:$passcode")
            val ref = db.collection("admin_security").document("config")
            val exists = ref.get().await().exists()
            if (exists) {
                ref.update(
                    mapOf(
                        "pinHash" to hash,
                        "salt" to saltHex,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "pinHash" to hash,
                        "salt" to saltHex,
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

    fun verifyPasscode(passcode: String, config: AdminSecurityConfig): Boolean {
        val candidate = sha256Hex("${config.salt}:$passcode")
        return MessageDigest.isEqual(candidate.toByteArray(), config.pinHash.toByteArray())
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    // --- Initial Admin Seeding (9 sections + starter real PDFs + Duas + Tasbeeh + Articles + Config) ---

    suspend fun seedInitialLibraryIfAdmin(context: Context): Result<Unit> {
        if (!isBootstrapAdminEmail()) return Result.success(Unit)
        return try {
            val existingSections = db.collection("library_sections")
                .whereEqualTo("published", true).limit(1).get().await()
            if (!existingSections.isEmpty) return Result.success(Unit)

            SeedCatalog.defaultSections.forEach { adminSaveSection(it) }

            val starterBooks = listOf(
                Triple("section_1", "میزان الصرف و منشعب (مکمل خلاصہ)", "ملا سراج الدین رحمۃ اللہ علیہ"),
                Triple("section_2", "نحو میر و شرح مائۃ عامل", "میر سید شریف جرجانی"),
                Triple("section_3", "نور الایضاح — کتاب الطہارۃ والصلاۃ", "امام حسن بن عمار شرنبلالی"),
                Triple("section_4", "نور الانوار فی شرح المنار", "ملا جیون رحمۃ اللہ علیہ"),
                Triple("section_5", "الہدایہ — کتاب البیوع والنکاح", "برہان الدین مرغینانی"),
                Triple("section_6", "مشکوٰۃ المصابیح — کتاب الایمان والعلم", "خطیب تبریزی رحمۃ اللہ علیہ"),
                Triple("section_7", "شرح معانی الآثار (مقدمہ)", "امام ابو جعفر طحاوی"),
                Triple("section_8", "صحیح البخاری — کتاب بدء الوحی", "امام محمد بن اسماعیل بخاری"),
                Triple("section_9", "امتحانی نوٹس و حل شدہ سوالات", "اساتذہ کرام جامعہ")
            )
            starterBooks.forEach { (sectionId, title, author) ->
                val pdfBytes = SeedCatalog.createSampleCurriculumPdfBytes(
                    titleUrdu = title,
                    authorUrdu = author,
                    sectionTitle = SeedCatalog.defaultSections.first { it.id == sectionId }.titleUrdu,
                    summaryLines = listOf(
                        "کتاب: $title",
                        "مصنف / شارح: $author",
                        "یہ درسی کتاب جامعہ اسلامی ڈیجیٹل لائبریری کے مستند نصاب کا حصہ ہے۔",
                        "طلبہ کرام اسے آن لائن پڑھ سکتے ہیں یا PDF فارمیٹ میں ڈاؤن لوڈ کر سکتے ہیں۔"
                    )
                )
                adminUploadOrCreateBook(
                    context = context,
                    sectionId = sectionId,
                    titleUrdu = title,
                    authorUrdu = author,
                    descriptionUrdu = "درسِ نظامی نصاب کی مستند درسی کتاب برائے مطالعہ طلبہ",
                    categoryTag = "درسِ نظامی",
                    pdfUri = null,
                    pdfUrl = null,
                    coverUri = null,
                    rawPdfBytesOverride = pdfBytes
                )
            }

            SeedCatalog.defaultDuas.forEach { adminSaveDua(it) }
            SeedCatalog.defaultTasbeehPresets.forEach { adminAddTasbeehPreset(it) }
            SeedCatalog.defaultArticles.forEach { adminCreateArticle(it) }
            SeedCatalog.defaultAnnouncements.forEach { ann ->
                adminCreateAnnouncement(ann.titleUrdu, ann.messageUrdu, ann.type)
            }
            adminSaveHomeConfig(HomeConfig())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            Result.failure(e)
        }
    }

    // --- Backup Export ---

    suspend fun exportFullBackupJson(
        context: Context,
        sections: List<LibrarySection>,
        books: List<LibraryBook>,
        duas: List<MasnoonDua>,
        presets: List<TasbeehPreset>,
        articles: List<IslamicArticle>,
        announcements: List<Announcement>,
        homeConfig: HomeConfig
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject().apply {
                put("app", "Jamia Islamic Digital Library")
                put("exportedAtMillis", System.currentTimeMillis())
                put("sections", JSONArray().apply {
                    sections.forEach { s ->
                        put(JSONObject().apply {
                            put("id", s.id)
                            put("orderIndex", s.orderIndex)
                            put("titleUrdu", s.titleUrdu)
                            put("titleArabic", s.titleArabic)
                            put("titleEnglish", s.titleEnglish)
                            put("descriptionUrdu", s.descriptionUrdu)
                        })
                    }
                })
                put("books", JSONArray().apply {
                    books.forEach { b ->
                        put(JSONObject().apply {
                            put("id", b.id)
                            put("sectionId", b.sectionId)
                            put("titleUrdu", b.titleUrdu)
                            put("authorUrdu", b.authorUrdu)
                            put("descriptionUrdu", b.descriptionUrdu)
                            put("categoryTag", b.categoryTag)
                            put("downloadCount", b.downloadCount)
                            put("pdfUrl", b.pdfUrl)
                        })
                    }
                })
                put("duas", JSONArray().apply {
                    duas.forEach { d ->
                        put(JSONObject().apply {
                            put("id", d.id)
                            put("titleUrdu", d.titleUrdu)
                            put("arabicText", d.arabicText)
                            put("urduTranslation", d.urduTranslation)
                            put("reference", d.reference)
                            put("methodUrdu", d.methodUrdu)
                        })
                    }
                })
                put("tasbeehPresets", JSONArray().apply {
                    presets.forEach { t ->
                        put(JSONObject().apply {
                            put("id", t.id)
                            put("titleUrdu", t.titleUrdu)
                            put("arabicPhrase", t.arabicPhrase)
                            put("defaultTarget", t.defaultTarget)
                        })
                    }
                })
                put("articles", JSONArray().apply {
                    articles.forEach { a ->
                        put(JSONObject().apply {
                            put("id", a.id)
                            put("titleUrdu", a.titleUrdu)
                            put("authorName", a.authorName)
                            put("summaryUrdu", a.summaryUrdu)
                        })
                    }
                })
                put("announcements", JSONArray().apply {
                    announcements.forEach { an ->
                        put(JSONObject().apply {
                            put("id", an.id)
                            put("titleUrdu", an.titleUrdu)
                            put("messageUrdu", an.messageUrdu)
                            put("type", an.type)
                        })
                    }
                })
                put("homeConfig", JSONObject().apply {
                    put("bannerTitleUrdu", homeConfig.bannerTitleUrdu)
                    put("bannerSubtitleUrdu", homeConfig.bannerSubtitleUrdu)
                    put("featuredNoticeUrdu", homeConfig.featuredNoticeUrdu)
                    put("defaultCity", homeConfig.defaultCity)
                })
            }
            val dir = File(context.filesDir, "backups").apply { mkdirs() }
            val outFile = File(dir, "jamia_library_backup_${System.currentTimeMillis()}.json")
            outFile.writeText(root.toString(2))
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }
}
