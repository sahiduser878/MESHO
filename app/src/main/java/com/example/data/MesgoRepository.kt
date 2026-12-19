package com.example.data

import com.example.auth.AuthHelper
import com.example.core.FormatUtils
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

class MesgoRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun handleStreamError(error: Throwable, op: OperationType, path: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) return
        val toLog = fsError ?: (error as? Exception) ?: return
        if (auth.currentUser != null) {
            handleFirestoreError(toLog, op, path)
        }
    }

    // --- Profile & Role ---

    suspend fun ensureUserProfileExists(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val displayCode = FormatUtils.generateDisplayCode(uid)
                val referralCode = FormatUtils.generateReferralCode()
                val payload = mapOf(
                    "userId" to uid,
                    "displayCode" to displayCode,
                    "displayName" to (user.displayName ?: "LinkGo Member").take(80),
                    "email" to (user.email ?: "").take(160),
                    "mobileNumber" to "",
                    "referralCode" to referralCode,
                    "preferredLanguage" to "en",
                    "privacyAccepted" to true,
                    "profileCompleted" to true,
                    "suspended" to false,
                    "balancePoints" to 0L,
                    "todayEarnings" to 0L,
                    "todayPromotion" to 0L,
                    "totalEarned" to 0L,
                    "totalCommission" to 0L,
                    "approvedTasksToday" to 0L,
                    "streakDays" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                // Reserve PII-free 6-char referral lookup
                runCatching {
                    db.collection("referralCodes").document(referralCode).set(
                        mapOf(
                            "userId" to uid,
                            "displayCode" to displayCode,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId).snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { handleStreamError(it, OperationType.GET, "users/$userId"); throw it }

    fun observeIsAdmin(userId: String): Flow<Boolean> =
        db.collection("adminRoles").document(userId).snapshots()
            .map { snap ->
                val user = auth.currentUser
                val isOwnerEmail = user?.isEmailVerified == true &&
                    user.email.equals(AuthHelper.OWNER_ADMIN_EMAIL, ignoreCase = true)
                isOwnerEmail || snap.exists()
            }
            .catch {
                val user = auth.currentUser
                val isOwnerEmail = user?.isEmailVerified == true &&
                    user.email.equals(AuthHelper.OWNER_ADMIN_EMAIL, ignoreCase = true)
                emit(isOwnerEmail)
            }

    suspend fun completeOnboarding(
        mobileNumber: String,
        inviteCodeRaw: String,
        privacyAccepted: Boolean,
        languageCode: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val normalizedMobile = mobileNumber.filter { it.isDigit() }.let {
            if (it.length == 12 && it.startsWith("91")) it.drop(2) else it
        }
        if (!FormatUtils.isValidIndianMobile(normalizedMobile)) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian mobile number."))
        }
        if (!privacyAccepted) {
            return Result.failure(IllegalArgumentException("Please accept the Privacy Policy to continue."))
        }

        val inviteCode = inviteCodeRaw.trim().uppercase(Locale.US)
        var referrerUid: String? = null
        if (inviteCode.isNotEmpty()) {
            if (inviteCode.length != 6) {
                return Result.failure(IllegalArgumentException("Invitation code must be 6 characters."))
            }
            try {
                val refSnap = db.collection("referralCodes").document(inviteCode).get().await()
                if (!refSnap.exists()) {
                    return Result.failure(IllegalArgumentException("Invitation code not found."))
                }
                val ownerUid = refSnap.getString("userId").orEmpty()
                if (ownerUid == uid) {
                    return Result.failure(IllegalArgumentException("You cannot use your own invitation code."))
                }
                referrerUid = ownerUid
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, "referralCodes/$inviteCode")
                return Result.failure(e)
            }
        }

        return try {
            val updates = mutableMapOf<String, Any>(
                "mobileNumber" to normalizedMobile,
                "privacyAccepted" to true,
                "profileCompleted" to true,
                "preferredLanguage" to (if (languageCode in listOf("en", "hi", "bn")) languageCode else "en"),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (inviteCode.isNotEmpty() && !referrerUid.isNullOrBlank()) {
                updates["referredByCode"] = inviteCode
                updates["referredByUid"] = referrerUid
            }
            db.collection("users").document(uid).update(updates).await()

            if (inviteCode.isNotEmpty() && !referrerUid.isNullOrBlank()) {
                val userSnap = db.collection("users").document(uid).get().await()
                val myDisplayCode = userSnap.getString("displayCode") ?: FormatUtils.generateDisplayCode(uid)
                val refDocId = "${referrerUid}_$uid"
                db.collection("referrals").document(refDocId).set(
                    mapOf(
                        "referrerId" to referrerUid,
                        "referrerCode" to inviteCode,
                        "referredUserId" to uid,
                        "referredDisplayCode" to myDisplayCode,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(languageCode: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val safeCode = if (languageCode in listOf("en", "hi", "bn")) languageCode else "en"
        return try {
            db.collection("users").document(uid).update(
                mapOf("preferredLanguage" to safeCode, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun dismissAnnouncement(announcementId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "dismissedAnnouncementId" to announcementId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // --- Real-Time Catalog & User Streams ---

    fun observeActiveTasks(): Flow<List<TaskItem>> =
        db.collection("tasks")
            .whereEqualTo("active", true)
            .snapshots()
            .map { it.toObjects(TaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { handleStreamError(it, OperationType.LIST, "tasks"); throw it }

    fun observeUserAssignments(userId: String): Flow<List<TaskAssignment>> =
        db.collection("taskAssignments")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { it.toObjects(TaskAssignment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { handleStreamError(it, OperationType.LIST, "taskAssignments"); throw it }

    fun observeUserSubmissions(userId: String): Flow<List<TaskSubmission>> =
        db.collection("taskSubmissions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(TaskSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, OperationType.LIST, "taskSubmissions"); throw it }

    fun observeUserTransactions(userId: String): Flow<List<PointTransaction>> =
        db.collection("pointTransactions")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(PointTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, OperationType.LIST, "pointTransactions"); throw it }

    fun observeUserWithdrawals(userId: String): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, OperationType.LIST, "withdrawals"); throw it }

    fun observePublicWithdrawals(): Flow<List<PublicWithdrawal>> =
        db.collection("publicWithdrawals")
            .snapshots()
            .map { snap ->
                snap.toObjects(PublicWithdrawal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    .take(20)
            }
            .catch { handleStreamError(it, OperationType.LIST, "publicWithdrawals"); throw it }

    fun observeUserReferrals(userId: String): Flow<List<ReferralRecord>> =
        db.collection("referrals")
            .whereEqualTo("referrerId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, OperationType.LIST, "referrals"); throw it }

    fun observeUserCommissions(userId: String): Flow<List<ReferralCommission>> =
        db.collection("referralCommissions")
            .whereEqualTo("referrerId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ReferralCommission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, OperationType.LIST, "referralCommissions"); throw it }

    fun observeUserCheckins(userId: String): Flow<List<DailyCheckin>> =
        db.collection("dailyCheckins")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(DailyCheckin::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.dateKey }
            }
            .catch { handleStreamError(it, OperationType.LIST, "dailyCheckins"); throw it }

    fun observeBanners(): Flow<List<BannerItem>> =
        db.collection("banners").snapshots()
            .map { it.toObjects(BannerItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { handleStreamError(it, OperationType.LIST, "banners"); throw it }

    fun observeAnnouncements(): Flow<List<AnnouncementItem>> =
        db.collection("announcements").snapshots()
            .map { snap ->
                snap.toObjects(AnnouncementItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, OperationType.LIST, "announcements"); throw it }

    fun observePromotions(): Flow<List<PromotionItem>> =
        db.collection("promotions").snapshots()
            .map { it.toObjects(PromotionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { handleStreamError(it, OperationType.LIST, "promotions"); throw it }

    fun observeUserTickets(userId: String): Flow<List<SupportTicket>> =
        db.collection("supportTickets")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, OperationType.LIST, "supportTickets"); throw it }

    fun observeAppSettings(): Flow<AppSettings> =
        db.collection("appSettings").document("global").snapshots()
            .map { snap ->
                snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AppSettings()
            }
            .catch { emit(AppSettings()) }

    fun observeGameScores(): Flow<List<GameScore>> =
        db.collection("gameScores").snapshots()
            .map { snap ->
                snap.toObjects(GameScore::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.score }
            }
            .catch { handleStreamError(it, OperationType.LIST, "gameScores"); throw it }

    // --- User Write Actions ---

    suspend fun submitTaskProof(
        task: TaskItem,
        userDisplayCode: String,
        proofBase64: String,
        proofNote: String
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanTaskId = task.id.trim()
        if (cleanTaskId.isBlank() || !cleanTaskId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("Invalid task reference."))
        }
        if (proofBase64.isBlank()) {
            return Result.failure(IllegalArgumentException("Please select a proof screenshot first."))
        }
        if (proofBase64.length > 175_000) {
            return Result.failure(IllegalArgumentException("Screenshot is too large. Please pick a smaller image."))
        }

        val subId = "${uid}_${cleanTaskId}"
        val txId = FormatUtils.generateShortId("TXN")
        val path = "taskSubmissions/$subId"
        return try {
            // Read live task doc with a short timeout so slow mobile connections never stall uploads
            val taskSnap = withTimeoutOrNull(4_000L) {
                runCatching {
                    db.collection("tasks").document(cleanTaskId).get(Source.SERVER).await()
                }.getOrNull()
            } ?: db.collection("tasks").document(cleanTaskId).get().await()
            if (!taskSnap.exists()) {
                return Result.failure(IllegalStateException("This task is no longer available."))
            }
            val liveActive = taskSnap.getBoolean("active") ?: true
            if (!liveActive) {
                return Result.failure(IllegalStateException("This task has been paused by admin."))
            }
            val liveRewardPoints = taskSnap.getLong("rewardPoints") ?: task.rewardPoints
            val liveTitle = taskSnap.getString("title")?.ifBlank { task.title } ?: task.title
            val liveCode = taskSnap.getString("taskCode")?.ifBlank { task.taskCode } ?: task.taskCode

            val payload = mapOf(
                "transactionId" to txId,
                "userId" to uid,
                "userDisplayCode" to userDisplayCode.take(24),
                "taskId" to cleanTaskId,
                "taskCode" to liveCode.take(32),
                "taskTitle" to liveTitle.ifBlank { "LinkGo Task" }.take(120),
                "rewardPoints" to liveRewardPoints,
                "proofPreviewBase64" to proofBase64,
                "proofNote" to proofNote.trim().take(300),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            // Write directly without pre-flight .get() because Firestore rules deny get on missing docs
            db.collection("taskSubmissions").document(subId).set(payload).await()
            Result.success(txId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                val alreadySubmitted = runCatching {
                    db.collection("taskSubmissions")
                        .whereEqualTo("userId", uid)
                        .get()
                        .await()
                        .documents
                        .any { it.getString("taskId") == cleanTaskId }
                }.getOrDefault(false)
                if (alreadySubmitted) {
                    return Result.failure(IllegalStateException("You have already submitted proof for this task."))
                }
            }
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        profile: UserProfile,
        settings: AppSettings,
        bankName: String,
        accountHolderName: String,
        accountNumber: String,
        phoneNumber: String,
        ifscCode: String,
        requestedPoints: Long
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (profile.suspended) return Result.failure(IllegalStateException("Account is suspended."))
        if (bankName.trim().length < 2) return Result.failure(IllegalArgumentException("Enter a valid bank name."))
        if (accountHolderName.trim().length < 2) return Result.failure(IllegalArgumentException("Enter the account holder name."))
        val acctDigits = accountNumber.filter { it.isDigit() }
        if (acctDigits.length < 6 || acctDigits.length > 24) {
            return Result.failure(IllegalArgumentException("Enter a valid bank account number."))
        }
        if (!FormatUtils.isValidIndianMobile(phoneNumber)) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian phone number."))
        }
        val cleanIfsc = ifscCode.trim().uppercase(Locale.US)
        if (!FormatUtils.isValidIfsc(cleanIfsc)) {
            return Result.failure(IllegalArgumentException("Enter a valid 11-character IFSC code (e.g. SBIN0001234)."))
        }
        val minPts = maxOf(12000L, settings.minWithdrawalPoints)
        if (requestedPoints < minPts) {
            return Result.failure(IllegalArgumentException("Minimum withdrawal is ${FormatUtils.formatPoints(minPts)}."))
        }
        if (requestedPoints > profile.balancePoints) {
            return Result.failure(IllegalArgumentException("Insufficient available balance."))
        }

        val withdrawalId = FormatUtils.generateShortId("WD")
        val fee = settings.withdrawalFeePoints.coerceAtLeast(0L)
        val payablePoints = (requestedPoints - fee).coerceAtLeast(0L)
        val inrAmount = FormatUtils.pointsToInr(payablePoints, settings.pointsPerRupee)
        val path = "withdrawals/$withdrawalId"

        return try {
            val pending = db.collection("withdrawals")
                .whereEqualTo("userId", uid)
                .get()
                .await()
                .documents
                .any { it.getString("status") == "PENDING" }
            if (pending) {
                return Result.failure(IllegalStateException("You already have a pending withdrawal request."))
            }

            val payload = mapOf(
                "withdrawalId" to withdrawalId,
                "userId" to uid,
                "userDisplayCode" to profile.displayCode.take(24),
                "method" to "Bank Transfer",
                "country" to "India",
                "bankName" to bankName.trim().take(100),
                "accountHolderName" to accountHolderName.trim().take(100),
                "accountNumber" to acctDigits.take(30),
                "phoneNumber" to phoneNumber.filter { it.isDigit() }.take(20),
                "ifscCode" to cleanIfsc.take(20),
                "requestedPoints" to requestedPoints,
                "feePoints" to fee,
                "payablePoints" to payablePoints,
                "inrAmount" to inrAmount,
                "status" to "PENDING",
                "dateKey" to FormatUtils.todayDateKey(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("withdrawals").document(withdrawalId).set(payload).await()
            Result.success(withdrawalId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyCheckin(
        profile: UserProfile,
        settings: AppSettings
    ): Result<Long> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val target = settings.dailyCheckinTarget.coerceAtLeast(1L)
        if (profile.approvedTasksToday < target) {
            return Result.failure(IllegalStateException("Complete $target approved tasks today to unlock check-in."))
        }
        val dateKey = FormatUtils.todayDateKey()
        val checkinId = "${uid}_$dateKey"
        val dayNum = (profile.streakDays % 28L) + 1L
        val reward = settings.checkinDefaultReward.coerceAtLeast(120L)
        return try {
            // Avoid pre-flight .get() on a missing doc (denied by resource.data.userId rule)
            db.collection("dailyCheckins").document(checkinId).set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "dayNumber" to dayNum,
                    "approvedTasksCount" to profile.approvedTasksToday,
                    "rewardPoints" to reward,
                    "status" to "CLAIMED",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                val alreadyClaimed = runCatching {
                    db.collection("dailyCheckins")
                        .whereEqualTo("userId", uid)
                        .get()
                        .await()
                        .documents
                        .any { it.getString("dateKey") == dateKey }
                }.getOrDefault(false)
                if (alreadyClaimed) {
                    return Result.failure(IllegalStateException("You have already claimed today's check-in reward."))
                }
            }
            handleFirestoreError(e, OperationType.CREATE, "dailyCheckins/$checkinId")
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "dailyCheckins/$checkinId")
            Result.failure(e)
        }
    }

    suspend fun submitSupportTicket(
        userDisplayCode: String,
        subject: String,
        message: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (subject.trim().length < 2 || message.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Please enter a subject and detailed message."))
        }
        val ticketId = FormatUtils.generateShortId("TKT")
        return try {
            db.collection("supportTickets").document(ticketId).set(
                mapOf(
                    "userId" to uid,
                    "userDisplayCode" to userDisplayCode.take(24),
                    "subject" to subject.trim().take(120),
                    "message" to message.trim().take(1000),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "supportTickets/$ticketId")
            Result.failure(e)
        }
    }

    suspend fun recordGameScore(
        playerLabel: String,
        score: Long,
        durationSec: Long
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docId = FormatUtils.generateShortId("GM")
        return try {
            db.collection("gameScores").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "playerLabel" to playerLabel.take(30),
                    "score" to score.coerceIn(0L, 50_000L),
                    "durationSec" to durationSec.coerceIn(1L, 600L),
                    "dateKey" to FormatUtils.todayDateKey(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "gameScores/$docId")
            Result.failure(e)
        }
    }
}
