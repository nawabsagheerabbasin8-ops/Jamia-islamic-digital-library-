package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.QuranAyah
import com.example.data.model.QuranBookmark
import com.example.data.model.QuranCatalog
import com.example.localization.LocalAppLanguage
import com.example.localization.stringsFor
import com.example.ui.theme.ArabicQuranFontFamily
import com.example.ui.theme.EmeraldDarkest
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UrduFontFamily
import com.example.viewmodel.UiState
import kotlinx.coroutines.launch

@Composable
fun QuranScreen(
    selectedSurahNumber: Int,
    surahAyahsState: UiState<List<QuranAyah>>,
    playingAyahNumber: Int?,
    lastReadSurah: Int,
    lastReadAyah: Int,
    bookmarks: List<QuranBookmark>,
    onLoadSurah: (Int) -> Unit,
    onToggleAyahAudio: (QuranAyah) -> Unit,
    onStopAudio: () -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onAddBookmark: (Int, Int, String, String, String) -> Unit,
    onRemoveBookmark: (String) -> Unit
) {
    val lang = LocalAppLanguage.current
    val strings = stringsFor(lang)
    var isReadingSurah by remember { mutableStateOf(false) }
    var targetScrollAyah by remember { mutableIntStateOf(1) }
    var catalogTab by remember { mutableIntStateOf(0) } // 0 = Surahs, 1 = 30 Paras, 2 = Bookmarks
    var searchQuery by remember { mutableStateOf("") }
    var ayahJumpInput by remember { mutableStateOf("") }

    if (isReadingSurah) {
        BackHandler {
            onStopAudio()
            isReadingSurah = false
        }
        SurahReaderView(
            surahNumber = selectedSurahNumber,
            ayahsState = surahAyahsState,
            playingAyahNumber = playingAyahNumber,
            targetScrollAyah = targetScrollAyah,
            bookmarks = bookmarks,
            onBack = {
                onStopAudio()
                isReadingSurah = false
            },
            onToggleAyahAudio = onToggleAyahAudio,
            onStopAudio = onStopAudio,
            onSaveLastRead = onSaveLastRead,
            onAddBookmark = onAddBookmark
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search + Ayah Jump + Last Read Header
        Column(modifier = Modifier.padding(16.dp)) {
            val lastMeta = QuranCatalog.surahs.firstOrNull { it.number == lastReadSurah } ?: QuranCatalog.surahs.first()
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        targetScrollAyah = lastReadAyah
                        onLoadSurah(lastReadSurah)
                        isReadingSurah = true
                    }
                    .testTag("quran_continue_last_read")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.lastRead, color = GoldBright, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "${lastMeta.urduName} — ${strings.ayahLabel} $lastReadAyah",
                            color = PureWhite,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(strings.kanzulImanNote, color = PureWhite.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                    }
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = GoldBright, modifier = Modifier.size(32.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("سورہ یا پارہ نمبر (1-30) تلاش کریں") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("quran_search_input")
                )
                OutlinedTextField(
                    value = ayahJumpInput,
                    onValueChange = { ayahJumpInput = it },
                    placeholder = { Text("2:255") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("quran_ayah_jump_input")
                )
            }
            if (ayahJumpInput.contains(":")) {
                val parts = ayahJumpInput.split(":")
                val sNum = parts.getOrNull(0)?.trim()?.toIntOrNull()
                val aNum = parts.getOrNull(1)?.trim()?.toIntOrNull()
                if (sNum != null && sNum in 1..114 && aNum != null && aNum >= 1) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            targetScrollAyah = aNum
                            onLoadSurah(sNum)
                            isReadingSurah = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("سورہ $sNum آیت $aNum کھولیں")
                    }
                }
            }
        }

        TabRow(selectedTabIndex = catalogTab) {
            Tab(selected = catalogTab == 0, onClick = { catalogTab = 0 }, text = { Text("114 سورتیں") })
            Tab(selected = catalogTab == 1, onClick = { catalogTab = 1 }, text = { Text("30 پارے") })
            Tab(selected = catalogTab == 2, onClick = { catalogTab = 2 }, text = { Text("${strings.bookmarks} (${bookmarks.size})") })
        }

        when (catalogTab) {
            0 -> {
                val filteredSurahs = remember(searchQuery) {
                    val q = searchQuery.trim()
                    if (q.isBlank()) QuranCatalog.surahs
                    else QuranCatalog.surahs.filter {
                        it.urduName.contains(q, true) ||
                            it.arabicName.contains(q, true) ||
                            it.englishName.contains(q, true) ||
                            it.number.toString() == q ||
                            it.startingPara.toString() == q
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    targetScrollAyah = 1
                                    onLoadSurah(surah.number)
                                    isReadingSurah = true
                                }
                                .testTag("surah_item_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${surah.number}", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(surah.urduName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${if (surah.isMakki) "مکی" else "مدنی"} • ${surah.ayahCount} آیات • پارہ ${surah.startingPara}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = surah.arabicName,
                                    fontFamily = ArabicQuranFontFamily,
                                    fontSize = 20.sp,
                                    color = EmeraldDeep
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                val filteredParas = remember(searchQuery) {
                    val q = searchQuery.trim()
                    if (q.isBlank()) QuranCatalog.paras
                    else QuranCatalog.paras.filter {
                        it.number.toString() == q || it.urduTitle.contains(q, true) || it.arabicTitle.contains(q, true)
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredParas, key = { it.number }) { para ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    targetScrollAyah = para.startAyah
                                    onLoadSurah(para.startSurah)
                                    isReadingSurah = true
                                }
                                .testTag("para_item_${para.number}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(GoldRoyal.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${para.number}", fontWeight = FontWeight.Bold, color = GoldRoyal)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(para.urduTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("آغاز: سورہ ${para.startSurah} آیت ${para.startAyah}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(para.arabicTitle, fontFamily = ArabicQuranFontFamily, fontSize = 18.sp, color = EmeraldDeep)
                            }
                        }
                    }
                }
            }

            else -> {
                if (bookmarks.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("ابھی کوئی آیت بک مارک نہیں کی گئی", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { bm ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    targetScrollAyah = bm.ayahNumber.toInt()
                                    onLoadSurah(bm.surahNumber.toInt())
                                    isReadingSurah = true
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${bm.surahNameUrdu} — آیت ${bm.ayahNumber}", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                                        Spacer(Modifier.height(4.dp))
                                        Text(bm.ayahText, fontFamily = ArabicQuranFontFamily, fontSize = 18.sp, maxLines = 2)
                                    }
                                    IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove bookmark")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahReaderView(
    surahNumber: Int,
    ayahsState: UiState<List<QuranAyah>>,
    playingAyahNumber: Int?,
    targetScrollAyah: Int,
    bookmarks: List<QuranBookmark>,
    onBack: () -> Unit,
    onToggleAyahAudio: (QuranAyah) -> Unit,
    onStopAudio: () -> Unit,
    onSaveLastRead: (Int, Int) -> Unit,
    onAddBookmark: (Int, Int, String, String, String) -> Unit
) {
    val surah = QuranCatalog.surahs.firstOrNull { it.number == surahNumber } ?: QuranCatalog.surahs.first()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var ayahSearch by remember { mutableStateOf("") }

    LaunchedEffect(ayahsState is UiState.Success, targetScrollAyah) {
        if (ayahsState is UiState.Success && targetScrollAyah > 1) {
            val idx = ayahsState.data.indexOfFirst { it.numberInSurah == targetScrollAyah }
            if (idx >= 0) listState.scrollToItem(idx + 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = EmeraldDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(surah.urduName, color = PureWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("پارہ ${surah.startingPara} • ترجمہ کنزالایمان", color = GoldBright, style = MaterialTheme.typography.labelSmall)
                }
                if (playingAyahNumber != null) {
                    IconButton(onClick = onStopAudio) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop Audio", tint = GoldBright)
                    }
                } else {
                    Spacer(Modifier.width(48.dp))
                }
            }
        }

        // Ayah number search within Surah
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = ayahSearch,
                onValueChange = { ayahSearch = it },
                placeholder = { Text("آیت نمبر یا لفظ تلاش کریں") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            val jumpInt = ayahSearch.trim().toIntOrNull()
            if (jumpInt != null && ayahsState is UiState.Success) {
                Button(onClick = {
                    val idx = ayahsState.data.indexOfFirst { it.numberInSurah == jumpInt }
                    if (idx >= 0) scope.launch { listState.animateScrollToItem(idx + 1) }
                }) {
                    Text("جائیں")
                }
            }
        }

        when (ayahsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(10.dp))
                    Text("قرآن پاک مع ترجمہ کنزالایمان لوڈ ہو رہا ہے...")
                }
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(ayahsState.message, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onBack) { Text("واپس جائیں") }
                }
            }
            is UiState.Success -> {
                val ayahs = remember(ayahsState.data, ayahSearch) {
                    val q = ayahSearch.trim()
                    if (q.isBlank() || q.toIntOrNull() != null) ayahsState.data
                    else ayahsState.data.filter {
                        it.kanzulImanUrdu.contains(q, true) || it.arabicText.contains(q, true)
                    }
                }
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_quran_banner_1796270403871),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    Modifier.fillMaxSize().background(
                                        Brush.verticalGradient(listOf(EmeraldDarkest.copy(alpha = 0.55f), EmeraldDarkest.copy(alpha = 0.8f)))
                                    )
                                )
                                Column(
                                    modifier = Modifier.align(Alignment.Center).padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = surah.arabicName,
                                        fontFamily = ArabicQuranFontFamily,
                                        fontSize = 26.sp,
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (surah.number != 9) {
                                        Text(
                                            text = "بِسْمِ اللّٰہِ الرَّحْمٰنِ الرَّحِیْمِ",
                                            fontFamily = ArabicQuranFontFamily,
                                            fontSize = 20.sp,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(ayahs, key = { it.numberInSurah }) { ayah ->
                        val isPlaying = playingAyahNumber == ayah.numberInSurah
                        val isBookmarked = bookmarks.any {
                            it.surahNumber.toInt() == surahNumber && it.ayahNumber.toInt() == ayah.numberInSurah
                        }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = EmeraldDeep.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "آیت ${ayah.numberInSurah} • پارہ ${ayah.juz}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = EmeraldDeep,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleAyahAudio(ayah) }) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = "Tilawat Audio",
                                                tint = EmeraldDeep
                                            )
                                        }
                                        IconButton(onClick = {
                                            onAddBookmark(
                                                surahNumber,
                                                ayah.numberInSurah,
                                                surah.arabicName,
                                                surah.urduName,
                                                ayah.arabicText
                                            )
                                        }) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Bookmark",
                                                tint = GoldRoyal
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onSaveLastRead(surahNumber, ayah.numberInSurah) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text("محفوظ", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = ayah.arabicText,
                                    fontFamily = ArabicQuranFontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 44.sp,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = ayah.kanzulImanUrdu,
                                    fontFamily = UrduFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 28.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
