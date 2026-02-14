package com.lsmx.day.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 主事件实体
 */
@Entity(tableName = "main_events")
data class MainEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val targetTimestamp: Long,
    val description: String = "",
    val backgroundUri: String? = null,
    val color: Int = DEFAULT_COLOR,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        /** 默认卡片背景色（浅灰，接近 Material Surface） */
        val DEFAULT_COLOR: Int = 0xFFF5F5F5.toInt()
    }
}
