package com.example.CodersHub

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.CodersHub.data.AppDatabase
import com.example.CodersHub.data.entities.TopicEntity
import kotlinx.coroutines.launch

class TopicDetailsActivity : AppCompatActivity() {

    private var currentTopicId: Long = 0
    private var currentPageIndex: Int = 0
    private var courseTitle: String = ""

    private lateinit var tvTopicTitle: TextView
    private lateinit var tvTopicDescription: TextView
    private lateinit var btnContinue: Button
    private lateinit var btnClose: ImageButton

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topic_details)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

        courseTitle = intent.getStringExtra("course_title") ?: ""
        currentTopicId = intent.getLongExtra("topic_id", 0)

        tvTopicTitle = findViewById(R.id.tvTopicTitle)
        tvTopicDescription = findViewById(R.id.tvTopicDescription)
        btnContinue = findViewById(R.id.btnContinue)
        btnClose = findViewById(R.id.btnClose)

        currentPageIndex = 0

        displayCurrentPage()

        btnContinue.setOnClickListener {
            lifecycleScope.launch {
                if (isLastPage()) {
                    showTestOrComplete()
                } else {
                    currentPageIndex++
                    animatePageTransition()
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

                if (pages.isNotEmpty() && currentPageIndex < pages.size) {
                    val currentPage = pages[currentPageIndex]
                    tvTopicDescription.text = currentPage.content
                } else {
                    tvTopicDescription.text = it.description
                }
            }

            updateContinueButton(pages)
        }
    }

    private fun updateContinueButton(pages: List<com.example.CodersHub.data.entities.PageEntity>) {
        val hasMorePages = pages.isNotEmpty() && currentPageIndex < pages.size - 1

        when {
            hasMorePages -> btnContinue.text = "Продолжить"
            else -> btnContinue.text = "Пройти тест"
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

    private fun showTestOrComplete() {
        lifecycleScope.launch {
            val questions = loadQuestionsFromDatabase()

            if (questions.isNotEmpty()) {
                showTestDialog(questions)
            } else {
                completeLesson()
            }
        }
    }

    private fun showTestDialog(questions: List<com.example.CodersHub.data.QuestionWithAnswers>) {
        // TODO: Реализовать диалог с тестом
        // Пока просто завершаем урок
        completeLesson()
    }

    private fun completeLesson() {
        // Помечаем тему как завершенную
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@TopicDetailsActivity)
            db.topicDao().markTopicCompleted(currentTopicId, true)
        }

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