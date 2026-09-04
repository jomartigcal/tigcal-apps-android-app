package com.tigcal.apps

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppViewModelIntegrationTest {

    private val application: Application = ApplicationProvider.getApplicationContext()
    private lateinit var viewModel: AppViewModel

    @Test
    fun `loadApps loads real data from assets`() {
        viewModel = AppViewModel(application)

        // Verify that we have some apps loaded from the JSON files in assets
        assertTrue("Android apps should not be empty", viewModel.androidApps.value.isNotEmpty())
        assertTrue("Web apps should not be empty", viewModel.webApps.value.isNotEmpty())
        assertTrue("Other apps should not be empty", viewModel.otherApps.value.isNotEmpty())
    }
}
