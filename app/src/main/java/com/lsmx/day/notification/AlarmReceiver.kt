package com.lsmx.day.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * 接收 AlarmManager 闹钟广播，发送事件到期通知
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getLongExtra("extra_event_id", -1)
        val title = intent.getStringExtra("extra_title") ?: "事件提醒"
        val isSubEvent = intent.getBooleanExtra("extra_is_sub_event", false)

        if (eventId == -1L) return

        val prefix = if (isSubEvent) "子事件" else "事件"
        NotificationHelper.showEventReminder(
            context = context,
            eventId = eventId,
            title = "🎯 $prefix 到期",
            message = "「$title」就是今天！"
        )
    }
}
