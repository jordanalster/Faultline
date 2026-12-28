package com.example.data

import android.content.Context
import android.content.Intent
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.domain.BossSubsystem
import com.example.domain.Building
import com.example.domain.BuildingKind
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.ClueRecord
import com.example.domain.CockpitBrand
import com.example.domain.CombatUnit
import com.example.domain.Companion
import com.example.domain.CompanionPersonality
import com.example.domain.CompanyClient
import com.example.domain.DifficultyLevel
import com.example.domain.EndingChoice
import com.example.domain.FiberDrone
import com.example.domain.GameSettings
import com.example.domain.LedgerEvent
import com.example.domain.LoadoutConfig
import com.example.domain.MarketBulletin
import com.example.domain.MarketListing
import com.example.domain.MechClass
import com.example.domain.MissionReplay
import com.example.domain.Origin
import com.example.domain.PaintScheme
import com.example.domain.PilotAppearance
import com.example.domain.PilotMarketAccount
import com.example.domain.PilotOrientation
import com.example.domain.PilotSex
import com.example.domain.PilotStats
import com.example.domain.PlayerAvatar
import com.example.domain.Projectile
import com.example.domain.ProjectileKind
import com.example.domain.RadioSubtitle
import com.example.domain.ReplayTick
import com.example.domain.ShopEconomyState
import com.example.domain.ShopPartCategory
import com.example.domain.StakesMode
import com.example.domain.TelegraphedZone
import com.example.domain.TradeTapeEntry
import com.example.domain.UnitTeam
import com.example.domain.Vec2
import com.example.audio.SfxEvent
import com.example.domain.ActiveSortiePhase
import com.example.domain.ActiveSortieSnapshot
import com.example.domain.AttitudeReaction
import com.example.domain.AutonomousWingmanCallout
import com.example.domain.BossSubsystemState
import com.example.domain.CameraAngle
import com.example.domain.CommsChannelMode
import com.example.domain.InvoiceLine
import com.example.domain.ReactionSentiment
import com.example.domain.SortieStoryState
import com.example.domain.StoryBeat
import com.example.domain.StoryBeatKind
import com.example.domain.StoryChoice
import com.example.domain.StorySpeakerLine
import com.example.domain.WarRoomDebriefState
import com.example.domain.WarRoomLogEntry
import com.example.ui.components.StoryStillKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "campaign_slot")
data class CampaignEntity(
    @PrimaryKey val slotId: String = "ACTIVE_HANGAR_SAVE",
    val json: String,
    val updatedAt: Long
)

@Entity(tableName = "mission_replays")
data class ReplayEntity(
    @PrimaryKey val id: String,
    val contractTitle: String,
    val sector: String,
    val outcomeLabel: String,
    val durationSec: Float,
    val timestampMs: Long,
    val json: String
)

@Dao
interface FaultlineDao {
    @Query("SELECT * FROM campaign_slot WHERE slotId = :slotId LIMIT 1")
    suspend fun loadSlot(slotId: String): CampaignEntity?

    @Query("SELECT * FROM campaign_slot WHERE slotId = 'ACTIVE_HANGAR_SAVE' LIMIT 1")
    suspend fun loadCampaign(): CampaignEntity?

    @Query("SELECT * FROM campaign_slot WHERE slotId != 'GLOBAL_SETTINGS' ORDER BY updatedAt DESC")
    suspend fun listSaveSlots(): List<CampaignEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCampaign(entity: CampaignEntity)

    @Query("DELETE FROM campaign_slot WHERE slotId = :slotId")
    suspend fun deleteSlot(slotId: String)

    @Query("DELETE FROM campaign_slot WHERE slotId != 'GLOBAL_SETTINGS'")
    suspend fun clearCampaign()

    @Query("SELECT * FROM mission_replays ORDER BY timestampMs DESC")
    fun observeReplays(): Flow<List<ReplayEntity>>

    @Query("SELECT * FROM mission_replays WHERE id = :id LIMIT 1")
    suspend fun getReplay(id: String): ReplayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReplay(entity: ReplayEntity)

    @Query("DELETE FROM mission_replays WHERE id = :id")
    suspend fun deleteReplay(id: String)
}

@Database(entities = [CampaignEntity::class, ReplayEntity::class], version = 1, exportSchema = false)
abstract class FaultlineDatabase : RoomDatabase() {
    abstract fun dao(): FaultlineDao

    companion object {
        @Volatile private var instance: FaultlineDatabase? = null
        fun get(context: Context): FaultlineDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FaultlineDatabase::class.java,
                    "faultline_local.db"
                ).build().also { instance = it }
            }
        }
    }
}

data class SaveSlotSummary(
    val slotId: String,
    val callsign: String,
    val fullName: String,
    val act: Int,
    val mode: StakesMode,
    val dropsCompleted: Int,
    val credits: Int,
    val avatar: PlayerAvatar,
    val permadied: Boolean,
    val updatedAtMs: Long,
    val activeSortieCode: String? = null
)

class LocalPersistenceRepository(private val dao: FaultlineDao) {
    private val writeMutex = Mutex()
    val replaysFlow: Flow<List<ReplayEntity>> = dao.observeReplays()

    suspend fun loadCampaign(): CampaignLedger? = withContext(Dispatchers.IO) {
        val slots = dao.listSaveSlots()
        val latest = slots.firstOrNull() ?: return@withContext null
        runCatching {
            val decoded = CampaignJson.decode(latest.json)
            if (latest.slotId == "ACTIVE_HANGAR_SAVE") decoded.copy(saveSlotId = "SLOT_1") else decoded
        }.getOrNull()
    }

    suspend fun loadSlot(slotId: String): CampaignLedger? = withContext(Dispatchers.IO) {
        val entity = dao.loadSlot(slotId)
            ?: (if (slotId == "SLOT_1") dao.loadSlot("ACTIVE_HANGAR_SAVE") else null)
            ?: return@withContext null
        runCatching { CampaignJson.decode(entity.json).copy(saveSlotId = slotId) }.getOrNull()
    }

    suspend fun listSaveSummaries(): List<SaveSlotSummary> = withContext(Dispatchers.IO) {
        val entities = dao.listSaveSlots()
        val bySlot = mutableMapOf<String, SaveSlotSummary>()
        entities.forEach { entity ->
            val normalizedSlot = if (entity.slotId == "ACTIVE_HANGAR_SAVE") "SLOT_1" else entity.slotId
            if (normalizedSlot in bySlot) return@forEach
            val decoded = runCatching { CampaignJson.decode(entity.json) }.getOrNull() ?: return@forEach
            bySlot[normalizedSlot] = SaveSlotSummary(
                slotId = normalizedSlot,
                callsign = decoded.callsign,
                fullName = decoded.fullName,
                act = decoded.act,
                mode = decoded.mode,
                dropsCompleted = decoded.dropsCompleted,
                credits = decoded.credits,
                avatar = decoded.appearance.avatar,
                permadied = decoded.permadied,
                updatedAtMs = entity.updatedAt,
                activeSortieCode = if (decoded.permadied) null else decoded.activeSortie?.contractCode
            )
        }
        bySlot.values.sortedByDescending { it.updatedAtMs }
    }

    /** Serialized, IO-dispatched campaign save (Hangar or spaced sortie checkpoint). */
    suspend fun saveHangarCampaign(ledger: CampaignLedger) {
        withContext(Dispatchers.IO) {
            writeMutex.withLock {
                val now = ledger.lastSavedAtMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                val slot = ledger.saveSlotId.ifBlank { "SLOT_1" }
                val stamped = ledger.copy(
                    saveSlotId = slot,
                    lastSavedMs = now,
                    lastSavedAtMs = now,
                    lastSaveLabel = ledger.lastSaveLabel.ifBlank { "HANGAR" }
                )
                dao.saveCampaign(
                    CampaignEntity(
                        slotId = slot,
                        json = CampaignJson.encode(stamped),
                        updatedAt = now
                    )
                )
            }
        }
    }

    suspend fun deleteSlot(slotId: String) {
        withContext(Dispatchers.IO) {
            writeMutex.withLock {
                dao.deleteSlot(slotId)
                if (slotId == "SLOT_1") dao.deleteSlot("ACTIVE_HANGAR_SAVE")
            }
        }
    }

    suspend fun loadSettings(): GameSettings = withContext(Dispatchers.IO) {
        val entity = dao.loadSlot("GLOBAL_SETTINGS") ?: return@withContext GameSettings()
        runCatching {
            val j = JSONObject(entity.json)
            GameSettings(
                difficulty = runCatching { DifficultyLevel.valueOf(j.optString("diff")) }.getOrDefault(DifficultyLevel.STANDARD),
                musicMuted = j.optBoolean("muted", false),
                sfxEnabled = j.optBoolean("sfx", true),
                autoAiComms = j.optBoolean("ai", true)
            )
        }.getOrDefault(GameSettings())
    }

    suspend fun saveSettings(settings: GameSettings) {
        withContext(Dispatchers.IO) {
            writeMutex.withLock {
                val json = JSONObject().apply {
                    put("diff", settings.difficulty.name)
                    put("muted", settings.musicMuted)
                    put("sfx", settings.sfxEnabled)
                    put("ai", settings.autoAiComms)
                }.toString()
                dao.saveCampaign(CampaignEntity("GLOBAL_SETTINGS", json, System.currentTimeMillis()))
            }
        }
    }

    suspend fun wipeCampaign() = withContext(Dispatchers.IO) {
        writeMutex.withLock { dao.clearCampaign() }
    }

    suspend fun saveReplay(replay: MissionReplay) {
        dao.saveReplay(
            ReplayEntity(
                id = replay.id,
                contractTitle = replay.contractTitle,
                sector = replay.sector,
                outcomeLabel = replay.outcomeLabel,
                durationSec = replay.durationSec,
                timestampMs = replay.timestampMs,
                json = ReplayJson.encode(replay)
            )
        )
    }

    suspend fun loadReplay(id: String): MissionReplay? {
        val entity = dao.getReplay(id) ?: return null
        return runCatching { ReplayJson.decode(entity.json) }.getOrNull()
    }

    suspend fun getReplayJson(id: String): String? = dao.getReplay(id)?.json

    suspend fun deleteReplay(id: String) = dao.deleteReplay(id)

    companion object {
        fun shareReplayJson(context: Context, title: String, json: String) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_SUBJECT, "FAULTLINE Replay — $title")
                putExtra(Intent.EXTRA_TEXT, json)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Export Replay JSON"))
        }
    }
}

object CampaignJson {
    fun encode(l: CampaignLedger): String = JSONObject().apply {
        put("callsign", l.callsign)
        put("firstName", l.firstName)
        put("lastName", l.lastName)
        put("sex", l.sex.name)
        put("orient", l.orientation.name)
        put("slotId", l.saveSlotId)
        put("app", JSONObject().apply {
            put("av", l.appearance.avatar.name)
        })
        put("origin", l.origin.name)
        put("mode", l.mode.name)
        put("act", l.act)
        put("completed", JSONArray(l.completedContractIds.toList()))
        put("credits", l.credits)
        put("brokerDebt", l.brokerDebt)
        put("pilotScore", l.pilotScore)
        put("vossTrust", l.vossTrust)
        put("vossSuspicion", l.vossSuspicion)
        put("clues", JSONArray().apply {
            l.cluesFound.forEach {
                put(JSONObject().apply {
                    put("id", it.id)
                    put("title", it.title)
                    put("summary", it.summary)
                    put("act", it.actDiscovered)
                })
            }
        })
        put("stats", JSONObject().apply {
            put("g", l.pilotStats.gunnery)
            put("r", l.pilotStats.reflexes)
            put("t", l.pilotStats.thermalDiscipline)
            put("n", l.pilotStats.nerve)
            put("xp", l.pilotStats.unspentXp)
        })
        put("activeClass", l.activeMechClass.name)
        put("unlocked", JSONArray(l.unlockedModuleIds.toList()))
        put("loadouts", JSONObject().apply {
            l.loadoutsByClass.forEach { (k, v) ->
                put(k.name, JSONObject().apply {
                    put("p", v.primaryWeaponId)
                    put("s", v.secondaryWeaponId)
                    put("a", v.armorId)
                    put("r", v.reactorId)
                    put("pd", v.pdTurretTier)
                    put("paint", v.paintScheme.name)
                    put("hd", v.headId)
                    put("ck", v.cockpitId)
                    put("arm", v.armsId)
                    put("leg", v.legsId)
                    put("gen", v.generatorId)
                    put("sh", v.shoulderId)
                    put("hw", v.handheldId)
                    put("ord", v.ordnanceId)
                    put("cbr", v.cockpitBrand.name)
                })
            }
        })
        put("roster", JSONArray().apply {
            l.roster.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("callsign", c.callsign)
                    put("fullName", c.fullName)
                    put("cls", c.mechClass.name)
                    put("cut", c.payoutCutPct)
                    put("respect", c.respectScore)
                    put("g", c.gunnery)
                    put("r", c.reflexes)
                    put("n", c.nerve)
                    put("hull", c.hullConditionPct)
                    put("side", c.sidelinedDrops)
                    put("alive", c.alive)
                    put("rec", c.recruited)
                    put("hire", c.hireCost)
                    put("rookie", c.isRookieReplacement)
                    put("bio", c.bio)
                    put("pers", c.personality.name)
                    put("chem", c.startingChemistry)
                    put("sex", c.sex.name)
                    put("nonCombat", c.isNonCombat)
                    put("role", c.stationRole)
                })
            }
        })
        put("companyScores", JSONObject().apply {
            l.companyScores.forEach { (k, v) -> put(k, v) }
        })
        put("usedBeats", JSONArray(l.usedDialogueBeatIds.toList()))
        put("recentMethods", JSONArray(l.recentMethodTags.takeLast(12)))
        put("debriefLog", JSONArray().apply {
            l.debriefLog.takeLast(24).forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id)
                    put("title", d.contractTitle)
                    put("company", d.companyName)
                    put("outcome", d.outcomeLabel)
                    put("methods", d.methodSummary)
                    put("reaction", d.reactionSummary)
                    put("net", d.netCredits)
                    put("ts", d.timestampMs)
                })
            }
        })
        l.shopEconomy?.let { econ ->
            put("shopEconomy", encodeShopEconomy(econ))
        }
        put("squad", JSONArray(l.activeSquadIds))
        put("events", JSONArray().apply {
            l.eventsLog.takeLast(25).forEach { e ->
                put(JSONObject().apply {
                    put("ts", e.timestampLabel)
                    put("tag", e.tag)
                    put("text", e.text)
                    put("pos", e.isPositive)
                })
            }
        })
        put("fallen", JSONArray(l.fallenCompanions))
        put("drops", l.dropsCompleted)
        put("kills", l.enemiesDestroyed)
        put("pdKills", l.dronesIntercepted)
        put("ending", l.endingChosen?.name ?: "")
        put("permadied", l.permadied)
        put("lastSavedMs", l.lastSavedMs)
        put("lastSavedAtMs", l.lastSavedAtMs.takeIf { it > 0L } ?: l.lastSavedMs)
        put("lastSaveLabel", l.lastSaveLabel)
        put("romScores", JSONObject().apply {
            l.romanceScores.forEach { (k, v) -> put(k, v) }
        })
        put("activeRom", l.activeRomanceId ?: "")
        put("romStills", JSONArray(l.unlockedRomanceStillIds.toList()))
        put("flags", JSONArray(l.storyFlags.toList()))
        l.activeSortie?.let { snap ->
            put("activeSortie", encodeActiveSortie(snap))
        }
    }.toString()

    fun decode(raw: String): CampaignLedger {
        val j = JSONObject(raw)
        val completedArr = j.optJSONArray("completed") ?: JSONArray()
        val completed = (0 until completedArr.length()).map { completedArr.getString(it) }.toSet()
        val cluesArr = j.optJSONArray("clues") ?: JSONArray()
        val clues = (0 until cluesArr.length()).map {
            val c = cluesArr.getJSONObject(it)
            ClueRecord(c.getString("id"), c.getString("title"), c.getString("summary"), c.optInt("act", 1))
        }
        val st = j.optJSONObject("stats") ?: JSONObject()
        val stats = PilotStats(
            gunnery = st.optInt("g", 5),
            reflexes = st.optInt("r", 5),
            thermalDiscipline = st.optInt("t", 5),
            nerve = st.optInt("n", 5),
            unspentXp = st.optInt("xp", 0)
        )
        val unlockedArr = j.optJSONArray("unlocked") ?: JSONArray()
        val unlocked = (0 until unlockedArr.length()).map { unlockedArr.getString(it) }.toSet()
            .ifEmpty { CatalogData.BASE_UNLOCKED_MODULES }
        val loJson = j.optJSONObject("loadouts") ?: JSONObject()
        val loadouts = MechClass.entries.associateWith { cls ->
            val entry = loJson.optJSONObject(cls.name)
            val def = CatalogData.STARTER_LOADOUTS.getValue(cls)
            if (entry == null) def else LoadoutConfig(
                mechClass = cls,
                primaryWeaponId = entry.optString("p", def.primaryWeaponId),
                secondaryWeaponId = entry.optString("s", def.secondaryWeaponId),
                armorId = entry.optString("a", def.armorId),
                reactorId = entry.optString("r", def.reactorId),
                pdTurretTier = entry.optInt("pd", def.pdTurretTier),
                paintScheme = runCatching { PaintScheme.valueOf(entry.optString("paint")) }.getOrDefault(def.paintScheme),
                headId = entry.optString("hd", def.headId),
                cockpitId = entry.optString("ck", def.cockpitId),
                armsId = entry.optString("arm", def.armsId),
                legsId = entry.optString("leg", def.legsId),
                generatorId = entry.optString("gen", def.generatorId),
                shoulderId = entry.optString("sh", def.shoulderId),
                handheldId = entry.optString("hw", def.handheldId),
                ordnanceId = entry.optString("ord", def.ordnanceId),
                cockpitBrand = runCatching { CockpitBrand.valueOf(entry.optString("cbr")) }.getOrDefault(def.cockpitBrand)
            )
        }
        val rosterArr = j.optJSONArray("roster") ?: JSONArray()
        val roster = (0 until rosterArr.length()).map {
            val c = rosterArr.getJSONObject(it)
            val id = c.getString("id")
            val template = CatalogData.INITIAL_COMPANIONS.firstOrNull { t -> t.id == id }
            val isRookie = c.optBoolean("rookie", false)
            val savedCallsign = c.getString("callsign")
            val savedFullName = c.getString("fullName")
            val savedBio = c.optString("bio", template?.bio ?: "")
            val hasLegacyIdentity = !isRookie && template != null && (
                savedCallsign == "HALE-02" || savedCallsign == "VEX-09" ||
                    savedFullName.contains("Hale", ignoreCase = true) ||
                    savedFullName.contains("Marcus", ignoreCase = true) ||
                    savedFullName.contains("Vex", ignoreCase = true) ||
                    savedFullName.contains("Talia", ignoreCase = true) ||
                    savedFullName.contains("Kora", ignoreCase = true) ||
                    savedBio.contains("Marcus Hale", ignoreCase = true)
                )
            Companion(
                id = id,
                callsign = if (hasLegacyIdentity && template != null) template.callsign else savedCallsign,
                fullName = if (hasLegacyIdentity && template != null) template.fullName else savedFullName,
                mechClass = runCatching { MechClass.valueOf(c.getString("cls")) }.getOrDefault(MechClass.ASSAULT),
                payoutCutPct = c.optInt("cut", 17),
                respectScore = c.optInt("respect", template?.respectScore ?: 40),
                gunnery = c.optInt("g", 5),
                reflexes = c.optInt("r", 5),
                nerve = c.optInt("n", 5),
                hullConditionPct = c.optInt("hull", 100),
                sidelinedDrops = c.optInt("side", 0),
                alive = c.optBoolean("alive", true),
                recruited = c.optBoolean("rec", true),
                hireCost = c.optInt("hire", 0),
                isRookieReplacement = isRookie,
                bio = if (hasLegacyIdentity && template != null) template.bio else savedBio,
                personality = runCatching { CompanionPersonality.valueOf(c.optString("pers")) }
                    .getOrDefault(template?.personality ?: CompanionPersonality.STEADY_VETERAN),
                startingChemistry = c.optString("chem", template?.startingChemistry ?: ""),
                sex = runCatching { PilotSex.valueOf(c.optString("sex")) }
                    .getOrDefault(template?.sex ?: PilotSex.MALE),
                isNonCombat = if (c.has("nonCombat")) c.optBoolean("nonCombat", false) else (template?.isNonCombat ?: false),
                stationRole = c.optString("role").takeIf { it.isNotBlank() } ?: (template?.stationRole ?: "MECH PILOT")
            )
        }.ifEmpty { CatalogData.INITIAL_COMPANIONS }
            .let { decoded ->
                val existingIds = decoded.map { it.id }.toSet()
                val missingSupport = CatalogData.INITIAL_COMPANIONS.filter { it.isNonCombat && it.id !in existingIds }
                decoded + missingSupport
            }
        val csObj = j.optJSONObject("companyScores") ?: JSONObject()
        val companyScores = CompanyClient.entries.associate { cl ->
            cl.name to csObj.optInt(cl.name, 50)
        }
        val ubArr = j.optJSONArray("usedBeats") ?: JSONArray()
        val usedBeats = (0 until ubArr.length()).map { ubArr.getString(it) }.toSet()
        val rmArr = j.optJSONArray("recentMethods") ?: JSONArray()
        val recentMethods = (0 until rmArr.length()).map { rmArr.getString(it) }
        val dlArr = j.optJSONArray("debriefLog") ?: JSONArray()
        val debriefLog = (0 until dlArr.length()).map {
            val d = dlArr.getJSONObject(it)
            WarRoomLogEntry(
                id = d.optString("id", "wr_$it"),
                contractTitle = d.optString("title", "Sortie"),
                companyName = d.optString("company", "Helios Geothermal"),
                outcomeLabel = d.optString("outcome", "CLEAR"),
                methodSummary = d.optString("methods", "STANDARD"),
                reactionSummary = d.optString("reaction", ""),
                netCredits = d.optInt("net", 0),
                timestampMs = d.optLong("ts", 0L)
            )
        }
        val sqArr = j.optJSONArray("squad") ?: JSONArray()
        val squad = (0 until sqArr.length()).map { sqArr.getString(it) }
        val evArr = j.optJSONArray("events") ?: JSONArray()
        val events = (0 until evArr.length()).map {
            val e = evArr.getJSONObject(it)
            LedgerEvent(e.optString("ts"), e.optString("tag"), e.optString("text"), e.optBoolean("pos", true))
        }
        val fArr = j.optJSONArray("fallen") ?: JSONArray()
        val fallen = (0 until fArr.length()).map { fArr.getString(it) }
        val endingRaw = j.optString("ending", "")
        val decodedSex = runCatching { PilotSex.valueOf(j.optString("sex")) }.getOrDefault(PilotSex.NON_BINARY)
        val decodedOrientation = runCatching { PilotOrientation.valueOf(j.optString("orient")) }.getOrDefault(PilotOrientation.BISEXUAL)
        val appJson = j.optJSONObject("app")
        val appearance = PilotAppearance(
            avatar = PlayerAvatar.fromLegacyName(appJson?.optString("av"), decodedSex)
        )
        val romObj = j.optJSONObject("romScores")
        val romScores = mutableMapOf<String, Int>()
        romObj?.keys()?.forEach { k -> romScores[k] = romObj.optInt(k, 0) }
        val rsArr = j.optJSONArray("romStills") ?: JSONArray()
        val romStills = (0 until rsArr.length()).map { rsArr.getString(it) }.toSet()
        val activeRom = j.optString("activeRom", "").takeIf { it.isNotBlank() }
        val flagsArr = j.optJSONArray("flags") ?: JSONArray()
        val storyFlags = (0 until flagsArr.length()).map { flagsArr.getString(it) }.toSet()
        return CampaignLedger(
            callsign = j.optString("callsign", "GRIM"),
            firstName = j.optString("firstName", "Alex"),
            lastName = j.optString("lastName", "Mercer"),
            sex = decodedSex,
            orientation = decodedOrientation,
            appearance = appearance,
            saveSlotId = j.optString("slotId", "SLOT_1"),
            origin = runCatching { Origin.valueOf(j.optString("origin")) }.getOrDefault(Origin.LEASE_BOUND),
            mode = runCatching { StakesMode.valueOf(j.optString("mode")) }.getOrDefault(StakesMode.CONTRACTOR),
            act = j.optInt("act", 1),
            completedContractIds = completed,
            credits = j.optInt("credits", 22_000),
            brokerDebt = j.optInt("brokerDebt", 180_000),
            pilotScore = j.optInt("pilotScore", 28),
            vossTrust = j.optInt("vossTrust", 52),
            vossSuspicion = j.optInt("vossSuspicion", 18),
            companyScores = companyScores,
            usedDialogueBeatIds = usedBeats,
            recentMethodTags = recentMethods,
            debriefLog = debriefLog,
            shopEconomy = j.optJSONObject("shopEconomy")?.let { decodeShopEconomy(it) },
            cluesFound = clues,
            pilotStats = stats,
            activeMechClass = runCatching { MechClass.valueOf(j.optString("activeClass")) }.getOrDefault(MechClass.ASSAULT),
            unlockedModuleIds = unlocked,
            loadoutsByClass = loadouts,
            roster = roster,
            activeSquadIds = squad,
            eventsLog = events,
            fallenCompanions = fallen,
            dropsCompleted = j.optInt("drops", 0),
            enemiesDestroyed = j.optInt("kills", 0),
            dronesIntercepted = j.optInt("pdKills", 0),
            endingChosen = EndingChoice.fromLegacyName(endingRaw),
            permadied = j.optBoolean("permadied", false),
            lastSavedMs = j.optLong("lastSavedMs", 0L),
            romanceScores = romScores,
            activeRomanceId = activeRom,
            unlockedRomanceStillIds = romStills,
            storyFlags = storyFlags,
            activeSortie = j.optJSONObject("activeSortie")?.let { obj ->
                runCatching { decodeActiveSortie(obj) }.getOrNull()
            },
            lastSavedAtMs = j.optLong("lastSavedAtMs", j.optLong("lastSavedMs", 0L)),
            lastSaveLabel = j.optString("lastSaveLabel", "HANGAR").ifBlank { "HANGAR" }
        )
    }

    private fun encodeShopEconomy(e: ShopEconomyState): JSONObject = JSONObject().apply {
        put("cycle", e.cycleNumber)
        put("encryptPlayer", e.encryptPlayerTrades)
        put("bulletin", JSONObject().apply {
            put("h", e.activeBulletin.headline)
            put("s", e.activeBulletin.summary)
            put("b", JSONArray(e.activeBulletin.boostedCategories.map { it.name }))
            put("d", JSONArray(e.activeBulletin.discountedCategories.map { it.name }))
            put("p", e.activeBulletin.priceShiftPct)
        })
        put("listings", JSONObject().apply {
            e.listings.forEach { (id, l) ->
                put(id, JSONObject().apply {
                    put("qty", l.stockQty)
                    put("max", l.maxStock)
                    put("cp", l.currentPrice)
                    put("pp", l.previousPrice)
                    put("di", l.demandIndex.toDouble())
                    put("si", l.supplyIndex.toDouble())
                    put("la", l.lastActivitySummary)
                })
            }
        })
        put("accounts", JSONObject().apply {
            e.pilotAccounts.forEach { (id, a) ->
                put(id, JSONObject().apply {
                    put("pid", a.pilotId)
                    put("cs", a.callsign)
                    put("fn", a.fullName)
                    put("rv", a.isRival)
                    put("pl", a.personalityLabel)
                    put("wc", a.walletCredits)
                    put("op", JSONArray(a.ownedPartIds))
                    put("et", a.encryptionTendency.toDouble())
                    put("ln", a.lastTradeNote)
                })
            }
        })
        put("tape", JSONArray().apply {
            e.tradeTape.take(36).forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("cy", t.cycleNumber)
                    put("ts", t.timestampLabel)
                    put("buy", t.isBuy)
                    put("aid", t.actorId)
                    put("ad", t.actorDisplay)
                    put("ae", t.isActorEncrypted)
                    put("pid", t.partId)
                    put("pd", t.partDisplay)
                    put("cat", t.category.name)
                    put("pe", t.isPartEncrypted)
                    put("pr", t.price)
                    put("pre", t.isPriceEncrypted)
                    put("cc", t.cipherCode)
                    put("dh", t.decryptionHint ?: "")
                    put("ac", t.accentHex)
                })
            }
        })
        put("inv", JSONObject().apply {
            e.playerInventory.forEach { (id, qty) -> put(id, qty) }
        })
    }

    private fun decodeShopEconomy(j: JSONObject): ShopEconomyState {
        val bObj = j.optJSONObject("bulletin")
        val bulletin = if (bObj != null) {
            val bArr = bObj.optJSONArray("b") ?: JSONArray()
            val dArr = bObj.optJSONArray("d") ?: JSONArray()
            MarketBulletin(
                headline = bObj.optString("h", "OPEN RIM EXCHANGE"),
                summary = bObj.optString("s", "Stock prices reflect live pilot orders."),
                boostedCategories = (0 until bArr.length()).mapNotNull { runCatching { ShopPartCategory.valueOf(bArr.getString(it)) }.getOrNull() }.toSet(),
                discountedCategories = (0 until dArr.length()).mapNotNull { runCatching { ShopPartCategory.valueOf(dArr.getString(it)) }.getOrNull() }.toSet(),
                priceShiftPct = bObj.optInt("p", 0)
            )
        } else MarketBulletin("OPEN RIM EXCHANGE", "Stock prices reflect live pilot orders.")

        val lObj = j.optJSONObject("listings") ?: JSONObject()
        val listings = mutableMapOf<String, MarketListing>()
        lObj.keys().forEach { id ->
            val lo = lObj.optJSONObject(id) ?: return@forEach
            listings[id] = MarketListing(
                partId = id,
                stockQty = lo.optInt("qty", 1),
                maxStock = lo.optInt("max", 3),
                currentPrice = lo.optInt("cp", 10_000),
                previousPrice = lo.optInt("pp", 10_000),
                demandIndex = lo.optDouble("di", 1.0).toFloat(),
                supplyIndex = lo.optDouble("si", 1.0).toFloat(),
                lastActivitySummary = lo.optString("la", "Shelf stocked")
            )
        }

        val aObj = j.optJSONObject("accounts") ?: JSONObject()
        val accounts = mutableMapOf<String, PilotMarketAccount>()
        aObj.keys().forEach { id ->
            val ao = aObj.optJSONObject(id) ?: return@forEach
            val opArr = ao.optJSONArray("op") ?: JSONArray()
            accounts[id] = PilotMarketAccount(
                pilotId = ao.optString("pid", id),
                callsign = ao.optString("cs", id),
                fullName = ao.optString("fn", id),
                isRival = ao.optBoolean("rv", false),
                personalityLabel = ao.optString("pl", "PILOT"),
                walletCredits = ao.optInt("wc", 20_000),
                ownedPartIds = (0 until opArr.length()).map { opArr.getString(it) },
                encryptionTendency = ao.optDouble("et", 0.3).toFloat(),
                lastTradeNote = ao.optString("ln", "Quiet on the exchange")
            )
        }

        val tArr = j.optJSONArray("tape") ?: JSONArray()
        val tape = (0 until tArr.length()).mapNotNull { i ->
            val to = tArr.optJSONObject(i) ?: return@mapNotNull null
            val hint = to.optString("dh", "").ifBlank { null }
            TradeTapeEntry(
                id = to.optString("id", "tr_$i"),
                cycleNumber = to.optInt("cy", 1),
                timestampLabel = to.optString("ts", "C01"),
                isBuy = to.optBoolean("buy", true),
                actorId = to.optString("aid", ""),
                actorDisplay = to.optString("ad", "UNKNOWN"),
                isActorEncrypted = to.optBoolean("ae", false),
                partId = to.optString("pid", ""),
                partDisplay = to.optString("pd", "PART"),
                category = runCatching { ShopPartCategory.valueOf(to.optString("cat")) }.getOrDefault(ShopPartCategory.HANDHELD),
                isPartEncrypted = to.optBoolean("pe", false),
                price = to.optInt("pr", 0),
                isPriceEncrypted = to.optBoolean("pre", false),
                cipherCode = to.optString("cc", "OPEN"),
                decryptionHint = hint,
                accentHex = to.optLong("ac", 0xFFD69A3A)
            )
        }

        val iObj = j.optJSONObject("inv") ?: JSONObject()
        val inv = mutableMapOf<String, Int>()
        iObj.keys().forEach { id ->
            val q = iObj.optInt(id, 0)
            if (q > 0) inv[id] = q
        }

        return ShopEconomyState(
            cycleNumber = j.optInt("cycle", 1),
            activeBulletin = bulletin,
            listings = listings,
            pilotAccounts = accounts,
            tradeTape = tape,
            playerInventory = inv,
            encryptPlayerTrades = j.optBoolean("encryptPlayer", false)
        )
    }

    private fun encodeActiveSortie(snap: ActiveSortieSnapshot): JSONObject = JSONObject().apply {
        put("cid", snap.contractId)
        put("code", snap.contractCode)
        put("ph", snap.phase.name)
        put("ts", snap.savedAtMs)
        put("lbl", snap.checkpointLabel)
        put("st", encodeSortieStoryState(snap.storyState))
        snap.warRoomDebrief?.let { put("wr", encodeWarRoomDebrief(it)) }
    }

    private fun decodeActiveSortie(j: JSONObject): ActiveSortieSnapshot? {
        val contractId = j.optString("cid", "")
        val contract = CatalogData.CONTRACTS.firstOrNull { it.id == contractId } ?: return null
        val stObj = j.optJSONObject("st") ?: return null
        val story = decodeSortieStoryState(stObj, contract)
        val phase = runCatching { ActiveSortiePhase.valueOf(j.optString("ph")) }
            .getOrDefault(if (story.finished) ActiveSortiePhase.FINISHED else ActiveSortiePhase.SORTIE)
        val wr = j.optJSONObject("wr")?.let { decodeWarRoomDebrief(it, contract) }
        return ActiveSortieSnapshot(
            contractId = contract.id,
            contractCode = j.optString("code", contract.code).ifBlank { contract.code },
            phase = if (phase == ActiveSortiePhase.WAR_ROOM && wr == null) ActiveSortiePhase.FINISHED else phase,
            storyState = story,
            warRoomDebrief = wr,
            savedAtMs = j.optLong("ts", 0L),
            checkpointLabel = j.optString("lbl", "${contract.code} · CHECKPOINT")
        )
    }

    private fun encodeSpeakerLine(l: StorySpeakerLine): JSONObject = JSONObject().apply {
        put("id", l.speakerId)
        put("nm", l.speakerName)
        put("rl", l.roleLabel)
        put("tx", l.text)
        put("ac", l.accentHex)
        put("en", l.isEnemy)
    }

    private fun decodeSpeakerLine(j: JSONObject): StorySpeakerLine = StorySpeakerLine(
        speakerId = j.optString("id", ""),
        speakerName = j.optString("nm", ""),
        roleLabel = j.optString("rl", ""),
        text = j.optString("tx", ""),
        accentHex = j.optLong("ac", 0xFFD69A3A),
        isEnemy = j.optBoolean("en", false)
    )

    private fun encodeReaction(r: AttitudeReaction): JSONObject = JSONObject().apply {
        put("cid", r.companionId)
        put("cs", r.callsign)
        put("d", r.delta)
        put("s", r.sentiment.name)
        put("src", r.sourceLabel)
        put("hk", r.isCaughtHacker)
    }

    private fun decodeReaction(j: JSONObject): AttitudeReaction = AttitudeReaction(
        companionId = j.optString("cid", ""),
        callsign = j.optString("cs", ""),
        delta = j.optInt("d", 0),
        sentiment = runCatching { ReactionSentiment.valueOf(j.optString("s")) }.getOrDefault(ReactionSentiment.APPROVES),
        sourceLabel = j.optString("src", ""),
        isCaughtHacker = j.optBoolean("hk", false)
    )

    private fun encodeWingmanCallout(w: AutonomousWingmanCallout): JSONObject = JSONObject().apply {
        put("cid", w.companionId)
        put("cs", w.callsign)
        put("pt", w.personalityTag)
        put("t", w.actionTitle)
        put("d", w.actionDetail)
        put("hd", w.hullDelta)
        put("ep", w.enemyPressureDelta)
        w.bonusMethodTag?.let { put("bm", it) }
        put("df", w.isDefiant)
        put("ac", w.accentHex)
    }

    private fun decodeWingmanCallout(j: JSONObject): AutonomousWingmanCallout = AutonomousWingmanCallout(
        companionId = j.optString("cid", ""),
        callsign = j.optString("cs", ""),
        personalityTag = j.optString("pt", ""),
        actionTitle = j.optString("t", ""),
        actionDetail = j.optString("d", ""),
        hullDelta = j.optInt("hd", 0),
        enemyPressureDelta = j.optInt("ep", 0),
        bonusMethodTag = j.optString("bm", "").ifBlank { null },
        isDefiant = j.optBoolean("df", false),
        accentHex = j.optLong("ac", 0xFF7DA36B)
    )

    private fun encodeStoryChoice(c: StoryChoice): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("lb", c.label)
        put("sb", c.subtext)
        put("ab", c.actionBadge)
        put("sfx", c.sfx.name)
        c.stillOverride?.let { put("so", it.name) }
        put("hd", c.hullDelta)
        put("ht", c.heatDelta)
        put("ad", c.ammoDelta)
        put("ep", c.enemyProgressDelta)
        c.bossNodeToCrack?.let { put("bn", it) }
        put("mt", JSONArray(c.methodTags))
        c.replySpeakerId?.let { put("rsi", it) }
        c.replySpeakerName?.let { put("rsn", it) }
        c.replyRole?.let { put("rr", it) }
        put("rt", c.replyText)
        put("ra", c.replyAccentHex)
        put("no", c.narrativeOutcome)
        c.targetCompanionId?.let { put("tc", it) }
        put("cr", c.companionRespectDelta)
        put("vt", c.vossTrustDelta)
        put("vs", c.vossSuspicionDelta)
        put("ps", c.pilotScoreDelta)
        put("ej", c.triggersEject)
        c.commsModeOverride?.let { put("cm", it.name) }
        put("pw", JSONArray(c.privateWithIds.toList()))
        put("sf", JSONArray(c.setsFlags.toList()))
        put("rf", JSONArray(c.requiresFlags.toList()))
        put("ff", JSONArray(c.forbiddenFlags.toList()))
    }

    private fun decodeStoryChoice(j: JSONObject): StoryChoice = StoryChoice(
        id = j.optString("id", ""),
        label = j.optString("lb", ""),
        subtext = j.optString("sb", ""),
        actionBadge = j.optString("ab", "ACT"),
        sfx = runCatching { SfxEvent.valueOf(j.optString("sfx")) }.getOrDefault(SfxEvent.UI_CLICK),
        stillOverride = j.optString("so", "").ifBlank { null }?.let { runCatching { StoryStillKey.valueOf(it) }.getOrNull() },
        hullDelta = j.optInt("hd", 0),
        heatDelta = j.optInt("ht", 0),
        ammoDelta = j.optInt("ad", 0),
        enemyProgressDelta = j.optInt("ep", 0),
        bossNodeToCrack = j.optString("bn", "").ifBlank { null },
        methodTags = j.optJSONArray("mt").toStringList(),
        replySpeakerId = j.optString("rsi", "").ifBlank { null },
        replySpeakerName = j.optString("rsn", "").ifBlank { null },
        replyRole = j.optString("rr", "").ifBlank { null },
        replyText = j.optString("rt", ""),
        replyAccentHex = j.optLong("ra", 0xFFD69A3A),
        narrativeOutcome = j.optString("no", ""),
        targetCompanionId = j.optString("tc", "").ifBlank { null },
        companionRespectDelta = j.optInt("cr", 0),
        vossTrustDelta = j.optInt("vt", 0),
        vossSuspicionDelta = j.optInt("vs", 0),
        pilotScoreDelta = j.optInt("ps", 0),
        triggersEject = j.optBoolean("ej", false),
        commsModeOverride = j.optString("cm", "").ifBlank { null }?.let { runCatching { CommsChannelMode.valueOf(it) }.getOrNull() },
        privateWithIds = j.optJSONArray("pw").toStringList().toSet(),
        setsFlags = j.optJSONArray("sf").toStringList().toSet(),
        requiresFlags = j.optJSONArray("rf").toStringList().toSet(),
        forbiddenFlags = j.optJSONArray("ff").toStringList().toSet()
    )

    private fun encodeStoryBeat(b: StoryBeat): JSONObject = JSONObject().apply {
        put("id", b.id)
        put("bi", b.beatIndex)
        put("tb", b.totalBeats)
        put("k", b.kind.name)
        put("t", b.title)
        put("lb", b.locationBanner)
        put("sk", b.stillKey.name)
        put("n", b.narration)
        put("dl", JSONArray().apply { b.dialogueLines.forEach { put(encodeSpeakerLine(it)) } })
        put("wa", JSONArray().apply { b.wingmanActions.forEach { put(encodeWingmanCallout(it)) } })
        put("ch", JSONArray().apply { b.choices.forEach { put(encodeStoryChoice(it)) } })
        put("sb", b.sourceBadge)
        put("ca", b.cameraAngle.name)
        b.withWingmanCallsign?.let { put("ww", it) }
        put("cm", b.commsMode.name)
        put("pi", JSONArray(b.patchedInIds.toList()))
        put("pw", JSONArray(b.privateWithIds.toList()))
    }

    private fun decodeStoryBeat(j: JSONObject): StoryBeat {
        val dlArr = j.optJSONArray("dl") ?: JSONArray()
        val waArr = j.optJSONArray("wa") ?: JSONArray()
        val chArr = j.optJSONArray("ch") ?: JSONArray()
        return StoryBeat(
            id = j.optString("id", "beat"),
            beatIndex = j.optInt("bi", 0),
            totalBeats = j.optInt("tb", 1),
            kind = runCatching { StoryBeatKind.valueOf(j.optString("k")) }.getOrDefault(StoryBeatKind.CONTACT),
            title = j.optString("t", ""),
            locationBanner = j.optString("lb", ""),
            stillKey = runCatching { StoryStillKey.valueOf(j.optString("sk")) }.getOrDefault(StoryStillKey.ENV_ACT1_FRONT),
            narration = j.optString("n", ""),
            dialogueLines = (0 until dlArr.length()).mapNotNull { dlArr.optJSONObject(it)?.let(::decodeSpeakerLine) },
            wingmanActions = (0 until waArr.length()).mapNotNull { waArr.optJSONObject(it)?.let(::decodeWingmanCallout) },
            choices = (0 until chArr.length()).mapNotNull { chArr.optJSONObject(it)?.let(::decodeStoryChoice) },
            sourceBadge = j.optString("sb", "TACTICAL LOG"),
            cameraAngle = runCatching { CameraAngle.valueOf(j.optString("ca")) }.getOrDefault(CameraAngle.WIDE_APPROACH),
            withWingmanCallsign = j.optString("ww", "").ifBlank { null },
            commsMode = runCatching { CommsChannelMode.valueOf(j.optString("cm")) }.getOrDefault(CommsChannelMode.VID_FEED),
            patchedInIds = j.optJSONArray("pi").toStringList().toSet(),
            privateWithIds = j.optJSONArray("pw").toStringList().toSet()
        )
    }

    private fun encodeSortieStoryState(s: SortieStoryState): JSONObject = JSONObject().apply {
        put("bi", s.beatIndex)
        put("tb", s.totalBeats)
        put("cb", encodeStoryBeat(s.currentBeat))
        put("h", s.hull)
        put("mh", s.maxHull)
        put("ht", s.heat)
        put("hc", s.heatCap)
        put("am", s.ammo)
        put("ma", s.maxAmmo)
        put("ep", s.enemyProgress)
        put("ed", s.enemiesDown)
        put("di", s.dronesIntercepted)
        put("mt", JSONArray(s.methodTags))
        put("ub", JSONArray(s.usedBeatIdsThisDrop.toList()))
        put("pf", JSONArray(s.pendingStoryFlags.toList()))
        put("au", s.isAuthoredScript)
        put("bs", JSONArray().apply {
            s.bossSubsystems.forEach { b ->
                put(JSONObject().apply {
                    put("c", b.code)
                    put("n", b.name)
                    put("i", b.intact)
                    put("h", b.hint)
                })
            }
        })
        put("cd", JSONObject().apply { s.pendingCompanionDeltas.forEach { (k, v) -> put(k, v) } })
        put("td", s.trustDeltaAcc)
        put("sd", s.suspicionDeltaAcc)
        put("pd", s.pilotScoreDeltaAcc)
        put("df", JSONArray(s.defiantCallsigns))
        put("rt", JSONArray(s.retreatedCallsigns))
        put("cr", s.crisisEscalationTriggered)
        s.lastResolutionLine?.let { put("lr", it) }
        s.lastResolutionSpeaker?.let { put("ls", encodeSpeakerLine(it)) }
        put("fn", s.finished)
        put("vc", s.victory)
        put("ej", s.playerEjected)
        put("ka", s.playerKia)
        s.clueDiscovered?.let { c ->
            put("cl", JSONObject().apply {
                put("id", c.id)
                put("t", c.title)
                put("s", c.summary)
                put("a", c.actDiscovered)
            })
        }
        put("rr", JSONArray().apply { s.recentReactions.forEach { put(encodeReaction(it)) } })
        s.hackAlertLine?.let { put("ha", encodeSpeakerLine(it)) }
        s.wingmanChangedNotice?.let { put("wn", it) }
        put("sqk", JSONObject().apply {
            s.recentSquadActionKeys.forEach { (k, v) -> put(k, JSONArray(v)) }
        })
        s.lastChoiceId?.let { put("lci", it) }
        s.lastChoiceBadge?.let { put("lcb", it) }
        put("lcm", JSONArray(s.lastChoiceMethods))
        put("lch", s.lastChoiceHeatDelta)
    }

    private fun decodeSortieStoryState(j: JSONObject, contract: com.example.domain.Contract): SortieStoryState {
        val bsArr = j.optJSONArray("bs") ?: JSONArray()
        val subs = (0 until bsArr.length()).mapNotNull { i ->
            val o = bsArr.optJSONObject(i) ?: return@mapNotNull null
            BossSubsystemState(
                code = o.optString("c", ""),
                name = o.optString("n", ""),
                intact = o.optBoolean("i", true),
                hint = o.optString("h", "")
            )
        }
        val cdObj = j.optJSONObject("cd")
        val compDeltas = mutableMapOf<String, Int>()
        cdObj?.keys()?.forEach { k -> compDeltas[k] = cdObj.optInt(k, 0) }
        val sqkObj = j.optJSONObject("sqk")
        val squadKeys = mutableMapOf<String, List<String>>()
        sqkObj?.keys()?.forEach { k -> squadKeys[k] = sqkObj.optJSONArray(k).toStringList() }
        val rrArr = j.optJSONArray("rr") ?: JSONArray()
        val reactions = (0 until rrArr.length()).mapNotNull { rrArr.optJSONObject(it)?.let(::decodeReaction) }
        val clueObj = j.optJSONObject("cl")
        val clue = clueObj?.let {
            ClueRecord(it.optString("id", ""), it.optString("t", ""), it.optString("s", ""), it.optInt("a", 1))
        }
        return SortieStoryState(
            contract = contract,
            beatIndex = j.optInt("bi", 0),
            totalBeats = j.optInt("tb", 1),
            currentBeat = decodeStoryBeat(j.getJSONObject("cb")),
            hull = j.optInt("h", 100),
            maxHull = j.optInt("mh", 100),
            heat = j.optInt("ht", 0),
            heatCap = j.optInt("hc", 100),
            ammo = j.optInt("am", 10),
            maxAmmo = j.optInt("ma", 10),
            enemyProgress = j.optInt("ep", 0),
            enemiesDown = j.optInt("ed", 0),
            dronesIntercepted = j.optInt("di", 0),
            methodTags = j.optJSONArray("mt").toStringList(),
            usedBeatIdsThisDrop = j.optJSONArray("ub").toStringList().toSet(),
            pendingStoryFlags = j.optJSONArray("pf").toStringList().toSet(),
            isAuthoredScript = j.optBoolean("au", false),
            bossSubsystems = subs,
            pendingCompanionDeltas = compDeltas,
            trustDeltaAcc = j.optInt("td", 0),
            suspicionDeltaAcc = j.optInt("sd", 0),
            pilotScoreDeltaAcc = j.optInt("pd", 0),
            defiantCallsigns = j.optJSONArray("df").toStringList(),
            retreatedCallsigns = j.optJSONArray("rt").toStringList(),
            crisisEscalationTriggered = j.optBoolean("cr", false),
            lastResolutionLine = j.optString("lr", "").ifBlank { null },
            lastResolutionSpeaker = j.optJSONObject("ls")?.let(::decodeSpeakerLine),
            finished = j.optBoolean("fn", false),
            victory = j.optBoolean("vc", false),
            playerEjected = j.optBoolean("ej", false),
            playerKia = j.optBoolean("ka", false),
            clueDiscovered = clue,
            actionFlash = 0,
            isAiEnriching = false,
            recentReactions = reactions,
            hackAlertLine = j.optJSONObject("ha")?.let(::decodeSpeakerLine),
            wingmanChangedNotice = j.optString("wn", "").ifBlank { null },
            recentSquadActionKeys = squadKeys,
            lastChoiceId = j.optString("lci", "").ifBlank { null },
            lastChoiceBadge = j.optString("lcb", "").ifBlank { null },
            lastChoiceMethods = j.optJSONArray("lcm").toStringList(),
            lastChoiceHeatDelta = j.optInt("lch", 0)
        )
    }

    private fun encodeWarRoomDebrief(w: WarRoomDebriefState): JSONObject = JSONObject().apply {
        put("ol", w.outcomeLabel)
        put("vc", w.victory)
        put("ej", w.playerEjected)
        put("ka", w.playerKia)
        put("mt", JSONArray(w.methodTags))
        put("ch", w.companyReactionHeadline)
        put("cb", w.companyReactionBody)
        put("cd", w.companyDelta)
        put("inv", JSONArray().apply {
            w.invoiceLines.forEach { ln ->
                put(JSONObject().apply {
                    put("l", ln.label)
                    put("a", ln.amount)
                    put("ac", ln.isAccent)
                })
            }
        })
        put("nc", w.netCredits)
        put("dc", w.debtChange)
        put("ps", w.pilotScoreDelta)
        put("td", w.trustDelta)
        put("sd", w.suspicionDelta)
        put("cmd", JSONObject().apply { w.companionDeltas.forEach { (k, v) -> put(k, v) } })
        put("pf", JSONArray(w.pendingStoryFlags.toList()))
        put("tl", JSONArray().apply { w.tableDialogue.forEach { put(encodeSpeakerLine(it)) } })
        put("cc", JSONArray().apply { w.closingChoices.forEach { put(encodeStoryChoice(it)) } })
        w.closingReply?.let { put("cr", encodeSpeakerLine(it)) }
        put("cs", w.closingSubmitted)
        w.clueDiscovered?.let { c ->
            put("cl", JSONObject().apply {
                put("id", c.id)
                put("t", c.title)
                put("s", c.summary)
                put("a", c.actDiscovered)
            })
        }
        put("ed", w.enemiesDown)
        put("di", w.dronesIntercepted)
        put("ce", w.crisisEscalationTriggered)
        put("df", JSONArray(w.defiantCallsigns))
        put("rt", JSONArray(w.retreatedCallsigns))
        put("sb", w.sourceBadge)
        put("rr", JSONArray().apply { w.recentReactions.forEach { put(encodeReaction(it)) } })
        w.wingmanId?.let { put("wi", it) }
        put("ta", JSONArray(w.tableAttendeeIds.toList()))
        w.hackAlertLine?.let { put("ha", encodeSpeakerLine(it)) }
    }

    private fun decodeWarRoomDebrief(j: JSONObject, contract: com.example.domain.Contract): WarRoomDebriefState {
        val invArr = j.optJSONArray("inv") ?: JSONArray()
        val invoices = (0 until invArr.length()).mapNotNull { i ->
            val o = invArr.optJSONObject(i) ?: return@mapNotNull null
            InvoiceLine(o.optString("l", ""), o.optInt("a", 0), o.optBoolean("ac", false))
        }
        val cmdObj = j.optJSONObject("cmd")
        val compDeltas = mutableMapOf<String, Int>()
        cmdObj?.keys()?.forEach { k -> compDeltas[k] = cmdObj.optInt(k, 0) }
        val tlArr = j.optJSONArray("tl") ?: JSONArray()
        val ccArr = j.optJSONArray("cc") ?: JSONArray()
        val rrArr = j.optJSONArray("rr") ?: JSONArray()
        val clueObj = j.optJSONObject("cl")
        val clue = clueObj?.let {
            ClueRecord(it.optString("id", ""), it.optString("t", ""), it.optString("s", ""), it.optInt("a", 1))
        }
        return WarRoomDebriefState(
            contract = contract,
            outcomeLabel = j.optString("ol", "VICTORY"),
            victory = j.optBoolean("vc", true),
            playerEjected = j.optBoolean("ej", false),
            playerKia = j.optBoolean("ka", false),
            methodTags = j.optJSONArray("mt").toStringList(),
            companyReactionHeadline = j.optString("ch", ""),
            companyReactionBody = j.optString("cb", ""),
            companyDelta = j.optInt("cd", 0),
            invoiceLines = invoices,
            netCredits = j.optInt("nc", 0),
            debtChange = j.optInt("dc", 0),
            pilotScoreDelta = j.optInt("ps", 0),
            trustDelta = j.optInt("td", 0),
            suspicionDelta = j.optInt("sd", 0),
            companionDeltas = compDeltas,
            pendingStoryFlags = j.optJSONArray("pf").toStringList().toSet(),
            tableDialogue = (0 until tlArr.length()).mapNotNull { tlArr.optJSONObject(it)?.let(::decodeSpeakerLine) },
            closingChoices = (0 until ccArr.length()).mapNotNull { ccArr.optJSONObject(it)?.let(::decodeStoryChoice) },
            closingReply = j.optJSONObject("cr")?.let(::decodeSpeakerLine),
            closingSubmitted = j.optBoolean("cs", false),
            clueDiscovered = clue,
            enemiesDown = j.optInt("ed", 0),
            dronesIntercepted = j.optInt("di", 0),
            crisisEscalationTriggered = j.optBoolean("ce", false),
            defiantCallsigns = j.optJSONArray("df").toStringList(),
            retreatedCallsigns = j.optJSONArray("rt").toStringList(),
            sourceBadge = j.optString("sb", "WAR ROOM LOG"),
            isAiEnriching = false,
            recentReactions = (0 until rrArr.length()).mapNotNull { rrArr.optJSONObject(it)?.let(::decodeReaction) },
            wingmanId = j.optString("wi", "").ifBlank { null },
            tableAttendeeIds = j.optJSONArray("ta").toStringList().toSet(),
            hackAlertLine = j.optJSONObject("ha")?.let(::decodeSpeakerLine)
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).map { getString(it) }
    }
}

object ReplayJson {
    fun encode(r: MissionReplay): String = JSONObject().apply {
        put("id", r.id)
        put("contractId", r.contractId)
        put("contractTitle", r.contractTitle)
        put("sector", r.sector)
        put("ts", r.timestampMs)
        put("outcome", r.outcomeLabel)
        put("duration", r.durationSec.toDouble())
        put("callsign", r.playerCallsign)
        put("ticks", JSONArray().apply {
            r.ticks.forEach { t ->
                put(JSONObject().apply {
                    put("t", t.timeSec.toDouble())
                    put("turn", t.turnNumber)
                    put("u", JSONArray().apply {
                        t.units.forEach { u ->
                            put(JSONObject().apply {
                                put("id", u.id)
                                put("cs", u.callsign)
                                put("tm", u.team.name)
                                put("cl", u.mechClass.name)
                                put("pl", u.isPlayerControlled)
                                put("x", u.pos.x.toDouble())
                                put("y", u.pos.y.toDouble())
                                put("fa", u.facingAngle.toDouble())
                                put("h", u.hull)
                                put("mh", u.maxHull)
                                put("ht", u.heat.toDouble())
                                put("d", u.destroyed)
                                put("ej", u.ejected)
                                put("po", u.pulledOutByVoss)
                                put("b", u.isBoss)
                                put("pt", u.paintHex)
                                put("tr", u.trimHex)
                                put("mf", u.muzzleFlash.toDouble())
                                put("hf", u.hitFlash.toDouble())
                                put("lr", u.lastRollLabel)
                                if (u.subsystems.isNotEmpty()) {
                                    put("ss", JSONArray().apply {
                                        u.subsystems.forEach { s ->
                                            put(JSONObject().apply {
                                                put("id", s.id)
                                                put("nm", s.name)
                                                put("cd", s.code)
                                                put("ox", s.offset.x.toDouble())
                                                put("oy", s.offset.y.toDouble())
                                                put("hp", s.hp)
                                                put("mhp", s.maxHp)
                                                put("ds", s.destroyed)
                                                put("eh", s.effectHint)
                                            })
                                        }
                                    })
                                }
                            })
                        }
                    })
                    put("b", JSONArray().apply {
                        t.buildings.forEach { b ->
                            put(JSONObject().apply {
                                put("id", b.id)
                                put("lb", b.label)
                                put("x", b.x.toDouble())
                                put("y", b.y.toDouble())
                                put("w", b.w.toDouble())
                                put("h", b.h.toDouble())
                                put("hp", b.hp)
                                put("mhp", b.maxHp)
                                put("k", b.kind.name)
                                put("in", b.infantryAlive)
                                put("hn", b.hasInfantryNest)
                                put("c", b.collapsed)
                            })
                        }
                    })
                    put("dr", JSONArray().apply {
                        t.drones.forEach { d ->
                            put(JSONObject().apply {
                                put("id", d.id)
                                put("pb", d.parentBuildingId)
                                put("ax", d.anchorPos.x.toDouble())
                                put("ay", d.anchorPos.y.toDouble())
                                put("x", d.pos.x.toDouble())
                                put("y", d.pos.y.toDouble())
                                put("tu", d.targetUnitId)
                                put("a", d.alive)
                                put("pd", d.interceptedByPd)
                            })
                        }
                    })
                    put("pr", JSONArray().apply {
                        t.projectiles.forEach { p ->
                            put(JSONObject().apply {
                                put("id", p.id)
                                put("fx", p.from.x.toDouble())
                                put("fy", p.from.y.toDouble())
                                put("tx", p.to.x.toDouble())
                                put("ty", p.to.y.toDouble())
                                put("pg", p.progress.toDouble())
                                put("k", p.kind.name)
                                put("tm", p.team.name)
                                put("cl", p.colorHex)
                            })
                        }
                    })
                    put("tz", JSONArray().apply {
                        t.telegraphedZones.forEach { z ->
                            put(JSONObject().apply {
                                put("id", z.id)
                                put("lb", z.label)
                                put("x", z.center.x.toDouble())
                                put("y", z.center.y.toDouble())
                                put("r", z.radius.toDouble())
                            })
                        }
                    })
                    t.subtitle?.let { s ->
                        put("sub", JSONObject().apply {
                            put("sp", s.speaker)
                            put("tx", s.text)
                            put("cl", s.accentHex)
                            put("ts", s.timeSec.toDouble())
                        })
                    }
                })
            }
        })
    }.toString()

    fun decode(raw: String): MissionReplay {
        val j = JSONObject(raw)
        val tArr = j.optJSONArray("ticks") ?: JSONArray()
        val ticks = (0 until tArr.length()).map { i ->
            val t = tArr.getJSONObject(i)
            val uArr = t.optJSONArray("u") ?: JSONArray()
            val units = (0 until uArr.length()).map { ui ->
                val u = uArr.getJSONObject(ui)
                val ssArr = u.optJSONArray("ss") ?: JSONArray()
                val subs = (0 until ssArr.length()).map { si ->
                    val s = ssArr.getJSONObject(si)
                    BossSubsystem(
                        id = s.getString("id"),
                        name = s.getString("nm"),
                        code = s.optString("cd"),
                        offset = Vec2(s.getDouble("ox").toFloat(), s.getDouble("oy").toFloat()),
                        hp = s.getInt("hp"),
                        maxHp = s.getInt("mhp"),
                        destroyed = s.optBoolean("ds"),
                        effectHint = s.optString("eh")
                    )
                }
                CombatUnit(
                    id = u.getString("id"),
                    callsign = u.getString("cs"),
                    team = UnitTeam.valueOf(u.getString("tm")),
                    mechClass = MechClass.valueOf(u.getString("cl")),
                    isPlayerControlled = u.optBoolean("pl"),
                    pos = Vec2(u.getDouble("x").toFloat(), u.getDouble("y").toFloat()),
                    facingAngle = u.getDouble("fa").toFloat(),
                    hull = u.getInt("h"),
                    maxHull = u.getInt("mh"),
                    armor = 50,
                    heat = u.optDouble("ht", 0.0).toFloat(),
                    destroyed = u.optBoolean("d"),
                    ejected = u.optBoolean("ej"),
                    pulledOutByVoss = u.optBoolean("po"),
                    isBoss = u.optBoolean("b"),
                    paintHex = u.optLong("pt", 0xFF4A533E),
                    trimHex = u.optLong("tr", 0xFFD69A3A),
                    muzzleFlash = u.optDouble("mf", 0.0).toFloat(),
                    hitFlash = u.optDouble("hf", 0.0).toFloat(),
                    lastRollLabel = u.optString("lr", ""),
                    subsystems = subs
                )
            }
            val bArr = t.optJSONArray("b") ?: JSONArray()
            val buildings = (0 until bArr.length()).map { bi ->
                val b = bArr.getJSONObject(bi)
                Building(
                    id = b.getString("id"),
                    label = b.optString("lb"),
                    x = b.getDouble("x").toFloat(),
                    y = b.getDouble("y").toFloat(),
                    w = b.getDouble("w").toFloat(),
                    h = b.getDouble("h").toFloat(),
                    hp = b.getInt("hp"),
                    maxHp = b.getInt("mhp"),
                    kind = BuildingKind.valueOf(b.getString("k")),
                    hasInfantryNest = b.optBoolean("hn"),
                    infantryAlive = b.optBoolean("in"),
                    collapsed = b.optBoolean("c")
                )
            }
            val dArr = t.optJSONArray("dr") ?: JSONArray()
            val drones = (0 until dArr.length()).map { di ->
                val d = dArr.getJSONObject(di)
                FiberDrone(
                    id = d.getString("id"),
                    parentBuildingId = d.getString("pb"),
                    anchorPos = Vec2(d.getDouble("ax").toFloat(), d.getDouble("ay").toFloat()),
                    pos = Vec2(d.getDouble("x").toFloat(), d.getDouble("y").toFloat()),
                    targetUnitId = d.getString("tu"),
                    alive = d.optBoolean("a", true),
                    interceptedByPd = d.optBoolean("pd", false)
                )
            }
            val pArr = t.optJSONArray("pr") ?: JSONArray()
            val projectiles = (0 until pArr.length()).map { pi ->
                val p = pArr.getJSONObject(pi)
                Projectile(
                    id = p.getString("id"),
                    from = Vec2(p.getDouble("fx").toFloat(), p.getDouble("fy").toFloat()),
                    to = Vec2(p.getDouble("tx").toFloat(), p.getDouble("ty").toFloat()),
                    progress = p.getDouble("pg").toFloat(),
                    kind = ProjectileKind.valueOf(p.getString("k")),
                    team = UnitTeam.valueOf(p.getString("tm")),
                    colorHex = p.optLong("cl", 0xFFD69A3A)
                )
            }
            val tzArr = t.optJSONArray("tz") ?: JSONArray()
            val zones = (0 until tzArr.length()).map { zi ->
                val z = tzArr.getJSONObject(zi)
                TelegraphedZone(
                    id = z.getString("id"),
                    label = z.optString("lb"),
                    center = Vec2(z.getDouble("x").toFloat(), z.getDouble("y").toFloat()),
                    radius = z.getDouble("r").toFloat()
                )
            }
            val subObj = t.optJSONObject("sub")
            val sub = subObj?.let {
                RadioSubtitle(
                    speaker = it.getString("sp"),
                    text = it.getString("tx"),
                    accentHex = it.optLong("cl", 0xFFD69A3A),
                    timeSec = it.optDouble("ts", 0.0).toFloat()
                )
            }
            ReplayTick(
                timeSec = t.getDouble("t").toFloat(),
                turnNumber = t.optInt("turn", 1),
                units = units,
                buildings = buildings,
                drones = drones,
                projectiles = projectiles,
                telegraphedZones = zones,
                subtitle = sub
            )
        }
        return MissionReplay(
            id = j.getString("id"),
            contractId = j.getString("contractId"),
            contractTitle = j.getString("contractTitle"),
            sector = j.optString("sector"),
            timestampMs = j.optLong("ts"),
            outcomeLabel = j.optString("outcome", "COMPLETE"),
            durationSec = j.optDouble("duration", 0.0).toFloat(),
            playerCallsign = j.optString("callsign", "GRIM"),
            ticks = ticks
        )
    }
}
