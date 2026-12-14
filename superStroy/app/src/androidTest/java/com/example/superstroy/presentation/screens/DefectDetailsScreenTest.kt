package com.example.superstroy.presentation.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.SavedStateHandle
import com.example.superstroy.domain.model.Defect
import com.example.superstroy.domain.model.DefectStatus
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.usecase.GetDefectByIdUseCase
import com.example.superstroy.presentation.ui.componets.cards.DefectCard
import com.example.superstroy.presentation.viewmodel.DefectDetailsViewModel
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class DefectDetailsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `detailsShowsDefectTitleAndButtons`() {

        val repo = FakeDefectRepository()
        repo.setDefects(listOf(
            Defect(
                id = "1", title = "Трещина в стене", description = "Описание",
                responsible = "Иванов", term = LocalDate.now(),
                createdDate = LocalDateTime.now(),
                latitude = null, longitude = null, photoUrl = null,
                status = DefectStatus.OPEN
            )
        ))

        val vm = DefectDetailsViewModel(
            getDefectByIdUseCase = GetDefectByIdUseCase(repo),
            deleteDefectUseCase = mockk(relaxed = true),
            savedStateHandle = SavedStateHandle(mapOf("defectId" to "1"))
        )

        composeRule.setContent {
            DefectDetailsScreen(
                onBackClick = {},
                onEditClick = {},
                onCloseClick = {},
                onDeleteSuccess = {},
                viewModel = vm
            )
        }

        composeRule.waitUntil(timeoutMillis = 3000) { vm.defect != null }
        composeRule.waitForIdle()

        // спользуем onAllNodesWithText, так как "Трещина в стене" есть в заголовке и в карточке
        composeRule.onAllNodesWithText("Трещина в стене")[0].assertIsDisplayed()

        composeRule.onNodeWithText("Иванов").assertIsDisplayed()
        composeRule.onNodeWithText("Редактировать").assertIsDisplayed()
        composeRule.onNodeWithText("Закрыть").assertIsDisplayed()
    }
}
