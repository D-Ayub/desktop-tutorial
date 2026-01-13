package com.example.CodersHub.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.CodersHub.data.entities.PageEntity

@Dao
interface PageDao {

    @Query("SELECT * FROM pages WHERE topicId = :topicId ORDER BY pageIndex")
    suspend fun getPagesByTopic(topicId: Long): List<PageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pages: List<PageEntity>)

    // ДОБАВИТЬ ЭТОТ МЕТОД
    @Query("DELETE FROM pages WHERE topicId = :topicId")
    suspend fun deletePagesByTopic(topicId: Long)
}