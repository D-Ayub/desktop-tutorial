package com.example.CodersHub.data

import com.example.CodersHub.R
import com.example.CodersHub.data.entities.CourseEntity

object SampleCourses {
    fun defaultList(): List<CourseEntity> = listOf(
        CourseEntity(
            title = "Python с нуля",
            description = "Изучи основы Python и начни писать свои первые программы.",
            imageResId = R.drawable.sample_course_image
        ),
        CourseEntity(
            title = "HTML",
            description = "Основы HTML и CSS для создания интерфейсов.",
            imageResId = R.drawable.ic_html
        ),
        CourseEntity(
            title = "Kotlin с нуля",
            description = "Изучи основы Kotlin и создай своё первое Android приложение.",
            imageResId = R.drawable.iv_kotlin
        ),
        CourseEntity(
            title = "Android UI дизайн",
            description = "Разработка интерфейсов с XML и Material Components.",
            imageResId = R.drawable.iv_ui
        )
    )
}
