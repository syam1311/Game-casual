package com.example.data

import kotlin.random.Random

object QuizBank {

    const val ADVENTURE_TOTAL_QUESTIONS = 500

    /**
     * Builds a 500-question Adventure session covering ALL 13 subjects with exact difficulty curve:
     *  - 1..10   : VERY_EASY (Sangat Mudah)
     *  - 11..20  : MEDIUM (Sedang)
     *  - 21..100 : HARD (Sulit)
     *  - 101..500: VERY_HARD (Sangat Sulit)
     *
     * Filters out [seenIds] first and deduplicates exact question text so every Adventure
     * restart delivers fresh, non-repeating questions.
     */
    /** Shuffles A/B/C/D options randomly and remaps [QuizQuestion.correctIndex] accurately. */
    fun shuffleOptions(q: QuizQuestion, rng: Random): QuizQuestion {
        val indexed = q.options.mapIndexed { idx, text -> idx to text }.shuffled(rng)
        val newCorrect = indexed.indexOfFirst { it.first == q.correctIndex }.coerceAtLeast(0)
        return q.copy(
            options = indexed.map { it.second },
            correctIndex = newCorrect
        )
    }

    /** Slightly enriches very short prompts into richer, clearer Indonesian quiz questions. */
    private fun enrichQuestion(q: QuizQuestion): QuizQuestion {
        val trimmed = q.question.trim()
        if (trimmed.length >= 62) return q
        val prefix = when (q.subject) {
            SubjectType.MATEMATIKA -> "Perhatikan perhitungan berikut dengan saksama: "
            SubjectType.IPA -> "Berdasarkan konsep ilmu pengetahuan alam, "
            SubjectType.IPS -> "Dalam kajian ilmu pengetahuan sosial dan kehidupan masyarakat, "
            SubjectType.BAHASA_INDONESIA -> "Sesuai kaidah tata bahasa Indonesia yang baik dan benar, "
            SubjectType.BAHASA_INGGRIS -> "Choose the most accurate answer for the following prompt: "
            SubjectType.INFORMATIKA -> "Dalam dasar teknologi dan ilmu komputer modern, "
            SubjectType.SEJARAH_ISLAM -> "Dalam catatan sejarah peradaban Islam klasik, "
            SubjectType.SEJARAH_UMUM -> "Berdasarkan fakta peristiwa sejarah dunia dan nasional, "
            SubjectType.PKN -> "Berdasarkan nilai kebangsaan dan tata negara Indonesia, "
            SubjectType.PENJASKES -> "Dalam prinsip kebugaran jasmani dan olahraga yang benar, "
            SubjectType.SENI_BUDAYA -> "Dalam apresiasi seni dan kekayaan budaya Nusantara, "
            SubjectType.ALQURAN_HADITS -> "Berdasarkan pemahaman dasar Al-Qur'an dan Hadits, "
            SubjectType.FIKIH -> "Menurut ketentuan hukum fikih dalam ibadah sehari-hari, "
        }
        val lowered = if (q.subject == SubjectType.BAHASA_INGGRIS || trimmed.startsWith("ASEAN") || trimmed.startsWith("KPK")) {
            trimmed
        } else {
            trimmed.replaceFirstChar { it.lowercase() }
        }
        return q.copy(question = prefix + lowered)
    }

    fun buildAdventure500(
        seenIds: Set<String> = emptySet(),
        seed: Long = System.nanoTime()
    ): List<QuizQuestion> {
        val rng = Random(seed)
        val result = ArrayList<QuizQuestion>(ADVENTURE_TOTAL_QUESTIONS)
        val usedTexts = HashSet<String>(ADVENTURE_TOTAL_QUESTIONS * 2)
        val usedIds = HashSet<String>(ADVENTURE_TOTAL_QUESTIONS * 2)

        val tiers = listOf(
            Difficulty.VERY_EASY to 10,
            Difficulty.MEDIUM to 10,
            Difficulty.HARD to 79,
            Difficulty.VERY_HARD to 401
        )

        var subjectCursor = rng.nextInt(SubjectType.all.size)
        val subjectOrder = SubjectType.all.shuffled(rng)
        var procCounter = rng.nextInt(1, 50000)

        for ((difficulty, quota) in tiers) {
            var addedForTier = 0

            // 1. Prefer unseen curated questions for this difficulty first
            val unseenCurated = curatedQuestions
                .filter { it.difficulty == difficulty && it.id !in seenIds }
                .shuffled(rng)

            for (q in unseenCurated) {
                if (addedForTier >= quota) break
                val norm = q.question.trim().lowercase()
                if (usedIds.add(q.id) && usedTexts.add(norm)) {
                    result.add(shuffleOptions(enrichQuestion(q), rng))
                    addedForTier++
                }
            }

            // 2. Fill remaining quota with fresh, unique procedural questions spread across all 13 subjects
            var attempts = 0
            while (addedForTier < quota && attempts < quota * 40) {
                attempts++
                val subject = subjectOrder[subjectCursor % subjectOrder.size]
                subjectCursor++
                val candidate = QuizProceduralBank.generate(subject, difficulty, rng, procCounter++)
                val norm = candidate.question.trim().lowercase()
                if (candidate.id in seenIds && attempts < quota * 8) continue
                if (usedIds.add(candidate.id) && usedTexts.add(norm)) {
                    result.add(shuffleOptions(enrichQuestion(candidate), rng))
                    addedForTier++
                }
            }

            // 3. Absolute safety fallback: generate guaranteed-unique math variants if text pool exhausted
            var fallback = 0
            while (addedForTier < quota) {
                fallback++
                val mathQ = QuizProceduralBank.generate(SubjectType.MATEMATIKA, difficulty, rng, procCounter + fallback * 17)
                val norm = mathQ.question.trim().lowercase()
                if (usedTexts.add(norm)) {
                    result.add(shuffleOptions(enrichQuestion(mathQ.copy(id = "fb_${difficulty.id}_${seed}_${fallback}")), rng))
                    addedForTier++
                }
            }
        }

        return result
    }

    /**
     * Builds deterministic Multiplayer questions from [activeSubjects] using shared [seed]
     * so Host and Guest receive the exact same question sequence (options shuffled independently per run).
     */
    fun buildMultiplayerQuestions(
        activeSubjects: List<SubjectType>,
        count: Int,
        seed: Long
    ): List<QuizQuestion> {
        val poolSubjects = if (activeSubjects.isEmpty()) SubjectType.all else activeSubjects
        val rng = Random(seed)
        val optionRng = Random(System.nanoTime())
        val safeCount = count.coerceIn(1, 20)
        val result = ArrayList<QuizQuestion>(safeCount)
        val usedTexts = HashSet<String>()

        val curatedPool = curatedQuestions
            .filter { it.subject in poolSubjects }
            .shuffled(rng)

        for (q in curatedPool) {
            if (result.size >= safeCount) break
            if (usedTexts.add(q.question.trim().lowercase())) {
                result.add(shuffleOptions(enrichQuestion(q), optionRng))
            }
        }

        var idx = rng.nextInt(1, 90000)
        var attempts = 0
        while (result.size < safeCount && attempts < safeCount * 30) {
            attempts++
            val subj = poolSubjects[rng.nextInt(poolSubjects.size)]
            val diff = when (result.size) {
                in 0..2 -> Difficulty.VERY_EASY
                in 3..5 -> Difficulty.MEDIUM
                in 6..8 -> Difficulty.HARD
                else -> Difficulty.VERY_HARD
            }
            val q = QuizProceduralBank.generate(subj, diff, rng, idx++)
            if (usedTexts.add(q.question.trim().lowercase())) {
                result.add(shuffleOptions(enrichQuestion(q), optionRng))
            }
        }

        return result
    }
}
