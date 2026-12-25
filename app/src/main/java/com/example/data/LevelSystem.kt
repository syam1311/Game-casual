package com.example.data

/**
 * EduLegends Level 1–120 progression system.
 * - Max level: 120 ("Transenden")
 * - Starting level: 1 ("Amatir")
 * - Reward per level gained: +10,000 Gold & +10 Diamonds
 * - Adventur win-rate: 1–500 questions => 0.2%–100.0%
 */
object LevelSystem {
    const val MAX_LEVEL = 120
    const val MANDATORY_LINK_LEVEL = 3
    const val REWARD_GOLD_PER_LEVEL = 10_000L
    const val REWARD_DIAMOND_PER_LEVEL = 10L
    const val XP_PER_CORRECT = 35L
    const val XP_MATCH_COMPLETE = 25L

    private val LEVEL_NAMES: List<String> = listOf(
        // 1–10
        "Amatir", "Pemula", "Murid", "Perintis", "Pembelajar",
        "Peneliti Muda", "Penjelajah", "Pengembara", "Kandidat", "Pelajar Handal",
        // 11–20
        "Cendekia Muda", "Pengamat", "Pencari Ilmu", "Pemikir", "Penalar",
        "Pejuang Kuis", "Petarung", "Penantang", "Pemberani", "Penakluk Soal",
        // 21–30
        "Ahli Strategi", "Taktisi", "Penguji", "Analis", "Detektif Ilmu",
        "Penjaga Arsip", "Pustakawan", "Kolektor Fakta", "Pengurai Teori", "Pakar Muda",
        // 31–40
        "Cendekiawan", "Kandidat Master", "Kesatria Ilmu", "Paladin Pena", "Valkyrie Logika",
        "Penjaga Nalar", "Pahlawan Arena", "Jawara Lokal", "Bintang Kelas", "Juara Muda",
        // 41–50
        "Penguasa MTK", "Penguasa Sains", "Penguasa Sejarah", "Penguasa Bahasa", "Penguasa Logika",
        "Komandan Kuis", "Kapten Arena", "Jenderal Nalar", "Penakluk Pulau", "Legenda Muda",
        // 51–60
        "Master Perunggu", "Master Perak", "Master Emas", "Master Platinum", "Master Berlian",
        "Grand Cendekia", "Arch Scholar", "Guru Muda", "Mentor Utama", "Pembimbing",
        // 61–70
        "Pendekar Nalar", "Pendekar Aksara", "Pendekar Angka", "Pendekar Waktu", "Pendekar Dunia",
        "Raja Taktik", "Ratu Logika", "Bangsawan Ilmu", "Duke Pengetahuan", "Earl Strategi",
        // 71–80
        "Orakel Muda", "Peramal Jawaban", "Penyelam Ilmu", "Arsitek Pikir", "Alkemis Kata",
        "Astronom Nalar", "Filosof", "Ilmuwan Agung", "Professor", "Dekan Arena",
        // 81–90
        "Juara Provinsi", "Juara Nasional", "Bintang Nusantara", "Duta Cerdas", "Ikon Arena",
        "Penakluk Nusantara", "Dominator", "Imperator", "Kaisar Kuis", "Maharaja Ilmu",
        // 91–100
        "Mythic Scholar", "Mythic Tactician", "Mythic Strategist", "Mythic Master", "Mythic Grand",
        "Titan Nalar", "Leviathan Logika", "Phoenix Ilmu", "Garuda Emas", "Legenda Abadi",
        // 101–110
        "Ascendant I", "Ascendant II", "Ascendant III", "Astral Thinker", "Nebula Mind",
        "Supernova", "Galaksi Cerdas", "Kosmos Nalar", "Sovereign", "Supreme Mind",
        // 111–120
        "Celestial", "Eternal Sage", "Immortal Genius", "Apex Legend", "Omega Scholar",
        "Primordial", "Divina", "Infinity Mind", "Abadi", "Transenden"
    )

    fun nameForLevel(level: Int): String {
        val idx = (level.coerceIn(1, MAX_LEVEL) - 1)
        return LEVEL_NAMES.getOrElse(idx) { "Transenden" }
    }

    /** Easy, brisk XP curve so Level 3 is reached quickly and climbing to 120 stays fun. */
    fun xpForNextLevel(level: Int): Long {
        if (level >= MAX_LEVEL) return Long.MAX_VALUE
        val safe = level.coerceIn(1, MAX_LEVEL - 1)
        return (80L + (safe - 1) * 18L).coerceAtMost(550L)
    }

    data class LevelProgress(
        val level: Int,
        val xpInLevel: Long,
        val xpNeeded: Long,
        val title: String,
        val levelsGained: Int,
        val rewardGold: Long,
        val rewardDiamonds: Long
    )

    fun addXp(currentLevel: Int, currentXp: Long, gainedXp: Long): LevelProgress {
        var lvl = currentLevel.coerceIn(1, MAX_LEVEL)
        var xp = (currentXp + gainedXp).coerceAtLeast(0L)
        var gainedLevels = 0

        while (lvl < MAX_LEVEL) {
            val need = xpForNextLevel(lvl)
            if (xp >= need) {
                xp -= need
                lvl++
                gainedLevels++
            } else {
                break
            }
        }
        if (lvl >= MAX_LEVEL) {
            xp = 0L
        }
        return LevelProgress(
            level = lvl,
            xpInLevel = xp,
            xpNeeded = if (lvl >= MAX_LEVEL) 1L else xpForNextLevel(lvl),
            title = nameForLevel(lvl),
            levelsGained = gainedLevels,
            rewardGold = gainedLevels * REWARD_GOLD_PER_LEVEL,
            rewardDiamonds = gainedLevels * REWARD_DIAMOND_PER_LEVEL
        )
    }

    /**
     * Adventur win-rate percentage mapped strictly across 1–500 questions (500 without mistake = 100%).
     * If mistakes occurred (e.g., 9 right out of 10 answered), adjusts proportionally out of 500.
     */
    fun adventurWinRatePercent(
        bestStage: Long,
        totalCorrect: Long = bestStage,
        totalAnswered: Long = bestStage
    ): Float {
        val stage = bestStage.coerceIn(0L, 500L)
        if (stage == 0L) return 0f
        val effectiveCorrect = if (totalAnswered > 0L) {
            val accuracyRatio = (totalCorrect.toFloat() / totalAnswered.toFloat()).coerceIn(0f, 1f)
            stage * accuracyRatio
        } else {
            stage.toFloat()
        }
        return ((effectiveCorrect * 100f) / 500f).coerceIn(0f, 100f)
    }

    /** Timer duration for Adventur: 15s for Q1–49, 20s for Q50–99, 30s for Q100–500. */
    fun adventurDurationMs(questionNumber1Based: Int): Long = when {
        questionNumber1Based >= 100 -> 30_000L
        questionNumber1Based >= 50 -> 20_000L
        else -> 15_000L
    }
}
