package com.example.data

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GameBlue
import com.example.ui.theme.GameGold
import com.example.ui.theme.GameGreen
import com.example.ui.theme.GameOrange
import com.example.ui.theme.GamePink
import com.example.ui.theme.GamePurple
import com.example.ui.theme.GameRed
import com.example.ui.theme.GameTeal
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class Difficulty(val id: String, val label: String, val color: Color) {
    VERY_EASY("sangat_mudah", "Sangat Mudah", GameGreen),
    MEDIUM("sedang", "Sedang", GameBlue),
    HARD("sulit", "Sulit", GameOrange),
    VERY_HARD("sangat_sulit", "Sangat Sulit", GameRed);

    companion object {
        fun forAdventureQuestionNumber(number1Based: Int): Difficulty = when (number1Based) {
            in 1..10 -> VERY_EASY
            in 11..20 -> MEDIUM
            in 21..100 -> HARD
            else -> VERY_HARD
        }

        fun penaltyForQuestionNumber(number1Based: Int): Int = 0
    }
}

enum class SubjectType(
    val id: String,
    val label: String,
    val shortLabel: String,
    val accentColor: Color
) {
    MATEMATIKA("matematika", "Matematika", "MTK", GameBlue),
    IPA("ipa", "IPA", "IPA", GameTeal),
    IPS("ips", "IPS", "IPS", GameOrange),
    SEJARAH_ISLAM("sejarah_islam", "Sejarah Islam", "Sej. Islam", GameGreen),
    SEJARAH_UMUM("sejarah_umum", "Sejarah Umum", "Sej. Umum", GameGold),
    PKN("pkn", "PKN", "PKN", GameRed),
    BAHASA_INDONESIA("bahasa_indonesia", "Bahasa Indonesia", "B. Indo", GamePink),
    BAHASA_INGGRIS("bahasa_inggris", "Bahasa Inggris", "B. Inggris", GamePurple),
    INFORMATIKA("informatika", "Informatika", "TIK", GameBlue),
    PENJASKES("penjaskes", "Penjaskes", "Penjaskes", GameGreen),
    SENI_BUDAYA("seni_budaya", "Seni Budaya", "Seni", GamePink),
    ALQURAN_HADITS("alquran_hadits", "Al-Qur'an Hadits", "Al-Qur'an", GameTeal),
    FIKIH("fikih", "Fikih", "Fikih", GameGold);

    companion object {
        val all: List<SubjectType> get() = entries

        fun fromId(id: String): SubjectType =
            entries.firstOrNull { it.id == id } ?: MATEMATIKA

        fun fromIds(ids: List<String>): List<SubjectType> =
            ids.mapNotNull { id -> entries.firstOrNull { it.id == id } }.distinct()
    }
}

object ShopCatalog {
    // New non-guest signed-in account starter bonus
    const val STARTER_GOLD = 50_000L
    const val STARTER_DIAMONDS = 10L

    // Guest local account starter balance
    const val GUEST_STARTER_GOLD = 25_000L
    const val GUEST_STARTER_DIAMONDS = 0L

    // Aid Items (Gold)
    const val PRICE_FIFTY_FIFTY_GOLD = 5_000L
    const val MAX_FIFTY_FIFTY = 5L

    const val PRICE_AI_FRIEND_GOLD = 10_000L
    const val MAX_AI_FRIEND = 5L

    const val PRICE_AUTO_ANSWER_GOLD = 50_000L
    const val MAX_AUTO_ANSWER = 3L

    // Effects (Diamond)
    const val PRICE_WINNER_1H_DIAMOND = 10L
    const val PRICE_WINNER_3H_DIAMOND = 20L
    const val PRICE_WINNER_PERM_DIAMOND = 250L
    const val PRICE_ENTRY_PERM_DIAMOND = 500L
    const val PRICE_RENAME_DIAMONDS = 500L
    const val MARQUEE_MIN_DIAMOND = 500L

    const val ONE_HOUR_MS = 3_600_000L
    const val THREE_HOURS_MS = 3 * ONE_HOUR_MS

    fun tournamentRewardForRank(rank: Int): Pair<Long, Long> = when (rank) {
        1 -> 500_000L to 1_000L
        2 -> 300_000L to 500L
        3 -> 250_000L to 300L
        4 -> 150_000L to 100L
        in 5..50 -> 100_000L to 50L
        in 51..100 -> 50_000L to 10L
        else -> 0L to 0L
    }
}

enum class ShopItemType(val id: String, val title: String, val priceGold: Long, val maxOwned: Long) {
    FIFTY_FIFTY("fifty_fifty", "Hapus 2 Jawaban", ShopCatalog.PRICE_FIFTY_FIFTY_GOLD, ShopCatalog.MAX_FIFTY_FIFTY),
    AI_FRIEND("ai_friend", "Bantuan AI (% Teman)", ShopCatalog.PRICE_AI_FRIEND_GOLD, ShopCatalog.MAX_AI_FRIEND),
    AUTO_ANSWER("auto_answer", "Jawaban Langsung Benar", ShopCatalog.PRICE_AUTO_ANSWER_GOLD, ShopCatalog.MAX_AUTO_ANSWER)
}

enum class BorderCosmetic(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceGold: Long,
    val priceDiamond: Long,
    val primaryColor: Color,
    val secondaryColor: Color,
    val rarityLabel: String
) {
    CRIMSON_FLAME(
        id = "border_crimson_flame",
        title = "Api Crimson",
        subtitle = "Aura bara merah menyala",
        priceGold = 120_000L,
        priceDiamond = 0L,
        primaryColor = Color(0xFFFF4D2E),
        secondaryColor = Color(0xFFFFB703),
        rarityLabel = "EPIC"
    ),
    ROYAL_GOLD(
        id = "border_royal_gold",
        title = "Emas Royal",
        subtitle = "Bingkai mahkota kaisar",
        priceGold = 0L,
        priceDiamond = 80L,
        primaryColor = Color(0xFFFFD166),
        secondaryColor = Color(0xFFF59E0B),
        rarityLabel = "RARE"
    ),
    GALAXY_NEON(
        id = "border_galaxy_neon",
        title = "Galaksi Neon",
        subtitle = "Bintang kosmik ungu-cyan",
        priceGold = 0L,
        priceDiamond = 200L,
        primaryColor = Color(0xFF00E5FF),
        secondaryColor = Color(0xFFB388FF),
        rarityLabel = "LEGEND"
    ),
    TRANSCENDENT_DRAGON(
        id = "border_dragon_transcendent",
        title = "Naga Transenden",
        subtitle = "Bingkai mitos bergerak",
        priceGold = 0L,
        priceDiamond = 600L,
        primaryColor = Color(0xFFFFE066),
        secondaryColor = Color(0xFFFF2E63),
        rarityLabel = "MYTHIC"
    );

    companion object {
        fun fromId(id: String?): BorderCosmetic? = entries.firstOrNull { it.id == id }
    }
}

enum class NameColorCosmetic(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceGold: Long,
    val priceDiamond: Long,
    val colors: List<Color>,
    val rarityLabel: String
) {
    MERAH_BARA(
        id = "name_merah_bara",
        title = "Merah Bara",
        subtitle = "Warna merah solid",
        priceGold = 0L,
        priceDiamond = 150L,
        colors = listOf(Color(0xFFEF4444)),
        rarityLabel = "RARE"
    ),
    EMAS_SULTAN(
        id = "name_emas_sultan",
        title = "Emas Sultan",
        subtitle = "Kilau emas bercahaya",
        priceGold = 0L,
        priceDiamond = 250L,
        colors = listOf(Color(0xFFFFF3B0), Color(0xFFFFB703), Color(0xFFF59E0B)),
        rarityLabel = "EPIC"
    ),
    CYAN_ELEKTRIK(
        id = "name_cyan_elektrik",
        title = "Cyan Elektrik",
        subtitle = "Sinar neon mengalir",
        priceGold = 0L,
        priceDiamond = 400L,
        colors = listOf(Color(0xFF00F5FF), Color(0xFF3B82F6), Color(0xFFA855F7)),
        rarityLabel = "LEGEND"
    ),
    PELANGI_MITOS(
        id = "name_pelangi_mitos",
        title = "Pelangi Mitos",
        subtitle = "Aurora prisma & salju halus",
        priceGold = 0L,
        priceDiamond = 1000L,
        colors = listOf(
            Color(0xFFFF4D6D),
            Color(0xFFFFE066),
            Color(0xFF06D6A0),
            Color(0xFF00F5FF),
            Color(0xFFC77DFF),
            Color(0xFFFF85A1)
        ),
        rarityLabel = "MYTHIC"
    );

    companion object {
        fun fromId(id: String?): NameColorCosmetic? = entries.firstOrNull { it.id == id }
    }
}

enum class NameBackgroundCosmetic(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceGold: Long,
    val priceDiamond: Long,
    val primaryColor: Color,
    val secondaryColor: Color,
    val rarityLabel: String
) {
    COSMIC_PLANET(
        id = "name_bg_cosmic_planet",
        title = "Kosmik Planet",
        subtitle = "Latar nama galaksi mewah",
        priceGold = 0L,
        priceDiamond = 1000L,
        primaryColor = Color(0xFF93C5FD),
        secondaryColor = Color(0xFFC084FC),
        rarityLabel = "MYTHIC"
    );

    companion object {
        fun fromId(id: String?): NameBackgroundCosmetic? = entries.firstOrNull { it.id == id }
    }
}

@Keep
@IgnoreExtraProperties
data class GlobalBroadcast(
    @DocumentId val id: String = "",
    val type: String = "purchase", // "purchase" | "level_milestone" | "level_120"
    val senderUid: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val message: String = "",
    val itemName: String = "",
    val diamondPrice: Long = 0L,
    val level: Long = 1L,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveSessionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val level: Long = 1L,
    val modeLabel: String = "Arena",
    val title: String = "",
    val active: Boolean = false,
    val updatedAt: Timestamp? = null
)

enum class TournamentPhase {
    REGISTRATION_OPEN, // Sunday & Monday (WIB)
    WAITING_WEDNESDAY, // Tuesday & Wednesday < 07:30 (WIB)
    LIVE_WEDNESDAY,    // Wednesday 07:30 - 22:00 WIB
    CLOSED_AFTER_LIVE  // Wednesday > 22:00 through Saturday (WIB)
}

data class TournamentScheduleInfo(
    val weekKey: String,
    val phase: TournamentPhase,
    val wibDayLabel: String,
    val wibClockLabel: String
)

data class TournamentCountdown(
    val title: String,
    val subtitle: String,
    val remainingMs: Long,
    val isUrgent: Boolean,
    val formatted: String
)

object WibSchedule {
    private val wibZone: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")
    const val ONE_DAY_MS = 24L * 60L * 60L * 1000L

    private fun newWibCal(nowMs: Long): Calendar = Calendar.getInstance(wibZone).apply {
        firstDayOfWeek = Calendar.SUNDAY
        minimalDaysInFirstWeek = 1
        timeInMillis = nowMs
    }

    fun currentInfo(nowMs: Long = System.currentTimeMillis()): TournamentScheduleInfo {
        val cal = newWibCal(nowMs)
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val minutesFromMidnight = hour * 60 + minute

        val phase = when (dayOfWeek) {
            Calendar.SUNDAY, Calendar.MONDAY -> TournamentPhase.REGISTRATION_OPEN
            Calendar.TUESDAY -> TournamentPhase.WAITING_WEDNESDAY
            Calendar.WEDNESDAY -> when {
                minutesFromMidnight in (7 * 60 + 30) until (22 * 60) -> TournamentPhase.LIVE_WEDNESDAY
                minutesFromMidnight < (7 * 60 + 30) -> TournamentPhase.WAITING_WEDNESDAY
                else -> TournamentPhase.CLOSED_AFTER_LIVE
            }
            else -> TournamentPhase.CLOSED_AFTER_LIVE
        }

        val dayLabel = when (dayOfWeek) {
            Calendar.SUNDAY -> "Minggu"
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            else -> "Sabtu"
        }
        val clock = String.format(Locale.US, "%02d:%02d WIB", hour, minute)
        val weekKey = String.format(Locale.US, "%d-W%02d", year, week)
        return TournamentScheduleInfo(
            weekKey = weekKey,
            phase = phase,
            wibDayLabel = dayLabel,
            wibClockLabel = clock
        )
    }

    fun formatDuration(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val days = totalSec / 86_400L
        val hours = (totalSec % 86_400L) / 3_600L
        val mins = (totalSec % 3_600L) / 60L
        val secs = totalSec % 60L
        return if (days > 0L) {
            String.format(Locale.US, "%dh %02d:%02d:%02d", days, hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        }
    }

    fun countdownInfo(nowMs: Long = System.currentTimeMillis()): TournamentCountdown {
        val info = currentInfo(nowMs)
        val target = newWibCal(nowMs)

        return when (info.phase) {
            TournamentPhase.REGISTRATION_OPEN -> {
                // Closes Monday 23:59:59 (i.e. Tuesday 00:00:00 WIB)
                val dow = target.get(Calendar.DAY_OF_WEEK)
                val daysToTue = if (dow == Calendar.SUNDAY) 2 else 1
                target.add(Calendar.DAY_OF_YEAR, daysToTue)
                target.set(Calendar.HOUR_OF_DAY, 0)
                target.set(Calendar.MINUTE, 0)
                target.set(Calendar.SECOND, 0)
                target.set(Calendar.MILLISECOND, 0)
                val rem = (target.timeInMillis - nowMs).coerceAtLeast(0L)
                val withinOneDay = rem <= ONE_DAY_MS
                TournamentCountdown(
                    title = if (withinOneDay) "Hitung Mundur Penutupan Registrasi" else "Registrasi Dibuka (Minggu–Senin)",
                    subtitle = if (withinOneDay) "Segera daftar sebelum Senin 23:59 WIB!" else "Tutup dalam waktu berikut • Jadwal Turnamen Rabu 07:30–22:00 WIB",
                    remainingMs = rem,
                    isUrgent = withinOneDay,
                    formatted = formatDuration(rem)
                )
            }
            TournamentPhase.WAITING_WEDNESDAY -> {
                // Opens Wednesday 07:30:00 WIB
                val dow = target.get(Calendar.DAY_OF_WEEK)
                val daysToWed = if (dow == Calendar.TUESDAY) 1 else 0
                target.add(Calendar.DAY_OF_YEAR, daysToWed)
                target.set(Calendar.HOUR_OF_DAY, 7)
                target.set(Calendar.MINUTE, 30)
                target.set(Calendar.SECOND, 0)
                target.set(Calendar.MILLISECOND, 0)
                val rem = (target.timeInMillis - nowMs).coerceAtLeast(0L)
                TournamentCountdown(
                    title = "Hitung Mundur Pembukaan Turnamen",
                    subtitle = "Pertandingan dibuka Rabu pukul 07:30–22:00 WIB",
                    remainingMs = rem,
                    isUrgent = rem <= ONE_DAY_MS,
                    formatted = formatDuration(rem)
                )
            }
            TournamentPhase.LIVE_WEDNESDAY -> {
                // Closes Wednesday 22:00:00 WIB
                target.set(Calendar.HOUR_OF_DAY, 22)
                target.set(Calendar.MINUTE, 0)
                target.set(Calendar.SECOND, 0)
                target.set(Calendar.MILLISECOND, 0)
                val rem = (target.timeInMillis - nowMs).coerceAtLeast(0L)
                TournamentCountdown(
                    title = "Hitung Mundur Penutupan Turnamen",
                    subtitle = "Pertandingan sedang dibuka! Tutup pukul 22:00 WIB",
                    remainingMs = rem,
                    isUrgent = true,
                    formatted = formatDuration(rem)
                )
            }
            TournamentPhase.CLOSED_AFTER_LIVE -> {
                // Next Sunday 00:00:00 WIB
                val dow = target.get(Calendar.DAY_OF_WEEK)
                val daysToSun = ((Calendar.SUNDAY - dow) + 7) % 7
                target.add(Calendar.DAY_OF_YEAR, if (daysToSun == 0) 7 else daysToSun)
                target.set(Calendar.HOUR_OF_DAY, 0)
                target.set(Calendar.MINUTE, 0)
                target.set(Calendar.SECOND, 0)
                target.set(Calendar.MILLISECOND, 0)
                val rem = (target.timeInMillis - nowMs).coerceAtLeast(0L)
                TournamentCountdown(
                    title = "Registrasi Berikutnya Dibuka Dalam",
                    subtitle = "Minggu–Senin Registrasi • Rabu 07:30–22:00 WIB Turnamen",
                    remainingMs = rem,
                    isUrgent = false,
                    formatted = formatDuration(rem)
                )
            }
        }
    }

    fun compactClock(nowMs: Long = System.currentTimeMillis()): String {
        val cal = newWibCal(nowMs)
        return String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }
}

@Immutable
data class QuizQuestion(
    val id: String,
    val subject: SubjectType,
    val difficulty: Difficulty,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = ""
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerId: String = "",
    val displayName: String = "",
    val displayNameLower: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val soloPoints: Long = 0L,
    val multiplayerPoints: Long = 0L,
    val totalPoints: Long = 0L,
    val soloWins: Long = 0L,
    val soloLosses: Long = 0L,
    val mpWins: Long = 0L,
    val mpLosses: Long = 0L,
    val bestStage: Long = 0L,
    val totalQuizCorrect: Long = 0L,
    val totalQuizAnswered: Long = 0L,
    // Economy & Shop Inventory
    val gold: Long = ShopCatalog.STARTER_GOLD,
    val diamonds: Long = ShopCatalog.STARTER_DIAMONDS,
    val itemFiftyFifty: Long = 0L,
    val itemAiFriend: Long = 0L,
    val itemAutoAnswer: Long = 0L,
    // Premium Effects
    val winnerEffectPermanent: Boolean = false,
    val winnerEffectExpiresAtMs: Long = 0L,
    val entryEffectPermanent: Boolean = false,
    val entryEffectExpiresAtMs: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun hasActiveWinnerEffect(nowMs: Long = System.currentTimeMillis()): Boolean =
        winnerEffectPermanent || winnerEffectExpiresAtMs > nowMs

    fun hasActiveEntryEffect(nowMs: Long = System.currentTimeMillis()): Boolean =
        entryEffectPermanent || entryEffectExpiresAtMs > nowMs
}

@Keep
@IgnoreExtraProperties
data class PlayerActivityState(
    val userId: String = "",
    val level: Long = 1L,
    val xp: Long = 0L,
    val ownedBorders: List<String> = emptyList(),
    val equippedBorderId: String = "",
    val ownedNameColors: List<String> = emptyList(),
    val equippedNameColorId: String = "",
    val ownedNameBgs: List<String> = emptyList(),
    val equippedNameBgId: String = "",
    val hasAdventureMedal6: Boolean = false,
    val missionDayKey: String = "",
    val todayCorrect: Long = 0L,
    val todayMatches: Long = 0L,
    val todayAdvStage: Long = 0L,
    val claimedMissions: List<String> = emptyList(),
    val streakDay: Long = 0L,
    val streakLastKey: String = "",
    val redeemedCodes: List<String> = emptyList(),
    val tournamentRegisteredWeeks: List<String> = emptyList(),
    val seenAdventureIds: List<String> = emptyList(),
    val notifications: List<String> = emptyList(),
    val hasUnreadNotifications: Boolean = false,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val mode: String = "solo",
    val result: String = "defeat",
    val reachedQuestion: Long = 0L,
    val quizCorrect: Long = 0L,
    val quizTotal: Long = 0L,
    val pointsGained: Long = 0L,
    val penaltyApplied: Long = 0L,
    val netPoints: Long = 0L,
    val subjectsLabel: String = "",
    val durationSeconds: Long = 0L,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerId: String = "",
    val displayName: String = "",
    val displayNameLower: String = "",
    val photoUrl: String = "",
    val soloPoints: Long = 0L,
    val multiplayerPoints: Long = 0L,
    val totalPoints: Long = 0L,
    val soloWins: Long = 0L,
    val soloLosses: Long = 0L,
    val mpWins: Long = 0L,
    val mpLosses: Long = 0L,
    val bestStage: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendshipRecord(
    @DocumentId val id: String = "",
    val userIds: List<String> = emptyList(),
    val requesterUid: String = "",
    val requesterName: String = "",
    val requesterPlayerId: String = "",
    val requesterPhotoUrl: String = "",
    val targetUid: String = "",
    val targetName: String = "",
    val targetPlayerId: String = "",
    val targetPhotoUrl: String = "",
    val status: String = "pending", // "pending" | "accepted"
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentRoom(
    @DocumentId val id: String = "",
    val weekKey: String = "",
    val questionSeed: Long = 1L,
    val questionCount: Long = 12L,
    val participantCount: Long = 0L,
    val status: String = "open",
    val round: Long = 1L,
    val readyUids: List<String> = emptyList(),
    val winnerUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentParticipant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerId: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val score: Long = 0L,
    val answered: Long = 0L,
    val correct: Long = 0L,
    val hasWinnerEffect: Boolean = false,
    val hasEntryEffect: Boolean = false,
    val rewardClaimed: Boolean = false,
    val finished: Boolean = false,
    val isReady: Boolean = false,
    val isWinner: Boolean = false,
    val registeredAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomEffectEvent(
    @DocumentId val id: String = "",
    val type: String = "winner", // "winner" | "entry"
    val senderUid: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    val roundNumber: Long = 0L,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostPoints: Long = 0L,
    val hostSubjects: List<String> = emptyList(),
    val hostScore: Long = 0L,
    val hostAnswered: Long = 0L,
    val hostCorrect: Long = 0L,
    val hostHasEntryEffect: Boolean = false,
    val hostHasWinnerEffect: Boolean = false,
    val guestUid: String = "",
    val guestName: String = "",
    val guestPoints: Long = 0L,
    val guestSubjects: List<String> = emptyList(),
    val guestScore: Long = 0L,
    val guestAnswered: Long = 0L,
    val guestCorrect: Long = 0L,
    val guestHasEntryEffect: Boolean = false,
    val guestHasWinnerEffect: Boolean = false,
    val activeSubjects: List<String> = emptyList(),
    val subjectPoolSource: String = "random",
    val questionCount: Long = 10L,
    val questionSeed: Long = 1L,
    val status: String = "waiting",
    val winnerUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

fun rankTitle(totalPoints: Long): String = when {
    totalPoints >= 5000 -> "Master Legenda"
    totalPoints >= 2500 -> "Juara Nusantara"
    totalPoints >= 1000 -> "Cendekia Emas"
    totalPoints >= 400 -> "Petualang Pintar"
    totalPoints >= 100 -> "Pejuang Kuis"
    else -> "Pemula"
}

@Immutable
data class MatchSummary(
    val mode: String, // "solo" | "multiplayer" | "tournament"
    val isVictory: Boolean,
    val isDraw: Boolean = false,
    val eliminatedReason: String = "", // "wrong" | "timeout" | ""
    val reachedQuestion: Int,
    val targetTotal: Int,
    val quizCorrect: Int,
    val quizTotal: Int,
    val pointsGained: Int,
    val penaltyApplied: Int,
    val netPoints: Int,
    val durationSeconds: Int,
    val opponentName: String = "",
    val opponentScore: Int = 0,
    val subjectPoolSource: String = "",
    val activeSubjects: List<SubjectType> = emptyList(),
    val tournamentWeekKey: String = ""
)
