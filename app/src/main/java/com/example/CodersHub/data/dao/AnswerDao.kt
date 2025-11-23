package com.example.CodersHub.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.CodersHub.data.entities.AnswerEntity

@Dao
interface AnswerDao {

    @Query("SELECT * FROM answers WHERE questionId = :questionId ORDER BY orderIndex")
    suspend fun getAnswersByQuestion(questionId: Long): List<AnswerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(answers: List<AnswerEntity>)

    // ДОБАВИТЬ ЭТОТ МЕТОД
    @Query("DELETE FROM answers WHERE questionId = :questionId")
    suspend fun deleteAnswersByQuestion(questionId: Long)
}