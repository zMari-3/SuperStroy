package com.example.superstroy.presentation.screens

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.test.rule.GrantPermissionRule
import com.example.superstroy.domain.repository.FakeDefectRepository
import com.example.superstroy.domain.repository.FakePhotoStorage
import com.example.superstroy.domain.repository.GeoLocation
import com.example.superstroy.domain.repository.LocationProvider
import com.example.superstroy.domain.usecase.CreateDefectUseCase
import com.example.superstroy.domain.usecase.ValidateDefectUseCase
import com.example.superstroy.presentation.viewmodel.NewDefectViewModel
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class NewDefectScreenTest {

    @get:Rule(order = 0)
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.CAMERA // на всякий случай, если экран запрашивает и её
    )

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()


    private val fakeLocation = object : LocationProvider {
        override suspend fun getCurrentLocation(): GeoLocation? = null
    }

    private fun createViewModel(): NewDefectViewModel {
        return NewDefectViewModel(
            locationProvider = fakeLocation,
            validateDefectUseCase = ValidateDefectUseCase(),
            createDefectUseCase = CreateDefectUseCase(
                repository = FakeDefectRepository(),
                photoStorage = FakePhotoStorage()
            ),
            savedStateHandle = SavedStateHandle(mapOf("voiceJson" to ""))
        )
    }

    @Test
    fun newDefectShowsAllFields() {
        val vm = createViewModel()
        composeRule.setContent {
            NewDefectScreen(onBackClick = {}, onSaveClick = {}, viewModel = vm)
        }
        composeRule.onNodeWithText("Название").assertExists()
        composeRule.onNodeWithText("Ответственный").assertExists()
    }

    @Test
    fun `saveWithEmptyTitleShowsError`() {
        val vm = createViewModel()
        composeRule.setContent {
            NewDefectScreen(
                onBackClick = {},
                onSaveClick = {},
                viewModel = vm
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Сохранить").performClick()
        composeRule.waitForIdle()

        assertEquals("Название не может быть пустым", vm.errorMessage)

    }
}
