package com.example.CodersHub.data

import androidx.room.Embedded
import androidx.room.Relation
import com.example.CodersHub.data.entities.PageEntity
import com.example.CodersHub.data.entities.TopicEntity

data class TopicWithPages(
    @Embedded val topic: TopicEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "topicId"
    )
    val pages: List<PageEntity>
)