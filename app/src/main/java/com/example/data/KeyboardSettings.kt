package com.example.data

import com.example.ui.theme.EmojiVisualStyle
import com.example.ui.theme.KeyShapeStyle
import com.example.ui.theme.KeyboardKeycapFont

enum class KeyboardLanguage(val displayName: String, val shortLabel: String) {
    ENGLISH_UK("English (UK)", "EN"),
    ARABIC("العربية", "AR")
}

enum class KeyboardMode(val displayName: String) {
    STANDARD("Standard keyboard"),
    SPLIT("Split keyboard"),
    ONE_HANDED("One-handed keyboard"),
    FLOATING("Floating keyboard")
}

enum class OneHandedSide {
    LEFT, RIGHT
}

enum class ThemeGroup(val label: String) {
    ALL("All"),
    LIQUID_BLUR("Liquid Blur"),
    BRANDS("Brands"),
    DARK("Dark"),
    LIGHT("Light")
}

enum class KeyboardThemeMode(
    val displayName: String,
    val brandTag: String,
    val isDarkTheme: Boolean,
    val isLiquidBlur: Boolean = false
) {
    LIQUID_BLUR("Liquid Blur", "Glass", true, true),
    LIQUID_AURORA("Liquid Aurora", "Glass", true, true),
    LIQUID_SUNSET("Liquid Sunset", "Glass", true, true),
    FROSTED_LIGHT_GLASS("Frosted Light Glass", "Glass", false, true),
    SAMSUNG_DARK("Samsung One UI Dark", "Samsung", true),
    SAMSUNG_LIGHT("Samsung One UI Light", "Samsung", false),
    IPHONE_DARK("iPhone iOS Dark", "iPhone", true),
    IPHONE_LIGHT("iPhone iOS Light", "iPhone", false),
    GOOGLE_DARK("Google Gboard Dark", "Google", true),
    GOOGLE_LIGHT("Google Gboard Light", "Google", false),
    INFINIX_DARK("Infinix XOS Dark", "Infinix", true),
    INFINIX_LIGHT("Infinix XOS Light", "Infinix", false),
    XIAOMI_HYPER_OS("Xiaomi HyperOS", "Xiaomi", true),
    NEON_RGB("Razer Neon RGB", "Gaming", true, true),
    OLED_BLACK("OLED Pure Black", "Color", true),
    SAPPHIRE("Sapphire Blue", "Color", true),
    ROYAL_GOLD("Royal Gold", "Color", true),
    LAVENDER_DREAM("Lavender Dream", "Color", true, true),
    WARM_IVORY("Warm Ivory", "Color", false),
    ROSE_QUARTZ("Rose Quartz", "Color", false),
    MINT_BREEZE("Mint Breeze", "Color", false),
    CYBERPUNK_NEON("Cyberpunk Neon", "Cyberpunk", true, true),
    FROSTED_GLASSMOPHISM("Frosted Glassmorphism", "Glass", false, true),
    VINTAGE_RETRO("Vintage Retro Typewriter", "Retro", false),
    GOLD_LUXURY_MARBLE("Gold & Luxury Marble", "Luxury", true),
    LIQUID_CHROME("Liquid Chrome & Metallic", "Metallic", true, true),
    ANIME_MANGA("Anime / Manga Art", "Art", true),
    STEAMPUNK_BRASS("Steampunk Brass", "Retro", true),
    RGB_GAMING("RGB Gaming / Razer-Style", "Gaming", true, true),
    NATURAL_WOOD("Natural Wood & Eco", "Nature", false),
    SYNTHWAVE_80S("Synthwave 80s", "Cyberpunk", true),
    MINIMALIST_MATTE("Minimalist Matte Monochrome", "Minimal", true),
    CLAYMATATION_TOY("3D Claymation / Toy", "Art", false),
    DEEP_SPACE_NEBULA("Deep Space / Nebula", "Space", true),
    DARK_ACID_LIME("Dark Acid / Matte Lime", "Cyberpunk", true),
    NEO_BRUTALISM("Neo-Brutalism", "Modern", false),
    OCEAN_GLASS_AQUA("Ocean Glass / Aqua", "Glass", true, true),
    HOLOGRAPHIC_PRISM("Holographic Prism", "Glass", true, true),
    VAPORWAVE_AESTHETIC("Vaporwave / Aesthetic", "Retro", true, true),
    CYBERPUNK_SAND("Cyberpunk Sand / Desert", "Cyberpunk", true),
    GLOWING_AMETHYST("Glowing Amethyst Crystal", "Luxury", true, true),
    LIQUID_MERCURY("Liquid Mercury / Fluid Metal", "Metallic", true, true),
    AMBER_RESIN("Amber & Resin", "Nature", true),
    DARK_WATER_BIOLUM("Dark Water & Bioluminescence", "Nature", true, true),
    IRIDESCENT_PEARL("Iridescent Pearl & Abalone", "Luxury", false, true),
    TACTICAL_CARBON("Tactical Carbon Hud", "Modern", true),
    GLOWING_MAGMA("Glowing Magma & Volcanic", "Cyberpunk", true, true),
    FROZEN_ICE_GLACIER("Frozen Ice & Glacier", "Nature", true, true),
    AEROSPACE_WHITE("Aerospace White & Nasa", "Modern", false),
    GRAFFITI_STREET_ART("Graffiti & Street Art", "Art", true),
    STEALTH_MATTE_OBSIDIAN("Stealth Matte Obsidian", "Minimal", true),
    RETRO_ARCADE_8BIT("Retro Arcade 8-Bit", "Retro", true),
    GOLDEN_FILIGREE("Golden Filigree & Ornate", "Luxury", true),
    CHALKBOARD_HAND_DRAWN("Chalkboard & Hand-Drawn", "Art", true),
    NEON_VIOLET_GLITCH("Neon Violet Glitch", "Cyberpunk", true, true),
    TERRACOTTA_CLAY("Terracotta & Clay", "Nature", false),
    DENIM_FABRIC_TEXTURE("Denim & Fabric Texture", "Fabric", true),
    PRISMATIC_CRYSTAL("Prismatic Crystal / Diamond", "Luxury", true, true),
    DESERT_DUNES("Desert Dunes & Golden Hour", "Nature", false),
    CYBER_TOKYO_NIGHTS("Cyberpunk Tokyo Nights", "Cyberpunk", true, true),
    MATTE_EUCALYPTUS("Matte Eucalyptus & Sage", "Nature", false),
    TOURBILLON_SKELETON("Tourbillon Skeleton Watch", "Masterpiece", true),
    DAMASCUS_STEEL_GOLD("Damascus Steel & Gold", "Masterpiece", true),
    JADE_IMPERIAL_DRAGON("Jade & Imperial Dragon", "Masterpiece", true),
    AURORA_BOREALIS_ICE("Aurora Borealis Ice", "Masterpiece", true, true),
    BIOLUMINESCENT_DEEP_SEA("Bioluminescent Deep Sea", "Masterpiece", true, true),
    METEORITE_ROSE_GOLD("Meteorite & Rose Gold", "Masterpiece", true),
    STAINED_GLASS_CATHEDRAL("Stained Glass Cathedral", "Masterpiece", true, true),
    SAMURAI_KATANA_LACQUER("Samurai Katana Lacquer", "Masterpiece", true),
    CELESTIAL_ASTROLABE("Celestial Astrolabe", "Masterpiece", true),
    OPAL_PLATINUM("Opal & Platinum", "Masterpiece", true, true),
    OBSIDIAN_VEINS("Obsidian & Lava Veins", "Masterpiece", true),
    ANCIENT_EGYPTIAN_LAPIS("Ancient Egyptian Lapis", "Masterpiece", true),
    CHERRY_BLOSSOM_INK("Cherry Blossom Ink Wash", "Masterpiece", false),
    HOLOGRAPHIC_QUANTUM("Holographic Quantum Core", "Masterpiece", true, true),
    EMERALD_CIRCUIT_BOARD("Emerald Circuit Board", "Masterpiece", true),
    ART_DECO_GATSBY("Art Deco Great Gatsby", "Masterpiece", true),
    VENETIAN_MURANO_GLASS("Venetian Murano Glass", "Masterpiece", true, true),
    PHOENIX_FEATHER("Phoenix Feather & Ember", "Masterpiece", true),
    ALIEN_BIOMECH("Alien Bio-Mechanical", "Masterpiece", true),
    BLACK_DIAMOND_TITANIUM("Black Diamond & Titanium", "Masterpiece", true);

    companion object {
        fun fromStored(name: String): KeyboardThemeMode = when (name) {
            "DARK" -> SAMSUNG_DARK
            "LIGHT" -> SAMSUNG_LIGHT
            else -> runCatching { valueOf(name) }.getOrDefault(SAMSUNG_DARK)
        }
    }
}

enum class SwipeControlMode(val displayName: String) {
    NONE("No swipe gestures"),
    SWIPE_TO_TYPE("Swipe to type"),
    CURSOR_CONTROL("Cursor control")
}

enum class ToolbarAction(val label: String) {
    WRITING_ASSIST("Writing assist"),
    EMOJI("Emoji"),
    TRANSLATE("Translate"),
    CLIPBOARD("Clipboard"),
    SETTINGS("Settings"),
    HANDWRITING("Handwriting"),
    ONE_HANDED("One-hand"),
    MODE("Mode"),
    PASS_SNIPPETS("Quick Fill"),
    TEXT_EDIT("Text Edit"),
    NUMBER_PAD("Number Pad"),
    FONTS("Fonts / خط"),
    RESIZE("Resize / الحجم"),
    VOICE_INPUT("Voice input"),
    STICKERS("Creative studio"),
    AUTO_PILOT("Auto Pilot ✈️"),
    CRAZY_AUTO_PILOT("Crazy Auto Pilot 🔥")
}

data class TextShortcut(
    val shortcut: String,
    val expansion: String
)

data class ClipboardEntry(
    val id: String,
    val text: String,
    val isPinned: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis(),
    val imagePath: String? = null
)

data class SavedSnippet(
    val id: String,
    val label: String,
    val value: String
)

data class KeyboardSettings(
    // Languages & types
    val englishEnabled: Boolean = true,
    val arabicEnabled: Boolean = true,
    val englishLayout: String = "QWERTY",
    val arabicLayout: String = "Arabic (101)",
    val activeLanguage: KeyboardLanguage = KeyboardLanguage.ENGLISH_UK,

    // Smart typing
    val predictiveText: Boolean = true,
    val autoReplace: Boolean = true,
    val autoSpellCheck: Boolean = true,
    val suggestEmojis: Boolean = true,
    val suggestStickers: Boolean = true,
    val autoCapitalise: Boolean = true,
    val autoSpacing: Boolean = true,
    val autoPunctuate: Boolean = true,
    val textShortcuts: List<TextShortcut> = defaultTextShortcuts(),

    // Style & layout
    val keyboardToolbarEnabled: Boolean = true,
    val highContrastKeyboard: Boolean = false,
    val followSystemDarkMode: Boolean = false,
    val theme: KeyboardThemeMode = KeyboardThemeMode.SAMSUNG_DARK,
    val keyShapeOverride: KeyShapeStyle? = null,
    val emojiStyleOverride: EmojiVisualStyle? = null,
    val keyboardMode: KeyboardMode = KeyboardMode.STANDARD,
    val oneHandedSide: OneHandedSide = OneHandedSide.RIGHT,
    val heightScale: Float = 1.0f,
    val widthScale: Float = 1.0f,
    val bottomOffsetDp: Float = 0f,
    val keyTransparency: Float = 1.0f,
    val showNumberRow: Boolean = true,
    val showAlternativeChars: Boolean = true,
    val fontSizeScale: Float = 1.0f,
    val keycapFont: KeyboardKeycapFont = KeyboardKeycapFont.MODERN_DEFAULT,
    val outputFontStyle: OutputFontStyle = OutputFontStyle.NORMAL,
    val customSymbols: String = ".,?!'\"-/@#:;()",
    val toolbarItems: List<ToolbarAction> = defaultToolbarItems(),

    // Swipe, touch & feedback
    val swipeControlMode: SwipeControlMode = SwipeControlMode.SWIPE_TO_TYPE,
    val longPressDelayMs: Int = 350,
    val vibrationFeedback: Boolean = true,
    val soundOnKeypress: Boolean = false,
    val characterPreviewPopup: Boolean = true,

    // Tools & extra options
    val voiceInputEnabled: Boolean = true,
    val handwritingLanguage: String = "Auto (EN / AR)",
    val handwritingStrokeWidth: Float = 8f,
    val translationSourceLang: String = "Auto",
    val translationTargetLang: String = "العربية",
    val sPenToText: Boolean = true,
    val saveScreenshotsToClipboard: Boolean = true,
    val thirdPartyEmojiSearch: Boolean = true,
    val thirdPartyStickers: Boolean = true,
    val showHideKeyboardButton: Boolean = true,
    val aiAssistantPersona: String = "Neon", // "Neon" or "Helium"
    val autoPilotActive: Boolean = false,
    val crazyAutoPilotActive: Boolean = false,
    val autoPilotVibe: String = "SMART",
    val crazyAutoPilotVibe: String = "HYPE",
    val autoPilotDialect: String = "AUTO",
    val autoPilotChaosLevel: Int = 2, // 1 = Chill, 2 = Wild, 3 = Unhinged
    val autoPilotReviewBeforeInsert: Boolean = true,
    val autoPilotAutoSend: Boolean = false,
    val autoPilotReadScreenEnabled: Boolean = true,
    val autoPilotRepliesCount: Int = 0,

    // Now Nudge & Personal Data Intelligence (stored locally on device only)
    val nowNudgeEnabled: Boolean = true,
    val oneTimeCopyPastePill: Boolean = true,
    val personalFullName: String = "",
    val personalEmail: String = "",
    val personalPhone: String = "",
    val personalAddress: String = "",
    val personalPassport: String = "",

    // Special Samsung Custom Designer (standalone Settings category)
    val customStyleEnabled: Boolean = false,
    val customBgColorArgb: Long = 0xFFE6E8EEL,
    val customKeyColorArgb: Long = 0xFFFFFFFFL,
    val customSpecialKeyColorArgb: Long = 0xFFAAAEBAL,
    val customBgAlpha: Float = 1.0f,
    val customBlurStrength: Float = 0.10f,
    val customKeyRadiusDp: Float = 8f,
    val customTopCornerRadiusDp: Float = 20f,
    val customKeySpacingDp: Float = 4f,
    val customKeyShadow: Boolean = true,

    // Special iOS Theme (standalone Settings category - full customization parity with Special Samsung)
    val iosSpecialEnabled: Boolean = false,
    val iosSpecialDark: Boolean = false,
    val iosEmojiFontEnabled: Boolean = true,
    val iosRoundedTopCorners: Boolean = true,
    val iosMinimalTopBar: Boolean = true,
    val iosBgColorArgb: Long = 0xFFD5D8DFL,
    val iosKeyColorArgb: Long = 0xFFFFFFFFL,
    val iosSpecialKeyColorArgb: Long = 0xFFADB3BEL,
    val iosHeightScale: Float = 1.0f,
    val iosFontSizeScale: Float = 1.0f,
    val iosBgAlpha: Float = 1.0f,
    val iosKeyTransparency: Float = 1.0f,
    val iosBlurStrength: Float = 0.0f,
    val iosKeyRadiusDp: Float = 6f,
    val iosTopCornerRadiusDp: Float = 24f,
    val iosKeySpacingDp: Float = 4.5f,
    val iosKeyShadow: Boolean = true,
    val iosHideNumberRow: Boolean = true,

    // Persisted recent / clipboard / snippets
    val recentEmojis: List<String> = defaultRecentEmojis(),
    val clipboardItems: List<ClipboardEntry> = defaultClipboardItems(),
    val savedSnippets: List<SavedSnippet> = defaultSavedSnippets()
)

fun defaultTextShortcuts(): List<TextShortcut> = listOf(
    TextShortcut("omw", "On my way!"),
    TextShortcut("ty", "Thank you so much!"),
    TextShortcut("brb", "Be right back"),
    TextShortcut("slm", "السلام عليكم ورحمة الله وبركاته"),
    TextShortcut("gm", "Good morning! ☀️"),
    TextShortcut("jzk", "جزاك الله خيراً 🤍")
)

fun defaultToolbarItems(): List<ToolbarAction> = listOf(
    ToolbarAction.WRITING_ASSIST,
    ToolbarAction.AUTO_PILOT,
    ToolbarAction.CLIPBOARD,
    ToolbarAction.EMOJI,
    ToolbarAction.TRANSLATE,
    ToolbarAction.SETTINGS
)

fun defaultRecentEmojis(): List<String> = listOf(
    "😊", "😂", "❤️", "🫠", "🫡", "😍", "🔥", "👍",
    "🥺", "✨", "🎉", "🤲", "🤍", "☕", "🥳", "😎"
)

fun defaultClipboardItems(): List<ClipboardEntry> = listOf(
    ClipboardEntry("clip_1", "السلام عليكم، كيف حالك اليوم؟", isPinned = true),
    ClipboardEntry("clip_2", "Hello! Let's meet at 5:00 PM.", isPinned = false),
    ClipboardEntry("clip_3", "https://smartkey.app/share", isPinned = false)
)

fun defaultSavedSnippets(): List<SavedSnippet> = listOf(
    SavedSnippet("snip_1", "Greeting (AR)", "السلام عليكم ورحمة الله وبركاته"),
    SavedSnippet("snip_2", "Greeting (EN)", "Hello, hope you're having a wonderful day!"),
    SavedSnippet("snip_3", "Email Signature", "Best regards,\nSmartKey User"),
    SavedSnippet("snip_4", "Quick Reply", "On my way now, be there in 10 minutes!")
)
