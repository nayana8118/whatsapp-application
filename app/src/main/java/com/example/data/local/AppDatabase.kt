package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AppSettings
import com.example.data.model.Campaign
import com.example.data.model.CampaignRecipient
import com.example.data.model.CampaignStatus
import com.example.data.model.Contact
import com.example.data.model.ContactGroup
import com.example.data.model.MessageTemplate
import com.example.data.model.RecipientStatus
import com.example.data.model.SendMethod
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter
    fun fromSendMethod(value: SendMethod): String = value.name

    @TypeConverter
    fun toSendMethod(value: String): SendMethod = try {
        SendMethod.valueOf(value)
    } catch (e: Exception) {
        SendMethod.DIRECT_INTENT
    }

    @TypeConverter
    fun fromCampaignStatus(value: CampaignStatus): String = value.name

    @TypeConverter
    fun toCampaignStatus(value: String): CampaignStatus = try {
        CampaignStatus.valueOf(value)
    } catch (e: Exception) {
        CampaignStatus.DRAFT
    }

    @TypeConverter
    fun fromRecipientStatus(value: RecipientStatus): String = value.name

    @TypeConverter
    fun toRecipientStatus(value: String): RecipientStatus = try {
        RecipientStatus.valueOf(value)
    } catch (e: Exception) {
        RecipientStatus.PENDING
    }
}

@Database(
    entities = [
        Contact::class,
        ContactGroup::class,
        Campaign::class,
        CampaignRecipient::class,
        MessageTemplate::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun campaignDao(): CampaignDao
    abstract fun templateDao(): TemplateDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(
            context: Context,
            scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
        ): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "whats_bulk_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(
                        database.contactDao(),
                        database.templateDao(),
                        database.settingsDao()
                    )
                }
            }
        }

        suspend fun populateInitialData(
            contactDao: ContactDao,
            templateDao: TemplateDao,
            settingsDao: SettingsDao
        ) {
            // Initial Settings
            settingsDao.insertSettings(
                AppSettings(
                    id = 1,
                    cloudApiPhoneNumberId = "",
                    cloudApiAccessToken = "",
                    cloudApiWabaId = "",
                    defaultDelaySeconds = 3,
                    maxRecipientsWarningThreshold = 50,
                    enforceOptInOnly = true,
                    antiSpamNoticeAcknowledged = true,
                    useWhatsAppBusinessIfAvailable = true,
                    enableSoundHapticOnSend = true,
                    autoProgressNextRecipient = false
                )
            )

            // Initial Groups
            contactDao.insertGroup(ContactGroup(name = "VIP Clients", description = "High-priority customers", colorHex = "#008069"))
            contactDao.insertGroup(ContactGroup(name = "New Leads", description = "Prospective customers who opted in", colorHex = "#128C7E"))
            contactDao.insertGroup(ContactGroup(name = "Subscribers", description = "Newsletter and promo opt-ins", colorHex = "#0288D1"))
            contactDao.insertGroup(ContactGroup(name = "Event Attendees", description = "Webinar and workshop participants", colorHex = "#7B1FA2"))

            // Sample compliant Contacts with opt-in status
            contactDao.insertContacts(
                listOf(
                    Contact(
                        name = "Sarah Jenkins",
                        phoneNumber = "+14155552671",
                        groupName = "VIP Clients",
                        company = "Apex Tech",
                        isOptedIn = true,
                        customField = "Gold Member",
                        notes = "Requested updates on new software releases"
                    ),
                    Contact(
                        name = "Marcus Chen",
                        phoneNumber = "+14155559823",
                        groupName = "VIP Clients",
                        company = "Chen Logistics",
                        isOptedIn = true,
                        customField = "Enterprise Tier",
                        notes = "Prefers morning updates"
                    ),
                    Contact(
                        name = "Priya Sharma",
                        phoneNumber = "+919876543210",
                        groupName = "New Leads",
                        company = "DevStudio Labs",
                        isOptedIn = true,
                        customField = "Inquiry: Pro Plan",
                        notes = "Signed up via website landing page"
                    ),
                    Contact(
                        name = "David Miller",
                        phoneNumber = "+447700900123",
                        groupName = "Subscribers",
                        company = "Miller Dynamics",
                        isOptedIn = true,
                        customField = "Quarterly Promo",
                        notes = "Opted-in during checkout"
                    ),
                    Contact(
                        name = "Elena Rostova",
                        phoneNumber = "+491512345678",
                        groupName = "Event Attendees",
                        company = "Aero Innovations",
                        isOptedIn = true,
                        customField = "Keynote Attendee",
                        notes = "Registered for Summer Product Summit"
                    ),
                    Contact(
                        name = "Alex Vance",
                        phoneNumber = "+12025550144",
                        groupName = "General",
                        company = "Quantum Corp",
                        isOptedIn = false,
                        customField = "Pending Confirmation",
                        notes = "Awaiting explicit marketing consent"
                    )
                )
            )

            // Initial Templates
            templateDao.insertTemplates(
                listOf(
                    MessageTemplate(
                        title = "Order Ready Notification",
                        content = "Hello {name}, your order from {company} is ready for dispatch on {date}! Let us know if you need any assistance.",
                        category = "Utility",
                        isApprovedOnCloudApi = true,
                        cloudTemplateName = "order_status_update"
                    ),
                    MessageTemplate(
                        title = "Special Customer Offer",
                        content = "Hello {name}, thank you for being a valued {custom_field} customer at {company}. We have an exclusive 20% discount offer for you this week!",
                        category = "Marketing",
                        isApprovedOnCloudApi = true,
                        cloudTemplateName = "exclusive_customer_discount"
                    ),
                    MessageTemplate(
                        title = "Appointment Reminder",
                        content = "Hi {name}, this is a quick reminder of your upcoming appointment with {company} scheduled for {date}. Reply '1' to confirm or '2' to reschedule.",
                        category = "Notification",
                        isApprovedOnCloudApi = true,
                        cloudTemplateName = "appointment_reminder_v1"
                    ),
                    MessageTemplate(
                        title = "Event Invitation",
                        content = "Dear {name}, we are delighted to invite you to our special event on {date}. As our {custom_field}, your reserved pass is ready.",
                        category = "Marketing",
                        isApprovedOnCloudApi = true,
                        cloudTemplateName = "event_invite_pass"
                    )
                )
            )
        }
    }
}
