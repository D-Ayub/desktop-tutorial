package com.example.CodersHub.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.CodersHub.data.dao.AnswerDao
import com.example.CodersHub.data.dao.CourseDao
import com.example.CodersHub.data.dao.PageDao
import com.example.CodersHub.data.dao.QuestionDao
import com.example.CodersHub.data.dao.TopicDao
import com.example.CodersHub.data.entities.AnswerEntity
import com.example.CodersHub.data.entities.CourseEntity
import com.example.CodersHub.data.entities.PageEntity
import com.example.CodersHub.data.entities.QuestionEntity
import com.example.CodersHub.data.entities.TopicEntity

@Database(
    entities = [
        CourseEntity::class,
        TopicEntity::class,
        PageEntity::class,
        QuestionEntity::class,
        AnswerEntity::class
    ],
    version = 3  // Увеличиваем версию!
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun topicDao(): TopicDao
    abstract fun pageDao(): PageDao
    abstract fun questionDao(): QuestionDao
    abstract fun answerDao(): AnswerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "codershub_db"
                )
                    .fallbackToDestructiveMigration() // Будьте осторожны в продакшене!
                    .build()
                    .also { INSTANCE = it }
                instance
            }
        }
    }
}
