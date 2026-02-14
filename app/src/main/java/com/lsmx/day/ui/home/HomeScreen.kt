package com.lsmx.day.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lsmx.day.data.local.relation.MainEventWithSubs
import com.lsmx.day.ui.components.EventListItem
import com.lsmx.day.ui.components.HeroCard

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToEdit: (Long?) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // 删除确认对话框状态
    var deleteTarget by remember { mutableStateOf<MainEventWithSubs?>(null) }
    // 上下文菜单状态
    var menuTarget by remember { mutableStateOf<MainEventWithSubs?>(null) }

    // ============ 首次启动引导弹窗 ============
    val prefs = remember { context.getSharedPreferences("day_prefs", android.content.Context.MODE_PRIVATE) }
    var showGuide by remember { mutableStateOf(prefs.getBoolean("show_first_launch_guide", true)) }

    if (showGuide) {
        AlertDialog(
            onDismissRequest = {
                showGuide = false
                prefs.edit().putBoolean("show_first_launch_guide", false).apply()
            },
            icon = {
                Text("👋", style = MaterialTheme.typography.displaySmall)
            },
            title = {
                Text(
                    "欢迎使用倒数日",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GuideItem("➕", "点击右下角按钮添加新事件")
                    GuideItem("👆", "点击卡片查看事件详情")
                    GuideItem("👉", "向右滑动卡片可置顶/取消置顶")
                    GuideItem("👈", "向左滑动卡片可删除事件")
                    GuideItem("🎨", "编辑事件时可选择卡片背景色")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showGuide = false
                        prefs.edit().putBoolean("show_first_launch_guide", false).apply()
                    }
                ) {
                    Text("知道了", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToEdit(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加事件")
            }
        }
    ) { innerPadding ->
        val isEmpty = uiState.pinnedEvents.isEmpty() && uiState.normalEvents.isEmpty()

        if (isEmpty) {
            // 空状态
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🕰️",
                        style = MaterialTheme.typography.displayLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "还没有任何事件",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "点击右下角 + 按钮\n记录你的第一个重要日子吧",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 页面标题
                item {
                    Column(
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "时光画廊",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "记录每一个值得铭记的日子",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // ============ 置顶区 - Hero Cards（侧滑右滑取消置顶,左滑删除）============
                items(
                    items = uiState.pinnedEvents,
                    key = { "pinned_${it.mainEvent.id}" }
                ) { eventWithSubs ->
                    SwipeToDismissEventItem(
                        eventWithSubs = eventWithSubs,
                        onClick = { onNavigateToDetail(eventWithSubs.mainEvent.id) },
                        onDelete = { deleteTarget = eventWithSubs },
                        onPin = { viewModel.togglePinStatus(eventWithSubs) },
                        isHero = true
                    )
                }

                // 分割标签
                if (uiState.pinnedEvents.isNotEmpty() && uiState.normalEvents.isNotEmpty()) {
                    item {
                        Text(
                            text = "全部事件",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                }

                // ============ 普通事件：支持 SwipeToDismiss 侧滑删除 ============
                items(
                    items = uiState.normalEvents,
                    key = { "normal_${it.mainEvent.id}" }
                ) { eventWithSubs ->
                    SwipeToDismissEventItem(
                        eventWithSubs = eventWithSubs,
                        onClick = { onNavigateToDetail(eventWithSubs.mainEvent.id) },
                        onDelete = { deleteTarget = eventWithSubs },
                        onPin = { viewModel.togglePinStatus(eventWithSubs) }
                    )
                }
            }
        }
    }

    // 删除确认对话框
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("确认删除") },
            text = {
                Text("确定要删除「${target.mainEvent.title}」吗？\n该事件下的所有子事件也将被一并删除。")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteEvent(target.mainEvent.id)
                        deleteTarget = null
                    }
                ) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("取消")
                }
            }
        )
    }
}

/**
 * 带侧滑功能的通用事件列表项
 *
 * - 向左滑 → 红色背景 + 🗑️ 删除
 * - 向右滑 → 主题色背景 + 📌 置顶/取消置顶（根据 isPinned 自动切换）
 * - isHero = true 时内部渲染 HeroCard，否则渲染 EventListItem
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDismissEventItem(
    eventWithSubs: MainEventWithSubs,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    isHero: Boolean = false
) {
    val isPinned = eventWithSubs.mainEvent.isPinned

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete()
                    false
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    onPin()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection

            val bgColor by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.EndToStart -> Color(0xFFFF4444)
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primary
                    else -> Color.Transparent
                },
                label = "swipe_bg_color"
            )

            val iconScale by animateFloatAsState(
                targetValue = if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) 1f else 0.5f,
                label = "icon_scale"
            )

            val alignment = when (direction) {
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                else -> Alignment.CenterEnd
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .padding(horizontal = 24.dp),
                contentAlignment = alignment
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.EndToStart -> {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "删除",
                            tint = Color.White,
                            modifier = Modifier.scale(iconScale)
                        )
                    }
                    SwipeToDismissBoxValue.StartToEnd -> {
                        // 根据当前状态显示置顶或取消置顶图标
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = if (isPinned) "取消置顶" else "置顶",
                                tint = Color.White,
                                modifier = Modifier.scale(iconScale)
                            )
                            Text(
                                text = if (isPinned) "取消置顶" else "置顶",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    else -> {}
                }
            }
        },
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true
    ) {
        if (isHero) {
            HeroCard(
                eventWithSubs = eventWithSubs,
                modifier = Modifier.clickable { onClick() }
            )
        } else {
            EventListItem(
                eventWithSubs = eventWithSubs,
                onClick = onClick
            )
        }
    }
}

/**
 * 引导弹窗单行提示（emoji + 文字）
 */
@Composable
private fun GuideItem(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(emoji, style = MaterialTheme.typography.titleLarge)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
