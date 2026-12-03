package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.HomeConfig
import com.example.data.model.PrayerTimesDay
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.localization.LocalAppLanguage
import com.example.localization.stringsFor
import com.example.ui.theme.EmeraldDarkest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMedium
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PureWhite
import com.example.viewmodel.UiState
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    homeConfig: HomeConfig,
    prayerDayState: UiState<PrayerTimesDay>,
    announcements: List<Announcement>,
    duroodCount: Long,
    onIncrementDurood: () -> Unit,
    onNavigateQuran: () -> Unit,
    onNavigateLibrary: () -> Unit,
    onNavigatePrayer: () -> Unit,
    onNavigateDuas: () -> Unit,
    onNavigateTasbeeh: () -> Unit,
    onNavigateArticles: () -> Unit,
    onNavigateAnnouncements: () -> Unit,
    onNavigateRamadan: () -> Unit,
    onNavigateCalendar: () -> Unit,
    onNavigateWallpapers: () -> Unit,
    onNavigateAdmin: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = stringsFor(lang)
    val haptic = LocalHapticFeedback.current
    val isFriday = remember { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY }

    // Ticking second counter for live countdown refresh
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            tick++
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Mosque Banner with Hijri Date & Admin-Editable Headline
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque_1796270403995),
                        contentDescription = homeConfig.bannerTitleUrdu,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        EmeraldDarkest.copy(alpha = 0.25f),
                                        EmeraldDarkest.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val hijriLabel = (prayerDayState as? UiState.Success)?.data?.let {
                                "${it.hijriDay} ${it.hijriMonthUrdu} ${it.hijriYear}ھ"
                            } ?: "ہجری کیلنڈر"
                            Surface(
                                color = GoldRoyal.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = hijriLabel,
                                    color = PureWhite,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            val roleBadge = when (userProfile?.userRole) {
                                UserRole.SUPER_ADMIN -> strings.superAdminRole
                                UserRole.STUDENT -> strings.studentRole
                                else -> strings.generalRole
                            }
                            Surface(
                                color = PureWhite.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = roleBadge,
                                    color = PureWhite,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = homeConfig.bannerTitleUrdu,
                                style = MaterialTheme.typography.headlineSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = homeConfig.bannerSubtitleUrdu,
                                style = MaterialTheme.typography.bodyMedium,
                                color = GoldBright,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Super Admin quick shortcut banner (Strictly visible only for Super Admin)
        if (userProfile?.userRole == UserRole.SUPER_ADMIN) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GoldContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, GoldRoyal, RoundedCornerShape(18.dp))
                        .clickable(onClick = onNavigateAdmin)
                        .testTag("home_admin_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldRoyal),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = PureWhite)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.adminPanel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldDark)
                            Text("کتابیں اپ لوڈ کریں، سیکشن بدلیں، صارفین اور سیٹنگز کنٹرول کریں", style = MaterialTheme.typography.bodyMedium, color = GoldDark)
                        }
                    }
                }
            }
        }

        // 2. Live Prayer Times Summary Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigatePrayer)
                    .testTag("home_prayer_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    val day = (prayerDayState as? UiState.Success)?.data
                    val nextInfo = remember(day, tick, lang) {
                        day?.let { computeNextPrayer(it, strings) }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Mosque, contentDescription = null, tint = GoldBright)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(strings.prayerTimes, color = PureWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(day?.city?.urduName ?: "کراچی، پاکستان", color = GoldBright, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        if (nextInfo != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${strings.nextPrayer}: ${nextInfo.name} (${nextInfo.time})", color = PureWhite, style = MaterialTheme.typography.labelLarge)
                                Text("${strings.remainingTime}: ${nextInfo.remainingText}", color = GoldBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (day != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PrayerMiniPill(strings.fajr, day.fajr)
                            PrayerMiniPill(strings.dhuhr, day.dhuhr)
                            PrayerMiniPill(strings.asr, day.asr)
                            PrayerMiniPill(strings.maghrib, day.maghribIftar)
                            PrayerMiniPill(strings.isha, day.isha)
                        }
                    }
                }
            }
        }

        // 3. Friday Reminder Banner
        if (homeConfig.fridayReminderEnabled && isFriday) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(strings.fridayReminderTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                            Text(strings.fridayReminderBody, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // 4. Featured Admin Notice
        if (homeConfig.featuredNoticeUrdu.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = GoldDark)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = homeConfig.featuredNoticeUrdu,
                            style = MaterialTheme.typography.bodyMedium,
                            color = GoldDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 5. Core 7 Home Modules Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeFeatureTile(
                        title = strings.quran,
                        subtitle = "مع ترجمہ کنزالایمان و تلاوت",
                        icon = Icons.Filled.AutoStories,
                        accent = EmeraldDeep,
                        onClick = onNavigateQuran,
                        modifier = Modifier.weight(1f).testTag("home_tile_quran")
                    )
                    HomeFeatureTile(
                        title = strings.library,
                        subtitle = "9 درجات درسِ نظامی کتب",
                        icon = Icons.Filled.LocalLibrary,
                        accent = EmeraldMedium,
                        onClick = onNavigateLibrary,
                        modifier = Modifier.weight(1f).testTag("home_tile_library")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeFeatureTile(
                        title = strings.dailyDuas,
                        subtitle = "عربی، ترجمہ و حوالہ",
                        icon = Icons.Filled.MenuBook,
                        accent = GoldDark,
                        onClick = onNavigateDuas,
                        modifier = Modifier.weight(1f).testTag("home_tile_duas")
                    )
                    HomeFeatureTile(
                        title = strings.tasbeehat,
                        subtitle = "ڈیجیٹل تسبیح و اذکار",
                        icon = Icons.Filled.Fingerprint,
                        accent = EmeraldDeep,
                        onClick = onNavigateTasbeeh,
                        modifier = Modifier.weight(1f).testTag("home_tile_tasbeeh")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeFeatureTile(
                        title = strings.islamicInfo,
                        subtitle = "قرآن و سنت مضامین",
                        icon = Icons.Filled.Info,
                        accent = EmeraldMedium,
                        onClick = onNavigateArticles,
                        modifier = Modifier.weight(1f).testTag("home_tile_articles")
                    )
                    HomeFeatureTile(
                        title = strings.noticesAndAnnouncements,
                        subtitle = "${announcements.size} اعلانات",
                        icon = Icons.Filled.Campaign,
                        accent = GoldRoyal,
                        onClick = onNavigateAnnouncements,
                        modifier = Modifier.weight(1f).testTag("home_tile_announcements")
                    )
                }
            }
        }

        // 6. Durood Shareef Interactive Counter
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = GoldRoyal, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.duroodCounter, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("صَلَّی اللّٰہُ عَلٰی مُحَمَّدٍ ﷺ", style = MaterialTheme.typography.bodyLarge, color = EmeraldDeep)
                        Text("مجموعی درود پاک: $duroodCount", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onIncrementDurood()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("home_durood_increment_button")
                    ) {
                        Icon(Icons.Filled.TouchApp, contentDescription = null, tint = PureWhite)
                        Spacer(Modifier.width(6.dp))
                        Text("+1 درود", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 7. Extra Islamic Features Row: Ramadan, Hijri Calendar, Wallpapers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExtraFeatureChip(
                    title = strings.ramadanSection,
                    icon = Icons.Filled.Brightness2,
                    onClick = onNavigateRamadan,
                    modifier = Modifier.weight(1f)
                )
                ExtraFeatureChip(
                    title = strings.islamicCalendar,
                    icon = Icons.Filled.CalendarMonth,
                    onClick = onNavigateCalendar,
                    modifier = Modifier.weight(1f)
                )
                ExtraFeatureChip(
                    title = strings.wallpapers,
                    icon = Icons.Filled.Wallpaper,
                    onClick = onNavigateWallpapers,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PrayerMiniPill(name: String, time: String) {
    Surface(
        color = PureWhite.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(name, color = GoldBright, style = MaterialTheme.typography.labelSmall)
            Text(time, color = PureWhite, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExtraFeatureChip(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
