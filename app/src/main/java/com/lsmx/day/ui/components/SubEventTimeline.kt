package com.lsmx.day.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lsmx.day.data.local.entity.SubEvent
import com.lsmx.day.util.DateUtils

/**
 * 子事件时间轴组件
 * 竖线 + 圆点 + 子事件标题 + 独立倒数天数
 */
@Composable
fun SubEventTimeline(
    subEvents: List<SubEvent>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val sortedSubs = subEvents.sortedBy { it.sortOrder }
        sortedSubs.forEachIndexed { index, sub ->
            val (label, daysText) = DateUtils.formatCountDisplay(sub.targetTimestamp)
            val isFuture = DateUtils.isFutureDate(sub.targetTimestamp)
            val isToday = DateUtils.isToday(sub.targetTimestamp)
            val isLast = index == sortedSubs.lastIndex

            val dotColor = when {
                isToday -> MaterialTheme.colorScheme.tertiary
                isFuture -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.secondary
            }

            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                verticalAlignment = Alignment.Top
            ) {
                // 时间轴竖线 + 圆点
                Column(
                    modifier = Modifier.width(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    if (!isLast) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // 子事件信息
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (isLast) 0.dp else 12.dp)
                ) {
                    Text(
                        text = sub.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$label $daysText · ${DateUtils.formatDate(sub.targetTimestamp)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = dotColor.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
