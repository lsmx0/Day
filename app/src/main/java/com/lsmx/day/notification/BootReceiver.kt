package com.lsmx.day.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lsmx.day.data.local.AppDatabase
import com.lsmx.day.data.repository.EventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 设备重启后重新注册所有待触发的事件闹钟
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val dao = AppDatabase.getInstance(context).eventDao()
        val repository = EventRepository(dao)

        CoroutineScope(Dispatchers.IO).launch {
            // 重新注册所有主事件的闹钟
            val mainEvents = repository.getAllMainEvents()
            mainEvents.forEach { event ->
                AlarmScheduler.scheduleAlarm(
                    context = context,
                    eventId = event.id,
                    title = event.title,
                    targetTimestamp = event.targetTimestamp,
                    isSubEvent = false
                )
            }

            // 重新注册所有子事件的闹钟
            val subEvents = repository.getAllSubEvents()
            subEvents.forEach { sub ->
                AlarmScheduler.scheduleAlarm(
                    context = context,
                    eventId = sub.id,
                    title = sub.title,
                    targetTimestamp = sub.targetTimestamp,
                    isSubEvent = true
                )
            }
        }
    }
}
