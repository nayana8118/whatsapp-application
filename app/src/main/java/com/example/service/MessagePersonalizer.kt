package com.example.service

import com.example.data.model.Contact
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MessagePersonalizer {

    val AVAILABLE_VARIABLES = listOf(
        "{name}" to "Recipient's full name",
        "{company}" to "Company / Organization",
        "{date}" to "Today's date or custom date",
        "{custom_field}" to "Custom tier, role, or order ID",
        "{phone}" to "Recipient's phone number"
    )

    fun personalize(
        template: String,
        contact: Contact,
        customDate: String? = null
    ): String {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val formattedDate = customDate ?: dateFormat.format(Date())

        var result = template
        result = result.replace("{name}", contact.name.ifBlank { "Valued Customer" })
        result = result.replace("{company}", contact.company.ifBlank { "our team" })
        result = result.replace("{date}", formattedDate)
        result = result.replace("{custom_field}", contact.customField.ifBlank { "client" })
        result = result.replace("{phone}", contact.phoneNumber)

        return result
    }

    /**
     * Validates if a template contains variables that might be missing in a contact list
     */
    fun findMissingVariables(template: String, contacts: List<Contact>): Map<String, List<String>> {
        val missingMap = mutableMapOf<String, MutableList<String>>()

        val hasNameVar = template.contains("{name}")
        val hasCompanyVar = template.contains("{company}")
        val hasCustomFieldVar = template.contains("{custom_field}")

        for (c in contacts) {
            if (hasNameVar && c.name.isBlank()) {
                missingMap.getOrPut("{name}") { mutableListOf() }.add(c.phoneNumber)
            }
            if (hasCompanyVar && c.company.isBlank()) {
                missingMap.getOrPut("{company}") { mutableListOf() }.add(c.name.ifBlank { c.phoneNumber })
            }
            if (hasCustomFieldVar && c.customField.isBlank()) {
                missingMap.getOrPut("{custom_field}") { mutableListOf() }.add(c.name.ifBlank { c.phoneNumber })
            }
        }
        return missingMap
    }
}
