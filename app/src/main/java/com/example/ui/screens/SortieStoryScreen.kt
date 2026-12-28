package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AutonomousWingmanCallout
import com.example.domain.CameraAngle
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.SortieStoryState
import com.example.domain.StakesMode
import com.example.domain.StoryBeatKind
import com.example.domain.StoryChoice
import com.example.domain.StorySpeakerLine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.components.AttitudeReactionStrip
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.CodexModal
import com.example.ui.components.CommsChannelPill
import com.example.ui.components.FittedStill
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.StencilBadge
import com.example.ui.components.StoryStillKey
import com.example.ui.components.TelemetryStatBar
import com.example.ui.components.WingmanBadge
import com.example.ui.components.pilotPortraitRes
import com.example.ui.components.rememberIsPortraitDrawable
import com.example.ui.components.storyStillRes
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.PhosphorTint
import com.example.ui.theme.RustedSteel
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal
import kotlinx.coroutines.delay

@Composable
fun SortieStoryScreen(
    ledger: CampaignLedger,
    state: SortieStoryState,
    audioMuted: Boolean,
    onToggleMute: () -> Unit,
    onChoose: (StoryChoice) -> Unit,
    onSkipScene: () -> Unit = {},
    onProceedToWarRoom: () -> Unit,
    onAbortToHangar: () -> Unit,
    resumingFromCheckpoint: Boolean = false
) {
    val scrollState = rememberScrollState()
    var flashActive by remember { mutableStateOf(false) }
    var showPauseMenu by remember { mutableStateOf(false) }
    var showCodex by remember { mutableStateOf(false) }
    var beatRevealed by remember(state.currentBeat.id, state.beatIndex) { mutableStateOf(false) }

    LaunchedEffect(state.currentBeat.id, state.beatIndex) {
        beatRevealed = false
        scrollState.animateScrollTo(0)
        delay(220L)
        beatRevealed = true
    }

    LaunchedEffect(state.actionFlash) {
        if (state.actionFlash > 0) {
            flashActive = true
            delay(180L)
            flashActive = false
        }
    }

    val flashColor by animateColorAsState(
        targetValue = if (flashActive) AmberTelemetry.copy(alpha = 0.24f) else Color.Transparent,
        animationSpec = tween(180),
        label = "action_flash"
    )

    BackHandler {
        when {
            showCodex -> showCodex = false
            showPauseMenu -> showPauseMenu = false
            else -> showPauseMenu = true
        }
    }

    val activeLoadout = ledger.loadoutsByClass[ledger.activeMechClass]
        ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
    val isNonCombatScene = state.currentBeat.kind.isNonCombatScene
    val hullPct = (state.hull.toFloat() / state.maxHull.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isCriticalHull = !isNonCombatScene && hullPct < 0.45f
    val isPlayerBattered = !isNonCombatScene && hullPct < 0.55f
    val isEnemyBattered = !isNonCombatScene && state.enemyProgress >= 50
    val angle = state.currentBeat.cameraAngle
    val camScale by animateFloatAsState(angle.scale, tween(520), label = "cam_scale")
    val camPanX by animateFloatAsState(angle.panXFraction, tween(520), label = "cam_pan_x")
    val camPanY by animateFloatAsState(angle.panYFraction, tween(520), label = "cam_pan_y")
    val camTilt by animateFloatAsState(angle.tiltDeg, tween(520), label = "cam_tilt")

    val pulseTransition = rememberInfiniteTransition(label = "damage_pulse")
    val damagePulse by pulseTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "strobe_alpha"
    )
    val sparkPhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "spark_phase"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidCoal)
    ) {
        val containerMaxHeight = maxHeight
        val artworkBreathingHeight = (containerMaxHeight * if (isNonCombatScene) 0.34f else 0.26f)
            .coerceIn(120.dp, 250.dp)

        val currentStillRes = storyStillRes(state.currentBeat.stillKey)
        val isPortraitStill = rememberIsPortraitDrawable(currentStillRes)

        // 1. Edge-to-edge full-screen background cutscene still
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            AnimatedContent(
                targetState = state.currentBeat.stillKey,
                transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(260)) },
                label = "cutscene_still_transition",
                modifier = Modifier.fillMaxSize()
            ) { key ->
                val resId = storyStillRes(key)
                val keyIsPortrait = rememberIsPortraitDrawable(resId)
                val camLayer = Modifier.graphicsLayer {
                    scaleX = camScale
                    scaleY = camScale
                    translationX = size.width * camPanX
                    translationY = size.height * camPanY
                    rotationZ = camTilt
                }
                if (keyIsPortrait) {
                    BunkerImage(
                        resId = resId,
                        contentDescription = state.currentBeat.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(camLayer)
                    )
                } else {
                    FittedStill(
                        resId = resId,
                        contentDescription = state.currentBeat.title,
                        modifier = Modifier.fillMaxSize(),
                        backdropModifier = camLayer,
                        foregroundAlignment = Alignment.TopCenter,
                        imageModifier = Modifier
                            .fillMaxWidth()
                            .height(containerMaxHeight * 0.46f)
                    )
                }
            }

            // Subtle paint scheme echo on exterior combat stills
            if (!isNonCombatScene && angle != CameraAngle.COCKPIT_POV) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(activeLoadout.paintScheme.bodyHex).copy(alpha = 0.08f))
                )
            }

            // Dynamic battle-damage glass cracks, sparks, and emergency strobe on combat beats only
            if (!isNonCombatScene && hullPct < 0.72f) {
                val isHeavy = hullPct < 0.48f
                val isAlreadyDamagedStill = state.currentBeat.stillKey == StoryStillKey.COCKPIT_DAMAGED
                val crackAlpha = if (isAlreadyDamagedStill) 0.26f else if (isHeavy) 0.56f else 0.30f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                VoidCoal.copy(alpha = if (isHeavy) 0.46f else 0.24f)
                            ),
                            center = Offset(w * 0.5f, h * 0.35f),
                            radius = w * 0.85f
                        )
                    )
                    val crackColor = StencilCream.copy(alpha = crackAlpha)
                    val crackEdge = VoidCoal.copy(alpha = crackAlpha * 0.85f)
                    val p1 = Offset(w * 0.04f, h * 0.06f)
                    val p2 = Offset(w * 0.14f, h * 0.16f)
                    val p3 = Offset(w * 0.22f, h * 0.22f)
                    val p4 = Offset(w * 0.10f, h * 0.24f)
                    drawLine(crackEdge, p1, p2, strokeWidth = 3.0f, cap = StrokeCap.Round)
                    drawLine(crackColor, p1, p2, strokeWidth = 1.3f, cap = StrokeCap.Round)
                    drawLine(crackColor, p2, p3, strokeWidth = 1.0f, cap = StrokeCap.Round)
                    drawLine(crackColor, p2, p4, strokeWidth = 0.9f, cap = StrokeCap.Round)

                    if (isHeavy) {
                        val origin = Offset(w * 0.92f, h * 0.14f)
                        val spokes = listOf(
                            Offset(w * 0.78f, h * 0.07f),
                            Offset(w * 0.75f, h * 0.22f),
                            Offset(w * 0.84f, h * 0.32f),
                            Offset(w * 0.98f, h * 0.27f),
                            Offset(w * 0.96f, h * 0.05f)
                        )
                        spokes.forEach { end ->
                            drawLine(crackEdge, origin, end, strokeWidth = 2.8f, cap = StrokeCap.Round)
                            drawLine(crackColor, origin, end, strokeWidth = 1.2f, cap = StrokeCap.Round)
                        }
                        drawCircle(
                            color = crackColor.copy(alpha = crackAlpha * 0.55f),
                            radius = w * 0.06f,
                            center = origin,
                            style = Stroke(width = 1.0f)
                        )
                        drawRect(HazardRed.copy(alpha = damagePulse * 0.45f))
                        val sparkSeeds = listOf(0.18f to 0.48f, 0.34f to 0.38f, 0.72f to 0.35f, 0.86f to 0.28f)
                        sparkSeeds.forEachIndexed { idx, (sx, sy) ->
                            val t = (sparkPhase + idx * 0.23f) % 1f
                            val px = w * (sx + (idx % 2 * 2 - 1) * 0.05f * t)
                            val py = h * (sy - 0.12f * t)
                            val a = (1f - t) * 0.8f
                            drawLine(
                                color = AmberTelemetry.copy(alpha = a),
                                start = Offset(px, py),
                                end = Offset(px - 6f, py + 9f),
                                strokeWidth = 2.0f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // Action flash wash
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(flashColor)
            )

            // Smooth vertical dark gradient scrim so upper scene breathes and lower dialogue stays razor readable
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isPortraitStill) {
                            Brush.verticalGradient(
                                0.0f to VoidCoal.copy(alpha = 0.72f),
                                0.18f to VoidCoal.copy(alpha = 0.18f),
                                0.36f to VoidCoal.copy(alpha = 0.26f),
                                0.52f to VoidCoal.copy(alpha = 0.84f),
                                0.74f to VoidCoal.copy(alpha = 0.95f),
                                1.0f to VoidCoal
                            )
                        } else {
                            Brush.verticalGradient(
                                0.0f to VoidCoal.copy(alpha = 0.56f),
                                0.14f to VoidCoal.copy(alpha = 0.08f),
                                0.40f to VoidCoal.copy(alpha = 0.14f),
                                0.52f to VoidCoal.copy(alpha = 0.84f),
                                0.74f to VoidCoal.copy(alpha = 0.95f),
                                1.0f to VoidCoal
                            )
                        }
                    )
            )
        }

        // 2. Foreground Cutscene HUD + Bottom Dialogue / Choice Stack
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            // Compact Translucent Top HUD Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VoidCoal.copy(alpha = 0.78f))
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = { showPauseMenu = true },
                            modifier = Modifier.testTag("story_pause_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Open sortie pause menu",
                                tint = StencilCream
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.contract.title.uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                color = StencilCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val stageLabel = when {
                                state.finished -> "COMPLETE"
                                state.currentBeat.kind == StoryBeatKind.PRE_SORTIE_BRIEFING -> "BRIEFING"
                                state.currentBeat.kind == StoryBeatKind.POST_SORTIE_SCENE -> "POST-SORTIE"
                                else -> "BEAT ${state.beatIndex + 1}/${state.totalBeats}"
                            }
                            Text(
                                text = "${state.contract.company.shortCode} · $stageLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(state.contract.company.accentHex),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!state.finished && (isNonCombatScene || !beatRevealed)) {
                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable {
                                        if (!beatRevealed) {
                                            beatRevealed = true
                                        } else if (isNonCombatScene) {
                                            onSkipScene()
                                        }
                                    }
                                    .testTag("story_skip_button"),
                                color = VoidCoal.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.75f)),
                                shape = RoundedCornerShape(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isNonCombatScene && beatRevealed) "SKIP SCENE" else "SKIP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberTelemetry
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.FastForward,
                                        contentDescription = "Skip",
                                        tint = AmberTelemetry,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        } else if (!state.finished) {
                            StencilBadge(
                                text = "BEAT ${state.beatIndex + 1}/${state.totalBeats}",
                                color = AmberTelemetry,
                                backgroundColor = OliveDrabDeep.copy(alpha = 0.9f)
                            )
                        }
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.testTag("story_mute_button")
                        ) {
                            Icon(
                                imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (audioMuted) "Unmute audio" else "Mute audio",
                                tint = if (audioMuted) StencilMuted else AmberTelemetry
                            )
                        }
                    }
                }

                // Compact Combat Telemetry Strip — hidden on PRE_SORTIE_BRIEFING and POST_SORTIE_SCENE
                if (!isNonCombatScene && !state.finished) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(Modifier.weight(1f)) {
                                TelemetryStatBar(
                                    "HULL",
                                    "${state.hull}/${state.maxHull}",
                                    state.hull.toFloat() / state.maxHull.coerceAtLeast(1),
                                    if (state.hull < state.maxHull * 0.35f) HazardRed else PhosphorGreen
                                )
                            }
                            Box(Modifier.weight(1f)) {
                                TelemetryStatBar(
                                    "HEAT",
                                    "${state.heat}/${state.heatCap}",
                                    state.heat.toFloat() / state.heatCap.coerceAtLeast(1),
                                    if (state.heat > state.heatCap * 0.72f) HazardRed else AmberTelemetry
                                )
                            }
                            Box(Modifier.weight(1f)) {
                                TelemetryStatBar(
                                    "AMMO",
                                    "${state.ammo}/${state.maxAmmo}",
                                    state.ammo.toFloat() / state.maxAmmo.coerceAtLeast(1),
                                    StencilCream
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                StencilBadge(
                                    text = "${ledger.callsign} // ${ledger.activeMechClass.chassisCode}",
                                    color = StencilCream,
                                    backgroundColor = OliveDrabDeep.copy(alpha = 0.85f)
                                )
                                state.currentBeat.withWingmanCallsign?.let { wing ->
                                    StencilBadge(
                                        text = "WITH $wing",
                                        color = PhosphorGreen,
                                        backgroundColor = VoidCoal.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            if (isCriticalHull) {
                                StencilBadge(
                                    text = "HULL CRITICAL",
                                    color = HazardRed,
                                    backgroundColor = Color(0xFF2B1310).copy(alpha = 0.95f)
                                )
                            } else {
                                StencilBadge(
                                    text = "OBJ ${state.enemyProgress}%",
                                    color = AmberTelemetry,
                                    backgroundColor = VoidCoal.copy(alpha = 0.9f)
                                )
                            }
                        }

                        if (state.bossSubsystems.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                state.bossSubsystems.forEach { sub ->
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        color = if (sub.intact) Color(0xFF2B1714) else PhosphorTint,
                                        border = BorderStroke(1.dp, if (sub.intact) HazardRed else PhosphorGreen),
                                        shape = RoundedCornerShape(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                sub.code,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (sub.intact) HazardRed else PhosphorGreen
                                            )
                                            Text(
                                                if (sub.intact) "ACTIVE" else "DOWN",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StencilCream
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                HazardStripeRule()
                AnimatedVisibility(
                    visible = resumingFromCheckpoint,
                    enter = fadeIn(tween(220)),
                    exit = fadeOut(tween(420))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(OliveDrabDeep.copy(alpha = 0.94f))
                            .border(1.dp, AmberTelemetry.copy(alpha = 0.6f))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("resuming_checkpoint_banner"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "RESUMING FROM CHECKPOINT",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberTelemetry
                        )
                    }
                }
            }

            // Scrollable Cutscene Dialogue & Choice Region
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Transparent breathing room so full-screen cutscene illustration shines above
                Spacer(Modifier.height(artworkBreathingHeight))

                // Location Banner + Beat Title
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StencilBadge(
                            text = state.currentBeat.locationBanner,
                            color = if (state.contract.hasBoss && !isNonCombatScene) HazardRed else AmberTelemetry,
                            backgroundColor = VoidCoal.copy(alpha = 0.88f)
                        )
                        CommsChannelPill(
                            mode = state.currentBeat.commsMode,
                            patchedCount = state.currentBeat.patchedInIds.size
                        )
                    }
                    Text(
                        text = state.currentBeat.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = StencilCream
                    )
                }

                // Previous Action Outcome Banner
                if (!state.lastResolutionLine.isNullOrBlank()) {
                    Surface(
                        color = VoidCoal.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, RustedSteel.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isNonCombatScene) "PREVIOUS EXCHANGE" else "LAST ACTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberTelemetry
                            )
                            Text(
                                text = state.lastResolutionLine,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                color = StencilCream
                            )
                            state.lastResolutionSpeaker?.let { sp ->
                                SpeakerDialogueRow(
                                    line = sp,
                                    isDamaged = if (sp.isEnemy) isEnemyBattered else isPlayerBattered,
                                    isWingman = ledger.isWingman(sp.speakerId)
                                )
                            }
                            state.hackAlertLine?.let { alert ->
                                SpeakerDialogueRow(line = alert)
                            }
                            if (state.recentReactions.isNotEmpty() || state.wingmanChangedNotice != null) {
                                AttitudeReactionStrip(
                                    reactions = state.recentReactions,
                                    wingmanNotice = state.wingmanChangedNotice
                                )
                            }
                        }
                    }
                }

                // Main Cutscene Narration & Speaker Dialogue
                if (!state.finished) {
                    Surface(
                        color = VoidCoal.copy(alpha = 0.92f),
                        border = BorderStroke(
                            1.dp,
                            if (state.contract.hasBoss && !isNonCombatScene) {
                                HazardRed.copy(alpha = 0.75f)
                            } else {
                                SteelBorder
                            }
                        ),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !beatRevealed) { beatRevealed = true }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = state.currentBeat.narration,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = StencilCream
                            )
                            AnimatedVisibility(visible = beatRevealed && state.currentBeat.dialogueLines.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.currentBeat.dialogueLines.forEach { ln ->
                                        SpeakerDialogueRow(
                                            line = ln,
                                            isDamaged = if (ln.isEnemy) isEnemyBattered else isPlayerBattered,
                                            isWingman = ledger.isWingman(ln.speakerId)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Squad Actions (combat beats only; clean grammar, no quotes on third-person actions)
                    if (!isNonCombatScene && state.currentBeat.wingmanActions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "SQUAD ACTIONS",
                                style = MaterialTheme.typography.labelSmall,
                                color = PhosphorGreen
                            )
                            state.currentBeat.wingmanActions.forEach { action ->
                                WingmanActionCard(
                                    action = action,
                                    isDamaged = hullPct < 0.52f,
                                    isWingman = ledger.isWingman(action.companionId)
                                )
                            }
                        }
                    }

                    // Mass Effect-Style Touch Reply / Choice Bars
                    Text(
                        text = if (isNonCombatScene) "YOUR RESPONSE" else "CHOOSE YOUR ACTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberTelemetry,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.currentBeat.choices.forEach { ch ->
                            CutsceneChoiceCard(
                                choice = ch,
                                onClick = { onChoose(ch) }
                            )
                        }
                    }
                } else {
                    // Sortie Resolution Card -> Enter War Room Debrief
                    val accent = when {
                        state.playerKia || !state.victory -> HazardRed
                        else -> PhosphorGreen
                    }
                    BunkerPanel(
                        title = when {
                            state.playerKia -> "SIGNAL LOST // KIA"
                            state.playerEjected -> "CANOPY SEPARATION // EJECTED"
                            else -> "SECTOR SECURED // RTB"
                        },
                        accentColor = accent,
                        rightTag = "${state.enemiesDown} DOWN · ${state.dronesIntercepted} DRONES"
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (state.victory) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = accent
                            )
                            Text(
                                text = when {
                                    state.playerKia -> "No chute pulse detected. The brokerage shuts Bay 02 behind your frame."
                                    state.playerEjected -> "Rescue rig pulled your chute out of ash fog. Your mech did not make it home."
                                    else -> "Hostiles cleared. Head into the War Room to face ${state.contract.company.displayName}'s response and talk with the crew."
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                color = StencilCream
                            )
                        }
                        if (state.clueDiscovered != null) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = AmberTint,
                                border = BorderStroke(1.dp, AmberTelemetry),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "INTERCEPTED CLUE: ${state.clueDiscovered.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberTelemetry,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onProceedToWarRoom,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("enter_war_room_button"),
                            shape = RoundedCornerShape(3.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberTelemetry,
                                contentColor = VoidCoal
                            )
                        ) {
                            Text("ENTER WAR ROOM DEBRIEF", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        // 3. Sortie Pause Menu Overlay
        if (showPauseMenu) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidCoal.copy(alpha = 0.88f))
                    .clickable(onClick = { showPauseMenu = false }),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .clickable(enabled = false, onClick = {}),
                    color = BunkerObsidian,
                    border = BorderStroke(1.5.dp, AmberTelemetry),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "SORTIE PAUSED",
                            style = MaterialTheme.typography.headlineSmall,
                            color = AmberTelemetry
                        )
                        Text(
                            text = "${state.contract.code} · ${state.contract.title} (BEAT ${state.beatIndex + 1}/${state.totalBeats})",
                            style = MaterialTheme.typography.labelSmall,
                            color = StencilMuted
                        )
                        val savedMs = ledger.lastSavedAtMs.takeIf { it > 0L } ?: ledger.lastSavedMs
                        val savedTimeText = remember(savedMs) {
                            if (savedMs > 0L) SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(savedMs))
                            else "--:--"
                        }
                        val saveLabel = ledger.lastSaveLabel.ifBlank { "HANGAR" }
                        val stakesSaveNote = when (ledger.mode) {
                            StakesMode.CONTRACTOR -> "Contractor: auto-checkpoints between beats."
                            StakesMode.MANUAL_EJECT -> "Manual Eject: checkpoints at sortie start, midpoint, and debrief."
                            StakesMode.IRONMAN -> "Ironman: every choice writes immediately."
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VoidCoal, RoundedCornerShape(3.dp))
                                .border(1.dp, SteelBorder, RoundedCornerShape(3.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "LAST SAVED  $savedTimeText · $saveLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = PhosphorGreen,
                                modifier = Modifier.testTag("pause_last_saved_label")
                            )
                            Text(
                                text = stakesSaveNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = StencilMuted
                            )
                        }
                        HazardStripeRule()
                        Button(
                            onClick = { showPauseMenu = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_resume_button"),
                            shape = RoundedCornerShape(3.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberTelemetry,
                                contentColor = VoidCoal
                            )
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("RESUME SORTIE", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                showPauseMenu = false
                                showCodex = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_codex_button"),
                            shape = RoundedCornerShape(3.dp),
                            border = BorderStroke(1.dp, PhosphorGreen)
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, tint = PhosphorGreen)
                            Spacer(Modifier.width(8.dp))
                            Text("FIELD CODEX", style = MaterialTheme.typography.labelLarge, color = PhosphorGreen)
                        }
                        OutlinedButton(
                            onClick = onToggleMute,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_mute_button"),
                            shape = RoundedCornerShape(3.dp),
                            border = BorderStroke(1.dp, SteelBorder)
                        ) {
                            Icon(
                                imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = StencilCream
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (audioMuted) "AUDIO: MUTED" else "AUDIO: ACTIVE",
                                style = MaterialTheme.typography.labelLarge,
                                color = StencilCream
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                showPauseMenu = false
                                onAbortToHangar()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pause_abort_button"),
                            shape = RoundedCornerShape(3.dp),
                            border = BorderStroke(1.dp, HazardRed)
                        ) {
                            Text("RETURN TO HANGAR", style = MaterialTheme.typography.labelLarge, color = HazardRed)
                        }
                    }
                }
            }
        }

        // 4. Field Codex Modal (accessible mid-sortie via Pause Menu)
        if (showCodex) {
            CodexModal(
                ledger = ledger,
                activeFlags = ledger.storyFlags + state.pendingStoryFlags,
                onDismiss = { showCodex = false }
            )
        }
    }
}

@Composable
private fun CutsceneChoiceCard(
    choice: StoryChoice,
    onClick: () -> Unit
) {
    val tagsUpper = choice.methodTags.map { it.uppercase() }
    val accent = when {
        choice.triggersEject || tagsUpper.any { it.contains("BRUTAL") || it.contains("AGGRESSIVE") || it.contains("EXECUTE") || it.contains("CRUSH") } -> HazardRed
        tagsUpper.any { it.contains("CLEAN") || it.contains("DISCIPLINED") || it.contains("SURGICAL") || it.contains("SPARE") || it.contains("STEALTH") } -> PhosphorGreen
        else -> AmberTelemetry
    }
    val containerColor = when {
        choice.triggersEject -> Color(0xFF2B1714)
        else -> OliveDrabDeep.copy(alpha = 0.94f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .testTag("story_choice_${choice.id}"),
        color = containerColor,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = choice.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = StencilCream
                    )
                    if (choice.subtext.isNotBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = choice.subtext,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = StencilMuted
                        )
                    }
                }
                StencilBadge(
                    text = choice.actionBadge,
                    color = accent,
                    backgroundColor = VoidCoal
                )
            }
        }
    }
}

@Composable
fun SpeakerDialogueRow(line: StorySpeakerLine, isDamaged: Boolean = false, isWingman: Boolean = false) {
    val accent = if (isDamaged && !line.isEnemy) HazardRed else Color(line.accentHex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (line.isEnemy) Color(0xFF211412) else BunkerObsidian.copy(alpha = 0.92f), RoundedCornerShape(3.dp))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(3.dp))
                .border(if (isDamaged) 1.5.dp else 1.dp, if (isDamaged) HazardRed else accent, RoundedCornerShape(3.dp))
        ) {
            BunkerImage(
                resId = pilotPortraitRes(line.speakerId.ifBlank { line.speakerName }, isDamaged = isDamaged),
                contentDescription = if (isDamaged) "${line.speakerName} (battered)" else line.speakerName,
                modifier = Modifier.fillMaxSize()
            )
            if (isDamaged) {
                Text(
                    text = "DMG",
                    style = MaterialTheme.typography.labelSmall,
                    color = StencilCream,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(HazardRed.copy(alpha = 0.9f))
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(line.speakerName, style = MaterialTheme.typography.labelMedium, color = accent)
                    if (isWingman) {
                        WingmanBadge()
                    }
                }
                Text(line.roleLabel, style = MaterialTheme.typography.labelSmall, color = StencilMuted)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = line.text,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = StencilCream
            )
        }
    }
}

@Composable
private fun WingmanActionCard(action: AutonomousWingmanCallout, isDamaged: Boolean = false, isWingman: Boolean = false) {
    val accent = Color(action.accentHex)
    val cleanDetail = action.actionDetail.trim().removeSurrounding("\"").trim()
    Surface(
        color = if (action.isDefiant) PhosphorTint.copy(alpha = 0.92f) else Color(0xFF171C17).copy(alpha = 0.92f),
        border = BorderStroke(
            1.dp,
            if (isDamaged) HazardRed.copy(alpha = 0.75f)
            else if (isWingman) AmberTelemetry.copy(alpha = 0.85f)
            else accent.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(9.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .border(
                        1.dp,
                        if (isDamaged) HazardRed else if (isWingman) AmberTelemetry else accent,
                        RoundedCornerShape(3.dp)
                    )
            ) {
                BunkerImage(
                    resId = pilotPortraitRes(action.companionId, isDamaged = isDamaged),
                    contentDescription = if (isDamaged) "${action.callsign} (battered)" else action.callsign,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = action.callsign,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isWingman) AmberTelemetry else accent
                    )
                    if (isWingman) {
                        WingmanBadge()
                    }
                    StencilBadge(text = action.personalityTag, color = accent, backgroundColor = VoidCoal)
                }
                Text(action.actionTitle, style = MaterialTheme.typography.titleSmall, color = StencilCream)
                Text(
                    text = cleanDetail,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = StencilMuted
                )
            }
        }
    }
}
