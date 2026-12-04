package com.example.data.appPreferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.domain.entities.CustomerEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class NutriSportAppPreference(
    private val dataStore: DataStore<Preferences>
) {

    val getSavedUser: Flow<CustomerEntity?> = dataStore.data.map { prefs ->
        val jsonString = prefs[USER_KEY] ?: return@map null
        runCatching {
            Json.decodeFromString<CustomerEntity>(jsonString)
        }.getOrNull()
    }

    suspend fun saveUser(user: CustomerEntity) {
        val jsonString = Json.encodeToString(user)
        dataStore.edit { prefs ->
            prefs[USER_KEY] = jsonString
        }
    }

    suspend fun clearUser() {
        dataStore.edit { prefs ->
            prefs.remove(USER_KEY)
        }
    }

    private companion object {
        val USER_KEY = stringPreferencesKey("user_data")
    }
}
