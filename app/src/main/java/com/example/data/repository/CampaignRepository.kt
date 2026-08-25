package com.example.data.repository

import com.example.data.local.CampaignDao
import com.example.data.local.ContactDao
import com.example.data.model.AppSettings
import com.example.data.model.Campaign
import com.example.data.model.CampaignRecipient
import com.example.data.model.CampaignStatus
import com.example.data.model.RecipientStatus
import com.example.data.model.SendMethod
import com.example.service.CloudApiResult
import com.example.service.MessagePersonalizer
import com.example.service.WhatsAppCloudApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CampaignRepository(
    private val campaignDao: CampaignDao,
    private val contactDao: ContactDao,
    private val cloudApiClient: WhatsAppCloudApiClient
) {

    val allCampaigns: Flow<List<Campaign>> = campaignDao.getAllCampaigns()
    val recentCampaigns: Flow<List<Campaign>> = campaignDao.getRecentCampaigns(5)
    val totalCampaignsCount: Flow<Int> = campaignDao.getTotalCampaignCount()
    val totalSentCount: Flow<Int?> = campaignDao.getTotalSentMessages()
    val totalFailedCount: Flow<Int?> = campaignDao.getTotalFailedMessages()
    val scheduledCount: Flow<Int> = campaignDao.getScheduledCampaignsCount()

    fun getRecipientsForCampaign(campaignId: Long): Flow<List<CampaignRecipient>> =
        campaignDao.getRecipientsForCampaign(campaignId)

    suspend fun getRecipientsList(campaignId: Long): List<CampaignRecipient> =
        campaignDao.getRecipientsList(campaignId)

    fun observeCampaignById(id: Long): Flow<Campaign?> = campaignDao.observeCampaignById(id)

    suspend fun getCampaignById(id: Long): Campaign? = campaignDao.getCampaignById(id)

    suspend fun createCampaign(
        name: String,
        messageBody: String,
        sendMethod: SendMethod,
        targetContactIds: List<Long>,
        mediaUri: String? = null,
        mediaType: String? = null,
        scheduledTime: Long? = null,
        targetGroup: String? = null
    ): Long = withContext(Dispatchers.IO) {
        val contacts = contactDao.getContactsByIds(targetContactIds)

        val initialStatus = if (scheduledTime != null && scheduledTime > System.currentTimeMillis()) {
            CampaignStatus.SCHEDULED
        } else {
            CampaignStatus.DRAFT
        }

        val campaign = Campaign(
            name = name,
            messageBody = messageBody,
            sendMethod = sendMethod,
            mediaUri = mediaUri,
            mediaType = mediaType,
            scheduledTime = scheduledTime,
            status = initialStatus,
            totalRecipients = contacts.size,
            targetGroup = targetGroup
        )

        val campaignId = campaignDao.insertCampaign(campaign)

        // Generate personalized messages for each recipient
        val recipients = contacts.map { contact ->
            val personalizedText = MessagePersonalizer.personalize(
                template = messageBody,
                contact = contact
            )
            CampaignRecipient(
                campaignId = campaignId,
                contactId = contact.id,
                contactName = contact.name,
                phoneNumber = contact.phoneNumber,
                personalizedMessage = personalizedText,
                status = RecipientStatus.PENDING
            )
        }

        campaignDao.insertRecipients(recipients)
        campaignId
    }

    suspend fun updateRecipientStatus(
        recipientId: Long,
        campaignId: Long,
        status: RecipientStatus,
        errorMessage: String? = null
    ) = withContext(Dispatchers.IO) {
        val timestamp = if (status == RecipientStatus.SENT || status == RecipientStatus.DELIVERED || status == RecipientStatus.READ) {
            System.currentTimeMillis()
        } else null

        campaignDao.updateRecipientStatus(recipientId, status, timestamp, errorMessage)
        campaignDao.recalculateCampaignStats(campaignId)
    }

    /**
     * Executes official WhatsApp Cloud API sending sequentially with policy delay
     */
    suspend fun executeCloudApiCampaign(
        campaignId: Long,
        settings: AppSettings,
        onProgress: (current: Int, total: Int, recipientName: String) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        val campaign = campaignDao.getCampaignById(campaignId) ?: return@withContext false
        val recipients = campaignDao.getRecipientsList(campaignId).filter { it.status == RecipientStatus.PENDING || it.status == RecipientStatus.FAILED }

        if (recipients.isEmpty()) {
            campaignDao.recalculateCampaignStats(campaignId)
            return@withContext true
        }

        campaignDao.updateCampaign(campaign.copy(status = CampaignStatus.IN_PROGRESS))

        val contactIdsToUpdate = mutableListOf<Long>()
        var success = true

        for ((index, recipient) in recipients.withIndex()) {
            onProgress(index + 1, recipients.size, recipient.contactName)

            val result = cloudApiClient.sendMessage(
                phoneNumberId = settings.cloudApiPhoneNumberId,
                accessToken = settings.cloudApiAccessToken,
                toPhoneNumber = recipient.phoneNumber,
                textMessage = recipient.personalizedMessage
            )

            when (result) {
                is CloudApiResult.Success -> {
                    campaignDao.updateRecipientStatus(
                        id = recipient.id,
                        status = RecipientStatus.SENT,
                        timestamp = System.currentTimeMillis(),
                        errorMessage = null
                    )
                    contactIdsToUpdate.add(recipient.contactId)
                }
                is CloudApiResult.Error -> {
                    campaignDao.updateRecipientStatus(
                        id = recipient.id,
                        status = RecipientStatus.FAILED,
                        timestamp = null,
                        errorMessage = result.message
                    )
                    if (result.isRateLimit) {
                        // Rate limit encountered: stop further sending to avoid account policy issues
                        success = false
                        break
                    }
                }
            }

            // Respect configured safety pacing delay
            if (index < recipients.size - 1) {
                delay((settings.defaultDelaySeconds.coerceAtLeast(1) * 1000L))
            }
        }

        if (contactIdsToUpdate.isNotEmpty()) {
            contactDao.updateLastCampaignDate(contactIdsToUpdate, System.currentTimeMillis())
        }

        campaignDao.recalculateCampaignStats(campaignId)
        success
    }

    suspend fun deleteCampaign(campaign: Campaign) {
        campaignDao.deleteCampaign(campaign)
    }

    suspend fun deleteCampaignById(id: Long) {
        campaignDao.deleteCampaignById(id)
    }

    suspend fun deleteAllCampaigns() {
        campaignDao.deleteAllCampaigns()
    }
}
