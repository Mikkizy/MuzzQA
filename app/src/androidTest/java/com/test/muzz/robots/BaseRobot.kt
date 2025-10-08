package com.test.muzz.robots

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag

abstract class BaseRobot(protected val composeTestRule: ComposeTestRule) {

    protected fun ComposeTestRule.waitUntilExists(
        testTag: String,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodesWithTag(testTag)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    protected fun ComposeTestRule.waitUntilDoesNotExist(
        testTag: String,
        timeoutMillis: Long = 5000
    ) {
        waitUntil(timeoutMillis) {
            onAllNodesWithTag(testTag)
                .fetchSemanticsNodes().isEmpty()
        }
    }

    /**
     * Wait for a specific amount of time
     */
    protected fun waitFor(millis: Long) {
        Thread.sleep(millis)
    }
}
