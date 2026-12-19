package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayCode: String = "",
    val displayName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val referralCode: String = "",
    val referredByCode: String = "",
    val referredByUid: String = "",
    val preferredLanguage: String = "en",
    val privacyAccepted: Boolean = false,
    val profileCompleted: Boolean = false,
    val dismissedAnnouncementId: String = "",
    val suspended: Boolean = false,
    val warningMessage: String = "",
    val warningCount: Long = 0L,
    val balancePoints: Long = 0L,
    val todayEarnings: Long = 0L,
    val todayPromotion: Long = 0L,
    val totalEarned: Long = 0L,
    val totalCommission: Long = 0L,
    val approvedTasksToday: Long = 0L,
    val lastApprovedDate: String = "",
    val streakDays: Long = 0L,
    val lastCheckinDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRole(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "ADMIN",
    @ServerTimestamp val assignedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskItem(
    @DocumentId val id: String = "",
    val taskCode: String = "",
    val title: String = "",
    val category: String = "WEBSITE", // WEBSITE, WHATSAPP, PROMO
    val description: String = "",
    val instructions: String = "",
    val url: String = "",
    val logoUrl: String = "",
    val rewardPoints: Long = 15L,
    val dailyLimit: Long = 100L,
    val assignmentType: String = "ALL", // ALL, SPECIFIC
    val assignedUserId: String = "",
    val startDate: String = "",
    val expirationDate: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskAssignment(
    @DocumentId val id: String = "",
    val taskId: String = "",
    val userId: String = "",
    val assignedBy: String = "",
    val status: String = "ASSIGNED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskSubmission(
    @DocumentId val id: String = "",
    val transactionId: String = "",
    val userId: String = "",
    val userDisplayCode: String = "",
    val taskId: String = "",
    val taskCode: String = "",
    val taskTitle: String = "",
    val rewardPoints: Long = 0L,
    val proofPreviewBase64: String = "",
    val proofNote: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val rejectionReason: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PointTransaction(
    @DocumentId val id: String = "",
    val transactionId: String = "",
    val userId: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val type: String = "TASK_REWARD",
    val points: Long = 0L,
    val status: String = "APPROVED",
    val dateKey: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val withdrawalId: String = "",
    val userId: String = "",
    val userDisplayCode: String = "",
    val method: String = "Bank Transfer",
    val country: String = "India",
    val bankName: String = "",
    val accountHolderName: String = "",
    val accountNumber: String = "",
    val phoneNumber: String = "",
    val ifscCode: String = "",
    val requestedPoints: Long = 12000L,
    val feePoints: Long = 200L,
    val payablePoints: Long = 11800L,
    val inrAmount: Double = 200.0,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED, PAID
    val adminRemarks: String = "",
    val paymentReference: String = "",
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicWithdrawal(
    @DocumentId val id: String = "",
    val maskedUser: String = "",
    val inrAmount: Double = 0.0,
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val referrerId: String = "",
    val referrerCode: String = "",
    val referredUserId: String = "",
    val referredDisplayCode: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralCommission(
    @DocumentId val id: String = "",
    val commissionId: String = "",
    val referrerId: String = "",
    val referredUserId: String = "",
    val sourceTransactionId: String = "",
    val sourcePoints: Long = 0L,
    val commissionPoints: Long = 0L,
    val commissionPercent: Long = 10L,
    val status: String = "CREDITED", // CREDITED, REVERSED
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyCheckin(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val dayNumber: Long = 1L,
    val approvedTasksCount: Long = 0L,
    val rewardPoints: Long = 60L,
    val status: String = "CLAIMED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromotionItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val badge: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BannerItem(
    @DocumentId val id: String = "",
    val placement: String = "HOME", // HOME, REFERRAL, POPUP
    val title: String = "",
    val subtitle: String = "",
    val imageUrl: String = "",
    val linkUrl: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementItem(
    @DocumentId val id: String = "",
    val heading: String = "",
    val description: String = "",
    val note: String = "",
    val imageUrl: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userDisplayCode: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN", // OPEN, REPLIED, CLOSED
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "global",
    val pointsPerRupee: Long = 60L,
    val minWithdrawalPoints: Long = 12000L,
    val withdrawalFeePoints: Long = 200L,
    val dailyTaskLimit: Long = 100L,
    val dailyCheckinTarget: Long = 40L,
    val checkinDay1Reward: Long = 120L,
    val checkinDay3Reward: Long = 120L,
    val checkinDefaultReward: Long = 120L,
    val defaultTaskReward: Long = 15L,
    val referralEnabled: Boolean = true,
    val referralCommissionPercent: Long = 10L,
    val maxDailyReferralCommission: Long = 5000L,
    val challengeRewardPool: Long = 2000L,
    val challengeBannerUrl: String = "",
    val telegramChannelUrl: String = "https://t.me/",
    val communityGroupUrl: String = "https://t.me/",
    val customerServiceUrl: String = "https://t.me/",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "App is under maintenance. Please try again a few minutes later.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminAuditLog(
    @DocumentId val id: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val action: String = "",
    val targetId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameScore(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerLabel: String = "",
    val score: Long = 0L,
    val durationSec: Long = 30L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
