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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CameraMode
import com.example.domain.MissionReplay
import com.example.domain.UnitTeam
import com.example.ui.components.CockpitCamCanvas
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.TacticalMapCanvas
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal
import kotlinx.coroutines.delay

/**
 * Seamless Real-Time Mission Replay Theater.
 * Plays back EVERY simulation tick across all turns continuously at 1x speed
 * with zero turn pauses, mech camera switching, Overhead/3rd-Person/Cockpit Cam,
 * and JSON export.
 */
@Composable
fun ReplayTheaterScreen(
    replay: MissionReplay,
    onExportJson: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var playing by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1f) }
    var timeSec by remember { mutableFloatStateOf(0f) }
    var cameraMode by remember { mutableStateOf(CameraMode.OVERHEAD) }
    var followUnitId by remember {
        mutableStateOf(replay.ticks.firstOrNull()?.units?.firstOrNull { it.isPlayerControlled }?.id)
    }

    val maxDuration = replay.durationSec.coerceAtLeast(1f)
    LaunchedEffect(playing, speed, replay.id) {
        while (playing) {
            delay(50L)
            timeSec += 0.05f * speed
            if (timeSec >= maxDuration) {
                timeSec = 0f // loop seamlessly
            }
        }
    }

    val tick = remember(timeSec, replay.ticks) {
        replay.ticks.lastOrNull { it.timeSec <= timeSec } ?: replay.ticks.firstOrNull()
    }
    val camUnit = tick?.units?.firstOrNull { it.id == followUnitId }
        ?: tick?.units?.firstOrNull { it.isPlayerControlled }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BunkerObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VoidCoal)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = StencilCream)
            }
            Column(Modifier.weight(1f)) {
                Text("REPLAY THEATER // ${replay.contractTitle.uppercase()}", style = MaterialTheme.typography.titleSmall, color = AmberTelemetry)
                Text("SEAMLESS CONTINUOUS PLAYBACK · ${replay.outcomeLabel}", style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
            }
            IconButton(onClick = onExportJson) {
                Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.cd_export_json), tint = PhosphorGreen)
            }
        }
        HazardStripeRule()

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (tick != null) {
                if (cameraMode == CameraMode.COCKPIT) {
                    CockpitCamCanvas(
                        cameraUnit = camUnit,
                        units = tick.units,
                        buildings = tick.buildings,
                        drones = tick.drones,
                        emIntensity = 0.25f,
                        screenShake = 0f,
                        subtitle = tick.subtitle,
                        timeSec = timeSec,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    TacticalMapCanvas(
                        units = tick.units,
                        buildings = tick.buildings,
                        drones = tick.drones,
                        projectiles = tick.projectiles,
                        particles = emptyList(),
                        telegraphedZones = tick.telegraphedZones,
                        orders = emptyMap(),
                        selectedUnitId = camUnit?.id,
                        cameraMode = cameraMode,
                        isPlanning = false,
                        isMegastructure = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Theater controls + Timeline scrubber
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VoidCoal)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { playing = !playing }) {
                    Icon(
                        if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = AmberTelemetry
                    )
                }
                Slider(
                    value = timeSec.coerceIn(0f, maxDuration),
                    onValueChange = { timeSec = it },
                    valueRange = 0f..maxDuration,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = AmberTelemetry, activeTrackColor = AmberTelemetry)
                )
                Spacer(Modifier.width(6.dp))
                Text("${"%.1f".format(timeSec)}s", style = MaterialTheme.typography.labelSmall, color = StencilCream)
            }

            // Camera Mode & Speed toggles
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CameraMode.entries.forEach { cm ->
                    val sel = cm == cameraMode
                    Surface(
                        modifier = Modifier.clickable { cameraMode = cm },
                        color = if (sel) AmberTelemetry else OliveDrab,
                        border = BorderStroke(1.dp, if (sel) AmberTelemetry else SteelBorder),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            cm.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) VoidCoal else StencilCream,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                }
                listOf(0.5f, 1f, 2f).forEach { sp ->
                    val sel = speed == sp
                    Surface(
                        modifier = Modifier.clickable { speed = sp },
                        color = if (sel) AmberTint else VoidCoal,
                        border = BorderStroke(1.dp, if (sel) AmberTelemetry else SteelBorder),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            "${sp}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) AmberTelemetry else StencilMuted,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Switch camera between any squad mech
            if (tick != null) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tick.units.filter { it.team == UnitTeam.PLAYER }.forEach { u ->
                        val sel = u.id == camUnit?.id
                        Surface(
                            modifier = Modifier.clickable { followUnitId = u.id },
                            color = if (sel) AmberTint else OliveDrab,
                            border = BorderStroke(1.dp, if (sel) PhosphorGreen else SteelBorder),
                            shape = RoundedCornerShape(2.dp)
                        ) {
                            Text(
                                u.callsign,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sel) PhosphorGreen else StencilCream,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
