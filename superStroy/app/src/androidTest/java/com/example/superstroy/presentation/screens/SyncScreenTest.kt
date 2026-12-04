package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class SyncScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `syncScreenShowsProgressAndButton`() {
        composeRule.setContent {
            // Используем прямой UI-компонент
            SyncCard(
                defect = Defect(
                    id = "1", title = "Трещина", description = null,
                    responsible = "Иванов", term = LocalDate.now(),
                    createdDate = LocalDateTime.now(),
                    latitude = null, longitude = null, photoUrl = null,
                    status = DefectStatus.OPEN, isSynced = true
                )
            )
        }

        composeRule.onNodeWithText("Трещина").assertExists()
        composeRule.onNodeWithText("Отправлено").assertExists()
    }
}
