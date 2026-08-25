package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val groupName: String = "General",
    val isOptedIn: Boolean = true,
    val company: String = "",
    val customField: String = "",
    val createdDate: Long = System.currentTimeMillis(),
    val lastCampaignDate: Long? = null,
    val notes: String = ""
)
