package com.example.data

import android.content.Context
import com.example.R
import com.example.auth.normalizeGooglePhotoUrl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

data class PagedResult<T>(
    val items: List<T>,
    val lastSnapshot: DocumentSnapshot?,
    val hasMore: Boolean
)

class EduRepository(context: Context) {

    companion object {
        const val PAGE_SIZE = 15L
        private const val ROOM_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    )
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val usersCol get() = db.collection("users")
    private val leaderboardCol get() = db.collection("leaderboard")
    private val friendshipsCol get() = db.collection("friendships")
    private val tournamentsCol get() = db.collection("tournaments")
    private val roomsCol get() = db.collection("rooms")
    private val broadcastsCol get() = db.collection("broadcasts")
    private val liveSessionsCol get() = db.collection("live_sessions")
    private val profileMutex = Mutex()

    private fun safeName(user: FirebaseUser): String {
        val raw = user.displayName?.trim().takeUnless { it.isNullOrEmpty() }
            ?: user.email?.substringBefore("@")?.trim().takeUnless { it.isNullOrEmpty() }
            ?: "Petualang"
        return raw.take(50)
    }

    private fun safeEmail(user: FirebaseUser): String {
        val raw = user.email?.trim().takeUnless { it.isNullOrEmpty() } ?: "user@example.com"
        return raw.take(120)
    }

    private fun safePhotoUrl(user: FirebaseUser, preferredUrl: String = ""): String {
        val candidate = preferredUrl.takeIf { it.isNotBlank() }
            ?: user.photoUrl?.toString()?.takeIf { it.isNotBlank() }
            ?: user.providerData
                .firstOrNull { it.providerId == "google.com" && !it.photoUrl?.toString().isNullOrBlank() }
                ?.photoUrl?.toString()
            ?: user.providerData
                .firstOrNull { !it.photoUrl?.toString().isNullOrBlank() }
                ?.photoUrl?.toString()
            ?: ""
        return normalizeGooglePhotoUrl(candidate)
    }

    private fun generatePlayerId(): String =
        Random.nextInt(10_000_000, 100_000_000).toString()

    private fun isValidPlayerId(pid: String?): Boolean =
        pid != null && pid.length == 8 && pid.all { it in '0'..'9' }

    private fun sanitizeSubjectIds(subjectIds: List<String>, isRandom: Boolean): List<String> {
        if (isRandom) return SubjectType.all.map { it.id }.shuffled()
        val valid = SubjectType.fromIds(subjectIds).map { it.id }.distinct()
        return if (valid.size >= 2) valid.take(13) else SubjectType.all.map { it.id }.shuffled()
    }

    suspend fun ensureUserProfile(user: FirebaseUser, preferredPhotoUrl: String = ""): Result<UserProfile> = profileMutex.withLock {
        var currentOp = OperationType.GET
        try {
            val userDocRef = usersCol.document(user.uid)
            val lbDocRef = leaderboardCol.document(user.uid)

            val (userSnap, lbSnap) = coroutineScope {
                val u = async { userDocRef.get().await() }
                val l = async { lbDocRef.get().await() }
                u.await() to l.await()
            }

            val existingUserPid = userSnap.getString("playerId")
            val existingLbPid = lbSnap.getString("playerId")
            val resolvedPlayerId = when {
                isValidPlayerId(existingUserPid) -> existingUserPid!!
                isValidPlayerId(existingLbPid) -> existingLbPid!!
                else -> generatePlayerId()
            }

            val displayName = userSnap.getString("displayName")?.takeIf { it.isNotBlank() }?.take(50)
                ?: safeName(user)
            val displayNameLower = displayName.trim().lowercase()
            val photoUrl = safePhotoUrl(user, preferredPhotoUrl).ifBlank {
                normalizeGooglePhotoUrl(userSnap.getString("photoUrl"))
            }

            val existingSoloPts = (userSnap.getLong("soloPoints") ?: 0L).coerceIn(0L, 1_000_000L)
            val existingMpPts = (userSnap.getLong("multiplayerPoints") ?: 0L).coerceIn(0L, 1_000_000L)
            val existingTotalPts = existingSoloPts + existingMpPts
            val existingSoloWins = (userSnap.getLong("soloWins") ?: 0L).coerceIn(0L, 100_000L)
            val existingSoloLosses = (userSnap.getLong("soloLosses") ?: 0L).coerceIn(0L, 100_000L)
            val existingMpWins = (userSnap.getLong("mpWins") ?: 0L).coerceIn(0L, 100_000L)
            val existingMpLosses = (userSnap.getLong("mpLosses") ?: 0L).coerceIn(0L, 100_000L)
            val existingBestStage = (userSnap.getLong("bestStage") ?: 0L).coerceIn(0L, 500L)
            val existingAnswered = (userSnap.getLong("totalQuizAnswered") ?: 0L).coerceIn(0L, 10_000_000L)
            val existingCorrect = (userSnap.getLong("totalQuizCorrect") ?: 0L).coerceIn(0L, existingAnswered)

            val existingGold = (userSnap.getLong("gold") ?: ShopCatalog.STARTER_GOLD).coerceIn(0L, 100_000_000L)
            val existingDiamonds = (userSnap.getLong("diamonds") ?: ShopCatalog.STARTER_DIAMONDS).coerceIn(0L, 10_000_000L)
            val existing5050 = (userSnap.getLong("itemFiftyFifty") ?: 0L).coerceIn(0L, ShopCatalog.MAX_FIFTY_FIFTY)
            val existingAi = (userSnap.getLong("itemAiFriend") ?: 0L).coerceIn(0L, ShopCatalog.MAX_AI_FRIEND)
            val existingAuto = (userSnap.getLong("itemAutoAnswer") ?: 0L).coerceIn(0L, ShopCatalog.MAX_AUTO_ANSWER)
            val existingWinPerm = userSnap.getBoolean("winnerEffectPermanent") ?: false
            val existingWinExp = (userSnap.getLong("winnerEffectExpiresAtMs") ?: 0L).coerceAtLeast(0L)
            val existingEntPerm = userSnap.getBoolean("entryEffectPermanent") ?: false
            val existingEntExp = (userSnap.getLong("entryEffectExpiresAtMs") ?: 0L).coerceAtLeast(0L)

            val needsUser = !userSnap.exists()
            val needsUserMigration = userSnap.exists() && (
                !isValidPlayerId(existingUserPid) ||
                    userSnap.getString("displayNameLower").isNullOrBlank() ||
                    userSnap.getLong("gold") == null ||
                    userSnap.getLong("diamonds") == null ||
                    userSnap.getLong("itemFiftyFifty") == null ||
                    userSnap.getLong("itemAiFriend") == null ||
                    userSnap.getLong("itemAutoAnswer") == null ||
                    userSnap.getBoolean("winnerEffectPermanent") == null ||
                    userSnap.getLong("winnerEffectExpiresAtMs") == null ||
                    userSnap.getBoolean("entryEffectPermanent") == null ||
                    userSnap.getLong("entryEffectExpiresAtMs") == null ||
                    userSnap.getLong("soloPoints") == null ||
                    userSnap.getLong("totalPoints") != existingTotalPts
                )
            val needsUserPhotoSync = userSnap.exists() &&
                photoUrl.isNotBlank() &&
                userSnap.getString("photoUrl").orEmpty() != photoUrl
            val needsLbPhotoSync = lbSnap.exists() &&
                photoUrl.isNotBlank() &&
                lbSnap.getString("photoUrl").orEmpty() != photoUrl

            val needsLb = !lbSnap.exists()
            val needsLbMigration = lbSnap.exists() && (
                !isValidPlayerId(existingLbPid) ||
                    lbSnap.getString("displayNameLower").isNullOrBlank() ||
                    lbSnap.getLong("soloPoints") == null ||
                    lbSnap.getLong("totalPoints") != existingTotalPts
                )

            if (needsUser || needsUserMigration || needsUserPhotoSync || needsLb || needsLbMigration || needsLbPhotoSync) {
                currentOp = OperationType.WRITE
                val batch = db.batch()

                if (needsUser) {
                    val initialProfile = hashMapOf(
                        "userId" to user.uid,
                        "playerId" to resolvedPlayerId,
                        "displayName" to displayName,
                        "displayNameLower" to displayNameLower,
                        "email" to safeEmail(user),
                        "photoUrl" to photoUrl,
                        "soloPoints" to 0L,
                        "multiplayerPoints" to 0L,
                        "totalPoints" to 0L,
                        "soloWins" to 0L,
                        "soloLosses" to 0L,
                        "mpWins" to 0L,
                        "mpLosses" to 0L,
                        "bestStage" to 0L,
                        "totalQuizCorrect" to 0L,
                        "totalQuizAnswered" to 0L,
                        "gold" to ShopCatalog.STARTER_GOLD,
                        "diamonds" to ShopCatalog.STARTER_DIAMONDS,
                        "itemFiftyFifty" to 0L,
                        "itemAiFriend" to 0L,
                        "itemAutoAnswer" to 0L,
                        "winnerEffectPermanent" to false,
                        "winnerEffectExpiresAtMs" to 0L,
                        "entryEffectPermanent" to false,
                        "entryEffectExpiresAtMs" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(userDocRef, initialProfile)
                } else if (needsUserMigration || needsUserPhotoSync) {
                    val updates = mutableMapOf<String, Any>(
                        "displayName" to displayName,
                        "displayNameLower" to displayNameLower,
                        "photoUrl" to photoUrl,
                        "soloPoints" to existingSoloPts,
                        "multiplayerPoints" to existingMpPts,
                        "totalPoints" to existingTotalPts,
                        "soloWins" to existingSoloWins,
                        "soloLosses" to existingSoloLosses,
                        "mpWins" to existingMpWins,
                        "mpLosses" to existingMpLosses,
                        "bestStage" to existingBestStage,
                        "totalQuizCorrect" to existingCorrect,
                        "totalQuizAnswered" to existingAnswered,
                        "gold" to existingGold,
                        "diamonds" to existingDiamonds,
                        "itemFiftyFifty" to existing5050,
                        "itemAiFriend" to existingAi,
                        "itemAutoAnswer" to existingAuto,
                        "winnerEffectPermanent" to existingWinPerm,
                        "winnerEffectExpiresAtMs" to existingWinExp,
                        "entryEffectPermanent" to existingEntPerm,
                        "entryEffectExpiresAtMs" to existingEntExp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (!isValidPlayerId(existingUserPid)) {
                        updates["playerId"] = resolvedPlayerId
                    }
                    batch.update(userDocRef, updates)
                }

                if (needsLb) {
                    val initialLb = hashMapOf(
                        "userId" to user.uid,
                        "playerId" to resolvedPlayerId,
                        "displayName" to displayName,
                        "displayNameLower" to displayNameLower,
                        "photoUrl" to photoUrl,
                        "soloPoints" to existingSoloPts,
                        "multiplayerPoints" to existingMpPts,
                        "totalPoints" to existingTotalPts,
                        "soloWins" to existingSoloWins,
                        "soloLosses" to existingSoloLosses,
                        "mpWins" to existingMpWins,
                        "mpLosses" to existingMpLosses,
                        "bestStage" to existingBestStage,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    batch.set(lbDocRef, initialLb)
                } else if (needsLbMigration || needsUserPhotoSync || needsLbPhotoSync) {
                    val lbUpdates = mutableMapOf<String, Any>(
                        "displayName" to displayName,
                        "displayNameLower" to displayNameLower,
                        "photoUrl" to photoUrl,
                        "soloPoints" to existingSoloPts,
                        "multiplayerPoints" to existingMpPts,
                        "totalPoints" to existingTotalPts,
                        "soloWins" to existingSoloWins,
                        "soloLosses" to existingSoloLosses,
                        "mpWins" to existingMpWins,
                        "mpLosses" to existingMpLosses,
                        "bestStage" to existingBestStage,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (!isValidPlayerId(existingLbPid)) {
                        lbUpdates["playerId"] = resolvedPlayerId
                    }
                    batch.update(lbDocRef, lbUpdates)
                }

                batch.commit().await()
            }

            currentOp = OperationType.GET
            val finalSnap = userDocRef.get().await()
            val profile = finalSnap.toObject(UserProfile::class.java)
                ?: UserProfile(
                    id = user.uid,
                    userId = user.uid,
                    playerId = resolvedPlayerId,
                    displayName = displayName,
                    displayNameLower = displayNameLower,
                    email = safeEmail(user),
                    photoUrl = photoUrl
                )
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, currentOp, "users/${user.uid}")
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, "users/${user.uid}")
            Result.failure(e)
        }
    }

    fun observeProfile(uid: String): Flow<UiState<UserProfile>> = callbackFlow {
        trySend(UiState.Loading)
        val reg = usersCol.document(uid).addSnapshotListener { snap, err ->
            if (err != null) {
                handleFirestoreError(err, OperationType.GET, "users/$uid")
                trySend(UiState.Error(err.localizedMessage ?: "Gagal memuat profil"))
                return@addSnapshotListener
            }
            val profile = snap?.toObject(UserProfile::class.java)
            if (profile != null) {
                trySend(UiState.Success(profile))
            }
        }
        awaitClose { reg.remove() }
    }

    // -------------------------------------------------------------------------
    // Shop & Economy (Gold / Diamond / Aid Items / Premium Effects)
    // -------------------------------------------------------------------------
    suspend fun buyShopItem(item: ShopItemType, profile: UserProfile): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        val owned = when (item) {
            ShopItemType.FIFTY_FIFTY -> profile.itemFiftyFifty
            ShopItemType.AI_FRIEND -> profile.itemAiFriend
            ShopItemType.AUTO_ANSWER -> profile.itemAutoAnswer
        }
        if (owned >= item.maxOwned) {
            return Result.failure(IllegalStateException("Batas maksimal ${item.maxOwned} item tercapai. Gunakan dulu!"))
        }
        if (profile.gold < item.priceGold) {
            return Result.failure(IllegalStateException("Gold tidak cukup!"))
        }
        val fieldName = when (item) {
            ShopItemType.FIFTY_FIFTY -> "itemFiftyFifty"
            ShopItemType.AI_FRIEND -> "itemAiFriend"
            ShopItemType.AUTO_ANSWER -> "itemAutoAnswer"
        }
        usersCol.document(uid).update(
            mapOf(
                "gold" to (profile.gold - item.priceGold),
                fieldName to (owned + 1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/shopItem")
        Result.failure(e)
    }

    suspend fun consumeAidItem(item: ShopItemType, currentOwned: Long): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        if (currentOwned <= 0L) return Result.failure(IllegalStateException("Item habis!"))
        val fieldName = when (item) {
            ShopItemType.FIFTY_FIFTY -> "itemFiftyFifty"
            ShopItemType.AI_FRIEND -> "itemAiFriend"
            ShopItemType.AUTO_ANSWER -> "itemAutoAnswer"
        }
        usersCol.document(uid).update(
            mapOf(
                fieldName to (currentOwned - 1L).coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/consumeItem")
        Result.failure(e)
    }

    suspend fun refundAidItem(item: ShopItemType, restoredCount: Long): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        val fieldName = when (item) {
            ShopItemType.FIFTY_FIFTY -> "itemFiftyFifty"
            ShopItemType.AI_FRIEND -> "itemAiFriend"
            ShopItemType.AUTO_ANSWER -> "itemAutoAnswer"
        }
        usersCol.document(uid).update(
            mapOf(
                fieldName to restoredCount.coerceIn(0L, item.maxOwned),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun buyWinnerEffect(
        priceDiamond: Long,
        durationMs: Long?, // null = permanent
        profile: UserProfile
    ): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        if (profile.winnerEffectPermanent) {
            return Result.failure(IllegalStateException("Kamu sudah memiliki Efek Winner Permanen!"))
        }
        if (profile.diamonds < priceDiamond) {
            return Result.failure(IllegalStateException("Diamond tidak cukup!"))
        }
        val updates = mutableMapOf<String, Any>(
            "diamonds" to (profile.diamonds - priceDiamond),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (durationMs == null) {
            updates["winnerEffectPermanent"] = true
        } else {
            val base = maxOf(System.currentTimeMillis(), profile.winnerEffectExpiresAtMs)
            updates["winnerEffectExpiresAtMs"] = base + durationMs
        }
        usersCol.document(uid).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/buyWinnerEffect")
        Result.failure(e)
    }

    suspend fun buyEntryEffectPermanent(profile: UserProfile): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        if (profile.entryEffectPermanent) {
            return Result.failure(IllegalStateException("Kamu sudah memiliki Efek Masuk Room Permanen!"))
        }
        if (profile.diamonds < ShopCatalog.PRICE_ENTRY_PERM_DIAMOND) {
            return Result.failure(IllegalStateException("Diamond tidak cukup!"))
        }
        usersCol.document(uid).update(
            mapOf(
                "diamonds" to (profile.diamonds - ShopCatalog.PRICE_ENTRY_PERM_DIAMOND),
                "entryEffectPermanent" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/buyEntryEffect")
        Result.failure(e)
    }

    suspend fun grantRewardCurrencies(
        profile: UserProfile,
        goldDelta: Long,
        diamondDelta: Long
    ): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        usersCol.document(uid).update(
            mapOf(
                "gold" to (profile.gold + goldDelta).coerceIn(0L, 100_000_000L),
                "diamonds" to (profile.diamonds + diamondDelta).coerceIn(0L, 10_000_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Redeems a one-time code for a linked Firebase user.
     * Checks & stores redeemed code in Firestore when rules permit, and safely falls back
     * to currency update if the user document schema forbids extra fields.
     */
    suspend fun redeemCodeForLinkedAccount(
        profile: UserProfile,
        code: String,
        goldDelta: Long,
        diamondDelta: Long
    ): Result<Boolean> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Akun belum tertaut"))
        val docRef = usersCol.document(uid)
        val snap = docRef.get().await()
        val remoteRedeemed = (snap.get("redeemedCodes") as? List<*>)
            ?.mapNotNull { it?.toString() }
            .orEmpty()
        if (code in remoteRedeemed) {
            Result.success(false)
        } else {
            val baseGold = snap.getLong("gold") ?: profile.gold
            val baseDiamonds = snap.getLong("diamonds") ?: profile.diamonds
            val nextGold = (baseGold + goldDelta).coerceIn(0L, 100_000_000L)
            val nextDiamonds = (baseDiamonds + diamondDelta).coerceIn(0L, 10_000_000L)
            try {
                docRef.update(
                    mapOf(
                        "gold" to nextGold,
                        "diamonds" to nextDiamonds,
                        "redeemedCodes" to FieldValue.arrayUnion(code),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (_: Exception) {
                // Fallback if Firestore rules disallow extra fields on users/{uid}
                docRef.update(
                    mapOf(
                        "gold" to nextGold,
                        "diamonds" to nextDiamonds,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(true)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Renames a linked player account for [costDiamonds] Diamonds, updating users/{uid},
     * leaderboard/{uid}, and Firebase Auth displayName.
     */
    suspend fun renamePlayer(
        profile: UserProfile,
        newName: String,
        costDiamonds: Long = ShopCatalog.PRICE_RENAME_DIAMONDS
    ): Result<Unit> = try {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Akun belum tertaut."))
        val cleanName = newName.trim().take(20)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Nama minimal 2 karakter."))
        }
        val userDoc = usersCol.document(user.uid)
        val lbDoc = leaderboardCol.document(user.uid)
        val snap = userDoc.get().await()
        val currentDiamonds = snap.getLong("diamonds") ?: profile.diamonds
        if (currentDiamonds < costDiamonds) {
            return Result.failure(IllegalStateException("Diamond tidak cukup! Dibutuhkan $costDiamonds Diamond."))
        }
        val nextDiamonds = (currentDiamonds - costDiamonds).coerceAtLeast(0L)
        val batch = db.batch()
        batch.update(
            userDoc,
            mapOf(
                "displayName" to cleanName,
                "displayNameLower" to cleanName.lowercase(),
                "diamonds" to nextDiamonds,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            lbDoc,
            mapOf(
                "displayName" to cleanName,
                "displayNameLower" to cleanName.lowercase(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        try {
            val req = UserProfileChangeRequest.Builder()
                .setDisplayName(cleanName)
                .build()
            user.updateProfile(req).await()
        } catch (_: Exception) {
            // Firestore rename already succeeded; ignore transient Auth metadata failure
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun mergeGuestProgress(user: FirebaseUser, guest: UserProfile): Result<Unit> = try {
        val userDocRef = usersCol.document(user.uid)
        val lbDocRef = leaderboardCol.document(user.uid)
        val snap = userDocRef.get().await()
        val curSolo = (snap.getLong("soloPoints") ?: 0L)
        val curMp = (snap.getLong("multiplayerPoints") ?: 0L)
        val curBest = (snap.getLong("bestStage") ?: 0L)
        val curGold = (snap.getLong("gold") ?: ShopCatalog.STARTER_GOLD)
        val curDia = (snap.getLong("diamonds") ?: ShopCatalog.STARTER_DIAMONDS)
        val curSoloWins = (snap.getLong("soloWins") ?: 0L)
        val curSoloLosses = (snap.getLong("soloLosses") ?: 0L)
        val curCorrect = (snap.getLong("totalQuizCorrect") ?: 0L)
        val curAnswered = (snap.getLong("totalQuizAnswered") ?: 0L)
        val cur5050 = (snap.getLong("itemFiftyFifty") ?: 0L)
        val curAi = (snap.getLong("itemAiFriend") ?: 0L)
        val curAuto = (snap.getLong("itemAutoAnswer") ?: 0L)

        val mergedSolo = maxOf(curSolo, guest.soloPoints).coerceIn(0L, 1_000_000L)
        val mergedBest = maxOf(curBest, guest.bestStage).coerceIn(0L, 500L)
        val mergedTotal = (mergedSolo + curMp).coerceIn(0L, 2_000_000L)
        val mergedGold = maxOf(curGold, guest.gold).coerceIn(0L, 100_000_000L)
        val mergedDia = maxOf(curDia, guest.diamonds).coerceIn(0L, 10_000_000L)
        val mergedWins = (curSoloWins + guest.soloWins).coerceIn(0L, 100_000L)
        val mergedLosses = (curSoloLosses + guest.soloLosses).coerceIn(0L, 100_000L)
        val mergedAnswered = (curAnswered + guest.totalQuizAnswered).coerceIn(0L, 10_000_000L)
        val mergedCorrect = (curCorrect + guest.totalQuizCorrect).coerceIn(0L, mergedAnswered)

        val batch = db.batch()
        batch.update(
            userDocRef,
            mapOf(
                "soloPoints" to mergedSolo,
                "totalPoints" to mergedTotal,
                "bestStage" to mergedBest,
                "gold" to mergedGold,
                "diamonds" to mergedDia,
                "soloWins" to mergedWins,
                "soloLosses" to mergedLosses,
                "totalQuizCorrect" to mergedCorrect,
                "totalQuizAnswered" to mergedAnswered,
                "itemFiftyFifty" to maxOf(cur5050, guest.itemFiftyFifty).coerceIn(0L, ShopCatalog.MAX_FIFTY_FIFTY),
                "itemAiFriend" to maxOf(curAi, guest.itemAiFriend).coerceIn(0L, ShopCatalog.MAX_AI_FRIEND),
                "itemAutoAnswer" to maxOf(curAuto, guest.itemAutoAnswer).coerceIn(0L, ShopCatalog.MAX_AUTO_ANSWER),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            lbDocRef,
            mapOf(
                "soloPoints" to mergedSolo,
                "totalPoints" to mergedTotal,
                "bestStage" to mergedBest,
                "soloWins" to mergedWins,
                "soloLosses" to mergedLosses,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    // -------------------------------------------------------------------------
    // Friends (Search exact 8-digit playerId OR exact case-insensitive name)
    // -------------------------------------------------------------------------
    suspend fun searchPlayerExact(rawQuery: String): Result<LeaderboardEntry?> = try {
        val q = rawQuery.trim()
        if (q.isEmpty()) return Result.success(null)
        val snap = if (q.length == 8 && q.all { it in '0'..'9' }) {
            leaderboardCol
                .whereEqualTo("playerId", q)
                .whereGreaterThanOrEqualTo("totalPoints", 0L)
                .limit(1)
                .get()
                .await()
        } else {
            leaderboardCol
                .whereEqualTo("displayNameLower", q.lowercase())
                .whereGreaterThanOrEqualTo("totalPoints", 0L)
                .limit(1)
                .get()
                .await()
        }
        Result.success(snap.documents.firstOrNull()?.toObject(LeaderboardEntry::class.java))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "leaderboard/search")
        Result.failure(e)
    }

    fun observeFriendships(uid: String): Flow<UiState<List<FriendshipRecord>>> = callbackFlow {
        trySend(UiState.Loading)
        val reg = friendshipsCol
            .whereArrayContains("userIds", uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "friendships")
                    trySend(UiState.Error(err.localizedMessage ?: "Gagal memuat daftar teman"))
                    return@addSnapshotListener
                }
                val list = snap?.documents
                    ?.mapNotNull { it.toObject(FriendshipRecord::class.java) }
                    .orEmpty()
                trySend(UiState.Success(list))
            }
        awaitClose { reg.remove() }
    }

    suspend fun sendFriendRequest(me: UserProfile, target: LeaderboardEntry): Result<Unit> = try {
        if (me.userId.isBlank() || target.userId.isBlank()) {
            return Result.failure(IllegalArgumentException("Data pemain tidak valid"))
        }
        if (me.userId == target.userId) {
            return Result.failure(IllegalArgumentException("Tidak dapat menambahkan diri sendiri"))
        }
        val sorted = listOf(me.userId, target.userId).sorted()
        val pairId = "${sorted[0]}_${sorted[1]}"
        val docRef = friendshipsCol.document(pairId)
        val existing = docRef.get().await()
        if (existing.exists()) {
            val st = existing.getString("status")
            return if (st == "accepted") {
                Result.failure(IllegalStateException("Sudah berteman dengan ${target.displayName}!"))
            } else {
                Result.failure(IllegalStateException("Permintaan pertemanan sudah dikirim."))
            }
        }
        val payload = hashMapOf(
            "userIds" to sorted,
            "requesterUid" to me.userId,
            "requesterName" to me.displayName.take(50),
            "requesterPlayerId" to me.playerId,
            "requesterPhotoUrl" to me.photoUrl.take(500),
            "targetUid" to target.userId,
            "targetName" to target.displayName.take(50),
            "targetPlayerId" to target.playerId,
            "targetPhotoUrl" to target.photoUrl.take(500),
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "friendships")
        Result.failure(e)
    }

    suspend fun acceptFriendRequest(pairId: String): Result<Unit> = try {
        friendshipsCol.document(pairId).update(
            mapOf(
                "status" to "accepted",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "friendships/$pairId")
        Result.failure(e)
    }

    suspend fun removeFriendship(pairId: String): Result<Unit> = try {
        friendshipsCol.document(pairId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "friendships/$pairId")
        Result.failure(e)
    }

    // -------------------------------------------------------------------------
    // Weekly Tournament (Register Sun-Mon, Play Wed 07:30-15:00 WIB)
    // -------------------------------------------------------------------------
    fun observeTournamentRoom(weekKey: String): Flow<TournamentRoom?> = callbackFlow {
        val reg = tournamentsCol.document(weekKey).addSnapshotListener { snap, err ->
            if (err != null) {
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snap?.toObject(TournamentRoom::class.java))
        }
        awaitClose { reg.remove() }
    }

    fun observeTournamentParticipants(weekKey: String): Flow<List<TournamentParticipant>> = callbackFlow {
        val reg = tournamentsCol.document(weekKey)
            .collection("participants")
            .orderBy("score", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents
                    ?.mapNotNull { it.toObject(TournamentParticipant::class.java) }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeTournamentEvents(weekKey: String): Flow<RoomEffectEvent?> = callbackFlow {
        var isFirst = true
        val reg = tournamentsCol.document(weekKey)
            .collection("events")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                if (isFirst) {
                    isFirst = false
                    return@addSnapshotListener
                }
                val latest = snap?.documents?.firstOrNull()?.toObject(RoomEffectEvent::class.java)
                if (latest != null) trySend(latest)
            }
        awaitClose { reg.remove() }
    }

    suspend fun registerForTournament(weekKey: String, profile: UserProfile): Result<Unit> = try {
        val tDoc = tournamentsCol.document(weekKey)
        val pDoc = tDoc.collection("participants").document(profile.userId)
        val (tSnap, pSnap) = coroutineScope {
            val t = async { tDoc.get().await() }
            val p = async { pDoc.get().await() }
            t.await() to p.await()
        }
        if (pSnap.exists()) {
            return Result.success(Unit)
        }
        val batch = db.batch()
        if (!tSnap.exists()) {
            batch.set(
                tDoc,
                hashMapOf(
                    "weekKey" to weekKey,
                    "questionSeed" to Random.nextLong(1L, 999_999_999L),
                    "questionCount" to 12L,
                    "participantCount" to 1L,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        } else {
            val currentCount = (tSnap.getLong("participantCount") ?: 0L).coerceAtLeast(0L)
            batch.update(
                tDoc,
                mapOf(
                    "participantCount" to (currentCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.set(
            pDoc,
            hashMapOf(
                "userId" to profile.userId,
                "playerId" to profile.playerId,
                "displayName" to profile.displayName.take(50),
                "photoUrl" to profile.photoUrl.take(500),
                "score" to 0L,
                "answered" to 0L,
                "correct" to 0L,
                "hasWinnerEffect" to profile.hasActiveWinnerEffect(),
                "hasEntryEffect" to profile.hasActiveEntryEffect(),
                "rewardClaimed" to false,
                "finished" to false,
                "registeredAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "tournaments/$weekKey")
        Result.failure(e)
    }

    suspend fun syncTournamentProgress(
        weekKey: String,
        profile: UserProfile,
        score: Int,
        answered: Int,
        correct: Int,
        finished: Boolean
    ): Result<Unit> = try {
        val safeAns = answered.coerceIn(0, 20).toLong()
        val safeCor = correct.coerceIn(0, safeAns.toInt()).toLong()
        tournamentsCol.document(weekKey)
            .collection("participants")
            .document(profile.userId)
            .update(
                mapOf(
                    "score" to score.coerceIn(0, 10000).toLong(),
                    "answered" to safeAns,
                    "correct" to safeCor,
                    "hasWinnerEffect" to profile.hasActiveWinnerEffect(),
                    "hasEntryEffect" to profile.hasActiveEntryEffect(),
                    "finished" to finished,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun emitTournamentEffect(
        weekKey: String,
        type: String,
        profile: UserProfile,
        roundNumber: Int
    ): Result<Unit> = try {
        tournamentsCol.document(weekKey)
            .collection("events")
            .document()
            .set(
                hashMapOf(
                    "type" to if (type == "entry") "entry" else "winner",
                    "senderUid" to profile.userId,
                    "senderName" to profile.displayName.take(50),
                    "senderPhotoUrl" to profile.photoUrl.take(500),
                    "roundNumber" to roundNumber.coerceIn(0, 50).toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun setTournamentReady(
        weekKey: String,
        uid: String,
        ready: Boolean
    ): Result<Unit> = try {
        val tDoc = tournamentsCol.document(weekKey)
        val pDoc = tDoc.collection("participants").document(uid)
        try {
            pDoc.update(
                mapOf(
                    "isReady" to ready,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Fallback if rules forbid extra participant fields
        }
        try {
            tDoc.update(
                mapOf(
                    "readyUids" to if (ready) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Fallback if rules forbid extra room fields
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun claimTournamentReward(
        weekKey: String,
        profile: UserProfile,
        rank: Int
    ): Result<Pair<Long, Long>> = try {
        val (rewardGold, rewardDiamond) = ShopCatalog.tournamentRewardForRank(rank)
        if (rewardGold == 0L && rewardDiamond == 0L) {
            return Result.failure(IllegalStateException("Hadiah hanya untuk 10 Besar."))
        }
        val pDoc = tournamentsCol.document(weekKey).collection("participants").document(profile.userId)
        val pSnap = pDoc.get().await()
        if (pSnap.getBoolean("rewardClaimed") == true) {
            return Result.failure(IllegalStateException("Hadiah sudah diklaim!"))
        }
        val batch = db.batch()
        batch.update(
            usersCol.document(profile.userId),
            mapOf(
                "gold" to (profile.gold + rewardGold),
                "diamonds" to (profile.diamonds + rewardDiamond),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.update(
            pDoc,
            mapOf(
                "rewardClaimed" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        Result.success(rewardGold to rewardDiamond)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "tournaments/$weekKey/claim")
        Result.failure(e)
    }

    // -------------------------------------------------------------------------
    // Dual Leaderboards (Solo & Multiplayer)
    // -------------------------------------------------------------------------
    fun observeLeaderboardFirstPage(field: String): Flow<UiState<PagedResult<LeaderboardEntry>>> = callbackFlow {
        val safeField = if (field == "multiplayerPoints") "multiplayerPoints" else "soloPoints"
        trySend(UiState.Loading)
        val query = leaderboardCol
            .whereGreaterThanOrEqualTo(safeField, 0L)
            .orderBy(safeField, Query.Direction.DESCENDING)
            .limit(PAGE_SIZE)

        val reg = query.addSnapshotListener { snap, err ->
            if (err != null) {
                handleFirestoreError(err, OperationType.LIST, "leaderboard")
                trySend(UiState.Error(err.localizedMessage ?: "Gagal memuat papan peringkat"))
                return@addSnapshotListener
            }
            val docs = snap?.documents.orEmpty()
            val items = docs.mapNotNull { it.toObject(LeaderboardEntry::class.java) }
            trySend(
                UiState.Success(
                    PagedResult(
                        items = items,
                        lastSnapshot = docs.lastOrNull(),
                        hasMore = docs.size.toLong() == PAGE_SIZE
                    )
                )
            )
        }
        awaitClose { reg.remove() }
    }

    suspend fun loadMoreLeaderboard(
        field: String,
        afterDoc: DocumentSnapshot
    ): Result<PagedResult<LeaderboardEntry>> = try {
        val safeField = if (field == "multiplayerPoints") "multiplayerPoints" else "soloPoints"
        val snap = leaderboardCol
            .whereGreaterThanOrEqualTo(safeField, 0L)
            .orderBy(safeField, Query.Direction.DESCENDING)
            .startAfter(afterDoc)
            .limit(PAGE_SIZE)
            .get()
            .await()
        val docs = snap.documents
        Result.success(
            PagedResult(
                items = docs.mapNotNull { it.toObject(LeaderboardEntry::class.java) },
                lastSnapshot = docs.lastOrNull(),
                hasMore = docs.size.toLong() == PAGE_SIZE
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.LIST, "leaderboard")
        Result.failure(e)
    }

    suspend fun recordMatchResult(
        summary: MatchSummary,
        currentProfile: UserProfile
    ): Result<Unit> = try {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Belum masuk"))
        val userDocRef = usersCol.document(user.uid)
        val lbDocRef = leaderboardCol.document(user.uid)
        val matchDocRef = userDocRef.collection("matches").document()

        val isSolo = summary.mode == "solo"
        val isMp = summary.mode == "multiplayer"
        val safeMode = when (summary.mode) {
            "multiplayer" -> "multiplayer"
            "tournament" -> "tournament"
            else -> "solo"
        }
        val safeQuizTotal = summary.quizTotal.coerceIn(1, 500).toLong()
        val safeQuizCorrect = summary.quizCorrect.coerceIn(0, safeQuizTotal.toInt()).toLong()
        val safeReached = summary.reachedQuestion.coerceIn(0, 500).toLong()
        val safeGained = summary.pointsGained.coerceIn(0, 5000).toLong()
        val safePenalty = 0L
        val safeNet = summary.netPoints.coerceIn(0, 5000).toLong()
        val safeDuration = summary.durationSeconds.coerceIn(0, 14400).toLong()
        val subjectsLabel = when (safeMode) {
            "solo" -> "13 Mapel (Adventur)"
            "tournament" -> "Turnamen Mingguan"
            else -> "13 Mapel (Multiplayer Online)"
        }

        // Adventur (solo) keeps ONLY the highest achieved score — never lower, never accumulated.
        val attemptSoloPoints = safeNet.coerceAtLeast(0L)
        val newSoloPoints = if (isSolo) maxOf(currentProfile.soloPoints, attemptSoloPoints).coerceIn(0L, 1_000_000L) else currentProfile.soloPoints.coerceIn(0L, 1_000_000L)
        val newMpPoints = if (isMp) (currentProfile.multiplayerPoints + safeNet).coerceIn(0L, 1_000_000L) else currentProfile.multiplayerPoints.coerceIn(0L, 1_000_000L)
        val newTotalPoints = newSoloPoints + newMpPoints

        val newSoloWins = (currentProfile.soloWins + if (isSolo && summary.isVictory) 1L else 0L).coerceIn(0L, 100_000L)
        val newSoloLosses = (currentProfile.soloLosses + if (isSolo && !summary.isVictory) 1L else 0L).coerceIn(0L, 100_000L)
        val newMpWins = (currentProfile.mpWins + if (isMp && summary.isVictory) 1L else 0L).coerceIn(0L, 100_000L)
        val newMpLosses = (currentProfile.mpLosses + if (isMp && !summary.isVictory && !summary.isDraw) 1L else 0L).coerceIn(0L, 100_000L)
        val newBestStage = if (isSolo) maxOf(currentProfile.bestStage, safeReached).coerceIn(0L, 500L) else currentProfile.bestStage.coerceIn(0L, 500L)

        val displayName = currentProfile.displayName.ifBlank { safeName(user) }.take(50)
        val displayNameLower = displayName.trim().lowercase()
        val photoUrl = currentProfile.photoUrl.ifBlank { safePhotoUrl(user) }.take(500)

        val matchPayload = hashMapOf(
            "mode" to safeMode,
            "result" to if (summary.isVictory) "victory" else "defeat",
            "reachedQuestion" to safeReached,
            "quizCorrect" to safeQuizCorrect,
            "quizTotal" to safeQuizTotal,
            "pointsGained" to safeGained,
            "penaltyApplied" to safePenalty,
            "netPoints" to safeNet,
            "subjectsLabel" to subjectsLabel,
            "durationSeconds" to safeDuration,
            "createdAt" to FieldValue.serverTimestamp()
        )

        val batch = db.batch()
        batch.set(matchDocRef, matchPayload)

        batch.update(
            userDocRef,
            mapOf(
                "displayName" to displayName,
                "displayNameLower" to displayNameLower,
                "photoUrl" to photoUrl,
                "soloPoints" to newSoloPoints,
                "multiplayerPoints" to newMpPoints,
                "totalPoints" to newTotalPoints,
                "soloWins" to newSoloWins,
                "soloLosses" to newSoloLosses,
                "mpWins" to newMpWins,
                "mpLosses" to newMpLosses,
                "bestStage" to newBestStage,
                "totalQuizCorrect" to FieldValue.increment(safeQuizCorrect),
                "totalQuizAnswered" to FieldValue.increment(safeQuizTotal),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        batch.update(
            lbDocRef,
            mapOf(
                "displayName" to displayName,
                "displayNameLower" to displayNameLower,
                "photoUrl" to photoUrl,
                "soloPoints" to newSoloPoints,
                "multiplayerPoints" to newMpPoints,
                "totalPoints" to newTotalPoints,
                "soloWins" to newSoloWins,
                "soloLosses" to newSoloLosses,
                "mpWins" to newMpWins,
                "mpLosses" to newMpLosses,
                "bestStage" to newBestStage,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseFirestoreException) {
        handleFirestoreError(e, OperationType.WRITE, "users/matchResult")
        Result.failure(e)
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/matchResult")
        Result.failure(e)
    }

    // -------------------------------------------------------------------------
    // Multiplayer 1v1 Rooms (with entry/winner effect flags)
    // -------------------------------------------------------------------------
    fun observeWaitingRooms(): Flow<UiState<List<GameRoom>>> = callbackFlow {
        trySend(UiState.Loading)
        val query = roomsCol
            .whereEqualTo("status", "waiting")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(PAGE_SIZE)

        val reg = query.addSnapshotListener { snap, err ->
            if (err != null) {
                handleFirestoreError(err, OperationType.LIST, "rooms")
                trySend(UiState.Error(err.localizedMessage ?: "Gagal memuat daftar room"))
                return@addSnapshotListener
            }
            val rooms = snap?.documents
                ?.mapNotNull { it.toObject(GameRoom::class.java) }
                .orEmpty()
            trySend(UiState.Success(rooms))
        }
        awaitClose { reg.remove() }
    }

    fun observeRoom(roomId: String): Flow<GameRoom?> = callbackFlow {
        val reg = roomsCol.document(roomId).addSnapshotListener { snap, err ->
            if (err != null) {
                handleFirestoreError(err, OperationType.GET, "rooms/$roomId")
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snap?.toObject(GameRoom::class.java))
        }
        awaitClose { reg.remove() }
    }

    private fun generateRoomCode(): String = buildString {
        repeat(6) { append(ROOM_CHARS[Random.nextInt(ROOM_CHARS.length)]) }
    }

    /**
     * Online matchmaking for Multiplayer:
     * Joins the newest waiting room created by another active player (same all-13-subject
     * pool and shared questionSeed), or creates a new waiting room and listens in real time.
     */
    suspend fun findOrCreateOnlineMatch(profile: UserProfile): Result<GameRoom> = try {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Belum masuk"))
        val allSubjectIds = SubjectType.all.map { it.id }

        val snap = roomsCol
            .whereEqualTo("status", "waiting")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .await()

        val candidate = snap.documents
            .mapNotNull { it.toObject(GameRoom::class.java)?.copy(id = it.id) }
            .firstOrNull { it.hostUid.isNotBlank() && it.hostUid != user.uid && it.guestUid.isEmpty() }

        if (candidate != null) {
            val safeGuestName = profile.displayName.ifBlank { safeName(user) }.take(50)
            val safeGuestPoints = profile.totalPoints.coerceIn(0L, 2_000_000L)
            roomsCol.document(candidate.roomCode).update(
                mapOf(
                    "guestUid" to user.uid,
                    "guestName" to safeGuestName,
                    "guestPoints" to safeGuestPoints,
                    "guestSubjects" to allSubjectIds,
                    "guestHasEntryEffect" to profile.hasActiveEntryEffect(),
                    "guestHasWinnerEffect" to profile.hasActiveWinnerEffect(),
                    "activeSubjects" to allSubjectIds,
                    "subjectPoolSource" to "random",
                    "status" to "playing",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                candidate.copy(
                    id = candidate.roomCode,
                    guestUid = user.uid,
                    guestName = safeGuestName,
                    guestPoints = safeGuestPoints,
                    guestSubjects = allSubjectIds,
                    guestHasEntryEffect = profile.hasActiveEntryEffect(),
                    guestHasWinnerEffect = profile.hasActiveWinnerEffect(),
                    activeSubjects = allSubjectIds,
                    subjectPoolSource = "random",
                    status = "playing"
                )
            )
        } else {
            createRoom(
                hostSubjects = allSubjectIds,
                isRandom = true,
                questionCount = 15,
                profile = profile
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "rooms/matchmaking")
        Result.failure(e)
    }

    suspend fun createRoom(
        hostSubjects: List<String>,
        isRandom: Boolean,
        questionCount: Int,
        profile: UserProfile
    ): Result<GameRoom> = try {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Belum masuk"))
        val code = generateRoomCode()
        val safeCount = if (questionCount in listOf(5, 10, 15)) questionCount.toLong() else 10L
        val safeHostSubjects = sanitizeSubjectIds(hostSubjects, isRandom)
        val safeHostPoints = profile.totalPoints.coerceIn(0L, 2_000_000L)
        val seed = Random.nextLong(1L, 999_999_999L)
        val safeHostName = profile.displayName.ifBlank { safeName(user) }.take(50)
        val initialSource = if (isRandom) "random" else "host"

        val payload = hashMapOf(
            "roomCode" to code,
            "hostUid" to user.uid,
            "hostName" to safeHostName,
            "hostPoints" to safeHostPoints,
            "hostSubjects" to safeHostSubjects,
            "hostScore" to 0L,
            "hostAnswered" to 0L,
            "hostCorrect" to 0L,
            "hostHasEntryEffect" to profile.hasActiveEntryEffect(),
            "hostHasWinnerEffect" to profile.hasActiveWinnerEffect(),
            "guestUid" to "",
            "guestName" to "",
            "guestPoints" to 0L,
            "guestSubjects" to emptyList<String>(),
            "guestScore" to 0L,
            "guestAnswered" to 0L,
            "guestCorrect" to 0L,
            "guestHasEntryEffect" to false,
            "guestHasWinnerEffect" to false,
            "activeSubjects" to safeHostSubjects,
            "subjectPoolSource" to initialSource,
            "questionCount" to safeCount,
            "questionSeed" to seed,
            "status" to "waiting",
            "winnerUid" to "",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        roomsCol.document(code).set(payload).await()
        Result.success(
            GameRoom(
                id = code,
                roomCode = code,
                hostUid = user.uid,
                hostName = safeHostName,
                hostPoints = safeHostPoints,
                hostSubjects = safeHostSubjects,
                hostHasEntryEffect = profile.hasActiveEntryEffect(),
                hostHasWinnerEffect = profile.hasActiveWinnerEffect(),
                activeSubjects = safeHostSubjects,
                subjectPoolSource = initialSource,
                questionCount = safeCount,
                questionSeed = seed,
                status = "waiting"
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "rooms")
        Result.failure(e)
    }

    suspend fun joinRoomByCode(
        codeRaw: String,
        profile: UserProfile,
        guestSubjects: List<String>,
        guestIsRandom: Boolean
    ): Result<GameRoom> = try {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Belum masuk"))
        val code = codeRaw.trim().uppercase()
        if (code.length != 6 || !code.matches(Regex("^[A-Z0-9]{6}$"))) {
            return Result.failure(IllegalArgumentException("Kode room harus 6 huruf/angka"))
        }

        val docRef = roomsCol.document(code)
        val snap = docRef.get().await()
        if (!snap.exists()) {
            return Result.failure(IllegalStateException("Room $code tidak ditemukan"))
        }
        val room = snap.toObject(GameRoom::class.java)
            ?: return Result.failure(IllegalStateException("Data room tidak valid"))

        if (room.status != "waiting" || room.guestUid.isNotEmpty()) {
            return Result.failure(IllegalStateException("Room sudah penuh atau sudah dimulai"))
        }
        if (room.hostUid == user.uid) {
            return Result.failure(IllegalStateException("Tidak bisa bergabung ke room sendiri"))
        }

        val safeGuestName = profile.displayName.ifBlank { safeName(user) }.take(50)
        val safeGuestPoints = profile.totalPoints.coerceIn(0L, 2_000_000L)
        val safeGuestSubjects = sanitizeSubjectIds(guestSubjects, guestIsRandom)

        val (resolvedSubjects, resolvedSource) = when {
            room.hostPoints > safeGuestPoints -> sanitizeSubjectIds(room.hostSubjects, false) to "host"
            safeGuestPoints > room.hostPoints -> safeGuestSubjects to "guest"
            else -> SubjectType.all.map { it.id }.shuffled() to "random"
        }

        docRef.update(
            mapOf(
                "guestUid" to user.uid,
                "guestName" to safeGuestName,
                "guestPoints" to safeGuestPoints,
                "guestSubjects" to safeGuestSubjects,
                "guestHasEntryEffect" to profile.hasActiveEntryEffect(),
                "guestHasWinnerEffect" to profile.hasActiveWinnerEffect(),
                "activeSubjects" to resolvedSubjects,
                "subjectPoolSource" to resolvedSource,
                "status" to "playing",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        Result.success(
            room.copy(
                id = code,
                guestUid = user.uid,
                guestName = safeGuestName,
                guestPoints = safeGuestPoints,
                guestSubjects = safeGuestSubjects,
                guestHasEntryEffect = profile.hasActiveEntryEffect(),
                guestHasWinnerEffect = profile.hasActiveWinnerEffect(),
                activeSubjects = resolvedSubjects,
                subjectPoolSource = resolvedSource,
                status = "playing"
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "rooms/$codeRaw")
        Result.failure(e)
    }

    suspend fun cancelRoom(roomId: String): Result<Unit> = try {
        roomsCol.document(roomId).update(
            mapOf(
                "status" to "finished",
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
        Result.failure(e)
    }

    suspend fun syncQuizProgress(
        roomId: String,
        isHost: Boolean,
        score: Int,
        answered: Int,
        correct: Int,
        questionCount: Int,
        winnerUid: String? = null
    ): Result<Unit> = try {
        val safeAnswered = answered.coerceIn(0, questionCount).toLong()
        val safeCorrect = correct.coerceIn(0, safeAnswered.toInt()).toLong()
        val safeScore = score.coerceIn(0, 50000).toLong()

        val updates = if (isHost) {
            mutableMapOf<String, Any>(
                "hostScore" to safeScore,
                "hostAnswered" to safeAnswered,
                "hostCorrect" to safeCorrect,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        } else {
            mutableMapOf<String, Any>(
                "guestScore" to safeScore,
                "guestAnswered" to safeAnswered,
                "guestCorrect" to safeCorrect,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        }

        if (!winnerUid.isNullOrBlank()) {
            updates["status"] = "finished"
            updates["winnerUid"] = winnerUid
        }

        roomsCol.document(roomId).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
        Result.failure(e)
    }

    // -------------------------------------------------------------------------
    // Global Real-Time Broadcasts (>=500D Purchases, Lv 20–100, Lv 120 Transenden)
    // -------------------------------------------------------------------------
    fun observeGlobalBroadcasts(): Flow<GlobalBroadcast?> = callbackFlow {
        var isFirst = true
        val reg = broadcastsCol
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                if (isFirst) {
                    isFirst = false
                    return@addSnapshotListener
                }
                val latest = snap?.documents?.firstOrNull()?.toObject(GlobalBroadcast::class.java)
                if (latest != null) trySend(latest)
            }
        awaitClose { reg.remove() }
    }

    suspend fun emitGlobalBroadcast(
        type: String,
        profile: UserProfile,
        message: String,
        itemName: String = "",
        diamondPrice: Long = 0L,
        level: Int = 1
    ): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        val safeType = when (type) {
            "level_120" -> "level_120"
            "level_milestone" -> "level_milestone"
            else -> "purchase"
        }
        val payload = hashMapOf(
            "type" to safeType,
            "senderUid" to uid,
            "senderName" to profile.displayName.ifBlank { "Petualang" }.take(50),
            "senderPhotoUrl" to profile.photoUrl.take(500),
            "message" to message.take(220),
            "itemName" to itemName.take(80),
            "diamondPrice" to diamondPrice.coerceIn(0L, 100_000L),
            "level" to level.coerceIn(1, 120).toLong(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        broadcastsCol.document().set(payload).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "broadcasts")
        Result.failure(e)
    }

    // -------------------------------------------------------------------------
    // Active LIVE Player Sessions (Horizontal Live Strip)
    // -------------------------------------------------------------------------
    fun observeLiveSessions(): Flow<List<LiveSessionRecord>> = callbackFlow {
        val reg = liveSessionsCol
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(20)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents
                    ?.mapNotNull { it.toObject(LiveSessionRecord::class.java) }
                    ?.filter { it.active }
                    .orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun setLiveSession(
        profile: UserProfile,
        level: Int,
        modeLabel: String,
        title: String,
        active: Boolean
    ): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        if (!active) {
            liveSessionsCol.document(uid).delete().await()
        } else {
            val payload = hashMapOf(
                "userId" to uid,
                "displayName" to profile.displayName.ifBlank { "Petualang" }.take(50),
                "photoUrl" to profile.photoUrl.take(500),
                "level" to level.coerceIn(1, 120).toLong(),
                "modeLabel" to modeLabel.take(40),
                "title" to title.take(80),
                "active" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            liveSessionsCol.document(uid).set(payload).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "live_sessions")
        Result.failure(e)
    }

    // -------------------------------------------------------------------------
    // Cloud Player Activity State (/users/{uid}/activity/state)
    // All non-guest player activity lives strictly in Firestore per account UID.
    // -------------------------------------------------------------------------
    private fun activityDoc(uid: String) =
        usersCol.document(uid).collection("activity").document("state")

    private fun activityToMap(uid: String, s: PlayerActivityState): Map<String, Any> = hashMapOf(
        "userId" to uid,
        "level" to s.level.coerceIn(1L, LevelSystem.MAX_LEVEL.toLong()),
        "xp" to s.xp.coerceIn(0L, 1_000_000L),
        "ownedBorders" to s.ownedBorders.distinct().take(50),
        "equippedBorderId" to s.equippedBorderId.take(64),
        "ownedNameColors" to s.ownedNameColors.distinct().take(50),
        "equippedNameColorId" to s.equippedNameColorId.take(64),
        "ownedNameBgs" to s.ownedNameBgs.distinct().take(50),
        "equippedNameBgId" to s.equippedNameBgId.take(64),
        "hasAdventureMedal6" to s.hasAdventureMedal6,
        "missionDayKey" to s.missionDayKey.take(20),
        "todayCorrect" to s.todayCorrect.coerceIn(0L, 100_000L),
        "todayMatches" to s.todayMatches.coerceIn(0L, 100_000L),
        "todayAdvStage" to s.todayAdvStage.coerceIn(0L, 500L),
        "claimedMissions" to s.claimedMissions.distinct().take(20),
        "streakDay" to s.streakDay.coerceIn(0L, 30L),
        "streakLastKey" to s.streakLastKey.take(20),
        "redeemedCodes" to s.redeemedCodes.distinct().take(100),
        "tournamentRegisteredWeeks" to s.tournamentRegisteredWeeks.distinct().take(100),
        "seenAdventureIds" to s.seenAdventureIds.distinct().takeLast(350),
        "notifications" to s.notifications.take(20),
        "hasUnreadNotifications" to s.hasUnreadNotifications,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    suspend fun loadOrInitActivityState(uid: String): Result<PlayerActivityState> = try {
        val ref = activityDoc(uid)
        val snap = ref.get().await()
        if (snap.exists()) {
            val loaded = snap.toObject(PlayerActivityState::class.java) ?: PlayerActivityState(userId = uid)
            Result.success(
                loaded.copy(
                    userId = uid,
                    level = loaded.level.coerceIn(1L, LevelSystem.MAX_LEVEL.toLong()),
                    xp = loaded.xp.coerceAtLeast(0L)
                )
            )
        } else {
            val fresh = PlayerActivityState(userId = uid, level = 1L, xp = 0L)
            ref.set(activityToMap(uid, fresh)).await()
            Result.success(fresh)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "users/$uid/activity/state")
        Result.failure(e)
    }

    fun observeActivityState(uid: String): Flow<PlayerActivityState?> = callbackFlow {
        val reg = activityDoc(uid).addSnapshotListener { snap, err ->
            if (err != null) {
                trySend(null)
                return@addSnapshotListener
            }
            val state = snap?.toObject(PlayerActivityState::class.java)?.let {
                it.copy(
                    userId = uid,
                    level = it.level.coerceIn(1L, LevelSystem.MAX_LEVEL.toLong()),
                    xp = it.xp.coerceAtLeast(0L)
                )
            }
            trySend(state)
        }
        awaitClose { reg.remove() }
    }

    suspend fun saveActivityState(uid: String, state: PlayerActivityState): Result<Unit> = try {
        activityDoc(uid).set(activityToMap(uid, state)).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/$uid/activity/state")
        Result.failure(e)
    }
}
