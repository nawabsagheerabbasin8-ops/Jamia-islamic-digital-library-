package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LibraryBook
import com.example.data.model.LibrarySection
import com.example.data.model.UserRole
import com.example.localization.LocalAppLanguage
import com.example.localization.stringsFor
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PureWhite
import java.io.File

@Composable
fun LibraryScreen(
    sections: List<LibrarySection>,
    books: List<LibraryBook>,
    userRole: UserRole,
    onReadBookOnline: (LibraryBook) -> Unit,
    onDownloadBook: (LibraryBook, (File) -> Unit) -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val context = LocalContext.current
    val strings = stringsFor(LocalAppLanguage.current)
    var selectedSectionId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    if (selectedSectionId != null) {
        BackHandler { selectedSectionId = null }
    }

    val activeSection = sections.firstOrNull { it.id == selectedSectionId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (activeSection != null) {
            Surface(color = EmeraldDeep, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedSectionId = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeSection.titleUrdu, color = PureWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(activeSection.descriptionUrdu, color = PureWhite.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("کتاب کا نام، مصنف یا درجہ تلاش کریں...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("library_search_input")
                )
                if (userRole == UserRole.SUPER_ADMIN) {
                    Button(
                        onClick = onOpenAdminPanel,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        modifier = Modifier.testTag("library_admin_shortcut")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Admin", tint = PureWhite)
                    }
                }
            }
        }

        val showSearchResults = searchQuery.isNotBlank() || activeSection != null
        if (!showSearchResults) {
            // Show the 9 Distinct Dars-e-Nizami Sections
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(sections.sortedBy { it.orderIndex }, key = { it.id }) { section ->
                    val count = books.count { it.sectionId == section.id }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSectionId = section.id }
                            .testTag("library_section_${section.orderIndex}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${section.orderIndex}",
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(section.titleUrdu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(section.descriptionUrdu, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "$count کتب",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        } else {
            val q = searchQuery.trim()
            val filteredBooks = remember(books, activeSection, q) {
                books.filter { b ->
                    val matchesSection = activeSection == null || b.sectionId == activeSection.id
                    val matchesQuery = q.isBlank() ||
                        b.titleUrdu.contains(q, true) ||
                        b.authorUrdu.contains(q, true) ||
                        b.categoryTag.contains(q, true) ||
                        b.descriptionUrdu.contains(q, true)
                    matchesSection && matchesQuery
                }
            }

            if (filteredBooks.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("اس سیکشن یا تلاش میں کوئی کتاب موجود نہیں", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredBooks, key = { it.id }) { book ->
                        val localExists = remember(book.id) {
                            File(context.filesDir, "books/${book.id}.pdf").exists()
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    if (!book.coverBase64.isNullOrBlank()) {
                                        Base64CoverImage(
                                            base64 = book.coverBase64,
                                            contentDescription = book.titleUrdu,
                                            modifier = Modifier
                                                .size(72.dp, 96.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp, 96.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(EmeraldDeep.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(34.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(book.titleUrdu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(book.authorUrdu, style = MaterialTheme.typography.labelLarge, color = GoldDark)
                                        Spacer(Modifier.height(4.dp))
                                        Text(book.descriptionUrdu, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                                                Text(book.categoryTag, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                            }
                                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                                                Text("${book.downloadCount} ڈاؤن لوڈز", style = MaterialTheme.typography.labelSmall, color = GoldDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { onReadBookOnline(book) },
                                        modifier = Modifier.weight(1f).testTag("book_read_${book.id}")
                                    ) {
                                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.readOnline)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onDownloadBook(book) { file ->
                                                shareOrOpenFile(context, file, "application/pdf", book.titleUrdu)
                                            }
                                        },
                                        modifier = Modifier.weight(1f).testTag("book_download_${book.id}")
                                    ) {
                                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (localExists) strings.downloaded else strings.downloadPdf)
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
