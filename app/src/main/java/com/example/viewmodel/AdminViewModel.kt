package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminAuditLog
import com.example.data.AdminRepository
import com.example.data.AppSettings
import com.example.data.ReferralCommission
import com.example.data.ReferralRecord
import com.example.data.SupportTicket
import com.example.data.TaskItem
import com.example.data.TaskSubmission
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepo: AdminRepository
) : ViewModel() {

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    val users: StateFlow<List<UserProfile>> = adminRepo.observeAllUsers()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tasks: StateFlow<List<TaskItem>> = adminRepo.observeAllTasks()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val submissions: StateFlow<List<TaskSubmission>> = adminRepo.observeAllSubmissions()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val withdrawals: StateFlow<List<WithdrawalRequest>> = adminRepo.observeAllWithdrawals()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val referrals: StateFlow<List<ReferralRecord>> = adminRepo.observeAllReferrals()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val commissions: StateFlow<List<ReferralCommission>> = adminRepo.observeAllCommissions()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val tickets: StateFlow<List<SupportTicket>> = adminRepo.observeAllTickets()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val auditLogs: StateFlow<List<AdminAuditLog>> = adminRepo.observeAuditLogs()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun clearFeedback() { _feedback.value = null }

    fun saveTask(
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
        active: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            adminRepo.saveTask(
                existingId, taskCode, title, category, description, instructions,
                url, logoUrl, rewardPoints, dailyLimit, assignmentType, assignedUserId, active
            ).onSuccess {
                _feedback.value = "Task saved."
                onSuccess()
            }.onFailure {
                _feedback.value = it.message ?: "Failed to save task."
            }
            _busy.value = false
        }
    }

    fun bulkAddTasks(rawLines: String, category: String, rewardPoints: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            adminRepo.bulkAddTasks(rawLines, category, rewardPoints)
                .onSuccess { count ->
                    _feedback.value = "Imported $count tasks."
                    onSuccess()
                }
                .onFailure { _feedback.value = it.message ?: "Bulk import failed." }
            _busy.value = false
        }
    }

    fun toggleTaskActive(taskId: String, active: Boolean) {
        viewModelScope.launch {
            adminRepo.toggleTaskActive(taskId, active)
                .onSuccess { _feedback.value = if (active) "Task activated." else "Task paused." }
                .onFailure { _feedback.value = it.message ?: "Update failed." }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            adminRepo.deleteTask(taskId)
                .onSuccess { _feedback.value = "Task deleted." }
                .onFailure { _feedback.value = it.message ?: "Delete failed." }
        }
    }

    fun approveSubmission(submission: TaskSubmission, settings: AppSettings) {
        viewModelScope.launch {
            _busy.value = true
            adminRepo.approveSubmission(submission, settings)
                .onSuccess { _feedback.value = "Approved ${submission.taskCode} & credited points." }
                .onFailure { _feedback.value = it.message ?: "Approval failed." }
            _busy.value = false
        }
    }

    fun rejectSubmission(submission: TaskSubmission, reason: String) {
        viewModelScope.launch {
            _busy.value = true
            adminRepo.rejectSubmission(submission, reason)
                .onSuccess { _feedback.value = "Rejected submission." }
                .onFailure { _feedback.value = it.message ?: "Rejection failed." }
            _busy.value = false
        }
    }

    fun setUserSuspended(userId: String, suspended: Boolean) {
        viewModelScope.launch {
            adminRepo.setUserSuspended(userId, suspended)
                .onSuccess { _feedback.value = if (suspended) "User suspended." else "User reactivated." }
                .onFailure { _feedback.value = it.message ?: "Action failed." }
        }
    }

    fun sendUserWarning(userId: String, message: String) {
        viewModelScope.launch {
            adminRepo.sendUserWarning(userId, message)
                .onSuccess { _feedback.value = "Official warning sent to user." }
                .onFailure { _feedback.value = it.message ?: "Failed to send warning." }
        }
    }

    fun clearUserWarning(userId: String) {
        viewModelScope.launch {
            adminRepo.clearUserWarning(userId)
                .onSuccess { _feedback.value = "Active warning cleared." }
                .onFailure { _feedback.value = it.message ?: "Failed to clear warning." }
        }
    }

    fun adjustUserBalance(userId: String, deltaPoints: Long, note: String) {
        viewModelScope.launch {
            adminRepo.adjustUserBalance(userId, deltaPoints, note)
                .onSuccess { _feedback.value = "Balance adjusted by $deltaPoints Points." }
                .onFailure { _feedback.value = it.message ?: "Adjustment failed." }
        }
    }

    fun updateWithdrawalStatus(w: WithdrawalRequest, status: String, remarks: String, ref: String = "") {
        viewModelScope.launch {
            _busy.value = true
            adminRepo.updateWithdrawalStatus(w, status, remarks, ref)
                .onSuccess { _feedback.value = "Withdrawal marked $status." }
                .onFailure { _feedback.value = it.message ?: "Update failed." }
            _busy.value = false
        }
    }

    fun reverseCommission(c: ReferralCommission) {
        viewModelScope.launch {
            adminRepo.reverseCommission(c)
                .onSuccess { _feedback.value = "Commission reversed with audit trail." }
                .onFailure { _feedback.value = it.message ?: "Reversal failed." }
        }
    }

    fun replyToTicket(ticketId: String, reply: String, status: String = "REPLIED") {
        viewModelScope.launch {
            adminRepo.replyToTicket(ticketId, reply, status)
                .onSuccess { _feedback.value = "Ticket updated." }
                .onFailure { _feedback.value = it.message ?: "Reply failed." }
        }
    }

    fun saveBanner(
        placement: String,
        title: String,
        subtitle: String,
        imageUrl: String,
        linkUrl: String = "",
        active: Boolean = true
    ) {
        viewModelScope.launch {
            adminRepo.saveBanner(placement, title, subtitle, imageUrl, linkUrl, active)
                .onSuccess { _feedback.value = "$placement banner saved." }
                .onFailure { _feedback.value = it.message ?: "Failed to save banner." }
        }
    }

    fun publishAnnouncement(heading: String, description: String, note: String, imageUrl: String, active: Boolean) {
        viewModelScope.launch {
            adminRepo.publishAnnouncement(heading, description, note, imageUrl, active)
                .onSuccess { _feedback.value = "Popup announcement published." }
                .onFailure { _feedback.value = it.message ?: "Publish failed." }
        }
    }

    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch {
            _busy.value = true
            adminRepo.saveAppSettings(settings)
                .onSuccess { _feedback.value = "Platform settings saved." }
                .onFailure { _feedback.value = it.message ?: "Failed to save settings." }
            _busy.value = false
        }
    }
}
