package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SendMethod {
    DIRECT_INTENT,   // Mode A: WhatsApp Share/Direct Action Intent queue
    CLOUD_API        // Mode B: Official WhatsApp Business Platform Cloud API
}

enum class CampaignStatus {
    DRAFT,
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    FAILED
}

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val messageBody: String,
    val sendMethod: SendMethod = SendMethod.DIRECT_INTENT,
    val mediaUri: String? = null,
    val mediaType: String? = null, // "image", "document", "video"
    val scheduledTime: Long? = null,
    val status: CampaignStatus = CampaignStatus.DRAFT,
    val totalRecipients: Int = 0,
    val sentCount: Int = 0,
    val deliveredCount: Int = 0,
    val readCount: Int = 0,
    val failedCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val targetGroup: String? = null,
    val complianceWarningAcknowledged: Boolean = true
)
