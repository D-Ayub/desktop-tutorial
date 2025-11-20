package com.example.CodersHub.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {
    // suspend — вызывать из coroutine (lifecycleScope.launch { DatabaseSeeder.seed(context) })
    suspend fun seed(context: Context) {
        val db = AppDatabase.getDatabase(context)
        val dao = db.courseDao()

        // Выполняем всю работу в IO-потоке
        withContext(Dispatchers.IO) {
            // Определяем актуальный список курсов, который должен быть в приложении
            val seedCourses = SampleCourses.defaultList()

            // Для каждого курса: если уже есть запись с таким title — обновляем поля, иначе вставляем новую запись
            for (course in seedCourses) {
                val existing = dao.getCourseByTitle(course.title)
                if (existing == null) {
                    // Вставляем новую запись (id будет сгенерирован Room)
                    dao.insert(course)
                } else {
                    // Обновляем текстовые/изображательные поля у существующей записи
                    dao.updateCourseByTitle(
                        course.title,
                        course.description,
                        course.imageResId
                    )
                }
            }
        }
    }
}