package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class UserRole(val wireValue: String) {
    SUPER_ADMIN("super_admin"),
    STUDENT("student"),
    GENERAL("general");

    companion object {
        fun fromWire(value: String?): UserRole =
            entries.firstOrNull { it.wireValue == value } ?: GENERAL
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = UserRole.GENERAL.wireValue,
    val blocked: Boolean = false,
    val preferredCity: String = "Karachi",
    val preferredLanguage: String = "ur",
    val duroodCount: Long = 0L,
    val lastReadSurah: Long = 1L,
    val lastReadAyah: Long = 1L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val userRole: UserRole get() = UserRole.fromWire(role)
}

@Keep
@IgnoreExtraProperties
data class LibrarySection(
    @DocumentId val id: String = "",
    val orderIndex: Long = 1L,
    val titleUrdu: String = "",
    val titleArabic: String = "",
    val titleEnglish: String = "",
    val descriptionUrdu: String = "",
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LibraryBook(
    @DocumentId val id: String = "",
    val sectionId: String = "",
    val titleUrdu: String = "",
    val authorUrdu: String = "",
    val descriptionUrdu: String = "",
    val categoryTag: String = "",
    val coverBase64: String? = null,
    val pdfUrl: String? = null,
    val hasEmbeddedPdf: Boolean = false,
    val chunkCount: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val downloadCount: Long = 0L,
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookChunk(
    @DocumentId val id: String = "",
    val bookId: String = "",
    val chunkIndex: Long = 0L,
    val dataBase64: String = "",
    val published: Boolean = true,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MasnoonDua(
    @DocumentId val id: String = "",
    val titleUrdu: String = "",
    val titleEnglish: String? = null,
    val arabicText: String = "",
    val urduTranslation: String = "",
    val reference: String = "",
    val methodUrdu: String = "",
    val category: String = "روزمرہ",
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TasbeehPreset(
    @DocumentId val id: String = "",
    val titleUrdu: String = "",
    val arabicPhrase: String = "",
    val urduTranslation: String = "",
    val defaultTarget: Long = 33L,
    val category: String = "تسبیحات",
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TasbeehLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val titleUrdu: String = "",
    val arabicPhrase: String = "",
    val count: Long = 0L,
    val target: Long = 33L,
    val totalAllTime: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IslamicArticle(
    @DocumentId val id: String = "",
    val titleUrdu: String = "",
    val summaryUrdu: String = "",
    val bodyUrdu: String = "",
    val authorName: String = "",
    val category: String = "قرآن و سنت",
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val titleUrdu: String = "",
    val messageUrdu: String = "",
    val type: String = "general",
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomeConfig(
    @DocumentId val id: String = "",
    val bannerTitleUrdu: String = "جامعہ اسلامی ڈیجیٹل لائبریری",
    val bannerSubtitleUrdu: String = "قرآن و سنت، درسِ نظامی کتب اور مسنون دعاؤں کا جامع مرکز",
    val featuredNoticeUrdu: String = "خوش آمدید! دعوتِ اسلامی کے مستند اوقاتِ نماز اور کنزالایمان مع تلاوت سے استفادہ کریں۔",
    val ramadanModeEnabled: Boolean = true,
    val fridayReminderEnabled: Boolean = true,
    val defaultCity: String = "Karachi",
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuranBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surahNumber: Long = 1L,
    val ayahNumber: Long = 1L,
    val surahNameArabic: String = "",
    val surahNameUrdu: String = "",
    val ayahText: String = "",
    val note: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSecurityConfig(
    @DocumentId val id: String = "",
    val pinHash: String = "",
    val salt: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
