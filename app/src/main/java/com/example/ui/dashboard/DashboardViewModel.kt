package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Campaign
import com.example.data.repository.CampaignRepository
import com.example.data.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val totalContacts: Int = 0,
    val optedInContacts: Int = 0,
    val totalCampaigns: Int = 0,
    val totalSent: Int = 0,
    val totalFailed: Int = 0,
    val scheduledCampaigns: Int = 0,
    val recentCampaigns: List<Campaign> = emptyList(),
    val isLoading: Boolean = false
)

private data class ContactStats(val total: Int, val optedIn: Int)
private data class CampaignStats(
    val total: Int,
    val sent: Int,
    val failed: Int,
    val scheduled: Int,
    val recent: List<Campaign>
)

class DashboardViewModel(
    private val contactRepository: ContactRepository,
    private val campaignRepository: CampaignRepository
) : ViewModel() {

    private val contactStats = combine(
        contactRepository.totalCount,
        contactRepository.optedInCount
    ) { total, optedIn ->
        ContactStats(total, optedIn)
    }

    private val campaignStats = combine(
        campaignRepository.totalCampaignsCount,
        campaignRepository.totalSentCount,
        campaignRepository.totalFailedCount,
        campaignRepository.scheduledCount,
        campaignRepository.recentCampaigns
    ) { total, sent, failed, scheduled, recent ->
        CampaignStats(
            total = total,
            sent = sent ?: 0,
            failed = failed ?: 0,
            scheduled = scheduled,
            recent = recent
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        contactStats,
        campaignStats
    ) { cStats, cpStats ->
        DashboardUiState(
            totalContacts = cStats.total,
            optedInContacts = cStats.optedIn,
            totalCampaigns = cpStats.total,
            totalSent = cpStats.sent,
            totalFailed = cpStats.failed,
            scheduledCampaigns = cpStats.scheduled,
            recentCampaigns = cpStats.recent,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(isLoading = true)
    )

    class Factory(
        private val contactRepository: ContactRepository,
        private val campaignRepository: CampaignRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(contactRepository, campaignRepository) as T
        }
    }
}
