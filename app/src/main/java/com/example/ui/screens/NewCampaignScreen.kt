package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CALLSIGN_PRESETS
import com.example.domain.CatalogData
import com.example.domain.DifficultyLevel
import com.example.domain.MechClass
import com.example.domain.Origin
import com.example.domain.PilotAppearance
import com.example.domain.PilotOrientation
import com.example.domain.PilotSex
import com.example.domain.PlayerAvatar
import com.example.domain.StakesMode
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.FittedStill
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.PlayerPortraitView
import com.example.ui.components.StencilBadge
import com.example.ui.components.mechConceptDrawableRes
import com.example.ui.components.pilotPortraitRes
import com.example.ui.components.playerAvatarDrawableRes
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.OliveRim
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

@Composable
fun NewCampaignScreen(
    initialDifficulty: DifficultyLevel = DifficultyLevel.STANDARD,
    onBackToMenu: () -> Unit = {},
    onStartCampaign: (
        callsign: String,
        firstName: String,
        lastName: String,
        sex: PilotSex,
        orientation: PilotOrientation,
        appearance: PilotAppearance,
        origin: Origin,
        mode: StakesMode,
        difficulty: DifficultyLevel,
        saveSlotId: String,
        startingMechClass: MechClass
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var callsign by remember { mutableStateOf("GRIM") }
    var firstName by remember { mutableStateOf("Alex") }
    var lastName by remember { mutableStateOf("Mercer") }
    var sex by remember { mutableStateOf(PilotSex.MALE) }
    var orientation by remember { mutableStateOf(PilotOrientation.BISEXUAL) }
    var appearance by remember { mutableStateOf(PilotAppearance(avatar = PlayerAvatar.M_STANDARD)) }
    var origin by remember { mutableStateOf(Origin.LEASE_BOUND) }
    var startingMechClass by remember { mutableStateOf(MechClass.ASSAULT) }
    var mode by remember { mutableStateOf(StakesMode.CONTRACTOR) }
    var difficulty by remember { mutableStateOf(initialDifficulty) }
    var saveSlotId by remember { mutableStateOf("SLOT_1") }

    val stepTitles = listOf(
        "01 // THE HANDLE",
        "02 // DOSSIER PHOTO",
        "03 // BACKSTORY",
        "04 // PICK YOUR CHASSIS",
        "05 // THE STABLE"
    )
    val totalSteps = stepTitles.size

    BackHandler {
        if (step > 0) step -= 1 else onBackToMenu()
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
                .padding(bottom = 28.dp)
        ) {
            // Compact Induction Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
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
                                listOf(VoidCoal.copy(alpha = 0.4f), BunkerObsidian.copy(alpha = 0.97f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { if (step > 0) step -= 1 else onBackToMenu() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AmberTelemetry)
                    }
                    StencilBadge(text = "STEP ${step + 1} / $totalSteps", color = AmberTelemetry, backgroundColor = VoidCoal)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(stepTitles[step], style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                    Text("BAY 02 INDUCTION", style = MaterialTheme.typography.headlineMedium, color = StencilCream)
                }
            }
            HazardStripeRule()

            // Step Progress Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VoidCoal)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stepTitles.indices.forEach { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .background(if (i <= step) AmberTelemetry else SteelBorder, RoundedCornerShape(2.dp))
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gunther Voss Intro Strip — blunt, no-bullshit, vague combat background, touch of superiority
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoidCoal, RoundedCornerShape(3.dp))
                        .border(1.dp, AmberTelemetry.copy(alpha = 0.45f), RoundedCornerShape(3.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BunkerImage(
                        resId = R.drawable.img_voss_portrait,
                        contentDescription = stringResource(R.string.cd_voss_portrait),
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .border(1.dp, AmberTelemetry, RoundedCornerShape(3.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GUNTHER WEST // BROKER", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                        Text(
                            text = when (step) {
                                0 -> "\"Name on the ledger, handle on the net. Don't pick something stupid—if you die inside a week, it's my name on the scrap form.\""
                                1 -> "\"Look how you want. Wear a mask and people assume you're running from a warrant. Show your face and they'll read every scar before you open your mouth.\""
                                2 -> "\"Skip the life story. Two sentences on where you picked up the habit. I don't pay for nostalgia—I pay for survival.\""
                                3 -> "\"Your past doesn't pick your metal. I've got three empty bays waiting. Pick the frame you won't wreck on day one.\""
                                else -> "\"Here's the stable. Half of them think they're smarter than they are. Pick your stakes, pick a locker, and get out of my doorway.\""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = StencilCream
                        )
                    }
                }

                when (step) {
                    0 -> StepIdentity(
                        callsign = callsign,
                        firstName = firstName,
                        lastName = lastName,
                        sex = sex,
                        orientation = orientation,
                        onCallsignChange = { callsign = it.take(12).uppercase() },
                        onFirstNameChange = { firstName = it.take(18) },
                        onLastNameChange = { lastName = it.take(20) },
                        onSexSelect = { newSex ->
                            if (newSex != sex) {
                                sex = newSex
                                appearance = PilotAppearance(avatar = PlayerAvatar.defaultFor(newSex))
                            }
                        },
                        onOrientationSelect = { orientation = it }
                    )
                    1 -> StepAppearance(
                        sex = sex,
                        appearance = appearance,
                        onChange = { appearance = it }
                    )
                    2 -> StepBackstory(
                        origin = origin,
                        onSelect = { origin = it }
                    )
                    3 -> StepChassisChoice(
                        selected = startingMechClass,
                        onSelect = { startingMechClass = it }
                    )
                    4 -> StepStableAndStakes(
                        mode = mode,
                        difficulty = difficulty,
                        saveSlotId = saveSlotId,
                        onSelectMode = { mode = it },
                        onSelectDifficulty = { difficulty = it },
                        onSelectSlot = { saveSlotId = it }
                    )
                }

                // Bottom Step Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        Surface(
                            modifier = Modifier
                                .height(52.dp)
                                .clickable { step -= 1 }
                                .padding(horizontal = 2.dp),
                            color = OliveDrabDeep,
                            border = BorderStroke(1.dp, SteelBorder),
                            shape = RoundedCornerShape(3.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            ) {
                                Text("BACK", style = MaterialTheme.typography.labelLarge, color = StencilCream)
                            }
                        }
                    }
                    Button(
                        onClick = {
                            if (step < totalSteps - 1) {
                                step += 1
                            } else {
                                onStartCampaign(
                                    callsign.ifBlank { "GRIM" },
                                    firstName.ifBlank { "Alex" },
                                    lastName.ifBlank { "Mercer" },
                                    sex,
                                    orientation,
                                    appearance,
                                    origin,
                                    mode,
                                    difficulty,
                                    saveSlotId,
                                    startingMechClass
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag(if (step < totalSteps - 1) "induction_next_button" else "enter_hangar_button"),
                        shape = RoundedCornerShape(3.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberTelemetry, contentColor = VoidCoal)
                    ) {
                        Text(
                            if (step < totalSteps - 1) "CONTINUE" else "SIGN & ENTER BAY 02",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
                Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepIdentity(
    callsign: String,
    firstName: String,
    lastName: String,
    sex: PilotSex,
    orientation: PilotOrientation,
    onCallsignChange: (String) -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onSexSelect: (PilotSex) -> Unit,
    onOrientationSelect: (PilotOrientation) -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AmberTelemetry,
        unfocusedBorderColor = SteelBorder,
        focusedContainerColor = VoidCoal,
        unfocusedContainerColor = VoidCoal
    )
    BunkerPanel(title = "PILOT HANDLE & REAL NAME", rightTag = "30 CALLSIGNS") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = callsign,
                onValueChange = onCallsignChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("callsign_input"),
                textStyle = MaterialTheme.typography.titleMedium.copy(color = AmberTelemetry),
                colors = fieldColors,
                label = { Text("CALLSIGN / HANDLE (DEFAULT: GRIM)", style = MaterialTheme.typography.labelSmall) }
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CALLSIGN_PRESETS.forEach { preset ->
                    val sel = preset == callsign
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onCallsignChange(preset) }
                            .testTag("callsign_${preset.lowercase()}"),
                        color = if (sel) AmberTint else VoidCoal,
                        border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) AmberTelemetry else SteelBorder),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Text(
                            preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) AmberTelemetry else StencilCream,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = onFirstNameChange,
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("firstname_input"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = StencilCream),
                    colors = fieldColors,
                    label = { Text("FIRST NAME", style = MaterialTheme.typography.labelSmall) }
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = onLastNameChange,
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("lastname_input"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = StencilCream),
                    colors = fieldColors,
                    label = { Text("LAST NAME", style = MaterialTheme.typography.labelSmall) }
                )
            }
            Text(
                "Everyone starts with your handle ($callsign). What people call you later depends on who sticks around.",
                style = MaterialTheme.typography.bodySmall,
                color = StencilMuted
            )
        }
    }

    BunkerPanel(title = "PILOT SEX", rightTag = "DOSSIER RECORD") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PilotSex.entries.forEach { s ->
                val sel = s == sex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSexSelect(s) }
                        .testTag("sex_${s.name.lowercase()}"),
                    color = if (sel) AmberTint else VoidCoal,
                    border = BorderStroke(1.dp, if (sel) AmberTelemetry else SteelBorder),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            s.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) AmberTelemetry else StencilCream
                        )
                    }
                }
            }
        }
    }
    BunkerPanel(title = "ORIENTATION", rightTag = "PERSONAL FILE") {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PilotOrientation.entries.forEach { o ->
                val sel = o == orientation
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onOrientationSelect(o) }
                        .testTag("orientation_${o.name.lowercase()}"),
                    color = if (sel) AmberTint else VoidCoal,
                    border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) AmberTelemetry else SteelBorder),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Text(
                        o.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sel) AmberTelemetry else StencilCream,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(orientation.summary, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
    }
}

@Composable
private fun StepAppearance(
    sex: PilotSex,
    appearance: PilotAppearance,
    onChange: (PilotAppearance) -> Unit
) {
    val options = remember(sex) { PlayerAvatar.forSex(sex) }

    BunkerPanel(
        title = "${sex.label.uppercase()} DOSSIER PORTRAITS",
        rightTag = if (appearance.avatar.isMasked) "FACE COVERED" else "${options.size} FILES"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerPortraitView(
                appearance = appearance,
                modifier = Modifier.size(124.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(appearance.avatar.label.uppercase(), style = MaterialTheme.typography.titleMedium, color = AmberTelemetry)
                StencilBadge(
                    text = if (appearance.avatar.isMasked) "MASKED / SEALED" else "UNMASKED",
                    color = if (appearance.avatar.isMasked) AmberTelemetry else PhosphorGreen,
                    backgroundColor = VoidCoal
                )
                Text(
                    "IMPRESSION",
                    style = MaterialTheme.typography.labelSmall,
                    color = StencilMuted
                )
                Text(
                    appearance.worldReactionSummary(),
                    style = MaterialTheme.typography.bodySmall,
                    color = StencilCream
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { av ->
                        val sel = av == appearance.avatar
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onChange(PilotAppearance(avatar = av)) }
                                .testTag("avatar_${av.name.lowercase()}"),
                            color = if (sel) AmberTint else VoidCoal,
                            border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) AmberTelemetry else SteelBorder),
                            shape = RoundedCornerShape(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .border(1.dp, if (sel) AmberTelemetry else SteelBorder, RoundedCornerShape(2.dp))
                                ) {
                                    BunkerImage(
                                        resId = playerAvatarDrawableRes(av),
                                        contentDescription = av.label,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        av.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sel) AmberTelemetry else StencilCream,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (av.isMasked) {
                                        Text(
                                            "SEALED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StencilMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StepBackstory(
    origin: Origin,
    onSelect: (Origin) -> Unit
) {
    BunkerPanel(title = "CHOOSE YOUR BACKSTORY", rightTag = "YOUR PAST") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Origin.entries.forEach { o ->
                val selected = o == origin
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(o) }
                        .testTag("origin_${o.name.lowercase()}"),
                    color = if (selected) OliveDrab else VoidCoal,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) AmberTelemetry else SteelBorder),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = o.displayName.uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (selected) AmberTelemetry else StencilCream
                            )
                            StencilBadge(
                                text = o.badge,
                                color = if (selected) AmberTelemetry else StencilMuted,
                                backgroundColor = if (selected) AmberTint else OliveDrabDeep
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(o.summary, style = MaterialTheme.typography.bodyMedium, color = StencilMuted)
                        Spacer(Modifier.height(4.dp))
                        Text("\"${o.dialogueHook}\"", style = MaterialTheme.typography.bodySmall, color = StencilCream.copy(alpha = 0.85f))
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("DEBT ${CatalogData.formatCredits(o.startingDebt)}", style = MaterialTheme.typography.labelSmall, color = HazardRed)
                            Text("CASH ${CatalogData.formatCredits(o.startingCredits)}", style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
                            Text("CHASSIS: YOUR CHOICE", style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepChassisChoice(
    selected: MechClass,
    onSelect: (MechClass) -> Unit
) {
    BunkerPanel(title = "GUNTHER'S BAY ALLOCATION", rightTag = "CHOOSE ANY FRAME") {
        Text(
            "Background doesn't lock your seat. Pick whichever chassis fits how you fight—you can swap frames or refit parts in Bay 02 later.",
            style = MaterialTheme.typography.bodySmall,
            color = StencilMuted
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MechClass.entries.forEach { cls ->
                val isSel = cls == selected
                val guntherLine = when (cls) {
                    MechClass.SCOUT -> "\"Fast, loud, fragile. Good if you plan on hitting first and never getting caught standing still.\""
                    MechClass.ASSAULT -> "\"Boxy iron and heavy point-defense. Hardest frame to kill—even when you make a stupid call.\""
                    MechClass.ARTILLERY -> "\"Four legs, heavy gun, zero subtlety. Don't complain to me when flankers crawl up your backplate.\""
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(cls) }
                        .testTag("starter_mech_${cls.name.lowercase()}"),
                    color = if (isSel) OliveDrab else VoidCoal,
                    border = BorderStroke(if (isSel) 1.5.dp else 1.dp, if (isSel) AmberTelemetry else SteelBorder),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(2.dp))
                                    .border(1.dp, if (isSel) AmberTelemetry else SteelBorder, RoundedCornerShape(2.dp))
                            ) {
                                BunkerImage(
                                    resId = mechConceptDrawableRes(cls),
                                    contentDescription = cls.chassisCode,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(cls.displayName.uppercase(), style = MaterialTheme.typography.titleMedium, color = if (isSel) AmberTelemetry else StencilCream)
                                    StencilBadge(text = "${cls.tonnage}T", color = if (isSel) AmberTelemetry else StencilMuted, backgroundColor = VoidCoal)
                                }
                                Text(cls.chassisCode, style = MaterialTheme.typography.labelSmall, color = StencilCream)
                                Text(cls.roleLabel, style = MaterialTheme.typography.labelSmall, color = PhosphorGreen)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("HULL ${cls.baseHull}", style = MaterialTheme.typography.labelSmall, color = StencilMuted)
                                    Text("ARM ${cls.baseArmor}", style = MaterialTheme.typography.labelSmall, color = StencilMuted)
                                    Text("PD ${cls.basePdRating}", style = MaterialTheme.typography.labelSmall, color = StencilMuted)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(guntherLine, style = MaterialTheme.typography.bodySmall, color = StencilCream.copy(alpha = 0.85f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StepStableAndStakes(
    mode: StakesMode,
    difficulty: DifficultyLevel,
    saveSlotId: String,
    onSelectMode: (StakesMode) -> Unit,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onSelectSlot: (String) -> Unit
) {
    BunkerPanel(title = "MEET THE BAY 02 STABLE", rightTag = "STARTING CREW") {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("cmp_hale", "cmp_kestrel", "cmp_droz").forEach { id ->
                val cmp = CatalogData.INITIAL_COMPANIONS.first { it.id == id }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VoidCoal, RoundedCornerShape(2.dp))
                        .border(1.dp, SteelBorder, RoundedCornerShape(2.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BunkerImage(
                        resId = pilotPortraitRes(cmp.id),
                        contentDescription = cmp.fullName,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${cmp.callsign} — ${cmp.fullName}", style = MaterialTheme.typography.titleSmall, color = StencilCream)
                        Text(cmp.startingChemistry, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                    }
                }
            }
        }
    }

    BunkerPanel(title = "DIFFICULTY", rightTag = difficulty.shortCode) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DifficultyLevel.entries.forEach { d ->
                val sel = d == difficulty
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSelectDifficulty(d) },
                    color = if (sel) AmberTint else VoidCoal,
                    border = BorderStroke(1.dp, if (sel) AmberTelemetry else SteelBorder),
                    shape = RoundedCornerShape(2.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(d.shortCode, style = MaterialTheme.typography.labelSmall, color = if (sel) AmberTelemetry else StencilCream)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(difficulty.description, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
    }

    BunkerPanel(title = "STAKES & PERMADEATH MODE", accentColor = HazardRed, rightTag = "SAVE SLOT") {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            StakesMode.entries.forEach { m ->
                val selected = m == mode
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectMode(m) }
                        .testTag("mode_${m.name.lowercase()}"),
                    color = if (selected) Color(0xFF2B1C17) else VoidCoal,
                    border = BorderStroke(1.dp, if (selected) HazardRed else SteelBorder),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (m == StakesMode.CONTRACTOR) Icons.Filled.Shield else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (selected) HazardRed else StencilMuted
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(m.displayName.uppercase(), style = MaterialTheme.typography.titleSmall, color = if (selected) StencilCream else StencilMuted)
                                StencilBadge(text = m.code, color = if (selected) HazardRed else OliveRim, backgroundColor = VoidCoal)
                            }
                            Text(m.description, style = MaterialTheme.typography.bodySmall, color = StencilMuted)
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("SLOT_1", "SLOT_2", "SLOT_3").forEach { slot ->
                    val sel = slot == saveSlotId
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { onSelectSlot(slot) },
                        color = if (sel) OliveDrab else VoidCoal,
                        border = BorderStroke(1.dp, if (sel) PhosphorGreen else SteelBorder),
                        shape = RoundedCornerShape(2.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(slot.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = if (sel) PhosphorGreen else StencilMuted)
                        }
                    }
                }
            }
        }
    }
}
