package com.example.data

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
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireAdminUser() =
        auth.currentUser ?: throw IllegalStateException("Admin must be signed in.")

    private fun handleStreamError(error: Throwable, path: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) return
        val toLog = fsError ?: (error as? Exception) ?: return
        if (auth.currentUser != null) {
            handleFirestoreError(toLog, OperationType.LIST, path)
        }
    }

    // --- Admin Live Streams ---

    fun observeAllUsers(): Flow<List<UserProfile>> =
        db.collection("users").snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "users"); throw it }

    fun observeAllTasks(): Flow<List<TaskItem>> =
        db.collection("tasks").snapshots()
            .map { snap ->
                snap.toObjects(TaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "tasks"); throw it }

    fun observeAllSubmissions(): Flow<List<TaskSubmission>> =
        db.collection("taskSubmissions").snapshots()
            .map { snap ->
                snap.toObjects(TaskSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "taskSubmissions"); throw it }

    fun observeAllWithdrawals(): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals").snapshots()
            .map { snap ->
                snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "withdrawals"); throw it }

    fun observeAllReferrals(): Flow<List<ReferralRecord>> =
        db.collection("referrals").snapshots()
            .map { snap ->
                snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "referrals"); throw it }

    fun observeAllCommissions(): Flow<List<ReferralCommission>> =
        db.collection("referralCommissions").snapshots()
            .map { snap ->
                snap.toObjects(ReferralCommission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "referralCommissions"); throw it }

    fun observeAllTickets(): Flow<List<SupportTicket>> =
        db.collection("supportTickets").snapshots()
            .map { snap ->
                snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "supportTickets"); throw it }

    fun observeAuditLogs(): Flow<List<AdminAuditLog>> =
        db.collection("adminAuditLogs").snapshots()
            .map { snap ->
                snap.toObjects(AdminAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { handleStreamError(it, "adminAuditLogs"); throw it }

    // --- Helper Audit Writer ---

    private suspend fun writeAudit(action: String, targetId: String, summary: String) {
        val admin = auth.currentUser ?: return
        val logId = FormatUtils.generateShortId("LOG")
        runCatching {
            db.collection("adminAuditLogs").document(logId).set(
                mapOf(
                    "adminUid" to admin.uid,
                    "adminEmail" to (admin.email ?: "").take(160),
                    "action" to action.take(80),
                    "targetId" to targetId.take(128),
                    "summary" to summary.take(400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Task Management ---

    suspend fun saveTask(
        existingId: String?,
        taskCode: String,
        title: String,
        category: String,
        description: String,
        instructions: String,
        url: String,
        logoUrl: String,
        rewardPoints: Long,
        dailyLimit: Long,
        assignmentType: String,
        assignedUserId: String,
        active: Boolean
    ): Result<String> {
        val admin = try { requireAdminUser() } catch (e: Exception) { return Result.failure(e) }
        if (!FormatUtils.isValidSafeHttpUrl(url)) {
            return Result.failure(IllegalArgumentException("URL must start with https:// or http://"))
        }
        val docId = existingId?.takeIf { it.isNotBlank() } ?: FormatUtils.generateShortId("TSK")
        return try {
            val payload = mutableMapOf<String, Any>(
                "taskCode" to taskCode.trim().ifBlank { FormatUtils.generateShortId("MGT") }.take(32),
                "title" to title.trim().take(120),
                "category" to (if (category in listOf("WEBSITE", "WHATSAPP", "PROMO")) category else "WEBSITE"),
                "description" to description.trim().take(1000),
                "instructions" to instructions.trim().take(1500),
                "url" to url.trim().take(500),
                "logoUrl" to logoUrl.trim().take(500),
                "rewardPoints" to rewardPoints.coerceIn(0L, 50_000L),
                "dailyLimit" to dailyLimit.coerceIn(1L, 1000L),
                "assignmentType" to (if (assignmentType == "SPECIFIC") "SPECIFIC" else "ALL"),
                "assignedUserId" to assignedUserId.trim().take(128),
                "active" to active,
                "createdBy" to admin.uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingId.isNullOrBlank()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
                db.collection("tasks").document(docId).set(payload).await()
            } else {
                db.collection("tasks").document(docId).update(payload).await()
            }

            if (assignmentType == "SPECIFIC" && assignedUserId.isNotBlank()) {
                val assignId = "${docId}_${assignedUserId.trim()}"
                db.collection("taskAssignments").document(assignId).set(
                    mapOf(
                        "taskId" to docId,
                        "userId" to assignedUserId.trim(),
                        "assignedBy" to admin.uid,
                        "status" to "ASSIGNED",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            writeAudit(
                action = if (existingId.isNullOrBlank()) "TASK_CREATE" else "TASK_UPDATE",
                targetId = docId,
                summary = "${title.trim()} (${rewardPoints} pts, active=$active)"
            )
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "tasks/$docId")
            Result.failure(e)
        }
    }

    suspend fun toggleTaskActive(taskId: String, active: Boolean): Result<Unit> {
        return try {
            requireAdminUser()
            db.collection("tasks").document(taskId).update(
                mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            writeAudit("TASK_TOGGLE", taskId, "Set active=$active")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "tasks/$taskId")
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            requireAdminUser()
            db.collection("tasks").document(taskId).delete().await()
            writeAudit("TASK_DELETE", taskId, "Deleted task $taskId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "tasks/$taskId")
            Result.failure(e)
        }
    }

    suspend fun bulkAddTasks(rawLines: String, category: String, rewardPoints: Long): Result<Int> {
        val admin = try { requireAdminUser() } catch (e: Exception) { return Result.failure(e) }
        val lines = rawLines.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(100)
        if (lines.isEmpty()) return Result.failure(IllegalArgumentException("Enter at least one task line (Title | URL)."))
        var added = 0
        return try {
            lines.forEachIndexed { idx, line ->
                val parts = line.split("|").map { it.trim() }
                val title = if (parts.size >= 2) parts[0] else "Daily Task #${idx + 1}"
                val url = if (parts.size >= 2) parts[1] else parts[0]
                if (FormatUtils.isValidSafeHttpUrl(url)) {
                    val docId = FormatUtils.generateShortId("TSK")
                    db.collection("tasks").document(docId).set(
                        mapOf(
                            "taskCode" to FormatUtils.generateShortId("MG"),
                            "title" to title.take(120),
                            "category" to category,
                            "description" to "Open the assigned link, complete the task, and submit screenshot proof.",
                            "instructions" to "Ensure the target page is clearly visible in your screenshot.",
                            "url" to url.take(500),
                            "rewardPoints" to rewardPoints.coerceIn(0L, 50_000L),
                            "dailyLimit" to 100L,
                            "assignmentType" to "ALL",
                            "active" to true,
                            "createdBy" to admin.uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    added++
                }
            }
            writeAudit("TASK_BULK_CREATE", "batch", "Imported $added tasks ($category, $rewardPoints pts)")
            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "tasks")
            Result.failure(e)
        }
    }

    // --- Atomic Proof Approval (with Single-Level 10% Referral Commission) ---

    suspend fun approveSubmission(submission: TaskSubmission, settings: AppSettings): Result<Unit> {
        val admin = try { requireAdminUser() } catch (e: Exception) { return Result.failure(e) }
        val today = FormatUtils.todayDateKey()
        return try {
            db.runTransaction { tx ->
                val subRef = db.collection("taskSubmissions").document(submission.id)
                val userRef = db.collection("users").document(submission.userId)
                val subSnap = tx.get(subRef)
                val userSnap = tx.get(userRef)

                if (subSnap.getString("status") != "PENDING") {
                    throw IllegalStateException("Submission already reviewed.")
                }

                val reward = submission.rewardPoints.coerceAtLeast(0L)
                val lastDate = userSnap.getString("lastApprovedDate").orEmpty()
                val currentBalance = userSnap.getLong("balancePoints") ?: 0L
                val currentTotalEarned = userSnap.getLong("totalEarned") ?: 0L
                val currentTodayEarnings = if (lastDate == today) userSnap.getLong("todayEarnings") ?: 0L else 0L
                val currentTasksToday = if (lastDate == today) userSnap.getLong("approvedTasksToday") ?: 0L else 0L

                val referrerUid = userSnap.getString("referredByUid").orEmpty()
                val commPercent = if (settings.referralEnabled) settings.referralCommissionPercent else 0L
                val commPoints = if (referrerUid.isNotBlank() && commPercent > 0L) {
                    (reward * commPercent) / 100L
                } else 0L

                val refDoc = if (commPoints > 0L) {
                    val rRef = db.collection("users").document(referrerUid)
                    val rSnap = tx.get(rRef)
                    if (rSnap.exists()) Pair(rRef, rSnap) else null
                } else null

                // Mark submission APPROVED
                tx.update(
                    subRef,
                    mapOf(
                        "status" to "APPROVED",
                        "reviewedBy" to admin.uid,
                        "rejectionReason" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // Credit user wallet
                tx.update(
                    userRef,
                    mapOf(
                        "balancePoints" to currentBalance + reward,
                        "totalEarned" to currentTotalEarned + reward,
                        "todayEarnings" to currentTodayEarnings + reward,
                        "approvedTasksToday" to currentTasksToday + 1L,
                        "lastApprovedDate" to today,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // Immutable ledger entry
                val txDocId = submission.transactionId.ifBlank { FormatUtils.generateShortId("TXN") }
                tx.set(
                    db.collection("pointTransactions").document(txDocId),
                    mapOf(
                        "transactionId" to txDocId,
                        "userId" to submission.userId,
                        "taskId" to submission.taskId,
                        "taskTitle" to submission.taskTitle.take(120),
                        "type" to "TASK_REWARD",
                        "points" to reward,
                        "status" to "APPROVED",
                        "dateKey" to today,
                        "note" to "Approved task proof",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                // Single-level direct referral commission (never second-level)
                if (refDoc != null && commPoints > 0L) {
                    val (rRef, rSnap) = refDoc
                    val rBal = rSnap.getLong("balancePoints") ?: 0L
                    val rTotalComm = rSnap.getLong("totalCommission") ?: 0L
                    val rLastDate = rSnap.getString("lastApprovedDate").orEmpty()
                    val rTodayPromo = if (rLastDate == today) rSnap.getLong("todayPromotion") ?: 0L else 0L
                    tx.update(
                        rRef,
                        mapOf(
                            "balancePoints" to rBal + commPoints,
                            "totalCommission" to rTotalComm + commPoints,
                            "todayPromotion" to rTodayPromo + commPoints,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val commId = FormatUtils.generateShortId("COM")
                    tx.set(
                        db.collection("referralCommissions").document(commId),
                        mapOf(
                            "commissionId" to commId,
                            "referrerId" to referrerUid,
                            "referredUserId" to submission.userId,
                            "sourceTransactionId" to txDocId,
                            "sourcePoints" to reward,
                            "commissionPoints" to commPoints,
                            "commissionPercent" to commPercent,
                            "status" to "CREDITED",
                            "dateKey" to today,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        db.collection("pointTransactions").document(commId),
                        mapOf(
                            "transactionId" to commId,
                            "userId" to referrerUid,
                            "taskId" to submission.taskId,
                            "taskTitle" to "Referral Commission ($commPercent%)",
                            "type" to "REFERRAL_COMMISSION",
                            "points" to commPoints,
                            "status" to "APPROVED",
                            "dateKey" to today,
                            "note" to "Linked to $txDocId",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            writeAudit(
                action = "PROOF_APPROVE",
                targetId = submission.id,
                summary = "Approved ${submission.taskCode} for ${submission.userDisplayCode} (+${submission.rewardPoints} pts)"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "taskSubmissions/${submission.id}")
            Result.failure(e)
        }
    }

    suspend fun rejectSubmission(submission: TaskSubmission, reason: String): Result<Unit> {
        val admin = try { requireAdminUser() } catch (e: Exception) { return Result.failure(e) }
        val cleanReason = reason.trim().ifBlank { "Screenshot proof unclear or incomplete." }
        return try {
            db.collection("taskSubmissions").document(submission.id).update(
                mapOf(
                    "status" to "REJECTED",
                    "rejectionReason" to cleanReason.take(300),
                    "reviewedBy" to admin.uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAudit("PROOF_REJECT", submission.id, "Rejected ${submission.taskCode}: $cleanReason")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "taskSubmissions/${submission.id}")
            Result.failure(e)
        }
    }

    // --- User Management ---

    suspend fun setUserSuspended(userId: String, suspended: Boolean): Result<Unit> {
        return try {
            requireAdminUser()
            db.collection("users").document(userId).update(
                mapOf("suspended" to suspended, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            writeAudit("USER_STATUS", userId, "suspended=$suspended")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }
    }

    suspend fun sendUserWarning(userId: String, message: String): Result<Unit> {
        val cleanMsg = message.trim()
        if (cleanMsg.length < 3) {
            return Result.failure(IllegalArgumentException("Please enter a warning message (at least 3 characters)."))
        }
        return try {
            requireAdminUser()
            db.collection("users").document(userId).update(
                mapOf(
                    "warningMessage" to cleanMsg.take(400),
                    "warningCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAudit("USER_WARNING", userId, "Warned user: ${cleanMsg.take(120)}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }
    }

    suspend fun clearUserWarning(userId: String): Result<Unit> {
        return try {
            requireAdminUser()
            db.collection("users").document(userId).update(
                mapOf(
                    "warningMessage" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAudit("USER_WARNING_CLEAR", userId, "Cleared active warning")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }
    }

    suspend fun adjustUserBalance(userId: String, deltaPoints: Long, note: String): Result<Unit> {
        val cleanReason = note.trim()
        if (cleanReason.isEmpty()) {
            return Result.failure(IllegalArgumentException("A mandatory reason is required for every manual point adjustment."))
        }
        if (deltaPoints == 0L) {
            return Result.failure(IllegalArgumentException("Adjustment points amount must be greater than zero."))
        }
        return try {
            requireAdminUser()
            val txId = FormatUtils.generateShortId("ADJ")
            val today = FormatUtils.todayDateKey()
            db.runTransaction { tx ->
                val uRef = db.collection("users").document(userId)
                val uSnap = tx.get(uRef)
                val cur = uSnap.getLong("balancePoints") ?: 0L
                val next = cur + deltaPoints
                if (next < 0L) {
                    throw IllegalStateException("Deduction exceeds user's available balance (${FormatUtils.formatPoints(cur)}).")
                }
                tx.update(
                    uRef,
                    mapOf("balancePoints" to next, "updatedAt" to FieldValue.serverTimestamp())
                )
                tx.set(
                    db.collection("pointTransactions").document(txId),
                    mapOf(
                        "transactionId" to txId,
                        "userId" to userId,
                        "taskTitle" to "Admin Adjustment",
                        "type" to "ADMIN_ADJUSTMENT",
                        "points" to deltaPoints,
                        "status" to "APPROVED",
                        "dateKey" to today,
                        "note" to cleanReason.take(300),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            writeAudit("BALANCE_ADJUST", userId, "Adjusted by ${FormatUtils.formatPoints(deltaPoints)}: $cleanReason")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }
    }

    // --- Withdrawal Decisions ---

    suspend fun updateWithdrawalStatus(
        withdrawal: WithdrawalRequest,
        newStatus: String,
        remarks: String,
        paymentReference: String = ""
    ): Result<Unit> {
        return try {
            requireAdminUser()
            val today = FormatUtils.todayDateKey()
            db.runTransaction { tx ->
                val wRef = db.collection("withdrawals").document(withdrawal.id)
                val uRef = db.collection("users").document(withdrawal.userId)
                val wSnap = tx.get(wRef)
                val uSnap = tx.get(uRef)
                val prevStatus = wSnap.getString("status").orEmpty()

                if (newStatus == "APPROVED" && prevStatus == "PENDING") {
                    val curBal = uSnap.getLong("balancePoints") ?: 0L
                    if (curBal < withdrawal.requestedPoints) {
                        throw IllegalStateException("User no longer has enough points.")
                    }
                    tx.update(
                        uRef,
                        mapOf(
                            "balancePoints" to curBal - withdrawal.requestedPoints,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val debitTxId = FormatUtils.generateShortId("WDB")
                    tx.set(
                        db.collection("pointTransactions").document(debitTxId),
                        mapOf(
                            "transactionId" to debitTxId,
                            "userId" to withdrawal.userId,
                            "taskTitle" to "Withdrawal ${withdrawal.withdrawalId}",
                            "type" to "WITHDRAWAL_DEBIT",
                            "points" to -withdrawal.requestedPoints,
                            "status" to "APPROVED",
                            "dateKey" to today,
                            "note" to "Fee: ${withdrawal.feePoints} pts",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else if (newStatus == "REJECTED" && prevStatus == "APPROVED") {
                    val curBal = uSnap.getLong("balancePoints") ?: 0L
                    tx.update(
                        uRef,
                        mapOf(
                            "balancePoints" to curBal + withdrawal.requestedPoints,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    val refundId = FormatUtils.generateShortId("WRF")
                    tx.set(
                        db.collection("pointTransactions").document(refundId),
                        mapOf(
                            "transactionId" to refundId,
                            "userId" to withdrawal.userId,
                            "taskTitle" to "Withdrawal Refund",
                            "type" to "WITHDRAWAL_REFUND",
                            "points" to withdrawal.requestedPoints,
                            "status" to "APPROVED",
                            "dateKey" to today,
                            "note" to remarks.take(300),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.update(
                    wRef,
                    mapOf(
                        "status" to newStatus,
                        "adminRemarks" to remarks.trim().take(300),
                        "paymentReference" to paymentReference.trim().take(100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // Publish masked genuine withdrawal ticker entry ONLY when PAID
                if (newStatus == "PAID") {
                    tx.set(
                        db.collection("publicWithdrawals").document(withdrawal.id),
                        mapOf(
                            "maskedUser" to FormatUtils.maskUserLabel(withdrawal.userDisplayCode),
                            "inrAmount" to withdrawal.inrAmount,
                            "dateLabel" to FormatUtils.formatShortDate(null),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            writeAudit(
                action = "WITHDRAWAL_$newStatus",
                targetId = withdrawal.id,
                summary = "${withdrawal.userDisplayCode} ₹${withdrawal.inrAmount} ref=$paymentReference"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "withdrawals/${withdrawal.id}")
            Result.failure(e)
        }
    }

    // --- Commission Reversal ---

    suspend fun reverseCommission(commission: ReferralCommission): Result<Unit> {
        return try {
            requireAdminUser()
            val today = FormatUtils.todayDateKey()
            db.runTransaction { tx ->
                val cRef = db.collection("referralCommissions").document(commission.id)
                val rRef = db.collection("users").document(commission.referrerId)
                val cSnap = tx.get(cRef)
                if (cSnap.getString("status") == "REVERSED") {
                    throw IllegalStateException("Already reversed.")
                }
                val rSnap = tx.get(rRef)
                val curBal = rSnap.getLong("balancePoints") ?: 0L
                val curComm = rSnap.getLong("totalCommission") ?: 0L
                tx.update(cRef, mapOf("status" to "REVERSED"))
                tx.update(
                    rRef,
                    mapOf(
                        "balancePoints" to (curBal - commission.commissionPoints).coerceAtLeast(0L),
                        "totalCommission" to (curComm - commission.commissionPoints).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val revId = FormatUtils.generateShortId("REV")
                tx.set(
                    db.collection("pointTransactions").document(revId),
                    mapOf(
                        "transactionId" to revId,
                        "userId" to commission.referrerId,
                        "taskTitle" to "Commission Reversal",
                        "type" to "COMMISSION_REVERSAL",
                        "points" to -commission.commissionPoints,
                        "status" to "REVERSED",
                        "dateKey" to today,
                        "note" to "Reversed ${commission.commissionId}",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            writeAudit("COMMISSION_REVERSE", commission.id, "Reversed ${commission.commissionPoints} pts")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "referralCommissions/${commission.id}")
            Result.failure(e)
        }
    }

    // --- Support Tickets, Banners, Announcements & Settings ---

    suspend fun replyToTicket(ticketId: String, reply: String, status: String = "REPLIED"): Result<Unit> {
        return try {
            requireAdminUser()
            db.collection("supportTickets").document(ticketId).update(
                mapOf(
                    "adminReply" to reply.trim().take(1000),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAudit("TICKET_REPLY", ticketId, "Status=$status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "supportTickets/$ticketId")
            Result.failure(e)
        }
    }

    suspend fun saveBanner(
        placement: String,
        title: String,
        subtitle: String,
        imageUrl: String,
        linkUrl: String = "",
        active: Boolean
    ): Result<Unit> {
        return try {
            requireAdminUser()
            val cleanPlacement = if (placement in listOf("HOME", "REFERRAL", "POPUP")) placement else "HOME"
            db.collection("banners").document(cleanPlacement.lowercase()).set(
                mapOf(
                    "placement" to cleanPlacement,
                    "title" to title.trim().take(120),
                    "subtitle" to subtitle.trim().take(300),
                    "imageUrl" to imageUrl.trim().take(500),
                    "linkUrl" to linkUrl.trim().take(500),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAudit("BANNER_SAVE", cleanPlacement, title.trim())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "banners/$placement")
            Result.failure(e)
        }
    }

    suspend fun publishAnnouncement(heading: String, description: String, note: String, imageUrl: String, active: Boolean): Result<Unit> {
        val id = FormatUtils.generateShortId("ANN")
        return try {
            requireAdminUser()
            db.collection("announcements").document(id).set(
                mapOf(
                    "heading" to heading.trim().take(120),
                    "description" to description.trim().take(600),
                    "note" to note.trim().take(300),
                    "imageUrl" to imageUrl.trim().take(500),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAudit("ANNOUNCEMENT_PUBLISH", id, heading.trim())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "announcements/$id")
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> {
        return try {
            requireAdminUser()
            db.collection("appSettings").document("global").set(
                mapOf(
                    "pointsPerRupee" to settings.pointsPerRupee.coerceIn(1L, 10_000L),
                    "minWithdrawalPoints" to settings.minWithdrawalPoints.coerceAtLeast(60L),
                    "withdrawalFeePoints" to settings.withdrawalFeePoints.coerceAtLeast(0L),
                    "dailyTaskLimit" to settings.dailyTaskLimit.coerceIn(1L, 500L),
                    "dailyCheckinTarget" to settings.dailyCheckinTarget.coerceIn(1L, 200L),
                    "checkinDay1Reward" to settings.checkinDay1Reward.coerceAtLeast(0L),
                    "checkinDay3Reward" to settings.checkinDay3Reward.coerceAtLeast(0L),
                    "checkinDefaultReward" to settings.checkinDefaultReward.coerceAtLeast(0L),
                    "defaultTaskReward" to settings.defaultTaskReward.coerceAtLeast(0L),
                    "referralEnabled" to settings.referralEnabled,
                    "referralCommissionPercent" to settings.referralCommissionPercent.coerceIn(0L, 50L),
                    "maxDailyReferralCommission" to settings.maxDailyReferralCommission.coerceAtLeast(0L),
                    "challengeRewardPool" to settings.challengeRewardPool.coerceAtLeast(0L),
                    "challengeBannerUrl" to settings.challengeBannerUrl.trim().take(500),
                    "telegramChannelUrl" to settings.telegramChannelUrl.trim().take(500),
                    "communityGroupUrl" to settings.communityGroupUrl.trim().take(500),
                    "customerServiceUrl" to settings.customerServiceUrl.trim().take(500),
                    "maintenanceMode" to settings.maintenanceMode,
                    "maintenanceMessage" to settings.maintenanceMessage.trim()
                        .ifBlank { "App is under maintenance. Please try again a few minutes later." }
                        .take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            writeAudit("SETTINGS_UPDATE", "global", "Updated platform configuration")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "appSettings/global")
            Result.failure(e)
        }
    }
}
