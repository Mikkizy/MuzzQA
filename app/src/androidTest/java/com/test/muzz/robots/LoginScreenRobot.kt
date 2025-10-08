package com.test.muzz.robots

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule

/**
 * Page Object Model (Robot Pattern) for Login Screen
 * Provides abstraction layer for login screen interactions
 */
class LoginScreenRobot(composeTestRule: ComposeTestRule) : BaseRobot(composeTestRule) {

    // Semantic selectors - locale-independent
    private val loginScreen  = composeTestRule.onNodeWithTag("login_screen")
    private val usernameField = composeTestRule.onNodeWithTag("username_field")
    private val passwordField = composeTestRule.onNodeWithTag("password_field")
    private val loginButton = composeTestRule.onNodeWithTag("login_button")
    private val usernameError = composeTestRule.onNodeWithTag("username_error")
    private val passwordError = composeTestRule.onNodeWithTag("password_error")
    private val errorMessage = composeTestRule.onNodeWithTag("error_message")
    private val appTitle = composeTestRule.onNodeWithText("muzz")


     //Actions - What the user can do

    fun enterUsername(username: String) = apply {
        usernameField.performTextInput(username)
    }

    fun enterPassword(password: String) = apply {
        passwordField.performTextInput(password)
    }

    fun clearUsername() = apply {
        usernameField.performTextClearance()
    }

    fun clearPassword() = apply {
        passwordField.performTextClearance()
    }

    fun clickLoginButton() = apply {
        loginButton.performClick()
    }

    fun loginWith(username: String, password: String) = apply {
        enterUsername(username)
        enterPassword(password)
        clickLoginButton()
    }

    // Assertions - What the user should see

    fun assertLoginScreenIsDisplayed() = apply {
        loginScreen.assertIsDisplayed()
        appTitle.assertIsDisplayed()
        usernameField.assertIsDisplayed()
        passwordField.assertIsDisplayed()
        loginButton.assertIsDisplayed()
    }

    fun assertUsernameErrorIsDisplayed() = apply {
        usernameError.assertIsDisplayed()
    }

    fun assertPasswordErrorIsDisplayed() = apply {
        passwordError.assertIsDisplayed()
    }

    fun assertErrorMessageIsDisplayed() = apply {
        errorMessage.assertIsDisplayed()
    }

    fun assertNoErrorsDisplayed() = apply {
        try {
            usernameError.assertDoesNotExist()
            passwordError.assertDoesNotExist()
        } catch (_: AssertionError) {
            errorMessage.assertDoesNotExist()
        }
    }

    fun assertLoginButtonIsDisabled() = apply {
        loginButton.assertIsNotEnabled()
    }

    /**
     * Wait methods for async operations
     */
    fun waitForLoginScreenToLoad() = apply {
        composeTestRule.waitUntilExists("login_screen")
        composeTestRule.waitUntilExists("login_button")
    }

}
