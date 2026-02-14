package com.lsmx.day.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.lsmx.day.data.local.entity.MainEvent
import com.lsmx.day.data.local.entity.SubEvent

/**
 * 主事件及其所有子事件的聚合关系类
 */
data class MainEventWithSubs(
    @Embedded
    val mainEvent: MainEvent,

    @Relation(
        parentColumn = "id",
        entityColumn = "mainEventId"
    )
    val subEvents: List<SubEvent>
)
