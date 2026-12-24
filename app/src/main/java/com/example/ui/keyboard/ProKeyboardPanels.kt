package com.example.ui.keyboard

import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IosTypographyFontManager
import com.example.data.IosTypographyFontState
import com.example.data.KeyboardFontEngine
import com.example.data.KeyboardLanguage
import com.example.data.OutputFontStyle
import com.example.ui.theme.KeyboardKeycapFont
import com.example.ui.theme.KeyboardPalette
import kotlinx.coroutines.launch

@Composable
fun FontChangerPanel(
    palette: KeyboardPalette,
    selectedKeycapFont: KeyboardKeycapFont,
    selectedOutputFont: OutputFontStyle,
    onSelectKeycapFont: (KeyboardKeycapFont) -> Unit,
    onSelectOutputFont: (OutputFontStyle) -> Unit,
    onCommitSymbol: (String) -> Unit,
    onCloseToAlpha: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val iosTypoState by IosTypographyFontManager.state.collectAsState()

    LaunchedEffect(Unit) {
        IosTypographyFontManager.ensureLoaded(context)
    }

    var selectedCategory by remember {
        androidx.compose.runtime.mutableStateOf(com.example.data.OutputFontCategory.ALL)
    }
    val filteredStyles = remember(selectedCategory) {
        if (selectedCategory == com.example.data.OutputFontCategory.ALL) {
            OutputFontStyle.entries
        } else {
            OutputFontStyle.entries.filter { it.category == selectedCategory || it == OutputFontStyle.NORMAL }
        }
    }
    val fontRows = filteredStyles.chunked(3)
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FontDownload,
                    contentDescription = null,
                    tint = palette.accentBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "الخطوط (${OutputFontStyle.entries.size})",
                    color = palette.keyText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (selectedOutputFont != OutputFontStyle.NORMAL || selectedKeycapFont != KeyboardKeycapFont.MODERN_DEFAULT) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.keyBackground,
                        modifier = Modifier
                            .height(26.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectOutputFont(OutputFontStyle.NORMAL)
                                onSelectKeycapFont(KeyboardKeycapFont.MODERN_DEFAULT)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text("إعادة", color = palette.keyHintText, fontSize = 11.sp)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.modifierKeyBackground,
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onCloseToAlpha)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "إغلاق الخطوط",
                            tint = palette.accentBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text("ABC", color = palette.keyText, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Category Filter Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
        ) {
            items(com.example.data.OutputFontCategory.entries) { category ->
                val isCatSelected = category == selectedCategory
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCatSelected) palette.accentBlue.copy(alpha = 0.25f) else palette.keyBackground,
                    border = BorderStroke(
                        width = if (isCatSelected) 1.dp else 0.7.dp,
                        color = if (isCatSelected) palette.accentBlue else palette.dividerColor.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedCategory = category }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = category.label,
                            color = if (isCatSelected) palette.accentBlue else palette.keyText,
                            fontSize = 11.sp,
                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        ) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(top = 3.dp, bottom = 10.dp, end = 6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Featured iPhone Font Quick Card (Compact so font grid shows immediately!)
                item {
                    val isIphoneComboActive = selectedKeycapFont == KeyboardKeycapFont.IPHONE_SF &&
                        (selectedOutputFont == OutputFontStyle.IPHONE_SF_CLEAN ||
                            selectedOutputFont == OutputFontStyle.IPHONE_SF_BOLD ||
                            selectedOutputFont == OutputFontStyle.IPHONE_ARABIC_CLEAN ||
                            selectedOutputFont == OutputFontStyle.IPHONE_ARABIC_BOLD)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.accentBlue.copy(alpha = if (isIphoneComboActive) 0.22f else 0.12f),
                        border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = if (isIphoneComboActive) 0.85f else 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "خط الآيفون (SF Pro & SF Arabic)",
                                        color = palette.keyText,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = KeyboardKeycapFont.IPHONE_SF.resolveReactiveFamily(isArabic = true),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "يشتغل بثيم السامسونج + انستا وفيس",
                                        color = palette.keyHintText,
                                        fontSize = 9.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = palette.accentBlue,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable {
                                            onSelectKeycapFont(KeyboardKeycapFont.IPHONE_SF)
                                            onSelectOutputFont(OutputFontStyle.IPHONE_SF_CLEAN)
                                            Toast.makeText(
                                                context,
                                                "تم تفعيل خط الآيفون للأزرار وللكتابة في انستا وفيس ✓",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .testTag("apply_iphone_font_combo_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 9.dp)) {
                                        Text(
                                            text = if (isIphoneComboActive) "مفعّل ✓" else "تفعيل",
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            when (val st = iosTypoState) {
                                is IosTypographyFontState.Downloading -> {
                                    LinearProgressIndicator(
                                        progress = { st.progress },
                                        modifier = Modifier.fillMaxWidth().clip(CircleShape)
                                    )
                                    Text(st.stepLabel, color = palette.accentBlue, fontSize = 9.5.sp)
                                }
                                is IosTypographyFontState.Ready -> {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(12.dp))
                                        Text(
                                            text = "حزمة SF الحقيقية جاهزة وآمنة ✓",
                                            color = Color(0xFF16A34A),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                else -> {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.keyBackground,
                                        border = BorderStroke(0.75.dp, palette.accentBlue.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                scope.launch {
                                                    val ok = IosTypographyFontManager.downloadFonts(context)
                                                    if (ok) {
                                                        onSelectKeycapFont(KeyboardKeycapFont.IPHONE_SF)
                                                        Toast.makeText(context, "تم تحميل خط الآيفون وتفعيله ✓", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 8.dp)
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = if (st is IosTypographyFontState.Error) "${st.message} • إعادة" else "تحميل حزمة SF Arabic & SF Pro",
                                                color = palette.accentBlue,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

            // Section 1: Output Typing Font (real Unicode transformation across Instagram, Facebook, WhatsApp!)
            item {
                Text(
                    text = "خط الكتابة الفعلي في انستا وفيس وكل التطبيقات (${filteredStyles.size} خط)",
                    color = palette.keyHintText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            items(fontRows) { rowStyles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowStyles.forEach { style ->
                        val isSelected = style == selectedOutputFont
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) palette.accentBlue.copy(alpha = 0.24f) else palette.keyBackground,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) palette.accentBlue else palette.dividerColor.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectOutputFont(style) }
                                .testTag("output_font_${style.name.lowercase()}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = style.samplePreview,
                                    color = palette.keyText,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = style.displayName,
                                    color = if (isSelected) palette.accentBlue else palette.keyHintText,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    repeat(3 - rowStyles.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Section 2: Real Keycap Font Family (TTF typefaces on keys — works on Samsung theme & iOS theme!)
            item {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "خط أزرار الكيبورد (يشتغل على ثيم سامسونج وآيفون)",
                    color = palette.keyHintText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(KeyboardKeycapFont.entries) { font ->
                        val selected = font == selectedKeycapFont
                        val resolvedFam = font.resolveReactiveFamily(
                            isArabic = font == KeyboardKeycapFont.IPHONE_SF ||
                                font == KeyboardKeycapFont.TAJAWAL_ROUND ||
                                font == KeyboardKeycapFont.AMIRI_NASKH
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) palette.accentBlue.copy(alpha = 0.25f) else palette.modifierKeyBackground,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 0.75.dp,
                                color = if (selected) palette.accentBlue else palette.dividerColor.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectKeycapFont(font) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = font.previewSample,
                                    color = palette.keyText,
                                    fontFamily = resolvedFam,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = font.displayName.substringBefore(" "),
                                    color = if (selected) palette.accentBlue else palette.keyHintText,
                                    fontSize = 10.sp
                                )
                                if (selected) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.Check, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Arabic Tashkeel & Pro Symbols quick strip
            item {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "تشكيل سريع وزخارف احترافية",
                    color = palette.keyHintText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyboardFontEngine.quickArabicTashkeel.forEach { (mark, name) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.keyBackground,
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onCommitSymbol(mark) }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text(
                                    text = "ب$mark  $name",
                                    color = palette.keyText,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KeyboardFontEngine.proDecorSymbols.forEach { sym ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.modifierKeyBackground,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onCommitSymbol(sym) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(sym, color = palette.keyText, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
            }
            // Subtle right-edge scroll indicator bar when list overflows
            val totalItems = listState.layoutInfo.totalItemsCount
            val visibleItems = listState.layoutInfo.visibleItemsInfo.size
            if (totalItems > visibleItems && totalItems > 0) {
                val fraction = (listState.firstVisibleItemIndex.toFloat() / (totalItems - visibleItems).coerceAtLeast(1)).coerceIn(0f, 1f)
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp)
                        .width(3.dp)
                ) {
                    val corner = androidx.compose.ui.geometry.CornerRadius(size.width / 2f, size.width / 2f)
                    drawRoundRect(
                        color = palette.dividerColor.copy(alpha = 0.25f),
                        cornerRadius = corner
                    )
                    val thumbH = (size.height * (visibleItems.toFloat() / totalItems.toFloat()).coerceIn(0.22f, 0.7f))
                    val thumbY = (size.height - thumbH) * fraction
                    drawRoundRect(
                        color = palette.accentBlue.copy(alpha = 0.78f),
                        topLeft = androidx.compose.ui.geometry.Offset(0f, thumbY),
                        size = androidx.compose.ui.geometry.Size(size.width, thumbH),
                        cornerRadius = corner
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceDictationPanel(
    palette: KeyboardPalette,
    activeLanguage: KeyboardLanguage,
    isListening: Boolean,
    partialText: String,
    voiceError: String?,
    onToggleListening: () -> Unit,
    onSwitchLanguageAndRestart: () -> Unit,
    onCloseToAlpha: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = palette.accentBlue.copy(alpha = 0.2f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onSwitchLanguageAndRestart)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (activeLanguage == KeyboardLanguage.ARABIC) {
                            "لغة الصوت: العربية (اضغط للتبديل)"
                        } else {
                            "Voice: English (Tap to switch)"
                        },
                        color = palette.accentBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            TextButton(onClick = onCloseToAlpha) {
                Icon(Icons.Default.Keyboard, contentDescription = null, tint = palette.keyText, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Keyboard", color = palette.keyText, fontSize = 12.sp)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isListening) palette.accentBlue else palette.modifierKeyBackground,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (isListening) Color.White.copy(alpha = 0.65f) else palette.dividerColor
                ),
                modifier = Modifier
                    .size(74.dp)
                    .scale(if (isListening) pulseScale else 1f)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleListening)
                    .testTag("voice_panel_mic_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Start listening",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Text(
                text = when {
                    voiceError != null -> voiceError
                    isListening && activeLanguage == KeyboardLanguage.ARABIC -> "تحدّث الآن بالعربية..."
                    isListening -> "Speak now in English..."
                    activeLanguage == KeyboardLanguage.ARABIC -> "اضغط المايك للتحدث بالعربية"
                    else -> "Tap mic to speak in English"
                },
                color = if (voiceError != null) Color(0xFFFCA5A5) else palette.keyText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            if (partialText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.keyBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = partialText,
                        color = palette.keyText,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSwitchLanguageAndRestart,
                border = BorderStroke(1.dp, palette.dividerColor),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (activeLanguage == KeyboardLanguage.ARABIC) "Switch to English" else "التبديل للعربية",
                    color = palette.keyText,
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = {
                    if (isListening) onToggleListening()
                    onCloseToAlpha()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue, contentColor = Color.White),
                modifier = Modifier.weight(1f)
            ) {
                Text("Done", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ResizeKeyboardOverlay(
    palette: KeyboardPalette,
    heightScale: Float,
    widthScale: Float,
    bottomOffsetDp: Float,
    onResize: (heightScale: Float, widthScale: Float, bottomOffsetDp: Float) -> Unit,
    onReset: () -> Unit,
    onDone: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    var liveHeight by remember { mutableFloatStateOf(heightScale) }
    var liveWidth by remember { mutableFloatStateOf(widthScale) }
    var liveBottom by remember { mutableFloatStateOf(bottomOffsetDp) }

    LaunchedEffect(heightScale, widthScale, bottomOffsetDp) {
        liveHeight = heightScale
        liveWidth = widthScale
        liveBottom = bottomOffsetDp
    }

    val currentOnResize by rememberUpdatedState(onResize)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        // Top Height Drag Bar
        Surface(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            color = palette.accentBlue.copy(alpha = 0.22f),
            border = BorderStroke(1.5.dp, palette.accentBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        change.consume()
                        liveHeight = (liveHeight - dragAmount / 440f).coerceIn(0.75f, 1.35f)
                        currentOnResize(liveHeight, liveWidth, liveBottom)
                    }
                }
                .testTag("resize_top_handle")
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag up or down to resize keyboard height",
                    tint = palette.accentBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "اسحب لتغيير الحجم • Height ${(liveHeight * 100).toInt()}% • Width ${(liveWidth * 100).toInt()}%",
                    color = palette.keyText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Live Keyboard Preview Frame with Left/Right Width Drag Handles + Floating Controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.trayBackground.copy(alpha = 0.4f))
        ) {
            content()

            // IMPORTANT: Use matchParentSize() so overlay controls NEVER inflate the Box height to full screen
            Box(modifier = Modifier.matchParentSize()) {
                // Translucent Resize Scrim + Glowing Blue Border
                Surface(
                    color = Color.Black.copy(alpha = 0.34f),
                    border = BorderStroke(2.dp, palette.accentBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {}

                // Left Width Drag Handle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(28.dp)
                        .fillMaxHeight()
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                liveWidth = (liveWidth - dragAmount / 240f).coerceIn(0.75f, 1.0f)
                                currentOnResize(liveHeight, liveWidth, liveBottom)
                            }
                        }
                        .testTag("resize_left_handle")
                ) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(palette.accentBlue)
                    )
                }

                // Right Width Drag Handle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(28.dp)
                        .fillMaxHeight()
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                liveWidth = (liveWidth + dragAmount / 240f).coerceIn(0.75f, 1.0f)
                                currentOnResize(liveHeight, liveWidth, liveBottom)
                            }
                        }
                        .testTag("resize_right_handle")
                ) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(palette.accentBlue)
                    )
                }

                // Center Floating Control Card (Reset + Height -/+ + Done)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xEE111827),
                    border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.7f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1F2937),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable {
                                    liveHeight = 1.0f
                                    liveWidth = 1.0f
                                    liveBottom = 0f
                                    onReset()
                                }
                                .testTag("resize_reset_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset keyboard size",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1F2937),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    liveHeight = (liveHeight - 0.05f).coerceIn(0.75f, 1.35f)
                                    currentOnResize(liveHeight, liveWidth, liveBottom)
                                }
                                .testTag("resize_height_minus")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("−", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = "H:${(liveHeight * 100).toInt()}% W:${(liveWidth * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1F2937),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    liveHeight = (liveHeight + 0.05f).coerceIn(0.75f, 1.35f)
                                    currentOnResize(liveHeight, liveWidth, liveBottom)
                                }
                                .testTag("resize_height_plus")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("+", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = onDone,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accentBlue,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("resize_done_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("تم", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Bottom Margin Lift Handle
        Surface(
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            color = palette.accentBlue.copy(alpha = 0.22f),
            border = BorderStroke(1.5.dp, palette.accentBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        change.consume()
                        liveBottom = (liveBottom - dragAmount / 2.5f).coerceIn(0f, 48f)
                        currentOnResize(liveHeight, liveWidth, liveBottom)
                    }
                }
                .testTag("resize_bottom_handle")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "اسحب لرفع الكيبورد من الأسفل (${liveBottom.toInt()} dp)",
                    color = palette.keyText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
