package com.lsmx.day.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lsmx.day.data.local.AppDatabase
import com.lsmx.day.data.local.relation.MainEventWithSubs
import com.lsmx.day.data.repository.EventRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 首页 UI 状态
 */
data class HomeUiState(
    val pinnedEvents: List<MainEventWithSubs> = emptyList(),
    val normalEvents: List<MainEventWithSubs> = emptyList()
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EventRepository

    init {
        val dao = AppDatabase.getInstance(application).eventDao()
        repository = EventRepository(dao)
    }

    val uiState: StateFlow<HomeUiState> = repository.getAllEventsWithSubs()
        .map { events ->
            HomeUiState(
                pinnedEvents = events.filter { it.mainEvent.isPinned },
                normalEvents = events.filter { !it.mainEvent.isPinned }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeUiState()
        )

    /**
     * 切换事件的置顶状态（已置顶则取消，未置顶则置顶）
     */
    fun togglePinStatus(event: MainEventWithSubs) {
        viewModelScope.launch {
            repository.togglePin(event.mainEvent.id, !event.mainEvent.isPinned)
        }
    }

    fun deleteEvent(eventId: Long) {
        viewModelScope.launch {
            repository.deleteEventById(eventId)
        }
    }
}
