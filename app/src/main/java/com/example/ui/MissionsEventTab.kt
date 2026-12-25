package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyMission
import com.example.data.TournamentPhase
import com.example.data.WibSchedule
import com.example.ui.theme.CardCream
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardWhite
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameGold
import com.example.ui.theme.GameGoldBright
import com.example.ui.theme.GameGoldSoft
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameGreenSoft
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GameOrangeBright
import com.example.ui.theme.GameOrangeSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary

/**
 * Rich landscape Daily Missions, 7-Day Login Streak, and Live Events tab.
 */
@Composable
fun MissionsEventTab(
    missions: List<DailyMission>,
    streakDay: Int,
    canClaimStreak: Boolean,
    onClaimStreak: () -> Unit,
    onClaimMission: (String) -> Unit,
    onOpenTournament: () -> Unit
) {
    val info = WibSchedule.currentInfo()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Daily Missions List
        Column(
            modifier = Modifier
                .weight(1.4f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = GameOrangeBright, modifier = Modifier.size(20.dp))
                Text("Misi Harian", style = MaterialTheme.typography.titleMedium, color = InkPrimary, fontWeight = FontWeight.Black)
            }

            missions.forEach { mission ->
                val done = mission.progress >= mission.target
                val frac = (mission.progress.toFloat() / mission.target.toFloat()).coerceIn(0f, 1f)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, if (done && !mission.claimed) GameGoldBright.copy(alpha = 0.7f) else CardStroke),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (mission.claimed) GameGreenSoft else GameOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (mission.claimed) Icons.Filled.CheckCircle else Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (mission.claimed) GameGreen else GameGoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(mission.title, style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                            Text(mission.subtitle, style = MaterialTheme.typography.labelSmall, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(CardCream)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Brush.horizontalGradient(listOf(GameOrange, GameGoldBright)))
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("${mission.progress}/${mission.target}", style = MaterialTheme.typography.labelSmall, color = InkMuted, fontWeight = FontWeight.Bold)
                                if (mission.rewardGold > 0L) {
                                    Text("+${mission.rewardGold}G", style = MaterialTheme.typography.labelSmall, color = GameGoldBright, fontWeight = FontWeight.ExtraBold)
                                }
                                if (mission.rewardDiamonds > 0L) {
                                    Text("+${mission.rewardDiamonds}D", style = MaterialTheme.typography.labelSmall, color = GameBlue, fontWeight = FontWeight.ExtraBold)
                                }
                                Text("+${mission.rewardXp} XP", style = MaterialTheme.typography.labelSmall, color = GameGreen, fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        OrangeGradientButton(
                            text = when {
                                mission.claimed -> "Selesai"
                                done -> "Klaim"
                                else -> "Proses"
                            },
                            onClick = { onClaimMission(mission.id) },
                            enabled = done && !mission.claimed,
                            height = 42.dp,
                            modifier = Modifier.width(96.dp).testTag("claim_mission_${mission.id}")
                        )
                    }
                }
            }
        }

        // Right: Compact 7-Day Sliding Window Streak (30-day cycle) + Weekly Event Card
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, if (canClaimStreak) GameGoldBright.copy(alpha = 0.65f) else CardStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val nextClaimDay = if (streakDay >= 30) 1 else streakDay + 1
                    val anchorDay = if (canClaimStreak) nextClaimDay else streakDay.coerceAtLeast(1)
                    val windowStart = ((anchorDay - 1) / 7) * 7 + 1
                    val windowEnd = minOf(windowStart + 6, 30)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.CalendarToday, null, tint = GameGoldBright, modifier = Modifier.size(18.dp))
                            Text("Bonus Login H$windowStart–$windowEnd", style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                        Text("Reset 07:00 WIB", fontSize = 9.sp, color = InkSecondary, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "H1–20: 2.000G • H21–29: 10.000G • H30: 100D (siklus 30 hari)",
                        fontSize = 9.5.sp,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (d in windowStart..windowEnd) {
                            val reached = d <= streakDay
                            val isToday = d == nextClaimDay && canClaimStreak
                            val isDiaDay = d == 30
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    reached -> GameGreenSoft
                                    isToday -> GameGoldSoft
                                    isDiaDay -> GameBlue.copy(alpha = 0.16f)
                                    else -> CardCream
                                },
                                border = BorderStroke(
                                    1.2.dp,
                                    when {
                                        reached -> GameGreen
                                        isToday -> GameGoldBright
                                        isDiaDay -> GameBlue
                                        else -> CardStroke
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = "H$d",
                                        fontSize = 9.sp,
                                        color = if (isDiaDay) GameBlue else InkSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when {
                                            isDiaDay -> "100D"
                                            d >= 21 -> "10K"
                                            else -> "2K"
                                        },
                                        fontSize = 9.5.sp,
                                        color = when {
                                            isDiaDay -> GameBlue
                                            reached -> GameGreen
                                            else -> GameGoldBright
                                        },
                                        fontWeight = FontWeight.Black
                                    )
                                    if (reached) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Sudah diklaim",
                                            tint = GameGreen,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    OrangeGradientButton(
                        text = if (canClaimStreak) "Klaim Bonus Hari ke-$nextClaimDay" else "Sudah Diklaim (Reset 07:00 WIB)",
                        onClick = onClaimStreak,
                        enabled = canClaimStreak,
                        height = 42.dp,
                        modifier = Modifier.fillMaxWidth().testTag("claim_streak_button")
                    )
                }
            }

            Surface(
                onClick = onOpenTournament,
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, GameOrange.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(GameOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = GameGoldBright, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text("Event TURNAMEN", style = MaterialTheme.typography.titleSmall, color = InkPrimary, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = when (info.phase) {
                                    TournamentPhase.REGISTRATION_OPEN -> "Registrasi DIBUKA (Minggu–Senin)"
                                    TournamentPhase.LIVE_WEDNESDAY -> "SEDANG BERLANGSUNG (07:30–22:00 WIB)"
                                    else -> "Jadwal: Rabu 07:30–22:00 WIB"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = GameOrangeBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text("Hadiah TOP.1: 500.000 Gold / 1.000 Diamond", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
