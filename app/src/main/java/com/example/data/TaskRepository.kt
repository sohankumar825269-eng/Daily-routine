package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun observeTasks(): Flow<List<TaskEntity>> = taskDao.observeAllTasks()

    suspend fun addTask(title: String, subject: SubjectTag): Long {
        val cleaned = title.trim()
        require(cleaned.isNotEmpty()) { "Task title must not be blank" }
        return taskDao.insertTask(
            TaskEntity(
                title = cleaned,
                subject = subject.name,
                isCompleted = false,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleTask(task: TaskEntity) {
        taskDao.updateTask(task.copy(isCompleted = !task.isCompleted))
    }

    suspend fun updateTask(task: TaskEntity, title: String, subject: SubjectTag) {
        val cleaned = title.trim()
        require(cleaned.isNotEmpty()) { "Task title must not be blank" }
        taskDao.updateTask(
            task.copy(
                title = cleaned,
                subject = subject.name
            )
        )
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    suspend fun restoreTask(task: TaskEntity) {
        taskDao.insertTask(task)
    }

    suspend fun resetDay() {
        taskDao.resetAllCompletion()
    }
}
