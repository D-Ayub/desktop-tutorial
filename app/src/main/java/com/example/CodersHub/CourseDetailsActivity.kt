package com.example.CodersHub

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.CodersHub.R

class CourseDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course_details)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

        val courseImage = findViewById<ImageView>(R.id.ivCourseImage)
        val courseTitle = findViewById<TextView>(R.id.tvCourseTitle)
        val courseDescription = findViewById<TextView>(R.id.tvCourseDescription)

        val title = intent.getStringExtra("course_title")
        val description = intent.getStringExtra("course_description")
        val imageRes = intent.getIntExtra("course_image", R.drawable.sample_course_image)

        courseTitle.text = title
        courseDescription.text = description
        courseImage.setImageResource(imageRes)
    }
}
