package com.example.CodersHub.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val courseId: Int, // Ссылка на курс
    val title: String,
    val description: String,
    val imageResId: Int? = null,
    val isCompleted: Boolean = false,
    val orderIndex: Int = 0 // Порядок тем в курсе
)