package com.lsmx.day.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.lsmx.day.data.local.entity.MainEvent
import com.lsmx.day.data.local.entity.SubEvent
import com.lsmx.day.data.local.relation.MainEventWithSubs
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    // ============ 查询 ============

    /**
     * 获取所有主事件及其子事件，置顶事件优先，其次按创建时间倒序
     */
    @Transaction
    @Query("SELECT * FROM main_events ORDER BY isPinned DESC, createdAt DESC")
    fun getAllEventsWithSubs(): Flow<List<MainEventWithSubs>>

    /**
     * 根据 ID 获取单个主事件及其子事件
     */
    @Transaction
    @Query("SELECT * FROM main_events WHERE id = :eventId")
    fun getEventById(eventId: Long): Flow<MainEventWithSubs?>

    /**
     * 获取所有需要提醒的事件（主事件 + 子事件的时间戳）
     */
    @Query("SELECT * FROM main_events")
    suspend fun getAllMainEvents(): List<MainEvent>

    @Query("SELECT * FROM sub_events")
    suspend fun getAllSubEvents(): List<SubEvent>

    // ============ 主事件操作 ============

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMainEvent(event: MainEvent): Long

    @Update
    suspend fun updateMainEvent(event: MainEvent)

    @Delete
    suspend fun deleteMainEvent(event: MainEvent)

    @Query("DELETE FROM main_events WHERE id = :eventId")
    suspend fun deleteMainEventById(eventId: Long)

    @Query("UPDATE main_events SET isPinned = :pinned WHERE id = :eventId")
    suspend fun updatePinStatus(eventId: Long, pinned: Boolean)

    // ============ 子事件操作 ============

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubEvents(subEvents: List<SubEvent>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubEvent(subEvent: SubEvent): Long

    @Update
    suspend fun updateSubEvent(subEvent: SubEvent)

    @Query("DELETE FROM sub_events WHERE id = :subId")
    suspend fun deleteSubEventById(subId: Long)

    @Query("DELETE FROM sub_events WHERE mainEventId = :mainEventId")
    suspend fun deleteSubEventsByMainId(mainEventId: Long)

    @Query("SELECT * FROM sub_events WHERE mainEventId = :mainEventId ORDER BY sortOrder")
    suspend fun getSubEventsByMainId(mainEventId: Long): List<SubEvent>

    // ============ 事务操作 ============

    /**
     * 在单个事务中更新主事件并同步子事件（先删后插策略）
     */
    @Transaction
    suspend fun updateEventWithSubsTransaction(
        mainEvent: MainEvent,
        newSubEvents: List<SubEvent>
    ) {
        updateMainEvent(mainEvent)
        deleteSubEventsByMainId(mainEvent.id)
        if (newSubEvents.isNotEmpty()) {
            insertSubEvents(newSubEvents)
        }
    }

    /**
     * 在单个事务中新建主事件并插入子事件
     */
    @Transaction
    suspend fun insertEventWithSubsTransaction(
        mainEvent: MainEvent,
        subEvents: List<SubEvent>
    ): Long {
        val eventId = insertMainEvent(mainEvent)
        if (subEvents.isNotEmpty()) {
            val subsWithParentId = subEvents.mapIndexed { index, sub ->
                sub.copy(mainEventId = eventId, sortOrder = index)
            }
            insertSubEvents(subsWithParentId)
        }
        return eventId
    }
}
