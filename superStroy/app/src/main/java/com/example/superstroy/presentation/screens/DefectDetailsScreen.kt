package com.example.superstroy.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.superstroy.presentation.ui.componets.badges.StatusBadge
import com.example.superstroy.presentation.ui.componets.button.PrimaryButton
import com.example.superstroy.presentation.ui.componets.button.SecondaryButton
import com.example.superstroy.presentation.ui.componets.navigation.AppTopBar
import com.example.superstroy.presentation.ui.theme.Dimens
import com.example.superstroy.presentation.viewmodel.DefectDetailsViewModel

/** Экран деталей дефекта. */
@Composable
fun DefectDetailsScreen(
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onCloseClick: (String) -> Unit,
    onDeleteSuccess: () -> Unit,
    viewModel: DefectDetailsViewModel = hiltViewModel()
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить дефект?") },
            text = { Text("Вы уверены, что хотите безвозвратно удалить этот дефект? Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteDefect(onDeleteSuccess)
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                AppTopBar(
                    title = viewModel.defect?.title ?: "Детали",
                    onBackClick = onBackClick,
                    actions = {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Удалить",
                                tint = MaterialTheme.colorScheme.error // Красный цвет для удаления
                            )
                        }
                    }
                )
//                IconButton(
//                    onClick = { showDeleteDialog = true },
//                    modifier = Modifier
//                        .align(Alignment.CenterEnd)
//                        .padding(end = 8.dp)
//                        .background(color = Color.Gray)
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Delete,
//                        contentDescription = "Удалить",
//
//                    )
//                }
            }
        }
    ) { padding ->
        val defect = viewModel.defect
        if (defect != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Большое фото
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (!defect.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = defect.photoUrl,
                            contentDescription = "Фото дефекта",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Кнопка удаления

                    } else {
                        Text("Нет фото", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Column(modifier = Modifier.padding(Dimens.SpaceL)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(defect.title, style = MaterialTheme.typography.titleLarge)
                        StatusBadge(defect.status)
                    }

                    Spacer(modifier = Modifier.height(Dimens.SpaceL))

                    Text(
                        "Описание",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(defect.description ?: "Нет описания",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(Dimens.SpaceM))

                    DetailRow("Дата создания",
                        defect.createdDate.toString().substringBefore("T"))
                    DetailRow("Срок устранения", defect.term.toString())
                    DetailRow("Ответственный", defect.responsible)
                    DetailRow("Геопозиция",
                        "${defect.latitude ?: 0.0}, " +
                                "${defect.longitude ?: 0.0}")
                    DetailRow("Фото",
                        if (defect.photoUrl.isNullOrBlank()) "Нет фото"
                        else "1 изображение")

                    Spacer(modifier = Modifier.height(Dimens.SpaceXL))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)
                    ) {
                        SecondaryButton(
                            text = "Редактировать",
                            onClick = { onEditClick(defect.id) },
                            modifier = Modifier.weight(1f))
                        PrimaryButton(
                            text = "Закрыть",
                            onClick = { onCloseClick(defect.id) },
                            modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.SpaceS),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
