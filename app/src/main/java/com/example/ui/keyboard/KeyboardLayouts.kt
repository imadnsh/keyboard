package com.example.ui.keyboard

import com.example.data.KeyboardLanguage

data class KeySpec(
    val label: String,
    val output: String = label,
    val altLabel: String? = null,
    val altChars: List<String> = emptyList(),
    val weight: Float = 1f,
    val type: KeyType = KeyType.CHAR
)

enum class KeyType {
    CHAR,
    SHIFT,
    BACKSPACE,
    SYMBOLS,
    LANGUAGE,
    EMOJI,
    SPACE,
    ENTER,
    COMMA,
    PERIOD,
    SPACER
}

enum class KeyboardEnterAction {
    RETURN,
    GO,
    SEARCH,
    SEND,
    NEXT,
    PREVIOUS,
    DONE
}

object KeyboardLayouts {

    val numberRow = listOf(
        KeySpec("1", "1", altChars = listOf("١", "¹")),
        KeySpec("2", "2", altChars = listOf("٢", "²")),
        KeySpec("3", "3", altChars = listOf("٣", "³")),
        KeySpec("4", "4", altChars = listOf("٤", "¼")),
        KeySpec("5", "5", altChars = listOf("٥", "½")),
        KeySpec("6", "6", altChars = listOf("٦", "¾")),
        KeySpec("7", "7", altChars = listOf("٧")),
        KeySpec("8", "8", altChars = listOf("٨")),
        KeySpec("9", "9", altChars = listOf("٩")),
        KeySpec("0", "0", altChars = listOf("٠", "°"))
    )

    val arabicNumberRow = listOf(
        KeySpec("١", "١", altChars = listOf("1")),
        KeySpec("٢", "٢", altChars = listOf("2")),
        KeySpec("٣", "٣", altChars = listOf("3")),
        KeySpec("٤", "٤", altChars = listOf("4")),
        KeySpec("٥", "٥", altChars = listOf("5")),
        KeySpec("٦", "٦", altChars = listOf("6")),
        KeySpec("٧", "٧", altChars = listOf("7")),
        KeySpec("٨", "٨", altChars = listOf("8")),
        KeySpec("٩", "٩", altChars = listOf("9")),
        KeySpec("٠", "٠", altChars = listOf("0"))
    )

    fun numberRowFor(language: KeyboardLanguage): List<KeySpec> =
        if (language == KeyboardLanguage.ARABIC) arabicNumberRow else numberRow

    private val qwertyRow1 = listOf(
        KeySpec("Q", "q", null, listOf("1")),
        KeySpec("W", "w", null, listOf("2")),
        KeySpec("E", "e", null, listOf("3", "é", "è", "ê", "ë")),
        KeySpec("R", "r", null, listOf("4")),
        KeySpec("T", "t", null, listOf("5")),
        KeySpec("Y", "y", null, listOf("6")),
        KeySpec("U", "u", null, listOf("7", "ú", "ù", "û", "ü")),
        KeySpec("I", "i", null, listOf("8", "í", "ì", "î", "ï")),
        KeySpec("O", "o", null, listOf("9", "ó", "ò", "ô", "ö")),
        KeySpec("P", "p", null, listOf("0"))
    )

    private val qwertzRow1 = listOf(
        KeySpec("Q", "q", null, listOf("1")),
        KeySpec("W", "w", null, listOf("2")),
        KeySpec("E", "e", null, listOf("3", "é", "è", "ê")),
        KeySpec("R", "r", null, listOf("4")),
        KeySpec("T", "t", null, listOf("5")),
        KeySpec("Z", "z", null, listOf("6")),
        KeySpec("U", "u", null, listOf("7", "ü", "ú")),
        KeySpec("I", "i", null, listOf("8")),
        KeySpec("O", "o", null, listOf("9", "ö", "ó")),
        KeySpec("P", "p", null, listOf("0"))
    )

    private val azertyRow1 = listOf(
        KeySpec("A", "a", null, listOf("1", "à", "â")),
        KeySpec("Z", "z", null, listOf("2")),
        KeySpec("E", "e", null, listOf("3", "é", "è", "ê")),
        KeySpec("R", "r", null, listOf("4")),
        KeySpec("T", "t", null, listOf("5")),
        KeySpec("Y", "y", null, listOf("6")),
        KeySpec("U", "u", null, listOf("7", "ù", "û")),
        KeySpec("I", "i", null, listOf("8", "î")),
        KeySpec("O", "o", null, listOf("9", "ô")),
        KeySpec("P", "p", null, listOf("0"))
    )

    private val qwertyRow2 = listOf(
        KeySpec("A", "a", null, listOf("@", "á", "à", "â", "ä")),
        KeySpec("S", "s", null, listOf("#", "ß", "$")),
        KeySpec("D", "d", null, listOf("$")),
        KeySpec("F", "f", null, listOf("%")),
        KeySpec("G", "g", null, listOf("&")),
        KeySpec("H", "h", null, listOf("-")),
        KeySpec("J", "j", null, listOf("+")),
        KeySpec("K", "k", null, listOf("(")),
        KeySpec("L", "l", null, listOf(")"))
    )

    private val azertyRow2 = listOf(
        KeySpec("Q", "q", null, listOf("@")),
        KeySpec("S", "s", null, listOf("#")),
        KeySpec("D", "d", null, listOf("$")),
        KeySpec("F", "f", null, listOf("%")),
        KeySpec("G", "g", null, listOf("&")),
        KeySpec("H", "h", null, listOf("-")),
        KeySpec("J", "j", null, listOf("+")),
        KeySpec("K", "k", null, listOf("(")),
        KeySpec("L", "l", null, listOf(")")),
        KeySpec("M", "m", null, listOf("'"))
    )

    private val qwertyRow3 = listOf(
        KeySpec("SHIFT", "", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("Z", "z", null, listOf("*")),
        KeySpec("X", "x", null, listOf("\"")),
        KeySpec("C", "c", null, listOf("'", "ç")),
        KeySpec("V", "v", null, listOf(":")),
        KeySpec("B", "b", null, listOf(";")),
        KeySpec("N", "n", null, listOf("!", "ñ")),
        KeySpec("M", "m", null, listOf("?")),
        KeySpec("BACK", "", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val qwertzRow3 = listOf(
        KeySpec("SHIFT", "", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("Y", "y", null, listOf("*")),
        KeySpec("X", "x", null, listOf("\"")),
        KeySpec("C", "c", null, listOf("'")),
        KeySpec("V", "v", null, listOf(":")),
        KeySpec("B", "b", null, listOf(";")),
        KeySpec("N", "n", null, listOf("!")),
        KeySpec("M", "m", null, listOf("?")),
        KeySpec("BACK", "", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    private val azertyRow3 = listOf(
        KeySpec("SHIFT", "", weight = 1.45f, type = KeyType.SHIFT),
        KeySpec("W", "w", null, listOf("*")),
        KeySpec("X", "x", null, listOf("\"")),
        KeySpec("C", "c", null, listOf("'", "ç")),
        KeySpec("V", "v", null, listOf(":")),
        KeySpec("B", "b", null, listOf(";")),
        KeySpec("N", "n", null, listOf("!")),
        KeySpec("BACK", "", weight = 1.45f, type = KeyType.BACKSPACE)
    )

    // Samsung Arabic layout (11 / 11 / 10 + Backspace) matching Samsung Keyboard exact key order
    private val arabicRow1 = listOf(
        KeySpec("ض", "ض", null, listOf("َ")),
        KeySpec("ص", "ص", null, listOf("ً")),
        KeySpec("ث", "ث", null, listOf("ُ")),
        KeySpec("ق", "ق", null, listOf("ٌ")),
        KeySpec("ف", "ف", null, listOf("لإ")),
        KeySpec("غ", "غ", null, listOf("إ")),
        KeySpec("ع", "ع", null, listOf("‘")),
        KeySpec("ه", "ه", null, listOf("÷", "ة")),
        KeySpec("خ", "خ", null, listOf("×")),
        KeySpec("ح", "ح", null, listOf("؛")),
        KeySpec("ج", "ج", null, listOf("<", ">"))
    )

    private val arabicRow2 = listOf(
        KeySpec("ش", "ش", null, listOf("ِ")),
        KeySpec("س", "س", null, listOf("ٍ")),
        KeySpec("ي", "ي", null, listOf("]", "ئ")),
        KeySpec("ب", "ب", null, listOf("[")),
        KeySpec("ل", "ل", null, listOf("لا", "لأ", "لإ", "لآ")),
        KeySpec("ا", "ا", "أ", listOf("أ", "إ", "آ", "ٱ")),
        KeySpec("ت", "ت", null, listOf("ـ")),
        KeySpec("ن", "ن", null, listOf("،")),
        KeySpec("م", "م", null, listOf("/")),
        KeySpec("ك", "ك", null, listOf(":")),
        KeySpec("ط", "ط", null, listOf("\""))
    )

    private val arabicRow3 = listOf(
        KeySpec("ذ", "ذ", null, listOf("~")),
        KeySpec("ء", "ء", null, listOf("ْ")),
        KeySpec("ؤ", "ؤ", null, listOf("}")),
        KeySpec("ر", "ر", null, listOf("{")),
        KeySpec("ى", "ى", "ئ", listOf("ئ", "آ")),
        KeySpec("ة", "ة", null, listOf("'")),
        KeySpec("و", "و", null, listOf("،", ",")),
        KeySpec("ز", "ز", null, listOf(".")),
        KeySpec("ظ", "ظ", null, listOf("؟", "?")),
        KeySpec("د", "د", null, listOf(">", "<")),
        KeySpec("BACK", "", weight = 1.18f, type = KeyType.BACKSPACE)
    )

    private val arabicShiftRow1 = listOf(
        KeySpec("َ", "َ"),
        KeySpec("ً", "ً"),
        KeySpec("ُ", "ُ"),
        KeySpec("ٌ", "ٌ"),
        KeySpec("ِ", "ِ"),
        KeySpec("ٍ", "ٍ"),
        KeySpec("ْ", "ْ"),
        KeySpec("ّ", "ّ"),
        KeySpec("ـ", "ـ"),
        KeySpec("؛", "؛"),
        KeySpec("؟", "؟")
    )

    private val arabicShiftRow2 = listOf(
        KeySpec("أ", "أ"),
        KeySpec("إ", "إ"),
        KeySpec("آ", "آ"),
        KeySpec("لأ", "لأ"),
        KeySpec("لإ", "لإ"),
        KeySpec("لآ", "لآ"),
        KeySpec("لا", "لا"),
        KeySpec("ى", "ى"),
        KeySpec("ء", "ء"),
        KeySpec("ؤ", "ؤ"),
        KeySpec("ئ", "ئ")
    )

    val symbolsPage1 = listOf(
        listOf("+", "×", "÷", "=", "/", "_", "<", ">", "[", "]").map { KeySpec(it, it) },
        listOf("!", "@", "#", "$", "%", "^", "&", "*", "(", ")").map { KeySpec(it, it) },
        listOf(
            KeySpec("1/2", "", weight = 1.4f, type = KeyType.SYMBOLS),
            KeySpec("-", "-"),
            KeySpec("'", "'"),
            KeySpec("\"", "\""),
            KeySpec(":", ":"),
            KeySpec(";", ";", altChars = listOf("؛")),
            KeySpec(",", ",", altChars = listOf("،")),
            KeySpec("?", "?", altChars = listOf("؟")),
            KeySpec("BACK", "", weight = 1.4f, type = KeyType.BACKSPACE)
        )
    )

    private val arabicSymbolsPage1 = listOf(
        listOf("+", "×", "÷", "=", "/", "_", "<", ">", "[", "]").map { KeySpec(it, it) },
        listOf("!", "@", "#", "$", "%", "^", "&", "*", "(", ")").map { KeySpec(it, it) },
        listOf(
            KeySpec("1/2", "", weight = 1.4f, type = KeyType.SYMBOLS),
            KeySpec("-", "-"),
            KeySpec("'", "'"),
            KeySpec("\"", "\""),
            KeySpec(":", ":"),
            KeySpec("؛", "؛", altChars = listOf(";")),
            KeySpec("،", "،", altChars = listOf(",")),
            KeySpec("؟", "؟", altChars = listOf("?")),
            KeySpec("BACK", "", weight = 1.4f, type = KeyType.BACKSPACE)
        )
    )

    val symbolsPage2 = listOf(
        listOf("`", "~", "\\", "|", "{", "}", "€", "£", "¥", "₩").map { KeySpec(it, it) },
        listOf("°", "•", "○", "●", "□", "■", "♤", "♡", "◇", "♧").map { KeySpec(it, it) },
        listOf(
            KeySpec("2/2", "", weight = 1.4f, type = KeyType.SYMBOLS),
            KeySpec("☆", "☆"),
            KeySpec("▪", "▪"),
            KeySpec("¤", "¤"),
            KeySpec("«", "«"),
            KeySpec("»", "»"),
            KeySpec("¡", "¡"),
            KeySpec("¿", "¿"),
            KeySpec("BACK", "", weight = 1.4f, type = KeyType.BACKSPACE)
        )
    )

    fun symbolsPage(page: Int, language: KeyboardLanguage): List<List<KeySpec>> = when {
        page == 2 -> symbolsPage2
        language == KeyboardLanguage.ARABIC -> arabicSymbolsPage1
        else -> symbolsPage1
    }

    fun alphaRows(
        language: KeyboardLanguage,
        englishLayout: String,
        arabicShifted: Boolean
    ): List<List<KeySpec>> {
        return if (language == KeyboardLanguage.ARABIC) {
            if (arabicShifted) {
                listOf(arabicShiftRow1, arabicShiftRow2, arabicRow3)
            } else {
                listOf(arabicRow1, arabicRow2, arabicRow3)
            }
        } else {
            when (englishLayout) {
                "QWERTZ" -> listOf(qwertzRow1, qwertyRow2, qwertzRow3)
                "AZERTY" -> listOf(azertyRow1, azertyRow2, azertyRow3)
                else -> listOf(qwertyRow1, qwertyRow2, qwertyRow3)
            }
        }
    }

    fun bottomRow(
        language: KeyboardLanguage,
        isSymbols: Boolean,
        showLanguageSwitch: Boolean,
        customSymbols: String,
        isIosMode: Boolean = false
    ): List<KeySpec> {
        if (isIosMode) {
            val symbolsLabel = when {
                isSymbols -> "ABC"
                language == KeyboardLanguage.ARABIC -> "١٢٣"
                else -> "123"
            }
            val spaceLabel = if (language == KeyboardLanguage.ARABIC) "مسافة" else "space"
            val quickSymbols = if (language == KeyboardLanguage.ARABIC) {
                listOf(".", "،", "؟", "!", "؛", "\u064B", "\u064E", "\u064F", "\u0650", "\u0651", "\u0652")
            } else {
                customSymbols.toList().map { it.toString() }.ifEmpty { listOf(".", ",", "?", "!") }
            }
            val periodKey = if (language == KeyboardLanguage.ARABIC && !isSymbols) {
                KeySpec(
                    label = "\u25CC\u064B",
                    output = "\u064B",
                    altChars = quickSymbols,
                    weight = 0.95f,
                    type = KeyType.PERIOD
                )
            } else {
                KeySpec(
                    label = ".",
                    output = ".",
                    altChars = quickSymbols,
                    weight = 0.95f,
                    type = KeyType.PERIOD
                )
            }
            return buildList {
                add(KeySpec(symbolsLabel, "", weight = 1.25f, type = KeyType.SYMBOLS))
                add(KeySpec("EMOJI", "", weight = 1.0f, type = KeyType.EMOJI))
                if (showLanguageSwitch) {
                    add(KeySpec("GLOBE", "", weight = 0.95f, type = KeyType.LANGUAGE))
                }
                add(KeySpec(spaceLabel, " ", weight = if (showLanguageSwitch) 3.25f else 4.2f, type = KeyType.SPACE))
                add(periodKey)
                add(KeySpec("ENTER", "\n", weight = 1.35f, type = KeyType.ENTER))
            }
        }
        val quickSymbols = if (language == KeyboardLanguage.ARABIC) {
            listOf("؟", "!", ":", "؛", "،", "-", "/", "@")
        } else {
            customSymbols.toList().map { it.toString() }.ifEmpty { listOf(".", ",", "?", "!") }
        }
        val commaChar = if (language == KeyboardLanguage.ARABIC) "،" else ","
        val commaAlt = if (language == KeyboardLanguage.ARABIC) listOf(",") else emptyList()
        val periodChar = "."
        val periodAlt = if (language == KeyboardLanguage.ARABIC) "؟" else null
        val spaceLabel = language.displayName
        return buildList {
            add(KeySpec(if (isSymbols) "ABC" else "!#1", "", weight = 1.3f, type = KeyType.SYMBOLS))
            if (showLanguageSwitch) {
                add(KeySpec("GLOBE", "", weight = 1.0f, type = KeyType.LANGUAGE))
            }
            add(KeySpec(commaChar, commaChar, altChars = commaAlt, weight = 0.9f, type = KeyType.COMMA))
            add(KeySpec(spaceLabel, " ", weight = if (showLanguageSwitch) 3.8f else 4.8f, type = KeyType.SPACE))
            add(KeySpec(periodChar, periodChar, altLabel = periodAlt, altChars = quickSymbols, weight = 0.9f, type = KeyType.PERIOD))
            add(KeySpec("ENTER", "\n", weight = 1.45f, type = KeyType.ENTER))
        }
    }
}
