package com.example.ui.settings

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.IosEmojiFontManager
import com.example.data.IosEmojiFontState
import com.example.data.IosTypographyFontManager
import com.example.data.IosTypographyFontState
import com.example.data.KeyboardMode
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemeMode
import com.example.data.OneHandedSide
import com.example.data.OutputFontStyle
import com.example.data.SwipeControlMode
import com.example.ui.keyboard.EmojiGlyph
import com.example.ui.theme.EmojiVisualStyle
import com.example.ui.theme.KeyboardKeycapFont
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSubScaffold(
    title: String,
    onBack: () -> Unit,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onBack)
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = floatingActionButton,
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 19.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp)
        ) {
            content()
        }
    }
}

@Composable
fun LanguagesSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Languages and types", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SectionLabel("Active input languages")
                SettingsGroupCard {
                    SettingsToggleRow(
                        title = "English (UK)",
                        subtitle = settings.englishLayout,
                        checked = settings.englishEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled || settings.arabicEnabled) {
                                onUpdateSettings { it.copy(englishEnabled = enabled) }
                            }
                        }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "العربية",
                        subtitle = settings.arabicLayout,
                        checked = settings.arabicEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled || settings.englishEnabled) {
                                onUpdateSettings { it.copy(arabicEnabled = enabled) }
                            }
                        }
                    )
                }
            }
            item {
                SectionLabel("English (UK) layout type")
                SettingsGroupCard {
                    listOf("QWERTY", "QWERTZ", "AZERTY").forEachIndexed { idx, layout ->
                        if (idx > 0) SettingsRowDivider()
                        RadioSelectionRow(
                            label = layout,
                            selected = settings.englishLayout == layout,
                            onSelect = { onUpdateSettings { it.copy(englishLayout = layout) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PredictiveTextSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Predictive text", onBack) {
        SettingsGroupCard {
            SettingsToggleRow(
                title = "Predictive text",
                subtitle = "Suggest words and next-word completions",
                checked = settings.predictiveText,
                onCheckedChange = { v -> onUpdateSettings { it.copy(predictiveText = v) } }
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Auto replace",
                subtitle = "Correct common typos when pressing space",
                checked = settings.autoReplace,
                onCheckedChange = { v -> onUpdateSettings { it.copy(autoReplace = v) } }
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Auto spell check",
                subtitle = "Underline misspelled English and Arabic words",
                checked = settings.autoSpellCheck,
                onCheckedChange = { v -> onUpdateSettings { it.copy(autoSpellCheck = v) } }
            )
        }
    }
}

@Composable
fun TextShortcutsSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onAddShortcut: (String, String) -> Unit,
    onRemoveShortcut: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    SettingsSubScaffold(
        title = "Text shortcuts",
        onBack = onBack,
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add shortcut", tint = Color.White)
            }
        }
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text(
                    text = "Type a shortcut and press Space to automatically expand it.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            items(settings.textShortcuts, key = { it.shortcut }) { item ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.shortcut,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = item.expansion,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp
                            )
                        }
                        IconButton(onClick = { onRemoveShortcut(item.shortcut) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete shortcut")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var shortcut by remember { mutableStateOf("") }
        var expansion by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add text shortcut") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = shortcut,
                        onValueChange = { shortcut = it },
                        label = { Text("Shortcut (e.g. omw)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = expansion,
                        onValueChange = { expansion = it },
                        label = { Text("Expanded phrase") }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddShortcut(shortcut, expansion)
                        showAddDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun MoreTypingSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("More typing options", onBack) {
        SettingsGroupCard {
            SettingsToggleRow(
                title = "Auto capitalise",
                subtitle = "Capitalise the first letter of each sentence",
                checked = settings.autoCapitalise,
                onCheckedChange = { v -> onUpdateSettings { it.copy(autoCapitalise = v) } }
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Auto spacing",
                subtitle = "Insert a space automatically after selecting a prediction",
                checked = settings.autoSpacing,
                onCheckedChange = { v -> onUpdateSettings { it.copy(autoSpacing = v) } }
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Auto punctuate",
                subtitle = "Tap Space twice to insert a period and a space",
                checked = settings.autoPunctuate,
                onCheckedChange = { v -> onUpdateSettings { it.copy(autoPunctuate = v) } }
            )
        }
    }
}

@Composable
fun ThemeSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    ThemeStudioScreen(
        settings = settings,
        onBack = onBack,
        onUpdateSettings = onUpdateSettings
    )
}

@Composable
fun ModeSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Mode", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SettingsGroupCard {
                KeyboardMode.entries.forEachIndexed { idx, mode ->
                    if (idx > 0) SettingsRowDivider()
                    RadioSelectionRow(
                        label = mode.displayName,
                        selected = settings.keyboardMode == mode,
                        onSelect = { onUpdateSettings { it.copy(keyboardMode = mode) } }
                    )
                }
            }

            if (settings.keyboardMode == KeyboardMode.ONE_HANDED) {
                SectionLabel("One-handed alignment")
                SettingsGroupCard {
                    RadioSelectionRow(
                        label = "Left side",
                        selected = settings.oneHandedSide == OneHandedSide.LEFT,
                        onSelect = { onUpdateSettings { it.copy(oneHandedSide = OneHandedSide.LEFT) } }
                    )
                    SettingsRowDivider()
                    RadioSelectionRow(
                        label = "Right side",
                        selected = settings.oneHandedSide == OneHandedSide.RIGHT,
                        onSelect = { onUpdateSettings { it.copy(oneHandedSide = OneHandedSide.RIGHT) } }
                    )
                }
            }
        }
    }
}

@Composable
fun SizeTransparencySettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Size and transparency", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Keyboard height: ${(settings.heightScale * 100).toInt()}%", fontWeight = FontWeight.Medium)
                    Slider(
                        value = settings.heightScale,
                        onValueChange = { v -> onUpdateSettings { it.copy(heightScale = v) } },
                        valueRange = 0.75f..1.35f
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Keyboard width: ${(settings.widthScale * 100).toInt()}%", fontWeight = FontWeight.Medium)
                    Slider(
                        value = settings.widthScale,
                        onValueChange = { v -> onUpdateSettings { it.copy(widthScale = v) } },
                        valueRange = 0.75f..1.0f
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Bottom lift offset: ${settings.bottomOffsetDp.toInt()} dp", fontWeight = FontWeight.Medium)
                    Slider(
                        value = settings.bottomOffsetDp,
                        onValueChange = { v -> onUpdateSettings { it.copy(bottomOffsetDp = v) } },
                        valueRange = 0f..48f
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Key transparency: ${(settings.keyTransparency * 100).toInt()}%", fontWeight = FontWeight.Medium)
                    Slider(
                        value = settings.keyTransparency,
                        onValueChange = { v -> onUpdateSettings { it.copy(keyTransparency = v) } },
                        valueRange = 0.50f..1.0f
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            onUpdateSettings {
                                it.copy(heightScale = 1.0f, widthScale = 1.0f, bottomOffsetDp = 0f, keyTransparency = 1.0f)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إرجاع الحجم الافتراضي (Reset Size)")
                    }
                }
            }
        }
    }
}

@Composable
fun LayoutSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Layout", onBack) {
        SettingsGroupCard {
            SettingsToggleRow(
                title = "Number keys",
                subtitle = "Show a dedicated 1–0 row above letters",
                checked = settings.showNumberRow,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showNumberRow = v) } }
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Alternative characters",
                subtitle = "Display secondary symbols on key corners",
                checked = settings.showAlternativeChars,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showAlternativeChars = v) } }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FontSizeSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val iosTypoState by IosTypographyFontManager.state.collectAsState()
    val customEmojiState by IosEmojiFontManager.state.collectAsState()

    val emojiTtfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            scope.launch {
                val ok = IosEmojiFontManager.importFontFromUri(context, uri)
                if (ok) {
                    onUpdateSettings {
                        it.copy(
                            iosEmojiFontEnabled = true,
                            emojiStyleOverride = EmojiVisualStyle.IOS_GLOSSY
                        )
                    }
                    Toast.makeText(context, "تم استيراد وتفعيل ملف .ttf بنجاح ✓", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        IosEmojiFontManager.ensureLoaded(context)
        IosTypographyFontManager.ensureLoaded(context)
    }

    SettingsSubScaffold("Fonts & Size", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SectionLabel("ملف إيموجي مخصّص (.ttf من التنزيلات)")
                SettingsGroupCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "استيراد أي خط إيموجي .ttf من التنزيلات",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "نزّل أي ملف .ttf من مصدر تثق به ثم اختره ليتم فحصه وتفعيله محلياً",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (customEmojiState is IosEmojiFontState.Ready) Icons.Default.CheckCircle else Icons.Default.VerifiedUser,
                                contentDescription = "خط آمن",
                                tint = if (customEmojiState is IosEmojiFontState.Ready) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary
                            )
                        }

                        when (val st = customEmojiState) {
                            is IosEmojiFontState.Importing -> {
                                LinearProgressIndicator(progress = { st.progress }, modifier = Modifier.fillMaxWidth().clip(CircleShape))
                                Text("جاري استيراد ${st.fileName}...", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            is IosEmojiFontState.Ready -> {
                                Text(
                                    text = String.format(Locale.US, "مفعّل: %s (%.1f MB) ✓", st.fileName, st.sizeMb),
                                    fontSize = 12.sp,
                                    color = Color(0xFF16A34A),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { emojiTtfPicker.launch(IosEmojiFontManager.buildOpenDownloadsTtfIntent()) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("تغيير .ttf", fontSize = 12.sp)
                                    }
                                    OutlinedButton(onClick = { IosEmojiFontManager.deleteFont(context) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف الخط", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            else -> {
                                if (st is IosEmojiFontState.Error) {
                                    Text(st.message, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.error)
                                }
                                Button(
                                    onClick = { emojiTtfPicker.launch(IosEmojiFontManager.buildOpenDownloadsTtfIntent()) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("اختيار ملف .ttf من التنزيلات", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                SectionLabel("خط الآيفون (SF Pro & SF Arabic)")
                SettingsGroupCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "استخدام خط الآيفون حتى بثيم السامسونج",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "تطبيق خط الأزرار + خط الكتابة لانستا وفيس أو تصدير ملف .ttf للنظام",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (iosTypoState is IosTypographyFontState.Ready) Icons.Default.CheckCircle else Icons.Default.VerifiedUser,
                                contentDescription = "خط آمن",
                                tint = if (iosTypoState is IosTypographyFontState.Ready) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary
                            )
                        }

                        // Live preview
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "تجربة الخط العربي • أهلاً بكم",
                                    fontFamily = KeyboardKeycapFont.IPHONE_SF.resolveReactiveFamily(isArabic = true),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "SF Pro Style • Insta / Facebook: 𝖲𝗆𝖺𝗋𝗍𝖪𝖾𝗒",
                                    fontFamily = KeyboardKeycapFont.IPHONE_SF.resolveReactiveFamily(isArabic = false),
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        keycapFont = KeyboardKeycapFont.IPHONE_SF,
                                        outputFontStyle = OutputFontStyle.IPHONE_SF_CLEAN
                                    )
                                }
                                Toast.makeText(context, "تم تفعيل خط الآيفون للأزرار وللكتابة في انستا وفيس ✓", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تطبيق على الكيبورد (حتى السامسونج) والكتابة", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }

                        when (val st = iosTypoState) {
                            is IosTypographyFontState.Downloading -> {
                                LinearProgressIndicator(progress = { st.progress }, modifier = Modifier.fillMaxWidth().clip(CircleShape))
                                Text(st.stepLabel, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            is IosTypographyFontState.Ready -> {
                                Text(
                                    text = String.format(Locale.US, "ملفات خط الآيفون الحقيقية جاهزة ومفحوصة ✓ (%.1f MB)", st.totalMb),
                                    fontSize = 12.sp,
                                    color = Color(0xFF16A34A),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                val saved = IosTypographyFontManager.exportFontsToDownloads(context)
                                                if (saved > 0) {
                                                    Toast.makeText(context, "تم حفظ ملفات .ttf بالتنزيلات (SmartKey Fonts) ✓", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("حفظ .ttf للتطبيقات", fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val share = IosTypographyFontManager.buildShareFontsIntent(context)
                                            if (share != null) {
                                                context.startActivity(Intent.createChooser(share, "تطبيق خط الآيفون"))
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "مشاركة الخط", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            else -> {
                                if (st is IosTypographyFontState.Error) {
                                    Text(st.message, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.error)
                                }
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val ok = IosTypographyFontManager.downloadFonts(context)
                                            if (ok) {
                                                onUpdateSettings { it.copy(keycapFont = KeyboardKeycapFont.IPHONE_SF) }
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تحميل حزمة SF Arabic & SF Pro الحقيقية", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Key label scale: ${(settings.fontSizeScale * 100).toInt()}%", fontWeight = FontWeight.Medium)
                        Slider(
                            value = settings.fontSizeScale,
                            onValueChange = { v -> onUpdateSettings { it.copy(fontSizeScale = v) } },
                            valueRange = 0.85f..1.30f
                        )
                    }
                }
            }
            item {
                SectionLabel("Keycap typeface (خط الأزرار — يعمل مع ثيم سامسونج وآيفون)")
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeyboardKeycapFont.entries.forEach { font ->
                                val selected = settings.keycapFont == font
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier.clickable {
                                        onUpdateSettings { it.copy(keycapFont = font) }
                                    }
                                ) {
                                    Text(
                                        text = "${font.displayName} (${font.previewSample})",
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontFamily = font.resolveReactiveFamily(isArabic = font == KeyboardKeycapFont.IPHONE_SF),
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                SectionLabel("Output typing font (خط الكتابة الفعلي في انستا وفيس)")
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutputFontStyle.entries.forEach { style ->
                                val selected = settings.outputFontStyle == style
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier.clickable {
                                        onUpdateSettings { it.copy(outputFontStyle = style) }
                                    }
                                ) {
                                    Text(
                                        text = "${style.displayName}: ${style.samplePreview}",
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("A", "Q", "ض", "ش").forEach { sample ->
                            val preview = com.example.data.KeyboardFontEngine.previewKeyLabel(sample, settings.outputFontStyle)
                            val isAr = sample == "ض" || sample == "ش"
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = preview,
                                        fontFamily = settings.keycapFont.resolveReactiveFamily(isAr),
                                        fontSize = (19f * settings.fontSizeScale).sp
                                    )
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
fun CustomSymbolsSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    var symbolsInput by remember(settings.customSymbols) { mutableStateOf(settings.customSymbols) }
    SettingsSubScaffold("Custom symbols", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Long-press period key symbols", fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = symbolsInput,
                        onValueChange = { symbolsInput = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onUpdateSettings { it.copy(customSymbols = symbolsInput) } }) {
                            Text("Save")
                        }
                        OutlinedButton(onClick = {
                            val default = ".,?!'\"-/@#:;()"
                            symbolsInput = default
                            onUpdateSettings { it.copy(customSymbols = default) }
                        }) {
                            Text("Reset default")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SwipeFeedbackSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Swipe, touch, and feedback", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SectionLabel("Keyboard swipe controls")
                SettingsGroupCard {
                    SwipeControlMode.entries.forEachIndexed { idx, mode ->
                        if (idx > 0) SettingsRowDivider()
                        RadioSelectionRow(
                            label = mode.displayName,
                            selected = settings.swipeControlMode == mode,
                            onSelect = { onUpdateSettings { it.copy(swipeControlMode = mode) } }
                        )
                    }
                }
            }
            item {
                SectionLabel("Touch & feedback")
                SettingsGroupCard {
                    SettingsToggleRow(
                        title = "Vibration feedback",
                        checked = settings.vibrationFeedback,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(vibrationFeedback = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Sound on keypress",
                        checked = settings.soundOnKeypress,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(soundOnKeypress = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Character preview",
                        subtitle = "Show enlarged popup bubble when tapping keys",
                        checked = settings.characterPreviewPopup,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(characterPreviewPopup = v) } }
                    )
                }
            }
        }
    }
}

@Composable
fun WritingAssistSettingsScreen(
    settings: KeyboardSettings = KeyboardSettings(),
    appCheckStatus: com.example.firebase.AppCheckBridgeStatus = com.example.firebase.AppCheckBridgeStatus("Debug Token Bridge", null, null),
    aiTestState: com.example.viewmodel.AiTestUiState = com.example.viewmodel.AiTestUiState.Idle,
    onRefreshAppCheck: () -> Unit = {},
    onApplyCustomToken: (String) -> Unit = {},
    onResetAppCheckToken: () -> Unit = {},
    onTestAiConnection: () -> Unit = {},
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit = {},
    onBack: () -> Unit
) {
    androidx.compose.runtime.LaunchedEffect(Unit) {
        onRefreshAppCheck()
    }
    SettingsSubScaffold("Writing assist", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                AiVerificationBridgeCard(
                    status = appCheckStatus,
                    aiTestState = aiTestState,
                    onRefresh = onRefreshAppCheck,
                    onApplyToken = onApplyCustomToken,
                    onResetToken = onResetAppCheckToken,
                    onTestConnection = onTestAiConnection
                )
            }

            item {
                SectionLabel("Active AI Assistant")
                SettingsGroupCard {
                    listOf(
                        "Neon" to "⚡ Neon — expressive, creative, and engaging AI responses",
                        "Helium" to "🚀 Helium — ultra-fast, concise, and smart direct replies"
                    ).forEachIndexed { idx, (persona, desc) ->
                        if (idx > 0) SettingsRowDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateSettings { it.copy(aiAssistantPersona = persona) } }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.aiAssistantPersona == persona,
                                onClick = { onUpdateSettings { it.copy(aiAssistantPersona = persona) } }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(persona, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                SectionLabel("Auto Pilot & Crazy Auto Pilot")
                SettingsGroupCard {
                    SettingsToggleRow(
                        title = "Auto Pilot Active ✈️",
                        subtitle = "Smart calm contextual reply glow on keyboard toolbar",
                        checked = settings.autoPilotActive,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoPilotActive = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Crazy Auto Pilot 🔥",
                        subtitle = "High-energy spontaneous mode with fiery animations & chaos meter",
                        checked = settings.crazyAutoPilotActive,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(crazyAutoPilotActive = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Review draft before inserting",
                        subtitle = "Preview the streamed reply in the glowing top bar before typing",
                        checked = settings.autoPilotReviewBeforeInsert,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoPilotReviewBeforeInsert = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Auto-Send without tapping Send 🚀",
                        subtitle = "When enabled, Auto Pilot types the reply and sends it automatically in chat apps",
                        checked = settings.autoPilotAutoSend,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoPilotAutoSend = v) } }
                    )
                    SettingsRowDivider()
                    val chatCtx = androidx.compose.ui.platform.LocalContext.current
                    val readerEnabled = com.example.ime.SmartKeyChatReaderService.isServiceEnabled(chatCtx)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { com.example.ime.SmartKeyChatReaderService.openAccessibilitySettings(chatCtx) }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("On-Screen Chat Reader", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = if (readerEnabled) {
                                    "Connected — reads visible messages in WhatsApp, Telegram & chats (in memory only)"
                                } else {
                                    "Tap to enable Accessibility permission so AI reads the live chat & targets specific messages"
                                },
                                fontSize = 12.sp,
                                color = if (readerEnabled) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = { com.example.ime.SmartKeyChatReaderService.openAccessibilitySettings(chatCtx) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(if (readerEnabled) "Active" else "Enable", fontSize = 12.sp)
                        }
                    }
                    SettingsRowDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Crazy Chaos Level 🔥", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = when (settings.autoPilotChaosLevel.coerceIn(1, 3)) {
                                    1 -> "Spicy (1)"
                                    2 -> "Wild (2)"
                                    else -> "Maximum (3)"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Slider(
                            value = settings.autoPilotChaosLevel.coerceIn(1, 3).toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(autoPilotChaosLevel = v.toInt().coerceIn(1, 3)) } },
                            valueRange = 1f..3f,
                            steps = 1
                        )
                        Text(
                            text = "Total Auto Pilot replies generated: ${settings.autoPilotRepliesCount}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("AI Writing Assist & Auto Pilot", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "SmartKey Writing Assist helps rewrite, polish, summarise, and craft natural contextual replies in English and Arabic.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiVerificationBridgeCard(
    status: com.example.firebase.AppCheckBridgeStatus,
    aiTestState: com.example.viewmodel.AiTestUiState,
    onRefresh: () -> Unit,
    onApplyToken: (String) -> Unit,
    onResetToken: () -> Unit,
    onTestConnection: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tokenInput by remember(status.customToken) { mutableStateOf(status.customToken.orEmpty()) }
    val tokenText = status.activeToken?.takeIf { it.isNotBlank() }

    Column {
        SectionLabel("App Check Debug Token")
        SettingsGroupCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "App Check",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("جسر التحقق للذكاء الاصطناعي", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(status.activeMode, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (status.tokenSource.isNotBlank()) {
                                Text("المصدر: ${status.tokenSource}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh token")
                    }
                }

                // Active Token Display + Copy button
                val activeTokenError = tokenText?.let { com.example.firebase.validateDebugToken(it) }
                val inputTokenError = com.example.firebase.validateDebugToken(tokenInput)
                val suggestedFix = com.example.firebase.suggestFixedDebugToken(tokenInput)
                    ?: tokenText?.let { com.example.firebase.suggestFixedDebugToken(it) }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (activeTokenError != null) MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "التوكن النشط:",
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (tokenText != null) {
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                        cm?.setPrimaryClip(android.content.ClipData.newPlainText("App Check Debug Token", tokenText))
                                        Toast.makeText(context, "تم نسخ التوكن", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy token", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        androidx.compose.foundation.text.selection.SelectionContainer {
                            Text(
                                text = tokenText ?: "غير متوفر بعد (أعد الفتح بعد فك القفل)",
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                                color = if (activeTokenError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Paste custom token input (Monospace so 1 vs l and 0 vs O are unmistakable)
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text("لصق Debug Token مخصص", fontSize = 12.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.5.sp
                    ),
                    isError = inputTokenError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val displayError = inputTokenError ?: activeTokenError
                if (displayError != null) {
                    Text(
                        text = "⚠️ $displayError",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (suggestedFix != null) {
                    OutlinedButton(
                        onClick = {
                            tokenInput = suggestedFix
                            onApplyToken(suggestedFix)
                            Toast.makeText(context, "تم تصحيح وتطبيق التوكن — جرّب الاختبار الآن", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "تصحيح تلقائي إلى: ${suggestedFix.take(24)}…",
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        enabled = tokenInput.isNotBlank() && inputTokenError == null,
                        onClick = {
                            onApplyToken(tokenInput)
                            Toast.makeText(context, "تم حفظ وتطبيق التوكن", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Apply", fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            tokenInput = ""
                            onResetToken()
                            Toast.makeText(context, "تم إعادة التعيين للوضع الافتراضي", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset", fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = onTestConnection,
                    enabled = aiTestState !is com.example.viewmodel.AiTestUiState.Testing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (aiTestState is com.example.viewmodel.AiTestUiState.Testing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("جاري اختبار الاتصال...", fontSize = 13.sp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("اختبار اتصال الذكاء الاصطناعي", fontSize = 13.sp)
                    }
                }

                when (aiTestState) {
                    is com.example.viewmodel.AiTestUiState.Success -> Text(
                        text = "✅ ${aiTestState.message}",
                        fontSize = 12.sp,
                        color = Color(0xFF16A34A)
                    )
                    is com.example.viewmodel.AiTestUiState.Error -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "❌ ${aiTestState.message}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                        if (aiTestState.message.contains("App Check", ignoreCase = true) ||
                            aiTestState.message.contains("invalid", ignoreCase = true)
                        ) {
                            Text(
                                text = "تأكد إن التوكن بدون أخطاء كتابة (l ≠ 1 و O ≠ 0) وإنه مضاف بنفس الحروف في Firebase Console ← App Check ← Manage debug tokens، وبعدين أعد تشغيل التطبيق.",
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreativeStudioScreen(
    pairs: List<String>,
    caption: String,
    isLoading: Boolean,
    error: String?,
    onGenerate: (String) -> Unit,
    onInsertPair: (String) -> Unit,
    onBack: () -> Unit
) {
    var topic by remember { mutableStateOf("Coffee & rainy morning") }
    val presets = listOf("Ramadan night", "Birthday party", "Coding late", "Summer beach", "Good morning", "Love & gratitude")

    SettingsSubScaffold("Creative studio", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("AI Emoji Pair Studio", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        }
                        OutlinedTextField(
                            value = topic,
                            onValueChange = { topic = it },
                            label = { Text("Mood or topic (EN / AR)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            presets.forEach { preset ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.clickable {
                                        topic = preset
                                        onGenerate(preset)
                                    }
                                ) {
                                    Text(
                                        text = preset,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { onGenerate(topic) },
                            enabled = !isLoading && topic.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Generating...")
                            } else {
                                Text("Generate Emoji Pairs")
                            }
                        }
                    }
                }
            }
            if (!error.isNullOrBlank()) {
                item {
                    Text(error, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                }
            }
            if (pairs.isNotEmpty()) {
                item {
                    SettingsGroupCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (caption.isNotBlank()) {
                                Text(caption, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                pairs.forEach { combo ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        modifier = Modifier.clickable { onInsertPair(combo) }
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                            EmojiGlyph(
                                                emoji = combo,
                                                size = 30.dp,
                                                fallbackFontSize = 24.sp,
                                                emojiStyle = EmojiVisualStyle.IOS_GLOSSY
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Tap any emoji pair to insert it directly into your text.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceInputSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Voice input", onBack) {
        SettingsGroupCard {
            SettingsToggleRow(
                title = "Enable Voice input key",
                subtitle = "Uses Android SpeechRecognizer for English & Arabic dictation",
                checked = settings.voiceInputEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(voiceInputEnabled = v) } }
            )
        }
    }
}

@Composable
fun HandwritingSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Handwriting", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionLabel("Recognition language")
            SettingsGroupCard {
                listOf("Auto (EN / AR)", "English (UK)", "العربية").forEachIndexed { idx, lang ->
                    if (idx > 0) SettingsRowDivider()
                    RadioSelectionRow(
                        label = lang,
                        selected = settings.handwritingLanguage == lang,
                        onSelect = { onUpdateSettings { it.copy(handwritingLanguage = lang) } }
                    )
                }
            }
            SettingsGroupCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Pen stroke thickness: ${settings.handwritingStrokeWidth.toInt()}px")
                    Slider(
                        value = settings.handwritingStrokeWidth,
                        onValueChange = { v -> onUpdateSettings { it.copy(handwritingStrokeWidth = v) } },
                        valueRange = 4f..16f
                    )
                }
            }
        }
    }
}

@Composable
fun TranslationSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    val langs = listOf("English", "العربية", "French", "Spanish", "German", "Turkish")
    SettingsSubScaffold("Translation", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionLabel("Default target language")
            SettingsGroupCard {
                langs.forEachIndexed { idx, lang ->
                    if (idx > 0) SettingsRowDivider()
                    RadioSelectionRow(
                        label = lang,
                        selected = settings.translationTargetLang == lang,
                        onSelect = { onUpdateSettings { it.copy(translationTargetLang = lang) } }
                    )
                }
            }
        }
    }
}

@Composable
fun ThirdPartyContentSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    SettingsSubScaffold("Select third-party content", onBack) {
        SettingsGroupCard {
            SettingsToggleRow(
                title = "Extended emoji search",
                subtitle = "Search bilingual English & Arabic emoji keywords",
                checked = settings.thirdPartyEmojiSearch,
                onCheckedChange = { v -> onUpdateSettings { it.copy(thirdPartyEmojiSearch = v) } }
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Emoji pair stickers",
                subtitle = "Include sticker combos in emoji panel",
                checked = settings.thirdPartyStickers,
                onCheckedChange = { v -> onUpdateSettings { it.copy(thirdPartyStickers = v) } }
            )
        }
    }
}

@Composable
fun PermissionsSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    SettingsSubScaffold("Permissions", onBack) {
        SettingsGroupCard {
            SettingsNavRow(
                title = "Microphone",
                subtitle = if (hasMic) "Granted — used only when you tap Voice input" else "Not granted — requested on first Voice input tap",
                onClick = {}
            )
            SettingsRowDivider()
            SettingsNavRow(
                title = "Internet",
                subtitle = "Used for Smart Writing Assist, Live Translation & Handwriting recognition",
                onClick = {}
            )
            SettingsRowDivider()
            SettingsNavRow(
                title = "Vibration",
                subtitle = "Used for tactile keypress feedback",
                onClick = {}
            )
        }
    }
}

@Composable
fun AboutSettingsScreen(onBack: () -> Unit) {
    SettingsSubScaffold("About SmartKey", onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SettingsGroupCard {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SmartKey Keyboard", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Version 1.0.0", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text(
                        "Bilingual English (UK) & Arabic (العربية) keyboard featuring 450+ emojis, Emoji Pairs, Writing Assist, Live Translation, Handwriting, Clipboard Manager, One-Handed & Split modes, and full system InputMethodService integration.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }
            SettingsGroupCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "المطور / Developer",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "imad alnasme & عماد النسمة",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun NowNudgeSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    var fullName by remember(settings.personalFullName) { mutableStateOf(settings.personalFullName) }
    var email by remember(settings.personalEmail) { mutableStateOf(settings.personalEmail) }
    var phone by remember(settings.personalPhone) { mutableStateOf(settings.personalPhone) }
    var address by remember(settings.personalAddress) { mutableStateOf(settings.personalAddress) }
    var passport by remember(settings.personalPassport) { mutableStateOf(settings.personalPassport) }
    val context = LocalContext.current

    SettingsSubScaffold("Now nudge", onBack) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Private on-device intelligence",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Now nudge suggests your copied text once, detects maps/calendar actions, and autofills form fields like your name, email, or passport number. Your personal data stays strictly on this device and is never uploaded.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {
                SectionLabel("Suggestions")
                SettingsGroupCard {
                    SettingsToggleRow(
                        title = "One-time copy paste pill",
                        subtitle = "Show a glowing pill once when you copy text or screenshots; disappears on paste or any keypress",
                        checked = settings.oneTimeCopyPastePill,
                        testTag = "opt_one_time_copy_pill",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(oneTimeCopyPastePill = v) } }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Now nudge autofill & actions",
                        subtitle = "Suggest saved personal info in forms plus Maps & Calendar shortcuts",
                        checked = settings.nowNudgeEnabled,
                        testTag = "opt_now_nudge_enabled",
                        onCheckedChange = { v -> onUpdateSettings { it.copy(nowNudgeEnabled = v) } }
                    )
                }
            }

            item {
                SectionLabel("Personal data (saved locally only)")
                SettingsGroupCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full name / الاسم") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email address / البريد الإلكتروني") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone number / رقم الهاتف") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address / العنوان") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = passport,
                            onValueChange = { passport = it },
                            label = { Text("Passport / ID number / رقم الجواز") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        personalFullName = fullName.trim(),
                                        personalEmail = email.trim(),
                                        personalPhone = phone.trim(),
                                        personalAddress = address.trim(),
                                        personalPassport = passport.trim()
                                    )
                                }
                                Toast.makeText(context, "تم الحفظ محلياً على جهازك", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_personal_data_button")
                        ) {
                            Text("Save on device")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioSelectionRow(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Spacer(Modifier.width(12.dp))
        Text(text = label, fontSize = 16.sp)
    }
}
