package com.lsmx.day.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 子事件实体，通过外键关联主事件，拥有独立的目标日期
 */
@Entity(
    tableName = "sub_events",
    foreignKeys = [
        ForeignKey(
            entity = MainEvent::class,
            parentColumns = ["id"],
            childColumns = ["mainEventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mainEventId")]
)
data class SubEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mainEventId: Long,
    val title: String,
    val targetTimestamp: Long,
    val sortOrder: Int = 0
)
