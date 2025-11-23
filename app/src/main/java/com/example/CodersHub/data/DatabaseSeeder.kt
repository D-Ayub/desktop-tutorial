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

        val topic = topicDao.getTopicById(topicId)

        topic?.let {
            val pages = listOf(
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Что такое Python?</b>

Python — современный язык программирования с простым синтаксисом.

<font color="#CE9178">• Простой для изучения</font>
<font color="#CE9178">• Мощные возможности</font>  
<font color="#CE9178">• Востребован в IT</font>

Идеально подходит для начинающих!
                """.trimIndent(),
                    pageIndex = 0,
                    imageResId = R.drawable.ic_python
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Установка Python</b>

Для начала работы нужно установить Python:

<font color="#CE9178">1. Скачай Python</font> с официального сайта python.org
<font color="#CE9178">2. Запусти установщик</font> и следуй инструкциям
<font color="#CE9178">3. Проверь установку:</font>

<div style="background-color:#1E1E1E; padding:10px; border-radius:5px; margin:10px 0;">
<font color="#9CDCFE">python</font> <font color="#CE9178">--version</font>
</div>

Если видишь версию Python — всё готово!
                """.trimIndent(),
                    pageIndex = 1,
                    imageResId = R.drawable.ic_python
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Первая программа</b>

Создай файл <font color="#CE9178">hello.py</font>:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#DCDCAA">print</font>(<font color="#CE9178">"Привет, мир!"</font>)
</div>

Сохрани и запусти программу командой:
<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">python</font> <font color="#CE9178">hello.py</font>
</div>

Результат:
<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#CE9178">Привет, мир!</font>
</div>
                """.trimIndent(),
                    pageIndex = 2
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Переменные</b>

Переменная хранит данные:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">name</font> = <font color="#CE9178">"Анна"</font><br>
<font color="#9CDCFE">age</font> = <font color="#B5CEA8">25</font><br>
<font color="#9CDCFE">is_student</font> = <font color="#569CD6">True</font>
</div>

Типы данных:
<font color="#CE9178">• str</font> - текст (строки)
<font color="#CE9178">• int</font> - целые числа  
<font color="#CE9178">• float</font> - дробные числа
<font color="#CE9178">• bool</font> - True/False
                """.trimIndent(),
                    pageIndex = 3
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Ввод данных</b>

Программа может общаться с пользователем:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">name</font> = <font color="#DCDCAA">input</font>(<font color="#CE9178">"Как тебя зовут? "</font>)<br>
<font color="#DCDCAA">print</font>(<font color="#CE9178">"Привет,"</font>, <font color="#9CDCFE">name</font>)
</div>

Запуск программы:
<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#CE9178">Как тебя зовут?</font> <font color="#B5CEA8">Мария</font><br>
<font color="#CE9178">Привет, Мария</font>
</div>
                """.trimIndent(),
                    pageIndex = 4
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Арифметические операции</b>

Python умеет выполнять математические операции:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">a</font> = <font color="#B5CEA8">10</font><br>
<font color="#9CDCFE">b</font> = <font color="#B5CEA8">3</font><br><br>
<font color="#DCDCAA">print</font>(<font color="#9CDCFE">a</font> + <font color="#9CDCFE">b</font>)  <font color="#6A9955"># 13</font><br>
<font color="#DCDCAA">print</font>(<font color="#9CDCFE">a</font> - <font color="#9CDCFE">b</font>)  <font color="#6A9955"># 7</font><br>
<font color="#DCDCAA">print</font>(<font color="#9CDCFE">a</font> * <font color="#9CDCFE">b</font>)  <font color="#6A9955"># 30</font><br>
<font color="#DCDCAA">print</font>(<font color="#9CDCFE">a</font> / <font color="#9CDCFE">b</font>)  <font color="#6A9955"># 3.33...</font>
</div>
                """.trimIndent(),
                    pageIndex = 5
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Строки (Strings)</b>

Строки можно создавать разными способами:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">text1</font> = <font color="#CE9178">"Привет"</font><br>
<font color="#9CDCFE">text2</font> = <font color="#CE9178">'Мир'</font><br>
</div>

Объединение строк:
<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">full</font> = <font color="#9CDCFE">text1</font> + <font color="#CE9178">" "</font> + <font color="#9CDCFE">text2</font><br>
<font color="#DCDCAA">print</font>(<font color="#9CDCFE">full</font>)  <font color="#6A9955"># Привет Мир</font>
</div>
                """.trimIndent(),
                    pageIndex = 6
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Комментарии</b>

Комментарии помогают понимать код:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#6A9955"># Это однострочный комментарий</font><br>
<font color="#9CDCFE">x</font> = <font color="#B5CEA8">10</font>  <font color="#6A9955"># Комментарий после кода</font><br><br>
<font color="#6A9955">'''<br>
Это многострочный<br>
комментарий<br>
'''</font>
</div>

Комментарии игнорируются Python при выполнении.
                """.trimIndent(),
                    pageIndex = 7
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Условные операторы (if/else)</b>

Программа может принимать решения:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">age</font> = <font color="#B5CEA8">18</font><br><br>
<font color="#C586C0">if</font> <font color="#9CDCFE">age</font> >= <font color="#B5CEA8">18</font>:<br>
&nbsp;&nbsp;&nbsp;&nbsp;<font color="#DCDCAA">print</font>(<font color="#CE9178">"Ты совершеннолетний"</font>)<br>
<font color="#C586C0">else</font>:<br>
&nbsp;&nbsp;&nbsp;&nbsp;<font color="#DCDCAA">print</font>(<font color="#CE9178">"Ты несовершеннолетний"</font>)
</div>
                """.trimIndent(),
                    pageIndex = 8
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Циклы (for и while)</b>

Циклы повторяют код несколько раз:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#C586C0">for</font> <font color="#9CDCFE">i</font> <font color="#C586C0">in</font> <font color="#DCDCAA">range</font>(<font color="#B5CEA8">5</font>):<br>
&nbsp;&nbsp;&nbsp;&nbsp;<font color="#DCDCAA">print</font>(<font color="#9CDCFE">i</font>)<br><br>
<font color="#6A9955"># Выведет: 0, 1, 2, 3, 4</font>
</div>

Цикл while:
<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">count</font> = <font color="#B5CEA8">0</font><br>
<font color="#C586C0">while</font> <font color="#9CDCFE">count</font> < <font color="#B5CEA8">3</font>:<br>
&nbsp;&nbsp;&nbsp;&nbsp;<font color="#DCDCAA">print</font>(<font color="#CE9178">"Привет"</font>)<br>
&nbsp;&nbsp;&nbsp;&nbsp;<font color="#9CDCFE">count</font> += <font color="#B5CEA8">1</font>
</div>
                """.trimIndent(),
                    pageIndex = 9
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Списки (Lists)</b>

Список хранит несколько значений:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#9CDCFE">fruits</font> = [<font color="#CE9178">"яблоко"</font>, <font color="#CE9178">"банан"</font>, <font color="#CE9178">"апельсин"</font>]<br>
<font color="#DCDCAA">print</font>(<font color="#9CDCFE">fruits</font>[<font color="#B5CEA8">0</font>])  <font color="#6A9955"># яблоко</font><br>
<font color="#9CDCFE">fruits</font>.<font color="#DCDCAA">append</font>(<font color="#CE9178">"груша"</font>)  <font color="#6A9955"># Добавить элемент</font>
</div>
                """.trimIndent(),
                    pageIndex = 10
                ),
                PageEntity(
                    topicId = topic.id,
                    content = """
<b>Функции</b>

Функция — это блок кода, который можно использовать многократно:

<div style="background-color:#1E1E1E; padding:15px; border-radius:8px; margin:10px 0;">
<font color="#C586C0">def</font> <font color="#DCDCAA">greet</font>(<font color="#9CDCFE">name</font>):<br>
&nbsp;&nbsp;&nbsp;&nbsp;<font color="#C586C0">return</font> <font color="#CE9178">"Привет, "</font> + <font color="#9CDCFE">name</font><br><br>
<font color="#9CDCFE">message</font> = <font color="#DCDCAA">greet</font>(<font color="#CE9178">"Анна"</font>)<br>
<font color="#DCDCAA">print</font>(<font color="#9CDCFE">message</font>)  <font color="#6A9955"># Привет, Анна</font>
</div>
                """.trimIndent(),
                    pageIndex = 11
                )
            )

            pageDao.insertAll(pages)

            // Тест в начале темы (для проверки базовых знаний)
            val introQuestions = listOf(
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Python — это язык программирования?",
                    questionType = "true_false",
                    orderIndex = -1  // Отрицательный индекс для теста в начале
                ),
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Какая команда используется для вывода текста?",
                    questionType = "multiple_choice",
                    orderIndex = -2
                )
            )
            questionDao.insertAll(introQuestions)
            val savedIntroQuestions = questionDao.getQuestionsByTopic(topic.id).filter { it.orderIndex < 0 }
            val introAnswers = mutableListOf<AnswerEntity>()
            savedIntroQuestions.forEach { question ->
                when (question.questionText) {
                    "Python — это язык программирования?" -> {
                        introAnswers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "Да", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "Нет", isCorrect = false, orderIndex = 1)
                        ))
                    }
                    "Какая команда используется для вывода текста?" -> {
                        introAnswers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "print()", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "echo()", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "output()", isCorrect = false, orderIndex = 2)
                        ))
                    }
                }
            }
            answerDao.insertAll(introAnswers)

            // Тест в конце темы
            val questions = listOf(
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Какой командой выводят текст в Python?",
                    questionType = "multiple_choice",
                    orderIndex = 0
                ),
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Как создать переменную для хранения имени?",
                    questionType = "multiple_choice",
                    orderIndex = 1
                ),
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Команда input() используется для ввода данных?",
                    questionType = "true_false",
                    orderIndex = 2
                ),
                QuestionEntity(
                    topicId = topic.id,
                    questionText = "Что выведет код: print(2 + 3)?",
                    questionType = "multiple_choice",
                    orderIndex = 3
                )
            )

            questionDao.insertAll(questions)
            val savedQuestions = questionDao.getQuestionsByTopic(topic.id)

            val answers = mutableListOf<AnswerEntity>()
            savedQuestions.forEach { question ->
                when (question.questionText) {
                    "Какой командой выводят текст в Python?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "print()", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "echo()", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "output()", isCorrect = false, orderIndex = 2),
                            AnswerEntity(questionId = question.id, answerText = "show()", isCorrect = false, orderIndex = 3)
                        ))
                    }
                    "Как создать переменную для хранения имени?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "name = \"Анна\"", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "var name = \"Анна\"", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "string name = \"Анна\"", isCorrect = false, orderIndex = 2),
                            AnswerEntity(questionId = question.id, answerText = "name := \"Анна\"", isCorrect = false, orderIndex = 3)
                        ))
                    }
                    "Команда input() используется для ввода данных?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "Да", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "Нет", isCorrect = false, orderIndex = 1)
                        ))
                    }
                    "Что выведет код: print(2 + 3)?" -> {
                        answers.addAll(listOf(
                            AnswerEntity(questionId = question.id, answerText = "5", isCorrect = true, orderIndex = 0),
                            AnswerEntity(questionId = question.id, answerText = "23", isCorrect = false, orderIndex = 1),
                            AnswerEntity(questionId = question.id, answerText = "Ошибку", isCorrect = false, orderIndex = 2),
                            AnswerEntity(questionId = question.id, answerText = "2+3", isCorrect = false, orderIndex = 3)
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
    }}


