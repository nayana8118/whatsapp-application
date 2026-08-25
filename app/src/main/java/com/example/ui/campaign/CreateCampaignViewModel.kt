package com.example.ui.campaign

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.Contact
import com.example.data.model.ContactGroup
import com.example.data.model.MessageTemplate
import com.example.data.model.SendMethod
import com.example.data.repository.CampaignRepository
import com.example.data.repository.ContactRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.TemplateRepository
import com.example.service.MessagePersonalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CreateCampaignUiState(
    val campaignName: String = "",
    val messageText: String = "",
    val sendMethod: SendMethod = SendMethod.DIRECT_INTENT,
    val selectedContactIds: Set<Long> = emptySet(),
    val allContacts: List<Contact> = emptyList(),
    val groups: List<ContactGroup> = emptyList(),
    val templates: List<MessageTemplate> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val mediaUri: Uri? = null,
    val mediaType: String? = null,
    val scheduledTime: Long? = null,
    val targetGroup: String? = null,
    val isCreating: Boolean = false,
    val createdCampaignId: Long? = null,
    val error: String? = null
) {
    val selectedContacts: List<Contact>
        get() = allContacts.filter { selectedContactIds.contains(it.id) }

    val nonOptedInCount: Int
        get() = selectedContacts.count { !it.isOptedIn }

    val missingVariables: Map<String, List<String>>
        get() = MessagePersonalizer.findMissingVariables(messageText, selectedContacts)

    val previewText: String
        get() = if (selectedContacts.isNotEmpty()) {
            MessagePersonalizer.personalize(messageText, selectedContacts.first())
        } else {
            MessagePersonalizer.personalize(
                messageText,
                Contact(name = "John Doe", phoneNumber = "+14155552671", company = "Acme Corp", customField = "VIP")
            )
        }
}

private data class CampaignFormState(
    val name: String,
    val messageText: String,
    val sendMethod: SendMethod,
    val selectedContactIds: Set<Long>
)

class CreateCampaignViewModel(
    private val campaignRepository: CampaignRepository,
    private val contactRepository: ContactRepository,
    private val templateRepository: TemplateRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _campaignName = MutableStateFlow("")
    private val _messageText = MutableStateFlow("Hello {name}, thank you for being our customer at {company}. We have an exclusive update for you on {date}!")
    private val _sendMethod = MutableStateFlow(SendMethod.DIRECT_INTENT)
    private val _selectedContactIds = MutableStateFlow<Set<Long>>(emptySet())
    private val _mediaUri = MutableStateFlow<Uri?>(null)
    private val _mediaType = MutableStateFlow<String?>(null)
    private val _scheduledTime = MutableStateFlow<Long?>(null)
    private val _targetGroup = MutableStateFlow<String?>(null)
    private val _isCreating = MutableStateFlow(false)
    private val _createdCampaignId = MutableStateFlow<Long?>(null)
    private val _error = MutableStateFlow<String?>(null)

    private val formState = combine(
        _campaignName,
        _messageText,
        _sendMethod,
        _selectedContactIds
    ) { name, msg, method, selectedIds ->
        CampaignFormState(name, msg, method, selectedIds)
    }

    val uiState: StateFlow<CreateCampaignUiState> = combine(
        formState,
        contactRepository.allContacts,
        contactRepository.allGroups,
        templateRepository.allTemplates,
        settingsRepository.settings
    ) { form, contacts, groups, templates, settings ->
        CreateCampaignUiState(
            campaignName = form.name,
            messageText = form.messageText,
            sendMethod = form.sendMethod,
            selectedContactIds = form.selectedContactIds,
            allContacts = contacts,
            groups = groups,
            templates = templates,
            settings = settings ?: AppSettings(),
            mediaUri = _mediaUri.value,
            mediaType = _mediaType.value,
            scheduledTime = _scheduledTime.value,
            targetGroup = _targetGroup.value,
            isCreating = _isCreating.value,
            createdCampaignId = _createdCampaignId.value,
            error = _error.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CreateCampaignUiState()
    )

    fun preselectContacts(contactIds: List<Long>) {
        if (contactIds.isNotEmpty()) {
            _selectedContactIds.value = contactIds.toSet()
        }
    }

    fun onNameChange(name: String) {
        _campaignName.value = name
    }

    fun onMessageChange(message: String) {
        _messageText.value = message
    }

    fun onSendMethodChange(method: SendMethod) {
        _sendMethod.value = method
    }

    fun insertVariable(variable: String) {
        _messageText.value = "${_messageText.value} $variable"
    }

    fun applyTemplate(template: MessageTemplate) {
        _messageText.value = template.content
        if (_campaignName.value.isBlank()) {
            _campaignName.value = template.title
        }
    }

    fun toggleContactSelection(id: Long) {
        val current = _selectedContactIds.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _selectedContactIds.value = current
    }

    fun selectByGroup(groupName: String, enforceOptIn: Boolean) {
        val contacts = uiState.value.allContacts.filter {
            (groupName == "All" || it.groupName.equals(groupName, ignoreCase = true)) &&
                    (!enforceOptIn || it.isOptedIn)
        }
        _selectedContactIds.value = contacts.map { it.id }.toSet()
        _targetGroup.value = groupName
    }

    fun selectAll(enforceOptIn: Boolean) {
        val contacts = uiState.value.allContacts.filter { !enforceOptIn || it.isOptedIn }
        _selectedContactIds.value = contacts.map { it.id }.toSet()
    }

    fun clearSelection() {
        _selectedContactIds.value = emptySet()
    }

    fun setMediaAttachment(uri: Uri?, type: String?) {
        _mediaUri.value = uri
        _mediaType.value = type
    }

    fun setSchedule(timestamp: Long?) {
        _scheduledTime.value = timestamp
    }

    fun launchCampaign(onComplete: (campaignId: Long, sendMethod: SendMethod) -> Unit) {
        val state = uiState.value
        val name = state.campaignName.ifBlank { "Campaign ${System.currentTimeMillis() % 10000}" }
        val message = state.messageText.trim()
        val recipientIds = state.selectedContactIds.toList()

        if (message.isBlank()) {
            _error.value = "Message text cannot be empty."
            return
        }
        if (recipientIds.isEmpty()) {
            _error.value = "Please select at least one contact."
            return
        }

        viewModelScope.launch {
            _isCreating.value = true
            try {
                val campaignId = campaignRepository.createCampaign(
                    name = name,
                    messageBody = message,
                    sendMethod = state.sendMethod,
                    targetContactIds = recipientIds,
                    mediaUri = state.mediaUri?.toString(),
                    mediaType = state.mediaType,
                    scheduledTime = state.scheduledTime,
                    targetGroup = state.targetGroup
                )
                _createdCampaignId.value = campaignId
                _isCreating.value = false
                onComplete(campaignId, state.sendMethod)
            } catch (e: Exception) {
                _isCreating.value = false
                _error.value = "Failed to create campaign: ${e.localizedMessage}"
            }
        }
    }

    fun resetCreatedState() {
        _createdCampaignId.value = null
        _error.value = null
    }

    class Factory(
        private val campaignRepository: CampaignRepository,
        private val contactRepository: ContactRepository,
        private val templateRepository: TemplateRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CreateCampaignViewModel(
                campaignRepository,
                contactRepository,
                templateRepository,
                settingsRepository
            ) as T
        }
    }
}
