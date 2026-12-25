package com.example.ui.keyboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AutoPilotDialect
import com.example.ai.AutoPilotUiState
import com.example.ai.AutoPilotVibe
import com.example.ui.theme.KeyboardPalette
import kotlin.math.cos
import kotlin.math.sin

// Cohesive dual-mode accent tokens for Auto Pilot & Crazy Auto Pilot
private val PilotCyan = Color(0xFF06B6D4)
private val PilotSky = Color(0xFF38BDF8)
private val PilotIndigo = Color(0xFF6366F1)

private val CrazyOrange = Color(0xFFFF6B00)
private val CrazyRed = Color(0xFFEF4444)
private val CrazyMagenta = Color(0xFFEC4899)
private val CrazyGold = Color(0xFFFACC15)

private data class QuickIntentChip(val label: String, val directive: String)

private val normalQuickIntents = listOf(
    QuickIntentChip("موافق 👍", "Agree warmly and clearly"),
    QuickIntentChip("مشغول هلق", "Politely say I'm busy right now and will reply soon"),
    QuickIntentChip("عالطريق", "Say I'm on my way now"),
    QuickIntentChip("شكراً 💙", "Send a genuine warm thank-you reply")
)

private val crazyQuickIntents = listOf(
    QuickIntentChip("قصف لطيف 😈", "Deliver a hilarious, friendly, witty comeback"),
    QuickIntentChip("حماس فل 🔥", "React with explosive excitement and hype energy"),
    QuickIntentChip("دراما فخمة 🎭", "Respond with hilarious cinematic over-drama"),
    QuickIntentChip("نكتة سريعة 😂", "Drop a funny unexpected one-liner joke")
)

/**
 * Toolbar button wrapper for AUTO_PILOT and CRAZY_AUTO_PILOT.
 * Zero infinite animations are allocated when inactive and idle so regular typing stays instant.
 */
@Composable
fun AutoPilotToolbarIcon(
    isCrazy: Boolean,
    isActive: Boolean,
    isGenerating: Boolean,
    palette: KeyboardPalette,
    modifier: Modifier = Modifier
) {
    val shouldAnimate = isActive || isGenerating
    if (!shouldAnimate) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(palette.toolbarIconBg)
        ) {
            Icon(
                imageVector = if (isCrazy) Icons.Default.LocalFireDepartment else Icons.Default.FlightTakeoff,
                contentDescription = if (isCrazy) "Crazy Auto Pilot" else "Auto Pilot",
                tint = palette.toolbarIconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        return
    }

    val transition = rememberInfiniteTransition(label = if (isCrazy) "crazy_tb" else "pilot_tb")
    val orbitAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isGenerating) 1100 else 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tb_orbit"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCrazy) 780 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tb_pulse"
    )

    val ringBrush = if (isCrazy) {
        Brush.sweepGradient(listOf(CrazyOrange, CrazyRed, CrazyMagenta, CrazyGold, CrazyOrange))
    } else {
        Brush.sweepGradient(listOf(PilotCyan, PilotSky, PilotIndigo, Color.Transparent, PilotCyan))
    }
    val bgTint = if (isCrazy) {
        CrazyRed.copy(alpha = 0.24f + pulse * 0.14f)
    } else {
        PilotCyan.copy(alpha = 0.20f + pulse * 0.12f)
    }
    val iconTint = if (isCrazy) {
        if (pulse > 0.55f) CrazyGold else CrazyOrange
    } else {
        if (pulse > 0.5f) PilotSky else PilotCyan
    }
    val iconScale = if (isCrazy) 0.96f + pulse * 0.16f else 1.0f + pulse * 0.08f
    val floatOffsetY = if (!isCrazy) (-pulse * 2f) else 0f
    val tiltDeg = if (isCrazy) (pulse - 0.5f) * 10f else (-4f + pulse * 8f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(38.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            // Expanding radar ripple when generating
            if (isGenerating) {
                drawCircle(
                    color = (if (isCrazy) CrazyOrange else PilotCyan).copy(alpha = (1f - pulse) * 0.35f),
                    radius = radius * (0.78f + pulse * 0.22f)
                )
            }
            // Rotating neon halo ring
            rotate(degrees = orbitAngle) {
                drawCircle(
                    brush = ringBrush,
                    radius = radius - 1.5.dp.toPx(),
                    style = Stroke(width = if (isGenerating) 2.2.dp.toPx() else 1.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(bgTint)
        ) {
            Icon(
                imageVector = if (isCrazy) Icons.Default.LocalFireDepartment else Icons.Default.FlightTakeoff,
                contentDescription = if (isCrazy) "Crazy Auto Pilot active" else "Auto Pilot active",
                tint = iconTint,
                modifier = Modifier
                    .size(18.dp)
                    .offset(y = floatOffsetY.dp)
                    .scale(iconScale)
                    .rotate(tiltDeg)
            )
        }
        // Corner live spark dot
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-1).dp, y = 1.dp)
                .size(7.dp)
                .scale(0.85f + pulse * 0.35f)
                .clip(CircleShape)
                .background(if (isCrazy) CrazyGold else PilotSky)
                .border(1.dp, palette.trayBackground, CircleShape)
        )
    }
}

/**
 * Animated 50.dp inline top-bar HUD strip for live Auto Pilot & Crazy Auto Pilot streaming.
 * Lives inside MorphingKeyboardTopBar (barState = 6) so keyboard height NEVER jumps.
 */
@Composable
fun AutoPilotTopBarHud(
    palette: KeyboardPalette,
    state: AutoPilotUiState,
    persona: String,
    onInsertDraft: (String) -> Unit,
    onReroll: () -> Unit,
    onOpenCockpit: () -> Unit,
    onCancelOrDismiss: () -> Unit
) {
    val isCrazy = when (state) {
        is AutoPilotUiState.Scanning -> state.isCrazy
        is AutoPilotUiState.Streaming -> state.isCrazy
        is AutoPilotUiState.DraftReady -> state.isCrazy
        is AutoPilotUiState.Error -> state.isCrazy
        AutoPilotUiState.Idle -> false
    }
    val isWorking = state is AutoPilotUiState.Scanning || state is AutoPilotUiState.Streaming

    val transition = rememberInfiniteTransition(label = "autopilot_hud")
    val sweep by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCrazy) 1050 else 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hud_sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCrazy) 520 else 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hud_pulse"
    )

    val primaryColor = if (isCrazy) CrazyOrange else PilotCyan
    val secondaryColor = if (isCrazy) CrazyMagenta else PilotIndigo
    val accentColor = if (isCrazy) CrazyGold else PilotSky
    val borderColor = when (state) {
        is AutoPilotUiState.Error -> CrazyRed.copy(alpha = 0.7f)
        is AutoPilotUiState.DraftReady -> accentColor.copy(alpha = 0.85f)
        else -> primaryColor.copy(alpha = 0.65f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.16f),
                        palette.keyBackground.copy(alpha = 0.92f),
                        secondaryColor.copy(alpha = 0.16f)
                    )
                )
            )
            .border(1.1.dp, borderColor, RoundedCornerShape(20.dp))
            .testTag("autopilot_hud_strip")
    ) {
        // Scanning radar / ember sweep wave inside the pill
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (isWorking) {
                val beamX = size.width * sweep
                val beamW = size.width * 0.36f
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            primaryColor.copy(alpha = if (isCrazy) 0.34f else 0.28f),
                            accentColor.copy(alpha = if (isCrazy) 0.26f else 0.18f),
                            Color.Transparent
                        ),
                        startX = beamX - beamW,
                        endX = beamX + beamW
                    ),
                    cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                )
            }
            // Crazy ember sparkles drifting subtly along the edges
            if (isCrazy && (isWorking || state is AutoPilotUiState.DraftReady)) {
                for (i in 0..4) {
                    val px = ((i * 0.23f + sweep * 0.18f) % 1f).let { if (it < 0f) it + 1f else it } * size.width
                    val py = size.height * (0.25f + 0.5f * ((i * 37) % 10) / 10f)
                    drawCircle(
                        color = CrazyGold.copy(alpha = 0.25f + pulse * 0.35f),
                        radius = (1.4f + (i % 2) * 0.9f).dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Left glowing mode badge (tapping opens full Cockpit)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .scale(if (isWorking) 0.94f + pulse * 0.12f else 1f)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(primaryColor, secondaryColor)))
                    .clickable(onClick = onOpenCockpit)
            ) {
                if (state is AutoPilotUiState.Scanning) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (isCrazy) Icons.Default.LocalFireDepartment else Icons.Default.FlightTakeoff,
                        contentDescription = "Open Auto Pilot Cockpit",
                        tint = Color.White,
                        modifier = Modifier
                            .size(15.dp)
                            .rotate(if (isCrazy && isWorking) (pulse - 0.5f) * 14f else 0f)
                    )
                }
            }

            // Center live text / status preview
            val displayText = when (state) {
                is AutoPilotUiState.Scanning -> if (isCrazy) {
                    "Crazy Pilot 🔥 عم يولّع الرد..."
                } else {
                    "Auto Pilot • $persona عم يجهّز الرد..."
                }
                is AutoPilotUiState.Streaming -> state.text + if (pulse > 0.5f) " ▌" else " "
                is AutoPilotUiState.DraftReady -> state.text
                is AutoPilotUiState.Error -> state.message
                AutoPilotUiState.Idle -> ""
            }

            Text(
                text = displayText,
                color = if (state is AutoPilotUiState.Error) Color(0xFFFCA5A5) else palette.keyText,
                fontSize = 12.sp,
                fontWeight = if (state is AutoPilotUiState.DraftReady) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        if (state is AutoPilotUiState.DraftReady) onInsertDraft(state.text)
                        else onOpenCockpit()
                    }
            )

            // Action chips on right
            if (state is AutoPilotUiState.DraftReady) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = primaryColor,
                    modifier = Modifier
                        .height(28.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onInsertDraft(state.text) }
                        .testTag("autopilot_hud_insert")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Insert reply", tint = Color.White, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("إدراج", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                HudCircleAction(
                    icon = Icons.Default.Refresh,
                    contentDesc = "Reroll reply",
                    tint = accentColor,
                    bg = primaryColor.copy(alpha = 0.2f),
                    onClick = onReroll
                )
            } else if (state is AutoPilotUiState.Error) {
                HudCircleAction(
                    icon = Icons.Default.Refresh,
                    contentDesc = "Retry",
                    tint = Color.White,
                    bg = primaryColor.copy(alpha = 0.65f),
                    onClick = onReroll
                )
            }

            HudCircleAction(
                icon = Icons.Default.Tune,
                contentDesc = "Auto Pilot Cockpit",
                tint = palette.keyText,
                bg = Color.White.copy(alpha = 0.1f),
                onClick = onOpenCockpit
            )
            HudCircleAction(
                icon = Icons.Default.Close,
                contentDesc = "Dismiss Auto Pilot",
                tint = palette.keyHintText,
                bg = Color.Transparent,
                onClick = onCancelOrDismiss
            )
        }
    }
}

@Composable
private fun HudCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
    }
}

/**
 * Full in-keyboard Auto Pilot & Crazy Auto Pilot Cockpit panel.
 * Fits strictly inside lockedBodyHeight (.fillMaxSize()) so system IME height never jumps.
 */
@Composable
fun AutoPilotCockpitPanel(
    palette: KeyboardPalette,
    activePersona: String,
    isCrazyMode: Boolean,
    autoPilotVibeName: String,
    crazyAutoPilotVibeName: String,
    dialectName: String,
    chaosLevel: Int,
    reviewBeforeInsert: Boolean,
    autoSendEnabled: Boolean = false,
    repliesCount: Int,
    sourceMessagePreview: String,
    latestCopiedText: String,
    detectedMessages: List<com.example.ime.DetectedChatMessage> = emptyList(),
    detectedAppLabel: String = "",
    detectedChatTitle: String = "",
    detectedScreenSnippets: List<String> = emptyList(),
    chatReaderConnected: Boolean = false,
    autoPilotState: AutoPilotUiState,
    onSelectCrazyMode: (Boolean) -> Unit,
    onSelectVibe: (AutoPilotVibe) -> Unit,
    onSelectDialect: (AutoPilotDialect) -> Unit,
    onSelectChaosLevel: (Int) -> Unit,
    onToggleReviewMode: () -> Unit,
    onToggleAutoSend: () -> Unit = {},
    onRefreshChatMessages: () -> Unit = {},
    onEnableChatReader: () -> Unit = {},
    onLaunch: (isCrazy: Boolean, sourceOverride: String, quickIntent: String) -> Unit,
    onInsertDraft: (String) -> Unit,
    onReroll: () -> Unit,
    onCancel: () -> Unit,
    onClose: () -> Unit
) {
    var selectedMessageId by remember { mutableStateOf<String?>(null) }
    var customSourceOverride by remember { mutableStateOf("") }

    // Automatically target the selected bubble, or else newest incoming message, or else newest message
    val selectedDetected = remember(detectedMessages, selectedMessageId) {
        detectedMessages.firstOrNull { it.id == selectedMessageId }
            ?: detectedMessages.lastOrNull { !it.isOutgoing }
            ?: detectedMessages.lastOrNull()
    }
    val effectiveSource = when {
        selectedMessageId != null && selectedDetected != null -> selectedDetected.text
        customSourceOverride.isNotBlank() -> customSourceOverride
        selectedDetected != null -> selectedDetected.text
        detectedScreenSnippets.isNotEmpty() -> detectedScreenSnippets.first()
        sourceMessagePreview.isNotBlank() -> sourceMessagePreview
        else -> latestCopiedText
    }
    val selectedVibe = if (isCrazyMode) {
        AutoPilotVibe.fromStored(crazyAutoPilotVibeName, isCrazy = true)
    } else {
        AutoPilotVibe.fromStored(autoPilotVibeName, isCrazy = false)
    }
    val selectedDialect = AutoPilotDialect.fromStored(dialectName)
    val vibes = if (isCrazyMode) AutoPilotVibe.crazyVibes() else AutoPilotVibe.normalVibes()
    val quickIntents = if (isCrazyMode) crazyQuickIntents else normalQuickIntents

    val isGenerating = autoPilotState is AutoPilotUiState.Scanning || autoPilotState is AutoPilotUiState.Streaming
    val accentPrimary by animateColorAsState(
        targetValue = if (isCrazyMode) CrazyOrange else PilotCyan,
        animationSpec = tween(260),
        label = "cockpit_primary"
    )
    val accentSecondary by animateColorAsState(
        targetValue = if (isCrazyMode) CrazyMagenta else PilotIndigo,
        animationSpec = tween(260),
        label = "cockpit_secondary"
    )
    val accentGlow by animateColorAsState(
        targetValue = if (isCrazyMode) CrazyGold else PilotSky,
        animationSpec = tween(260),
        label = "cockpit_glow"
    )

    val transition = rememberInfiniteTransition(label = "cockpit_fx")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCrazyMode) 2800 else 4400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cockpit_phase"
    )
    val breathe by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isCrazyMode) 1100 else 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cockpit_breathe"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = if (isCrazyMode) {
                        listOf(Color(0xFF280A0D), Color(0xFF1A0912), palette.trayBackground)
                    } else {
                        listOf(Color(0xFF071B26), Color(0xFF0A1628), palette.trayBackground)
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        accentPrimary.copy(alpha = 0.5f + breathe * 0.25f),
                        accentSecondary.copy(alpha = 0.35f)
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("autopilot_cockpit_panel")
    ) {
        // Lightweight animated atmospheric canvas (radar rings vs floating embers)
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (isCrazyMode) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CrazyOrange.copy(alpha = 0.16f + breathe * 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.15f),
                        radius = size.width * 0.55f
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.85f, size.height * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CrazyMagenta.copy(alpha = 0.12f + (1f - breathe) * 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.85f),
                        radius = size.width * 0.5f
                    ),
                    radius = size.width * 0.5f,
                    center = Offset(size.width * 0.15f, size.height * 0.85f)
                )
                val emberCount = 6 + chaosLevel * 3
                for (i in 0 until emberCount) {
                    val xSeed = ((i * 73 + 19) % 100) / 100f
                    val progress = (phase + i * 0.137f) % 1f
                    val x = size.width * xSeed + sin((progress * 6.28f + i).toDouble()).toFloat() * 10.dp.toPx()
                    val y = size.height * (1.05f - progress * 1.12f)
                    val emberAlpha = sin((progress * Math.PI)).toFloat().coerceIn(0f, 1f) * (0.28f + chaosLevel * 0.1f)
                    drawCircle(
                        color = (if (i % 3 == 0) CrazyGold else CrazyOrange).copy(alpha = emberAlpha),
                        radius = (1.5f + (i % 3) * 0.85f).dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            } else {
                val cx = size.width * 0.82f
                val cy = size.height * 0.28f
                val maxR = size.minDimension * 0.68f
                for (ring in 1..3) {
                    val r = maxR * (ring / 3f)
                    drawCircle(
                        color = PilotCyan.copy(alpha = 0.08f + (if (ring == 2) breathe * 0.06f else 0f)),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                val pingR = maxR * phase
                drawCircle(
                    color = PilotSky.copy(alpha = (1f - phase) * 0.22f),
                    radius = pingR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                val angle = phase * Math.PI * 2.0
                val orbitR = maxR * 0.66f
                drawCircle(
                    color = PilotSky.copy(alpha = 0.6f),
                    radius = 3.dp.toPx(),
                    center = Offset(
                        cx + (cos(angle) * orbitR).toFloat(),
                        cy + (sin(angle) * orbitR).toFloat()
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // 1. Header Row: Mode Switcher + Auto-Send + Review + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    CockpitModePill(
                        label = "Auto",
                        icon = Icons.Default.FlightTakeoff,
                        selected = !isCrazyMode,
                        selectedColors = listOf(PilotCyan, PilotIndigo),
                        onClick = { onSelectCrazyMode(false) },
                        modifier = Modifier.testTag("cockpit_mode_normal")
                    )
                    CockpitModePill(
                        label = "Crazy 🔥",
                        icon = Icons.Default.LocalFireDepartment,
                        selected = isCrazyMode,
                        selectedColors = listOf(CrazyOrange, CrazyMagenta),
                        onClick = { onSelectCrazyMode(true) },
                        modifier = Modifier.testTag("cockpit_mode_crazy")
                    )
                }

                Spacer(Modifier.weight(1f))

                // Auto-Send toggle (explicit opt-in)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (autoSendEnabled) CrazyOrange.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.09f),
                    border = BorderStroke(
                        0.9.dp,
                        if (autoSendEnabled) CrazyGold else Color.White.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleAutoSend)
                        .testTag("cockpit_autosend_toggle")
                ) {
                    Text(
                        text = if (autoSendEnabled) "إرسال تلقائي 🚀" else "يدوي",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = if (autoSendEnabled) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }

                // Review vs Instant insert toggle
                if (!autoSendEnabled) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (reviewBeforeInsert) Color.White.copy(alpha = 0.12f) else accentPrimary.copy(alpha = 0.28f),
                        border = BorderStroke(0.8.dp, if (reviewBeforeInsert) Color.White.copy(alpha = 0.2f) else accentPrimary),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleReviewMode)
                            .testTag("cockpit_review_toggle")
                    ) {
                        Text(
                            text = if (reviewBeforeInsert) "معاينة" else "فوري",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }

                if (repliesCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accentPrimary.copy(alpha = 0.2f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = accentGlow, modifier = Modifier.size(11.dp))
                            Text("$repliesCount", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onClose)
                        .testTag("cockpit_close")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to keyboard",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // 2. Scrollable Middle Body (stays smoothly inside locked height)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                // Live Draft / Streaming Card when active
                if (autoPilotState !is AutoPilotUiState.Idle) {
                    item(key = "live_draft") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.38f),
                            border = BorderStroke(
                                1.1.dp,
                                if (autoPilotState is AutoPilotUiState.Error) CrazyRed else accentPrimary.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                when (autoPilotState) {
                                    is AutoPilotUiState.Scanning -> Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = accentGlow,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (isCrazyMode) "عم نولّع رد مجنون (${selectedVibe.displayName})..." else "Auto Pilot عم يقرأ المحادثة ويكتب الرد...",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    is AutoPilotUiState.Streaming -> Text(
                                        text = autoPilotState.text + if (breathe > 0.5f) " ▌" else "",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                    is AutoPilotUiState.DraftReady -> {
                                        Text(
                                            text = autoPilotState.text,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 17.sp
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White.copy(alpha = 0.12f),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable(onClick = onReroll)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = accentGlow, modifier = Modifier.size(12.dp))
                                                    Spacer(Modifier.width(3.dp))
                                                    Text("رد تاني", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = accentPrimary,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { onInsertDraft(autoPilotState.text) }
                                                    .testTag("cockpit_insert_draft")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                    Spacer(Modifier.width(3.dp))
                                                    Text(if (autoSendEnabled) "إرسال الآن" else "إدراج الرد", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    is AutoPilotUiState.Error -> Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = autoPilotState.message,
                                            color = Color(0xFFFCA5A5),
                                            fontSize = 11.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "إعادة",
                                            color = accentGlow,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(onClick = onReroll)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    AutoPilotUiState.Idle -> Unit
                                }
                            }
                        }
                    }
                }

                // Live Conversation Reader status + Message Bubble Picker
                item(key = "chat_reader_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (chatReaderConnected) Color(0xFF22C55E) else Color(0xFFF59E0B))
                            )
                            val appHeader = listOf(detectedAppLabel, detectedChatTitle)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                                .ifBlank { "Live" }
                            Text(
                                text = when {
                                    chatReaderConnected && detectedMessages.isNotEmpty() ->
                                        "المحادثة ($appHeader) • اختر الرسالة للرد عليها:"
                                    chatReaderConnected && detectedScreenSnippets.isNotEmpty() ->
                                        "محتوى الشاشة ($appHeader) • اختر نصاً:"
                                    chatReaderConnected ->
                                        "قارئ الشاشة فعّال ($appHeader) — افتح محتوى أو حدّث"
                                    else ->
                                        "فعّل قارئ الشاشة لقراءة المحادثات والصفحات تلقائياً"
                                },
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (chatReaderConnected) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .clickable(onClick = onRefreshChatMessages)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh chat", tint = accentGlow, modifier = Modifier.size(13.dp))
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accentPrimary.copy(alpha = 0.30f),
                                    border = BorderStroke(0.8.dp, accentGlow),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onEnableChatReader)
                                        .testTag("cockpit_enable_chat_reader")
                                ) {
                                    Text(
                                        text = "تفعيل الآن",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        if (detectedMessages.isNotEmpty()) {
                            // Interactive horizontal picker of real detected chat messages (newest first!)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                items(detectedMessages.reversed(), key = { it.id }) { msg ->
                                    val isTargeted = selectedDetected?.id == msg.id
                                    Surface(
                                        shape = RoundedCornerShape(11.dp),
                                        color = when {
                                            isTargeted -> accentPrimary.copy(alpha = 0.36f)
                                            msg.isOutgoing -> Color.White.copy(alpha = 0.06f)
                                            else -> Color.White.copy(alpha = 0.11f)
                                        },
                                        border = BorderStroke(
                                            width = if (isTargeted) 1.3.dp else 0.6.dp,
                                            color = if (isTargeted) accentGlow else Color.White.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(11.dp))
                                            .clickable {
                                                selectedMessageId = msg.id
                                                customSourceOverride = ""
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = if (isTargeted) "🎯" else if (msg.isOutgoing) "أنت" else "هو",
                                                color = if (isTargeted) accentGlow else Color.White.copy(alpha = 0.55f),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = msg.text.take(34) + if (msg.text.length > 34) "…" else "",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (detectedScreenSnippets.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                items(detectedScreenSnippets.take(8)) { snippet ->
                                    val isSelectedSnippet = effectiveSource == snippet
                                    Surface(
                                        shape = RoundedCornerShape(11.dp),
                                        color = if (isSelectedSnippet) accentPrimary.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.10f),
                                        border = BorderStroke(
                                            width = if (isSelectedSnippet) 1.3.dp else 0.6.dp,
                                            color = if (isSelectedSnippet) accentGlow else Color.White.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(11.dp))
                                            .clickable { customSourceOverride = snippet }
                                    ) {
                                        Text(
                                            text = snippet.take(36) + if (snippet.length > 36) "…" else "",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        } else if (latestCopiedText.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable {
                                        customSourceOverride = latestCopiedText
                                        onLaunch(isCrazyMode, latestCopiedText, "")
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = null, tint = accentGlow, modifier = Modifier.size(11.dp))
                                Text(
                                    text = "احتياطي من الحافظة: $latestCopiedText",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Vibe selector row
                item(key = "vibes_row") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(vibes, key = { it.name }) { vibe ->
                            val isSelected = vibe == selectedVibe
                            val chipScale by animateFloatAsState(
                                targetValue = if (isSelected) 1.05f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "vibe_scale"
                            )
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = if (isSelected) accentPrimary.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(
                                    width = if (isSelected) 1.2.dp else 0.7.dp,
                                    color = if (isSelected) accentGlow else Color.White.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier
                                    .scale(chipScale)
                                    .clip(RoundedCornerShape(13.dp))
                                    .clickable { onSelectVibe(vibe) }
                            ) {
                                Text(
                                    text = "${vibe.emoji} ${vibe.displayName}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Dialect selector + Chaos level flames (Crazy mode only)
                item(key = "dialect_and_chaos") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(AutoPilotDialect.entries, key = { it.name }) { dialect ->
                            val isSelected = dialect == selectedDialect
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) accentSecondary.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isSelected) accentSecondary else Color.White.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectDialect(dialect) }
                            ) {
                                Text(
                                    text = dialect.displayName,
                                    color = Color.White.copy(alpha = if (isSelected) 1f else 0.78f),
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (isCrazyMode) {
                            item(key = "chaos_meter") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .padding(start = 4.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CrazyRed.copy(alpha = 0.18f))
                                        .border(0.8.dp, CrazyOrange.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    (1..3).forEach { level ->
                                        val active = level <= chaosLevel
                                        Text(
                                            text = "🔥",
                                            fontSize = if (active) 12.sp else 10.sp,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { onSelectChaosLevel(level) }
                                                .alpha(if (active) 1f else 0.32f)
                                                .padding(horizontal = 3.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick launch intent chips
                item(key = "quick_intents") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(quickIntents, key = { it.label }) { intentChip ->
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(0.7.dp, accentPrimary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable(enabled = !isGenerating) {
                                        onLaunch(isCrazyMode, effectiveSource, intentChip.directive)
                                    }
                            ) {
                                Text(
                                    text = intentChip.label,
                                    color = Color.White.copy(alpha = if (isGenerating) 0.45f else 0.92f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Shimmering Launch CTA Button
            val ctaBrush = if (isCrazyMode) {
                Brush.linearGradient(
                    colors = listOf(CrazyOrange, CrazyRed, CrazyMagenta, CrazyOrange),
                    start = Offset(phase * 420f - 180f, 0f),
                    end = Offset(phase * 420f + 240f, 90f)
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(PilotCyan, PilotSky, PilotIndigo, PilotCyan),
                    start = Offset(phase * 420f - 180f, 0f),
                    end = Offset(phase * 420f + 240f, 90f)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .scale(if (isGenerating) 0.985f + breathe * 0.015f else 1f)
                    .clip(RoundedCornerShape(15.dp))
                    .background(ctaBrush)
                    .clickable {
                        if (isGenerating) onCancel()
                        else onLaunch(isCrazyMode, effectiveSource, "")
                    }
                    .testTag("cockpit_launch_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (autoSendEnabled) "جاري الكتابة والإرسال..." else if (isCrazyMode) "عم يولّع الرد..." else "جاري الصياغة...",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = if (isCrazyMode) Icons.Default.LocalFireDepartment else Icons.Default.FlightTakeoff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(17.dp)
                                .offset(y = if (!isCrazyMode) (-breathe * 1.5f).dp else 0.dp)
                                .scale(if (isCrazyMode) 0.95f + breathe * 0.14f else 1f)
                        )
                        val actionVerb = if (autoSendEnabled) "توليد وإرسال" else if (isCrazyMode) "إشعال Crazy" else "إطلاق Auto Pilot"
                        Text(
                            text = "$actionVerb • $activePersona",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CockpitModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    selectedColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mode_pill_scale"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (selected) Brush.horizontalGradient(selectedColors)
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = if (selected) 1f else 0.6f),
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = if (selected) 1f else 0.65f),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
