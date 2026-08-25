package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey
    val id: Int = 1,
    val cloudApiPhoneNumberId: String = "",
    val cloudApiAccessToken: String = "",
    val cloudApiWabaId: String = "",
    val defaultDelaySeconds: Int = 3,
    val maxRecipientsWarningThreshold: Int = 50,
    val enforceOptInOnly: Boolean = true,
    val antiSpamNoticeAcknowledged: Boolean = false,
    val useWhatsAppBusinessIfAvailable: Boolean = true,
    val enableSoundHapticOnSend: Boolean = true,
    val autoProgressNextRecipient: Boolean = false,
    val dailySendLimit: Int = 200
)

