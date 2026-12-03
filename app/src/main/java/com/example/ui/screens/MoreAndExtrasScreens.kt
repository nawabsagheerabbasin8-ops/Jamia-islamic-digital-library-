package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.IslamicArticle
import com.example.data.model.PrayerTimesDay
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.localization.AppLanguage
import com.example.localization.LocalAppLanguage
import com.example.localization.stringsFor
import com.example.ui.theme.EmeraldDarkest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PureWhite
import com.example.viewmodel.UiState

@Composable
fun MoreHubScreen(
    userProfile: UserProfile?,
    currentLanguage: AppLanguage,
    darkModeOverride: Boolean?,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkModeChange: (Boolean?) -> Unit,
    onOpenDuas: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenArticles: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenRamadan: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = stringsFor(currentLanguage)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = userProfile?.displayName ?: "جامعہ صارف",
                        color = PureWhite,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = userProfile?.email ?: "",
                        color = PureWhite.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    val roleLabel = when (userProfile?.userRole) {
                        UserRole.SUPER_ADMIN -> strings.superAdminRole
                        UserRole.STUDENT -> strings.studentRole
                        else -> strings.generalRole
                    }
                    Surface(color = GoldRoyal, shape = RoundedCornerShape(50)) {
                        Text(
                            text = roleLabel,
                            color = PureWhite,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        if (userProfile?.userRole == UserRole.SUPER_ADMIN) {
            item {
                MoreRowItem(
                    title = strings.adminPanel,
                    subtitle = "کتب اپ لوڈ، سیکشن ترمیم، صارفین اور سیٹنگز",
                    icon = Icons.Filled.AdminPanelSettings,
                    onClick = onOpenAdmin,
                    tag = "more_admin_panel"
                )
            }
        }

        item { MoreRowItem(strings.dailyDuas, "روزمرہ کی مسنون دعائیں مع حوالہ", Icons.Filled.MenuBook, onOpenDuas, "more_duas") }
        item { MoreRowItem(strings.tasbeehat, "ڈیجیٹل کاؤنٹر، ہدف اور اذکار", Icons.Filled.Fingerprint, onOpenTasbeeh, "more_tasbeeh") }
        item { MoreRowItem(strings.islamicInfo, "قرآن و سنت پر مستند مضامین", Icons.Filled.Info, onOpenArticles, "more_articles") }
        item { MoreRowItem(strings.noticesAndAnnouncements, "تازہ ترین اعلانات اور اطلاعات", Icons.Filled.Campaign, onOpenAnnouncements, "more_announcements") }
        item { MoreRowItem(strings.ramadanSection, "سحری و افطار کے اوقات اور دعائیں", Icons.Filled.Brightness2, onOpenRamadan, "more_ramadan") }
        item { MoreRowItem(strings.islamicCalendar, "ہجری تاریخ اور اہم اسلامی ایام", Icons.Filled.CalendarMonth, onOpenCalendar, "more_calendar") }
        item { MoreRowItem(strings.wallpapers, "خوبصورت اسلامی وال پیپرز", Icons.Filled.Wallpaper, onOpenWallpapers, "more_wallpapers") }

        // Language & Theme settings
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = EmeraldDeep)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = currentLanguage == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.displayName) },
                                modifier = Modifier.testTag("more_lang_${lang.code}")
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = EmeraldDeep)
                        Spacer(Modifier.width(8.dp))
                        Text("تھیم (Theme)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = darkModeOverride == null, onClick = { onDarkModeChange(null) }, label = { Text("سسٹم") })
                        FilterChip(selected = darkModeOverride == false, onClick = { onDarkModeChange(false) }, label = { Text("روشن") })
                        FilterChip(selected = darkModeOverride == true, onClick = { onDarkModeChange(true) }, label = { Text("ڈارک") })
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut)
            }
        }
    }
}

@Composable
private fun MoreRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(tag)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(EmeraldDeep.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = EmeraldDeep)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ArticlesScreen(articles: List<IslamicArticle>) {
    var expandedId by remember { mutableStateOf<String?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(articles, key = { it.id }) { art ->
            val expanded = expandedId == art.id
            Card(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable {
                    expandedId = if (expanded) null else art.id
                }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                        Text(art.category, color = GoldDark, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(art.titleUrdu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    Text("تحریر: ${art.authorName}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text(if (expanded) art.bodyUrdu else art.summaryUrdu, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(if (expanded) "مختصر کریں" else "مکمل مضمون پڑھیں...", style = MaterialTheme.typography.labelLarge, color = GoldRoyal)
                }
            }
        }
    }
}

@Composable
fun AnnouncementsScreen(announcements: List<Announcement>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(announcements, key = { it.id }) { ann ->
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = GoldRoyal, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(ann.titleUrdu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                        Spacer(Modifier.height(4.dp))
                        Text(ann.messageUrdu, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun RamadanScreen(prayerDayState: UiState<PrayerTimesDay>) {
    val strings = stringsFor(LocalAppLanguage.current)
    val day = (prayerDayState as? UiState.Success)?.data
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque_1796270403995),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(EmeraldDarkest.copy(alpha = 0.35f), EmeraldDarkest.copy(alpha = 0.9f)))))
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                        Text("رمضان المبارک اسپیشل", color = GoldBright, style = MaterialTheme.typography.labelLarge)
                        Text(day?.city?.urduName ?: "کراچی، پاکستان", color = PureWhite, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.sehriEnd, color = GoldBright, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(day?.imsakSehri ?: "--:--", color = PureWhite, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = GoldRoyal),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.iftarTime, color = PureWhite, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(day?.maghribIftar ?: "--:--", color = PureWhite, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("سحری کی نیت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    Text("وَبِصَوْمِ غَدٍ نَّوَیْتُ مِنْ شَہْرِ رَمَضَانَ", style = MaterialTheme.typography.titleLarge, color = GoldDark)
                    Text("ترجمہ: میں نے کل رمضان المبارک کے روزے کی نیت کی۔", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("افطار کی دعا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    Text("اَللّٰہُمَّ اِنِّیْ لَکَ صُمْتُ وَبِکَ اٰمَنْتُ وَعَلَیْکَ تَوَکَّلْتُ وَعَلٰی رِزْقِکَ اَفْطَرْتُ", style = MaterialTheme.typography.titleMedium, color = GoldDark)
                    Text("ترجمہ: اے اللہ! میں نے تیرے ہی لیے روزہ رکھا، تجھ پر ایمان لایا، تجھ پر بھروسہ کیا اور تیرے عطا کردہ رزق سے افطار کیا۔", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun IslamicCalendarScreen(prayerDayState: UiState<PrayerTimesDay>) {
    val day = (prayerDayState as? UiState.Success)?.data
    val months = listOf(
        "1. محرم الحرام — یکم محرم نئے ہجری سال کا آغاز، 10 محرم یومِ عاشورہ",
        "2. صفر المظفر",
        "3. ربیع الاول — 12 ربیع الاول عید میلاد النبی ﷺ",
        "4. ربیع الثانی — 11 ربیع الثانی غوثِ اعظم رحمۃ اللہ علیہ",
        "5. جمادی الاولیٰ",
        "6. جمادی الثانیہ",
        "7. رجب المرجب — 27 رجب شبِ معراج النبی ﷺ",
        "8. شعبان المعظم — 15 شعبان شبِ برات",
        "9. رمضان المبارک — نزولِ قرآن، 27 رمضان شبِ قدر",
        "10. شوال المکرم — یکم شوال عید الفطر",
        "11. ذوالقعدہ",
        "12. ذوالحجہ — 9 ذوالحجہ یومِ عرفہ، 10 ذوالحجہ عید الاضحی"
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = EmeraldDeep), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("آج کی ہجری تاریخ", color = GoldBright, style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = if (day != null) "${day.hijriDay} ${day.hijriMonthUrdu} ${day.hijriYear}ھ" else "ہجری کیلنڈر",
                        color = PureWhite,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (day != null) {
                        Text("عیسوی تاریخ: ${day.gregorianDate} (${day.weekdayEnglish})", color = PureWhite.copy(alpha = 0.85f))
                    }
                }
            }
        }
        items(months) { m ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Text(m, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
            }
        }
    }
}

@Composable
fun WallpapersScreen() {
    val context = LocalContext.current
    val wallpapers = listOf(
        Triple("مسجد و ہلال وال پیپر", R.drawable.img_wallpaper_emerald_1796270403906, "wallpaper_emerald"),
        Triple("نورانی محراب و فانوس", R.drawable.img_hero_mosque_1796270403995, "wallpaper_mosque"),
        Triple("تذہیب و مخطوطہ قرآنی", R.drawable.img_quran_banner_1796270403871, "wallpaper_quran")
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(wallpapers) { (title, resId, key) ->
            Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(260.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Button(onClick = {
                            val drawable = context.resources.openRawResource(resId)
                            val file = java.io.File(context.cacheDir, "$key.jpg")
                            file.outputStream().use { out -> drawable.copyTo(out) }
                            shareOrOpenFile(context, file, "image/jpeg", title)
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("شیئر / محفوظ")
                        }
                    }
                }
            }
        }
    }
}
