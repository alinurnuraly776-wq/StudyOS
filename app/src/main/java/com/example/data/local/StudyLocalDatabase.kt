package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LocalAccountEntity::class,
        LocalLessonProgressEntity::class,
        LocalQuizResultEntity::class,
        LocalNoteEntity::class,
        LocalHomeworkEntity::class,
        LocalCalcHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudyLocalDatabase : RoomDatabase() {
    abstract fun studyLocalDao(): StudyLocalDao

    companion object {
        @Volatile
        private var INSTANCE: StudyLocalDatabase? = null

        fun getInstance(context: Context): StudyLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyLocalDatabase::class.java,
                    "studyos_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
