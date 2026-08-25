package com.example.ui.templates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.MessageTemplate
import com.example.data.repository.TemplateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TemplatesUiState(
    val templates: List<MessageTemplate> = emptyList(),
    val categories: List<String> = listOf("All", "Marketing", "Transactional", "Reminder", "Support", "Events"),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val message: String? = null
)

class TemplatesViewModel(
    private val repository: TemplateRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("All")
    private val _searchQuery = MutableStateFlow("")
    private val _message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TemplatesUiState> = combine(
        repository.allTemplates,
        _selectedCategory,
        _searchQuery,
        _message
    ) { templates, category, query, msg ->
        val filtered = templates.filter { t ->
            val matchesCat = category == "All" || t.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isBlank() || t.title.contains(query, ignoreCase = true) || t.content.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }

        TemplatesUiState(
            templates = filtered,
            selectedCategory = category,
            searchQuery = query,
            message = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TemplatesUiState()
    )

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun saveTemplate(template: MessageTemplate) {
        viewModelScope.launch {
            repository.saveTemplate(template)
            _message.value = "Template saved"
        }
    }

    fun deleteTemplate(template: MessageTemplate) {
        viewModelScope.launch {
            repository.deleteTemplate(template)
            _message.value = "Template deleted"
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    class Factory(private val repository: TemplateRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TemplatesViewModel(repository) as T
        }
    }
}
