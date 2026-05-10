package com.quickcall.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "contacts")

class ContactsRepository(private val context: Context) {
    private val contactsKey = stringPreferencesKey("contacts_json")

    val contacts: Flow<List<Contact>> = context.dataStore.data.map { prefs ->
        val json = prefs[contactsKey] ?: return@map emptyList()
        try {
            Json.decodeFromString(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun save(contacts: List<Contact>) {
        context.dataStore.edit { prefs ->
            prefs[contactsKey] = Json.encodeToString(contacts)
        }
    }
}
