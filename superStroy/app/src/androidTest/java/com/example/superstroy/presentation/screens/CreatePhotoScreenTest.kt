package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.superstroy.presentation.ui.componets.RequestPermissionWithRationale
import org.junit.Rule
import org.junit.Test

class CreatePhotoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `continueIsDisabledWithoutPhoto`() {
        var continued = false
        composeRule.setContent {
            CreatePhotoScreen(
                onBackClick = {},
                onContinueClick = { continued = true }
            )
        }

        // Кнопка "Продолжить" есть, но неактивна без фото
        composeRule.onNodeWithText("Продолжить").assertIsNotEnabled()
        assert(!continued)
    }

}
