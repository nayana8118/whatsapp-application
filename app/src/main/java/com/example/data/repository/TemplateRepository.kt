package com.example.data.repository

import com.example.data.local.TemplateDao
import com.example.data.model.MessageTemplate
import kotlinx.coroutines.flow.Flow

class TemplateRepository(
    private val templateDao: TemplateDao
) {
    val allTemplates: Flow<List<MessageTemplate>> = templateDao.getAllTemplates()

    fun getTemplatesByCategory(category: String): Flow<List<MessageTemplate>> =
        templateDao.getTemplatesByCategory(category)

    suspend fun getTemplateById(id: Long): MessageTemplate? =
        templateDao.getTemplateById(id)

    suspend fun saveTemplate(template: MessageTemplate): Long =
        if (template.id == 0L) {
            templateDao.insertTemplate(template)
        } else {
            templateDao.updateTemplate(template)
            template.id
        }

    suspend fun deleteTemplate(template: MessageTemplate) =
        templateDao.deleteTemplate(template)

    suspend fun deleteTemplateById(id: Long) =
        templateDao.deleteTemplateById(id)
}
