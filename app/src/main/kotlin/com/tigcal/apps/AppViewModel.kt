package com.tigcal.apps

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tigcal.apps.util.AppUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel(val application: Application) : ViewModel() {

    private val _androidApps = MutableStateFlow<List<App>>(emptyList())
    val androidApps: StateFlow<List<App>> = _androidApps.asStateFlow()

    private val _webApps = MutableStateFlow<List<App>>(emptyList())
    val webApps: StateFlow<List<App>> = _webApps.asStateFlow()

    private val _otherApps = MutableStateFlow<List<App>>(emptyList())
    val otherApps: StateFlow<List<App>> = _otherApps.asStateFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        _androidApps.value = AppUtils.getAndroidApps(application)
        _webApps.value = AppUtils.getWebApps(application)
        _otherApps.value = AppUtils.getOtherApps(application)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as TigcalApplication)
                AppViewModel(application = application)
            }
        }
    }
}
