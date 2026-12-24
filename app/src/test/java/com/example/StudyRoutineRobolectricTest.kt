package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.StudyDatabase
import com.example.data.SubjectTag
import com.example.data.TaskRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudyRoutineRobolectricTest {

    private lateinit var database: StudyDatabase
    private lateinit var repository: TaskRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, StudyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TaskRepository(database.taskDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `app name is Study Routine`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Study Routine", context.getString(R.string.app_name))
    }

    @Test
    fun `starter tasks cover Class 11 Science PCM`() {
        val starters = StudyDatabase.STARTER_TASKS
        assertEquals(3, starters.size)
        val subjects = starters.map { it.subjectTag }.toSet()
        assertTrue(SubjectTag.PHYSICS in subjects)
        assertTrue(SubjectTag.CHEMISTRY in subjects)
        assertTrue(SubjectTag.MATH in subjects)
    }

    @Test
    fun `add toggle update delete undo and reset day work end to end`() = runTest {
        // Add three tasks
        repository.addTask("  Vectors revision  ", SubjectTag.PHYSICS)
        repository.addTask("Mole concept problems", SubjectTag.CHEMISTRY)
        repository.addTask("Sets and Relations", SubjectTag.MATH)

        var tasks = repository.observeTasks().first()
        assertEquals(3, tasks.size)
        assertEquals("Vectors revision", tasks[0].title)
        assertEquals(0, tasks.count { it.isCompleted })

        // Toggle two tasks complete
        repository.toggleTask(tasks[0])
        repository.toggleTask(tasks[2])
        tasks = repository.observeTasks().first()
        assertEquals(2, tasks.count { it.isCompleted })
        assertTrue(tasks[0].isCompleted)
        assertFalse(tasks[1].isCompleted)
        assertTrue(tasks[2].isCompleted)

        // Edit a task title and subject
        repository.updateTask(tasks[1], "Stoichiometry sheet", SubjectTag.CHEMISTRY)
        tasks = repository.observeTasks().first()
        assertEquals("Stoichiometry sheet", tasks[1].title)

        // Delete and undo restore
        val removed = tasks[1]
        repository.deleteTask(removed)
        assertEquals(2, repository.observeTasks().first().size)
        repository.restoreTask(removed)
        assertEquals(3, repository.observeTasks().first().size)

        // Reset day unchecks all without deleting tasks
        repository.resetDay()
        tasks = repository.observeTasks().first()
        assertEquals(3, tasks.size)
        assertEquals(0, tasks.count { it.isCompleted })
    }

    @Test
    fun `subject tag fallback handles unknown value`() {
        assertEquals(SubjectTag.GENERAL, SubjectTag.fromStored("UNKNOWN_SUBJECT"))
        assertEquals(SubjectTag.PHYSICS, SubjectTag.fromStored("physics"))
    }
}
