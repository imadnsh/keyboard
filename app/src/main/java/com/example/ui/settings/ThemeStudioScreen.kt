package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmojiRepository
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemeMode
import com.example.data.ThemeGroup
import com.example.ui.keyboard.EmojiGlyph
import com.example.ui.keyboard.paletteForTheme
import com.example.ui.keyboard.resolveKeyboardPalette
import com.example.ui.theme.EmojiVisualStyle
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.KeyboardPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeStudioScreen(
    settings: KeyboardSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit
) {
    var selectedGroup by remember { mutableStateOf(ThemeGroup.ALL) }
    val activePalette = resolveKeyboardPalette(settings)
    val effectiveShape = settings.keyShapeOverride ?: activePalette.defaultKeyShape
    val effectiveEmojiStyle = settings.emojiStyleOverride ?: activePalette.emojiStyle

    val filteredThemes = remember(selectedGroup) {
        when (selectedGroup) {
            ThemeGroup.ALL -> KeyboardThemeMode.entries
            ThemeGroup.LIQUID_BLUR -> KeyboardThemeMode.entries.filter { it.isLiquidBlur }
            ThemeGroup.BRANDS -> KeyboardThemeMode.entries.filter {
                it.brandTag in listOf("Samsung", "iPhone", "Google", "Infinix", "Xiaomi", "Gaming")
            }
            ThemeGroup.DARK -> KeyboardThemeMode.entries.filter { it.isDarkTheme }
            ThemeGroup.LIGHT -> KeyboardThemeMode.entries.filter { !it.isDarkTheme }
        }
    }
    val themeRows = remember(filteredThemes) { filteredThemes.chunked(2) }

    SettingsSubScaffold("Themes & Styles", onBack) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // 1. Live Mini Keyboard Preview Card
            item {
                LiveThemePreviewCard(
                    settings = settings,
                    palette = activePalette,
                    shapeStyle = effectiveShape,
                    emojiStyle = effectiveEmojiStyle
                )
            }

            // 2. Quick Dark / Light Switcher + System / High Contrast toggles
            item {
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Appearance mode",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val isDarkActive = !settings.followSystemDarkMode &&
                                !settings.highContrastKeyboard &&
                                settings.theme.isDarkTheme
                            val isLightActive = !settings.followSystemDarkMode &&
                                !settings.highContrastKeyboard &&
                                !settings.theme.isDarkTheme

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDarkActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isDarkActive) 1.5.dp else 1.dp,
                                    color = if (isDarkActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable {
                                        onUpdateSettings { s ->
                                            val next = when (s.theme) {
                                                KeyboardThemeMode.IPHONE_LIGHT -> KeyboardThemeMode.IPHONE_DARK
                                                KeyboardThemeMode.GOOGLE_LIGHT -> KeyboardThemeMode.GOOGLE_DARK
                                                KeyboardThemeMode.INFINIX_LIGHT -> KeyboardThemeMode.INFINIX_DARK
                                                KeyboardThemeMode.FROSTED_LIGHT_GLASS -> KeyboardThemeMode.LIQUID_BLUR
                                                else -> if (s.theme.isDarkTheme) s.theme else KeyboardThemeMode.SAMSUNG_DARK
                                            }
                                            s.copy(
                                                followSystemDarkMode = false,
                                                highContrastKeyboard = false,
                                                theme = next
                                            )
                                        }
                                    }
                                    .testTag("theme_quick_dark")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.DarkMode,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (isDarkActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Dark Mode",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = if (isDarkActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isLightActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isLightActive) 1.5.dp else 1.dp,
                                    color = if (isLightActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable {
                                        onUpdateSettings { s ->
                                            val next = when (s.theme) {
                                                KeyboardThemeMode.IPHONE_DARK -> KeyboardThemeMode.IPHONE_LIGHT
                                                KeyboardThemeMode.GOOGLE_DARK -> KeyboardThemeMode.GOOGLE_LIGHT
                                                KeyboardThemeMode.INFINIX_DARK -> KeyboardThemeMode.INFINIX_LIGHT
                                                KeyboardThemeMode.LIQUID_BLUR,
                                                KeyboardThemeMode.LIQUID_AURORA,
                                                KeyboardThemeMode.LIQUID_SUNSET -> KeyboardThemeMode.FROSTED_LIGHT_GLASS
                                                else -> if (!s.theme.isDarkTheme) s.theme else KeyboardThemeMode.SAMSUNG_LIGHT
                                            }
                                            s.copy(
                                                followSystemDarkMode = false,
                                                highContrastKeyboard = false,
                                                theme = next
                                            )
                                        }
                                    }
                                    .testTag("theme_quick_light")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.LightMode,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (isLightActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Light Mode",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = if (isLightActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "Follow system Dark mode",
                        subtitle = "Match device Dark / Light theme automatically",
                        checked = settings.followSystemDarkMode,
                        onCheckedChange = { v ->
                            onUpdateSettings { it.copy(followSystemDarkMode = v, highContrastKeyboard = false) }
                        }
                    )
                    SettingsRowDivider()
                    SettingsToggleRow(
                        title = "High contrast keyboard",
                        subtitle = "Yellow on Black ultra-legible keys",
                        checked = settings.highContrastKeyboard,
                        onCheckedChange = { v ->
                            onUpdateSettings { it.copy(highContrastKeyboard = v) }
                        }
                    )
                }
            }

            // 3. World Keyboard Themes Filter Tabs
            item {
                SectionLabel("World Keyboard Themes (${KeyboardThemeMode.entries.size})")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(ThemeGroup.entries) { group ->
                        FilterChip(
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group },
                            label = { Text(group.label, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("theme_group_${group.name.lowercase()}")
                        )
                    }
                }
            }

            // 4. 2-Column Theme Cards Grid
            items(themeRows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { themeMode ->
                        val isSelected = !settings.followSystemDarkMode &&
                            !settings.highContrastKeyboard &&
                            settings.theme == themeMode
                        ThemeGalleryCard(
                            themeMode = themeMode,
                            selected = isSelected,
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        followSystemDarkMode = false,
                                        highContrastKeyboard = false,
                                        theme = themeMode
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // 5. Key Shape Customizer
            item {
                SectionLabel("Key Shape")
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Override key corners and silhouette across any theme",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShapeChoiceChip(
                                label = "Auto (${activePalette.defaultKeyShape.displayName})",
                                selected = settings.keyShapeOverride == null,
                                onClick = { onUpdateSettings { it.copy(keyShapeOverride = null) } }
                            )
                            KeyShapeStyle.entries.forEach { shape ->
                                ShapeChoiceChip(
                                    label = shape.displayName,
                                    selected = settings.keyShapeOverride == shape,
                                    onClick = { onUpdateSettings { it.copy(keyShapeOverride = shape) } }
                                )
                            }
                        }
                    }
                }
            }

            // 6. Emoji Style Customizer
            item {
                SectionLabel("Emoji Style & Vibe")
                SettingsGroupCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Customize emoji tile rendering & glow to match Samsung, iOS, Google, Liquid Glass, or Neon",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShapeChoiceChip(
                                label = "Auto (${activePalette.emojiStyle.displayName})",
                                selected = settings.emojiStyleOverride == null,
                                onClick = { onUpdateSettings { it.copy(emojiStyleOverride = null) } }
                            )
                            EmojiVisualStyle.entries.forEach { emojiStyle ->
                                ShapeChoiceChip(
                                    label = emojiStyle.displayName,
                                    selected = settings.emojiStyleOverride == emojiStyle,
                                    onClick = { onUpdateSettings { it.copy(emojiStyleOverride = emojiStyle) } }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveThemePreviewCard(
    settings: KeyboardSettings,
    palette: KeyboardPalette,
    shapeStyle: KeyShapeStyle,
    emojiStyle: EmojiVisualStyle
) {
    val activeTitle = when {
        settings.highContrastKeyboard -> "High Contrast Yellow"
        settings.followSystemDarkMode -> "System Adaptive (${if (palette.isDark) "Dark" else "Light"})"
        else -> settings.theme.displayName
    }
    val featuredEmojis = remember(settings.theme) {
        EmojiRepository.themeFeaturedEmojis(settings.theme).take(6)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.dividerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (palette.gradientStops.isNotEmpty()) {
                        Modifier.background(Brush.linearGradient(palette.gradientStops))
                    } else {
                        Modifier.background(palette.trayBackground)
                    }
                )
        ) {
            if (palette.isGlassBlur && palette.gradientStops.isNotEmpty()) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.22f),
                            radius = size.width * 0.5f
                        ),
                        radius = size.width * 0.5f,
                        center = Offset(size.width * 0.18f, size.height * 0.22f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.accentBlue.copy(alpha = 0.26f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.78f),
                            radius = size.width * 0.45f
                        ),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.85f, size.height * 0.78f)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = activeTitle,
                            color = palette.keyText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${shapeStyle.displayName} • ${emojiStyle.displayName}",
                            color = palette.keyHintText,
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = palette.toolbarIconBg
                    ) {
                        Text(
                            text = palette.emojiBadgeLabel,
                            color = palette.accentBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Emoji style preview strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    featuredEmojis.forEach { emoji ->
                        val tileShape = when (emojiStyle) {
                            EmojiVisualStyle.IOS_GLOSSY -> CircleShape
                            EmojiVisualStyle.LIQUID_FROST -> RoundedCornerShape(14.dp)
                            EmojiVisualStyle.NEON_GLOW -> RoundedCornerShape(10.dp)
                            EmojiVisualStyle.GOOGLE_CRISP -> RoundedCornerShape(12.dp)
                            EmojiVisualStyle.SAMSUNG_VIVID -> RoundedCornerShape(9.dp)
                        }
                        Surface(
                            shape = tileShape,
                            color = palette.emojiTileBg,
                            border = if (emojiStyle == EmojiVisualStyle.NEON_GLOW || emojiStyle == EmojiVisualStyle.LIQUID_FROST) {
                                BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.45f))
                            } else null,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                EmojiGlyph(
                                    emoji = emoji,
                                    size = 24.dp,
                                    fallbackFontSize = 18.sp,
                                    emojiStyle = emojiStyle
                                )
                            }
                        }
                    }
                }

                // Mini key row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    listOf("Q", "W", "E", "ض", "ص", "ث").forEach { ch ->
                        MiniPreviewKey(
                            label = ch,
                            palette = palette,
                            shapeStyle = shapeStyle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Mini bottom row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MiniPreviewKey(
                        label = "!#1",
                        palette = palette,
                        shapeStyle = shapeStyle,
                        isModifier = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    MiniPreviewKey(
                        label = "SmartKey",
                        palette = palette,
                        shapeStyle = shapeStyle,
                        isSpace = true,
                        modifier = Modifier.weight(3.5f)
                    )
                    MiniPreviewKey(
                        label = "↵",
                        palette = palette,
                        shapeStyle = shapeStyle,
                        isAction = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPreviewKey(
    label: String,
    palette: KeyboardPalette,
    shapeStyle: KeyShapeStyle,
    modifier: Modifier = Modifier,
    isModifier: Boolean = false,
    isAction: Boolean = false,
    isSpace: Boolean = false
) {
    val shape = if ((isSpace || isAction) && shapeStyle == KeyShapeStyle.GBOARD_PILL) {
        CircleShape
    } else {
        RoundedCornerShape(shapeStyle.cornerDp.dp)
    }
    val bg = when {
        isAction -> palette.actionKeyBackground
        isModifier -> palette.modifierKeyBackground
        else -> palette.keyBackground
    }
    val txtColor = if (isAction && !palette.isDark) Color.White else palette.keyText

    Box(modifier = modifier.height(34.dp)) {
        if (palette.keyShadowLipColor != Color.Transparent) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 2.dp)
                    .clip(shape)
                    .background(palette.keyShadowLipColor)
            )
        }
        Surface(
            shape = shape,
            color = bg,
            border = if (palette.keyBorderColor != Color.Transparent) {
                BorderStroke(0.75.dp, palette.keyBorderColor)
            } else null,
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = if (palette.keyShadowLipColor != Color.Transparent) 1.5.dp else 0.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    color = txtColor,
                    fontSize = if (isSpace) 11.sp else 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ThemeGalleryCard(
    themeMode: KeyboardThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(themeMode) { paletteForTheme(themeMode) }
    val emojis = remember(themeMode) { EmojiRepository.themeFeaturedEmojis(themeMode).take(3) }
    val borderStroke = if (selected) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        border = borderStroke,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${themeMode.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (palette.gradientStops.isNotEmpty()) {
                        Modifier.background(Brush.linearGradient(palette.gradientStops))
                    } else {
                        Modifier.background(palette.trayBackground)
                    }
                )
        ) {
            if (palette.isGlassBlur) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.25f, size.height * 0.25f),
                            radius = size.width * 0.6f
                        ),
                        radius = size.width * 0.6f,
                        center = Offset(size.width * 0.25f, size.height * 0.25f)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Brand badge + check icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.toolbarIconBg
                    ) {
                        Text(
                            text = themeMode.brandTag,
                            color = palette.accentBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    if (selected) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else {
                        Text(
                            text = if (themeMode.isDarkTheme) "Dark" else "Light",
                            color = palette.keyHintText,
                            fontSize = 10.sp
                        )
                    }
                }

                // Mini key swatches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val keyShape = RoundedCornerShape(palette.defaultKeyShape.cornerDp.dp)
                    listOf("A", "S", "D").forEach { ch ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(keyShape)
                                .background(palette.keyBackground)
                                .then(
                                    if (palette.keyBorderColor != Color.Transparent) {
                                        Modifier.border(0.6.dp, palette.keyBorderColor, keyShape)
                                    } else Modifier
                                )
                        ) {
                            Text(ch, color = palette.keyText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(26.dp)
                            .clip(if (palette.defaultKeyShape == KeyShapeStyle.GBOARD_PILL) CircleShape else keyShape)
                            .background(palette.actionKeyBackground)
                    ) {
                        Text(
                            text = "↵",
                            color = if (palette.isDark) palette.keyText else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Theme name + emoji vibe strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = themeMode.displayName,
                        color = palette.keyText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        emojis.forEach { ch ->
                            EmojiGlyph(
                                emoji = ch,
                                size = 16.dp,
                                fallbackFontSize = 13.sp,
                                emojiStyle = palette.emojiStyle
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShapeChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}
