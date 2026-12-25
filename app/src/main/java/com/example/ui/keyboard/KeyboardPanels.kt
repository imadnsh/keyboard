package com.example.ui.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Subject
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.composed
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ai.AiUiState
import com.example.ai.SuggestedRepliesUiState
import com.example.ai.WritingAssistStyle
import com.example.data.ClipboardEntry
import com.example.data.ClipboardSyncManager
import com.example.data.CustomSticker
import com.example.data.EmojiCategory
import com.example.data.EmojiRepository
import com.example.data.KeyboardMode
import com.example.data.KeyboardThemeMode
import com.example.data.SavedSnippet
import com.example.data.ToolbarAction
import com.example.ime.DetectedChatMessage
import com.example.ui.theme.EmojiVisualStyle
import com.example.ui.theme.KeyboardPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

private fun Modifier.repeatBackspaceGesture(onBackspace: () -> Unit): Modifier = composed {
    val scope = rememberCoroutineScope()
    val currentOnBackspace by rememberUpdatedState(onBackspace)
    pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            currentOnBackspace()
            val job = scope.launch {
                delay(360L)
                var count = 0
                while (isActive) {
                    currentOnBackspace()
                    count++
                    delay(if (count > 10) 35L else 62L)
                }
            }
            try {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.changes.all { !it.pressed }) break
                }
            } finally {
                job.cancel()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmojiPickerPanel(
    palette: KeyboardPalette,
    theme: KeyboardThemeMode,
    emojiStyle: EmojiVisualStyle,
    selectedCategory: EmojiCategory,
    searchQuery: String,
    recentEmojis: List<String>,
    suggestStickers: Boolean,
    customStickers: List<CustomSticker> = emptyList(),
    onCategorySelected: (EmojiCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onEmojiClick: (String) -> Unit,
    onStickerClick: (CustomSticker) -> Unit = {},
    onAddStickerClick: () -> Unit = {},
    onDeleteSticker: (CustomSticker) -> Unit = {},
    onBackspace: () -> Unit,
    onCloseToAlpha: () -> Unit
) {
    var editStickersMode by remember { mutableStateOf(false) }
    val displayedEmojis = remember(selectedCategory, searchQuery, recentEmojis) {
        if (searchQuery.isNotBlank()) {
            EmojiRepository.search(searchQuery)
        } else {
            EmojiRepository.emojisForCategory(selectedCategory, recentEmojis)
        }
    }

    val themeVibes = remember(theme) { EmojiRepository.themeFeaturedEmojis(theme) }

    val categories = remember(suggestStickers) {
        EmojiCategory.entries.filter { suggestStickers || it != EmojiCategory.STICKERS }
    }

    val emojiCellShape: Shape = when (emojiStyle) {
        EmojiVisualStyle.GOOGLE_CRISP -> CircleShape
        EmojiVisualStyle.IOS_GLOSSY -> RoundedCornerShape(12.dp)
        EmojiVisualStyle.LIQUID_FROST -> RoundedCornerShape(14.dp)
        EmojiVisualStyle.NEON_GLOW -> RoundedCornerShape(8.dp)
        EmojiVisualStyle.SAMSUNG_VIVID -> RoundedCornerShape(10.dp)
    }

    val emojiCellBorder: BorderStroke? = when (emojiStyle) {
        EmojiVisualStyle.LIQUID_FROST -> BorderStroke(0.75.dp, palette.keyBorderColor.copy(alpha = 0.7f))
        EmojiVisualStyle.NEON_GLOW -> BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.55f))
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        // Search + Theme Style Badge + ABC bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.keyBackground,
                border = if (palette.keyBorderColor != Color.Transparent) {
                    BorderStroke(0.75.dp, palette.keyBorderColor)
                } else null,
                modifier = Modifier
                    .weight(1f)
                    .height(31.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search emojis",
                        tint = palette.keyHintText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = palette.keyText,
                            fontSize = 13.5.sp
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("emoji_search_input"),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search emojis (${palette.emojiBadgeLabel})",
                                    color = palette.keyHintText,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            inner()
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search",
                                tint = palette.keyHintText,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.modifierKeyBackground,
                modifier = Modifier
                    .height(31.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onCloseToAlpha)
                    .testTag("emoji_back_to_abc")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "إغلاق الإيموجي",
                        tint = palette.accentBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "ABC",
                        color = palette.keyText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Category tabs strip (right under Search bar to maximize emoji grid height)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat && searchQuery.isBlank()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) palette.accentBlue.copy(alpha = 0.22f) else Color.Transparent,
                    modifier = Modifier
                        .height(30.dp)
                        .clickable {
                            onSearchQueryChange("")
                            onCategorySelected(cat)
                        }
                        .testTag("emoji_cat_${cat.name.lowercase()}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        if (cat == EmojiCategory.KAOMOJI) {
                            Text(text = cat.icon, fontSize = 12.sp, color = palette.keyText)
                        } else {
                            EmojiGlyph(
                                emoji = cat.icon,
                                size = 19.dp,
                                fallbackFontSize = 16.sp,
                                emojiStyle = emojiStyle
                            )
                        }
                        if (isSelected) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = cat.label,
                                color = palette.accentBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 8-column Emoji Grid or Samsung-style 4-column My Stickers Grid with floating Backspace button!
        val emojiGridState = rememberLazyGridState()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        ) {
            if (searchQuery.isBlank() && selectedCategory == EmojiCategory.MY_STICKERS) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (editStickersMode && customStickers.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "اضغط × لحذف أي ملصق",
                                color = palette.keyHintText,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "تم",
                                color = palette.accentBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { editStickersMode = false }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 58.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("my_stickers_grid")
                    ) {
                        // Big circular + button (top-left, matching Samsung Keyboard!)
                        item(key = "add_sticker_tile") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .height(74.dp)
                                    .clickable {
                                        editStickersMode = false
                                        onAddStickerClick()
                                    }
                                    .testTag("add_custom_sticker_button")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.modifierKeyBackground,
                                    border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.35f)),
                                    modifier = Modifier.size(62.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "إضافة ملصق جديد",
                                            tint = palette.accentBlue,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (customStickers.isEmpty()) {
                            item(
                                key = "stickers_empty_hint",
                                span = { androidx.compose.foundation.lazy.grid.GridItemSpan(3) }
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .height(74.dp)
                                        .padding(horizontal = 6.dp)
                                        .clickable { onAddStickerClick() }
                                ) {
                                    Text(
                                        text = "أضف ملصقاتك من المعرض",
                                        color = palette.keyText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "قص خلفية تلقائي مثل سامسونج أو مشاركة مباشرة",
                                        color = palette.keyHintText,
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else {
                            items(
                                items = customStickers,
                                key = { "stk_${it.id}" },
                                contentType = { "custom_sticker" }
                            ) { sticker ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(74.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .combinedClickable(
                                            onClick = {
                                                if (editStickersMode) {
                                                    onDeleteSticker(sticker)
                                                } else {
                                                    onStickerClick(sticker)
                                                }
                                            },
                                            onLongClick = { editStickersMode = !editStickersMode }
                                        )
                                ) {
                                    AsyncImage(
                                        model = File(sticker.filePath),
                                        contentDescription = "ملصق",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                    )
                                    if (editStickersMode) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFFDC2626),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(2.dp)
                                                .size(20.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "حذف الملصق",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val columns = when {
                    searchQuery.isBlank() && selectedCategory == EmojiCategory.KAOMOJI -> 3
                    searchQuery.isBlank() && selectedCategory == EmojiCategory.STICKERS -> 4
                    else -> 8
                }
                LazyVerticalGrid(
                    state = emojiGridState,
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(start = 6.dp, end = 10.dp, top = 2.dp, bottom = 54.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("emoji_grid")
                ) {
                    if (searchQuery.isBlank() && selectedCategory == EmojiCategory.RECENT) {
                        item(
                            key = "theme_vibes_strip",
                            span = { androidx.compose.foundation.lazy.grid.GridItemSpan(columns) }
                        ) {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.accentBlue.copy(alpha = 0.2f),
                                        modifier = Modifier.padding(end = 2.dp)
                                    ) {
                                        Text(
                                            text = palette.emojiBadgeLabel,
                                            color = palette.accentBlue,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                items(themeVibes) { vibeEmoji ->
                                    Surface(
                                        shape = emojiCellShape,
                                        color = palette.emojiTileBg,
                                        border = emojiCellBorder,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clickable { onEmojiClick(vibeEmoji) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            EmojiGlyph(
                                                emoji = vibeEmoji,
                                                size = 18.dp,
                                                fallbackFontSize = 15.sp,
                                                emojiStyle = emojiStyle
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(
                        items = displayedEmojis,
                        key = { "${it.category.name}_${it.char}" },
                        contentType = { it.category }
                    ) { item ->
                        val useTileBg = emojiStyle != EmojiVisualStyle.SAMSUNG_VIVID || columns < 8
                        Surface(
                            shape = emojiCellShape,
                            color = if (useTileBg) palette.emojiTileBg else Color.Transparent,
                            border = if (useTileBg) emojiCellBorder else null,
                            modifier = Modifier
                                .height(if (columns < 8) 48.dp else 44.dp)
                                .clip(emojiCellShape)
                                .clickable { onEmojiClick(item.char) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (item.category == EmojiCategory.KAOMOJI) {
                                    Text(
                                        text = item.char,
                                        color = palette.keyText,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                } else {
                                    EmojiGlyph(
                                        emoji = item.char,
                                        size = if (columns == 4) 30.dp else 28.dp,
                                        fallbackFontSize = if (columns == 4) 21.sp else 24.sp,
                                        emojiStyle = emojiStyle
                                    )
                                }
                            }
                        }
                    }
                }
                val totalE = emojiGridState.layoutInfo.totalItemsCount
                val visibleE = emojiGridState.layoutInfo.visibleItemsInfo.size
                if (totalE > visibleE && totalE > 0) {
                    val frac = (emojiGridState.firstVisibleItemIndex.toFloat() / (totalE - visibleE).coerceAtLeast(1)).coerceIn(0f, 1f)
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .padding(top = 6.dp, bottom = 58.dp, end = 2.dp)
                            .width(3.dp)
                    ) {
                        val corner = CornerRadius(size.width / 2f, size.width / 2f)
                        drawRoundRect(color = palette.dividerColor.copy(alpha = 0.25f), cornerRadius = corner)
                        val thumbH = (size.height * (visibleE.toFloat() / totalE.toFloat()).coerceIn(0.18f, 0.65f))
                        val thumbY = (size.height - thumbH) * frac
                        drawRoundRect(
                            color = palette.accentBlue.copy(alpha = 0.72f),
                            topLeft = Offset(0f, thumbY),
                            size = Size(size.width, thumbH),
                            cornerRadius = corner
                        )
                    }
                }
            }

            // Floating circular Backspace button with tap + hold-to-repeat
            Surface(
                shape = CircleShape,
                color = palette.keyPressedBackground.copy(alpha = 0.92f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, palette.dividerColor),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = 10.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .repeatBackspaceGesture(onBackspace)
                    .testTag("emoji_floating_backspace")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Delete emoji or character",
                        tint = palette.keyText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private data class OverflowToolItem(
    val icon: ImageVector,
    val label: String,
    val subtitle: String? = null,
    val isActive: Boolean = false,
    val isDangerActive: Boolean = false,
    val outlined: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun OverflowMenuPanel(
    palette: KeyboardPalette,
    currentMode: KeyboardMode,
    isAutoPilotActive: Boolean = false,
    isCrazyAutoPilot: Boolean = false,
    onActionClick: (ToolbarAction) -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenThemes: () -> Unit,
    onCustomizeClick: () -> Unit,
    onClose: () -> Unit
) {
    val modeShort = currentMode.displayName.substringBefore(" ")
    // Fixed 3x4 grid so every control stays in a predictable, tidy slot with zero crowding
    val rows: List<List<OverflowToolItem>> = listOf(
        listOf(
            OverflowToolItem(
                icon = Icons.Default.FlightTakeoff,
                label = "Auto Pilot",
                subtitle = if (isAutoPilotActive && !isCrazyAutoPilot) "ON" else null,
                isActive = isAutoPilotActive && !isCrazyAutoPilot,
                onClick = { onActionClick(ToolbarAction.AUTO_PILOT) }
            ),
            OverflowToolItem(
                icon = Icons.Default.LocalFireDepartment,
                label = "Crazy Pilot",
                subtitle = if (isCrazyAutoPilot) "🔥" else null,
                isActive = isCrazyAutoPilot,
                isDangerActive = isCrazyAutoPilot,
                onClick = { onActionClick(ToolbarAction.CRAZY_AUTO_PILOT) }
            ),
            OverflowToolItem(
                icon = Icons.Default.Draw,
                label = "Handwriting",
                onClick = { onActionClick(ToolbarAction.HANDWRITING) }
            ),
            OverflowToolItem(
                icon = Icons.Default.VpnKey,
                label = "Quick Fill",
                onClick = { onActionClick(ToolbarAction.PASS_SNIPPETS) }
            )
        ),
        listOf(
            OverflowToolItem(
                icon = Icons.Default.TextFields,
                label = "Text Edit",
                onClick = { onActionClick(ToolbarAction.TEXT_EDIT) }
            ),
            OverflowToolItem(
                icon = Icons.Default.Dialpad,
                label = "Number Pad",
                onClick = { onActionClick(ToolbarAction.NUMBER_PAD) }
            ),
            OverflowToolItem(
                icon = Icons.Default.FontDownload,
                label = "Fonts",
                onClick = { onActionClick(ToolbarAction.FONTS) }
            ),
            OverflowToolItem(
                icon = Icons.Default.AspectRatio,
                label = "Resize",
                onClick = { onActionClick(ToolbarAction.RESIZE) }
            )
        ),
        listOf(
            OverflowToolItem(
                icon = Icons.Default.PhoneAndroid,
                label = "One-hand",
                isActive = currentMode == KeyboardMode.ONE_HANDED,
                onClick = { onActionClick(ToolbarAction.ONE_HANDED) }
            ),
            OverflowToolItem(
                icon = Icons.Default.Layers,
                label = "Mode",
                subtitle = modeShort,
                onClick = { onActionClick(ToolbarAction.MODE) }
            ),
            OverflowToolItem(
                icon = Icons.Default.Palette,
                label = "Themes",
                onClick = onOpenThemes
            ),
            OverflowToolItem(
                icon = Icons.Default.Add,
                label = "Customize",
                outlined = true,
                onClick = onCustomizeClick
            )
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Tools",
                    color = palette.keyText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = modeShort,
                    color = palette.keyHintText,
                    fontSize = 11.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("overflow_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Keyboard settings",
                        tint = palette.toolbarIconTint,
                        modifier = Modifier.size(21.dp)
                    )
                }
                TextButton(onClick = onClose) {
                    Text("Back", color = palette.accentBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        HorizontalDivider(
            color = palette.dividerColor.copy(alpha = 0.5f),
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { item ->
                        OverflowGridButton(
                            palette = palette,
                            item = item,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverflowGridButton(
    palette: KeyboardPalette,
    item: OverflowToolItem,
    modifier: Modifier = Modifier
) {
    val activeTint = if (item.isDangerActive) Color(0xFFEF4444) else palette.accentBlue
    val circleColor = when {
        item.outlined -> Color.Transparent
        item.isActive -> activeTint.copy(alpha = 0.22f)
        else -> palette.toolbarIconBg
    }
    val borderStroke = when {
        item.isActive -> BorderStroke(1.25.dp, activeTint)
        item.outlined -> BorderStroke(1.25.dp, palette.keyHintText.copy(alpha = 0.7f))
        else -> null
    }
    val iconTint = if (item.isActive) activeTint else palette.toolbarIconTint

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = item.onClick)
            .padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = circleColor,
            border = borderStroke,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = item.label,
            color = if (item.isActive) activeTint else palette.keyText,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = if (item.isActive) FontWeight.SemiBold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!item.subtitle.isNullOrBlank()) {
            Text(
                text = item.subtitle,
                color = palette.keyHintText,
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WritingAssistPanel(
    palette: KeyboardPalette,
    sourceText: String,
    aiState: AiUiState,
    activePersona: String = "Neon",
    isCrazyAutoPilot: Boolean = false,
    suggestedRepliesState: SuggestedRepliesUiState = SuggestedRepliesUiState.Idle,
    latestCopiedText: String = "",
    detectedMessages: List<DetectedChatMessage> = emptyList(),
    detectedAppLabel: String = "",
    detectedChatTitle: String = "",
    detectedScreenSummary: String = "",
    detectedScreenSnippets: List<String> = emptyList(),
    chatReaderConnected: Boolean = false,
    onRefreshScreen: () -> Unit = {},
    onEnableChatReader: () -> Unit = {},
    onSelectPersona: (String) -> Unit = {},
    onToggleCrazyAutoPilot: () -> Unit = {},
    onRunAutoPilot: () -> Unit = {},
    onRunStyle: (WritingAssistStyle) -> Unit,
    onRunCustomPrompt: (String, WritingAssistStyle) -> Unit,
    onRunSuggestedReplies: (String) -> Unit = {},
    onInsertSuggestedReply: (String) -> Unit = {},
    onOpenTranslate: () -> Unit = {},
    onResetState: () -> Unit = {},
    onApplyResult: (String) -> Unit,
    onClose: () -> Unit
) {
    var showToneSubmenu by remember { mutableStateOf(false) }
    var showComposerInput by remember { mutableStateOf(false) }
    var showRepliesSubmenu by remember { mutableStateOf(false) }
    var composerPrompt by remember { mutableStateOf("") }
    val latestDetectedReplyTarget = remember(detectedMessages, detectedScreenSnippets, latestCopiedText, sourceText) {
        detectedMessages.lastOrNull { !it.isOutgoing }?.text
            ?: detectedMessages.lastOrNull()?.text
            ?: detectedScreenSnippets.firstOrNull { it.length >= 4 }
            ?: latestCopiedText.ifBlank { sourceText }
    }
    var incomingReplyMessage by remember(latestDetectedReplyTarget) {
        mutableStateOf(latestDetectedReplyTarget)
    }
    var lastSelectedStyle by remember { mutableStateOf(WritingAssistStyle.FIX_GRAMMAR) }

    val glassBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF4F8E9B),
            Color(0xFF6880A6),
            Color(0xFF8170A8)
        )
    )
    val pillColor = Color(0x45111827)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(glassBrush)
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar with keyboard return icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Back to keyboard",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    VerticalDivider(
                        color = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.height(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Writing assist",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                if (showToneSubmenu || showComposerInput || showRepliesSubmenu || aiState != AiUiState.Idle || suggestedRepliesState != SuggestedRepliesUiState.Idle) {
                    TextButton(
                        onClick = {
                            showToneSubmenu = false
                            showComposerInput = false
                            showRepliesSubmenu = false
                            onResetState()
                        }
                    ) {
                        Text("All tools", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            // AI Persona & Auto Pilot Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val isNeon = activePersona == "Neon"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isNeon) Color(0xFF06B6D4).copy(alpha = 0.35f) else pillColor,
                    border = BorderStroke(1.dp, if (isNeon) Color(0xFF06B6D4) else Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectPersona("Neon") }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(text = "⚡ Neon", color = Color.White, fontSize = 11.sp, fontWeight = if (isNeon) FontWeight.Bold else FontWeight.Normal)
                    }
                }

                val isHelium = activePersona == "Helium"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isHelium) Color(0xFFA855F7).copy(alpha = 0.35f) else pillColor,
                    border = BorderStroke(1.dp, if (isHelium) Color(0xFFA855F7) else Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectPersona("Helium") }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(text = "🚀 Helium", color = Color.White, fontSize = 11.sp, fontWeight = if (isHelium) FontWeight.Bold else FontWeight.Normal)
                    }
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onRunAutoPilot)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.FlightTakeoff, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(text = "Auto Pilot", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCrazyAutoPilot) Color(0xFFEF4444).copy(alpha = 0.4f) else pillColor,
                    border = BorderStroke(1.dp, if (isCrazyAutoPilot) Color(0xFFEF4444) else Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onToggleCrazyAutoPilot)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = if (isCrazyAutoPilot) Color(0xFFFF5722) else Color.White, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(text = "Crazy", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Screen Context Awareness Strip (shows active app/chat/snippet or quick enable CTA)
            val screenChipText = when {
                !chatReaderConnected -> "تفعيل قراءة الشاشة لفهم السياق والردود الذكية"
                detectedChatTitle.isNotBlank() && detectedAppLabel.isNotBlank() -> "$detectedAppLabel • $detectedChatTitle"
                detectedMessages.isNotEmpty() -> {
                    val last = detectedMessages.lastOrNull { !it.isOutgoing }?.text ?: detectedMessages.last().text
                    val appPrefix = if (detectedAppLabel.isNotBlank()) "$detectedAppLabel: " else ""
                    "$appPrefix\"${last.take(44)}\""
                }
                detectedScreenSnippets.isNotEmpty() -> {
                    val appPrefix = if (detectedAppLabel.isNotBlank()) "$detectedAppLabel: " else "على الشاشة: "
                    "$appPrefix${detectedScreenSnippets.first().take(46)}"
                }
                detectedAppLabel.isNotBlank() -> "يقرأ من $detectedAppLabel"
                else -> "قارئ الشاشة جاهز — افتح أي محادثة أو صفحة"
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (chatReaderConnected) Color(0x3310B981) else Color(0x33F59E0B),
                border = BorderStroke(
                    0.75.dp,
                    if (chatReaderConnected) Color(0xFF10B981).copy(alpha = 0.55f) else Color(0xFFFBBF24).copy(alpha = 0.65f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        if (chatReaderConnected) onRefreshScreen() else onEnableChatReader()
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (chatReaderConnected) Color(0xFF34D399) else Color(0xFFFBBF24))
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = screenChipText,
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (chatReaderConnected) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "تحديث قراءة الشاشة",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Text(
                            text = "تفعيل",
                            color = Color(0xFFFDE68A),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            when {
                // Result / Streaming View
                aiState !is AiUiState.Idle -> {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = pillColor,
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(14.dp)) {
                            when (aiState) {
                                is AiUiState.Loading -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text("Generating with $activePersona...", color = Color.White, fontSize = 14.sp)
                                }
                                is AiUiState.Streaming -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    item { Text(aiState.text, color = Color.White, fontSize = 14.sp) }
                                }
                                is AiUiState.Success -> Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    LazyColumn(modifier = Modifier.weight(1f)) {
                                        item { Text(aiState.text, color = Color.White, fontSize = 14.sp) }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Button(
                                            onClick = { onApplyResult(aiState.text) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0F172A))
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (sourceText.isNotBlank()) "Replace text" else "Insert text",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                                is AiUiState.Error -> Column(
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(aiState.message, color = Color(0xFFFECACA), fontSize = 13.sp)
                                    OutlinedButton(
                                        onClick = {
                                            if (lastSelectedStyle == WritingAssistStyle.COMPOSER && composerPrompt.isNotBlank()) {
                                                onRunCustomPrompt(composerPrompt, WritingAssistStyle.COMPOSER)
                                            } else {
                                                onRunStyle(lastSelectedStyle)
                                            }
                                        },
                                        border = BorderStroke(1.dp, Color.White),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Retry", color = Color.White)
                                    }
                                }
                                AiUiState.Idle -> Unit
                            }
                        }
                    }
                }

                // Suggested Replies sub-view
                showRepliesSubmenu -> {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = pillColor,
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val quickTargets = remember(detectedMessages, detectedScreenSnippets) {
                                val msgs = detectedMessages.asReversed().map { it.text }
                                (msgs + detectedScreenSnippets)
                                    .map { it.trim() }
                                    .filter { it.length >= 2 }
                                    .distinct()
                                    .take(6)
                            }
                            if (quickTargets.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(quickTargets) { snippet ->
                                        val selected = incomingReplyMessage == snippet
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f),
                                            border = BorderStroke(
                                                0.75.dp,
                                                if (selected) Color.White else Color.White.copy(alpha = 0.3f)
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    incomingReplyMessage = snippet
                                                    onRunSuggestedReplies(snippet)
                                                }
                                        ) {
                                            Text(
                                                text = snippet.take(30) + if (snippet.length > 30) "…" else "",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = incomingReplyMessage,
                                    onValueChange = { incomingReplyMessage = it },
                                    singleLine = true,
                                    placeholder = { Text("Tap a screen message above or paste...", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = Color.White,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    enabled = (incomingReplyMessage.isNotBlank() || detectedScreenSummary.isNotBlank()) &&
                                        suggestedRepliesState !is SuggestedRepliesUiState.Loading,
                                    onClick = {
                                        val effective = incomingReplyMessage.ifBlank {
                                            detectedScreenSnippets.firstOrNull().orEmpty()
                                        }
                                        if (effective.isNotBlank()) {
                                            incomingReplyMessage = effective
                                            onRunSuggestedReplies(effective)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0F172A)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text("Suggest", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            when (suggestedRepliesState) {
                                is SuggestedRepliesUiState.Loading -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Thinking of replies...", color = Color.White, fontSize = 13.sp)
                                }
                                is SuggestedRepliesUiState.Success -> LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(suggestedRepliesState.replies) { reply ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color.White.copy(alpha = 0.16f),
                                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    onInsertSuggestedReply(reply)
                                                    onClose()
                                                }
                                        ) {
                                            Text(
                                                text = reply,
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                                is SuggestedRepliesUiState.Error -> Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(suggestedRepliesState.message, color = Color(0xFFFECACA), fontSize = 12.sp)
                                }
                                SuggestedRepliesUiState.Idle -> Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Tap Suggest to get 3 quick replies in English or Arabic.",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Composer prompt sub-view with quick suggestion chips
                showComposerInput -> {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = pillColor,
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Compose from a snippet or idea:", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val hasScreen = detectedMessages.isNotEmpty() || detectedScreenSnippets.isNotEmpty()
                                val quickIdeas = buildList {
                                    if (hasScreen) {
                                        add("لخّص الموجود بالشاشة")
                                        add("رد ذكي على آخر رسالة")
                                        add("اكتب تعليقاً مناسباً على المحتوى")
                                    }
                                    add("Polite follow-up")
                                    add("Thank you note")
                                    add("تحية لطيفة بالعربية")
                                    add("Reschedule meeting")
                                }
                                items(quickIdeas) { idea ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.16f),
                                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.3f)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                composerPrompt = idea
                                                if (idea == "لخّص الموجود بالشاشة" || idea == "رد ذكي على آخر رسالة") {
                                                    lastSelectedStyle = WritingAssistStyle.COMPOSER
                                                    onRunCustomPrompt(idea, WritingAssistStyle.COMPOSER)
                                                }
                                            }
                                    ) {
                                        Text(
                                            text = idea,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = composerPrompt,
                                onValueChange = { composerPrompt = it },
                                singleLine = true,
                                placeholder = { Text("e.g. Tell Alex I'll be 10 mins late", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                enabled = composerPrompt.isNotBlank(),
                                onClick = {
                                    lastSelectedStyle = WritingAssistStyle.COMPOSER
                                    onRunCustomPrompt(composerPrompt, WritingAssistStyle.COMPOSER)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0F172A)),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Compose", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Tone / Writing style sub-view (5 styles, scrollable)
                showToneSubmenu -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text("Choose writing style:", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(
                                listOf(
                                    WritingAssistStyle.PROFESSIONAL,
                                    WritingAssistStyle.CASUAL,
                                    WritingAssistStyle.POLITE,
                                    WritingAssistStyle.CONCISE,
                                    WritingAssistStyle.EMOJIFY
                                )
                            ) { tone ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = pillColor,
                                    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clickable {
                                            lastSelectedStyle = tone
                                            onRunStyle(tone)
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 16.dp)) {
                                        Text(tone.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }

                // Main Samsung 3-tier Writing Assist Grid covering all 7 AI capabilities
                else -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Tier 1: Spelling & grammar | Writing style | Summarise
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = pillColor,
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1.25f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AssistGridCell(
                                    icon = Icons.Default.Spellcheck,
                                    label = "Spelling &\ngrammar",
                                    onClick = {
                                        lastSelectedStyle = WritingAssistStyle.FIX_GRAMMAR
                                        onRunStyle(WritingAssistStyle.FIX_GRAMMAR)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(color = Color.White.copy(alpha = 0.25f), modifier = Modifier.height(48.dp))
                                AssistGridCell(
                                    icon = Icons.Default.EditNote,
                                    label = "Writing\nstyle",
                                    onClick = { showToneSubmenu = true },
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(color = Color.White.copy(alpha = 0.25f), modifier = Modifier.height(48.dp))
                                AssistGridCell(
                                    icon = Icons.Default.Subject,
                                    label = "Summarise",
                                    onClick = {
                                        lastSelectedStyle = WritingAssistStyle.SUMMARISE
                                        onRunStyle(WritingAssistStyle.SUMMARISE)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Tier 2: Bullet point | Table
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = pillColor,
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.85f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AssistHorizontalCell(
                                    icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                                    label = "Bullet point",
                                    onClick = {
                                        lastSelectedStyle = WritingAssistStyle.BULLET_POINT
                                        onRunStyle(WritingAssistStyle.BULLET_POINT)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(color = Color.White.copy(alpha = 0.25f), modifier = Modifier.height(28.dp))
                                AssistHorizontalCell(
                                    icon = Icons.Default.TableChart,
                                    label = "Table",
                                    onClick = {
                                        lastSelectedStyle = WritingAssistStyle.TABLE
                                        onRunStyle(WritingAssistStyle.TABLE)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Tier 3: Composer | Translate | Smart replies
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = pillColor,
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.95f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AssistGridCell(
                                    icon = Icons.Default.AutoAwesome,
                                    label = "Composer",
                                    onClick = { showComposerInput = true },
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(color = Color.White.copy(alpha = 0.25f), modifier = Modifier.height(34.dp))
                                AssistGridCell(
                                    icon = Icons.Default.Translate,
                                    label = "Translate",
                                    onClick = onOpenTranslate,
                                    modifier = Modifier.weight(1f)
                                )
                                VerticalDivider(color = Color.White.copy(alpha = 0.25f), modifier = Modifier.height(34.dp))
                                AssistGridCell(
                                    icon = Icons.AutoMirrored.Filled.Reply,
                                    label = "Replies",
                                    onClick = { showRepliesSubmenu = true },
                                    modifier = Modifier.weight(1f)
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
private fun AssistGridCell(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AssistHorizontalCell(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TextEditPanel(
    palette: KeyboardPalette,
    onMoveCursor: (Int) -> Unit,
    onSelectAll: () -> Unit,
    onJumpStart: () -> Unit,
    onJumpEnd: () -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Text editing", color = palette.keyText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            TextButton(onClick = onClose) {
                Text("Keyboard", color = palette.accentBlue, fontSize = 13.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onJumpStart,
                colors = ButtonDefaults.buttonColors(containerColor = palette.keyBackground, contentColor = palette.keyText),
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Icon(Icons.Default.FirstPage, contentDescription = "Start")
                Spacer(Modifier.width(4.dp))
                Text("Start", fontSize = 13.sp)
            }
            Button(
                onClick = onSelectAll,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue, contentColor = Color.White),
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Icon(Icons.Default.SelectAll, contentDescription = "Select all")
                Spacer(Modifier.width(4.dp))
                Text("Select All", fontSize = 13.sp)
            }
            Button(
                onClick = onJumpEnd,
                colors = ButtonDefaults.buttonColors(containerColor = palette.keyBackground, contentColor = palette.keyText),
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Text("End", fontSize = 13.sp)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.LastPage, contentDescription = "End")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onMoveCursor(-1) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.keyBackground, contentColor = palette.keyText),
                modifier = Modifier.weight(1f).height(64.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Cursor Left", modifier = Modifier.size(28.dp))
            }
            Surface(
                shape = CircleShape,
                color = palette.modifierKeyBackground,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(CircleShape)
                    .repeatBackspaceGesture(onBackspace)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Delete",
                        tint = palette.keyText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Button(
                onClick = { onMoveCursor(1) },
                colors = ButtonDefaults.buttonColors(containerColor = palette.keyBackground, contentColor = palette.keyText),
                modifier = Modifier.weight(1f).height(64.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Cursor Right", modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
fun NumberPadPanel(
    palette: KeyboardPalette,
    onCommit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3", "+"),
        listOf("4", "5", "6", "-"),
        listOf("7", "8", "9", "*"),
        listOf(".", "0", "/", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Number & Math Pad", color = palette.keyText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row {
                IconButton(onClick = onBackspace) {
                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = palette.keyText)
                }
                TextButton(onClick = onClose) {
                    Text("ABC", color = palette.accentBlue, fontWeight = FontWeight.Bold)
                }
            }
        }

        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                row.forEach { key ->
                    val isOp = key in listOf("+", "-", "*", "/", "=")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isOp) palette.modifierKeyBackground else palette.keyBackground,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onCommit(key) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = key,
                                color = if (isOp) palette.accentBlue else palette.keyText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TranslationPanel(
    palette: KeyboardPalette,
    composerText: String,
    detectedScreenText: String = "",
    detectedAppLabel: String = "",
    sourceLang: String,
    targetLang: String,
    aiState: AiUiState,
    onLanguagesChange: (String, String) -> Unit,
    onTranslate: (String, String, String) -> Unit,
    onInsertResult: (String) -> Unit,
    onClose: () -> Unit
) {
    val languages = listOf("Auto", "English", "العربية", "French", "Spanish", "German", "Turkish")
    var inputText by remember(composerText) { mutableStateOf(composerText) }
    val resultScroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Header with close/slide-down button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Translate, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("الترجمة الفورية", color = palette.keyText, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.modifierKeyBackground,
                modifier = Modifier
                    .height(26.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onClose)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "إغلاق الترجمة",
                        tint = palette.accentBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text("Keyboard", color = palette.keyText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Language selector strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = palette.keyBackground,
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .clickable {
                        val nextIdx = (languages.indexOf(sourceLang) + 1) % languages.size
                        onLanguagesChange(languages[nextIdx], targetLang)
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(sourceLang, color = palette.keyText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
            Surface(
                shape = CircleShape,
                color = palette.modifierKeyBackground,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable {
                        val newSource = if (targetLang == "Auto") "English" else targetLang
                        val newTarget = if (sourceLang == "Auto") "English" else sourceLang
                        onLanguagesChange(newSource, newTarget)
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = "Swap languages", tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                }
            }
            val targetChoices = languages.filter { it != "Auto" }
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = palette.keyBackground,
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .clickable {
                        val nextIdx = (targetChoices.indexOf(targetLang) + 1) % targetChoices.size
                        onLanguagesChange(sourceLang, targetChoices[nextIdx])
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(targetLang, color = palette.accentBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // One-tap screen text translation pill when user hasn't typed yet
        if (detectedScreenText.isNotBlank() && composerText.isBlank()) {
            val labelPrefix = if (detectedAppLabel.isNotBlank()) "ترجمة من $detectedAppLabel: " else "ترجمة نص الشاشة: "
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.accentBlue.copy(alpha = 0.14f),
                border = BorderStroke(0.75.dp, palette.accentBlue.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        inputText = detectedScreenText
                        onTranslate(detectedScreenText, sourceLang, targetLang)
                    }
            ) {
                Text(
                    text = "$labelPrefix${detectedScreenText.take(52)}",
                    color = palette.accentBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Compact Rounded Pill Input + Go Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.keyBackground,
                border = BorderStroke(1.dp, palette.dividerColor.copy(alpha = 0.7f)),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp)
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = palette.keyText,
                            fontSize = 13.sp
                        ),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (inputText.isEmpty()) {
                                Text("اكتب النص للترجمة...", color = palette.keyHintText, fontSize = 12.sp)
                            }
                            inner()
                        }
                    )
                    if (inputText.isNotEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable { inputText = "" }
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "مسح", tint = palette.keyHintText, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
            Button(
                onClick = { onTranslate(inputText, sourceLang, targetLang) },
                enabled = inputText.isNotBlank() && aiState !is AiUiState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("Go", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Spacious Fixed-Weight Result Card with internal scroll + scrollbar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.keyBackground,
            border = BorderStroke(0.75.dp, palette.dividerColor.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                when (aiState) {
                    is AiUiState.Idle -> Text(
                        text = "اضغط على أي لغة للتبديل ثم اضغط Go للترجمة الفورية.",
                        color = palette.keyHintText,
                        fontSize = 12.sp
                    )
                    is AiUiState.Loading -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        CircularProgressIndicator(color = palette.accentBlue, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("جاري الترجمة...", color = palette.keyText, fontSize = 13.sp)
                    }
                    is AiUiState.Streaming -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(resultScroll)
                    ) {
                        Text(aiState.text, color = palette.keyText, fontSize = 13.5.sp, lineHeight = 19.sp)
                    }
                    is AiUiState.Success -> Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(resultScroll)
                        ) {
                            Text(
                                text = aiState.text,
                                color = palette.keyText,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp
                            )
                        }
                        Button(
                            onClick = { onInsertResult(aiState.text) },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("إدراج", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    is AiUiState.Error -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(resultScroll)
                    ) {
                        Text(aiState.message, color = Color(0xFFF87171), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private enum class ClipboardViewMode {
    CARDS,
    GRID
}

private enum class ClipboardFilter(val label: String) {
    ALL("الكل"),
    PINNED("مثبّت"),
    IMAGES("صور"),
    SMART("روابط وأرقام")
}

private enum class ClipKind(val label: String, val accent: Color) {
    IMAGE("لقطة شاشة", Color(0xFF10B981)),
    LINK("رابط", Color(0xFF3B82F6)),
    EMAIL("إيميل", Color(0xFF8B5CF6)),
    CODE_OR_PHONE("رقم / رمز", Color(0xFFF59E0B)),
    TEXT("نص", Color(0xFF6B7280))
}

private fun classifyClip(entry: ClipboardEntry, hasImage: Boolean): ClipKind {
    if (hasImage) return ClipKind.IMAGE
    val t = entry.text.trim()
    return when {
        t.contains("http://", ignoreCase = true) ||
            t.contains("https://", ignoreCase = true) ||
            t.contains("www.", ignoreCase = true) -> ClipKind.LINK
        t.contains("@") && t.contains(".") && !t.contains(" ") -> ClipKind.EMAIL
        t.length in 4..20 && t.all { it.isDigit() || it in "+- ()" } && t.count { it.isDigit() } >= 4 -> ClipKind.CODE_OR_PHONE
        else -> ClipKind.TEXT
    }
}

private fun formatClipAge(timestampMs: Long): String {
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    return when {
        mins < 1L -> "الآن"
        mins < 60L -> "منذ ${mins} د"
        mins < 24 * 60L -> "منذ ${mins / 60} س"
        else -> java.text.SimpleDateFormat("MM/dd", java.util.Locale.getDefault()).format(java.util.Date(timestampMs))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClipboardPanel(
    palette: KeyboardPalette,
    items: List<ClipboardEntry>,
    currentText: String,
    onInsert: (String) -> Unit,
    onInsertImage: (String) -> Unit = {},
    onImportScreenshots: () -> Unit = {},
    onSaveCurrent: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClearUnpinned: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.applicationContext.createDeviceProtectedStorageContext()
            .getSharedPreferences("smartkey_ui_prefs", Context.MODE_PRIVATE)
    }
    var viewMode by remember {
        val saved = prefs.getString("clipboard_view_mode", ClipboardViewMode.CARDS.name)
        mutableStateOf(
            runCatching { ClipboardViewMode.valueOf(saved ?: ClipboardViewMode.CARDS.name) }
                .getOrDefault(ClipboardViewMode.CARDS)
        )
    }
    var activeFilter by remember { mutableStateOf(ClipboardFilter.ALL) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var confirmClearUnpinned by remember { mutableStateOf(false) }
    var expandedCardId by remember { mutableStateOf<String?>(null) }

    val classifiedItems = remember(items) {
        items.map { entry ->
            val hasImg = !entry.imagePath.isNullOrBlank() && File(entry.imagePath).exists()
            Triple(entry, hasImg, classifyClip(entry, hasImg))
        }
    }

    val pinnedCount = remember(classifiedItems) { classifiedItems.count { it.first.isPinned } }
    val imageCount = remember(classifiedItems) { classifiedItems.count { it.second } }
    val smartCount = remember(classifiedItems) {
        classifiedItems.count { it.third == ClipKind.LINK || it.third == ClipKind.EMAIL || it.third == ClipKind.CODE_OR_PHONE }
    }
    val unpinnedCount = remember(classifiedItems) { classifiedItems.count { !it.first.isPinned } }

    val filteredItems = remember(classifiedItems, activeFilter, searchQuery) {
        val byTab = when (activeFilter) {
            ClipboardFilter.ALL -> classifiedItems
            ClipboardFilter.PINNED -> classifiedItems.filter { it.first.isPinned }
            ClipboardFilter.IMAGES -> classifiedItems.filter { it.second }
            ClipboardFilter.SMART -> classifiedItems.filter {
                it.third == ClipKind.LINK || it.third == ClipKind.EMAIL || it.third == ClipKind.CODE_OR_PHONE
            }
        }
        if (searchQuery.isBlank()) byTab
        else byTab.filter { it.first.text.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        // Modern Clipboard Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = palette.accentBlue.copy(alpha = 0.16f),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = null,
                            tint = palette.accentBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "الحافظة",
                    color = palette.keyText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Surface(
                    shape = CircleShape,
                    color = palette.modifierKeyBackground
                ) {
                    Text(
                        text = "${items.size}",
                        color = palette.keyHintText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
            ) {
                Spacer(Modifier.weight(1f, fill = false))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.accentBlue.copy(alpha = 0.15f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(30.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onImportScreenshots)
                        .testTag("clipboard_import_images")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(14.dp))
                        Text("صور", color = palette.accentBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (currentText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.keyBackground,
                        border = BorderStroke(0.75.dp, palette.dividerColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(30.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSaveCurrent(currentText) }
                            .testTag("clipboard_save_current_text")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                            Text("+ حفظ", color = palette.keyText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (showSearch) palette.accentBlue.copy(alpha = 0.2f) else Color.Transparent)
                        .clickable {
                            showSearch = !showSearch
                            if (!showSearch) searchQuery = ""
                        }
                        .testTag("clipboard_search_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث في الحافظة",
                        tint = if (showSearch) palette.accentBlue else palette.keyHintText,
                        modifier = Modifier.size(17.dp)
                    )
                }

                if (unpinnedCount > 0) {
                    if (confirmClearUnpinned) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(30.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    confirmClearUnpinned = false
                                    onClearUnpinned()
                                }
                                .testTag("clipboard_confirm_clear")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text("مسح ($unpinnedCount)", color = Color(0xFFEF4444), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { confirmClearUnpinned = true }
                                .testTag("clipboard_clear_unpinned")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "مسح غير المثبّت",
                                tint = palette.keyHintText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.modifierKeyBackground,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(30.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            confirmClearUnpinned = false
                            onClose()
                        }
                        .testTag("clipboard_back_to_keys")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text("ABC", color = palette.keyText, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Collapsible Inline Search Field
        AnimatedVisibility(visible = showSearch) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.keyBackground,
                border = BorderStroke(0.75.dp, palette.accentBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp)
                    .height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = palette.keyText,
                            fontSize = 13.sp
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clipboard_search_input"),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) {
                                Text("ابحث داخل المحفوظات...", color = palette.keyHintText, fontSize = 12.sp)
                            }
                            inner()
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { searchQuery = "" }
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = "مسح البحث", tint = palette.keyHintText, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }

        // Filter Chips + Grid/Cards Switcher Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(ClipboardFilter.entries) { filter ->
                    val count = when (filter) {
                        ClipboardFilter.ALL -> items.size
                        ClipboardFilter.PINNED -> pinnedCount
                        ClipboardFilter.IMAGES -> imageCount
                        ClipboardFilter.SMART -> smartCount
                    }
                    val isSelected = activeFilter == filter
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) palette.accentBlue.copy(alpha = 0.22f) else palette.keyBackground.copy(alpha = 0.72f),
                        border = BorderStroke(
                            width = if (isSelected) 1.dp else 0.7.dp,
                            color = if (isSelected) palette.accentBlue else palette.dividerColor.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(28.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                confirmClearUnpinned = false
                                activeFilter = filter
                            }
                            .testTag("clipboard_filter_${filter.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Text(
                                text = filter.label,
                                color = if (isSelected) palette.accentBlue else palette.keyText,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                            if (count > 0) {
                                Text(
                                    text = "$count",
                                    color = if (isSelected) palette.accentBlue else palette.keyHintText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // View Mode Toggle: Grid (3-col) <-> Cards (2-col)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.keyBackground,
                border = BorderStroke(0.75.dp, palette.accentBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(28.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        confirmClearUnpinned = false
                        expandedCardId = null
                        val next = if (viewMode == ClipboardViewMode.CARDS) {
                            ClipboardViewMode.GRID
                        } else {
                            ClipboardViewMode.CARDS
                        }
                        viewMode = next
                        prefs.edit().putString("clipboard_view_mode", next.name).apply()
                    }
                    .testTag("clipboard_view_mode_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 9.dp)
                ) {
                    Icon(
                        imageVector = if (viewMode == ClipboardViewMode.CARDS) Icons.Default.GridView else Icons.Default.ViewAgenda,
                        contentDescription = "تبديل شكل الحافظة",
                        tint = palette.accentBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (viewMode == ClipboardViewMode.CARDS) "شبكة" else "بطاقات",
                        color = palette.accentBlue,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Main Clipboard Grid / Empty State
        if (filteredItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.accentBlue.copy(alpha = 0.14f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (activeFilter == ClipboardFilter.IMAGES) Icons.Default.Image else Icons.Default.ContentPaste,
                                contentDescription = null,
                                tint = palette.accentBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "لا توجد نتائج مطابقة لـ \"$searchQuery\""
                            activeFilter == ClipboardFilter.PINNED -> "لا توجد عناصر مثبّتة — اضغط الدبوس لتثبيت أي عنصر"
                            activeFilter == ClipboardFilter.IMAGES -> "لا توجد صور بعد — أضف لقطات شاشة أو انسخ صورة"
                            activeFilter == ClipboardFilter.SMART -> "ستظهر هنا الروابط والأكواد والأرقام المنسوخة تلقائياً"
                            else -> "الحافظة فارغة — أي نص أو لقطة شاشة تنسخها ستظهر هنا تلقائياً"
                        },
                        color = palette.keyHintText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    if (activeFilter == ClipboardFilter.IMAGES || items.isEmpty()) {
                        OutlinedButton(
                            onClick = onImportScreenshots,
                            border = BorderStroke(1.dp, palette.accentBlue.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("استيراد صور / لقطات شاشة", color = palette.accentBlue, fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            val isGridMode = viewMode == ClipboardViewMode.GRID
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (isGridMode) 3 else 2),
                verticalArrangement = Arrangement.spacedBy(if (isGridMode) 6.dp else 8.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isGridMode) 6.dp else 8.dp),
                contentPadding = PaddingValues(top = 2.dp, bottom = 10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .testTag("clipboard_grid")
            ) {
                items(filteredItems, key = { it.first.id }) { (entry, hasImage, clipKind) ->
                    val showCardActions = expandedCardId == entry.id
                    val cardCorner = if (isGridMode) 13.dp else 16.dp
                    val cardHeight = if (isGridMode) 86.dp else 104.dp
                    val accentStripeColor = if (entry.isPinned) palette.accentBlue else clipKind.accent

                    Surface(
                        shape = RoundedCornerShape(cardCorner),
                        color = if (entry.isPinned) {
                            palette.accentBlue.copy(alpha = 0.12f)
                        } else {
                            palette.keyBackground
                        },
                        border = BorderStroke(
                            width = if (entry.isPinned) 1.5.dp else 0.75.dp,
                            color = if (entry.isPinned) palette.accentBlue else palette.dividerColor.copy(alpha = 0.45f)
                        ),
                        shadowElevation = if (entry.isPinned) 2.dp else 0.5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardHeight)
                            .clip(RoundedCornerShape(cardCorner))
                            .combinedClickable(
                                onClick = {
                                    confirmClearUnpinned = false
                                    if (showCardActions) {
                                        expandedCardId = null
                                    } else if (hasImage) {
                                        onInsertImage(entry.imagePath!!)
                                    } else {
                                        onInsert(entry.text)
                                    }
                                },
                                onLongClick = {
                                    confirmClearUnpinned = false
                                    expandedCardId = if (showCardActions) null else entry.id
                                }
                            )
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (hasImage) {
                                AsyncImage(
                                    model = File(entry.imagePath!!),
                                    contentDescription = entry.text,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                            )
                                        )
                                        .padding(horizontal = if (isGridMode) 6.dp else 8.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isGridMode) "📸" else "📸 لقطة شاشة",
                                            color = Color.White,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = formatClipAge(entry.timestampMs),
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                                if (isGridMode) {
                                    if (entry.isPinned) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(4.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(palette.accentBlue)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PushPin,
                                                contentDescription = "مثبّت",
                                                tint = Color.White,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.TopCenter),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.56f))
                                                .clickable { onTogglePin(entry.id) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PushPin,
                                                contentDescription = if (entry.isPinned) "إلغاء التثبيت" else "تثبيت",
                                                tint = if (entry.isPinned) palette.accentBlue else Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.56f))
                                                .clickable { onDelete(entry.id) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "حذف",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                // Subtle start accent stripe for polished editorial look
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .width(if (isGridMode) 2.5.dp else 3.5.dp)
                                        .fillMaxHeight()
                                        .background(accentStripeColor.copy(alpha = if (entry.isPinned) 0.95f else 0.6f))
                                )

                                // Top-anchored content (NEVER pushed to the bottom!)
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            start = if (isGridMode) 9.dp else 12.dp,
                                            end = if (isGridMode) 7.dp else 10.dp,
                                            top = if (isGridMode) 7.dp else 8.dp,
                                            bottom = if (isGridMode) 6.dp else 8.dp
                                        ),
                                    verticalArrangement = Arrangement.Top
                                ) {
                                    if (isGridMode) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().height(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(clipKind.accent)
                                                )
                                                Text(
                                                    text = formatClipAge(entry.timestampMs),
                                                    color = palette.keyHintText,
                                                    fontSize = 9.sp,
                                                    maxLines = 1
                                                )
                                            }
                                            if (entry.isPinned) {
                                                Icon(
                                                    imageVector = Icons.Default.PushPin,
                                                    contentDescription = "مثبّت",
                                                    tint = palette.accentBlue,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = entry.text.trim(),
                                            color = palette.keyText,
                                            fontSize = 11.5.sp,
                                            lineHeight = 14.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(22.dp)
                                                .padding(end = 56.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(7.dp),
                                                color = clipKind.accent.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = clipKind.label,
                                                    color = clipKind.accent,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = formatClipAge(entry.timestampMs),
                                                color = palette.keyHintText,
                                                fontSize = 9.5.sp,
                                                maxLines = 1
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = entry.text.trim(),
                                            color = palette.keyText,
                                            fontSize = 12.5.sp,
                                            lineHeight = 16.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                // Overlaid TopEnd Pin & Delete actions in Cards mode (never pushes text downward!)
                                if (!isGridMode) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 6.dp, y = (-5).dp),
                                        horizontalArrangement = Arrangement.spacedBy((-20).dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (entry.isPinned) palette.accentBlue.copy(alpha = 0.16f)
                                                    else palette.modifierKeyBackground.copy(alpha = 0.65f)
                                                )
                                                .clickable { onTogglePin(entry.id) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PushPin,
                                                contentDescription = if (entry.isPinned) "إلغاء التثبيت" else "تثبيت",
                                                tint = if (entry.isPinned) palette.accentBlue else palette.keyHintText,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(palette.modifierKeyBackground.copy(alpha = 0.65f))
                                                .clickable { onDelete(entry.id) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "حذف",
                                                tint = palette.keyHintText,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Long-press quick action overlay (Paste / Copy / Pin / Delete)
                            if (showCardActions) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.80f))
                                        .padding(4.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(if (isGridMode) 4.dp else 6.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = palette.accentBlue,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        expandedCardId = null
                                                        if (hasImage) onInsertImage(entry.imagePath!!) else onInsert(entry.text)
                                                    }
                                            ) {
                                                Text(
                                                    text = "لصق",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White.copy(alpha = 0.22f),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        expandedCardId = null
                                                        val copied = if (hasImage) {
                                                            ClipboardSyncManager.copyImageToSystemClipboard(context, entry.imagePath!!)
                                                        } else {
                                                            ClipboardSyncManager.copyTextToSystemClipboard(context, entry.text)
                                                        }
                                                        if (copied) {
                                                            Toast.makeText(context, "تم النسخ للحافظة ✓", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = Color.White, modifier = Modifier.size(12.dp))
                                                    Text("نسخ", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                        if (isGridMode) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(if (entry.isPinned) palette.accentBlue else Color.White.copy(alpha = 0.2f))
                                                        .clickable {
                                                            expandedCardId = null
                                                            onTogglePin(entry.id)
                                                        }
                                                ) {
                                                    Icon(Icons.Default.PushPin, contentDescription = "تثبيت", tint = Color.White, modifier = Modifier.size(13.dp))
                                                }
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFEF4444).copy(alpha = 0.85f))
                                                        .clickable {
                                                            expandedCardId = null
                                                            onDelete(entry.id)
                                                        }
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.White, modifier = Modifier.size(13.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HandwritingPanel(
    palette: KeyboardPalette,
    strokeWidth: Float,
    languageHint: String,
    handwritingState: AiUiState,
    onRecognizeBitmap: (Bitmap) -> Unit,
    onInsertText: (String) -> Unit,
    onSpace: () -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit
) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 260)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Handwriting ($languageHint)",
                color = palette.keyText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { strokes.clear() }) {
                    Text("Clear", color = palette.keyHintText, fontSize = 12.sp)
                }
                TextButton(onClick = onClose) {
                    Text("Keyboard", color = palette.accentBlue, fontSize = 12.sp)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.keyBackground)
                .border(1.dp, palette.dividerColor, RoundedCornerShape(14.dp))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset -> activeStroke = listOf(offset) },
                        onDrag = { change, _ ->
                            change.consume()
                            activeStroke = activeStroke + change.position
                        },
                        onDragEnd = {
                            if (activeStroke.isNotEmpty()) {
                                strokes.add(activeStroke)
                                activeStroke = emptyList()
                            }
                        }
                    )
                }
        ) {
            if (strokes.isEmpty() && activeStroke.isEmpty()) {
                Text(
                    text = "Write English or Arabic letters here with your finger or S Pen",
                    color = palette.keyHintText,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val all = strokes + listOf(activeStroke)
                all.forEach { pts ->
                    if (pts.size > 1) {
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = path,
                            color = palette.accentBlue,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        when (handwritingState) {
            is AiUiState.Loading -> Text("Recognizing handwriting...", color = palette.accentBlue, fontSize = 12.sp)
            is AiUiState.Success -> Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Detected: ${handwritingState.text}", color = palette.keyText, fontSize = 13.sp)
                TextButton(onClick = {
                    onInsertText(handwritingState.text)
                    strokes.clear()
                }) {
                    Text("Insert", color = palette.accentBlue, fontWeight = FontWeight.Bold)
                }
            }
            is AiUiState.Error -> Text(handwritingState.message, color = Color(0xFFF87171), fontSize = 12.sp)
            else -> {}
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onSpace, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.SpaceBar, contentDescription = "Space", tint = palette.keyText, modifier = Modifier.size(18.dp))
            }
            OutlinedButton(onClick = onBackspace) {
                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = palette.keyText, modifier = Modifier.size(18.dp))
            }
            Button(
                enabled = strokes.isNotEmpty(),
                onClick = {
                    val bmp = renderStrokesToBitmap(
                        width = canvasSize.width.coerceAtLeast(300),
                        height = canvasSize.height.coerceAtLeast(160),
                        strokes = strokes,
                        strokeWidth = strokeWidth
                    )
                    onRecognizeBitmap(bmp)
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentBlue),
                modifier = Modifier.weight(1.4f)
            ) {
                Text("Recognize", fontSize = 13.sp)
            }
        }
    }
}

private fun renderStrokesToBitmap(
    width: Int,
    height: Int,
    strokes: List<List<Offset>>,
    strokeWidth: Float
): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(AndroidColor.WHITE)
    val paint = Paint().apply {
        color = AndroidColor.BLACK
        style = Paint.Style.STROKE
        this.strokeWidth = strokeWidth
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }
    strokes.forEach { pts ->
        if (pts.size > 1) {
            val path = android.graphics.Path().apply {
                moveTo(pts.first().x, pts.first().y)
                pts.drop(1).forEach { lineTo(it.x, it.y) }
            }
            canvas.drawPath(path, paint)
        }
    }
    return bitmap
}

@Composable
fun QuickFillSnippetsPanel(
    palette: KeyboardPalette,
    snippets: List<SavedSnippet>,
    onInsert: (String) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VpnKey, contentDescription = null, tint = palette.accentBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Quick Fill (Saved phrases)", color = palette.keyText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            TextButton(onClick = onClose) {
                Text("Keyboard", color = palette.accentBlue, fontSize = 13.sp)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(snippets, key = { it.id }) { snippet ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.keyBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onInsert(snippet.value) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(snippet.label, color = palette.accentBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(snippet.value, color = palette.keyText, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomizeToolbarPanel(
    palette: KeyboardPalette,
    activeToolbarItems: List<ToolbarAction>,
    onToggleItem: (ToolbarAction) -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Customize toolbar (up to 6)", color = palette.keyText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            TextButton(onClick = onDone) {
                Text("Done", color = palette.accentBlue, fontWeight = FontWeight.SemiBold)
            }
        }
        HorizontalDivider(color = palette.dividerColor)
        Spacer(Modifier.height(6.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ToolbarAction.entries) { action ->
                val selected = action in activeToolbarItems
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) palette.accentBlue.copy(alpha = 0.16f) else palette.keyBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleItem(action) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(action.label, color = palette.keyText, fontSize = 13.sp)
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = "Pinned", tint = palette.accentBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
