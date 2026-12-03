package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MasnoonDua
import com.example.data.model.TasbeehLog
import com.example.data.model.TasbeehPreset
import com.example.localization.LocalAppLanguage
import com.example.localization.stringsFor
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrduFontFamily

@Composable
fun DuasScreen(duas: List<MasnoonDua>) {
    val context = LocalContext.current
    val strings = stringsFor(LocalAppLanguage.current)
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("سب") }

    val categories = remember(duas) {
        listOf("سب") + duas.map { it.category }.distinct()
    }

    val filtered = remember(duas, search, selectedCategory) {
        val q = search.trim()
        duas.filter { d ->
            val catOk = selectedCategory == "سب" || d.category == selectedCategory
            val qOk = q.isBlank() ||
                d.titleUrdu.contains(q, true) ||
                d.arabicText.contains(q, true) ||
                d.urduTranslation.contains(q, true)
            catOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("دعا تلاش کریں (مثلاً سفر، بارش، والدین)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("duas_search_input")
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { dua ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(dua.titleUrdu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldDeep)
                            }
                            IconButton(onClick = {
                                val text = "${dua.titleUrdu}\n\n${dua.arabicText}\n\nترجمہ: ${dua.urduTranslation}\n\nحوالہ: ${dua.reference}\nطریقہ: ${dua.methodUrdu}"
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, dua.titleUrdu))
                            }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share Dua", tint = GoldRoyal)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = dua.arabicText,
                                fontFamily = ArabicQuranFontFamily,
                                fontSize = 23.sp,
                                lineHeight = 40.sp,
                                textAlign = TextAlign.Center,
                                color = EmeraldDeep,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = dua.urduTranslation,
                            fontFamily = UrduFontFamily,
                            fontSize = 15.sp,
                            lineHeight = 28.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${strings.referenceLabel}: ${dua.reference}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldDark
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${strings.methodLabel}: ${dua.methodUrdu}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun TasbeehScreen(
    presets: List<TasbeehPreset>,
    userLogs: List<TasbeehLog>,
    onSaveProgress: (String, String, String, Long, Long, Long) -> Unit
) {
    val strings = stringsFor(LocalAppLanguage.current)
    val haptic = LocalHapticFeedback.current
    var selectedPreset by remember(presets) { mutableStateOf(presets.firstOrNull()) }
    var count by remember { mutableLongStateOf(0L) }
    var target by remember { mutableLongStateOf(33L) }
    var totalAllTime by remember { mutableLongStateOf(0L) }
    var showTargetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedPreset, userLogs) {
        val p = selectedPreset ?: return@LaunchedEffect
        val existingLog = userLogs.firstOrNull { it.id == p.id }
        if (existingLog != null) {
            count = existingLog.count
            target = existingLog.target
            totalAllTime = existingLog.totalAllTime
        } else {
            count = 0L
            target = p.defaultTarget
            totalAllTime = 0L
        }
    }

    val current = selectedPreset ?: return
    val progress = (count.toFloat() / target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(presets, key = { it.id }) { preset ->
                FilterChip(
                    selected = preset.id == current.id,
                    onClick = { selectedPreset = preset },
                    label = { Text(preset.titleUrdu) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                    Text(
                        text = current.category,
                        color = GoldDark,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = current.arabicPhrase,
                    fontFamily = ArabicQuranFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 44.sp,
                    textAlign = TextAlign.Center,
                    color = EmeraldDeep
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = current.urduTranslation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                // Interactive Digital Tasbeeh Dial
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val nextCount = count + 1
                            val nextTotal = totalAllTime + 1
                            count = nextCount
                            totalAllTime = nextTotal
                            onSaveProgress(current.id, current.titleUrdu, current.arabicPhrase, nextCount, target, nextTotal)
                        }
                        .testTag("tasbeeh_tap_counter"),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = MaterialTheme.colorScheme.primaryContainer
                    val activeColor = if (count >= target) GoldRoyal else EmeraldDeep
                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$count",
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDeep
                        )
                        Text(
                            text = "${strings.target}: $target",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldDark
                        )
                        Text(
                            text = "ٹیپ کریں",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "${strings.allTime}: $totalAllTime",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { showTargetDialog = true },
                        modifier = Modifier.weight(1f).testTag("tasbeeh_target_button")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.target)
                    }
                    OutlinedButton(
                        onClick = {
                            count = 0L
                            onSaveProgress(current.id, current.titleUrdu, current.arabicPhrase, 0L, target, totalAllTime)
                        },
                        modifier = Modifier.weight(1f).testTag("tasbeeh_reset_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.reset)
                    }
                    Button(
                        onClick = {
                            onSaveProgress(current.id, current.titleUrdu, current.arabicPhrase, count, target, totalAllTime)
                        },
                        modifier = Modifier.weight(1f).testTag("tasbeeh_save_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.save)
                    }
                }
            }
        }
    }

    if (showTargetDialog) {
        var targetInput by remember { mutableStateOf(target.toString()) }
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            title = { Text("تسبیح کا ہدف مقرر کریں") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ہدف کی تعداد") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 99, 100, 313, 1000).forEach { presetNum ->
                            FilterChip(
                                selected = targetInput == presetNum.toString(),
                                onClick = { targetInput = presetNum.toString() },
                                label = { Text("$presetNum") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = targetInput.toLongOrNull()?.coerceIn(1L, 1_000_000L) ?: 33L
                    target = parsed
                    onSaveProgress(current.id, current.titleUrdu, current.arabicPhrase, count, parsed, totalAllTime)
                    showTargetDialog = false
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) { Text("منسوخ") }
            }
        )
    }
}
