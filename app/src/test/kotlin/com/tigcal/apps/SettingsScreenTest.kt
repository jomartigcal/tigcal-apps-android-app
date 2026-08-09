package com.tigcal.apps

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tigcal.apps.ui.theme.TigcalAppsTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun settingsScreen_displaysAppearanceHeader() {
        val title = context.getString(R.string.settings_appearance)
        composeTestRule.setContent {
            TigcalAppsTheme {
                SettingsContent(
                    themeState = "default",
                    onBack = {},
                    onThemeSelect = {}
                )
            }
        }

        composeTestRule.onNodeWithText(title).assertIsDisplayed()
    }

    @Test
    fun settingsScreen_clickingTheme_opensDialog() {
        val themeTitle = context.getString(R.string.settings_theme)
        val dialogTitle = context.getString(R.string.settings_theme_choose)

        composeTestRule.setContent {
            TigcalAppsTheme {
                SettingsContent(
                    themeState = "default",
                    onBack = {},
                    onThemeSelect = {}
                )
            }
        }

        composeTestRule.onNodeWithText(themeTitle).performClick()
        composeTestRule.onNodeWithText(dialogTitle).assertIsDisplayed()
    }
}
