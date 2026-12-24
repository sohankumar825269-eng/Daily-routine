package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        private const val DB_NAME = "study_routine.db"

        @Volatile
        private var instance: StudyDatabase? = null

        val STARTER_TASKS = listOf(
            TaskEntity(
                title = "Solve 10 Laws of Motion numericals",
                subject = SubjectTag.PHYSICS.name,
                isCompleted = false,
                createdAt = 1L
            ),
            TaskEntity(
                title = "Revise Chemical Bonding & VSEPR notes",
                subject = SubjectTag.CHEMISTRY.name,
                isCompleted = false,
                createdAt = 2L
            ),
            TaskEntity(
                title = "Practice Trigonometric Equations exercises",
                subject = SubjectTag.MATH.name,
                isCompleted = false,
                createdAt = 3L
            )
        )

        fun getInstance(context: Context): StudyDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    DB_NAME
                )
                    .addCallback(StarterSeedCallback())
                    .build()
                    .also { instance = it }
            }

        private class StarterSeedCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val now = System.currentTimeMillis()
                STARTER_TASKS.forEachIndexed { index, task ->
                    db.execSQL(
                        "INSERT INTO tasks (title, subject, isCompleted, createdAt) VALUES (?, ?, ?, ?)",
                        arrayOf<Any>(task.title, task.subject, 0, now + index)
                    )
                }
            }
        }
    }
}
