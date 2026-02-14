package com.lsmx.day.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * AlarmManager 闹钟调度器
 * 在事件目标日期的当天 8:00 触发通知
 */
object AlarmScheduler {

    private const val EXTRA_EVENT_ID = "extra_event_id"
    private const val EXTRA_TITLE = "extra_title"
    private const val EXTRA_IS_SUB_EVENT = "extra_is_sub_event"

    /**
     * 注册一个事件提醒闹钟
     *
     * @param eventId 事件 ID（主事件或子事件）
     * @param title 事件标题
     * @param targetTimestamp 目标日期时间戳
     * @param isSubEvent 是否为子事件（用于区分 requestCode）
     */
    fun scheduleAlarm(
        context: Context,
        eventId: Long,
        title: String,
        targetTimestamp: Long,
        isSubEvent: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 计算目标日期当天的 08:00
        val triggerCal = Calendar.getInstance().apply {
            timeInMillis = targetTimestamp
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // 如果触发时间已经过了，不注册
        if (triggerCal.timeInMillis <= System.currentTimeMillis()) return

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_EVENT_ID, eventId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_IS_SUB_EVENT, isSubEvent)
        }

        val requestCode = generateRequestCode(eventId, isSubEvent)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerCal.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerCal.timeInMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            // 没有精确闹钟权限时静默失败
        }
    }

    /**
     * 取消指定事件的闹钟
     */
    fun cancelAlarm(
        context: Context,
        eventId: Long,
        isSubEvent: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val requestCode = generateRequestCode(eventId, isSubEvent)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun generateRequestCode(eventId: Long, isSubEvent: Boolean): Int {
        // 用高位区分主事件和子事件
        return if (isSubEvent) {
            (eventId + 100000).toInt()
        } else {
            eventId.toInt()
        }
    }
}
