package com.example.superstroy.presentation.ui.componets.state

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class OfflineStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `offlineShowsWorkOfflineButton`() {
        var offClicked = false
        composeRule.setContent {
            OfflineState(
                onOff = { offClicked = true }
            )
        }

        composeRule.onNodeWithText("Нет интернета").assertExists()
        composeRule.onNodeWithText("Работать офлайн").performClick()
        assert(offClicked)
    }
}
