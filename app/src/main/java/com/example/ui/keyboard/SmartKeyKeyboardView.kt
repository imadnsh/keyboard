package com.example.ui.keyboard

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.KeyboardTab
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.onSizeChanged
import coil.compose.AsyncImage
import com.example.ai.AiUiState
import com.example.ai.AutoPilotDialect
import com.example.ai.AutoPilotUiState
import com.example.ai.AutoPilotVibe
import com.example.ai.SuggestedRepliesUiState
import com.example.ai.WritingAssistStyle
import com.example.data.EmojiCategory
import com.example.data.KeyboardFontEngine
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardMode
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemeMode
import com.example.data.NowNudgeSuggestion
import com.example.data.OneHandedSide
import com.example.data.OutputFontStyle
import com.example.data.PersonalFieldKind
import com.example.data.PredictionEngine
import com.example.data.SwipeControlMode
import com.example.data.ToolbarAction
import java.io.File
import com.example.ui.theme.EmojiVisualStyle
import com.example.ui.theme.FrostedLightGlassPalette
import com.example.ui.theme.GoogleDarkPalette
import com.example.ui.theme.GoogleLightPalette
import com.example.ui.theme.HighContrastYellowPalette
import com.example.ui.theme.InfinixDarkPalette
import com.example.ui.theme.InfinixLightPalette
import com.example.ui.theme.IphoneDarkPalette
import com.example.ui.theme.IphoneLightPalette
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.KeyboardKeycapFont
import com.example.ui.theme.KeyboardPalette
import com.example.ui.theme.LavenderDreamPalette
import com.example.ui.theme.LiquidAuroraPalette
import com.example.ui.theme.LiquidBlurPalette
import com.example.ui.theme.LiquidSunsetPalette
import com.example.ui.theme.MintBreezePalette
import com.example.ui.theme.NeonRgbPalette
import com.example.ui.theme.OledBlackKeyboardPalette
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.RoseQuartzPalette
import com.example.ui.theme.RoyalGoldPalette
import com.example.ui.theme.SamsungDarkPalette
import com.example.ui.theme.SamsungLightPalette
import com.example.ui.theme.SapphireKeyboardPalette
import com.example.ui.theme.WarmIvoryKeyboardPalette
import com.example.ui.theme.XiaomiHyperOsPalette
import com.example.ui.theme.CyberpunkNeonPalette
import com.example.ui.theme.GoldMarblePalette
import com.example.ui.theme.LiquidChromePalette
import com.example.ui.theme.SteampunkBrassPalette
import com.example.ui.theme.StainedGlassPalette
import com.example.ui.theme.OpalPlatinumPalette
import com.example.ui.theme.DeepSpaceNebulaPalette
import com.example.ui.theme.VintageRetroPalette
import com.example.ui.theme.AnimeMangaPalette
import com.example.ui.theme.NaturalWoodPalette
import com.example.ui.theme.EmeraldCircuitPalette
import com.example.ui.theme.ArtDecoGatsbyPalette
import com.example.viewmodel.KeyboardPanel
import com.example.viewmodel.ShiftState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

fun paletteForTheme(theme: KeyboardThemeMode): KeyboardPalette = when (theme) {
    KeyboardThemeMode.LIQUID_BLUR -> LiquidBlurPalette
    KeyboardThemeMode.LIQUID_AURORA -> LiquidAuroraPalette
    KeyboardThemeMode.LIQUID_SUNSET -> LiquidSunsetPalette
    KeyboardThemeMode.FROSTED_LIGHT_GLASS -> FrostedLightGlassPalette
    KeyboardThemeMode.SAMSUNG_DARK -> SamsungDarkPalette
    KeyboardThemeMode.SAMSUNG_LIGHT -> SamsungLightPalette
    KeyboardThemeMode.IPHONE_DARK -> IphoneDarkPalette
    KeyboardThemeMode.IPHONE_LIGHT -> IphoneLightPalette
    KeyboardThemeMode.GOOGLE_DARK -> GoogleDarkPalette
    KeyboardThemeMode.GOOGLE_LIGHT -> GoogleLightPalette
    KeyboardThemeMode.INFINIX_DARK -> InfinixDarkPalette
    KeyboardThemeMode.INFINIX_LIGHT -> InfinixLightPalette
    KeyboardThemeMode.XIAOMI_HYPER_OS -> XiaomiHyperOsPalette
    KeyboardThemeMode.NEON_RGB -> NeonRgbPalette
    KeyboardThemeMode.OLED_BLACK -> OledBlackKeyboardPalette
    KeyboardThemeMode.SAPPHIRE -> SapphireKeyboardPalette
    KeyboardThemeMode.ROYAL_GOLD -> RoyalGoldPalette
    KeyboardThemeMode.LAVENDER_DREAM -> LavenderDreamPalette
    KeyboardThemeMode.WARM_IVORY -> WarmIvoryKeyboardPalette
    KeyboardThemeMode.ROSE_QUARTZ -> RoseQuartzPalette
    KeyboardThemeMode.MINT_BREEZE -> MintBreezePalette
    KeyboardThemeMode.CYBERPUNK_NEON -> CyberpunkNeonPalette
    KeyboardThemeMode.FROSTED_GLASSMOPHISM -> FrostedLightGlassPalette
    KeyboardThemeMode.VINTAGE_RETRO -> VintageRetroPalette
    KeyboardThemeMode.GOLD_LUXURY_MARBLE -> GoldMarblePalette
    KeyboardThemeMode.LIQUID_CHROME -> LiquidChromePalette
    KeyboardThemeMode.ANIME_MANGA -> AnimeMangaPalette
    KeyboardThemeMode.STEAMPUNK_BRASS -> SteampunkBrassPalette
    KeyboardThemeMode.RGB_GAMING -> NeonRgbPalette
    KeyboardThemeMode.NATURAL_WOOD -> NaturalWoodPalette
    KeyboardThemeMode.SYNTHWAVE_80S -> LiquidAuroraPalette
    KeyboardThemeMode.MINIMALIST_MATTE -> OledBlackKeyboardPalette
    KeyboardThemeMode.CLAYMATATION_TOY -> MintBreezePalette
    KeyboardThemeMode.DEEP_SPACE_NEBULA -> DeepSpaceNebulaPalette
    KeyboardThemeMode.DARK_ACID_LIME -> CyberpunkNeonPalette
    KeyboardThemeMode.NEO_BRUTALISM -> SamsungLightPalette
    KeyboardThemeMode.OCEAN_GLASS_AQUA -> LiquidBlurPalette
    KeyboardThemeMode.HOLOGRAPHIC_PRISM -> LiquidAuroraPalette
    KeyboardThemeMode.VAPORWAVE_AESTHETIC -> LavenderDreamPalette
    KeyboardThemeMode.CYBERPUNK_SAND -> GoldMarblePalette
    KeyboardThemeMode.GLOWING_AMETHYST -> DeepSpaceNebulaPalette
    KeyboardThemeMode.LIQUID_MERCURY -> LiquidChromePalette
    KeyboardThemeMode.AMBER_RESIN -> SteampunkBrassPalette
    KeyboardThemeMode.DARK_WATER_BIOLUM -> StainedGlassPalette
    KeyboardThemeMode.IRIDESCENT_PEARL -> OpalPlatinumPalette
    KeyboardThemeMode.TACTICAL_CARBON -> OledBlackKeyboardPalette
    KeyboardThemeMode.GLOWING_MAGMA -> CyberpunkNeonPalette
    KeyboardThemeMode.FROZEN_ICE_GLACIER -> LiquidBlurPalette
    KeyboardThemeMode.AEROSPACE_WHITE -> OpalPlatinumPalette
    KeyboardThemeMode.GRAFFITI_STREET_ART -> CyberpunkNeonPalette
    KeyboardThemeMode.STEALTH_MATTE_OBSIDIAN -> OledBlackKeyboardPalette
    KeyboardThemeMode.RETRO_ARCADE_8BIT -> NeonRgbPalette
    KeyboardThemeMode.GOLDEN_FILIGREE -> GoldMarblePalette
    KeyboardThemeMode.CHALKBOARD_HAND_DRAWN -> SamsungDarkPalette
    KeyboardThemeMode.NEON_VIOLET_GLITCH -> CyberpunkNeonPalette
    KeyboardThemeMode.TERRACOTTA_CLAY -> NaturalWoodPalette
    KeyboardThemeMode.DENIM_FABRIC_TEXTURE -> SapphireKeyboardPalette
    KeyboardThemeMode.PRISMATIC_CRYSTAL -> OpalPlatinumPalette
    KeyboardThemeMode.DESERT_DUNES -> VintageRetroPalette
    KeyboardThemeMode.CYBER_TOKYO_NIGHTS -> CyberpunkNeonPalette
    KeyboardThemeMode.MATTE_EUCALYPTUS -> MintBreezePalette
    KeyboardThemeMode.TOURBILLON_SKELETON -> ArtDecoGatsbyPalette
    KeyboardThemeMode.DAMASCUS_STEEL_GOLD -> GoldMarblePalette
    KeyboardThemeMode.JADE_IMPERIAL_DRAGON -> EmeraldCircuitPalette
    KeyboardThemeMode.AURORA_BOREALIS_ICE -> StainedGlassPalette
    KeyboardThemeMode.BIOLUMINESCENT_DEEP_SEA -> StainedGlassPalette
    KeyboardThemeMode.METEORITE_ROSE_GOLD -> RoseQuartzPalette
    KeyboardThemeMode.STAINED_GLASS_CATHEDRAL -> StainedGlassPalette
    KeyboardThemeMode.SAMURAI_KATANA_LACQUER -> ArtDecoGatsbyPalette
    KeyboardThemeMode.CELESTIAL_ASTROLABE -> DeepSpaceNebulaPalette
    KeyboardThemeMode.OPAL_PLATINUM -> OpalPlatinumPalette
    KeyboardThemeMode.OBSIDIAN_VEINS -> OledBlackKeyboardPalette
    KeyboardThemeMode.ANCIENT_EGYPTIAN_LAPIS -> GoldMarblePalette
    KeyboardThemeMode.CHERRY_BLOSSOM_INK -> AnimeMangaPalette
    KeyboardThemeMode.HOLOGRAPHIC_QUANTUM -> LiquidChromePalette
    KeyboardThemeMode.EMERALD_CIRCUIT_BOARD -> EmeraldCircuitPalette
    KeyboardThemeMode.ART_DECO_GATSBY -> ArtDecoGatsbyPalette
    KeyboardThemeMode.VENETIAN_MURANO_GLASS -> StainedGlassPalette
    KeyboardThemeMode.PHOENIX_FEATHER -> CyberpunkNeonPalette
    KeyboardThemeMode.ALIEN_BIOMECH -> DeepSpaceNebulaPalette
    KeyboardThemeMode.BLACK_DIAMOND_TITANIUM -> ArtDecoGatsbyPalette
}

@Composable
fun resolveKeyboardPalette(settings: KeyboardSettings): KeyboardPalette {
    if (settings.highContrastKeyboard) return HighContrastYellowPalette
    if (settings.customStyleEnabled) {
        val rawBg = Color(settings.customBgColorArgb.toInt())
        val rawKey = Color(settings.customKeyColorArgb.toInt())
        val rawSpecial = Color(settings.customSpecialKeyColorArgb.toInt())
        val bgIsDark = rawBg.luminance() < 0.45f
        val keyIsDark = rawKey.luminance() < 0.48f
        val keyText = if (keyIsDark) Color(0xFFF5F6FA) else Color(0xFF111827)
        val hintText = if (keyIsDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
        val pressed = if (keyIsDark) {
            Color(
                red = (rawKey.red + 0.14f).coerceAtMost(1f),
                green = (rawKey.green + 0.14f).coerceAtMost(1f),
                blue = (rawKey.blue + 0.14f).coerceAtMost(1f),
                alpha = 1f
            )
        } else {
            Color(
                red = (rawKey.red - 0.12f).coerceAtLeast(0f),
                green = (rawKey.green - 0.12f).coerceAtLeast(0f),
                blue = (rawKey.blue - 0.12f).coerceAtLeast(0f),
                alpha = 1f
            )
        }
        val blur = settings.customBlurStrength.coerceIn(0f, 1f)
        val trayAlpha = (settings.customBgAlpha * (1f - blur * 0.25f)).coerceIn(0.2f, 1f)
        val lip = if (settings.customKeyShadow) {
            if (keyIsDark) Color.Black.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.18f)
        } else {
            Color.Transparent
        }
        return KeyboardPalette(
            trayBackground = rawBg.copy(alpha = trayAlpha),
            keyBackground = rawKey,
            keyPressedBackground = pressed,
            modifierKeyBackground = rawSpecial,
            actionKeyBackground = rawSpecial,
            keyText = keyText,
            keyHintText = hintText,
            accentBlue = Color(0xFF2196F3),
            toolbarIconBg = rawKey.copy(alpha = 0.72f),
            toolbarIconTint = if (bgIsDark) Color(0xFFE5E7EB) else Color(0xFF374151),
            dividerColor = if (bgIsDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.12f),
            keyBorderColor = if (settings.customKeyShadow) Color.Black.copy(alpha = 0.08f) else Color.Transparent,
            keyShadowLipColor = lip,
            isGlassBlur = blur > 0.25f,
            gradientStops = if (blur > 0.25f) {
                listOf(
                    rawBg.copy(alpha = trayAlpha),
                    Color.White.copy(alpha = (blur * 0.16f).coerceAtMost(0.18f)).compositeOver(rawBg.copy(alpha = trayAlpha))
                )
            } else emptyList(),
            defaultKeyShape = KeyShapeStyle.SAMSUNG_SQUIRCLE,
            emojiStyle = if (settings.iosEmojiFontEnabled) EmojiVisualStyle.IOS_GLOSSY else EmojiVisualStyle.SAMSUNG_VIVID,
            emojiTileBg = rawKey.copy(alpha = 0.65f),
            emojiBadgeLabel = "Custom",
            isDark = bgIsDark
        )
    }
    if (settings.iosSpecialEnabled) {
        val rawBg = Color(settings.iosBgColorArgb.toInt())
        val rawKey = Color(settings.iosKeyColorArgb.toInt())
        val rawSpecial = Color(settings.iosSpecialKeyColorArgb.toInt())
        val bgIsDark = rawBg.luminance() < 0.45f
        val keyIsDark = rawKey.luminance() < 0.48f
        val keyText = if (keyIsDark) Color.White else Color(0xFF111827)
        val hintText = if (keyIsDark) Color(0xFF98989D) else Color(0xFF6B7280)
        val pressed = if (keyIsDark) {
            Color(
                red = (rawKey.red + 0.14f).coerceAtMost(1f),
                green = (rawKey.green + 0.14f).coerceAtMost(1f),
                blue = (rawKey.blue + 0.14f).coerceAtMost(1f),
                alpha = 1f
            )
        } else {
            Color(
                red = (rawKey.red - 0.10f).coerceAtLeast(0f),
                green = (rawKey.green - 0.10f).coerceAtLeast(0f),
                blue = (rawKey.blue - 0.10f).coerceAtLeast(0f),
                alpha = 1f
            )
        }
        val blur = settings.iosBlurStrength.coerceIn(0f, 1f)
        val trayAlpha = (settings.iosBgAlpha * (1f - blur * 0.25f)).coerceIn(0.2f, 1f)
        val lip = if (settings.iosKeyShadow) {
            if (bgIsDark) Color(0xFF111112) else Color(0xFF8C9199)
        } else {
            Color.Transparent
        }
        val accent = if (bgIsDark) Color(0xFF0A84FF) else Color(0xFF007AFF)
        return KeyboardPalette(
            trayBackground = rawBg.copy(alpha = trayAlpha),
            keyBackground = rawKey,
            keyPressedBackground = pressed,
            modifierKeyBackground = rawSpecial,
            actionKeyBackground = accent,
            keyText = keyText,
            keyHintText = hintText,
            accentBlue = accent,
            toolbarIconBg = rawKey.copy(alpha = 0.78f),
            toolbarIconTint = if (bgIsDark) Color(0xFFD1D5DB) else Color(0xFF374151),
            dividerColor = if (bgIsDark) Color(0xFF3A3A3C) else Color(0xFFC1C5CE),
            keyBorderColor = Color.Transparent,
            keyShadowLipColor = lip,
            isGlassBlur = blur > 0.25f,
            gradientStops = if (blur > 0.25f) {
                listOf(
                    rawBg.copy(alpha = trayAlpha),
                    Color.White.copy(alpha = (blur * 0.16f).coerceAtMost(0.18f)).compositeOver(rawBg.copy(alpha = trayAlpha))
                )
            } else emptyList(),
            defaultKeyShape = KeyShapeStyle.IPHONE_CLASSIC,
            emojiStyle = if (settings.iosEmojiFontEnabled) EmojiVisualStyle.IOS_GLOSSY else EmojiVisualStyle.SAMSUNG_VIVID,
            emojiTileBg = rawKey.copy(alpha = 0.72f),
            emojiBadgeLabel = "iOS",
            isDark = bgIsDark
        )
    }
    if (settings.followSystemDarkMode) {
        return if (isSystemInDarkTheme()) SamsungDarkPalette else SamsungLightPalette
    }
    return paletteForTheme(settings.theme)
}

@Composable
fun SmartKeyKeyboardView(
    settings: KeyboardSettings,
    activePanel: KeyboardPanel,
    shiftState: ShiftState,
    arabicShift: Boolean,
    emojiCategory: EmojiCategory,
    emojiSearchQuery: String,
    wordPredictions: List<String>,
    emojiSuggestions: List<String>,
    composerText: String,
    writingAssistState: AiUiState,
    translationState: AiUiState,
    handwritingState: AiUiState,
    voiceListening: Boolean,
    voicePartialText: String = "",
    voiceError: String? = null,
    voiceRms: Float = 0f,
    onKeyCommit: (String) -> Unit,
    onCommitSwipeWord: (String) -> Unit = { onKeyCommit("$it ") },
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit = {},
    onToggleShift: () -> Unit,
    onSwitchLanguage: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onPanelChange: (KeyboardPanel) -> Unit,
    onEmojiCategoryChange: (EmojiCategory) -> Unit,
    onEmojiSearchChange: (String) -> Unit,
    onEmojiSelected: (String) -> Unit,
    customStickers: List<com.example.data.CustomSticker> = emptyList(),
    onStickerClick: (com.example.data.CustomSticker) -> Unit = {},
    onAddStickerClick: () -> Unit = {},
    onDeleteSticker: (com.example.data.CustomSticker) -> Unit = {},
    onPredictionAccepted: (String) -> Unit,
    onRunWritingAssist: (WritingAssistStyle) -> Unit,
    onRunWritingAssistWithPrompt: (String, WritingAssistStyle) -> Unit = { _, _ -> },
    suggestedRepliesState: SuggestedRepliesUiState = SuggestedRepliesUiState.Idle,
    onRunSuggestedReplies: (String) -> Unit = {},
    onResetWritingAssist: () -> Unit = {},
    onApplyAiText: (String) -> Unit,
    onUpdateTranslationLangs: (String, String) -> Unit,
    onRunTranslation: (String, String, String) -> Unit,
    onSaveClip: (String) -> Unit,
    onInsertClipImage: (String) -> Unit = {},
    onImportScreenshots: () -> Unit = {},
    onToggleClipPin: (String) -> Unit,
    onDeleteClip: (String) -> Unit,
    onClearUnpinnedClips: () -> Unit,
    onRecognizeHandwriting: (android.graphics.Bitmap) -> Unit,
    onToggleToolbarAction: (ToolbarAction) -> Unit,
    onSelectKeycapFont: (KeyboardKeycapFont) -> Unit = {},
    onSelectOutputFont: (OutputFontStyle) -> Unit = {},
    onResizeKeyboard: (heightScale: Float, widthScale: Float, bottomOffsetDp: Float) -> Unit = { _, _, _ -> },
    onResetKeyboardSize: () -> Unit = {},
    onSelectAll: () -> Unit = {},
    onJumpStart: () -> Unit = {},
    onJumpEnd: () -> Unit = {},
    onCycleMode: () -> Unit,
    onToggleOneHandedSide: () -> Unit,
    onExitOneHanded: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenThemes: () -> Unit = onOpenSettings,
    onOpenCreativeStudio: () -> Unit,
    onVoiceInputClick: () -> Unit,
    onSwitchVoiceLanguage: () -> Unit = onSwitchLanguage,
    onAutoPilotClick: () -> Unit = {},
    onToggleCrazyAutoPilot: () -> Unit = {},
    autoPilotState: AutoPilotUiState = AutoPilotUiState.Idle,
    onLaunchAutoPilot: (isCrazy: Boolean, sourceOverride: String, quickIntent: String) -> Unit = { _, _, _ -> onAutoPilotClick() },
    onInsertAutoPilotDraft: (String) -> Unit = onKeyCommit,
    onRerollAutoPilot: () -> Unit = onAutoPilotClick,
    onCancelAutoPilot: () -> Unit = {},
    onSelectAutoPilotVibe: (AutoPilotVibe) -> Unit = {},
    onSelectAutoPilotDialect: (AutoPilotDialect) -> Unit = {},
    onSelectAutoPilotChaosLevel: (Int) -> Unit = {},
    onToggleAutoPilotReview: () -> Unit = {},
    onToggleAutoPilotAutoSend: () -> Unit = {},
    detectedChatMessages: List<com.example.ime.DetectedChatMessage> = emptyList(),
    detectedAppLabel: String = "",
    detectedChatTitle: String = "",
    detectedScreenSummary: String = "",
    detectedScreenSnippets: List<String> = emptyList(),
    chatReaderConnected: Boolean = false,
    onRefreshChatMessages: () -> Unit = {},
    onEnableChatReader: () -> Unit = {},
    onSelectCrazyAutoPilot: (Boolean) -> Unit = { onToggleCrazyAutoPilot() },
    onReorderToolbar: (fromIndex: Int, toIndex: Int) -> Unit = { _, _ -> },
    onSelectAiPersona: (String) -> Unit = {},
    onHideKeyboard: () -> Unit,
    enterAction: KeyboardEnterAction = KeyboardEnterAction.RETURN,
    enterActionLabel: String? = null,
    onEnterAction: (() -> Unit)? = null,
    activeNudge: NowNudgeSuggestion? = null,
    secondaryNudge: NowNudgeSuggestion? = null,
    onNudgeClick: (NowNudgeSuggestion) -> Unit = {},
    onDismissNudge: () -> Unit = {},
    modifier: Modifier = Modifier,
    allowPopups: Boolean = true,
    inSystemIme: Boolean = false
) {
    val context = LocalContext.current
    val palette = resolveKeyboardPalette(settings)
    val effectiveKeyShape = settings.keyShapeOverride ?: palette.defaultKeyShape
    val effectiveEmojiStyle = when {
        settings.iosSpecialEnabled && settings.iosEmojiFontEnabled -> EmojiVisualStyle.IOS_GLOSSY
        else -> settings.emojiStyleOverride ?: palette.emojiStyle
    }

    var floatingOffsetX by remember { mutableFloatStateOf(0f) }
    var floatingOffsetY by remember { mutableFloatStateOf(0f) }

    // Single Morphing Top Bar State: switches to Predictions when actively typing or swiping a word
    var showPredictionsMode by remember { mutableStateOf(false) }
    var swipeCandidateWord by remember { mutableStateOf<String?>(null) }

    // In-tree Samsung-style popup states (work cleanly inside BOTH system IME and in-app preview)
    var overlayRootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var activeAltPopup by remember { mutableStateOf<ActiveAltPopupState?>(null) }
    var activeKeyPreview by remember { mutableStateOf<ActiveKeyPreviewState?>(null) }
    val altCellBoundsInOverlay = remember { mutableStateMapOf<Int, Rect>() }

    val activeCurrentWord = remember(composerText) {
        PredictionEngine.extractLastWord(composerText)
    }

    LaunchedEffect(activeCurrentWord, activePanel, wordPredictions) {
        val hasSmartHelpers = settings.predictiveText && wordPredictions.any { PredictionEngine.isSmartHelperToken(it) }
        if (activePanel != KeyboardPanel.ALPHA &&
            activePanel != KeyboardPanel.SYMBOLS_1 &&
            activePanel != KeyboardPanel.SYMBOLS_2
        ) {
            showPredictionsMode = false
        } else if (hasSmartHelpers) {
            showPredictionsMode = true
        } else if (activeCurrentWord.isEmpty() && swipeCandidateWord == null) {
            showPredictionsMode = false
        }
    }

    LaunchedEffect(activePanel, settings.activeLanguage) {
        activeAltPopup = null
        activeKeyPreview = null
        altCellBoundsInOverlay.clear()
    }

    val audioManager = remember(context) {
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val feedbackTrigger = remember(settings.vibrationFeedback, settings.soundOnKeypress, audioManager) {
        {
            if (settings.vibrationFeedback) {
                triggerKeyHaptic(context)
            }
            if (settings.soundOnKeypress) {
                audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.5f)
            }
        }
    }

    val trayBgModifier = remember(palette.gradientStops, palette.trayBackground) {
        if (palette.gradientStops.isNotEmpty()) {
            Modifier.background(Brush.linearGradient(palette.gradientStops))
        } else {
            Modifier.background(palette.trayBackground)
        }
    }

    val effectiveWidthFraction = settings.widthScale.coerceIn(0.75f, 1.0f)
    val effectiveBottomOffset = settings.bottomOffsetDp.coerceIn(0f, 48f).dp

    val topCornerRadiusDp = when {
        settings.customStyleEnabled -> settings.customTopCornerRadiusDp.coerceIn(0f, 36f).dp
        settings.iosSpecialEnabled && settings.iosRoundedTopCorners -> settings.iosTopCornerRadiusDp.coerceIn(0f, 36f).dp
        else -> 0.dp
    }
    val dockedShape = if (topCornerRadiusDp > 0.dp) {
        RoundedCornerShape(topStart = topCornerRadiusDp, topEnd = topCornerRadiusDp)
    } else null

    val containerModifier = when (settings.keyboardMode) {
        KeyboardMode.FLOATING -> Modifier
            .fillMaxWidth(effectiveWidthFraction)
            .offset { IntOffset(floatingOffsetX.roundToInt(), floatingOffsetY.roundToInt()) }
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, palette.dividerColor, RoundedCornerShape(22.dp))
            .then(trayBgModifier)
        else -> Modifier
            .fillMaxWidth(effectiveWidthFraction)
            .then(if (dockedShape != null) Modifier.clip(dockedShape) else Modifier)
            .then(trayBgModifier)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = effectiveBottomOffset),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = containerModifier.onGloballyPositioned { overlayRootCoords = it }
        ) {
            // Liquid Blur / Neon Glass Ambient Orbs
            if (palette.isGlassBlur && palette.gradientStops.isNotEmpty()) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.25f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.2f, size.height * 0.25f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.accentBlue.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.75f),
                            radius = size.width * 0.50f
                        ),
                        radius = size.width * 0.50f,
                        center = Offset(size.width * 0.85f, size.height * 0.75f)
                    )
                }
            }

            val density = LocalDensity.current
            val isToolPanelOpen = activePanel !in setOf(
                KeyboardPanel.ALPHA,
                KeyboardPanel.SYMBOLS_1,
                KeyboardPanel.SYMBOLS_2
            )
            val downDismissPx = with(density) { 26.dp.toPx() }

            Column(modifier = Modifier.fillMaxWidth()) {
                // Floating drag handle ONLY in Floating mode (zero extra bar in docked mode, matching Samsung Keyboard!)
                if (settings.keyboardMode == KeyboardMode.FLOATING) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    floatingOffsetX += dragAmount.x
                                    floatingOffsetY += dragAmount.y
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(palette.keyHintText.copy(alpha = 0.5f))
                        )
                    }
                }

                val effectiveHeightScale = if (settings.iosSpecialEnabled) settings.iosHeightScale else settings.heightScale
                val effectiveShowNumberRow = if (settings.iosSpecialEnabled && settings.iosHideNumberRow) false else settings.showNumberRow
                val baseKeyH = 46f * effectiveHeightScale
                val lockedPanelHeight = if (effectiveShowNumberRow) {
                    (baseKeyH * 4.88f + 30f).dp
                } else {
                    (baseKeyH * 4.0f + 24f).dp
                }
                val showTopBar = settings.keyboardToolbarEnabled || (settings.iosSpecialEnabled && settings.iosMinimalTopBar) || settings.predictiveText || voiceListening || voiceError != null || activeNudge != null || autoPilotState !is AutoPilotUiState.Idle
                val topBarVisible = activePanel != KeyboardPanel.WRITING_ASSIST && activePanel != KeyboardPanel.AUTO_PILOT && showTopBar
                val topBarHeight = if (topBarVisible) 46.dp else 0.dp
                val lockedBodyHeight = lockedPanelHeight + topBarHeight

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(lockedBodyHeight)
                ) {
                    // Single Morphing Top Bar (swipe down anywhere on bar to close active panel / hide keyboard!)
                    if (topBarVisible) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(isToolPanelOpen) {
                                    var totalDragY = 0f
                                    var handledSwipe = false
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            totalDragY = 0f
                                            handledSwipe = false
                                        }
                                    ) { change, dragAmount ->
                                        change.consume()
                                        totalDragY += dragAmount
                                        if (!handledSwipe && totalDragY >= downDismissPx) {
                                            handledSwipe = true
                                            feedbackTrigger()
                                            if (isToolPanelOpen) {
                                                onPanelChange(KeyboardPanel.ALPHA)
                                            } else {
                                                onHideKeyboard()
                                            }
                                        }
                                    }
                                }
                        ) {
                        MorphingKeyboardTopBar(
                        palette = palette,
                        theme = settings.theme,
                        emojiStyle = effectiveEmojiStyle,
                        settings = settings,
                        activePanel = activePanel,
                        showPredictions = showPredictionsMode && settings.predictiveText && wordPredictions.isNotEmpty(),
                        wordPredictions = wordPredictions,
                        emojiSuggestions = emojiSuggestions,
                        swipePreviewWord = swipeCandidateWord,
                        activeNudge = activeNudge,
                        secondaryNudge = secondaryNudge,
                        autoPilotState = autoPilotState,
                        onInsertAutoPilotDraft = { text ->
                            feedbackTrigger()
                            onInsertAutoPilotDraft(text)
                        },
                        onRerollAutoPilot = {
                            feedbackTrigger()
                            onRerollAutoPilot()
                        },
                        onOpenAutoPilotCockpit = {
                            feedbackTrigger()
                            showPredictionsMode = false
                            onPanelChange(
                                if (activePanel == KeyboardPanel.AUTO_PILOT) KeyboardPanel.ALPHA else KeyboardPanel.AUTO_PILOT
                            )
                        },
                        onCancelAutoPilot = {
                            feedbackTrigger()
                            onCancelAutoPilot()
                        },
                        onNudgeClick = { nudge ->
                            feedbackTrigger()
                            showPredictionsMode = false
                            onNudgeClick(nudge)
                        },
                        onDismissNudge = {
                            feedbackTrigger()
                            showPredictionsMode = false
                            onDismissNudge()
                        },
                        voiceListening = voiceListening,
                        voicePartialText = voicePartialText,
                        voiceError = voiceError,
                        voiceRms = voiceRms,
                        onMicToggle = {
                            feedbackTrigger()
                            onVoiceInputClick()
                        },
                        onBackToToolbar = {
                            feedbackTrigger()
                            showPredictionsMode = false
                            swipeCandidateWord = null
                        },
                        onToolbarAction = { action ->
                            feedbackTrigger()
                            showPredictionsMode = false
                            when (action) {
                                ToolbarAction.WRITING_ASSIST -> onPanelChange(
                                    if (activePanel == KeyboardPanel.WRITING_ASSIST) KeyboardPanel.ALPHA else KeyboardPanel.WRITING_ASSIST
                                )
                                ToolbarAction.AUTO_PILOT -> {
                                    if (activePanel == KeyboardPanel.AUTO_PILOT) {
                                        onPanelChange(KeyboardPanel.ALPHA)
                                    } else {
                                        onLaunchAutoPilot(false, "", "")
                                    }
                                }
                                ToolbarAction.CRAZY_AUTO_PILOT -> {
                                    val next = !settings.crazyAutoPilotActive
                                    onSelectCrazyAutoPilot(next)
                                    if (next) onLaunchAutoPilot(true, "", "")
                                }
                                ToolbarAction.EMOJI -> onPanelChange(
                                    if (activePanel == KeyboardPanel.EMOJI) KeyboardPanel.ALPHA else KeyboardPanel.EMOJI
                                )
                                ToolbarAction.TRANSLATE -> onPanelChange(
                                    if (activePanel == KeyboardPanel.TRANSLATE) KeyboardPanel.ALPHA else KeyboardPanel.TRANSLATE
                                )
                                ToolbarAction.CLIPBOARD -> onPanelChange(
                                    if (activePanel == KeyboardPanel.CLIPBOARD) KeyboardPanel.ALPHA else KeyboardPanel.CLIPBOARD
                                )
                                ToolbarAction.SETTINGS -> onOpenSettings()
                                ToolbarAction.HANDWRITING -> onPanelChange(
                                    if (activePanel == KeyboardPanel.HANDWRITING) KeyboardPanel.ALPHA else KeyboardPanel.HANDWRITING
                                )
                                ToolbarAction.ONE_HANDED -> onCycleMode()
                                ToolbarAction.MODE -> onCycleMode()
                                ToolbarAction.PASS_SNIPPETS -> onPanelChange(
                                    if (activePanel == KeyboardPanel.PASS_SNIPPETS) KeyboardPanel.ALPHA else KeyboardPanel.PASS_SNIPPETS
                                )
                                ToolbarAction.TEXT_EDIT -> onPanelChange(
                                    if (activePanel == KeyboardPanel.TEXT_EDIT) KeyboardPanel.ALPHA else KeyboardPanel.TEXT_EDIT
                                )
                                ToolbarAction.NUMBER_PAD -> onPanelChange(
                                    if (activePanel == KeyboardPanel.NUMBER_PAD) KeyboardPanel.ALPHA else KeyboardPanel.NUMBER_PAD
                                )
                                ToolbarAction.FONTS -> onPanelChange(
                                    if (activePanel == KeyboardPanel.FONTS) KeyboardPanel.ALPHA else KeyboardPanel.FONTS
                                )
                                ToolbarAction.RESIZE -> onPanelChange(
                                    if (activePanel == KeyboardPanel.RESIZE) KeyboardPanel.ALPHA else KeyboardPanel.RESIZE
                                )
                                // Stay in-place on ALPHA keyboard and toggle continuous mic directly!
                                ToolbarAction.VOICE_INPUT -> onVoiceInputClick()
                                ToolbarAction.STICKERS -> onOpenCreativeStudio()
                            }
                        },
                        onAutoPilotClick = onAutoPilotClick,
                        onToggleCrazyAutoPilot = onToggleCrazyAutoPilot,
                        onReorderToolbar = onReorderToolbar,
                        onOverflowToggle = {
                            feedbackTrigger()
                            showPredictionsMode = false
                            onPanelChange(
                                if (activePanel == KeyboardPanel.OVERFLOW) KeyboardPanel.ALPHA else KeyboardPanel.OVERFLOW
                            )
                        },
                        onPredictionClick = { word ->
                            feedbackTrigger()
                            val keepOpen = PredictionEngine.isSmartHelperToken(word)
                            onPredictionAccepted(word)
                            showPredictionsMode = keepOpen
                        },
                        onEmojiSuggestionClick = { emoji ->
                            feedbackTrigger()
                            onEmojiSelected(emoji)
                            showPredictionsMode = false
                        }
                    )
                        }
                }

                // Active Panel Content (instant zero-lag switching inside locked fixed-height container)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds()
                ) {
                    val panel = activePanel
                    when (panel) {
                        KeyboardPanel.EMOJI -> EmojiPickerPanel(
                            palette = palette,
                            theme = settings.theme,
                            emojiStyle = effectiveEmojiStyle,
                            selectedCategory = emojiCategory,
                            searchQuery = emojiSearchQuery,
                            recentEmojis = settings.recentEmojis,
                            suggestStickers = settings.suggestStickers,
                            customStickers = customStickers,
                            onCategorySelected = onEmojiCategoryChange,
                            onSearchQueryChange = onEmojiSearchChange,
                            onEmojiClick = {
                                feedbackTrigger()
                                onEmojiSelected(it)
                            },
                            onStickerClick = {
                                feedbackTrigger()
                                onStickerClick(it)
                            },
                            onAddStickerClick = {
                                feedbackTrigger()
                                onAddStickerClick()
                            },
                            onDeleteSticker = {
                                feedbackTrigger()
                                onDeleteSticker(it)
                            },
                            onBackspace = {
                                feedbackTrigger()
                                onBackspace()
                            },
                            onCloseToAlpha = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.OVERFLOW -> OverflowMenuPanel(
                            palette = palette,
                            currentMode = settings.keyboardMode,
                            isAutoPilotActive = settings.autoPilotActive,
                            isCrazyAutoPilot = settings.crazyAutoPilotActive,
                            onActionClick = { action ->
                                feedbackTrigger()
                                when (action) {
                                    ToolbarAction.AUTO_PILOT -> {
                                        onSelectCrazyAutoPilot(false)
                                        onPanelChange(KeyboardPanel.AUTO_PILOT)
                                    }
                                    ToolbarAction.CRAZY_AUTO_PILOT -> {
                                        onSelectCrazyAutoPilot(true)
                                        onPanelChange(KeyboardPanel.AUTO_PILOT)
                                    }
                                    ToolbarAction.HANDWRITING -> onPanelChange(KeyboardPanel.HANDWRITING)
                                    ToolbarAction.ONE_HANDED -> {
                                        onToggleOneHandedSide()
                                        onPanelChange(KeyboardPanel.ALPHA)
                                    }
                                    ToolbarAction.MODE -> {
                                        onCycleMode()
                                        onPanelChange(KeyboardPanel.ALPHA)
                                    }
                                    ToolbarAction.PASS_SNIPPETS -> onPanelChange(KeyboardPanel.PASS_SNIPPETS)
                                    ToolbarAction.TEXT_EDIT -> onPanelChange(KeyboardPanel.TEXT_EDIT)
                                    ToolbarAction.NUMBER_PAD -> onPanelChange(KeyboardPanel.NUMBER_PAD)
                                    ToolbarAction.FONTS -> onPanelChange(KeyboardPanel.FONTS)
                                    ToolbarAction.RESIZE -> onPanelChange(KeyboardPanel.RESIZE)
                                    ToolbarAction.STICKERS -> onOpenCreativeStudio()
                                    ToolbarAction.VOICE_INPUT -> {
                                        onPanelChange(KeyboardPanel.ALPHA)
                                        onVoiceInputClick()
                                    }
                                    ToolbarAction.SETTINGS -> onOpenSettings()
                                    else -> onPanelChange(KeyboardPanel.ALPHA)
                                }
                            },
                            onOpenSettings = onOpenSettings,
                            onOpenThemes = onOpenThemes,
                            onCustomizeClick = { onPanelChange(KeyboardPanel.CUSTOMIZE_TOOLBAR) },
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.WRITING_ASSIST -> WritingAssistPanel(
                            palette = palette,
                            sourceText = composerText,
                            aiState = writingAssistState,
                            activePersona = settings.aiAssistantPersona,
                            isCrazyAutoPilot = settings.crazyAutoPilotActive,
                            suggestedRepliesState = suggestedRepliesState,
                            latestCopiedText = settings.clipboardItems.firstOrNull { it.imagePath == null && it.text.isNotBlank() }?.text.orEmpty(),
                            detectedMessages = detectedChatMessages,
                            detectedAppLabel = detectedAppLabel,
                            detectedChatTitle = detectedChatTitle,
                            detectedScreenSummary = detectedScreenSummary,
                            detectedScreenSnippets = detectedScreenSnippets,
                            chatReaderConnected = chatReaderConnected,
                            onRefreshScreen = onRefreshChatMessages,
                            onEnableChatReader = onEnableChatReader,
                            onSelectPersona = onSelectAiPersona,
                            onToggleCrazyAutoPilot = {
                                onSelectCrazyAutoPilot(true)
                                onPanelChange(KeyboardPanel.AUTO_PILOT)
                            },
                            onRunAutoPilot = {
                                onSelectCrazyAutoPilot(false)
                                onPanelChange(KeyboardPanel.AUTO_PILOT)
                            },
                            onRunStyle = onRunWritingAssist,
                            onRunCustomPrompt = onRunWritingAssistWithPrompt,
                            onRunSuggestedReplies = onRunSuggestedReplies,
                            onInsertSuggestedReply = { reply -> onKeyCommit(reply) },
                            onOpenTranslate = { onPanelChange(KeyboardPanel.TRANSLATE) },
                            onResetState = onResetWritingAssist,
                            onApplyResult = onApplyAiText,
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.TRANSLATE -> TranslationPanel(
                            palette = palette,
                            composerText = composerText,
                            detectedScreenText = detectedChatMessages.lastOrNull { !it.isOutgoing }?.text
                                ?: detectedChatMessages.lastOrNull()?.text
                                ?: detectedScreenSnippets.firstOrNull { it.length >= 6 }.orEmpty(),
                            detectedAppLabel = detectedAppLabel,
                            sourceLang = settings.translationSourceLang,
                            targetLang = settings.translationTargetLang,
                            aiState = translationState,
                            onLanguagesChange = onUpdateTranslationLangs,
                            onTranslate = onRunTranslation,
                            onInsertResult = {
                                onKeyCommit(it)
                                onPanelChange(KeyboardPanel.ALPHA)
                            },
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.CLIPBOARD -> ClipboardPanel(
                            palette = palette,
                            items = settings.clipboardItems,
                            currentText = composerText,
                            onInsert = {
                                onKeyCommit(it)
                                onPanelChange(KeyboardPanel.ALPHA)
                            },
                            onInsertImage = onInsertClipImage,
                            onImportScreenshots = onImportScreenshots,
                            onSaveCurrent = onSaveClip,
                            onTogglePin = onToggleClipPin,
                            onDelete = onDeleteClip,
                            onClearUnpinned = onClearUnpinnedClips,
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.HANDWRITING -> HandwritingPanel(
                            palette = palette,
                            strokeWidth = settings.handwritingStrokeWidth,
                            languageHint = settings.handwritingLanguage,
                            handwritingState = handwritingState,
                            onRecognizeBitmap = onRecognizeHandwriting,
                            onInsertText = {
                                onKeyCommit(it)
                                onPanelChange(KeyboardPanel.ALPHA)
                            },
                            onSpace = { onKeyCommit(" ") },
                            onBackspace = onBackspace,
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.PASS_SNIPPETS -> QuickFillSnippetsPanel(
                            palette = palette,
                            snippets = settings.savedSnippets,
                            onInsert = {
                                onKeyCommit(it)
                                onPanelChange(KeyboardPanel.ALPHA)
                            },
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.TEXT_EDIT -> TextEditPanel(
                            palette = palette,
                            onMoveCursor = onMoveCursor,
                            onSelectAll = onSelectAll,
                            onJumpStart = onJumpStart,
                            onJumpEnd = onJumpEnd,
                            onBackspace = onBackspace,
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.NUMBER_PAD -> NumberPadPanel(
                            palette = palette,
                            onCommit = {
                                feedbackTrigger()
                                onKeyCommit(it)
                            },
                            onBackspace = {
                                feedbackTrigger()
                                onBackspace()
                            },
                            onClose = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.CUSTOMIZE_TOOLBAR -> CustomizeToolbarPanel(
                            palette = palette,
                            activeToolbarItems = settings.toolbarItems,
                            onToggleItem = onToggleToolbarAction,
                            onDone = { onPanelChange(KeyboardPanel.OVERFLOW) }
                        )

                        KeyboardPanel.FONTS -> FontChangerPanel(
                            palette = palette,
                            selectedKeycapFont = settings.keycapFont,
                            selectedOutputFont = settings.outputFontStyle,
                            onSelectKeycapFont = {
                                feedbackTrigger()
                                onSelectKeycapFont(it)
                            },
                            onSelectOutputFont = {
                                feedbackTrigger()
                                onSelectOutputFont(it)
                            },
                            onCommitSymbol = {
                                feedbackTrigger()
                                onKeyCommit(it)
                            },
                            onCloseToAlpha = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.AUTO_PILOT -> AutoPilotCockpitPanel(
                            palette = palette,
                            activePersona = settings.aiAssistantPersona,
                            isCrazyMode = settings.crazyAutoPilotActive,
                            autoPilotVibeName = settings.autoPilotVibe,
                            crazyAutoPilotVibeName = settings.crazyAutoPilotVibe,
                            dialectName = settings.autoPilotDialect,
                            chaosLevel = settings.autoPilotChaosLevel,
                            reviewBeforeInsert = settings.autoPilotReviewBeforeInsert,
                            autoSendEnabled = settings.autoPilotAutoSend,
                            repliesCount = settings.autoPilotRepliesCount,
                            sourceMessagePreview = composerText,
                            latestCopiedText = settings.clipboardItems.firstOrNull { it.imagePath == null && it.text.isNotBlank() }?.text.orEmpty(),
                            detectedMessages = detectedChatMessages,
                            detectedAppLabel = detectedAppLabel,
                            detectedChatTitle = detectedChatTitle,
                            detectedScreenSnippets = detectedScreenSnippets,
                            chatReaderConnected = chatReaderConnected,
                            autoPilotState = autoPilotState,
                            onSelectCrazyMode = { crazy ->
                                feedbackTrigger()
                                onSelectCrazyAutoPilot(crazy)
                            },
                            onSelectVibe = { vibe ->
                                feedbackTrigger()
                                onSelectAutoPilotVibe(vibe)
                            },
                            onSelectDialect = { dialect ->
                                feedbackTrigger()
                                onSelectAutoPilotDialect(dialect)
                            },
                            onSelectChaosLevel = { level ->
                                feedbackTrigger()
                                onSelectAutoPilotChaosLevel(level)
                            },
                            onToggleReviewMode = {
                                feedbackTrigger()
                                onToggleAutoPilotReview()
                            },
                            onToggleAutoSend = {
                                feedbackTrigger()
                                onToggleAutoPilotAutoSend()
                            },
                            onRefreshChatMessages = {
                                feedbackTrigger()
                                onRefreshChatMessages()
                            },
                            onEnableChatReader = {
                                feedbackTrigger()
                                onEnableChatReader()
                            },
                            onLaunch = { isCrazy, sourceOverride, quickIntent ->
                                feedbackTrigger()
                                onLaunchAutoPilot(isCrazy, sourceOverride, quickIntent)
                            },
                            onInsertDraft = { text ->
                                feedbackTrigger()
                                onInsertAutoPilotDraft(text)
                            },
                            onReroll = {
                                feedbackTrigger()
                                onRerollAutoPilot()
                            },
                            onCancel = {
                                feedbackTrigger()
                                onCancelAutoPilot()
                            },
                            onClose = {
                                feedbackTrigger()
                                onPanelChange(KeyboardPanel.ALPHA)
                            }
                        )

                        KeyboardPanel.VOICE_DICTATION -> VoiceDictationPanel(
                            palette = palette,
                            activeLanguage = settings.activeLanguage,
                            isListening = voiceListening,
                            partialText = voicePartialText,
                            voiceError = voiceError,
                            onToggleListening = {
                                feedbackTrigger()
                                onVoiceInputClick()
                            },
                            onSwitchLanguageAndRestart = {
                                feedbackTrigger()
                                onSwitchVoiceLanguage()
                            },
                            onCloseToAlpha = { onPanelChange(KeyboardPanel.ALPHA) }
                        )

                        KeyboardPanel.RESIZE -> ResizeKeyboardOverlay(
                            palette = palette,
                            heightScale = settings.heightScale,
                            widthScale = settings.widthScale,
                            bottomOffsetDp = settings.bottomOffsetDp,
                            onResize = onResizeKeyboard,
                            onReset = onResetKeyboardSize,
                            onDone = { onPanelChange(KeyboardPanel.ALPHA) }
                        ) {
                            KeysGridArea(
                                palette = palette,
                                keyShapeStyle = effectiveKeyShape,
                                settings = settings,
                                panel = KeyboardPanel.ALPHA,
                                shiftState = shiftState,
                                arabicShift = arabicShift,
                                onKeyCommit = {},
                                onCommitSwipeWord = {},
                                onSwipePreview = {},
                                onBackspace = {},
                                onDeleteWord = {},
                                onToggleShift = {},
                                onSwitchLanguage = {},
                                onMoveCursor = {},
                                onPanelChange = {},
                                onToggleOneHandedSide = {},
                                onExitOneHanded = {},
                                allowPopups = false
                            )
                        }

                        KeyboardPanel.ALPHA, KeyboardPanel.SYMBOLS_1, KeyboardPanel.SYMBOLS_2 -> {
                            KeysGridArea(
                                palette = palette,
                                keyShapeStyle = effectiveKeyShape,
                                settings = settings,
                                panel = panel,
                                shiftState = shiftState,
                                arabicShift = arabicShift,
                                enterAction = enterAction,
                                enterActionLabel = enterActionLabel,
                                onEnterAction = {
                                    feedbackTrigger()
                                    swipeCandidateWord = null
                                    showPredictionsMode = false
                                    if (onEnterAction != null) {
                                        onEnterAction()
                                    } else {
                                        onKeyCommit("\n")
                                    }
                                },
                                onKeyCommit = { text ->
                                    feedbackTrigger()
                                    swipeCandidateWord = null
                                    if (text == " " || text == "\n") {
                                        showPredictionsMode = false
                                    } else if (settings.predictiveText && text.any { it.isLetterOrDigit() || it in ".:/?&=@-_" }) {
                                        showPredictionsMode = true
                                    }
                                    onKeyCommit(text)
                                },
                                onCommitSwipeWord = { word ->
                                    feedbackTrigger()
                                    swipeCandidateWord = null
                                    onCommitSwipeWord(word)
                                },
                                onSwipePreview = { candidate ->
                                    swipeCandidateWord = candidate
                                },
                                onBackspace = {
                                    feedbackTrigger()
                                    swipeCandidateWord = null
                                    onBackspace()
                                },
                                onDeleteWord = {
                                    feedbackTrigger()
                                    swipeCandidateWord = null
                                    onDeleteWord()
                                },
                                onToggleShift = {
                                    feedbackTrigger()
                                    onToggleShift()
                                },
                                onSwitchLanguage = {
                                    feedbackTrigger()
                                    onSwitchLanguage()
                                },
                                onMoveCursor = onMoveCursor,
                                onPanelChange = {
                                    feedbackTrigger()
                                    onPanelChange(it)
                                },
                                onToggleOneHandedSide = onToggleOneHandedSide,
                                onExitOneHanded = onExitOneHanded,
                                onVoiceInputClick = {
                                    feedbackTrigger()
                                    onVoiceInputClick()
                                },
                                allowPopups = allowPopups,
                                overlayRootCoords = overlayRootCoords,
                                isAltPopupActive = activeAltPopup != null,
                                altCellBoundsInOverlay = altCellBoundsInOverlay,
                                onShowKeyPreview = { preview ->
                                    if (activeAltPopup == null) activeKeyPreview = preview
                                },
                                onHideKeyPreview = { activeKeyPreview = null },
                                onShowAltPopup = { popup ->
                                    activeKeyPreview = null
                                    altCellBoundsInOverlay.clear()
                                    activeAltPopup = popup
                                },
                                onUpdateAltPopupIndex = { idx ->
                                    val cur = activeAltPopup
                                    if (cur != null && cur.selectedIndex != idx) {
                                        activeAltPopup = cur.copy(selectedIndex = idx)
                                        if (settings.vibrationFeedback) {
                                            triggerKeyHaptic(context)
                                        }
                                    }
                                },
                                onDismissAltPopup = {
                                    activeAltPopup = null
                                    altCellBoundsInOverlay.clear()
                                }
                            )
                        }
                    }
                }
                }

                // Bottom Strip: in-app keeps Mic + Font badge + Hide button.
                // When inSystemIme == true, Android draws the system nav bar (⌨️ / ⌄) right below,
                // so we omit the duplicate bottom Mic & Hide chevron to prevent overlap!
                if (!inSystemIme) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (settings.voiceInputEnabled) {
                            IconButton(
                                onClick = {
                                    feedbackTrigger()
                                    onVoiceInputClick()
                                },
                                modifier = Modifier.testTag("ime_voice_button")
                            ) {
                                Icon(
                                    imageVector = if (voiceListening) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = "Voice input",
                                    tint = if (voiceListening) palette.accentBlue else palette.toolbarIconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(48.dp))
                        }

                        val hasActiveFont = settings.outputFontStyle != OutputFontStyle.NORMAL
                        Text(
                            text = when {
                                voiceListening -> "جاري الاستماع (${settings.activeLanguage.displayName})..."
                                hasActiveFont -> "${settings.activeLanguage.displayName} • ${settings.outputFontStyle.displayName}"
                                else -> "${settings.activeLanguage.displayName} • ${palette.emojiBadgeLabel}"
                            },
                            color = if (voiceListening || hasActiveFont) palette.accentBlue else palette.keyHintText,
                            fontSize = 11.sp,
                            fontWeight = if (voiceListening || hasActiveFont) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    feedbackTrigger()
                                    onPanelChange(KeyboardPanel.FONTS)
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )

                        if (settings.showHideKeyboardButton) {
                            IconButton(
                                onClick = {
                                    feedbackTrigger()
                                    onHideKeyboard()
                                },
                                modifier = Modifier.testTag("ime_hide_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Hide keyboard",
                                    tint = palette.toolbarIconTint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(48.dp))
                        }
                    }
                } else {
                    Spacer(Modifier.height(2.dp))
                }
            }

            if (allowPopups) {
                activeKeyPreview?.let { preview ->
                    KeyPressPreviewOverlay(
                        preview = preview,
                        palette = palette,
                        overlayRootCoords = overlayRootCoords
                    )
                }
                activeAltPopup?.let { popup ->
                    SamsungAltCharsPopupOverlay(
                        popup = popup,
                        palette = palette,
                        overlayRootCoords = overlayRootCoords,
                        altCellBoundsInOverlay = altCellBoundsInOverlay
                    )
                }
            }
        }
    }
}

private data class ActiveAltPopupState(
    val keySpec: KeySpec,
    val altChars: List<String>,
    val anchorRectInOverlay: Rect,
    val keyFontFamily: FontFamily,
    val selectedIndex: Int = 0
)

private data class ActiveKeyPreviewState(
    val renderedLabel: String,
    val anchorRectInOverlay: Rect,
    val keyShape: Shape,
    val fontScale: Float,
    val keyFontFamily: FontFamily
)

private fun formatPopupGlyph(raw: String): String =
    if (raw.length == 1 && raw[0] in '\u064B'..'\u065F') "\u25CC$raw" else raw

private fun resolveAltIndexForPointer(
    pointerInOverlay: Offset,
    cellRects: Map<Int, Rect>,
    itemCount: Int
): Int {
    if (cellRects.isEmpty() || itemCount <= 1) return 0

    cellRects.entries.firstOrNull { (_, rect) -> rect.contains(pointerInOverlay) }?.let {
        return it.key.coerceIn(0, itemCount - 1)
    }

    if (itemCount <= 6) {
        return cellRects.minByOrNull { (_, rect) -> kotlin.math.abs(rect.center.x - pointerInOverlay.x) }
            ?.key?.coerceIn(0, itemCount - 1) ?: 0
    }

    val bottomCount = (itemCount + 1) / 2
    val topCells = cellRects.filterKeys { it >= bottomCount }
    val bottomCells = cellRects.filterKeys { it < bottomCount }
    val targetRow = if (topCells.isNotEmpty() && bottomCells.isNotEmpty()) {
        val avgTopY = topCells.values.map { it.center.y }.average().toFloat()
        val avgBotY = bottomCells.values.map { it.center.y }.average().toFloat()
        val splitY = (avgTopY + avgBotY) / 2f
        if (pointerInOverlay.y < splitY) topCells else bottomCells
    } else {
        cellRects
    }

    return targetRow.minByOrNull { (_, rect) -> kotlin.math.abs(rect.center.x - pointerInOverlay.x) }
        ?.key?.coerceIn(0, itemCount - 1) ?: 0
}

@Composable
private fun KeyPressPreviewOverlay(
    preview: ActiveKeyPreviewState,
    palette: KeyboardPalette,
    overlayRootCoords: LayoutCoordinates?
) {
    val density = LocalDensity.current
    val overlaySize = overlayRootCoords?.size ?: IntSize.Zero
    if (overlaySize.width <= 0 || overlaySize.height <= 0) return

    val cardW = 44.dp
    val cardH = 50.dp
    val cardWPx = with(density) { cardW.toPx() }
    val cardHPx = with(density) { cardH.toPx() }
    val gapPx = with(density) { 4.dp.toPx() }
    val marginPx = with(density) { 2.dp.toPx() }

    val x = (preview.anchorRectInOverlay.center.x - cardWPx / 2f)
        .coerceIn(marginPx, (overlaySize.width - cardWPx - marginPx).coerceAtLeast(marginPx))
    val y = (preview.anchorRectInOverlay.top - cardHPx - gapPx)
        .coerceAtLeast(marginPx)

    Box(
        modifier = Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }
    ) {
        Surface(
            shape = preview.keyShape,
            color = palette.keyPressedBackground,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, palette.dividerColor),
            modifier = Modifier.size(width = cardW, height = cardH)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = preview.renderedLabel,
                    color = palette.keyText,
                    fontSize = (24f * preview.fontScale).sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = preview.keyFontFamily
                )
            }
        }
    }
}

@Composable
private fun SamsungAltCharsPopupOverlay(
    popup: ActiveAltPopupState,
    palette: KeyboardPalette,
    overlayRootCoords: LayoutCoordinates?,
    altCellBoundsInOverlay: MutableMap<Int, Rect>
) {
    val density = LocalDensity.current
    val overlaySize = overlayRootCoords?.size ?: IntSize.Zero
    var cardSize by remember { mutableStateOf(IntSize.Zero) }

    val items = popup.altChars
    if (items.isEmpty()) return

    val cols = if (items.size <= 6) items.size else (items.size + 1) / 2
    val bottomIndices = (0 until cols).toList()
    val topIndices = if (items.size > 6) (cols until items.size).toList() else emptyList()

    val estCardW = if (cardSize.width > 0) cardSize.width.toFloat() else with(density) { (cols * 43 + 12).dp.toPx() }
    val estCardH = if (cardSize.height > 0) cardSize.height.toFloat() else with(density) {
        (if (topIndices.isNotEmpty()) 104.dp else 56.dp).toPx()
    }
    val marginPx = with(density) { 6.dp.toPx() }
    val gapPx = with(density) { 6.dp.toPx() }

    val rootW = overlaySize.width.toFloat().coerceAtLeast(estCardW + marginPx * 2f)
    val rootH = overlaySize.height.toFloat().coerceAtLeast(estCardH + marginPx * 2f)

    val x = (popup.anchorRectInOverlay.center.x - estCardW / 2f)
        .coerceIn(marginPx, (rootW - estCardW - marginPx).coerceAtLeast(marginPx))
    val desiredAboveY = popup.anchorRectInOverlay.top - estCardH - gapPx
    val y = if (desiredAboveY >= marginPx) {
        desiredAboveY
    } else {
        val belowY = popup.anchorRectInOverlay.bottom + gapPx
        if (belowY + estCardH <= rootH - marginPx) belowY else marginPx
    }

    val cardBg = if (palette.isDark) Color(0xFF282A2F) else Color(0xFFFFFFFF)
    val cardBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier
            .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
            .onSizeChanged { cardSize = it }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (topIndices.isNotEmpty()) {
                AltCharPopupRow(
                    indices = topIndices,
                    items = items,
                    selectedIndex = popup.selectedIndex,
                    palette = palette,
                    keyFontFamily = popup.keyFontFamily,
                    overlayRootCoords = overlayRootCoords,
                    altCellBoundsInOverlay = altCellBoundsInOverlay
                )
            }
            AltCharPopupRow(
                indices = bottomIndices,
                items = items,
                selectedIndex = popup.selectedIndex,
                palette = palette,
                keyFontFamily = popup.keyFontFamily,
                overlayRootCoords = overlayRootCoords,
                altCellBoundsInOverlay = altCellBoundsInOverlay
            )
        }
    }
}

@Composable
private fun AltCharPopupRow(
    indices: List<Int>,
    items: List<String>,
    selectedIndex: Int,
    palette: KeyboardPalette,
    keyFontFamily: FontFamily,
    overlayRootCoords: LayoutCoordinates?,
    altCellBoundsInOverlay: MutableMap<Int, Rect>
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        indices.forEach { idx ->
            val rawChar = items[idx]
            val selected = idx == selectedIndex
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 40.dp, height = 44.dp)
                    .onGloballyPositioned { coords ->
                        val root = overlayRootCoords
                        if (root != null && root.isAttached && coords.isAttached) {
                            altCellBoundsInOverlay[idx] = root.localBoundingBoxOf(coords, false)
                        }
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) palette.accentBlue else Color.Transparent)
            ) {
                Text(
                    text = formatPopupGlyph(rawChar),
                    color = if (selected) Color.White else palette.keyText,
                    fontSize = if (rawChar.length > 1) 17.sp else 20.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    fontFamily = keyFontFamily,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MorphingKeyboardTopBar(
    palette: KeyboardPalette,
    theme: KeyboardThemeMode,
    emojiStyle: EmojiVisualStyle,
    settings: KeyboardSettings,
    activePanel: KeyboardPanel,
    showPredictions: Boolean,
    wordPredictions: List<String>,
    emojiSuggestions: List<String>,
    swipePreviewWord: String?,
    activeNudge: NowNudgeSuggestion? = null,
    secondaryNudge: NowNudgeSuggestion? = null,
    autoPilotState: AutoPilotUiState = AutoPilotUiState.Idle,
    onInsertAutoPilotDraft: (String) -> Unit = {},
    onRerollAutoPilot: () -> Unit = {},
    onOpenAutoPilotCockpit: () -> Unit = {},
    onCancelAutoPilot: () -> Unit = {},
    onNudgeClick: (NowNudgeSuggestion) -> Unit = {},
    onDismissNudge: () -> Unit = {},
    voiceListening: Boolean,
    voicePartialText: String,
    voiceError: String?,
    voiceRms: Float,
    onMicToggle: () -> Unit,
    onBackToToolbar: () -> Unit,
    onToolbarAction: (ToolbarAction) -> Unit,
    onAutoPilotClick: () -> Unit = {},
    onToggleCrazyAutoPilot: () -> Unit = {},
    onReorderToolbar: (fromIndex: Int, toIndex: Int) -> Unit = { _, _ -> },
    onOverflowToggle: () -> Unit,
    onPredictionClick: (String) -> Unit,
    onEmojiSuggestionClick: (String) -> Unit
) {
    val barState = when {
        autoPilotState !is AutoPilotUiState.Idle -> 6
        voiceListening -> 2
        voiceError != null -> 3
        !swipePreviewWord.isNullOrBlank() -> 4
        activeNudge != null -> 5
        showPredictions -> 1
        else -> 0
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
    ) {
        val mode = barState
        when (mode) {
            // Live Animated Auto Pilot / Crazy Auto Pilot Streaming HUD
            6 -> AutoPilotTopBarHud(
                palette = palette,
                state = autoPilotState,
                persona = settings.aiAssistantPersona,
                onInsertDraft = onInsertAutoPilotDraft,
                onReroll = onRerollAutoPilot,
                onOpenCockpit = onOpenAutoPilotCockpit,
                onCancelOrDismiss = onCancelAutoPilot
            )

            // One-Time Glowing Clipboard Paste Pill & Contextual Now Nudge Bar
            5 -> if (activeNudge != null) {
                NowNudgeTopBarStrip(
                    palette = palette,
                    primaryNudge = activeNudge,
                    secondaryNudge = secondaryNudge,
                    onNudgeClick = onNudgeClick,
                    onBackClick = onDismissNudge
                )
            }

            // In-place Theme-Specific Animated Voice Dictation Bar (stays right on ALPHA keys!)
            2 -> ThemeVoiceStatusStrip(
                palette = palette,
                theme = theme,
                language = settings.activeLanguage,
                partialText = voicePartialText,
                voiceRms = voiceRms,
                onStopMic = onMicToggle
            )

            // Voice Permission / Error inline pill
            3 -> Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.accentBlue.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, palette.accentBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onMicToggle)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (voiceError == "NO_MIC_PERM") "اضغط هنا لتفعيل إذن الميكروفون" else voiceError.orEmpty(),
                            color = palette.keyText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = onOverflowToggle) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = "More tools", tint = palette.toolbarIconTint)
                }
            }

            // Live Swipe-to-Type Decoded Preview Word
            4 -> Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.accentBlue.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = swipePreviewWord.orEmpty(),
                        color = palette.keyText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
            }

            // Predictive Bar + Inline Mic button
            1 -> Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, palette.keyHintText.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBackToToolbar)
                        .testTag("predictions_back_to_toolbar")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Show toolbar",
                            tint = palette.toolbarIconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    wordPredictions.take(3).forEachIndexed { index, suggestion ->
                        val isHelper = PredictionEngine.isSmartHelperToken(suggestion)
                        if (index > 0 && !isHelper) {
                            VerticalDivider(
                                color = palette.dividerColor.copy(alpha = 0.65f),
                                modifier = Modifier.height(18.dp)
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .padding(horizontal = if (isHelper) 3.dp else 0.dp)
                                .clip(RoundedCornerShape(if (isHelper) 12.dp else 8.dp))
                                .then(
                                    if (isHelper) {
                                        Modifier
                                            .background(palette.accentBlue.copy(alpha = 0.14f))
                                            .border(
                                                width = 1.dp,
                                                color = palette.accentBlue.copy(alpha = 0.42f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                    } else Modifier
                                )
                                .clickable { onPredictionClick(suggestion) }
                        ) {
                            Text(
                                text = suggestion,
                                color = if (isHelper) palette.accentBlue else palette.keyText,
                                fontSize = if (isHelper) 14.sp else 15.sp,
                                fontWeight = if (isHelper) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (settings.suggestEmojis && emojiSuggestions.isNotEmpty()) {
                        VerticalDivider(
                            color = palette.dividerColor.copy(alpha = 0.65f),
                            modifier = Modifier.height(18.dp)
                        )
                        emojiSuggestions.take(2).forEach { emoji ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { onEmojiSuggestionClick(emoji) }
                            ) {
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

                if (settings.voiceInputEnabled) {
                    Surface(
                        shape = CircleShape,
                        color = palette.toolbarIconBg,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMicToggle)
                            .testTag("predictions_mic_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice input",
                                tint = palette.toolbarIconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOverflowToggle)
                        .testTag("predictions_overflow")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "More tools",
                            tint = palette.toolbarIconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Authentic Minimal iOS Top Bar (⋮  |   |  📋) OR Standard Circular Toolbar
            else -> if (settings.iosSpecialEnabled && settings.iosMinimalTopBar) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOverflowToggle)
                            .testTag("ios_topbar_overflow")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More tools",
                            tint = if (activePanel == KeyboardPanel.OVERFLOW) palette.accentBlue else palette.toolbarIconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(Modifier.width(1.dp))
                        VerticalDivider(
                            color = palette.dividerColor.copy(alpha = 0.72f),
                            modifier = Modifier.height(18.dp)
                        )
                        Spacer(Modifier.width(1.dp))
                        VerticalDivider(
                            color = palette.dividerColor.copy(alpha = 0.72f),
                            modifier = Modifier.height(18.dp)
                        )
                        Spacer(Modifier.width(1.dp))
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onToolbarAction(ToolbarAction.CLIPBOARD) }
                            .testTag("ios_topbar_clipboard")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = "Clipboard",
                            tint = if (activePanel == KeyboardPanel.CLIPBOARD) palette.accentBlue else palette.toolbarIconTint,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            } else if (settings.keyboardToolbarEnabled) {
                val displayedActions = if (
                    ToolbarAction.SETTINGS in settings.toolbarItems &&
                    ToolbarAction.SETTINGS !in settings.toolbarItems.take(6)
                ) {
                    settings.toolbarItems.take(5) + ToolbarAction.SETTINGS
                } else {
                    settings.toolbarItems.take(6)
                }
                var draggingIndex by remember { mutableStateOf<Int?>(null) }
                var dragOffsetX by remember { mutableFloatStateOf(0f) }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    displayedActions.forEachIndexed { index, action ->
                        val isDragging = draggingIndex == index
                        val isPilotAction = action == ToolbarAction.AUTO_PILOT || action == ToolbarAction.CRAZY_AUTO_PILOT
                        val isPilotGenerating = when (autoPilotState) {
                            is AutoPilotUiState.Scanning -> autoPilotState.isCrazy == (action == ToolbarAction.CRAZY_AUTO_PILOT)
                            is AutoPilotUiState.Streaming -> autoPilotState.isCrazy == (action == ToolbarAction.CRAZY_AUTO_PILOT)
                            else -> false
                        }
                        val isActive = when (action) {
                            ToolbarAction.WRITING_ASSIST -> activePanel == KeyboardPanel.WRITING_ASSIST
                            ToolbarAction.AUTO_PILOT -> settings.autoPilotActive && !settings.crazyAutoPilotActive
                            ToolbarAction.CRAZY_AUTO_PILOT -> settings.crazyAutoPilotActive
                            ToolbarAction.EMOJI -> activePanel == KeyboardPanel.EMOJI
                            ToolbarAction.TRANSLATE -> activePanel == KeyboardPanel.TRANSLATE
                            ToolbarAction.CLIPBOARD -> activePanel == KeyboardPanel.CLIPBOARD
                            ToolbarAction.HANDWRITING -> activePanel == KeyboardPanel.HANDWRITING
                            ToolbarAction.PASS_SNIPPETS -> activePanel == KeyboardPanel.PASS_SNIPPETS
                            ToolbarAction.TEXT_EDIT -> activePanel == KeyboardPanel.TEXT_EDIT
                            ToolbarAction.NUMBER_PAD -> activePanel == KeyboardPanel.NUMBER_PAD
                            ToolbarAction.FONTS -> activePanel == KeyboardPanel.FONTS
                            ToolbarAction.RESIZE -> activePanel == KeyboardPanel.RESIZE
                            else -> false
                        }
                        val itemBg = if (isActive) palette.accentBlue.copy(alpha = 0.24f) else palette.toolbarIconBg
                        val itemTint = if (isActive) palette.accentBlue else palette.toolbarIconTint

                        val itemDragModifier = Modifier
                            .offset {
                                if (isDragging) IntOffset(dragOffsetX.roundToInt(), 0)
                                else IntOffset.Zero
                            }
                            .scale(if (isDragging) 1.22f else 1f)
                            .clip(CircleShape)
                            .pointerInput(index, displayedActions) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingIndex = index
                                        dragOffsetX = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetX += dragAmount.x
                                        val threshold = 38.dp.toPx()
                                        if (dragOffsetX > threshold && index < displayedActions.lastIndex) {
                                            onReorderToolbar(index, index + 1)
                                            draggingIndex = index + 1
                                            dragOffsetX = 0f
                                        } else if (dragOffsetX < -threshold && index > 0) {
                                            onReorderToolbar(index, index - 1)
                                            draggingIndex = index - 1
                                            dragOffsetX = 0f
                                        }
                                    },
                                    onDragEnd = {
                                        draggingIndex = null
                                        dragOffsetX = 0f
                                    },
                                    onDragCancel = {
                                        draggingIndex = null
                                        dragOffsetX = 0f
                                    }
                                )
                            }
                            .clickable { onToolbarAction(action) }
                            .testTag("toolbar_${action.name.lowercase()}")

                        if (isPilotAction) {
                            AutoPilotToolbarIcon(
                                isCrazy = action == ToolbarAction.CRAZY_AUTO_PILOT,
                                isActive = isActive,
                                isGenerating = isPilotGenerating,
                                palette = palette,
                                modifier = itemDragModifier
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = itemBg,
                                border = if (isDragging) BorderStroke(1.5.dp, palette.accentBlue) else null,
                                modifier = Modifier
                                    .size(36.dp)
                                    .then(itemDragModifier)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = toolbarIconFor(action),
                                        contentDescription = action.label,
                                        tint = itemTint,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (settings.voiceInputEnabled && ToolbarAction.VOICE_INPUT !in displayedActions) {
                        Surface(
                            shape = CircleShape,
                            color = palette.toolbarIconBg,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onMicToggle)
                                .testTag("toolbar_voice_input")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice typing",
                                    tint = palette.toolbarIconTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (activePanel == KeyboardPanel.OVERFLOW) palette.accentBlue.copy(alpha = 0.24f) else Color.Transparent,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOverflowToggle)
                            .testTag("toolbar_overflow")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "More keyboard options",
                                tint = if (activePanel == KeyboardPanel.OVERFLOW) palette.accentBlue else palette.toolbarIconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Glowing One-Time Clipboard Paste Pill & Contextual Now Nudge Strip
 * Matches the clean rounded-square back button + luminous center pill capsule layout.
 */
@Composable
private fun NowNudgeTopBarStrip(
    palette: KeyboardPalette,
    primaryNudge: NowNudgeSuggestion,
    secondaryNudge: NowNudgeSuggestion?,
    onNudgeClick: (NowNudgeSuggestion) -> Unit,
    onBackClick: () -> Unit
) {
    val glowColor = if (palette.isDark) Color(0xFF8EF0E4) else palette.accentBlue

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Left rounded-square back button to dismiss the one-time pill back to toolbar
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, palette.keyHintText.copy(alpha = 0.72f)),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .clickable(onClick = onBackClick)
                .testTag("nudge_dismiss_back")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Dismiss suggestion",
                    tint = palette.toolbarIconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Centered glowing pill(s)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 40.dp, end = 6.dp)
        ) {
            GlowingNudgePill(
                palette = palette,
                glowColor = glowColor,
                nudge = primaryNudge,
                isPrimary = true,
                onClick = { onNudgeClick(primaryNudge) }
            )
            if (secondaryNudge != null) {
                GlowingNudgePill(
                    palette = palette,
                    glowColor = palette.accentBlue,
                    nudge = secondaryNudge,
                    isPrimary = false,
                    onClick = { onNudgeClick(secondaryNudge) }
                )
            }
        }
    }
}

@Composable
private fun GlowingNudgePill(
    palette: KeyboardPalette,
    glowColor: Color,
    nudge: NowNudgeSuggestion,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val (icon, labelText, testTagName) = when (nudge) {
        is NowNudgeSuggestion.PasteClip -> Triple(
            Icons.Default.ContentPaste,
            nudge.entry.text.replace('\n', ' ').trim(),
            "nudge_paste_pill"
        )
        is NowNudgeSuggestion.FillPersonal -> {
            val fieldIcon = when (nudge.kind) {
                PersonalFieldKind.NAME -> Icons.Default.Person
                PersonalFieldKind.EMAIL -> Icons.Default.Email
                PersonalFieldKind.PHONE -> Icons.Default.Phone
                PersonalFieldKind.ADDRESS -> Icons.Default.LocationOn
                PersonalFieldKind.PASSPORT -> Icons.Default.Badge
            }
            Triple(fieldIcon, nudge.displayValue, "nudge_personal_${nudge.kind.name.lowercase()}")
        }
        is NowNudgeSuggestion.OpenMaps -> Triple(Icons.Default.LocationOn, nudge.label, "nudge_maps_pill")
        is NowNudgeSuggestion.AddCalendarEvent -> Triple(Icons.Default.Event, nudge.label, "nudge_calendar_pill")
        is NowNudgeSuggestion.OpenUrl -> Triple(Icons.Default.OpenInNew, nudge.label, "nudge_url_pill")
    }

    val imagePath = (nudge as? NowNudgeSuggestion.PasteClip)?.entry?.imagePath
    val hasThumbnail = !imagePath.isNullOrBlank() && File(imagePath).exists()

    // Soft outer halo ring + crisp inner dark pill matching the glowing suggestion design
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(glowColor.copy(alpha = if (isPrimary) 0.14f else 0.09f))
            .border(
                width = if (isPrimary) 2.dp else 1.dp,
                color = glowColor.copy(alpha = if (isPrimary) 0.24f else 0.18f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(2.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (palette.isDark) Color(0xFF1D2024) else palette.keyBackground,
            border = BorderStroke(1.dp, glowColor.copy(alpha = if (isPrimary) 0.85f else 0.55f)),
            modifier = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onClick)
                .testTag(testTagName)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(horizontal = if (isPrimary) 14.dp else 11.dp)
            ) {
                if (!imagePath.isNullOrBlank() && File(imagePath).exists()) {
                    AsyncImage(
                        model = File(imagePath),
                        contentDescription = labelText,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = labelText,
                        tint = if (isPrimary) palette.keyText else palette.accentBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = if (hasThumbnail) "Screenshot" else labelText,
                    color = palette.keyText,
                    fontSize = if (isPrimary) 14.sp else 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Distinct theme-aware continuous voice dictation visualizer strip right in the top bar
 * so the keyboard remains on-screen and animates uniquely per active theme until tapped again.
 */
@Composable
private fun ThemeVoiceStatusStrip(
    palette: KeyboardPalette,
    theme: KeyboardThemeMode,
    language: KeyboardLanguage,
    partialText: String,
    voiceRms: Float,
    onStopMic: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "theme_voice_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_wave_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voice_mic_pulse"
    )

    val amp = (0.35f + voiceRms * 0.65f).coerceIn(0.35f, 1.0f)

    val accentColors: List<Color> = when {
        theme == KeyboardThemeMode.NEON_RGB -> listOf(
            Color(0xFFFF3D7F), Color(0xFFFFAA00), Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFF00E676)
        )
        theme == KeyboardThemeMode.ROYAL_GOLD -> listOf(
            Color(0xFFFFD54F), Color(0xFFFFB300), Color(0xFFFFE082), Color(0xFFFF8F00)
        )
        theme == KeyboardThemeMode.GOOGLE_DARK || theme == KeyboardThemeMode.GOOGLE_LIGHT -> listOf(
            Color(0xFF4285F4), Color(0xFFEA4335), Color(0xFFFBBC05), Color(0xFF34A853)
        )
        theme == KeyboardThemeMode.IPHONE_DARK || theme == KeyboardThemeMode.IPHONE_LIGHT -> listOf(
            Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFF472B6), Color(0xFF60A5FA)
        )
        palette.isGlassBlur -> listOf(
            Color(0xFF7DD3FC), Color(0xFFA78BFA), Color(0xFF34D399), Color(0xFFF472B6)
        )
        else -> listOf(palette.accentBlue, palette.accentBlue.copy(alpha = 0.72f))
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Pulsing Stop / Active Mic button
        Surface(
            shape = CircleShape,
            color = accentColors.first(),
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
            modifier = Modifier
                .size(36.dp)
                .scale(pulse)
                .clip(CircleShape)
                .clickable(onClick = onStopMic)
                .testTag("voice_active_stop_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = "Stop voice typing",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Theme-specific live waveform / Siri orbs / Google dots
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.height(28.dp)
        ) {
            when {
                theme == KeyboardThemeMode.GOOGLE_DARK || theme == KeyboardThemeMode.GOOGLE_LIGHT -> {
                    accentColors.forEachIndexed { idx, col ->
                        val bounce = ((sin(phase + idx * 1.1f) + 1f) * 0.5f) * amp
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .offset(y = (-6f * bounce).dp)
                                .clip(CircleShape)
                                .background(col)
                        )
                    }
                }
                theme == KeyboardThemeMode.IPHONE_DARK || theme == KeyboardThemeMode.IPHONE_LIGHT || palette.isGlassBlur -> {
                    accentColors.take(4).forEachIndexed { idx, col ->
                        val r = 6f + ((sin(phase + idx * 1.3f) + 1f) * 0.5f) * 8f * amp
                        Box(
                            modifier = Modifier
                                .size(r.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(col, col.copy(alpha = 0.25f)))
                                )
                        )
                    }
                }
                else -> {
                    for (i in 0 until 7) {
                        val barColor = accentColors[i % accentColors.size]
                        val wave = ((sin(phase + i * 0.85f) + 1f) * 0.5f)
                        val barHeight = (7f + wave * 18f * amp).dp
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(barHeight)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }
            }
        }

        // Live partial recognized words OR active voice language badge
        Text(
            text = if (partialText.isNotBlank()) {
                partialText
            } else if (language == KeyboardLanguage.ARABIC) {
                "يتحدث بالعربية • اضغط للإيقاف"
            } else {
                "Listening EN • Tap to stop"
            },
            color = palette.keyText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun toolbarIconFor(action: ToolbarAction): ImageVector = when (action) {
    ToolbarAction.WRITING_ASSIST -> Icons.Default.AutoAwesome
    ToolbarAction.AUTO_PILOT -> Icons.Default.FlightTakeoff
    ToolbarAction.CRAZY_AUTO_PILOT -> Icons.Default.LocalFireDepartment
    ToolbarAction.EMOJI -> Icons.Default.EmojiEmotions
    ToolbarAction.TRANSLATE -> Icons.Default.Translate
    ToolbarAction.CLIPBOARD -> Icons.Default.ContentPaste
    ToolbarAction.SETTINGS -> Icons.Default.Settings
    ToolbarAction.HANDWRITING -> Icons.Default.Draw
    ToolbarAction.ONE_HANDED -> Icons.Default.PhoneAndroid
    ToolbarAction.MODE -> Icons.Default.Layers
    ToolbarAction.PASS_SNIPPETS -> Icons.Default.VpnKey
    ToolbarAction.TEXT_EDIT -> Icons.Default.TextFields
    ToolbarAction.NUMBER_PAD -> Icons.Default.Dialpad
    ToolbarAction.VOICE_INPUT -> Icons.Default.Mic
    ToolbarAction.STICKERS -> Icons.Default.AutoAwesome
    ToolbarAction.FONTS -> Icons.Default.FontDownload
    ToolbarAction.RESIZE -> Icons.Default.AspectRatio
}

@Composable
private fun KeysGridArea(
    palette: KeyboardPalette,
    keyShapeStyle: KeyShapeStyle,
    settings: KeyboardSettings,
    panel: KeyboardPanel,
    shiftState: ShiftState,
    arabicShift: Boolean,
    onKeyCommit: (String) -> Unit,
    onCommitSwipeWord: (String) -> Unit,
    onSwipePreview: (String?) -> Unit,
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit,
    onToggleShift: () -> Unit,
    onSwitchLanguage: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onPanelChange: (KeyboardPanel) -> Unit,
    onToggleOneHandedSide: () -> Unit,
    onExitOneHanded: () -> Unit,
    onVoiceInputClick: () -> Unit = {},
    enterAction: KeyboardEnterAction = KeyboardEnterAction.RETURN,
    enterActionLabel: String? = null,
    onEnterAction: (() -> Unit)? = null,
    allowPopups: Boolean = true,
    overlayRootCoords: LayoutCoordinates? = null,
    isAltPopupActive: Boolean = false,
    altCellBoundsInOverlay: Map<Int, Rect> = emptyMap(),
    onShowKeyPreview: (ActiveKeyPreviewState) -> Unit = {},
    onHideKeyPreview: () -> Unit = {},
    onShowAltPopup: (ActiveAltPopupState) -> Unit = {},
    onUpdateAltPopupIndex: (Int) -> Unit = {},
    onDismissAltPopup: () -> Unit = {}
) {
    val isSymbols = panel == KeyboardPanel.SYMBOLS_1 || panel == KeyboardPanel.SYMBOLS_2
    val rows = when (panel) {
        KeyboardPanel.SYMBOLS_1 -> KeyboardLayouts.symbolsPage(1, settings.activeLanguage)
        KeyboardPanel.SYMBOLS_2 -> KeyboardLayouts.symbolsPage(2, settings.activeLanguage)
        else -> KeyboardLayouts.alphaRows(
            language = settings.activeLanguage,
            englishLayout = settings.englishLayout,
            arabicShifted = arabicShift
        )
    }

    val isIosMode = settings.iosSpecialEnabled
    val showDualLang = settings.englishEnabled && settings.arabicEnabled
    val bottomRow = KeyboardLayouts.bottomRow(
        language = settings.activeLanguage,
        isSymbols = isSymbols,
        showLanguageSwitch = showDualLang,
        customSymbols = settings.customSymbols,
        isIosMode = isIosMode
    )

    val effectiveHeightScale = if (isIosMode) settings.iosHeightScale else settings.heightScale
    val keyHeight: Dp = (46f * effectiveHeightScale).dp
    val fontScale = if (isIosMode) settings.iosFontSizeScale else settings.fontSizeScale
    val keyBgAlpha = if (isIosMode) settings.iosKeyTransparency else settings.keyTransparency
    val keyGapDp: Dp = when {
        settings.customStyleEnabled -> settings.customKeySpacingDp.coerceIn(1f, 10f).dp
        isIosMode -> settings.iosKeySpacingDp.coerceIn(1f, 10f).dp
        else -> 4.dp
    }
    val keyRadiusOverrideDp: Float? = when {
        settings.customStyleEnabled -> settings.customKeyRadiusDp.coerceIn(0f, 24f)
        isIosMode -> settings.iosKeyRadiusDp.coerceIn(0f, 24f)
        else -> null
    }
    val keyShadowOn: Boolean = when {
        settings.customStyleEnabled -> settings.customKeyShadow
        isIosMode -> settings.iosKeyShadow
        else -> true
    }
    val showNumRow = if (isIosMode && settings.iosHideNumberRow) false else settings.showNumberRow
    val effectiveKeycapFont = if (isIosMode && settings.keycapFont == KeyboardKeycapFont.MODERN_DEFAULT) {
        KeyboardKeycapFont.IPHONE_SF
    } else {
        settings.keycapFont
    }

    val isOneHanded = settings.keyboardMode == KeyboardMode.ONE_HANDED
    val isSplit = settings.keyboardMode == KeyboardMode.SPLIT
    val isSwipeTypingEnabled = panel == KeyboardPanel.ALPHA && settings.swipeControlMode == SwipeControlMode.SWIPE_TO_TYPE
    val longPressDelayMs = settings.longPressDelayMs.coerceIn(180, 750).toLong()

    // Track Swipe-to-Type geometry and trail inside the 3 letter rows (plain HashMap avoids SnapshotState thrashing)
    val swipeBounds = remember { HashMap<String, Pair<KeyType, Rect>>(40) }
    var alphaBoxCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val trailPoints = remember { mutableStateListOf<Offset>() }
    val touchSlop = LocalViewConfiguration.current.touchSlop

    val currentLanguage by rememberUpdatedState(settings.activeLanguage)
    val currentShift by rememberUpdatedState(shiftState)
    val currentOnCommitSwipeWord by rememberUpdatedState(onCommitSwipeWord)
    val currentOnSwipePreview by rememberUpdatedState(onSwipePreview)
    val currentIsAltPopupActive by rememberUpdatedState(isAltPopupActive)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isOneHanded && settings.oneHandedSide == OneHandedSide.RIGHT) {
            OneHandedSideStrip(
                palette = palette,
                isLeft = false,
                onFlipSide = onToggleOneHandedSide,
                onExpand = onExitOneHanded
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy((keyGapDp.value + 1.5f).dp)
        ) {
            if (showNumRow) {
                KeyRow(
                    keys = KeyboardLayouts.numberRowFor(settings.activeLanguage),
                    palette = palette,
                    keyShapeStyle = keyShapeStyle,
                    keycapFont = effectiveKeycapFont,
                    outputFontStyle = settings.outputFontStyle,
                    keyHeight = (keyHeight * 0.88f),
                    fontScale = fontScale,
                    keyAlpha = keyBgAlpha,
                    keySpacingDp = keyGapDp,
                    keyRadiusOverrideDp = keyRadiusOverrideDp,
                    keyShadowEnabled = keyShadowOn,
                    showAltChars = settings.showAlternativeChars,
                    showPreviewPopup = allowPopups && settings.characterPreviewPopup,
                    allowPopups = allowPopups,
                    longPressDelayMs = longPressDelayMs,
                    overlayRootCoords = overlayRootCoords,
                    altCellBoundsInOverlay = altCellBoundsInOverlay,
                    onShowKeyPreview = onShowKeyPreview,
                    onHideKeyPreview = onHideKeyPreview,
                    onShowAltPopup = onShowAltPopup,
                    onUpdateAltPopupIndex = onUpdateAltPopupIndex,
                    onDismissAltPopup = onDismissAltPopup,
                    isArabic = settings.activeLanguage == KeyboardLanguage.ARABIC,
                    shiftState = shiftState,
                    arabicShift = arabicShift,
                    isSplit = isSplit,
                    swipeControlMode = settings.swipeControlMode,
                    onKeyCommit = onKeyCommit,
                    onBackspace = onBackspace,
                    onDeleteWord = onDeleteWord,
                    onToggleShift = onToggleShift,
                    onSwitchLanguage = onSwitchLanguage,
                    onMoveCursor = onMoveCursor,
                    onSymbolsToggle = {},
                    onOpenEmoji = { onPanelChange(KeyboardPanel.EMOJI) }
                )
            }

            // 3 Alpha / Symbol Rows wrapped in Swipe-to-Type Tracker + Glowing Trail Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { alphaBoxCoords = it }
                    .pointerInput(isSwipeTypingEnabled) {
                        if (!isSwipeTypingEnabled) return@pointerInput
                        val swipeStartMinDistPx = 18.dp.toPx()
                        awaitEachGesture {
                            if (currentIsAltPopupActive) return@awaitEachGesture
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            val startHit = swipeBounds.entries.firstOrNull { (_, info) ->
                                info.second.contains(down.position)
                            }
                            if (startHit?.value?.first != KeyType.CHAR) {
                                // Let Shift/Backspace handle their own tap/swipe-word gestures untouched
                                return@awaitEachGesture
                            }

                            var isSwiping = false
                            val visitedKeys = mutableListOf(startHit.key)

                            try {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (currentIsAltPopupActive) {
                                        isSwiping = false
                                        visitedKeys.clear()
                                        trailPoints.clear()
                                        currentOnSwipePreview(null)
                                        break
                                    }
                                    // Track strictly this finger's pointerId so two-thumb rapid typing never hijacks taps
                                    val active = event.changes.firstOrNull { it.id == down.id }
                                    if (active == null || !active.pressed) break

                                    // If another finger is pressed down, treat this as multi-touch typing, not a swipe
                                    if (!isSwiping && event.changes.count { it.pressed } > 1) {
                                        break
                                    }

                                    val dx = active.position.x - down.position.x
                                    val dy = active.position.y - down.position.y
                                    val movedEnough = (dx * dx + dy * dy) > (swipeStartMinDistPx * swipeStartMinDistPx)

                                    if (!isSwiping) {
                                        if (movedEnough) {
                                            val hit = swipeBounds.entries.firstOrNull { (_, info) ->
                                                info.first == KeyType.CHAR && info.second.contains(active.position)
                                            }
                                            // Only activate swipe & consume once the finger genuinely crosses onto a SECOND distinct key
                                            if (hit != null && hit.key != startHit.key) {
                                                isSwiping = true
                                                visitedKeys.add(hit.key)
                                                active.consume()
                                                trailPoints.clear()
                                                trailPoints.add(down.position)
                                                trailPoints.add(active.position)
                                                val previewList = PredictionEngine.decodeSwipe(visitedKeys.map { it.substringBefore("_r") }, currentLanguage)
                                                currentOnSwipePreview(previewList.firstOrNull())
                                            }
                                        }
                                    } else {
                                        active.consume()
                                        trailPoints.add(active.position)
                                        val hit = swipeBounds.entries.firstOrNull { (_, info) ->
                                            info.first == KeyType.CHAR && info.second.contains(active.position)
                                        }
                                        if (hit != null && visitedKeys.lastOrNull() != hit.key) {
                                            visitedKeys.add(hit.key)
                                            val previewList = PredictionEngine.decodeSwipe(visitedKeys.map { it.substringBefore("_r") }, currentLanguage)
                                            currentOnSwipePreview(previewList.firstOrNull())
                                        }
                                    }
                                }
                            } finally {
                                if (isSwiping && visitedKeys.size >= 2) {
                                    val decoded = PredictionEngine.decodeSwipe(visitedKeys.map { it.substringBefore("_r") }, currentLanguage)
                                    val best = decoded.firstOrNull()
                                    if (!best.isNullOrBlank()) {
                                        val formatted = if (currentLanguage == KeyboardLanguage.ENGLISH_UK &&
                                            currentShift == ShiftState.ON &&
                                            best.firstOrNull()?.isLowerCase() == true
                                        ) {
                                            best.replaceFirstChar { it.uppercase() }
                                        } else {
                                            best
                                        }
                                        currentOnCommitSwipeWord(formatted)
                                    }
                                }
                                currentOnSwipePreview(null)
                                trailPoints.clear()
                            }
                        }
                    }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy((keyGapDp.value + 1.5f).dp)
                ) {
                    rows.forEachIndexed { rowIdx, rowKeys ->
                        val iosRow2Inset = isIosMode &&
                            !isSymbols &&
                            settings.activeLanguage != KeyboardLanguage.ARABIC &&
                            settings.englishLayout == "QWERTY" &&
                            rowIdx == 1
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (iosRow2Inset) Modifier.padding(horizontal = 14.dp) else Modifier)
                        ) {
                            KeyRow(
                                keys = rowKeys,
                                palette = palette,
                                keyShapeStyle = keyShapeStyle,
                                keycapFont = effectiveKeycapFont,
                                outputFontStyle = settings.outputFontStyle,
                                keyHeight = keyHeight,
                                fontScale = fontScale,
                                keyAlpha = keyBgAlpha,
                                keySpacingDp = keyGapDp,
                                keyRadiusOverrideDp = keyRadiusOverrideDp,
                                keyShadowEnabled = keyShadowOn,
                                showAltChars = settings.showAlternativeChars,
                                showPreviewPopup = allowPopups && settings.characterPreviewPopup,
                                allowPopups = allowPopups,
                                longPressDelayMs = longPressDelayMs,
                                overlayRootCoords = overlayRootCoords,
                                altCellBoundsInOverlay = altCellBoundsInOverlay,
                                onShowKeyPreview = onShowKeyPreview,
                                onHideKeyPreview = onHideKeyPreview,
                                onShowAltPopup = onShowAltPopup,
                                onUpdateAltPopupIndex = onUpdateAltPopupIndex,
                                onDismissAltPopup = onDismissAltPopup,
                                isArabic = settings.activeLanguage == KeyboardLanguage.ARABIC,
                                shiftState = shiftState,
                                arabicShift = arabicShift,
                                isSplit = isSplit,
                                swipeControlMode = settings.swipeControlMode,
                                onKeyPositioned = if (isSwipeTypingEnabled) {
                                    { spec, coords ->
                                        val parent = alphaBoxCoords
                                        if (parent != null && parent.isAttached && coords.isAttached) {
                                            swipeBounds["${spec.output}_r${rowIdx}"] = spec.type to parent.localBoundingBoxOf(coords, false)
                                        }
                                    }
                                } else null,
                                onKeyCommit = onKeyCommit,
                                onBackspace = onBackspace,
                                onDeleteWord = onDeleteWord,
                                onToggleShift = onToggleShift,
                                onSwitchLanguage = onSwitchLanguage,
                                onMoveCursor = onMoveCursor,
                                onSymbolsToggle = {
                                    onPanelChange(
                                        if (panel == KeyboardPanel.SYMBOLS_1) KeyboardPanel.SYMBOLS_2 else KeyboardPanel.SYMBOLS_1
                                    )
                                },
                                onOpenEmoji = { onPanelChange(KeyboardPanel.EMOJI) }
                            )
                        }
                    }
                }

                // Glowing Samsung-style Swipe-to-Type Trail Overlay
                if (trailPoints.size >= 2) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val path = Path().apply {
                            moveTo(trailPoints.first().x, trailPoints.first().y)
                            for (i in 1 until trailPoints.size) {
                                val prev = trailPoints[i - 1]
                                val curr = trailPoints[i]
                                quadraticTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
                            }
                            lineTo(trailPoints.last().x, trailPoints.last().y)
                        }
                        drawPath(
                            path = path,
                            color = palette.accentBlue.copy(alpha = 0.35f),
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = path,
                            color = palette.accentBlue,
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }

            KeyRow(
                keys = bottomRow,
                palette = palette,
                keyShapeStyle = keyShapeStyle,
                keycapFont = effectiveKeycapFont,
                outputFontStyle = settings.outputFontStyle,
                keyHeight = keyHeight,
                fontScale = fontScale,
                keyAlpha = keyBgAlpha,
                keySpacingDp = keyGapDp,
                keyRadiusOverrideDp = keyRadiusOverrideDp,
                keyShadowEnabled = keyShadowOn,
                showAltChars = false,
                showPreviewPopup = false,
                allowPopups = allowPopups,
                longPressDelayMs = longPressDelayMs,
                overlayRootCoords = overlayRootCoords,
                altCellBoundsInOverlay = altCellBoundsInOverlay,
                onShowKeyPreview = onShowKeyPreview,
                onHideKeyPreview = onHideKeyPreview,
                onShowAltPopup = onShowAltPopup,
                onUpdateAltPopupIndex = onUpdateAltPopupIndex,
                onDismissAltPopup = onDismissAltPopup,
                isArabic = settings.activeLanguage == KeyboardLanguage.ARABIC,
                shiftState = shiftState,
                arabicShift = arabicShift,
                isSplit = false,
                swipeControlMode = settings.swipeControlMode,
                enterAction = enterAction,
                enterActionLabel = enterActionLabel,
                onEnterAction = onEnterAction,
                onKeyCommit = onKeyCommit,
                onBackspace = onBackspace,
                onDeleteWord = onDeleteWord,
                onToggleShift = onToggleShift,
                onSwitchLanguage = onSwitchLanguage,
                onMoveCursor = onMoveCursor,
                onSymbolsToggle = {
                    onPanelChange(if (isSymbols) KeyboardPanel.ALPHA else KeyboardPanel.SYMBOLS_1)
                },
                onOpenEmoji = { onPanelChange(KeyboardPanel.EMOJI) },
                onEmojiLongPressVoice = onVoiceInputClick,
                showEmojiMicBadge = isIosMode && settings.voiceInputEnabled
            )
        }

        if (isOneHanded && settings.oneHandedSide == OneHandedSide.LEFT) {
            OneHandedSideStrip(
                palette = palette,
                isLeft = true,
                onFlipSide = onToggleOneHandedSide,
                onExpand = onExitOneHanded
            )
        }
    }
}

@Composable
private fun OneHandedSideStrip(
    palette: KeyboardPalette,
    isLeft: Boolean,
    onFlipSide: () -> Unit,
    onExpand: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(56.dp)
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(onClick = onExpand) {
            Icon(Icons.Default.OpenInFull, contentDescription = "Full width keyboard", tint = palette.toolbarIconTint)
        }
        IconButton(onClick = onFlipSide) {
            Icon(
                imageVector = if (isLeft) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Switch one-handed side",
                tint = palette.toolbarIconTint
            )
        }
    }
}

@Composable
private fun KeyRow(
    keys: List<KeySpec>,
    palette: KeyboardPalette,
    keyShapeStyle: KeyShapeStyle,
    keycapFont: KeyboardKeycapFont,
    outputFontStyle: OutputFontStyle,
    keyHeight: Dp,
    fontScale: Float,
    keyAlpha: Float,
    keySpacingDp: Dp = 4.dp,
    keyRadiusOverrideDp: Float? = null,
    keyShadowEnabled: Boolean = true,
    showAltChars: Boolean,
    showPreviewPopup: Boolean,
    allowPopups: Boolean,
    longPressDelayMs: Long = 380L,
    overlayRootCoords: LayoutCoordinates? = null,
    altCellBoundsInOverlay: Map<Int, Rect> = emptyMap(),
    onShowKeyPreview: (ActiveKeyPreviewState) -> Unit = {},
    onHideKeyPreview: () -> Unit = {},
    onShowAltPopup: (ActiveAltPopupState) -> Unit = {},
    onUpdateAltPopupIndex: (Int) -> Unit = {},
    onDismissAltPopup: () -> Unit = {},
    isArabic: Boolean,
    shiftState: ShiftState,
    arabicShift: Boolean,
    isSplit: Boolean,
    swipeControlMode: SwipeControlMode,
    enterAction: KeyboardEnterAction = KeyboardEnterAction.RETURN,
    enterActionLabel: String? = null,
    onEnterAction: (() -> Unit)? = null,
    onKeyPositioned: ((KeySpec, LayoutCoordinates) -> Unit)? = null,
    onKeyCommit: (String) -> Unit,
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit,
    onToggleShift: () -> Unit,
    onSwitchLanguage: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onSymbolsToggle: () -> Unit,
    onOpenEmoji: () -> Unit = {},
    onEmojiLongPressVoice: () -> Unit = {},
    showEmojiMicBadge: Boolean = false
) {
    val splitMid = keys.size / 2
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(keySpacingDp)
    ) {
        keys.forEachIndexed { index, keySpec ->
            if (isSplit && index == splitMid) {
                Spacer(modifier = Modifier.weight(1.4f))
            }
            KeyboardKeyButton(
                keySpec = keySpec,
                palette = palette,
                keyShapeStyle = keyShapeStyle,
                keycapFont = keycapFont,
                outputFontStyle = outputFontStyle,
                keyHeight = keyHeight,
                fontScale = fontScale,
                keyAlpha = keyAlpha,
                keyRadiusOverrideDp = keyRadiusOverrideDp,
                keyShadowEnabled = keyShadowEnabled,
                showAltChars = showAltChars,
                showPreviewPopup = showPreviewPopup,
                allowPopups = allowPopups,
                longPressDelayMs = longPressDelayMs,
                overlayRootCoords = overlayRootCoords,
                altCellBoundsInOverlay = altCellBoundsInOverlay,
                onShowKeyPreview = onShowKeyPreview,
                onHideKeyPreview = onHideKeyPreview,
                onShowAltPopup = onShowAltPopup,
                onUpdateAltPopupIndex = onUpdateAltPopupIndex,
                onDismissAltPopup = onDismissAltPopup,
                isArabic = isArabic,
                shiftState = shiftState,
                arabicShift = arabicShift,
                swipeControlMode = swipeControlMode,
                enterAction = enterAction,
                enterActionLabel = enterActionLabel,
                onEnterAction = onEnterAction,
                onKeyPositioned = onKeyPositioned,
                onCommit = onKeyCommit,
                onBackspace = onBackspace,
                onDeleteWord = onDeleteWord,
                onToggleShift = onToggleShift,
                onSwitchLanguage = onSwitchLanguage,
                onMoveCursor = onMoveCursor,
                onSymbolsToggle = onSymbolsToggle,
                onOpenEmoji = onOpenEmoji,
                onEmojiLongPressVoice = onEmojiLongPressVoice,
                showEmojiMicBadge = showEmojiMicBadge,
                modifier = Modifier.weight(keySpec.weight)
            )
        }
    }
}

@Composable
private fun KeyboardKeyButton(
    keySpec: KeySpec,
    palette: KeyboardPalette,
    keyShapeStyle: KeyShapeStyle,
    keycapFont: KeyboardKeycapFont,
    outputFontStyle: OutputFontStyle,
    keyHeight: Dp,
    fontScale: Float,
    keyAlpha: Float,
    keyRadiusOverrideDp: Float? = null,
    keyShadowEnabled: Boolean = true,
    showAltChars: Boolean,
    showPreviewPopup: Boolean,
    allowPopups: Boolean,
    longPressDelayMs: Long = 380L,
    overlayRootCoords: LayoutCoordinates? = null,
    altCellBoundsInOverlay: Map<Int, Rect> = emptyMap(),
    onShowKeyPreview: (ActiveKeyPreviewState) -> Unit = {},
    onHideKeyPreview: () -> Unit = {},
    onShowAltPopup: (ActiveAltPopupState) -> Unit = {},
    onUpdateAltPopupIndex: (Int) -> Unit = {},
    onDismissAltPopup: () -> Unit = {},
    isArabic: Boolean,
    shiftState: ShiftState,
    arabicShift: Boolean,
    swipeControlMode: SwipeControlMode,
    enterAction: KeyboardEnterAction = KeyboardEnterAction.RETURN,
    enterActionLabel: String? = null,
    onEnterAction: (() -> Unit)? = null,
    onKeyPositioned: ((KeySpec, LayoutCoordinates) -> Unit)? = null,
    onCommit: (String) -> Unit,
    onBackspace: () -> Unit,
    onDeleteWord: () -> Unit,
    onToggleShift: () -> Unit,
    onSwitchLanguage: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onSymbolsToggle: () -> Unit,
    onOpenEmoji: () -> Unit = {},
    onEmojiLongPressVoice: () -> Unit = {},
    showEmojiMicBadge: Boolean = false,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var keyBoxCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val repeatScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop

    val currentOnCommit by rememberUpdatedState(onCommit)
    val currentOnEnterAction by rememberUpdatedState(onEnterAction)
    val currentOnBackspace by rememberUpdatedState(onBackspace)
    val currentOnDeleteWord by rememberUpdatedState(onDeleteWord)
    val currentOnToggleShift by rememberUpdatedState(onToggleShift)
    val currentOnSwitchLanguage by rememberUpdatedState(onSwitchLanguage)
    val currentOnMoveCursor by rememberUpdatedState(onMoveCursor)
    val currentOnSymbolsToggle by rememberUpdatedState(onSymbolsToggle)
    val currentOnOpenEmoji by rememberUpdatedState(onOpenEmoji)
    val currentOnEmojiLongPressVoice by rememberUpdatedState(onEmojiLongPressVoice)
    val currentOverlayRootCoords by rememberUpdatedState(overlayRootCoords)
    val currentAltCellBounds by rememberUpdatedState(altCellBoundsInOverlay)
    val currentOnShowKeyPreview by rememberUpdatedState(onShowKeyPreview)
    val currentOnHideKeyPreview by rememberUpdatedState(onHideKeyPreview)
    val currentOnShowAltPopup by rememberUpdatedState(onShowAltPopup)
    val currentOnUpdateAltPopupIndex by rememberUpdatedState(onUpdateAltPopupIndex)
    val currentOnDismissAltPopup by rememberUpdatedState(onDismissAltPopup)
    val currentLongPressDelay by rememberUpdatedState(longPressDelayMs)
    val currentKeySpec by rememberUpdatedState(keySpec)
    val currentShowPreviewPopup by rememberUpdatedState(showPreviewPopup)
    val currentFontScale by rememberUpdatedState(fontScale)

    val isActionHighlighted = keySpec.type == KeyType.ENTER && (
        enterAction != KeyboardEnterAction.RETURN ||
            keyShapeStyle == KeyShapeStyle.GBOARD_PILL
        )

    val keyShape: Shape = remember(keyRadiusOverrideDp, keyShapeStyle, keySpec.type) {
        when {
            keyRadiusOverrideDp != null -> RoundedCornerShape(keyRadiusOverrideDp.coerceIn(0f, 24f).dp)
            keyShapeStyle == KeyShapeStyle.GBOARD_PILL && keySpec.type == KeyType.ENTER -> CircleShape
            keyShapeStyle == KeyShapeStyle.GBOARD_PILL && keySpec.type == KeyType.SPACE -> CircleShape
            else -> RoundedCornerShape(keyShapeStyle.cornerDp.dp)
        }
    }
    val currentKeyShape by rememberUpdatedState(keyShape)

    val bgColor = when (keySpec.type) {
        KeyType.ENTER -> if (isActionHighlighted) {
            if (isPressed) palette.keyPressedBackground else palette.actionKeyBackground
        } else {
            if (isPressed) palette.keyPressedBackground
            else palette.modifierKeyBackground.copy(alpha = (palette.modifierKeyBackground.alpha * keyAlpha).coerceIn(0f, 1f))
        }
        KeyType.SHIFT, KeyType.BACKSPACE, KeyType.SYMBOLS, KeyType.LANGUAGE, KeyType.EMOJI ->
            if (isPressed) palette.keyPressedBackground
            else palette.modifierKeyBackground.copy(alpha = (palette.modifierKeyBackground.alpha * keyAlpha).coerceIn(0f, 1f))
        else ->
            if (isPressed) palette.keyPressedBackground
            else palette.keyBackground.copy(alpha = (palette.keyBackground.alpha * keyAlpha).coerceIn(0f, 1f))
    }

    val contentTint = if (isActionHighlighted) {
        if (palette.actionKeyBackground.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
    } else {
        palette.keyText
    }

    val displayLabel = remember(keySpec, shiftState, isArabic) {
        if (!isArabic && keySpec.type == KeyType.CHAR && keySpec.label.length == 1 && keySpec.label[0].isLetter()) {
            if (shiftState == ShiftState.OFF) keySpec.label.lowercase() else keySpec.label.uppercase()
        } else {
            keySpec.label
        }
    }

    val keyFontFamily = keycapFont.resolveReactiveFamily(isArabic)
    val currentKeyFontFamily by rememberUpdatedState(keyFontFamily)
    val renderedLabel = remember(displayLabel, keySpec.type, outputFontStyle) {
        if (keySpec.type == KeyType.CHAR) {
            KeyboardFontEngine.previewKeyLabel(displayLabel, outputFontStyle)
        } else {
            displayLabel
        }
    }
    val currentRenderedLabel by rememberUpdatedState(renderedLabel)
    val tag = remember(keySpec.type, keySpec.label) { "key_${keySpec.type.name.lowercase()}_${keySpec.label}" }

    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            keyBoxCoords = coords
            onKeyPositioned?.invoke(keySpec, coords)
        }
    ) {
        val gestureModifier = when (keySpec.type) {
            KeyType.SPACE -> Modifier
                .pointerInput(swipeControlMode) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (swipeControlMode != SwipeControlMode.NONE) {
                                dragAccum += dragAmount
                                if (dragAccum > 24f) {
                                    currentOnMoveCursor(1)
                                    dragAccum = 0f
                                } else if (dragAccum < -24f) {
                                    currentOnMoveCursor(-1)
                                    dragAccum = 0f
                                }
                            }
                        },
                        onDragEnd = { dragAccum = 0f }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = { currentOnCommit(" ") }
                    )
                }

            KeyType.BACKSPACE -> Modifier.pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    var lastX = down.position.x
                    var totalDx = 0f
                    var swipedWord = false
                    currentOnBackspace()
                    val repeatJob = repeatScope.launch {
                        delay(360L)
                        var deletedCount = 0
                        while (isActive) {
                            currentOnBackspace()
                            deletedCount++
                            delay(if (deletedCount > 10) 35L else 62L)
                        }
                    }
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val activeChange = event.changes.firstOrNull { it.pressed }
                            if (activeChange != null) {
                                val dx = activeChange.position.x - lastX
                                lastX = activeChange.position.x
                                totalDx += dx
                                if (!swipedWord && totalDx < -48f) {
                                    swipedWord = true
                                    repeatJob.cancel()
                                    currentOnDeleteWord()
                                }
                            }
                            if (event.changes.all { !it.pressed }) break
                        }
                    } finally {
                        repeatJob.cancel()
                        isPressed = false
                    }
                }
            }

            else -> Modifier.pointerInput(keySpec.output, keySpec.type, allowPopups) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    var altPopupOpened = false
                    var voiceLongPressed = false
                    var cancelledByMovement = false
                    var selectedAltIdx = 0

                    val spec = currentKeySpec
                    val root = currentOverlayRootCoords
                    val kCoords = keyBoxCoords
                    val anchorRect = if (root != null && kCoords != null && root.isAttached && kCoords.isAttached) {
                        root.localBoundingBoxOf(kCoords, false)
                    } else null

                    if (allowPopups && currentShowPreviewPopup && spec.type == KeyType.CHAR && anchorRect != null) {
                        currentOnShowKeyPreview(
                            ActiveKeyPreviewState(
                                renderedLabel = currentRenderedLabel,
                                anchorRectInOverlay = anchorRect,
                                keyShape = currentKeyShape,
                                fontScale = currentFontScale,
                                keyFontFamily = currentKeyFontFamily
                            )
                        )
                    }

                    val canLongPress = spec.type == KeyType.EMOJI || spec.altChars.isNotEmpty()
                    val longPressJob = if (canLongPress && allowPopups) {
                        repeatScope.launch {
                            delay(currentLongPressDelay)
                            val latestSpec = currentKeySpec
                            if (latestSpec.type == KeyType.EMOJI) {
                                voiceLongPressed = true
                                isPressed = false
                                currentOnHideKeyPreview()
                                currentOnEmojiLongPressVoice()
                            } else if (latestSpec.altChars.isNotEmpty() && anchorRect != null) {
                                altPopupOpened = true
                                selectedAltIdx = 0
                                currentOnHideKeyPreview()
                                currentOnShowAltPopup(
                                    ActiveAltPopupState(
                                        keySpec = latestSpec,
                                        altChars = latestSpec.altChars,
                                        anchorRectInOverlay = anchorRect,
                                        keyFontFamily = currentKeyFontFamily,
                                        selectedIndex = 0
                                    )
                                )
                            }
                        }
                    } else null

                    try {
                        val tapCancelDistPx = maxOf(size.height.toFloat() * 1.1f, 52.dp.toPx())
                        val tapCancelDistSq = tapCancelDistPx * tapCancelDistPx
                        while (true) {
                            val event = awaitPointerEvent()
                            val active = event.changes.firstOrNull { it.id == down.id }
                            if (active == null || !active.pressed) break

                            if (altPopupOpened) {
                                active.consume()
                                val r = currentOverlayRootCoords
                                val kc = keyBoxCoords
                                if (r != null && kc != null && r.isAttached && kc.isAttached) {
                                    val pointerInOverlay = r.localPositionOf(kc, active.position)
                                    val resolved = resolveAltIndexForPointer(
                                        pointerInOverlay = pointerInOverlay,
                                        cellRects = currentAltCellBounds,
                                        itemCount = currentKeySpec.altChars.size
                                    )
                                    if (resolved != selectedAltIdx) {
                                        selectedAltIdx = resolved
                                        currentOnUpdateAltPopupIndex(resolved)
                                    }
                                }
                            } else if (!voiceLongPressed) {
                                val dx = active.position.x - down.position.x
                                val dy = active.position.y - down.position.y
                                // Only cancel a quick tap if a real multi-key swipe consumed it OR finger dragged far off the key
                                if (active.isConsumed || (dx * dx + dy * dy) > tapCancelDistSq) {
                                    cancelledByMovement = true
                                    longPressJob?.cancel()
                                    currentOnHideKeyPreview()
                                    isPressed = false
                                    break
                                }
                            }
                        }

                        longPressJob?.cancel()
                        val finalSpec = currentKeySpec
                        if (altPopupOpened && finalSpec.altChars.isNotEmpty()) {
                            val chosen = finalSpec.altChars[selectedAltIdx.coerceIn(0, finalSpec.altChars.lastIndex)]
                            currentOnDismissAltPopup()
                            currentOnCommit(chosen)
                        } else if (!voiceLongPressed && !cancelledByMovement) {
                            when (finalSpec.type) {
                                KeyType.CHAR, KeyType.COMMA, KeyType.PERIOD -> currentOnCommit(finalSpec.output)
                                KeyType.SHIFT -> currentOnToggleShift()
                                KeyType.SYMBOLS -> currentOnSymbolsToggle()
                                KeyType.LANGUAGE -> currentOnSwitchLanguage()
                                KeyType.EMOJI -> currentOnOpenEmoji()
                                KeyType.ENTER -> {
                                    val actionCallback = currentOnEnterAction
                                    if (actionCallback != null) actionCallback() else currentOnCommit("\n")
                                }
                                KeyType.BACKSPACE, KeyType.SPACE, KeyType.SPACER -> Unit
                            }
                        }
                    } finally {
                        longPressJob?.cancel()
                        isPressed = false
                        currentOnHideKeyPreview()
                        if (altPopupOpened) {
                            currentOnDismissAltPopup()
                        }
                    }
                }
            }
        }

        // Authentic bottom shadow lip for iPhone Classic / Samsung Light keycaps (GPU-cheap, zero RenderNode shadow overhead)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(keyHeight)
                .then(
                    if (keyShadowEnabled && palette.keyShadowLipColor != Color.Transparent) {
                        Modifier
                            .clip(keyShape)
                            .background(palette.keyShadowLipColor)
                            .padding(bottom = if (isPressed) 0.dp else 1.5.dp)
                    } else Modifier
                )
        ) {
            Surface(
                shape = keyShape,
                color = bgColor,
                shadowElevation = 0.dp,
                border = if (palette.keyBorderColor != Color.Transparent) {
                    BorderStroke(0.75.dp, palette.keyBorderColor)
                } else null,
                modifier = Modifier
                    .fillMaxSize()
                    .then(gestureModifier)
                    .semantics {
                        contentDescription = when (keySpec.type) {
                            KeyType.SHIFT -> "Shift"
                            KeyType.BACKSPACE -> "Backspace"
                            KeyType.LANGUAGE -> "Switch language"
                            KeyType.EMOJI -> "Emoji"
                            KeyType.SYMBOLS -> "Symbols"
                            KeyType.ENTER -> enterActionLabel ?: when (enterAction) {
                                KeyboardEnterAction.GO -> if (isArabic) "انتقال" else "Go"
                                KeyboardEnterAction.SEARCH -> if (isArabic) "بحث" else "Search"
                                KeyboardEnterAction.SEND -> if (isArabic) "إرسال" else "Send"
                                KeyboardEnterAction.NEXT -> if (isArabic) "التالي" else "Next"
                                KeyboardEnterAction.PREVIOUS -> if (isArabic) "السابق" else "Previous"
                                KeyboardEnterAction.DONE -> if (isArabic) "تم" else "Done"
                                KeyboardEnterAction.RETURN -> "Enter"
                            }
                            KeyType.SPACE -> "Spacebar"
                            else -> keySpec.label
                        }
                    }
                    .testTag(tag)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    when (keySpec.type) {
                        KeyType.SHIFT -> {
                            val active = if (isArabic) arabicShift else shiftState != ShiftState.OFF
                            val icon = if (!isArabic && shiftState == ShiftState.CAPS_LOCK) {
                                Icons.Default.KeyboardCapslock
                            } else {
                                Icons.Default.ArrowUpward
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = "Shift",
                                tint = if (active) palette.accentBlue else palette.keyText,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        KeyType.BACKSPACE -> Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Backspace",
                            tint = palette.keyText,
                            modifier = Modifier.size(20.dp)
                        )

                        KeyType.LANGUAGE -> Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Switch language",
                            tint = palette.keyText,
                            modifier = Modifier.size(20.dp)
                        )

                        KeyType.EMOJI -> Box(modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Default.SentimentSatisfiedAlt,
                                contentDescription = "Emoji",
                                tint = palette.keyText,
                                modifier = Modifier.size(20.dp).align(Alignment.Center)
                            )
                            if (showEmojiMicBadge) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Hold for voice input",
                                    tint = palette.keyHintText,
                                    modifier = Modifier
                                        .size(11.dp)
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp, bottom = 1.dp)
                                )
                            }
                        }

                        KeyType.ENTER -> {
                            val showCustomText = !enterActionLabel.isNullOrBlank() &&
                                enterActionLabel.length <= 6 &&
                                keyShapeStyle != KeyShapeStyle.GBOARD_PILL
                            if (showCustomText) {
                                Text(
                                    text = enterActionLabel.orEmpty(),
                                    color = contentTint,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else if (enterAction == KeyboardEnterAction.GO && keyShapeStyle != KeyShapeStyle.GBOARD_PILL) {
                                Text(
                                    text = if (isArabic) "انتقال" else "Go",
                                    color = contentTint,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                val icon = when (enterAction) {
                                    KeyboardEnterAction.GO -> Icons.AutoMirrored.Filled.ArrowForward
                                    KeyboardEnterAction.SEARCH -> Icons.Default.Search
                                    KeyboardEnterAction.SEND -> Icons.AutoMirrored.Filled.Send
                                    KeyboardEnterAction.NEXT -> Icons.AutoMirrored.Filled.KeyboardTab
                                    KeyboardEnterAction.PREVIOUS -> Icons.AutoMirrored.Filled.ArrowBack
                                    KeyboardEnterAction.DONE -> Icons.Default.Check
                                    KeyboardEnterAction.RETURN -> Icons.AutoMirrored.Filled.KeyboardReturn
                                }
                                val desc = when (enterAction) {
                                    KeyboardEnterAction.GO -> "Go"
                                    KeyboardEnterAction.SEARCH -> "Search"
                                    KeyboardEnterAction.SEND -> "Send"
                                    KeyboardEnterAction.NEXT -> "Next"
                                    KeyboardEnterAction.PREVIOUS -> "Previous"
                                    KeyboardEnterAction.DONE -> "Done"
                                    KeyboardEnterAction.RETURN -> "Enter"
                                }
                                Icon(
                                    imageVector = icon,
                                    contentDescription = desc,
                                    tint = contentTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        KeyType.SPACE -> Text(
                            text = displayLabel,
                            color = if (keyShapeStyle == KeyShapeStyle.IPHONE_CLASSIC) palette.keyText else palette.keyHintText,
                            fontSize = (13.5f * fontScale).sp,
                            fontWeight = if (keyShapeStyle == KeyShapeStyle.IPHONE_CLASSIC) FontWeight.Medium else FontWeight.Normal,
                            fontFamily = keyFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        KeyType.SYMBOLS -> Text(
                            text = keySpec.label,
                            color = palette.keyText,
                            fontSize = (13.5f * fontScale).sp,
                            fontWeight = if (keyShapeStyle == KeyShapeStyle.IPHONE_CLASSIC) FontWeight.SemiBold else FontWeight.Medium,
                            fontFamily = keyFontFamily
                        )

                        else -> {
                            if (showAltChars && !keySpec.altLabel.isNullOrEmpty()) {
                                Text(
                                    text = keySpec.altLabel,
                                    color = palette.keyHintText,
                                    fontSize = 9.sp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 2.dp, end = 4.dp)
                                )
                            }
                            Text(
                                text = renderedLabel,
                                color = palette.keyText,
                                fontSize = (if (renderedLabel.length > 1) 15f else 19.5f * fontScale).sp,
                                fontWeight = if (keyShapeStyle == KeyShapeStyle.IPHONE_CLASSIC) FontWeight.Medium else FontWeight.Normal,
                                fontFamily = keyFontFamily,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Volatile
private var cachedVibrator: Vibrator? = null
private val cachedHapticEffect: VibrationEffect? by lazy {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        VibrationEffect.createOneShot(12L, VibrationEffect.DEFAULT_AMPLITUDE)
    } else null
}

internal fun triggerKeyHaptic(context: Context) {
    runCatching {
        val vibrator = cachedVibrator ?: run {
            val appCtx = context.applicationContext
            val v = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            cachedVibrator = v
            v
        } ?: return
        val effect = cachedHapticEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && effect != null) {
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(12L)
        }
    }
}
