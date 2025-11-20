package com.example.CodersHub.data

import android.content.Context

object UserPreferences {
    private const val PREFS_NAME = "codershub_prefs"
    private const val KEY_SELECTED_COURSE = "selected_course"
    private const val KEY_COURSE_TITLE = "selected_course_title"
    private const val KEY_COURSE_IMAGE = "selected_course_image"

    fun setSelectedCourse(context: Context, title: String, imageResId: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SELECTED_COURSE, true)
            .putString(KEY_COURSE_TITLE, title)
            .putInt(KEY_COURSE_IMAGE, imageResId)
            .apply()
    }

    fun hasSelectedCourse(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SELECTED_COURSE, false)
    }

    fun getSelectedCourseTitle(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_COURSE_TITLE, null)
    }

    fun getSelectedCourseImageRes(context: Context): Int {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_COURSE_IMAGE, 0)
    }
}

