package com.example.simulation

import com.example.domain.AttitudeReaction
import com.example.domain.CampaignLedger
import com.example.domain.CommsChannelMode
import com.example.domain.Companion
import com.example.domain.CompanionPersonality
import com.example.domain.CompanyClient
import com.example.domain.ReactionSentiment
import com.example.domain.StoryBeatKind
import com.example.domain.StoryChoice
import com.example.domain.StorySpeakerLine
import kotlin.random.Random

data class AttitudeEvaluationResult(
    val companionDeltas: Map<String, Int>,
    val reactions: List<AttitudeReaction>, // Visible BG3-style notifications (no numbers!)
    val suspicionDelta: Int = 0,
    val hackAlertLine: StorySpeakerLine? = null
)

/**
 * Baldur's Gate 3-style crew attitude engine with strict comms privacy & vid visibility.
 *
 * Rules:
 * - Physical actions & method tags (VID_FEED) are visible on optical vid to EVERYONE on the roster,
 *   whether deployed on the sortie or watching from Bay 02.
 * - Dialogue reactions depend on comms access:
 *   - OPEN_PROXIMITY: only deployed squadmates in range can hear.
 *   - VOSS_PATCHED: only companions explicitly patched in by Gunther Voss can hear.
 *   - PRIVATE_ENCRYPTED: strictly locked; outsiders CANNOT hear unless they attempt to hack in
 *     (risking getting caught by Voss / player optics).
 */
object CrewAttitudeEngine {

    private val ACTION_VISIBLE_TAGS = setOf(
        "CLEAN", "DISCIPLINED", "PROTECTIVE", "RUTHLESS", "COLLATERAL", "BOLD", "FAST", "LOYAL", "HESITANT"
    )

    fun evaluateSortieChoice(
        ledger: CampaignLedger,
        company: CompanyClient,
        beatCommsMode: CommsChannelMode,
        patchedInIds: Set<String>,
        beatPrivateWithIds: Set<String>,
        choice: StoryChoice,
        beatKind: StoryBeatKind = StoryBeatKind.CONTACT,
        beatSpeakerIds: Set<String> = emptySet(),
        seed: Int = Random.nextInt()
    ): AttitudeEvaluationResult {
        val rng = Random(seed)
        val livingCrew = ledger.roster.filter { it.alive && it.recruited }
        val deployed = ledger.activeSquadIds.toSet()
        val sensorLvl = ShopEconomyEngine.playerSensorLevel(ledger)
        val effectiveDialogueMode = choice.commsModeOverride ?: beatCommsMode
        val effectivePrivateIds = choice.privateWithIds.ifEmpty { beatPrivateWithIds }

        val deltas = mutableMapOf<String, Int>()
        val visibleReactions = mutableListOf<AttitudeReaction>()
        var suspicionDelta = 0
        var hackAlert: StorySpeakerLine? = null

        val actionTags = choice.methodTags.filter { it in ACTION_VISIBLE_TAGS }

        if (beatKind.isNonCombatScene) {
            val directCompanionIds = (beatSpeakerIds + setOfNotNull(choice.targetCompanionId) + effectivePrivateIds)
                .filter { it.startsWith("cmp_") }
                .toSet()
            val isPrivateOneOnOne = effectiveDialogueMode == CommsChannelMode.PRIVATE_ENCRYPTED ||
                (beatKind == StoryBeatKind.POST_SORTIE_SCENE && "voss" !in beatSpeakerIds && directCompanionIds.size <= 1)

            livingCrew.forEach { cmp ->
                val isDirectSpeaker = cmp.id == choice.targetCompanionId || cmp.id in beatSpeakerIds || cmp.id in effectivePrivateIds
                if (isPrivateOneOnOne && !isDirectSpeaker) return@forEach

                var totalDelta = 0
                if (actionTags.isNotEmpty()) {
                    totalDelta += scoreTagsForCompanion(cmp, actionTags, company)
                }
                val directDelta = if (cmp.id == choice.targetCompanionId) choice.companionRespectDelta else 0
                val dialogueBonus = scoreDialogueTone(cmp, choice)
                totalDelta += directDelta + dialogueBonus

                val clamped = totalDelta.coerceIn(-9, 9)
                if (clamped != 0) {
                    deltas[cmp.id] = (deltas[cmp.id] ?: 0) + clamped
                    if (kotlin.math.abs(clamped) >= 2 || isDirectSpeaker) {
                        visibleReactions.add(
                            AttitudeReaction(
                                companionId = cmp.id,
                                callsign = cmp.callsign,
                                delta = clamped,
                                sentiment = sentimentFor(clamped),
                                sourceLabel = if (isDirectSpeaker) "IN PERSON" else "IN ROOM"
                            )
                        )
                    }
                }
            }

            val sorted = visibleReactions
                .sortedByDescending { kotlin.math.abs(it.delta) }
                .take(4)

            return AttitudeEvaluationResult(
                companionDeltas = deltas,
                reactions = sorted,
                suspicionDelta = suspicionDelta,
                hackAlertLine = null
            )
        }

        livingCrew.forEach { cmp ->
            val inField = cmp.id in deployed
            val canHearDialogue = when (effectiveDialogueMode) {
                CommsChannelMode.VID_FEED -> true
                CommsChannelMode.OPEN_PROXIMITY -> inField
                CommsChannelMode.VOSS_PATCHED -> cmp.id in patchedInIds || cmp.id == choice.targetCompanionId
                CommsChannelMode.PRIVATE_ENCRYPTED -> cmp.id in effectivePrivateIds || cmp.id == choice.targetCompanionId
            }

            // 1. Evaluate physical/optical vid reaction (EVERYONE watches vid!)
            var totalDelta = 0
            var primarySource = if (inField) "IN FIELD" else "WATCHING VID"
            if (actionTags.isNotEmpty()) {
                val vidDelta = scoreTagsForCompanion(cmp, actionTags, company)
                totalDelta += vidDelta
            }

            // 2. Evaluate dialogue reaction strictly gated by comms access
            if (canHearDialogue) {
                val directDelta = if (cmp.id == choice.targetCompanionId) choice.companionRespectDelta else 0
                val dialogueBonus = scoreDialogueTone(cmp, choice)
                if (directDelta != 0 || dialogueBonus != 0) {
                    totalDelta += directDelta + dialogueBonus
                    primarySource = when (effectiveDialogueMode) {
                        CommsChannelMode.VID_FEED -> if (inField) "IN FIELD" else "WATCHING VID"
                        CommsChannelMode.OPEN_PROXIMITY -> "PROX COMMS"
                        CommsChannelMode.VOSS_PATCHED -> "PATCHED IN"
                        CommsChannelMode.PRIVATE_ENCRYPTED -> "PRIVATE LINE"
                    }
                }
            } else if (effectiveDialogueMode == CommsChannelMode.PRIVATE_ENCRYPTED && hackAlert == null) {
                // Outsiders CANNOT hear private comms — unless they risk hacking in!
                val hackChance = hackAttemptChance(cmp)
                if (rng.nextFloat() < hackChance) {
                    val catchChance = (0.38f + sensorLvl * 0.14f + (ledger.vossSuspicion / 220f)).coerceIn(0.35f, 0.88f)
                    val caught = rng.nextFloat() < catchChance
                    if (caught) {
                        suspicionDelta += 4
                        deltas[cmp.id] = (deltas[cmp.id] ?: 0) - 2
                        visibleReactions.add(
                            AttitudeReaction(
                                companionId = cmp.id,
                                callsign = cmp.callsign,
                                delta = -2,
                                sentiment = ReactionSentiment.CAUGHT_HACKING,
                                sourceLabel = "INTRUSION ALERT",
                                isCaughtHacker = true
                            )
                        )
                        hackAlert = StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "SECURITY ALERT",
                            text = "${cmp.callsign}, get off ${ledger.callsign}'s encrypted line right now. Next tap pulls your bay wire.",
                            accentHex = 0xFFB84537
                        )
                    } else {
                        // Unnoticed hack — attitude still shifts silently!
                        val silentDelta = scoreDialogueTone(cmp, choice).coerceIn(-4, 4)
                        if (silentDelta != 0) {
                            totalDelta += silentDelta
                            // Player optics lvl >= 3 notices a faint carrier bleed
                            if (sensorLvl >= 3) {
                                visibleReactions.add(
                                    AttitudeReaction(
                                        companionId = cmp.id,
                                        callsign = cmp.callsign,
                                        delta = silentDelta,
                                        sentiment = sentimentFor(silentDelta),
                                        sourceLabel = "TRACE BLEED"
                                    )
                                )
                            }
                        }
                    }
                }
            }

            val clamped = totalDelta.coerceIn(-9, 9)
            if (clamped != 0) {
                deltas[cmp.id] = (deltas[cmp.id] ?: 0) + clamped
                // Avoid spamming tiny ±1 noise on every single beat unless noteworthy or on-field
                if (kotlin.math.abs(clamped) >= 2 || inField) {
                    visibleReactions.add(
                        AttitudeReaction(
                            companionId = cmp.id,
                            callsign = cmp.callsign,
                            delta = clamped,
                            sentiment = sentimentFor(clamped),
                            sourceLabel = primarySource
                        )
                    )
                }
            }
        }

        // Keep UI tidy: caught hackers first, then strongest shifts
        val sorted = visibleReactions
            .sortedWith(compareByDescending<AttitudeReaction> { it.isCaughtHacker }.thenByDescending { kotlin.math.abs(it.delta) })
            .take(4)

        return AttitudeEvaluationResult(
            companionDeltas = deltas,
            reactions = sorted,
            suspicionDelta = suspicionDelta,
            hackAlertLine = hackAlert
        )
    }

    /**
     * Evaluates a Pre-Sortie or War Room conversation choice.
     * In Pre-Sortie Comms, the player can toggle PRIVATE (only target pilot hears) vs
     * VOSS PATCHED (Voss + deployed squad hear). Hackers can try to tap PRIVATE lines!
     */
    fun evaluateDialogueChoice(
        ledger: CampaignLedger,
        mode: CommsChannelMode,
        directSpeakerId: String,
        patchedInIds: Set<String>,
        directDelta: Int,
        actionBadge: String,
        seed: Int = Random.nextInt()
    ): AttitudeEvaluationResult {
        val rng = Random(seed)
        val livingCrew = ledger.roster.filter { it.alive && it.recruited }
        val sensorLvl = ShopEconomyEngine.playerSensorLevel(ledger)
        val deltas = mutableMapOf<String, Int>()
        val reactions = mutableListOf<AttitudeReaction>()
        var suspicionDelta = 0
        var hackAlert: StorySpeakerLine? = null

        livingCrew.forEach { cmp ->
            val canHear = when (mode) {
                CommsChannelMode.VID_FEED -> true
                CommsChannelMode.OPEN_PROXIMITY -> cmp.id == directSpeakerId || cmp.id in ledger.activeSquadIds
                CommsChannelMode.VOSS_PATCHED -> cmp.id == directSpeakerId || cmp.id in patchedInIds
                CommsChannelMode.PRIVATE_ENCRYPTED -> cmp.id == directSpeakerId
            }

            if (canHear) {
                val d = when {
                    cmp.id == directSpeakerId -> directDelta
                    actionBadge.contains("CREW", true) -> when (cmp.personality) {
                        CompanionPersonality.SHIELD_BEARER, CompanionPersonality.TEAM_ANCHOR, CompanionPersonality.FIELD_MEDIC -> 5
                        CompanionPersonality.STEADY_VETERAN, CompanionPersonality.EW_SPECIALIST -> 4
                        CompanionPersonality.BOLD_FLANKER -> 3
                        CompanionPersonality.PRAGMATIC_SOLOIST -> 1
                    }
                    actionBadge.contains("PRAGMATIC", true) -> when (cmp.personality) {
                        CompanionPersonality.PRAGMATIC_SOLOIST -> 5
                        CompanionPersonality.STEADY_VETERAN, CompanionPersonality.EW_SPECIALIST -> 2
                        CompanionPersonality.SHIELD_BEARER, CompanionPersonality.FIELD_MEDIC -> -2
                        else -> 0
                    }
                    actionBadge.contains("CHALLENGE", true) || actionBadge.contains("WEST", true) || actionBadge.contains("VOSS", true) -> when (cmp.personality) {
                        CompanionPersonality.BOLD_FLANKER -> 4
                        CompanionPersonality.STEADY_VETERAN, CompanionPersonality.EW_SPECIALIST -> 3
                        CompanionPersonality.PRAGMATIC_SOLOIST -> -2
                        CompanionPersonality.SHIELD_BEARER, CompanionPersonality.FIELD_MEDIC -> 1
                        CompanionPersonality.TEAM_ANCHOR -> 2
                    }
                    else -> if (directDelta >= 4) 2 else 0
                }
                if (d != 0) {
                    deltas[cmp.id] = d
                    reactions.add(
                        AttitudeReaction(
                            companionId = cmp.id,
                            callsign = cmp.callsign,
                            delta = d,
                            sentiment = sentimentFor(d),
                            sourceLabel = when (mode) {
                                CommsChannelMode.PRIVATE_ENCRYPTED -> "PRIVATE LINE"
                                CommsChannelMode.VOSS_PATCHED -> "PATCHED IN"
                                CommsChannelMode.OPEN_PROXIMITY -> "PROX COMMS"
                                CommsChannelMode.VID_FEED -> "IN ROOM"
                            }
                        )
                    )
                }
            } else if (mode == CommsChannelMode.PRIVATE_ENCRYPTED && hackAlert == null) {
                val hackChance = hackAttemptChance(cmp)
                if (rng.nextFloat() < hackChance) {
                    val catchChance = (0.40f + sensorLvl * 0.14f + (ledger.vossSuspicion / 220f)).coerceIn(0.35f, 0.88f)
                    if (rng.nextFloat() < catchChance) {
                        suspicionDelta += 4
                        deltas[cmp.id] = -2
                        reactions.add(
                            AttitudeReaction(
                                companionId = cmp.id,
                                callsign = cmp.callsign,
                                delta = -2,
                                sentiment = ReactionSentiment.CAUGHT_HACKING,
                                sourceLabel = "INTRUSION ALERT",
                                isCaughtHacker = true
                            )
                        )
                        hackAlert = StorySpeakerLine(
                            speakerId = "voss",
                            speakerName = "GUNTHER WEST",
                            roleLabel = "SECURITY ALERT",
                            text = "${cmp.callsign} just tripped the tap alarm on your private link. Keep your hands off closed channels.",
                            accentHex = 0xFFB84537
                        )
                    } else if (sensorLvl >= 3) {
                        val bleedDelta = if (actionBadge.contains("WEST", true) || actionBadge.contains("VOSS", true)) 2 else -1
                        deltas[cmp.id] = bleedDelta
                        reactions.add(
                            AttitudeReaction(
                                companionId = cmp.id,
                                callsign = cmp.callsign,
                                delta = bleedDelta,
                                sentiment = sentimentFor(bleedDelta),
                                sourceLabel = "TRACE BLEED"
                            )
                        )
                    }
                }
            }
        }

        return AttitudeEvaluationResult(
            companionDeltas = deltas,
            reactions = reactions
                .sortedWith(compareByDescending<AttitudeReaction> { it.isCaughtHacker }.thenByDescending { kotlin.math.abs(it.delta) })
                .take(4),
            suspicionDelta = suspicionDelta,
            hackAlertLine = hackAlert
        )
    }

    private fun hackAttemptChance(cmp: Companion): Float = when {
        cmp.id == "cmp_sato" -> 0.34f // Wire-walker loves knowing what's on private bands
        cmp.personality == CompanionPersonality.PRAGMATIC_SOLOIST -> 0.28f
        cmp.id == "cmp_kestrel" -> 0.16f // Curious/jealous if Grim talks privately with others
        else -> 0.06f
    }

    private fun scoreTagsForCompanion(cmp: Companion, tags: List<String>, company: CompanyClient): Int {
        var score = 0
        tags.forEach { tag ->
            score += when (cmp.personality) {
                CompanionPersonality.STEADY_VETERAN -> when (tag) {
                    "CLEAN", "DISCIPLINED" -> 3
                    "PROTECTIVE", "LOYAL" -> 2
                    "COLLATERAL", "RECKLESS" -> -4
                    "HESITANT" -> -2
                    else -> 0
                }
                CompanionPersonality.BOLD_FLANKER -> when (tag) {
                    "BOLD", "FAST" -> 3
                    "LOYAL" -> 4
                    "PROTECTIVE" -> 2
                    "HESITANT" -> -3
                    else -> 0
                }
                CompanionPersonality.TEAM_ANCHOR -> when (tag) {
                    "PROTECTIVE", "LOYAL" -> 3
                    "CLEAN", "DISCIPLINED" -> 2
                    "COLLATERAL" -> if (company == CompanyClient.RIMLINE) -4 else -1
                    "RUTHLESS" -> -1
                    else -> 0
                }
                CompanionPersonality.PRAGMATIC_SOLOIST -> when (tag) {
                    "FAST", "CLEAN" -> 2
                    "BOLD" -> 1
                    "RUTHLESS" -> 2
                    "HESITANT" -> -3
                    "COLLATERAL" -> -1
                    else -> 0
                }
                CompanionPersonality.SHIELD_BEARER -> when (tag) {
                    "PROTECTIVE", "LOYAL" -> 4
                    "CLEAN", "DISCIPLINED" -> 2
                    "RUTHLESS" -> -3
                    "COLLATERAL" -> -4
                    else -> 0
                }
                CompanionPersonality.EW_SPECIALIST -> when (tag) {
                    "CLEAN", "DISCIPLINED" -> 3
                    "PROTECTIVE", "LOYAL" -> 2
                    "COLLATERAL", "RECKLESS" -> -3
                    else -> 0
                }
                CompanionPersonality.FIELD_MEDIC -> when (tag) {
                    "PROTECTIVE", "LOYAL" -> 4
                    "CLEAN", "DISCIPLINED" -> 2
                    "COLLATERAL" -> -5
                    "RUTHLESS" -> -2
                    else -> 0
                }
            }
        }
        return score.coerceIn(-6, 6)
    }

    private fun scoreDialogueTone(cmp: Companion, choice: StoryChoice): Int = when {
        choice.vossSuspicionDelta >= 8 && cmp.personality == CompanionPersonality.BOLD_FLANKER -> 2
        choice.vossSuspicionDelta >= 8 && cmp.personality == CompanionPersonality.PRAGMATIC_SOLOIST -> -2
        choice.actionBadge in setOf("PARLEY", "SURGICAL", "PROTECT") && cmp.personality == CompanionPersonality.SHIELD_BEARER -> 2
        choice.actionBadge == "EXECUTE" && cmp.personality == CompanionPersonality.SHIELD_BEARER -> -3
        choice.actionBadge == "EXECUTE" && cmp.personality == CompanionPersonality.PRAGMATIC_SOLOIST -> 2
        choice.actionBadge == "CONFRONT" && cmp.personality == CompanionPersonality.STEADY_VETERAN -> 2
        else -> 0
    }

    private fun sentimentFor(delta: Int): ReactionSentiment = when {
        delta >= 5 -> ReactionSentiment.STRONGLY_APPROVES
        delta > 0 -> ReactionSentiment.APPROVES
        delta <= -4 -> ReactionSentiment.STRONGLY_DISAPPROVES
        else -> ReactionSentiment.DISAPPROVES
    }
}
