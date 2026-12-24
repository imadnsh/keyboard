package com.example.data

/**
 * Real Unicode output font engine: transforms typed characters (English & Arabic)
 * so the selected font appears in ANY external app (WhatsApp, Instagram, Chrome, Telegram, TikTok).
 */
enum class OutputFontCategory(val label: String) {
    ALL("الكل"),
    IPHONE("آيفون iOS"),
    ENGLISH("English"),
    ARABIC("عربي"),
    DECOR("زخارف")
}

enum class OutputFontStyle(
    val displayName: String,
    val samplePreview: String,
    val isArabicStyle: Boolean = false,
    val category: OutputFontCategory = OutputFontCategory.ENGLISH
) {
    NORMAL("Normal", "SmartKey", false, OutputFontCategory.ENGLISH),
    // --- Apple iPhone / SF Unicode Fonts (Works on Instagram, Facebook, TikTok & WhatsApp) ---
    IPHONE_SF_CLEAN("iPhone SF Clean", "𝖲𝗆𝖺𝗋𝗍𝖪𝖾𝗒 𝟣𝟤𝟥", false, OutputFontCategory.IPHONE),
    IPHONE_SF_BOLD("iPhone SF Bold", "𝗦𝗺𝗮𝗿𝘁𝗞𝗲𝘆 𝟭𝟮𝟯", false, OutputFontCategory.IPHONE),
    IPHONE_SF_ITALIC("iPhone SF Italic", "𝘚𝘮𝘢𝘳𝘵𝘒𝘦𝘺", false, OutputFontCategory.IPHONE),
    IPHONE_SF_MONO("iPhone SF Mono", "𝚂𝚖𝚊𝚛𝚝𝙺𝚎𝚢 𝟷𝟸𝟹", false, OutputFontCategory.IPHONE),
    IPHONE_ARABIC_CLEAN("آيفون ناعم • SF", "سـمارت 𝖲𝖥", true, OutputFontCategory.IPHONE),
    IPHONE_ARABIC_BOLD("آيفون فخم • SF", "سـمارت 𝗦𝗙", true, OutputFontCategory.IPHONE),
    // --- Classic & Modern English Unicode Fonts ---
    BOLD_SERIF("Bold Serif", "𝐒𝐦𝐚𝐫𝐭𝐊𝐞𝐲", false, OutputFontCategory.ENGLISH),
    BOLD_SANS("Bold Sans", "𝗦𝗺𝗮𝗿𝘁𝗞𝗲𝘆", false, OutputFontCategory.ENGLISH),
    ITALIC_SERIF("Italic", "𝑆𝑚𝑎𝑟𝑡𝐾𝑒𝑦", false, OutputFontCategory.ENGLISH),
    BOLD_ITALIC("Bold Italic", "𝑺𝒎𝒂𝒓𝒕𝑲𝒆𝒚", false, OutputFontCategory.ENGLISH),
    BOLD_ITALIC_SANS("Italic Sans", "𝙎𝙢𝙖𝙧𝙩𝙆𝙚𝙮", false, OutputFontCategory.ENGLISH),
    SANS_CLEAN("Clean Sans", "𝖲𝗆𝖺𝗋𝗍𝖪𝖾𝗒", false, OutputFontCategory.ENGLISH),
    SCRIPT("Script", "𝒮𝓂𝒶𝓇𝓉𝒦𝑒𝓎", false, OutputFontCategory.ENGLISH),
    BOLD_SCRIPT("Bold Script", "𝓢𝓶𝓪𝓻𝓽𝓚𝓮𝔂", false, OutputFontCategory.ENGLISH),
    GOTHIC("Gothic", "𝔖𝔪𝔞𝔯𝔱𝔎𝔢𝔶", false, OutputFontCategory.ENGLISH),
    BOLD_GOTHIC("Bold Gothic", "𝕾𝖒𝖆𝖗𝖙𝕶𝖊𝖞", false, OutputFontCategory.ENGLISH),
    DOUBLE_STRUCK("Outline", "𝕊𝕞𝕒𝕣𝕥𝕂𝕖𝕪", false, OutputFontCategory.ENGLISH),
    MONOSPACE("Mono", "𝚂𝚖𝚊𝚛𝚝𝙺𝚎𝚢", false, OutputFontCategory.ENGLISH),
    SMALL_CAPS("Small Caps", "ꜱᴍᴀʀᴛᴋᴇʏ", false, OutputFontCategory.ENGLISH),
    SUPERSCRIPT("Tiny", "ˢᵐᵃʳᵗᵏᵉʸ", false, OutputFontCategory.ENGLISH),
    FULLWIDTH("Wide", "ＳｍａｒｔＫｅｙ", false, OutputFontCategory.ENGLISH),
    // --- Bubbles, Squares & Stylized Decor Fonts ---
    BUBBLE("Bubble", "ⓈⓜⓐⓡⓣⓀⓔⓨ", false, OutputFontCategory.DECOR),
    BUBBLE_DARK("Dark Circle", "🅢🅜🅐🅡🅣🅚🅔🅨", false, OutputFontCategory.DECOR),
    SQUARED("Squared", "🅂🄼🄰🅁🅃🄺🄴🅈", false, OutputFontCategory.DECOR),
    SQUARED_DARK("Dark Box", "🆂🅼🅰🆁🆃🅺🅴🆈", false, OutputFontCategory.DECOR),
    PARENTHESIZED("Parens", "⒮⒨⒜⒭⒯⒦⒠⒴", false, OutputFontCategory.DECOR),
    STRIKETHROUGH("Strike", "S̶m̶a̶r̶t̶K̶e̶y̶", false, OutputFontCategory.DECOR),
    SLASH_THROUGH("Slash", "S̸m̸a̸r̸t̸K̸e̸y̸", false, OutputFontCategory.DECOR),
    UNDERLINE("Underline", "S̲m̲a̲r̲t̲K̲e̲y̲", false, OutputFontCategory.DECOR),
    DOUBLE_UNDERLINE("2x Line", "S̳m̳a̳r̳t̳K̳e̳y̳", false, OutputFontCategory.DECOR),
    WAVY_TOP("Wavy", "S̃m̃ãr̃t̃K̃ẽỹ", false, OutputFontCategory.DECOR),
    SPARKLE_WRAP("Sparkle", "S✨m✨a✨r✨t", false, OutputFontCategory.DECOR),
    UPSIDE_DOWN("Flipped", "ʎǝʞʇɹɐɯS", false, OutputFontCategory.DECOR),
    // --- Arabic Calligraphy & Decorative Fonts ---
    ARABIC_KASHIDA("تطويل", "سـمـارت كـي", true, OutputFontCategory.ARABIC),
    ARABIC_DOUBLE_KASHIDA("تطويل طويل", "ســمــارت", true, OutputFontCategory.ARABIC),
    ARABIC_ROYAL("زخرفة ملكية", "سـمـارت✦", true, OutputFontCategory.ARABIC),
    ARABIC_CROWN("تاج ملكي", "سـمـارت 👑", true, OutputFontCategory.ARABIC),
    ARABIC_SOFT_HEART("قلوب ناعمة", "سـمـارت ♡", true, OutputFontCategory.ARABIC),
    ARABIC_FRAME_ROYAL("إطار فاخر", "꧁ سـمـارت ꧂", true, OutputFontCategory.ARABIC),
    ARABIC_BRACKETS("إطار زوايا", "『 سمارت 』", true, OutputFontCategory.ARABIC),
    ARABIC_QUOTES("أنيق", "« سمارت »", true, OutputFontCategory.ARABIC),
    ARABIC_DOTS("منقّط", "س•م•ا•ر•ت", true, OutputFontCategory.ARABIC),
    ARABIC_STARS("نجوم", "س★م★ا★ر★ت", true, OutputFontCategory.ARABIC),
    ARABIC_LINES("تحته خط", "س̲م̲ا̲ر̲ت̲", true, OutputFontCategory.ARABIC),
    ARABIC_LIGHT_TASHKEEL("مُشكّل خفيف", "سَـمَـارْت", true, OutputFontCategory.ARABIC);
}

object KeyboardFontEngine {

    private val connectingArabicChars = setOf(
        'ب', 'ت', 'ث', 'ج', 'ح', 'خ', 'س', 'ش', 'ص', 'ض',
        'ط', 'ظ', 'ع', 'غ', 'ف', 'ق', 'ك', 'ل', 'م', 'ن', 'ه', 'ي', 'ئ'
    )

    private val smallCapsMap = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ", 'f' to "ꜰ",
        'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ", 'k' to "ᴋ", 'l' to "ʟ",
        'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ", 'p' to "ᴘ", 'q' to "ǫ", 'r' to "ʀ",
        's' to "ꜱ", 't' to "ᴛ", 'u' to "ᴜ", 'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x",
        'y' to "ʏ", 'z' to "ᴢ"
    )

    private val superscriptMap = mapOf(
        'a' to "ᵃ", 'b' to "ᵇ", 'c' to "ᶜ", 'd' to "ᵈ", 'e' to "ᵉ", 'f' to "ᶠ",
        'g' to "ᵍ", 'h' to "ʰ", 'i' to "ⁱ", 'j' to "ʲ", 'k' to "ᵏ", 'l' to "ˡ",
        'm' to "ᵐ", 'n' to "ⁿ", 'o' to "ᵒ", 'p' to "ᵖ", 'q' to "ᵠ", 'r' to "ʳ",
        's' to "ˢ", 't' to "ᵗ", 'u' to "ᵘ", 'v' to "ᵛ", 'w' to "ʷ", 'x' to "ˣ",
        'y' to "ʸ", 'z' to "ᶻ",
        '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴",
        '5' to "⁵", '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹"
    )

    private val upsideDownMap = mapOf(
        'a' to "ɐ", 'b' to "q", 'c' to "ɔ", 'd' to "p", 'e' to "ǝ", 'f' to "ɟ",
        'g' to "ƃ", 'h' to "ɥ", 'i' to "ᴉ", 'j' to "ɾ", 'k' to "ʞ", 'l' to "l",
        'm' to "ɯ", 'n' to "u", 'o' to "o", 'p' to "d", 'q' to "b", 'r' to "ɹ",
        's' to "s", 't' to "ʇ", 'u' to "n", 'v' to "ʌ", 'w' to "ʍ", 'x' to "x",
        'y' to "ʎ", 'z' to "z",
        'A' to "∀", 'B' to "𐐒", 'C' to "Ɔ", 'D' to "◖", 'E' to "Ǝ", 'F' to "Ⅎ",
        'G' to "⅁", 'H' to "H", 'I' to "I", 'J' to "ſ", 'K' to "ʞ", 'L' to "˥",
        'M' to "W", 'N' to "N", 'O' to "O", 'P' to "Ԁ", 'Q' to "Ό", 'R' to "ᴚ",
        'S' to "S", 'T' to "⊥", 'U' to "∩", 'V' to "Λ", 'W' to "M", 'X' to "X",
        'Y' to "⅄", 'Z' to "Z",
        '?' to "¿", '!' to "¡", '.' to "˙", ',' to "'"
    )

    private val scriptExceptions = mapOf(
        'B' to "ℬ", 'E' to "ℰ", 'F' to "ℱ", 'H' to "ℋ", 'I' to "ℐ",
        'L' to "ℒ", 'M' to "ℳ", 'R' to "ℛ",
        'e' to "ℯ", 'g' to "ℊ", 'o' to "ℴ"
    )

    private val italicSerifExceptions = mapOf(
        'h' to "ℎ"
    )

    private val doubleStruckExceptions = mapOf(
        'C' to "ℂ", 'H' to "ℍ", 'N' to "ℕ", 'P' to "ℙ",
        'Q' to "ℚ", 'R' to "ℝ", 'Z' to "ℤ"
    )

    private val gothicExceptions = mapOf(
        'C' to "ℭ", 'H' to "ℌ", 'I' to "ℑ", 'R' to "ℜ", 'Z' to "ℨ"
    )

    fun transform(text: String, style: OutputFontStyle): String {
        if (style == OutputFontStyle.NORMAL || text.isEmpty()) return text
        val sb = StringBuilder()
        for (ch in text) {
            sb.append(transformChar(ch, style))
        }
        return when (style) {
            OutputFontStyle.ARABIC_FRAME_ROYAL -> "꧁ $sb ꧂"
            OutputFontStyle.ARABIC_BRACKETS -> "『 $sb 』"
            OutputFontStyle.ARABIC_QUOTES -> "« $sb »"
            OutputFontStyle.ARABIC_CROWN -> "$sb 👑"
            else -> sb.toString()
        }
    }

    /**
     * Used per-keystroke while typing in external apps (Instagram, Facebook, etc.)
     * so whole-word frame styles don't repeat brackets on every individual letter.
     */
    fun transformTypedChar(text: String, style: OutputFontStyle): String {
        if (style == OutputFontStyle.NORMAL || text.isEmpty()) return text
        val sb = StringBuilder()
        for (ch in text) {
            sb.append(transformChar(ch, style))
        }
        return sb.toString()
    }

    fun previewKeyLabel(label: String, style: OutputFontStyle): String {
        if (style == OutputFontStyle.NORMAL || label.length != 1) return label
        return transformChar(label[0], style)
    }

    private fun transformChar(ch: Char, style: OutputFontStyle): String {
        return when (style) {
            OutputFontStyle.NORMAL -> ch.toString()

            OutputFontStyle.IPHONE_SF_CLEAN -> mapMathRange(ch, 0x1D5A0, 0x1D5BA, 0x1D7E2)
            OutputFontStyle.IPHONE_SF_BOLD -> mapMathRange(ch, 0x1D5D4, 0x1D5EE, 0x1D7EC)
            OutputFontStyle.IPHONE_SF_ITALIC -> mapMathRange(ch, 0x1D608, 0x1D622, 0x1D7E2)
            OutputFontStyle.IPHONE_SF_MONO -> mapMathRange(ch, 0x1D670, 0x1D68A, 0x1D7F6)
            OutputFontStyle.IPHONE_ARABIC_CLEAN -> when {
                ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' ->
                    mapMathRange(ch, 0x1D5A0, 0x1D5BA, 0x1D7E2)
                ch in setOf('س', 'ش', 'ص', 'ع', 'م', 'ن', 'ك', 'ب') -> "${ch}ـ"
                else -> ch.toString()
            }
            OutputFontStyle.IPHONE_ARABIC_BOLD -> when {
                ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' ->
                    mapMathRange(ch, 0x1D5D4, 0x1D5EE, 0x1D7EC)
                ch in setOf('س', 'ش', 'ص', 'ع', 'م', 'ن', 'ك', 'ب', 'ت', 'ي') -> "${ch}ـ"
                else -> ch.toString()
            }

            OutputFontStyle.BOLD_SERIF -> mapMathRange(ch, 0x1D400, 0x1D41A, 0x1D7CE)
            OutputFontStyle.BOLD_SANS -> mapMathRange(ch, 0x1D5D4, 0x1D5EE, 0x1D7EC)
            OutputFontStyle.ITALIC_SERIF -> italicSerifExceptions[ch] ?: mapMathRange(ch, 0x1D434, 0x1D44E, null)
            OutputFontStyle.BOLD_ITALIC -> mapMathRange(ch, 0x1D468, 0x1D482, null)
            OutputFontStyle.BOLD_ITALIC_SANS -> mapMathRange(ch, 0x1D63C, 0x1D656, null)
            OutputFontStyle.SANS_CLEAN -> mapMathRange(ch, 0x1D5A0, 0x1D5BA, 0x1D7E2)
            OutputFontStyle.SCRIPT -> scriptExceptions[ch] ?: mapMathRange(ch, 0x1D49C, 0x1D4B6, null)
            OutputFontStyle.BOLD_SCRIPT -> mapMathRange(ch, 0x1D4D0, 0x1D4EA, null)
            OutputFontStyle.GOTHIC -> gothicExceptions[ch] ?: mapMathRange(ch, 0x1D504, 0x1D51E, null)
            OutputFontStyle.BOLD_GOTHIC -> mapMathRange(ch, 0x1D56C, 0x1D586, null)
            OutputFontStyle.DOUBLE_STRUCK -> doubleStruckExceptions[ch] ?: mapMathRange(ch, 0x1D538, 0x1D552, 0x1D7D8)
            OutputFontStyle.MONOSPACE -> mapMathRange(ch, 0x1D670, 0x1D68A, 0x1D7F6)

            OutputFontStyle.SMALL_CAPS -> smallCapsMap[ch.lowercaseChar()] ?: ch.toString()
            OutputFontStyle.SUPERSCRIPT -> superscriptMap[ch.lowercaseChar()] ?: ch.toString()
            OutputFontStyle.UPSIDE_DOWN -> upsideDownMap[ch] ?: ch.toString()

            OutputFontStyle.BUBBLE -> when (ch) {
                in 'A'..'Z' -> String(Character.toChars(0x24B6 + (ch - 'A')))
                in 'a'..'z' -> String(Character.toChars(0x24D0 + (ch - 'a')))
                in '1'..'9' -> String(Character.toChars(0x2460 + (ch - '1')))
                '0' -> "⓪"
                else -> ch.toString()
            }
            OutputFontStyle.BUBBLE_DARK -> when (ch.uppercaseChar()) {
                in 'A'..'Z' -> String(Character.toChars(0x1F150 + (ch.uppercaseChar() - 'A')))
                else -> ch.toString()
            }
            OutputFontStyle.SQUARED -> when (ch.uppercaseChar()) {
                in 'A'..'Z' -> String(Character.toChars(0x1F130 + (ch.uppercaseChar() - 'A')))
                else -> ch.toString()
            }
            OutputFontStyle.SQUARED_DARK -> when (ch.uppercaseChar()) {
                in 'A'..'Z' -> String(Character.toChars(0x1F170 + (ch.uppercaseChar() - 'A')))
                else -> ch.toString()
            }
            OutputFontStyle.PARENTHESIZED -> when (ch.lowercaseChar()) {
                in 'a'..'z' -> String(Character.toChars(0x249C + (ch.lowercaseChar() - 'a')))
                in '1'..'9' -> String(Character.toChars(0x2474 + (ch - '1')))
                else -> ch.toString()
            }
            OutputFontStyle.FULLWIDTH -> when (ch) {
                in '!'..'~' -> (ch.code + 0xFEE0).toChar().toString()
                ' ' -> "　"
                else -> ch.toString()
            }
            OutputFontStyle.STRIKETHROUGH -> if (ch == ' ') " " else "${ch}\u0336"
            OutputFontStyle.SLASH_THROUGH -> if (ch == ' ') " " else "${ch}\u0338"
            OutputFontStyle.UNDERLINE -> if (ch == ' ') " " else "${ch}\u0332"
            OutputFontStyle.DOUBLE_UNDERLINE -> if (ch == ' ') " " else "${ch}\u0333"
            OutputFontStyle.WAVY_TOP -> if (ch == ' ') " " else "${ch}\u0303"
            OutputFontStyle.SPARKLE_WRAP -> if (ch.isLetter()) "${ch}✨" else ch.toString()

            OutputFontStyle.ARABIC_KASHIDA -> if (ch in connectingArabicChars) "${ch}ـ" else ch.toString()
            OutputFontStyle.ARABIC_DOUBLE_KASHIDA -> if (ch in connectingArabicChars) "${ch}ــ" else ch.toString()
            OutputFontStyle.ARABIC_ROYAL -> when {
                ch in connectingArabicChars -> "${ch}ـ"
                ch == ' ' -> " ✦ "
                else -> ch.toString()
            }
            OutputFontStyle.ARABIC_CROWN -> if (ch in connectingArabicChars) "${ch}ـ" else ch.toString()
            OutputFontStyle.ARABIC_SOFT_HEART -> when {
                ch in connectingArabicChars -> "${ch}ـ"
                ch == ' ' -> " ♡ "
                else -> ch.toString()
            }
            OutputFontStyle.ARABIC_FRAME_ROYAL -> if (ch in connectingArabicChars) "${ch}ـ" else ch.toString()
            OutputFontStyle.ARABIC_BRACKETS -> ch.toString()
            OutputFontStyle.ARABIC_QUOTES -> ch.toString()
            OutputFontStyle.ARABIC_DOTS -> if (ch.isLetter()) "${ch}•" else ch.toString()
            OutputFontStyle.ARABIC_STARS -> if (ch.isLetter()) "${ch}★" else ch.toString()
            OutputFontStyle.ARABIC_LINES -> if (ch == ' ') " " else "${ch}\u0332"
            OutputFontStyle.ARABIC_LIGHT_TASHKEEL -> when {
                ch in setOf('ا', 'أ', 'إ', 'آ') -> ch.toString()
                ch in connectingArabicChars -> "${ch}\u064Eـ"
                else -> ch.toString()
            }
        }
    }

    private fun mapMathRange(
        ch: Char,
        upperStart: Int,
        lowerStart: Int,
        digitStart: Int?
    ): String {
        return when (ch) {
            in 'A'..'Z' -> String(Character.toChars(upperStart + (ch - 'A')))
            in 'a'..'z' -> String(Character.toChars(lowerStart + (ch - 'a')))
            in '0'..'9' -> if (digitStart != null) {
                String(Character.toChars(digitStart + (ch - '0')))
            } else {
                ch.toString()
            }
            else -> ch.toString()
        }
    }

    val quickArabicTashkeel: List<Pair<String, String>> = listOf(
        "َ" to "فتحة",
        "ُ" to "ضمة",
        "ِ" to "كسرة",
        "ْ" to "سكون",
        "ّ" to "شدة",
        "ً" to "تنوين فتح",
        "ٌ" to "تنوين ضم",
        "ٍ" to "تنوين كسر",
        "ـ" to "تطويل",
        "ٓ" to "مدة"
    )

    val proDecorSymbols: List<String> = listOf(
        "✦", "★", "☆", "❀", "✿", "🤍", "🖤", "✨", "⚡", "👑", "🔥", "💎",
        "꧁", "꧂", "『", "』", "「", "」", "《", "》", "«", "»",
        "❖", "❝", "❞", "➜", "➤", "♡", "♥", "♛", "♛", "☬", "彡", "ツ", "ッ"
    ).distinct()
}
