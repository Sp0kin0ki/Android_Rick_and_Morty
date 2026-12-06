package com.example.mobilelabs

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.ResponseBody
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import androidx.test.platform.app.InstrumentationRegistry
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class UserFlowTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun clearSavedCredentials() {
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences("rick_morty_preferences", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun registersLogsInOpensDataAndChangesSettings() {
        val source = FakeCharacterDataSource { listOf(sampleCharacter) }
        composeRule.setContent { AppNavigation(source) }

        // Login without credentials must keep the user on the start screen.
        composeRule.onNodeWithTag("start_login").performClick()
        composeRule.onNodeWithText("Create account").assertIsDisplayed()

        composeRule.onNodeWithText("Create account").performClick()
        composeRule.onNodeWithTag("registration_username").performTextInput("labuser")
        composeRule.onNodeWithTag("registration_password").performTextInput("secret1")
        composeRule.onNodeWithTag("registration_confirmation").performTextInput("secret1")
        composeRule.onNodeWithTag("registration_submit").performClick()

        composeRule.onNodeWithTag("start_username").performTextClearance()
        composeRule.onNodeWithTag("start_username").performTextInput("labuser")
        composeRule.onNodeWithTag("start_password").performTextInput("secret1")
        composeRule.onNodeWithTag("start_login").performClick()
        composeRule.onNodeWithText("Rick Sanchez").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Settings").performClick()
        val themeSwitch = composeRule.onNodeWithTag("dark_theme_switch")
        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching { themeSwitch.assertIsOn() }.isSuccess ||
                runCatching { themeSwitch.assertIsOff() }.isSuccess
        }
        val wasOn = runCatching { themeSwitch.assertIsOn(); true }.getOrDefault(false)
        themeSwitch.performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            if (wasOn) {
                runCatching { themeSwitch.assertIsOff(); true }.getOrDefault(false)
            } else {
                runCatching { themeSwitch.assertIsOn(); true }.getOrDefault(false)
            }
        }
        if (wasOn) themeSwitch.assertIsOff() else themeSwitch.assertIsOn()
    }

    @Test
    fun displaysCachedCharactersWhenNetworkIsUnavailable() {
        val source = FakeCharacterDataSource(
            initial = listOf(sampleCharacter),
            loader = { throw IOException("offline") }
        )
        composeRule.setContent { AppNavigation(source) }
        openContentScreen()

        composeRule.onNodeWithText("Rick Sanchez").assertIsDisplayed()
        assert(source.refreshCalls == 0)
    }

    @Test
    fun showsNetworkErrorWhenThereIsNoCachedData() {
        val source = FakeCharacterDataSource(loader = { throw IOException("offline") })
        composeRule.setContent { AppNavigation(source) }
        openContentScreen()

        composeRule.onNodeWithText("No internet connection. Showing locally saved data.").assertIsDisplayed()
        composeRule.onNodeWithText(
            "The database is empty. Check your internet connection and press Refresh."
        ).assertIsDisplayed()
    }

    @Test
    fun displaysHttpErrorFromTheService() {
        val source = FakeCharacterDataSource {
            throw HttpException(
                Response.error<ApiCharacterResponse>(503, ResponseBody.create(null, ByteArray(0)))
            )
        }
        composeRule.setContent { AppNavigation(source) }
        openContentScreen()

        composeRule.onNodeWithText("Server error: HTTP 503.").assertIsDisplayed()
    }

    private fun openContentScreen() {
        composeRule.onNodeWithTag("start_username").performTextInput("testuser")
        composeRule.onNodeWithTag("start_password").performTextInput("secret1")
        composeRule.onNodeWithTag("start_login").performClick()
    }

    private class FakeCharacterDataSource(
        initial: List<Character> = emptyList(),
        private val loader: suspend (Int) -> List<Character>
    ) : CharacterDataSource {
        private val records = MutableStateFlow(initial)
        var refreshCalls: Int = 0
            private set

        override fun observeCharacters(context: Context): Flow<List<Character>> = records

        override suspend fun hasData(context: Context): Boolean = records.value.isNotEmpty()

        override suspend fun snapshot(context: Context): List<Character> = records.value

        override suspend fun refreshFromApi(context: Context, page: Int): Int {
            refreshCalls++
            records.value = loader(page)
            return 3
        }

        override suspend fun loadMoreFromApi(context: Context, page: Int): Int {
            records.value = records.value + loader(page)
            return 3
        }

        override suspend fun clear(context: Context) {
            records.value = emptyList()
        }
    }

    private companion object {
        val sampleCharacter = Character(
            id = 1,
            name = "Rick Sanchez",
            species = "Human",
            status = "Alive",
            location = "Earth",
            image = ""
        )
    }
}
