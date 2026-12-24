package com.example.ui.keyboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.data.IosEmojiFontManager
import com.example.ui.theme.EmojiVisualStyle

/**
 * Renders emojis and multi-emoji sticker combos using either the downloaded Apple iOS
 * emoji font (Emoji_under_25MB.ttf) when active, or native system glyphs instantly,
 * with includeFontPadding = false and unconstrained vertical bounds so the bottom edge
 * is never clipped.
 */
@Composable
fun EmojiGlyph(
    emoji: String,
    size: Dp = 24.dp,
    fallbackFontSize: TextUnit = 20.sp,
    emojiStyle: EmojiVisualStyle = EmojiVisualStyle.IOS_GLOSSY,
    fallbackTint: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    val iosFamily by IosEmojiFontManager.fontFamily.collectAsState()
    val useIosFont = iosFamily != null && emojiStyle == EmojiVisualStyle.IOS_GLOSSY
    val isCombo = emoji.length > 4
    val glyphSize = if (isCombo) {
        (fallbackFontSize.value * 0.72f).sp
    } else {
        (fallbackFontSize.value * 0.88f).sp
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minWidth = size, minHeight = size)
            .padding(vertical = 1.dp)
    ) {
        Text(
            text = emoji,
            style = TextStyle(
                fontSize = glyphSize,
                lineHeight = (glyphSize.value * 1.18f).sp,
                fontFamily = if (useIosFont) iosFamily else null,
                color = fallbackTint,
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            softWrap = false,
            maxLines = 1
        )
    }
}
