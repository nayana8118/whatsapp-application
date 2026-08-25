package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "message_templates")
data class MessageTemplate(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "Marketing", // Marketing, Utility, Support, Promotion, Notification
    val language: String = "en_US",
    val isApprovedOnCloudApi: Boolean = true,
    val cloudTemplateName: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
