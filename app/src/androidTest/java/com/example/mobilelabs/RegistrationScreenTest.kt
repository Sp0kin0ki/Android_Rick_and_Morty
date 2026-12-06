package com.example.mobilelabs

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import androidx.test.platform.app.InstrumentationRegistry

class RegistrationScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun clearSavedCredentials() {
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences("rick_morty_preferences", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun rejectsEmptyAndTooShortRequiredFields() {
        composeRule.setContent {
            RegistrationScreen(onRegistrationComplete = {})
        }

        composeRule.onNodeWithTag("registration_submit").performClick()
        composeRule.onNodeWithText("Username must contain at least 3 characters").assertIsDisplayed()

        composeRule.onNodeWithTag("registration_username").performTextInput("morty")
        composeRule.onNodeWithTag("registration_password").performTextInput("12345")
        composeRule.onNodeWithTag("registration_confirmation").performTextInput("12345")
        composeRule.onNodeWithTag("registration_submit").performClick()
        composeRule.onNodeWithText("Password must contain at least 6 characters").assertIsDisplayed()
    }

    @Test
    fun rejectsMismatchedPasswordsAndAcceptsValidInput() {
        var registered = false
        composeRule.setContent {
            RegistrationScreen(
                onRegistrationComplete = { registered = true }
            )
        }

        composeRule.onNodeWithTag("registration_username").performTextInput("morty")
        composeRule.onNodeWithTag("registration_password").performTextInput("secret1")
        composeRule.onNodeWithTag("registration_confirmation").performTextInput("secret2")
        composeRule.onNodeWithTag("registration_submit").performClick()
        composeRule.onNodeWithText("Passwords do not match").assertIsDisplayed()

        composeRule.onNodeWithTag("registration_confirmation").performTextClearance()
        composeRule.onNodeWithTag("registration_confirmation").performTextInput("secret1")
        composeRule.onNodeWithTag("registration_submit").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) { registered }
        assert(registered)
    }
}
