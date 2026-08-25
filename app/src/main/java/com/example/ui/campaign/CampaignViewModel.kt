package com.example.ui.campaign

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.Campaign
import com.example.data.model.CampaignRecipient
import com.example.data.model.CampaignStatus
import com.example.data.model.RecipientStatus
import com.example.data.model.SendMethod
import com.example.data.repository.CampaignRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CampaignHistoryUiState(
    val campaigns: List<Campaign> = emptyList(),
    val filterStatus: CampaignStatus? = null,
    val isLoading: Boolean = false,
    val message: String? = null
)

data class CampaignDetailUiState(
    val campaign: Campaign? = null,
    val recipients: List<CampaignRecipient> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val isExecutingCloudApi: Boolean = false,
    val currentSendingIndex: Int = 0,
    val currentRecipientName: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CampaignViewModel(
    private val campaignRepository: CampaignRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _filterStatus = MutableStateFlow<CampaignStatus?>(null)
    private val _message = MutableStateFlow<String?>(null)

    val historyUiState: StateFlow<CampaignHistoryUiState> = combine(
        campaignRepository.allCampaigns,
        _filterStatus,
        _message
    ) { campaigns, filter, msg ->
        val filtered = if (filter == null) campaigns else campaigns.filter { it.status == filter }
        CampaignHistoryUiState(
            campaigns = filtered,
            filterStatus = filter,
            isLoading = false,
            message = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CampaignHistoryUiState(isLoading = true)
    )

    fun setFilterStatus(status: CampaignStatus?) {
        _filterStatus.value = status
    }

    fun deleteCampaign(campaign: Campaign) {
        viewModelScope.launch {
            campaignRepository.deleteCampaign(campaign)
            _message.value = "Campaign deleted"
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    // Detail Screen functions
    fun observeCampaignDetail(campaignId: Long): StateFlow<CampaignDetailUiState> {
        val detailState = MutableStateFlow(CampaignDetailUiState())

        viewModelScope.launch {
            combine(
                campaignRepository.observeCampaignById(campaignId),
                campaignRepository.getRecipientsForCampaign(campaignId),
                settingsRepository.settings
            ) { campaign, recipients, settings ->
                CampaignDetailUiState(
                    campaign = campaign,
                    recipients = recipients,
                    settings = settings ?: AppSettings()
                )
            }.collect {
                detailState.value = it
            }
        }
        return detailState
    }

    fun runCloudApiCampaign(campaignId: Long, onFinish: (Boolean) -> Unit) {
        viewModelScope.launch {
            val settings = settingsRepository.getSettingsDirect()
            val success = campaignRepository.executeCloudApiCampaign(
                campaignId = campaignId,
                settings = settings,
                onProgress = { current, total, name ->
                    // Progress handled internally
                }
            )
            onFinish(success)
        }
    }

    fun retryFailedRecipients(campaignId: Long) {
        viewModelScope.launch {
            val recipients = campaignRepository.getRecipientsList(campaignId)
            val failedRecipients = recipients.filter { it.status == RecipientStatus.FAILED }

            for (r in failedRecipients) {
                campaignRepository.updateRecipientStatus(r.id, campaignId, RecipientStatus.PENDING, null)
            }
        }
    }

    class Factory(
        private val campaignRepository: CampaignRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CampaignViewModel(campaignRepository, settingsRepository) as T
        }
    }
}
