package com.example.auth

import android.content.Context
import android.net.Uri
import android.util.Log
import android.util.Patterns
import com.google.firebase.Firebase
import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * Real Firebase Email Verification Link helper (no signInWithEmailAndPassword, no signInAnonymously,
 * and zero fake/hardcoded OTP codes).
 *
 * Requires "Email/Password -> Email link (passwordless sign-in)" to be enabled in the Firebase Console
 * for the project to actually deliver verification emails.
 */
class EmailProviderDisabledException(message: String) : IllegalStateException(message)

object EmailAuthHelper {

    private const val PREFS_NAME = "syntak_email_auth"
    private const val KEY_PENDING_EMAIL = "pending_email"

    /** Active deployed application hosts (replaces unhosted *.firebaseapp.com site). */
    const val ACTIVE_APP_HOST = "ais-pre-3zxs45g7i2qrkioslipwcl-189676745608.asia-east1.run.app"
    const val ACTIVE_DEV_HOST = "ais-dev-3zxs45g7i2qrkioslipwcl-189676745608.asia-east1.run.app"
    const val CONTINUE_URL = "https://$ACTIVE_APP_HOST/email-verify"

    fun isSignInLink(rawLink: String?): Boolean {
        val link = rawLink?.trim().orEmpty()
        if (link.isEmpty()) return false
        return try {
            Firebase.auth.isSignInWithEmailLink(link)
        } catch (_: Exception) {
            false
        }
    }

    fun extractEmailHintFromLink(rawLink: String): String {
        return try {
            val uri = Uri.parse(rawLink.trim())
            val direct = uri.getQueryParameter("email")?.trim().orEmpty()
            if (isValidEmail(direct)) return direct
            val continueParam = uri.getQueryParameter("continueUrl")?.trim().orEmpty()
            if (continueParam.isNotEmpty()) {
                val nested = Uri.parse(continueParam).getQueryParameter("email")?.trim().orEmpty()
                if (isValidEmail(nested)) return nested
            }
            ""
        } catch (_: Exception) {
            ""
        }
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()
    }

    fun getPendingEmail(context: Context): String =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PENDING_EMAIL, "")
            .orEmpty()

    fun savePendingEmail(context: Context, email: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PENDING_EMAIL, email.trim())
            .apply()
    }

    fun clearPendingEmail(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_PENDING_EMAIL)
            .apply()
    }

    fun generateRandomGuestName(): String {
        val prefixes = listOf(
            "Satria", "Garuda", "Nusantara", "Bintang", "Kilat",
            "Bayangan", "Prajurit", "Langit", "Arjuna", "Srikandi"
        )
        val prefix = prefixes.random()
        val num = Random.nextInt(1000, 9999)
        return "${prefix}_$num"
    }

    suspend fun sendVerificationEmail(context: Context, email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Format email tidak valid."))
        }
        return try {
            val continueUri = Uri.parse(CONTINUE_URL).buildUpon()
                .appendQueryParameter("email", cleanEmail)
                .build()
                .toString()
            val actionSettings = ActionCodeSettings.newBuilder()
                .setUrl(continueUri)
                .setHandleCodeInApp(true)
                .setAndroidPackageName(context.packageName, true, "1")
                .build()
            Firebase.auth.sendSignInLinkToEmail(cleanEmail, actionSettings).await()
            savePendingEmail(context, cleanEmail)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthException) {
            val raw = e.localizedMessage.orEmpty()
            val isDisabled = e.errorCode == "ERROR_OPERATION_NOT_ALLOWED" ||
                raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                raw.contains("operation is not allowed", ignoreCase = true)
            if (isDisabled) {
                Log.w("EmailAuth", "Email Link provider is disabled in Firebase Console (${e.errorCode}).")
                Result.failure(
                    EmailProviderDisabledException(
                        "Login Email belum aktif di Firebase Console proyek gen-lang-client-0268030836. " +
                            "Aktifkan di Authentication → Sign-in method → Email/Password → Email link, atau masuk dengan Google di bawah."
                    )
                )
            } else {
                val friendly = mapEmailAuthError(raw)
                Result.failure(IllegalStateException(friendly))
            }
        } catch (e: Exception) {
            val raw = e.localizedMessage.orEmpty()
            val isDisabled = raw.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
                raw.contains("operation is not allowed", ignoreCase = true)
            if (isDisabled) {
                Log.w("EmailAuth", "Email Link provider is disabled in Firebase Console.")
                Result.failure(
                    EmailProviderDisabledException(
                        "Login Email belum aktif di Firebase Console proyek gen-lang-client-0268030836. " +
                            "Aktifkan di Authentication → Sign-in method → Email/Password → Email link, atau masuk dengan Google di bawah."
                    )
                )
            } else {
                val friendly = mapEmailAuthError(raw)
                Result.failure(IllegalStateException(friendly))
            }
        }
    }

    private fun mapEmailAuthError(raw: String): String = when {
        raw.contains("UNAUTHORIZED_DOMAIN", ignoreCase = true) ||
            raw.contains("INVALID_CONTINUE_URI", ignoreCase = true) ||
            raw.contains("Domain not allowlisted", ignoreCase = true) ->
            "Tambahkan domain \"$ACTIVE_APP_HOST\" di Firebase Console → Authentication → Settings → Authorized domains."
        raw.contains("INVALID_ACTION_CODE", ignoreCase = true) ||
            raw.contains("EXPIRED_OOB_CODE", ignoreCase = true) ||
            raw.contains("expired", ignoreCase = true) ->
            "Tautan verifikasi sudah kedaluwarsa atau sudah pernah digunakan. Silakan kirim tautan baru."
        raw.contains("INVALID_EMAIL", ignoreCase = true) ->
            "Format alamat email tidak valid."
        else -> raw.ifBlank { "Gagal mengirim kode/tautan verifikasi ke email." }
    }

    suspend fun verifyEmailLink(context: Context, email: String, rawLinkOrCode: String): Result<FirebaseUser> {
        val cleanEmail = email.trim()
        val link = rawLinkOrCode.trim()
        if (!isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Email tidak valid."))
        }
        if (!Firebase.auth.isSignInWithEmailLink(link)) {
            return Result.failure(
                IllegalArgumentException("Masukkan tautan verifikasi lengkap yang dikirim ke email kamu.")
            )
        }
        return try {
            val result = Firebase.auth.signInWithEmailLink(cleanEmail, link).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Verifikasi gagal, coba lagi."))
            clearPendingEmail(context)
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = mapEmailAuthError(e.localizedMessage.orEmpty())
            Result.failure(IllegalStateException(msg))
        }
    }

    suspend fun updateDisplayName(user: FirebaseUser, name: String): Result<Unit> {
        val clean = name.trim()
        if (clean.length < 2) {
            return Result.failure(IllegalArgumentException("Nama minimal 2 karakter."))
        }
        return try {
            val req = userProfileChangeRequest { displayName = clean }
            user.updateProfile(req).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Gagal menyimpan nama pemain."))
        }
    }
}
