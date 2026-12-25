package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FriendshipRecord
import com.example.data.LeaderboardEntry
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameBlueLip
import com.example.ui.theme.GameBlueSoft
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGoldLip
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameGreenLip
import com.example.ui.theme.GameGreenSoft
import com.example.ui.theme.GameRed
import com.example.ui.theme.GameRedLip
import com.example.ui.theme.GameRedSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

@Composable
fun FriendsTab(
    profile: UserProfile,
    friendshipsState: UiState<List<FriendshipRecord>>,
    searchState: UiState<LeaderboardEntry?>,
    searchPerformed: Boolean,
    onSearchExact: (String) -> Unit,
    onSendInvite: (LeaderboardEntry) -> Unit,
    onAcceptInvite: (String) -> Unit,
    onRemoveFriendship: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Group, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                Text(
                    text = "Teman",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Search Card (Exact 8-digit Player ID or Exact Name)
            GameCard {
                Text(
                    text = "Cari Akurat (ID 8-Digit atau Nama Persis)",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Contoh: 12345678 / Budi", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GameBlue,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("friend_search_input")
                    )
                    ArcadeButton(
                        text = "Cari",
                        onClick = { onSearchExact(query) },
                        containerColor = GameBlue,
                        lipColor = GameBlueLip,
                        icon = Icons.Filled.Search,
                        height = 50.dp,
                        modifier = Modifier
                            .width(108.dp)
                            .testTag("friend_search_button")
                    )
                }

                // Search Result
                when (searchState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GameBlue, modifier = Modifier.size(24.dp))
                    }
                    is UiState.Error -> Text(
                        text = searchState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = GameRedLip,
                        fontWeight = FontWeight.Bold
                    )
                    is UiState.Success -> {
                        val found = searchState.data
                        if (found != null) {
                            val isSelf = found.userId == profile.userId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GameBlueSoft,
                                border = BorderStroke(1.5.dp, GameBlue.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AvatarBadge(
                                        name = found.displayName,
                                        photoUrl = found.photoUrl,
                                        size = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = found.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "ID: ${found.playerId} • ${found.totalPoints} Point",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GameBlueLip,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (!isSelf) {
                                        ArcadeButton(
                                            text = "Undang",
                                            onClick = { onSendInvite(found) },
                                            containerColor = GameGreen,
                                            lipColor = GameGreenLip,
                                            icon = Icons.Filled.PersonAdd,
                                            height = 44.dp,
                                            modifier = Modifier
                                                .width(120.dp)
                                                .testTag("friend_invite_button")
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = GameGoldSoft
                                        ) {
                                            Text(
                                                "Kamu",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GameGoldLip,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (searchPerformed) {
                            Text(
                                text = "Pemain tidak ditemukan. Pastikan ID 8-digit atau nama lengkap sudah akurat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GameRedLip,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Incoming requests & Accepted friends
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp)
        ) {
            when (friendshipsState) {
                is UiState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GameBlue)
                }
                is UiState.Error -> Text(
                    text = friendshipsState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GameRedLip,
                    fontWeight = FontWeight.Bold
                )
                is UiState.Success -> {
                    val all = friendshipsState.data
                    val incoming = all.filter { it.status == "pending" && it.targetUid == profile.userId }
                    val outgoing = all.filter { it.status == "pending" && it.requesterUid == profile.userId }
                    val friends = all.filter { it.status == "accepted" }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (incoming.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Permintaan Masuk (${incoming.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GameGoldLip,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            items(incoming, key = { "in_${it.id}" }) { req ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = GameGoldSoft,
                                    border = BorderStroke(1.5.dp, GameGoldLip.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AvatarBadge(req.requesterName, req.requesterPhotoUrl, size = 40.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(req.requesterName, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                                            Text("ID: ${req.requesterPlayerId}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        }
                                        IconButton(onClick = { onAcceptInvite(req.id) }) {
                                            Icon(Icons.Filled.Check, contentDescription = "Terima", tint = GameGreenLip)
                                        }
                                        IconButton(onClick = { onRemoveFriendship(req.id) }) {
                                            Icon(Icons.Filled.Close, contentDescription = "Tolak", tint = GameRedLip)
                                        }
                                    }
                                }
                            }
                        }

                        if (outgoing.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Menunggu Konfirmasi (${outgoing.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            items(outgoing, key = { "out_${it.id}" }) { req ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = CardWhite,
                                    border = BorderStroke(1.5.dp, CardStroke),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AvatarBadge(req.targetName, req.targetPhotoUrl, size = 40.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(req.targetName, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                                            Text("Menunggu • ID: ${req.targetPlayerId}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        }
                                        IconButton(onClick = { onRemoveFriendship(req.id) }) {
                                            Icon(Icons.Filled.Close, contentDescription = "Batalkan", tint = GameRedLip)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Daftar Teman (${friends.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = GameGreenLip,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (friends.isEmpty()) {
                            item {
                                GameCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Belum ada teman. Cari pemain menggunakan ID 8-digit atau nama persis untuk mengundang!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                }
                            }
                        } else {
                            items(friends, key = { "fr_${it.id}" }) { f ->
                                val isReq = f.requesterUid == profile.userId
                                val name = if (isReq) f.targetName else f.requesterName
                                val pid = if (isReq) f.targetPlayerId else f.requesterPlayerId
                                val photo = if (isReq) f.targetPhotoUrl else f.requesterPhotoUrl
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = CardWhite,
                                    border = BorderStroke(1.5.dp, GameGreen.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AvatarBadge(name, photo, size = 42.dp, ringColor = GameGreen)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(name, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                                            Text("ID: $pid", style = MaterialTheme.typography.labelSmall, color = GameGreenLip, fontWeight = FontWeight.Bold)
                                        }
                                        IconButton(onClick = { onRemoveFriendship(f.id) }) {
                                            Icon(Icons.Filled.PersonRemove, contentDescription = "Hapus teman", tint = GameRedLip)
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                    }
                }
            }
        }
    }
}
