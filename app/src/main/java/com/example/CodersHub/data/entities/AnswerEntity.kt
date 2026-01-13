package com.example.CodersHub.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "answers")
data class AnswerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val questionId: Long, // Ссылка на вопрос
    val answerText: String,
    val isCorrect: Boolean,
    val orderIndex: Int = 0
)