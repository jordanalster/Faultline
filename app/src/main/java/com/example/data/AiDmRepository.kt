package com.example.data

import android.util.Log
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.Contract
import com.example.domain.DialogueChoice
import com.example.domain.DmMessage
import com.example.domain.MissionSummary
import com.example.domain.Origin
import com.example.domain.ReputationTitle
import com.example.domain.SortieStoryState
import com.example.domain.StoryBeat
import com.example.domain.StorySpeakerLine
import com.example.domain.WarRoomDebriefState
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FaultlineAiDm"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

interface AiDmRepository {
    val isLiveGeminiEnabled: Boolean
    val engineLabel: String

    suspend fun generateBriefing(ledger: CampaignLedger, contract: Contract): DmMessage
    suspend fun generateChoiceReply(
        ledger: CampaignLedger,
        contract: Contract,
        choice: DialogueChoice
    ): Pair<DmMessage, LedgerDelta>
    suspend fun generateDebrief(ledger: CampaignLedger, summary: MissionSummary): DmMessage
    suspend fun enrichCommsBeat(ledger: CampaignLedger, state: SortieStoryState, baseBeat: StoryBeat): StoryBeat = baseBeat
    suspend fun enrichWarRoomDebrief(ledger: CampaignLedger, baseDebrief: WarRoomDebriefState): WarRoomDebriefState = baseDebrief
}

data class LedgerDelta(
    val trustDelta: Int = 0,
    val suspicionDelta: Int = 0,
    val pilotScoreDelta: Int = 0,
    val debtDelta: Int = 0,
    val eventNote: String? = null
)

/**
 * Live Gemini Reactive AI Dungeon Master backed by Firebase AI Logic (`Firebase.ai`)
 * with lazy initialization, explicit thinkingConfig, split-timeout failover from
 * gemini-4-hydrogen (LOW) to gemini-3.5-flash-lite (MINIMAL), and strict JSON schemas.
 */
class FirebaseAiDmRepository : AiDmRepository {
    override val isLiveGeminiEnabled: Boolean = true
    override val engineLabel: String = "GEMINI AI DM"

    private val systemPrompt = content {
        text(
            "You are the Reactive AI Dungeon Master for FAULTLINE, a grounded industrial military " +
                "tactical mech game inspired by Chromehounds, Metro, and S.T.A.L.K.E.R. " +
                "Never use anime/neon/clean sci-fi clichés. Keep dialogue terse, gritty, weary, and grounded. " +
                "You voice Gunther West—an exhausted, honest, straight-to-business male Broker with vague combat experience " +
                "and a touch of a superiority complex. No bullshit, clipped, dryly condescending, yet quietly fighting off a corporate squeeze " +
                "while doing ugly math on fuel, parts, and lives so Bay 2 makes rent. Gunther NEVER betrays the player. " +
                "Across Acts 1-3 the crew uncovers two converging crises: the deep core of the Fracture is destabilizing, and Helios and K-Trust " +
                "are buying up independent fuel and parts depots to starve out stables like Bay 2 while Gunther quietly wires his own margin into Oakhaven Rim evacuation buses. " +
                "You also voice rival mercenary pilots (Kael 'Ashhound' Rourke, Sera Vance, Niko 'Weld' Orlov), " +
                "combat pilots (Teague 'Tig', callsign TIG-09, bold and sharp; Sgt. John Rossi, callsign ROSSI-02, weary steady veteran; Piotr Droz, warm demolitions anchor; Kenji Sato, calculating soloist; Bram Decker, loyal shield), " +
                "and Bay 2 support staff (Priya Nair / STATIC-4, dry observant EW/comms specialist; Doc, off-duty comic-relief bay medic and Kestrel Ridge vet with Rossi). " +
                "React naturally to the player's visible appearance (masked face, scars, tattoos, facial hair, or hair color) when unmasked; " +
                "never mention facial features if the player's face is covered. " +
                "Refer to unproven players as 'Burner' and respected ones (pilotScore >= 65) as 'Pilot'. Never repeat clichés. " +
                "Respond strictly matching the JSON schema with grounded military radio prose."
        )
    }

    private val briefingSchema = Schema.obj(
        properties = mapOf(
            "speaker" to Schema.string(description = "Usually GUNTHER WEST"),
            "roleLabel" to Schema.string(description = "Short radio channel tag"),
            "body" to Schema.string(description = "2-4 gritty sentences reacting to the live Campaign Ledger"),
            "ackChoice" to Schema.string(description = "Short professional choice label"),
            "originChoice" to Schema.string(description = "Short origin-specific choice label"),
            "pressChoice" to Schema.string(description = "Short suspicious/clue-pressing choice label"),
            "pilotChoice" to Schema.string(description = "Short commanding Pilot-only choice label")
        )
    )

    private val replySchema = Schema.obj(
        properties = mapOf(
            "speaker" to Schema.string(),
            "body" to Schema.string(description = "2-3 sentences from West reacting to the player's dialogue choice"),
            "trustDelta" to Schema.integer(description = "Integer between -8 and 10"),
            "suspicionDelta" to Schema.integer(description = "Integer between -4 and 15"),
            "pilotScoreDelta" to Schema.integer(description = "Integer between -2 and 8"),
            "eventNote" to Schema.string(description = "One-line combat ledger summary note")
        )
    )

    private val debriefSchema = Schema.obj(
        properties = mapOf(
            "speaker" to Schema.string(),
            "roleLabel" to Schema.string(),
            "body" to Schema.string(description = "2-4 gritty post-sortie debrief sentences reflecting mission outcome and losses")
        )
    )

    private val commsEnrichSchema = Schema.obj(
        properties = mapOf(
            "narration" to Schema.string(description = "2 vivid grounded sentences describing battlefield light, smoke, and mech tension"),
            "rivalLine" to Schema.string(description = "Suspenseful 2-3 sentence radio transmission from the rival pilot reacting to the player's callsign, visible look, & the company"),
            "vossLine" to Schema.string(description = "1-2 terse, blunt sentences from Gunther West cutting across the net"),
            "rivalFollowUp" to Schema.string(description = "1-2 sharp sentences escalating the rival exchange")
        )
    )

    private val warRoomEnrichSchema = Schema.obj(
        properties = mapOf(
            "companyHeadline" to Schema.string(description = "Short uppercase client reaction headline"),
            "companyBody" to Schema.string(description = "2-3 sentences on how the commissioning company reacted and what doors opened or closed"),
            "vossOpening" to Schema.string(description = "2 blunt, no-bullshit sentences from Gunther West across the War Room table"),
            "crewBanter" to Schema.string(description = "1-2 sentences from the lead wingman reacting to the player, the sortie method, and the company")
        )
    )

    private fun buildModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryBriefingModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, briefingSchema) }
    private val fallbackBriefingModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, briefingSchema) }

    private val primaryReplyModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, replySchema) }
    private val fallbackReplyModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, replySchema) }

    private val primaryDebriefModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, debriefSchema) }
    private val fallbackDebriefModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, debriefSchema) }

    private val primaryCommsEnrichModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, commsEnrichSchema) }
    private val fallbackCommsEnrichModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, commsEnrichSchema) }

    private val primaryWarRoomModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, warRoomEnrichSchema) }
    private val fallbackWarRoomModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, warRoomEnrichSchema) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun streamJsonWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): JSONObject {
        val raw = try {
            withTimeout(PRIMARY_TIMEOUT_MS) { collectStream(primary, prompt) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { collectStream(fallback, prompt) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary Gemini model hit transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { collectStream(fallback, prompt) }
        }
        if (raw.isBlank()) throw IllegalStateException("Gemini returned an empty response.")
        return JSONObject(raw)
    }

    private suspend fun collectStream(model: GenerativeModel, prompt: String): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        return buffer.toString()
    }

    private fun ledgerContext(ledger: CampaignLedger): String =
        "Callsign=${ledger.callsign}; Name=${ledger.fullName}; Sex=${ledger.sex.label}; Orientation=${ledger.orientation.label}; " +
            "FaceCovered=${ledger.appearance.avatar.isMasked}; Avatar=${ledger.appearance.avatar.label}; " +
            "AppearanceTrait=${ledger.appearance.avatar.trait.name}; " +
            (if (ledger.activeRomanceId != null) "Partner=${ledger.roster.find { it.id == ledger.activeRomanceId }?.callsign ?: "None"}; " else "") +
            "Origin=${ledger.origin.displayName}; " +
            "StakesMode=${ledger.mode.displayName}; Act=${ledger.act}; " +
            "Status=${ledger.reputationTitle.label} (${ledger.pilotScore}/100); " +
            "Cash=${ledger.credits} CR; Debt=${ledger.brokerDebt} CR; " +
            "VossTrust=${ledger.vossTrust}; VossSuspicion=${ledger.vossSuspicion}; " +
            "CluesFound=${ledger.cluesFound.size}/3; Drops=${ledger.dropsCompleted}; " +
            "Fallen=${ledger.fallenCompanions.joinToString().ifBlank { "None" }}; " +
            "ActiveChassis=${ledger.activeMechClass.displayName}; " +
            "Crew=${ledger.roster.filter { it.id in ledger.activeSquadIds }.joinToString { "${it.callsign}(${it.personality.shortLabel})" }}; " +
            "CompanyTiers=${com.example.domain.CompanyClient.entries.joinToString { "${it.shortCode}:${ledger.companyTier(it).label}" }}."

    override suspend fun generateBriefing(ledger: CampaignLedger, contract: Contract): DmMessage {
        val prompt = """
            Generate a pre-sortie Broker briefing from Gunther West.
            Campaign Ledger: ${ledgerContext(ledger)}
            Contract: ${contract.code} — ${contract.title} at ${contract.sector} (${contract.biome}).
            Summary: ${contract.briefingSummary}
            EM Intensity: ${(contract.emIntensity * 100).toInt()}%, Thermal Hazard: ${(contract.thermalHazard * 100).toInt()}%.
            Provide 4 terse structured dialogue choice labels (professional, origin-specific, clue-press, pilot-command).
        """.trimIndent()
        val json = streamJsonWithFallback(primaryBriefingModel, fallbackBriefingModel, prompt)
        val choices = listOf(
            DialogueChoice("brief_ack", json.getString("ackChoice"), "PROFESSIONAL"),
            DialogueChoice("brief_origin_${ledger.origin.name}", json.getString("originChoice"), "ORIGIN", originTag = ledger.origin.badge),
            DialogueChoice("brief_press", json.getString("pressChoice"), "SUSPICIOUS"),
            DialogueChoice(
                "brief_pilot",
                json.getString("pilotChoice"),
                "COMMAND",
                pilotTag = true
            )
        )
        return DmMessage(
            id = "gem_brief_${contract.id}_${System.currentTimeMillis()}",
            speaker = json.optString("speaker", "GUNTHER WEST").uppercase(),
            roleLabel = json.optString("roleLabel", "BROKER // LIVE COMMS"),
            body = json.getString("body"),
            sourceBadge = engineLabel,
            choices = choices
        )
    }

    override suspend fun generateChoiceReply(
        ledger: CampaignLedger,
        contract: Contract,
        choice: DialogueChoice
    ): Pair<DmMessage, LedgerDelta> {
        val prompt = """
            Player responded to Gunther West's briefing for ${contract.title} (Act ${contract.act}).
            Campaign Ledger: ${ledgerContext(ledger)}
            Player choice [${choice.tone}]: "${choice.label}"
            Write Gunther's blunt, in-character response and ledger stat deltas.
        """.trimIndent()
        val json = streamJsonWithFallback(primaryReplyModel, fallbackReplyModel, prompt)
        val msg = DmMessage(
            id = "gem_rep_${System.currentTimeMillis()}",
            speaker = json.optString("speaker", "GUNTHER WEST").uppercase(),
            roleLabel = "BROKER // LIVE COMMS",
            body = json.getString("body"),
            sourceBadge = engineLabel
        )
        val delta = LedgerDelta(
            trustDelta = json.optInt("trustDelta", 2).coerceIn(-10, 10),
            suspicionDelta = json.optInt("suspicionDelta", 0).coerceIn(-5, 15),
            pilotScoreDelta = json.optInt("pilotScoreDelta", 2).coerceIn(-2, 8),
            debtDelta = if (choice.id.startsWith("brief_origin_") && ledger.origin == Origin.LEASE_BOUND) -6_000 else 0,
            eventNote = json.optString("eventNote").takeIf { it.isNotBlank() }
        )
        return msg to delta
    }

    override suspend fun generateDebrief(ledger: CampaignLedger, summary: MissionSummary): DmMessage {
        val prompt = """
            Write Gunther West's blunt post-sortie debrief.
            Campaign Ledger: ${ledgerContext(ledger)}
            Outcome: Victory=${summary.victory}, PlayerEjected=${summary.playerEjected}, PlayerKIA=${summary.playerKia},
            Turns=${summary.turnsTaken}, Kills=${summary.enemiesDestroyed}, DronesIntercepted=${summary.dronesIntercepted},
            BuildingsBreached=${summary.buildingsBreached}, NetCredits=${summary.netCredits},
            CrisisEscalationTriggered=${summary.crisisEscalationTriggered},
            DefiantCompanions=${summary.defiantCompanionCallsigns.joinToString().ifBlank { "None" }},
            RetreatedCompanions=${summary.retreatedCompanionCallsigns.joinToString().ifBlank { "None" }}.
        """.trimIndent()
        val json = streamJsonWithFallback(primaryDebriefModel, fallbackDebriefModel, prompt)
        return DmMessage(
            id = "gem_deb_${System.currentTimeMillis()}",
            speaker = json.optString("speaker", "GUNTHER WEST").uppercase(),
            roleLabel = json.optString("roleLabel", "BROKER // POST-SORTIE DEBRIEF"),
            body = json.getString("body"),
            sourceBadge = engineLabel
        )
    }

    override suspend fun enrichCommsBeat(
        ledger: CampaignLedger,
        state: SortieStoryState,
        baseBeat: StoryBeat
    ): StoryBeat {
        val c = state.contract
        val prompt = """
            Rewrite a tense, non-repeating mid-firefight radio exchange for FAULTLINE.
            Ledger: ${ledgerContext(ledger)}
            Contract: ${c.code} — ${c.title} for ${c.company.displayName} (${c.sector}, ${c.biome}).
            Rival Pilot: ${c.rivalCallsign} (${c.rivalName}).
            Player methods so far this sortie: ${state.methodTags.joinToString().ifBlank { "STANDARD" }}.
            Base scenario mood: ${baseBeat.title}.
            Make the rival sound human, sharp, and suspenseful—hint subtly at corporate greed or Oakhaven without spoiling Act 4 directly.
        """.trimIndent()
        val json = streamJsonWithFallback(primaryCommsEnrichModel, fallbackCommsEnrichModel, prompt)
        val rivalSpeakerId = when (c.rivalCallsign) {
            "ASHHOUND" -> "ashhound"
            "CROW-5" -> "crow"
            "WELD-0" -> "weld"
            "AEGIS-00" -> "aegis"
            else -> "rival"
        }
        val lines = listOf(
            StorySpeakerLine(
                speakerId = rivalSpeakerId,
                speakerName = c.rivalCallsign,
                roleLabel = "RIVAL // ${c.rivalName.uppercase()}",
                text = json.optString("rivalLine", baseBeat.dialogueLines.firstOrNull()?.text.orEmpty()),
                accentHex = 0xFFB84537,
                isEnemy = true
            ),
            StorySpeakerLine(
                speakerId = "voss",
                speakerName = "GUNTHER WEST",
                roleLabel = "BROKER // OPS",
                text = json.optString("vossLine", "Stay on the triggers, ${ledger.callsign}."),
                accentHex = 0xFFD69A3A
            ),
            StorySpeakerLine(
                speakerId = rivalSpeakerId,
                speakerName = c.rivalCallsign,
                roleLabel = "OPEN BAND",
                text = json.optString("rivalFollowUp", "Listen close before you pull that trigger again."),
                accentHex = 0xFFB84537,
                isEnemy = true
            )
        ).filter { it.text.isNotBlank() }
        return baseBeat.copy(
            narration = json.optString("narration", baseBeat.narration).ifBlank { baseBeat.narration },
            dialogueLines = lines.ifEmpty { baseBeat.dialogueLines },
            sourceBadge = "GEMINI AI DM"
        )
    }

    override suspend fun enrichWarRoomDebrief(
        ledger: CampaignLedger,
        baseDebrief: WarRoomDebriefState
    ): WarRoomDebriefState {
        val c = baseDebrief.contract
        val leadCrew = ledger.roster.firstOrNull { it.id in ledger.activeSquadIds && it.alive }
        val prompt = """
            Write an interactive War Room post-sortie debrief reaction for FAULTLINE.
            Ledger: ${ledgerContext(ledger)}
            Contract: ${c.code} — ${c.title} commissioned by ${c.company.displayName} (tier: ${ledger.companyTier(c.company).label}).
            Outcome: ${baseDebrief.outcomeLabel}, Methods: ${baseDebrief.methodTags.joinToString()}.
            Lead crewmate at table: ${leadCrew?.fullName ?: "Sgt. John Rossi"} (${leadCrew?.callsign ?: "ROSSI-02"}, ${leadCrew?.personality?.shortLabel ?: "STEADY VETERAN"}).
            Note: If Teague/Tig (cmp_kestrel) is lead crewmate, weave subtle playful warmth/attraction toward the player (${ledger.callsign}).
            Explain naturally how ${c.company.shortCode} reacted without mentioning numeric reputation scores.
        """.trimIndent()
        val json = streamJsonWithFallback(primaryWarRoomModel, fallbackWarRoomModel, prompt)
        val updatedDialogue = baseDebrief.tableDialogue.mapIndexed { idx, line ->
            when {
                idx == 0 -> line.copy(text = json.optString("vossOpening", line.text).ifBlank { line.text })
                idx == 1 && leadCrew != null -> line.copy(text = json.optString("crewBanter", line.text).ifBlank { line.text })
                else -> line
            }
        }
        return baseDebrief.copy(
            companyReactionHeadline = json.optString("companyHeadline", baseDebrief.companyReactionHeadline).uppercase(),
            companyReactionBody = json.optString("companyBody", baseDebrief.companyReactionBody).ifBlank { baseDebrief.companyReactionBody },
            tableDialogue = updatedDialogue,
            sourceBadge = "GEMINI AI DM"
        )
    }
}

/**
 * Full reactive local script fallback guaranteeing 100% playability if offline
 * or if Firebase AI Logic is unavailable.
 */
class LocalScriptDmRepository(
    override val isLiveGeminiEnabled: Boolean = false
) : AiDmRepository {

    override val engineLabel: String
        get() = if (isLiveGeminiEnabled) "GEMINI AI DM" else "LOCAL SCRIPT ENGINE"

    override suspend fun generateBriefing(ledger: CampaignLedger, contract: Contract): DmMessage {
        val rankWord = if (ledger.reputationTitle == ReputationTitle.PILOT) "Pilot" else "Burner"
        val debtNote = when {
            ledger.brokerDebt <= 0 ->
                "Your collar's off—zero owed to the bay. Everything you pull from here on is yours."
            ledger.brokerDebt > 120_000 ->
                "Your collar's still heavy—${CatalogData.formatCredits(ledger.brokerDebt)} owed to the bay."
            else ->
                "Ledger's looking leaner. ${CatalogData.formatCredits(ledger.brokerDebt)} left on the books."
        }
        val originFlavor = when (ledger.origin) {
            Origin.LEASE_BOUND -> "Corporate paperwork fades out here. Do the job clean and you buy another yard of leash."
            Origin.RIM_SCAVENGER -> "I know you read broken concrete better than manuals—watch the window seams for fiber spools."
            Origin.CASHIERED_REGULAR -> "No flags left on your sleeve, just hydraulics and sightlines. Show the rookies how regulars work."
        }
        val actBody = when (contract.act) {
            1 -> "$rankWord, eyes on the board. Sector 04 viaduct is choked with rival Burners and infantry drone teams buried in the east ruins. $originFlavor $debtNote"
            2 -> "Passable work last sortie, $rankWord. Relay Bench is messy—two ruined apartment slabs running tethered drones under Artillery overwatch. Helios and K-Trust are already choking independent fuel lines, and Bay 2 has maybe two weeks of runway left. Bring that relay drive home intact."
            3 -> "$rankWord. Vault 07 is mech-scale concrete. Wide enough for heavy frames, tight enough to punish sloppiness. I'm laying the real ledger on the War Room table once you're back—for now, keep the corporate hunters off the turbine floor."
            else -> "I'll say this once, $rankWord. Core 00 is coming apart and Helios is trying to starve every independent stable off the Rim before the fault slips. If that stabilizer cracks, the Sinks swallow Oakhaven Rim—forty thousand people. I'm burning my last clean transponder to hold your extraction lane open. Don't waste it."
        }
        val choices = buildList {
            add(DialogueChoice("brief_ack", if (contract.act == 4) "Understood. I'm moving out." else "Copy, Gunther. Send target plates.", "PROFESSIONAL"))
            add(
                DialogueChoice(
                    "brief_origin_${ledger.origin.name}",
                    when (ledger.origin) {
                        Origin.LEASE_BOUND -> "Take an extra slice off my debt and I'll clear it solo."
                        Origin.RIM_SCAVENGER -> "Any pre-collapse salvage in the nests stays on my flatbed."
                        Origin.CASHIERED_REGULAR -> "Give me firing authority over the squad's sector arcs."
                    },
                    "ORIGIN",
                    originTag = ledger.origin.badge
                )
            )
            if (contract.act >= 2) {
                add(
                    DialogueChoice(
                        "brief_press",
                        if (contract.act == 4) "How long can your reserve transponder hold through corporate jamming?"
                        else "How much runway does Bay 2 actually have left under this squeeze?",
                        "SUSPICIOUS"
                    )
                )
            }
            add(
                DialogueChoice(
                    "brief_pilot",
                    "My squad calls the cadence now. Keep the bird warmed up.",
                    "COMMAND",
                    pilotTag = true
                )
            )
        }
        return DmMessage(
            id = "dm_brief_${contract.id}_${ledger.dropsCompleted}",
            speaker = "GUNTHER WEST",
            roleLabel = "BROKER // OPS CHANNEL",
            body = actBody,
            sourceBadge = engineLabel,
            choices = choices
        )
    }

    override suspend fun generateChoiceReply(
        ledger: CampaignLedger,
        contract: Contract,
        choice: DialogueChoice
    ): Pair<DmMessage, LedgerDelta> {
        val rankWord = if (ledger.reputationTitle == ReputationTitle.PILOT) "Pilot" else "Burner"
        return when {
            choice.id == "brief_ack" -> DmMessage(
                id = "dm_rep_${System.currentTimeMillis()}",
                speaker = "GUNTHER WEST",
                roleLabel = "BROKER // OPS CHANNEL",
                body = if (contract.act == 4) {
                    "Good. Someone here understands arithmetic. Core 00 firing zones uploaded. Crack those cooling vents and keep your head down."
                } else {
                    "Plates pushed. Stay out of tight corridors, break walls only when paid to, and keep your rear armor pointed away from drones."
                },
                sourceBadge = engineLabel
            ) to LedgerDelta(trustDelta = 6, pilotScoreDelta = 3)

            choice.id.startsWith("brief_origin_") -> DmMessage(
                id = "dm_rep_${System.currentTimeMillis()}",
                speaker = "GUNTHER WEST",
                roleLabel = "BROKER // OPS CHANNEL",
                body = when (ledger.origin) {
                    Origin.LEASE_BOUND -> "Clever little negotiator. Bring every frame home upright and I'll strike 6,000 off the principal—don't make me regret the generosity."
                    Origin.RIM_SCAVENGER -> "Most of that copper's slag anyway. Log the serials first, scrap rat, and you keep what passes inspection."
                    Origin.CASHIERED_REGULAR -> "Command's yours. Let's see if you actually remember half the doctrine you brag about."
                },
                sourceBadge = engineLabel
            ) to LedgerDelta(
                trustDelta = 4,
                pilotScoreDelta = 5,
                debtDelta = if (ledger.origin == Origin.LEASE_BOUND) -6_000 else 0,
                eventNote = "Negotiated ${ledger.origin.displayName} concession with Gunther."
            )

            choice.id == "brief_press" -> DmMessage(
                id = "dm_rep_${System.currentTimeMillis()}",
                speaker = "GUNTHER WEST",
                roleLabel = "BROKER // ENCRYPTED",
                body = if (contract.act == 4) {
                    "Ninety seconds once the shields fall, maybe two minutes if Priya cools the dish. I'm not pulling the lift until you're on the deck—just don't make it slow."
                } else {
                    "Two weeks if fuel stays this tight, $rankWord. Helios and K-Trust want every independent roof in the Sinks folded under their banner. Bring the hardware back whole and we buy ourselves air."
                },
                sourceBadge = engineLabel
            ) to LedgerDelta(trustDelta = 4, eventNote = "Pressed Gunther on Bay 2's survival math under the corporate squeeze.")

            else -> DmMessage(
                id = "dm_rep_${System.currentTimeMillis()}",
                speaker = "GUNTHER WEST",
                roleLabel = "BROKER // OPS CHANNEL",
                body = "Careful with the ego, Pilot—though I admit they listen when you talk. Extraction beacon's standing by on my board.",
                sourceBadge = engineLabel
            ) to LedgerDelta(trustDelta = 8, pilotScoreDelta = 6)
        }
    }

    override suspend fun generateDebrief(ledger: CampaignLedger, summary: MissionSummary): DmMessage {
        val body = when {
            summary.playerKia -> "Signal flatlined in ${ledger.callsign}'s cockpit. No chute pulse. Close the ledger and weld the bay doors."
            summary.playerEjected -> "Chute beacon picked up on the ridge. You're alive; your frame isn't. Salvage is gone and the tow rig bills brutal interest."
            summary.crisisEscalationTriggered -> {
                val defiant = if (summary.defiantCompanionCallsigns.isNotEmpty()) {
                    "${summary.defiantCompanionCallsigns.joinToString()} held the blast door beside you through the jamming. "
                } else {
                    "Every other Burner broke for the lift once corporate ECM hit. You held the vault alone. "
                }
                "Seal lock is solid green. Forty thousand people on the Rim get another morning, and my last reserve transponder is fried to slag. $defiant Now the real bill hits the War Room table—decide where Bay 2 goes from here."
            }
            summary.victory -> "Job done. ${summary.enemiesDestroyed} frames downed, ${summary.dronesIntercepted} drones chewed out of the sky. Net haul: ${CatalogData.formatCredits(summary.netCredits)} after cuts and bay repairs."
            else -> "Sloppy withdrawal. We hauled the wreck back into Bay 2. Patch the plate, pay the techs, and don't repeat it."
        }
        return DmMessage(
            id = "dm_debrief_${System.currentTimeMillis()}",
            speaker = "GUNTHER WEST",
            roleLabel = "BROKER // POST-SORTIE DEBRIEF",
            body = body,
            sourceBadge = engineLabel
        )
    }
}
