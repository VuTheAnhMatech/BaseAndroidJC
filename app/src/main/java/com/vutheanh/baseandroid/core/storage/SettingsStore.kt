package com.vutheanh.baseandroid.core.storage

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface SettingsStore {
    val language: Flow<String>
    suspend fun setLanguage(language: String)
}

@Singleton
class DataStoreSettingsStore @Inject constructor(
    @ApplicationContext context: Context
) : SettingsStore {
    private val dataStore = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile("base_android_settings")
    }

    override val language: Flow<String> = dataStore.data.map { preferences ->
        preferences[LANGUAGE] ?: "en"
    }

    override suspend fun setLanguage(language: String) {
        dataStore.edit { preferences -> preferences[LANGUAGE] = language }
    }

    private companion object {
        val LANGUAGE = stringPreferencesKey("language")
    }
}
