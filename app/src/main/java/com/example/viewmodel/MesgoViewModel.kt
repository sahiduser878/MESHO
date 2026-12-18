package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.UiState
import com.example.data.AnnouncementItem
import com.example.data.AppSettings
import com.example.data.BannerItem
import com.example.data.DailyCheckin
import com.example.data.GameScore
import com.example.data.MesgoRepository
import com.example.data.PointTransaction
import com.example.data.PromotionItem
import com.example.data.PublicWithdrawal
import com.example.data.ReferralCommission
import com.example.data.ReferralRecord
import com.example.data.SupportTicket
import com.example.data.TaskAssignment
import com.example.data.TaskItem
import com.example.data.TaskSubmission
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MS = 5000L

private fun <T> Flow<T>.toSafeUiState(initial: UiState<T> = UiState.Loading, fallback: T? = null): Flow<UiState<T>> =
    this.map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            if (fallback != null) {
                emit(UiState.Success(fallback))
            } else {
                emit(UiState.Error((fsError ?: error).localizedMessage ?: "Unable to sync data."))
            }
        }

class MesgoViewModel(
    private val repository: MesgoRepository,
    val currentUserId: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists()
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .toSafeUiState()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val isAdmin: StateFlow<Boolean> =
        repository.observeIsAdmin(currentUserId)
            .catch { emit(false) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val settings: StateFlow<AppSettings> =
        repository.observeAppSettings()
            .catch { emit(AppSettings()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppSettings())

    val tasksState: StateFlow<UiState<List<TaskItem>>> =
        repository.observeActiveTasks()
            .toSafeUiState(fallback = emptyList())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val assignments: StateFlow<List<TaskAssignment>> =
        repository.observeUserAssignments(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val submissions: StateFlow<List<TaskSubmission>> =
        repository.observeUserSubmissions(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val transactions: StateFlow<List<PointTransaction>> =
        repository.observeUserTransactions(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val withdrawals: StateFlow<List<WithdrawalRequest>> =
        repository.observeUserWithdrawals(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val publicWithdrawals: StateFlow<List<PublicWithdrawal>> =
        repository.observePublicWithdrawals()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val referrals: StateFlow<List<ReferralRecord>> =
        repository.observeUserReferrals(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val commissions: StateFlow<List<ReferralCommission>> =
        repository.observeUserCommissions(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val checkins: StateFlow<List<DailyCheckin>> =
        repository.observeUserCheckins(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val banners: StateFlow<List<BannerItem>> =
        repository.observeBanners()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val announcements: StateFlow<List<AnnouncementItem>> =
        repository.observeAnnouncements()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val promotions: StateFlow<List<PromotionItem>> =
        repository.observePromotions()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val supportTickets: StateFlow<List<SupportTicket>> =
        repository.observeUserTickets(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val gameScores: StateFlow<List<GameScore>> =
        repository.observeGameScores()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    fun clearMessages() {
        _statusMessage.value = null
        _errorMessage.value = null
    }

    fun showNotice(message: String) {
        _statusMessage.value = message
    }

    fun showError(message: String) {
        _errorMessage.value = message
    }

    fun completeOnboarding(
        mobile: String,
        inviteCode: String,
        privacyAccepted: Boolean,
        languageCode: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.completeOnboarding(mobile, inviteCode, privacyAccepted, languageCode)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Welcome to LinkGo Task!"
            }.onFailure {
                _errorMessage.value = it.message ?: "Could not save profile details."
            }
        }
    }

    fun changeLanguage(languageCode: String) {
        viewModelScope.launch {
            repository.updateLanguage(languageCode)
                .onSuccess { _statusMessage.value = "Language updated" }
                .onFailure { _errorMessage.value = it.message ?: "Failed to update language." }
        }
    }

    fun dismissAnnouncement(announcementId: String) {
        viewModelScope.launch {
            repository.dismissAnnouncement(announcementId)
        }
    }

    fun submitTaskProof(
        task: TaskItem,
        userDisplayCode: String,
        proofBase64: String,
        proofNote: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitTaskProof(task, userDisplayCode, proofBase64, proofNote)
            _isBusy.value = false
            res.onSuccess { txId ->
                _statusMessage.value = "Proof submitted ($txId). Pending Verification."
                onDone()
            }.onFailure {
                _errorMessage.value = it.message ?: "Proof submission failed."
            }
        }
    }

    fun submitWithdrawal(
        profile: UserProfile,
        bankName: String,
        accountHolderName: String,
        accountNumber: String,
        phoneNumber: String,
        ifscCode: String,
        requestedPoints: Long,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitWithdrawalRequest(
                profile = profile,
                settings = settings.value,
                bankName = bankName,
                accountHolderName = accountHolderName,
                accountNumber = accountNumber,
                phoneNumber = phoneNumber,
                ifscCode = ifscCode,
                requestedPoints = requestedPoints
            )
            _isBusy.value = false
            res.onSuccess { wdId ->
                _statusMessage.value = "Withdrawal request $wdId submitted for review."
                onDone()
            }.onFailure {
                _errorMessage.value = it.message ?: "Withdrawal submission failed."
            }
        }
    }

    fun claimDailyCheckin(profile: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.claimDailyCheckin(profile, settings.value)
            _isBusy.value = false
            res.onSuccess { pts ->
                _statusMessage.value = "Check-in claimed! +$pts bonus points recorded for review."
            }.onFailure {
                _errorMessage.value = it.message ?: "Unable to claim check-in."
            }
        }
    }

    fun submitSupportTicket(displayCode: String, subject: String, message: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitSupportTicket(displayCode, subject, message)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Support ticket submitted."
                onDone()
            }.onFailure {
                _errorMessage.value = it.message ?: "Failed to submit ticket."
            }
        }
    }

    fun recordGameScore(playerLabel: String, score: Long, durationSec: Long) {
        viewModelScope.launch {
            repository.recordGameScore(playerLabel, score, durationSec)
        }
    }
}
