package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SaveSlotSummary
import com.example.domain.CatalogData
import com.example.domain.DifficultyLevel
import com.example.domain.GameSettings
import com.example.domain.PilotAppearance
import androidx.compose.ui.layout.ContentScale
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.PlayerPortraitView
import com.example.ui.components.StencilBadge
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class MenuSubView { MAIN, LOAD_GAME, SETTINGS }

@Composable
fun StartMenuScreen(
    saveSlots: List<SaveSlotSummary>,
    settings: GameSettings,
    onResume: () -> Unit,
    onNewGame: () -> Unit,
    onLoadSlot: (String) -> Unit,
    onDeleteSlot: (String) -> Unit,
    onUpdateSettings: (GameSettings) -> Unit
) {
    var subView by remember { mutableStateOf(MenuSubView.MAIN) }
    val latestSave = saveSlots.firstOrNull { !it.permadied } ?: saveSlots.firstOrNull()

    BackHandler(enabled = subView != MenuSubView.MAIN) {
        subView = MenuSubView.MAIN
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BunkerObsidian)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Cinematic Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                BunkerImage(
                    resId = R.drawable.img_fracture_banner,
                    contentDescription = "Faultline fractured industrial skyline",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    VoidCoal.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    BunkerObsidian.copy(alpha = 0.98f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StencilBadge(
                        text = settings.difficulty.shortCode,
                        color = AmberTelemetry,
                        backgroundColor = VoidCoal.copy(alpha = 0.85f)
                    )
                    IconButton(
                        onClick = { onUpdateSettings(settings.copy(musicMuted = !settings.musicMuted)) },
                        modifier = Modifier.testTag("menu_mute_button")
                    ) {
                        Icon(
                            if (settings.musicMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (settings.musicMuted) "Unmute audio" else "Mute audio",
                            tint = if (settings.musicMuted) StencilMuted else AmberTelemetry
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    StencilBadge(text = "SECTOR 00 // BAY 02 BROKERAGE", color = AmberTelemetry)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "FAULTLINE",
                        style = MaterialTheme.typography.displayLarge,
                        color = StencilCream
                    )
                    Text(
                        text = "CHOICE-DRIVEN MECH OPERATIONS",
                        style = MaterialTheme.typography.labelMedium,
                        color = StencilMuted
                    )
                }
            }
            HazardStripeRule()

            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (subView) {
                    MenuSubView.MAIN -> {
                        if (latestSave != null) {
                            // Resume Card
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onResume() }
                                    .testTag("menu_resume_button"),
                                color = OliveDrabDeep,
                                border = BorderStroke(1.5.dp, AmberTelemetry),
                                shape = RoundedCornerShape(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PlayerPortraitView(
                                        appearance = PilotAppearance(avatar = latestSave.avatar),
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "RESUME",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = AmberTelemetry
                                        )
                                        Text(
                                            text = "${latestSave.callsign} (${latestSave.fullName}) · ACT 0${latestSave.act}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StencilCream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${latestSave.dropsCompleted} SORTIES · ${CatalogData.formatCredits(latestSave.credits)} · ${latestSave.mode.code}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StencilMuted
                                        )
                                        if (!latestSave.permadied && latestSave.activeSortieCode != null) {
                                            Spacer(Modifier.height(4.dp))
                                            StencilBadge(
                                                text = "SORTIE IN PROGRESS · ${latestSave.activeSortieCode}",
                                                color = AmberTelemetry,
                                                backgroundColor = VoidCoal
                                            )
                                        }
                                    }
                                    Icon(
                                        Icons.Filled.PlayArrow,
                                        contentDescription = "Resume game",
                                        tint = AmberTelemetry,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        MenuActionButton(
                            label = "NEW GAME",
                            sublabel = "Meet Gunther, choose your name, look, backstory, chassis & contract",
                            icon = Icons.Filled.Add,
                            accent = if (latestSave == null) AmberTelemetry else PhosphorGreen,
                            tag = "menu_new_game_button",
                            onClick = onNewGame
                        )
                        MenuActionButton(
                            label = "LOAD GAME",
                            sublabel = if (saveSlots.isEmpty()) "No saved campaigns yet" else "${saveSlots.size} saved slot(s) available",
                            icon = Icons.Filled.FolderOpen,
                            accent = StencilCream,
                            tag = "menu_load_game_button",
                            enabled = saveSlots.isNotEmpty(),
                            onClick = { subView = MenuSubView.LOAD_GAME }
                        )
                        MenuActionButton(
                            label = "SETTINGS",
                            sublabel = "Difficulty (${settings.difficulty.label}), audio & comms options",
                            icon = Icons.Filled.Settings,
                            accent = StencilCream,
                            tag = "menu_settings_button",
                            onClick = { subView = MenuSubView.SETTINGS }
                        )
                    }

                    MenuSubView.LOAD_GAME -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = { subView = MenuSubView.MAIN }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to menu",
                                    tint = AmberTelemetry
                                )
                            }
                            Text("LOAD CAMPAIGN SLOT", style = MaterialTheme.typography.titleLarge, color = StencilCream)
                        }
                        if (saveSlots.isEmpty()) {
                            BunkerPanel(title = "EMPTY ARCHIVE", rightTag = "0/3") {
                                Text("No campaigns saved yet. Start a New Game to sign your first broker contract.", style = MaterialTheme.typography.bodyMedium, color = StencilMuted)
                            }
                        } else {
                            val fmt = remember { SimpleDateFormat("MMM d · HH:mm", Locale.US) }
                            saveSlots.forEach { slot ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onLoadSlot(slot.slotId) }
                                        .testTag("load_slot_${slot.slotId.lowercase()}"),
                                    color = VoidCoal,
                                    border = BorderStroke(1.dp, if (slot.permadied) HazardRed else SteelBorder),
                                    shape = RoundedCornerShape(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        PlayerPortraitView(
                                            appearance = PilotAppearance(avatar = slot.avatar),
                                            modifier = Modifier.size(52.dp),
                                            borderColor = if (slot.permadied) HazardRed else AmberTelemetry
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(slot.slotId.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                                                if (slot.permadied) {
                                                    StencilBadge(text = "KIA", color = HazardRed, backgroundColor = Color(0xFF2B1310))
                                                } else {
                                                    StencilBadge(text = slot.mode.code, color = PhosphorGreen, backgroundColor = OliveDrabDeep)
                                                }
                                            }
                                            Text("${slot.callsign} — ${slot.fullName}", style = MaterialTheme.typography.titleMedium, color = StencilCream)
                                            Text(
                                                "ACT 0${slot.act} · ${slot.dropsCompleted} SORTIES · ${CatalogData.formatCredits(slot.credits)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StencilMuted
                                            )
                                            Text(
                                                fmt.format(Date(slot.updatedAtMs)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = StencilMuted.copy(alpha = 0.7f)
                                            )
                                            if (!slot.permadied && slot.activeSortieCode != null) {
                                                Spacer(Modifier.height(4.dp))
                                                StencilBadge(
                                                    text = "SORTIE IN PROGRESS · ${slot.activeSortieCode}",
                                                    color = AmberTelemetry,
                                                    backgroundColor = OliveDrabDeep
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onDeleteSlot(slot.slotId) }) {
                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = "Delete ${slot.slotId}",
                                                tint = HazardRed.copy(alpha = 0.85f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    MenuSubView.SETTINGS -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(onClick = { subView = MenuSubView.MAIN }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to menu",
                                    tint = AmberTelemetry
                                )
                            }
                            Text("SETTINGS & DIFFICULTY", style = MaterialTheme.typography.titleLarge, color = StencilCream)
                        }
                        SettingsPanel(
                            settings = settings,
                            onUpdateSettings = onUpdateSettings
                        )
                    }
                }
                Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
            }
        }
    }
}

@Composable
private fun MenuActionButton(
    label: String,
    sublabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    tag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() }
            .testTag(tag),
        color = if (enabled) VoidCoal else Color(0xFF121312),
        border = BorderStroke(1.dp, if (enabled) accent.copy(alpha = 0.65f) else SteelBorder.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (enabled) accent else StencilMuted, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium, color = if (enabled) accent else StencilMuted)
                Text(sublabel, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
            }
            if (enabled) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = accent.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun SettingsPanel(
    settings: GameSettings,
    onUpdateSettings: (GameSettings) -> Unit
) {
    BunkerPanel(title = "COMBAT & ECONOMY DIFFICULTY", accentColor = AmberTelemetry, rightTag = settings.difficulty.shortCode) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            DifficultyLevel.entries.forEach { d ->
                val sel = d == settings.difficulty
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUpdateSettings(settings.copy(difficulty = d)) }
                        .testTag("difficulty_${d.name.lowercase()}"),
                    color = if (sel) AmberTint else VoidCoal,
                    border = BorderStroke(1.dp, if (sel) AmberTelemetry else SteelBorder),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(d.label.uppercase(), style = MaterialTheme.typography.titleSmall, color = if (sel) AmberTelemetry else StencilCream)
                            Text(d.description, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                        }
                        Spacer(Modifier.width(8.dp))
                        StencilBadge(text = d.shortCode, color = if (sel) AmberTelemetry else StencilMuted, backgroundColor = VoidCoal)
                    }
                }
            }
        }
    }

    BunkerPanel(title = "AUDIO & COMMS PREFERENCES", accentColor = PhosphorGreen, rightTag = "GLOBAL") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SettingsToggleRow(
                title = "Ambient Music & Themes",
                subtitle = "Play mood-matched music in menus, hangar, comms & sorties",
                checked = !settings.musicMuted,
                onCheckedChange = { onUpdateSettings(settings.copy(musicMuted = !it)) }
            )
            SettingsToggleRow(
                title = "UI & Combat Sound Effects",
                subtitle = "Clean interface clicks and contextual weapon SFX on combat choices",
                checked = settings.sfxEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(sfxEnabled = it)) }
            )
            SettingsToggleRow(
                title = "Live Dynamic Comms",
                subtitle = "Enrich mid-sortie & War Room radio exchanges dynamically",
                checked = settings.autoAiComms,
                onCheckedChange = { onUpdateSettings(settings.copy(autoAiComms = it)) }
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VoidCoal, RoundedCornerShape(2.dp))
            .border(1.dp, SteelBorder, RoundedCornerShape(2.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = StencilCream)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidCoal,
                checkedTrackColor = AmberTelemetry,
                uncheckedThumbColor = StencilMuted,
                uncheckedTrackColor = OliveDrabDeep
            )
        )
    }
}
