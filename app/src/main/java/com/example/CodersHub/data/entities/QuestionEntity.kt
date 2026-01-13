package com.example.CodersHub.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val topicId: Long, // Ссылка на тему
    val questionText: String,
    val questionType: String, // "multiple_choice", "true_false"
    val orderIndex: Int = 0
)