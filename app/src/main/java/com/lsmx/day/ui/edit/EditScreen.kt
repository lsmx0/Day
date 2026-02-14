package com.lsmx.day.ui.edit

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.lsmx.day.ui.components.EventImageCard
import com.lsmx.day.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    eventId: Long?,
    viewModel: EditViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // 加载编辑模式数据
    LaunchedEffect(eventId) {
        if (eventId != null && eventId > 0) {
            viewModel.loadEvent(eventId)
        }
    }

    // 保存成功后返回
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onNavigateBack()
        }
    }

    // 图片选择器
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            // 持久化 URI 权限，防止应用重启后权限丢失
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // 部分设备可能不支持持久化权限
            }
            viewModel.updateBackgroundUri(uri.toString())
        }
    }

    // 主日期选择器状态
    var showMainDatePicker by remember { mutableStateOf(false) }
    // 子事件日期选择器状态
    var showSubDatePicker by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.isEditMode) "编辑事件" else "添加事件",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // ============ 卡片颜色预览 ============
            val previewColor = Color(uiState.color)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (uiState.backgroundUri != null) Color.Transparent else previewColor),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.backgroundUri != null) {
                    AsyncImage(
                        model = uiState.backgroundUri,
                        contentDescription = "事件背景图",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("已选择图片", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    val luminance = previewColor.luminance()
                    Text(
                        "预览效果",
                        color = if (luminance > 0.5f) Color(0xFF212121) else Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ============ 预设颜色选择 (LazyRow) ============
            Text(
                text = "卡片背景色",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val presetColors = listOf(
                0xFFF5F5F5.toInt() to "默认",
                0xFFEF9A9A.toInt() to "柔和红",
                0xFFF48FB1.toInt() to "粉色",
                0xFFCE93D8.toInt() to "紫色",
                0xFFB39DDB.toInt() to "薰衣草",
                0xFF90CAF9.toInt() to "柔和蓝",
                0xFF80DEEA.toInt() to "青色",
                0xFF80CBC4.toInt() to "薄荷",
                0xFFA5D6A7.toInt() to "柔和绿",
                0xFFE6EE9C.toInt() to "柠檬",
                0xFFFFE082.toInt() to "柔和橙",
                0xFFFFAB91.toInt() to "珊瑚",
                0xFFBCAAA4.toInt() to "暖灰",
                0xFF455A64.toInt() to "深灰",
                0xFF37474F.toInt() to "墨色",
                0xFF263238.toInt() to "炭黑"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(presetColors.size) { index ->
                    val (colorValue, colorName) = presetColors[index]
                    val color = Color(colorValue)
                    val isSelected = uiState.color == colorValue
                    val luminance = color.luminance()
                    val checkColor = if (luminance > 0.5f) Color(0xFF212121) else Color.White

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (isSelected) Modifier.border(
                                        3.dp,
                                        MaterialTheme.colorScheme.primary,
                                        CircleShape
                                    )
                                    else Modifier.border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant,
                                        CircleShape
                                    )
                                )
                                .clickable { viewModel.updateColor(colorValue) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Text("✓", color = checkColor, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = colorName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 选择图片按钮
            TextButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (uiState.backgroundUri != null) "更换图片" else "选择自定义图片")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ============ 标题输入 ============
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                label = { Text("事件标题") },
                placeholder = { Text("例如：恋爱纪念日") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ============ 日期选择 ============
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showMainDatePicker = true }
            ) {
                OutlinedTextField(
                    value = DateUtils.formatDate(uiState.targetTimestamp),
                    onValueChange = {},
                    label = { Text("目标日期") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    readOnly = true,
                    enabled = false,
                    trailingIcon = {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = "选择日期"
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ============ 描述输入 ============
            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDescription(it) },
                label = { Text("描述（可选）") },
                placeholder = { Text("写点什么...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ============ 子事件区域 ============
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "子事件",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = { viewModel.addSubEvent() }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("添加子事件")
                }
            }

            viewModel.subEventInputs.forEachIndexed { index, subInput ->
                SubEventInputRow(
                    index = index,
                    subInput = subInput,
                    onTitleChange = { viewModel.updateSubEventTitle(index, it) },
                    onDateClick = { showSubDatePicker = index },
                    onRemove = { viewModel.removeSubEvent(index) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (viewModel.subEventInputs.isEmpty()) {
                Text(
                    text = "暂无子事件，点击上方按钮添加",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ============ 保存按钮 ============
            Button(
                onClick = { viewModel.saveEvent() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                enabled = uiState.title.isNotBlank() && !uiState.isSaving
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (uiState.isEditMode) "保存修改" else "添加事件",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // ============ 主事件日期选择器 ============
    if (showMainDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.targetTimestamp
        )
        DatePickerDialog(
            onDismissRequest = { showMainDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            viewModel.updateTargetDate(it)
                        }
                        showMainDatePicker = false
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMainDatePicker = false }) {
                    Text("取消")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // ============ 子事件日期选择器 ============
    showSubDatePicker?.let { subIndex ->
        if (subIndex in viewModel.subEventInputs.indices) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = viewModel.subEventInputs[subIndex].targetTimestamp
            )
            DatePickerDialog(
                onDismissRequest = { showSubDatePicker = null },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                viewModel.updateSubEventDate(subIndex, it)
                            }
                            showSubDatePicker = null
                        }
                    ) {
                        Text("确定")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSubDatePicker = null }) {
                        Text("取消")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

/**
 * 单行子事件输入（标题 + 日期 + 删除按钮）
 */
@Composable
private fun SubEventInputRow(
    index: Int,
    subInput: SubEventInput,
    onTitleChange: (String) -> Unit,
    onDateClick: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 序号圆点
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 标题
        OutlinedTextField(
            value = subInput.title,
            onValueChange = onTitleChange,
            placeholder = { Text("子事件标题") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.width(4.dp))

        // 日期选择
        TextButton(
            onClick = onDateClick,
            modifier = Modifier.width(100.dp)
        ) {
            Text(
                text = DateUtils.formatDate(subInput.targetTimestamp),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }

        // 删除按钮
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "删除子事件",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}
