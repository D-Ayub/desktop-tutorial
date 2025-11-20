package com.example.CodersHub

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.CodersHub.data.CourseTopic
import com.example.CodersHub.data.CourseTopics
import com.google.android.material.button.MaterialButton

class TopicDetailsActivity : AppCompatActivity() {

    private var currentTopicIndex: Int = 0
    private var currentPageIndex: Int = 0
    private var courseTitle: String = ""
    private lateinit var topics: List<CourseTopic>
    private lateinit var currentTopic: CourseTopic

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topic_details)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

        courseTitle = intent.getStringExtra("course_title") ?: ""
        currentTopicIndex = intent.getIntExtra("topic_index", 0)
        topics = CourseTopics.getTopics(courseTitle)

        if (topics.isEmpty() || currentTopicIndex >= topics.size) {
            finish()
            return
        }

        currentTopic = topics[currentTopicIndex]
        currentPageIndex = 0

        val tvTopicTitle = findViewById<TextView>(R.id.tvTopicTitle)
        val tvTopicDescription = findViewById<TextView>(R.id.tvTopicDescription)
        val btnContinue = findViewById<Button>(R.id.btnContinue)
        val btnClose = findViewById<MaterialButton>(R.id.btnClose)

        displayPage(tvTopicTitle, tvTopicDescription, btnContinue)

        btnContinue.setOnClickListener {
            val isLastPageOfCurrentTopic = currentTopic.pages.isNotEmpty() &&
                    currentPageIndex >= currentTopic.pages.size - 1

            val isTopicWithoutPages = currentTopic.pages.isEmpty()

            if (isLastPageOfCurrentTopic || isTopicWithoutPages) {
                finishLesson()
            } else {
                if (currentTopic.pages.isNotEmpty()) {
                    if (currentPageIndex < currentTopic.pages.size - 1) {
                        currentPageIndex++
                        animatePageTransition(tvTopicTitle, tvTopicDescription, btnContinue)
                    }
                }
            }
        }

        btnClose.setOnClickListener {
            showExitConfirmationDialog()
        }
    }

    private fun displayPage(
        tvTopicTitle: TextView,
        tvTopicDescription: TextView,
        btnContinue: Button
    ) {
        tvTopicTitle.text = currentTopic.title

        if (currentTopic.pages.isNotEmpty() && currentPageIndex < currentTopic.pages.size) {
            tvTopicDescription.text = currentTopic.pages[currentPageIndex]
        } else {
            tvTopicDescription.text = if (currentTopic.fullContent.isNotEmpty() && currentTopic.fullContent != currentTopic.description) {
                currentTopic.fullContent
            } else {
                currentTopic.description
            }
        }

        val hasMorePages = currentTopic.pages.isNotEmpty() && currentPageIndex < currentTopic.pages.size - 1

        when {
            hasMorePages -> btnContinue.text = "Продолжить"
            else -> btnContinue.text = "Завершить урок" // Показываем "Завершить урок" на последней странице
        }
    }

    private fun animatePageTransition(
        tvTopicTitle: TextView,
        tvTopicDescription: TextView,
        btnContinue: Button
    ) {
        val fadeOut = AnimationUtils.loadAnimation(this, android.R.anim.fade_out)

        tvTopicTitle.startAnimation(fadeOut)
        tvTopicDescription.startAnimation(fadeOut)

        fadeOut.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation?) {}

            override fun onAnimationEnd(animation: android.view.animation.Animation?) {
                displayPage(tvTopicTitle, tvTopicDescription, btnContinue)

                findViewById<android.widget.ScrollView>(R.id.scrollView)?.post {
                    findViewById<android.widget.ScrollView>(R.id.scrollView)?.scrollTo(0, 0)
                }

                val fadeIn = AnimationUtils.loadAnimation(this@TopicDetailsActivity, android.R.anim.fade_in)

                tvTopicTitle.startAnimation(fadeIn)
                tvTopicDescription.startAnimation(fadeIn)
            }

            override fun onAnimationRepeat(animation: android.view.animation.Animation?) {}
        })
    }

    private fun finishLesson() {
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
            .setTitle("Подтверждение")
            .setMessage("Вы уверены что хотите завершить урок?")
            .setPositiveButton("Подтвердить") { _, _ ->
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
            .setNegativeButton("Отменить", null)
            .show()
    }

    companion object {
        fun createIntent(context: android.content.Context, topic: CourseTopic, courseTitle: String, topicIndex: Int): android.content.Intent {
            return android.content.Intent(context, TopicDetailsActivity::class.java).apply {
                putExtra("course_title", courseTitle)
                putExtra("topic_index", topicIndex)
            }
        }
    }
}