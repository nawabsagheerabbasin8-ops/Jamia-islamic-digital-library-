package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthHelper
import com.example.data.local.AppPreferences
import com.example.data.local.JamiaCacheDatabase
import com.example.data.local.UserLocalPrefs
import com.example.data.model.HomeConfig
import com.example.data.model.UserRole
import com.example.data.remote.NetworkModule
import com.example.data.repository.LibraryRepository
import com.example.data.repository.PrayerRepository
import com.example.data.repository.QuranRepository
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.stringsFor
import com.example.notifications.NotificationHelper
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.ArticlesScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlockedAccountScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicCalendarScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PdfBookReaderDialog
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RamadanScreen
import com.example.ui.screens.RoleRegistrationScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.JamiaLibraryTheme
import com.example.ui.theme.PureWhite
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannels(this)
        setContent {
            AppContent()
        }
    }
}

private enum class TopTab(val tag: String, val icon: ImageVector) {
    HOME("nav_home", Icons.Filled.Home),
    QURAN("nav_quran", Icons.Filled.AutoStories),
    LIBRARY("nav_library", Icons.Filled.LocalLibrary),
    PRAYER("nav_prayer", Icons.Filled.Mosque),
    MORE("nav_more", Icons.Filled.MoreHoriz)
}

private enum class SubRoute {
    DUAS,
    TASBEEH,
    ARTICLES,
    ANNOUNCEMENTS,
    RAMADAN,
    CALENDAR,
    WALLPAPERS,
    ADMIN
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val appPrefs = remember(appContext) { AppPreferences(appContext) }
    val localPrefs by appPrefs.prefsFlow.collectAsStateWithLifecycle(initialValue = UserLocalPrefs())
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val darkTheme = localPrefs.darkModeOverride ?: isSystemInDarkTheme()

    CompositionLocalProvider(LocalAppLanguage provides localPrefs.language) {
        JamiaLibraryTheme(
            darkTheme = darkTheme,
            language = localPrefs.language
        ) {
            if (currentUser == null) {
                AuthScreen(
                    currentLanguage = localPrefs.language,
                    onLanguageChange = { lang -> scope.launch { appPrefs.setLanguage(lang) } },
                    onAuthSuccess = { }
                )
            } else {
                val uid = currentUser!!.uid
                key(uid) {
                    val databaseId = remember(appContext) {
                        appContext.getString(R.string.firestore_database_id)
                    }
                    val vm: MainViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                val db = FirebaseFirestore.getInstance(databaseId)
                                val cacheDb = JamiaCacheDatabase.getInstance(appContext)
                                val libraryRepo = LibraryRepository(db, Firebase.auth)
                                val prayerRepo = PrayerRepository(NetworkModule.alAdhanApi, cacheDb.prayerDao())
                                val quranRepo = QuranRepository(NetworkModule.alQuranCloudApi, cacheDb.quranDao())
                                MainViewModel(
                                    appContext = appContext,
                                    currentUserId = uid,
                                    libraryRepo = libraryRepo,
                                    prayerRepo = prayerRepo,
                                    quranRepo = quranRepo,
                                    prefs = appPrefs
                                )
                            }
                        }
                    )
                    AuthenticatedRoot(
                        currentUser = currentUser!!,
                        vm = vm
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedRoot(
    currentUser: FirebaseUser,
    vm: MainViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val userProfileState by vm.userProfile.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    when (val state = userProfileState) {
        is UiState.Loading -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = EmeraldDeep)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "جامعہ اسلامی ڈیجیٹل لائبریری لوڈ ہو رہی ہے...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        is UiState.Error -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Button(onClick = {
                                vm.registerProfile(
                                    displayName = currentUser.displayName ?: "جامعہ صارف",
                                    role = if (vm.isBootstrapAdmin) UserRole.SUPER_ADMIN else UserRole.GENERAL
                                )
                            }) {
                                Text("پروفائل دوبارہ ترتیب دیں")
                            }
                            OutlinedButton(onClick = { AuthHelper.signOut(credentialManager, scope) }) {
                                Text("لاگ آؤٹ")
                            }
                        }
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                RoleRegistrationScreen(
                    initialName = currentUser.displayName ?: "",
                    isBootstrapAdmin = vm.isBootstrapAdmin,
                    isBusy = isBusy,
                    onRegister = vm::registerProfile,
                    onSignOut = { AuthHelper.signOut(credentialManager, scope) }
                )
            } else if (profile.blocked) {
                BlockedAccountScreen(
                    onSignOut = { AuthHelper.signOut(credentialManager, scope) }
                )
            } else {
                JamiaMainShell(
                    vm = vm,
                    userProfile = profile,
                    onSignOut = { AuthHelper.signOut(credentialManager, scope) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JamiaMainShell(
    vm: MainViewModel,
    userProfile: com.example.data.model.UserProfile,
    onSignOut: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = stringsFor(lang)
    val snackbarHostState = remember { SnackbarHostState() }

    val localPrefs by vm.localPrefs.collectAsStateWithLifecycle()
    val sectionsState by vm.sections.collectAsStateWithLifecycle()
    val booksState by vm.books.collectAsStateWithLifecycle()
    val duasState by vm.duas.collectAsStateWithLifecycle()
    val tasbeehPresetsState by vm.tasbeehPresets.collectAsStateWithLifecycle()
    val tasbeehLogsState by vm.tasbeehLogs.collectAsStateWithLifecycle()
    val articlesState by vm.articles.collectAsStateWithLifecycle()
    val announcementsState by vm.announcements.collectAsStateWithLifecycle()
    val homeConfigState by vm.homeConfig.collectAsStateWithLifecycle()
    val bookmarksState by vm.bookmarks.collectAsStateWithLifecycle()
    val allUsersState by vm.allUsers.collectAsStateWithLifecycle()
    val prayerDayState by vm.prayerDay.collectAsStateWithLifecycle()
    val monthlyState by vm.monthlyTimetable.collectAsStateWithLifecycle()
    val selectedSurahNumber by vm.selectedSurahNumber.collectAsStateWithLifecycle()
    val surahAyahsState by vm.surahAyahs.collectAsStateWithLifecycle()
    val playingAyahNumber by vm.playingAyahNumber.collectAsStateWithLifecycle()
    val activePdfFile by vm.activePdfFile.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val adminUnlocked by vm.adminUnlocked.collectAsStateWithLifecycle()
    val adminSecurityConfig by vm.adminSecurityConfig.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(TopTab.HOME) }
    var subRoute by rememberSaveable { mutableStateOf<SubRoute?>(null) }

    if (subRoute != null) {
        BackHandler {
            subRoute = null
        }
    }

    val sections = (sectionsState as? UiState.Success)?.data ?: emptyList()
    val books = (booksState as? UiState.Success)?.data ?: emptyList()
    val duas = (duasState as? UiState.Success)?.data ?: emptyList()
    val tasbeehPresets = (tasbeehPresetsState as? UiState.Success)?.data ?: emptyList()
    val tasbeehLogs = (tasbeehLogsState as? UiState.Success)?.data ?: emptyList()
    val articles = (articlesState as? UiState.Success)?.data ?: emptyList()
    val announcements = (announcementsState as? UiState.Success)?.data ?: emptyList()
    val homeConfig = (homeConfigState as? UiState.Success)?.data ?: HomeConfig()
    val bookmarks = (bookmarksState as? UiState.Success)?.data ?: emptyList()
    val allUsers = (allUsersState as? UiState.Success)?.data ?: emptyList()

    val currentTitle = when (subRoute) {
        SubRoute.DUAS -> strings.dailyDuas
        SubRoute.TASBEEH -> strings.tasbeehat
        SubRoute.ARTICLES -> strings.islamicInfo
        SubRoute.ANNOUNCEMENTS -> strings.noticesAndAnnouncements
        SubRoute.RAMADAN -> strings.ramadanSection
        SubRoute.CALENDAR -> strings.islamicCalendar
        SubRoute.WALLPAPERS -> strings.wallpapers
        SubRoute.ADMIN -> strings.adminPanel
        null -> when (currentTab) {
            TopTab.HOME -> strings.appTitle
            TopTab.QURAN -> strings.quran
            TopTab.LIBRARY -> strings.library
            TopTab.PRAYER -> strings.prayerTimes
            TopTab.MORE -> strings.more
        }
    }

    fun tabLabel(tab: TopTab): String = when (tab) {
        TopTab.HOME -> strings.home
        TopTab.QURAN -> strings.quran
        TopTab.LIBRARY -> strings.library
        TopTab.PRAYER -> strings.prayerTimes
        TopTab.MORE -> strings.more
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && subRoute == null) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.height(16.dp))
                    TopTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                            label = { Text(tabLabel(tab), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PureWhite,
                                selectedTextColor = EmeraldDeep,
                                indicatorColor = EmeraldDeep
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = currentTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            if (subRoute != null) {
                                IconButton(
                                    onClick = { subRoute = null },
                                    modifier = Modifier.testTag("sub_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        },
                        actions = {
                            if (userProfile.userRole == UserRole.SUPER_ADMIN && subRoute != SubRoute.ADMIN) {
                                IconButton(
                                    onClick = { subRoute = SubRoute.ADMIN },
                                    modifier = Modifier.testTag("topbar_admin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = strings.adminPanel,
                                        tint = GoldBright
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = EmeraldDeep,
                            titleContentColor = PureWhite,
                            navigationIconContentColor = PureWhite,
                            actionIconContentColor = GoldBright
                        )
                    )
                },
                bottomBar = {
                    if (!useNavRail && subRoute == null) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            TopTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                                    label = {
                                        Text(
                                            text = tabLabel(tab),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = PureWhite,
                                        selectedTextColor = EmeraldDeep,
                                        indicatorColor = EmeraldDeep,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (subRoute) {
                        SubRoute.DUAS -> DuasScreen(duas = duas)
                        SubRoute.TASBEEH -> TasbeehScreen(
                            presets = tasbeehPresets,
                            userLogs = tasbeehLogs,
                            onSaveProgress = vm::saveTasbeehProgress
                        )
                        SubRoute.ARTICLES -> ArticlesScreen(articles = articles)
                        SubRoute.ANNOUNCEMENTS -> AnnouncementsScreen(announcements = announcements)
                        SubRoute.RAMADAN -> RamadanScreen(prayerDayState = prayerDayState)
                        SubRoute.CALENDAR -> IslamicCalendarScreen(prayerDayState = prayerDayState)
                        SubRoute.WALLPAPERS -> WallpapersScreen()
                        SubRoute.ADMIN -> AdminDashboardScreen(
                            isBootstrapAdmin = vm.isBootstrapAdmin,
                            adminUnlocked = adminUnlocked,
                            adminSecurityConfig = adminSecurityConfig,
                            isBusy = isBusy,
                            sections = sections,
                            books = books,
                            duas = duas,
                            articles = articles,
                            announcements = announcements,
                            users = allUsers,
                            homeConfig = homeConfig,
                            onUnlockPasscode = vm::unlockAdminWithPasscode,
                            onSetupPasscode = vm::setupOrChangeAdminPasscode,
                            onSaveSection = vm::adminSaveSection,
                            onUploadBook = vm::adminUploadBook,
                            onUpdateBook = vm::adminUpdateBook,
                            onDeleteBook = vm::adminDeleteBook,
                            onSaveDua = vm::adminSaveDua,
                            onDeleteDua = vm::adminDeleteDua,
                            onAddTasbeeh = vm::adminAddTasbeeh,
                            onAddArticle = vm::adminAddArticle,
                            onDeleteArticle = vm::adminDeleteArticle,
                            onSendAnnouncement = vm::adminSendAnnouncement,
                            onDeleteAnnouncement = vm::adminDeleteAnnouncement,
                            onSaveHomeConfig = vm::adminSaveHomeConfig,
                            onToggleUserBlock = vm::adminToggleUserBlock,
                            onChangeUserRole = vm::adminChangeUserRole,
                            onRegisterUser = vm::adminRegisterUser,
                            onExportBackup = vm::adminExportBackup
                        )
                        null -> when (currentTab) {
                            TopTab.HOME -> HomeScreen(
                                userProfile = userProfile,
                                homeConfig = homeConfig,
                                prayerDayState = prayerDayState,
                                announcements = announcements,
                                duroodCount = localPrefs.duroodCount,
                                onIncrementDurood = { vm.incrementDurood(1L) },
                                onNavigateQuran = { currentTab = TopTab.QURAN },
                                onNavigateLibrary = { currentTab = TopTab.LIBRARY },
                                onNavigatePrayer = { currentTab = TopTab.PRAYER },
                                onNavigateDuas = { subRoute = SubRoute.DUAS },
                                onNavigateTasbeeh = { subRoute = SubRoute.TASBEEH },
                                onNavigateArticles = { subRoute = SubRoute.ARTICLES },
                                onNavigateAnnouncements = { subRoute = SubRoute.ANNOUNCEMENTS },
                                onNavigateRamadan = { subRoute = SubRoute.RAMADAN },
                                onNavigateCalendar = { subRoute = SubRoute.CALENDAR },
                                onNavigateWallpapers = { subRoute = SubRoute.WALLPAPERS },
                                onNavigateAdmin = { subRoute = SubRoute.ADMIN }
                            )

                            TopTab.QURAN -> QuranScreen(
                                selectedSurahNumber = selectedSurahNumber,
                                surahAyahsState = surahAyahsState,
                                playingAyahNumber = playingAyahNumber,
                                lastReadSurah = localPrefs.lastReadSurah,
                                lastReadAyah = localPrefs.lastReadAyah,
                                bookmarks = bookmarks,
                                onLoadSurah = vm::loadSurah,
                                onToggleAyahAudio = vm::toggleAyahAudio,
                                onStopAudio = vm::stopAudio,
                                onSaveLastRead = vm::saveLastRead,
                                onAddBookmark = vm::addBookmark,
                                onRemoveBookmark = vm::removeBookmark
                            )

                            TopTab.LIBRARY -> LibraryScreen(
                                sections = sections,
                                books = books,
                                userRole = userProfile.userRole,
                                onReadBookOnline = vm::openBookOnline,
                                onDownloadBook = vm::downloadBook,
                                onOpenAdminPanel = { subRoute = SubRoute.ADMIN }
                            )

                            TopTab.PRAYER -> PrayerTimesScreen(
                                selectedCity = localPrefs.selectedCity,
                                prayerDayState = prayerDayState,
                                monthlyState = monthlyState,
                                notificationsEnabled = localPrefs.prayerNotificationsEnabled,
                                onSelectCity = vm::setCity,
                                onToggleNotifications = vm::setPrayerNotifications,
                                onRefresh = { vm.refreshPrayerTimes(localPrefs.selectedCity) },
                                onTestAlert = vm::sendTestPrayerNotification
                            )

                            TopTab.MORE -> MoreHubScreen(
                                userProfile = userProfile,
                                currentLanguage = localPrefs.language,
                                darkModeOverride = localPrefs.darkModeOverride,
                                onLanguageChange = vm::setLanguage,
                                onDarkModeChange = vm::setDarkMode,
                                onOpenDuas = { subRoute = SubRoute.DUAS },
                                onOpenTasbeeh = { subRoute = SubRoute.TASBEEH },
                                onOpenArticles = { subRoute = SubRoute.ARTICLES },
                                onOpenAnnouncements = { subRoute = SubRoute.ANNOUNCEMENTS },
                                onOpenRamadan = { subRoute = SubRoute.RAMADAN },
                                onOpenCalendar = { subRoute = SubRoute.CALENDAR },
                                onOpenWallpapers = { subRoute = SubRoute.WALLPAPERS },
                                onOpenAdmin = { subRoute = SubRoute.ADMIN },
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }

    activePdfFile?.let { (book, pdfFile) ->
        PdfBookReaderDialog(
            book = book,
            pdfFile = pdfFile,
            onDismiss = vm::closePdfReader
        )
    }
}
