package com.example.superstroy.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.superstroy.R
import com.example.superstroy.presentation.ui.componets.cards.DefectCard
import com.example.superstroy.presentation.ui.componets.navigation.FilterChips
import com.example.superstroy.presentation.ui.componets.state.AppModal
import com.example.superstroy.presentation.ui.componets.state.EmptyState
import com.example.superstroy.presentation.ui.componets.state.ErrorState
import com.example.superstroy.presentation.ui.componets.state.LoadingState
import com.example.superstroy.presentation.ui.componets.state.OfflineState
import com.example.superstroy.presentation.ui.theme.Dimens
import com.example.superstroy.presentation.viewmodel.DefectViewModel

/** Главный экран: список дефектов, поиск, фильтры, FAB. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    windowSizeClass: WindowWidthSizeClass,
    onDefectClick: (String) -> Unit,
    onCreateDefectClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: DefectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceL),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SuperStroy",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(id = R.string.cd_settings)
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateDefectClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить дефект")
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(paddingValues)
                .padding(horizontal = Dimens.SpaceL)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = {
                    Text(text = stringResource(id = R.string.search_defects),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                )
            )

            Spacer(modifier = Modifier.height(Dimens.SpaceM))

            FilterChips(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = { viewModel.onFilterSelected(it) }
            )

            Spacer(modifier = Modifier.height(Dimens.SpaceL))

            if (uiState.isLoading) {
                AppModal {
                    LoadingState(loadMessage = "Загружаем данные...")
                }
            } else if (uiState.offlineMessage != null) {
                AppModal {
                    OfflineState(
                        onOff = { viewModel.dismissOfflineMode() }
                    )
                }
            } else if (uiState.errorMessage != null) {
                AppModal {
                    ErrorState(
                        errorMessage = uiState.errorMessage ?: "Не удалось получить данные.\n" +
                        "Проверьте соединение и\n" +
                        "попробуйте ещё раз.",
                        onRetry = { viewModel.loadDefects() }
                    )
                }
            } else if (uiState.defects.isEmpty() && !uiState.isLoading) {
                AppModal {
                    EmptyState(
                        emptyMessage = uiState.emptyMessage ?: "Список пуст. Создайте первую\n" +
                        "запись о дефекте, чтобы она\n" +
                        "появилась здесь.",
                        onCreate = onCreateDefectClick
                    )
                }
            }
            else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(uiState.defects, key = { it.id }) { defect ->
                        DefectCard(
                            defect = defect,
                            onClick = { onDefectClick(defect.id) }
                        )
                    }
                }
            }
            if (windowSizeClass == WindowWidthSizeClass.Expanded) {
                // Планшет: сетка из 2-3 колонок
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(uiState.defects, key = { it.id }) { defect ->
                        DefectCard(defect = defect, onClick = { onDefectClick(defect.id) })
                    }
                }
            } else {
                // Телефон: один столбец
                LazyColumn() {
                    items(uiState.defects, key = { it.id }) { defect ->
                        DefectCard(defect = defect, onClick = { onDefectClick(defect.id) })
                    }
                }
            }
        }
    }
}
