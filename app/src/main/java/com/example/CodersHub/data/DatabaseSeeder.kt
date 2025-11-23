package com.example.CodersHub.data

import android.content.Context
import android.content.SharedPreferences
import com.example.CodersHub.R
import com.example.CodersHub.data.dao.CourseDao
import com.example.CodersHub.data.entities.AnswerEntity
import com.example.CodersHub.data.entities.PageEntity
import com.example.CodersHub.data.entities.QuestionEntity
import com.example.CodersHub.data.entities.TopicEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {
    private var isSeeded = false

    // Добавляем константы для версий данных
        private const val PREFS_NAME = "data_version_prefs"
        private const val KEY_DATA_VERSION = "data_version"
        private const val CURRENT_DATA_VERSION = 2 // Увеличивайте при изменении данных


    suspend fun seed(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedVersion = prefs.getInt(KEY_DATA_VERSION, 0)

        val db = AppDatabase.getDatabase(context)

        withContext(Dispatchers.IO) {
            // Всегда обновляем курсы (они базовые)
            seedCourses(db.courseDao())

            // Всегда обновляем темы и контент (чтобы изменения описания применялись сразу)
            seedTopicsAndContent(db)

            // Сохраняем версию после успешного обновления
            if (savedVersion < CURRENT_DATA_VERSION) {
                prefs.edit().putInt(KEY_DATA_VERSION, CURRENT_DATA_VERSION).apply()
            }

            isSeeded = true
        }
    }

    private suspend fun seedCourses(courseDao: CourseDao) {
        val seedCourses = SampleCourses.defaultList()

        // Всегда обновляем курсы до актуального состояния
        for (course in seedCourses) {
            val existing = courseDao.getCourseByTitle(course.title)
            if (existing == null) {
                courseDao.insert(course)
            } else {
                // Обновляем существующий курс
                courseDao.updateCourseByTitle(
                    course.title,
                    course.description,
                    course.imageResId
                )
            }
        }

        // Можно также удалить курсы, которых нет в актуальном списке
        val existingCourses = courseDao.getAllCourses()
        val seedCourseTitles = seedCourses.map { it.title }

        existingCourses.forEach { existingCourse ->
            if (!seedCourseTitles.contains(existingCourse.title)) {
                courseDao.delete(existingCourse.id)
            }
        }
    }

    private suspend fun seedTopicsAndContent(db: AppDatabase) {
        val courseDao = db.courseDao()
        val topicDao = db.topicDao()
        val pageDao = db.pageDao()
        val questionDao = db.questionDao()
        val answerDao = db.answerDao()

        val courses = courseDao.getAllCourses()

        for (course in courses) {
            // Получаем список тем для этого курса из seed-функций
            val seedTopics = when (course.title) {
                "Python с нуля" -> getPythonTopics(course.id)
                "HTML" -> getHtmlTopics(course.id)
                "Kotlin с нуля" -> getKotlinTopics(course.id)
                "Android UI дизайн" -> getAndroidTopics(course.id)
                else -> emptyList()
            }

            // Обновляем или создаем темы
            for (seedTopic in seedTopics) {
                val existing = topicDao.getTopicByTitle(course.id, seedTopic.title)
                if (existing == null) {
                    // Создаем новую тему
                    val topicIds = topicDao.insertAll(listOf(seedTopic))
                    val newTopicId = topicIds.firstOrNull() ?: continue
                    // Создаем контент для новой темы
                    seedContentForTopic(course.title, newTopicId, course.id, topicDao, pageDao, questionDao, answerDao)
                } else {
                    // Обновляем существующую тему, если описание изменилось
                    if (existing.description != seedTopic.description || existing.imageResId != seedTopic.imageResId) {
                        topicDao.updateTopicByTitle(
                            course.id,
                            seedTopic.title,
                            seedTopic.description,
                            seedTopic.imageResId
                        )
                    }
                    // Обновляем контент (страницы, вопросы, ответы) для существующей темы
                    seedContentForTopic(course.title, existing.id, course.id, topicDao, pageDao, questionDao, answerDao)
                }
            }

            // Удаляем темы, которых больше нет в актуальном списке
            val existingTopics = topicDao.getTopicsByCourse(course.id)
            val seedTopicTitles = seedTopics.map { it.title }
            existingTopics.forEach { existingTopic ->
                if (!seedTopicTitles.contains(existingTopic.title)) {
                    // Удаляем связанные вопросы и ответы
                    val questions = questionDao.getQuestionsByTopic(existingTopic.id)
                    questions.forEach { question ->
                        answerDao.deleteAnswersByQuestion(question.id)
                        questionDao.delete(question.id)
                    }
                    // Удаляем страницы
                    pageDao.deletePagesByTopic(existingTopic.id)
                    // Удаляем тему
                    topicDao.delete(existingTopic.id)
                }
            }
        }
    }

    private fun getPythonTopics(courseId: Int): List<TopicEntity> {
        return listOf(
            TopicEntity(
                courseId = courseId,
                title = "Введение в Python",
                description = "Узнай, как установить интерпретатор и выполнить свою первую программу.",
                orderIndex = 0
            ),
            TopicEntity(
                courseId = courseId,
                title = "Переменные и типы",
                description = "Разберись с базовыми типами данных и операциями над ними.",
                orderIndex = 1
            )
        )
    }

    private suspend fun seedContentForTopic(
        courseTitle: String,
        topicId: Long,
        courseId: Int,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        when (courseTitle) {
            "Python с нуля" -> seedPythonContentForTopic(topicId, topicDao, pageDao, questionDao, answerDao)
            "HTML" -> seedHtmlContentForTopic(topicId, topicDao, pageDao, questionDao, answerDao)
            "Kotlin с нуля" -> seedKotlinContentForTopic(topicId, topicDao, pageDao, questionDao, answerDao)
            "Android UI дизайн" -> seedAndroidContentForTopic(topicId, topicDao, pageDao, questionDao, answerDao)
        }
    }

    private suspend fun seedPythonContentForTopic(
        topicId: Long,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        // Удаляем старый контент
        val existingQuestions = questionDao.getQuestionsByTopic(topicId)
        existingQuestions.forEach { question ->
            answerDao.deleteAnswersByQuestion(question.id)
            questionDao.delete(question.id)
        }
        pageDao.deletePagesByTopic(topicId)

        // Получаем тему для проверки названия
        val topic = topicDao.getTopicById(topicId)
        
        topic?.let {
            val pages = listOf(
                PageEntity(
                    topicId = topic.id,
                    content = """
Python - современный язык программирования!

🎯 Простой и понятный синтаксис
🚀 Мощные возможности
💼 Востребован на рынке труда

Начни изучать Python прямо сейчас!
                    """.trimIndent(), // ← АКТУАЛЬНЫЙ ТЕКСТ
                    pageIndex = 0,
                    imageResId = R.drawable.ic_python
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
Первый код на Python:

```python
print("Добро пожаловать в мир программирования!")

# Это комментарий - он не выполняется
name = input("Как тебя зовут? ")
print(f"Привет, {name}!") 
                    """.trimIndent(), // ← АКТУАЛЬНЫЙ ТЕКСТ
                    pageIndex = 1,
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
Для начала работы тебе понадобится:

1. 📥 Установить Python с официального сайта
2. 🛠️ Выбрать удобный редактор кода (VS Code, PyCharm)
3. 📁 Создать файл с расширением .py
4. ✍️ Написать свой первый код!

Готов начать?
                    """.trimIndent(), // ← АКТУАЛЬНЫЙ ТЕКСТ
                    pageIndex = 2,
                )
            )

            pageDao.insertAll(pages)

            // Актуальные тестовые вопросы
            val questions = listOf(
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Python хорошо подходит для начинающих?",
                    questionType = "multiple_choice",
                    orderIndex = 0
                ),
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Какая команда выводит текст в Python?",
                    questionType = "multiple_choice",
                    orderIndex = 1
                ),
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Python используется для веб-разработки?",
                    questionType = "true_false",
                    orderIndex = 2
                )
            )

            questionDao.insertAll(questions)
            val savedQuestions = questionDao.getQuestionsByTopic(topic.id)

            // Актуальные ответы
            val answers = mutableListOf<AnswerEntity>()
            savedQuestions.forEach { question ->
                when (question.questionText) {
                    "Python хорошо подходит для начинающих?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "Да, из-за простого синтаксиса", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "Нет, это сложный язык", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "Только для экспертов", isCorrect = false, orderIndex = 2)
                        ))
                    }
                    "Какая команда выводит текст в Python?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "print()", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "echo()", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "output()", isCorrect = false, orderIndex = 2),
                            AnswerEntity(questionId = question.id, answerText = "show()", isCorrect = false, orderIndex = 3)
                        ))
                    }
                    "Python используется для веб-разработки?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "Да", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "Нет", isCorrect = false, orderIndex = 1)
                        ))
                    }
                }
            }

            answerDao.insertAll(answers)
        }

    }

    private fun getHtmlTopics(courseId: Int): List<TopicEntity> {
        return listOf(
            TopicEntity(
                courseId = courseId,
                title = "Структура документа",
                description = "Познакомься с тегами, head и body, создай первый шаблон.",
                imageResId = R.drawable.ic_html,
                orderIndex = 0
            )
        )
    }

    private suspend fun seedHtmlContentForTopic(
        topicId: Long,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        // Удаляем старый контент
        val existingQuestions = questionDao.getQuestionsByTopic(topicId)
        existingQuestions.forEach { question ->
            answerDao.deleteAnswersByQuestion(question.id)
            questionDao.delete(question.id)
        }
        pageDao.deletePagesByTopic(topicId)
        // Добавляем контент для HTML темы, если нужно
    }

    private fun getKotlinTopics(courseId: Int): List<TopicEntity> {
        return listOf(
            TopicEntity(
                courseId = courseId,
                title = "Основы Kotlin",
                description = "Синтаксис, функции и работа с переменными.",
                imageResId = R.drawable.iv_kotlin,
                orderIndex = 0
            )
        )
    }

    private suspend fun seedKotlinContentForTopic(
        topicId: Long,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        // Удаляем старый контент
        val existingQuestions = questionDao.getQuestionsByTopic(topicId)
        existingQuestions.forEach { question ->
            answerDao.deleteAnswersByQuestion(question.id)
            questionDao.delete(question.id)
        }
        pageDao.deletePagesByTopic(topicId)
        // Добавляем контент для Kotlin темы, если нужно
    }

    private fun getAndroidTopics(courseId: Int): List<TopicEntity> {
        return listOf(
            TopicEntity(
                courseId = courseId,
                title = "Material дизайн",
                description = "Разберём принципы Material и базовые компоненты.",
                imageResId = R.drawable.iv_ui,
                orderIndex = 0
            )
        )
    }

    private suspend fun seedAndroidContentForTopic(
        topicId: Long,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        // Удаляем старый контент
        val existingQuestions = questionDao.getQuestionsByTopic(topicId)
        existingQuestions.forEach { question ->
            answerDao.deleteAnswersByQuestion(question.id)
            questionDao.delete(question.id)
        }
        pageDao.deletePagesByTopic(topicId)
        // Добавляем контент для Android темы, если нужно
    }


    fun reset() {
        isSeeded = false
    }

    // Метод для принудительного обновления (например, для тестирования)
    fun clearVersion(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_DATA_VERSION).apply()
        isSeeded = false
    }
}