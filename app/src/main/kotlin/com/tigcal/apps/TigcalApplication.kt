package com.tigcal.apps

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.tigcal.apps.data.SettingsRepository

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class TigcalApplication : Application() {
    val settingsRepository by lazy {
        SettingsRepository(dataStore)
    }
}
