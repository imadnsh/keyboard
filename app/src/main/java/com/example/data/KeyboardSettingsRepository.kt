package com.example.data

import android.content.Context
import android.os.UserManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Context.keyboardDataStore: DataStore<Preferences> by preferencesDataStore(name = "smartkey_settings")

class KeyboardSettingsRepository private constructor(context: Context) {

    private val storageContext: Context = run {
        val appCtx = context.applicationContext
        val deviceCtx = appCtx.createDeviceProtectedStorageContext()
        val um = appCtx.getSystemService(UserManager::class.java)
        if (um == null || um.isUserUnlocked) {
            runCatching {
                val oldFile = File(appCtx.filesDir, "datastore/smartkey_settings.preferences_pb")
                val newFile = File(deviceCtx.filesDir, "datastore/smartkey_settings.preferences_pb")
                if (oldFile.exists() && !newFile.exists()) {
                    newFile.parentFile?.mkdirs()
                    oldFile.copyTo(newFile, overwrite = false)
                }
            }
        }
        deviceCtx
    }

    private val dataStore = storageContext.keyboardDataStore

    private object Keys {
        val ENGLISH_ENABLED = booleanPreferencesKey("english_enabled")
        val ARABIC_ENABLED = booleanPreferencesKey("arabic_enabled")
        val ENGLISH_LAYOUT = stringPreferencesKey("english_layout")
        val ARABIC_LAYOUT = stringPreferencesKey("arabic_layout")
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")

        val PREDICTIVE_TEXT = booleanPreferencesKey("predictive_text")
        val AUTO_REPLACE = booleanPreferencesKey("auto_replace")
        val AUTO_SPELL_CHECK = booleanPreferencesKey("auto_spell_check")
        val SUGGEST_EMOJIS = booleanPreferencesKey("suggest_emojis")
        val SUGGEST_STICKERS = booleanPreferencesKey("suggest_stickers")
        val AUTO_CAPITALISE = booleanPreferencesKey("auto_capitalise")
        val AUTO_SPACING = booleanPreferencesKey("auto_spacing")
        val AUTO_PUNCTUATE = booleanPreferencesKey("auto_punctuate")
        val TEXT_SHORTCUTS = stringPreferencesKey("text_shortcuts_json")

        val KEYBOARD_TOOLBAR = booleanPreferencesKey("keyboard_toolbar")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val FOLLOW_SYSTEM_DARK = booleanPreferencesKey("follow_system_dark")
        val THEME = stringPreferencesKey("theme")
        val KEY_SHAPE_OVERRIDE = stringPreferencesKey("key_shape_override")
        val EMOJI_STYLE_OVERRIDE = stringPreferencesKey("emoji_style_override")
        val KEYBOARD_MODE = stringPreferencesKey("keyboard_mode")
        val ONE_HANDED_SIDE = stringPreferencesKey("one_handed_side")
        val HEIGHT_SCALE = floatPreferencesKey("height_scale")
        val WIDTH_SCALE = floatPreferencesKey("width_scale")
        val BOTTOM_OFFSET_DP = floatPreferencesKey("bottom_offset_dp")
        val KEY_TRANSPARENCY = floatPreferencesKey("key_transparency")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val SHOW_ALT_CHARS = booleanPreferencesKey("show_alt_chars")
        val FONT_SIZE_SCALE = floatPreferencesKey("font_size_scale")
        val KEYCAP_FONT = stringPreferencesKey("keycap_font")
        val OUTPUT_FONT_STYLE = stringPreferencesKey("output_font_style")
        val CUSTOM_SYMBOLS = stringPreferencesKey("custom_symbols")
        val TOOLBAR_ITEMS = stringPreferencesKey("toolbar_items_json")

        val SWIPE_CONTROL_MODE = stringPreferencesKey("swipe_control_mode")
        val LONG_PRESS_DELAY = intPreferencesKey("long_press_delay")
        val VIBRATION_FEEDBACK = booleanPreferencesKey("vibration_feedback")
        val SOUND_ON_KEYPRESS = booleanPreferencesKey("sound_on_keypress")
        val CHAR_PREVIEW_POPUP = booleanPreferencesKey("char_preview_popup")

        val VOICE_INPUT_ENABLED = booleanPreferencesKey("voice_input_enabled")
        val HANDWRITING_LANG = stringPreferencesKey("handwriting_lang")
        val HANDWRITING_STROKE = floatPreferencesKey("handwriting_stroke")
        val TRANSLATION_SOURCE = stringPreferencesKey("translation_source")
        val TRANSLATION_TARGET = stringPreferencesKey("translation_target")
        val S_PEN_TO_TEXT = booleanPreferencesKey("s_pen_to_text")
        val SAVE_SCREENSHOTS = booleanPreferencesKey("save_screenshots")
        val THIRD_PARTY_EMOJI_SEARCH = booleanPreferencesKey("third_party_emoji_search")
        val THIRD_PARTY_STICKERS = booleanPreferencesKey("third_party_stickers")
        val SHOW_HIDE_BUTTON = booleanPreferencesKey("show_hide_button")
        val AI_PERSONA = stringPreferencesKey("ai_assistant_persona")
        val AUTO_PILOT_ACTIVE = booleanPreferencesKey("auto_pilot_active")
        val CRAZY_AUTO_PILOT_ACTIVE = booleanPreferencesKey("crazy_auto_pilot_active")
        val AUTO_PILOT_VIBE = stringPreferencesKey("auto_pilot_vibe")
        val CRAZY_AUTO_PILOT_VIBE = stringPreferencesKey("crazy_auto_pilot_vibe")
        val AUTO_PILOT_DIALECT = stringPreferencesKey("auto_pilot_dialect")
        val AUTO_PILOT_CHAOS_LEVEL = intPreferencesKey("auto_pilot_chaos_level")
        val AUTO_PILOT_REVIEW_MODE = booleanPreferencesKey("auto_pilot_review_mode")
        val AUTO_PILOT_AUTO_SEND = booleanPreferencesKey("auto_pilot_auto_send")
        val AUTO_PILOT_READ_SCREEN = booleanPreferencesKey("auto_pilot_read_screen")
        val AUTO_PILOT_REPLIES_COUNT = intPreferencesKey("auto_pilot_replies_count")

        val NOW_NUDGE_ENABLED = booleanPreferencesKey("now_nudge_enabled")
        val ONE_TIME_COPY_PILL = booleanPreferencesKey("one_time_copy_pill")
        val PERSONAL_FULL_NAME = stringPreferencesKey("personal_full_name")
        val PERSONAL_EMAIL = stringPreferencesKey("personal_email")
        val PERSONAL_PHONE = stringPreferencesKey("personal_phone")
        val PERSONAL_ADDRESS = stringPreferencesKey("personal_address")
        val PERSONAL_PASSPORT = stringPreferencesKey("personal_passport")

        val CUSTOM_STYLE_ENABLED = booleanPreferencesKey("custom_style_enabled")
        val CUSTOM_BG_COLOR = stringPreferencesKey("custom_bg_color_argb")
        val CUSTOM_KEY_COLOR = stringPreferencesKey("custom_key_color_argb")
        val CUSTOM_SPECIAL_KEY_COLOR = stringPreferencesKey("custom_special_key_color_argb")
        val CUSTOM_BG_ALPHA = floatPreferencesKey("custom_bg_alpha")
        val CUSTOM_BLUR_STRENGTH = floatPreferencesKey("custom_blur_strength")
        val CUSTOM_KEY_RADIUS_DP = floatPreferencesKey("custom_key_radius_dp")
        val CUSTOM_TOP_CORNER_DP = floatPreferencesKey("custom_top_corner_dp")
        val CUSTOM_KEY_SPACING_DP = floatPreferencesKey("custom_key_spacing_dp")
        val CUSTOM_KEY_SHADOW = booleanPreferencesKey("custom_key_shadow")

        val IOS_SPECIAL_ENABLED = booleanPreferencesKey("ios_special_enabled")
        val IOS_SPECIAL_DARK = booleanPreferencesKey("ios_special_dark")
        val IOS_EMOJI_FONT_ENABLED = booleanPreferencesKey("ios_emoji_font_enabled")
        val IOS_ROUNDED_TOP_CORNERS = booleanPreferencesKey("ios_rounded_top_corners")
        val IOS_MINIMAL_TOP_BAR = booleanPreferencesKey("ios_minimal_top_bar")
        val IOS_BG_COLOR = stringPreferencesKey("ios_bg_color_argb")
        val IOS_KEY_COLOR = stringPreferencesKey("ios_key_color_argb")
        val IOS_SPECIAL_KEY_COLOR = stringPreferencesKey("ios_special_key_color_argb")
        val IOS_HEIGHT_SCALE = floatPreferencesKey("ios_height_scale")
        val IOS_FONT_SIZE_SCALE = floatPreferencesKey("ios_font_size_scale")
        val IOS_BG_ALPHA = floatPreferencesKey("ios_bg_alpha")
        val IOS_KEY_TRANSPARENCY = floatPreferencesKey("ios_key_transparency")
        val IOS_BLUR_STRENGTH = floatPreferencesKey("ios_blur_strength")
        val IOS_KEY_RADIUS_DP = floatPreferencesKey("ios_key_radius_dp")
        val IOS_TOP_CORNER_DP = floatPreferencesKey("ios_top_corner_dp")
        val IOS_KEY_SPACING_DP = floatPreferencesKey("ios_key_spacing_dp")
        val IOS_KEY_SHADOW = booleanPreferencesKey("ios_key_shadow")
        val IOS_HIDE_NUMBER_ROW = booleanPreferencesKey("ios_hide_number_row")

        val RECENT_EMOJIS = stringPreferencesKey("recent_emojis_json")
        val CLIPBOARD_ITEMS = stringPreferencesKey("clipboard_items_json")
        val SAVED_SNIPPETS = stringPreferencesKey("saved_snippets_json")
    }

    val settingsFlow: Flow<KeyboardSettings> = dataStore.data.map { prefs ->
        KeyboardSettings(
            englishEnabled = prefs[Keys.ENGLISH_ENABLED] ?: true,
            arabicEnabled = prefs[Keys.ARABIC_ENABLED] ?: true,
            englishLayout = prefs[Keys.ENGLISH_LAYOUT] ?: "QWERTY",
            arabicLayout = prefs[Keys.ARABIC_LAYOUT] ?: "Arabic (101)",
            activeLanguage = prefs[Keys.ACTIVE_LANGUAGE]?.let {
                runCatching { KeyboardLanguage.valueOf(it) }.getOrNull()
            } ?: KeyboardLanguage.ENGLISH_UK,

            predictiveText = prefs[Keys.PREDICTIVE_TEXT] ?: true,
            autoReplace = prefs[Keys.AUTO_REPLACE] ?: true,
            autoSpellCheck = prefs[Keys.AUTO_SPELL_CHECK] ?: true,
            suggestEmojis = prefs[Keys.SUGGEST_EMOJIS] ?: true,
            suggestStickers = prefs[Keys.SUGGEST_STICKERS] ?: true,
            autoCapitalise = prefs[Keys.AUTO_CAPITALISE] ?: true,
            autoSpacing = prefs[Keys.AUTO_SPACING] ?: true,
            autoPunctuate = prefs[Keys.AUTO_PUNCTUATE] ?: true,
            textShortcuts = prefs[Keys.TEXT_SHORTCUTS]?.let(::decodeShortcuts) ?: defaultTextShortcuts(),

            keyboardToolbarEnabled = prefs[Keys.KEYBOARD_TOOLBAR] ?: true,
            highContrastKeyboard = prefs[Keys.HIGH_CONTRAST] ?: false,
            followSystemDarkMode = prefs[Keys.FOLLOW_SYSTEM_DARK] ?: false,
            theme = prefs[Keys.THEME]?.let { KeyboardThemeMode.fromStored(it) } ?: KeyboardThemeMode.SAMSUNG_DARK,
            keyShapeOverride = prefs[Keys.KEY_SHAPE_OVERRIDE]?.let {
                runCatching { com.example.ui.theme.KeyShapeStyle.valueOf(it) }.getOrNull()
            },
            emojiStyleOverride = prefs[Keys.EMOJI_STYLE_OVERRIDE]?.let {
                runCatching { com.example.ui.theme.EmojiVisualStyle.valueOf(it) }.getOrNull()
            },
            keyboardMode = prefs[Keys.KEYBOARD_MODE]?.let {
                runCatching { KeyboardMode.valueOf(it) }.getOrNull()
            } ?: KeyboardMode.STANDARD,
            oneHandedSide = prefs[Keys.ONE_HANDED_SIDE]?.let {
                runCatching { OneHandedSide.valueOf(it) }.getOrNull()
            } ?: OneHandedSide.RIGHT,
            heightScale = prefs[Keys.HEIGHT_SCALE] ?: 1.0f,
            widthScale = prefs[Keys.WIDTH_SCALE] ?: 1.0f,
            bottomOffsetDp = prefs[Keys.BOTTOM_OFFSET_DP] ?: 0f,
            keyTransparency = prefs[Keys.KEY_TRANSPARENCY] ?: 1.0f,
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
            showAlternativeChars = prefs[Keys.SHOW_ALT_CHARS] ?: true,
            fontSizeScale = prefs[Keys.FONT_SIZE_SCALE] ?: 1.0f,
            keycapFont = prefs[Keys.KEYCAP_FONT]?.let {
                runCatching { com.example.ui.theme.KeyboardKeycapFont.valueOf(it) }.getOrNull()
            } ?: com.example.ui.theme.KeyboardKeycapFont.MODERN_DEFAULT,
            outputFontStyle = prefs[Keys.OUTPUT_FONT_STYLE]?.let {
                runCatching { OutputFontStyle.valueOf(it) }.getOrNull()
            } ?: OutputFontStyle.NORMAL,
            customSymbols = prefs[Keys.CUSTOM_SYMBOLS] ?: ".,?!'\"-/@#:;()",
            toolbarItems = prefs[Keys.TOOLBAR_ITEMS]?.let(::decodeToolbarItems) ?: defaultToolbarItems(),

            swipeControlMode = prefs[Keys.SWIPE_CONTROL_MODE]?.let {
                runCatching { SwipeControlMode.valueOf(it) }.getOrNull()
            } ?: SwipeControlMode.CURSOR_CONTROL,
            longPressDelayMs = prefs[Keys.LONG_PRESS_DELAY] ?: 350,
            vibrationFeedback = prefs[Keys.VIBRATION_FEEDBACK] ?: true,
            soundOnKeypress = prefs[Keys.SOUND_ON_KEYPRESS] ?: false,
            characterPreviewPopup = prefs[Keys.CHAR_PREVIEW_POPUP] ?: true,

            voiceInputEnabled = prefs[Keys.VOICE_INPUT_ENABLED] ?: true,
            handwritingLanguage = prefs[Keys.HANDWRITING_LANG] ?: "Auto (EN / AR)",
            handwritingStrokeWidth = prefs[Keys.HANDWRITING_STROKE] ?: 8f,
            translationSourceLang = prefs[Keys.TRANSLATION_SOURCE] ?: "Auto",
            translationTargetLang = prefs[Keys.TRANSLATION_TARGET] ?: "العربية",
            sPenToText = prefs[Keys.S_PEN_TO_TEXT] ?: true,
            saveScreenshotsToClipboard = prefs[Keys.SAVE_SCREENSHOTS] ?: true,
            thirdPartyEmojiSearch = prefs[Keys.THIRD_PARTY_EMOJI_SEARCH] ?: true,
            thirdPartyStickers = prefs[Keys.THIRD_PARTY_STICKERS] ?: true,
            showHideKeyboardButton = prefs[Keys.SHOW_HIDE_BUTTON] ?: true,
            aiAssistantPersona = prefs[Keys.AI_PERSONA] ?: "Neon",
            autoPilotActive = prefs[Keys.AUTO_PILOT_ACTIVE] ?: false,
            crazyAutoPilotActive = prefs[Keys.CRAZY_AUTO_PILOT_ACTIVE] ?: false,
            autoPilotVibe = prefs[Keys.AUTO_PILOT_VIBE] ?: "SMART",
            crazyAutoPilotVibe = prefs[Keys.CRAZY_AUTO_PILOT_VIBE] ?: "HYPE",
            autoPilotDialect = prefs[Keys.AUTO_PILOT_DIALECT] ?: "AUTO",
            autoPilotChaosLevel = (prefs[Keys.AUTO_PILOT_CHAOS_LEVEL] ?: 2).coerceIn(1, 3),
            autoPilotReviewBeforeInsert = prefs[Keys.AUTO_PILOT_REVIEW_MODE] ?: true,
            autoPilotAutoSend = prefs[Keys.AUTO_PILOT_AUTO_SEND] ?: false,
            autoPilotReadScreenEnabled = prefs[Keys.AUTO_PILOT_READ_SCREEN] ?: true,
            autoPilotRepliesCount = prefs[Keys.AUTO_PILOT_REPLIES_COUNT] ?: 0,

            nowNudgeEnabled = prefs[Keys.NOW_NUDGE_ENABLED] ?: true,
            oneTimeCopyPastePill = prefs[Keys.ONE_TIME_COPY_PILL] ?: true,
            personalFullName = prefs[Keys.PERSONAL_FULL_NAME] ?: "",
            personalEmail = prefs[Keys.PERSONAL_EMAIL] ?: "",
            personalPhone = prefs[Keys.PERSONAL_PHONE] ?: "",
            personalAddress = prefs[Keys.PERSONAL_ADDRESS] ?: "",
            personalPassport = prefs[Keys.PERSONAL_PASSPORT] ?: "",

            customStyleEnabled = prefs[Keys.CUSTOM_STYLE_ENABLED] ?: false,
            customBgColorArgb = prefs[Keys.CUSTOM_BG_COLOR]?.toLongOrNull() ?: 0xFFE6E8EEL,
            customKeyColorArgb = prefs[Keys.CUSTOM_KEY_COLOR]?.toLongOrNull() ?: 0xFFFFFFFFL,
            customSpecialKeyColorArgb = prefs[Keys.CUSTOM_SPECIAL_KEY_COLOR]?.toLongOrNull() ?: 0xFFAAAEBAL,
            customBgAlpha = (prefs[Keys.CUSTOM_BG_ALPHA] ?: 1.0f).coerceIn(0.15f, 1.0f),
            customBlurStrength = (prefs[Keys.CUSTOM_BLUR_STRENGTH] ?: 0.10f).coerceIn(0f, 1.0f),
            customKeyRadiusDp = (prefs[Keys.CUSTOM_KEY_RADIUS_DP] ?: 8f).coerceIn(0f, 24f),
            customTopCornerRadiusDp = (prefs[Keys.CUSTOM_TOP_CORNER_DP] ?: 20f).coerceIn(0f, 36f),
            customKeySpacingDp = (prefs[Keys.CUSTOM_KEY_SPACING_DP] ?: 4f).coerceIn(1f, 10f),
            customKeyShadow = prefs[Keys.CUSTOM_KEY_SHADOW] ?: true,

            iosSpecialEnabled = prefs[Keys.IOS_SPECIAL_ENABLED] ?: false,
            iosSpecialDark = prefs[Keys.IOS_SPECIAL_DARK] ?: false,
            iosEmojiFontEnabled = prefs[Keys.IOS_EMOJI_FONT_ENABLED] ?: true,
            iosRoundedTopCorners = prefs[Keys.IOS_ROUNDED_TOP_CORNERS] ?: true,
            iosMinimalTopBar = prefs[Keys.IOS_MINIMAL_TOP_BAR] ?: true,
            iosBgColorArgb = prefs[Keys.IOS_BG_COLOR]?.toLongOrNull() ?: 0xFFD5D8DFL,
            iosKeyColorArgb = prefs[Keys.IOS_KEY_COLOR]?.toLongOrNull() ?: 0xFFFFFFFFL,
            iosSpecialKeyColorArgb = prefs[Keys.IOS_SPECIAL_KEY_COLOR]?.toLongOrNull() ?: 0xFFADB3BEL,
            iosHeightScale = (prefs[Keys.IOS_HEIGHT_SCALE] ?: 1.0f).coerceIn(0.70f, 1.30f),
            iosFontSizeScale = (prefs[Keys.IOS_FONT_SIZE_SCALE] ?: 1.0f).coerceIn(0.80f, 1.35f),
            iosBgAlpha = (prefs[Keys.IOS_BG_ALPHA] ?: 1.0f).coerceIn(0.20f, 1.0f),
            iosKeyTransparency = (prefs[Keys.IOS_KEY_TRANSPARENCY] ?: 1.0f).coerceIn(0.25f, 1.0f),
            iosBlurStrength = (prefs[Keys.IOS_BLUR_STRENGTH] ?: 0.0f).coerceIn(0f, 1.0f),
            iosKeyRadiusDp = (prefs[Keys.IOS_KEY_RADIUS_DP] ?: 6f).coerceIn(0f, 24f),
            iosTopCornerRadiusDp = (prefs[Keys.IOS_TOP_CORNER_DP] ?: 24f).coerceIn(0f, 36f),
            iosKeySpacingDp = (prefs[Keys.IOS_KEY_SPACING_DP] ?: 4.5f).coerceIn(1f, 10f),
            iosKeyShadow = prefs[Keys.IOS_KEY_SHADOW] ?: true,
            iosHideNumberRow = prefs[Keys.IOS_HIDE_NUMBER_ROW] ?: true,

            recentEmojis = prefs[Keys.RECENT_EMOJIS]?.let(::decodeStringList) ?: defaultRecentEmojis(),
            clipboardItems = prefs[Keys.CLIPBOARD_ITEMS]?.let(::decodeClipboard) ?: defaultClipboardItems(),
            savedSnippets = prefs[Keys.SAVED_SNIPPETS]?.let(::decodeSnippets) ?: defaultSavedSnippets()
        )
    }

    suspend fun updateSettings(transform: (KeyboardSettings) -> KeyboardSettings) {
        dataStore.edit { prefs ->
            val current = KeyboardSettings(
                englishEnabled = prefs[Keys.ENGLISH_ENABLED] ?: true,
                arabicEnabled = prefs[Keys.ARABIC_ENABLED] ?: true,
                englishLayout = prefs[Keys.ENGLISH_LAYOUT] ?: "QWERTY",
                arabicLayout = prefs[Keys.ARABIC_LAYOUT] ?: "Arabic (101)",
                activeLanguage = prefs[Keys.ACTIVE_LANGUAGE]?.let {
                    runCatching { KeyboardLanguage.valueOf(it) }.getOrNull()
                } ?: KeyboardLanguage.ENGLISH_UK,
                predictiveText = prefs[Keys.PREDICTIVE_TEXT] ?: true,
                autoReplace = prefs[Keys.AUTO_REPLACE] ?: true,
                autoSpellCheck = prefs[Keys.AUTO_SPELL_CHECK] ?: true,
                suggestEmojis = prefs[Keys.SUGGEST_EMOJIS] ?: true,
                suggestStickers = prefs[Keys.SUGGEST_STICKERS] ?: true,
                autoCapitalise = prefs[Keys.AUTO_CAPITALISE] ?: true,
                autoSpacing = prefs[Keys.AUTO_SPACING] ?: true,
                autoPunctuate = prefs[Keys.AUTO_PUNCTUATE] ?: true,
                textShortcuts = prefs[Keys.TEXT_SHORTCUTS]?.let(::decodeShortcuts) ?: defaultTextShortcuts(),
                keyboardToolbarEnabled = prefs[Keys.KEYBOARD_TOOLBAR] ?: true,
                highContrastKeyboard = prefs[Keys.HIGH_CONTRAST] ?: false,
                followSystemDarkMode = prefs[Keys.FOLLOW_SYSTEM_DARK] ?: false,
                theme = prefs[Keys.THEME]?.let { KeyboardThemeMode.fromStored(it) } ?: KeyboardThemeMode.SAMSUNG_DARK,
                keyShapeOverride = prefs[Keys.KEY_SHAPE_OVERRIDE]?.let {
                    runCatching { com.example.ui.theme.KeyShapeStyle.valueOf(it) }.getOrNull()
                },
                emojiStyleOverride = prefs[Keys.EMOJI_STYLE_OVERRIDE]?.let {
                    runCatching { com.example.ui.theme.EmojiVisualStyle.valueOf(it) }.getOrNull()
                },
                keyboardMode = prefs[Keys.KEYBOARD_MODE]?.let {
                    runCatching { KeyboardMode.valueOf(it) }.getOrNull()
                } ?: KeyboardMode.STANDARD,
                oneHandedSide = prefs[Keys.ONE_HANDED_SIDE]?.let {
                    runCatching { OneHandedSide.valueOf(it) }.getOrNull()
                } ?: OneHandedSide.RIGHT,
                heightScale = prefs[Keys.HEIGHT_SCALE] ?: 1.0f,
                widthScale = prefs[Keys.WIDTH_SCALE] ?: 1.0f,
                bottomOffsetDp = prefs[Keys.BOTTOM_OFFSET_DP] ?: 0f,
                keyTransparency = prefs[Keys.KEY_TRANSPARENCY] ?: 1.0f,
                showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: true,
                showAlternativeChars = prefs[Keys.SHOW_ALT_CHARS] ?: true,
                fontSizeScale = prefs[Keys.FONT_SIZE_SCALE] ?: 1.0f,
                keycapFont = prefs[Keys.KEYCAP_FONT]?.let {
                    runCatching { com.example.ui.theme.KeyboardKeycapFont.valueOf(it) }.getOrNull()
                } ?: com.example.ui.theme.KeyboardKeycapFont.MODERN_DEFAULT,
                outputFontStyle = prefs[Keys.OUTPUT_FONT_STYLE]?.let {
                    runCatching { OutputFontStyle.valueOf(it) }.getOrNull()
                } ?: OutputFontStyle.NORMAL,
                customSymbols = prefs[Keys.CUSTOM_SYMBOLS] ?: ".,?!'\"-/@#:;()",
                toolbarItems = prefs[Keys.TOOLBAR_ITEMS]?.let(::decodeToolbarItems) ?: defaultToolbarItems(),
                swipeControlMode = prefs[Keys.SWIPE_CONTROL_MODE]?.let {
                    runCatching { SwipeControlMode.valueOf(it) }.getOrNull()
                } ?: SwipeControlMode.CURSOR_CONTROL,
                longPressDelayMs = prefs[Keys.LONG_PRESS_DELAY] ?: 350,
                vibrationFeedback = prefs[Keys.VIBRATION_FEEDBACK] ?: true,
                soundOnKeypress = prefs[Keys.SOUND_ON_KEYPRESS] ?: false,
                characterPreviewPopup = prefs[Keys.CHAR_PREVIEW_POPUP] ?: true,
                voiceInputEnabled = prefs[Keys.VOICE_INPUT_ENABLED] ?: true,
                handwritingLanguage = prefs[Keys.HANDWRITING_LANG] ?: "Auto (EN / AR)",
                handwritingStrokeWidth = prefs[Keys.HANDWRITING_STROKE] ?: 8f,
                translationSourceLang = prefs[Keys.TRANSLATION_SOURCE] ?: "Auto",
                translationTargetLang = prefs[Keys.TRANSLATION_TARGET] ?: "العربية",
                sPenToText = prefs[Keys.S_PEN_TO_TEXT] ?: true,
                saveScreenshotsToClipboard = prefs[Keys.SAVE_SCREENSHOTS] ?: true,
                thirdPartyEmojiSearch = prefs[Keys.THIRD_PARTY_EMOJI_SEARCH] ?: true,
                thirdPartyStickers = prefs[Keys.THIRD_PARTY_STICKERS] ?: true,
                showHideKeyboardButton = prefs[Keys.SHOW_HIDE_BUTTON] ?: true,
                aiAssistantPersona = prefs[Keys.AI_PERSONA] ?: "Neon",
                autoPilotActive = prefs[Keys.AUTO_PILOT_ACTIVE] ?: false,
                crazyAutoPilotActive = prefs[Keys.CRAZY_AUTO_PILOT_ACTIVE] ?: false,
                autoPilotVibe = prefs[Keys.AUTO_PILOT_VIBE] ?: "SMART",
                crazyAutoPilotVibe = prefs[Keys.CRAZY_AUTO_PILOT_VIBE] ?: "HYPE",
                autoPilotDialect = prefs[Keys.AUTO_PILOT_DIALECT] ?: "AUTO",
                autoPilotChaosLevel = (prefs[Keys.AUTO_PILOT_CHAOS_LEVEL] ?: 2).coerceIn(1, 3),
                autoPilotReviewBeforeInsert = prefs[Keys.AUTO_PILOT_REVIEW_MODE] ?: true,
                autoPilotAutoSend = prefs[Keys.AUTO_PILOT_AUTO_SEND] ?: false,
                autoPilotReadScreenEnabled = prefs[Keys.AUTO_PILOT_READ_SCREEN] ?: true,
                autoPilotRepliesCount = prefs[Keys.AUTO_PILOT_REPLIES_COUNT] ?: 0,
                nowNudgeEnabled = prefs[Keys.NOW_NUDGE_ENABLED] ?: true,
                oneTimeCopyPastePill = prefs[Keys.ONE_TIME_COPY_PILL] ?: true,
                personalFullName = prefs[Keys.PERSONAL_FULL_NAME] ?: "",
                personalEmail = prefs[Keys.PERSONAL_EMAIL] ?: "",
                personalPhone = prefs[Keys.PERSONAL_PHONE] ?: "",
                personalAddress = prefs[Keys.PERSONAL_ADDRESS] ?: "",
                personalPassport = prefs[Keys.PERSONAL_PASSPORT] ?: "",
                customStyleEnabled = prefs[Keys.CUSTOM_STYLE_ENABLED] ?: false,
                customBgColorArgb = prefs[Keys.CUSTOM_BG_COLOR]?.toLongOrNull() ?: 0xFFE6E8EEL,
                customKeyColorArgb = prefs[Keys.CUSTOM_KEY_COLOR]?.toLongOrNull() ?: 0xFFFFFFFFL,
                customSpecialKeyColorArgb = prefs[Keys.CUSTOM_SPECIAL_KEY_COLOR]?.toLongOrNull() ?: 0xFFAAAEBAL,
                customBgAlpha = (prefs[Keys.CUSTOM_BG_ALPHA] ?: 1.0f).coerceIn(0.15f, 1.0f),
                customBlurStrength = (prefs[Keys.CUSTOM_BLUR_STRENGTH] ?: 0.10f).coerceIn(0f, 1.0f),
                customKeyRadiusDp = (prefs[Keys.CUSTOM_KEY_RADIUS_DP] ?: 8f).coerceIn(0f, 24f),
                customTopCornerRadiusDp = (prefs[Keys.CUSTOM_TOP_CORNER_DP] ?: 20f).coerceIn(0f, 36f),
                customKeySpacingDp = (prefs[Keys.CUSTOM_KEY_SPACING_DP] ?: 4f).coerceIn(1f, 10f),
                customKeyShadow = prefs[Keys.CUSTOM_KEY_SHADOW] ?: true,
                iosSpecialEnabled = prefs[Keys.IOS_SPECIAL_ENABLED] ?: false,
                iosSpecialDark = prefs[Keys.IOS_SPECIAL_DARK] ?: false,
                iosEmojiFontEnabled = prefs[Keys.IOS_EMOJI_FONT_ENABLED] ?: true,
                iosRoundedTopCorners = prefs[Keys.IOS_ROUNDED_TOP_CORNERS] ?: true,
                iosMinimalTopBar = prefs[Keys.IOS_MINIMAL_TOP_BAR] ?: true,
                iosBgColorArgb = prefs[Keys.IOS_BG_COLOR]?.toLongOrNull() ?: 0xFFD5D8DFL,
                iosKeyColorArgb = prefs[Keys.IOS_KEY_COLOR]?.toLongOrNull() ?: 0xFFFFFFFFL,
                iosSpecialKeyColorArgb = prefs[Keys.IOS_SPECIAL_KEY_COLOR]?.toLongOrNull() ?: 0xFFADB3BEL,
                iosHeightScale = (prefs[Keys.IOS_HEIGHT_SCALE] ?: 1.0f).coerceIn(0.70f, 1.30f),
                iosFontSizeScale = (prefs[Keys.IOS_FONT_SIZE_SCALE] ?: 1.0f).coerceIn(0.80f, 1.35f),
                iosBgAlpha = (prefs[Keys.IOS_BG_ALPHA] ?: 1.0f).coerceIn(0.20f, 1.0f),
                iosKeyTransparency = (prefs[Keys.IOS_KEY_TRANSPARENCY] ?: 1.0f).coerceIn(0.25f, 1.0f),
                iosBlurStrength = (prefs[Keys.IOS_BLUR_STRENGTH] ?: 0.0f).coerceIn(0f, 1.0f),
                iosKeyRadiusDp = (prefs[Keys.IOS_KEY_RADIUS_DP] ?: 6f).coerceIn(0f, 24f),
                iosTopCornerRadiusDp = (prefs[Keys.IOS_TOP_CORNER_DP] ?: 24f).coerceIn(0f, 36f),
                iosKeySpacingDp = (prefs[Keys.IOS_KEY_SPACING_DP] ?: 4.5f).coerceIn(1f, 10f),
                iosKeyShadow = prefs[Keys.IOS_KEY_SHADOW] ?: true,
                iosHideNumberRow = prefs[Keys.IOS_HIDE_NUMBER_ROW] ?: true,
                recentEmojis = prefs[Keys.RECENT_EMOJIS]?.let(::decodeStringList) ?: defaultRecentEmojis(),
                clipboardItems = prefs[Keys.CLIPBOARD_ITEMS]?.let(::decodeClipboard) ?: defaultClipboardItems(),
                savedSnippets = prefs[Keys.SAVED_SNIPPETS]?.let(::decodeSnippets) ?: defaultSavedSnippets()
            )
            val updated = transform(current)
            prefs[Keys.ENGLISH_ENABLED] = updated.englishEnabled
            prefs[Keys.ARABIC_ENABLED] = updated.arabicEnabled
            prefs[Keys.ENGLISH_LAYOUT] = updated.englishLayout
            prefs[Keys.ARABIC_LAYOUT] = updated.arabicLayout
            prefs[Keys.ACTIVE_LANGUAGE] = updated.activeLanguage.name
            prefs[Keys.PREDICTIVE_TEXT] = updated.predictiveText
            prefs[Keys.AUTO_REPLACE] = updated.autoReplace
            prefs[Keys.AUTO_SPELL_CHECK] = updated.autoSpellCheck
            prefs[Keys.SUGGEST_EMOJIS] = updated.suggestEmojis
            prefs[Keys.SUGGEST_STICKERS] = updated.suggestStickers
            prefs[Keys.AUTO_CAPITALISE] = updated.autoCapitalise
            prefs[Keys.AUTO_SPACING] = updated.autoSpacing
            prefs[Keys.AUTO_PUNCTUATE] = updated.autoPunctuate
            prefs[Keys.TEXT_SHORTCUTS] = encodeShortcuts(updated.textShortcuts)
            prefs[Keys.KEYBOARD_TOOLBAR] = updated.keyboardToolbarEnabled
            prefs[Keys.HIGH_CONTRAST] = updated.highContrastKeyboard
            prefs[Keys.FOLLOW_SYSTEM_DARK] = updated.followSystemDarkMode
            prefs[Keys.THEME] = updated.theme.name
            if (updated.keyShapeOverride != null) {
                prefs[Keys.KEY_SHAPE_OVERRIDE] = updated.keyShapeOverride.name
            } else {
                prefs.remove(Keys.KEY_SHAPE_OVERRIDE)
            }
            if (updated.emojiStyleOverride != null) {
                prefs[Keys.EMOJI_STYLE_OVERRIDE] = updated.emojiStyleOverride.name
            } else {
                prefs.remove(Keys.EMOJI_STYLE_OVERRIDE)
            }
            prefs[Keys.KEYBOARD_MODE] = updated.keyboardMode.name
            prefs[Keys.ONE_HANDED_SIDE] = updated.oneHandedSide.name
            prefs[Keys.HEIGHT_SCALE] = updated.heightScale
            prefs[Keys.WIDTH_SCALE] = updated.widthScale
            prefs[Keys.BOTTOM_OFFSET_DP] = updated.bottomOffsetDp
            prefs[Keys.KEY_TRANSPARENCY] = updated.keyTransparency
            prefs[Keys.SHOW_NUMBER_ROW] = updated.showNumberRow
            prefs[Keys.SHOW_ALT_CHARS] = updated.showAlternativeChars
            prefs[Keys.FONT_SIZE_SCALE] = updated.fontSizeScale
            prefs[Keys.KEYCAP_FONT] = updated.keycapFont.name
            prefs[Keys.OUTPUT_FONT_STYLE] = updated.outputFontStyle.name
            prefs[Keys.CUSTOM_SYMBOLS] = updated.customSymbols
            prefs[Keys.TOOLBAR_ITEMS] = encodeToolbarItems(updated.toolbarItems)
            prefs[Keys.SWIPE_CONTROL_MODE] = updated.swipeControlMode.name
            prefs[Keys.LONG_PRESS_DELAY] = updated.longPressDelayMs
            prefs[Keys.VIBRATION_FEEDBACK] = updated.vibrationFeedback
            prefs[Keys.SOUND_ON_KEYPRESS] = updated.soundOnKeypress
            prefs[Keys.CHAR_PREVIEW_POPUP] = updated.characterPreviewPopup
            prefs[Keys.VOICE_INPUT_ENABLED] = updated.voiceInputEnabled
            prefs[Keys.HANDWRITING_LANG] = updated.handwritingLanguage
            prefs[Keys.HANDWRITING_STROKE] = updated.handwritingStrokeWidth
            prefs[Keys.TRANSLATION_SOURCE] = updated.translationSourceLang
            prefs[Keys.TRANSLATION_TARGET] = updated.translationTargetLang
            prefs[Keys.S_PEN_TO_TEXT] = updated.sPenToText
            prefs[Keys.SAVE_SCREENSHOTS] = updated.saveScreenshotsToClipboard
            prefs[Keys.THIRD_PARTY_EMOJI_SEARCH] = updated.thirdPartyEmojiSearch
            prefs[Keys.THIRD_PARTY_STICKERS] = updated.thirdPartyStickers
            prefs[Keys.SHOW_HIDE_BUTTON] = updated.showHideKeyboardButton
            prefs[Keys.AI_PERSONA] = updated.aiAssistantPersona
            prefs[Keys.AUTO_PILOT_ACTIVE] = updated.autoPilotActive
            prefs[Keys.CRAZY_AUTO_PILOT_ACTIVE] = updated.crazyAutoPilotActive
            prefs[Keys.AUTO_PILOT_VIBE] = updated.autoPilotVibe
            prefs[Keys.CRAZY_AUTO_PILOT_VIBE] = updated.crazyAutoPilotVibe
            prefs[Keys.AUTO_PILOT_DIALECT] = updated.autoPilotDialect
            prefs[Keys.AUTO_PILOT_CHAOS_LEVEL] = updated.autoPilotChaosLevel.coerceIn(1, 3)
            prefs[Keys.AUTO_PILOT_REVIEW_MODE] = updated.autoPilotReviewBeforeInsert
            prefs[Keys.AUTO_PILOT_AUTO_SEND] = updated.autoPilotAutoSend
            prefs[Keys.AUTO_PILOT_READ_SCREEN] = updated.autoPilotReadScreenEnabled
            prefs[Keys.AUTO_PILOT_REPLIES_COUNT] = updated.autoPilotRepliesCount
            prefs[Keys.NOW_NUDGE_ENABLED] = updated.nowNudgeEnabled
            prefs[Keys.ONE_TIME_COPY_PILL] = updated.oneTimeCopyPastePill
            prefs[Keys.PERSONAL_FULL_NAME] = updated.personalFullName
            prefs[Keys.PERSONAL_EMAIL] = updated.personalEmail
            prefs[Keys.PERSONAL_PHONE] = updated.personalPhone
            prefs[Keys.PERSONAL_ADDRESS] = updated.personalAddress
            prefs[Keys.PERSONAL_PASSPORT] = updated.personalPassport
            prefs[Keys.CUSTOM_STYLE_ENABLED] = updated.customStyleEnabled
            prefs[Keys.CUSTOM_BG_COLOR] = updated.customBgColorArgb.toString()
            prefs[Keys.CUSTOM_KEY_COLOR] = updated.customKeyColorArgb.toString()
            prefs[Keys.CUSTOM_SPECIAL_KEY_COLOR] = updated.customSpecialKeyColorArgb.toString()
            prefs[Keys.CUSTOM_BG_ALPHA] = updated.customBgAlpha.coerceIn(0.15f, 1.0f)
            prefs[Keys.CUSTOM_BLUR_STRENGTH] = updated.customBlurStrength.coerceIn(0f, 1.0f)
            prefs[Keys.CUSTOM_KEY_RADIUS_DP] = updated.customKeyRadiusDp.coerceIn(0f, 24f)
            prefs[Keys.CUSTOM_TOP_CORNER_DP] = updated.customTopCornerRadiusDp.coerceIn(0f, 36f)
            prefs[Keys.CUSTOM_KEY_SPACING_DP] = updated.customKeySpacingDp.coerceIn(1f, 10f)
            prefs[Keys.CUSTOM_KEY_SHADOW] = updated.customKeyShadow
            prefs[Keys.IOS_SPECIAL_ENABLED] = updated.iosSpecialEnabled
            prefs[Keys.IOS_SPECIAL_DARK] = updated.iosSpecialDark
            prefs[Keys.IOS_EMOJI_FONT_ENABLED] = updated.iosEmojiFontEnabled
            prefs[Keys.IOS_ROUNDED_TOP_CORNERS] = updated.iosRoundedTopCorners
            prefs[Keys.IOS_MINIMAL_TOP_BAR] = updated.iosMinimalTopBar
            prefs[Keys.IOS_BG_COLOR] = updated.iosBgColorArgb.toString()
            prefs[Keys.IOS_KEY_COLOR] = updated.iosKeyColorArgb.toString()
            prefs[Keys.IOS_SPECIAL_KEY_COLOR] = updated.iosSpecialKeyColorArgb.toString()
            prefs[Keys.IOS_HEIGHT_SCALE] = updated.iosHeightScale.coerceIn(0.70f, 1.30f)
            prefs[Keys.IOS_FONT_SIZE_SCALE] = updated.iosFontSizeScale.coerceIn(0.80f, 1.35f)
            prefs[Keys.IOS_BG_ALPHA] = updated.iosBgAlpha.coerceIn(0.20f, 1.0f)
            prefs[Keys.IOS_KEY_TRANSPARENCY] = updated.iosKeyTransparency.coerceIn(0.25f, 1.0f)
            prefs[Keys.IOS_BLUR_STRENGTH] = updated.iosBlurStrength.coerceIn(0f, 1.0f)
            prefs[Keys.IOS_KEY_RADIUS_DP] = updated.iosKeyRadiusDp.coerceIn(0f, 24f)
            prefs[Keys.IOS_TOP_CORNER_DP] = updated.iosTopCornerRadiusDp.coerceIn(0f, 36f)
            prefs[Keys.IOS_KEY_SPACING_DP] = updated.iosKeySpacingDp.coerceIn(1f, 10f)
            prefs[Keys.IOS_KEY_SHADOW] = updated.iosKeyShadow
            prefs[Keys.IOS_HIDE_NUMBER_ROW] = updated.iosHideNumberRow
            prefs[Keys.RECENT_EMOJIS] = encodeStringList(updated.recentEmojis)
            prefs[Keys.CLIPBOARD_ITEMS] = encodeClipboard(updated.clipboardItems)
            prefs[Keys.SAVED_SNIPPETS] = encodeSnippets(updated.savedSnippets)
        }
    }

    suspend fun resetToDefaults() {
        dataStore.edit { it.clear() }
    }

    companion object {
        @Volatile
        private var instance: KeyboardSettingsRepository? = null

        fun getInstance(context: Context): KeyboardSettingsRepository =
            instance ?: synchronized(this) {
                instance ?: KeyboardSettingsRepository(context.applicationContext).also { instance = it }
            }
    }

    private fun encodeStringList(list: List<String>): String =
        JSONArray().apply { list.forEach { put(it) } }.toString()

    private fun decodeStringList(raw: String): List<String> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { arr.getString(it) }
    }.getOrDefault(defaultRecentEmojis())

    private fun encodeToolbarItems(list: List<ToolbarAction>): String =
        JSONArray().apply { list.forEach { put(it.name) } }.toString()

    private fun decodeToolbarItems(raw: String): List<ToolbarAction> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            runCatching { ToolbarAction.valueOf(arr.getString(i)) }.getOrNull()
        }
    }.getOrDefault(defaultToolbarItems())

    private fun encodeShortcuts(list: List<TextShortcut>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("s", it.shortcut)
                put("e", it.expansion)
            })
        }
    }.toString()

    private fun decodeShortcuts(raw: String): List<TextShortcut> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            TextShortcut(obj.getString("s"), obj.getString("e"))
        }
    }.getOrDefault(defaultTextShortcuts())

    private fun encodeClipboard(list: List<ClipboardEntry>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("text", it.text)
                put("pinned", it.isPinned)
                put("ts", it.timestampMs)
                if (!it.imagePath.isNullOrBlank()) {
                    put("img", it.imagePath)
                }
            })
        }
    }.toString()

    private fun decodeClipboard(raw: String): List<ClipboardEntry> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            ClipboardEntry(
                id = obj.getString("id"),
                text = obj.getString("text"),
                isPinned = obj.optBoolean("pinned", false),
                timestampMs = obj.optLong("ts", System.currentTimeMillis()),
                imagePath = obj.optString("img", "").ifBlank { null }
            )
        }
    }.getOrDefault(defaultClipboardItems())

    private fun encodeSnippets(list: List<SavedSnippet>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("id", it.id)
                put("label", it.label)
                put("value", it.value)
            })
        }
    }.toString()

    private fun decodeSnippets(raw: String): List<SavedSnippet> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            SavedSnippet(obj.getString("id"), obj.getString("label"), obj.getString("value"))
        }
    }.getOrDefault(defaultSavedSnippets())
}
