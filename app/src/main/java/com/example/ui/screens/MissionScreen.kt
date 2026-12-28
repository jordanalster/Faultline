package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CameraMode
import com.example.domain.CatalogData
import com.example.domain.CommsReplyChoice
import com.example.domain.EndingChoice
import com.example.domain.MissionPhase
import com.example.domain.MissionSummary
import com.example.domain.OrderAction
import com.example.domain.UnitOrder
import com.example.domain.UnitTeam
import com.example.domain.Vec2
import com.example.simulation.CombatEngine
import com.example.simulation.MissionSimState
import com.example.ui.components.BunkerPanel
import com.example.ui.components.CockpitCamCanvas
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.StencilBadge
import com.example.ui.components.TacticalMapCanvas
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

@Composable
fun MissionScreen(
    sim: MissionSimState,
    phase: MissionPhase,
    cameraMode: CameraMode,
    selectedUnitId: String?,
    watchFromCockpit: Boolean,
    pendingSummary: MissionSummary?,
    audioMuted: Boolean,
    onToggleMute: () -> Unit,
    onSelectUnit: (String) -> Unit,
    onMapTap: (Vec2) -> Unit,
    onWaypointDrag: (Vec2) -> Unit,
    onSelectAction: (OrderAction) -> Unit,
    onToggleCockpit: () -> Unit,
    onCycleCamera: () -> Unit,
    onEngage: () -> Unit,
    onCommsReply: (CommsReplyChoice) -> Unit,
    onOpenReplay: () -> Unit,
    onReturnToHangar: (EndingChoice?) -> Unit
) {
    var showFieldGuide by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showFieldGuide -> showFieldGuide = false
            phase == MissionPhase.PLANNING -> onReturnToHangar(null)
        }
    }

    val selectedUnit = sim.units.firstOrNull { it.id == selectedUnitId }
        ?: sim.units.firstOrNull { it.isPlayerControlled }
    val selectedOrder = selectedUnit?.let { sim.orders[it.id] } ?: UnitOrder()
    val availableActions = remember(selectedUnit?.id, selectedUnit?.hasPileSpike, selectedUnit?.mechClass, selectedUnit?.hasSiegeCannon) {
        OrderAction.availableFor(selectedUnit)
    }
    val targetEnemy = selectedOrder.targetUnitId
        ?.let { tid -> sim.units.firstOrNull { it.id == tid && it.isActive } }
        ?: sim.units.firstOrNull { it.team != UnitTeam.PLAYER && it.isActive }
    val targetSubsystem = if (targetEnemy?.isBoss == true && selectedOrder.targetSubsystemId != null) {
        targetEnemy.subsystems.firstOrNull { it.id == selectedOrder.targetSubsystemId && !it.destroyed }
    } else null
    val liveOdds = if (selectedUnit != null && targetEnemy != null && selectedUnit.isActive) {
        CombatEngine.computeShotOdds(
            selectedUnit,
            targetEnemy,
            sim.buildings,
            isPileSpike = selectedOrder.action == OrderAction.PILE_SPIKE
        )
    } else null

    val showCockpitCanvas = (phase == MissionPhase.EXECUTING && watchFromCockpit) || cameraMode == CameraMode.COCKPIT

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BunkerObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Combat Telemetry Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VoidCoal)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${sim.contract.code}  //  TURN 0${sim.turnNumber}",
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberTelemetry
                )
                Text(
                    when (phase) {
                        MissionPhase.PLANNING -> "PLANNING — TAP ENEMY / WALL / COVER"
                        MissionPhase.COMMS_PAUSE -> "COMMS INTERRUPT — SORTIE PAUSED"
                        else -> "SIMULTANEOUS EXECUTION BURST"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when (phase) {
                        MissionPhase.EXECUTING -> HazardRed
                        MissionPhase.COMMS_PAUSE -> AmberTelemetry
                        else -> PhosphorGreen
                    }
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("mission_mute_button")
                ) {
                    Icon(
                        if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (audioMuted) "Unmute audio" else "Mute audio",
                        tint = if (audioMuted) StencilMuted else AmberTelemetry
                    )
                }
                IconButton(
                    onClick = { showFieldGuide = true },
                    modifier = Modifier.testTag("field_guide_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Tactical Field Guide",
                        tint = AmberTelemetry
                    )
                }
                Surface(
                    modifier = Modifier
                        .clickable { onToggleCockpit() }
                        .testTag("watch_cockpit_toggle"),
                    color = if (watchFromCockpit) AmberTelemetry else OliveDrab,
                    border = BorderStroke(1.dp, AmberTelemetry),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Visibility,
                            contentDescription = stringResource(R.string.cd_watch_cockpit),
                            tint = if (watchFromCockpit) VoidCoal else AmberTelemetry,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            if (watchFromCockpit) "COCKPIT ON" else "COCKPIT",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (watchFromCockpit) VoidCoal else StencilCream
                        )
                    }
                }
            }
        }
        HazardStripeRule()

        // Main Viewport: Tactical Map OR Armored Cockpit Cam
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (showCockpitCanvas) {
                CockpitCamCanvas(
                    cameraUnit = selectedUnit,
                    units = sim.units,
                    buildings = sim.buildings,
                    drones = sim.drones,
                    emIntensity = sim.contract.emIntensity,
                    screenShake = sim.screenShake,
                    subtitle = sim.subtitle,
                    timeSec = sim.totalElapsedSec,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                TacticalMapCanvas(
                    units = sim.units,
                    buildings = sim.buildings,
                    drones = sim.drones,
                    projectiles = sim.projectiles,
                    particles = sim.particles,
                    telegraphedZones = sim.telegraphedZones,
                    orders = sim.orders,
                    selectedUnitId = selectedUnit?.id,
                    cameraMode = cameraMode,
                    isPlanning = phase == MissionPhase.PLANNING,
                    isMegastructure = sim.contract.isMegastructure,
                    screenShake = sim.screenShake,
                    scorchDecals = sim.scorchDecals,
                    callouts = sim.callouts,
                    selectedSubsystemId = selectedOrder.targetSubsystemId,
                    contractAct = sim.contract.act,
                    onMapTap = onMapTap,
                    onWaypointDrag = onWaypointDrag,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Camera mode badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clickable { onCycleCamera() },
                color = VoidCoal.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, SteelBorder),
                shape = RoundedCornerShape(2.dp)
            ) {
                Text(
                    if (showCockpitCanvas) "VIEW: COCKPIT CAM" else "VIEW: ${cameraMode.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberTelemetry,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            // Live radio subtitle strip (when in overhead mode)
            if (!showCockpitCanvas && sim.subtitle != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .fillMaxWidth(0.68f),
                    color = VoidCoal.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(sim.subtitle.accentHex)),
                    shape = RoundedCornerShape(2.dp)
                ) {
                    Text(
                        "${sim.subtitle.speaker}: ${sim.subtitle.text}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StencilCream,
                        modifier = Modifier.padding(8.dp),
                        maxLines = 2
                    )
                }
            }

            // Transparent Bounded RNG Odds Pill + Directional Cover Status (Planning)
            if (phase == MissionPhase.PLANNING && liveOdds != null && targetEnemy != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp),
                    color = VoidCoal.copy(alpha = 0.93f),
                    border = BorderStroke(
                        1.dp,
                        when {
                            liveOdds.flanked -> HazardRed
                            liveOdds.coverActive -> PhosphorGreen
                            else -> AmberTelemetry.copy(alpha = 0.75f)
                        }
                    ),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        val targetLabel = if (targetSubsystem != null) {
                            "${targetEnemy.callsign} [${targetSubsystem.code}]"
                        } else {
                            targetEnemy.callsign
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "TGT $targetLabel · HIT ${liveOdds.hitPct}% · CRIT ${liveOdds.critPct}% · MISS ${liveOdds.missPct}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberTelemetry
                            )
                            if (liveOdds.flanked) {
                                StencilBadge("FLANKED", color = VoidCoal, backgroundColor = HazardRed)
                            } else if (liveOdds.coverActive) {
                                StencilBadge("COVER", color = VoidCoal, backgroundColor = PhosphorGreen)
                            }
                        }
                        Text(
                            "EXP ${liveOdds.expectedDamage} DMG  //  ${liveOdds.modifierSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StencilMuted
                        )
                    }
                }
            }

            // Mid-Sortie Paused Comms Exchange Overlay (Live radio interruption!)
            val activeScene = sim.activeCommsScene
            if (phase == MissionPhase.COMMS_PAUSE && activeScene != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidCoal.copy(alpha = 0.80f))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BunkerPanel(
                        title = activeScene.title,
                        accentColor = if (activeScene.id == "act4_crisis") HazardRed else AmberTelemetry,
                        rightTag = activeScene.channelTag
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activeScene.lines.forEach { ln ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(BunkerObsidian)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        "${ln.speaker}  //  ${ln.role}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(ln.accentHex)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        ln.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = StencilCream
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "TRANSMIT REPLY — SORTIE RESUMES ON SEND:",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberTelemetry
                            )
                            activeScene.choices.forEach { ch ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onCommsReply(ch) }
                                        .testTag("comms_reply_${ch.id}"),
                                    color = OliveDrab,
                                    border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.8f)),
                                    shape = RoundedCornerShape(3.dp)
                                ) {
                                    Text(
                                        ch.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StencilCream,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tactical Field Guide Modal Overlay
            if (showFieldGuide) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidCoal.copy(alpha = 0.95f))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BunkerPanel(
                        title = "TACTICAL FIELD GUIDE",
                        accentColor = AmberTelemetry,
                        rightTag = "CLOSE [X]"
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("ORDERS ARE CLASS-LOCKED", style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
                                IconButton(onClick = { showFieldGuide = false }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close field guide", tint = AmberTelemetry)
                                }
                            }
                            OrderAction.entries.forEach { act ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(BunkerObsidian)
                                        .padding(8.dp)
                                ) {
                                    Text("[${act.short}] ${act.label.uppercase()}", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                                    Text(act.summary, style = MaterialTheme.typography.bodySmall, color = StencilCream)
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BunkerObsidian)
                                    .padding(8.dp)
                            ) {
                                Text("DIRECTIONAL COVER & FLANKING", style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
                                Text(
                                    "Green arcs mark solid cover between your mech and an enemy. If an enemy fires around your cover edge, you are FLANKED and lose the protection bonus. Drag waypoints near a CVR slab to snap into cover.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StencilCream
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BunkerObsidian)
                                    .padding(8.dp)
                            ) {
                                Text("FIBER DRONES & BOSS SUBSYSTEMS", style = MaterialTheme.typography.labelSmall, color = HazardRed)
                                Text(
                                    "Assault mechs project a green Point-Defense ring that shoots down tethered drones automatically. In Act 4C, tap AEGIS-00's glowing RDR, PDT, or CLG nodes to cripple it—destroying each node deals -25 cascade damage!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StencilCream
                                )
                            }
                            Button(
                                onClick = { showFieldGuide = false },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(3.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AmberTelemetry, contentColor = VoidCoal)
                            ) {
                                Text("BACK TO SORTIE", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Mission End / Act 4 3-Ending Summary Overlay
            if (pendingSummary != null && (phase == MissionPhase.VICTORY || phase == MissionPhase.DEFEAT || phase == MissionPhase.EJECTED)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidCoal.copy(alpha = 0.92f))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BunkerPanel(
                        title = when {
                            pendingSummary.playerKia -> "PILOT KIA — SIGNAL LOST"
                            pendingSummary.playerEjected -> "EMERGENCY EJECTION"
                            pendingSummary.crisisEscalationTriggered -> "CORE SEAL LOCKED — ACT 4 CLIMAX"
                            pendingSummary.victory -> "CONTRACT CLEARED"
                            else -> "MISSION FAILED"
                        },
                        accentColor = if (pendingSummary.victory) PhosphorGreen else HazardRed
                    ) {
                        Text(
                            "TURNS: ${pendingSummary.turnsTaken}  ·  KILLS: ${pendingSummary.enemiesDestroyed}  ·  PD DRONES: ${pendingSummary.dronesIntercepted}  ·  BREACHED: ${pendingSummary.buildingsBreached}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberTelemetry
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "NET PAYOUT: ${CatalogData.formatCredits(pendingSummary.netCredits)} (CUT ${CatalogData.formatCredits(pendingSummary.squadCutPaid)} / REPAIRS ${CatalogData.formatCredits(pendingSummary.repairBill)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (pendingSummary.netCredits >= 0) PhosphorGreen else HazardRed
                        )
                        if (pendingSummary.clueDiscovered != null) {
                            Spacer(Modifier.height(6.dp))
                            StencilBadge("CLUE INTERCEPTED: ${pendingSummary.clueDiscovered.title.uppercase()}", color = AmberTelemetry)
                        }
                        if (pendingSummary.companionReports.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            pendingSummary.companionReports.forEach {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = StencilCream)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (pendingSummary.crisisEscalationTriggered && pendingSummary.victory && !pendingSummary.playerKia) {
                            Text("CHOOSE YOUR ENDING:", style = MaterialTheme.typography.labelMedium, color = AmberTelemetry)
                            Spacer(Modifier.height(6.dp))
                            EndingChoice.entries.forEach { ec ->
                                Button(
                                    onClick = { onReturnToHangar(ec) },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).height(48.dp),
                                    shape = RoundedCornerShape(3.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = OliveDrab, contentColor = AmberTelemetry),
                                    border = BorderStroke(1.dp, AmberTelemetry)
                                ) {
                                    Text("[${ec.code}] ${ec.title.uppercase()}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenReplay,
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(3.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = OliveDrab, contentColor = PhosphorGreen)
                                ) {
                                    Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("REPLAY", style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = { onReturnToHangar(null) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(3.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberTelemetry, contentColor = VoidCoal)
                                ) {
                                    Text("HANGAR", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Tactical Command Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VoidCoal)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Squad unit selector chips with cover badge
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sim.units.filter { it.team == UnitTeam.PLAYER && it.isActive }.forEach { u ->
                    val sel = u.id == selectedUnit?.id
                    val statusTag = when {
                        u.isFlanked -> " !FLK"
                        u.coverLevel >= 0.5f -> " CVR+"
                        u.coverLevel >= 0.3f -> " CVR"
                        else -> ""
                    }
                    Surface(
                        modifier = Modifier.clickable { onSelectUnit(u.id) },
                        color = if (sel) AmberTint else OliveDrab,
                        border = BorderStroke(1.dp, if (sel) AmberTelemetry else SteelBorder),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            "${u.callsign} ${u.hull}/${u.maxHull}$statusTag",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) AmberTelemetry else StencilCream,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Live 1-line Action Explanation Strip so player always knows what each order does
            Surface(
                color = Color(0xFF1A1E19),
                border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "${selectedOrder.action.label.uppercase()} [${selectedOrder.action.short}] — ${selectedOrder.action.summary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StencilCream,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    maxLines = 2
                )
            }

            // Class-filtered Action strip + ENGAGE button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    availableActions.forEach { act ->
                        val active = selectedOrder.action == act
                        Surface(
                            modifier = Modifier
                                .clickable(enabled = phase == MissionPhase.PLANNING) { onSelectAction(act) }
                                .testTag("action_${act.name.lowercase()}"),
                            color = if (active) (if (act == OrderAction.MANUAL_EJECT) HazardRed else AmberTelemetry) else Color(0xFF1E221D),
                            border = BorderStroke(1.dp, if (active) Color.Transparent else SteelBorder),
                            shape = RoundedCornerShape(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    act.short,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) VoidCoal else AmberTelemetry
                                )
                                Text(
                                    act.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) VoidCoal else StencilMuted
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = onEngage,
                    enabled = phase == MissionPhase.PLANNING,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("engage_button"),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (phase == MissionPhase.PLANNING) AmberTelemetry else OliveDrab,
                        contentColor = VoidCoal
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (phase == MissionPhase.PLANNING) "ENGAGE" else "LIVE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
