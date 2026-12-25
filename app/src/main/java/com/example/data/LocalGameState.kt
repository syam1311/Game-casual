package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

@Immutable
data class DailyMission(
    val id: String,
    val title: String,
    val subtitle: String,
    val progress: Int,
    val target: Int,
    val rewardGold: Long,
    val rewardDiamonds: Long,
    val rewardXp: Long,
    val claimed: Boolean
)

@Immutable
data class GameNotification(
    val id: String,
    val title: String,
    val detail: String,
    val timeLabel: String
)

/**
 * Local device persistence for Guest Mode (Levels 1–2 before mandatory Google Account linking
 * at Level 3), daily missions, 7-day login streak, level/XP state, and activity notifications.
 */
class LocalGameState(context: Context) {

    private companion object {
        const val PREFS = "edulegends_local_game"
        const val KEY_GUEST_PID = "guest_pid"
        const val KEY_GUEST_NAME = "guest_name"
        const val KEY_GUEST_SOLO_PTS = "guest_solo_pts"
        const val KEY_GUEST_MP_PTS = "guest_mp_pts"
        const val KEY_GUEST_SOLO_WINS = "guest_solo_wins"
        const val KEY_GUEST_SOLO_LOSSES = "guest_solo_losses"
        const val KEY_GUEST_BEST_STAGE = "guest_best_stage"
        const val KEY_GUEST_CORRECT = "guest_correct"
        const val KEY_GUEST_ANSWERED = "guest_answered"
        const val KEY_GUEST_GOLD = "guest_gold"
        const val KEY_GUEST_DIAMONDS = "guest_diamonds"
        const val KEY_GUEST_5050 = "guest_5050"
        const val KEY_GUEST_AI = "guest_ai"
        const val KEY_GUEST_AUTO = "guest_auto"
        const val KEY_GUEST_WIN_PERM = "guest_win_perm"
        const val KEY_GUEST_WIN_EXP = "guest_win_exp"
        const val KEY_GUEST_ENT_PERM = "guest_ent_perm"

        const val KEY_LEVEL = "player_level"
        const val KEY_XP = "player_xp"

        const val KEY_DAY_KEY = "mission_day_key"
        const val KEY_TODAY_CORRECT = "today_correct"
        const val KEY_TODAY_MATCHES = "today_matches"
        const val KEY_TODAY_ADV_STAGE = "today_adv_stage"
        const val KEY_CLAIMED_MISSIONS = "claimed_missions"

        const val KEY_STREAK_DAY = "login_streak_day"
        const val KEY_STREAK_LAST_KEY = "login_streak_last_key"

        const val KEY_NOTIFS = "activity_notifs_v1"
        const val KEY_HAS_UNREAD_NOTIFS = "activity_notifs_unread_v1"
        const val MAX_NOTIFS = 18

        const val KEY_OWNED_BORDERS = "owned_borders_v1"
        const val KEY_EQUIPPED_BORDER = "equipped_border_v1"
        const val KEY_OWNED_NAME_COLORS = "owned_name_colors_v1"
        const val KEY_EQUIPPED_NAME_COLOR = "equipped_name_color_v1"
        const val KEY_OWNED_NAME_BGS = "owned_name_bgs_v1"
        const val KEY_EQUIPPED_NAME_BG = "equipped_name_bg_v1"
        const val KEY_REDEEMED_CODES = "redeemed_codes_v1"
        const val KEY_TOURNAMENT_REG_PREFIX = "tournament_reg_v1_"
        const val KEY_ADV_MEDAL_6 = "adv_medal_6_unlocked_v1"
        const val RESET_HOUR_OFFSET_MS = 7L * 3_600_000L
    }

    data class RedeemCodeReward(
        val code: String,
        val gold: Long,
        val diamonds: Long,
        val label: String
    )

    val redeemCatalog: Map<String, RedeemCodeReward> = mapOf(
        "DIAMOND10K" to RedeemCodeReward("DIAMOND10K", gold = 0L, diamonds = 10_000L, label = "Hadiah 10.000 Diamond"),
        "SYNTAK2025" to RedeemCodeReward("SYNTAK2025", gold = 25_000L, diamonds = 50L, label = "Paket Spesial SYNTAK"),
        "BONUSGOLD" to RedeemCodeReward("BONUSGOLD", gold = 50_000L, diamonds = 0L, label = "Bonus Gold Arena"),
        "DIAMOND10" to RedeemCodeReward("DIAMOND10", gold = 0L, diamonds = 25L, label = "Bonus Diamond Eksklusif"),
        "ARENA50" to RedeemCodeReward("ARENA50", gold = 15_000L, diamonds = 50L, label = "Hadiah Pejuang Arena"),
        "PEMAINBARU" to RedeemCodeReward("PEMAINBARU", gold = 30_000L, diamonds = 30L, label = "Kado Pemain Baru")
    )

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val wibZone = TimeZone.getTimeZone("Asia/Jakarta")

    /** Game day key resetting every day at exactly 07:00 WIB. */
    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .apply { timeZone = wibZone }
            .format(Date(System.currentTimeMillis() - RESET_HOUR_OFFSET_MS))

    fun nowClock(): String =
        SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = wibZone }.format(Date())

    private fun ensureGuestPlayerId(): String {
        val existing = prefs.getString(KEY_GUEST_PID, null)
        if (existing != null && existing.length == 8 && existing.all { it in '0'..'9' }) return existing
        val generated = Random.nextInt(10_000_000, 100_000_000).toString()
        prefs.edit().putString(KEY_GUEST_PID, generated).apply()
        return generated
    }

    fun getLevel(): Int = prefs.getInt(KEY_LEVEL, 1).coerceIn(1, LevelSystem.MAX_LEVEL)
    fun getXp(): Long = prefs.getLong(KEY_XP, 0L).coerceAtLeast(0L)

    fun saveLevelAndXp(level: Int, xp: Long) {
        prefs.edit()
            .putInt(KEY_LEVEL, level.coerceIn(1, LevelSystem.MAX_LEVEL))
            .putLong(KEY_XP, xp.coerceAtLeast(0L))
            .apply()
    }

    fun regenerateGuestName(): String {
        val previous = prefs.getString(KEY_GUEST_NAME, null)?.trim().orEmpty()
        var candidate = com.example.auth.EmailAuthHelper.generateRandomGuestName()
        var attempts = 0
        while (candidate == previous && attempts < 10) {
            candidate = com.example.auth.EmailAuthHelper.generateRandomGuestName()
            attempts++
        }
        prefs.edit().putString(KEY_GUEST_NAME, candidate).apply()
        return candidate
    }

    private fun ensureGuestName(): String {
        val existing = prefs.getString(KEY_GUEST_NAME, null)?.trim().orEmpty()
        if (existing.isNotBlank() && existing != "Petualang Tamu") return existing
        return regenerateGuestName()
    }

    fun loadGuestProfile(regenerateName: Boolean = false): UserProfile {
        val pid = ensureGuestPlayerId()
        val guestName = if (regenerateName) regenerateGuestName() else ensureGuestName()
        val solo = prefs.getLong(KEY_GUEST_SOLO_PTS, 0L)
        val mp = prefs.getLong(KEY_GUEST_MP_PTS, 0L)
        return UserProfile(
            id = "guest_local",
            userId = "guest_local",
            playerId = pid,
            displayName = guestName,
            displayNameLower = guestName.lowercase(Locale.ROOT),
            soloPoints = solo,
            multiplayerPoints = mp,
            totalPoints = solo + mp,
            soloWins = prefs.getLong(KEY_GUEST_SOLO_WINS, 0L),
            soloLosses = prefs.getLong(KEY_GUEST_SOLO_LOSSES, 0L),
            bestStage = prefs.getLong(KEY_GUEST_BEST_STAGE, 0L),
            totalQuizCorrect = prefs.getLong(KEY_GUEST_CORRECT, 0L),
            totalQuizAnswered = prefs.getLong(KEY_GUEST_ANSWERED, 0L),
            gold = prefs.getLong(KEY_GUEST_GOLD, ShopCatalog.GUEST_STARTER_GOLD),
            diamonds = prefs.getLong(KEY_GUEST_DIAMONDS, ShopCatalog.GUEST_STARTER_DIAMONDS),
            itemFiftyFifty = prefs.getLong(KEY_GUEST_5050, 0L),
            itemAiFriend = prefs.getLong(KEY_GUEST_AI, 0L),
            itemAutoAnswer = prefs.getLong(KEY_GUEST_AUTO, 0L),
            winnerEffectPermanent = prefs.getBoolean(KEY_GUEST_WIN_PERM, false),
            winnerEffectExpiresAtMs = prefs.getLong(KEY_GUEST_WIN_EXP, 0L),
            entryEffectPermanent = prefs.getBoolean(KEY_GUEST_ENT_PERM, false)
        )
    }

    fun saveGuestProfile(p: UserProfile) {
        prefs.edit()
            .putString(KEY_GUEST_PID, p.playerId)
            .putString(KEY_GUEST_NAME, p.displayName)
            .putLong(KEY_GUEST_SOLO_PTS, p.soloPoints)
            .putLong(KEY_GUEST_MP_PTS, p.multiplayerPoints)
            .putLong(KEY_GUEST_SOLO_WINS, p.soloWins)
            .putLong(KEY_GUEST_SOLO_LOSSES, p.soloLosses)
            .putLong(KEY_GUEST_BEST_STAGE, p.bestStage)
            .putLong(KEY_GUEST_CORRECT, p.totalQuizCorrect)
            .putLong(KEY_GUEST_ANSWERED, p.totalQuizAnswered)
            .putLong(KEY_GUEST_GOLD, p.gold)
            .putLong(KEY_GUEST_DIAMONDS, p.diamonds)
            .putLong(KEY_GUEST_5050, p.itemFiftyFifty)
            .putLong(KEY_GUEST_AI, p.itemAiFriend)
            .putLong(KEY_GUEST_AUTO, p.itemAutoAnswer)
            .putBoolean(KEY_GUEST_WIN_PERM, p.winnerEffectPermanent)
            .putLong(KEY_GUEST_WIN_EXP, p.winnerEffectExpiresAtMs)
            .putBoolean(KEY_GUEST_ENT_PERM, p.entryEffectPermanent)
            .apply()
    }

    fun hasGuestProgressToMigrate(): Boolean =
        prefs.getLong(KEY_GUEST_ANSWERED, 0L) > 0L ||
            prefs.getLong(KEY_GUEST_SOLO_PTS, 0L) > 0L ||
            prefs.getInt(KEY_LEVEL, 1) > 1

    fun clearGuestMigrationFlag() {
        prefs.edit()
            .remove(KEY_GUEST_ANSWERED)
            .remove(KEY_GUEST_CORRECT)
            .remove(KEY_GUEST_SOLO_PTS)
            .remove(KEY_GUEST_MP_PTS)
            .remove(KEY_GUEST_SOLO_WINS)
            .remove(KEY_GUEST_SOLO_LOSSES)
            .remove(KEY_GUEST_BEST_STAGE)
            .apply()
    }

    // -------------------------------------------------------------------------
    // Daily Missions
    // -------------------------------------------------------------------------
    private fun ensureTodayBucket() {
        val today = todayKey()
        if (prefs.getString(KEY_DAY_KEY, "") != today) {
            prefs.edit()
                .putString(KEY_DAY_KEY, today)
                .putInt(KEY_TODAY_CORRECT, 0)
                .putInt(KEY_TODAY_MATCHES, 0)
                .putInt(KEY_TODAY_ADV_STAGE, 0)
                .putStringSet(KEY_CLAIMED_MISSIONS, emptySet())
                .apply()
        }
    }

    fun recordDailyPlay(correctDelta: Int, reachedStage: Int) {
        ensureTodayBucket()
        val prevCor = prefs.getInt(KEY_TODAY_CORRECT, 0)
        val prevMat = prefs.getInt(KEY_TODAY_MATCHES, 0)
        val prevStg = prefs.getInt(KEY_TODAY_ADV_STAGE, 0)
        prefs.edit()
            .putInt(KEY_TODAY_CORRECT, prevCor + correctDelta.coerceAtLeast(0))
            .putInt(KEY_TODAY_MATCHES, prevMat + 1)
            .putInt(KEY_TODAY_ADV_STAGE, maxOf(prevStg, reachedStage))
            .apply()
    }

    fun buildDailyMissions(
        todayCorrect: Int,
        todayMatches: Int,
        todayAdvStage: Int,
        claimedIds: Set<String>
    ): List<DailyMission> = listOf(
        DailyMission(
            id = "m_correct_5",
            title = "Pemanasan Cerdas",
            subtitle = "Jawab benar 5 soal hari ini",
            progress = todayCorrect.coerceAtMost(5),
            target = 5,
            rewardGold = 0L,
            rewardDiamonds = 0L,
            rewardXp = 30L,
            claimed = "m_correct_5" in claimedIds
        ),
        DailyMission(
            id = "m_match_2",
            title = "Pejuang Konsisten",
            subtitle = "Selesaikan 2 pertandingan hari ini",
            progress = todayMatches.coerceAtMost(2),
            target = 2,
            rewardGold = 0L,
            rewardDiamonds = 0L,
            rewardXp = 60L,
            claimed = "m_match_2" in claimedIds
        ),
        DailyMission(
            id = "m_stage_10",
            title = "Penakluk Stage 10",
            subtitle = "Capai minimal soal ke-10 di Adventur",
            progress = todayAdvStage.coerceAtMost(10),
            target = 10,
            rewardGold = 0L,
            rewardDiamonds = 0L,
            rewardXp = 100L,
            claimed = "m_stage_10" in claimedIds
        )
    )

    fun loadDailyMissions(): List<DailyMission> {
        ensureTodayBucket()
        val cor = prefs.getInt(KEY_TODAY_CORRECT, 0)
        val mat = prefs.getInt(KEY_TODAY_MATCHES, 0)
        val stg = prefs.getInt(KEY_TODAY_ADV_STAGE, 0)
        val claimed = prefs.getStringSet(KEY_CLAIMED_MISSIONS, emptySet()).orEmpty()
        return buildDailyMissions(cor, mat, stg, claimed)
    }

    fun markMissionClaimed(missionId: String) {
        ensureTodayBucket()
        val next = prefs.getStringSet(KEY_CLAIMED_MISSIONS, emptySet()).orEmpty().toMutableSet()
        next.add(missionId)
        prefs.edit().putStringSet(KEY_CLAIMED_MISSIONS, next).apply()
    }

    // -------------------------------------------------------------------------
    // Daily Login Streak (30-day cycle, resets at 07:00 WIB & every 30 days)
    // -------------------------------------------------------------------------
    fun canClaimDailyStreak(): Boolean = prefs.getString(KEY_STREAK_LAST_KEY, "") != todayKey()
    fun getStreakDay(): Int = prefs.getInt(KEY_STREAK_DAY, 0).coerceIn(0, 30)

    fun streakRewardForDay(day1Based: Int): Pair<Long, Long> = when (day1Based.coerceIn(1, 30)) {
        in 1..20 -> 2_000L to 0L
        in 21..29 -> 10_000L to 0L
        else -> 0L to 100L
    }

    fun claimDailyStreak(): Pair<Long, Long> {
        val current = getStreakDay()
        val nextDay = if (current >= 30) 1 else current + 1
        val (gold, diamonds) = streakRewardForDay(nextDay)
        prefs.edit()
            .putInt(KEY_STREAK_DAY, nextDay)
            .putString(KEY_STREAK_LAST_KEY, todayKey())
            .apply()
        return gold to diamonds
    }

    // -------------------------------------------------------------------------
    // Activity Notifications
    // -------------------------------------------------------------------------
    fun decodeNotificationList(encodedItems: List<String>): List<GameNotification> {
        if (encodedItems.isEmpty()) return emptyList()
        return encodedItems.mapNotNull { entry ->
            val parts = entry.split("::")
            if (parts.size >= 4) GameNotification(parts[0], parts[1], parts[2], parts[3]) else null
        }
    }

    fun loadNotifications(): List<GameNotification> {
        val raw = prefs.getString(KEY_NOTIFS, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return decodeNotificationList(raw.split("||"))
    }

    fun hasUnreadNotifications(): Boolean =
        prefs.getBoolean(KEY_HAS_UNREAD_NOTIFS, false)

    fun markNotificationsRead() {
        prefs.edit().putBoolean(KEY_HAS_UNREAD_NOTIFS, false).apply()
    }

    fun addNotification(title: String, detail: String) {
        val current = loadNotifications().filterNot { it.id == "welcome" }.toMutableList()
        val safeTitle = title.replace("::", " ").replace("||", " ")
        val safeDetail = detail.replace("::", " ").replace("||", " ")
        current.add(0, GameNotification(id = "n_${System.currentTimeMillis()}", safeTitle, safeDetail, nowClock()))
        val trimmed = current.take(MAX_NOTIFS)
        val encoded = trimmed.joinToString("||") { "${it.id}::${it.title}::${it.detail}::${it.timeLabel}" }
        prefs.edit()
            .putString(KEY_NOTIFS, encoded)
            .putBoolean(KEY_HAS_UNREAD_NOTIFS, true)
            .apply()
    }

    // -------------------------------------------------------------------------
    // Exclusive Cosmetics (Avatar Borders & Name Color Effects)
    // -------------------------------------------------------------------------
    fun getOwnedBorders(): Set<String> =
        prefs.getStringSet(KEY_OWNED_BORDERS, emptySet()).orEmpty().toSet()

    fun addOwnedBorder(borderId: String) {
        val next = getOwnedBorders().toMutableSet().apply { add(borderId) }
        prefs.edit().putStringSet(KEY_OWNED_BORDERS, next).apply()
    }

    fun getEquippedBorderId(): String? =
        prefs.getString(KEY_EQUIPPED_BORDER, null)?.takeIf { it.isNotBlank() }

    fun setEquippedBorderId(borderId: String?) {
        if (borderId.isNullOrBlank()) prefs.edit().remove(KEY_EQUIPPED_BORDER).apply()
        else prefs.edit().putString(KEY_EQUIPPED_BORDER, borderId).apply()
    }

    fun getOwnedNameColors(): Set<String> =
        prefs.getStringSet(KEY_OWNED_NAME_COLORS, emptySet()).orEmpty().toSet()

    fun addOwnedNameColor(colorId: String) {
        val next = getOwnedNameColors().toMutableSet().apply { add(colorId) }
        prefs.edit().putStringSet(KEY_OWNED_NAME_COLORS, next).apply()
    }

    fun getEquippedNameColorId(): String? =
        prefs.getString(KEY_EQUIPPED_NAME_COLOR, null)?.takeIf { it.isNotBlank() }

    fun setEquippedNameColorId(colorId: String?) {
        if (colorId.isNullOrBlank()) prefs.edit().remove(KEY_EQUIPPED_NAME_COLOR).apply()
        else prefs.edit().putString(KEY_EQUIPPED_NAME_COLOR, colorId).apply()
    }

    fun getOwnedNameBgs(): Set<String> =
        prefs.getStringSet(KEY_OWNED_NAME_BGS, emptySet()).orEmpty().toSet()

    fun addOwnedNameBg(bgId: String) {
        val next = getOwnedNameBgs().toMutableSet().apply { add(bgId) }
        prefs.edit().putStringSet(KEY_OWNED_NAME_BGS, next).apply()
    }

    fun getEquippedNameBgId(): String? =
        prefs.getString(KEY_EQUIPPED_NAME_BG, null)?.takeIf { it.isNotBlank() }

    fun setEquippedNameBgId(bgId: String?) {
        if (bgId.isNullOrBlank()) prefs.edit().remove(KEY_EQUIPPED_NAME_BG).apply()
        else prefs.edit().putString(KEY_EQUIPPED_NAME_BG, bgId).apply()
    }

    // -------------------------------------------------------------------------
    // Redeem Codes (one-time per device/account)
    // -------------------------------------------------------------------------
    private fun redeemedKeyFor(uid: String?): String =
        if (uid.isNullOrBlank()) KEY_REDEEMED_CODES else "${KEY_REDEEMED_CODES}_$uid"

    fun getRedeemedCodes(uid: String? = null): Set<String> =
        prefs.getStringSet(redeemedKeyFor(uid), emptySet()).orEmpty().toSet()

    fun isCodeRedeemed(rawCode: String, uid: String? = null): Boolean {
        val clean = rawCode.trim().uppercase(Locale.ROOT)
        return clean in getRedeemedCodes(uid)
    }

    fun lookupRedeemCode(rawCode: String): RedeemCodeReward? {
        val clean = rawCode.trim().uppercase(Locale.ROOT)
        return redeemCatalog[clean]
    }

    fun markCodeRedeemed(rawCode: String, uid: String? = null) {
        val clean = rawCode.trim().uppercase(Locale.ROOT)
        val key = redeemedKeyFor(uid)
        val next = prefs.getStringSet(key, emptySet()).orEmpty().toMutableSet().apply { add(clean) }
        prefs.edit().putStringSet(key, next).apply()
    }

    // -------------------------------------------------------------------------
    // Tournament Registration Lock (prevents re-entering until tournament starts)
    // -------------------------------------------------------------------------
    fun markTournamentRegistered(weekKey: String, uid: String) {
        if (weekKey.isBlank() || uid.isBlank()) return
        prefs.edit().putBoolean("${KEY_TOURNAMENT_REG_PREFIX}${weekKey}_$uid", true).apply()
    }

    fun isTournamentRegistered(weekKey: String, uid: String): Boolean {
        if (weekKey.isBlank() || uid.isBlank()) return false
        return prefs.getBoolean("${KEY_TOURNAMENT_REG_PREFIX}${weekKey}_$uid", false)
    }

    // -------------------------------------------------------------------------
    // Adventure 6-Question Luxury Medal
    // -------------------------------------------------------------------------
    private fun advMedalKeyFor(uid: String?): String =
        if (uid.isNullOrBlank()) KEY_ADV_MEDAL_6 else "${KEY_ADV_MEDAL_6}_$uid"

    fun hasAdventureMedal6(uid: String? = null): Boolean =
        prefs.getBoolean(advMedalKeyFor(uid), false)

    fun unlockAdventureMedal6(uid: String? = null) {
        prefs.edit().putBoolean(advMedalKeyFor(uid), true).apply()
    }
}
