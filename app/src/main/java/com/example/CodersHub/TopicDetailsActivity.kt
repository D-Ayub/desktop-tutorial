package com.example.CodersHub

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.lifecycle.lifecycleScope
import com.example.CodersHub.data.AppDatabase
import com.example.CodersHub.data.ProfileInsightsProvider
import com.example.CodersHub.data.QuestionWithAnswers
import com.example.CodersHub.data.entities.TopicEntity
import kotlinx.coroutines.launch

class TopicDetailsActivity : AppCompatActivity() {

    private var currentTopicId: Long = 0
    private var currentPageIndex: Int = 0
    private var courseTitle: String = ""
    private var isTestMode: Boolean = false
    private var isResultsMode: Boolean = false
    private var currentQuestionIndex: Int = 0
    private val userAnswers = mutableMapOf<Long, Long>() // questionId -> answerId
    private var testQuestions: List<QuestionWithAnswers> = emptyList()

    private lateinit var tvTopicTitle: TextView
    private lateinit var tvTopicDescription: TextView
    private lateinit var ivPageImage: ImageView
    private lateinit var btnContinue: Button
    private lateinit var btnClose: ImageButton
    private lateinit var testContainer: android.widget.LinearLayout
    private lateinit var resultsContainer: android.widget.LinearLayout
    private lateinit var tvQuestion: TextView
    private lateinit var rgAnswers: RadioGroup
    private lateinit var tvResultsTitle: TextView
    private lateinit var tvResultsScore: TextView

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topic_details)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

        courseTitle = intent.getStringExtra("course_title") ?: ""
        currentTopicId = intent.getLongExtra("topic_id", 0)

        tvTopicTitle = findViewById(R.id.tvTopicTitle)
        tvTopicDescription = findViewById(R.id.tvTopicDescription)
        ivPageImage = findViewById(R.id.ivPageImage)
        btnContinue = findViewById(R.id.btnContinue)
        btnClose = findViewById(R.id.btnClose)
        testContainer = findViewById(R.id.testContainer)
        resultsContainer = findViewById(R.id.resultsContainer)
        tvQuestion = findViewById(R.id.tvQuestion)
        rgAnswers = findViewById(R.id.rgAnswers)
        tvResultsTitle = findViewById(R.id.tvResultsTitle)
        tvResultsScore = findViewById(R.id.tvResultsScore)

        currentPageIndex = 0
        isTestMode = false
        isResultsMode = false

        displayCurrentPage()

        btnContinue.setOnClickListener {
            lifecycleScope.launch {
                when {
                    isResultsMode -> {
                        completeLesson()
                    }
                    isTestMode -> {
                        handleTestAnswer()
                    }
                    isLastPage() -> {
                        startTest()
                    }
                    else -> {
                        currentPageIndex++
                        animatePageTransition()
                    }
                }
            }
        }

        btnClose.setOnClickListener {
            showExitConfirmationDialog()
        }
    }

    private suspend fun loadTopicFromDatabase(): TopicEntity? {
        val db = AppDatabase.getDatabase(this)
        return db.topicDao().getTopicById(currentTopicId)
    }

    private suspend fun loadPagesFromDatabase(): List<com.example.CodersHub.data.entities.PageEntity> {
        val db = AppDatabase.getDatabase(this)
        return db.pageDao().getPagesByTopic(currentTopicId)
    }

    private suspend fun loadQuestionsFromDatabase(): List<com.example.CodersHub.data.QuestionWithAnswers> {
        val db = AppDatabase.getDatabase(this)
        return db.questionDao().getQuestionsWithAnswers(currentTopicId)
    }

    private fun displayCurrentPage() {
        lifecycleScope.launch {
            val topic = loadTopicFromDatabase()
            val pages = loadPagesFromDatabase()

            topic?.let {
                tvTopicTitle.text = it.title

                // Скрываем контейнеры теста и результатов
                testContainer.visibility = View.GONE
                resultsContainer.visibility = View.GONE
                tvTopicDescription.visibility = View.VISIBLE

                if (pages.isNotEmpty() && currentPageIndex < pages.size) {
                    val currentPage = pages[currentPageIndex]
                    // Поддержка HTML с темным фоном для кода
                    tvTopicDescription.text = HtmlCompat.fromHtml(
                        currentPage.content,
                        HtmlCompat.FROM_HTML_MODE_LEGACY
                    )
                    // Отображение картинки, если она есть
                    if (currentPage.imageResId != null && currentPage.imageResId != 0) {
                        ivPageImage.setImageResource(currentPage.imageResId)
                        ivPageImage.visibility = View.VISIBLE
                    } else {
                        ivPageImage.visibility = View.GONE
                    }
                } else {
                    tvTopicDescription.text = it.description
                    ivPageImage.visibility = View.GONE
                }
            }

            updateContinueButton(pages)
        }
    }

    private fun updateContinueButton(pages: List<com.example.CodersHub.data.entities.PageEntity>) {
        when {
            isResultsMode -> btnContinue.text = "Завершить урок"
            isTestMode -> {
                val hasMoreQuestions = currentQuestionIndex < testQuestions.size - 1
                btnContinue.text = if (hasMoreQuestions) "Далее" else "Завершить тест"
            }
            else -> {
                val hasMorePages = pages.isNotEmpty() && currentPageIndex < pages.size - 1
                btnContinue.text = if (hasMorePages) "Продолжить" else "Пройти тест"
            }
        }
    }

    private suspend fun isLastPage(): Boolean {
        val pages = loadPagesFromDatabase()
        return pages.isEmpty() || currentPageIndex >= pages.size - 1
    }

    private fun animatePageTransition() {
        val fadeOut = AnimationUtils.loadAnimation(this, android.R.anim.fade_out)

        tvTopicTitle.startAnimation(fadeOut)
        tvTopicDescription.startAnimation(fadeOut)

        fadeOut.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation?) {}
            override fun onAnimationRepeat(animation: android.view.animation.Animation?) {}

            override fun onAnimationEnd(animation: android.view.animation.Animation?) {
                displayCurrentPage()
                findViewById<android.widget.ScrollView>(R.id.scrollView)?.scrollTo(0, 0)

                val fadeIn = AnimationUtils.loadAnimation(this@TopicDetailsActivity, android.R.anim.fade_in)
                tvTopicTitle.startAnimation(fadeIn)
                tvTopicDescription.startAnimation(fadeIn)
            }
        })
    }

    private fun startTest() {
        lifecycleScope.launch {
            // Получаем только вопросы для финального теста (orderIndex >= 0)
            val allQuestions = loadQuestionsFromDatabase()
            testQuestions = allQuestions.filter { it.question.orderIndex >= 0 }

            if (testQuestions.isNotEmpty()) {
                isTestMode = true
                isResultsMode = false
                currentQuestionIndex = 0
                userAnswers.clear()
                
                // Анимация перехода к тесту
                animateToTest()
            } else {
                completeLesson()
            }
        }
    }

    private fun animateToTest() {
        val fadeOut = AnimationUtils.loadAnimation(this, android.R.anim.fade_out)
        tvTopicTitle.startAnimation(fadeOut)
        tvTopicDescription.startAnimation(fadeOut)

        fadeOut.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation?) {}
            override fun onAnimationRepeat(animation: android.view.animation.Animation?) {}

            override fun onAnimationEnd(animation: android.view.animation.Animation?) {
                displayTestQuestion()
                findViewById<android.widget.ScrollView>(R.id.scrollView)?.scrollTo(0, 0)

                val fadeIn = AnimationUtils.loadAnimation(this@TopicDetailsActivity, android.R.anim.fade_in)
                tvTopicTitle.startAnimation(fadeIn)
                testContainer.startAnimation(fadeIn)
            }
        })
    }

    private fun displayTestQuestion() {
        lifecycleScope.launch {
            if (currentQuestionIndex >= testQuestions.size) {
                showTestResults()
                return@launch
            }

            val topic = loadTopicFromDatabase()
            topic?.let {
                tvTopicTitle.text = it.title
            }

            // Скрываем обычный контент и показываем тест
            tvTopicDescription.visibility = View.GONE
            ivPageImage.visibility = View.GONE
            testContainer.visibility = View.VISIBLE
            resultsContainer.visibility = View.GONE

            val questionWithAnswers = testQuestions[currentQuestionIndex]
            val question = questionWithAnswers.question
            val answers = questionWithAnswers.answers.sortedBy { it.orderIndex }

            tvQuestion.text = question.questionText
            rgAnswers.removeAllViews()

            answers.forEach { answer ->
                val radioButton = RadioButton(this@TopicDetailsActivity)
                radioButton.id = View.generateViewId()
                radioButton.text = answer.answerText
                radioButton.tag = answer.id
                radioButton.textSize = 16f
                radioButton.setTextColor(android.graphics.Color.parseColor("#444444"))
                radioButton.setPadding(16, 16, 16, 16)
                rgAnswers.addView(radioButton)
            }

            // Восстанавливаем выбранный ответ, если он был
            val questionId = question.id
            val savedAnswerId = userAnswers[questionId]
            if (savedAnswerId != null) {
                for (i in 0 until rgAnswers.childCount) {
                    val radioButton = rgAnswers.getChildAt(i) as RadioButton
                    if (radioButton.tag == savedAnswerId) {
                        radioButton.isChecked = true
                        break
                    }
                }
            }

            updateContinueButton(emptyList())
            findViewById<android.widget.ScrollView>(R.id.scrollView)?.scrollTo(0, 0)
        }
    }

    private fun handleTestAnswer() {
        val selectedRadioId = rgAnswers.checkedRadioButtonId
        val questionWithAnswers = testQuestions[currentQuestionIndex]
        val question = questionWithAnswers.question

        if (selectedRadioId != -1) {
            val selectedRadio = rgAnswers.findViewById<RadioButton>(selectedRadioId)
            val answerId = selectedRadio?.tag as? Long
            if (answerId != null) {
                userAnswers[question.id] = answerId
            }
        } else {
            // Если ответ не выбран, используем первый ответ (по умолчанию)
            val answers = questionWithAnswers.answers.sortedBy { it.orderIndex }
            if (answers.isNotEmpty()) {
                userAnswers[question.id] = answers[0].id
            }
        }

        currentQuestionIndex++
        if (currentQuestionIndex >= testQuestions.size) {
            showTestResults()
        } else {
            displayTestQuestion()
        }
    }

    private fun showTestResults() {
        var correctCount = 0
        val totalCount = testQuestions.size

        testQuestions.forEach { questionWithAnswers ->
            val question = questionWithAnswers.question
            val userAnswerId = userAnswers[question.id]
            val correctAnswer = questionWithAnswers.answers.find { it.isCorrect }

            if (userAnswerId == correctAnswer?.id) {
                correctCount++
            }
        }

        val score = if (totalCount > 0) (correctCount * 100) / totalCount else 0
        val resultsText = "Правильных ответов: $correctCount из $totalCount\nРезультат: $score%"

        // Анимация перехода к результатам
        val fadeOut = AnimationUtils.loadAnimation(this, android.R.anim.fade_out)
        tvTopicTitle.startAnimation(fadeOut)
        testContainer.startAnimation(fadeOut)

        fadeOut.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation?) {}
            override fun onAnimationRepeat(animation: android.view.animation.Animation?) {}

            override fun onAnimationEnd(animation: android.view.animation.Animation?) {
                // Скрываем тест и показываем результаты
                testContainer.visibility = View.GONE
                tvTopicDescription.visibility = View.GONE
                ivPageImage.visibility = View.GONE
                resultsContainer.visibility = View.VISIBLE

                tvResultsTitle.text = "Результат тестирования"
                tvResultsScore.text = resultsText

                isTestMode = false
                isResultsMode = true
                updateContinueButton(emptyList())
                findViewById<android.widget.ScrollView>(R.id.scrollView)?.scrollTo(0, 0)

                val fadeIn = AnimationUtils.loadAnimation(this@TopicDetailsActivity, android.R.anim.fade_in)
                tvTopicTitle.startAnimation(fadeIn)
                resultsContainer.startAnimation(fadeIn)
            }
        })
    }


    private fun completeLesson() {
        // Помечаем тему как завершенную
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@TopicDetailsActivity)
            db.topicDao().markTopicCompleted(currentTopicId, true)
        }

        ProfileInsightsProvider.incrementCompletedCourses(this)

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("select_learn_tab", true)
        }
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun showExitConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Подтверждение выхода")
            .setMessage("Вы уверены, что хотите выйти из урока?")
            .setPositiveButton("Выйти") { _, _ ->
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
            .setNegativeButton("Отмена", null)
            .setCancelable(true)
            .show()
    }

    override fun onBackPressed() {
        showExitConfirmationDialog()
    }

    companion object {
        fun createIntent(context: android.content.Context, topicId: Long, courseTitle: String): android.content.Intent {
            return android.content.Intent(context, TopicDetailsActivity::class.java).apply {
                putExtra("course_title", courseTitle)
                putExtra("topic_id", topicId)
            }
        }
    }
}