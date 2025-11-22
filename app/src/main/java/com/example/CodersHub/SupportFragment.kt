package com.example.CodersHub.chatbot

import ChatMessage
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.CodersHub.R
import com.example.CodersHub.databinding.FragmentSupportBinding

class SupportFragment : Fragment() {

    private lateinit var binding: FragmentSupportBinding
    private val chatMessages = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter

    // Быстрые вопросы
    private val quickQuestions = listOf(
        "Какие курсы есть?",
        "Стоимость обучения",
        "Курс Java",
        "Курс Kotlin",
        "Курс Python",
        "Требования к студентам",
        "Есть ли рассрочка?",
        "Расписание занятий"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSupportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupChat()
        setupQuickQuestions()
        addWelcomeMessage()
    }

    private fun setupChat() {
        chatAdapter = ChatAdapter(chatMessages)
        binding.chatRecyclerView.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
        }

        binding.sendButton.setOnClickListener {
            sendMessage()
        }

        binding.messageInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }
    }

    private fun setupQuickQuestions() {
        val questionsLayout = binding.quickQuestionsLayout

        quickQuestions.forEach { question ->
            val button = createQuickQuestionButton(question)
            questionsLayout.addView(button)
        }
    }

    private fun createQuickQuestionButton(question: String): Button {
        return Button(requireContext()).apply {
            text = question
            setPadding(16.dpToPx(), 8.dpToPx(), 16.dpToPx(), 8.dpToPx())
            setTextColor(ContextCompat.getColor(requireContext(), R.color.gray))
            setBackgroundResource(R.drawable.quick_question_button_bg)

            // Динамические параметры для отступов между кнопками
            val layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = 8.dpToPx()
            }
            this.layoutParams = layoutParams

            setOnClickListener {
                // Автоматически отправляем выбранный вопрос
                binding.messageInput.setText(question)
                sendMessage()
            }
        }
    }

    private fun Int.dpToPx(): Int {
        val density = resources.displayMetrics.density
        return (this * density).toInt()
    }

    private fun addWelcomeMessage() {
        val welcomeMessage = ChatMessage(
            "Привет! Я виртуальный помощник по курсам программирования. " +
                    "Выберите вопрос из меню ниже или задайте свой!",
            isUser = false
        )
        addMessage(welcomeMessage)
    }

    private fun sendMessage() {
        val message = binding.messageInput.text.toString().trim()
        if (message.isNotEmpty()) {
            // Добавляем сообщение пользователя
            val userMessage = ChatMessage(message, isUser = true)
            addMessage(userMessage)

            binding.messageInput.text.clear()

            // Имитируем задержку ответа бота
            Handler(Looper.getMainLooper()).postDelayed({
                val botResponse = ChatMessage(
                    LocalChatBot.getResponse(message),
                    isUser = false
                )
                addMessage(botResponse)
            }, 1000)
        }
    }

    private fun addMessage(message: ChatMessage) {
        chatMessages.add(message)
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        binding.chatRecyclerView.scrollToPosition(chatMessages.size - 1)
    }
}