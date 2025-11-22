package com.example.CodersHub.utils

import android.graphics.Color
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.TypefaceSpan

object CodeFormatter {

    fun formatCode(text: String): SpannableString {
        val spannable = SpannableString(text)

        // Регулярные выражения для разных элементов кода
        val patterns = mapOf(
            // Ключевые слова Python
            Regex("\\b(print|def|class|if|else|for|while|return|import|from|as)\\b") to "#FF6D00", // оранжевый
            // Строки в кавычках
            Regex("\"([^\"]*)\"|'([^']*)'") to "#4CAF50", // зеленый
            // Функции и методы
            Regex("\\b(\\w+)\\s*\\(") to "#2196F3", // синий
            // Числа
            Regex("\\b\\d+\\b") to "#9C27B0", // фиолетовый
            // Комментарии
            Regex("#.*") to "#757575" // серый
        )

        patterns.forEach { (regex, color) ->
            regex.findAll(text).forEach { matchResult ->
                val start = matchResult.range.first
                val end = matchResult.range.last + 1

                spannable.setSpan(
                    ForegroundColorSpan(Color.parseColor(color)),
                    start,
                    end,
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        return spannable
    }

    fun formatCodeWithBackground(text: String): SpannableStringBuilder {
        val builder = SpannableStringBuilder()

        // Разбиваем текст на строки
        val lines = text.split("\n")

        lines.forEachIndexed { index, line ->
            if (line.isNotBlank()) {
                val lineSpannable = SpannableString(line)

                // Фон для всей строки кода
                lineSpannable.setSpan(
                    BackgroundColorSpan(Color.parseColor("#263238")), // темно-синий фон
                    0,
                    line.length,
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                // Моноширинный шрифт
                lineSpannable.setSpan(
                    TypefaceSpan("monospace"),
                    0,
                    line.length,
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                // Цвет текста по умолчанию (белый)
                lineSpannable.setSpan(
                    ForegroundColorSpan(Color.WHITE),
                    0,
                    line.length,
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                // Применяем подсветку синтаксиса
                applySyntaxHighlighting(lineSpannable, line)

                builder.append(lineSpannable)
                if (index < lines.size - 1) {
                    builder.append("\n")
                }
            }
        }

        return builder
    }

    private fun applySyntaxHighlighting(spannable: SpannableString, text: String) {
        // Ключевые слова Python (оранжевый)
        val pythonKeywords = listOf(
            "print", "def", "class", "if", "else", "elif", "for", "while",
            "return", "import", "from", "as", "in", "is", "and", "or", "not",
            "True", "False", "None", "lambda", "with", "try", "except", "finally"
        )

        pythonKeywords.forEach { keyword ->
            val regex = Regex("\\b$keyword\\b")
            regex.findAll(text).forEach { match ->
                spannable.setSpan(
                    ForegroundColorSpan(Color.parseColor("#FF9800")), // оранжевый
                    match.range.first,
                    match.range.last + 1,
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        // Строки (зеленый)
        val stringRegex = Regex("\"([^\"]*)\"|'([^']*)'")
        stringRegex.findAll(text).forEach { match ->
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#4CAF50")), // зеленый
                match.range.first,
                match.range.last + 1,
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        // Числа (фиолетовый)
        val numberRegex = Regex("\\b\\d+\\.?\\d*\\b")
        numberRegex.findAll(text).forEach { match ->
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#9C27B0")), // фиолетовый
                match.range.first,
                match.range.last + 1,
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        // Функции (синий)
        val functionRegex = Regex("\\b(\\w+)\\s*\\(")
        functionRegex.findAll(text).forEach { match ->
            val functionName = match.groupValues[1]
            if (functionName !in pythonKeywords) {
                spannable.setSpan(
                    ForegroundColorSpan(Color.parseColor("#2196F3")), // синий
                    match.range.first,
                    match.range.first + functionName.length,
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        // Комментарии (серый)
        val commentRegex = Regex("#.*")
        commentRegex.findAll(text).forEach { match ->
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#757575")), // серый
                match.range.first,
                match.range.last + 1,
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }

    fun formatInlineCode(text: String): SpannableString {
        val spannable = SpannableString(text)

        // Серый фон для инлайн кода
        spannable.setSpan(
            BackgroundColorSpan(Color.parseColor("#F5F5F5")),
            0,
            text.length,
            SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        // Темный текст
        spannable.setSpan(
            ForegroundColorSpan(Color.parseColor("#212121")),
            0,
            text.length,
            SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        // Моноширинный шрифт
        spannable.setSpan(
            TypefaceSpan("monospace"),
            0,
            text.length,
            SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        // Скругленные углы (через кастомный span)
        spannable.setSpan(
            RoundedBackgroundSpan(Color.parseColor("#F5F5F5"), Color.parseColor("#BDBDBD"), 8f),
            0,
            text.length,
            SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        return spannable
    }
}