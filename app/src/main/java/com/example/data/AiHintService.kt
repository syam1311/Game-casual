package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiHintService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class AiFriendHint(
    val percentages: List<Int>,
    val note: String
)

/**
 * Generates realistic friend-poll percentages via Firebase AI Logic (Gemini).
 * Percentages never guarantee 100% accuracy so gameplay stays challenging and fun.
 */
object AiHintService {

    private val hintSchema = Schema.obj(
        properties = mapOf(
            "pctA" to Schema.integer(description = "Percentage vote for option A (0..85)"),
            "pctB" to Schema.integer(description = "Percentage vote for option B (0..85)"),
            "pctC" to Schema.integer(description = "Percentage vote for option C (0..85)"),
            "pctD" to Schema.integer(description = "Percentage vote for option D (0..85)"),
            "note" to Schema.string(description = "Short friendly Indonesian opinion sentence")
        )
    )

    private fun hintConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = hintSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = hintConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = hintConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary AI model hit transient error; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun getFriendPercentages(question: QuizQuestion): Result<AiFriendHint> = try {
        val optionsText = question.options.mapIndexed { i, opt ->
            val letter = listOf("A", "B", "C", "D").getOrElse(i) { "$i" }
            "$letter. $opt"
        }.joinToString("\n")

        val prompt = """
            Kamu mensimulasikan voting/opini dari 100 teman pemain dalam game kuis EduLegends (Bahasa Indonesia).
            Mata pelajaran: ${question.subject.label} (tingkat: ${question.difficulty.label}).
            Pertanyaan: ${question.question}
            Pilihan:
            $optionsText

            Aturan WAJIB:
            1. Berikan persentase Voting A/B/C/D (pctA, pctB, pctC, pctD) yang totalnya mendekati 100%.
            2. JANGAN pernah memberi 100% pada satu pilihan. Maksimal persentase tertinggi adalah 78%.
            3. Simulasikan opini manusia yang alami: kadang mayoritas teman benar, namun pada soal Sulit/Sangat Sulit opini teman bisa terpecah atau bahkan keliru (tidak selalu akurat).
            4. Berikan field "note": 1 kalimat singkat santai ala teman dalam Bahasa Indonesia.
        """.trimIndent()

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            Result.failure(IllegalStateException("Respons AI kosong. Coba lagi."))
        } else {
            val obj = JSONObject(jsonText)
            val raw = listOf(
                obj.optInt("pctA", 25).coerceIn(1, 85),
                obj.optInt("pctB", 25).coerceIn(1, 85),
                obj.optInt("pctC", 25).coerceIn(1, 85),
                obj.optInt("pctD", 25).coerceIn(1, 85)
            )
            // Normalize strictly to sum == 100 and cap max at 82% (never 100% certain!)
            val sum = raw.sum().coerceAtLeast(1)
            val scaled = raw.map { ((it * 100) / sum).coerceIn(2, 82) }.toMutableList()
            val diff = 100 - scaled.sum()
            if (diff != 0) {
                val targetIdx = if (diff > 0) {
                    scaled.indices.minByOrNull { scaled[it] } ?: 0
                } else {
                    scaled.indices.maxByOrNull { scaled[it] } ?: 0
                }
                scaled[targetIdx] = (scaled[targetIdx] + diff).coerceIn(1, 85)
            }
            val note = obj.optString("note", "Beberapa teman punya pendapat berbeda!")
                .trim()
                .ifBlank { "Beberapa teman punya pendapat berbeda!" }
            Result.success(AiFriendHint(percentages = scaled, note = note))
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI friend hint timed out", e)
        Result.failure(IllegalStateException("Waktu permintaan AI habis. Periksa koneksi."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to generate AI friend hint", e)
        Result.failure(e)
    }
}
