package com.test.muzz.robots

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule

/**
 * Page Object Model (Robot Pattern) for Profiles Screen
 * Provides abstraction layer for profiles screen interactions
 */
class ProfilesScreenRobot(composeTestRule: ComposeTestRule) : BaseRobot(composeTestRule) {

    // Semantic selectors
    private val profilesTitle = composeTestRule.onNodeWithTag("title_profiles")
    private val logoutButton = composeTestRule.onNodeWithTag("button_logout")
    private val profileCard = composeTestRule.onNodeWithTag("profile_card")
    private val profileName = composeTestRule.onNodeWithTag("profile_name")
    private val profileImage = composeTestRule.onNodeWithTag("profile_image")
    private val likeButton = composeTestRule.onNode(
        hasContentDescription("Like Profile")
    )
    private val passButton = composeTestRule.onNode(
        hasContentDescription("Pass Profile")
    )
    private val errorMessage = composeTestRule.onNodeWithTag("error_message")
    private val retryButton = composeTestRule.onNodeWithTag("button_retry")
    private val finishedCard = composeTestRule.onNodeWithTag("finished_state")
    private val likesCounter = composeTestRule.onNodeWithTag("likes_counter")
    private val resetButton = composeTestRule.onNodeWithTag("button_reset_deck")

    // Actions

    fun clickLikeButton() = apply {
        likeButton.performClick()
        composeTestRule.waitForIdle()
    }

    fun clickPassButton() = apply {
        passButton.performClick()
        composeTestRule.waitForIdle()
    }

    fun clickRetryButton() = apply {
        retryButton.performClick()
    }

    fun clickLogoutButton() = apply {
        logoutButton.performClick()
    }

    /**
     * Click the Reset button (after finishing all profiles)
     */
    fun clickResetButton() = apply {
        resetButton.performClick()
        waitFor(500)
    }

    fun likeProfiles(count: Int) = apply {
        repeat(count) {
            clickLikeButton()
            // Allow time for state update and UI composition
            Thread.sleep(500)
        }
    }

    fun passProfiles(count: Int) = apply {
        repeat(count) {
            clickPassButton()
            Thread.sleep(500)
        }
    }

    fun likeAndPassProfiles(likes: Int, passes: Int) = apply {
        repeat(likes) {
            clickLikeButton()
            Thread.sleep(500)
        }
        repeat(passes) {
            clickPassButton()
            Thread.sleep(500)
        }
    }

    fun waitForFinishedState() = apply {
        composeTestRule.waitUntilExists("finished_state", 10000)
    }

    //Assertions

    fun assertProfilesScreenIsDisplayed() = apply {
        profilesTitle.assertIsDisplayed()
        logoutButton.assertIsDisplayed()
    }

    fun assertProfileCardIsDisplayed() = apply {
        profileCard.assertIsDisplayed()
        profileName.assertIsDisplayed()
        profileImage.assertIsDisplayed()
    }

    fun assertActionButtonsAreDisplayed() = apply {
        likeButton.assertIsDisplayed()
        passButton.assertIsDisplayed()
    }

    fun assertErrorMessageIsDisplayed() = apply {
        errorMessage.assertIsDisplayed()
        errorMessage.assert(hasText("Failed to profiles"))
    }

    fun assertRetryButtonIsDisplayed() = apply {
        retryButton.assertIsDisplayed()
    }

    fun assertFinishedStateIsDisplayed() = apply {
        waitForFinishedState()
        finishedCard.assertIsDisplayed()
    }

    fun assertLikedCount(expected: Int) = apply {
        // Use hasText with substring matching instead of assertTextContains
        likesCounter.assert(hasText("Liked: $expected", substring = true))
    }

    fun assertPassedCount(expected: Int) = apply {
        likesCounter.assert(hasText("Passed: $expected", substring = true))
    }

    fun assertTotalInteractions(expectedLikes: Int, expectedPasses: Int) = apply {
        assertLikedCount(expectedLikes)
        assertPassedCount(expectedPasses)
    }

    //Wait methods

    fun waitForProfilesToLoad() = apply {
        composeTestRule.waitUntilDoesNotExist("loading_indicator", 10000)
        composeTestRule.waitUntilExists("profile_card", 5000)
    }

    fun waitForError() = apply {
        composeTestRule.waitUntilExists("error_message", 5000)
    }
}
