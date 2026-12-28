package com.example.domain

enum class ShopPartCategory(val shortLabel: String, val displayLabel: String) {
    LEGS("LEGS", "Legs & Mobility"),
    COCKPIT("COCKPIT", "Cockpit Cage"),
    GENERATOR("GEN", "Generator"),
    HEAD("HEAD", "Head & Optics"),
    ARMS("ARMS", "Arms & Mounts"),
    SHOULDER("SHLDR", "Shoulder Weapons"),
    HANDHELD("HAND", "Handheld Weapons"),
    ORDNANCE("ORD", "Heavy Ordnance")
}

data class ShopPart(
    val id: String,
    val name: String,
    val category: ShopPartCategory,
    val sponsorCompany: CompanyClient,
    val basePrice: Int,
    val defaultMaxStock: Int,
    val weightTons: Float,
    val hullBonus: Int = 0,
    val armorBonus: Int = 0,
    val speedBonus: Float = 0f,
    val heatCapBonus: Int = 0,
    val coolingBonus: Int = 0,
    val pdBonus: Int = 0,
    val weightLimitBonus: Float = 0f,
    val sensorRating: Int = 0, // Helps partially decrypt masked trade tape entries
    val weaponDamage: Int = 0,
    val weaponHeat: Int = 0,
    val tag: String,
    val description: String,
    val preferredPersonalities: Set<CompanionPersonality> = emptySet(),
    val isSensitive: Boolean = false // High-tier or illicit gear triggers NPC encryption more often
)

data class MarketListing(
    val partId: String,
    val stockQty: Int,
    val maxStock: Int,
    val currentPrice: Int,
    val previousPrice: Int,
    val demandIndex: Float = 1.0f, // >1 drives price up
    val supplyIndex: Float = 1.0f, // >1 drives price down
    val lastActivitySummary: String = "Listing open"
) {
    val trendPct: Int
        get() = if (previousPrice <= 0) 0 else (((currentPrice - previousPrice).toFloat() / previousPrice) * 100f).toInt()
}

data class PilotMarketAccount(
    val pilotId: String,
    val callsign: String,
    val fullName: String,
    val isRival: Boolean,
    val personalityLabel: String,
    val walletCredits: Int,
    val ownedPartIds: List<String>,
    val encryptionTendency: Float, // 0..1 chance to encrypt high-value trades
    val lastTradeNote: String = "Quiet on the exchange"
)

data class TradeTapeEntry(
    val id: String,
    val cycleNumber: Int,
    val timestampLabel: String,
    val isBuy: Boolean,
    val actorId: String,
    val actorDisplay: String,
    val isActorEncrypted: Boolean,
    val partId: String,
    val partDisplay: String,
    val category: ShopPartCategory,
    val isPartEncrypted: Boolean,
    val price: Int,
    val isPriceEncrypted: Boolean,
    val cipherCode: String,
    val decryptionHint: String? = null,
    val accentHex: Long = 0xFFD69A3A
)

data class MarketBulletin(
    val headline: String,
    val summary: String,
    val boostedCategories: Set<ShopPartCategory> = emptySet(),
    val discountedCategories: Set<ShopPartCategory> = emptySet(),
    val priceShiftPct: Int = 0
)

data class ShopEconomyState(
    val cycleNumber: Int = 1,
    val activeBulletin: MarketBulletin = MarketBulletin(
        headline = "OPEN RIM EXCHANGE",
        summary = "Salvage caravans arrived on schedule. Stock prices reflect real pilot orders."
    ),
    val listings: Map<String, MarketListing> = emptyMap(),
    val pilotAccounts: Map<String, PilotMarketAccount> = emptyMap(),
    val tradeTape: List<TradeTapeEntry> = emptyList(),
    val playerInventory: Map<String, Int> = emptyMap(),
    val encryptPlayerTrades: Boolean = false
)
