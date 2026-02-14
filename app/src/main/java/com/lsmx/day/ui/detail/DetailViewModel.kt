package com.lsmx.day.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lsmx.day.data.local.AppDatabase
import com.lsmx.day.data.local.relation.MainEventWithSubs
import com.lsmx.day.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 详情页 ViewModel，按 ID 直接加载单个事件
 */
class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EventRepository

    init {
        val dao = AppDatabase.getInstance(application).eventDao()
        repository = EventRepository(dao)
    }

    private val _event = MutableStateFlow<MainEventWithSubs?>(null)
    val event: StateFlow<MainEventWithSubs?> = _event.asStateFlow()

    /** 数据是否已从数据库加载完成 */
    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    fun loadEvent(eventId: Long) {
        viewModelScope.launch {
            repository.getEventById(eventId).collect { data ->
                _event.value = data
                _loaded.value = true
            }
        }
    }
}
