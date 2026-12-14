package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import com.example.superstroy.presentation.ui.componets.state.EmptyState
import org.junit.Rule
import org.junit.Test

class MainScreenStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `emptyStateShowsTitleAndCreateButton`() {
        var createClicked = false
        composeRule.setContent {
            EmptyState(
                emptyMessage = "Список пуст",
                onCreate = { createClicked = true }
            )
        }

        composeRule.onNodeWithText("Пока нет данных").assertIsDisplayed()
        composeRule.onNodeWithText("Создать дефект").performClick()
        assert(createClicked)
    }
}
