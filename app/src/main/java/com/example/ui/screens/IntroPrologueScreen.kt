package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.Origin
import com.example.ui.components.BunkerImage
import com.example.ui.components.FittedStill
import com.example.ui.components.HazardStripeRule
import com.example.ui.components.rememberIsPortraitDrawable
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

private data class PrologueSlide(
    val title: String,
    val headerTag: String,
    @DrawableRes val backgroundRes: Int,
    val imageDescription: String,
    val body: String
)

private fun buildPrologueSlides(origin: Origin): List<PrologueSlide> {
    val originTag = when (origin) {
        Origin.LEASE_BOUND -> "PERSONNEL FILE // LEASE-BOUND"
        Origin.RIM_SCAVENGER -> "PERSONNEL FILE // RIM SCAVENGER"
        Origin.CASHIERED_REGULAR -> "PERSONNEL FILE // CASHIERED REGULAR"
    }
    val originProse = when (origin) {
        Origin.LEASE_BOUND ->
            "There is a worn brass lease plate bolted beside your throttle—your debt, bought out of a corporate court and folded into a mercenary ledger. Every clean contract trims a notch off the principal. Every missed shot adds interest. You didn't come to the Sinks looking for glory; you came because a thirty-ton coffin was the only way to buy your own name back."
        Origin.RIM_SCAVENGER ->
            "You grew up listening to diesel walkers grind past the quarry walls and stripping copper out of rigs the corps left to rot. You know wet concrete and dead sightlines better than any field manual. The veterans in Bay 2 think you're just another twitchy scrap-rat who'll break formation when shells drop—and you've got one month to prove them wrong."
        Origin.CASHIERED_REGULAR ->
            "No flags left on your sleeve, just muscle memory that still checks ammo feeds twice before your brain wakes up, and a redacted service file nobody in the Sinks is polite enough to leave alone. Regular-army doctrine kept you alive once, right up until the day it didn't. Out here, nobody salutes—they just watch to see if you freeze when the glass turns white."
    }
    return listOf(
        PrologueSlide(
            title = "THE BASIN",
            headerTag = "SECTOR 00 // THE SINKS",
            backgroundRes = R.drawable.img_env_act1_front,
            imageDescription = "Flooded strip-mines and rusted rail viaducts in the Sinks",
            body = "Forty kilometers of collapsed strip-mines and flooded rail beds, sunk low enough that the rain never drains out. It pools black with iron oxide and slag dust between rusted viaducts and drowned sorting yards. Up on the Rim, the smelter stacks still burn clean and bright. Down here, people live because the corporate freight lines stopped taking passengers years ago—and nobody leaves the Sinks without paying off a ledger that only ever grows."
        ),
        PrologueSlide(
            title = "THE RIFT",
            headerTag = "DEEP CORE // THE FRACTURE",
            backgroundRes = R.drawable.img_env_act1_squad,
            imageDescription = "Industrial mech lance silhouetted against the deep core rift",
            body = "At the bottom of the basin lies the Fracture—a vertical geothermal fault tapped by Helios and K-Trust to feed the upland grid. They treat it like a bottomless furnace. Old surveyors say the deep rock has been groaning at lower frequencies every winter, low enough to sit in your back teeth on quiet nights. Two years ago, the corporate seismographs stopped publishing raw charts. Everybody noticed. Nobody asked twice."
        ),
        PrologueSlide(
            title = "BURNERS AND PILOTS",
            headerTag = "CONTRACTOR REALITY",
            backgroundRes = R.drawable.img_env_act1_front,
            imageDescription = "Surplus thirty-ton walkers staged across wet concrete",
            body = "To hold the rail lines and strip the dead zones, the corps hire independent stables—leaking iron hangars running thirty-ton surplus walkers welded together from auctioned steel. Inside a cockpit, the air smells of hot hydraulic oil, burnt ozone, and the sour sweat of whoever died in the harness before you. Every unproven driver strapped into a frame is called a Burner: cheap, replaceable, expected to cook out before their debt clears. Nobody hands you the word Pilot on a contract sheet. You earn it the day veterans stop looking through you."
        ),
        PrologueSlide(
            title = "WHY YOU'RE HERE",
            headerTag = originTag,
            backgroundRes = R.drawable.img_env_act1_squad,
            imageDescription = "Bay 2 lance standing in cold rain across the Sink basin",
            body = originProse
        ),
        PrologueSlide(
            title = "BAY 2",
            headerTag = "WEST BROKERAGE // ARRIVAL",
            backgroundRes = R.drawable.img_scene_war_room,
            imageDescription = "Bay 2 War Room lit by amber table lamps and wet concrete",
            body = "You step off the rain-slicked siding into Bay 2. Overhead sodium lamps buzz against corrugated iron. The air smells of cold axle grease, wet concrete, and cheap tobacco drifting from the med-bay doorway where a former army medic everyone calls Doc leans with a dented tin mug. In the corner, Priya Nair's three green CRTs hiss with Rimline static. Sgt. John Rossi watches you cross the deck without a word; Teague \"Tig\" already has fifty credits riding on how long you last. Inside the War Room, Gunther West taps an amber map with a chewed pen. Your first sortie leaves in an hour."
        )
    )
}

@Composable
fun IntroPrologueScreen(
    origin: Origin,
    callsign: String,
    audioMuted: Boolean,
    onToggleMute: () -> Unit,
    onComplete: () -> Unit,
    onSkip: () -> Unit
) {
    val slides = remember(origin) { buildPrologueSlides(origin) }
    var slideIndex by remember { mutableIntStateOf(0) }
    val currentSlide = slides[slideIndex]
    val isFinalSlide = slideIndex == slides.lastIndex
    val proseScroll = rememberScrollState()

    LaunchedEffect(slideIndex) {
        proseScroll.scrollTo(0)
    }

    BackHandler {
        if (slideIndex > 0) {
            slideIndex -= 1
        } else {
            onSkip()
        }
    }

    // Subtle slow atmospheric drift so each painted still breathes without distracting from prose
    val driftTransition = rememberInfiniteTransition(label = "prologue_drift")
    val slowScale by driftTransition.animateFloat(
        initialValue = 1.03f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "prologue_scale"
    )
    val slowPanX by driftTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "prologue_pan_x"
    )

    val isPortraitSlide = rememberIsPortraitDrawable(currentSlide.backgroundRes)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidCoal)
            .clipToBounds()
            .testTag("intro_prologue_screen")
    ) {
        // 1. Full-screen atmospheric painted background with smooth crossfade
        AnimatedContent(
            targetState = currentSlide.backgroundRes,
            transitionSpec = {
                fadeIn(tween(520)) togetherWith fadeOut(tween(420))
            },
            label = "prologue_bg_transition",
            modifier = Modifier.fillMaxSize()
        ) { bgRes ->
            val bgIsPortrait = rememberIsPortraitDrawable(bgRes)
            val driftLayer = Modifier.graphicsLayer {
                scaleX = slowScale
                scaleY = slowScale
                translationX = slowPanX
            }
            if (bgIsPortrait) {
                BunkerImage(
                    resId = bgRes,
                    contentDescription = currentSlide.imageDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(driftLayer)
                )
            } else {
                FittedStill(
                    resId = bgRes,
                    contentDescription = currentSlide.imageDescription,
                    modifier = Modifier.fillMaxSize(),
                    backdropModifier = driftLayer,
                    foregroundAlignment = Alignment.TopCenter,
                    imageModifier = Modifier
                        .fillMaxWidth()
                        .height(maxHeight * 0.45f)
                )
            }
        }

        // 2. Dark industrial vignette + vertical reading scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isPortraitSlide) {
                        Brush.verticalGradient(
                            0.00f to VoidCoal.copy(alpha = 0.78f),
                            0.18f to VoidCoal.copy(alpha = 0.30f),
                            0.42f to VoidCoal.copy(alpha = 0.44f),
                            0.62f to VoidCoal.copy(alpha = 0.86f),
                            1.00f to VoidCoal.copy(alpha = 0.97f)
                        )
                    } else {
                        Brush.verticalGradient(
                            0.00f to VoidCoal.copy(alpha = 0.58f),
                            0.14f to VoidCoal.copy(alpha = 0.08f),
                            0.42f to VoidCoal.copy(alpha = 0.16f),
                            0.58f to VoidCoal.copy(alpha = 0.86f),
                            1.00f to VoidCoal.copy(alpha = 0.97f)
                        )
                    }
                )
        )

        // Subtle scanline + optical frame grid overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineStep = 6.dp.toPx()
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.14f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += lineStep
            }
        }

        // 3. Foreground HUD + Narrative layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: slide counter on left, mute & SKIP INTRO on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(BunkerObsidian.copy(alpha = 0.85f))
                            .border(1.dp, SteelBorder, RoundedCornerShape(2.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(AmberTelemetry, RoundedCornerShape(1.dp))
                        )
                        Text(
                            text = "PROLOGUE %02d / %02d".format(slideIndex + 1, slides.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberTelemetry,
                            modifier = Modifier.testTag("intro_slide_counter")
                        )
                    }
                    // 5-segment progress indicator
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        slides.indices.forEach { idx ->
                            val filled = idx <= slideIndex
                            Box(
                                modifier = Modifier
                                    .width(if (idx == slideIndex) 26.dp else 14.dp)
                                    .height(3.dp)
                                    .background(
                                        if (filled) AmberTelemetry else SteelBorder.copy(alpha = 0.8f),
                                        RoundedCornerShape(1.dp)
                                    )
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("intro_mute_button")
                    ) {
                        Icon(
                            imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_toggle_audio),
                            tint = StencilMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onSkip,
                        shape = RoundedCornerShape(2.dp),
                        border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.72f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = BunkerObsidian.copy(alpha = 0.82f),
                            contentColor = AmberTelemetry
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("intro_skip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.intro_skip),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom narrative panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(BunkerObsidian.copy(alpha = 0.92f))
                    .border(1.dp, SteelBorder, RoundedCornerShape(3.dp))
            ) {
                HazardStripeRule(modifier = Modifier.fillMaxWidth())

                AnimatedContent(
                    targetState = slideIndex,
                    transitionSpec = {
                        (fadeIn(tween(320)) + slideInVertically(tween(320)) { it / 14 }) togetherWith
                            fadeOut(tween(180))
                    },
                    label = "prologue_text_transition",
                    modifier = Modifier.fillMaxWidth()
                ) { idx ->
                    val slide = slides[idx]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = slide.headerTag,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberTelemetry,
                                modifier = Modifier.testTag("intro_slide_tag")
                            )
                            if (idx == 3 && callsign.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(AmberTint)
                                        .border(1.dp, AmberTelemetry.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "CALLSIGN // ${callsign.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberTelemetry
                                    )
                                }
                            }
                        }

                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = StencilCream,
                            modifier = Modifier.testTag("intro_slide_title")
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(SteelBorder)
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp)
                                .verticalScroll(proseScroll)
                        ) {
                            Text(
                                text = slide.body,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.5.sp,
                                    lineHeight = 23.sp
                                ),
                                color = StencilCream.copy(alpha = 0.94f),
                                modifier = Modifier.testTag("intro_slide_body")
                            )
                        }
                    }
                }

                // Bottom CTA bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(OliveDrabDeep.copy(alpha = 0.72f))
                        .border(1.dp, SteelBorder.copy(alpha = 0.65f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (slideIndex > 0) {
                        OutlinedButton(
                            onClick = { slideIndex -= 1 },
                            shape = RoundedCornerShape(2.dp),
                            border = BorderStroke(1.dp, SteelBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = BunkerObsidian,
                                contentColor = StencilMuted
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("intro_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_previous_slide),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isFinalSlide) {
                                onComplete()
                            } else {
                                slideIndex += 1
                            }
                        },
                        shape = RoundedCornerShape(2.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberTelemetry,
                            contentColor = VoidCoal
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("intro_continue_button")
                    ) {
                        Text(
                            text = stringResource(
                                if (isFinalSlide) R.string.intro_enter_bay2 else R.string.intro_continue
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.4.sp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
