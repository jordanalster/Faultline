package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CatalogData
import com.example.domain.EndingChoice
import com.example.domain.StoryChoice
import com.example.domain.WarRoomDebriefState
import com.example.ui.components.AttitudeReactionStrip
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.StencilBadge
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.PhosphorTint
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

@Composable
fun WarRoomScreen(
    debrief: WarRoomDebriefState,
    audioMuted: Boolean,
    onToggleMute: () -> Unit,
    onSelectClosingChoice: (StoryChoice) -> Unit,
    onFinishToHangar: (EndingChoice?) -> Unit
) {
    val isFinale = debrief.contract.hasBoss && debrief.victory

    BackHandler {
        if (!isFinale) onFinishToHangar(null)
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
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // War Room Hero Still
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.8f)
            ) {
                BunkerImage(
                    resId = R.drawable.img_scene_war_room,
                    contentDescription = "Underground bunker War Room briefing table",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(VoidCoal.copy(alpha = 0.25f), BunkerObsidian.copy(alpha = 0.96f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StencilBadge(
                        text = debrief.sourceBadge,
                        color = if (debrief.sourceBadge == "GEMINI AI DM") PhosphorGreen else AmberTelemetry,
                        backgroundColor = VoidCoal.copy(alpha = 0.85f)
                    )
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Toggle audio",
                            tint = if (audioMuted) StencilMuted else AmberTelemetry
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StencilBadge(
                            text = debrief.outcomeLabel,
                            color = if (debrief.victory) PhosphorGreen else HazardRed,
                            backgroundColor = if (debrief.victory) PhosphorTint else Color(0xFF2B1714)
                        )
                        StencilBadge(
                            text = debrief.contract.company.shortCode,
                            color = Color(debrief.contract.company.accentHex),
                            backgroundColor = VoidCoal
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "WAR ROOM // ${debrief.contract.title.uppercase()}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StencilCream
                    )
                }
            }
            HazardStripeRule()

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Commissioning Company Reaction (NO numeric standing bars!)
                BunkerPanel(
                    title = debrief.companyReactionHeadline,
                    accentColor = Color(debrief.contract.company.accentHex),
                    rightTag = if (debrief.isAiEnriching) "UPDATING..." else debrief.contract.company.displayName.uppercase()
                ) {
                    Text(
                        debrief.companyReactionBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StencilCream
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        debrief.methodTags.take(4).forEach { tag ->
                            StencilBadge(text = tag, color = AmberTelemetry, backgroundColor = VoidCoal)
                        }
                    }
                }

                // Contract Invoice Ledger
                BunkerPanel(
                    title = "CONTRACT SETTLEMENT",
                    accentColor = if (debrief.netCredits >= 0) PhosphorGreen else HazardRed,
                    rightTag = "NET ${CatalogData.formatCredits(debrief.netCredits)}"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        debrief.invoiceLines.forEach { ln ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ln.label, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                                Text(
                                    CatalogData.formatCredits(ln.amount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (ln.amount >= 0) PhosphorGreen else HazardRed
                                )
                            }
                        }
                        if (debrief.debtChange < 0) {
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Broker Debt Principal Reduction", style = MaterialTheme.typography.bodySmall, color = AmberTelemetry)
                                Text(CatalogData.formatCredits(debrief.debtChange), style = MaterialTheme.typography.labelMedium, color = AmberTelemetry)
                            }
                        }
                    }
                }

                // Crew Table Debate
                BunkerPanel(title = "TABLE DEBATE", accentColor = AmberTelemetry, rightTag = "BAY 02 // ALL PRESENT") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        debrief.tableDialogue.forEach { ln ->
                            SpeakerDialogueRow(line = ln, isWingman = ln.speakerId == debrief.wingmanId)
                        }
                        debrief.closingReply?.let { reply ->
                            Spacer(Modifier.height(4.dp))
                            SpeakerDialogueRow(line = reply, isWingman = reply.speakerId == debrief.wingmanId)
                        }
                        debrief.hackAlertLine?.let { alert ->
                            Spacer(Modifier.height(4.dp))
                            SpeakerDialogueRow(line = alert)
                        }
                        if (debrief.recentReactions.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            AttitudeReactionStrip(reactions = debrief.recentReactions)
                        }
                    }
                }

                // Interactive Grim Reply before returning to Hangar (or Act 4 Ending Cards)
                if (isFinale) {
                    BunkerPanel(
                        title = "ACT 04 FINALE // CHOOSE YOUR ENDING",
                        accentColor = HazardRed,
                        rightTag = "SEAL LOCKED"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EndingChoice.entries.forEach { end ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onFinishToHangar(end) }
                                        .testTag("ending_${end.code.lowercase()}"),
                                    color = VoidCoal,
                                    border = BorderStroke(1.dp, AmberTelemetry),
                                    shape = RoundedCornerShape(3.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            StencilBadge(text = "ENDING ${end.code}", color = AmberTelemetry, backgroundColor = AmberTint)
                                            Text(end.title.uppercase(), style = MaterialTheme.typography.titleSmall, color = StencilCream)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(end.summary, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (!debrief.closingSubmitted && debrief.closingChoices.isNotEmpty()) {
                        Text("YOUR RESPONSE AT THE TABLE", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            debrief.closingChoices.forEach { ch ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectClosingChoice(ch) }
                                        .testTag("warroom_choice_${ch.id}"),
                                    color = OliveDrabDeep,
                                    border = BorderStroke(1.dp, OliveDrab),
                                    shape = RoundedCornerShape(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(ch.label, style = MaterialTheme.typography.titleSmall, color = StencilCream)
                                            Text(ch.subtext, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        StencilBadge(text = ch.actionBadge, color = AmberTelemetry, backgroundColor = VoidCoal)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onFinishToHangar(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("return_hangar_button"),
                        shape = RoundedCornerShape(3.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberTelemetry,
                            contentColor = VoidCoal
                        )
                    ) {
                        Text("RETURN TO BAY 02 HANGAR", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }

                Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
            }
        }
    }
}
