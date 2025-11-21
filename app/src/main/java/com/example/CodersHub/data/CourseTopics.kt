package com.example.CodersHub.data

data class CourseTopic(
    val id: String,
    val title: String,
    val description: String,
    val fullContent: String = description,
    val pages: List<String> = emptyList()
)

object CourseTopics {

    private val topicsByCourse: Map<String, List<CourseTopic>> = mapOf(
        "Python с нуля" to listOf(
            CourseTopic(
                id = "py_intro",
                title = "Введение в Python",
                description = "Узнай, как установить интерпретатор и выполнить свою первую программу.",
                pages = listOf(
                    """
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

Он отлично подходит для новичков — многие начинают именно с Python.
                    """.trimIndent(),
                    """
Давай посмотрим, как выглядит самый простой код:

print("Привет, мир!")

Это команда print() — она выводит текст на экран.

Попробуй написать эту строку в редакторе и запусти программу. Ты увидишь в консоли: Привет, мир!

Это твоя первая программа на Python! 🎉
                    """.trimIndent(),
                    """
Чтобы начать писать код на Python, тебе нужно:

1. Установить Python
   Скачай с сайта python.org и установи на свой компьютер.

2. Выбрать редактор кода
   Можно использовать:
   • IDLE (встроенный редактор Python)
   • VS Code (бесплатный и популярный)
   • PyCharm (профессиональный редактор)

3. Создать файл
   Создай файл с расширением .py, например: hello.py

4. Написать код
   Открой файл в редакторе и начни писать код!
                    """.trimIndent(),
                    """
Вот несколько простых примеров, которые ты можешь попробовать:

Пример 1: Вывод текста
print("Я изучаю Python!")
print("Это очень интересно!")

Пример 2: Вывод чисел
print(5)
print(10 + 20)

Пример 3: Несколько строк
print("Первая строка")
print("Вторая строка")
print("Третья строка")

Попробуй запустить эти примеры и посмотри, что получится!
                    """.trimIndent(),
                    """
Отлично! Ты уже знаешь основы:

✓ Что такое Python
✓ Как выводить текст с помощью print()
✓ Как создать и запустить программу

В следующих уроках ты узнаешь:
• Как работать с переменными
• Как использовать числа и строки
• Как делать вычисления
• Как управлять программой с помощью условий

Продолжай изучать Python — впереди много интересного! 🚀
                    """.trimIndent()
                )
            ),
            CourseTopic(
                id = "py_variables",
                title = "Переменные и типы",
                description = "Разберись с базовыми типами данных и операциями над ними."
            ),
            CourseTopic(
                id = "py_conditions",
                title = "Условия и циклы",
                description = "Научись управлять логикой программы с помощью if и циклов."
            )
        ),
        "HTML" to listOf(
            CourseTopic(
                id = "html_structure",
                title = "Структура документа",
                description = "Познакомься с тегами, head и body, создай первый шаблон."
            ),
            CourseTopic(
                id = "html_text",
                title = "Текст и ссылки",
                description = "Оформи текстовые блоки и добавь ссылки на страницы."
            )
        ),
        "Kotlin с нуля" to listOf(
            CourseTopic(
                id = "kt_basics",
                title = "Основы Kotlin",
                description = "Синтаксис, функции и работа с переменными."
            ),
            CourseTopic(
                id = "kt_android",
                title = "Kotlin для Android",
                description = "Использование Kotlin при создании Android интерфейсов."
            )
        ),
        "Android UI дизайн" to listOf(
            CourseTopic(
                id = "ui_material",
                title = "Material дизайн",
                description = "Разберём принципы Material и базовые компоненты."
            ),
            CourseTopic(
                id = "ui_layouts",
                title = "Сетки и макеты",
                description = "ConstraintLayout, LinearLayout и лучшие практики."
            )
        )
    )

    fun getTopics(courseTitle: String): List<CourseTopic> {
        return topicsByCourse[courseTitle] ?: emptyList()
    }
}


