# BLE 蓝牙调试器 - Android UI设计规范

## 📱 项目概述
专业的蓝牙设备（BLE）调试应用，工业风格深色主题，面向开发者和技术人员。

---

## 🎨 设计系统

### 颜色体系
| 名称 | 十六进制 | RGB | 用途 |
|------|---------|-----|------|
| **Primary** | `#00D9FF` | 0, 217, 255 | 主要操作、高亮、焦点 |
| **Primary Dark** | `#0099FF` | 0, 153, 255 | 按钮、链接、次要强调 |
| **Accent Danger** | `#FF4757` | 255, 71, 87 | 错误、断开、警告 |
| **Accent Success** | `#2ED573` | 46, 213, 115 | 成功、已连接 |
| **Accent Warning** | `#FFA502` | 255, 165, 2 | 扫描中、注意 |
| **BG Primary** | `#0A0E27` | 10, 14, 39 | 主背景色 |
| **BG Secondary** | `#141829` | 20, 24, 41 | 卡片、容器背景 |
| **BG Tertiary** | `#1A1F3A` | 26, 31, 58 | 次级背景 |
| **Text Primary** | `#FFFFFF` | 255, 255, 255 | 主文本 |
| **Text Secondary** | `#A0AEC0` | 160, 174, 192 | 次要文本 |
| **Text Tertiary** | `#718096` | 113, 128, 150 | 辅助文本 |
| **Border** | `#2D3748` | 45, 55, 72 | 分割线、边框 |

### 排版系统
```
标题 1 (Title Large):     28sp, 600 weight, Letter spacing 0.5px
标题 2 (Title Medium):    24sp, 600 weight, Letter spacing 0.5px
标题 3 (Title Small):     20sp, 600 weight, Letter spacing 0.5px
标签 (Label):             12sp, 600 weight, Letter spacing 1px, Uppercase
正文 (Body):              14sp, 400 weight
说明 (Caption):           12sp, 400 weight
代码 (Code):              11sp, 500 weight, Monospace (IBM Plex Mono)
```

### 字体
- **Display & Headers**: IBM Plex Sans
- **Body Text**: IBM Plex Sans
- **Monospace (数据)**: IBM Plex Mono
- **系统字体后备**: Roboto (Android系统默认)

### 间距系统 (DP)
- **XS**: 4dp
- **SM**: 8dp
- **MD**: 12dp
- **LG**: 16dp
- **XL**: 20dp
- **XXL**: 24dp
- **XXXL**: 32dp

### 圆角
- **Small**: 4dp
- **Medium**: 8dp
- **Large**: 12dp
- **Extra Large**: 16dp

### 阴影
```
Elevation 1:  0dp 2dp 8px rgba(0, 0, 0, 0.3)
Elevation 2:  0dp 8dp 24px rgba(0, 0, 0, 0.4)
Glow:         0dp 0dp 20px rgba(0, 217, 255, 0.15)
```

### 动画时长
- **快速**: 150ms (Ease-out)
- **标准**: 300ms (Cubic-bezier 0.4, 0, 0.2, 1)
- **缓慢**: 500ms (Ease-in-out)

---

## 📐 屏幕布局

### 1. 主界面 (MainActivity)
**尺寸**: 全屏  
**导航**: Bottom Navigation / Tab

**布局分区**:
```
┌─────────────────────────────┐
│ Header (56dp)               │ ← 标题栏 + 操作按钮
├─────────────────────────────┤
│                             │
│  Main Content (Flexible)    │ ← 设备列表/信息/数据
│  • 左侧滑动抽屉 (272dp)     │
│  • 中心内容区               │
│  • 右侧面板 (可选)          │
│                             │
├─────────────────────────────┤
│ Bottom Nav / FAB (56dp)     │ ← 快速操作
└─────────────────────────────┘
```

### 2. Header / ActionBar
- **高度**: 56dp (Material Design)
- **背景**: BG Secondary + 半透明白色 (6%)
- **边框**: 1dp solid Border color
- **阴影**: Elevation 1

**元素**:
- 左侧: 应用图标 (32x32dp) + 标题文本
- 右侧: 操作按钮 (扫描/连接/断开)
  - 按钮尺寸: 36x36dp (内容 24x24dp)
  - 间距: 8dp

### 3. 设备列表项 (Device Item)
**尺寸**: 全宽 - 16dp padding  
**高度**: 88dp  
**间距**: 8dp  

**布局**:
```
┌─────────────────────────────┐
│ ◆ Device Name (12sp, Bold)  │  ← 左侧指示条 (3dp)
│   MAC: XX:XX:XX:XX:XX:XX   │
│   RSSI: -45 dBm            │
└─────────────────────────────┘
```

**状态指示**:
- 连接中: 左边界 3dp 主色 + 背景 rgba(0,217,255,0.1)
- 未连接: 标准灰色边框
- 悬停: 边界色变主色 + 轻微缩放 (105%)

### 4. 设备信息卡片 (Device Info Panel)
**高度**: Auto (至少 200dp)  
**内容块间距**: 16dp  

**结构**:
```
┌─ 基本信息
│  设备名称    AC:DE:48:00:11:22
│  MAC地址     AC:DE:48:00:11:22
│  连接状态    ● 已连接
│  信号强度    -45 dBm
├─ 扩展信息
│  制造商数据  GlorySound Co.,Ltd
│  连接时长    2分35秒
│  服务数量    4
└─
```

**每行布局**:
```
[Label (12sp, Secondary)]  [Value (12sp Mono, Primary)]
```

### 5. 服务/特征列表 (Service Characteristic List)
**结构**: 树形展开

**服务项**:
- 高度: 72dp
- UUID: 12sp, 主色, Mono体
- 名称: 12sp, 次色
- 可展开: 点击展开特征列表

**特征项** (缩进):
- 高度: 56dp
- 左边距: 12dp
- 上边框: 2dp dotted Border color
- UUID: 10sp, 主色, Mono
- 属性: 9sp, 三级文本

### 6. 数据流面板 (Data Stream Console)
**高度**: 240dp (最小)  
**背景**: BG Primary + Grid pattern  
**边框**: 1dp solid Border  
**圆角**: 8dp

**日志行**:
```
[10:23:45]  ✓ 已连接到设备: HM-10
[10:23:46]  [发送] (HEX) 01A2B3C4
[10:23:47]  [接收] ACK
```

- 时间戳: 12sp, 三级文本, 最小宽80dp
- 消息: 11sp, Mono体
  - 成功: 主绿色
  - 错误: 主红色
  - 信息: 次蓝色
  - 警告: 警告黄

### 7. 数据发送面板 (Send Data)
**高度**: Auto (100+dp)

**布局**:
```
[格式选择] [特征选择]  ← Spinner
[────────────────────────]  ← EditText
[发送]  ← Button
```

- 格式选择: 104dp 宽
- 特征选择: 120dp 宽
- EditText: 剩余宽度
- 发送按钮: 80dp 宽, 高度44dp
- 间距: 8dp

### 8. 状态指示器 (Status Indicator)
**尺寸**: 8x8dp  
**圆角**: 50% (圆形)  
**位置**: 文本左侧, 间距 8dp

**动画**:
- 扫描中: pulse 动画 (scale 1.0 → 1.2, opacity 1 → 0.5, 1.5s)
- 已连接: 静态, 纯绿色
- 未连接: 静态, 纯红色

### 9. 按钮样式

**主按钮 (Primary)**:
- 高度: 44dp
- 内容: 8px (vertical) 16px (horizontal)
- 背景: 线性渐变 Primary → Primary Dark
- 文本: 12sp Bold Uppercase, 黑色
- 圆角: 6dp
- 阴影: Elevation 2
- 悬停: 发光效果 rgba(0,217,255,0.4)
- 禁用: opacity 0.5, no interaction

**次按钮 (Secondary)**:
- 高度: 44dp
- 内容: 8px (vertical) 16px (horizontal)
- 背景: BG Tertiary 半透明 (80%)
- 边框: 1dp solid Border
- 文本: 12sp 500 Uppercase, 主色
- 圆角: 6dp
- 悬停: 边界变主色 + 背景变 rgba(0,217,255,0.08)

### 10. 右侧面板 (Sidebar Right)
**宽度**: 280dp (Tablet) / 隐藏 (Phone)  
**内容**: 上下排列卡片

**卡片**:
- 背景: BG Secondary 60% opacity
- 边框: 1dp solid Border
- 圆角: 8dp
- 阴影: Elevation 1
- 内边距: 12dp

**卡片内容行**:
```
[Label (12sp, Secondary)]  [Value (12sp, Primary)]
```

---

## 🎬 交互设计

### 手势
- **点击**: 波纹涟漪效果 (Android Material Ripple)
- **长按**: 显示上下文菜单
- **滑动**: 侧滑导航

### 转场动画
- **进入屏幕**: Fade In (300ms)
- **列表项**: Staggered slide in (150ms 延迟递增)
- **弹出窗口**: Zoom in + Fade (200ms)

### 反馈
- **成功**: 绿色提示 + 轻微缩放反馈
- **错误**: 红色提示 + 震动 (10ms)
- **加载**: 脉冲动画
- **禁用**: 降低不透明度 (50%) + 禁用光标

---

## 📦 可交付物清单

### 资源文件 (res/)
```
drawable/
├── ic_app_logo.svg (32x32 - 512x512)
├── ic_bluetooth.svg
├── ic_signal.svg
├── ic_close.svg
├── ic_menu.svg
├── bg_device_item.xml (shape drawable)
├── bg_button_primary.xml
└── bg_button_secondary.xml

values/
├── colors.xml (所有颜色定义)
├── dimens.xml (所有尺寸定义)
├── styles.xml (主题样式)
└── strings.xml (文本字符串)

values-night/
├── colors.xml (深色主题配置)

layout/
├── activity_main.xml
├── fragment_device_list.xml
├── fragment_device_info.xml
├── fragment_services.xml
├── fragment_data_stream.xml
├── item_device.xml
├── item_service.xml
├── item_characteristic.xml
└── dialog_send_data.xml
```

---

## 🔧 实现建议

### Material Design 3 集成
```gradle
dependencies {
    implementation 'com.google.android.material:material:1.11.0'
}
```

### 主题配置
```xml
<style name="Theme.BLEDebugger" parent="Theme.Material3.Dark">
    <item name="colorPrimary">@color/primary</item>
    <item name="colorOnPrimary">@color/on_primary</item>
    <item name="colorPrimaryContainer">@color/primary_container</item>
    <item name="colorOnPrimaryContainer">@color/on_primary_container</item>
    <item name="colorSecondary">@color/secondary</item>
    <item name="colorTertiary">@color/tertiary</item>
    <item name="colorError">@color/error</item>
    <item name="android:statusBarColor">@color/bg_primary</item>
    <item name="android:navigationBarColor">@color/bg_secondary</item>
</style>
```

### 适配策略
- **手机 (SW < 600dp)**: 单列布局, 隐藏右侧面板
- **平板 (SW >= 600dp)**: 三列布局
- **横屏**: 优化宽度分配

---

## 📐 切图规格

### 密度倍数 (DPI)
| 密度 | DPI | 倍数 | 典型设备 |
|-----|-----|------|--------|
| ldpi | 120 | 0.75x | 少数老设备 |
| **mdpi** | 160 | 1x | 基准 |
| hdpi | 240 | 1.5x | 4.7"手机 |
| xhdpi | 320 | 2x | 5-5.5"手机 |
| xxhdpi | 480 | 3x | 6"以上手机 |
| xxxhdpi | 640 | 4x | 大屏设备 |

### 图标尺寸 (mdpi 基准)
| 用途 | 尺寸 (mdpi) | 导出规格 |
|-----|-----------|--------|
| App Icon | 48x48 | 48/72/96/144/192/256 |
| Toolbar Icon | 24x24 | 18/24/36/48/72 |
| Status Icon | 16x16 | 12/16/24/32/48 |
| Splash | 512x512 | 1x/1.5x/2x/3x/4x |

---

## ✅ 质量检查清单

- [ ] 所有文本可读性检查 (WCAG AA 标准)
- [ ] 夜间模式适配完整
- [ ] 所有屏幕方向支持
- [ ] 触摸目标最小 48x48dp
- [ ] 性能优化 (png 压缩, 无过度动画)
- [ ] 不同分辨率截图验证
- [ ] 深色主题对比度验证

---

## 📞 设计联系信息

- 配色方案: 工业风格青蓝深色主题
- 目标用户: 开发者, 技术人员
- 平台: Android 7.0+ (API 24+)
- 最小屏幕: 4.7 inches
- 推荐: 使用 Material Design 3 组件库
