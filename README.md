# 倒数日 📅

一款简洁优雅的 Android 倒数日应用，帮助你记录每一个重要的日子。

## ✨ 特性

### 核心功能
- 📝 **事件管理** — 创建主事件和子事件，分层记录重要时刻
- 📌 **智能置顶** — 侧滑右滑即可置顶/取消置顶，重要事件一目了然
- 🗑️ **快速删除** — 侧滑左滑删除事件，操作流畅自然
- 🎨 **背景自定义** — 16 种预设色板 + 自定义图片背景，个性化你的卡片

### 视觉设计
- 🌈 **亮度自适应文字** — 根据背景颜色自动切换文字黑/白，保证可读性
- 🎯 **Material Design 3** — 遵循最新设计规范，界面现代美观
- 🔄 **流畅动画** — Spring 动画、侧滑反馈，细节丰富
- 👆 **首次引导** — 首次启动自动弹出用法提示，上手零门槛

### 技术亮点
- ⚡ **纯 Jetpack Compose** — 100% 声明式 UI
- 🗄️ **Room 持久化** — 完整的数据库迁移策略（v1→v2→v3）
- 🔔 **本地通知** — AlarmManager 定时提醒（主事件 + 子事件）
- 🧱 **MVVM 架构** — ViewModel + Repository + Flow 响应式数据流

## 🎨 预览

### 主页列表
- 置顶事件 → 大卡片（HeroCard）展示
- 普通事件 → 紧凑卡片（EventListItem）排列
- 空状态引导 → 温馨提示「添加第一个事件」

### 编辑页
- LazyRow 横向滚动色板（16 种预设颜色）
- 实时预览区域（120dp 圆角矩形）
- 自定义图片选择器（PickVisualMedia）
- 子事件时间轴编辑

### 侧滑交互
- **向右滑动** → 蓝色背景 + 📌 置顶/取消置顶（动态文字）
- **向左滑动** → 红色背景 + 🗑️ 删除（弹出确认对话框）

## 🚀 快速开始

### 运行环境
- Android Studio Hedgehog | 2023.1.1 或更高
- Gradle 8.2.0
- Kotlin 1.9.0
- Android SDK 34+
- 最低支持 Android 8.0 (API 26)

### 构建步骤

```bash
# 克隆仓库
git clone https://github.com/lsmx0/Day.git
cd Day

# 构建 Debug 版本
./gradlew assembleDebug

# 安装到设备
./gradlew installDebug
```

## 📦 技术栈

| 组件 | 用途 |
|---|---|
| **Jetpack Compose** | 声明式 UI 框架 |
| **Room** | 本地数据库（SQLite 封装） |
| **ViewModel** | 生命周期感知的数据持有者 |
| **Flow** | Kotlin 协程响应式流 |
| **Navigation Compose** | 页面导航 |
| **Coil 3** | 图片加载库 |
| **Material 3** | 设计组件库 |
| **AlarmManager** | 本地通知调度 |

## 🗂️ 项目结构

```
app/
├── data/
│   ├── local/
│   │   ├── entity/           # MainEvent / SubEvent 实体
│   │   ├── relation/         # MainEventWithSubs 关系
│   │   ├── EventDao.kt       # Room DAO
│   │   └── AppDatabase.kt    # 数据库 (v3)
│   └── repository/
│       └── EventRepository.kt
├── ui/
│   ├── home/                 # 首页（列表 + 侧滑）
│   ├── detail/               # 详情页（DetailViewModel）
│   ├── edit/                 # 编辑页（色板 + 表单）
│   ├── components/           # HeroCard / EventListItem / EventImageCard
│   └── navigation/           # NavGraph
├── util/
│   └── DateUtils.kt          # 日期计算工具
└── notification/
    └── AlarmScheduler.kt     # 通知调度
```

## 📝 核心实现

### 1. 颜色自定义系统
```kotlin
// MainEvent.kt - ARGB 整数存储
data class MainEvent(
    val color: Int = DEFAULT_COLOR  // 0xFFF5F5F5
)

// EventListItem.kt - 亮度自适应
val luminance = Color(event.color).luminance()
val textColor = if (luminance > 0.5f) Color.Black else Color.White
```

### 2. 数据库迁移策略
```kotlin
// AppDatabase.kt - 三条迁移路径
val MIGRATION_1_2   // v1 → v2 (添加 backgroundColor)
val MIGRATION_2_3   // v2 → v3 (添加 color)
val MIGRATION_1_3   // v1 → v3 (直跳，兼容首次安装)
```

### 3. 侧滑交互
```kotlin
// SwipeToDismissEventItem - 自适应图标文字
SwipeToDismissBoxValue.StartToEnd -> {
    Text(if (isPinned) "取消置顶" else "置顶")
}
```

## 🔧 开发日志

### v1.0 重要更新
- ✅ 修复卡片点击无反应问题（`DetailViewModel` 独立加载）
- ✅ 置顶卡片支持侧滑操作（统一交互体验）
- ✅ 实现 16 色预设色板（LazyRow + 亮度自适应）
- ✅ 首次启动引导弹窗（SharedPreferences 持久化）

## 📄 开源协议

MIT License

---

💌 **作者**: lsmx  
🔗 **仓库**: [github.com/lsmx0/Day](https://github.com/lsmx0/Day)
