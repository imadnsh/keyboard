package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// App shell One UI colors
val ObsidianBackground = Color(0xFF0A0A0C)
val ObsidianSurface = Color(0xFF141418)
val ObsidianCard = Color(0xFF1E1E24)
val ObsidianElevated = Color(0xFF282830)
val ElectricSapphire = Color(0xFF3B82F6)
val ElectricSapphireBright = Color(0xFF60A5FA)
val SoftCyanAccent = Color(0xFF38BDF8)
val WarmGoldSparkle = Color(0xFFFBBF24)
val EmeraldMint = Color(0xFF34D399)
val CoralAlert = Color(0xFFF87171)

// Light palette
val CloudBackground = Color(0xFFF4F6FA)
val CloudSurface = Color(0xFFFFFFFF)
val CloudCard = Color(0xFFE9EDF5)
val DeepSapphire = Color(0xFF1D4ED8)
val InkPrimary = Color(0xFF111827)
val InkSecondary = Color(0xFF4B5563)

enum class KeyShapeStyle(val displayName: String, val cornerDp: Int) {
    SAMSUNG_SQUIRCLE("Samsung Squircle", 9),
    IPHONE_CLASSIC("iPhone Classic", 6),
    GBOARD_PILL("Google Pill", 14),
    MECHANICAL_SHARP("Mechanical", 4),
    LIQUID_BUBBLE("Liquid Glass", 11)
}

enum class EmojiVisualStyle(val displayName: String) {
    SAMSUNG_VIVID("Samsung Vivid"),
    IOS_GLOSSY("iPhone Glossy"),
    GOOGLE_CRISP("Google Crisp"),
    LIQUID_FROST("Liquid Frosted"),
    NEON_GLOW("Neon Glow")
}

data class KeyboardPalette(
    val trayBackground: Color,
    val keyBackground: Color,
    val keyPressedBackground: Color,
    val modifierKeyBackground: Color,
    val actionKeyBackground: Color,
    val keyText: Color,
    val keyHintText: Color,
    val accentBlue: Color,
    val toolbarIconBg: Color,
    val toolbarIconTint: Color,
    val dividerColor: Color,
    val keyBorderColor: Color,
    val keyShadowLipColor: Color = Color.Transparent,
    val gradientStops: List<Color> = emptyList(),
    val isGlassBlur: Boolean = false,
    val defaultKeyShape: KeyShapeStyle = KeyShapeStyle.SAMSUNG_SQUIRCLE,
    val emojiStyle: EmojiVisualStyle = EmojiVisualStyle.SAMSUNG_VIVID,
    val emojiTileBg: Color = keyBackground.copy(alpha = 0.55f),
    val emojiBadgeLabel: String = "Samsung",
    val isDark: Boolean = true
)

// 1. Samsung One UI Dark & Light
val SamsungDarkPalette = KeyboardPalette(
    trayBackground = Color(0xFF111215),
    keyBackground = Color(0xFF2B2C30),
    keyPressedBackground = Color(0xFF3E4047),
    modifierKeyBackground = Color(0xFF202125),
    actionKeyBackground = Color(0xFF2E5BFF),
    keyText = Color(0xFFF5F6FA),
    keyHintText = Color(0xFF8E919B),
    accentBlue = Color(0xFF4B89FF),
    toolbarIconBg = Color(0xFF25262B),
    toolbarIconTint = Color(0xFFE5E7EB),
    dividerColor = Color(0xFF27282E),
    keyBorderColor = Color.Transparent,
    defaultKeyShape = KeyShapeStyle.SAMSUNG_SQUIRCLE,
    emojiStyle = EmojiVisualStyle.SAMSUNG_VIVID,
    emojiTileBg = Color(0xFF222328),
    emojiBadgeLabel = "Samsung 3D",
    isDark = true
)

val SamsungLightPalette = KeyboardPalette(
    trayBackground = Color(0xFFE6E8EE),
    keyBackground = Color(0xFFFFFFFF),
    keyPressedBackground = Color(0xFFD9DCE5),
    modifierKeyBackground = Color(0xFFD2D6E0),
    actionKeyBackground = Color(0xFF2563EB),
    keyText = Color(0xFF111827),
    keyHintText = Color(0xFF6B7280),
    accentBlue = Color(0xFF2563EB),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF1F2937),
    dividerColor = Color(0xFFCFD4DF),
    keyBorderColor = Color(0xFFD1D5DB),
    keyShadowLipColor = Color(0xFFBFC4CF),
    defaultKeyShape = KeyShapeStyle.SAMSUNG_SQUIRCLE,
    emojiStyle = EmojiVisualStyle.SAMSUNG_VIVID,
    emojiTileBg = Color(0xFFFFFFFF),
    emojiBadgeLabel = "Samsung Light",
    isDark = false
)

// 2. Liquid Blur & Frosted Glass Themes
val LiquidBlurPalette = KeyboardPalette(
    trayBackground = Color(0xFF1D3E52),
    keyBackground = Color(0x36FFFFFF),
    keyPressedBackground = Color(0x6EFFFFFF),
    modifierKeyBackground = Color(0x5A0A1424),
    actionKeyBackground = Color(0xE02563EB),
    keyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFFE0F2FE),
    accentBlue = Color(0xFF7DD3FC),
    toolbarIconBg = Color(0x3AFFFFFF),
    toolbarIconTint = Color(0xFFFFFFFF),
    dividerColor = Color(0x55FFFFFF),
    keyBorderColor = Color(0x58FFFFFF),
    gradientStops = listOf(
        Color(0xFF1A4B5C),
        Color(0xFF2B416E),
        Color(0xFF47336E),
        Color(0xFF1F3859)
    ),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0x30FFFFFF),
    emojiBadgeLabel = "Liquid Blur",
    isDark = true
)

val LiquidAuroraPalette = KeyboardPalette(
    trayBackground = Color(0xFF0E2630),
    keyBackground = Color(0x34FFFFFF),
    keyPressedBackground = Color(0x6634D399),
    modifierKeyBackground = Color(0x5A07141F),
    actionKeyBackground = Color(0xFF10B981),
    keyText = Color(0xFFECFDF5),
    keyHintText = Color(0xFFA7F3D0),
    accentBlue = Color(0xFF34D399),
    toolbarIconBg = Color(0x3434D399),
    toolbarIconTint = Color(0xFFECFDF5),
    dividerColor = Color(0x486EE7B7),
    keyBorderColor = Color(0x556EE7B7),
    gradientStops = listOf(
        Color(0xFF064032),
        Color(0xFF0C5E58),
        Color(0xFF26236B),
        Color(0xFF16133B)
    ),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.LIQUID_FROST,
    emojiTileBg = Color(0x2E34D399),
    emojiBadgeLabel = "Aurora Glass",
    isDark = true
)

val LiquidSunsetPalette = KeyboardPalette(
    trayBackground = Color(0xFF3B132E),
    keyBackground = Color(0x34FFFFFF),
    keyPressedBackground = Color(0x6EFDE68A),
    modifierKeyBackground = Color(0x5A230638),
    actionKeyBackground = Color(0xFFF97316),
    keyText = Color(0xFFFFF7ED),
    keyHintText = Color(0xFFFED7AA),
    accentBlue = Color(0xFFFBBF24),
    toolbarIconBg = Color(0x34FFFFFF),
    toolbarIconTint = Color(0xFFFFF7ED),
    dividerColor = Color(0x48FDBA74),
    keyBorderColor = Color(0x58FED7AA),
    gradientStops = listOf(
        Color(0xFF8C1030),
        Color(0xFFB5410B),
        Color(0xFF5D1896),
        Color(0xFF36126B)
    ),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.LIQUID_FROST,
    emojiTileBg = Color(0x30FFFFFF),
    emojiBadgeLabel = "Sunset Blur",
    isDark = true
)

val FrostedLightGlassPalette = KeyboardPalette(
    trayBackground = Color(0xFFD6E4F2),
    keyBackground = Color(0xA6FFFFFF),
    keyPressedBackground = Color(0xFFFFFFFF),
    modifierKeyBackground = Color(0x88BCCCE0),
    actionKeyBackground = Color(0xFF0284C7),
    keyText = Color(0xFF0F172A),
    keyHintText = Color(0xFF334155),
    accentBlue = Color(0xFF0284C7),
    toolbarIconBg = Color(0xB3FFFFFF),
    toolbarIconTint = Color(0xFF0F172A),
    dividerColor = Color(0x99FFFFFF),
    keyBorderColor = Color(0xD9FFFFFF),
    gradientStops = listOf(
        Color(0xFFDCEEFB),
        Color(0xFFE7E2FC),
        Color(0xFFCDEEE2),
        Color(0xFFDCE4FA)
    ),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0x88FFFFFF),
    emojiBadgeLabel = "Ice Glass",
    isDark = false
)

// 3. iPhone iOS Dark & Light
val IphoneDarkPalette = KeyboardPalette(
    trayBackground = Color(0xFF1C1C1E),
    keyBackground = Color(0xFF48484A),
    keyPressedBackground = Color(0xFF636366),
    modifierKeyBackground = Color(0xFF2C2C2E),
    actionKeyBackground = Color(0xFF0A84FF),
    keyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFFAEAEB2),
    accentBlue = Color(0xFF0A84FF),
    toolbarIconBg = Color(0xFF2C2C2E),
    toolbarIconTint = Color(0xFFFFFFFF),
    dividerColor = Color(0xFF3A3A3C),
    keyBorderColor = Color.Transparent,
    keyShadowLipColor = Color(0xFF0E0E10),
    defaultKeyShape = KeyShapeStyle.IPHONE_CLASSIC,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0xFF2C2C2E),
    emojiBadgeLabel = "iOS Glossy",
    isDark = true
)

val IphoneLightPalette = KeyboardPalette(
    trayBackground = Color(0xFFD1D4D9),
    keyBackground = Color(0xFFFFFFFF),
    keyPressedBackground = Color(0xFFE5E7EB),
    modifierKeyBackground = Color(0xFFACB3BF),
    actionKeyBackground = Color(0xFF007AFF),
    keyText = Color(0xFF000000),
    keyHintText = Color(0xFF636366),
    accentBlue = Color(0xFF007AFF),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF1C1C1E),
    dividerColor = Color(0xFFBDC2CC),
    keyBorderColor = Color.Transparent,
    keyShadowLipColor = Color(0xFF8E939B),
    defaultKeyShape = KeyShapeStyle.IPHONE_CLASSIC,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0xFFF2F2F7),
    emojiBadgeLabel = "iOS Light",
    isDark = false
)

// 4. Google Gboard Dark & Light
val GoogleDarkPalette = KeyboardPalette(
    trayBackground = Color(0xFF1A1C1E),
    keyBackground = Color(0xFF33363A),
    keyPressedBackground = Color(0xFF4B5056),
    modifierKeyBackground = Color(0xFF262A30),
    actionKeyBackground = Color(0xFFA8C7FA),
    keyText = Color(0xFFE2E2E6),
    keyHintText = Color(0xFF9AA0A6),
    accentBlue = Color(0xFF8AB4F8),
    toolbarIconBg = Color(0xFF282C33),
    toolbarIconTint = Color(0xFFC4C7C5),
    dividerColor = Color(0xFF3C4043),
    keyBorderColor = Color.Transparent,
    defaultKeyShape = KeyShapeStyle.GBOARD_PILL,
    emojiStyle = EmojiVisualStyle.GOOGLE_CRISP,
    emojiTileBg = Color(0xFF282B30),
    emojiBadgeLabel = "Gboard Crisp",
    isDark = true
)

val GoogleLightPalette = KeyboardPalette(
    trayBackground = Color(0xFFEEF3FB),
    keyBackground = Color(0xFFFFFFFF),
    keyPressedBackground = Color(0xFFD3E3FD),
    modifierKeyBackground = Color(0xFFD7E3F7),
    actionKeyBackground = Color(0xFF0B57D0),
    keyText = Color(0xFF1F1F1F),
    keyHintText = Color(0xFF5F6368),
    accentBlue = Color(0xFF0B57D0),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF444746),
    dividerColor = Color(0xFFC4D4EC),
    keyBorderColor = Color.Transparent,
    defaultKeyShape = KeyShapeStyle.GBOARD_PILL,
    emojiStyle = EmojiVisualStyle.GOOGLE_CRISP,
    emojiTileBg = Color(0xFFE3ECFA),
    emojiBadgeLabel = "Gboard Light",
    isDark = false
)

// 5. Infinix XOS Dark & Light
val InfinixDarkPalette = KeyboardPalette(
    trayBackground = Color(0xFF0E1412),
    keyBackground = Color(0xFF1C2722),
    keyPressedBackground = Color(0xFF00C853),
    modifierKeyBackground = Color(0xFF141D19),
    actionKeyBackground = Color(0xFF00E676),
    keyText = Color(0xFFE8FFF3),
    keyHintText = Color(0xFF69F0AE),
    accentBlue = Color(0xFF00E676),
    toolbarIconBg = Color(0xFF18241E),
    toolbarIconTint = Color(0xFF00E676),
    dividerColor = Color(0xFF253B30),
    keyBorderColor = Color(0xFF214232),
    defaultKeyShape = KeyShapeStyle.SAMSUNG_SQUIRCLE,
    emojiStyle = EmojiVisualStyle.NEON_GLOW,
    emojiTileBg = Color(0xFF16241D),
    emojiBadgeLabel = "Infinix XOS",
    isDark = true
)

val InfinixLightPalette = KeyboardPalette(
    trayBackground = Color(0xFFE9FBF1),
    keyBackground = Color(0xFFFFFFFF),
    keyPressedBackground = Color(0xFFB9F6CA),
    modifierKeyBackground = Color(0xFFC8F7DC),
    actionKeyBackground = Color(0xFF00B248),
    keyText = Color(0xFF0D2818),
    keyHintText = Color(0xFF1B5E20),
    accentBlue = Color(0xFF00A844),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF008E3A),
    dividerColor = Color(0xFFA5E6C0),
    keyBorderColor = Color(0xFFBCEFD0),
    defaultKeyShape = KeyShapeStyle.SAMSUNG_SQUIRCLE,
    emojiStyle = EmojiVisualStyle.SAMSUNG_VIVID,
    emojiTileBg = Color(0xFFD9F9E6),
    emojiBadgeLabel = "Infinix Mint",
    isDark = false
)

// 6. Xiaomi HyperOS
val XiaomiHyperOsPalette = KeyboardPalette(
    trayBackground = Color(0xFF15161A),
    keyBackground = Color(0xFF26282E),
    keyPressedBackground = Color(0xFFFF6900),
    modifierKeyBackground = Color(0xFF1E2025),
    actionKeyBackground = Color(0xFFFF6900),
    keyText = Color(0xFFF8FAFC),
    keyHintText = Color(0xFF94A3B8),
    accentBlue = Color(0xFFFF6900),
    toolbarIconBg = Color(0xFF23252C),
    toolbarIconTint = Color(0xFFFF8533),
    dividerColor = Color(0xFF2E3138),
    keyBorderColor = Color.Transparent,
    defaultKeyShape = KeyShapeStyle.GBOARD_PILL,
    emojiStyle = EmojiVisualStyle.GOOGLE_CRISP,
    emojiTileBg = Color(0xFF23252B),
    emojiBadgeLabel = "HyperOS",
    isDark = true
)

// 7. Razer Neon RGB Gaming
val NeonRgbPalette = KeyboardPalette(
    trayBackground = Color(0xFF07070D),
    keyBackground = Color(0xFF12121F),
    keyPressedBackground = Color(0xFF7C3AED),
    modifierKeyBackground = Color(0xFF0D0D17),
    actionKeyBackground = Color(0xFF06B6D4),
    keyText = Color(0xFF67E8F9),
    keyHintText = Color(0xFFC084FC),
    accentBlue = Color(0xFF22D3EE),
    toolbarIconBg = Color(0xFF151526),
    toolbarIconTint = Color(0xFF22D3EE),
    dividerColor = Color(0xFF6D28D9),
    keyBorderColor = Color(0xFF7C3AED),
    gradientStops = listOf(
        Color(0xFF090912),
        Color(0xFF150A28),
        Color(0xFF081D2B)
    ),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.NEON_GLOW,
    emojiTileBg = Color(0xFF17132B),
    emojiBadgeLabel = "Neon RGB",
    isDark = true
)

// 8. Specialty Colors & Aesthetic Palettes
val OledBlackKeyboardPalette = KeyboardPalette(
    trayBackground = Color(0xFF000000),
    keyBackground = Color(0xFF161618),
    keyPressedBackground = Color(0xFF2A2A2E),
    modifierKeyBackground = Color(0xFF0E0E10),
    actionKeyBackground = Color(0xFF2563EB),
    keyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFF7A7D85),
    accentBlue = Color(0xFF60A5FA),
    toolbarIconBg = Color(0xFF161618),
    toolbarIconTint = Color(0xFFF3F4F6),
    dividerColor = Color(0xFF1F1F24),
    keyBorderColor = Color(0xFF242429),
    emojiBadgeLabel = "OLED Black",
    isDark = true
)

val SapphireKeyboardPalette = KeyboardPalette(
    trayBackground = Color(0xFF0D172B),
    keyBackground = Color(0xFF1A2947),
    keyPressedBackground = Color(0xFF293F6B),
    modifierKeyBackground = Color(0xFF132038),
    actionKeyBackground = Color(0xFF3B82F6),
    keyText = Color(0xFFF0F6FF),
    keyHintText = Color(0xFF8AA4D6),
    accentBlue = Color(0xFF60A5FA),
    toolbarIconBg = Color(0xFF1B2B4B),
    toolbarIconTint = Color(0xFFE0ECFF),
    dividerColor = Color(0xFF24375C),
    keyBorderColor = Color(0xFF293E66),
    emojiBadgeLabel = "Sapphire",
    isDark = true
)

val WarmIvoryKeyboardPalette = KeyboardPalette(
    trayBackground = Color(0xFFF2ECE1),
    keyBackground = Color(0xFFFFFCF7),
    keyPressedBackground = Color(0xFFE6DEC9),
    modifierKeyBackground = Color(0xFFE2D9C8),
    actionKeyBackground = Color(0xFFD97706),
    keyText = Color(0xFF292218),
    keyHintText = Color(0xFF786B59),
    accentBlue = Color(0xFFB45309),
    toolbarIconBg = Color(0xFFFFFCF7),
    toolbarIconTint = Color(0xFF3D3224),
    dividerColor = Color(0xFFD9CEBC),
    keyBorderColor = Color(0xFFE0D5C3),
    emojiBadgeLabel = "Warm Ivory",
    isDark = false
)

val RoseQuartzPalette = KeyboardPalette(
    trayBackground = Color(0xFFFCE7F3),
    keyBackground = Color(0xFFFFF5FA),
    keyPressedBackground = Color(0xFFFBCFE8),
    modifierKeyBackground = Color(0xFFF9A8D4),
    actionKeyBackground = Color(0xFFDB2777),
    keyText = Color(0xFF500724),
    keyHintText = Color(0xFF9D174D),
    accentBlue = Color(0xFFDB2777),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF9D174D),
    dividerColor = Color(0xFFF472B6),
    keyBorderColor = Color(0xFFF9A8D4),
    defaultKeyShape = KeyShapeStyle.GBOARD_PILL,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0xFFFDF2F8),
    emojiBadgeLabel = "Rose Quartz",
    isDark = false
)

val MintBreezePalette = KeyboardPalette(
    trayBackground = Color(0xFFCCFBF1),
    keyBackground = Color(0xFFF0FDFA),
    keyPressedBackground = Color(0xFF99F6E4),
    modifierKeyBackground = Color(0xFF99F6E4),
    actionKeyBackground = Color(0xFF0D9488),
    keyText = Color(0xFF134E4A),
    keyHintText = Color(0xFF0F766E),
    accentBlue = Color(0xFF0D9488),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF0F766E),
    dividerColor = Color(0xFF5EEAD4),
    keyBorderColor = Color(0xFF99F6E4),
    defaultKeyShape = KeyShapeStyle.GBOARD_PILL,
    emojiBadgeLabel = "Mint Breeze",
    isDark = false
)

val RoyalGoldPalette = KeyboardPalette(
    trayBackground = Color(0xFF0F0D09),
    keyBackground = Color(0xFF1F1B13),
    keyPressedBackground = Color(0xFF3E3420),
    modifierKeyBackground = Color(0xFF17130C),
    actionKeyBackground = Color(0xFFD97706),
    keyText = Color(0xFFFDE68A),
    keyHintText = Color(0xFFF59E0B),
    accentBlue = Color(0xFFFBBF24),
    toolbarIconBg = Color(0xFF262015),
    toolbarIconTint = Color(0xFFFCD34D),
    dividerColor = Color(0xFF78350F),
    keyBorderColor = Color(0xFF92400E),
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.NEON_GLOW,
    emojiTileBg = Color(0xFF221C11),
    emojiBadgeLabel = "Royal Gold",
    isDark = true
)

val LavenderDreamPalette = KeyboardPalette(
    trayBackground = Color(0xFF2E1065),
    keyBackground = Color(0xFF4C1D95),
    keyPressedBackground = Color(0xFF6D28D9),
    modifierKeyBackground = Color(0xFF3B0764),
    actionKeyBackground = Color(0xFFC084FC),
    keyText = Color(0xFFF5F3FF),
    keyHintText = Color(0xFFDDD6FE),
    accentBlue = Color(0xFFD8B4FE),
    toolbarIconBg = Color(0xFF5B21B6),
    toolbarIconTint = Color(0xFFF3E8FF),
    dividerColor = Color(0xFF7C3AED),
    keyBorderColor = Color(0xFF6D28D9),
    gradientStops = listOf(Color(0xFF2E1065), Color(0xFF4C1D95), Color(0xFF312E81)),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.LIQUID_FROST,
    emojiTileBg = Color(0xFF431C83),
    emojiBadgeLabel = "Lavender",
    isDark = true
)

val HighContrastYellowPalette = KeyboardPalette(
    trayBackground = Color(0xFF000000),
    keyBackground = Color(0xFF141414),
    keyPressedBackground = Color(0xFFFFD600),
    modifierKeyBackground = Color(0xFF000000),
    actionKeyBackground = Color(0xFFFFD600),
    keyText = Color(0xFFFFD600),
    keyHintText = Color(0xFFFFEA70),
    accentBlue = Color(0xFFFFD600),
    toolbarIconBg = Color(0xFF141414),
    toolbarIconTint = Color(0xFFFFD600),
    dividerColor = Color(0xFFFFD600),
    keyBorderColor = Color(0xFFFFD600),
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.NEON_GLOW,
    emojiTileBg = Color(0xFF141414),
    emojiBadgeLabel = "High Contrast",
    isDark = true
)

val CyberpunkNeonPalette = KeyboardPalette(
    trayBackground = Color(0xFF0B0914),
    keyBackground = Color(0xFF1B1431),
    keyPressedBackground = Color(0xFFFF007F),
    modifierKeyBackground = Color(0xFF120C22),
    actionKeyBackground = Color(0xFF00E5FF),
    keyText = Color(0xFF00E5FF),
    keyHintText = Color(0xFFFF007F),
    accentBlue = Color(0xFF00E5FF),
    toolbarIconBg = Color(0xFF22193D),
    toolbarIconTint = Color(0xFFFF007F),
    dividerColor = Color(0xFF3B1E63),
    keyBorderColor = Color(0xFFFF007F),
    gradientStops = listOf(Color(0xFF1A0933), Color(0xFF3D0C44), Color(0xFF0C223D)),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.NEON_GLOW,
    emojiTileBg = Color(0xFF20133A),
    emojiBadgeLabel = "Cyberpunk ⚡",
    isDark = true
)

val GoldMarblePalette = KeyboardPalette(
    trayBackground = Color(0xFF161210),
    keyBackground = Color(0xFF25201C),
    keyPressedBackground = Color(0xFFD4AF37),
    modifierKeyBackground = Color(0xFF1A1613),
    actionKeyBackground = Color(0xFFC5A059),
    keyText = Color(0xFFF3E5AB),
    keyHintText = Color(0xFFD4AF37),
    accentBlue = Color(0xFFE6C567),
    toolbarIconBg = Color(0xFF2D2622),
    toolbarIconTint = Color(0xFFF3E5AB),
    dividerColor = Color(0xFF4A3E31),
    keyBorderColor = Color(0xFFC5A059),
    defaultKeyShape = KeyShapeStyle.SAMSUNG_SQUIRCLE,
    emojiStyle = EmojiVisualStyle.GOOGLE_CRISP,
    emojiTileBg = Color(0xFF2C241F),
    emojiBadgeLabel = "Marble Gold 👑",
    isDark = true
)

val LiquidChromePalette = KeyboardPalette(
    trayBackground = Color(0xFF1A1D24),
    keyBackground = Color(0xFF2E333D),
    keyPressedBackground = Color(0xFF64748B),
    modifierKeyBackground = Color(0xFF22262E),
    actionKeyBackground = Color(0xFF38BDF8),
    keyText = Color(0xFFF1F5F9),
    keyHintText = Color(0xFF94A3B8),
    accentBlue = Color(0xFF38BDF8),
    toolbarIconBg = Color(0xFF333945),
    toolbarIconTint = Color(0xFFE2E8F0),
    dividerColor = Color(0xFF475569),
    keyBorderColor = Color(0xFF94A3B8),
    gradientStops = listOf(Color(0xFF272D38), Color(0xFF475569), Color(0xFF1E293B)),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0xFF333B4A),
    emojiBadgeLabel = "Chrome 💿",
    isDark = true
)

val SteampunkBrassPalette = KeyboardPalette(
    trayBackground = Color(0xFF1F1208),
    keyBackground = Color(0xFF3D2512),
    keyPressedBackground = Color(0xFF8C5823),
    modifierKeyBackground = Color(0xFF2B190C),
    actionKeyBackground = Color(0xFFD97706),
    keyText = Color(0xFFFDE68A),
    keyHintText = Color(0xFFD97706),
    accentBlue = Color(0xFFF59E0B),
    toolbarIconBg = Color(0xFF4A2E17),
    toolbarIconTint = Color(0xFFFEF3C7),
    dividerColor = Color(0xFF6B4219),
    keyBorderColor = Color(0xFFB45309),
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.GOOGLE_CRISP,
    emojiTileBg = Color(0xFF462912),
    emojiBadgeLabel = "Steampunk ⚙️",
    isDark = true
)

val StainedGlassPalette = KeyboardPalette(
    trayBackground = Color(0xFF0A192F),
    keyBackground = Color(0x401D4ED8),
    keyPressedBackground = Color(0x703B82F6),
    modifierKeyBackground = Color(0x501E3A8A),
    actionKeyBackground = Color(0xFF9333EA),
    keyText = Color(0xFFFFFFFF),
    keyHintText = Color(0xFF93C5FD),
    accentBlue = Color(0xFF60A5FA),
    toolbarIconBg = Color(0x402563EB),
    toolbarIconTint = Color(0xFFFFFFFF),
    dividerColor = Color(0x603B82F6),
    keyBorderColor = Color(0x8093C5FD),
    gradientStops = listOf(Color(0xFF1E3A8A), Color(0xFF581C87), Color(0xFF065F46), Color(0xFF1E1B4B)),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.LIQUID_FROST,
    emojiTileBg = Color(0x353B82F6),
    emojiBadgeLabel = "Stained Glass ⛪",
    isDark = true
)

val OpalPlatinumPalette = KeyboardPalette(
    trayBackground = Color(0xFFF1F5F9),
    keyBackground = Color(0xFFFFFFFF),
    keyPressedBackground = Color(0xFFE2E8F0),
    modifierKeyBackground = Color(0xFFCBD5E1),
    actionKeyBackground = Color(0xFF0284C7),
    keyText = Color(0xFF0F172A),
    keyHintText = Color(0xFF475569),
    accentBlue = Color(0xFF0284C7),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF1E293B),
    dividerColor = Color(0xFFCBD5E1),
    keyBorderColor = Color(0xFF94A3B8),
    gradientStops = listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFFF1F5F9)),
    isGlassBlur = false,
    defaultKeyShape = KeyShapeStyle.IPHONE_CLASSIC,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0xFFF8FAFC),
    emojiBadgeLabel = "Opal Platinum 💎",
    isDark = false
)

val DeepSpaceNebulaPalette = KeyboardPalette(
    trayBackground = Color(0xFF060314),
    keyBackground = Color(0xFF13092D),
    keyPressedBackground = Color(0xFF7C3AED),
    modifierKeyBackground = Color(0xFF0D0620),
    actionKeyBackground = Color(0xFFEC4899),
    keyText = Color(0xFFFDF4FF),
    keyHintText = Color(0xFFE879F9),
    accentBlue = Color(0xFFA78BFA),
    toolbarIconBg = Color(0xFF1E103C),
    toolbarIconTint = Color(0xFFF5D0FE),
    dividerColor = Color(0xFF4C1D95),
    keyBorderColor = Color(0xFF8B5CF6),
    gradientStops = listOf(Color(0xFF0F0524), Color(0xFF2E1065), Color(0xFF111827), Color(0xFF1E1B4B)),
    isGlassBlur = true,
    defaultKeyShape = KeyShapeStyle.LIQUID_BUBBLE,
    emojiStyle = EmojiVisualStyle.NEON_GLOW,
    emojiTileBg = Color(0xFF1B0D36),
    emojiBadgeLabel = "Deep Space 🌌",
    isDark = true
)

val VintageRetroPalette = KeyboardPalette(
    trayBackground = Color(0xFFEFECE6),
    keyBackground = Color(0xFFFDFBF7),
    keyPressedBackground = Color(0xFFE4DDD0),
    modifierKeyBackground = Color(0xFFD6CFC1),
    actionKeyBackground = Color(0xFF78350F),
    keyText = Color(0xFF292524),
    keyHintText = Color(0xFF78716C),
    accentBlue = Color(0xFF78350F),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF1C1917),
    dividerColor = Color(0xFFD1CBC0),
    keyBorderColor = Color(0xFFB8B0A2),
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.GOOGLE_CRISP,
    emojiTileBg = Color(0xFFF5F2EC),
    emojiBadgeLabel = "Retro Typewriter 📜",
    isDark = false
)

val AnimeMangaPalette = KeyboardPalette(
    trayBackground = Color(0xFFFFF1F2),
    keyBackground = Color(0xFFFFFFFF),
    keyPressedBackground = Color(0xFFFFCBDD),
    modifierKeyBackground = Color(0xFFFFE4E6),
    actionKeyBackground = Color(0xFFF43F5E),
    keyText = Color(0xFF881337),
    keyHintText = Color(0xFFE11D48),
    accentBlue = Color(0xFFF43F5E),
    toolbarIconBg = Color(0xFFFFFFFF),
    toolbarIconTint = Color(0xFF9F1239),
    dividerColor = Color(0xFFFFCCD5),
    keyBorderColor = Color(0xFFFDA4AF),
    defaultKeyShape = KeyShapeStyle.GBOARD_PILL,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0xFFFFFAFB),
    emojiBadgeLabel = "Anime Pastel 🌸",
    isDark = false
)

val NaturalWoodPalette = KeyboardPalette(
    trayBackground = Color(0xFF24170E),
    keyBackground = Color(0xFF452B19),
    keyPressedBackground = Color(0xFF6B442B),
    modifierKeyBackground = Color(0xFF331F12),
    actionKeyBackground = Color(0xFFB45309),
    keyText = Color(0xFFFEF3C7),
    keyHintText = Color(0xFFFDE68A),
    accentBlue = Color(0xFFD97706),
    toolbarIconBg = Color(0xFF52331E),
    toolbarIconTint = Color(0xFFFFFBEB),
    dividerColor = Color(0xFF5C3A22),
    keyBorderColor = Color(0xFF854D0E),
    defaultKeyShape = KeyShapeStyle.SAMSUNG_SQUIRCLE,
    emojiStyle = EmojiVisualStyle.GOOGLE_CRISP,
    emojiTileBg = Color(0xFF4D301C),
    emojiBadgeLabel = "Natural Wood 🪵",
    isDark = true
)

val EmeraldCircuitPalette = KeyboardPalette(
    trayBackground = Color(0xFF021C0D),
    keyBackground = Color(0xFF07381C),
    keyPressedBackground = Color(0xFF10B981),
    modifierKeyBackground = Color(0xFF042412),
    actionKeyBackground = Color(0xFF34D399),
    keyText = Color(0xFFECFDF5),
    keyHintText = Color(0xFF6EE7B7),
    accentBlue = Color(0xFF10B981),
    toolbarIconBg = Color(0xFF094021),
    toolbarIconTint = Color(0xFFA7F3D0),
    dividerColor = Color(0xFF0D5E32),
    keyBorderColor = Color(0xFF059669),
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.NEON_GLOW,
    emojiTileBg = Color(0xFF0A4524),
    emojiBadgeLabel = "Matrix Circuit 🟢",
    isDark = true
)

val ArtDecoGatsbyPalette = KeyboardPalette(
    trayBackground = Color(0xFF0A0A0A),
    keyBackground = Color(0xFF1A1A1A),
    keyPressedBackground = Color(0xFFD4AF37),
    modifierKeyBackground = Color(0xFF121212),
    actionKeyBackground = Color(0xFFB8860B),
    keyText = Color(0xFFFFF8DC),
    keyHintText = Color(0xFFDAA520),
    accentBlue = Color(0xFFFFD700),
    toolbarIconBg = Color(0xFF262626),
    toolbarIconTint = Color(0xFFFFF8DC),
    dividerColor = Color(0xFF333333),
    keyBorderColor = Color(0xFFD4AF37),
    defaultKeyShape = KeyShapeStyle.MECHANICAL_SHARP,
    emojiStyle = EmojiVisualStyle.IOS_GLOSSY,
    emojiTileBg = Color(0xFF202020),
    emojiBadgeLabel = "Art Deco 🍸",
    isDark = true
)
