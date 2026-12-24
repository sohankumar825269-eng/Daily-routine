package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.StudyDatabase
import com.example.data.TaskRepository
import com.example.ui.StudyRoutineScreen
import com.example.ui.StudyRoutineViewModel
import com.example.ui.theme.StudyRoutineTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = StudyDatabase.getInstance(applicationContext)
        val repository = TaskRepository(database.taskDao())
        val viewModel = ViewModelProvider(
            this,
            StudyRoutineViewModel.Factory(repository)
        )[StudyRoutineViewModel::class.java]

        setContent {
            StudyRoutineTheme {
                StudyRoutineScreen(viewModel = viewModel)
            }
        }
    }
}
