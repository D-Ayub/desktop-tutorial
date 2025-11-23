package com.example.CodersHub.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.CodersHub.data.entities.TopicEntity

@Dao
interface TopicDao {

    @Query("SELECT * FROM topics WHERE courseId = :courseId ORDER BY orderIndex")
    suspend fun getTopicsByCourse(courseId: Int): List<TopicEntity>

    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: Long): TopicEntity?

    @Query("SELECT * FROM topics WHERE courseId = :courseId AND title = :title LIMIT 1")
    suspend fun getTopicByTitle(courseId: Int, title: String): TopicEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(topics: List<TopicEntity>): List<Long>

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Query("UPDATE topics SET description = :description, imageResId = :imageResId WHERE courseId = :courseId AND title = :title")
    suspend fun updateTopicByTitle(
        courseId: Int,
        title: String,
        description: String,
        imageResId: Int?
    )

    @Query("UPDATE topics SET isCompleted = :isCompleted WHERE id = :topicId")
    suspend fun markTopicCompleted(topicId: Long, isCompleted: Boolean)

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun getTopicsCount(): Int

    @Query("DELETE FROM topics")
    fun deleteAll()

    // ДОБАВИТЬ ЭТОТ МЕТОД
    @Query("DELETE FROM topics WHERE id = :topicId")
    suspend fun delete(topicId: Long)
}