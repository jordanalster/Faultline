package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.BunkerObsidian
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.OliveRim
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.RustDark
import com.example.ui.theme.RustedSteel
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

/** Industrial olive-drab & rusted steel panel with subtle rivet corners and top rule. */
@Composable
fun BunkerPanel(
    modifier: Modifier = Modifier,
    title: String? = null,
    accentColor: Color = AmberTelemetry,
    rightTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = OliveDrabDeep,
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, SteelBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Subtle top rusted/amber bulkhead strip
                    drawRect(
                        color = accentColor.copy(alpha = 0.72f),
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx())
                    )
                    // Corner rivet ticks
                    val r = 2f
                    val inset = 8f
                    val rivetColor = Color(0xFF565E51)
                    drawCircle(rivetColor, r, Offset(inset, size.height - inset))
                    drawCircle(rivetColor, r, Offset(size.width - inset, size.height - inset))
                }
        ) {
            if (title != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(OliveDrab.copy(alpha = 0.92f), BunkerObsidian.copy(alpha = 0.85f))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(13.dp)
                                .background(accentColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = StencilCream
                        )
                    }
                    if (rightTag != null) {
                        Text(
                            text = rightTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(SteelBorder)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                content = content
            )
        }
    }
}

@Composable
fun StencilBadge(
    text: String,
    color: Color = AmberTelemetry,
    backgroundColor: Color = AmberTint,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(backgroundColor)
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
fun WingmanBadge(modifier: Modifier = Modifier) {
    StencilBadge(
        text = "WINGMAN",
        color = AmberTelemetry,
        backgroundColor = Color(0xFF2F2411),
        modifier = modifier
    )
}

@Composable
fun CommsChannelPill(
    mode: com.example.domain.CommsChannelMode,
    patchedCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val label = if (mode == com.example.domain.CommsChannelMode.VOSS_PATCHED && patchedCount > 0) {
        "${mode.badge} ($patchedCount)"
    } else {
        mode.badge
    }
    StencilBadge(
        text = label,
        color = Color(mode.accentHex),
        backgroundColor = Color(0xFF121412).copy(alpha = 0.88f),
        modifier = modifier
    )
}

@Composable
fun AttitudeReactionStrip(
    reactions: List<com.example.domain.AttitudeReaction>,
    wingmanNotice: String? = null,
    modifier: Modifier = Modifier
) {
    if (reactions.isEmpty() && wingmanNotice.isNullOrBlank()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        wingmanNotice?.let { notice ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2F2411), RoundedCornerShape(2.dp))
                    .border(1.dp, AmberTelemetry.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(notice, style = MaterialTheme.typography.labelSmall, color = AmberTelemetry)
                Text("BEST FRIEND", style = MaterialTheme.typography.labelSmall, color = StencilCream)
            }
        }
        reactions.forEach { rx ->
            val accent = Color(rx.sentiment.accentHex)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (rx.isCaughtHacker) Color(0xFF2E1412) else Color(0xFF151815),
                        RoundedCornerShape(2.dp)
                    )
                    .border(1.dp, accent.copy(alpha = if (rx.isCaughtHacker) 0.9f else 0.55f), RoundedCornerShape(2.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rx.headline,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = rx.sourceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = StencilMuted
                )
            }
        }
    }
}

@Composable
fun TelemetryStatBar(
    label: String,
    valueText: String,
    progress: Float,
    color: Color = PhosphorGreen,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = StencilMuted
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(BunkerObsidian)
                .border(1.dp, SteelBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.65f), color)
                        )
                    )
            )
        }
    }
}

@Composable
fun HazardStripeRule(modifier: Modifier = Modifier, primary: Color = RustedSteel, secondary: Color = RustDark) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .drawBehind {
                drawRect(secondary)
                val stripeW = 10.dp.toPx()
                var x = -size.height
                while (x < size.width + size.height) {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(x, size.height)
                        lineTo(x + stripeW * 0.55f, size.height)
                        lineTo(x + stripeW * 0.55f + size.height, 0f)
                        lineTo(x + size.height, 0f)
                        close()
                    }
                    drawPath(path, primary.copy(alpha = 0.72f))
                    x += stripeW * 1.4f
                }
            }
    )
}

@Composable
fun BunkerImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

/** Checks intrinsic bitmap bounds without allocating pixels to detect portrait vs landscape stills. */
@Composable
fun rememberIsPortraitDrawable(@DrawableRes resId: Int): Boolean {
    val context = LocalContext.current
    return remember(resId) {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching { BitmapFactory.decodeResource(context.resources, resId, opts) }
        opts.outHeight > opts.outWidth && opts.outWidth > 0
    }
}

/**
 * Displays a full uncropped image (ContentScale.Fit) over a darkened, blurred copy of itself
 * so letterbox areas blend seamlessly into the scene rather than showing flat bars.
 */
@Composable
fun FittedStill(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier.fillMaxSize(),
    backdropModifier: Modifier = Modifier,
    backdropAlpha: Float = 0.55f,
    foregroundAlignment: Alignment = Alignment.Center
) {
    Box(modifier = modifier.clipToBounds().background(VoidCoal)) {
        BunkerImage(
            resId = resId,
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .then(backdropModifier)
                .blur(18.dp)
        )
        Box(Modifier.fillMaxSize().background(VoidCoal.copy(alpha = backdropAlpha)))
        BunkerImage(
            resId = resId,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(foregroundAlignment)
                .then(imageModifier)
        )
    }
}

@Composable
fun AlertPill(text: String, isDanger: Boolean = false, modifier: Modifier = Modifier) {
    val fg = if (isDanger) HazardRed else AmberTelemetry
    val bg = if (isDanger) Color(0xFF331512) else Color(0xFF281F12)
    Box(
        modifier = modifier
            .border(1.dp, fg.copy(alpha = 0.65f), RoundedCornerShape(2.dp))
            .background(bg, RoundedCornerShape(2.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = fg)
    }
}

val OliveCardBorder = BorderStroke(1.dp, OliveRim.copy(alpha = 0.7f))

@DrawableRes
fun mechConceptDrawableRes(mechClass: com.example.domain.MechClass): Int = when (mechClass) {
    com.example.domain.MechClass.SCOUT -> com.example.R.drawable.img_mech_scout
    com.example.domain.MechClass.ASSAULT -> com.example.R.drawable.img_mech_assault
    com.example.domain.MechClass.ARTILLERY -> com.example.R.drawable.img_mech_artillery
}

@DrawableRes
fun pilotPortraitRes(idOrCallsign: String?, isDamaged: Boolean = false): Int {
    val key = idOrCallsign.orEmpty().lowercase()
    return when {
        "voss" in key || "gunther" in key -> com.example.R.drawable.img_voss_portrait
        "kestrel" in key || "vex" in key || "talia" in key ->
            if (isDamaged) com.example.R.drawable.img_pilot_vex_dmg else com.example.R.drawable.img_pilot_vex
        "hale" in key || "marcus" in key ->
            if (isDamaged) com.example.R.drawable.img_pilot_hale_dmg else com.example.R.drawable.img_pilot_hale
        "droz" in key || "anvil" in key || "piotr" in key ->
            if (isDamaged) com.example.R.drawable.img_pilot_droz_dmg else com.example.R.drawable.img_pilot_droz
        "sato" in key || "needle" in key || "kenji" in key ->
            if (isDamaged) com.example.R.drawable.img_pilot_sato_dmg else com.example.R.drawable.img_pilot_sato
        "bram" in key || "iron" in key ->
            if (isDamaged) com.example.R.drawable.img_pilot_bram_dmg else com.example.R.drawable.img_pilot_bram
        "priya" in key || "static" in key -> com.example.R.drawable.img_pilot_priya
        "doc" in key || "damien" in key || "woods" in key -> com.example.R.drawable.img_pilot_doc
        "ashhound" in key || "rourke" in key || "crow" in key || "weld" in key ||
            "rival" in key || "silt" in key || "crane" in key || "rivet" in key ||
            "vance" in key || "orlov" in key || "mercer" in key ->
            if (isDamaged) com.example.R.drawable.img_rival_ace_dmg else com.example.R.drawable.img_rival_ace
        "aegis" in key -> com.example.R.drawable.img_battle_boss
        else -> if (isDamaged) com.example.R.drawable.img_cockpit_damaged else com.example.R.drawable.img_cockpit_comms
    }
}

enum class StoryStillKey {
    ACTION_ASSAULT,
    ACTION_SCOUT,
    ACTION_ARTILLERY,
    ENV_ACT1_FRONT,
    ENV_ACT1_SQUAD,
    ENV_ACT2_FRONT,
    ENV_ACT2_SQUAD,
    ENV_ACT3_FRONT,
    ENV_ACT3_SQUAD,
    ENV_ACT4_FRONT,
    ENV_ACT4_SQUAD,
    COCKPIT_COMMS,
    COCKPIT_HELIOS,
    COCKPIT_IRONWAY,
    COCKPIT_RIMLINE,
    COCKPIT_KTRUST,
    COCKPIT_DAMAGED,
    BOSS_VAULT,
    HANGAR_BAY,
    WAR_ROOM,
    FRACTURE_BANNER,
    MECH_SCOUT,
    MECH_ASSAULT,
    MECH_ARTILLERY
}

fun actEnvStillKey(act: Int, withWingman: Boolean): StoryStillKey = when (act.coerceIn(1, 4)) {
    1 -> if (withWingman) StoryStillKey.ENV_ACT1_SQUAD else StoryStillKey.ENV_ACT1_FRONT
    2 -> if (withWingman) StoryStillKey.ENV_ACT2_SQUAD else StoryStillKey.ENV_ACT2_FRONT
    3 -> if (withWingman) StoryStillKey.ENV_ACT3_SQUAD else StoryStillKey.ENV_ACT3_FRONT
    else -> if (withWingman) StoryStillKey.ENV_ACT4_SQUAD else StoryStillKey.ENV_ACT4_FRONT
}

fun cockpitBrandStillKey(
    brand: com.example.domain.CockpitBrand,
    heavilyDamaged: Boolean = false
): StoryStillKey = if (heavilyDamaged) {
    StoryStillKey.COCKPIT_DAMAGED
} else {
    when (brand) {
        com.example.domain.CockpitBrand.SURPLUS -> StoryStillKey.COCKPIT_COMMS
        com.example.domain.CockpitBrand.HELIOS -> StoryStillKey.COCKPIT_HELIOS
        com.example.domain.CockpitBrand.IRONWAY -> StoryStillKey.COCKPIT_IRONWAY
        com.example.domain.CockpitBrand.RIMLINE -> StoryStillKey.COCKPIT_RIMLINE
        com.example.domain.CockpitBrand.K_TRUST -> StoryStillKey.COCKPIT_KTRUST
    }
}

@DrawableRes
fun cockpitBrandDrawableRes(brand: com.example.domain.CockpitBrand): Int =
    storyStillRes(cockpitBrandStillKey(brand, heavilyDamaged = false))

@DrawableRes
fun storyStillRes(key: StoryStillKey): Int = when (key) {
    StoryStillKey.ACTION_ASSAULT -> com.example.R.drawable.img_battle_action
    StoryStillKey.ACTION_SCOUT -> com.example.R.drawable.img_battle_scout
    StoryStillKey.ACTION_ARTILLERY -> com.example.R.drawable.img_battle_artillery
    StoryStillKey.ENV_ACT1_FRONT -> com.example.R.drawable.img_env_act1_front
    StoryStillKey.ENV_ACT1_SQUAD -> com.example.R.drawable.img_env_act1_squad
    StoryStillKey.ENV_ACT2_FRONT -> com.example.R.drawable.img_env_act2_front
    StoryStillKey.ENV_ACT2_SQUAD -> com.example.R.drawable.img_env_act2_squad
    StoryStillKey.ENV_ACT3_FRONT -> com.example.R.drawable.img_env_act3_front
    StoryStillKey.ENV_ACT3_SQUAD -> com.example.R.drawable.img_env_act3_squad
    StoryStillKey.ENV_ACT4_FRONT -> com.example.R.drawable.img_env_act4_front
    StoryStillKey.ENV_ACT4_SQUAD -> com.example.R.drawable.img_env_act4_squad
    StoryStillKey.COCKPIT_COMMS -> com.example.R.drawable.img_cockpit_comms
    StoryStillKey.COCKPIT_HELIOS -> com.example.R.drawable.img_cockpit_helios
    StoryStillKey.COCKPIT_IRONWAY -> com.example.R.drawable.img_cockpit_ironway
    StoryStillKey.COCKPIT_RIMLINE -> com.example.R.drawable.img_cockpit_rimline
    StoryStillKey.COCKPIT_KTRUST -> com.example.R.drawable.img_cockpit_ktrust
    StoryStillKey.COCKPIT_DAMAGED -> com.example.R.drawable.img_cockpit_damaged
    StoryStillKey.BOSS_VAULT -> com.example.R.drawable.img_battle_boss
    StoryStillKey.HANGAR_BAY -> com.example.R.drawable.img_hangar_bay
    StoryStillKey.WAR_ROOM -> com.example.R.drawable.img_scene_war_room
    StoryStillKey.FRACTURE_BANNER -> com.example.R.drawable.img_fracture_banner
    StoryStillKey.MECH_SCOUT -> com.example.R.drawable.img_mech_scout
    StoryStillKey.MECH_ASSAULT -> com.example.R.drawable.img_mech_assault
    StoryStillKey.MECH_ARTILLERY -> com.example.R.drawable.img_mech_artillery
}

@DrawableRes
fun playerAvatarDrawableRes(avatar: com.example.domain.PlayerAvatar): Int = when (avatar) {
    com.example.domain.PlayerAvatar.M_STANDARD -> com.example.R.drawable.img_player_male
    com.example.domain.PlayerAvatar.M_VET -> com.example.R.drawable.img_player_male_vet
    com.example.domain.PlayerAvatar.M_GINGER -> com.example.R.drawable.img_av_m_ginger
    com.example.domain.PlayerAvatar.M_INKED -> com.example.R.drawable.img_av_m_inked
    com.example.domain.PlayerAvatar.M_BLONDE_SCAR -> com.example.R.drawable.img_av_m_blonde_scar
    com.example.domain.PlayerAvatar.M_BEARD_DARK -> com.example.R.drawable.img_av_m_beard_dark
    com.example.domain.PlayerAvatar.M_YOUNG_ACE -> com.example.R.drawable.img_av_m_young_ace
    com.example.domain.PlayerAvatar.M_HELMET,
    com.example.domain.PlayerAvatar.F_HELMET,
    com.example.domain.PlayerAvatar.NB_HELMET -> com.example.R.drawable.img_player_helmet
    com.example.domain.PlayerAvatar.M_MASK_HALF,
    com.example.domain.PlayerAvatar.F_MASK_HALF,
    com.example.domain.PlayerAvatar.NB_MASK_HALF -> com.example.R.drawable.img_player_mask_half
    com.example.domain.PlayerAvatar.M_SHADOW,
    com.example.domain.PlayerAvatar.F_SHADOW,
    com.example.domain.PlayerAvatar.NB_SHADOW -> com.example.R.drawable.img_player_shadow

    com.example.domain.PlayerAvatar.F_STANDARD -> com.example.R.drawable.img_player_female
    com.example.domain.PlayerAvatar.F_INKED -> com.example.R.drawable.img_player_female_ink
    com.example.domain.PlayerAvatar.F_BRAID -> com.example.R.drawable.img_av_f_braid
    com.example.domain.PlayerAvatar.F_SILVER_VET -> com.example.R.drawable.img_av_f_silver_vet
    com.example.domain.PlayerAvatar.F_GOTH_MASK -> com.example.R.drawable.img_av_f_goth_mask
    com.example.domain.PlayerAvatar.F_BLONDE_SCAR -> com.example.R.drawable.img_av_f_blonde_scar
    com.example.domain.PlayerAvatar.F_CURLY_ACE -> com.example.R.drawable.img_av_f_curly_ace

    com.example.domain.PlayerAvatar.NB_STANDARD -> com.example.R.drawable.img_player_nb
    com.example.domain.PlayerAvatar.NB_SILVER -> com.example.R.drawable.img_player_nb_silver
    com.example.domain.PlayerAvatar.NB_COPPER_INK -> com.example.R.drawable.img_av_nb_copper_ink
    com.example.domain.PlayerAvatar.NB_BUZZ_SCAR -> com.example.R.drawable.img_av_nb_buzz_scar
    com.example.domain.PlayerAvatar.NB_DARK_BRAID -> com.example.R.drawable.img_av_nb_dark_braid
    com.example.domain.PlayerAvatar.NB_ASH_GLASSES -> com.example.R.drawable.img_av_nb_ash_glasses
    com.example.domain.PlayerAvatar.NB_FRECKLES_RED -> com.example.R.drawable.img_av_nb_freckles_red
}

@DrawableRes
fun romancePortraitRes(companionId: String): Int? = when (companionId) {
    "cmp_kestrel" -> com.example.R.drawable.img_romance_vex
    "cmp_priya" -> com.example.R.drawable.img_romance_priya
    "cmp_hale" -> com.example.R.drawable.img_romance_hale
    "cmp_sato" -> com.example.R.drawable.img_romance_sato
    "cmp_droz" -> com.example.R.drawable.img_romance_droz
    else -> null
}

@Composable
fun PlayerPortraitView(
    appearance: com.example.domain.PilotAppearance,
    modifier: Modifier = Modifier,
    borderColor: Color = AmberTelemetry
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFF101210))
            .border(1.dp, borderColor.copy(alpha = 0.78f), RoundedCornerShape(3.dp))
    ) {
        BunkerImage(
            resId = playerAvatarDrawableRes(appearance.avatar),
            contentDescription = appearance.avatar.label,
            modifier = Modifier.fillMaxSize()
        )
    }
}
