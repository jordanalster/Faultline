package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.CampaignLedger
import com.example.domain.CodexCatalog
import com.example.domain.CodexCategory
import com.example.domain.CodexEntry
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.PhosphorTint
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

@Composable
fun CodexModal(
    ledger: CampaignLedger,
    activeFlags: Set<String> = ledger.storyFlags,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(CodexCategory.WORLD) }
    val unlockedIds = remember(ledger.act, ledger.completedContractIds, activeFlags) {
        CodexCatalog.ENTRIES
            .filter { CodexCatalog.isUnlocked(it, ledger, activeFlags) }
            .map { it.id }
            .toSet()
    }
    val categoryEntries = remember(selectedCategory) {
        CodexCatalog.ENTRIES.filter { it.category == selectedCategory }
    }
    var expandedEntryId by remember(selectedCategory) {
        mutableStateOf(categoryEntries.firstOrNull { it.id in unlockedIds }?.id)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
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
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoidCoal)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = AmberTelemetry,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "FIELD CODEX",
                                style = MaterialTheme.typography.titleMedium,
                                color = StencilCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "BAY 02 INTELLIGENCE ARCHIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = StencilMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StencilBadge(
                            text = "${unlockedIds.size} / ${CodexCatalog.ENTRIES.size} UNLOCKED",
                            color = PhosphorGreen,
                            backgroundColor = PhosphorTint
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("codex_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Field Codex",
                                tint = StencilCream
                            )
                        }
                    }
                }
                HazardStripeRule()

                // Category Filter Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoidCoal.copy(alpha = 0.9f))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CodexCategory.entries.forEach { cat ->
                        val catEntries = CodexCatalog.ENTRIES.filter { it.category == cat }
                        val catUnlocked = catEntries.count { it.id in unlockedIds }
                        val selected = selectedCategory == cat
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { selectedCategory = cat }
                                .testTag("codex_tab_${cat.name.lowercase()}"),
                            color = if (selected) AmberTelemetry else OliveDrabDeep,
                            border = BorderStroke(
                                1.dp,
                                if (selected) AmberTelemetry else SteelBorder
                            ),
                            shape = RoundedCornerShape(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) VoidCoal else StencilCream
                                )
                                Text(
                                    text = "$catUnlocked/${catEntries.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) VoidCoal.copy(alpha = 0.8f) else StencilMuted
                                )
                            }
                        }
                    }
                }

                // Entries List
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    categoryEntries.forEach { entry ->
                        val unlocked = entry.id in unlockedIds
                        val isExpanded = unlocked && expandedEntryId == entry.id
                        CodexEntryCard(
                            entry = entry,
                            unlocked = unlocked,
                            expanded = isExpanded,
                            onToggle = {
                                if (unlocked) {
                                    expandedEntryId = if (isExpanded) null else entry.id
                                }
                            }
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun CodexEntryCard(
    entry: CodexEntry,
    unlocked: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = unlocked, onClick = onToggle)
            .testTag("codex_entry_${entry.id}"),
        color = when {
            !unlocked -> VoidCoal.copy(alpha = 0.72f)
            expanded -> OliveDrabDeep
            else -> VoidCoal
        },
        border = BorderStroke(
            1.dp,
            when {
                !unlocked -> SteelBorder.copy(alpha = 0.45f)
                expanded -> AmberTelemetry
                else -> SteelBorder
            }
        ),
        shape = RoundedCornerShape(3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (unlocked) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberTelemetry,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = StencilCream
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse entry" else "Expand entry",
                        tint = if (expanded) AmberTelemetry else StencilMuted,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Encrypted entry",
                            tint = StencilMuted.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "[ENCRYPTED // FIELD DATA REQUIRED]",
                                style = MaterialTheme.typography.labelMedium,
                                color = StencilMuted.copy(alpha = 0.75f)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "UNLOCK: ${CodexCatalog.lockHint(entry)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StencilMuted.copy(alpha = 0.55f)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded && unlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .background(VoidCoal.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = entry.body,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = StencilCream
                    )
                }
            }
        }
    }
}
