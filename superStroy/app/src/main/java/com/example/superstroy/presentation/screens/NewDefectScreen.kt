package com.example.superstroy.presentation.screens

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.superstroy.presentation.ui.componets.RequestPermissionWithRationale
import com.example.superstroy.presentation.ui.componets.button.PrimaryButton
import com.example.superstroy.presentation.ui.componets.inputs.AppTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.superstroy.presentation.ui.componets.navigation.AppTopBar
import com.example.superstroy.presentation.ui.theme.Dimens
import com.example.superstroy.presentation.viewmodel.NewDefectViewModel

/** Экран создания нового дефекта.
 * @param onSaveClick — вызывается после успешного сохранения. */
@Composable
fun NewDefectScreen(
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    viewModel: NewDefectViewModel = hiltViewModel()
) {
    var hasLocationPermission by remember { mutableStateOf(false) }

    if (!hasLocationPermission) {
        RequestPermissionWithRationale(
            permission = Manifest.permission.ACCESS_FINE_LOCATION,
            rationaleTitle = "Доступ к геопозиции",
            rationaleMessage = "Нам нужна геопозиция, чтобы отметить место дефекта на карте.",
            onPermissionGranted = {
                hasLocationPermission = true
                // Перезапрашиваем локацию, так как разрешение только что выдали
                viewModel.fetchLocation()
            }
        )
    }

    Scaffold(
        topBar = { AppTopBar(title = "Новый дефект", onBackClick = onBackClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Dimens.SpaceL)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Фото", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(Dimens.SpaceXS))

            // Отображение реального фото
            if (viewModel.tempPhotoUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(Dimens.CornerM))
                ) {
                    AsyncImage(
                        model = viewModel.tempPhotoUri,
                        contentDescription = "Фото дефекта",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Кнопка удаления (крестик в правом верхнем углу)
                    IconButton(
                        onClick = { viewModel.removePhoto() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Удалить фото",
                            tint = Color.White
                        )
                    }
                }
            } else {
                // Заглушка, если фото нет
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(Dimens.CornerM))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Фото не добавлено", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(Dimens.SpaceM))

            // Привязываем значения и обработчики к ViewModel
            AppTextField(
                value = viewModel.title,
                onValueChange = viewModel::onTitleChange,
                label = "Название"
            )
            Spacer(modifier = Modifier.height(Dimens.SpaceM))

            AppTextField(
                value = viewModel.description,
                onValueChange = viewModel::onDescriptionChange,
                label = "Описание"
            )
            Spacer(modifier = Modifier.height(Dimens.SpaceM))

            AppTextField(
                value = viewModel.responsible,
                onValueChange = viewModel::onResponsibleChange,
                label = "Ответственный"
            )
            Spacer(modifier = Modifier.height(Dimens.SpaceM))

            AppTextField(
                value = viewModel.term,
                onValueChange = viewModel::onTermChange,
                label = "Срок устранения"
            )
            Spacer(modifier = Modifier.height(Dimens.SpaceM))

            AppTextField(
                value = viewModel.geolocation,
                onValueChange = {},
                label = "Геопозиция",
                enabled = false // Только для чтения
            )

            Spacer(modifier = Modifier.height(Dimens.SpaceXL))

            if (viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(Dimens.SpaceS))
                Text(
                    text = viewModel.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }


            PrimaryButton(
                text = "Сохранить",
                onClick = {
                    viewModel.saveDefect(onSaveClick)
                },
                enabled = !viewModel.isSaving,
                modifier = Modifier.padding(bottom = Dimens.SpaceL)
            )
        }
    }
}
