package org.izv.dam.psp.agenda.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.izv.dam.psp.agenda.model.data.Contact
import org.izv.dam.psp.agenda.model.repository.ContactFileRepository

class ContactFileViewModel(private val repository: ContactFileRepository) : ViewModel() {

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts = _contacts.asStateFlow()

    var contactSelected: Contact? = null

    init {
        readContacts()
    }

    fun readContacts() {
        viewModelScope.launch {
            _contacts.value = repository.readContacts()
        }
    }

    fun addContact(name: String, phone: String) {
        val newContact = Contact(id = 0, name = name, phone = phone)
        viewModelScope.launch {
            repository.addContact(newContact)
            readContacts()
        }
    }

    fun editContact(name: String, phone: String) {
        contactSelected?.let { oldContact ->
            val newContact = oldContact.copy(name = name, phone = phone)
            viewModelScope.launch {
                repository.editContact(oldContact, newContact)
                readContacts()
                contactSelected = null
            }
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            readContacts()
        }
    }
}