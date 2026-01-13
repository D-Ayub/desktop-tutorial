package com.example.CodersHub.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.CodersHub.data.QuestionWithAnswers
import com.example.CodersHub.data.entities.QuestionEntity

@Dao
interface QuestionDao {

    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY orderIndex")
    suspend fun getQuestionsByTopic(topicId: Long): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>): List<Long>

    @Transaction
    @Query("SELECT * FROM questions WHERE topicId = :topicId")
    suspend fun getQuestionsWithAnswers(topicId: Long): List<QuestionWithAnswers>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getAllQuestionsCount(): Int

    @Query("DELETE FROM questions")
    fun deleteAll()

    // ДОБАВИТЬ ЭТИ МЕТОДЫ
    @Query("DELETE FROM questions WHERE topicId = :topicId")
    suspend fun deleteQuestionsByTopic(topicId: Long)

    @Query("DELETE FROM questions WHERE id = :questionId")
    suspend fun delete(questionId: Long)
}