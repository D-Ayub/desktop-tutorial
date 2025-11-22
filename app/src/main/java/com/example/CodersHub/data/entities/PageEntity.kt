package com.example.CodersHub.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pages")
data class PageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val topicId: Long, // Ссылка на тему
    val content: String,
    val pageIndex: Int, // Порядок страниц в теме
    val imageResId: Int? = null
)