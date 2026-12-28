package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AutonomousWingmanCallout
import com.example.domain.CameraAngle
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.ShopCatalog
import com.example.domain.SortieStoryState
import com.example.domain.StoryChoice
import com.example.domain.StorySpeakerLine
import com.example.ui.components.AttitudeReactionStrip
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.CommsChannelPill
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.StencilBadge
import com.example.ui.components.StoryStillKey
import com.example.ui.components.TelemetryStatBar
import com.example.ui.components.WingmanBadge
import com.example.ui.components.pilotPortraitRes
import com.example.ui.components.storyStillRes
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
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
    onProceedToWarRoom: () -> Unit,
    onAbortToHangar: () -> Unit
) {
    val scrollState = rememberScrollState()
    var flashActive by remember { mutableStateOf(false) }

    LaunchedEffect(state.actionFlash) {
        if (state.actionFlash > 0) {
            flashActive = true
            delay(180L)
            flashActive = false
            scrollState.animateScrollTo(0)
        }
    }

    val flashColor by animateColorAsState(
        targetValue = if (flashActive) AmberTelemetry.copy(alpha = 0.28f) else Color.Transparent,
        animationSpec = tween(180),
        label = "action_flash"
    )

    BackHandler {
        onAbortToHangar()
    }

    val activeLoadout = ledger.loadoutsByClass[ledger.activeMechClass]
        ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
    val derived = remember(activeLoadout) { CatalogData.deriveStats(activeLoadout) }
    val armorMod = remember(activeLoadout.armorId) {
        CatalogData.ARMORS.firstOrNull { it.id == activeLoadout.armorId } ?: CatalogData.ARMORS.first()
    }
    val reactorMod = remember(activeLoadout.reactorId) {
        CatalogData.REACTORS.firstOrNull { it.id == activeLoadout.reactorId } ?: CatalogData.REACTORS.first()
    }
    val hullPct = (state.hull.toFloat() / state.maxHull.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isCriticalHull = hullPct < 0.45f
    val isPlayerBattered = hullPct < 0.55f
    val isEnemyBattered = state.enemyProgress >= 50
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BunkerObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            // Compact Top Ops Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VoidCoal)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onAbortToHangar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return to Hangar",
                            tint = StencilMuted
                        )
                    }
                    Column {
                        Text(
                            state.contract.title.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = StencilCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${state.contract.company.shortCode} · ${if (state.finished) "COMPLETE" else "BEAT ${state.beatIndex + 1}/${state.totalBeats}"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(state.contract.company.accentHex)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StencilBadge(
                        text = state.currentBeat.sourceBadge,
                        color = if (state.currentBeat.sourceBadge == "GEMINI AI DM") PhosphorGreen else AmberTelemetry,
                        backgroundColor = OliveDrabDeep
                    )
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("story_mute_button")
                    ) {
                        Icon(
                            if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (audioMuted) "Unmute audio" else "Mute audio",
                            tint = if (audioMuted) StencilMuted else AmberTelemetry
                        )
                    }
                }
            }
            HazardStripeRule()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Full-Bleed Action Still with Animated Camera Angle + Paint Coat Tint + Dynamic Damage Overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.2f)
                        .background(VoidCoal)
                        .clipToBounds()
                ) {
                    AnimatedContent(
                        targetState = state.currentBeat.stillKey,
                        transitionSpec = { fadeIn(tween(420)) togetherWith fadeOut(tween(260)) },
                        label = "still_transition",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = camScale
                                scaleY = camScale
                                translationX = size.width * camPanX
                                translationY = size.height * camPanY
                                rotationZ = camTilt
                            }
                    ) { key ->
                        BunkerImage(
                            resId = storyStillRes(key),
                            contentDescription = state.currentBeat.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // Subtle tint echoing pilot's custom paint scheme (muted on cockpit interior views)
                    if (angle != CameraAngle.COCKPIT_POV) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(activeLoadout.paintScheme.bodyHex).copy(alpha = 0.10f))
                        )
                    }
                    // Dynamic battle-damage overlay (hairline cracks < 72%, spiderweb + sparks + strobe < 48%)
                    if (hullPct < 0.72f) {
                        val isHeavy = hullPct < 0.48f
                        val isAlreadyDamagedStill = state.currentBeat.stillKey == StoryStillKey.COCKPIT_DAMAGED
                        val crackAlpha = if (isAlreadyDamagedStill) 0.28f else if (isHeavy) 0.62f else 0.34f
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // Subtle soot vignette on corners
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.Transparent, VoidCoal.copy(alpha = if (isHeavy) 0.48f else 0.26f)),
                                    center = Offset(w * 0.5f, h * 0.48f),
                                    radius = w * 0.72f
                                )
                            )
                            // Hairline fracture from top-left
                            val crackColor = StencilCream.copy(alpha = crackAlpha)
                            val crackEdge = VoidCoal.copy(alpha = crackAlpha * 0.85f)
                            val p1 = Offset(w * 0.04f, h * 0.03f)
                            val p2 = Offset(w * 0.14f, h * 0.19f)
                            val p3 = Offset(w * 0.21f, h * 0.27f)
                            val p4 = Offset(w * 0.11f, h * 0.32f)
                            drawLine(crackEdge, p1, p2, strokeWidth = 3.2f, cap = StrokeCap.Round)
                            drawLine(crackColor, p1, p2, strokeWidth = 1.4f, cap = StrokeCap.Round)
                            drawLine(crackColor, p2, p3, strokeWidth = 1.1f, cap = StrokeCap.Round)
                            drawLine(crackColor, p2, p4, strokeWidth = 0.9f, cap = StrokeCap.Round)

                            if (isHeavy) {
                                // Spiderweb corner crack (top-right)
                                val origin = Offset(w * 0.92f, h * 0.14f)
                                val spokes = listOf(
                                    Offset(w * 0.78f, h * 0.04f),
                                    Offset(w * 0.74f, h * 0.26f),
                                    Offset(w * 0.83f, h * 0.42f),
                                    Offset(w * 0.98f, h * 0.34f),
                                    Offset(w * 0.96f, h * 0.02f)
                                )
                                spokes.forEach { end ->
                                    drawLine(crackEdge, origin, end, strokeWidth = 3.0f, cap = StrokeCap.Round)
                                    drawLine(crackColor, origin, end, strokeWidth = 1.3f, cap = StrokeCap.Round)
                                }
                                drawCircle(
                                    color = crackColor.copy(alpha = crackAlpha * 0.6f),
                                    radius = w * 0.06f,
                                    center = origin,
                                    style = Stroke(width = 1.0f)
                                )
                                // Subtle crimson emergency strobe wash
                                drawRect(HazardRed.copy(alpha = damagePulse * 0.55f))
                                // Drifting amber sparks
                                val sparkSeeds = listOf(0.18f to 0.78f, 0.34f to 0.62f, 0.72f to 0.55f, 0.86f to 0.42f, 0.56f to 0.80f)
                                sparkSeeds.forEachIndexed { idx, (sx, sy) ->
                                    val t = (sparkPhase + idx * 0.21f) % 1f
                                    val px = w * (sx + (idx % 2 * 2 - 1) * 0.06f * t)
                                    val py = h * (sy - 0.18f * t)
                                    val a = (1f - t) * 0.85f
                                    drawLine(
                                        color = AmberTelemetry.copy(alpha = a),
                                        start = Offset(px, py),
                                        end = Offset(px - 6f, py + 9f),
                                        strokeWidth = 2.2f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(flashColor)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        VoidCoal.copy(alpha = 0.28f),
                                        Color.Transparent,
                                        VoidCoal.copy(alpha = 0.38f),
                                        BunkerObsidian.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )
                    // Top cinema metadata chips (camera angle, wingman presence, cockpit brand, critical hull)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            StencilBadge(
                                text = angle.label,
                                color = StencilCream,
                                backgroundColor = VoidCoal.copy(alpha = 0.82f)
                            )
                            state.currentBeat.withWingmanCallsign?.let { wing ->
                                StencilBadge(
                                    text = "WITH $wing",
                                    color = PhosphorGreen,
                                    backgroundColor = VoidCoal.copy(alpha = 0.86f)
                                )
                            }
                            if (angle == CameraAngle.COCKPIT_POV) {
                                StencilBadge(
                                    text = "${activeLoadout.cockpitBrand.shortCode} CAB",
                                    color = Color(activeLoadout.cockpitBrand.accentHex),
                                    backgroundColor = VoidCoal.copy(alpha = 0.86f)
                                )
                            }
                        }
                        if (isCriticalHull) {
                            StencilBadge(
                                text = "HULL CRITICAL",
                                color = HazardRed,
                                backgroundColor = Color(0xFF2B1310).copy(alpha = 0.92f)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        StencilBadge(
                            text = state.currentBeat.locationBanner,
                            color = if (state.contract.hasBoss) HazardRed else AmberTelemetry,
                            backgroundColor = VoidCoal.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.currentBeat.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = StencilCream
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Consistent Custom Build Telemetry Plate — keeps player's exact build visible every beat
                    Surface(
                        color = OliveDrabDeep,
                        border = BorderStroke(1.dp, Color(activeLoadout.paintScheme.trimHex).copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(Color(activeLoadout.paintScheme.bodyHex), RoundedCornerShape(2.dp))
                                            .border(2.dp, Color(activeLoadout.paintScheme.trimHex), RoundedCornerShape(2.dp))
                                    )
                                    Column {
                                        Text(
                                            "${ledger.callsign} // ${ledger.activeMechClass.chassisCode}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = StencilCream
                                        )
                                        Text(
                                            "${activeLoadout.paintScheme.label.uppercase()} · ${derived.primary.name} + ${derived.secondary.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StencilMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                StencilBadge(
                                    text = "PD ${derived.pdRating}",
                                    color = AmberTelemetry,
                                    backgroundColor = VoidCoal
                                )
                            }
                            Text(
                                "${armorMod.name} · ${reactorMod.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(activeLoadout.paintScheme.trimHex),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val headShort = ShopCatalog.BY_ID[activeLoadout.headId]?.name?.substringBefore(' ') ?: "STD"
                            val ckShort = ShopCatalog.BY_ID[activeLoadout.cockpitId]?.name?.substringBefore(' ') ?: "STD"
                            val legShort = ShopCatalog.BY_ID[activeLoadout.legsId]?.name?.substringBefore(' ') ?: "STD"
                            val genShort = ShopCatalog.BY_ID[activeLoadout.generatorId]?.name?.substringBefore(' ') ?: "STD"
                            Text(
                                "RIG: HD $headShort · CK $ckShort · LG $legShort · GN $genShort",
                                style = MaterialTheme.typography.labelSmall,
                                color = StencilMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        }
                    }

                    // Boss Subsystem Telemetry (Act 4F only)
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
                                    Column(
                                        modifier = Modifier.padding(7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            sub.code,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (sub.intact) HazardRed else PhosphorGreen
                                        )
                                        Text(
                                            if (sub.intact) "ACTIVE" else "CRIPPLED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StencilCream
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Previous Action Outcome Banner
                    if (!state.lastResolutionLine.isNullOrBlank()) {
                        Surface(
                            color = VoidCoal,
                            border = BorderStroke(1.dp, RustedSteel.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("LAST ACTION", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                                Text(state.lastResolutionLine, style = MaterialTheme.typography.bodySmall, color = StencilCream)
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

                    // Autonomous Wingman Action Cards
                    if (state.currentBeat.wingmanActions.isNotEmpty() && !state.finished) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "AUTONOMOUS SQUAD ACTIONS",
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

                    // Main Narrative & Multi-Speaker Dialogue Beat
                    if (!state.finished) {
                        BunkerPanel(
                            title = if (state.contract.hasBoss && state.beatIndex == 3) "PRIORITY OVERRIDE" else "SITUATION",
                            accentColor = if (state.contract.hasBoss) HazardRed else AmberTelemetry,
                            rightTag = if (state.isAiEnriching) "UPDATING..." else "OBJ ${state.enemyProgress}%"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CommsChannelPill(
                                    mode = state.currentBeat.commsMode,
                                    patchedCount = state.currentBeat.patchedInIds.size
                                )
                                Text(
                                    state.currentBeat.commsMode.accessNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StencilMuted
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                state.currentBeat.narration,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StencilCream
                            )
                            if (state.currentBeat.dialogueLines.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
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

                        // Branching Choice Cards
                        Text(
                            "CHOOSE YOUR ACTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberTelemetry,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.currentBeat.choices.forEach { ch ->
                                val isEject = ch.triggersEject
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onChoose(ch) }
                                        .testTag("story_choice_${ch.id}"),
                                    color = if (isEject) Color(0xFF2B1714) else OliveDrabDeep,
                                    border = BorderStroke(1.dp, if (isEject) HazardRed else AmberTelemetry.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isEject) Icons.Filled.Warning else Icons.Filled.GpsFixed,
                                            contentDescription = null,
                                            tint = if (isEject) HazardRed else AmberTelemetry,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                ch.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = StencilCream
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                ch.subtext,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = StencilMuted
                                            )
                                        }
                                        StencilBadge(
                                            text = ch.actionBadge,
                                            color = if (isEject) HazardRed else AmberTelemetry,
                                            backgroundColor = VoidCoal
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Sortie Resolution Card -> Proceed to War Room Debrief!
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
                                    style = MaterialTheme.typography.bodyMedium,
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
                                        "INTERCEPTED CLUE: ${state.clueDiscovered.title}",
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

                    Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                }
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
            .background(if (line.isEnemy) Color(0xFF211412) else VoidCoal, RoundedCornerShape(3.dp))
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
                line.text,
                style = MaterialTheme.typography.bodySmall,
                color = StencilCream
            )
        }
    }
}

@Composable
private fun WingmanActionCard(action: AutonomousWingmanCallout, isDamaged: Boolean = false, isWingman: Boolean = false) {
    val accent = Color(action.accentHex)
    Surface(
        color = if (action.isDefiant) PhosphorTint else Color(0xFF171C17),
        border = BorderStroke(1.dp, if (isDamaged) HazardRed.copy(alpha = 0.75f) else if (isWingman) AmberTelemetry.copy(alpha = 0.85f) else accent.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .border(1.dp, if (isDamaged) HazardRed else if (isWingman) AmberTelemetry else accent, RoundedCornerShape(3.dp))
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
                    Text(action.callsign, style = MaterialTheme.typography.labelMedium, color = if (isWingman) AmberTelemetry else accent)
                    if (isWingman) {
                        WingmanBadge()
                    }
                    StencilBadge(text = action.personalityTag, color = accent, backgroundColor = VoidCoal)
                }
                Text(action.actionTitle, style = MaterialTheme.typography.titleSmall, color = StencilCream)
                Text(
                    action.actionDetail,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = StencilMuted
                )
            }
        }
    }
}
