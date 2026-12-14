package com.example.superstroy.presentation.ui.componets.state

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import org.junit.Rule
import org.junit.Test

class ErrorStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `errorStateShowsTitleAndRetryWorks`() {
        var retryClicked = false
        composeRule.setContent {
            ErrorState(
                errorMessage = "Ошибка 500",
                onRetry = { retryClicked = true }
            )
        }

        composeRule.onNodeWithText("Ошибка сервера").assertIsDisplayed()
        composeRule.onNodeWithText("Ошибка 500").assertIsDisplayed()
        composeRule.onNodeWithText("Повторить").performClick()
        assert(retryClicked)
    }
}
