package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.example.superstroy.presentation.viewmodel.SettingsViewModel
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `settingsShowsAllSections`() {
        val vm = SettingsViewModel(mockk(relaxed = true))

        composeRule.setContent {
            SettingsScreen(
                onBackClick = {},
                onSyncClick = {},
                viewModel = vm
            )
        }

        composeRule.onNodeWithText("Уведомления").assertIsDisplayed()
        composeRule.onNodeWithText("Приложение").assertIsDisplayed()

        composeRule.onAllNodesWithText("Синхронизация")[0].assertIsDisplayed()
    }
}
