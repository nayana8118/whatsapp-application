package com.example.ui.campaign

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.Campaign
import com.example.data.model.CampaignRecipient
import com.example.data.model.CampaignStatus
import com.example.data.model.RecipientStatus
import com.example.data.repository.CampaignRepository
import com.example.data.repository.SettingsRepository
import com.example.service.WhatsAppIntentHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BatchSenderUiState(
    val campaign: Campaign? = null,
    val recipients: List<CampaignRecipient> = emptyList(),
    val currentIndex: Int = 0,
    val settings: AppSettings = AppSettings(),
    val isCooldownActive: Boolean = false,
    val cooldownSecondsRemaining: Int = 0,
    val isFinished: Boolean = false
) {
    val currentRecipient: CampaignRecipient?
        get() = if (currentIndex in recipients.indices) recipients[currentIndex] else null

    val pendingCount: Int
        get() = recipients.count { it.status == RecipientStatus.PENDING }

    val sentCount: Int
        get() = recipients.count { it.status == RecipientStatus.SENT || it.status == RecipientStatus.DELIVERED || it.status == RecipientStatus.READ }

    val failedCount: Int
        get() = recipients.count { it.status == RecipientStatus.FAILED }

    val skippedCount: Int
        get() = recipients.count { it.status == RecipientStatus.SKIPPED }
}

private data class QueueSenderState(
    val index: Int,
    val isCooldownActive: Boolean,
    val cooldownRemaining: Int
)

class BatchSenderViewModel(
    private val campaignId: Long,
    private val campaignRepository: CampaignRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _currentIndex = MutableStateFlow(0)
    private val _isCooldownActive = MutableStateFlow(false)
    private val _cooldownRemaining = MutableStateFlow(0)
    private var timerJob: Job? = null

    private val queueState = combine(
        _currentIndex,
        _isCooldownActive,
        _cooldownRemaining
    ) { index, cooldown, remaining ->
        QueueSenderState(index, cooldown, remaining)
    }

    val uiState: StateFlow<BatchSenderUiState> = combine(
        campaignRepository.observeCampaignById(campaignId),
        campaignRepository.getRecipientsForCampaign(campaignId),
        settingsRepository.settings,
        queueState
    ) { campaign, recipients, settings, qState ->
        val safeIndex = qState.index.coerceIn(0, (recipients.size - 1).coerceAtLeast(0))
        val finished = recipients.isNotEmpty() && recipients.none { it.status == RecipientStatus.PENDING }

        BatchSenderUiState(
            campaign = campaign,
            recipients = recipients,
            currentIndex = safeIndex,
            settings = settings ?: AppSettings(),
            isCooldownActive = qState.isCooldownActive,
            cooldownSecondsRemaining = qState.cooldownRemaining,
            isFinished = finished
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BatchSenderUiState()
    )

    init {
        findNextPendingIndex()
    }

    private fun findNextPendingIndex() {
        viewModelScope.launch {
            val list = campaignRepository.getRecipientsList(campaignId)
            val nextPending = list.indexOfFirst { it.status == RecipientStatus.PENDING }
            if (nextPending != -1) {
                _currentIndex.value = nextPending
            }
        }
    }

    fun markCurrentAndAdvance(context: Context, status: RecipientStatus, errorMessage: String? = null) {
        val current = uiState.value.currentRecipient ?: return
        viewModelScope.launch {
            campaignRepository.updateRecipientStatus(
                recipientId = current.id,
                campaignId = campaignId,
                status = status,
                errorMessage = errorMessage
            )

            // Start safety delay countdown
            val delaySec = uiState.value.settings.defaultDelaySeconds.coerceAtLeast(1)
            startCooldown(delaySec)
        }
    }

    private fun startCooldown(seconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            _isCooldownActive.value = true
            for (i in seconds downTo 1) {
                _cooldownRemaining.value = i
                delay(1000L)
            }
            _isCooldownActive.value = false
            _cooldownRemaining.value = 0

            // Move to next pending
            val list = campaignRepository.getRecipientsList(campaignId)
            val nextPending = list.indexOfFirst { it.status == RecipientStatus.PENDING }
            if (nextPending != -1) {
                _currentIndex.value = nextPending
            }
        }
    }

    fun jumpToIndex(index: Int) {
        if (index in uiState.value.recipients.indices) {
            _currentIndex.value = index
        }
    }

    fun skipCooldown() {
        timerJob?.cancel()
        _isCooldownActive.value = false
        _cooldownRemaining.value = 0
        val list = uiState.value.recipients
        val nextPending = list.indexOfFirst { it.status == RecipientStatus.PENDING }
        if (nextPending != -1) {
            _currentIndex.value = nextPending
        }
    }

    class Factory(
        private val campaignId: Long,
        private val campaignRepository: CampaignRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BatchSenderViewModel(campaignId, campaignRepository, settingsRepository) as T
        }
    }
}
