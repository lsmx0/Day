package com.lsmx.day.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lsmx.day.data.local.entity.MainEvent
import com.lsmx.day.data.local.relation.MainEventWithSubs
import com.lsmx.day.util.DateUtils

/**
 * 置顶大卡片 (Hero Card)
 * 全宽沉浸式背景图/纯色 + 底部遮罩 + 倒数天数 + 标题
 */
@Composable
fun HeroCard(
    eventWithSubs: MainEventWithSubs,
    modifier: Modifier = Modifier
) {
    val event = eventWithSubs.mainEvent
    val (label, _) = DateUtils.formatCountDisplay(event.targetTimestamp)
    val absoluteDays = DateUtils.getAbsoluteDays(event.targetTimestamp)
    val isToday = DateUtils.isToday(event.targetTimestamp)

    // 解析用户选择的纯色背景（非默认色时使用）
    val solidColor = if (!isDefaultColor(event.color)) Color(event.color) else null

    EventImageCard(
        imageUri = event.backgroundUri,
        solidColor = solidColor,
        modifier = modifier,
        height = 260.dp,
        cornerRadius = 24.dp,
        scrimAlpha = 0.6f
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = if (isToday) "🎉" else "$absoluteDays",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$label · ${event.title}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            if (event.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
    }
}
