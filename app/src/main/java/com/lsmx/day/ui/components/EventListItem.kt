package com.lsmx.day.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lsmx.day.data.local.entity.MainEvent
import com.lsmx.day.data.local.relation.MainEventWithSubs
import com.lsmx.day.util.DateUtils

/**
 * 普通事件列表项（可展开子事件时间轴）
 *
 * - 单击卡片 → 跳转到详情页 (onClick)
 * - 右侧展开箭头 → 切换子事件展开/折叠
 * - 根据背景亮度自动切换文字黑/白
 */
@Composable
fun EventListItem(
    eventWithSubs: MainEventWithSubs,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val event = eventWithSubs.mainEvent
    val (label, _) = DateUtils.formatCountDisplay(event.targetTimestamp)
    val absoluteDays = DateUtils.getAbsoluteDays(event.targetTimestamp)
    val isFuture = DateUtils.isFutureDate(event.targetTimestamp)
    val isToday = DateUtils.isToday(event.targetTimestamp)
    val hasSubEvents = eventWithSubs.subEvents.isNotEmpty()

    var expanded by remember { mutableStateOf(false) }

    val bgColor = Color(event.color)
    val isLightBg = bgColor.luminance() > 0.5f

    // 根据背景亮度选择文字/图标颜色
    val contentColor = if (isLightBg) Color(0xFF212121) else Color.White
    val subContentColor = if (isLightBg) Color(0xFF616161) else Color.White.copy(alpha = 0.7f)

    val accentColor = when {
        isToday -> MaterialTheme.colorScheme.tertiary
        isFuture -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧倒数天数
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isToday) "🎉" else "$absoluteDays",
                        style = MaterialTheme.typography.displaySmall,
                        color = if (isDefaultColor(event.color)) accentColor else contentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isToday) "今天" else label,
                        style = MaterialTheme.typography.labelSmall,
                        color = subContentColor
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 中间标题和描述
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor
                    )
                    Text(
                        text = DateUtils.formatDate(event.targetTimestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = subContentColor
                    )
                    if (event.description.isNotBlank()) {
                        Text(
                            text = event.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = subContentColor,
                            maxLines = 1
                        )
                    }
                }

                // 右侧展开箭头
                if (hasSubEvents) {
                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "折叠" else "展开",
                            tint = subContentColor
                        )
                    }
                }
            }

            // 子事件时间轴
            if (expanded && hasSubEvents) {
                Spacer(modifier = Modifier.height(12.dp))
                SubEventTimeline(subEvents = eventWithSubs.subEvents)
            }
        }
    }
}

/**
 * 判断是否为默认颜色（显示主题 accent 色而非固定黑/白）
 */
fun isDefaultColor(color: Int): Boolean {
    return color == MainEvent.DEFAULT_COLOR
}
