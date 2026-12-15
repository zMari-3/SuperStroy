package com.example.superstroy.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.superstroy.presentation.ui.componets.button.PrimaryButton
import com.example.superstroy.presentation.ui.componets.navigation.AppTopBar
import com.example.superstroy.presentation.ui.theme.Dimens
import com.example.superstroy.presentation.ui.theme.SuccessLight
import com.example.superstroy.presentation.ui.util.toImageModel
import com.example.superstroy.presentation.viewmodel.CloseDefectViewModel

/** Экран подтверждения закрытия дефекта.
 * @param onCloseSuccess — вызывается после закрытия.
 */
@Composable
fun CloseDefectScreen(
    onBackClick: () -> Unit,
    onCloseSuccess: () -> Unit,
    viewModel: CloseDefectViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = { AppTopBar(title = "Закрытие дефекта",
            onBackClick = onBackClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Dimens.SpaceL),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Фото дефекта
            val photoModel = viewModel.defect?.photoUrl.toImageModel()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (photoModel != null) {
                    AsyncImage(
                        model = photoModel,
                        contentDescription = "Фото дефекта",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "Фото отсутствует",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Icon(imageVector = Icons.Default.CheckCircle,
                contentDescription = "Дефект устранен",
                tint = SuccessLight,
                modifier = Modifier.size(80.dp))
            Spacer(modifier = Modifier.height(Dimens.SpaceM))
            Text("Дефект устранен?", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Добавьте фото после исправления",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = "Закрыть дефект",
                onClick = { viewModel.closeDefect(onCloseSuccess) }
            )
            Spacer(modifier = Modifier.height(Dimens.SpaceL))
        }
    }
}
