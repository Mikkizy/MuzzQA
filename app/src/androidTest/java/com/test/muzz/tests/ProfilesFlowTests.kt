package com.test.muzz.tests

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.test.muzz.MainActivity
import com.test.muzz.robots.LoginScreenRobot
import com.test.muzz.robots.ProfilesScreenRobot
import com.test.muzz.utils.NetworkTestHelper
import com.test.muzz.utils.TestConstants.VALID_PASSWORD
import com.test.muzz.utils.TestConstants.VALID_USERNAME
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Automated tests for Profiles functionality
 * Covers all scenarios from the assessment requirements
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ProfilesFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private lateinit var loginRobot: LoginScreenRobot
    private lateinit var profilesRobot: ProfilesScreenRobot

    @Before
    fun setup() {
        hiltRule.inject()
        loginRobot = LoginScreenRobot(composeTestRule)
        profilesRobot = ProfilesScreenRobot(composeTestRule)

        // Ensure network is enabled before starting
        NetworkTestHelper.enableAllNetworks()
        NetworkTestHelper.waitForNetwork()

        // Login before each profiles test
        performLogin()
    }

    /**
     * TEST ID: TC-PROFILES-001
     * Scenario 1: Profiles are loaded
     *
     * Given - The user successfully logged in to the app
     * When - There is internet connection
     * Then - Profiles are displayed
     */
    @Test
    fun testProfilesLoadedWithInternetConnection() {
        profilesRobot
            .waitForProfilesToLoad()
            .assertProfilesScreenIsDisplayed()
            .assertProfileCardIsDisplayed()
            .assertActionButtonsAreDisplayed()
    }

    /**
     * TEST ID: TC-PROFILES-002
     * Scenario 2: Failed to profiles
     *
     * Given - The user successfully logged in to the app
     * When - There is no internet connection
     * Then - "Failed to profiles" error message is displayed with a Retry button
     */
    @Test
    fun testProfilesFailToLoadWithoutInternet() {
        // Disable network connection (requires instrumentation or mock)
        disableNetwork()
        NetworkTestHelper.waitForNetworkDisconnection()

        profilesRobot
            .waitForError()
            .assertErrorMessageIsDisplayed()
            .assertRetryButtonIsDisplayed()

        // Re-enable and retry
        enableNetwork()

        profilesRobot
            .clickRetryButton()
            .waitForProfilesToLoad()
            .assertProfileCardIsDisplayed()
    }

    /**
     * TEST ID: TC-PROFILES-003
     * Scenario 3: Liking profiles
     *
     * Given - The dating profiles are successfully loaded on the screen
     * When - The user likes one or more of the profiles
     * Then - After 5 likes/passes, the user should see the correct number of profiles liked
     */
    @Test
    fun testLikingProfiles() {
        profilesRobot
            .waitForProfilesToLoad()
            .assertProfileCardIsDisplayed()

        // Like 3 profiles, pass 2 profiles (total 5 interactions)
        profilesRobot
            .likeProfiles(3)
            .passProfiles(2)
            .assertFinishedStateIsDisplayed()
            .assertTotalInteractions(expectedLikes = 3, expectedPasses = 2)
    }

    /**
     * TEST ID: TC-PROFILES-003a
     * Additional test: Like only
     */
    @Test
    fun testLikingOnlyFiveProfiles() {
        profilesRobot
            .waitForProfilesToLoad()
            .likeProfiles(5)
            .assertFinishedStateIsDisplayed()
            .assertLikedCount(5)
            .assertPassedCount(0)
    }

    /**
     * TEST ID: TC-PROFILES-003b
     * Additional test: Pass only
     */
    @Test
    fun testPassingOnlyFiveProfiles() {
        profilesRobot
            .waitForProfilesToLoad()
            .passProfiles(5)
            .assertFinishedStateIsDisplayed()
            .assertLikedCount(0)
            .assertPassedCount(5)
    }

    /**
     * TEST ID: TC-PROFILES-003c
     * Additional test: Mixed interactions
     */
    @Test
    fun testMixedLikesAndPassesCase1() {
        profilesRobot
            .waitForProfilesToLoad()
            .clickLikeButton()  // 1 like
            .clickPassButton()  // 1 pass
            .clickLikeButton()  // 2 likes
            .clickLikeButton()  // 3 likes
            .clickPassButton()  // 2 passes
            .assertFinishedStateIsDisplayed()
            .assertTotalInteractions(expectedLikes = 3, expectedPasses = 2)
    }

    /**
     * TEST ID: TC-PROFILES-003d
     * Additional test: Mixed interactions Case 2
     */
    @Test
    fun testMixedLikesAndPassesCase2() {
        profilesRobot
            .waitForProfilesToLoad()
            .likeAndPassProfiles(4, 1)
            .assertFinishedStateIsDisplayed()
            .assertTotalInteractions(expectedLikes = 4, expectedPasses = 1)
    }

    /**
     * TEST ID: TC-PROFILES-003e
     * Additional test: Mixed interactions Case 3
     */
    @Test
    fun testMixedLikesAndPassesCase3() {
        profilesRobot
            .waitForProfilesToLoad()
            .likeAndPassProfiles(1, 4)
            .assertFinishedStateIsDisplayed()
            .assertTotalInteractions(expectedLikes = 1, expectedPasses = 4)
    }

    /**
     * TEST ID: TC-PROFILES-004
     *
     * Additional Test: Reset deck after completion
     *
     * Expected Result: PASS (if reset functionality is implemented)
     */
    @Test
    fun test006_resetDeckAfterCompletion() {
        profilesRobot
            .waitForProfilesToLoad()
            .likeProfiles(5)
            .waitForFinishedState()
            .assertFinishedStateIsDisplayed()
            .clickResetButton()
            .waitForProfilesToLoad()
            .assertProfileCardIsDisplayed()
    }

    /**
     * TEST ID: TC-PROFILES-005
     * Additional test: Logout functionality
     */
    @Test
    fun testLogoutFromProfilesScreen() {
        profilesRobot
            .waitForProfilesToLoad()
            .clickLogoutButton()

        loginRobot
            .waitForLoginScreenToLoad()
            .assertLoginScreenIsDisplayed()
    }

    private fun performLogin() {
        loginRobot
            .waitForLoginScreenToLoad()
            .loginWith(VALID_USERNAME, VALID_PASSWORD)
    }

    private fun disableNetwork() {
        NetworkTestHelper.disableAllNetworks()
    }

    private fun enableNetwork() {
        NetworkTestHelper.enableAllNetworks()
    }
}
