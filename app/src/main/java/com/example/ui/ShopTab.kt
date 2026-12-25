package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundManager
import com.example.data.BorderCosmetic
import com.example.data.NameBackgroundCosmetic
import com.example.data.NameColorCosmetic
import com.example.data.ShopCatalog
import com.example.data.ShopItemType
import com.example.data.UserProfile
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameBlueLip
import com.example.ui.theme.GameBlueSoft
import com.example.ui.theme.GameGold
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldLip
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameGreenLip
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GamePurple
import com.example.ui.theme.GamePurpleLip
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import java.text.NumberFormat
import java.util.Locale

private fun formatNum(value: Long): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(value)

private fun formatCompactShopPrice(value: Long): String = when {
    value >= 1_000_000L -> String.format(Locale.US, "%.1fJt", value / 1_000_000f)
    value >= 1_000L -> "${value / 1_000L}K"
    else -> value.toString()
}

private val RarityMythicRed = Color(0xFFEF4444)
private val RarityLegendYellow = Color(0xFFFACC15)

private fun rarityHighlightColor(rarityLabel: String?, fallback: Color): Color = when {
    rarityLabel.equals("MYTHIC", ignoreCase = true) -> RarityMythicRed
    rarityLabel.equals("LEGEND", ignoreCase = true) -> RarityLegendYellow
    else -> fallback
}

private fun rarityButtonTextColor(rarityLabel: String?, fallback: Color = Color.White): Color = when {
    rarityLabel.equals("LEGEND", ignoreCase = true) -> Color(0xFF1A0909)
    else -> fallback
}

/**
 * Compact HORIZONTAL landscape Shop with category filters and sleek LazyRow card shelves:
 * - Item Bantuan (Gold)
 * - Efek Arena (Diamond) — Winner 1J/3J/Perm & DIMINATOR Perm (500D global marquee!)
 * - Border Eksklusif (Gold & Diamond — Naga Transenden 600D global marquee!)
 * - Warna Tulisan Nama Pemain (Gold & Diamond — Pelangi Mitos 550D global marquee!)
 */
@Composable
fun ShopTab(
    profile: UserProfile,
    ownedBorders: Set<String>,
    equippedBorderId: String?,
    ownedNameColors: Set<String>,
    equippedNameColorId: String?,
    ownedNameBgs: Set<String> = emptySet(),
    equippedNameBgId: String? = null,
    onBuyItem: (ShopItemType) -> Unit,
    onBuyWinnerEffect: (Long, Long?, String) -> Unit,
    onBuyEntryEffectPermanent: () -> Unit,
    onBuyBorder: (BorderCosmetic) -> Unit,
    onEquipBorder: (String?) -> Unit,
    onBuyNameColor: (NameColorCosmetic) -> Unit,
    onEquipNameColor: (String?) -> Unit,
    onBuyNameBg: (NameBackgroundCosmetic) -> Unit = {},
    onEquipNameBg: (String?) -> Unit = {},
    onPreviewEffect: (String) -> Unit
) {
    // 0=Semua, 1=Item Bantuan, 2=Efek Arena, 3=Border, 4=Warna Nama, 5=Latar Nama
    var category by rememberSaveable { mutableIntStateOf(0) }
    val nowMs = remember { System.currentTimeMillis() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header + Compact Category Chips + Balances
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Storefront, contentDescription = null, tint = GameGoldBright, modifier = Modifier.size(20.dp))
                Text(
                    text = "Toko Arena",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Black
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CurrencyBadge(
                    icon = Icons.Filled.MonetizationOn,
                    amount = formatNum(profile.gold),
                    fg = GameGoldBright,
                    bg = GameGoldSoft
                )
                CurrencyBadge(
                    icon = Icons.Filled.Diamond,
                    amount = formatNum(profile.diamonds),
                    fg = GameBlue,
                    bg = GameBlueSoft
                )
            }
        }

        // Category Filter Row
        val categories = listOf("Semua", "Item Bantuan", "Efek Arena", "Border Eksklusif", "Warna Nama", "Latar Nama")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 6.dp)
        ) {
            items(categories.indices.toList()) { idx ->
                val selected = category == idx
                Surface(
                    onClick = {
                        SoundManager.playTap()
                        category = idx
                    },
                    shape = RoundedCornerShape(50),
                    color = if (selected) GameOrange else CardWhite,
                    border = BorderStroke(1.dp, if (selected) GameGoldBright else CardStroke),
                    modifier = Modifier.testTag("shop_cat_$idx")
                ) {
                    Text(
                        text = categories[idx],
                        fontSize = 10.5.sp,
                        color = if (selected) Color.White else InkSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 1. ITEM BANTUAN (Cardless Floating Icon Pedestals — Horizontal)
        if (category == 0 || category == 1) {
            ShopShelfHeader("Item Bantuan", "Gunakan di Adventur, MP & Turnamen", GameBlue)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                item {
                    FramelessAidPedestal(
                        icon = Icons.Filled.Balance,
                        accent = GameBlue,
                        title = "Hapus Kesempatan",
                        subtitle = "50:50 hapus 2 opsi",
                        owned = profile.itemFiftyFifty,
                        maxOwned = ShopCatalog.MAX_FIFTY_FIFTY,
                        priceGold = ShopCatalog.PRICE_FIFTY_FIFTY_GOLD,
                        playerGold = profile.gold,
                        testTag = "buy_item_fifty_fifty",
                        onBuy = { onBuyItem(ShopItemType.FIFTY_FIFTY) }
                    )
                }
                item {
                    FramelessAidPedestal(
                        icon = Icons.Filled.Groups,
                        accent = GamePurple,
                        title = "Teman Langsung",
                        subtitle = "Prediksi opini teman",
                        owned = profile.itemAiFriend,
                        maxOwned = ShopCatalog.MAX_AI_FRIEND,
                        priceGold = ShopCatalog.PRICE_AI_FRIEND_GOLD,
                        playerGold = profile.gold,
                        testTag = "buy_item_ai_friend",
                        onBuy = { onBuyItem(ShopItemType.AI_FRIEND) }
                    )
                }
                item {
                    FramelessAidPedestal(
                        icon = Icons.Filled.CheckCircle,
                        accent = GameGreen,
                        title = "Jawaban Pasti",
                        subtitle = "Otomatis jawab benar",
                        owned = profile.itemAutoAnswer,
                        maxOwned = ShopCatalog.MAX_AUTO_ANSWER,
                        priceGold = ShopCatalog.PRICE_AUTO_ANSWER_GOLD,
                        playerGold = profile.gold,
                        testTag = "buy_item_auto_answer",
                        onBuy = { onBuyItem(ShopItemType.AUTO_ANSWER) }
                    )
                }
            }
        }

        // 2. EFEK ARENA (Permanent Only — Trial/Temporary options removed!)
        if (category == 0 || category == 2) {
            val winPerm = profile.winnerEffectPermanent
            val entryPerm = profile.entryEffectPermanent

            ShopShelfHeader("Efek Arena", "Semua permanen • ≥500D diumumkan global", GameGoldBright)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                item {
                    CompactEffectCard(
                        title = "Winner Permanen",
                        subtitle = "Selamanya aktif",
                        accent = GameGoldBright,
                        priceDiamond = ShopCatalog.PRICE_WINNER_PERM_DIAMOND,
                        owned = winPerm,
                        canAfford = !winPerm && profile.diamonds >= ShopCatalog.PRICE_WINNER_PERM_DIAMOND,
                        icon = Icons.Filled.AutoAwesome,
                        badge = "PERMANEN",
                        rarityLabel = "LEGEND",
                        testTag = "buy_winner_perm_button",
                        onPreview = { onPreviewEffect("winner") },
                        onBuy = { onBuyWinnerEffect(ShopCatalog.PRICE_WINNER_PERM_DIAMOND, null, "Permanen") }
                    )
                }
                item {
                    CompactEffectCard(
                        title = "DIMINATOR",
                        subtitle = "Singa fullscreen • Permanen",
                        accent = GameOrangeBright,
                        priceDiamond = ShopCatalog.PRICE_ENTRY_PERM_DIAMOND,
                        owned = entryPerm,
                        canAfford = !entryPerm && profile.diamonds >= ShopCatalog.PRICE_ENTRY_PERM_DIAMOND,
                        icon = Icons.Filled.Bolt,
                        badge = "GLOBAL",
                        rarityLabel = "MYTHIC",
                        testTag = "buy_entry_perm_button",
                        onPreview = { onPreviewEffect("entry") },
                        onBuy = onBuyEntryEffectPermanent
                    )
                }
            }
        }

        // 3. BORDER EKSKLUSIF (Horizontal Shelf)
        if (category == 0 || category == 3) {
            ShopShelfHeader("Border Eksklusif", "Bingkai profil unik • Bisa langsung dipasang", GameOrangeBright)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(BorderCosmetic.entries, key = { it.id }) { border ->
                    val owned = border.id in ownedBorders
                    val equipped = equippedBorderId == border.id
                    val canAfford = if (border.priceDiamond > 0L) profile.diamonds >= border.priceDiamond else profile.gold >= border.priceGold
                    CompactBorderCard(
                        border = border,
                        playerName = profile.displayName.ifBlank { "Kamu" },
                        playerPhotoUrl = profile.photoUrl,
                        owned = owned,
                        equipped = equipped,
                        canAfford = canAfford,
                        onAction = {
                            if (owned) onEquipBorder(if (equipped) null else border.id)
                            else onBuyBorder(border)
                        }
                    )
                }
            }
        }

        // 4. WARNA TULISAN NAMA PEMAIN (Horizontal Shelf)
        if (category == 0 || category == 4) {
            ShopShelfHeader("Efek Warna Nama", "Rare 150D • Epic 250D • Legend 400D • Mythic 1000D", GamePurple)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(NameColorCosmetic.entries, key = { it.id }) { cosmetic ->
                    val owned = cosmetic.id in ownedNameColors
                    val equipped = equippedNameColorId == cosmetic.id
                    val canAfford = if (cosmetic.priceDiamond > 0L) profile.diamonds >= cosmetic.priceDiamond else profile.gold >= cosmetic.priceGold
                    CompactNameColorCard(
                        cosmetic = cosmetic,
                        sampleName = profile.displayName.ifBlank { "Petualang" },
                        owned = owned,
                        equipped = equipped,
                        canAfford = canAfford,
                        onAction = {
                            if (owned) onEquipNameColor(if (equipped) null else cosmetic.id)
                            else onBuyNameColor(cosmetic)
                        }
                    )
                }
            }
        }

        // 5. LATAR BELAKANG NAMA PEMAIN (Mythic Cosmic Planet — 1000 Diamond)
        if (category == 0 || category == 5) {
            ShopShelfHeader("Latar Nama", "Tampil di halaman utama & profil • Permanen", Color(0xFFC084FC))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(NameBackgroundCosmetic.entries, key = { it.id }) { bg ->
                    val owned = bg.id in ownedNameBgs
                    val equipped = equippedNameBgId == bg.id
                    val canAfford = if (bg.priceDiamond > 0L) profile.diamonds >= bg.priceDiamond else profile.gold >= bg.priceGold
                    CompactNameBgCard(
                        cosmetic = bg,
                        sampleName = profile.displayName.ifBlank { "Petualang" },
                        nameColorId = equippedNameColorId,
                        owned = owned,
                        equipped = equipped,
                        canAfford = canAfford,
                        onAction = {
                            if (owned) onEquipNameBg(if (equipped) null else bg.id)
                            else onBuyNameBg(bg)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ShopShelfHeader(title: String, subtitle: String, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.size(width = 3.dp, height = 14.dp).clip(RoundedCornerShape(50)).background(accent))
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.Black)
        }
        Text(subtitle, fontSize = 9.5.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FramelessAidPedestal(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    owned: Long,
    maxOwned: Long,
    priceGold: Long,
    playerGold: Long,
    testTag: String,
    onBuy: () -> Unit
) {
    val isMax = owned >= maxOwned
    val canAfford = playerGold >= priceGold
    Column(
        modifier = Modifier
            .width(142.dp)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Cardless glowing circular medallion floating directly on the dark backdrop
        Box(
            modifier = Modifier.size(72.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.42f),
                                accent.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.12f))
                        )
                    )
                    .border(
                        width = 1.6.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.55f), accent.copy(alpha = 0.85f))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            // Minimalist owned count pill hovering at bottom-right of medallion
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF14070A),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.8f)),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Text(
                    text = "$owned/$maxOwned",
                    fontSize = 8.5.sp,
                    color = accent,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontSize = 9.5.sp,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        // Sleek floating pill action button (no outer card!)
        Surface(
            onClick = onBuy,
            enabled = !isMax && canAfford,
            shape = RoundedCornerShape(50),
            color = if (!isMax && canAfford) accent else Color(0xFF281214),
            border = BorderStroke(
                1.dp,
                if (!isMax && canAfford) Color.White.copy(alpha = 0.35f) else CardStroke
            ),
            modifier = Modifier
                .width(114.dp)
                .height(34.dp)
                .testTag(testTag)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (!isMax) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = if (canAfford) Color.White else InkMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = if (isMax) "PENUH" else "${formatCompactShopPrice(priceGold)} G",
                    fontSize = 10.5.sp,
                    color = if (!isMax && canAfford) Color.White else InkMuted,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun CompactEffectCard(
    title: String,
    subtitle: String,
    accent: Color,
    priceDiamond: Long,
    owned: Boolean,
    canAfford: Boolean,
    icon: ImageVector,
    badge: String? = null,
    rarityLabel: String? = null,
    testTag: String = "",
    onPreview: () -> Unit,
    onBuy: () -> Unit
) {
    val tierColor = rarityHighlightColor(rarityLabel, accent)
    val btnTextColor = if (!owned && canAfford) rarityButtonTextColor(rarityLabel) else InkMuted
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.4.dp, tierColor.copy(alpha = 0.85f)),
        modifier = Modifier.width(184.dp).height(142.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(tierColor.copy(alpha = 0.24f), Color.Transparent)))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(tierColor.copy(alpha = 0.24f)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = tierColor, modifier = Modifier.size(18.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (rarityLabel != null) {
                        Surface(shape = RoundedCornerShape(50), color = tierColor) {
                            Text(
                                text = rarityLabel,
                                fontSize = 7.5.sp,
                                color = rarityButtonTextColor(rarityLabel),
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (badge != null) {
                        Surface(shape = RoundedCornerShape(50), color = GameGoldBright) {
                            Text(badge, fontSize = 8.sp, color = Color(0xFF1A0909), fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Surface(
                        onClick = onPreview,
                        shape = CircleShape,
                        color = CardCream,
                        border = BorderStroke(0.8.dp, tierColor.copy(alpha = 0.6f)),
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Pratinjau", tint = tierColor, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black, maxLines = 1)
                Text(subtitle, fontSize = 9.5.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
                onClick = onBuy,
                enabled = !owned && canAfford,
                shape = RoundedCornerShape(10.dp),
                color = if (owned) GameGreenLip else if (canAfford) tierColor else CardCream,
                modifier = (if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier).fillMaxWidth().height(34.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    if (owned) {
                        Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("DIMILIKI", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                    } else {
                        Icon(Icons.Filled.Diamond, null, tint = btnTextColor, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("$priceDiamond D", fontSize = 10.5.sp, color = btnTextColor, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactBorderCard(
    border: BorderCosmetic,
    playerName: String,
    playerPhotoUrl: String?,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    val isDiamond = border.priceDiamond > 0L
    val isGlobal = border.priceDiamond >= ShopCatalog.MARQUEE_MIN_DIAMOND
    val tierColor = rarityHighlightColor(border.rarityLabel, border.primaryColor)
    val isSolidBadge = border.rarityLabel.equals("MYTHIC", true) || border.rarityLabel.equals("LEGEND", true)
    val buyTextColor = if (canAfford) rarityButtonTextColor(border.rarityLabel) else InkMuted
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(if (isSolidBadge) 1.5.dp else 1.2.dp, if (equipped) GameGreen else tierColor.copy(alpha = if (isSolidBadge) 0.9f else 0.65f)),
        modifier = Modifier.width(172.dp).height(152.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(tierColor.copy(alpha = if (isSolidBadge) 0.24f else 0.18f), Color.Transparent)))
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = if (isSolidBadge) tierColor else tierColor.copy(alpha = 0.25f)) {
                    Text(
                        text = border.rarityLabel,
                        fontSize = 8.sp,
                        color = if (isSolidBadge) rarityButtonTextColor(border.rarityLabel) else tierColor,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }
                if (isGlobal) {
                    Surface(shape = RoundedCornerShape(50), color = GameGoldBright) {
                        Text("GLOBAL", fontSize = 7.5.sp, color = Color(0xFF1A0909), fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp))
                    }
                }
            }
            AvatarBadge(
                name = playerName,
                photoUrl = playerPhotoUrl,
                size = 48.dp,
                borderStyleId = border.id
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(border.title, style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black, maxLines = 1)
                Text(border.subtitle, fontSize = 9.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
                onClick = onAction,
                enabled = owned || canAfford,
                shape = RoundedCornerShape(10.dp),
                color = when {
                    equipped -> GameGreenLip
                    owned -> GameBlueLip
                    canAfford -> tierColor
                    else -> CardCream
                },
                modifier = Modifier.fillMaxWidth().height(32.dp).testTag("shop_border_${border.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    when {
                        equipped -> Text("TERPAKAI", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                        owned -> Text("PAKAI", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                        isDiamond -> {
                            Icon(Icons.Filled.Diamond, null, tint = buyTextColor, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${border.priceDiamond} D", fontSize = 10.sp, color = buyTextColor, fontWeight = FontWeight.Black)
                        }
                        else -> {
                            Icon(Icons.Filled.MonetizationOn, null, tint = buyTextColor, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${formatCompactShopPrice(border.priceGold)} G", fontSize = 10.sp, color = buyTextColor, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNameColorCard(
    cosmetic: NameColorCosmetic,
    sampleName: String,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    val isDiamond = cosmetic.priceDiamond > 0L
    val isGlobal = cosmetic.priceDiamond >= ShopCatalog.MARQUEE_MIN_DIAMOND
    val accent = cosmetic.colors.first()
    val tierColor = rarityHighlightColor(cosmetic.rarityLabel, accent)
    val isSolidBadge = cosmetic.rarityLabel.equals("MYTHIC", true) || cosmetic.rarityLabel.equals("LEGEND", true)
    val buyTextColor = if (canAfford) rarityButtonTextColor(cosmetic.rarityLabel) else InkMuted
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(if (isSolidBadge) 1.5.dp else 1.2.dp, if (equipped) GameGreen else tierColor.copy(alpha = if (isSolidBadge) 0.9f else 0.65f)),
        modifier = Modifier.width(178.dp).height(142.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(tierColor.copy(alpha = if (isSolidBadge) 0.24f else 0.16f), Color.Transparent)))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSolidBadge) tierColor else tierColor.copy(alpha = 0.22f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    ) {
                        Icon(Icons.Filled.Palette, null, tint = if (isSolidBadge) rarityButtonTextColor(cosmetic.rarityLabel) else tierColor, modifier = Modifier.size(11.dp))
                        Text(
                            text = cosmetic.rarityLabel,
                            fontSize = 8.sp,
                            color = if (isSolidBadge) rarityButtonTextColor(cosmetic.rarityLabel) else tierColor,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                if (isGlobal) {
                    Surface(shape = RoundedCornerShape(50), color = GameGoldBright) {
                        Text("GLOBAL", fontSize = 7.5.sp, color = Color(0xFF1A0909), fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp))
                    }
                }
            }
            // Live Preview of Equipped Name Color Gradient
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF120606),
                border = BorderStroke(0.8.dp, tierColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                    StyledPlayerName(
                        text = sampleName.take(14),
                        colorCosmeticId = cosmetic.id,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            Column {
                Text(cosmetic.title, style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black, maxLines = 1)
                Text(cosmetic.subtitle, fontSize = 9.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
                onClick = onAction,
                enabled = owned || canAfford,
                shape = RoundedCornerShape(10.dp),
                color = when {
                    equipped -> GameGreenLip
                    owned -> GameBlueLip
                    canAfford -> tierColor
                    else -> CardCream
                },
                modifier = Modifier.fillMaxWidth().height(32.dp).testTag("shop_name_${cosmetic.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    when {
                        equipped -> Text("TERPAKAI", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                        owned -> Text("PAKAI", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                        isDiamond -> {
                            Icon(Icons.Filled.Diamond, null, tint = buyTextColor, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${cosmetic.priceDiamond} D", fontSize = 10.sp, color = buyTextColor, fontWeight = FontWeight.Black)
                        }
                        else -> {
                            Icon(Icons.Filled.MonetizationOn, null, tint = buyTextColor, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${formatCompactShopPrice(cosmetic.priceGold)} G", fontSize = 10.sp, color = buyTextColor, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNameBgCard(
    cosmetic: NameBackgroundCosmetic,
    sampleName: String,
    nameColorId: String?,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    val isGlobal = cosmetic.priceDiamond >= ShopCatalog.MARQUEE_MIN_DIAMOND
    val tierColor = rarityHighlightColor(cosmetic.rarityLabel, cosmetic.secondaryColor)
    val isSolidBadge = cosmetic.rarityLabel.equals("MYTHIC", true) || cosmetic.rarityLabel.equals("LEGEND", true)
    val buyTextColor = if (canAfford) rarityButtonTextColor(cosmetic.rarityLabel) else InkMuted
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(if (isSolidBadge) 1.5.dp else 1.3.dp, if (equipped) GameGreen else tierColor.copy(alpha = if (isSolidBadge) 0.9f else 0.72f)),
        modifier = Modifier.width(232.dp).height(152.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(tierColor.copy(alpha = 0.24f), Color.Transparent)))
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = if (isSolidBadge) tierColor else tierColor.copy(alpha = 0.26f)) {
                    Text(
                        text = cosmetic.rarityLabel,
                        fontSize = 8.sp,
                        color = if (isSolidBadge) rarityButtonTextColor(cosmetic.rarityLabel) else Color(0xFFE9D5FF),
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }
                if (isGlobal) {
                    Surface(shape = RoundedCornerShape(50), color = GameGoldBright) {
                        Text("GLOBAL", fontSize = 7.5.sp, color = Color(0xFF1A0909), fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp))
                    }
                }
            }
            // Live Preview of Cosmic Planet Nameplate Background under the player name
            Box(
                modifier = Modifier.fillMaxWidth().height(50.dp),
                contentAlignment = Alignment.Center
            ) {
                PlayerNameplate(
                    nameBgCosmeticId = cosmetic.id,
                    bannerHeight = 48.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StyledPlayerName(
                        text = sampleName.take(12),
                        colorCosmeticId = nameColorId,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        fallbackColor = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column {
                Text(cosmetic.title, style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black, maxLines = 1)
                Text(cosmetic.subtitle, fontSize = 9.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(
                onClick = onAction,
                enabled = owned || canAfford,
                shape = RoundedCornerShape(10.dp),
                color = when {
                    equipped -> GameGreenLip
                    owned -> GameBlueLip
                    canAfford -> tierColor
                    else -> CardCream
                },
                modifier = Modifier.fillMaxWidth().height(32.dp).testTag("shop_name_bg_${cosmetic.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    when {
                        equipped -> Text("TERPAKAI", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                        owned -> Text("PAKAI", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Black)
                        else -> {
                            Icon(Icons.Filled.Diamond, null, tint = buyTextColor, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${cosmetic.priceDiamond} D", fontSize = 10.sp, color = buyTextColor, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CurrencyBadge(
    icon: ImageVector,
    amount: String,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.2.dp, fg.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
