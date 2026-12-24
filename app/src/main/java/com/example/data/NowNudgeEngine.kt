package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.widget.Toast

enum class PersonalFieldKind(val labelEn: String, val labelAr: String) {
    NAME("Name", "الاسم"),
    EMAIL("Email", "البريد الإلكتروني"),
    PHONE("Phone", "رقم الهاتف"),
    ADDRESS("Address", "العنوان"),
    PASSPORT("Passport / ID", "رقم الجواز")
}

sealed interface NowNudgeSuggestion {
    data class PasteClip(val entry: ClipboardEntry) : NowNudgeSuggestion
    data class FillPersonal(
        val kind: PersonalFieldKind,
        val value: String,
        val displayValue: String = value
    ) : NowNudgeSuggestion
    data class OpenMaps(val query: String, val label: String) : NowNudgeSuggestion
    data class AddCalendarEvent(val title: String, val label: String) : NowNudgeSuggestion
    data class OpenUrl(val url: String, val label: String) : NowNudgeSuggestion
}

/**
 * 100% on-device contextual nudge detector.
 * Zero network calls, zero telemetry, zero extra permissions required.
 */
object NowNudgeEngine {

    private val urlRegex = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)
    private val mapsUrlRegex = Regex(
        """https?://(maps\.google\.[^\s]+|www\.google\.[^\s]+/maps[^\s]*|goo\.gl/maps[^\s]+|maps\.app\.goo\.gl[^\s]+)""",
        RegexOption.IGNORE_CASE
    )
    private val dateTimeRegex = Regex(
        """\b(tomorrow|today\s+at|next\s+(monday|tuesday|wednesday|thursday|friday|saturday|sunday)|\d{1,2}:\d{2}\s*(am|pm)?|\d{1,2}[/-]\d{1,2}([/-]\d{2,4})?)\b|(غداً|غدا|بكرا|اليوم\s+الساعة|موعد|الساعة\s*\d+)""",
        RegexOption.IGNORE_CASE
    )
    private val addressHintRegex = Regex(
        """\b(\d{1,5}\s+[A-Za-z]+\s+(st|street|ave|avenue|rd|road|blvd|boulevard|dr|drive|ln|lane)\b)|(شارع\s+\S+|العنوان\s*[:\-])""",
        RegexOption.IGNORE_CASE
    )

    fun detectPersonalField(info: EditorInfo?): PersonalFieldKind? {
        if (info == null) return null
        val inputType = info.inputType
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        when (inputClass) {
            InputType.TYPE_CLASS_PHONE -> return PersonalFieldKind.PHONE
            InputType.TYPE_CLASS_TEXT -> {
                when (variation) {
                    InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                    InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> return PersonalFieldKind.EMAIL
                    InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS -> return PersonalFieldKind.ADDRESS
                    InputType.TYPE_TEXT_VARIATION_PERSON_NAME -> return PersonalFieldKind.NAME
                }
            }
        }

        val hint = buildString {
            info.hintText?.let { append(it).append(' ') }
            info.label?.let { append(it).append(' ') }
            info.fieldName?.let { append(it) }
        }.lowercase()

        if (hint.isBlank()) return null

        return when {
            hint.contains("passport") || hint.contains("جواز") -> PersonalFieldKind.PASSPORT
            hint.contains("email") || hint.contains("e-mail") || hint.contains("بريد") || hint.contains("ايميل") || hint.contains("إيميل") -> PersonalFieldKind.EMAIL
            hint.contains("phone") || hint.contains("mobile") || hint.contains("tel") || hint.contains("هاتف") || hint.contains("جوال") || hint.contains("موبايل") -> PersonalFieldKind.PHONE
            hint.contains("address") || hint.contains("location") || hint.contains("عنوان") || hint.contains("الموقع") -> PersonalFieldKind.ADDRESS
            hint.contains("full name") || hint.contains("your name") || hint.contains("first name") || hint.contains("name") || hint.contains("الاسم") -> PersonalFieldKind.NAME
            else -> null
        }
    }

    fun personalNudgeForField(
        info: EditorInfo?,
        settings: KeyboardSettings
    ): NowNudgeSuggestion.FillPersonal? {
        if (!settings.nowNudgeEnabled) return null
        val kind = detectPersonalField(info) ?: return null
        val value = when (kind) {
            PersonalFieldKind.NAME -> settings.personalFullName
            PersonalFieldKind.EMAIL -> settings.personalEmail
            PersonalFieldKind.PHONE -> settings.personalPhone
            PersonalFieldKind.ADDRESS -> settings.personalAddress
            PersonalFieldKind.PASSPORT -> settings.personalPassport
        }.trim()

        if (value.isBlank()) return null

        val display = if (kind == PersonalFieldKind.PASSPORT && value.length > 4) {
            "••••${value.takeLast(4)}"
        } else {
            value
        }
        return NowNudgeSuggestion.FillPersonal(kind = kind, value = value, displayValue = display)
    }

    fun detectActionFromText(
        rawText: String,
        isArabic: Boolean
    ): NowNudgeSuggestion? {
        val text = rawText.trim()
        if (text.length < 4 || text.length > 500) return null

        val mapsMatch = mapsUrlRegex.find(text)?.value
        if (mapsMatch != null) {
            return NowNudgeSuggestion.OpenMaps(
                query = mapsMatch,
                label = if (isArabic) "خرائط" else "Maps"
            )
        }

        if (addressHintRegex.containsMatchIn(text)) {
            return NowNudgeSuggestion.OpenMaps(
                query = text.take(120),
                label = if (isArabic) "خرائط" else "Maps"
            )
        }

        if (dateTimeRegex.containsMatchIn(text)) {
            return NowNudgeSuggestion.AddCalendarEvent(
                title = text.lines().firstOrNull()?.take(80).orEmpty().ifBlank { text.take(80) },
                label = if (isArabic) "تقويم" else "Calendar"
            )
        }

        val urlMatch = urlRegex.find(text)?.value
        if (urlMatch != null) {
            return NowNudgeSuggestion.OpenUrl(
                url = urlMatch,
                label = if (isArabic) "فتح" else "Open"
            )
        }

        return null
    }

    fun executeAction(context: Context, nudge: NowNudgeSuggestion): Boolean {
        return runCatching {
            val intent = when (nudge) {
                is NowNudgeSuggestion.OpenMaps -> {
                    val uri = if (nudge.query.startsWith("http://", true) || nudge.query.startsWith("https://", true)) {
                        Uri.parse(nudge.query)
                    } else {
                        Uri.parse("geo:0,0?q=${Uri.encode(nudge.query)}")
                    }
                    Intent(Intent.ACTION_VIEW, uri)
                }
                is NowNudgeSuggestion.AddCalendarEvent -> {
                    Intent(Intent.ACTION_INSERT).apply {
                        data = CalendarContract.Events.CONTENT_URI
                        putExtra(CalendarContract.Events.TITLE, nudge.title)
                        putExtra(CalendarContract.Events.DESCRIPTION, nudge.title)
                    }
                }
                is NowNudgeSuggestion.OpenUrl -> {
                    Intent(Intent.ACTION_VIEW, Uri.parse(nudge.url))
                }
                else -> return false
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.onFailure {
            Toast.makeText(context, "لا يوجد تطبيق متاح لتنفيذ هذا الإجراء", Toast.LENGTH_SHORT).show()
        }.getOrDefault(false)
    }
}
