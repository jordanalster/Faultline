package com.example.domain

import com.example.audio.SfxEvent
import com.example.ui.components.StoryStillKey

enum class StoryBeatKind {
    PRE_SORTIE_BRIEFING,
    INSERTION,
    CONTACT,
    COMMS_EXCHANGE,
    ESCALATION,
    BOSS_CLIMAX,
    AFTERMATH,
    POST_SORTIE_SCENE;

    val isNonCombatScene: Boolean
        get() = this == PRE_SORTIE_BRIEFING || this == POST_SORTIE_SCENE
}

enum class CameraAngle(
    val label: String,
    val scale: Float,
    val panXFraction: Float,
    val panYFraction: Float,
    val tiltDeg: Float = 0f
) {
    WIDE_APPROACH("WIDE APPROACH", 1.0f, 0f, 0f, 0f),
    LOW_FLANK_SQUAD("LOW FLANK", 1.05f, -0.02f, 0.01f, -0.6f),
    OVER_SHOULDER("OVER-SHOULDER", 1.12f, 0.03f, -0.02f, 0.8f),
    REVERSE_INTERCEPT("REVERSE ANGLE", 1.14f, -0.035f, -0.01f, -0.7f),
    COCKPIT_POV("COCKPIT POV", 1.02f, 0f, 0f, 0f),
    BOSS_CLIMAX_LOW("LOW SIEGE ANGLE", 1.06f, 0f, 0.02f, -0.9f)
}

/**
 * Governs who can hear a dialogue exchange or witness an action.
 * - VID_FEED: Everyone on the roster can watch optical mech vid (even if off-drop).
 * - OPEN_PROXIMITY: Only deployed squadmates in range hear it.
 * - VOSS_PATCHED: Only companions explicitly patched in by Gunther Voss hear it.
 * - PRIVATE_ENCRYPTED: Locked point-to-point; outsiders cannot hear unless they hack in.
 */
enum class CommsChannelMode(
    val badge: String,
    val accessNote: String,
    val accentHex: Long
) {
    VID_FEED("OPTICAL VID", "Whole crew watching vid", 0xFF7DA36B),
    OPEN_PROXIMITY("PROX BAND", "Deployed squad only", 0xFFD69A3A),
    VOSS_PATCHED("GUNTHER PATCHED", "Gunther ops relay only", 0xFFD69A3A),
    PRIVATE_ENCRYPTED("PRIVATE // LOCKED", "Encrypted point-to-point", 0xFFB84537)
}

enum class ReactionSentiment(val verb: String, val accentHex: Long) {
    STRONGLY_APPROVES("strongly approves", 0xFF7DA36B),
    APPROVES("approves", 0xFF8FB87B),
    DISAPPROVES("disapproves", 0xFFD69A3A),
    STRONGLY_DISAPPROVES("strongly disapproves", 0xFFB84537),
    CAUGHT_HACKING("caught tapping private comms", 0xFFB84537)
}

data class AttitudeReaction(
    val companionId: String,
    val callsign: String,
    val delta: Int, // Hidden — never rendered numerically in UI
    val sentiment: ReactionSentiment,
    val sourceLabel: String, // e.g. "WATCHING VID", "PROX COMMS", "PATCHED IN", "HACKED IN"
    val isCaughtHacker: Boolean = false
) {
    val headline: String get() = "$callsign ${sentiment.verb}"
}

data class StorySpeakerLine(
    val speakerId: String,
    val speakerName: String,
    val roleLabel: String,
    val text: String,
    val accentHex: Long,
    val isEnemy: Boolean = false
)

data class AutonomousWingmanCallout(
    val companionId: String,
    val callsign: String,
    val personalityTag: String,
    val actionTitle: String,
    val actionDetail: String,
    val hullDelta: Int = 0,
    val enemyPressureDelta: Int = 0,
    val bonusMethodTag: String? = null,
    val isDefiant: Boolean = false,
    val accentHex: Long = 0xFF7DA36B
)

data class StoryChoice(
    val id: String,
    val label: String,
    val subtext: String,
    val actionBadge: String,
    val sfx: SfxEvent = SfxEvent.UI_CLICK,
    val stillOverride: StoryStillKey? = null,
    val hullDelta: Int = 0,
    val heatDelta: Int = 0,
    val ammoDelta: Int = 0,
    val enemyProgressDelta: Int = 0,
    val bossNodeToCrack: String? = null, // "RDR" | "PDT" | "CLG"
    val methodTags: List<String> = emptyList(),
    val replySpeakerId: String? = null,
    val replySpeakerName: String? = null,
    val replyRole: String? = null,
    val replyText: String = "",
    val replyAccentHex: Long = 0xFFD69A3A,
    val narrativeOutcome: String = "",
    val targetCompanionId: String? = null,
    val companionRespectDelta: Int = 0,
    val vossTrustDelta: Int = 0,
    val vossSuspicionDelta: Int = 0,
    val pilotScoreDelta: Int = 0,
    val triggersEject: Boolean = false,
    val commsModeOverride: CommsChannelMode? = null,
    val privateWithIds: Set<String> = emptySet(),
    val setsFlags: Set<String> = emptySet(),
    val requiresFlags: Set<String> = emptySet(),
    val forbiddenFlags: Set<String> = emptySet()
)

data class AuthoredBeatTemplate(
    val id: String,
    val kind: StoryBeatKind,
    val title: String,
    val locationBanner: String,
    val stillKey: StoryStillKey,
    val cameraAngle: CameraAngle = CameraAngle.WIDE_APPROACH,
    val commsMode: CommsChannelMode = CommsChannelMode.VID_FEED,
    val narration: (CampaignLedger, Set<String>) -> String,
    val dialogueLines: (CampaignLedger, Set<String>) -> List<StorySpeakerLine> = { _, _ -> emptyList() },
    val choices: (CampaignLedger, Set<String>) -> List<StoryChoice>,
    val allowWingmanCallouts: Boolean = !kind.isNonCombatScene,
    val sourceBadge: String = "FIELD SCRIPT",
    val withWingmanCallsign: ((CampaignLedger) -> String?)? = null,
    val patchedInIds: ((CampaignLedger) -> Set<String>)? = null,
    val privateWithIds: ((CampaignLedger) -> Set<String>)? = null
)

data class AuthoredSortieScript(
    val contractId: String,
    val beats: List<AuthoredBeatTemplate>
)

data class StoryBeat(
    val id: String,
    val beatIndex: Int,
    val totalBeats: Int,
    val kind: StoryBeatKind,
    val title: String,
    val locationBanner: String,
    val stillKey: StoryStillKey,
    val narration: String,
    val dialogueLines: List<StorySpeakerLine> = emptyList(),
    val wingmanActions: List<AutonomousWingmanCallout> = emptyList(),
    val choices: List<StoryChoice> = emptyList(),
    val sourceBadge: String = "TACTICAL LOG",
    val cameraAngle: CameraAngle = CameraAngle.WIDE_APPROACH,
    val withWingmanCallsign: String? = null,
    val commsMode: CommsChannelMode = CommsChannelMode.VID_FEED,
    val patchedInIds: Set<String> = emptySet(),
    val privateWithIds: Set<String> = emptySet()
)

data class BossSubsystemState(
    val code: String,
    val name: String,
    val intact: Boolean = true,
    val hint: String
)

data class SortieStoryState(
    val contract: Contract,
    val beatIndex: Int,
    val totalBeats: Int,
    val currentBeat: StoryBeat,
    val hull: Int,
    val maxHull: Int,
    val heat: Int,
    val heatCap: Int,
    val ammo: Int,
    val maxAmmo: Int,
    val enemyProgress: Int, // 0..100
    val enemiesDown: Int,
    val dronesIntercepted: Int,
    val methodTags: List<String> = emptyList(),
    val usedBeatIdsThisDrop: Set<String> = emptySet(),
    val pendingStoryFlags: Set<String> = emptySet(),
    val isAuthoredScript: Boolean = false,
    val bossSubsystems: List<BossSubsystemState> = emptyList(),
    val pendingCompanionDeltas: Map<String, Int> = emptyMap(),
    val trustDeltaAcc: Int = 0,
    val suspicionDeltaAcc: Int = 0,
    val pilotScoreDeltaAcc: Int = 0,
    val defiantCallsigns: List<String> = emptyList(),
    val retreatedCallsigns: List<String> = emptyList(),
    val crisisEscalationTriggered: Boolean = false,
    val lastResolutionLine: String? = null,
    val lastResolutionSpeaker: StorySpeakerLine? = null,
    val finished: Boolean = false,
    val victory: Boolean = false,
    val playerEjected: Boolean = false,
    val playerKia: Boolean = false,
    val clueDiscovered: ClueRecord? = null,
    val actionFlash: Int = 0, // incremented on weapons fire to pulse vignette
    val isAiEnriching: Boolean = false,
    val recentReactions: List<AttitudeReaction> = emptyList(),
    val hackAlertLine: StorySpeakerLine? = null,
    val wingmanChangedNotice: String? = null,
    val recentSquadActionKeys: Map<String, List<String>> = emptyMap(),
    val lastChoiceId: String? = null,
    val lastChoiceBadge: String? = null,
    val lastChoiceMethods: List<String> = emptyList(),
    val lastChoiceHeatDelta: Int = 0
)

data class InvoiceLine(
    val label: String,
    val amount: Int,
    val isAccent: Boolean = false
)

data class WarRoomDebriefState(
    val contract: Contract,
    val outcomeLabel: String,
    val victory: Boolean,
    val playerEjected: Boolean,
    val playerKia: Boolean,
    val methodTags: List<String>,
    val companyReactionHeadline: String,
    val companyReactionBody: String,
    val companyDelta: Int,
    val invoiceLines: List<InvoiceLine>,
    val netCredits: Int,
    val debtChange: Int,
    val pilotScoreDelta: Int,
    val trustDelta: Int,
    val suspicionDelta: Int,
    val companionDeltas: Map<String, Int>,
    val pendingStoryFlags: Set<String> = emptySet(),
    val tableDialogue: List<StorySpeakerLine>,
    val closingChoices: List<StoryChoice>,
    val closingReply: StorySpeakerLine? = null,
    val closingSubmitted: Boolean = false,
    val clueDiscovered: ClueRecord? = null,
    val enemiesDown: Int,
    val dronesIntercepted: Int,
    val crisisEscalationTriggered: Boolean,
    val defiantCallsigns: List<String>,
    val retreatedCallsigns: List<String>,
    val sourceBadge: String = "WAR ROOM LOG",
    val isAiEnriching: Boolean = false,
    val recentReactions: List<AttitudeReaction> = emptyList(),
    val wingmanId: String? = null,
    val tableAttendeeIds: Set<String> = emptySet(),
    val hackAlertLine: StorySpeakerLine? = null
)

enum class ActiveSortiePhase {
    SORTIE,
    FINISHED,
    WAR_ROOM
}

data class ActiveSortieSnapshot(
    val contractId: String,
    val contractCode: String,
    val phase: ActiveSortiePhase,
    val storyState: SortieStoryState,
    val warRoomDebrief: WarRoomDebriefState? = null,
    val savedAtMs: Long = 0L,
    val checkpointLabel: String = "SORTIE START"
)
