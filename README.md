# 📝 Premium Todo - 数字子弹笔记本

一款专为手写爱好者设计的高级待办事项应用，融合了真实的墨水物理模拟、智能符号识别和优雅的数字书写体验。

## ✨ 核心特性

### 🖊️ 真实墨水体验
- **钢笔笔刷** - 模拟真实钢笔的压力响应和墨水流动
- **铅笔笔刷** - 支持多种硬度（2H-6B），模拟真实铅笔质感
- **墨水干燥动画** - 笔迹从湿润到干燥的渐变效果
- **OpenGL ES 3.0 渲染** - 60fps 流畅书写体验

### 🧠 智能识别
- **复选框识别** - 手绘方框自动转换为可交互复选框
- **删除线识别** - 划线自动标记任务完成
- **符号识别** - 支持星号、感叹号等常用符号
- **置信度过滤** - 低置信度识别不会误触发

### 📓 笔记本管理
- **多笔记本支持** - 创建和管理多个笔记本
- **无限画布** - 自由缩放和平移
- **页面网格视图** - 快速浏览所有页面
- **缩略图预览** - 自动生成页面预览

### 🔍 搜索与 OCR
- **手写文字识别** - 将手写内容转换为可搜索文本
- **全文搜索** - 快速定位笔记内容
- **搜索结果高亮** - 精确显示匹配位置

### 📱 平板优化
- **自适应布局** - 手机/平板自动切换界面
- **分屏视图** - 平板上同时显示笔记本列表和画布
- **侧边栏导航** - 快速切换功能模块
- **横竖屏平滑过渡** - 旋转时保持工作状态

### ♿ 无障碍支持
- **动态字体大小** - 跟随系统字体设置
- **减少动画模式** - 为敏感用户提供静态界面
- **屏幕阅读器支持** - 完整的内容描述

## 🏗️ 项目架构

项目采用 Clean Architecture + 多模块设计：

```
├── app/                    # 主应用模块
│   ├── di/                 # Hilt 依赖注入配置
│   └── ui/                 # 主题和入口 Activity
│
├── domain/                 # 领域层（纯 Kotlin）
│   ├── model/              # 领域模型
│   ├── repository/         # 仓库接口
│   ├── canvas/             # 画布操作接口
│   └── task/               # 任务管理接口
│
├── data/                   # 数据层
│   ├── local/              # Room 数据库
│   │   ├── entity/         # 数据库实体
│   │   ├── dao/            # 数据访问对象
│   │   └── serializer/     # 笔迹点序列化
│   ├── repository/         # 仓库实现
│   ├── mapper/             # 实体映射器
│   └── export/             # 页面导出功能
│
├── ink/                    # 墨水引擎模块
│   ├── brush/              # 笔刷实现
│   ├── predictor/          # 笔迹预测（卡尔曼滤波）
│   ├── renderer/           # OpenGL 渲染器
│   └── recognizer/         # 形状识别器
│
├── presentation/           # 表现层
│   ├── canvas/             # 画布 UI 组件
│   ├── notebook/           # 笔记本列表
│   ├── tasklist/           # 任务列表
│   ├── tablet/             # 平板适配
│   ├── animation/          # 动画效果
│   ├── haptic/             # 触觉反馈
│   └── accessibility/      # 无障碍功能
│
└── vision/                 # 视觉处理模块
    ├── ocr/                # 文字识别
    ├── search/             # 搜索索引
    └── thumbnail/          # 缩略图生成
```

## 🛠️ 技术栈

| 类别 | 技术 |
|------|------|
| 语言 | Kotlin 1.9+ |
| UI 框架 | Jetpack Compose |
| 图形渲染 | OpenGL ES 3.0 |
| 依赖注入 | Hilt |
| 数据库 | Room |
| 异步处理 | Kotlin Coroutines + Flow |
| 测试框架 | Kotest (Property-Based Testing) |
| 构建工具 | Gradle Kotlin DSL |

## 📋 系统要求

- Android 8.0 (API 26) 或更高版本
- 支持 OpenGL ES 3.0 的设备
- 推荐：支持触控笔的设备以获得最佳体验

## 🚀 快速开始

### 环境准备

1. 安装 [Android Studio](https://developer.android.com/studio) (Arctic Fox 或更高版本)
2. 确保已安装 Android SDK 34
3. 克隆项目：

```bash
git clone https://github.com/aimerfeng/todolist.git
cd todolist
```

### 配置 SDK 路径

在项目根目录创建或编辑 `local.properties` 文件：

```properties
sdk.dir=C:\\Users\\你的用户名\\AppData\\Local\\Android\\Sdk
```

### 构建项目

```bash
# Windows
.\gradlew.bat assembleDebug

# macOS/Linux
./gradlew assembleDebug
```

### 安装到设备

```bash
# 通过 ADB 安装
adb install app/build/outputs/apk/debug/app-debug.apk
```

或者直接在 Android Studio 中点击 Run 按钮。

## 🧪 运行测试

项目包含 25 个属性测试，覆盖核心功能的正确性验证：

```bash
# 运行所有测试
.\gradlew.bat test --continue

# 运行特定模块测试
.\gradlew.bat :ink:test
.\gradlew.bat :data:test
.\gradlew.bat :presentation:test
.\gradlew.bat :vision:test
```

### 测试覆盖范围

| 模块 | 测试数量 | 覆盖内容 |
|------|----------|----------|
| data | 4 | 笔迹序列化、空间查询、数据完整性 |
| ink | 10 | 笔刷物理、笔迹预测、形状识别 |
| presentation | 5 | 视口控制、撤销历史、任务绑定 |
| vision | 2 | OCR 索引、缩略图生成 |

## 📁 项目结构说明

### 核心数据模型

- `Stroke` - 笔迹数据，包含点序列和笔刷信息
- `StrokePoint` - 单个笔迹点，包含坐标、压力、倾斜角度
- `Notebook` - 笔记本，包含多个页面
- `Page` - 页面，包含多个笔迹
- `Task` - 任务项，关联笔迹和完成状态

### 关键组件

- `FountainPenBrush` - 钢笔笔刷，实现压力敏感的线宽变化
- `KalmanStrokePredictor` - 使用卡尔曼滤波预测笔迹走向
- `ShapeRecognizerImpl` - 基于几何特征的形状识别
- `OpenGLInkRenderer` - GPU 加速的笔迹渲染
- `CanvasManagerImpl` - 画布状态管理和操作协调

## 🎨 设计亮点

### 墨水物理模拟

笔刷系统模拟真实书写工具的物理特性：

```kotlin
// 钢笔压力响应
val width = baseWidth * (minWidthRatio + (1 - minWidthRatio) * pressure)

// 铅笔倾斜效果
val tiltFactor = 1.0f + (tiltAngle / 90f) * tiltWidthMultiplier
```

### 智能识别算法

形状识别基于几何特征分析：

- 复选框：检测闭合矩形，宽高比接近 1:1
- 删除线：检测水平直线，与任务文本重叠
- 符号：基于笔画数量和形态特征

### 数据存储优化

笔迹点使用自定义二进制格式序列化，相比 JSON 节省 70% 存储空间：

```kotlin
// 每个点仅占用 20 字节
// x(4) + y(4) + pressure(4) + tiltX(4) + tiltY(4)
```

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📞 联系方式

- 作者：AimerFeng
- Email：2002lihaoran@gmail.com
- GitHub：[@aimerfeng](https://github.com/aimerfeng)

---

⭐ 如果这个项目对你有帮助，请给一个 Star！
