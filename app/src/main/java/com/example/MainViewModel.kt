package com.example

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiDmRepository
import com.example.data.FaultlineDatabase
import com.example.data.FirebaseAiDmRepository
import com.example.data.LocalPersistenceRepository
import com.example.data.LocalScriptDmRepository
import com.example.data.ReplayEntity
import com.example.data.ReplayJson
import com.example.data.SaveSlotSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import com.example.domain.Act1StoryScripts
import com.example.domain.ArmorModule
import com.example.domain.AttitudeReaction
import com.example.domain.CameraMode
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.CockpitBrand
import com.example.domain.CommsChannelMode
import com.example.domain.Contract
import com.example.domain.DialogueChoice
import com.example.domain.DifficultyLevel
import com.example.domain.DmMessage
import com.example.domain.EndingChoice
import com.example.domain.GameSettings
import com.example.domain.PilotAppearance
import com.example.domain.PilotOrientation
import com.example.domain.PilotSex
import com.example.domain.ROMANCEABLE_COMPANION_IDS
import com.example.domain.LedgerEvent
import com.example.domain.MechClass
import com.example.domain.MissionPhase
import com.example.domain.MissionReplay
import com.example.domain.MissionSummary
import com.example.domain.OrderAction
import com.example.domain.Origin
import com.example.domain.PaintScheme
import com.example.domain.ReactorModule
import com.example.domain.StakesMode
import com.example.domain.UnitOrder
import com.example.domain.UnitTeam
import com.example.domain.Vec2
import com.example.domain.WeaponModule
import com.example.audio.FaultlineAudioEngine
import com.example.audio.HangarBanter
import com.example.audio.MusicTrack
import com.example.audio.SfxEvent
import com.example.domain.WeaponSlotType
import com.example.domain.ActiveCommsScene
import com.example.domain.CommsReplyChoice
import com.example.domain.RadioSubtitle
import com.example.simulation.CombatEngine
import com.example.simulation.DialogueEngine
import com.example.simulation.MissionSimState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.domain.ActiveSortiePhase
import com.example.domain.ActiveSortieSnapshot
import com.example.domain.ShopCatalog
import com.example.domain.ShopEconomyState
import com.example.domain.ShopPartCategory
import com.example.domain.SortieStoryState
import com.example.domain.StoryBeatKind
import com.example.domain.StoryChoice
import com.example.domain.StorySpeakerLine
import com.example.domain.WarRoomDebriefState
import com.example.domain.WarRoomLogEntry
import com.example.simulation.CrewAttitudeEngine
import com.example.simulation.ShopEconomyEngine
import com.example.simulation.SortieStoryEngine
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext

sealed interface AppScreen {
    data object StartMenu : AppScreen
    data object NewCampaign : AppScreen
    data object IntroPrologue : AppScreen
    data object Hangar : AppScreen
    data object Mission : AppScreen
    data object SortieStory : AppScreen
    data object WarRoom : AppScreen
    data class ReplayTheater(val replay: MissionReplay) : AppScreen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = LocalPersistenceRepository(FaultlineDatabase.get(application).dao())
    private val localFallbackDm = LocalScriptDmRepository(isLiveGeminiEnabled = false)
    private var dmRepo: AiDmRepository = FirebaseAiDmRepository()
    private val audio = FaultlineAudioEngine()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.StartMenu)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _showIntroPrologue = MutableStateFlow(false)
    val showIntroPrologue: StateFlow<Boolean> = _showIntroPrologue.asStateFlow()

    private val _saveSlots = MutableStateFlow<List<SaveSlotSummary>>(emptyList())
    val saveSlots: StateFlow<List<SaveSlotSummary>> = _saveSlots.asStateFlow()

    private val _settings = MutableStateFlow(GameSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private val _ledger = MutableStateFlow(
        CatalogData.createNewCampaign("GRIM", Origin.LEASE_BOUND, StakesMode.CONTRACTOR).let { l ->
            l.copy(shopEconomy = ShopEconomyEngine.initializeEconomy(l))
        }
    )
    val ledger: StateFlow<CampaignLedger> = _ledger.asStateFlow()

    private val _dmMessage = MutableStateFlow<DmMessage?>(null)
    val dmMessage: StateFlow<DmMessage?> = _dmMessage.asStateFlow()

    private val _dmLoading = MutableStateFlow(false)
    val dmLoading: StateFlow<Boolean> = _dmLoading.asStateFlow()

    private val _dmError = MutableStateFlow<String?>(null)
    val dmError: StateFlow<String?> = _dmError.asStateFlow()

    private val _dmIsLive = MutableStateFlow(true)
    val dmIsLive: StateFlow<Boolean> = _dmIsLive.asStateFlow()

    private val _sim = MutableStateFlow<MissionSimState?>(null)
    val sim: StateFlow<MissionSimState?> = _sim.asStateFlow()

    private val _missionPhase = MutableStateFlow(MissionPhase.PLANNING)
    val missionPhase: StateFlow<MissionPhase> = _missionPhase.asStateFlow()

    private val _selectedUnitId = MutableStateFlow<String?>(null)
    val selectedUnitId: StateFlow<String?> = _selectedUnitId.asStateFlow()

    private val _cameraMode = MutableStateFlow(CameraMode.OVERHEAD)
    val cameraMode: StateFlow<CameraMode> = _cameraMode.asStateFlow()

    private val _watchFromCockpit = MutableStateFlow(false)
    val watchFromCockpit: StateFlow<Boolean> = _watchFromCockpit.asStateFlow()

    private val _pendingSummary = MutableStateFlow<MissionSummary?>(null)
    val pendingSummary: StateFlow<MissionSummary?> = _pendingSummary.asStateFlow()

    private val _preSortieSpeakerId = MutableStateFlow("voss")
    val preSortieSpeakerId: StateFlow<String> = _preSortieSpeakerId.asStateFlow()

    private val _companionScene = MutableStateFlow<ActiveCommsScene?>(null)
    val companionScene: StateFlow<ActiveCommsScene?> = _companionScene.asStateFlow()

    private val _companionReply = MutableStateFlow<Pair<String, String>?>(null)
    val companionReply: StateFlow<Pair<String, String>?> = _companionReply.asStateFlow()

    private val _audioMuted = MutableStateFlow(false)
    val audioMuted: StateFlow<Boolean> = _audioMuted.asStateFlow()

    private val _bayBanter = MutableStateFlow<Pair<String, String>?>(null)
    val bayBanter: StateFlow<Pair<String, String>?> = _bayBanter.asStateFlow()

    private val _bayBanterHistory = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val bayBanterHistory: StateFlow<List<Pair<String, String>>> = _bayBanterHistory.asStateFlow()

    private val _saveFlashTick = MutableStateFlow(0L)
    val saveFlashTick: StateFlow<Long> = _saveFlashTick.asStateFlow()

    private val _resumingCheckpointBanner = MutableStateFlow(false)
    val resumingCheckpointBanner: StateFlow<Boolean> = _resumingCheckpointBanner.asStateFlow()

    private val _storyState = MutableStateFlow<SortieStoryState?>(null)
    val storyState: StateFlow<SortieStoryState?> = _storyState.asStateFlow()

    private val _warRoomState = MutableStateFlow<WarRoomDebriefState?>(null)
    val warRoomState: StateFlow<WarRoomDebriefState?> = _warRoomState.asStateFlow()

    private val _preSortiePrivateMode = MutableStateFlow(true)
    val preSortiePrivateMode: StateFlow<Boolean> = _preSortiePrivateMode.asStateFlow()

    private val _preSortieReactions = MutableStateFlow<List<AttitudeReaction>>(emptyList())
    val preSortieReactions: StateFlow<List<AttitudeReaction>> = _preSortieReactions.asStateFlow()

    private val _preSortieHackAlert = MutableStateFlow<StorySpeakerLine?>(null)
    val preSortieHackAlert: StateFlow<StorySpeakerLine?> = _preSortieHackAlert.asStateFlow()

    private val _preSortieWingmanNotice = MutableStateFlow<String?>(null)
    val preSortieWingmanNotice: StateFlow<String?> = _preSortieWingmanNotice.asStateFlow()

    private val _activeRomanceSceneId = MutableStateFlow<String?>(null)
    val activeRomanceSceneId: StateFlow<String?> = _activeRomanceSceneId.asStateFlow()

    val savedReplays: StateFlow<List<ReplayEntity>> = repo.replaysFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var simJob: Job? = null
    private var banterJob: Job? = null
    private var resumeBannerJob: Job? = null
    private var lastSaveFlashEmittedMs: Long = 0L

    private var firebaseAvailable: Boolean = false

    init {
        audio.start()
        audio.setTrack(MusicTrack.MENU_THEME)
        startBayBanterLoop()
        viewModelScope.launch {
            val loadedSettings = repo.loadSettings()
            _settings.value = loadedSettings
            audio.setMuted(loadedSettings.musicMuted)
            audio.sfxEnabled = loadedSettings.sfxEnabled
            _audioMuted.value = loadedSettings.musicMuted
            _dmIsLive.value = firebaseAvailable && loadedSettings.autoAiComms

            val summaries = repo.listSaveSummaries()
            _saveSlots.value = summaries

            val latestId = summaries.firstOrNull { !it.permadied }?.slotId ?: summaries.firstOrNull()?.slotId
            val saved = if (latestId != null) repo.loadSlot(latestId) else repo.loadCampaign()
            if (saved != null) {
                _ledger.value = if (saved.shopEconomy == null) {
                    saved.copy(shopEconomy = ShopEconomyEngine.initializeEconomy(saved)).also {
                        repo.saveHangarCampaign(it)
                    }
                } else saved
            }
            _saveSlots.value = repo.listSaveSummaries()
        }
    }

    private fun startBayBanterLoop() {
        banterJob?.cancel()
        banterJob = viewModelScope.launch {
            var idx = 0
            _screen.collectLatest { currentScreen ->
                if (currentScreen == AppScreen.Hangar) {
                    while (true) {
                        val line = HangarBanter.LINES[idx % HangarBanter.LINES.size]
                        idx++
                        val pair = line.speaker to line.text
                        _bayBanter.value = pair
                        _bayBanterHistory.update { prev ->
                            if (prev.firstOrNull() == pair) prev else (listOf(pair) + prev).take(8)
                        }
                        val holdMs = (4_000L + line.text.length * 55L).coerceIn(8_000L, 18_000L)
                        delay(holdMs)
                    }
                }
            }
        }
    }

    fun toggleMute() {
        val muted = audio.toggleMute()
        _audioMuted.value = muted
        val next = _settings.value.copy(musicMuted = muted)
        _settings.value = next
        viewModelScope.launch { repo.saveSettings(next) }
    }

    fun updateSettings(next: GameSettings) {
        _settings.value = next
        audio.setMuted(next.musicMuted)
        audio.sfxEnabled = next.sfxEnabled
        _audioMuted.value = next.musicMuted
        val useLive = firebaseAvailable && next.autoAiComms
        dmRepo = if (useLive) FirebaseAiDmRepository() else localFallbackDm
        _dmIsLive.value = useLive
        viewModelScope.launch { repo.saveSettings(next) }
    }

    fun openStartMenu() {
        audio.play(SfxEvent.UI_CLICK, 0.55f)
        audio.criticalTension = false
        audio.setTrack(MusicTrack.MENU_THEME)
        _showIntroPrologue.value = false
        _screen.value = AppScreen.StartMenu
        viewModelScope.launch { _saveSlots.value = repo.listSaveSummaries() }
    }

    private fun showResumingCheckpointBanner() {
        resumeBannerJob?.cancel()
        _resumingCheckpointBanner.value = true
        resumeBannerJob = viewModelScope.launch {
            delay(2_500L)
            _resumingCheckpointBanner.value = false
        }
    }

    private fun openLoadedCampaign(loaded: CampaignLedger) {
        val ready = if (loaded.shopEconomy == null) {
            loaded.copy(shopEconomy = ShopEconomyEngine.initializeEconomy(loaded))
        } else loaded
        _ledger.value = ready
        _preSortieSpeakerId.value = "voss"
        _companionScene.value = null
        _companionReply.value = null
        _showIntroPrologue.value = false

        val snap = ready.activeSortie
        val validContract = snap != null && CatalogData.CONTRACTS.any { it.id == snap.contractId }
        if (!ready.permadied && snap != null && validContract) {
            _storyState.value = snap.storyState
            showResumingCheckpointBanner()
            if (snap.phase == ActiveSortiePhase.WAR_ROOM && snap.warRoomDebrief != null) {
                _warRoomState.value = snap.warRoomDebrief
                audio.criticalTension = false
                audio.setTrack(MusicTrack.WAR_ROOM)
                _screen.value = AppScreen.WarRoom
            } else {
                _warRoomState.value = null
                val st = snap.storyState
                audio.criticalTension = !st.finished && !st.currentBeat.kind.isNonCombatScene && st.hull < st.maxHull * 0.45f
                audio.setTrack(
                    when {
                        st.finished -> MusicTrack.WAR_ROOM
                        st.currentBeat.kind == StoryBeatKind.COMMS_EXCHANGE || st.currentBeat.kind.isNonCombatScene -> MusicTrack.CONVERSATION
                        else -> actTrackFor(st.contract)
                    }
                )
                _screen.value = AppScreen.SortieStory
            }
        } else {
            _storyState.value = null
            _warRoomState.value = null
            audio.criticalTension = false
            audio.setTrack(MusicTrack.HANGAR)
            _screen.value = AppScreen.Hangar
            refreshBriefing()
        }
    }

    fun resumeGame() {
        audio.play(SfxEvent.EQUIP_CLUNK, 0.65f)
        viewModelScope.launch {
            val summaries = repo.listSaveSummaries()
            _saveSlots.value = summaries
            val latest = summaries.firstOrNull { !it.permadied } ?: summaries.firstOrNull()
            val loaded = latest?.let { repo.loadSlot(it.slotId) }
            if (loaded != null) {
                openLoadedCampaign(loaded)
            } else {
                _showIntroPrologue.value = false
                audio.setTrack(MusicTrack.HANGAR)
                _screen.value = AppScreen.Hangar
                refreshBriefing()
            }
        }
    }

    fun loadSaveSlot(slotId: String) {
        audio.play(SfxEvent.EQUIP_CLUNK, 0.65f)
        viewModelScope.launch {
            val loaded = repo.loadSlot(slotId) ?: return@launch
            _saveSlots.value = repo.listSaveSummaries()
            openLoadedCampaign(loaded)
        }
    }

    fun deleteSaveSlot(slotId: String) {
        audio.play(SfxEvent.UI_CLICK, 0.55f)
        viewModelScope.launch {
            repo.deleteSlot(slotId)
            _saveSlots.value = repo.listSaveSummaries()
        }
    }

    fun pauseAudio() = audio.pause()
    fun resumeAudio() = audio.resume()

    override fun onCleared() {
        super.onCleared()
        banterJob?.cancel()
        audio.release()
    }

    fun currentContract(): Contract {
        val l = _ledger.value
        return CatalogData.CONTRACTS.firstOrNull { it.act == l.act && it.id !in l.completedContractIds }
            ?: CatalogData.CONTRACTS.firstOrNull { it.id !in l.completedContractIds }
            ?: CatalogData.CONTRACTS.last()
    }

    fun configureLiveAi(ready: Boolean) {
        firebaseAvailable = ready
        val useLive = ready && _settings.value.autoAiComms
        dmRepo = if (useLive) FirebaseAiDmRepository() else localFallbackDm
        _dmIsLive.value = useLive
    }

    fun retryBriefing() {
        dmRepo = FirebaseAiDmRepository()
        _dmIsLive.value = true
        refreshBriefing()
    }

    fun switchToLocalScript() {
        dmRepo = localFallbackDm
        _dmIsLive.value = false
        _dmError.value = null
        refreshBriefing()
    }

    fun togglePreSortiePrivacy() {
        audio.play(SfxEvent.COMMS_CHIRP, 0.5f)
        _preSortiePrivateMode.value = !_preSortiePrivateMode.value
    }

    fun selectPreSortieSpeaker(speakerId: String) {
        _preSortieSpeakerId.value = speakerId
        _companionReply.value = null
        _preSortieReactions.value = emptyList()
        _preSortieHackAlert.value = null
        _preSortieWingmanNotice.value = null
        if (speakerId == "voss") {
            _companionScene.value = null
            audio.setTrack(MusicTrack.HANGAR)
        } else {
            val cmp = _ledger.value.roster.firstOrNull { it.id == speakerId } ?: return
            _companionScene.value = DialogueEngine.buildCompanionPreSortieScene(_ledger.value, currentContract(), cmp)
            audio.setTrack(MusicTrack.CONVERSATION)
        }
    }

    fun onPreSortieCompanionReply(choice: CommsReplyChoice) {
        val l = _ledger.value
        val prevWingmanId = l.wingman?.id
        val speakerId = choice.companionId ?: _preSortieSpeakerId.value
        val mode = if (_preSortiePrivateMode.value) CommsChannelMode.PRIVATE_ENCRYPTED else CommsChannelMode.VOSS_PATCHED
        val eval = CrewAttitudeEngine.evaluateDialogueChoice(
            ledger = l,
            mode = mode,
            directSpeakerId = speakerId,
            patchedInIds = l.activeSquadIds.toSet(),
            directDelta = choice.companionRespectDelta,
            actionBadge = choice.label
        )
        val nextRoster = l.roster.map { cmp ->
            val d = eval.companionDeltas[cmp.id] ?: 0
            if (d != 0) cmp.copy(respectScore = (cmp.respectScore + d).coerceIn(0, 100)) else cmp
        }
        val targetCmp = nextRoster.firstOrNull { it.id == speakerId }
        val attracted = targetCmp != null &&
            targetCmp.id in ROMANCEABLE_COMPANION_IDS &&
            l.orientation.isAttractedTo(l.sex, targetCmp.sex)
        val romBump = when {
            !attracted -> 0
            choice.romanceDelta != 0 -> choice.romanceDelta
            mode == CommsChannelMode.PRIVATE_ENCRYPTED && choice.companionRespectDelta >= 4 -> 4
            else -> 0
        }
        val nextRomanceScores = if (romBump != 0 && targetCmp != null) {
            l.romanceScores + (targetCmp.id to (l.romanceScoreFor(targetCmp.id) + romBump).coerceIn(0, 100))
        } else l.romanceScores
        val triggeredStill = choice.triggersRomanceScene && attracted && targetCmp != null
        val nextActiveRomance = if (triggeredStill) targetCmp!!.id else l.activeRomanceId
        val nextUnlockedStills = if (triggeredStill) l.unlockedRomanceStillIds + targetCmp!!.id else l.unlockedRomanceStillIds

        val updated = l.copy(
            vossTrust = (l.vossTrust + choice.trustDelta).coerceIn(0, 100),
            vossSuspicion = (l.vossSuspicion + choice.suspicionDelta + eval.suspicionDelta).coerceIn(0, 100),
            pilotScore = (l.pilotScore + choice.pilotScoreDelta).coerceIn(0, 100),
            roster = nextRoster,
            romanceScores = nextRomanceScores,
            activeRomanceId = nextActiveRomance,
            unlockedRomanceStillIds = nextUnlockedStills
        )
        val nextWm = updated.wingman
        _preSortieWingmanNotice.value = if (nextWm != null && nextWm.id != prevWingmanId) {
            "NEW WINGMAN: ${nextWm.callsign}"
        } else null
        _preSortieReactions.value = eval.reactions
        _preSortieHackAlert.value = eval.hackAlertLine
        persistHangar(updated)
        _companionReply.value = choice.replySpeaker to choice.replyText
        _companionScene.update { it?.copy(choices = emptyList()) }
        if (triggeredStill) {
            audio.setTrack(MusicTrack.CONVERSATION)
            _activeRomanceSceneId.value = targetCmp!!.id
        }
    }

    fun openRomanceGallery(companionId: String) {
        if (_ledger.value.hasRomanceStill(companionId)) {
            audio.play(SfxEvent.UI_CLICK, 0.5f)
            _activeRomanceSceneId.value = companionId
        }
    }

    fun dismissRomanceScene() {
        audio.play(SfxEvent.UI_CLICK, 0.45f)
        _activeRomanceSceneId.value = null
    }

    private fun applyHiddenDialogueDeltas(choice: CommsReplyChoice) {
        val l = _ledger.value
        val nextRoster = if (choice.companionId != null && choice.companionRespectDelta != 0) {
            l.roster.map { cmp ->
                if (cmp.id == choice.companionId) {
                    cmp.copy(respectScore = (cmp.respectScore + choice.companionRespectDelta).coerceIn(0, 100))
                } else cmp
            }
        } else l.roster
        val updated = l.copy(
            vossTrust = (l.vossTrust + choice.trustDelta).coerceIn(0, 100),
            vossSuspicion = (l.vossSuspicion + choice.suspicionDelta).coerceIn(0, 100),
            pilotScore = (l.pilotScore + choice.pilotScoreDelta).coerceIn(0, 100),
            roster = nextRoster
        )
        persistHangar(updated)
    }

    private fun refreshBriefing() {
        viewModelScope.launch {
            _dmLoading.value = true
            _dmError.value = null
            val currentLedger = _ledger.value
            val contract = currentContract()
            try {
                _dmMessage.value = dmRepo.generateBriefing(currentLedger, contract)
            } catch (e: TimeoutCancellationException) {
                Log.w("MainViewModel", "Live briefing timed out; using local script fallback", e)
                _dmMessage.value = localFallbackDm.generateBriefing(currentLedger, contract)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("MainViewModel", "Live briefing failed; using local script fallback", e)
                _dmMessage.value = localFallbackDm.generateBriefing(currentLedger, contract)
            } finally {
                _dmLoading.value = false
            }
        }
    }

    private fun triggerSaveFlash() {
        val now = System.currentTimeMillis()
        if (now - lastSaveFlashEmittedMs >= 1_500L) {
            lastSaveFlashEmittedMs = now
            _saveFlashTick.value = now
        }
    }

    private fun persistCampaign(
        updated: CampaignLedger,
        label: String,
        showFlash: Boolean = true
    ) {
        val now = System.currentTimeMillis()
        val stamped = updated.copy(
            lastSavedMs = now,
            lastSavedAtMs = now,
            lastSaveLabel = label
        )
        _ledger.value = stamped
        if (showFlash) triggerSaveFlash()
        viewModelScope.launch {
            repo.saveHangarCampaign(stamped)
            _saveSlots.value = repo.listSaveSummaries()
        }
    }

    private fun persistHangar(updated: CampaignLedger, showFlash: Boolean = true) {
        persistCampaign(updated.copy(activeSortie = null), label = "HANGAR", showFlash = showFlash)
    }

    private fun effectiveMidpointBeatIndex(contractId: String, totalBeats: Int): Int {
        val rawMid = (totalBeats / 2).coerceAtLeast(1)
        val script = Act1StoryScripts.scriptFor(contractId)
        if (script != null && rawMid in script.beats.indices && script.beats[rawMid].kind == StoryBeatKind.POST_SORTIE_SCENE) {
            return (rawMid - 1).coerceAtLeast(0)
        }
        return rawMid.coerceAtMost((totalBeats - 1).coerceAtLeast(0))
    }

    private fun shouldCheckpointSortie(
        mode: StakesMode,
        contractId: String,
        beatIndex: Int,
        totalBeats: Int,
        finished: Boolean
    ): Boolean = when (mode) {
        StakesMode.CONTRACTOR -> true
        StakesMode.IRONMAN -> true
        StakesMode.MANUAL_EJECT -> beatIndex == 0 || finished || beatIndex == effectiveMidpointBeatIndex(contractId, totalBeats)
    }

    private fun checkpointLabelForSortie(
        mode: StakesMode,
        state: SortieStoryState,
        isStart: Boolean = false
    ): String {
        val code = state.contract.code
        return when {
            isStart -> "$code · START"
            state.finished -> "$code · COMPLETE"
            mode == StakesMode.MANUAL_EJECT && state.beatIndex == effectiveMidpointBeatIndex(state.contract.id, state.totalBeats) ->
                "$code · MIDPOINT"
            else -> "$code · BEAT ${state.beatIndex + 1}"
        }
    }

    fun flushPendingSave() {
        val currentScreen = _screen.value
        val currentLedger = _ledger.value
        if (currentScreen == AppScreen.StartMenu || currentScreen == AppScreen.NewCampaign || currentScreen == AppScreen.IntroPrologue) {
            return
        }
        viewModelScope.launch {
            withContext(NonCancellable) {
                val toSave = when (currentScreen) {
                    AppScreen.WarRoom -> {
                        val st = _storyState.value
                        val wr = _warRoomState.value
                        if (st != null && wr != null && !currentLedger.permadied) {
                            val now = System.currentTimeMillis()
                            currentLedger.copy(
                                activeSortie = ActiveSortieSnapshot(
                                    contractId = st.contract.id,
                                    contractCode = st.contract.code,
                                    phase = ActiveSortiePhase.WAR_ROOM,
                                    storyState = st,
                                    warRoomDebrief = wr,
                                    savedAtMs = now,
                                    checkpointLabel = "WAR ROOM DEBRIEF"
                                ),
                                lastSavedMs = now,
                                lastSavedAtMs = now,
                                lastSaveLabel = "WAR ROOM DEBRIEF"
                            )
                        } else currentLedger
                    }
                    AppScreen.SortieStory -> {
                        val st = _storyState.value
                        if (st != null && !currentLedger.permadied && currentLedger.mode != StakesMode.MANUAL_EJECT) {
                            val now = System.currentTimeMillis()
                            val label = checkpointLabelForSortie(currentLedger.mode, st)
                            currentLedger.copy(
                                activeSortie = ActiveSortieSnapshot(
                                    contractId = st.contract.id,
                                    contractCode = st.contract.code,
                                    phase = if (st.finished) ActiveSortiePhase.FINISHED else ActiveSortiePhase.SORTIE,
                                    storyState = st,
                                    warRoomDebrief = null,
                                    savedAtMs = now,
                                    checkpointLabel = label
                                ),
                                lastSavedMs = now,
                                lastSavedAtMs = now,
                                lastSaveLabel = label
                            )
                        } else currentLedger
                    }
                    else -> currentLedger
                }
                if (!toSave.permadied) {
                    _ledger.value = toSave
                    repo.saveHangarCampaign(toSave)
                    _saveSlots.value = repo.listSaveSummaries()
                }
            }
        }
    }

    fun openNewCampaign() {
        audio.play(SfxEvent.UI_CLICK, 0.6f)
        audio.setTrack(MusicTrack.CONVERSATION)
        _showIntroPrologue.value = false
        _screen.value = AppScreen.NewCampaign
    }

    fun startNewCampaign(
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
    ) {
        audio.play(SfxEvent.EQUIP_CLUNK, 0.7f)
        audio.setTrack(MusicTrack.CONVERSATION)
        val nextSettings = _settings.value.copy(difficulty = difficulty)
        _settings.value = nextSettings
        val fresh = CatalogData.createNewCampaign(
            callsign = callsign,
            origin = origin,
            mode = mode,
            firstName = firstName,
            lastName = lastName,
            sex = sex,
            orientation = orientation,
            appearance = appearance,
            saveSlotId = saveSlotId,
            startingMechClass = startingMechClass
        ).let {
            it.copy(shopEconomy = ShopEconomyEngine.initializeEconomy(it))
        }
        _preSortieSpeakerId.value = "voss"
        _companionScene.value = null
        _companionReply.value = null
        _storyState.value = null
        _warRoomState.value = null
        val now = System.currentTimeMillis()
        val stampedFresh = fresh.copy(
            activeSortie = null,
            lastSavedMs = now,
            lastSavedAtMs = now,
            lastSaveLabel = "HANGAR"
        )
        _ledger.value = stampedFresh
        triggerSaveFlash()
        viewModelScope.launch {
            repo.saveSettings(nextSettings)
            repo.saveHangarCampaign(stampedFresh)
            _saveSlots.value = repo.listSaveSummaries()
        }
        _showIntroPrologue.value = true
        _screen.value = AppScreen.IntroPrologue
        refreshBriefing()
    }

    fun completeIntroPrologue() {
        audio.play(SfxEvent.EQUIP_CLUNK, 0.65f)
        audio.setTrack(MusicTrack.HANGAR)
        _showIntroPrologue.value = false
        _screen.value = AppScreen.Hangar
    }

    fun selectMechClass(cls: MechClass) {
        audio.play(SfxEvent.EQUIP_CLUNK, 0.6f)
        persistHangar(_ledger.value.copy(activeMechClass = cls))
    }

    fun equipWeapon(cls: MechClass, weapon: WeaponModule) {
        audio.play(SfxEvent.EQUIP_CLUNK, 0.7f)
        val l = _ledger.value
        val unlocked = weapon.id in l.unlockedModuleIds || weapon.costCredits == 0
        if (!unlocked && l.credits < weapon.costCredits) return
        val newCredits = if (!unlocked) l.credits - weapon.costCredits else l.credits
        val newUnlocked = if (!unlocked) l.unlockedModuleIds + weapon.id else l.unlockedModuleIds
        val lo = l.loadoutsByClass[cls] ?: CatalogData.STARTER_LOADOUTS.getValue(cls)
        val updatedLo = if (weapon.slot == WeaponSlotType.PRIMARY) lo.copy(primaryWeaponId = weapon.id) else lo.copy(secondaryWeaponId = weapon.id)
        persistHangar(
            l.copy(
                credits = newCredits,
                unlockedModuleIds = newUnlocked,
                loadoutsByClass = l.loadoutsByClass + (cls to updatedLo)
            )
        )
    }

    fun equipArmor(cls: MechClass, armor: ArmorModule) {
        val l = _ledger.value
        val unlocked = armor.id in l.unlockedModuleIds || armor.costCredits == 0
        if (!unlocked && l.credits < armor.costCredits) return
        val newCredits = if (!unlocked) l.credits - armor.costCredits else l.credits
        val newUnlocked = if (!unlocked) l.unlockedModuleIds + armor.id else l.unlockedModuleIds
        val lo = l.loadoutsByClass[cls] ?: CatalogData.STARTER_LOADOUTS.getValue(cls)
        persistHangar(
            l.copy(
                credits = newCredits,
                unlockedModuleIds = newUnlocked,
                loadoutsByClass = l.loadoutsByClass + (cls to lo.copy(armorId = armor.id))
            )
        )
    }

    fun equipReactor(cls: MechClass, reactor: ReactorModule) {
        val l = _ledger.value
        val unlocked = reactor.id in l.unlockedModuleIds || reactor.costCredits == 0
        if (!unlocked && l.credits < reactor.costCredits) return
        val newCredits = if (!unlocked) l.credits - reactor.costCredits else l.credits
        val newUnlocked = if (!unlocked) l.unlockedModuleIds + reactor.id else l.unlockedModuleIds
        val lo = l.loadoutsByClass[cls] ?: CatalogData.STARTER_LOADOUTS.getValue(cls)
        persistHangar(
            l.copy(
                credits = newCredits,
                unlockedModuleIds = newUnlocked,
                loadoutsByClass = l.loadoutsByClass + (cls to lo.copy(reactorId = reactor.id))
            )
        )
    }

    fun selectPaint(cls: MechClass, paint: PaintScheme) {
        audio.play(SfxEvent.UI_CLICK, 0.5f)
        val l = _ledger.value
        val lo = l.loadoutsByClass[cls] ?: CatalogData.STARTER_LOADOUTS.getValue(cls)
        persistHangar(l.copy(loadoutsByClass = l.loadoutsByClass + (cls to lo.copy(paintScheme = paint))))
    }

    fun selectCockpitBrand(cls: MechClass, brand: CockpitBrand) {
        audio.play(SfxEvent.UI_CLICK, 0.55f)
        val l = _ledger.value
        val lo = l.loadoutsByClass[cls] ?: CatalogData.STARTER_LOADOUTS.getValue(cls)
        persistHangar(l.copy(loadoutsByClass = l.loadoutsByClass + (cls to lo.copy(cockpitBrand = brand))))
    }

    fun upgradePdTurret(cls: MechClass) {
        val l = _ledger.value
        val lo = l.loadoutsByClass[cls] ?: CatalogData.STARTER_LOADOUTS.getValue(cls)
        val cost = 11_000 * lo.pdTurretTier
        if (lo.pdTurretTier >= 3 || l.credits < cost) return
        persistHangar(
            l.copy(
                credits = l.credits - cost,
                loadoutsByClass = l.loadoutsByClass + (cls to lo.copy(pdTurretTier = lo.pdTurretTier + 1))
            )
        )
    }

    fun currentShopEconomy(): ShopEconomyState {
        val l = _ledger.value
        return l.shopEconomy ?: ShopEconomyEngine.initializeEconomy(l)
    }

    fun buyShopPart(partId: String) {
        val l = _ledger.value
        val econ = l.shopEconomy ?: ShopEconomyEngine.initializeEconomy(l)
        val result = ShopEconomyEngine.playerBuyPart(econ, l, partId) ?: return
        val (nextEcon, totalCost, suspDelta) = result
        val partName = ShopCatalog.BY_ID[partId]?.name ?: partId
        audio.play(SfxEvent.EQUIP_CLUNK, 0.75f)
        persistHangar(
            l.copy(
                credits = (l.credits - totalCost).coerceAtLeast(0),
                vossSuspicion = (l.vossSuspicion + suspDelta).coerceIn(0, 100),
                shopEconomy = nextEcon,
                eventsLog = l.eventsLog + LedgerEvent(
                    timestampLabel = "SHOP",
                    tag = if (econ.encryptPlayerTrades) "BUY*" else "BUY",
                    text = if (econ.encryptPlayerTrades) "Encrypted purchase logged (${CatalogData.formatCredits(totalCost)})."
                    else "Bought $partName for ${CatalogData.formatCredits(totalCost)}.",
                    isPositive = true
                )
            )
        )
    }

    fun sellShopPart(partId: String) {
        val l = _ledger.value
        val econ = l.shopEconomy ?: ShopEconomyEngine.initializeEconomy(l)
        val result = ShopEconomyEngine.playerSellPart(econ, l, partId) ?: return
        val (nextEcon, netPayout) = result
        val partName = ShopCatalog.BY_ID[partId]?.name ?: partId
        audio.play(SfxEvent.UI_CLICK, 0.7f)
        persistHangar(
            l.copy(
                credits = l.credits + netPayout,
                shopEconomy = nextEcon,
                eventsLog = l.eventsLog + LedgerEvent(
                    timestampLabel = "SHOP",
                    tag = if (econ.encryptPlayerTrades) "SELL*" else "SELL",
                    text = if (econ.encryptPlayerTrades) "Encrypted sale settled (+${CatalogData.formatCredits(netPayout)})."
                    else "Sold $partName (+${CatalogData.formatCredits(netPayout)}).",
                    isPositive = true
                )
            )
        )
    }

    fun equipShopPart(partId: String) {
        val l = _ledger.value
        val part = ShopCatalog.BY_ID[partId] ?: return
        val econ = l.shopEconomy ?: return
        if ((econ.playerInventory[partId] ?: 0) <= 0) return
        val cls = l.activeMechClass
        val lo = l.loadoutsByClass[cls] ?: CatalogData.STARTER_LOADOUTS.getValue(cls)
        val updatedLo = when (part.category) {
            ShopPartCategory.HEAD -> lo.copy(headId = part.id)
            ShopPartCategory.COCKPIT -> lo.copy(
                cockpitId = part.id,
                cockpitBrand = CockpitBrand.fromCompany(part.sponsorCompany)
            )
            ShopPartCategory.ARMS -> lo.copy(armsId = part.id)
            ShopPartCategory.LEGS -> lo.copy(legsId = part.id)
            ShopPartCategory.GENERATOR -> lo.copy(generatorId = part.id)
            ShopPartCategory.SHOULDER -> lo.copy(shoulderId = part.id)
            ShopPartCategory.HANDHELD -> lo.copy(handheldId = part.id)
            ShopPartCategory.ORDNANCE -> lo.copy(ordnanceId = part.id)
        }
        audio.play(SfxEvent.EQUIP_CLUNK, 0.8f)
        persistHangar(l.copy(loadoutsByClass = l.loadoutsByClass + (cls to updatedLo)))
    }

    fun toggleEncryptTrades() {
        val l = _ledger.value
        val econ = l.shopEconomy ?: ShopEconomyEngine.initializeEconomy(l)
        audio.play(SfxEvent.COMMS_CHIRP, 0.6f)
        persistHangar(l.copy(shopEconomy = econ.copy(encryptPlayerTrades = !econ.encryptPlayerTrades)))
    }

    fun advanceShopCycle() {
        val l = _ledger.value
        val econ = l.shopEconomy ?: ShopEconomyEngine.initializeEconomy(l)
        audio.play(SfxEvent.COMMS_CHIRP, 0.65f)
        val nextEcon = ShopEconomyEngine.advanceMarketCycle(econ, l, afterVictory = false)
        persistHangar(l.copy(shopEconomy = nextEcon))
    }

    fun upgradePilotStat(key: String) {
        val l = _ledger.value
        val st = l.pilotStats
        if (st.unspentXp <= 0) return
        val next = when (key) {
            "gunnery" -> if (st.gunnery < 10) st.copy(gunnery = st.gunnery + 1, unspentXp = st.unspentXp - 1) else return
            "reflexes" -> if (st.reflexes < 10) st.copy(reflexes = st.reflexes + 1, unspentXp = st.unspentXp - 1) else return
            "thermal" -> if (st.thermalDiscipline < 10) st.copy(thermalDiscipline = st.thermalDiscipline + 1, unspentXp = st.unspentXp - 1) else return
            "nerve" -> if (st.nerve < 10) st.copy(nerve = st.nerve + 1, unspentXp = st.unspentXp - 1) else return
            else -> return
        }
        persistHangar(l.copy(pilotStats = next))
    }

    fun payBrokerDebt() {
        val l = _ledger.value
        if (l.credits < 10_000 || l.brokerDebt <= 0) return
        val payment = minOf(10_000, l.brokerDebt)
        persistHangar(
            l.copy(
                credits = l.credits - payment,
                brokerDebt = (l.brokerDebt - payment).coerceAtLeast(0),
                vossTrust = (l.vossTrust + 3).coerceAtMost(100),
                eventsLog = l.eventsLog + LedgerEvent("BAY 02", "LEDGER", "Paid ${CatalogData.formatCredits(payment)} toward Broker principal.", true)
            )
        )
        refreshBriefing()
    }

    fun toggleSquadMember(id: String) {
        val l = _ledger.value
        val member = l.roster.firstOrNull { it.id == id } ?: return
        if (member.isNonCombat || !member.alive || !member.recruited) return
        val current = l.activeSquadIds
        val updated = if (id in current) {
            current - id
        } else if (current.size < 2) {
            current + id
        } else return
        persistHangar(l.copy(activeSquadIds = updated))
    }

    fun recruitCompanion(id: String) {
        val l = _ledger.value
        val cmp = l.roster.firstOrNull { it.id == id && !it.recruited } ?: return
        if (l.credits < cmp.hireCost) return
        val nextRoster = l.roster.map { if (it.id == id) it.copy(recruited = true) else it }
        persistHangar(
            l.copy(
                credits = l.credits - cmp.hireCost,
                roster = nextRoster,
                eventsLog = l.eventsLog + LedgerEvent("ROSTER", "HIRE", "Signed ${cmp.callsign} (${cmp.fullName}).", true)
            )
        )
    }

    fun onDialogueChoice(choice: DialogueChoice) {
        val contract = currentContract()
        viewModelScope.launch {
            _dmLoading.value = true
            _dmError.value = null
            try {
                val (reply, delta) = try {
                    dmRepo.generateChoiceReply(_ledger.value, contract, choice)
                } catch (e: TimeoutCancellationException) {
                    Log.w("MainViewModel", "Live reply timed out; using local script fallback", e)
                    localFallbackDm.generateChoiceReply(_ledger.value, contract, choice)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("MainViewModel", "Live reply failed; using local script fallback", e)
                    localFallbackDm.generateChoiceReply(_ledger.value, contract, choice)
                }
                _dmMessage.value = reply
                val l = _ledger.value
                val updated = l.copy(
                    vossTrust = (l.vossTrust + delta.trustDelta).coerceIn(0, 100),
                    vossSuspicion = (l.vossSuspicion + delta.suspicionDelta).coerceIn(0, 100),
                    pilotScore = (l.pilotScore + delta.pilotScoreDelta).coerceIn(0, 100),
                    brokerDebt = (l.brokerDebt + delta.debtDelta).coerceAtLeast(0),
                    eventsLog = if (delta.eventNote != null) {
                        l.eventsLog + LedgerEvent("COMMS", "WEST", delta.eventNote, delta.trustDelta >= 0)
                    } else l.eventsLog
                )
                persistHangar(updated)
            } finally {
                _dmLoading.value = false
            }
        }
    }

    private fun actTrackFor(contract: Contract): MusicTrack = when {
        contract.hasBoss -> MusicTrack.BOSS_AEGIS
        contract.act == 1 -> MusicTrack.ACT_1
        contract.act == 2 -> MusicTrack.ACT_2
        contract.act == 3 -> MusicTrack.ACT_3
        else -> MusicTrack.ACT_4
    }

    fun deployContract(contract: Contract) {
        val l = _ledger.value
        val actUnlocked = contract.act <= l.act || contract.id in l.completedContractIds
        if (!actUnlocked) return
        val actContracts = CatalogData.CONTRACTS.filter { it.act == contract.act }
        val idx = actContracts.indexOfFirst { it.id == contract.id }
        val contractUnlocked = contract.id in l.completedContractIds ||
            contract.id == currentContract().id ||
            idx <= 0 ||
            actContracts[idx - 1].id in l.completedContractIds
        if (!contractUnlocked) return

        simJob?.cancel()
        audio.play(SfxEvent.COMMS_CHIRP, 0.65f)
        audio.criticalTension = false
        _warRoomState.value = null
        val started = SortieStoryEngine.startSortie(l, contract)
        audio.setTrack(
            if (started.currentBeat.kind.isNonCombatScene) MusicTrack.CONVERSATION
            else actTrackFor(contract)
        )
        _storyState.value = started
        _resumingCheckpointBanner.value = false
        val startLabel = checkpointLabelForSortie(l.mode, started, isStart = true)
        val now = System.currentTimeMillis()
        persistCampaign(
            updated = l.copy(
                activeSortie = ActiveSortieSnapshot(
                    contractId = contract.id,
                    contractCode = contract.code,
                    phase = ActiveSortiePhase.SORTIE,
                    storyState = started,
                    warRoomDebrief = null,
                    savedAtMs = now,
                    checkpointLabel = startLabel
                )
            ),
            label = startLabel,
            showFlash = true
        )
        _screen.value = AppScreen.SortieStory
    }

    fun skipCurrentScene() {
        val curr = _storyState.value ?: return
        if (curr.finished || !curr.currentBeat.kind.isNonCombatScene) return
        val choices = curr.currentBeat.choices
        if (choices.isEmpty()) return
        val defaultChoice = choices.firstOrNull { !it.triggersEject && it.vossSuspicionDelta <= 0 && it.hullDelta >= 0 }
            ?: choices.firstOrNull { !it.triggersEject }
            ?: choices.first()
        chooseStoryOption(defaultChoice)
    }

    fun chooseStoryOption(choice: StoryChoice) {
        val curr = _storyState.value ?: return
        audio.play(choice.sfx, 0.8f)
        val l = _ledger.value
        val next = SortieStoryEngine.applyChoice(curr, l, choice, _settings.value.difficulty)
        _storyState.value = next
        audio.criticalTension = !next.finished && !next.currentBeat.kind.isNonCombatScene && next.hull < next.maxHull * 0.45f
        if (!next.finished) {
            audio.setTrack(
                if (next.currentBeat.kind == StoryBeatKind.COMMS_EXCHANGE || next.currentBeat.kind.isNonCombatScene) {
                    MusicTrack.CONVERSATION
                } else {
                    actTrackFor(next.contract)
                }
            )
        } else {
            audio.setTrack(MusicTrack.WAR_ROOM)
        }

        // Spaced checkpointing (immediate write so force-closing cannot reroll)
        if (shouldCheckpointSortie(l.mode, next.contract.id, next.beatIndex, next.totalBeats, next.finished)) {
            val label = checkpointLabelForSortie(l.mode, next)
            val now = System.currentTimeMillis()
            val snapshot = ActiveSortieSnapshot(
                contractId = next.contract.id,
                contractCode = next.contract.code,
                phase = if (next.finished) ActiveSortiePhase.FINISHED else ActiveSortiePhase.SORTIE,
                storyState = next,
                warRoomDebrief = null,
                savedAtMs = now,
                checkpointLabel = label
            )
            persistCampaign(
                updated = l.copy(activeSortie = snapshot),
                label = label,
                showFlash = true
            )
        }

        // Non-blocking Gemini enrichment only for procedural comms exchanges; never overwrite authored scripts!
        val hasAuthored = next.isAuthoredScript || Act1StoryScripts.hasScript(next.contract.id)
        if (!hasAuthored && !next.finished && next.currentBeat.kind == StoryBeatKind.COMMS_EXCHANGE && _dmIsLive.value) {
            val targetBeatId = next.currentBeat.id
            _storyState.update { it?.copy(isAiEnriching = true) }
            viewModelScope.launch {
                try {
                    val enriched = dmRepo.enrichCommsBeat(_ledger.value, next, next.currentBeat)
                    _storyState.update { st ->
                        if (st != null && st.currentBeat.id == targetBeatId) {
                            st.copy(currentBeat = enriched, isAiEnriching = false)
                        } else st
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("MainViewModel", "Story comms enrichment skipped; keeping local script", e)
                    _storyState.update { it?.copy(isAiEnriching = false) }
                }
            }
        }
    }

    fun proceedToWarRoom() {
        val story = _storyState.value ?: return
        audio.play(SfxEvent.COMMS_CHIRP, 0.65f)
        audio.criticalTension = false
        audio.setTrack(MusicTrack.WAR_ROOM)
        val l = _ledger.value
        val baseDebrief = SortieStoryEngine.buildWarRoomDebrief(l, story, _settings.value.difficulty)
        _warRoomState.value = baseDebrief.copy(isAiEnriching = _dmIsLive.value)
        val now = System.currentTimeMillis()
        persistCampaign(
            updated = l.copy(
                activeSortie = ActiveSortieSnapshot(
                    contractId = story.contract.id,
                    contractCode = story.contract.code,
                    phase = ActiveSortiePhase.WAR_ROOM,
                    storyState = story,
                    warRoomDebrief = baseDebrief,
                    savedAtMs = now,
                    checkpointLabel = "WAR ROOM DEBRIEF"
                )
            ),
            label = "WAR ROOM DEBRIEF",
            showFlash = true
        )
        _screen.value = AppScreen.WarRoom

        if (_dmIsLive.value) {
            viewModelScope.launch {
                try {
                    val enriched = dmRepo.enrichWarRoomDebrief(_ledger.value, baseDebrief)
                    _warRoomState.update { wr ->
                        if (wr != null && wr.contract.id == baseDebrief.contract.id) {
                            enriched.copy(
                                closingReply = wr.closingReply,
                                closingSubmitted = wr.closingSubmitted,
                                isAiEnriching = false
                            )
                        } else wr
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("MainViewModel", "War room enrichment skipped; keeping local script", e)
                    _warRoomState.update { it?.copy(isAiEnriching = false) }
                }
            }
        }
    }

    fun selectWarRoomReply(choice: StoryChoice) {
        val wr = _warRoomState.value ?: return
        if (wr.closingSubmitted) return
        audio.play(choice.sfx, 0.75f)
        val l = _ledger.value
        val eval = CrewAttitudeEngine.evaluateDialogueChoice(
            ledger = l,
            mode = CommsChannelMode.VID_FEED, // Whole crew sits at the War Room table
            directSpeakerId = choice.targetCompanionId ?: "voss",
            patchedInIds = wr.tableAttendeeIds,
            directDelta = choice.companionRespectDelta,
            actionBadge = choice.actionBadge
        )
        val nextDeltas = wr.companionDeltas.toMutableMap()
        eval.companionDeltas.forEach { (cid, delta) ->
            nextDeltas[cid] = (nextDeltas[cid] ?: 0) + delta
        }
        val replyLine = StorySpeakerLine(
            speakerId = choice.replySpeakerId ?: "voss",
            speakerName = choice.replySpeakerName ?: "GUNTHER WEST",
            roleLabel = choice.replyRole ?: "WAR ROOM",
            text = choice.replyText,
            accentHex = choice.replyAccentHex
        )
        val updatedWr = wr.copy(
            trustDelta = wr.trustDelta + choice.vossTrustDelta,
            suspicionDelta = wr.suspicionDelta + choice.vossSuspicionDelta + eval.suspicionDelta,
            pilotScoreDelta = wr.pilotScoreDelta + choice.pilotScoreDelta,
            companionDeltas = nextDeltas,
            pendingStoryFlags = wr.pendingStoryFlags + choice.setsFlags,
            closingReply = replyLine,
            closingSubmitted = true,
            recentReactions = eval.reactions,
            hackAlertLine = eval.hackAlertLine
        )
        _warRoomState.value = updatedWr
        val story = _storyState.value
        if (story != null) {
            val now = System.currentTimeMillis()
            persistCampaign(
                updated = l.copy(
                    activeSortie = ActiveSortieSnapshot(
                        contractId = story.contract.id,
                        contractCode = story.contract.code,
                        phase = ActiveSortiePhase.WAR_ROOM,
                        storyState = story,
                        warRoomDebrief = updatedWr,
                        savedAtMs = now,
                        checkpointLabel = "WAR ROOM DEBRIEF"
                    )
                ),
                label = "WAR ROOM DEBRIEF",
                showFlash = true
            )
        }
    }

    fun finishWarRoomToHangar(ending: EndingChoice?) {
        val wr = _warRoomState.value
        val story = _storyState.value
        val l = _ledger.value
        if (wr != null) {
            val contract = wr.contract
            val newCompleted = if (wr.victory) l.completedContractIds + contract.id else l.completedContractIds
            val currentActSorties = CatalogData.CONTRACTS.filter { it.act == l.act }
            val currentActCleared = currentActSorties.isNotEmpty() && currentActSorties.all { it.id in newCompleted }
            val nextAct = if (currentActCleared && l.act < 4) l.act + 1 else l.act
            val nextClues = if (wr.clueDiscovered != null) l.cluesFound + wr.clueDiscovered else l.cluesFound
            val nextCompanyScores = l.companyScores.toMutableMap()
            val compKey = contract.company.name
            nextCompanyScores[compKey] = ((nextCompanyScores[compKey] ?: 50) + wr.companyDelta).coerceIn(0, 100)

            val nextRoster = l.roster.map { cmp ->
                val wasOnDrop = !cmp.isNonCombat && cmp.id in l.activeSquadIds
                val delta = (if (wasOnDrop && wr.victory) 6 else if (wasOnDrop) -3 else 0) + (wr.companionDeltas[cmp.id] ?: 0)
                if (cmp.isNonCombat) {
                    cmp.copy(respectScore = (cmp.respectScore + delta).coerceIn(0, 100))
                } else if (!wasOnDrop) {
                    cmp.copy(
                        sidelinedDrops = (cmp.sidelinedDrops - 1).coerceAtLeast(0),
                        hullConditionPct = (cmp.hullConditionPct + 25).coerceAtMost(100),
                        respectScore = (cmp.respectScore + delta).coerceIn(0, 100)
                    )
                } else {
                    cmp.copy(respectScore = (cmp.respectScore + delta).coerceIn(0, 100))
                }
            }
            val usedBeats = if (story != null) l.usedDialogueBeatIds + story.usedBeatIdsThisDrop else l.usedDialogueBeatIds
            val debriefEntry = WarRoomLogEntry(
                id = "wr_${contract.id}_${System.currentTimeMillis()}",
                contractTitle = contract.title,
                companyName = contract.company.displayName,
                outcomeLabel = wr.outcomeLabel,
                methodSummary = wr.methodTags.joinToString(" · "),
                reactionSummary = wr.companyReactionHeadline,
                netCredits = wr.netCredits,
                timestampMs = System.currentTimeMillis()
            )
            val updated = l.copy(
                act = nextAct,
                completedContractIds = newCompleted,
                credits = (l.credits + wr.netCredits).coerceAtLeast(0),
                brokerDebt = (l.brokerDebt + wr.debtChange).coerceAtLeast(0),
                pilotScore = (l.pilotScore + wr.pilotScoreDelta).coerceIn(0, 100),
                vossTrust = (l.vossTrust + wr.trustDelta).coerceIn(0, 100),
                vossSuspicion = (l.vossSuspicion + wr.suspicionDelta).coerceIn(0, 100),
                companyScores = nextCompanyScores,
                usedDialogueBeatIds = usedBeats,
                recentMethodTags = (l.recentMethodTags + wr.methodTags).takeLast(12),
                debriefLog = l.debriefLog + debriefEntry,
                cluesFound = nextClues,
                pilotStats = l.pilotStats.copy(unspentXp = l.pilotStats.unspentXp + if (wr.victory) 1 else 0),
                roster = nextRoster,
                dropsCompleted = l.dropsCompleted + 1,
                enemiesDestroyed = l.enemiesDestroyed + wr.enemiesDown,
                dronesIntercepted = l.dronesIntercepted + wr.dronesIntercepted,
                endingChosen = ending ?: l.endingChosen,
                permadied = wr.playerKia,
                storyFlags = l.storyFlags + wr.pendingStoryFlags + (story?.pendingStoryFlags ?: emptySet()),
                eventsLog = l.eventsLog + LedgerEvent(
                    timestampLabel = "SORTIE ${l.dropsCompleted + 1}",
                    tag = wr.outcomeLabel,
                    text = if (ending != null) "Act 4 Ending [${ending.code}]: ${ending.title}."
                    else "${contract.company.shortCode} // ${contract.title}: ${wr.outcomeLabel}, ${CatalogData.formatCredits(wr.netCredits)}.",
                    isPositive = wr.victory
                )
            )
            val currEcon = l.shopEconomy ?: ShopEconomyEngine.initializeEconomy(l)
            val nextEcon = ShopEconomyEngine.advanceMarketCycle(currEcon, updated, afterVictory = wr.victory)
            persistHangar(updated.copy(shopEconomy = nextEcon))
            _warRoomState.value = null
            _storyState.value = null
            _resumingCheckpointBanner.value = false
            refreshBriefing()
        }
        audio.criticalTension = false
        audio.setTrack(MusicTrack.HANGAR)
        _screen.value = AppScreen.Hangar
    }

    fun abortStoryToHangar() {
        audio.criticalTension = false
        audio.setTrack(MusicTrack.HANGAR)
        _storyState.value = null
        _warRoomState.value = null
        _resumingCheckpointBanner.value = false
        persistHangar(_ledger.value.copy(activeSortie = null))
        _screen.value = AppScreen.Hangar
        refreshBriefing()
    }

    fun selectUnit(id: String) {
        _selectedUnitId.value = id
        val s = _sim.value ?: return
        val unit = s.units.firstOrNull { it.id == id } ?: return
        val allowed = OrderAction.availableFor(unit)
        val curr = s.orders[id] ?: UnitOrder()
        if (curr.action !in allowed) {
            _sim.update { it?.copy(orders = it.orders + (id to curr.copy(action = OrderAction.FIRE))) }
        }
    }

    private fun snapToCoverEdge(pt: Vec2, s: MissionSimState): Vec2 {
        val nearest = s.buildings
            .filter { !it.collapsed && !it.contains(pt, 0f) }
            .minByOrNull { it.distanceToEdge(pt) }
            ?: return pt
        val dist = nearest.distanceToEdge(pt)
        if (dist > 38f) return pt
        // Nudge waypoint just outside the nearest edge of the cover slab
        val cx = pt.x.coerceIn(nearest.x, nearest.x + nearest.w)
        val cy = pt.y.coerceIn(nearest.y, nearest.y + nearest.h)
        val dir = (pt - Vec2(cx, cy)).normalized()
        return Vec2(cx, cy) + dir * 22f
    }

    fun onMapTap(worldPt: Vec2) {
        val s = _sim.value ?: return
        if (_missionPhase.value != MissionPhase.PLANNING) return
        val unitId = _selectedUnitId.value ?: "u_player"
        val unit = s.units.firstOrNull { it.id == unitId && it.isActive } ?: return
        val allowed = OrderAction.availableFor(unit)

        // Did player tap a specific glowing Boss subsystem node?
        val boss = s.units.firstOrNull { it.isBoss && it.isActive }
        val tappedSubsystem = boss?.subsystems?.firstOrNull { ss ->
            !ss.destroyed && (boss.pos + ss.offset).distanceTo(worldPt) < 24f
        }
        // Did player tap an enemy unit to target?
        val tappedEnemy = s.units.firstOrNull {
            it.team != UnitTeam.PLAYER && it.isActive &&
                it.pos.distanceTo(worldPt) < if (it.isBoss) 62f else 34f
        }
        // Did player tap a destructible building to breach?
        val tappedBuilding = s.buildings.firstOrNull {
            !it.collapsed && it.contains(worldPt, 12f) && it.kind.name.contains("RUIN")
        }

        val current = s.orders[unitId] ?: UnitOrder()
        val nextOrder = when {
            boss != null && tappedSubsystem != null -> current.copy(
                targetUnitId = boss.id,
                targetSubsystemId = tappedSubsystem.id,
                facingAngle = unit.pos.angleTo(boss.pos + tappedSubsystem.offset),
                action = if (current.action == OrderAction.PILE_SPIKE && OrderAction.PILE_SPIKE in allowed) {
                    OrderAction.PILE_SPIKE
                } else {
                    OrderAction.FIRE
                }
            )
            tappedEnemy != null -> current.copy(
                targetUnitId = tappedEnemy.id,
                targetSubsystemId = null,
                facingAngle = unit.pos.angleTo(tappedEnemy.pos),
                action = if (current.action == OrderAction.PILE_SPIKE && OrderAction.PILE_SPIKE in allowed) {
                    OrderAction.PILE_SPIKE
                } else {
                    OrderAction.FIRE
                }
            )
            tappedBuilding != null && OrderAction.BREACH_WALL in allowed -> current.copy(
                targetBuildingId = tappedBuilding.id,
                facingAngle = unit.pos.angleTo(tappedBuilding.center),
                action = OrderAction.BREACH_WALL
            )
            else -> {
                val snapped = snapToCoverEdge(worldPt, s)
                current.copy(
                    waypoints = listOf(snapped),
                    facingAngle = unit.pos.angleTo(snapped)
                )
            }
        }
        _sim.update { it?.copy(orders = it.orders + (unitId to nextOrder)) }
    }

    fun onWaypointDrag(worldPt: Vec2) {
        val s = _sim.value ?: return
        if (_missionPhase.value != MissionPhase.PLANNING) return
        val unitId = _selectedUnitId.value ?: "u_player"
        val unit = s.units.firstOrNull { it.id == unitId && it.isActive } ?: return
        val current = s.orders[unitId] ?: UnitOrder()
        val snapped = snapToCoverEdge(worldPt, s)
        val next = current.copy(waypoints = listOf(snapped), facingAngle = unit.pos.angleTo(snapped))
        _sim.update { it?.copy(orders = it.orders + (unitId to next)) }
    }

    fun selectAction(action: OrderAction) {
        val s = _sim.value ?: return
        val unitId = _selectedUnitId.value ?: "u_player"
        val unit = s.units.firstOrNull { it.id == unitId }
        if (action !in OrderAction.availableFor(unit)) return
        val current = s.orders[unitId] ?: UnitOrder()
        _sim.update { it?.copy(orders = it.orders + (unitId to current.copy(action = action))) }
    }

    fun toggleWatchFromCockpit() {
        _watchFromCockpit.value = !_watchFromCockpit.value
    }

    fun cycleCameraMode() {
        _cameraMode.value = when (_cameraMode.value) {
            CameraMode.OVERHEAD -> CameraMode.THIRD_PERSON
            CameraMode.THIRD_PERSON -> CameraMode.COCKPIT
            CameraMode.COCKPIT -> CameraMode.OVERHEAD
        }
    }

    fun engageTurn() {
        val s = _sim.value ?: return
        if (_missionPhase.value != MissionPhase.PLANNING) return
        val allOrders = CombatEngine.buildAutoOrders(s, s.orders, _ledger.value)
        _sim.value = s.copy(orders = allOrders, turnElapsedSec = 0f)
        _missionPhase.value = MissionPhase.EXECUTING

        simJob?.cancel()
        simJob = viewModelScope.launch {
            runSimulationLoop()
        }
    }

    fun onMissionCommsReply(choice: CommsReplyChoice) {
        val curr = _sim.value ?: return
        if (_missionPhase.value != MissionPhase.COMMS_PAUSE) return
        applyHiddenDialogueDeltas(choice)
        val closingSub = RadioSubtitle(
            speaker = choice.replySpeaker,
            text = choice.replyText,
            accentHex = choice.replyAccentHex,
            timeSec = curr.totalElapsedSec
        )
        _sim.value = curr.copy(
            activeCommsScene = null,
            subtitle = closingSub
        )
        _missionPhase.value = MissionPhase.EXECUTING
        simJob?.cancel()
        simJob = viewModelScope.launch {
            runSimulationLoop()
        }
    }

    private suspend fun runSimulationLoop() {
        val dt = 0.05f
        while (true) {
            delay(50L)
            val curr = _sim.value ?: break
            val prevProjIds = curr.projectiles.mapTo(HashSet()) { it.id }
            val prevKilled = curr.enemiesDestroyed
            val prevBreached = curr.buildingsBreached
            val prevDrones = curr.dronesIntercepted
            val next = CombatEngine.stepSimulation(curr, _ledger.value, dt)
            _sim.value = next

            // Fire authentic procedural battlefield SFX for new shots & explosions
            next.projectiles.forEach { p ->
                if (p.id !in prevProjIds) {
                    audio.playProjectile(p.kind)
                }
            }
            if (next.enemiesDestroyed > prevKilled || next.buildingsBreached > prevBreached) {
                audio.play(SfxEvent.EXPLOSION, 0.85f)
            } else if (next.dronesIntercepted > prevDrones) {
                audio.play(SfxEvent.HIT_CLANG, 0.55f)
            }

            // Pause live firefight when a significant story/squad/enemy radio exchange triggers!
            if (next.activeCommsScene != null) {
                audio.play(SfxEvent.COMMS_CHIRP, 0.85f)
                _missionPhase.value = MissionPhase.COMMS_PAUSE
                break
            }

            val playerUnit = next.units.firstOrNull { it.isPlayerControlled }
            val enemiesAlive = next.units.any { it.team != UnitTeam.PLAYER && it.isActive }
            val playerEjected = playerUnit?.ejected == true
            val playerDead = playerUnit?.destroyed == true

            if (playerEjected || playerDead || !enemiesAlive) {
                val victory = !enemiesAlive && !playerDead && !playerEjected
                val summary = CombatEngine.buildMissionSummary(next, _ledger.value, victory, playerEjected)
                repo.saveReplay(summary.replay)
                _pendingSummary.value = summary
                _missionPhase.value = when {
                    playerEjected -> MissionPhase.EJECTED
                    victory -> MissionPhase.VICTORY
                    else -> MissionPhase.DEFEAT
                }
                try {
                    _dmMessage.value = dmRepo.generateDebrief(_ledger.value, summary)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("MainViewModel", "Live debrief failed; using local script fallback", e)
                    _dmMessage.value = localFallbackDm.generateDebrief(_ledger.value, summary)
                }
                break
            }

            if (next.turnElapsedSec >= next.turnDurationSec) {
                _sim.value = CombatEngine.advanceTurn(next)
                _missionPhase.value = MissionPhase.PLANNING
                break
            }
        }
    }

    fun openPendingReplay() {
        val replay = _pendingSummary.value?.replay ?: return
        _screen.value = AppScreen.ReplayTheater(replay)
    }

    fun returnToHangar(ending: EndingChoice?) {
        simJob?.cancel()
        val summary = _pendingSummary.value
        val l = _ledger.value
        if (summary != null) {
            val contract = _sim.value?.contract ?: currentContract()
            val newCompleted = if (summary.victory) l.completedContractIds + contract.id else l.completedContractIds
            val currentActSorties = CatalogData.CONTRACTS.filter { it.act == l.act }
            val currentActCleared = currentActSorties.isNotEmpty() && currentActSorties.all { it.id in newCompleted }
            val nextAct = if (currentActCleared && l.act < 4) l.act + 1 else l.act
            val nextClues = if (summary.clueDiscovered != null) l.cluesFound + summary.clueDiscovered else l.cluesFound
            val nextRoster = l.roster.map { cmp ->
                val wasOnDrop = cmp.id in l.activeSquadIds
                if (!wasOnDrop) {
                    cmp.copy(
                        sidelinedDrops = (cmp.sidelinedDrops - 1).coerceAtLeast(0),
                        hullConditionPct = (cmp.hullConditionPct + 25).coerceAtMost(100)
                    )
                } else {
                    val respectDelta = if (summary.victory) 12 else -4
                    cmp.copy(respectScore = (cmp.respectScore + respectDelta).coerceIn(0, 100))
                }
            }
            val updated = l.copy(
                act = nextAct,
                completedContractIds = newCompleted,
                credits = (l.credits + summary.netCredits).coerceAtLeast(0),
                brokerDebt = (l.brokerDebt + summary.debtChange).coerceAtLeast(0),
                pilotScore = (l.pilotScore + summary.pilotScoreDelta).coerceIn(0, 100),
                cluesFound = nextClues,
                pilotStats = l.pilotStats.copy(unspentXp = l.pilotStats.unspentXp + if (summary.victory) 1 else 0),
                roster = nextRoster,
                dropsCompleted = l.dropsCompleted + 1,
                enemiesDestroyed = l.enemiesDestroyed + summary.enemiesDestroyed,
                dronesIntercepted = l.dronesIntercepted + summary.dronesIntercepted,
                endingChosen = ending ?: l.endingChosen,
                permadied = summary.playerKia,
                eventsLog = l.eventsLog + LedgerEvent(
                    timestampLabel = "SORTIE ${l.dropsCompleted + 1}",
                    tag = if (summary.victory) "CLEAR" else "LOSS",
                    text = if (ending != null) "Act 4 Ending [${ending.code}]: ${ending.title}."
                    else "${contract.title}: ${summary.replay.outcomeLabel}, ${CatalogData.formatCredits(summary.netCredits)}.",
                    isPositive = summary.victory
                )
            )
            persistHangar(updated)
            _pendingSummary.value = null
            refreshBriefing()
        }
        audio.criticalTension = false
        audio.setTrack(MusicTrack.HANGAR)
        _screen.value = AppScreen.Hangar
    }

    fun watchSavedReplay(id: String) {
        viewModelScope.launch {
            val replay = repo.loadReplay(id) ?: return@launch
            _screen.value = AppScreen.ReplayTheater(replay)
        }
    }

    fun exportReplayJson(id: String) {
        viewModelScope.launch {
            val entity = savedReplays.value.firstOrNull { it.id == id }
            val json = repo.getReplayJson(id) ?: return@launch
            LocalPersistenceRepository.shareReplayJson(getApplication(), entity?.contractTitle ?: "Mission", json)
        }
    }

    fun exportActiveReplayJson(replay: MissionReplay) {
        val json = ReplayJson.encode(replay)
        LocalPersistenceRepository.shareReplayJson(getApplication(), replay.contractTitle, json)
    }

    fun deleteReplay(id: String) {
        viewModelScope.launch { repo.deleteReplay(id) }
    }

    fun backFromReplay() {
        _screen.value = if (_pendingSummary.value != null && _sim.value != null) AppScreen.Mission else AppScreen.Hangar
    }
}
