package com.example.CodersHub.ui

import ChatMessage
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.CodersHub.R
import com.example.CodersHub.chatbot.ChatAdapter
import com.example.CodersHub.databinding.FragmentSupportBinding

// SupportFragment.kt
// SupportFragment.kt
class SupportFragment : Fragment() {

    private lateinit var binding: FragmentSupportBinding
    private val chatMessages = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter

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

    private fun addWelcomeMessage() {
        val welcomeMessage = ChatMessage(
            "Привет! Я виртуальный помощник по курсам программирования. Задайте ваш вопрос!",
            isUser = false
        )
        chatMessages.add(welcomeMessage)
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        binding.chatRecyclerView.scrollToPosition(chatMessages.size - 1)
    }

    private fun sendMessage() {
        val message = binding.messageInput.text.toString().trim()
        if (message.isNotEmpty()) {
            // Добавляем сообщение пользователя
            val userMessage = ChatMessage(message, isUser = true)
            chatMessages.add(userMessage)
            chatAdapter.notifyItemInserted(chatMessages.size - 1)

            binding.messageInput.text.clear()

            // Имитируем задержку ответа бота
            Handler(Looper.getMainLooper()).postDelayed({
                val botResponse = ChatMessage(
                    LocalChatBot.getResponse(message),
                    isUser = false
                )
                chatMessages.add(botResponse)
                chatAdapter.notifyItemInserted(chatMessages.size - 1)
                binding.chatRecyclerView.scrollToPosition(chatMessages.size - 1)
            }, 1000)
        }
    }
}