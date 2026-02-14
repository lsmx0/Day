package com.lsmx.day.ui.edit

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lsmx.day.data.local.AppDatabase
import com.lsmx.day.data.local.entity.MainEvent
import com.lsmx.day.data.local.entity.SubEvent
import com.lsmx.day.data.repository.EventRepository
import com.lsmx.day.notification.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

/**
 * 子事件编辑行数据
 */
data class SubEventInput(
    val title: String = "",
    val targetTimestamp: Long = System.currentTimeMillis()
)

/**
 * 编辑页 UI 状态
 */
data class EditUiState(
    val title: String = "",
    val targetTimestamp: Long = System.currentTimeMillis(),
    val description: String = "",
    val backgroundUri: String? = null,
    val color: Int = MainEvent.DEFAULT_COLOR,
    val isEditMode: Boolean = false,
    val editEventId: Long = 0,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
)

class EditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EventRepository

    init {
        val dao = AppDatabase.getInstance(application).eventDao()
        repository = EventRepository(dao)
    }

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    /**
     * 子事件列表（可观察的 SnapshotStateList，Compose 直接感知变化）
     */
    val subEventInputs = mutableStateListOf<SubEventInput>()

    /**
     * 加载已有事件数据（编辑模式）
     */
    fun loadEvent(eventId: Long) {
        viewModelScope.launch {
            val eventWithSubs = repository.getEventById(eventId).firstOrNull()
            if (eventWithSubs != null) {
                _uiState.value = EditUiState(
                    title = eventWithSubs.mainEvent.title,
                    targetTimestamp = eventWithSubs.mainEvent.targetTimestamp,
                    description = eventWithSubs.mainEvent.description,
                    backgroundUri = eventWithSubs.mainEvent.backgroundUri,
                    color = eventWithSubs.mainEvent.color,
                    isEditMode = true,
                    editEventId = eventWithSubs.mainEvent.id
                )
                subEventInputs.clear()
                subEventInputs.addAll(
                    eventWithSubs.subEvents
                        .sortedBy { it.sortOrder }
                        .map { SubEventInput(it.title, it.targetTimestamp) }
                )
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateDescription(desc: String) {
        _uiState.value = _uiState.value.copy(description = desc)
    }

    fun updateTargetDate(timestamp: Long) {
        _uiState.value = _uiState.value.copy(targetTimestamp = timestamp)
    }

    fun updateBackgroundUri(uri: String?) {
        _uiState.value = _uiState.value.copy(backgroundUri = uri)
    }

    /**
     * 更新卡片背景色
     */
    fun updateColor(color: Int) {
        _uiState.value = _uiState.value.copy(color = color)
    }

    // ============ 子事件操作 ============

    fun addSubEvent() {
        subEventInputs.add(SubEventInput())
    }

    fun removeSubEvent(index: Int) {
        if (index in subEventInputs.indices) {
            subEventInputs.removeAt(index)
        }
    }

    fun updateSubEventTitle(index: Int, title: String) {
        if (index in subEventInputs.indices) {
            subEventInputs[index] = subEventInputs[index].copy(title = title)
        }
    }

    fun updateSubEventDate(index: Int, timestamp: Long) {
        if (index in subEventInputs.indices) {
            subEventInputs[index] = subEventInputs[index].copy(targetTimestamp = timestamp)
        }
    }

    // ============ 保存 ============

    /**
     * 保存事件（区分新增/编辑）
     * @return 保存成功后的主事件 ID
     */
    fun saveEvent(onSaved: (Long) -> Unit = {}) {
        val state = _uiState.value
        if (state.title.isBlank()) return

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            try {
                val subEvents = subEventInputs
                    .filter { it.title.isNotBlank() }
                    .map { input ->
                        SubEvent(
                            mainEventId = 0, // 会在 Repository 中设置
                            title = input.title,
                            targetTimestamp = input.targetTimestamp
                        )
                    }

                val eventId = if (state.isEditMode) {
                    val mainEvent = MainEvent(
                        id = state.editEventId,
                        title = state.title,
                        targetTimestamp = state.targetTimestamp,
                        description = state.description,
                        backgroundUri = state.backgroundUri,
                        color = state.color
                    )
                    repository.updateEventWithSubs(mainEvent, subEvents)
                    state.editEventId
                } else {
                    val mainEvent = MainEvent(
                        title = state.title,
                        targetTimestamp = state.targetTimestamp,
                        description = state.description,
                        backgroundUri = state.backgroundUri,
                        color = state.color
                    )
                    repository.saveEventWithSubs(mainEvent, subEvents)
                }

                _uiState.value = _uiState.value.copy(isSaving = false, saveSuccess = true)

                // 注册主事件闹钟
                val app = getApplication<Application>()
                AlarmScheduler.scheduleAlarm(
                    context = app,
                    eventId = eventId,
                    title = state.title,
                    targetTimestamp = state.targetTimestamp,
                    isSubEvent = false
                )

                // 注册子事件闹钟
                subEvents.forEachIndexed { idx, sub ->
                    AlarmScheduler.scheduleAlarm(
                        context = app,
                        eventId = sub.id.takeIf { it > 0 } ?: (eventId * 100 + idx),
                        title = sub.title,
                        targetTimestamp = sub.targetTimestamp,
                        isSubEvent = true
                    )
                }

                onSaved(eventId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false)
            }
        }
    }
}
