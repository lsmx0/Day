package com.lsmx.day.data.repository

import com.lsmx.day.data.local.EventDao
import com.lsmx.day.data.local.entity.MainEvent
import com.lsmx.day.data.local.entity.SubEvent
import com.lsmx.day.data.local.relation.MainEventWithSubs
import kotlinx.coroutines.flow.Flow

/**
 * 事件数据仓库，封装 DAO 调用
 */
class EventRepository(private val dao: EventDao) {

    fun getAllEventsWithSubs(): Flow<List<MainEventWithSubs>> =
        dao.getAllEventsWithSubs()

    fun getEventById(eventId: Long): Flow<MainEventWithSubs?> =
        dao.getEventById(eventId)

    /**
     * 新建主事件及其子事件（@Transaction 事务操作）
     * @return 主事件 ID
     */
    suspend fun saveEventWithSubs(
        mainEvent: MainEvent,
        subEvents: List<SubEvent>
    ): Long {
        return dao.insertEventWithSubsTransaction(mainEvent, subEvents)
    }

    /**
     * 更新主事件及其子事件（@Transaction 事务操作：先删旧子事件，再插入新的）
     */
    suspend fun updateEventWithSubs(
        mainEvent: MainEvent,
        subEvents: List<SubEvent>
    ) {
        val subsWithParentId = subEvents.mapIndexed { index, sub ->
            sub.copy(mainEventId = mainEvent.id, sortOrder = index)
        }
        dao.updateEventWithSubsTransaction(mainEvent, subsWithParentId)
    }

    suspend fun deleteEventById(eventId: Long) {
        dao.deleteMainEventById(eventId)
    }

    suspend fun togglePin(eventId: Long, isPinned: Boolean) {
        dao.updatePinStatus(eventId, isPinned)
    }

    suspend fun getAllMainEvents(): List<MainEvent> = dao.getAllMainEvents()

    suspend fun getAllSubEvents(): List<SubEvent> = dao.getAllSubEvents()
}
