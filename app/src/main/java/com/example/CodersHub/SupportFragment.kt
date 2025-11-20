package com.example.CodersHub.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.CodersHub.R

// SupportFragment.kt
class SupportFragment : Fragment() {

    private lateinit var webView: WebView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_support, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        webView = view.findViewById(R.id.webView)
        setupWebView()
    }

    private fun setupWebView() {
        // Включение JavaScript
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true

        // Настройки для лучшего отображения
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.builtInZoomControls = false

        // Ваша ссылка из Dialogflow Web Demo
        val dialogflowUrl = "https://bot.dialogflow.com/59975d99-9cad-4d05-9018-67298f6d1188"

        // Загрузка чат-бота
        webView.loadUrl(dialogflowUrl)

        // Обработка ошибок и перенаправлений
        webView.webViewClient = object : WebViewClient() {
            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                // Показать сообщение об ошибке только для главного фрейма
                if (request?.isForMainFrame == true) {
                    showErrorState()
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                // Страница загружена
                hideLoading()
            }
        }

        // Включение масштабирования (опционально)
        webView.settings.setSupportZoom(true)
    }

    private fun showErrorState() {
        // Можно показать кастомное сообщение об ошибке
        Toast.makeText(requireContext(),
            "Ошибка загрузки чата. Проверьте интернет-соединение",
            Toast.LENGTH_LONG).show()
    }

    private fun hideLoading() {
        // Скрыть индикатор загрузки если он есть
    }

    // Обработка кнопки "Назад" для навигации в WebView
    fun handleBackPress(): Boolean {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
            return true
        }
        return false
    }

    override fun onDestroyView() {
        // Очистка WebView для избежания утечек памяти
        if (::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroyView()
    }
}