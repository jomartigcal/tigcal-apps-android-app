package com.tigcal.apps

import com.tigcal.apps.data.SettingsRepository
import com.tigcal.apps.ui.theme.TigcalAppsTheme
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: SettingsViewModel
    private val repository: SettingsRepository = mockk(relaxed = true)

    private val themeFlow = MutableStateFlow(TigcalAppsTheme.DEFAULT_THEME)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { repository.themeStream } returns themeFlow
        viewModel = SettingsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_isCorrect() = runTest {
        advanceUntilIdle()
        val expected = TigcalAppsTheme.DEFAULT_THEME
        assertEquals(expected, viewModel.themeState.value)
    }

    @Test
    fun setTheme_callsRepository() = runTest {
        val newTheme = TigcalAppsTheme.DARK_THEME
        viewModel.setTheme(newTheme)

        advanceUntilIdle()

        coVerify { repository.setTheme(newTheme) }
    }

    @Test
    fun repositoryUpdate_updatesViewModelState() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.themeState.collect {}
        }

        advanceUntilIdle()

        val newTheme = TigcalAppsTheme.LIGHT_THEME
        themeFlow.value = newTheme

        advanceUntilIdle()
        assertEquals(newTheme, viewModel.themeState.value)
    }
}
