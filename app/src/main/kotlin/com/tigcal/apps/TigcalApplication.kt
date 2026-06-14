package com.tigcal.apps

import android.app.Application
import com.tigcal.apps.data.SettingsRepository
import com.tigcal.apps.util.ThemeHelper
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TigcalApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val settingsRepository = SettingsRepository(this)
        MainScope().launch {
            val themePref = settingsRepository.themeStream.first()
            ThemeHelper.applyTheme(themePref)
        }
    }
}
