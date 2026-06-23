package bitfuse.flagkit.sample.ui

import android.content.Context
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import bitfuse.flagkit.sample.ui.theme.FlagKitSampleTheme
import bitfuse.flagkit.sdk.FlagKit
import bitfuse.flagkit.sdk.api.FlagKitConfig
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DebugDashboardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        FlagKit.shutdown()
        context.deleteDatabase("flagkit.db")
        FlagKit.initialize(context, FlagKitConfig(apiKey = "dashboard_test"))
    }

    @After
    fun tearDown() {
        FlagKit.shutdown()
        context.deleteDatabase("flagkit.db")
    }

    @Test
    fun dashboardShowsLiveDiagnosticsAndManagementActions() {
        composeRule.setContent {
            FlagKitSampleTheme {
                DebugDashboard()
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            FlagKit.flags.value.isNotEmpty()
        }

        composeRule.onNodeWithTag("debug_dashboard").assertIsDisplayed()
        composeRule.onNodeWithText("Online").assertIsDisplayed()
        composeRule.onNodeWithTag("refresh_flags").assertIsEnabled()
        composeRule.onNodeWithTag("clear_cache").assertIsEnabled()
        composeRule.onNodeWithTag("flag_new_checkout").assertExists()

        composeRule.onNodeWithTag("clear_cache").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            FlagKit.flags.value.isEmpty()
        }

        composeRule.onNodeWithText(
            "No cached flags. Refresh while online to fetch configuration.",
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("clear_cache").assertIsNotEnabled()
    }
}
