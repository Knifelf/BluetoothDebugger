# Android BLE 蓝牙调试器 - 快速实现指南

## 📦 可交付资源清单

### 1. 颜色和尺寸资源
- ✅ `colors.xml` - 完整的配色体系 (主色、文本、背景、状态)
- ✅ `dimens.xml` - 间距、圆角、文本大小、组件高度等尺寸定义
- ✅ `styles.xml` - 主题、文本样式、按钮样式、卡片样式

### 2. Shape Drawable (矢量背景)
- ✅ `shape_button_primary.xml` - 主按钮背景
- ✅ `shape_button_secondary.xml` - 次按钮背景
- ✅ `shape_device_item.xml` - 设备列表项背景
- ✅ `shape_edittext.xml` - 输入框背景

### 3. SVG 图标 (可缩放到所有分辨率)
- ✅ `ic_bluetooth.svg` - 蓝牙符号
- ✅ `ic_signal.svg` - 信号强度图标
- ✅ `ic_app_logo.svg` - 应用LOGO

### 4. 布局文件
- ✅ `activity_main.xml` - 主活动布局（完整示例）
- ✅ `item_device.xml` - 设备列表项布局

### 5. 设计规范文档
- ✅ `android_ble_design_guide.md` - 完整的设计规范（本文件）

---

## 🚀 集成步骤

### Step 1: 创建项目资源目录结构
```
app/src/main/res/
├── drawable/
│   ├── ic_bluetooth.xml (转换 SVG -> VectorDrawable)
│   ├── ic_signal.xml
│   ├── ic_app_logo.xml
│   ├── shape_button_primary.xml
│   ├── shape_button_secondary.xml
│   ├── shape_device_item.xml
│   └── shape_edittext.xml
├── values/
│   ├── colors.xml
│   ├── dimens.xml
│   ├── styles.xml
│   └── strings.xml
├── values-night/
│   └── colors.xml (深色主题覆盖)
├── layout/
│   ├── activity_main.xml
│   ├── fragment_device_info.xml
│   ├── fragment_services.xml
│   ├── fragment_data_stream.xml
│   ├── item_device.xml
│   ├── item_service.xml
│   └── item_characteristic.xml
└── menu/
    ├── navigation_menu.xml
    └── bottom_nav_menu.xml
```

### Step 2: 导入颜色和尺寸文件

在 `app/src/main/res/values/` 下，复制以下文件：
- `colors.xml`
- `dimens.xml`
- `styles.xml`

### Step 3: 转换 SVG 为 Android VectorDrawable

使用 Android Studio 的资源导入工具：
1. 右键点击 `drawable` 文件夹
2. 选择 "New" → "Vector Asset"
3. 上传 SVG 文件，自动转换为 VectorDrawable XML

或手动转换（推荐）：
```bash
# 安装 SVGC 工具或使用在线转换器
# https://android-developers.googleblog.com/2016/02/android-studio-2-1-preview-new-tools.html
```

### Step 4: 添加布局文件

复制以下布局文件到 `app/src/main/res/layout/`：
- `activity_main.xml`
- `item_device.xml`

并根据需要创建其他布局：
- `fragment_device_info.xml`
- `fragment_services.xml`
- `fragment_data_stream.xml`

### Step 5: 修改 Manifest

```xml
<application>
    <activity
        android:name=".MainActivity"
        android:theme="@style/Theme.BLEDebugger"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
</application>
```

### Step 6: 更新 build.gradle

```gradle
dependencies {
    // Material Design 3
    implementation 'com.google.android.material:material:1.11.0'
    
    // AndroidX
    implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.drawerlayout:drawerlayout:1.2.0'
    
    // BLE 蓝牙库 (使用系统 API 或第三方库)
    // implementation 'com.github.liuguangqiang.BLE:ble-plugin:1.1.0'
}
```

---

## 📐 多分辨率适配指南

### 屏幕分类
```
Phone (< 600dp):
├── portrait:  single column
├── landscape: 2 columns
└── 隐藏右侧面板

Tablet (>= 600dp):
├── 3 列布局 (左 + 中 + 右)
└── 显示右侧面板
```

### 自适应布局配置文件

**res/values/dimens.xml** (Phone - default)
```xml
<dimen name="width_sidebar_left">272dp</dimen>
<dimen name="width_sidebar_right">0dp</dimen>
```

**res/values-sw600dp/dimens.xml** (Tablet)
```xml
<dimen name="width_sidebar_left">300dp</dimen>
<dimen name="width_sidebar_right">280dp</dimen>
```

**res/layout-land/activity_main.xml** (Landscape)
```xml
<!-- 优化的横屏布局 -->
```

---

## 🎨 自定义样式示例

### 创建自定义 Dialog
```java
public class SendDataDialog extends DialogFragment {
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity(), 
            R.style.ThemeOverlay_BLEDebugger_Dialog);
        
        builder.setTitle("发送数据")
               .setView(R.layout.dialog_send_data)
               .setPositiveButton("发送", ...);
        
        return builder.create();
    }
}
```

### 使用颜色和尺寸资源
```xml
<!-- 在布局中使用 -->
<TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:textSize="@dimen/text_label"
    android:textColor="@color/primary"
    android:padding="@dimen/spacing_lg" />
```

```java
// 在代码中使用
int primaryColor = ContextCompat.getColor(context, R.color.primary);
int spacing = getResources().getDimensionPixelSize(R.dimen.spacing_lg);
```

---

## 🔧 常见实现问题

### 问题 1: SVG 导入后显示不正常

**解决方案**：
- 使用 Android Studio 内置的 Vector Asset 导入工具
- 确保 SVG 使用相对单位（不要使用像素）
- 检查 viewBox 属性设置正确

### 问题 2: 夜间模式颜色不生效

**解决方案**：
1. 创建 `res/values-night/colors.xml`
2. 定义深色主题的颜色值
3. 确保 AndroidManifest.xml 启用夜间模式

```xml
<application android:usesCleartextTraffic="true" ...>
    <!-- 应用程序会自动使用 values-night/colors.xml -->
</application>
```

### 问题 3: 响应式布局在不同屏幕宽度显示异常

**解决方案**：
- 使用 ConstraintLayout 而不是 LinearLayout（更灵活）
- 创建 `values-sw600dp/` 配置文件夹
- 使用 `android:visibility` 和 `tools:visibility` 控制元素显示

```xml
<ImageView
    android:id="@+id/rightPanel"
    android:visibility="gone"
    tools:visibility="visible" />
```

### 问题 4: 按钮样式不应用

**解决方案**：
```xml
<!-- ✅ 正确方式（使用 style 引用） -->
<com.google.android.material.button.MaterialButton
    style="@style/Widget.BLEDebugger.Button.Primary"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content" />

<!-- ❌ 错误方式（直接使用 XML 属性） -->
<Button ... android:background="@drawable/shape_button_primary.xml" />
```

---

## 📱 测试检查清单

- [ ] 所有文字在 5.0" 和 6.5" 屏幕上可读
- [ ] 深色模式正确显示（使用模拟器夜间模式）
- [ ] 横屏方向布局正确
- [ ] 平板分辨率（7"-10"）显示三列布局
- [ ] 所有触摸目标最小 48x48dp
- [ ] 按钮和输入框反馈正常（波纹效果）
- [ ] 列表项展开/折叠动画流畅
- [ ] 图标在 ldpi 到 xxxhdpi 上显示清晰

---

## 🎯 性能优化建议

### 1. 图片优化
```gradle
dependencies {
    // WebP 格式支持
    implementation 'androidx.appcompat:appcompat:1.7.0'
}
```

### 2. 布局优化
- 避免深层嵌套 (最多 4 层)
- 使用 `<merge>` 减少 root 元素
- 用 `<include>` 复用布局

```xml
<merge xmlns:android="http://schemas.android.com/apk/res/android">
    <!-- 不会添加额外的 View 层 -->
    <TextView ... />
</merge>
```

### 3. 内存管理
```java
// 使用 VectorDrawable 而不是 PNG
Drawable drawable = AppCompatResources.getDrawable(context, R.drawable.ic_bluetooth);

// 设置正确的图片采样率
BitmapFactory.Options options = new BitmapFactory.Options();
options.inSampleSize = 2;
```

---

## 📚 进阶功能实现

### 实现数据流动画效果

```xml
<!-- res/anim/slide_in_left.xml -->
<set xmlns:android="http://schemas.android.com/apk/res/android">
    <translate
        android:fromXDelta="-100%p"
        android:toXDelta="0%p"
        android:duration="300"
        android:interpolator="@android:interpolator/decelerate_quint" />
    <alpha
        android:fromAlpha="0"
        android:toAlpha="1"
        android:duration="300" />
</set>
```

### 实现脉冲效果

```xml
<!-- res/anim/pulse.xml -->
<set xmlns:android="http://schemas.android.com/apk/res/android" android:repeatMode="reverse" android:repeatCount="infinite">
    <scale
        android:fromXScale="1.0"
        android:toXScale="1.2"
        android:fromYScale="1.0"
        android:toYScale="1.2"
        android:pivotX="50%"
        android:pivotY="50%"
        android:duration="1500" />
    <alpha
        android:fromAlpha="1.0"
        android:toAlpha="0.5"
        android:duration="1500" />
</set>
```

---

## 🔗 资源链接

- [Material Design 3 官方文档](https://m3.material.io)
- [Android 开发者指南](https://developer.android.com)
- [Material Components for Android](https://github.com/material-components/material-components-android)
- [蓝牙开发指南](https://developer.android.com/guide/topics/connectivity/bluetooth)

---

## 💬 设计定制建议

如需进一步定制（如改变配色、添加新功能等），建议：

1. **使用 Figma 进行高保真设计**
   - 导入所有 SVG 图标
   - 创建完整的设计系统
   - 生成交互原型

2. **创建组件库（Design System）**
   - 标准化所有组件
   - 保持设计一致性
   - 便于后续迭代

3. **性能测试**
   - 使用 Android Studio Profiler
   - 检测内存泄漏
   - 优化列表滚动性能

---

**设计完成日期**: 2026-04-24  
**版本**: 1.0  
**兼容版本**: Android 7.0 (API 24) 及以上
