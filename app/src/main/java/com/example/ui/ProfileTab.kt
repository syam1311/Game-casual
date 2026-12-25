package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.audio.SoundManager
import com.example.data.LevelSystem
import com.example.data.ShopCatalog
import com.example.data.UserProfile
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameBlueSoft
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameOrangeSoft
import com.example.ui.theme.GamePurple
import com.example.ui.theme.GamePurpleSoft
import com.example.ui.theme.GameRed
import com.example.ui.theme.GameRedLip
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/**
 * Landscape dark crimson-gold Profile Screen featuring Level 1–120 badge & XP bar,
 * inline borderless player ID, Adventur/Multi Player gauges, wallet, Redem Code, and Sign Out.
 */
@Composable
fun ProfileScreen(
    profile: UserProfile,
    playerLevel: Int,
    playerXp: Long,
    isGuest: Boolean,
    equippedBorderId: String? = null,
    equippedNameColorId: String? = null,
    equippedNameBgId: String? = null,
    hasAdventureMedal6: Boolean = false,
    onRedeemCode: (String) -> Unit = {},
    onRenamePlayer: (String) -> Unit = {},
    onRequestSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val clipboard = LocalClipboardManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val redeemBringIntoView = remember { BringIntoViewRequester() }
    var redeemFocused by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    var showTierGallery by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var redeemInput by remember { mutableStateOf("") }

    if (showTierGallery) {
        TierGalleryDialog(currentLevel = playerLevel, onDismiss = { showTierGallery = false })
    }

    if (showRenameDialog) {
        RenamePlayerDialog(
            currentName = profile.displayName.ifBlank { "Petualang" },
            currentDiamonds = profile.diamonds,
            isGuest = isGuest,
            onConfirmRename = { newName ->
                onRenamePlayer(newName)
                showRenameDialog = false
            },
            onDismiss = { showRenameDialog = false }
        )
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    val nf = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")) }
    val adventurWinPct = LevelSystem.adventurWinRatePercent(
        bestStage = profile.bestStage,
        totalCorrect = profile.totalQuizCorrect,
        totalAnswered = profile.totalQuizAnswered
    )
    val soloMatches = profile.soloWins + profile.soloLosses
    val mpTotal = profile.mpWins + profile.mpLosses
    val mpWinPct = if (mpTotal > 0) ((profile.mpWins * 100f) / mpTotal.toFloat()) else 0f
    val xpNeeded = LevelSystem.xpForNextLevel(playerLevel).coerceAtLeast(1L)
    val xpFrac = if (playerLevel >= LevelSystem.MAX_LEVEL) 1f else (playerXp.toFloat() / xpNeeded.toFloat()).coerceIn(0.05f, 1f)

    GameBackdrop(showEmbers = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, CardStroke),
                    modifier = Modifier.size(44.dp).testTag("profile_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = InkPrimary, modifier = Modifier.size(20.dp))
                    }
                }
                Text("Profil Pemain", style = MaterialTheme.typography.titleLarge, color = InkPrimary, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.weight(1f))
                if (isGuest) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GameOrangeSoft,
                        border = BorderStroke(1.dp, GameOrange.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Mode Tamu • Tidak Tertaut",
                            fontSize = 10.sp,
                            color = GameOrangeBright,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Landscape 2-Column Profile Content
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT: Identity Hero + Level 1–120 + Wallet + ID
                Column(
                    modifier = Modifier.weight(1.1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, GameOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(Color(0xFF33110F), Color(0xFF1A0909))))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Row 1: Avatar on left + generous right gap + Nameplate, Name, Medal centered inline with photo, and Rename button on right
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (equippedNameBgId != null) 34.dp else 28.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AvatarBadge(
                                    name = profile.displayName,
                                    photoUrl = profile.photoUrl,
                                    size = 72.dp,
                                    ringColor = GameGoldBright,
                                    bgColor = GameOrange,
                                    borderStyleId = equippedBorderId
                                )

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(end = 36.dp)
                                    ) {
                                        PlayerNameplate(
                                            nameBgCosmeticId = equippedNameBgId,
                                            bannerHeight = 48.dp,
                                            modifier = Modifier.weight(1f, fill = false)
                                        ) {
                                            StyledPlayerName(
                                                text = profile.displayName.ifBlank { "Petualang" },
                                                colorCosmeticId = equippedNameColorId,
                                                style = (if (equippedNameBgId != null) {
                                                    MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp)
                                                } else {
                                                    MaterialTheme.typography.headlineSmall
                                                }).copy(platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)),
                                                fallbackColor = if (equippedNameBgId != null) Color.White else InkPrimary,
                                                fontWeight = FontWeight.Black,
                                                maxLines = if (equippedNameBgId != null) 1 else 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (hasAdventureMedal6 || profile.bestStage >= 7L) {
                                            LuxuryAdventureMedal(
                                                size = 34.dp,
                                                modifier = Modifier.testTag("profile_adventure_medal_6")
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .minimumInteractiveComponentSize()
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(GameGoldSoft)
                                            .clickable {
                                                SoundManager.playTap()
                                                showRenameDialog = true
                                            }
                                            .testTag("profile_rename_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Ganti Nama",
                                            tint = GameGoldBright,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            // Row 2: Tier emblem centered directly under avatar + Level/Title-Case Tier Name & ID vertically centered beside it
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (equippedNameBgId != null) 20.dp else 14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 72.dp, height = 60.dp)
                                        .clickable {
                                            SoundManager.playTap()
                                            showTierGallery = true
                                        }
                                        .testTag("profile_tier_emblem"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LevelTierEmblem(
                                        level = playerLevel,
                                        size = 60.dp,
                                        animated = true,
                                        showLevelTag = false
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Level $playerLevel ${LevelSystem.nameForLevel(playerLevel)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GameGoldBright,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clickable {
                                                if (profile.playerId.isNotBlank()) {
                                                    clipboard.setText(AnnotatedString(profile.playerId))
                                                    copied = true
                                                }
                                            }
                                            .testTag("profile_copy_id")
                                    ) {
                                        Text(
                                            text = "ID: ${profile.playerId.ifBlank { "--------" }}",
                                            fontSize = 11.5.sp,
                                            color = InkSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                        Icon(
                                            imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                            contentDescription = "Salin ID",
                                            tint = if (copied) GameGreen else InkMuted,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)).background(CardCream)) {
                                    Box(modifier = Modifier.fillMaxWidth(xpFrac).height(7.dp).clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(GameOrange, GameGoldBright))))
                                }
                                Text(
                                    text = if (playerLevel >= LevelSystem.MAX_LEVEL) "Level Maksimal Tercapai!" else "$playerXp / $xpNeeded XP menuju Level ${playerLevel + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    // Simplified inline Redeem Code: clip-free BasicTextField + Tukar button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(redeemBringIntoView)
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (redeemFocused) CardWhite else CardWhite.copy(alpha = 0.88f),
                            border = BorderStroke(
                                width = if (redeemFocused) 1.6.dp else 1.dp,
                                color = if (redeemFocused) GameGoldBright else CardStroke
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp)
                            ) {
                                if (redeemInput.isEmpty()) {
                                    Text(
                                        text = "Kode redeem...",
                                        fontSize = 13.sp,
                                        color = InkMuted,
                                        maxLines = 1
                                    )
                                }
                                BasicTextField(
                                    value = redeemInput,
                                    onValueChange = { redeemInput = it.uppercase(Locale.ROOT).take(20) },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = InkPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    cursorBrush = SolidColor(GameGoldBright),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            keyboardController?.hide()
                                            focusManager.clearFocus()
                                            if (redeemInput.isNotBlank()) {
                                                onRedeemCode(redeemInput)
                                                redeemInput = ""
                                            }
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusEvent { state ->
                                            redeemFocused = state.isFocused
                                            if (state.isFocused) {
                                                coroutineScope.launch {
                                                    delay(180L)
                                                    redeemBringIntoView.bringIntoView()
                                                }
                                            }
                                        }
                                        .testTag("redeem_code_input")
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                SoundManager.playTap()
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                onRedeemCode(redeemInput)
                                if (redeemInput.isNotBlank()) redeemInput = ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = GameGoldBright,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("redeem_code_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = "Tukar",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF1A0909),
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // RIGHT: Adventur (500 = 100% WR) & Multi Player Gauges (Koleksi Efek removed!)
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModeRingGaugeCard("Adventur", Icons.Filled.Explore, GameOrangeBright, GameOrangeSoft, adventurWinPct, "${profile.bestStage}/500", "${profile.soloPoints} Point", "Match: $soloMatches", Modifier.weight(1f))
                        ModeRingGaugeCard("Multi Player", Icons.Filled.Groups, GameBlue, GameBlueSoft, mpWinPct, "M:${profile.mpWins} K:${profile.mpLosses}", "${profile.multiplayerPoints} Point", "Match: $mpTotal", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeRingGaugeCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    softBg: Color,
    pct: Float,
    subLabel: String,
    points: String,
    wl: String,
    modifier: Modifier = Modifier
) {
    Surface(shape = RoundedCornerShape(20.dp), color = CardWhite, border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(15.dp))
                Text(title, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Black)
            }
            Box(modifier = Modifier.size(78.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val s = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(color = softBg, startAngle = 0f, sweepAngle = 360f, useCenter = false, style = s)
                    drawArc(color = accent, startAngle = -90f, sweepAngle = (pct / 100f) * 360f, useCenter = false, style = s)
                }
                Text(String.format(Locale.US, "%.1f%%", pct), style = MaterialTheme.typography.labelLarge, color = InkPrimary, fontWeight = FontWeight.Black)
            }
            Text(subLabel, style = MaterialTheme.typography.labelSmall, color = InkSecondary, textAlign = TextAlign.Center)
            Text(points, style = MaterialTheme.typography.titleSmall, color = GameGoldBright, fontWeight = FontWeight.Black)
            Surface(shape = RoundedCornerShape(8.dp), color = softBg, modifier = Modifier.fillMaxWidth()) {
                Text(wl, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 3.dp))
            }
        }
    }
}

@Composable
private fun RenamePlayerDialog(
    currentName: String,
    currentDiamonds: Long,
    isGuest: Boolean,
    onConfirmRename: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cost = ShopCatalog.PRICE_RENAME_DIAMONDS
    var inputName by remember { mutableStateOf(currentName) }
    var confirming by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardWhite,
            border = BorderStroke(1.4.dp, GameGoldBright.copy(alpha = 0.7f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(min = 310.dp, max = 420.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(Color(0xFF33110F), Color(0xFF1A0909))))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(GameGoldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = GameGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = if (confirming) "Konfirmasi Ganti Nama" else "Ganti Nama Pemain",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Black
                    )
                }

                if (isGuest) {
                    Text(
                        text = "Fitur ganti nama hanya tersedia untuk akun tertaut (Email / Google).",
                        style = MaterialTheme.typography.bodySmall,
                        color = GameOrangeBright,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        color = GameOrange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Tutup", color = Color.White, fontWeight = FontWeight.Black)
                        }
                    }
                } else if (!confirming) {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = {
                            inputName = it.take(20)
                            validationError = null
                        },
                        singleLine = true,
                        label = { Text("Nama baru (2–20 karakter)") },
                        textStyle = TextStyle(color = InkPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GameGoldBright,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary,
                            cursorColor = GameGoldBright,
                            focusedLabelColor = GameGoldBright,
                            unfocusedLabelColor = InkSecondary
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rename_player_input")
                    )

                    // Caption underneath input box clearly noting 500dm
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Diamond,
                                contentDescription = null,
                                tint = GameBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Biaya ganti nama menggunakan 500dm",
                                fontSize = 11.sp,
                                color = Color(0xFF93C5FD),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Saldo: $currentDiamonds",
                            fontSize = 10.5.sp,
                            color = InkSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            fontSize = 11.sp,
                            color = GameRed,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            color = CardCream,
                            border = BorderStroke(1.dp, CardStroke),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Batal", color = InkSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = {
                                val trimmed = inputName.trim()
                                when {
                                    trimmed.length < 2 -> validationError = "Nama minimal 2 karakter."
                                    trimmed == currentName -> validationError = "Nama baru sama dengan nama saat ini."
                                    else -> confirming = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = GameGoldBright,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("rename_next_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Lanjut", color = Color(0xFF1A0909), fontWeight = FontWeight.Black)
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GameBlueSoft,
                        border = BorderStroke(1.dp, GameBlue.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Nama baru:",
                                fontSize = 11.sp,
                                color = InkSecondary
                            )
                            Text(
                                text = inputName.trim(),
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Black
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Diamond,
                                    contentDescription = null,
                                    tint = GameBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Biaya ganti nama: 500 Diamond",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF93C5FD),
                                    fontWeight = FontWeight.Black
                                )
                            }
                            if (currentDiamonds < cost) {
                                Text(
                                    text = "Diamond kamu tidak cukup (saldo saat ini: $currentDiamonds Diamond).",
                                    fontSize = 11.sp,
                                    color = GameRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { confirming = false },
                            shape = RoundedCornerShape(12.dp),
                            color = CardCream,
                            border = BorderStroke(1.dp, CardStroke),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("Ubah", color = InkSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = {
                                if (currentDiamonds >= cost) {
                                    onConfirmRename(inputName.trim())
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (currentDiamonds >= cost) GameGreen else CardCream,
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("rename_confirm_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Ganti Nama",
                                    color = if (currentDiamonds >= cost) Color.White else InkMuted,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

