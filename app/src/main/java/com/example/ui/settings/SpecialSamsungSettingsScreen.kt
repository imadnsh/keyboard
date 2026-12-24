package com.example.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.KeyboardSettings
import kotlin.math.roundToInt

private enum class CustomColorTarget(val labelAr: String) {
    BACKGROUND("لون خلفية الكيبورد"),
    KEY("لون الأزرار"),
    SPECIAL_KEY("لون الأزرار الخاصة")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecialSamsungSettingsScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    BackHandler(onBack = onBack)

    var colorPickerTarget by remember { mutableStateOf<CustomColorTarget?>(null) }

    val bgColor = Color(settings.customBgColorArgb.toInt())
    val keyColor = Color(settings.customKeyColorArgb.toInt())
    val specialColor = Color(settings.customSpecialKeyColorArgb.toInt())

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Special Samsung",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "المظهر والحجم والألوان المخصصة",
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
            // Live interactive preview pinned at top
            Surface(
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SpecialSamsungLivePreview(
                        bgColor = bgColor,
                        keyColor = keyColor,
                        specialKeyColor = specialColor,
                        bgAlpha = settings.customBgAlpha,
                        keyAlpha = settings.keyTransparency,
                        topCornerDp = settings.customTopCornerRadiusDp,
                        keyRadiusDp = settings.customKeyRadiusDp,
                        keySpacingDp = settings.customKeySpacingDp,
                        fontScale = settings.fontSizeScale,
                        shadowEnabled = settings.customKeyShadow
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Enable toggle
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (settings.customStyleEnabled) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateSettings {
                                    val next = !it.customStyleEnabled
                                    it.copy(
                                        customStyleEnabled = next,
                                        iosSpecialEnabled = if (next) false else it.iosSpecialEnabled
                                    )
                                }
                            }
                            .testTag("toggle_special_samsung")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تفعيل Special Samsung",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (settings.customStyleEnabled) {
                                        "مفعّل حالياً على الكيبورد الأساسي والتجربة"
                                    } else {
                                        "اضغط لتطبيق ألوانك وتصميمك المخصص فوراً"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(
                                checked = settings.customStyleEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings {
                                        it.copy(
                                            customStyleEnabled = enabled,
                                            iosSpecialEnabled = if (enabled) false else it.iosSpecialEnabled
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                // Keyboard Size
                item {
                    CustomSliderCard(
                        title = "حجم الكيبورد",
                        percentText = "${(settings.heightScale * 100).roundToInt()}%",
                        subtitle = "تصغير أو تكبير ارتفاع الكيبورد",
                        value = settings.heightScale,
                        valueRange = 0.70f..1.30f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(heightScale = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                        }
                    )
                }

                // Keyboard Colors Section (matching screenshot)
                item {
                    Text(
                        text = "ألوان الكيبورد",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ColorPickerButtonRow(
                            label = "لون خلفية الكيبورد",
                            color = bgColor,
                            onClick = { colorPickerTarget = CustomColorTarget.BACKGROUND },
                            testTag = "pick_custom_bg_color"
                        )
                        ColorPickerButtonRow(
                            label = "لون الأزرار",
                            color = keyColor,
                            onClick = { colorPickerTarget = CustomColorTarget.KEY },
                            testTag = "pick_custom_key_color"
                        )
                        ColorPickerButtonRow(
                            label = "لون الأزرار الخاصة",
                            color = specialColor,
                            onClick = { colorPickerTarget = CustomColorTarget.SPECIAL_KEY },
                            testTag = "pick_custom_special_color"
                        )
                    }
                }

                // Keyboard Design Section (matching ALL sliders in the user's screenshot!)
                item {
                    Text(
                        text = "تصميم الكيبورد",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                item {
                    CustomSliderCard(
                        title = "شفافية الخلفية",
                        percentText = "${(settings.customBgAlpha * 100).roundToInt()}%",
                        subtitle = "تحكم في شفافية خلفية الكيبورد",
                        value = settings.customBgAlpha,
                        valueRange = 0.20f..1.0f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(customBgAlpha = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "شفافية الأزرار",
                        percentText = "${(settings.keyTransparency * 100).roundToInt()}%",
                        subtitle = "تحكم في شفافية الأزرار",
                        value = settings.keyTransparency,
                        valueRange = 0.25f..1.0f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(keyTransparency = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "قوة الضبابية",
                        percentText = "${(settings.customBlurStrength * 100).roundToInt()}%",
                        subtitle = "تأثير الضبابية الزجاجية خلف نافذة الكيبورد",
                        value = settings.customBlurStrength,
                        valueRange = 0f..1f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(customBlurStrength = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "استدارة الأزرار",
                        percentText = "${((settings.customKeyRadiusDp / 24f) * 100).roundToInt()}%",
                        subtitle = "من مربع إلى دائري",
                        value = settings.customKeyRadiusDp,
                        valueRange = 0f..24f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(customKeyRadiusDp = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "استدارة الحافة العلوية",
                        percentText = "${((settings.customTopCornerRadiusDp / 36f) * 100).roundToInt()}%",
                        subtitle = "استدارة أعلى الكيبورد",
                        value = settings.customTopCornerRadiusDp,
                        valueRange = 0f..36f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(customTopCornerRadiusDp = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "التباعد بين الأزرار",
                        percentText = "${(((settings.customKeySpacingDp - 1f) / 9f) * 100).roundToInt()}%",
                        subtitle = "المسافة بين أزرار الكيبورد",
                        value = settings.customKeySpacingDp,
                        valueRange = 1f..10f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(customKeySpacingDp = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                        }
                    )
                }

                item {
                    CustomSliderCard(
                        title = "حجم الحروف",
                        percentText = "${(settings.fontSizeScale * 100).roundToInt()}%",
                        subtitle = "تصغير أو تكبير الحروف",
                        value = settings.fontSizeScale,
                        valueRange = 0.80f..1.35f,
                        onValueChange = { v ->
                            onUpdateSettings { it.copy(fontSizeScale = v, customStyleEnabled = true, iosSpecialEnabled = false) }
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
                                    it.copy(customKeyShadow = !it.customKeyShadow, customStyleEnabled = true, iosSpecialEnabled = false)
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
                                    text = "تشغيل أو إيقاف ظل أزرار الكيبورد",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.customKeyShadow,
                                onCheckedChange = { v ->
                                    onUpdateSettings { it.copy(customKeyShadow = v, customStyleEnabled = true, iosSpecialEnabled = false) }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = Color(0xFF16A34A),
                                    checkedThumbColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Reset to Default Button
                item {
                    Button(
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    customStyleEnabled = true,
                                    iosSpecialEnabled = false,
                                    customBgColorArgb = 0xFFE6E8EEL,
                                    customKeyColorArgb = 0xFFFFFFFFL,
                                    customSpecialKeyColorArgb = 0xFFAAAEBAL,
                                    customBgAlpha = 1.0f,
                                    keyTransparency = 1.0f,
                                    customBlurStrength = 0.10f,
                                    customKeyRadiusDp = 8f,
                                    customTopCornerRadiusDp = 20f,
                                    customKeySpacingDp = 4f,
                                    heightScale = 1.0f,
                                    fontSizeScale = 1.0f,
                                    customKeyShadow = true
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("special_samsung_reset_btn")
                    ) {
                        Text(
                            text = "الوضع الافتراضي",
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
            CustomColorTarget.BACKGROUND -> bgColor
            CustomColorTarget.KEY -> keyColor
            CustomColorTarget.SPECIAL_KEY -> specialColor
        }
        HsvColorPickerDialog(
            title = "منتقي الألوان • ${target.labelAr}",
            initialColor = initial,
            onDismiss = { colorPickerTarget = null },
            onSelect = { chosen ->
                val argb = chosen.toArgb().toLong() and 0xFFFFFFFFL
                onUpdateSettings { s ->
                    when (target) {
                        CustomColorTarget.BACKGROUND -> s.copy(customBgColorArgb = argb, customStyleEnabled = true, iosSpecialEnabled = false)
                        CustomColorTarget.KEY -> s.copy(customKeyColorArgb = argb, customStyleEnabled = true, iosSpecialEnabled = false)
                        CustomColorTarget.SPECIAL_KEY -> s.copy(customSpecialKeyColorArgb = argb, customStyleEnabled = true, iosSpecialEnabled = false)
                    }
                }
                colorPickerTarget = null
            }
        )
    }
}

@Composable
internal fun ColorPickerButtonRow(
    label: String,
    color: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val textColor = if (color.luminance() > 0.52f) Color(0xFF111827) else Color.White
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color,
        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
internal fun CustomSliderCard(
    title: String,
    percentText: String,
    subtitle: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$title • $percentText",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF2196F3),
                    activeTrackColor = Color(0xFF2196F3)
                )
            )
        }
    }
}

@Composable
private fun SpecialSamsungLivePreview(
    bgColor: Color,
    keyColor: Color,
    specialKeyColor: Color,
    bgAlpha: Float,
    keyAlpha: Float,
    topCornerDp: Float,
    keyRadiusDp: Float,
    keySpacingDp: Float,
    fontScale: Float,
    shadowEnabled: Boolean
) {
    val trayShape = RoundedCornerShape(
        topStart = topCornerDp.dp,
        topEnd = topCornerDp.dp,
        bottomStart = 12.dp,
        bottomEnd = 12.dp
    )
    val keyText = if (keyColor.luminance() > 0.52f) Color(0xFF111827) else Color.White
    val specialText = if (specialKeyColor.luminance() > 0.52f) Color(0xFF111827) else Color.White
    val hintIcon = if (bgColor.luminance() > 0.52f) Color(0xFF4B5563) else Color(0xFFD1D5DB)
    val gap = keySpacingDp.coerceIn(1f, 8f).dp
    val radius = keyRadiusDp.coerceIn(0f, 18f).dp
    val elevation = if (shadowEnabled) 2.dp else 0.dp

    val rows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
        listOf("ذ", "ء", "ؤ", "ر", "ى", "ة", "و", "ز", "ظ", "د")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clip(trayShape)
            .background(bgColor.copy(alpha = bgAlpha.coerceIn(0.2f, 1f)))
            .border(0.5.dp, Color.Gray.copy(alpha = 0.25f), trayShape)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Minimal top toolbar matching screenshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.MoreVert, contentDescription = null, tint = hintIcon, modifier = Modifier.size(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Box(Modifier.width(1.dp).height(12.dp).background(hintIcon.copy(alpha = 0.4f)))
                Box(Modifier.width(1.dp).height(12.dp).background(hintIcon.copy(alpha = 0.4f)))
            }
            Icon(Icons.Default.ContentPaste, contentDescription = null, tint = hintIcon, modifier = Modifier.size(16.dp))
        }

        rows.forEachIndexed { rowIdx, letters ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                letters.forEach { ch ->
                    Surface(
                        shape = RoundedCornerShape(radius),
                        color = keyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                        shadowElevation = elevation,
                        modifier = Modifier
                            .weight(1f)
                            .height(29.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ch,
                                color = keyText,
                                fontSize = (13f * fontScale).coerceIn(10f, 17f).sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (rowIdx == 2) {
                    Surface(
                        shape = RoundedCornerShape(radius),
                        color = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                        shadowElevation = elevation,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(29.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = null,
                                tint = specialText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom row preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            Surface(
                shape = RoundedCornerShape(radius),
                color = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                shadowElevation = elevation,
                modifier = Modifier.weight(1.3f).height(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("١٢٣", color = specialText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Surface(
                shape = RoundedCornerShape(radius),
                color = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                shadowElevation = elevation,
                modifier = Modifier.weight(1f).height(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = specialText, modifier = Modifier.size(14.dp))
                }
            }
            Surface(
                shape = RoundedCornerShape(radius),
                color = keyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                shadowElevation = elevation,
                modifier = Modifier.weight(4f).height(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("مسافة", color = keyText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
            Surface(
                shape = RoundedCornerShape(radius),
                color = specialKeyColor.copy(alpha = keyAlpha.coerceIn(0.25f, 1f)),
                shadowElevation = elevation,
                modifier = Modifier.weight(1.5f).height(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardReturn, contentDescription = null, tint = specialText, modifier = Modifier.size(15.dp))
                }
            }
        }
    }
}

/**
 * Full 2D HSV Color Picker Dialog matching the user's screenshot ("منتقي الألوان").
 */
@Composable
fun HsvColorPickerDialog(
    title: String,
    initialColor: Color,
    onDismiss: () -> Unit,
    onSelect: (Color) -> Unit
) {
    val initialHsv = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember {
        mutableStateOf(String.format("#%08X", initialColor.toArgb()))
    }

    val currentColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))

    fun syncHexFromHsv() {
        hexInput = String.format("#%08X", android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))
    }

    val quickSwatches = listOf(
        Color(0xFF000000),
        Color(0xFF3F3F46),
        Color(0xFF8E919B),
        Color(0xFFD1D5DB),
        Color(0xFFFFFFFF),
        Color(0xFFFF0000),
        Color(0xFF00FF00),
        Color(0xFF0000FF),
        Color(0xFF00B4D8),
        Color(0xFFF59E0B),
        Color(0xFFA855F7),
        Color(0xFFEC4899)
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF3B3C3E),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hsv_color_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )

                // Live Preview Bar
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = currentColor,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {}

                // 2D Saturation / Value Box + Vertical Hue Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // SV Square
                    val pureHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(220.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .pointerInput(Unit) {
                                detectTapGestures { pos ->
                                    sat = (pos.x / size.width).coerceIn(0f, 1f)
                                    value = 1f - (pos.y / size.height).coerceIn(0f, 1f)
                                    syncHexFromHsv()
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    sat = (change.position.x / size.width).coerceIn(0f, 1f)
                                    value = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                                    syncHexFromHsv()
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.White, pureHueColor)
                                )
                            )
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black)
                                )
                            )
                            val cx = sat * size.width
                            val cy = (1f - value) * size.height
                            drawCircle(
                                color = Color.Black,
                                radius = 10.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 3.dp.toPx())
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 10.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }
                    }

                    // Vertical Rainbow Hue Slider
                    val hueGradient = listOf(
                        Color.Red, Color.Yellow, Color.Green, Color.Cyan,
                        Color.Blue, Color.Magenta, Color.Red
                    )
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(220.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .pointerInput(Unit) {
                                detectTapGestures { pos ->
                                    hue = ((pos.y / size.height) * 360f).coerceIn(0f, 360f)
                                    syncHexFromHsv()
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    hue = ((change.position.y / size.height) * 360f).coerceIn(0f, 360f)
                                    syncHexFromHsv()
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(brush = Brush.verticalGradient(hueGradient))
                            val y = (hue / 360f) * size.height
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(0f, (y - 3.dp.toPx()).coerceIn(0f, size.height - 6.dp.toPx())),
                                size = androidx.compose.ui.geometry.Size(size.width, 6.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }

                // Hex input
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    BasicTextField(
                        value = hexInput,
                        onValueChange = { raw ->
                            hexInput = raw.uppercase().take(9)
                            runCatching {
                                val parsed = android.graphics.Color.parseColor(hexInput)
                                val hsv = FloatArray(3)
                                android.graphics.Color.colorToHSV(parsed, hsv)
                                hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                            }
                        },
                        singleLine = true,
                        cursorBrush = SolidColor(Color.White),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.5f)))
                }

                // Quick Swatches ("ألوان سريعة")
                Text(
                    text = "ألوان سريعة",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    quickSwatches.forEach { sw ->
                        Surface(
                            shape = CircleShape,
                            color = sw,
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .size(34.dp)
                                .clickable {
                                    val hsv = FloatArray(3)
                                    android.graphics.Color.colorToHSV(sw.toArgb(), hsv)
                                    hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                                    syncHexFromHsv()
                                }
                        ) {}
                    }
                }

                // Cancel / Select buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء", color = Color(0xFF60A5FA), fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { onSelect(currentColor) }) {
                        Text("اختيار", color = Color(0xFF60A5FA), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
