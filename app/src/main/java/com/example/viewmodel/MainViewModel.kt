package com.example.viewmodel

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.UserLocalPrefs
import com.example.data.model.AdminSecurityConfig
import com.example.data.model.Announcement
import com.example.data.model.DawatEIslamiCities
import com.example.data.model.HomeConfig
import com.example.data.model.IslamicArticle
import com.example.data.model.LibraryBook
import com.example.data.model.LibrarySection
import com.example.data.model.MasnoonDua
import com.example.data.model.MonthlyPrayerEntry
import com.example.data.model.PrayerTimesDay
import com.example.data.model.QuranAyah
import com.example.data.model.QuranBookmark
import com.example.data.model.SeedCatalog
import com.example.data.model.TasbeehLog
import com.example.data.model.TasbeehPreset
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.LibraryRepository
import com.example.data.repository.PrayerRepository
import com.example.data.repository.QuranRepository
import com.example.localization.AppLanguage
import com.example.notifications.NotificationHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MainViewModel(
    private val appContext: Context,
    private val currentUserId: String,
    private val libraryRepo: LibraryRepository,
    private val prayerRepo: PrayerRepository,
    private val quranRepo: QuranRepository,
    private val prefs: AppPreferences
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    val isBootstrapAdmin: Boolean = libraryRepo.isBootstrapAdminEmail()

    val localPrefs: StateFlow<UserLocalPrefs> = prefs.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserLocalPrefs())

    val userProfile: StateFlow<UiState<UserProfile?>> = libraryRepo.observeUserProfile(currentUserId)
        .toUiState("Profile")

    val sections: StateFlow<UiState<List<LibrarySection>>> = libraryRepo.observeSections(currentUserId)
        .map { list -> if (list.isEmpty()) SeedCatalog.defaultSections else list }
        .toUiState("Sections")

    val books: StateFlow<UiState<List<LibraryBook>>> = libraryRepo.observeBooks(currentUserId)
        .toUiState("Books")

    val duas: StateFlow<UiState<List<MasnoonDua>>> = libraryRepo.observeDuas(currentUserId)
        .map { list -> if (list.isEmpty()) SeedCatalog.defaultDuas else list }
        .toUiState("Duas")

    val tasbeehPresets: StateFlow<UiState<List<TasbeehPreset>>> = libraryRepo.observeTasbeehPresets(currentUserId)
        .map { list -> if (list.isEmpty()) SeedCatalog.defaultTasbeehPresets else list }
        .toUiState("TasbeehPresets")

    val tasbeehLogs: StateFlow<UiState<List<TasbeehLog>>> = libraryRepo.observeUserTasbeehLogs(currentUserId)
        .toUiState("TasbeehLogs")

    val articles: StateFlow<UiState<List<IslamicArticle>>> = libraryRepo.observeArticles(currentUserId)
        .map { list -> if (list.isEmpty()) SeedCatalog.defaultArticles else list }
        .toUiState("Articles")

    val announcements: StateFlow<UiState<List<Announcement>>> = libraryRepo.observeAnnouncements(currentUserId)
        .map { list -> if (list.isEmpty()) SeedCatalog.defaultAnnouncements else list }
        .toUiState("Announcements")

    val homeConfig: StateFlow<UiState<HomeConfig>> = libraryRepo.observeHomeConfig(currentUserId)
        .toUiState("HomeConfig")

    val bookmarks: StateFlow<UiState<List<QuranBookmark>>> = libraryRepo.observeBookmarks(currentUserId)
        .toUiState("Bookmarks")

    val allUsers: StateFlow<UiState<List<UserProfile>>> = if (isBootstrapAdmin) {
        libraryRepo.observeAllUsers(currentUserId).toUiState("Users")
    } else {
        MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList())).asStateFlow()
    }

    // Prayer state
    private val _prayerDay = MutableStateFlow<UiState<PrayerTimesDay>>(UiState.Loading)
    val prayerDay: StateFlow<UiState<PrayerTimesDay>> = _prayerDay.asStateFlow()

    private val _monthlyTimetable = MutableStateFlow<UiState<List<MonthlyPrayerEntry>>>(UiState.Loading)
    val monthlyTimetable: StateFlow<UiState<List<MonthlyPrayerEntry>>> = _monthlyTimetable.asStateFlow()

    // Quran state
    private val _selectedSurahNumber = MutableStateFlow(1)
    val selectedSurahNumber: StateFlow<Int> = _selectedSurahNumber.asStateFlow()

    private val _surahAyahs = MutableStateFlow<UiState<List<QuranAyah>>>(UiState.Loading)
    val surahAyahs: StateFlow<UiState<List<QuranAyah>>> = _surahAyahs.asStateFlow()

    private val _playingAyahNumber = MutableStateFlow<Int?>(null)
    val playingAyahNumber: StateFlow<Int?> = _playingAyahNumber.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    // PDF reader state
    private val _activePdfFile = MutableStateFlow<Pair<LibraryBook, File>?>(null)
    val activePdfFile: StateFlow<Pair<LibraryBook, File>?> = _activePdfFile.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // Admin Security PIN state
    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _adminSecurityConfig = MutableStateFlow<AdminSecurityConfig?>(null)
    val adminSecurityConfig: StateFlow<AdminSecurityConfig?> = _adminSecurityConfig.asStateFlow()

    init {
        refreshPrayerTimes("Karachi")
        loadSurah(1)
        if (isBootstrapAdmin) {
            viewModelScope.launch {
                libraryRepo.seedInitialLibraryIfAdmin(appContext)
                _adminSecurityConfig.value = libraryRepo.getAdminSecurityConfig()
            }
        }
    }

    fun registerProfile(displayName: String, role: UserRole) {
        viewModelScope.launch {
            _isBusy.value = true
            val p = localPrefs.value
            val res = libraryRepo.registerCurrentUserProfile(
                displayName = displayName,
                selectedRole = role,
                city = p.selectedCity,
                languageCode = p.language.code
            )
            _isBusy.value = false
            res.onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "رجسٹریشن میں خرابی") }
        }
    }

    // --- Language, City, Theme & Preferences ---

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefs.setLanguage(lang)
            libraryRepo.updateOwnPreferences(preferredLanguage = lang.code)
        }
    }

    fun setCity(cityApiName: String) {
        viewModelScope.launch {
            prefs.setCity(cityApiName)
            libraryRepo.updateOwnPreferences(preferredCity = cityApiName)
            refreshPrayerTimes(cityApiName)
        }
    }

    fun setPrayerNotifications(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setPrayerNotifications(enabled)
            val current = (_prayerDay.value as? UiState.Success)?.data
            if (current != null) {
                NotificationHelper.scheduleDailyPrayers(appContext, current, enabled)
            }
        }
    }

    fun setAdhanAlert(enabled: Boolean) {
        viewModelScope.launch { prefs.setAdhanAlert(enabled) }
    }

    fun setDarkMode(dark: Boolean?) {
        viewModelScope.launch { prefs.setDarkMode(dark) }
    }

    fun incrementDurood(step: Long = 1L) {
        viewModelScope.launch {
            val next = localPrefs.value.duroodCount + step
            prefs.setDuroodCount(next)
            libraryRepo.updateOwnPreferences(duroodCount = next)
        }
    }

    fun resetDurood() {
        viewModelScope.launch {
            prefs.setDuroodCount(0L)
            libraryRepo.updateOwnPreferences(duroodCount = 0L)
        }
    }

    // --- Prayer Times ---

    fun refreshPrayerTimes(cityApiName: String) {
        viewModelScope.launch {
            _prayerDay.value = UiState.Loading
            val city = DawatEIslamiCities.findByApiCity(cityApiName)
            try {
                val day = prayerRepo.getTodayPrayerTimes(city)
                _prayerDay.value = UiState.Success(day)
                if (localPrefs.value.prayerNotificationsEnabled) {
                    NotificationHelper.scheduleDailyPrayers(appContext, day, true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _prayerDay.value = UiState.Error(e.localizedMessage ?: "اوقاتِ نماز لوڈ نہیں ہو سکے")
            }

            // Load monthly timetable in parallel
            val cal = Calendar.getInstance()
            try {
                val month = prayerRepo.getMonthlyTimetable(
                    city,
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1
                )
                _monthlyTimetable.value = UiState.Success(month)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _monthlyTimetable.value = UiState.Error(e.localizedMessage ?: "ماہانہ ٹائم ٹیبل دستیاب نہیں")
            }
        }
    }

    // --- Quran Majeed & Audio ---

    fun loadSurah(surahNumber: Int) {
        _selectedSurahNumber.value = surahNumber
        stopAudio()
        viewModelScope.launch {
            _surahAyahs.value = UiState.Loading
            val res = quranRepo.getSurahAyahs(surahNumber)
            res.onSuccess { ayahs ->
                _surahAyahs.value = UiState.Success(ayahs)
            }.onFailure { err ->
                _surahAyahs.value = UiState.Error(err.localizedMessage ?: "قرآن پاک لوڈ کرنے میں مسئلہ آیا")
            }
        }
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            prefs.setLastRead(surahNumber, ayahNumber)
            libraryRepo.updateOwnPreferences(
                lastReadSurah = surahNumber.toLong(),
                lastReadAyah = ayahNumber.toLong()
            )
            _toastEvents.tryEmit("آخری پڑھی ہوئی آیت محفوظ ہو گئی (سورہ $surahNumber، آیت $ayahNumber)")
        }
    }

    fun addBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameArabic: String,
        surahNameUrdu: String,
        ayahText: String
    ) {
        viewModelScope.launch {
            val res = libraryRepo.addQuranBookmark(
                surahNumber, ayahNumber, surahNameArabic, surahNameUrdu, ayahText
            )
            res.onSuccess { _toastEvents.tryEmit("آیت بک مارک میں محفوظ ہو گئی") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "بک مارک محفوظ نہ ہو سکا") }
        }
    }

    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch {
            libraryRepo.removeQuranBookmark(bookmarkId)
        }
    }

    fun toggleAyahAudio(ayah: QuranAyah) {
        val url = ayah.audioUrl
        if (url.isNullOrBlank()) {
            _toastEvents.tryEmit("اس آیت کی آڈیو دستیاب نہیں")
            return
        }
        if (_playingAyahNumber.value == ayah.numberInSurah) {
            stopAudio()
            return
        }
        stopAudio()
        try {
            _playingAyahNumber.value = ayah.numberInSurah
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { it.start() }
                setOnCompletionListener {
                    val nextAyah = (_surahAyahs.value as? UiState.Success)?.data
                        ?.firstOrNull { it.numberInSurah == ayah.numberInSurah + 1 }
                    if (nextAyah != null) {
                        toggleAyahAudio(nextAyah)
                    } else {
                        _playingAyahNumber.value = null
                    }
                }
                setOnErrorListener { _, _, _ ->
                    _playingAyahNumber.value = null
                    _toastEvents.tryEmit("تلاوت چلانے میں خرابی — انٹرنیٹ چیک کریں")
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e("MainVM", "Audio playback error", e)
            _playingAyahNumber.value = null
            _toastEvents.tryEmit("آڈیو پلے نہ ہو سکی")
        }
    }

    fun stopAudio() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        _playingAyahNumber.value = null
    }

    // --- Books (Read Online & Download) ---

    fun openBookOnline(book: LibraryBook) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = libraryRepo.fetchOrAssembleBookPdf(appContext, book, incrementDownloadStat = false)
            _isBusy.value = false
            res.onSuccess { file -> _activePdfFile.value = book to file }
                .onFailure { _toastEvents.tryEmit("کتاب لوڈ نہیں ہو سکی: ${it.localizedMessage}") }
        }
    }

    fun downloadBook(book: LibraryBook, onReadyToShare: (File) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = libraryRepo.fetchOrAssembleBookPdf(appContext, book, incrementDownloadStat = true)
            _isBusy.value = false
            res.onSuccess { file ->
                _toastEvents.tryEmit("کتاب '${book.titleUrdu}' ڈاؤن لوڈ ہو گئی!")
                onReadyToShare(file)
            }.onFailure {
                _toastEvents.tryEmit("ڈاؤن لوڈ ناکام: ${it.localizedMessage}")
            }
        }
    }

    fun closePdfReader() {
        _activePdfFile.value = null
    }

    // --- Tasbeeh ---

    fun saveTasbeehProgress(
        tasbeehId: String,
        titleUrdu: String,
        arabicPhrase: String,
        count: Long,
        target: Long,
        totalAllTime: Long
    ) {
        viewModelScope.launch {
            libraryRepo.saveUserTasbeehProgress(tasbeehId, titleUrdu, arabicPhrase, count, target, totalAllTime)
        }
    }

    // --- Super Admin Actions ---

    fun unlockAdminWithPasscode(passcode: String): Boolean {
        val cfg = _adminSecurityConfig.value ?: return false
        val ok = libraryRepo.verifyPasscode(passcode, cfg)
        if (ok) {
            _adminUnlocked.value = true
        } else {
            _toastEvents.tryEmit("غلط ایڈمن پاس ورڈ!")
        }
        return ok
    }

    fun setupOrChangeAdminPasscode(passcode: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = libraryRepo.saveAdminPasscode(passcode)
            _adminSecurityConfig.value = libraryRepo.getAdminSecurityConfig()
            _isBusy.value = false
            res.onSuccess {
                _adminUnlocked.value = true
                _toastEvents.tryEmit("ایڈمن سکیورٹی پاس ورڈ محفوظ ہو گیا")
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "پاس ورڈ محفوظ نہ ہو سکا")
            }
        }
    }

    fun adminSaveSection(section: LibrarySection) {
        viewModelScope.launch {
            val res = libraryRepo.adminSaveSection(section)
            res.onSuccess { _toastEvents.tryEmit("سیکشن اپ ڈیٹ ہو گیا") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "خرابی") }
        }
    }

    fun adminUploadBook(
        sectionId: String,
        titleUrdu: String,
        authorUrdu: String,
        descriptionUrdu: String,
        categoryTag: String,
        pdfUri: Uri?,
        pdfUrl: String?,
        coverUri: Uri?
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = libraryRepo.adminUploadOrCreateBook(
                context = appContext,
                sectionId = sectionId,
                titleUrdu = titleUrdu,
                authorUrdu = authorUrdu,
                descriptionUrdu = descriptionUrdu,
                categoryTag = categoryTag,
                pdfUri = pdfUri,
                pdfUrl = pdfUrl,
                coverUri = coverUri
            )
            _isBusy.value = false
            res.onSuccess {
                NotificationHelper.showNotification(
                    appContext,
                    NotificationHelper.CHANNEL_UPDATES,
                    titleUrdu.hashCode(),
                    "نئی کتاب اپ لوڈ ہو گئی",
                    "$titleUrdu کتب خانے میں شامل کر دی گئی ہے۔"
                )
                _toastEvents.tryEmit("کتاب کامیابی سے اپ لوڈ ہو گئی!")
            }.onFailure {
                _toastEvents.tryEmit("کتاب اپ لوڈ نہ ہو سکی: ${it.localizedMessage}")
            }
        }
    }

    fun adminUpdateBook(
        bookId: String,
        sectionId: String,
        titleUrdu: String,
        authorUrdu: String,
        descriptionUrdu: String,
        categoryTag: String,
        pdfUrl: String?
    ) {
        viewModelScope.launch {
            val res = libraryRepo.adminUpdateBookMetadata(
                bookId, sectionId, titleUrdu, authorUrdu, descriptionUrdu, categoryTag, pdfUrl
            )
            res.onSuccess { _toastEvents.tryEmit("کتاب کی تفصیلات اپ ڈیٹ ہو گئیں") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "ترمیم میں خرابی") }
        }
    }

    fun adminDeleteBook(bookId: String) {
        viewModelScope.launch {
            val res = libraryRepo.adminDeleteBook(bookId)
            res.onSuccess { _toastEvents.tryEmit("کتاب حذف کر دی گئی") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "حذف کرنے میں خرابی") }
        }
    }

    fun adminSaveDua(dua: MasnoonDua) {
        viewModelScope.launch {
            val res = libraryRepo.adminSaveDua(dua)
            res.onSuccess {
                NotificationHelper.showNotification(
                    appContext,
                    NotificationHelper.CHANNEL_UPDATES,
                    dua.titleUrdu.hashCode(),
                    "نئی دعا شامل کی گئی",
                    dua.titleUrdu
                )
                _toastEvents.tryEmit("دعا محفوظ ہو گئی")
            }.onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "خرابی") }
        }
    }

    fun adminDeleteDua(duaId: String) {
        viewModelScope.launch {
            libraryRepo.adminDeleteDua(duaId)
            _toastEvents.tryEmit("دعا حذف ہو گئی")
        }
    }

    fun adminAddTasbeeh(preset: TasbeehPreset) {
        viewModelScope.launch {
            libraryRepo.adminAddTasbeehPreset(preset)
            _toastEvents.tryEmit("نئی تسبیح شامل ہو گئی")
        }
    }

    fun adminAddArticle(article: IslamicArticle) {
        viewModelScope.launch {
            libraryRepo.adminCreateArticle(article)
            NotificationHelper.showNotification(
                appContext,
                NotificationHelper.CHANNEL_UPDATES,
                article.titleUrdu.hashCode(),
                "نیا اسلامی مضمون",
                article.titleUrdu
            )
            _toastEvents.tryEmit("اسلامی مضمون شائع ہو گیا")
        }
    }

    fun adminDeleteArticle(articleId: String) {
        viewModelScope.launch {
            libraryRepo.adminDeleteArticle(articleId)
            _toastEvents.tryEmit("مضمون حذف ہو گیا")
        }
    }

    fun adminSendAnnouncement(title: String, message: String, type: String) {
        viewModelScope.launch {
            val res = libraryRepo.adminCreateAnnouncement(title, message, type)
            res.onSuccess {
                NotificationHelper.showNotification(
                    appContext,
                    NotificationHelper.CHANNEL_UPDATES,
                    title.hashCode(),
                    title,
                    message
                )
                _toastEvents.tryEmit("اعلان و نوٹیفکیشن ارسال ہو گیا")
            }.onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "خرابی")
            }
        }
    }

    fun adminDeleteAnnouncement(id: String) {
        viewModelScope.launch {
            libraryRepo.adminDeleteAnnouncement(id)
        }
    }

    fun adminSaveHomeConfig(config: HomeConfig) {
        viewModelScope.launch {
            val res = libraryRepo.adminSaveHomeConfig(config)
            res.onSuccess { _toastEvents.tryEmit("ہوم پیج اور ایپ سیٹنگز محفوظ ہو گئیں") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "خرابی") }
        }
    }

    fun adminToggleUserBlock(targetUid: String, blocked: Boolean) {
        viewModelScope.launch {
            val res = libraryRepo.adminSetUserBlocked(targetUid, blocked)
            res.onSuccess {
                _toastEvents.tryEmit(if (blocked) "صارف بلاک کر دیا گیا" else "صارف ان بلاک کر دیا گیا")
            }.onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "خرابی") }
        }
    }

    fun adminChangeUserRole(targetUid: String, role: UserRole) {
        viewModelScope.launch {
            libraryRepo.adminUpdateUserRole(targetUid, role)
            _toastEvents.tryEmit("صارف کا کردار تبدیل کر دیا گیا")
        }
    }

    fun adminRegisterUser(name: String, email: String, role: UserRole) {
        viewModelScope.launch {
            val res = libraryRepo.adminRegisterUser(name, email, role)
            res.onSuccess { _toastEvents.tryEmit("نیا صارف رجسٹر ہو گیا") }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "رجسٹریشن میں خرابی") }
        }
    }

    fun adminExportBackup(onBackupReady: (File) -> Unit) {
        viewModelScope.launch {
            val s = (sections.value as? UiState.Success)?.data ?: emptyList()
            val b = (books.value as? UiState.Success)?.data ?: emptyList()
            val d = (duas.value as? UiState.Success)?.data ?: emptyList()
            val t = (tasbeehPresets.value as? UiState.Success)?.data ?: emptyList()
            val a = (articles.value as? UiState.Success)?.data ?: emptyList()
            val an = (announcements.value as? UiState.Success)?.data ?: emptyList()
            val hc = (homeConfig.value as? UiState.Success)?.data ?: HomeConfig()
            val res = libraryRepo.exportFullBackupJson(appContext, s, b, d, t, a, an, hc)
            res.onSuccess { file ->
                _toastEvents.tryEmit("مکمل ڈیٹا بیک اپ تیار ہے!")
                onBackupReady(file)
            }.onFailure {
                _toastEvents.tryEmit("بیک اپ میں خرابی: ${it.localizedMessage}")
            }
        }
    }

    fun sendTestPrayerNotification() {
        val day = (_prayerDay.value as? UiState.Success)?.data
        NotificationHelper.showNotification(
            appContext,
            NotificationHelper.CHANNEL_PRAYER,
            999,
            "اذان و نماز یاد دہانی",
            if (day != null) "${day.city.urduName} — فجر ${day.fajr}، ظہر ${day.dhuhr}، عصر ${day.asr}، مغرب ${day.maghribIftar}، عشاء ${day.isha}"
            else "نماز کے اوقات کی یاد دہانی فعال ہے۔"
        )
        _toastEvents.tryEmit("ٹیسٹ نوٹیفکیشن بھیجا گیا")
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("MainVM", "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}
