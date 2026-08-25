package com.example.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Contact
import com.example.data.model.ContactGroup
import com.example.data.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ContactsUiState(
    val contacts: List<Contact> = emptyList(),
    val groups: List<ContactGroup> = emptyList(),
    val searchQuery: String = "",
    val selectedGroupFilter: String = "All",
    val optInOnlyFilter: Boolean = false,
    val selectedContactIds: Set<Long> = emptySet(),
    val totalCount: Int = 0,
    val optedInCount: Int = 0,
    val isImporting: Boolean = false,
    val importResultCount: Int? = null,
    val message: String? = null
)

private data class ContactFilterState(
    val query: String,
    val groupFilter: String,
    val optInOnly: Boolean,
    val selectedIds: Set<Long>
)

class ContactsViewModel(
    private val repository: ContactRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedGroup = MutableStateFlow("All")
    private val _optInOnlyFilter = MutableStateFlow(false)
    private val _selectedContactIds = MutableStateFlow<Set<Long>>(emptySet())
    private val _isImporting = MutableStateFlow(false)
    private val _message = MutableStateFlow<String?>(null)

    private val filterState = combine(
        _searchQuery,
        _selectedGroup,
        _optInOnlyFilter,
        _selectedContactIds
    ) { query, group, optIn, selectedIds ->
        ContactFilterState(query, group, optIn, selectedIds)
    }

    val uiState: StateFlow<ContactsUiState> = combine(
        repository.allContacts,
        repository.allGroups,
        filterState,
        _isImporting,
        _message
    ) { contacts, groups, filters, importing, msg ->
        val filtered = contacts.filter { contact ->
            val matchesQuery = filters.query.isBlank() ||
                    contact.name.contains(filters.query, ignoreCase = true) ||
                    contact.phoneNumber.contains(filters.query, ignoreCase = true) ||
                    contact.company.contains(filters.query, ignoreCase = true)

            val matchesGroup = filters.groupFilter == "All" || contact.groupName.equals(filters.groupFilter, ignoreCase = true)
            val matchesOptIn = !filters.optInOnly || contact.isOptedIn

            matchesQuery && matchesGroup && matchesOptIn
        }

        ContactsUiState(
            contacts = filtered,
            groups = groups,
            searchQuery = filters.query,
            selectedGroupFilter = filters.groupFilter,
            optInOnlyFilter = filters.optInOnly,
            selectedContactIds = filters.selectedIds,
            totalCount = contacts.size,
            optedInCount = contacts.count { it.isOptedIn },
            isImporting = importing,
            message = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ContactsUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onGroupFilterChange(group: String) {
        _selectedGroup.value = group
    }

    fun onToggleOptInFilter() {
        _optInOnlyFilter.value = !_optInOnlyFilter.value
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

    fun selectAll(visibleOnly: Boolean = true) {
        val currentContacts = uiState.value.contacts
        _selectedContactIds.value = currentContacts.map { it.id }.toSet()
    }

    fun deselectAll() {
        _selectedContactIds.value = emptySet()
    }

    fun toggleContactOptIn(contactId: Long, currentOptIn: Boolean) {
        viewModelScope.launch {
            repository.toggleOptIn(contactId, !currentOptIn)
        }
    }

    fun saveContact(contact: Contact) {
        viewModelScope.launch {
            repository.saveContact(contact)
            _message.value = "Contact saved successfully"
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            val current = _selectedContactIds.value.toMutableSet()
            current.remove(contact.id)
            _selectedContactIds.value = current
            _message.value = "Contact deleted"
        }
    }

    fun addGroup(name: String, description: String = "") {
        viewModelScope.launch {
            repository.addGroup(name, description)
            _message.value = "Group '$name' created"
        }
    }

    fun importContactsFromDevice() {
        viewModelScope.launch {
            _isImporting.value = true
            val count = repository.importFromDevice()
            _isImporting.value = false
            _message.value = "Successfully imported $count contact(s) from device"
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    class Factory(private val repository: ContactRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ContactsViewModel(repository) as T
        }
    }
}
