package com.lsmx.day.util

import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * 日期计算工具类
 */
object DateUtils {

    /**
     * 计算目标日期距今的天数差
     * 正值 = 还有 X 天（未来），负值 = 已过 X 天（过去），0 = 就是今天
     */
    fun daysBetween(targetTimestamp: Long): Long {
        val todayStart = getTodayStartMillis()
        val targetStart = getDayStartMillis(targetTimestamp)
        val diffMillis = targetStart - todayStart
        return TimeUnit.MILLISECONDS.toDays(diffMillis)
    }

    /**
     * 格式化倒数日显示
     * @return Pair<标签文字, 天数文字>
     *   例如: ("还有", "128 天") 或 ("已过", "365 天") 或 ("就是", "今天")
     */
    fun formatCountDisplay(targetTimestamp: Long): Pair<String, String> {
        val days = daysBetween(targetTimestamp)
        return when {
            days > 0 -> "还有" to "$days 天"
            days < 0 -> "已过" to "${-days} 天"
            else -> "就是" to "今天"
        }
    }

    /**
     * 获取纯天数数字（绝对值），用于大字体显示
     */
    fun getAbsoluteDays(targetTimestamp: Long): Long {
        return kotlin.math.abs(daysBetween(targetTimestamp))
    }

    /**
     * 判断目标日期是否是未来日期
     */
    fun isFutureDate(targetTimestamp: Long): Boolean {
        return daysBetween(targetTimestamp) > 0
    }

    /**
     * 判断目标日期是否是今天
     */
    fun isToday(targetTimestamp: Long): Boolean {
        return daysBetween(targetTimestamp) == 0L
    }

    /**
     * 年月日 -> 毫秒时间戳（当天 00:00:00）
     */
    fun toMillis(year: Int, month: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, month, dayOfMonth, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * 时间戳 -> Triple(年, 月, 日)
     */
    fun toDateTriple(millis: Long): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return Triple(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /**
     * 格式化显示日期（如"2026年2月14日"）
     */
    fun formatDate(millis: Long): String {
        val (year, month, day) = toDateTriple(millis)
        return "${year}年${month + 1}月${day}日"
    }

    /**
     * 获取今天 00:00:00 的时间戳
     */
    private fun getTodayStartMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * 获取指定时间戳当天 00:00:00 的时间戳
     */
    private fun getDayStartMillis(timestamp: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
