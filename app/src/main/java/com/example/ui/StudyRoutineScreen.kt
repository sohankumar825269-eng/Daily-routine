package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SubjectTag
import com.example.ui.components.AddEditTaskSheet
import com.example.ui.components.EmptyNotebookState
import com.example.ui.components.ResetDayDialog
import com.example.ui.components.StudyCounterHeroCard
import com.example.ui.components.SubjectFilterRow
import com.example.ui.components.TaskCard
import com.example.ui.components.ruledPaperBackground
import com.example.ui.theme.StudyTheme

@Composable
fun StudyRoutineScreen(
    viewModel: StudyRoutineViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is StudyUiEvent.TaskDeleted -> {
                    val message = context.getString(R.string.snackbar_deleted, event.task.title)
                    val undoLabel = context.getString(R.string.action_undo)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = message,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDelete(event.task)
                    }
                }

                StudyUiEvent.DayReset -> {
                    val message = context.getString(R.string.snackbar_day_reset)
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    val ruleColor = StudyTheme.notebookAccents.ruleLine
    val marginColor = StudyTheme.notebookAccents.marginLine

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .ruledPaperBackground(ruleColor = ruleColor, marginColor = marginColor),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::openAddSheet,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.action_add_task),
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 3.dp,
                    pressedElevation = 6.dp
                ),
                modifier = Modifier.testTag("add_task_fab")
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .testTag("task_list"),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "header") {
                    RoutineHeader(
                        dateLabel = uiState.dateLabel,
                        canReset = uiState.completedCount > 0,
                        onResetClick = viewModel::openResetDialog
                    )
                }

                item(key = "counter_card") {
                    StudyCounterHeroCard(
                        completedCount = uiState.completedCount,
                        totalCount = uiState.totalCount,
                        allCompleted = uiState.allCompleted
                    )
                }

                if (uiState.totalCount > 0) {
                    item(key = "filter_row") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.section_tasks_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                            SubjectFilterRow(
                                selectedFilter = uiState.selectedFilter,
                                onSelectFilter = viewModel::selectFilter
                            )
                        }
                    }
                }

                if (!uiState.isLoading && uiState.filteredTasks.isEmpty()) {
                    item(key = "empty_state") {
                        val activeFilter = uiState.selectedFilter
                        if (activeFilter != null && uiState.totalCount > 0) {
                            val label = stringResource(activeFilter.labelRes)
                            EmptyNotebookState(
                                title = stringResource(R.string.empty_filter_title, label),
                                body = stringResource(R.string.empty_filter_body, label),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            EmptyNotebookState(
                                title = stringResource(R.string.empty_state_title),
                                body = stringResource(R.string.empty_state_body),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.filteredTasks,
                        key = { it.id }
                    ) { task ->
                        TaskCard(
                            task = task,
                            onToggle = { viewModel.toggleTask(task) },
                            onEdit = { viewModel.openEditSheet(task) },
                            onDelete = { viewModel.deleteTask(task) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    uiState.sheetState?.let { sheetState ->
        AddEditTaskSheet(
            sheetState = sheetState,
            defaultSubject = uiState.selectedFilter ?: SubjectTag.PHYSICS,
            onDismiss = viewModel::dismissSheet,
            onSave = { title, subject ->
                when (sheetState) {
                    TaskSheetState.Add -> viewModel.saveNewTask(title, subject)
                    is TaskSheetState.Edit -> viewModel.updateTask(sheetState.task, title, subject)
                }
            }
        )
    }

    if (uiState.showResetDialog) {
        ResetDayDialog(
            onDismiss = viewModel::dismissResetDialog,
            onConfirm = viewModel::resetDay
        )
    }
}

@Composable
private fun RoutineHeader(
    dateLabel: String,
    canReset: Boolean,
    onResetClick: () -> Unit
) {
    val resetCd = stringResource(R.string.cd_reset_day)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.header_kicker),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.header_title),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (canReset) {
            TextButton(
                onClick = onResetClick,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .height(48.dp)
                    .semantics { contentDescription = resetCd }
                    .testTag("reset_day_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = stringResource(R.string.action_reset_day),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
