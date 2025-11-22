package com.example.CodersHub.data

import android.content.Context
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

    suspend fun seed(context: Context) {
        if (isSeeded) return

        val db = AppDatabase.getDatabase(context)

        withContext(Dispatchers.IO) {
            seedCourses(db.courseDao())
            seedTopicsAndContent(db)
            isSeeded = true
        }
    }

    private suspend fun seedCourses(courseDao: CourseDao) {
        val seedCourses = SampleCourses.defaultList()

        for (course in seedCourses) {
            val existing = courseDao.getCourseByTitle(course.title)
            if (existing == null) {
                courseDao.insert(course)
            } else {
                courseDao.updateCourseByTitle(
                    course.title,
                    course.description,
                    course.imageResId
                )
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
            val existingTopics = topicDao.getTopicsByCourse(course.id)
            if (existingTopics.isNotEmpty()) {
                continue
            }

            when (course.title) {
                "Python с нуля" -> seedPythonContent(course.id, topicDao, pageDao, questionDao, answerDao)
                "HTML" -> seedHtmlContent(course.id, topicDao, pageDao, questionDao, answerDao)
                "Kotlin с нуля" -> seedKotlinContent(course.id, topicDao, pageDao, questionDao, answerDao)
                "Android UI дизайн" -> seedAndroidContent(course.id, topicDao, pageDao, questionDao, answerDao)
            }
        }
    }

    private suspend fun seedPythonContent(
        courseId: Int,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        val pythonTopics = listOf(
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

        topicDao.insertAll(pythonTopics)
        val topics = topicDao.getTopicsByCourse(courseId)

        // Введение в Python - с картинками и тестом
        val introTopic = topics.find { it.title == "Введение в Python" }
        introTopic?.let { topic ->
            val pages = listOf(
                PageEntity(
                    topicId = topic.id,
                    content = """
Что такое Python?

Python — это простой и понятный язык программирования.
Он создан так, чтобы код выглядел почти как обычный текст.

Python используют:
• для создания сайтов,
• приложений,
• игр,
• ботов,
• анализа данных,
• искусственного интеллекта.
                    """.trimIndent(),
                    pageIndex = 0,
                    imageResId = R.drawable.ic_python // Картинка для страницы
                ),
                // Вместо обычного текста используем форматированный
                PageEntity(
                    topicId = topic.id,
                    content = """
Давай посмотрим, как выглядит самый простой код:

```python
print("Привет, мир!")

Это команда print() — она выводит текст на экран.
                    """.trimIndent(),
                    pageIndex = 1,
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
Чтобы начать писать код на Python, тебе нужно:

1. Установить Python
2. Выбрать редактор кода  
3. Создать файл .py
4. Написать код!
                    """.trimIndent(),
                    pageIndex = 2,
                )
            )

            pageDao.insertAll(pages)

            // Добавляем тестовые вопросы
            val questions = listOf(
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Что такое Python?",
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
                    questionText = "Python подходит для создания веб-сайтов?",
                    questionType = "true_false",
                    orderIndex = 2
                )
            )

            questionDao.insertAll(questions)
            val savedQuestions = questionDao.getQuestionsByTopic(topic.id)

            // Добавляем ответы
            val answers = mutableListOf<AnswerEntity>()
            savedQuestions.forEach { question ->
                when (question.questionText) {
                    "Что такое Python?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "Язык программирования", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "Вид змеи", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "Название компании", isCorrect = false, orderIndex = 2),
                            AnswerEntity(questionId = question.id, answerText = "Операционная система", isCorrect = false, orderIndex = 3)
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
                    "Python подходит для создания веб-сайтов?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "Да", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "Нет", isCorrect = false, orderIndex = 1)
                        ))
                    }
                }
            }

            answerDao.insertAll(answers)
        }

        // Переменные и типы - тоже с картинками и тестом
        val variablesTopic = topics.find { it.title == "Переменные и типы" }
        variablesTopic?.let { topic ->
            val pages = listOf(
                PageEntity(
                    topicId = topic.id,
                    content = """
Переменные в Python

Переменная — это контейнер для хранения данных.
Создать переменную просто:

name = "Анна"
age = 25
                    """.trimIndent(),
                    pageIndex = 0,
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
Основные типы данных:

• str - строки (текст)
• int - целые числа
• float - дробные числа  
• bool - True/False
• list - списки
                    """.trimIndent(),
                    pageIndex = 1,
                )
            )

            pageDao.insertAll(pages)

            val questions = listOf(
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Как создать переменную в Python?",
                    questionType = "multiple_choice",
                    orderIndex = 0
                ),
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Какой тип данных используется для текста?",
                    questionType = "multiple_choice",
                    orderIndex = 1
                )
            )

            questionDao.insertAll(questions)
            val savedQuestions = questionDao.getQuestionsByTopic(topic.id)

            val answers = mutableListOf<AnswerEntity>()
            savedQuestions.forEach { question ->
                when (question.questionText) {
                    "Как создать переменную в Python?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "name = \"значение\"", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "var name = \"значение\"", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "String name = \"значение\"", isCorrect = false, orderIndex = 2)
                        ))
                    }
                    "Какой тип данных используется для текста?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "str", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "int", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "text", isCorrect = false, orderIndex = 2),
                            AnswerEntity(questionId = question.id, answerText = "string", isCorrect = false, orderIndex = 3)
                        ))
                    }
                }
            }

            answerDao.insertAll(answers)
        }
    }

    private suspend fun seedHtmlContent(
        courseId: Int,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        val htmlTopics = listOf(
            TopicEntity(
                courseId = courseId,
                title = "Структура документа",
                description = "Познакомься с тегами, head и body, создай первый шаблон.",
                imageResId = R.drawable.ic_html,
                orderIndex = 0
            )
        )

        topicDao.insertAll(htmlTopics)
        // Аналогично добавляем страницы и вопросы для HTML...
    }

    private suspend fun seedKotlinContent(
        courseId: Int,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        val kotlinTopics = listOf(
            TopicEntity(
                courseId = courseId,
                title = "Основы Kotlin",
                description = "Синтаксис, функции и работа с переменными.",
                imageResId = R.drawable.iv_kotlin,
                orderIndex = 0
            )
        )

        topicDao.insertAll(kotlinTopics)
        // Аналогично добавляем страницы и вопросы для Kotlin...
    }

    private suspend fun seedAndroidContent(
        courseId: Int,
        topicDao: com.example.CodersHub.data.dao.TopicDao,
        pageDao: com.example.CodersHub.data.dao.PageDao,
        questionDao: com.example.CodersHub.data.dao.QuestionDao,
        answerDao: com.example.CodersHub.data.dao.AnswerDao
    ) {
        val androidTopics = listOf(
            TopicEntity(
                courseId = courseId,
                title = "Material дизайн",
                description = "Разберём принципы Material и базовые компоненты.",
                imageResId = R.drawable.iv_ui,
                orderIndex = 0
            )
        )

        topicDao.insertAll(androidTopics)
        // Аналогично добавляем страницы и вопросы для Android...
    }

    fun reset() {
        isSeeded = false
    }
}