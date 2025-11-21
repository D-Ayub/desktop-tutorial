// LocalChatBot.kt
object LocalChatBot {

    private val responses = mapOf(
        "привет" to "Привет! Чем могу помочь с курсами программирования?",
        "курс" to "У нас есть курсы по Java, Kotlin, Python и другим языкам программирования.",
        "java" to "Курс Java включает основы ООП, коллекции, многопоточность и фреймворки Spring.",
        "kotlin" to "Kotlin - современный язык для Android разработки с нулевой безопасностью.",
        "python" to "Python отлично подходит для Data Science, веб-разработки и автоматизации.",
        "помощь" to "Могу рассказать о курсах, ценах, расписании и требованиях к обучению.",
        "цена" to "Стоимость курсов от 15,000 руб. Есть рассрочка и скидки для студентов.",
        "спасибо" to "Пожалуйста! Обращайтесь если будут вопросы 😊"
    )

    private val defaultResponses = listOf(
        "Извините, не понял вопрос. Можете переформулировать?",
        "Я могу помочь с информацией о курсах программирования.",
        "Попробуйте спросить о конкретном языке или курсе."
    )

    fun getResponse(userMessage: String): String {
        val lowerMessage = userMessage.lowercase()

        return responses.entries.find { entry ->
            lowerMessage.contains(entry.key)
        }?.value ?: defaultResponses.random()
    }
}