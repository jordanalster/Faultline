package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.configureAppCheckIfAvailable
import com.example.ui.screens.HangarScreen
import com.example.ui.screens.IntroPrologueScreen
import com.example.ui.screens.MissionScreen
import com.example.ui.screens.NewCampaignScreen
import com.example.ui.screens.ReplayTheaterScreen
import com.example.ui.screens.SortieStoryScreen
import com.example.ui.screens.StartMenuScreen
import com.example.ui.screens.WarRoomScreen
import com.example.ui.theme.FaultlineTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI or Firebase operations
        val firebaseReady = configureAppCheckIfAvailable(this, intent)
        enableEdgeToEdge()
        setContent {
            FaultlineTheme {
                val vm: MainViewModel = viewModel()
                LaunchedEffect(firebaseReady) {
                    vm.configureLiveAi(firebaseReady)
                }
                val screen by vm.screen.collectAsStateWithLifecycle()
                val ledger by vm.ledger.collectAsStateWithLifecycle()
                val dmMessage by vm.dmMessage.collectAsStateWithLifecycle()
                val dmLoading by vm.dmLoading.collectAsStateWithLifecycle()
                val dmError by vm.dmError.collectAsStateWithLifecycle()
                val dmIsLive by vm.dmIsLive.collectAsStateWithLifecycle()
                val replays by vm.savedReplays.collectAsStateWithLifecycle()
                val sim by vm.sim.collectAsStateWithLifecycle()
                val phase by vm.missionPhase.collectAsStateWithLifecycle()
                val selectedUnitId by vm.selectedUnitId.collectAsStateWithLifecycle()
                val cameraMode by vm.cameraMode.collectAsStateWithLifecycle()
                val watchFromCockpit by vm.watchFromCockpit.collectAsStateWithLifecycle()
                val pendingSummary by vm.pendingSummary.collectAsStateWithLifecycle()
                val preSortieSpeakerId by vm.preSortieSpeakerId.collectAsStateWithLifecycle()
                val companionScene by vm.companionScene.collectAsStateWithLifecycle()
                val companionReply by vm.companionReply.collectAsStateWithLifecycle()
                val audioMuted by vm.audioMuted.collectAsStateWithLifecycle()
                val bayBanter by vm.bayBanter.collectAsStateWithLifecycle()
                val storyState by vm.storyState.collectAsStateWithLifecycle()
                val warRoomState by vm.warRoomState.collectAsStateWithLifecycle()
                val preSortiePrivateMode by vm.preSortiePrivateMode.collectAsStateWithLifecycle()
                val preSortieReactions by vm.preSortieReactions.collectAsStateWithLifecycle()
                val preSortieHackAlert by vm.preSortieHackAlert.collectAsStateWithLifecycle()
                val preSortieWingmanNotice by vm.preSortieWingmanNotice.collectAsStateWithLifecycle()
                val saveSlots by vm.saveSlots.collectAsStateWithLifecycle()
                val settings by vm.settings.collectAsStateWithLifecycle()
                val activeRomanceSceneId by vm.activeRomanceSceneId.collectAsStateWithLifecycle()

                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> vm.pauseAudio()
                            Lifecycle.Event.ON_RESUME -> vm.resumeAudio()
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                when (val s = screen) {
                    AppScreen.StartMenu -> StartMenuScreen(
                        saveSlots = saveSlots,
                        settings = settings,
                        onResume = vm::resumeGame,
                        onNewGame = vm::openNewCampaign,
                        onLoadSlot = vm::loadSaveSlot,
                        onDeleteSlot = vm::deleteSaveSlot,
                        onUpdateSettings = vm::updateSettings
                    )
                    AppScreen.NewCampaign -> NewCampaignScreen(
                        initialDifficulty = settings.difficulty,
                        onBackToMenu = vm::openStartMenu,
                        onStartCampaign = vm::startNewCampaign
                    )
                    AppScreen.IntroPrologue -> IntroPrologueScreen(
                        origin = ledger.origin,
                        callsign = ledger.callsign,
                        audioMuted = audioMuted,
                        onToggleMute = vm::toggleMute,
                        onComplete = vm::completeIntroPrologue,
                        onSkip = vm::completeIntroPrologue
                    )
                    AppScreen.Hangar -> HangarScreen(
                        ledger = ledger,
                        activeContract = vm.currentContract(),
                        dmMessage = dmMessage,
                        dmLoading = dmLoading,
                        dmError = dmError,
                        dmIsLive = dmIsLive,
                        preSortieSpeakerId = preSortieSpeakerId,
                        companionScene = companionScene,
                        companionReply = companionReply,
                        audioMuted = audioMuted,
                        bayBanter = bayBanter,
                        replays = replays,
                        onToggleMute = vm::toggleMute,
                        onSelectClass = vm::selectMechClass,
                        onEquipWeapon = vm::equipWeapon,
                        onEquipArmor = vm::equipArmor,
                        onEquipReactor = vm::equipReactor,
                        onSelectPaint = vm::selectPaint,
                        onUpgradePd = vm::upgradePdTurret,
                        onSelectCockpitBrand = vm::selectCockpitBrand,
                        onUpgradeStat = vm::upgradePilotStat,
                        onToggleSquad = vm::toggleSquadMember,
                        onRecruitCompanion = vm::recruitCompanion,
                        onSelectPreSortieSpeaker = vm::selectPreSortieSpeaker,
                        onPreSortieCompanionReply = vm::onPreSortieCompanionReply,
                        onDialogueChoice = vm::onDialogueChoice,
                        onRetryBriefing = vm::retryBriefing,
                        onUseLocalScript = vm::switchToLocalScript,
                        onPayDebt = vm::payBrokerDebt,
                        onDeployContract = vm::deployContract,
                        onWatchReplay = vm::watchSavedReplay,
                        onExportReplay = vm::exportReplayJson,
                        onDeleteReplay = vm::deleteReplay,
                        onNewCampaign = vm::openNewCampaign,
                        shopEconomy = ledger.shopEconomy ?: vm.currentShopEconomy(),
                        onBuyShopPart = vm::buyShopPart,
                        onSellShopPart = vm::sellShopPart,
                        onEquipShopPart = vm::equipShopPart,
                        onToggleEncryptTrades = vm::toggleEncryptTrades,
                        onAdvanceShopCycle = vm::advanceShopCycle,
                        preSortiePrivateMode = preSortiePrivateMode,
                        preSortieReactions = preSortieReactions,
                        preSortieHackAlert = preSortieHackAlert,
                        preSortieWingmanNotice = preSortieWingmanNotice,
                        onTogglePreSortiePrivacy = vm::togglePreSortiePrivacy,
                        onOpenMenu = vm::openStartMenu,
                        activeRomanceSceneId = activeRomanceSceneId,
                        onOpenRomanceStill = vm::openRomanceGallery,
                        onDismissRomanceScene = vm::dismissRomanceScene
                    )
                    AppScreen.Mission -> sim?.let { activeSim ->
                        MissionScreen(
                            sim = activeSim,
                            phase = phase,
                            cameraMode = cameraMode,
                            selectedUnitId = selectedUnitId,
                            watchFromCockpit = watchFromCockpit,
                            pendingSummary = pendingSummary,
                            audioMuted = audioMuted,
                            onToggleMute = vm::toggleMute,
                            onSelectUnit = vm::selectUnit,
                            onMapTap = vm::onMapTap,
                            onWaypointDrag = vm::onWaypointDrag,
                            onSelectAction = vm::selectAction,
                            onToggleCockpit = vm::toggleWatchFromCockpit,
                            onCycleCamera = vm::cycleCameraMode,
                            onEngage = vm::engageTurn,
                            onCommsReply = vm::onMissionCommsReply,
                            onOpenReplay = vm::openPendingReplay,
                            onReturnToHangar = vm::returnToHangar
                        )
                    }
                    AppScreen.SortieStory -> storyState?.let { st ->
                        SortieStoryScreen(
                            ledger = ledger,
                            state = st,
                            audioMuted = audioMuted,
                            onToggleMute = vm::toggleMute,
                            onChoose = vm::chooseStoryOption,
                            onSkipScene = vm::skipCurrentScene,
                            onProceedToWarRoom = vm::proceedToWarRoom,
                            onAbortToHangar = vm::abortStoryToHangar
                        )
                    }
                    AppScreen.WarRoom -> warRoomState?.let { wr ->
                        WarRoomScreen(
                            debrief = wr,
                            audioMuted = audioMuted,
                            onToggleMute = vm::toggleMute,
                            onSelectClosingChoice = vm::selectWarRoomReply,
                            onFinishToHangar = vm::finishWarRoomToHangar
                        )
                    }
                    is AppScreen.ReplayTheater -> ReplayTheaterScreen(
                        replay = s.replay,
                        onExportJson = { vm.exportActiveReplayJson(s.replay) },
                        onBack = vm::backFromReplay
                    )
                }
            }
        }
    }
}
