package com.example.CodersHub.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.CodersHub.data.entities.CourseEntity

@Dao
interface CourseDao {

    @Query("SELECT * FROM courses")
    suspend fun getAllCourses(): List<CourseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(course: CourseEntity)

    @Query("SELECT * FROM courses WHERE title = :title LIMIT 1")
    suspend fun getCourseByTitle(title: String): CourseEntity?

    @Query("UPDATE courses SET description = :description, imageResId = :imageResId WHERE title = :title")
    suspend fun updateCourseByTitle(
        title: String,
        description: String,
        imageResId: Int
    )

    @Query("DELETE FROM courses")
    suspend fun deleteAll()

    // ДОБАВИТЬ ЭТОТ МЕТОД
    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun delete(courseId: Int)
}