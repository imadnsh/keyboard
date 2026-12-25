package com.example.ui.settings

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.widget.Toast
import androidx.compose.material.icons.filled.Share
import com.example.data.DownloadedTtfCandidate
import com.example.data.IosEmojiFontManager
import com.example.data.IosEmojiFontState
import com.example.data.IosTypographyFontManager
import com.example.data.IosTypographyFontState
import com.example.data.KeyboardSettings
import com.example.data.OutputFontStyle
import com.example.ui.keyboard.EmojiGlyph
import com.example.ui.theme.EmojiVisualStyle
import com.example.ui.theme.KeyboardKeycapFont
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private enum class IosColorTarget(val labelAr: String) {
    BACKGROUND("لون خلفية الكيبورد"),
    KEY("لون الأزرار"),
    SPECIAL_KEY("لون الأزرار الخاصة")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecialIosThemeSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fontState by IosEmojiFontManager.state.collectAsState()
    val typoState by IosTypographyFontManager.state.collectAsState()
    var previewArabic by remember { mutableStateOf(true) }
    var colorPickerTarget by remember { mutableStateOf<IosColorTarget?>(null) }
    var downloadCandidates by remember { mutableStateOf<List<DownloadedTtfCandidate>>(emptyList()) }

    val ttfPickerLauncher = rememberLauncherForActivityResult(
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
        downloadCandidates = IosEmojiFontManager.scanAccessibleDownloadsTtf(context)
    }

    val isDark = settings.iosSpecialDark
    val bgColor = Color(settings.iosBgColorArgb.toInt())
    val keyColor = Color(settings.iosKeyColorArgb.toInt())
    val specialColor = Color(settings.iosSpecialKeyColorArgb.toInt())

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Special iOS Theme",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "ثيم الآيفون الكامل وإيموجي Apple الآمنة",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live Authentic iOS Keyboard Preview pinned at top
            Surface(
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "معاينة مباشرة لثيم iOS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable { previewArabic = !previewArabic }
                        ) {
                            Text(
                                text = if (previewArabic) "AR • عربي" else "EN • English",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                    IosKeyboardPreviewCard(
                        bgColor = bgColor,
                        keyColor = keyColor,
                        specialKeyColor = specialColor,
                        bgAlpha = settings.iosBgAlpha,
                        keyAlpha = settings.iosKeyTransparency,
                        topCornerDp = if (settings.iosRoundedTopCorners) settings.iosTopCornerRadiusDp else 0f,
                        keyRadiusDp = settings.iosKeyRadiusDp,
                        keySpacingDp = settings.iosKeySpacingDp,
                        fontScale = settings.iosFontSizeScale,
                        shadowEnabled = settings.iosKeyShadow,
                        minimalTopBar = settings.iosMinimalTopBar,
                        isArabic = previewArabic
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Activate Special iOS Theme Toggle
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (settings.iosSpecialEnabled) {
                            Color(0xFF0A84FF).copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = if (settings.iosSpecialEnabled) {
                            BorderStroke(1.5.dp, Color(0xFF0A84FF))
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateSettings {
                                    val next = !it.iosSpecialEnabled
                                    it.copy(
                                        iosSpecialEnabled = next,
                                        customStyleEnabled = if (next) false else it.customStyleEnabled,
                                        emojiStyleOverride = if (next) EmojiVisualStyle.IOS_GLOSSY else it.emojiStyleOverride,
                                        keycapFont = if (next) KeyboardKeycapFont.IPHONE_SF else it.keycapFont
                                    )
                                }
                            }
                            .testTag("toggle_special_ios_theme")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تفعيل Special iOS Theme",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (settings.iosSpecialEnabled) {
                                        "مفعّل حالياً في الكيبورد الأساسي والتجربة"
                                    } else {
                                        "يطبق تصميم iOS الكامل وأزراره وإيموجي Apple فوراً"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(
                                checked = settings.iosSpecialEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings {
                                        it.copy(
                                            iosSpecialEnabled = enabled,
                                            customStyleEnabled = if (enabled) false else it.customStyleEnabled,
                                            emojiStyleOverride = if (enabled) EmojiVisualStyle.IOS_GLOSSY else it.emojiStyleOverride,
                                            keycapFont = if (enabled) KeyboardKeycapFont.IPHONE_SF else it.keycapFont
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                // Light vs Dark iOS Preset Selector (populates authentic iOS colors too!)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IosModeChoiceCard(
                            title = "iOS Light ☀️",
                            subtitle = "الأبيض الكلاسيكي (مثل الصور)",
                            swatchBg = Color(0xFFD5D8DF),
                            swatchKey = Color.White,
                            selected = !isDark,
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        iosSpecialEnabled = true,
                                        iosSpecialDark = false,
                                        customStyleEnabled = false,
                                        iosBgColorArgb = 0xFFD5D8DFL,
                                        iosKeyColorArgb = 0xFFFFFFFFL,
                                        iosSpecialKeyColorArgb = 0xFFADB3BEL,
                                        emojiStyleOverride = EmojiVisualStyle.IOS_GLOSSY
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        IosModeChoiceCard(
                            title = "iOS Dark 🌙",
                            subtitle = "الداكن الأنيق لليل",
                            swatchBg = Color(0xFF1C1C1E),
                            swatchKey = Color(0xFF424245),
                            selected = isDark,
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        iosSpecialEnabled = true,
                                        iosSpecialDark = true,
                                        customStyleEnabled = false,
                                        iosBgColorArgb = 0xFF1C1C1EL,
                                        iosKeyColorArgb = 0xFF424245L,
                                        iosSpecialKeyColorArgb = 0xFF2C2C2EL,
                                        emojiStyleOverride = EmojiVisualStyle.IOS_GLOSSY
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Authentic iOS Emoji Pack Downloader Card (ZERO external links or repo/filename details!)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "حزمة إيموجي مخصّصة (.ttf)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "اختر أي ملف .ttf من مجلد التنزيلات (يتم فحصه محلياً بأمان)",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = if (fontState is IosEmojiFontState.Ready) Icons.Default.CheckCircle else Icons.Default.VerifiedUser,
                                    contentDescription = "ملف آمن",
                                    tint = if (fontState is IosEmojiFontState.Ready) Color(0xFF16A34A) else Color(0xFF0A84FF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Live Emoji Preview Strip
                            val previewEmojis = listOf("😀", "😍", "😂", "🥳", "🤩", "😘", "🥹", "🤣")
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Color(0xFF1C1C1E) else Color(0xFFE5E7EB),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    previewEmojis.forEach { e ->
                                        EmojiGlyph(
                                            emoji = e,
                                            size = 28.dp,
                                            fallbackFontSize = 24.sp,
                                            emojiStyle = EmojiVisualStyle.IOS_GLOSSY
                                        )
                                    }
                                }
                            }

                            if (downloadCandidates.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "ملفات .ttf المكتشفة في التنزيلات:",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    downloadCandidates.take(4).forEach { cand ->
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    val ok = IosEmojiFontManager.importFontFromCandidate(context, cand)
                                                    if (ok) {
                                                        onUpdateSettings {
                                                            it.copy(
                                                                iosEmojiFontEnabled = true,
                                                                emojiStyleOverride = EmojiVisualStyle.IOS_GLOSSY
                                                            )
                                                        }
                                                        Toast.makeText(context, "تم تفعيل ${cand.name} ✓", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = String.format(Locale.US, "%s (%.1f MB)", cand.name, cand.sizeMb),
                                                fontSize = 12.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text("تفعيل", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            when (val st = fontState) {
                                is IosEmojiFontState.NotInstalled -> {
                                    Button(
                                        onClick = {
                                            ttfPickerLauncher.launch(IosEmojiFontManager.buildOpenDownloadsTtfIntent())
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("download_ios_emoji_font_btn")
                                    ) {
                                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("اختيار ملف .ttf من التنزيلات", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                is IosEmojiFontState.Importing -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        LinearProgressIndicator(
                                            progress = { st.progress },
                                            modifier = Modifier.fillMaxWidth().clip(CircleShape)
                                        )
                                        Text(
                                            text = "جاري فحص واستيراد ${st.fileName.ifBlank { ".ttf" }}...",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                is IosEmojiFontState.Ready -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = String.format(
                                                Locale.US,
                                                "مفحوص ومفعّل: %s (%.1f MB) ✓",
                                                st.fileName,
                                                st.sizeMb
                                            ),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF16A34A)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    ttfPickerLauncher.launch(IosEmojiFontManager.buildOpenDownloadsTtfIntent())
                                                },
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("تغيير ملف .ttf", fontSize = 12.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { IosEmojiFontManager.deleteFont(context) },
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("حذف", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                                is IosEmojiFontState.Error -> {
                                    Text(
                                        text = st.message,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Button(
                                        onClick = {
                                            ttfPickerLauncher.launch(IosEmojiFontManager.buildOpenDownloadsTtfIntent())
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("اختيار ملف .ttf آخر", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Authentic iPhone Typography Pack (SF Pro & SF Arabic TTF + Export for Samsung/Insta/FB)
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "خط الآيفون الأصلي (SF Pro & SF Arabic)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "يغيّر خط الكيبورد (آيفون أو سامسونج) مع دعم خط الكتابة لانستا وفيس",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = if (typoState is IosTypographyFontState.Ready) Icons.Default.CheckCircle else Icons.Default.VerifiedUser,
                                    contentDescription = "خط آمن",
                                    tint = if (typoState is IosTypographyFontState.Ready) Color(0xFF16A34A) else Color(0xFF0A84FF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Live bilingual preview using reactive iPhone font
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Color(0xFF1C1C1E) else Color.White,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "أهلاً بك • تصميم خط الآيفون العربي",
                                        fontFamily = KeyboardKeycapFont.IPHONE_SF.resolveReactiveFamily(isArabic = true),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDark) Color.White else Color(0xFF111827)
                                    )
                                    Text(
                                        text = "San Francisco Pro • 1234567890",
                                        fontFamily = KeyboardKeycapFont.IPHONE_SF.resolveReactiveFamily(isArabic = false),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDark) Color(0xFFD1D5DB) else Color(0xFF374151)
                                    )
                                }
                            }

                            when (val st = typoState) {
                                is IosTypographyFontState.Downloading -> {
                                    LinearProgressIndicator(
                                        progress = { st.progress },
                                        modifier = Modifier.fillMaxWidth().clip(CircleShape)
                                    )
                                    Text(
                                        text = st.stepLabel,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                is IosTypographyFontState.Ready -> {
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "مفعّل وآمن ✓ (%.1f MB • %s)",
                                            st.totalMb,
                                            listOfNotNull(
                                                if (st.hasArabic) "SF Arabic" else null,
                                                if (st.hasLatin) "SF Pro" else null
                                            ).joinToString(" + ")
                                        ),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF16A34A)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    val count = IosTypographyFontManager.exportFontsToDownloads(context)
                                                    if (count > 0) {
                                                        Toast.makeText(
                                                            context,
                                                            "تم حفظ ملفات .ttf في التنزيلات (SmartKey Fonts) لتطبيقها على السامسونج وانستا وفيس ✓",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    } else {
                                                        val share = IosTypographyFontManager.buildShareFontsIntent(context)
                                                        if (share != null) {
                                                            context.startActivity(Intent.createChooser(share, "تصدير خط الآيفون"))
                                                        }
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("حفظ TTF للسامسونج", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val share = IosTypographyFontManager.buildShareFontsIntent(context)
                                                if (share != null) {
                                                    context.startActivity(Intent.createChooser(share, "تطبيق عبر برنامج الخطوط"))
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = "مشاركة الخط", modifier = Modifier.size(16.dp))
                                        }
                                        OutlinedButton(
                                            onClick = { IosTypographyFontManager.deleteFonts(context) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "حذف الخط", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                else -> {
                                    if (st is IosTypographyFontState.Error) {
                                        Text(st.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                val ok = IosTypographyFontManager.downloadFonts(context)
                                                if (ok) {
                                                    onUpdateSettings {
                                                        it.copy(
                                                            keycapFont = KeyboardKeycapFont.IPHONE_SF,
                                                            outputFontStyle = if (it.outputFontStyle == OutputFontStyle.NORMAL) {
                                                                OutputFontStyle.IPHONE_SF_CLEAN
                                                            } else it.outputFontStyle
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("download_ios_typography_btn")
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("تحميل وتفعيل خط الآيفون (SF Pro + SF Arabic)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // FULL PARITY WITH SPECIAL SAMSUNG: Keyboard Size
                item {
                    CustomSliderCard(
                        title = "حجم الكيبورد",
                        percentText = "${(settings.iosHeightScale * 100).roundToInt()}%",
                        subtitle = "تصغير أو تكبير ارتفاع كيبورد iOS",
                        value = settings.iosHeightScale,
                        valueRange = 0.70f..1.30f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosHeightScale = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                // FULL PARITY WITH SPECIAL SAMSUNG: Custom Colors Section
                item {
                    Text(
                        text = "ألوان الكيبورد (iOS)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorPickerButtonRow(
                            label = "لون خلفية الكيبورد",
                            color = bgColor,
                            onClick = { colorPickerTarget = IosColorTarget.BACKGROUND },
                            testTag = "ios_pick_bg_color"
                        )
                        ColorPickerButtonRow(
                            label = "لون الأزرار",
                            color = keyColor,
                            onClick = { colorPickerTarget = IosColorTarget.KEY },
                            testTag = "ios_pick_key_color"
                        )
                        ColorPickerButtonRow(
                            label = "لون الأزرار الخاصة",
                            color = specialColor,
                            onClick = { colorPickerTarget = IosColorTarget.SPECIAL_KEY },
                            testTag = "ios_pick_special_color"
                        )
                    }
                }

                // FULL PARITY WITH SPECIAL SAMSUNG: Keyboard Design Section
                item {
                    Text(
                        text = "تصميم الكيبورد (iOS)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                item {
                    CustomSliderCard(
                        title = "شفافية الخلفية",
                        percentText = "${(settings.iosBgAlpha * 100).roundToInt()}%",
                        subtitle = "تحكم في شفافية خلفية الكيبورد",
                        value = settings.iosBgAlpha,
                        valueRange = 0.20f..1.0f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosBgAlpha = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "شفافية الأزرار",
                        percentText = "${(settings.iosKeyTransparency * 100).roundToInt()}%",
                        subtitle = "تحكم في شفافية الأزرار",
                        value = settings.iosKeyTransparency,
                        valueRange = 0.25f..1.0f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosKeyTransparency = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "قوة الضبابية",
                        percentText = "${(settings.iosBlurStrength * 100).roundToInt()}%",
                        subtitle = "تأثير الضبابية الزجاجية خلف نافذة iOS",
                        value = settings.iosBlurStrength,
                        valueRange = 0f..1f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosBlurStrength = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "استدارة الأزرار",
                        percentText = "${((settings.iosKeyRadiusDp / 24f) * 100).roundToInt()}%",
                        subtitle = "من مربع إلى دائري",
                        value = settings.iosKeyRadiusDp,
                        valueRange = 0f..24f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosKeyRadiusDp = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "استدارة الحافة العلوية",
                        percentText = "${((settings.iosTopCornerRadiusDp / 36f) * 100).roundToInt()}%",
                        subtitle = "استدارة أعلى الكيبورد",
                        value = settings.iosTopCornerRadiusDp,
                        valueRange = 0f..36f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosTopCornerRadiusDp = v, iosRoundedTopCorners = v > 0f, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "التباعد بين الأزرار",
                        percentText = "${(((settings.iosKeySpacingDp - 1f) / 9f) * 100).roundToInt()}%",
                        subtitle = "المسافة بين أزرار الكيبورد",
                        value = settings.iosKeySpacingDp,
                        valueRange = 1f..10f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosKeySpacingDp = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "حجم الحروف",
                        percentText = "${(settings.iosFontSizeScale * 100).roundToInt()}%",
                        subtitle = "تصغير أو تكبير الحروف",
                        value = settings.iosFontSizeScale,
                        valueRange = 0.80f..1.35f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(iosFontSizeScale = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                        }
                    )
                }

                // Shadow Toggle
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateSettings {
                                    it.copy(iosKeyShadow = !it.iosKeyShadow, iosSpecialEnabled = true, customStyleEnabled = false)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "الظل",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ظل ثلاثي الأبعاد تحت أزرار الآيفون",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.iosKeyShadow,
                                onCheckedChange = { v ->
                                    onUpdateSettings { it.copy(iosKeyShadow = v, iosSpecialEnabled = true, customStyleEnabled = false) }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = Color(0xFF16A34A),
                                    checkedThumbColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Extra Authentic iOS Layout Options
                item {
                    SettingsGroupCard {
                        SettingsToggleRow(
                            title = "تخطيط iOS بدون صف أرقام علوي",
                            subtitle = "يطابق تماماً شكل كيبورد الآيفون في الصور",
                            checked = settings.iosHideNumberRow,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(iosHideNumberRow = v) } }
                        )
                        SettingsRowDivider()
                        SettingsToggleRow(
                            title = "الحواف العلوية الدائرية",
                            subtitle = "مثل كيبورد iOS في واتساب وتلغرام",
                            checked = settings.iosRoundedTopCorners,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(iosRoundedTopCorners = v) } }
                        )
                        SettingsRowDivider()
                        SettingsToggleRow(
                            title = "شريط علوي مبسّط (⋮ | | 📋)",
                            subtitle = "نفس الشكل الهادئ الموجود بالصور",
                            checked = settings.iosMinimalTopBar,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(iosMinimalTopBar = v) } }
                        )
                        SettingsRowDivider()
                        SettingsToggleRow(
                            title = "تفعيل إيموجي iOS داخل الكيبورد",
                            subtitle = "استخدام حزمة إيموجي Apple في قسم الإيموجي",
                            checked = settings.iosEmojiFontEnabled,
                            onCheckedChange = { v ->
                                onUpdateSettings {
                                    it.copy(
                                        iosEmojiFontEnabled = v,
                                        emojiStyleOverride = if (v) EmojiVisualStyle.IOS_GLOSSY else null
                                    )
                                }
                            }
                        )
                    }
                }

                // Reset to Default Button
                item {
                    Button(
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    iosSpecialEnabled = true,
                                    customStyleEnabled = false,
                                    iosSpecialDark = false,
                                    iosBgColorArgb = 0xFFD5D8DFL,
                                    iosKeyColorArgb = 0xFFFFFFFFL,
                                    iosSpecialKeyColorArgb = 0xFFADB3BEL,
                                    iosHeightScale = 1.0f,
                                    iosFontSizeScale = 1.0f,
                                    iosBgAlpha = 1.0f,
                                    iosKeyTransparency = 1.0f,
                                    iosBlurStrength = 0.0f,
                                    iosKeyRadiusDp = 6f,
                                    iosTopCornerRadiusDp = 24f,
                                    iosKeySpacingDp = 4.5f,
                                    iosKeyShadow = true,
                                    iosRoundedTopCorners = true,
                                    iosMinimalTopBar = true,
                                    iosHideNumberRow = true,
                                    iosEmojiFontEnabled = true,
                                    emojiStyleOverride = EmojiVisualStyle.IOS_GLOSSY,
                                    keycapFont = KeyboardKeycapFont.IPHONE_SF
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("special_ios_reset_btn")
                    ) {
                        Text(
                            text = "الوضع الافتراضي (iOS)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    colorPickerTarget?.let { target ->
        val initial = when (target) {
            IosColorTarget.BACKGROUND -> bgColor
            IosColorTarget.KEY -> keyColor
            IosColorTarget.SPECIAL_KEY -> specialColor
        }
        HsvColorPickerDialog(
            title = "منتقي الألوان • ${target.labelAr}",
            initialColor = initial,
            onDismiss = { colorPickerTarget = null },
            onSelect = { chosen ->
                val argb = chosen.toArgb().toLong() and 0xFFFFFFFFL
                onUpdateSettings { s ->
                    when (target) {
                        IosColorTarget.BACKGROUND -> s.copy(iosBgColorArgb = argb, iosSpecialEnabled = true, customStyleEnabled = false)
                        IosColorTarget.KEY -> s.copy(iosKeyColorArgb = argb, iosSpecialEnabled = true, customStyleEnabled = false)
                        IosColorTarget.SPECIAL_KEY -> s.copy(iosSpecialKeyColorArgb = argb, iosSpecialEnabled = true, customStyleEnabled = false)
                    }
                }
                colorPickerTarget = null
            }
        )
    }
}

@Composable
private fun IosModeChoiceCard(
    title: String,
    subtitle: String,
    swatchBg: Color,
    swatchKey: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 2.dp else 0.75.dp,
            color = if (selected) Color(0xFF0A84FF) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        ),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                    .background(swatchBg)
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(swatchKey)
                        )
                    }
                }
            }
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun IosKeyboardPreviewCard(
    bgColor: Color,
    keyColor: Color,
    specialKeyColor: Color,
    bgAlpha: Float,
    keyAlpha: Float,
    topCornerDp: Float,
    keyRadiusDp: Float,
    keySpacingDp: Float,
    fontScale: Float,
    shadowEnabled: Boolean,
    minimalTopBar: Boolean,
    isArabic: Boolean
) {
    val bgIsDark = bgColor.luminance() < 0.45f
    val keyText = if (keyColor.luminance() > 0.52f) Color(0xFF111827) else Color.White
    val specialText = if (specialKeyColor.luminance() > 0.52f) Color(0xFF111827) else Color.White
    val lipColor = if (shadowEnabled) {
        if (bgIsDark) Color(0xFF111112) else Color(0xFF8C9199)
    } else Color.Transparent
    val iconTint = if (bgIsDark) Color(0xFFD1D5DB) else Color(0xFF4B5563)

    val trayShape = RoundedCornerShape(
        topStart = topCornerDp.coerceIn(0f, 36f).dp,
        topEnd = topCornerDp.coerceIn(0f, 36f).dp,
        bottomStart = 12.dp,
        bottomEnd = 12.dp
    )
    val gap = keySpacingDp.coerceIn(1f, 8f).dp
    val radius = keyRadiusDp.coerceIn(0f, 18f).dp

    val rows = if (isArabic) {
        listOf(
            listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
            listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
            listOf("ذ", "ء", "ؤ", "ر", "ى", "ة", "و", "ز", "ظ", "د")
        )
    } else {
        listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("z", "x", "c", "v", "b", "n", "m")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(trayShape)
            .background(bgColor.copy(alpha = bgAlpha.coerceIn(0.2f, 1f)))
            .border(0.5.dp, Color.Gray.copy(alpha = 0.2f), trayShape)
            .padding(horizontal = 5.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        if (minimalTopBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(44.dp)) {
                    Box(Modifier.width(1.dp).height(14.dp).background(iconTint.copy(alpha = 0.35f)))
                    Box(Modifier.width(1.dp).height(14.dp).background(iconTint.copy(alpha = 0.35f)))
                }
                Icon(Icons.Default.ContentPaste, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
        }

        rows.forEachIndexed { idx, keys ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = if (!isArabic && idx == 1) 14.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                keys.forEach { k ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(29.dp)
                            .clip(RoundedCornerShape(radius))
                            .background(lipColor)
                            .padding(bottom = if (shadowEnabled) 1.5.dp else 0.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(radius))
                                .background(keyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)))
                        ) {
                            Text(
                                text = k,
                                color = keyText,
                                fontSize = (13f * fontScale).coerceIn(10f, 17f).sp,
                                fontFamily = KeyboardKeycapFont.IPHONE_SF.resolveReactiveFamily(isArabic),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (idx == 2) {
                    Box(
                        modifier = Modifier
                            .weight(1.35f)
                            .height(29.dp)
                            .clip(RoundedCornerShape(radius))
                            .background(lipColor)
                            .padding(bottom = if (shadowEnabled) 1.5.dp else 0.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(radius))
                                .background(specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = null, tint = specialText, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Bottom row matching authentic iOS screenshots (١٢٣ | 😊🎙 | 🌐 | space | ◌ً/. | ↵)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            IosKeyBox(
                text = if (isArabic) "١٢٣" else "123",
                bg = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                lip = lipColor,
                shadowEnabled = shadowEnabled,
                radiusDp = radius.value,
                textColor = specialText,
                modifier = Modifier.weight(1.25f)
            )
            IosIconKeyBox(
                bg = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                lip = lipColor,
                shadowEnabled = shadowEnabled,
                radiusDp = radius.value,
                modifier = Modifier.weight(0.95f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Icon(
                        Icons.Default.SentimentSatisfiedAlt,
                        contentDescription = null,
                        tint = specialText,
                        modifier = Modifier.size(15.dp).align(Alignment.Center)
                    )
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = null,
                        tint = specialText.copy(alpha = 0.72f),
                        modifier = Modifier.size(8.dp).align(Alignment.BottomEnd).padding(end = 2.dp, bottom = 1.dp)
                    )
                }
            }
            IosIconKeyBox(
                bg = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                lip = lipColor,
                shadowEnabled = shadowEnabled,
                radiusDp = radius.value,
                modifier = Modifier.weight(0.95f)
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = specialText, modifier = Modifier.size(15.dp))
            }
            IosKeyBox(
                text = if (isArabic) "مسافة" else "space",
                bg = keyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                lip = lipColor,
                shadowEnabled = shadowEnabled,
                radiusDp = radius.value,
                textColor = keyText,
                modifier = Modifier.weight(3.2f)
            )
            IosKeyBox(
                text = if (isArabic) "\u25CC\u064B" else ".",
                bg = keyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                lip = lipColor,
                shadowEnabled = shadowEnabled,
                radiusDp = radius.value,
                textColor = keyText,
                modifier = Modifier.weight(0.95f)
            )
            IosIconKeyBox(
                bg = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                lip = lipColor,
                shadowEnabled = shadowEnabled,
                radiusDp = radius.value,
                modifier = Modifier.weight(1.3f)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardReturn, contentDescription = null, tint = specialText, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun IosKeyBox(
    text: String,
    bg: Color,
    lip: Color,
    shadowEnabled: Boolean,
    radiusDp: Float,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(31.dp)
            .clip(RoundedCornerShape(radiusDp.dp))
            .background(lip)
            .padding(bottom = if (shadowEnabled) 1.5.dp else 0.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(radiusDp.dp))
                .background(bg)
        ) {
            Text(text, color = textColor, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun IosIconKeyBox(
    bg: Color,
    lip: Color,
    shadowEnabled: Boolean,
    radiusDp: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .height(31.dp)
            .clip(RoundedCornerShape(radiusDp.dp))
            .background(lip)
            .padding(bottom = if (shadowEnabled) 1.5.dp else 0.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(radiusDp.dp))
                .background(bg)
        ) {
            content()
        }
    }
}
