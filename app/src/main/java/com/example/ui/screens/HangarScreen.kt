package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ReplayEntity
import com.example.domain.ArmorModule
import com.example.domain.AttitudeReaction
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.CockpitBrand
import com.example.domain.CommsChannelMode
import com.example.domain.Companion
import com.example.domain.Contract
import com.example.domain.DialogueChoice
import com.example.domain.DmMessage
import com.example.domain.MechClass
import com.example.domain.PaintScheme
import com.example.domain.ReactorModule
import com.example.domain.ReputationTitle
import com.example.domain.ShopEconomyState
import com.example.domain.StorySpeakerLine
import com.example.domain.WarRoomLogEntry
import com.example.domain.WeaponModule
import com.example.ui.components.AlertPill
import com.example.ui.components.AttitudeReactionStrip
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.CodexModal
import com.example.ui.components.FittedStill
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.PlayerPortraitView
import com.example.ui.components.StencilBadge
import com.example.ui.components.WingmanBadge
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import com.example.ui.components.TelemetryStatBar
import com.example.ui.components.mechConceptDrawableRes
import com.example.ui.components.pilotPortraitRes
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import com.example.domain.ActiveCommsScene
import com.example.domain.CommsReplyChoice
import com.example.simulation.DialogueEngine
import com.example.ui.theme.VoidCoal

enum class HangarTab(val label: String, val icon: ImageVector) {
    LEDGER("LEDGER", Icons.Filled.MenuBook),
    LOADOUT("LOADOUT", Icons.Filled.Build),
    SHOP("SHOP", Icons.Filled.Storefront),
    SQUAD("SQUAD", Icons.Filled.Groups),
    CONTRACT("OPS", Icons.Filled.Assignment)
}

@Composable
fun HangarScreen(
    ledger: CampaignLedger,
    activeContract: Contract,
    dmMessage: DmMessage?,
    dmLoading: Boolean,
    dmError: String?,
    dmIsLive: Boolean,
    preSortieSpeakerId: String,
    companionScene: ActiveCommsScene?,
    companionReply: Pair<String, String>?,
    audioMuted: Boolean,
    bayBanter: Pair<String, String>?,
    bayBanterHistory: List<Pair<String, String>> = emptyList(),
    replays: List<ReplayEntity>,
    onToggleMute: () -> Unit,
    onSelectClass: (MechClass) -> Unit,
    onEquipWeapon: (MechClass, WeaponModule) -> Unit,
    onEquipArmor: (MechClass, ArmorModule) -> Unit,
    onEquipReactor: (MechClass, ReactorModule) -> Unit,
    onSelectPaint: (MechClass, PaintScheme) -> Unit,
    onUpgradePd: (MechClass) -> Unit,
    onSelectCockpitBrand: (MechClass, CockpitBrand) -> Unit = { _, _ -> },
    onUpgradeStat: (String) -> Unit,
    onToggleSquad: (String) -> Unit,
    onRecruitCompanion: (String) -> Unit,
    onSelectPreSortieSpeaker: (String) -> Unit,
    onPreSortieCompanionReply: (CommsReplyChoice) -> Unit,
    onDialogueChoice: (DialogueChoice) -> Unit,
    onRetryBriefing: () -> Unit,
    onUseLocalScript: () -> Unit,
    onPayDebt: () -> Unit,
    onDeployContract: (Contract) -> Unit,
    onWatchReplay: (String) -> Unit,
    onExportReplay: (String) -> Unit,
    onDeleteReplay: (String) -> Unit,
    onNewCampaign: () -> Unit,
    shopEconomy: ShopEconomyState,
    onBuyShopPart: (String) -> Unit,
    onSellShopPart: (String) -> Unit,
    onEquipShopPart: (String) -> Unit,
    onToggleEncryptTrades: () -> Unit,
    onAdvanceShopCycle: () -> Unit,
    preSortiePrivateMode: Boolean = true,
    preSortieReactions: List<AttitudeReaction> = emptyList(),
    preSortieHackAlert: StorySpeakerLine? = null,
    preSortieWingmanNotice: String? = null,
    onTogglePreSortiePrivacy: () -> Unit = {},
    onOpenMenu: () -> Unit = {},
    activeRomanceSceneId: String? = null,
    onOpenRomanceStill: (String) -> Unit = {},
    onDismissRomanceScene: () -> Unit = {}
) {
    var tab by remember { mutableStateOf(HangarTab.LEDGER) }
    var showArchiveInLedger by remember { mutableStateOf(false) }
    var showCodex by remember { mutableStateOf(false) }
    var showChatterDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BunkerObsidian)
    ) {
        val isWide = maxWidth >= 700.dp

        Scaffold(
            containerColor = BunkerObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = VoidCoal,
                        tonalElevation = 0.dp,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        HangarTab.entries.forEach { t ->
                            NavigationBarItem(
                                selected = tab == t,
                                onClick = { tab = t },
                                icon = { Icon(t.icon, contentDescription = t.label, modifier = Modifier.size(20.dp)) },
                                label = { Text(t.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = VoidCoal,
                                    selectedTextColor = AmberTelemetry,
                                    indicatorColor = AmberTelemetry,
                                    unselectedIconColor = StencilMuted,
                                    unselectedTextColor = StencilMuted
                                ),
                                modifier = Modifier.testTag("tab_${t.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = VoidCoal,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        HangarTab.entries.forEach { t ->
                            NavigationRailItem(
                                selected = tab == t,
                                onClick = { tab = t },
                                icon = { Icon(t.icon, contentDescription = t.label) },
                                label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VoidCoal,
                                    selectedTextColor = AmberTelemetry,
                                    indicatorColor = AmberTelemetry,
                                    unselectedIconColor = StencilMuted,
                                    unselectedTextColor = StencilMuted
                                )
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Atmospheric Hangar Bay Header Banner
                    HangarHeaderBanner(
                        ledger = ledger,
                        audioMuted = audioMuted,
                        onToggleMute = onToggleMute,
                        onNewCampaign = onNewCampaign,
                        onOpenCodex = { showCodex = true },
                        onOpenMenu = onOpenMenu
                    )
                    HazardStripeRule()
                    // Live Bay 2 mechanic & pilot banter ticker (wraps cleanly, tap for recent log)
                    if (bayBanter != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VoidCoal)
                                .clickable { showChatterDialog = true }
                                .animateContentSize()
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("bay_banter_ticker")
                        ) {
                            AnimatedContent(
                                targetState = bayBanter,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(180))
                                },
                                label = "bay_banter_crossfade"
                            ) { currentBanter ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StencilBadge(
                                        text = currentBanter.first,
                                        color = AmberTelemetry,
                                        backgroundColor = OliveDrabDeep
                                    )
                                    Text(
                                        currentBanter.second,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StencilMuted,
                                        maxLines = 4,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (tab) {
                            HangarTab.LEDGER -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable { showArchiveInLedger = false }
                                            .testTag("ledger_overview_toggle"),
                                        color = if (!showArchiveInLedger) AmberTelemetry else VoidCoal,
                                        border = BorderStroke(1.dp, if (!showArchiveInLedger) AmberTelemetry else SteelBorder),
                                        shape = RoundedCornerShape(3.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                "LEDGER OVERVIEW",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (!showArchiveInLedger) VoidCoal else StencilCream
                                            )
                                        }
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clickable { showArchiveInLedger = true }
                                            .testTag("ledger_archive_toggle"),
                                        color = if (showArchiveInLedger) AmberTelemetry else VoidCoal,
                                        border = BorderStroke(1.dp, if (showArchiveInLedger) AmberTelemetry else SteelBorder),
                                        shape = RoundedCornerShape(3.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                "WAR ROOM ARCHIVE (${ledger.debriefLog.size})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (showArchiveInLedger) VoidCoal else StencilCream
                                            )
                                        }
                                    }
                                }
                                if (showArchiveInLedger) {
                                    ReplaysLibraryTab(
                                        debriefLog = ledger.debriefLog,
                                        replays = replays,
                                        onWatchReplay = onWatchReplay,
                                        onExportReplay = onExportReplay,
                                        onDeleteReplay = onDeleteReplay
                                    )
                                } else {
                                    CampaignLedgerTab(
                                        ledger = ledger,
                                        onUpgradeStat = onUpgradeStat,
                                        onPayDebt = onPayDebt,
                                        onJumpToLoadout = { tab = HangarTab.LOADOUT },
                                        onJumpToOps = { tab = HangarTab.CONTRACT }
                                    )
                                }
                            }
                            HangarTab.LOADOUT -> HangarLoadoutTab(
                                ledger = ledger,
                                onSelectClass = onSelectClass,
                                onEquipWeapon = onEquipWeapon,
                                onEquipArmor = onEquipArmor,
                                onEquipReactor = onEquipReactor,
                                onSelectPaint = onSelectPaint,
                                onUpgradePd = onUpgradePd,
                                onSelectCockpitBrand = onSelectCockpitBrand,
                                onJumpToShop = { tab = HangarTab.SHOP }
                            )
                            HangarTab.SHOP -> ShopScreen(
                                ledger = ledger,
                                economy = shopEconomy,
                                onBuyPart = onBuyShopPart,
                                onSellPart = onSellShopPart,
                                onEquipPart = onEquipShopPart,
                                onToggleEncrypt = onToggleEncryptTrades,
                                onAdvanceCycle = onAdvanceShopCycle
                            )
                            HangarTab.SQUAD -> SquadRosterTab(
                                ledger = ledger,
                                onToggleSquad = onToggleSquad,
                                onRecruitCompanion = onRecruitCompanion,
                                onOpenRomanceStill = onOpenRomanceStill
                            )
                            HangarTab.CONTRACT -> ContractBriefingTab(
                                ledger = ledger,
                                activeContract = activeContract,
                                dmMessage = dmMessage,
                                dmLoading = dmLoading,
                                dmError = dmError,
                                dmIsLive = dmIsLive,
                                preSortieSpeakerId = preSortieSpeakerId,
                                companionScene = companionScene,
                                companionReply = companionReply,
                                onSelectPreSortieSpeaker = onSelectPreSortieSpeaker,
                                onPreSortieCompanionReply = onPreSortieCompanionReply,
                                onDialogueChoice = onDialogueChoice,
                                onRetryBriefing = onRetryBriefing,
                                onUseLocalScript = onUseLocalScript,
                                onDeployContract = onDeployContract,
                                preSortiePrivateMode = preSortiePrivateMode,
                                preSortieReactions = preSortieReactions,
                                preSortieHackAlert = preSortieHackAlert,
                                preSortieWingmanNotice = preSortieWingmanNotice,
                                onTogglePreSortiePrivacy = onTogglePreSortiePrivacy
                            )
                        }
                    }
                }
            }
        }
        if (activeRomanceSceneId != null) {
            val partner = ledger.roster.firstOrNull { it.id == activeRomanceSceneId }
            if (partner != null) {
                RomanceSceneDialog(
                    partner = partner,
                    ledger = ledger,
                    onDismiss = onDismissRomanceScene
                )
            }
        }
        if (showCodex) {
            CodexModal(
                ledger = ledger,
                onDismiss = { showCodex = false }
            )
        }
        if (showChatterDialog) {
            BayChatterDialog(
                history = bayBanterHistory.ifEmpty { listOfNotNull(bayBanter) },
                onDismiss = { showChatterDialog = false }
            )
        }
    }
}

@Composable
private fun HangarHeaderBanner(
    ledger: CampaignLedger,
    audioMuted: Boolean,
    onToggleMute: () -> Unit,
    onNewCampaign: () -> Unit,
    onOpenCodex: () -> Unit,
    onOpenMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
    ) {
        FittedStill(
            resId = R.drawable.img_hangar_bay,
            contentDescription = stringResource(R.string.cd_hangar_banner),
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(VoidCoal.copy(alpha = 0.25f), VoidCoal.copy(alpha = 0.94f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StencilBadge(text = "ACT 0${ledger.act}/04", color = AmberTelemetry)
                    StencilBadge(
                        text = "${ledger.completedContractIds.size}/${CatalogData.CONTRACTS.size} OPS",
                        color = PhosphorGreen,
                        backgroundColor = PhosphorTint
                    )
                    StencilBadge(
                        text = ledger.mode.code,
                        color = if (ledger.mode.name == "IRONMAN") HazardRed else AmberTelemetry,
                        backgroundColor = VoidCoal
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("hangar_mute_button")
                    ) {
                        Icon(
                            if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (audioMuted) "Unmute audio" else "Mute audio",
                            tint = if (audioMuted) StencilMuted else AmberTelemetry
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clickable { onOpenCodex() }
                            .testTag("hangar_codex_button"),
                        color = VoidCoal.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, PhosphorGreen.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            "CODEX",
                            style = MaterialTheme.typography.labelSmall,
                            color = PhosphorGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clickable { onOpenMenu() }
                            .testTag("hangar_menu_button"),
                        color = VoidCoal.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            "MENU",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberTelemetry,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlayerPortraitView(
                    appearance = ledger.appearance,
                    modifier = Modifier.size(56.dp),
                    borderColor = AmberTelemetry
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "BAY 02 // ${ledger.callsign}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = StencilCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${ledger.fullName.uppercase()} · ${ledger.sex.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StencilMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            "CASH ${CatalogData.formatCredits(ledger.credits)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = PhosphorGreen
                        )
                        Text(
                            "DEBT ${CatalogData.formatCredits(ledger.brokerDebt)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = HazardRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CampaignLedgerTab(
    ledger: CampaignLedger,
    onUpgradeStat: (String) -> Unit,
    onPayDebt: () -> Unit,
    onJumpToLoadout: () -> Unit,
    onJumpToOps: () -> Unit
) {
    val debtRatio = (ledger.brokerDebt / ledger.origin.startingDebt.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    // Quick Action CTA row
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onJumpToOps,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("open_ops_button"),
            shape = RoundedCornerShape(3.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberTelemetry, contentColor = VoidCoal)
        ) {
            Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("CONTRACT OPS", style = MaterialTheme.typography.labelLarge)
        }
        Button(
            onClick = onJumpToLoadout,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("open_loadout_button"),
            shape = RoundedCornerShape(3.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OliveDrab, contentColor = StencilCream),
            border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.65f))
        ) {
            Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("LOADOUT BAY", style = MaterialTheme.typography.labelLarge)
        }
    }

    // Active Assigned Mech Showcase Card
    val activeLoadout = ledger.loadoutsByClass[ledger.activeMechClass]
        ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
    val activeStats = CatalogData.deriveStats(activeLoadout)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onJumpToLoadout() }
            .testTag("active_frame_card"),
        color = OliveDrabDeep,
        border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(2.dp))
                    .border(1.dp, SteelBorder, RoundedCornerShape(2.dp))
            ) {
                BunkerImage(
                    resId = mechConceptDrawableRes(ledger.activeMechClass),
                    contentDescription = "${ledger.activeMechClass.chassisCode} active mech",
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("ACTIVE FRAME // ${ledger.activeMechClass.tonnage}T", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                Text(ledger.activeMechClass.chassisCode, style = MaterialTheme.typography.titleLarge, color = StencilCream)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("HP ${activeStats.maxHull}", style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
                    Text("ARM ${activeStats.armor}", style = MaterialTheme.typography.labelSmall, color = StencilCream)
                    Text("PD ${activeStats.pdRating}", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                }
                Spacer(Modifier.height(2.dp))
                Text(activeStats.primary.name, style = MaterialTheme.typography.bodySmall, color = StencilMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    // Live Campaign Ledger Card
    BunkerPanel(title = "LIVE CAMPAIGN LEDGER", rightTag = "HANGAR AUTO-SAVED") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("ORIGIN // ${ledger.origin.displayName.uppercase()}", style = MaterialTheme.typography.titleMedium, color = AmberTelemetry)
                Text(ledger.origin.dialogueHook, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
            }
            StencilBadge(text = ledger.origin.badge, color = AmberTelemetry)
        }
        Spacer(Modifier.height(10.dp))
        TelemetryStatBar(
            label = "BROKER DEBT BALANCE (PRINCIPAL + TOW INTEREST)",
            valueText = CatalogData.formatCredits(ledger.brokerDebt),
            progress = debtRatio,
            color = HazardRed
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onPayDebt,
            enabled = ledger.credits >= 10_000 && ledger.brokerDebt > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("pay_debt_button"),
            shape = RoundedCornerShape(3.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VoidCoal, contentColor = PhosphorGreen),
            border = BorderStroke(1.dp, if (ledger.credits >= 10_000 && ledger.brokerDebt > 0) PhosphorGreen else SteelBorder)
        ) {
            Text("PAY 10,000 CR TOWARD BROKER DEBT", style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Standings with Gunther West and your wingmen are never tallied on paper—listen to how they talk on the net.",
            style = MaterialTheme.typography.bodySmall,
            color = StencilMuted
        )
    }

    // Pilot RPG Stats Panel
    BunkerPanel(
        title = "PILOT DOSSIER & RPG STATS",
        rightTag = "XP AVAILABLE: ${ledger.pilotStats.unspentXp}"
    ) {
        val st = ledger.pilotStats
        val rows = listOf(
            Triple("GUNNERY", st.gunnery, "gunnery"),
            Triple("REFLEXES", st.reflexes, "reflexes"),
            Triple("THERMAL DISC.", st.thermalDiscipline, "thermal"),
            Triple("NERVE", st.nerve, "nerve")
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { (label, value, key) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TelemetryStatBar(label, "LVL $value", value / 10f, AmberTelemetry)
                    }
                    Spacer(Modifier.width(10.dp))
                    IconButton(
                        onClick = { onUpgradeStat(key) },
                        enabled = st.unspentXp > 0 && value < 10,
                        modifier = Modifier.testTag("upgrade_stat_$key")
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Upgrade $label",
                            tint = if (st.unspentXp > 0 && value < 10) PhosphorGreen else SteelBorder
                        )
                    }
                }
            }
        }
    }

    // Foreshadowing Clues (3-Clue Act Spine)
    BunkerPanel(title = "ENCRYPTED CLUES LOG", accentColor = RustedSteel, rightTag = "${ledger.cluesFound.size}/3 FOUND") {
        if (ledger.cluesFound.isEmpty()) {
            Text(
                "No anomalies logged yet. Complete contracts in Sectors 04–07 to intercept telemetry discrepancies.",
                style = MaterialTheme.typography.bodySmall,
                color = StencilMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ledger.cluesFound.forEach { c ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VoidCoal)
                            .padding(8.dp)
                    ) {
                        Text("ACT ${c.actDiscovered} // ${c.title.uppercase()}", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                        Text(c.summary, style = MaterialTheme.typography.bodySmall, color = StencilCream)
                    }
                }
            }
        }
    }

    // Events History Log
    BunkerPanel(title = "COMBAT & LEDGER LOG", rightTag = "${ledger.dropsCompleted} SORTIES") {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            ledger.eventsLog.takeLast(8).reversed().forEach { ev ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(ev.timestampLabel, style = MaterialTheme.typography.labelSmall, color = StencilMuted, modifier = Modifier.width(64.dp))
                    Text(
                        "[${ev.tag}] ${ev.text}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (ev.isPositive) PhosphorGreen else StencilCream
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadRosterTab(
    ledger: CampaignLedger,
    onToggleSquad: (String) -> Unit,
    onRecruitCompanion: (String) -> Unit,
    onOpenRomanceStill: (String) -> Unit
) {
    val combatPilots = ledger.roster.filter { !it.isNonCombat }
    val supportStaff = ledger.roster.filter { it.isNonCombat }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BunkerPanel(title = "BROKER SQUAD ROSTER", rightTag = "ASSIGNED ${ledger.activeSquadIds.size}/2") {
            Text(
                "Assigned wingmen take a 15–20% payout cut and act autonomously on sorties according to their personality and bond with ${ledger.callsign}.",
                style = MaterialTheme.typography.bodySmall,
                color = StencilMuted
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                combatPilots.forEach { c ->
                    val assigned = c.id in ledger.activeSquadIds
                    Surface(
                        color = if (assigned) AmberTint else VoidCoal,
                        border = BorderStroke(1.dp, if (assigned) AmberTelemetry else SteelBorder),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .border(1.dp, if (assigned) AmberTelemetry else SteelBorder, RoundedCornerShape(3.dp))
                                ) {
                                    BunkerImage(
                                        resId = pilotPortraitRes(c.id),
                                        contentDescription = "${c.fullName} portrait",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${c.callsign} — ${c.fullName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (!c.alive) HazardRed else if (assigned) AmberTelemetry else StencilCream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${c.mechClass.displayName.uppercase()} · CUT ${c.payoutCutPct}% · ${if (!c.alive) "KIA" else if (c.sidelinedDrops > 0) "SIDELINED ${c.sidelinedDrops}D" else "READY"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StencilMuted
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (ledger.isWingman(c.id)) {
                                            WingmanBadge()
                                        }
                                        if (ledger.isPartner(c.id)) {
                                            StencilBadge(
                                                text = "PARTNER",
                                                color = StencilCream,
                                                backgroundColor = HazardRed.copy(alpha = 0.72f)
                                            )
                                        }
                                        StencilBadge(
                                            text = if (assigned) "ASSIGNED" else if (c.recruited) "STANDBY" else "AVAILABLE",
                                            color = if (assigned) PhosphorGreen else StencilMuted,
                                            backgroundColor = if (assigned) PhosphorTint else OliveDrabDeep
                                        )
                                        StencilBadge(
                                            text = c.personality.shortLabel,
                                            color = AmberTelemetry,
                                            backgroundColor = VoidCoal
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(c.bio, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                            if (c.startingChemistry.isNotBlank()) {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    c.startingChemistry,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (c.id == "cmp_kestrel") AmberTelemetry else StencilCream.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            if (!c.alive) {
                                AlertPill("LOST IN ACTION — REPLACED BY ROOKIE BURNER", isDanger = true)
                            } else if (!c.recruited) {
                                Button(
                                    onClick = { onRecruitCompanion(c.id) },
                                    enabled = ledger.credits >= c.hireCost,
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    shape = RoundedCornerShape(2.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = OliveDrab, contentColor = AmberTelemetry)
                                ) {
                                    Text("RECRUIT (${CatalogData.formatCredits(c.hireCost)})", style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onToggleSquad(c.id) },
                                        enabled = c.sidelinedDrops == 0 && (assigned || ledger.activeSquadIds.size < 2),
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(2.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (assigned) RustedSteel else OliveDrab,
                                            contentColor = StencilCream
                                        )
                                    ) {
                                        Text(if (assigned) "REMOVE FROM SORTIE" else "ASSIGN TO SORTIE", style = MaterialTheme.typography.labelMedium)
                                    }
                                    if (ledger.hasRomanceStill(c.id)) {
                                        Button(
                                            onClick = { onOpenRomanceStill(c.id) },
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("open_romance_still_${c.id}"),
                                            shape = RoundedCornerShape(2.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF3A1E1B),
                                                contentColor = AmberTelemetry
                                            ),
                                            border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.7f))
                                        ) {
                                            Text("PRIVATE STILL", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (supportStaff.isNotEmpty()) {
            BunkerPanel(
                title = "BAY 2 SUPPORT STAFF",
                accentColor = PhosphorGreen,
                rightTag = "NON-COMBAT // ${supportStaff.size} ON STATION"
            ) {
                Text(
                    "Bay 2 specialists stay inside the bunker during sorties—running EW relay discipline, tactical traffic decryption, and cockpit trauma recovery. Talk to them on COMMS between sorties.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StencilMuted
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    supportStaff.forEach { c ->
                        Surface(
                            color = VoidCoal,
                            border = BorderStroke(1.dp, SteelBorder),
                            shape = RoundedCornerShape(3.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .border(1.dp, PhosphorGreen.copy(alpha = 0.65f), RoundedCornerShape(3.dp))
                                    ) {
                                        BunkerImage(
                                            resId = pilotPortraitRes(c.id),
                                            contentDescription = "${c.fullName} portrait",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (c.callsign.equals(c.fullName, ignoreCase = true)) c.callsign else "${c.callsign} — ${c.fullName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = StencilCream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${c.stationRole} · ON STATION",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PhosphorGreen
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (ledger.isWingman(c.id)) {
                                                WingmanBadge()
                                            }
                                            if (ledger.isPartner(c.id)) {
                                                StencilBadge(
                                                    text = "PARTNER",
                                                    color = StencilCream,
                                                    backgroundColor = HazardRed.copy(alpha = 0.72f)
                                                )
                                            }
                                            StencilBadge(
                                                text = "BAY SUPPORT — NON-COMBAT",
                                                color = PhosphorGreen,
                                                backgroundColor = PhosphorTint
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(c.bio, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                                if (c.startingChemistry.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        c.startingChemistry,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StencilCream.copy(alpha = 0.8f)
                                    )
                                }
                                if (ledger.hasRomanceStill(c.id)) {
                                    Spacer(Modifier.height(8.dp))
                                    Button(
                                        onClick = { onOpenRomanceStill(c.id) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("open_romance_still_${c.id}"),
                                        shape = RoundedCornerShape(2.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF3A1E1B),
                                            contentColor = AmberTelemetry
                                        ),
                                        border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.7f))
                                    ) {
                                        Text("PRIVATE STILL", style = MaterialTheme.typography.labelSmall)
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
private fun RomanceSceneDialog(
    partner: Companion,
    ledger: CampaignLedger,
    onDismiss: () -> Unit
) {
    val portraitRes = com.example.ui.components.romancePortraitRes(partner.id) ?: pilotPortraitRes(partner.id)
    val addr = ledger.addressFor(partner)
    val sceneText = when (partner.id) {
        "cmp_kestrel" ->
            "The corridor hum fades when the steel door latches shut. Off the clock, without the flight jacket and comms rig, Teague laughs quiet for once—warm amber desk lamp catching her shoulders. \"No radios tonight, $addr.\" The lamp clicks off, and the bunker feels miles away until the morning siren."
        "cmp_priya" ->
            "For the first time all week, Priya's headset sits unplugged on the bunk rail. Warm cage-lamp light cuts across the steel bench as she leans back over her forearms and smiles without a trace of EW tension. \"All bands on mute until first bell, $addr.\" The latch clicks home, and the hum of Bay 2 fades into quiet."
        "cmp_hale" ->
            "For the first time in years, Rossi leaves the flak collar on the bench. Two dented tin glasses sit on the crate between you. He leans back against the bulkhead, tension finally draining out of his jaw. \"Stay,\" he murmurs. The bay lights dim past midnight, and neither of you checks the roster."
        "cmp_droz" ->
            "The kettle cools forgotten on the shelf while Droz trades his heavy canvas coat for a soft flannel. Quiet, dry humor gives way to closeness you never hear on the net. \"I like it better down here with the comms pulled, $addr.\" A heavy latch, a soft glow fading to dark, and a long quiet night before launch."
        else ->
            "Sato slips the shoulder harness off onto the chair and closes the lock behind him. Under warm bunk light, the cool professional façade softens completely. \"Just us until briefing,\" he says quietly. The room dims, shutting out the contracts and debt until dawn."
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidCoal.copy(alpha = 0.94f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .background(BunkerObsidian, RoundedCornerShape(4.dp))
                    .border(1.5.dp, AmberTelemetry.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "OFF-DUTY // PRIVATE QUARTERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberTelemetry
                        )
                        Text(
                            "${partner.callsign} — ${partner.fullName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = StencilCream
                        )
                    }
                    StencilBadge(
                        text = "LIGHTS OUT",
                        color = StencilCream,
                        backgroundColor = HazardRed.copy(alpha = 0.72f)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(3.dp))
                        .border(1.dp, AmberTelemetry.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                ) {
                    BunkerImage(
                        resId = portraitRes,
                        contentDescription = "${partner.fullName} off duty",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, VoidCoal.copy(alpha = 0.92f))
                                )
                            )
                    )
                }
                Text(
                    sceneText,
                    style = MaterialTheme.typography.bodySmall,
                    color = StencilCream.copy(alpha = 0.92f)
                )
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_romance_scene"),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberTelemetry,
                        contentColor = VoidCoal
                    )
                ) {
                    Text("RETURN TO BAY 02", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ContractBriefingTab(
    ledger: CampaignLedger,
    activeContract: Contract,
    dmMessage: DmMessage?,
    dmLoading: Boolean,
    dmError: String?,
    dmIsLive: Boolean,
    preSortieSpeakerId: String,
    companionScene: ActiveCommsScene?,
    companionReply: Pair<String, String>?,
    onSelectPreSortieSpeaker: (String) -> Unit,
    onPreSortieCompanionReply: (CommsReplyChoice) -> Unit,
    onDialogueChoice: (DialogueChoice) -> Unit,
    onRetryBriefing: () -> Unit,
    onUseLocalScript: () -> Unit,
    onDeployContract: (Contract) -> Unit,
    preSortiePrivateMode: Boolean = true,
    preSortieReactions: List<AttitudeReaction> = emptyList(),
    preSortieHackAlert: StorySpeakerLine? = null,
    preSortieWingmanNotice: String? = null,
    onTogglePreSortiePrivacy: () -> Unit = {}
) {
    val channels = remember(ledger.activeSquadIds, ledger.roster) {
        DialogueEngine.buildPreSortieChannels(ledger)
    }
    var expandedAct by remember(activeContract.act) { mutableStateOf(activeContract.act) }

    // Pre-Sortie Comms Lounge: Talk to Gunther West OR your squadmates before deploying
    BunkerPanel(
        title = "PRE-SORTIE COMMS LOUNGE",
        accentColor = if (preSortieSpeakerId == "voss") AmberTelemetry else PhosphorGreen,
        rightTag = if (preSortieSpeakerId == "voss") "BAY 2 COMMS" else "SQUAD INTERCOM"
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            channels.forEach { ch ->
                val sel = ch.id == preSortieSpeakerId
                val isWm = ledger.isWingman(ch.id)
                Surface(
                    modifier = Modifier
                        .clickable { onSelectPreSortieSpeaker(ch.id) }
                        .testTag("comms_ch_${ch.id}"),
                    color = if (sel) AmberTint else VoidCoal,
                    border = BorderStroke(1.dp, if (sel) Color(ch.accentHex) else if (isWm) AmberTelemetry.copy(alpha = 0.6f) else SteelBorder),
                    shape = RoundedCornerShape(2.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(
                            if (isWm) "${ch.label} · WINGMAN" else ch.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) Color(ch.accentHex) else if (isWm) AmberTelemetry else StencilCream
                        )
                        Text(ch.role, style = MaterialTheme.typography.labelSmall, color = StencilMuted)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        if (preSortieSpeakerId == "voss") {
            Row(verticalAlignment = Alignment.Top) {
                BunkerImage(
                    resId = R.drawable.img_voss_portrait,
                    contentDescription = stringResource(R.string.cd_voss_portrait),
                    modifier = Modifier.size(72.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (dmLoading) {
                        Text(
                            "Establishing encrypted radio uplink...",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberTelemetry
                        )
                    } else {
                        Text(
                            dmMessage?.body ?: activeContract.briefingSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StencilCream
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))

            if (dmMessage != null && dmMessage.choices.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dmMessage.choices.forEach { ch ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDialogueChoice(ch) },
                            color = VoidCoal,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    ch.pilotTag -> PhosphorGreen
                                    ch.originTag != null -> AmberTelemetry
                                    else -> OliveDrab
                                }
                            ),
                            shape = RoundedCornerShape(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    ch.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StencilCream,
                                    modifier = Modifier.weight(1f)
                                )
                                if (ch.originTag != null) {
                                    Spacer(Modifier.width(8.dp))
                                    StencilBadge(text = ch.originTag, color = AmberTelemetry)
                                }
                            }
                        }
                    }
                }
            }
        } else if (companionScene != null) {
            // Channel Privacy Switch: PRIVATE (point-to-point) vs VOSS PATCHED (Voss + deployed squad)
            val mode = if (preSortiePrivateMode) CommsChannelMode.PRIVATE_ENCRYPTED else CommsChannelMode.VOSS_PATCHED
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VoidCoal, RoundedCornerShape(2.dp))
                    .border(1.dp, Color(mode.accentHex).copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                    .clickable { onTogglePreSortiePrivacy() }
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .testTag("toggle_comms_privacy"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(mode.badge, style = MaterialTheme.typography.labelSmall, color = Color(mode.accentHex))
                    Text(
                        if (preSortiePrivateMode) "Only you & speaker hear · outsiders must hack in"
                        else "Gunther patched deployed squad onto this line",
                        style = MaterialTheme.typography.labelSmall,
                        color = StencilMuted
                    )
                }
                StencilBadge(
                    text = if (preSortiePrivateMode) "PATCH SQUAD" else "LOCK PRIVATE",
                    color = StencilCream,
                    backgroundColor = OliveDrabDeep
                )
            }
            Spacer(Modifier.height(8.dp))
            companionScene.lines.forEach { ln ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoidCoal)
                        .border(1.dp, Color(ln.accentHex).copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .border(1.dp, Color(ln.accentHex), RoundedCornerShape(3.dp))
                    ) {
                        BunkerImage(
                            resId = pilotPortraitRes(preSortieSpeakerId),
                            contentDescription = ln.speaker,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${ln.speaker} // ${ln.role}", style = MaterialTheme.typography.labelSmall, color = Color(ln.accentHex))
                            if (ledger.isWingman(preSortieSpeakerId)) {
                                WingmanBadge()
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(ln.text, style = MaterialTheme.typography.bodyMedium, color = StencilCream)
                    }
                }
            }
            if (companionReply != null) {
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PhosphorTint)
                        .border(1.dp, PhosphorGreen, RoundedCornerShape(3.dp))
                        .padding(10.dp)
                ) {
                    Text(companionReply.first, style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
                    Text(companionReply.second, style = MaterialTheme.typography.bodyMedium, color = StencilCream)
                }
            }
            preSortieHackAlert?.let { alert ->
                Spacer(Modifier.height(8.dp))
                SpeakerDialogueRow(line = alert)
            }
            if (preSortieReactions.isNotEmpty() || preSortieWingmanNotice != null) {
                Spacer(Modifier.height(8.dp))
                AttitudeReactionStrip(
                    reactions = preSortieReactions,
                    wingmanNotice = preSortieWingmanNotice
                )
            }
            if (companionScene.choices.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    companionScene.choices.forEach { ch ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPreSortieCompanionReply(ch) },
                            color = VoidCoal,
                            border = BorderStroke(1.dp, OliveDrab),
                            shape = RoundedCornerShape(3.dp)
                        ) {
                            Text(
                                ch.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = StencilCream,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Act 1–4 Contract Board
    BunkerPanel(
        title = "ACTIVE CONTRACT // ${activeContract.code}",
        accentColor = if (activeContract.hasBoss) HazardRed else AmberTelemetry,
        rightTag = activeContract.company.shortCode
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(activeContract.title.uppercase(), style = MaterialTheme.typography.headlineMedium, color = StencilCream)
            StencilBadge(
                text = activeContract.company.displayName.uppercase(),
                color = Color(activeContract.company.accentHex),
                backgroundColor = VoidCoal
            )
        }
        Text("${activeContract.sector} · ${activeContract.biome}", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
        Spacer(Modifier.height(6.dp))
        Text(activeContract.briefingSummary, style = MaterialTheme.typography.bodyMedium, color = StencilMuted)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PAY ${CatalogData.formatCredits(activeContract.payoutCredits)}", style = MaterialTheme.typography.labelMedium, color = PhosphorGreen)
            Text("DEBT -${CatalogData.formatCredits(activeContract.debtReductionBonus)}", style = MaterialTheme.typography.labelMedium, color = AmberTelemetry)
            Text("RIVAL ${activeContract.rivalCallsign}", style = MaterialTheme.typography.labelMedium, color = HazardRed)
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onDeployContract(activeContract) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("deploy_contract_button"),
            shape = RoundedCornerShape(3.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberTelemetry, contentColor = VoidCoal)
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("DEPLOY TO ${activeContract.sector.take(10)}", style = MaterialTheme.typography.labelLarge)
        }
    }

    // 24-Sortie Campaign Spine grouped by collapsible Acts
    BunkerPanel(
        title = "4-ACT CAMPAIGN SPINE",
        rightTag = "${ledger.completedContractIds.size}/${CatalogData.CONTRACTS.size} SORTIES"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..4).forEach { actNum ->
                val actContracts = CatalogData.CONTRACTS.filter { it.act == actNum }
                val clearedCount = actContracts.count { it.id in ledger.completedContractIds }
                val actUnlocked = actNum <= ledger.act || clearedCount > 0
                val isOpen = actUnlocked && expandedAct == actNum
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (actUnlocked) OliveDrabDeep else VoidCoal.copy(alpha = 0.75f))
                            .border(
                                1.dp,
                                if (actUnlocked) SteelBorder else SteelBorder.copy(alpha = 0.4f),
                                RoundedCornerShape(2.dp)
                            )
                            .clickable(enabled = actUnlocked) { expandedAct = if (isOpen) -1 else actNum }
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val expandMarker = if (!actUnlocked) "LOCKED" else if (isOpen) "−" else "+"
                        Text(
                            when (actNum) {
                                1 -> "ACT 01 // SINK RIM ($expandMarker)"
                                2 -> "ACT 02 // MID-SINK CORRIDOR ($expandMarker)"
                                3 -> "ACT 03 // MEGASTRUCTURE VAULTS ($expandMarker)"
                                else -> "ACT 04 // THE FRACTURE CORE ($expandMarker)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (actUnlocked) AmberTelemetry else StencilMuted.copy(alpha = 0.6f)
                        )
                        StencilBadge(
                            text = if (!actUnlocked) "LOCKED" else "$clearedCount/${actContracts.size}",
                            color = when {
                                !actUnlocked -> StencilMuted.copy(alpha = 0.7f)
                                clearedCount == actContracts.size -> PhosphorGreen
                                else -> AmberTelemetry
                            },
                            backgroundColor = VoidCoal
                        )
                    }
                    if (isOpen && actUnlocked) {
                        actContracts.forEachIndexed { idx, c ->
                            val done = c.id in ledger.completedContractIds
                            val curr = c.id == activeContract.id
                            val contractUnlocked = done || curr || idx == 0 || actContracts[idx - 1].id in ledger.completedContractIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        when {
                                            curr -> AmberTint
                                            !contractUnlocked -> VoidCoal.copy(alpha = 0.58f)
                                            else -> VoidCoal
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            curr -> AmberTelemetry
                                            done -> PhosphorGreen.copy(alpha = 0.45f)
                                            !contractUnlocked -> SteelBorder.copy(alpha = 0.35f)
                                            else -> SteelBorder
                                        },
                                        RoundedCornerShape(2.dp)
                                    )
                                    .clickable(enabled = actUnlocked && contractUnlocked) { onDeployContract(c) }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "${c.code} · ${c.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = when {
                                            !contractUnlocked -> StencilMuted.copy(alpha = 0.55f)
                                            curr -> AmberTelemetry
                                            c.hasBoss -> HazardRed
                                            else -> StencilCream
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (!contractUnlocked) {
                                            "Clear ${actContracts[idx - 1].code} to unlock"
                                        } else {
                                            "${c.company.shortCode} · ${CatalogData.formatCredits(c.payoutCredits)} · ${c.rivalCallsign}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StencilMuted.copy(alpha = if (contractUnlocked) 1f else 0.55f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                StencilBadge(
                                    text = when {
                                        !contractUnlocked -> "LOCKED"
                                        done -> "CLEARED"
                                        curr -> "NEXT"
                                        c.hasBoss -> "BOSS"
                                        else -> "DEPLOY"
                                    },
                                    color = when {
                                        !contractUnlocked -> StencilMuted.copy(alpha = 0.65f)
                                        done -> PhosphorGreen
                                        curr -> AmberTelemetry
                                        c.hasBoss -> HazardRed
                                        else -> StencilMuted
                                    }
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
private fun ReplaysLibraryTab(
    debriefLog: List<WarRoomLogEntry>,
    replays: List<ReplayEntity>,
    onWatchReplay: (String) -> Unit,
    onExportReplay: (String) -> Unit,
    onDeleteReplay: (String) -> Unit
) {
    BunkerPanel(title = "WAR ROOM DEBRIEF ARCHIVE", rightTag = "${debriefLog.size} SORTIES") {
        if (debriefLog.isEmpty()) {
            Text(
                "Finish any sortie and step into the War Room to archive client reactions, sortie methods, and payout settlements here.",
                style = MaterialTheme.typography.bodySmall,
                color = StencilMuted
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                debriefLog.reversed().forEach { d ->
                    Surface(
                        color = VoidCoal,
                        border = BorderStroke(1.dp, SteelBorder),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(d.contractTitle.uppercase(), style = MaterialTheme.typography.titleSmall, color = StencilCream)
                                StencilBadge(
                                    text = d.outcomeLabel,
                                    color = if (d.outcomeLabel == "VICTORY") PhosphorGreen else HazardRed,
                                    backgroundColor = OliveDrabDeep
                                )
                            }
                            Text(
                                "${d.companyName} · ${CatalogData.formatCredits(d.netCredits)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberTelemetry
                            )
                            Text(d.reactionSummary, style = MaterialTheme.typography.bodySmall, color = StencilCream)
                            Text("METHODS: ${d.methodSummary}", style = MaterialTheme.typography.labelSmall, color = StencilMuted)
                        }
                    }
                }
            }
        }
    }

    if (replays.isNotEmpty()) {
        BunkerPanel(title = "LEGACY TACTICAL REPLAYS", rightTag = "${replays.size} ARCHIVED") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                replays.forEach { r ->
                    Surface(
                        color = VoidCoal,
                        border = BorderStroke(1.dp, SteelBorder),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(r.contractTitle.uppercase(), style = MaterialTheme.typography.titleSmall, color = StencilCream)
                                Text(
                                    "${r.outcomeLabel} · ${"%.1f".format(r.durationSec)}s · ${r.sector}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (r.outcomeLabel == "VICTORY") PhosphorGreen else AmberTelemetry
                                )
                            }
                            IconButton(onClick = { onWatchReplay(r.id) }) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Watch Replay", tint = AmberTelemetry)
                            }
                            IconButton(onClick = { onExportReplay(r.id) }) {
                                Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.cd_export_json), tint = PhosphorGreen)
                            }
                            IconButton(onClick = { onDeleteReplay(r.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Replay", tint = HazardRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BayChatterDialog(
    history: List<Pair<String, String>>,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidCoal.copy(alpha = 0.90f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 18.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .background(BunkerObsidian, RoundedCornerShape(4.dp))
                    .border(1.5.dp, AmberTelemetry.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("BAY 2 CHATTER", style = MaterialTheme.typography.titleMedium, color = AmberTelemetry)
                        Text("RECENT INTERCOM TRAFFIC", style = MaterialTheme.typography.labelSmall, color = StencilMuted)
                    }
                    StencilBadge(text = "${history.size} LOGGED", color = PhosphorGreen, backgroundColor = PhosphorTint)
                }
                HazardStripeRule()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (history.isEmpty()) {
                        Text(
                            "Bay intercom is quiet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StencilMuted
                        )
                    } else {
                        history.take(8).forEach { (speaker, line) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(VoidCoal, RoundedCornerShape(3.dp))
                                    .border(1.dp, SteelBorder, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StencilBadge(
                                    text = speaker,
                                    color = AmberTelemetry,
                                    backgroundColor = OliveDrabDeep
                                )
                                Text(
                                    line,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StencilCream,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_bay_chatter_dialog"),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberTelemetry, contentColor = VoidCoal)
                ) {
                    Text("CLOSE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

