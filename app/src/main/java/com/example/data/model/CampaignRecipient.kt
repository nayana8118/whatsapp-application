package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class RecipientStatus {
    PENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED,
    SKIPPED
}

@Entity(
    tableName = "campaign_recipients",
    foreignKeys = [
        ForeignKey(
            entity = Campaign::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["campaignId"]),
        Index(value = ["contactId"]),
        Index(value = ["status"])
    ]
)
data class CampaignRecipient(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val campaignId: Long,
    val contactId: Long,
    val contactName: String,
    val phoneNumber: String,
    val personalizedMessage: String,
    val status: RecipientStatus = RecipientStatus.PENDING,
    val errorMessage: String? = null,
    val sentTimestamp: Long? = null,
    val wamid: String? = null // WhatsApp message ID for Cloud API tracking
)
