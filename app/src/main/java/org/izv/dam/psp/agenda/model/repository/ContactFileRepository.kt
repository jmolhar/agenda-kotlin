package org.izv.dam.psp.agenda.model.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.izv.dam.psp.agenda.model.data.Contact
import java.io.File

class ContactFileRepository(private val context: Context) {
    private val fileName = "contacts.csv"

    private fun getFile(): File {
        return File(context.filesDir, fileName)
    }

    suspend fun readContacts(): List<Contact> = withContext(Dispatchers.IO) {
        val file = getFile()
        if (!file.exists()) return@withContext emptyList()

        file.readLines().mapNotNull { linea ->
            val partes = linea.split(",")
            if (partes.size >= 3) {
                val id = partes[0].toIntOrNull() ?: 0
                Contact(id = id, name = partes[1], phone = partes[2])
            } else {
                null
            }
        }
    }

    suspend fun addContact(contact: Contact) = withContext(Dispatchers.IO) {
        val file = getFile()
        val currentList = readContacts()
        val maxId = currentList.maxOfOrNull { it.id } ?: 0
        val newId = maxId + 1

        val newContact = contact.copy(id = newId)
        file.appendText("${newContact.id},${newContact.name},${newContact.phone}\n")
    }

    suspend fun editContact(old: Contact, new: Contact) = withContext(Dispatchers.IO) {
        val currentList = readContacts().toMutableList()
        val index = currentList.indexOfFirst { it.id == old.id }

        if (index != -1) {
            currentList[index] = new.copy(id = old.id)
            saveFullList(currentList)
        }
    }

    suspend fun deleteContact(contact: Contact) = withContext(Dispatchers.IO) {
        val currentList = readContacts().toMutableList()
        val removed = currentList.removeAll { it.id == contact.id }

        if (removed) {
            saveFullList(currentList)
        }
    }

    private suspend fun saveFullList(list: List<Contact>) = withContext(Dispatchers.IO) {
        val file = getFile()
        val content = list.joinToString("\n") { "${it.id},${it.name},${it.phone}" }
        file.writeText(if (content.isEmpty()) "" else content + "\n")
    }
}