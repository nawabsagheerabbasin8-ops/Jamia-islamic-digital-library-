package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminSecurityConfig
import com.example.data.model.Announcement
import com.example.data.model.HomeConfig
import com.example.data.model.IslamicArticle
import com.example.data.model.LibraryBook
import com.example.data.model.LibrarySection
import com.example.data.model.MasnoonDua
import com.example.data.model.TasbeehPreset
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PureWhite
import java.io.File

@Composable
fun AdminDashboardScreen(
    isBootstrapAdmin: Boolean,
    adminUnlocked: Boolean,
    adminSecurityConfig: AdminSecurityConfig?,
    isBusy: Boolean,
    sections: List<LibrarySection>,
    books: List<LibraryBook>,
    duas: List<MasnoonDua>,
    articles: List<IslamicArticle>,
    announcements: List<Announcement>,
    users: List<UserProfile>,
    homeConfig: HomeConfig,
    onUnlockPasscode: (String) -> Boolean,
    onSetupPasscode: (String) -> Unit,
    onSaveSection: (LibrarySection) -> Unit,
    onUploadBook: (String, String, String, String, String, Uri?, String?, Uri?) -> Unit,
    onUpdateBook: (String, String, String, String, String, String, String?) -> Unit,
    onDeleteBook: (String) -> Unit,
    onSaveDua: (MasnoonDua) -> Unit,
    onDeleteDua: (String) -> Unit,
    onAddTasbeeh: (TasbeehPreset) -> Unit,
    onAddArticle: (IslamicArticle) -> Unit,
    onDeleteArticle: (String) -> Unit,
    onSendAnnouncement: (String, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveHomeConfig: (HomeConfig) -> Unit,
    onToggleUserBlock: (String, Boolean) -> Unit,
    onChangeUserRole: (String, UserRole) -> Unit,
    onRegisterUser: (String, String, UserRole) -> Unit,
    onExportBackup: ((File) -> Unit) -> Unit
) {
    if (!isBootstrapAdmin) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("رسائی ممنوع: یہ سیکشن صرف سپر ایڈمن کے لیے مختص ہے", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    if (!adminUnlocked) {
        AdminSecurityGate(
            hasExistingPasscode = adminSecurityConfig != null,
            isBusy = isBusy,
            onUnlock = onUnlockPasscode,
            onSetup = onSetupPasscode
        )
        return
    }

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("کتب و سیکشنز", "دعائیں و تسبیح", "مضامین و اعلانات", "صارفین", "سیٹنگز و بیک اپ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // KPI Summary Strip
        Surface(color = EmeraldDeep, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = PureWhite)
                    Spacer(Modifier.width(8.dp))
                    Text("سپر ایڈمن کنٹرول پینل", color = PureWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val totalDownloads = books.sumOf { it.downloadCount }
                    AdminKpiChip("صارفین: ${users.size}", Modifier.weight(1f))
                    AdminKpiChip("کتابیں: ${books.size}", Modifier.weight(1f))
                    AdminKpiChip("ڈاؤن لوڈز: $totalDownloads", Modifier.weight(1f))
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            0 -> AdminBooksAndSectionsTab(
                isBusy = isBusy,
                sections = sections,
                books = books,
                onSaveSection = onSaveSection,
                onUploadBook = onUploadBook,
                onUpdateBook = onUpdateBook,
                onDeleteBook = onDeleteBook
            )
            1 -> AdminDuasAndTasbeehTab(
                duas = duas,
                onSaveDua = onSaveDua,
                onDeleteDua = onDeleteDua,
                onAddTasbeeh = onAddTasbeeh
            )
            2 -> AdminArticlesAndAnnouncementsTab(
                articles = articles,
                announcements = announcements,
                onAddArticle = onAddArticle,
                onDeleteArticle = onDeleteArticle,
                onSendAnnouncement = onSendAnnouncement,
                onDeleteAnnouncement = onDeleteAnnouncement
            )
            3 -> AdminUsersTab(
                users = users,
                onToggleBlock = onToggleUserBlock,
                onChangeRole = onChangeUserRole,
                onRegisterUser = onRegisterUser
            )
            4 -> AdminSettingsAndBackupTab(
                homeConfig = homeConfig,
                onSaveHomeConfig = onSaveHomeConfig,
                onChangePasscode = onSetupPasscode,
                onExportBackup = {
                    onExportBackup { file ->
                        shareOrOpenFile(context, file, "application/json", "Jamia Library Backup")
                    }
                }
            )
        }
    }
}

@Composable
private fun AdminSecurityGate(
    hasExistingPasscode: Boolean,
    isBusy: Boolean,
    onUnlock: (String) -> Boolean,
    onSetup: (String) -> Unit
) {
    var passcode by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldRoyal, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (hasExistingPasscode) "سپر ایڈمن سکیورٹی لاک" else "سپر ایڈمن سکیورٹی پاس ورڈ سیٹ کریں",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (hasExistingPasscode) "ایڈمن پینل کھولنے کے لیے اپنا محفوظ پاس ورڈ درج کریں"
                    else "اضافی سکیورٹی کے لیے کم از کم 6 حروف یا ہندسوں کا مضبوط پاس ورڈ بنائیں",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = passcode,
                    onValueChange = { passcode = it; localError = null },
                    label = { Text("ایڈمن پاس ورڈ") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_passcode_input")
                )
                if (!hasExistingPasscode) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it; localError = null },
                        label = { Text("پاس ورڈ کی تصدیق") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (localError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(localError!!, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (hasExistingPasscode) {
                            if (!onUnlock(passcode)) {
                                localError = "غلط پاس ورڈ!"
                            }
                        } else {
                            if (passcode.length < 6) localError = "کم از کم 6 حروف کا پاس ورڈ رکھیں"
                            else if (passcode != confirm) localError = "دونوں پاس ورڈ مماثل نہیں ہیں"
                            else onSetup(passcode)
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().testTag("admin_unlock_button")
                ) {
                    if (isBusy) CircularProgressIndicator(Modifier.size(20.dp), color = PureWhite, strokeWidth = 2.dp)
                    else Text(if (hasExistingPasscode) "پینل کھولیں" else "پاس ورڈ محفوظ کریں")
                }
            }
        }
    }
}

@Composable
private fun AdminKpiChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        color = PureWhite.copy(alpha = 0.16f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = PureWhite,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun AdminBooksAndSectionsTab(
    isBusy: Boolean,
    sections: List<LibrarySection>,
    books: List<LibraryBook>,
    onSaveSection: (LibrarySection) -> Unit,
    onUploadBook: (String, String, String, String, String, Uri?, String?, Uri?) -> Unit,
    onUpdateBook: (String, String, String, String, String, String, String?) -> Unit,
    onDeleteBook: (String) -> Unit
) {
    var showUploadDialog by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<LibraryBook?>(null) }
    var editingSection by remember { mutableStateOf<LibrarySection?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = { showUploadDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier.fillMaxWidth().testTag("admin_upload_book_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("نئی PDF کتاب اپ لوڈ کریں")
            }
        }

        item {
            Text("کتب خانے کے 9 سیکشنز (ترمیم کریں)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(sections.sortedBy { it.orderIndex }, key = { it.id }) { sec ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${sec.orderIndex}. ${sec.titleUrdu}", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    IconButton(onClick = { editingSection = sec }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit section")
                    }
                }
            }
        }

        item {
            Text("موجودہ کتب (${books.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(books, key = { it.id }) { book ->
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(book.titleUrdu, fontWeight = FontWeight.Bold)
                        Text("${book.authorUrdu} • ${book.downloadCount} ڈاؤن لوڈز", style = MaterialTheme.typography.labelLarge, color = GoldDark)
                    }
                    IconButton(onClick = { editingBook = book }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit book")
                    }
                    IconButton(onClick = { onDeleteBook(book.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete book", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showUploadDialog) {
        UploadBookDialog(
            isBusy = isBusy,
            sections = sections,
            onDismiss = { showUploadDialog = false },
            onSubmit = { secId, title, author, desc, tag, pdfUri, pdfUrl, coverUri ->
                onUploadBook(secId, title, author, desc, tag, pdfUri, pdfUrl, coverUri)
                showUploadDialog = false
            }
        )
    }

    editingBook?.let { b ->
        EditBookDialog(
            book = b,
            sections = sections,
            onDismiss = { editingBook = null },
            onSave = { secId, title, author, desc, tag, pdfUrl ->
                onUpdateBook(b.id, secId, title, author, desc, tag, pdfUrl)
                editingBook = null
            }
        )
    }

    editingSection?.let { sec ->
        var tUrdu by remember { mutableStateOf(sec.titleUrdu) }
        var tDesc by remember { mutableStateOf(sec.descriptionUrdu) }
        AlertDialog(
            onDismissRequest = { editingSection = null },
            title = { Text("سیکشن ${sec.orderIndex} کا نام تبدیل کریں") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = tUrdu, onValueChange = { tUrdu = it }, label = { Text("سیکشن کا نام (اردو)") })
                    OutlinedTextField(value = tDesc, onValueChange = { tDesc = it }, label = { Text("تفصیل") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveSection(sec.copy(titleUrdu = tUrdu, descriptionUrdu = tDesc))
                    editingSection = null
                }) { Text("محفوظ کریں") }
            },
            dismissButton = { TextButton(onClick = { editingSection = null }) { Text("منسوخ") } }
        )
    }
}

@Composable
private fun UploadBookDialog(
    isBusy: Boolean,
    sections: List<LibrarySection>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, Uri?, String?, Uri?) -> Unit
) {
    var selectedSectionId by remember { mutableStateOf(sections.firstOrNull()?.id ?: "section_1") }
    var sectionMenuOpen by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("درسِ نظامی") }
    var pdfUrl by remember { mutableStateOf("") }
    var pickedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        pickedPdfUri = uri
    }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        pickedCoverUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نئی کتاب اپ لوڈ کریں") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    OutlinedButton(onClick = { sectionMenuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(sections.firstOrNull { it.id == selectedSectionId }?.titleUrdu ?: "سیکشن منتخب کریں")
                    }
                    DropdownMenu(expanded = sectionMenuOpen, onDismissRequest = { sectionMenuOpen = false }) {
                        sections.sortedBy { it.orderIndex }.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.orderIndex}. ${s.titleUrdu}") },
                                onClick = { selectedSectionId = s.id; sectionMenuOpen = false }
                            )
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("کتاب کا نام") }, singleLine = true)
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("مصنف / شارح") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("درجہ بندی") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("کتاب کی تفصیلات") }, maxLines = 3)
                OutlinedTextField(value = pdfUrl, onValueChange = { pdfUrl = it }, label = { Text("PDF لنک (اختیاری)") }, singleLine = true)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { pdfPicker.launch(arrayOf("application/pdf")) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (pickedPdfUri != null) "PDF منتخب" else "PDF فائل چنیں")
                    }
                    OutlinedButton(
                        onClick = { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (pickedCoverUri != null) "سرورق منتخب" else "سرورق تصویر")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSubmit(selectedSectionId, title, author, description, category, pickedPdfUri, pdfUrl, pickedCoverUri)
                    }
                },
                enabled = !isBusy && title.isNotBlank()
            ) {
                Text("اپ لوڈ کریں")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("منسوخ") } }
    )
}

@Composable
private fun EditBookDialog(
    book: LibraryBook,
    sections: List<LibrarySection>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String?) -> Unit
) {
    var secId by remember { mutableStateOf(book.sectionId) }
    var title by remember { mutableStateOf(book.titleUrdu) }
    var author by remember { mutableStateOf(book.authorUrdu) }
    var desc by remember { mutableStateOf(book.descriptionUrdu) }
    var tag by remember { mutableStateOf(book.categoryTag) }
    var url by remember { mutableStateOf(book.pdfUrl ?: "") }
    var menu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("کتاب میں ترمیم") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(onClick = { menu = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(sections.firstOrNull { it.id == secId }?.titleUrdu ?: secId)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        sections.sortedBy { it.orderIndex }.forEach { s ->
                            DropdownMenuItem(text = { Text(s.titleUrdu) }, onClick = { secId = s.id; menu = false })
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("نام") })
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("مصنف") })
                OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("درجہ بندی") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("تفصیل") })
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("PDF URL") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(secId, title, author, desc, tag, url.ifBlank { null }) }) {
                Text("محفوظ کریں")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("منسوخ") } }
    )
}

@Composable
private fun AdminDuasAndTasbeehTab(
    duas: List<MasnoonDua>,
    onSaveDua: (MasnoonDua) -> Unit,
    onDeleteDua: (String) -> Unit,
    onAddTasbeeh: (TasbeehPreset) -> Unit
) {
    var duaTitle by remember { mutableStateOf("") }
    var duaArabic by remember { mutableStateOf("") }
    var duaUrdu by remember { mutableStateOf("") }
    var duaRef by remember { mutableStateOf("") }
    var duaMethod by remember { mutableStateOf("") }

    var tasbeehTitle by remember { mutableStateOf("") }
    var tasbeehArabic by remember { mutableStateOf("") }
    var tasbeehTarget by remember { mutableStateOf("100") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نئی مسنون دعا شامل کریں", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    OutlinedTextField(value = duaTitle, onValueChange = { duaTitle = it }, label = { Text("دعا کا عنوان") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = duaArabic, onValueChange = { duaArabic = it }, label = { Text("عربی متن") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = duaUrdu, onValueChange = { duaUrdu = it }, label = { Text("اردو ترجمہ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = duaRef, onValueChange = { duaRef = it }, label = { Text("حوالہ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = duaMethod, onValueChange = { duaMethod = it }, label = { Text("پڑھنے کا آسان طریقہ") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (duaTitle.isNotBlank() && duaArabic.isNotBlank()) {
                                onSaveDua(
                                    MasnoonDua(
                                        titleUrdu = duaTitle,
                                        arabicText = duaArabic,
                                        urduTranslation = duaUrdu.ifBlank { duaTitle },
                                        reference = duaRef.ifBlank { "مسنون دعا" },
                                        methodUrdu = duaMethod.ifBlank { "خشوع و خضوع کے ساتھ پڑھیں" }
                                    )
                                )
                                duaTitle = ""; duaArabic = ""; duaUrdu = ""; duaRef = ""; duaMethod = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("دعا شامل کریں") }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نئی تسبیح شامل کریں", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    OutlinedTextField(value = tasbeehTitle, onValueChange = { tasbeehTitle = it }, label = { Text("تسبیح کا نام") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tasbeehArabic, onValueChange = { tasbeehArabic = it }, label = { Text("عربی کلمات") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tasbeehTarget, onValueChange = { tasbeehTarget = it.filter { c -> c.isDigit() } }, label = { Text("ہدف") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (tasbeehTitle.isNotBlank() && tasbeehArabic.isNotBlank()) {
                                onAddTasbeeh(
                                    TasbeehPreset(
                                        titleUrdu = tasbeehTitle,
                                        arabicPhrase = tasbeehArabic,
                                        urduTranslation = tasbeehTitle,
                                        defaultTarget = tasbeehTarget.toLongOrNull() ?: 100L
                                    )
                                )
                                tasbeehTitle = ""; tasbeehArabic = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("تسبیح شامل کریں") }
                }
            }
        }

        item { Text("موجودہ دعائیں (${duas.size})", fontWeight = FontWeight.Bold) }
        items(duas, key = { it.id }) { d ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(d.titleUrdu, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteDua(d.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminArticlesAndAnnouncementsTab(
    articles: List<IslamicArticle>,
    announcements: List<Announcement>,
    onAddArticle: (IslamicArticle) -> Unit,
    onDeleteArticle: (String) -> Unit,
    onSendAnnouncement: (String, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    var annTitle by remember { mutableStateOf("") }
    var annMsg by remember { mutableStateOf("") }
    var artTitle by remember { mutableStateOf("") }
    var artSummary by remember { mutableStateOf("") }
    var artBody by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("خصوصی پیغام و نوٹیفکیشن بھیجیں", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("عنوان") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = annMsg, onValueChange = { annMsg = it }, label = { Text("پیغام") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (annTitle.isNotBlank() && annMsg.isNotBlank()) {
                                onSendAnnouncement(annTitle, annMsg, "general")
                                annTitle = ""; annMsg = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("اعلان شائع کریں")
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نیا اسلامی مضمون اپ لوڈ کریں", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    OutlinedTextField(value = artTitle, onValueChange = { artTitle = it }, label = { Text("مضمون کا عنوان") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = artSummary, onValueChange = { artSummary = it }, label = { Text("خلاصہ") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = artBody, onValueChange = { artBody = it }, label = { Text("مکمل مضمون") }, maxLines = 5, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (artTitle.isNotBlank() && artBody.isNotBlank()) {
                                onAddArticle(
                                    IslamicArticle(
                                        titleUrdu = artTitle,
                                        summaryUrdu = artSummary.ifBlank { artBody.take(120) },
                                        bodyUrdu = artBody,
                                        authorName = "ادارہ جامعہ"
                                    )
                                )
                                artTitle = ""; artSummary = ""; artBody = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("مضمون شائع کریں") }
                }
            }
        }

        items(articles, key = { it.id }) { a ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(a.titleUrdu, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteArticle(a.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        items(announcements, key = { it.id }) { an ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(an.titleUrdu, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteAnnouncement(an.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserProfile>,
    onToggleBlock: (String, Boolean) -> Unit,
    onChangeRole: (String, UserRole) -> Unit,
    onRegisterUser: (String, String, UserRole) -> Unit
) {
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf(UserRole.STUDENT) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("نیا طالب علم / صارف رجسٹر کریں", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                    OutlinedTextField(value = regName, onValueChange = { regName = it }, label = { Text("نام") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = regEmail, onValueChange = { regEmail = it }, label = { Text("ای میل") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = regRole == UserRole.STUDENT, onClick = { regRole = UserRole.STUDENT }, label = { Text("طالب علم") })
                        FilterChip(selected = regRole == UserRole.GENERAL, onClick = { regRole = UserRole.GENERAL }, label = { Text("عام صارف") })
                    }
                    Button(
                        onClick = {
                            if (regName.isNotBlank() && regEmail.isNotBlank()) {
                                onRegisterUser(regName, regEmail, regRole)
                                regName = ""; regEmail = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("صارف رجسٹر کریں") }
                }
            }
        }

        items(users, key = { it.id }) { u ->
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.displayName, fontWeight = FontWeight.Bold)
                            Text(u.email, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("کردار: ${u.role} • ${if (u.blocked) "بلاک شدہ" else "فعال"}", style = MaterialTheme.typography.labelSmall, color = if (u.blocked) MaterialTheme.colorScheme.error else EmeraldDeep)
                        }
                        if (u.userRole != UserRole.SUPER_ADMIN) {
                            IconButton(onClick = { onToggleBlock(u.id, !u.blocked) }) {
                                Icon(
                                    imageVector = if (u.blocked) Icons.Filled.CheckCircle else Icons.Filled.Block,
                                    contentDescription = if (u.blocked) "Unblock" else "Block",
                                    tint = if (u.blocked) EmeraldDeep else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    if (u.userRole != UserRole.SUPER_ADMIN) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = u.userRole == UserRole.STUDENT,
                                onClick = { onChangeRole(u.id, UserRole.STUDENT) },
                                label = { Text("طالب علم") }
                            )
                            FilterChip(
                                selected = u.userRole == UserRole.GENERAL,
                                onClick = { onChangeRole(u.id, UserRole.GENERAL) },
                                label = { Text("عام صارف") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsAndBackupTab(
    homeConfig: HomeConfig,
    onSaveHomeConfig: (HomeConfig) -> Unit,
    onChangePasscode: (String) -> Unit,
    onExportBackup: () -> Unit
) {
    var bannerTitle by remember(homeConfig) { mutableStateOf(homeConfig.bannerTitleUrdu) }
    var bannerSub by remember(homeConfig) { mutableStateOf(homeConfig.bannerSubtitleUrdu) }
    var featuredNotice by remember(homeConfig) { mutableStateOf(homeConfig.featuredNoticeUrdu) }
    var ramadanMode by remember(homeConfig) { mutableStateOf(homeConfig.ramadanModeEnabled) }
    var fridayMode by remember(homeConfig) { mutableStateOf(homeConfig.fridayReminderEnabled) }
    var newPass by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ہوم پیج اور ایپ کی سیٹنگز", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                OutlinedTextField(value = bannerTitle, onValueChange = { bannerTitle = it }, label = { Text("بینر عنوان") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bannerSub, onValueChange = { bannerSub = it }, label = { Text("ذیلی عنوان") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = featuredNotice, onValueChange = { featuredNotice = it }, label = { Text("نمایاں اعلان") }, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("رمضان سیکشن فعال رکھیں")
                    Switch(checked = ramadanMode, onCheckedChange = { ramadanMode = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("جمعہ مبارک یاد دہانی")
                    Switch(checked = fridayMode, onCheckedChange = { fridayMode = it })
                }
                Button(
                    onClick = {
                        onSaveHomeConfig(
                            homeConfig.copy(
                                bannerTitleUrdu = bannerTitle,
                                bannerSubtitleUrdu = bannerSub,
                                featuredNoticeUrdu = featuredNotice,
                                ramadanModeEnabled = ramadanMode,
                                fridayReminderEnabled = fridayMode
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("سیٹنگز محفوظ کریں") }
            }
        }

        Card(shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ایڈمن پاس ورڈ تبدیل کریں", fontWeight = FontWeight.Bold, color = EmeraldDeep)
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("نیا پاس ورڈ (کم از کم 6 حروف)") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        if (newPass.length >= 6) {
                            onChangePasscode(newPass)
                            newPass = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("پاس ورڈ اپ ڈیٹ کریں") }
            }
        }

        Button(
            onClick = onExportBackup,
            colors = ButtonDefaults.buttonColors(containerColor = GoldRoyal),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_export_backup_button")
        ) {
            Icon(Icons.Filled.Backup, contentDescription = null, tint = PureWhite)
            Spacer(Modifier.width(8.dp))
            Text("مکمل ڈیٹا بیس بیک اپ (JSON) حاصل کریں", color = PureWhite, fontWeight = FontWeight.Bold)
        }
    }
}
