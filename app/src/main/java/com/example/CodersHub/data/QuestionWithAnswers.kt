package com.example.CodersHub.data

import androidx.room.Embedded
import androidx.room.Relation
import com.example.CodersHub.data.entities.AnswerEntity
import com.example.CodersHub.data.entities.QuestionEntity

data class QuestionWithAnswers(
    @Embedded val question: QuestionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "questionId"
    )
    val answers: List<AnswerEntity>
)