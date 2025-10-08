package com.test.muzz.tests

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.test.muzz.MainActivity
import com.test.muzz.robots.LoginScreenRobot
import com.test.muzz.robots.ProfilesScreenRobot
import com.test.muzz.utils.TestConstants.EMPTY_STRING
import com.test.muzz.utils.TestConstants.INVALID_PASSWORD
import com.test.muzz.utils.TestConstants.INVALID_USERNAME
import com.test.muzz.utils.TestConstants.VALID_PASSWORD
import com.test.muzz.utils.TestConstants.VALID_USERNAME
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Automated tests for Login functionality
 * Covers all scenarios from the assessment requirements
 *
 * Tests are locale-independent using test tags and semantic properties
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LoginFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private lateinit var loginRobot: LoginScreenRobot
    private lateinit var profilesRobot: ProfilesScreenRobot
    private lateinit var uiDevice: UiDevice

    @Before
    fun setup() {
        hiltRule.inject()
        loginRobot = LoginScreenRobot(composeTestRule)
        profilesRobot = ProfilesScreenRobot(composeTestRule)
        uiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        // Clear app data before each test to ensure fresh state
        clearAppData()
    }

    /**
     * TEST ID: TC-LOGIN-001
     *
     * Scenario 1: Login screen is displayed on first launch
     *
     * Given - The user opens the app for the first time (when not logged in yet)
     * Then - The login screen with user name and password entries and login button is displayed
     */
    @Test
    fun testLoginScreenDisplayedOnFirstLaunch() {
        loginRobot
            .waitForLoginScreenToLoad()
            .assertLoginScreenIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-002a
     * Scenario 2: User login failed - Wrong username
     *
     * Given - The user provided wrong user name
     * When - The Login button is clicked
     * Then - The error marker is displayed by user name entry
     */
    @Test
    fun testLoginFailedWithWrongUsername() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(INVALID_USERNAME, VALID_PASSWORD)
            .assertUsernameErrorIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-002b
     * Scenario 2: User login failed - Wrong password
     *
     * Given - The user provided wrong password
     * When - The Login button is clicked
     * Then - The error marker is displayed by password entry
     */
    @Test
    fun testLoginFailedWithWrongPassword() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(VALID_USERNAME, INVALID_PASSWORD)
            .assertPasswordErrorIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-002c
     * Scenario 2: User login failed - Both credentials wrong
     *
     * Given - The user provided wrong username and password
     * When - The Login button is clicked
     * Then - Error markers are displayed
     */
    @Test
    fun testLoginFailedWithBothCredentialsWrong() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(INVALID_USERNAME, INVALID_PASSWORD)
            .assertUsernameErrorIsDisplayed()
    }

    /**
     * Additional test for Scenario 2: Invalid credentials should show error message
     * TEST ID: TC-LOGIN-002d
     */
    @Test
    fun testErrorMessageDisplayedOnLoginWithInvalidCredentials() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(VALID_USERNAME, INVALID_PASSWORD)
            .assertErrorMessageIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-003
     * Scenario 3: User login succeed
     *
     * Given - The user provided correct credentials
     * When - Login button is clicked
     * Then - User is taken to the discover profiles screen
     */
    @Test
    fun testLoginSucceedWithValidCredentials() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(VALID_USERNAME, VALID_PASSWORD)

        // Verify navigation to profiles screen
        profilesRobot
            .waitForProfilesToLoad()
            .assertProfilesScreenIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-004
     * Activity Recreation Only
     * Scenario 4: User opens app next time (when previously logged in)
     *
     * Given - The user opens app next time (when previously logged in)
     * Then - User is taken straight to the discover screen
     */
    @Test
    fun testUserStaysLoggedInOnSubsequentLaunch() {
        // First login
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(VALID_USERNAME, VALID_PASSWORD)

        profilesRobot
            .waitForProfilesToLoad()
            .assertProfilesScreenIsDisplayed()

        // Simulate app restart
        composeTestRule.activityRule.scenario.recreate()

        // Verify user goes directly to profiles screen
        profilesRobot
            .waitForProfilesToLoad()
            .assertProfilesScreenIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-005
     * Additional test: Login with empty credentials
     */
    @Test
    fun testLoginWithEmptyCredentials() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(EMPTY_STRING, EMPTY_STRING)
            .assertUsernameErrorIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-006
     * Additional test: Error clears on retry with valid credentials
     */
    @Test
    fun testErrorClearsOnRetryWithValidCredentials() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(INVALID_USERNAME, VALID_PASSWORD)
            .assertErrorMessageIsDisplayed()
            .clearUsername()
            .clearPassword()
            .loginWith(VALID_USERNAME, VALID_PASSWORD)

        profilesRobot
            .waitForProfilesToLoad()
            .assertProfilesScreenIsDisplayed()
    }

    /**
     * TEST ID: TC-LOGIN-007
     * TEST CURRENTLY IGNORED - BUG-002
     *
     * BUG: Login button is enabled even with empty credentials
     * EXPECTED: Button should be disabled when fields are empty
     * ACTUAL: Button is always enabled
     * SEVERITY: Medium
     *
     * This test documents the expected behavior and will pass once bug is fixed.
     */
    @Test
    @Ignore("BUG-002: Login button always enabled - see BugReport.md")
    fun loginButton_IsDisabled_WhenCredentialsEmpty() {
        loginRobot
            .waitForLoginScreenToLoad()
            // Fields are empty by default
            .assertLoginButtonIsDisabled()
    }

    /**
     * TEST ID: TC-LOGIN-008
     * TEST CURRENTLY IGNORED - BUG-004
     *
     * BUG: Error not cleared on field edit
     */
    @Test
    @Ignore("BUG-004: Error not cleared on field edit - see BugReport.md")
    fun errorMessage_IsCleared_WhenUserEditsField() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(INVALID_USERNAME, VALID_PASSWORD)
            .assertErrorMessageIsDisplayed()
            .enterUsername("u") // Start typing
            .assertNoErrorsDisplayed()
    }

    private fun clearAppData() {
        val context = composeTestRule.activity
        val sharedPrefs = context.getSharedPreferences("user_prefs", 0)
        sharedPrefs.edit().clear().apply()
    }
}
