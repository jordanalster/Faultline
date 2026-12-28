package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CampaignLedger
import com.example.domain.CatalogData
import com.example.domain.LoadoutConfig
import com.example.domain.MarketListing
import com.example.domain.PilotMarketAccount
import com.example.domain.ShopCatalog
import com.example.domain.ShopEconomyState
import com.example.domain.ShopPart
import com.example.domain.ShopPartCategory
import com.example.domain.TradeTapeEntry
import com.example.simulation.ShopEconomyEngine
import com.example.ui.components.BunkerImage
import com.example.ui.components.BunkerPanel
import com.example.ui.components.StencilBadge
import com.example.ui.components.pilotPortraitRes
import com.example.ui.theme.AmberTelemetry
import com.example.ui.theme.AmberTint
import com.example.ui.theme.HazardRed
import com.example.ui.theme.OliveDrab
import com.example.ui.theme.OliveDrabDeep
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.PhosphorTint
import com.example.ui.theme.RustedSteel
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.StencilCream
import com.example.ui.theme.StencilMuted
import com.example.ui.theme.VoidCoal

private enum class ShopSubTab(val label: String) {
    MARKET("MARKET"),
    SELL("SELL"),
    TAPE("TAPE"),
    WALLETS("WALLETS")
}

private enum class MarketSort(val label: String) {
    DEFAULT("SORT: STD"),
    PRICE_ASC("PRICE ▲"),
    PRICE_DESC("PRICE ▼")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopScreen(
    ledger: CampaignLedger,
    economy: ShopEconomyState,
    onBuyPart: (String) -> Unit,
    onSellPart: (String) -> Unit,
    onEquipPart: (String) -> Unit,
    onToggleEncrypt: () -> Unit,
    onAdvanceCycle: () -> Unit
) {
    var subTab by remember { mutableStateOf(ShopSubTab.MARKET) }
    var selectedCategory by remember { mutableStateOf<ShopPartCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var inStockOnly by remember { mutableStateOf(false) }
    var affordableOnly by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(MarketSort.DEFAULT) }

    val activeLoadout = ledger.loadoutsByClass[ledger.activeMechClass]
        ?: CatalogData.STARTER_LOADOUTS.getValue(ledger.activeMechClass)
    val sensorLevel = remember(ledger.activeMechClass, ledger.loadoutsByClass, ledger.origin) {
        ShopEconomyEngine.playerSensorLevel(ledger)
    }
    val ownedPartsCount = remember(economy.playerInventory) {
        economy.playerInventory.values.sum()
    }
    val cipherFee = if (economy.encryptPlayerTrades) ShopEconomyEngine.PLAYER_ENCRYPT_FEE else 0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live Market Bulletin + Next Cycle + Encryption Toggle
        BunkerPanel(
            title = "BAY 04 EXCHANGE // ${economy.activeBulletin.headline}",
            accentColor = AmberTelemetry,
            rightTag = "CYCLE ${economy.cycleNumber.toString().padStart(2, '0')}"
        ) {
            Text(
                economy.activeBulletin.summary,
                style = MaterialTheme.typography.bodySmall,
                color = StencilCream
            )
            if (economy.activeBulletin.boostedCategories.isNotEmpty() || economy.activeBulletin.discountedCategories.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    economy.activeBulletin.boostedCategories.forEach { cat ->
                        StencilBadge(
                            text = "▲ ${cat.shortLabel} +${economy.activeBulletin.priceShiftPct}%",
                            color = HazardRed,
                            backgroundColor = Color(0xFF2B1714)
                        )
                    }
                    economy.activeBulletin.discountedCategories.forEach { cat ->
                        StencilBadge(
                            text = "▼ ${cat.shortLabel} -${economy.activeBulletin.priceShiftPct}%",
                            color = PhosphorGreen,
                            backgroundColor = PhosphorTint
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onToggleEncrypt() }
                        .testTag("shop_encrypt_toggle"),
                    color = if (economy.encryptPlayerTrades) AmberTint else VoidCoal,
                    border = BorderStroke(
                        1.dp,
                        if (economy.encryptPlayerTrades) AmberTelemetry else SteelBorder
                    ),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (economy.encryptPlayerTrades) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = "Toggle trade encryption",
                            tint = if (economy.encryptPlayerTrades) AmberTelemetry else StencilMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (economy.encryptPlayerTrades) "CIPHER ON" else "OPEN WIRE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (economy.encryptPlayerTrades) AmberTelemetry else StencilCream,
                                maxLines = 1
                            )
                            Text(
                                if (economy.encryptPlayerTrades) "+${CatalogData.formatCredits(ShopEconomyEngine.PLAYER_ENCRYPT_FEE)} mask fee" else "Tap to mask orders",
                                style = MaterialTheme.typography.labelSmall,
                                color = StencilMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Button(
                    onClick = onAdvanceCycle,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("shop_next_cycle_button"),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OliveDrab,
                        contentColor = AmberTelemetry
                    ),
                    border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("NEXT CYCLE", style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "OPTICS LVL $sensorLevel ${if (sensorLevel >= 3) "· CIPHER HINTS ACTIVE" else "· UPGRADE HEAD TO DECRYPT"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (sensorLevel >= 3) PhosphorGreen else StencilMuted
                )
                Text(
                    "RIG: ${ledger.activeMechClass.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberTelemetry
                )
            }
        }

        // Sub-Tab Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ShopSubTab.entries.forEach { st ->
                val active = st == subTab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { subTab = st }
                        .testTag("shop_subtab_${st.name.lowercase()}"),
                    color = if (active) AmberTelemetry else VoidCoal,
                    border = BorderStroke(1.dp, if (active) AmberTelemetry else SteelBorder),
                    shape = RoundedCornerShape(3.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (st) {
                                ShopSubTab.TAPE -> "${st.label} (${economy.tradeTape.size})"
                                ShopSubTab.SELL -> "${st.label} ($ownedPartsCount)"
                                else -> st.label
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) VoidCoal else StencilCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (subTab) {
            ShopSubTab.MARKET -> {
                // Search & Quick Filter Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = { Text("Search parts, brand, tag...", style = MaterialTheme.typography.bodySmall, color = StencilMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search parts", tint = AmberTelemetry, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = StencilMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = StencilCream),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberTelemetry,
                        unfocusedBorderColor = SteelBorder,
                        focusedContainerColor = VoidCoal,
                        unfocusedContainerColor = VoidCoal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryFilterChip(
                        label = "ALL (${ShopCatalog.PARTS.size})",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    ShopPartCategory.entries.forEach { cat ->
                        CategoryFilterChip(
                            label = cat.shortLabel,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryFilterChip(
                        label = "IN STOCK",
                        selected = inStockOnly,
                        onClick = { inStockOnly = !inStockOnly }
                    )
                    CategoryFilterChip(
                        label = "AFFORDABLE",
                        selected = affordableOnly,
                        onClick = { affordableOnly = !affordableOnly }
                    )
                    CategoryFilterChip(
                        label = sortMode.label,
                        selected = sortMode != MarketSort.DEFAULT,
                        onClick = {
                            val nextIdx = (sortMode.ordinal + 1) % MarketSort.entries.size
                            sortMode = MarketSort.entries[nextIdx]
                        }
                    )
                    if (selectedCategory != null || searchQuery.isNotBlank() || inStockOnly || affordableOnly || sortMode != MarketSort.DEFAULT) {
                        CategoryFilterChip(
                            label = "RESET",
                            selected = false,
                            onClick = {
                                selectedCategory = null
                                searchQuery = ""
                                inStockOnly = false
                                affordableOnly = false
                                sortMode = MarketSort.DEFAULT
                            }
                        )
                    }
                }

                val q = searchQuery.trim().lowercase()
                val visibleParts = remember(selectedCategory, q, inStockOnly, affordableOnly, sortMode, economy.listings, ledger.credits, cipherFee) {
                    var list = ShopCatalog.PARTS
                    if (selectedCategory != null) list = list.filter { it.category == selectedCategory }
                    if (q.isNotEmpty()) {
                        list = list.filter {
                            it.name.lowercase().contains(q) ||
                                it.tag.lowercase().contains(q) ||
                                it.description.lowercase().contains(q) ||
                                it.sponsorCompany.shortCode.lowercase().contains(q) ||
                                it.category.shortLabel.lowercase().contains(q)
                        }
                    }
                    if (inStockOnly) list = list.filter { (economy.listings[it.id]?.stockQty ?: 0) > 0 }
                    if (affordableOnly) list = list.filter {
                        val buy = ShopEconomyEngine.playerBuyQuote(economy, ledger, it) + cipherFee
                        ledger.credits >= buy
                    }
                    when (sortMode) {
                        MarketSort.DEFAULT -> list
                        MarketSort.PRICE_ASC -> list.sortedBy { ShopEconomyEngine.playerBuyQuote(economy, ledger, it) }
                        MarketSort.PRICE_DESC -> list.sortedByDescending { ShopEconomyEngine.playerBuyQuote(economy, ledger, it) }
                    }
                }

                Text(
                    "SHOWING ${visibleParts.size} OF ${ShopCatalog.PARTS.size} PARTS · COMPARING VS ACTIVE ${ledger.activeMechClass.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StencilMuted
                )

                if (visibleParts.isEmpty()) {
                    BunkerPanel(title = "NO MATCHING LISTINGS", rightTag = "FILTER") {
                        Text(
                            "No exchange parts match your current filters. Clear search or toggle off filters above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StencilMuted
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        visibleParts.forEach { part ->
                            val listing = economy.listings[part.id] ?: MarketListing(
                                partId = part.id,
                                stockQty = 0,
                                maxStock = part.defaultMaxStock,
                                currentPrice = part.basePrice,
                                previousPrice = part.basePrice
                            )
                            val buyQuote = ShopEconomyEngine.playerBuyQuote(economy, ledger, part)
                            val sellQuote = ShopEconomyEngine.playerSellQuote(economy, ledger, part)
                            val ownedCount = economy.playerInventory[part.id] ?: 0
                            val isEquipped = isPartEquipped(activeLoadout, part)
                            val equippedInSlot = equippedPartFor(activeLoadout, part.category)
                            MarketPartCard(
                                part = part,
                                equippedPart = equippedInSlot,
                                listing = listing,
                                buyQuote = buyQuote,
                                sellQuote = sellQuote,
                                totalBuyCost = buyQuote + cipherFee,
                                canAfford = ledger.credits >= (buyQuote + cipherFee),
                                ownedCount = ownedCount,
                                isEquipped = isEquipped,
                                sellTabMode = false,
                                onBuy = { onBuyPart(part.id) },
                                onSell = { onSellPart(part.id) },
                                onEquip = { onEquipPart(part.id) }
                            )
                        }
                    }
                }
            }

            ShopSubTab.SELL -> {
                val ownedParts = remember(economy.playerInventory, selectedCategory) {
                    ShopCatalog.PARTS.filter { p ->
                        val qty = economy.playerInventory[p.id] ?: 0
                        qty > 0 && (selectedCategory == null || p.category == selectedCategory)
                    }
                }
                val totalResale = remember(economy.playerInventory, economy.listings) {
                    ShopCatalog.PARTS.sumOf { p ->
                        val qty = economy.playerInventory[p.id] ?: 0
                        if (qty > 0) qty * ShopEconomyEngine.playerSellQuote(economy, ledger, p) else 0
                    }
                }
                BunkerPanel(
                    title = "LIQUIDATE YOUR INVENTORY",
                    accentColor = PhosphorGreen,
                    rightTag = "EST. ${CatalogData.formatCredits(totalResale)}"
                ) {
                    Text(
                        "Sell surplus hardware back to Bay 04 at current market rates. Prices shift with cycle demand and crew activity.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StencilMuted
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryFilterChip(
                        label = "ALL OWNED ($ownedPartsCount)",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    ShopPartCategory.entries.forEach { cat ->
                        CategoryFilterChip(
                            label = cat.shortLabel,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
                if (ownedParts.isEmpty()) {
                    BunkerPanel(title = "CARGO BAY EMPTY", rightTag = "0 ITEMS") {
                        Text(
                            "No owned parts match this filter. Buy gear in the MARKET tab or clear the category filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StencilMuted
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ownedParts.forEach { part ->
                            val listing = economy.listings[part.id] ?: MarketListing(
                                partId = part.id,
                                stockQty = 0,
                                maxStock = part.defaultMaxStock,
                                currentPrice = part.basePrice,
                                previousPrice = part.basePrice
                            )
                            val buyQuote = ShopEconomyEngine.playerBuyQuote(economy, ledger, part)
                            val sellQuote = ShopEconomyEngine.playerSellQuote(economy, ledger, part)
                            val ownedCount = economy.playerInventory[part.id] ?: 0
                            val isEquipped = isPartEquipped(activeLoadout, part)
                            val equippedInSlot = equippedPartFor(activeLoadout, part.category)
                            MarketPartCard(
                                part = part,
                                equippedPart = equippedInSlot,
                                listing = listing,
                                buyQuote = buyQuote,
                                sellQuote = sellQuote,
                                totalBuyCost = buyQuote + cipherFee,
                                canAfford = ledger.credits >= (buyQuote + cipherFee),
                                ownedCount = ownedCount,
                                isEquipped = isEquipped,
                                sellTabMode = true,
                                onBuy = { onBuyPart(part.id) },
                                onSell = { onSellPart(part.id) },
                                onEquip = { onEquipPart(part.id) }
                            )
                        }
                    }
                }
            }

            ShopSubTab.TAPE -> {
                BunkerPanel(
                    title = "LIVE EXCHANGE TAPE",
                    accentColor = if (sensorLevel >= 3) PhosphorGreen else AmberTelemetry,
                    rightTag = "${economy.tradeTape.size} ORDERS"
                ) {
                    Text(
                        "Every purchase and sale by your crew and rival aces hits the wire. Secretive pilots mask callsigns, crates, and prices—upgrade HEAD optics to pull relay hints.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StencilMuted
                    )
                    Spacer(Modifier.height(8.dp))
                    if (economy.tradeTape.isEmpty()) {
                        Text(
                            "No trades logged this cycle yet. Hit NEXT CYCLE to advance salvage deliveries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = StencilMuted
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            economy.tradeTape.forEach { entry ->
                                TradeTapeRow(entry = entry, sensorLevel = sensorLevel)
                            }
                        }
                    }
                }
            }

            ShopSubTab.WALLETS -> {
                BunkerPanel(
                    title = "ACTIVE EXCHANGE ACCOUNTS",
                    rightTag = "${economy.pilotAccounts.size} PILOTS"
                ) {
                    Text(
                        "Crewmates and rival aces buy and liquidate hardware using their own cash reserves based on personality and salvage payouts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StencilMuted
                    )
                    Spacer(Modifier.height(8.dp))
                    val sortedAccounts = remember(economy.pilotAccounts) {
                        economy.pilotAccounts.values.sortedWith(
                            compareBy<PilotMarketAccount> { it.isRival }.thenByDescending { it.walletCredits }
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sortedAccounts.forEach { acc ->
                            PilotWalletCard(acc = acc)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() }
            .testTag("shop_cat_${label.substringBefore(' ').lowercase()}"),
        color = if (selected) OliveDrab else VoidCoal,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) AmberTelemetry else SteelBorder),
        shape = RoundedCornerShape(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) AmberTelemetry else StencilCream,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarketPartCard(
    part: ShopPart,
    equippedPart: ShopPart?,
    listing: MarketListing,
    buyQuote: Int,
    sellQuote: Int,
    totalBuyCost: Int,
    canAfford: Boolean,
    ownedCount: Int,
    isEquipped: Boolean,
    sellTabMode: Boolean,
    onBuy: () -> Unit,
    onSell: () -> Unit,
    onEquip: () -> Unit
) {
    val trend = listing.trendPct
    val trendColor = when {
        trend > 0 -> HazardRed
        trend < 0 -> PhosphorGreen
        else -> StencilMuted
    }
    val outOfStock = listing.stockQty <= 0

    Surface(
        color = if (isEquipped) AmberTint else VoidCoal,
        border = BorderStroke(
            1.dp,
            when {
                isEquipped -> AmberTelemetry
                part.isSensitive -> RustedSteel
                else -> SteelBorder
            }
        ),
        shape = RoundedCornerShape(3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_part_${part.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StencilBadge(
                            text = part.category.shortLabel,
                            color = AmberTelemetry,
                            backgroundColor = OliveDrabDeep
                        )
                        StencilBadge(
                            text = part.sponsorCompany.shortCode,
                            color = Color(part.sponsorCompany.accentHex),
                            backgroundColor = VoidCoal
                        )
                        if (part.isSensitive) {
                            StencilBadge(
                                text = "SENSITIVE",
                                color = HazardRed,
                                backgroundColor = Color(0xFF2B1714)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        part.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isEquipped) AmberTelemetry else StencilCream
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        CatalogData.formatCredits(buyQuote),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (outOfStock) StencilMuted else PhosphorGreen
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (trend > 0) {
                            Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = trendColor, modifier = Modifier.size(13.dp))
                        } else if (trend < 0) {
                            Icon(Icons.Filled.TrendingDown, contentDescription = null, tint = trendColor, modifier = Modifier.size(13.dp))
                        }
                        Text(
                            text = when {
                                trend > 0 -> "+$trend%"
                                trend < 0 -> "$trend%"
                                else -> "FLAT"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = trendColor
                        )
                    }
                }
            }

            Text(part.description, style = MaterialTheme.typography.bodySmall, color = StencilMuted)

            // Concise stat chips
            val statTokens = buildList {
                add("${part.weightTons}T")
                if (part.hullBonus != 0) add("HP ${if (part.hullBonus > 0) "+" else ""}${part.hullBonus}")
                if (part.armorBonus != 0) add("ARM ${if (part.armorBonus > 0) "+" else ""}${part.armorBonus}")
                if (part.speedBonus != 0f) add("SPD ${if (part.speedBonus > 0) "+" else ""}${part.speedBonus.toInt()}")
                if (part.heatCapBonus != 0) add("HEAT +${part.heatCapBonus}")
                if (part.coolingBonus != 0) add("COOL +${part.coolingBonus}")
                if (part.pdBonus != 0) add("PD +${part.pdBonus}")
                if (part.weightLimitBonus != 0f) add("MAX ${if (part.weightLimitBonus > 0) "+" else ""}${part.weightLimitBonus}T")
                if (part.sensorRating > 0) add("OPT LVL ${part.sensorRating}")
                if (part.weaponDamage > 0) add("DMG ${part.weaponDamage}")
                if (part.weaponHeat > 0) add("W.HEAT ${part.weaponHeat}")
            }
            Text(
                statTokens.joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                color = AmberTelemetry.copy(alpha = 0.9f)
            )

            // Live comparison against currently equipped part in this slot
            if (isEquipped) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AmberTint, RoundedCornerShape(2.dp))
                        .border(1.dp, AmberTelemetry.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        "CURRENTLY EQUIPPED IN ${part.category.shortLabel} SLOT",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberTelemetry
                    )
                }
            } else if (equippedPart != null) {
                val deltas = buildStatDeltas(part, equippedPart)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF141813), RoundedCornerShape(2.dp))
                        .border(1.dp, SteelBorder, RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        "VS EQUIPPED: ${equippedPart.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StencilMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (deltas.isEmpty()) {
                        Text(
                            "IDENTICAL BASE STATS",
                            style = MaterialTheme.typography.labelSmall,
                            color = StencilMuted
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            deltas.forEach { (text, isUpgrade) ->
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUpgrade) PhosphorGreen else HazardRed
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StencilBadge(
                    text = if (outOfStock) "SOLD OUT" else "STOCK ${listing.stockQty}/${listing.maxStock}",
                    color = if (outOfStock) HazardRed else if (listing.stockQty == 1) AmberTelemetry else PhosphorGreen,
                    backgroundColor = if (outOfStock) Color(0xFF2B1714) else OliveDrabDeep
                )
                Text(
                    listing.lastActivitySummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                    color = StencilMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            if (ownedCount > 0) {
                Text(
                    "OWNED: $ownedCount${if (isEquipped) " · EQUIPPED ON ACTIVE FRAME" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isEquipped) AmberTelemetry else PhosphorGreen
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!sellTabMode) {
                    Button(
                        onClick = onBuy,
                        enabled = !outOfStock && canAfford,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("shop_buy_${part.id}"),
                        shape = RoundedCornerShape(3.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveDrab,
                            contentColor = PhosphorGreen
                        ),
                        border = BorderStroke(1.dp, if (!outOfStock && canAfford) PhosphorGreen else SteelBorder)
                    ) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            if (outOfStock) "OUT" else "BUY ${CatalogData.formatCredits(totalBuyCost)}",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }

                if (ownedCount > 0 && !isEquipped) {
                    Button(
                        onClick = onEquip,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("shop_equip_${part.id}"),
                        shape = RoundedCornerShape(3.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberTelemetry,
                            contentColor = VoidCoal
                        )
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("EQUIP", style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (ownedCount > 0) {
                    Button(
                        onClick = onSell,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("shop_sell_${part.id}"),
                        shape = RoundedCornerShape(3.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VoidCoal,
                            contentColor = AmberTelemetry
                        ),
                        border = BorderStroke(1.dp, AmberTelemetry.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("SELL ${CatalogData.formatCredits(sellQuote)}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun TradeTapeRow(
    entry: TradeTapeEntry,
    sensorLevel: Int
) {
    val anyEncrypted = entry.isActorEncrypted || entry.isPartEncrypted || entry.isPriceEncrypted
    val accent = Color(entry.accentHex)
    val canSeeHint = entry.decryptionHint != null && (sensorLevel >= 3 || entry.actorId == "player")

    Surface(
        color = if (anyEncrypted) Color(0xFF1D1712) else VoidCoal,
        border = BorderStroke(1.dp, if (anyEncrypted) accent.copy(alpha = 0.75f) else SteelBorder),
        shape = RoundedCornerShape(3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StencilBadge(
                        text = if (entry.isBuy) "BUY" else "SELL",
                        color = if (entry.isBuy) PhosphorGreen else AmberTelemetry,
                        backgroundColor = if (entry.isBuy) PhosphorTint else AmberTint
                    )
                    if (anyEncrypted) {
                        StencilBadge(
                            text = "CIPHER ${entry.cipherCode}",
                            color = accent,
                            backgroundColor = Color(0xFF2B1714)
                        )
                    }
                }
                Text(entry.timestampLabel, style = MaterialTheme.typography.labelSmall, color = StencilMuted)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    entry.actorDisplay,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (entry.isActorEncrypted) accent else StencilCream,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (entry.isPriceEncrypted) "[PRICE MASKED]" else CatalogData.formatCredits(entry.price),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (entry.isPriceEncrypted) accent else if (entry.isBuy) PhosphorGreen else AmberTelemetry
                )
            }

            Text(
                entry.partDisplay,
                style = MaterialTheme.typography.bodySmall,
                color = if (entry.isPartEncrypted) accent.copy(alpha = 0.9f) else StencilMuted
            )

            if (canSeeHint) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PhosphorTint, RoundedCornerShape(2.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = PhosphorGreen, modifier = Modifier.size(14.dp))
                    Text(
                        "OPTICS HINT: ${entry.decryptionHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PhosphorGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun PilotWalletCard(acc: PilotMarketAccount) {
    val accent = if (acc.isRival) HazardRed else AmberTelemetry
    val cipherHabit = when {
        acc.encryptionTendency >= 0.70f -> "HIGH CIPHER"
        acc.encryptionTendency >= 0.35f -> "MED CIPHER"
        else -> "LOW CIPHER"
    }
    Surface(
        color = if (acc.isRival) Color(0xFF1F1513) else VoidCoal,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .border(1.dp, accent, RoundedCornerShape(3.dp))
            ) {
                BunkerImage(
                    resId = pilotPortraitRes(acc.pilotId),
                    contentDescription = acc.fullName,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${acc.callsign} — ${acc.fullName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (acc.isRival) HazardRed else StencilCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        CatalogData.formatCredits(acc.walletCredits),
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorGreen
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StencilBadge(
                        text = acc.personalityLabel,
                        color = accent,
                        backgroundColor = VoidCoal
                    )
                    StencilBadge(
                        text = cipherHabit,
                        color = if (acc.encryptionTendency >= 0.70f) AmberTelemetry else StencilMuted,
                        backgroundColor = OliveDrabDeep
                    )
                    StencilBadge(
                        text = "${acc.ownedPartIds.size} PARTS",
                        color = StencilCream,
                        backgroundColor = VoidCoal
                    )
                }
                Text(
                    acc.lastTradeNote,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = StencilMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun isPartEquipped(loadout: LoadoutConfig, part: ShopPart): Boolean = when (part.category) {
    ShopPartCategory.HEAD -> loadout.headId == part.id
    ShopPartCategory.COCKPIT -> loadout.cockpitId == part.id
    ShopPartCategory.ARMS -> loadout.armsId == part.id
    ShopPartCategory.LEGS -> loadout.legsId == part.id
    ShopPartCategory.GENERATOR -> loadout.generatorId == part.id
    ShopPartCategory.SHOULDER -> loadout.shoulderId == part.id
    ShopPartCategory.HANDHELD -> loadout.handheldId == part.id
    ShopPartCategory.ORDNANCE -> loadout.ordnanceId == part.id
}

private fun equippedPartFor(loadout: LoadoutConfig, category: ShopPartCategory): ShopPart? {
    val id = when (category) {
        ShopPartCategory.HEAD -> loadout.headId
        ShopPartCategory.COCKPIT -> loadout.cockpitId
        ShopPartCategory.ARMS -> loadout.armsId
        ShopPartCategory.LEGS -> loadout.legsId
        ShopPartCategory.GENERATOR -> loadout.generatorId
        ShopPartCategory.SHOULDER -> loadout.shoulderId
        ShopPartCategory.HANDHELD -> loadout.handheldId
        ShopPartCategory.ORDNANCE -> loadout.ordnanceId
    }
    return ShopCatalog.BY_ID[id]
}

private fun buildStatDeltas(candidate: ShopPart, equipped: ShopPart): List<Pair<String, Boolean>> = buildList {
    fun addIntDelta(label: String, diff: Int, lowerIsBetter: Boolean = false) {
        if (diff == 0) return
        val sign = if (diff > 0) "+" else ""
        val upgrade = if (lowerIsBetter) diff < 0 else diff > 0
        add("$label $sign$diff" to upgrade)
    }
    fun addFloatDelta(label: String, diff: Float, suffix: String = "", lowerIsBetter: Boolean = false) {
        if (kotlin.math.abs(diff) < 0.05f) return
        val rounded = if (diff % 1f == 0f) diff.toInt().toString() else String.format("%.1f", diff)
        val sign = if (diff > 0f) "+" else ""
        val upgrade = if (lowerIsBetter) diff < 0f else diff > 0f
        add("$label $sign$rounded$suffix" to upgrade)
    }
    addFloatDelta("WT", candidate.weightTons - equipped.weightTons, "T", lowerIsBetter = true)
    addIntDelta("HP", candidate.hullBonus - equipped.hullBonus)
    addIntDelta("ARM", candidate.armorBonus - equipped.armorBonus)
    addFloatDelta("SPD", candidate.speedBonus - equipped.speedBonus)
    addIntDelta("HEAT", candidate.heatCapBonus - equipped.heatCapBonus)
    addIntDelta("COOL", candidate.coolingBonus - equipped.coolingBonus)
    addIntDelta("PD", candidate.pdBonus - equipped.pdBonus)
    addFloatDelta("MAX", candidate.weightLimitBonus - equipped.weightLimitBonus, "T")
    addIntDelta("OPT", candidate.sensorRating - equipped.sensorRating)
    addIntDelta("DMG", candidate.weaponDamage - equipped.weaponDamage)
    addIntDelta("W.HEAT", candidate.weaponHeat - equipped.weaponHeat, lowerIsBetter = true)
}
