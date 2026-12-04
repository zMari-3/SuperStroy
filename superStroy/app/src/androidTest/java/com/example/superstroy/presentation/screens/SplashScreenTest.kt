package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class SplashScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `splashShowsLogoTitleAndStartButton`() {
        var startClicked = false
        composeRule.setContent {
            SplashScreen(onStartClick = { startClicked = true })
        }

        composeRule.onNodeWithText("SuperStroy").assertExists()
        composeRule.onNodeWithText("Начать").assertExists().performClick()

        assert(startClicked) { "onStartClick должен быть вызван" }
    }
}
