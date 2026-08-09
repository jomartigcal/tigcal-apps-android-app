package com.tigcal.apps

import android.app.Application
import com.tigcal.apps.util.AppUtils
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppViewModelTest {

    private val application: Application = mockk()
    private lateinit var viewModel: AppViewModel

    @Before
    fun setUp() {
        mockkObject(AppUtils)
    }

    @After
    fun tearDown() {
        unmockkObject(AppUtils)
    }

    @Test
    fun `loadApps updates state flows with data`() {
        val androidApps = listOf(App(name = "App 1"))
        val webApps = listOf(App(name = "App 2"))
        val otherApps = listOf(App(name = "App 3"))

        every { AppUtils.getAndroidApps(application) } returns androidApps
        every { AppUtils.getWebApps(application) } returns webApps
        every { AppUtils.getOtherApps(application) } returns otherApps

        viewModel = AppViewModel(application)

        assertEquals(androidApps, viewModel.androidApps.value)
        assertEquals(webApps, viewModel.webApps.value)
        assertEquals(otherApps, viewModel.otherApps.value)
    }

    @Test
    fun `loadApps handles empty lists`() {
        every { AppUtils.getAndroidApps(application) } returns emptyList()
        every { AppUtils.getWebApps(application) } returns emptyList()
        every { AppUtils.getOtherApps(application) } returns emptyList()

        viewModel = AppViewModel(application)

        assertTrue(viewModel.androidApps.value.isEmpty())
        assertTrue(viewModel.webApps.value.isEmpty())
        assertTrue(viewModel.otherApps.value.isEmpty())
    }
}
