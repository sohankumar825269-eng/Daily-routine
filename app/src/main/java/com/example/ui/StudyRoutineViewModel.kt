package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SubjectTag
import com.example.data.TaskEntity
import com.example.data.TaskRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface TaskSheetState {
    data object Add : TaskSheetState
    data class Edit(val task: TaskEntity) : TaskSheetState
}

data class StudyUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val filteredTasks: List<TaskEntity> = emptyList(),
    val selectedFilter: SubjectTag? = null,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val allCompleted: Boolean = false,
    val dateLabel: String = "",
    val sheetState: TaskSheetState? = null,
    val showResetDialog: Boolean = false,
    val isLoading: Boolean = true
)

sealed interface StudyUiEvent {
    data class TaskDeleted(val task: TaskEntity) : StudyUiEvent
    data object DayReset : StudyUiEvent
}

private data class LocalControlsState(
    val selectedFilter: SubjectTag? = null,
    val sheetState: TaskSheetState? = null,
    val showResetDialog: Boolean = false
)

class StudyRoutineViewModel(
    private val repository: TaskRepository,
    dateProvider: () -> Date = { Date() }
) : ViewModel() {

    private val dateLabel: String = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        .format(dateProvider())

    private val controls = MutableStateFlow(LocalControlsState())

    private val _events = MutableSharedFlow<StudyUiEvent>()
    val events: SharedFlow<StudyUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<StudyUiState> = combine(
        repository.observeTasks(),
        controls
    ) { tasks, ctrl ->
        val completed = tasks.count { it.isCompleted }
        val total = tasks.size
        val filtered = if (ctrl.selectedFilter == null) {
            tasks
        } else {
            tasks.filter { it.subjectTag == ctrl.selectedFilter }
        }
        StudyUiState(
            tasks = tasks,
            filteredTasks = filtered,
            selectedFilter = ctrl.selectedFilter,
            completedCount = completed,
            totalCount = total,
            allCompleted = total > 0 && completed == total,
            dateLabel = dateLabel,
            sheetState = ctrl.sheetState,
            showResetDialog = ctrl.showResetDialog,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudyUiState(dateLabel = dateLabel, isLoading = true)
    )

    fun selectFilter(tag: SubjectTag?) {
        controls.value = controls.value.copy(selectedFilter = tag)
    }

    fun openAddSheet() {
        controls.value = controls.value.copy(sheetState = TaskSheetState.Add)
    }

    fun openEditSheet(task: TaskEntity) {
        controls.value = controls.value.copy(sheetState = TaskSheetState.Edit(task))
    }

    fun dismissSheet() {
        controls.value = controls.value.copy(sheetState = null)
    }

    fun openResetDialog() {
        controls.value = controls.value.copy(showResetDialog = true)
    }

    fun dismissResetDialog() {
        controls.value = controls.value.copy(showResetDialog = false)
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTask(task)
        }
    }

    fun saveNewTask(title: String, subject: SubjectTag) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(title, subject)
            controls.value = controls.value.copy(sheetState = null)
        }
    }

    fun updateTask(task: TaskEntity, title: String, subject: SubjectTag) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.updateTask(task, title, subject)
            controls.value = controls.value.copy(sheetState = null)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            _events.emit(StudyUiEvent.TaskDeleted(task))
        }
    }

    fun undoDelete(task: TaskEntity) {
        viewModelScope.launch {
            repository.restoreTask(task)
        }
    }

    fun resetDay() {
        viewModelScope.launch {
            repository.resetDay()
            controls.value = controls.value.copy(showResetDialog = false)
            _events.emit(StudyUiEvent.DayReset)
        }
    }

    class Factory(private val repository: TaskRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StudyRoutineViewModel::class.java)) {
                return StudyRoutineViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
