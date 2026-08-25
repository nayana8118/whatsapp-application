package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.Campaign
import com.example.data.model.CampaignRecipient
import com.example.data.model.CampaignStatus
import com.example.data.model.RecipientStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    fun getAllCampaigns(): Flow<List<Campaign>>

    @Query("SELECT * FROM campaigns WHERE id = :id")
    suspend fun getCampaignById(id: Long): Campaign?

    @Query("SELECT * FROM campaigns WHERE id = :id")
    fun observeCampaignById(id: Long): Flow<Campaign?>

    @Query("SELECT * FROM campaigns WHERE status = :status ORDER BY createdAt DESC")
    fun getCampaignsByStatus(status: CampaignStatus): Flow<List<Campaign>>

    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentCampaigns(limit: Int = 5): Flow<List<Campaign>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: Campaign): Long

    @Update
    suspend fun updateCampaign(campaign: Campaign)

    @Delete
    suspend fun deleteCampaign(campaign: Campaign)

    @Query("DELETE FROM campaigns WHERE id = :id")
    suspend fun deleteCampaignById(id: Long)

    @Query("DELETE FROM campaigns")
    suspend fun deleteAllCampaigns()

    // Recipients
    @Query("SELECT * FROM campaign_recipients WHERE campaignId = :campaignId ORDER BY id ASC")
    fun getRecipientsForCampaign(campaignId: Long): Flow<List<CampaignRecipient>>

    @Query("SELECT * FROM campaign_recipients WHERE campaignId = :campaignId ORDER BY id ASC")
    suspend fun getRecipientsList(campaignId: Long): List<CampaignRecipient>

    @Query("SELECT * FROM campaign_recipients WHERE id = :recipientId")
    suspend fun getRecipientById(recipientId: Long): CampaignRecipient?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipients(recipients: List<CampaignRecipient>): List<Long>

    @Update
    suspend fun updateRecipient(recipient: CampaignRecipient)

    @Query("UPDATE campaign_recipients SET status = :status, sentTimestamp = :timestamp, errorMessage = :errorMessage WHERE id = :id")
    suspend fun updateRecipientStatus(id: Long, status: RecipientStatus, timestamp: Long?, errorMessage: String?)

    @Query("SELECT COUNT(*) FROM campaigns")
    fun getTotalCampaignCount(): Flow<Int>

    @Query("SELECT SUM(sentCount) FROM campaigns")
    fun getTotalSentMessages(): Flow<Int?>

    @Query("SELECT SUM(failedCount) FROM campaigns")
    fun getTotalFailedMessages(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM campaigns WHERE status = 'SCHEDULED'")
    fun getScheduledCampaignsCount(): Flow<Int>

    @Transaction
    suspend fun recalculateCampaignStats(campaignId: Long) {
        val recipients = getRecipientsList(campaignId)
        val sent = recipients.count { it.status == RecipientStatus.SENT || it.status == RecipientStatus.DELIVERED || it.status == RecipientStatus.READ }
        val delivered = recipients.count { it.status == RecipientStatus.DELIVERED || it.status == RecipientStatus.READ }
        val read = recipients.count { it.status == RecipientStatus.READ }
        val failed = recipients.count { it.status == RecipientStatus.FAILED }
        val pending = recipients.count { it.status == RecipientStatus.PENDING }

        val campaign = getCampaignById(campaignId) ?: return
        val newStatus = when {
            pending == 0 && failed == recipients.size && recipients.isNotEmpty() -> CampaignStatus.FAILED
            pending == 0 -> CampaignStatus.COMPLETED
            sent > 0 || failed > 0 -> CampaignStatus.IN_PROGRESS
            else -> campaign.status
        }

        updateCampaign(
            campaign.copy(
                sentCount = sent,
                deliveredCount = delivered,
                readCount = read,
                failedCount = failed,
                status = newStatus,
                completedAt = if (newStatus == CampaignStatus.COMPLETED) System.currentTimeMillis() else campaign.completedAt
            )
        )
    }
}
