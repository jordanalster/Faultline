package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.domain.ProjectileKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class MusicTrack {
    MENU_THEME,
    HANGAR,
    CONVERSATION,
    WAR_ROOM,
    ACT_1,
    ACT_2,
    ACT_3,
    ACT_4,
    BOSS_AEGIS
}

enum class SfxEvent {
    UI_CLICK,
    EQUIP_CLUNK,
    COMMS_CHIRP,
    AUTOCANNON,
    SIEGE_SHELL,
    ROCKET,
    PILE_SPIKE,
    PD_TRACER,
    EXPLOSION,
    HIT_CLANG,
    // Kept as enum aliases mapped to quiet UI clicks so existing scripts stay source-compatible
    BEER_OPEN
}

/**
 * Grounded moody ambient music & clean UI/combat SFX synthesizer using Android AudioTrack.
 * - Zero noisy garage sound effects.
 * - Rich warm minor-chord ambient swells inspired by Elden Ring / Armored Core VI skies,
 *   adapting smoothly across Menus, Hangar, Conversations, War Room, Acts 1–4, and AEGIS-00.
 * - Tasteful low-passed UI clicks and situational combat choice sounds.
 */
class FaultlineAudioEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile
    var isMuted: Boolean = false
        private set

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var activeTrack: MusicTrack = MusicTrack.MENU_THEME
        private set

    @Volatile
    var criticalTension: Boolean = false

    @Volatile
    private var paused: Boolean = false

    private val activeSfx = java.util.concurrent.CopyOnWriteArrayList<ActiveVoice>()

    private class ActiveVoice(
        val samples: ShortArray,
        var pos: Int = 0,
        val gain: Float = 1f
    )

    private val sfxCache: Map<SfxEvent, ShortArray> by lazy {
        mapOf(
            SfxEvent.UI_CLICK to synthClick(),
            SfxEvent.EQUIP_CLUNK to synthEquipClunk(),
            SfxEvent.COMMS_CHIRP to synthCommsChirp(),
            SfxEvent.AUTOCANNON to synthAutocannon(),
            SfxEvent.SIEGE_SHELL to synthSiegeShell(),
            SfxEvent.ROCKET to synthRocket(),
            SfxEvent.PILE_SPIKE to synthPileSpike(),
            SfxEvent.PD_TRACER to synthPdTracer(),
            SfxEvent.EXPLOSION to synthExplosion(),
            SfxEvent.HIT_CLANG to synthHitClang(),
            SfxEvent.BEER_OPEN to synthClick()
        )
    }

    fun start() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (e: Exception) {
                Log.w("FaultlineAudio", "AudioTrack unavailable in this environment", e)
                return@launch
            }

            try {
                track.play()
                val chunk = ShortArray(1024)
                var sampleIndex = 0L
                var lp1 = 0f
                var lp2 = 0f
                var currentCutoff = 0.14f

                while (isActive) {
                    if (paused || isMuted) {
                        delay(60L)
                        continue
                    }
                    val mode = activeTrack
                    val targetCutoff = when (mode) {
                        MusicTrack.HANGAR, MusicTrack.CONVERSATION -> 0.085f
                        MusicTrack.MENU_THEME, MusicTrack.WAR_ROOM -> 0.105f
                        MusicTrack.ACT_1, MusicTrack.ACT_2 -> 0.14f
                        MusicTrack.ACT_3 -> 0.13f
                        MusicTrack.ACT_4 -> 0.165f
                        MusicTrack.BOSS_AEGIS -> 0.21f
                    }
                    for (i in chunk.indices) {
                        currentCutoff += (targetCutoff - currentCutoff) * 0.0004f
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        var music = synthMoodyScore(mode, t) * 0.36f
                        // Two-pole warm analog low-pass filter for lush cinematic ambience
                        lp1 += (music - lp1) * currentCutoff
                        lp2 += (lp1 - lp2) * (currentCutoff * 1.15f)
                        var mix = lp2

                        // Subtle heartbeat thrum if hull is critical during sorties
                        if (criticalTension && mode != MusicTrack.HANGAR && mode != MusicTrack.MENU_THEME) {
                            val hbPeriod = 0.88
                            val p = (t % hbPeriod) / hbPeriod
                            val beat1 = if (p < 0.18) exp(-p * 26.0) * sin(2.0 * PI * 48.0 * (t % hbPeriod)) else 0.0
                            val beat2 = if (p in 0.22..0.38) {
                                val dt = p - 0.22
                                exp(-dt * 28.0) * sin(2.0 * PI * 42.0 * dt) * 0.72
                            } else 0.0
                            mix += ((beat1 + beat2) * 0.16).toFloat()
                        }

                        // Mix clean one-shot UI/combat SFX voices on top
                        if (activeSfx.isNotEmpty()) {
                            var sfxSum = 0f
                            val iter = activeSfx.iterator()
                            while (iter.hasNext()) {
                                val v = iter.next()
                                if (v.pos < v.samples.size) {
                                    sfxSum += (v.samples[v.pos] / 32767f) * v.gain
                                    v.pos++
                                } else {
                                    activeSfx.remove(v)
                                }
                            }
                            mix += sfxSum * 0.42f
                        }

                        val clamped = mix.coerceIn(-0.92f, 0.92f)
                        chunk[i] = (clamped * 32767f).toInt().toShort()
                        sampleIndex++
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (e: Exception) {
                Log.w("FaultlineAudio", "Audio loop stopped", e)
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun setTrack(track: MusicTrack) {
        activeTrack = track
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun toggleMute(): Boolean {
        isMuted = !isMuted
        return isMuted
    }

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
    }

    fun play(event: SfxEvent, gain: Float = 0.75f) {
        if (!sfxEnabled || isMuted || paused) return
        val samples = sfxCache[event] ?: return
        if (activeSfx.size > 6) activeSfx.removeAt(0)
        activeSfx.add(ActiveVoice(samples, 0, gain))
    }

    fun playProjectile(kind: ProjectileKind) {
        when (kind) {
            ProjectileKind.AUTOCANNON -> play(SfxEvent.AUTOCANNON, 0.45f)
            ProjectileKind.SIEGE_SHELL -> play(SfxEvent.SIEGE_SHELL, 0.65f)
            ProjectileKind.ROCKET -> play(SfxEvent.ROCKET, 0.50f)
            ProjectileKind.PILE_SPIKE -> play(SfxEvent.PILE_SPIKE, 0.70f)
            ProjectileKind.PD_TRACER -> play(SfxEvent.PD_TRACER, 0.30f)
            ProjectileKind.BOSS_BEAM -> play(SfxEvent.SIEGE_SHELL, 0.68f)
        }
    }

    fun release() {
        musicJob?.cancel()
        scope.cancel()
    }

    // ---- Moody Cinematic Score Synthesizer (minor-9th pads, cello fifths, distant bells) ----
    private data class Chord(val bass: Double, val third: Double, val fifth: Double, val color: Double)

    private val menuChords = listOf(
        Chord(55.00, 130.81, 164.81, 246.94), // Am9 — wistful overcast sky
        Chord(43.65, 130.81, 164.81, 220.00), // Fmaj7 — wide horizon
        Chord(49.00, 146.83, 174.61, 220.00), // Dm/B dim-softened feel
        Chord(41.20, 123.47, 164.81, 196.00)  // Em
    )

    private val hangarChords = listOf(
        Chord(61.74, 146.83, 185.00, 220.00), // Bm7 — calm steel refuge
        Chord(55.00, 130.81, 164.81, 246.94), // Am9
        Chord(49.00, 123.47, 146.83, 185.00), // Gmaj7/B warmth
        Chord(46.25, 138.59, 164.81, 220.00)  // F#m7
    )

    private val convoChords = listOf(
        Chord(65.41, 155.56, 196.00, 233.08), // Cm7 — tense intimate radio wire
        Chord(51.91, 155.56, 196.00, 246.94), // Abmaj7
        Chord(58.27, 138.59, 174.61, 233.08), // Bbm-ish shadow
        Chord(49.00, 146.83, 174.61, 207.65)  // G half-dim hush
    )

    private val actChords = listOf(
        Chord(55.00, 130.81, 164.81, 196.00), // Am
        Chord(49.00, 116.54, 146.83, 174.61), // Gm
        Chord(43.65, 130.81, 164.81, 207.65), // F dark
        Chord(41.20, 123.47, 155.56, 196.00)  // E somber
    )

    private val fractureChords = listOf(
        Chord(43.65, 103.83, 130.81, 196.00), // Fm — apocalyptic crimson ash
        Chord(41.20, 123.47, 155.56, 185.00), // E dark
        Chord(36.71, 110.00, 130.81, 164.81), // Dm
        Chord(38.89, 116.54, 146.83, 174.61)  // Eb tension
    )

    private fun synthMoodyScore(track: MusicTrack, t: Double): Float {
        val (barSec, chords, pulseAmp, bellGain, detune) = when (track) {
            MusicTrack.MENU_THEME -> ScoreParams(6.4, menuChords, 0.08f, 0.22f, 0.004)
            MusicTrack.HANGAR -> ScoreParams(7.2, hangarChords, 0.04f, 0.16f, 0.003)
            MusicTrack.CONVERSATION -> ScoreParams(6.8, convoChords, 0.06f, 0.18f, 0.0025)
            MusicTrack.WAR_ROOM -> ScoreParams(7.0, menuChords, 0.09f, 0.20f, 0.0035)
            MusicTrack.ACT_1 -> ScoreParams(5.2, actChords, 0.24f, 0.15f, 0.005)
            MusicTrack.ACT_2 -> ScoreParams(4.6, convoChords, 0.30f, 0.14f, 0.0055)
            MusicTrack.ACT_3 -> ScoreParams(5.8, fractureChords, 0.28f, 0.24f, 0.0065)
            MusicTrack.ACT_4 -> ScoreParams(4.0, fractureChords, 0.38f, 0.18f, 0.007)
            MusicTrack.BOSS_AEGIS -> ScoreParams(2.9, fractureChords, 0.56f, 0.16f, 0.0085)
        }
        val chordIdx = ((t / barSec).toInt()) % chords.size
        val barPos = (t % barSec) / barSec
        val chord = chords[chordIdx]

        // Smooth crossfaded swell inside every chord bar
        val swell = (sin(barPos * PI) * 0.45 + 0.55).toFloat()
        val lfo = (sin(2.0 * PI * 0.11 * t) * 0.5 + 0.5).toFloat()

        // Rich detuned string/organ pad (zero harsh square/buzz)
        val bass = sin(2.0 * PI * chord.bass * t) * 0.48 +
            sin(2.0 * PI * chord.bass * (1.0 + detune) * t) * 0.24
        val voice3 = sin(2.0 * PI * chord.third * t) * 0.22 +
            sin(2.0 * PI * chord.third * (1.0 - detune) * t) * 0.12
        val voice5 = sin(2.0 * PI * chord.fifth * t) * 0.24
        val voiceC = sin(2.0 * PI * chord.color * t) * (0.10 + lfo * 0.10)
        val pad = (bass + voice3 + voice5 + voiceC).toFloat() * swell * 0.55f

        // Distant mournful war-drum / cello pizzicato pulse (very soft on menus/hangar/convo)
        val beatDiv = if (track == MusicTrack.BOSS_AEGIS) 4.0 else 2.0
        val beatPos = ((t * beatDiv) / barSec) % 1.0
        val drumEnv = exp(-beatPos * 7.5).toFloat()
        val drum = sin(2.0 * PI * (chord.bass * (0.95 + exp(-beatPos * 12.0) * 0.55)) * (beatPos * (barSec / beatDiv))).toFloat() * drumEnv * pulseAmp

        // Delicate high atmospheric chime on bar boundaries (Elden Ring melancholy tone)
        val chime = if (barPos < 0.72) {
            val f = if (barPos < 0.36) chord.color * 2.0 else chord.fifth * 2.0
            val dt = if (barPos < 0.36) barPos else barPos - 0.36
            sin(2.0 * PI * f * t).toFloat() * exp(-dt * 7.2).toFloat() * bellGain
        } else 0f

        return pad + drum + chime
    }

    private data class ScoreParams(
        val barSec: Double,
        val chords: List<Chord>,
        val pulseAmp: Float,
        val bellGain: Float,
        val detune: Double
    )

    // ---- Crisp Soft UI & Situational Combat SFX ----
    private fun makeBuffer(sec: Float, gen: (Int, Float) -> Float): ShortArray {
        val len = (sampleRate * sec).toInt().coerceAtLeast(64)
        return ShortArray(len) { i ->
            val t = i.toFloat() / sampleRate
            (gen(i, t).coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
    }

    private fun synthClick(): ShortArray = makeBuffer(0.038f) { _, t ->
        val tone = sin(2.0 * PI * (620.0 - t * 2400.0) * t).toFloat()
        tone * exp(-t * 110f) * 0.38f
    }

    private fun synthEquipClunk(): ShortArray = makeBuffer(0.11f) { _, t ->
        val low = sin(2.0 * PI * (180.0 - t * 650.0) * t).toFloat() * exp(-t * 32f) * 0.55f
        val confirm = sin(2.0 * PI * 520.0 * t).toFloat() * exp(-t * 48f) * 0.25f
        low + confirm
    }

    private fun synthCommsChirp(): ShortArray = makeBuffer(0.12f) { _, t ->
        val a = if (t < 0.045f) sin(2.0 * PI * 740.0 * t).toFloat() * exp(-t * 40f) else 0f
        val b = if (t in 0.055f..0.11f) sin(2.0 * PI * 980.0 * (t - 0.055f)).toFloat() * exp(-(t - 0.055f) * 38f) else 0f
        (a + b) * 0.30f
    }

    private fun synthAutocannon(): ShortArray = makeBuffer(0.14f) { _, t ->
        val noise = (Random.nextFloat() * 2f - 1f) * exp(-t * 32f) * 0.42f
        val punch = sin(2.0 * PI * (120.0 * exp(-t * 15f) + 46.0) * t).toFloat() * exp(-t * 22f) * 0.65f
        noise + punch
    }

    private fun synthSiegeShell(): ShortArray = makeBuffer(0.48f) { _, t ->
        val boom = sin(2.0 * PI * (82.0 * exp(-t * 5.2f) + 28.0) * t).toFloat() * exp(-t * 4.8f)
        val blast = (Random.nextFloat() * 2f - 1f) * exp(-t * 7.2f) * 0.45f
        boom * 0.78f + blast
    }

    private fun synthRocket(): ShortArray = makeBuffer(0.28f) { _, t ->
        val whoosh = (Random.nextFloat() * 2f - 1f) * (0.25f + t * 1.1f).coerceAtMost(0.55f) * exp(-t * 5.8f)
        val sub = sin(2.0 * PI * (180.0 + t * 120.0) * t).toFloat() * exp(-t * 8f) * 0.18f
        whoosh + sub
    }

    private fun synthPileSpike(): ShortArray = makeBuffer(0.24f) { _, t ->
        val slam = sin(2.0 * PI * (150.0 * exp(-t * 14f) + 42.0) * t).toFloat() * exp(-t * 13f) * 0.85f
        val ping = sin(2.0 * PI * 980.0 * t).toFloat() * exp(-t * 22f) * 0.25f
        slam + ping
    }

    private fun synthPdTracer(): ShortArray = makeBuffer(0.055f) { _, t ->
        sin(2.0 * PI * (960.0 - t * 3200.0) * t).toFloat() * exp(-t * 62f) * 0.28f
    }

    private fun synthExplosion(): ShortArray = makeBuffer(0.56f) { _, t ->
        val sub = sin(2.0 * PI * (64.0 * exp(-t * 4.2f) + 26.0) * t).toFloat() * exp(-t * 4.0f)
        val roar = (Random.nextFloat() * 2f - 1f) * exp(-t * 5.0f) * 0.52f
        sub * 0.75f + roar
    }

    private fun synthHitClang(): ShortArray = makeBuffer(0.18f) { _, t ->
        (sin(2.0 * PI * 420.0 * t) * 0.45 + sin(2.0 * PI * 760.0 * t) * 0.25).toFloat() * exp(-t * 18f)
    }
}

/** Quiet crew ticker banter lines displayed in the Hangar without garage noise FX. */
object HangarBanter {
    data class BanterLine(val speaker: String, val text: String, val sfx: SfxEvent)

    val LINES: List<BanterLine> = listOf(
        BanterLine("ROSSI-02", "EM haze is thick over Sector 04 tonight. Check your canopy wipers.", SfxEvent.UI_CLICK),
        BanterLine("TIG-09", "Tell Droz I finally beat his viaduct clear time. By six seconds.", SfxEvent.UI_CLICK),
        BanterLine("ANVIL-4", "Keep laughing, Tig. Last sortie my mortar cleared your flank twice.", SfxEvent.UI_CLICK),
        BanterLine("NEEDLE-3", "Exchange prices jumped on legs again. Somebody's stockpiling before Core 00.", SfxEvent.UI_CLICK),
        BanterLine("ROSSI-02", "Gunther's been locked in the War Room since dawn. Bad sign when he stops lecturing.", SfxEvent.UI_CLICK),
        BanterLine("TIG-09", "Next time we get a clean run, first round at the rim bar's on me.", SfxEvent.UI_CLICK),
        BanterLine("IRON-6", "New ERA bricks bolted tight. Ready whenever the board flips green.", SfxEvent.UI_CLICK)
    )
}
