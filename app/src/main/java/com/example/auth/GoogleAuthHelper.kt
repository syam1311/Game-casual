package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** Upgrades small Google avatar thumbnails (e.g. =s96-c) to crisp HD (=s256-c). */
fun normalizeGooglePhotoUrl(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isBlank()) return ""
    val upgraded = if (trimmed.contains("googleusercontent.com", ignoreCase = true)) {
        trimmed.replace(Regex("=s\\d+(-c)?$"), "=s256-c")
    } else {
        trimmed
    }
    return upgraded.take(500)
}

/** Persists the Google account's display name & photo URI onto FirebaseUser when available. */
private suspend fun syncGoogleProfileToFirebaseUser(
    user: FirebaseUser,
    googleCred: GoogleIdTokenCredential
): String {
    val photo = normalizeGooglePhotoUrl(googleCred.profilePictureUri?.toString())
    val name = googleCred.displayName?.trim().orEmpty()
    val currentPhoto = normalizeGooglePhotoUrl(user.photoUrl?.toString())

    if ((photo.isNotBlank() && currentPhoto != photo) ||
        (name.isNotBlank() && user.displayName.isNullOrBlank())
    ) {
        try {
            val req = userProfileChangeRequest {
                if (photo.isNotBlank()) photoUri = Uri.parse(photo)
                if (name.isNotBlank() && user.displayName.isNullOrBlank()) displayName = name
            }
            user.updateProfile(req).await()
        } catch (e: Exception) {
            Log.w("Auth", "Failed to update FirebaseUser profile photo: ${e.message}")
        }
    }
    return photo.ifBlank { currentPhoto }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: (googlePhotoUrl: String) -> Unit,
    onUnauthenticated: () -> Unit
) {
    val existing = Firebase.auth.currentUser
    if (existing != null) {
        val fromProvider = existing.providerData
            .firstOrNull { it.providerId == "google.com" && it.photoUrl != null }
            ?.photoUrl?.toString()
        onAuthSuccess(normalizeGooglePhotoUrl(existing.photoUrl?.toString().orEmpty().ifBlank { fromProvider.orEmpty() }))
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val authRes = Firebase.auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(googleCred.idToken, null)
                ).await()
                val syncedPhoto = authRes.user?.let { syncGoogleProfileToFirebaseUser(it, googleCred) }.orEmpty()
                onAuthSuccess(syncedPhoto)
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: (googlePhotoUrl: String) -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Tidak dapat membuka Google Sign-In di luar konteks Activity.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Konfigurasi Google Sign-In tidak ditemukan.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val authRes = Firebase.auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(googleCred.idToken, null)
                ).await()
                val syncedPhoto = authRes.user?.let { syncGoogleProfileToFirebaseUser(it, googleCred) }.orEmpty()
                onAuthSuccess(syncedPhoto)
            } else {
                onAuthError("Tipe kredensial tidak didukung.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Gagal masuk dengan Google. Coba lagi.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
