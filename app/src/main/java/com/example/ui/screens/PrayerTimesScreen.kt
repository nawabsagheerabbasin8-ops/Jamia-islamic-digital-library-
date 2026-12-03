package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DawatEIslamiCities
import com.example.data.model.MonthlyPrayerEntry
import com.example.data.model.PrayerTimesDay
import com.example.localization.LocalAppLanguage
import com.example.localization.stringsFor
import com.example.ui.theme.EmeraldDarkest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PureWhite
import com.example.viewmodel.UiState
import kotlinx.coroutines.delay

@Composable
fun PrayerTimesScreen(
    selectedCity: String,
    prayerDayState: UiState<PrayerTimesDay>,
    monthlyState: UiState<List<MonthlyPrayerEntry>>,
    notificationsEnabled: Boolean,
    onSelectCity: (String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onTestAlert: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = stringsFor(lang)
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCityPicker by remember { mutableStateOf(false) }

    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            tick++
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleNotifications(granted)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.prayerTimes) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.monthlyTimetable) }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    when (prayerDayState) {
                        is UiState.Loading -> Box(
                            Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }

                        is UiState.Error -> Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(prayerDayState.message, color = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.height(8.dp))
                                Button(onClick = onRefresh) { Text("دوبارہ کوشش کریں") }
                            }
                        }

                        is UiState.Success -> {
                            val day = prayerDayState.data
                            val next = remember(day, tick, lang) { computeNextPrayer(day, strings) }
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(listOf(EmeraldDarkest, EmeraldDeep))
                                        )
                                        .padding(20.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clickable { showCityPicker = true }
                                                    .testTag("prayer_city_selector")
                                            ) {
                                                Icon(Icons.Filled.LocationCity, contentDescription = null, tint = GoldBright)
                                                Spacer(Modifier.width(8.dp))
                                                Column {
                                                    Text(day.city.urduName, color = PureWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    Text("${day.hijriDay} ${day.hijriMonthUrdu} ${day.hijriYear}ھ • ${day.gregorianDate}", color = GoldBright, style = MaterialTheme.typography.labelLarge)
                                                }
                                            }
                                            IconButton(onClick = onRefresh) {
                                                Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = PureWhite)
                                            }
                                        }

                                        Spacer(Modifier.height(16.dp))
                                        Surface(
                                            color = PureWhite.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(strings.nextPrayer, color = GoldBright, style = MaterialTheme.typography.labelLarge)
                                                    Text("${next.name} — ${next.time}", color = PureWhite, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(strings.remainingTime, color = GoldBright, style = MaterialTheme.typography.labelLarge)
                                                    Text(next.remainingText, color = PureWhite, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "${day.methodLabel} • ${if (day.isLiveApiSource) "مستند آن لائن ڈیٹا" else "محفوظ شدہ ٹائم ٹیبل"}",
                                            color = PureWhite.copy(alpha = 0.85f),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showCityPicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("change_city_button")
                    ) {
                        Icon(Icons.Filled.LocationCity, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.selectCity}: ${DawatEIslamiCities.findByApiCity(selectedCity).urduName}")
                    }
                }

                if (prayerDayState is UiState.Success) {
                    val day = prayerDayState.data
                    val next = computeNextPrayer(day, strings)
                    val rows = listOf(
                        Triple(strings.sehriEnd, day.imsakSehri, false),
                        Triple(strings.fajr, day.fajr, next.name == strings.fajr),
                        Triple(strings.sunrise, day.sunrise, false),
                        Triple(strings.dhuhr, day.dhuhr, next.name == strings.dhuhr),
                        Triple(strings.asr, day.asr, next.name == strings.asr),
                        Triple(strings.maghrib, day.maghribIftar, next.name == strings.maghrib),
                        Triple(strings.isha, day.isha, next.name == strings.isha)
                    )
                    items(rows) { (name, time, isNext) ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            tonalElevation = if (isNext) 4.dp else 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (name == strings.sunrise) Icons.Filled.WbSunny else Icons.Filled.Mosque,
                                        contentDescription = null,
                                        tint = if (isNext) EmeraldDeep else GoldRoyal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium)
                                }
                                Text(time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Adhan & Prayer Notification Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = EmeraldDeep)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(strings.adhanAlerts, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("پانچوں نمازوں کے اوقات پر خودکار یاد دہانی", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Switch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            onToggleNotifications(enable)
                                        }
                                    },
                                    modifier = Modifier.testTag("prayer_notifications_switch")
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onTestAlert()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("اذان نوٹیفکیشن ٹیسٹ کریں")
                            }
                        }
                    }
                }
            }
        } else {
            // Monthly Timetable Tab
            when (monthlyState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(monthlyState.message)
                }
                is UiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Surface(
                                color = EmeraldDeep,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("تاریخ", color = PureWhite, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1.3f))
                                    Text(strings.fajr, color = GoldBright, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                    Text(strings.dhuhr, color = GoldBright, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                    Text(strings.asr, color = GoldBright, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                    Text(strings.maghrib, color = GoldBright, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                    Text(strings.isha, color = GoldBright, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        items(monthlyState.data) { entry ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1.3f)) {
                                        Text(entry.gregorianDate, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(entry.hijriDateShort, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(entry.fajr, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(entry.dhuhr, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(entry.asr, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(entry.maghrib, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(entry.isha, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = { Text(strings.selectCity) },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(DawatEIslamiCities.cities) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city.apiCity)
                                    showCityPicker = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(city.urduName, fontWeight = FontWeight.Medium)
                            Text(city.englishName, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                        }
                        HorizontalDivider()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) { Text("بند کریں") }
            }
        )
    }
}
