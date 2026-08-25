package com.example.data.repository

import android.content.Context
import android.provider.ContactsContract
import com.example.data.local.ContactDao
import com.example.data.model.Contact
import com.example.data.model.ContactGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ContactRepository(
    private val contactDao: ContactDao,
    private val context: Context
) {

    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts()
    val optedInContacts: Flow<List<Contact>> = contactDao.getOptedInContacts()
    val totalCount: Flow<Int> = contactDao.getContactCount()
    val optedInCount: Flow<Int> = contactDao.getOptedInCount()
    val allGroups: Flow<List<ContactGroup>> = contactDao.getAllGroups()

    fun searchContacts(query: String): Flow<List<Contact>> = contactDao.searchContacts(query)

    fun getContactsByGroup(groupName: String): Flow<List<Contact>> = contactDao.getContactsByGroup(groupName)

    suspend fun getContactById(id: Long): Contact? = contactDao.getContactById(id)

    suspend fun getContactsByIds(ids: List<Long>): List<Contact> = contactDao.getContactsByIds(ids)

    suspend fun saveContact(contact: Contact): Long = if (contact.id == 0L) {
        contactDao.insertContact(contact)
    } else {
        contactDao.updateContact(contact)
        contact.id
    }

    suspend fun deleteContact(contact: Contact) = contactDao.deleteContact(contact)

    suspend fun deleteContactById(id: Long) = contactDao.deleteContactById(id)

    suspend fun deleteAllContacts() = contactDao.deleteAllContacts()

    suspend fun toggleOptIn(contactId: Long, isOptedIn: Boolean) {
        val contact = contactDao.getContactById(contactId) ?: return
        contactDao.updateContact(contact.copy(isOptedIn = isOptedIn))
    }

    suspend fun addGroup(name: String, description: String = "", colorHex: String = "#008069"): Long {
        return contactDao.insertGroup(ContactGroup(name = name, description = description, colorHex = colorHex))
    }

    suspend fun deleteGroup(group: ContactGroup) {
        contactDao.deleteGroup(group)
    }

    /**
     * Imports contacts from Android Contacts Provider
     * Reads display name and mobile/phone numbers with user permission
     */
    suspend fun importFromDevice(defaultGroup: String = "Imported Contacts", defaultOptIn: Boolean = true): Int = withContext(Dispatchers.IO) {
        val importedList = mutableListOf<Contact>()
        val seenNumbers = mutableSetOf<String>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.TYPE
        )

        try {
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )

            cursor?.use {
                val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                while (it.moveToNext()) {
                    val name = if (nameIndex != -1) it.getString(nameIndex).orEmpty() else ""
                    val number = if (numberIndex != -1) it.getString(numberIndex).orEmpty() else ""

                    val cleanNumber = number.replace(Regex("[^0-9+]"), "")
                    if (cleanNumber.isNotBlank() && !seenNumbers.contains(cleanNumber)) {
                        seenNumbers.add(cleanNumber)
                        importedList.add(
                            Contact(
                                name = name.ifBlank { "Contact ${cleanNumber.takeLast(4)}" },
                                phoneNumber = cleanNumber,
                                groupName = defaultGroup,
                                isOptedIn = defaultOptIn,
                                company = "",
                                customField = "",
                                notes = "Imported from phone address book"
                            )
                        )
                    }
                }
            }

            if (importedList.isNotEmpty()) {
                // Ensure group exists
                contactDao.insertGroup(
                    ContactGroup(
                        name = defaultGroup,
                        description = "Contacts imported from device",
                        colorHex = "#128C7E"
                    )
                )
                contactDao.insertContacts(importedList)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        importedList.size
    }

    /**
     * Generates CSV format data for export
     */
    suspend fun exportContactsToCsv(contacts: List<Contact>): String = withContext(Dispatchers.Default) {
        val sb = StringBuilder()
        sb.append("ID,Name,Phone,Group,OptInStatus,Company,CustomField,CreatedDate\n")
        contacts.forEach { c ->
            sb.append("${c.id},\"${c.name}\",\"${c.phoneNumber}\",\"${c.groupName}\",${c.isOptedIn},\"${c.company}\",\"${c.customField}\",${c.createdDate}\n")
        }
        sb.toString()
    }
}
