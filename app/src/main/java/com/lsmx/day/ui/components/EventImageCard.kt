package com.lsmx.day.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/**
 * 带底部渐变遮罩的沉浸式图片/纯色卡片容器
 *
 * 优先级：imageUri > solidColor > fallbackColor
 */
@Composable
fun EventImageCard(
    imageUri: String?,
    modifier: Modifier = Modifier,
    solidColor: Color? = null,
    height: Dp = 220.dp,
    cornerRadius: Dp = 20.dp,
    scrimAlpha: Float = 0.55f,
    fallbackColor: Color = Color(0xFF2D2D3A),
    content: @Composable () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.BottomStart
    ) {
        // 背景：图片 > 用户选择的纯色 > 默认色
        when {
            imageUri != null -> {
                AsyncImage(
                    model = imageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            solidColor != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(solidColor)
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    fallbackColor,
                                    fallbackColor.copy(alpha = 0.8f)
                                )
                            )
                        )
                )
            }
        }

        // 底部渐变遮罩
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = scrimAlpha)
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )

        // 叠加内容
        content()
    }
}
