package com.example.CodersHub.data

import android.content.Context

data class ProfileInsights(
    val completedCourses: Int,
    val learningHours: Int,
    val studyStreakDays: Int,
    val weeklyGoalHours: Int
)

object ProfileInsightsProvider {

    private const val PREFS_NAME = "profile_insights"
    private const val KEY_COURSES = "insights_courses"
    private const val KEY_HOURS = "insights_hours"
    private const val KEY_STREAK = "insights_streak"
    private const val KEY_GOAL = "insights_goal"

    fun getInsights(context: Context): ProfileInsights {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_COURSES)) {
            seedDefaults(context)
        }
        return ProfileInsights(
            completedCourses = prefs.getInt(KEY_COURSES, DEFAULT.completedCourses),
            learningHours = prefs.getInt(KEY_HOURS, DEFAULT.learningHours),
            studyStreakDays = prefs.getInt(KEY_STREAK, DEFAULT.studyStreakDays),
            weeklyGoalHours = prefs.getInt(KEY_GOAL, DEFAULT.weeklyGoalHours)
        )
    }

    private fun seedDefaults(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_COURSES, DEFAULT.completedCourses)
            .putInt(KEY_HOURS, DEFAULT.learningHours)
            .putInt(KEY_STREAK, DEFAULT.studyStreakDays)
            .putInt(KEY_GOAL, DEFAULT.weeklyGoalHours)
            .apply()
    }

    fun updateInsights(context: Context, insights: ProfileInsights) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_COURSES, insights.completedCourses)
            .putInt(KEY_HOURS, insights.learningHours)
            .putInt(KEY_STREAK, insights.studyStreakDays)
            .putInt(KEY_GOAL, insights.weeklyGoalHours)
            .apply()
    }

    fun incrementCompletedCourses(context: Context) {
        val current = getInsights(context)
        updateInsights(
            context,
            current.copy(completedCourses = current.completedCourses + 1)
        )
    }

    private val DEFAULT = ProfileInsights(
        completedCourses = 0,
        learningHours = 0,
        studyStreakDays = 0,
        weeklyGoalHours = 6
    )
}

