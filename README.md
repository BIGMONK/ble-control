# 妙控键鼠（BleControl）

将 Android 手机变成标准 **蓝牙 HID 复合键鼠与多媒体遥控器** 的应用，可直接控制 Windows、macOS、Android、iPadOS / iOS 等设备。基于 Android 原生 `BluetoothHidDevice` API 实现，**目标设备无需安装任何接收端软件或驱动**。

---

## 主要功能

### 1. 六大控制模式
- **触控板模式**
  - 单指移动光标（支持指针加速与亚像素余数累积）、单指轻触左键单击、双击按住拖拽、拖拽锁定
  - 双指轻触右键、双指滑动纵/横滚动（含惯性衰减滚动与自然滚动开关）
  - 双指捏合缩放（映射为跨平台 `ZOOM_IN` / `ZOOM_OUT`）
  - 三指轻触中键，三指上/下/左/右滑触发多任务、显示桌面与工作区切换
  - 右侧单指滚动条、底部物理左/中/右键、一键沉浸全屏模式与浮动手势胶囊提示
- **飞鼠模式**
  - 基于手机陀螺仪（`Sensor.TYPE_GYROSCOPE`）隔空移动光标
  - 支持采样周期（`dt`）归一化与 EMA 低通平滑滤波，兼容不同刷新率陀螺仪
  - 支持「按住激活」与「持续开启」双模式、静止零漂校准、灵敏度持久化与右侧滚轮条
- **无线键盘模式**
  - 顶部输入法快速发送框：支持 **剪贴板粘贴发送** 与 **`+↵` 发送后自动回车**（ASCII 字符直发）
  - 跨系统快捷工具条（复制、粘贴、剪切、撤销、全选、保存、切换窗口、截图、查找，按 `Win / Mac / Android / iPadOS` 自动切换 `Ctrl` / `Cmd`）
  - 竖屏支持「主键盘 / 功能键 F1-F12 与方向」双视图；**横屏自动切换为带 F1-F12、完整符号键与独立方向区的宽键盘**
  - 粘滞修饰键（`Ctrl / Alt / Shift / Win(Cmd)`）、主机 `CAPS` LED 状态回传与长按连发（`退格 / 方向键 / 空格 / Delete`）
- **小键盘模式**
  - 大尺寸数字小键盘、`NumLock` 状态同步与表格常用快捷操作（`Tab / = / 复制 / 粘贴`）
- **PPT 演示模式**
  - 演讲计时器（支持正计时与 `5 / 10 / 15` 分钟倒计时，剩余 1 分钟单次震动、超时双次震动提醒）
  - 大尺寸上/下一页按钮，支持物理音量键盲按翻页，连接后**后台通知栏也提供「上一页 / 下一页」快捷按钮**
  - 支持从头放映、当前页放映、黑屏（`B`）、白屏（`W`）、退出（`Esc`）、飞鼠激光笔（`Ctrl+L`）、画笔标注（`Ctrl+P`）与擦除（`E`），以及沉浸模式
- **多媒体模式**
  - 顶部系统快捷控制：锁屏、截图、多任务、桌面
  - 圆形五向方向盘（`上/下/左/右/OK`）与 `返回 / 主页 / 搜索 / ESC`
  - 媒体控制：上一曲、快退、播放/暂停（暂停态显示 `▶`，播放态显示 `⏸`，**长按可本地校准图标状态**）、快进、下一曲、停止
  - 静音（含状态高亮）、音量加减、亮度加减（支持长按连续调节）

### 2. 个性化设置与后台保活
- **三套主题实时切换**：深邃蓝灰、纯黑省电（AMOLED，适合暗室演讲）、浅色办公（状态栏图标自动适配明暗）
- **屏幕常亮**（默认开启）、**按键震动反馈**、**指针加速**、**自然滚动**、**灵敏度调节**与**启动自动回连上次设备**，均通过 `SharedPreferences` 持久化
- 使用 `connectedDevice` 类型前台服务保持蓝牙 HID 后台稳定运行

---

## 技术栈与环境要求

- **语言与 UI**：Kotlin + Jetpack Compose + Material 3
- **系统要求**：控制端手机需为 **Android 9.0（API 28）及以上**（`BluetoothHidDevice` API 要求）；飞鼠与激光笔功能需要设备具备陀螺仪传感器
- **构建配置**：`minSdk = 28`、`targetSdk = 35`、`compileSdk = 36`、JDK 17+

---

## 工程结构

```text
app/src/main/java/com/blecontrol/hid/
├── BleControlApp.kt                 # Application 单例持有 HidController
├── MainActivity.kt                  # 权限申请、主题/常亮/沉浸控制、音量键翻页与导航入口
├── hid/
│   ├── HidDescriptors.kt            # 复合 HID 报告描述符（鼠标 5B + 键盘 8B + 多媒体 4B）
│   ├── HidKeyCodes.kt               # USB HID 键码、Consumer Usage 与 ASCII 映射
│   ├── HidPacketBuilder.kt          # 报告组包、鼠标位移自动分包与跨系统快捷键映射
│   ├── HidState.kt                  # 连接状态、LED 状态与已配对设备模型
│   ├── HidController.kt             # BluetoothHidDevice 管理、线程安全发包与自动回连
│   └── BluetoothHidService.kt       # 前台保活服务与通知栏翻页/断开操作
├── input/
│   ├── DeltaAccumulator.kt          # 亚像素余数累积、指针加速曲线与 dt 归一化
│   └── AirMouseEngine.kt            # 陀螺仪飞鼠引擎与零漂校准
└── ui/
    ├── ControlViewModel.kt          # 模式、设置持久化、PPT 倒计时与多媒体状态管理
    ├── theme/Theme.kt               # 深邃蓝灰 / 纯黑省电 / 浅色办公三套主题
    ├── components/
    │   ├── TopStatusBar.kt          # 连接状态胶囊、目标系统切换与设置入口
    │   ├── ConnectionSheet.kt       # 蓝牙设备管理、开放被发现与系统蓝牙跳转
    │   ├── SettingsSheet.kt         # 主题、灵敏度、常亮、自动回连等设置面板
    │   └── TactileKeyButton.kt      # 触控按压缩放动画与长按连发组件
    └── screens/
        ├── TrackpadScreen.kt        # 触控板模式
        ├── AirMouseScreen.kt        # 飞鼠模式
        ├── KeyboardScreen.kt        # 无线键盘模式（含横屏宽键盘）
        ├── NumpadScreen.kt          # 小键盘模式
        ├── PptScreen.kt             # PPT 演示模式
        └── MediaScreen.kt           # 多媒体遥控模式
```

---

## HID 协议与按键映射

复合 HID 报告描述符包含 3 个 Report ID：
- **Report ID `1`（鼠标，5 字节）**：5 按键位图 + X / Y 相对位移（自动分包 `[-127, 127]`）+ 垂直滚轮 `Wheel` + 水平滚轮 `AC Pan`
- **Report ID `2`（键盘，8 字节输入 / 1 字节 LED 输出）**：修饰键字节 + 保留字节 + 6KRO 键码数组 + `NumLock / CapsLock / ScrollLock` LED 回传
- **Report ID `3`（Consumer Control，4 字节）**：支持 2 个并发 16-bit Consumer Usage

Android 目标系统下的多媒体顶部系统快捷键统一采用 **Consumer Page (`0x0C`)** 直发，避免老版本 MIUI 或手机端 HyperOS 对 PC 组合键（如 `Meta + L`）映射差异导致的失效或误触发：

| 按键 | Usage ID | 标准名称 | 按住时长 |
| :--- | :--- | :--- | :--- |
| 锁屏 | `0x0030` | `Power`（电源键） | `150ms` |
| 截图 | `0x0065` | `Snapshot`（快照 / 截屏） | `80ms` |
| 多任务 | `0x029F` | `AC Desktop Show All Windows`（全部窗口） | `80ms` |
| 桌面 | `0x0223` | `AC Home`（主页） | `36ms` |

---

## 构建、测试与安装

在项目根目录执行：

```powershell
# 运行单元测试并构建 Debug APK
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon

# 安装到已通过 ADB 连接的手机
adb install -r app\build\outputs\apk\debug\app-debug.apk

# 启动应用
adb shell am start -n com.blecontrol.hid/.MainActivity
```

生成的 APK 路径：`app/build/outputs/apk/debug/app-debug.apk`。

---

## 使用说明

1. **授权**：首次打开应用时，允许蓝牙（连接/扫描/广播）与通知权限。
2. **首次配对**：
   - 点击顶部状态栏打开「蓝牙设备连接」，点击 **「开放被发现」**；
   - 在目标电脑、平板或另一部手机的系统蓝牙中搜索并配对本机（显示名称为 `妙控键鼠 (BleControl)`）。
3. **连接与切换系统**：
   - 配对完成后，在应用连接面板点击目标设备即可连接（后续打开应用在开启「启动自动回连」时会自动尝试回连）；
   - 点击顶部右侧系统标签（`Win / Mac / Android / iPad/iOS`）可切换快捷键映射方案。
4. **控制与校准**：
   - 若多媒体页「播放/暂停」图标与目标设备实际播放状态相反（标准蓝牙 HID 不回传媒体播放元数据），**长按播放/暂停按钮**可仅翻转本地图标状态进行校准；
   - 飞鼠模式若出现缓慢漂移，点击右上角 **「校准」** 并保持手机静止约 1 秒即可消除零漂。

---

## 常见问题排查

1. **提示「注册蓝牙 HID 失败 / 同一时间仅允许一个蓝牙键鼠应用注册」**
   - Android 系统的 `BluetoothHidDevice` 全局同一时间只允许一个应用占用。若手机安装了其他蓝牙键鼠软件（如「妙妙触控」）或此前后台被系统锁屏清理导致占用残留，请先强行停止同类软件并**开关一次手机蓝牙**，再点击连接面板的 **「重试注册 HID」**。
2. **已配对设备连接后立刻断开（如部分平板/手机）**
   - 请确认**先在控制端打开本应用**（HID 服务已就绪），再在被控端系统蓝牙详情中确认已开启 **「输入设备」** 开关，必要时两端取消配对后重新配对并**从被控端主动点击连接**。
   - 若两端为同一品牌账号设备且存在跨屏协同/键鼠共享服务冲突，可尝试临时关闭系统的跨屏协同功能后重试。
3. **文本直输输入框无法发送中文**
   - 标准蓝牙 HID 键盘协议基于硬件扫描码，仅能直接发送英文、数字与常用符号；如需输入中文，请在目标设备切换至中文输入法后使用下方虚拟键盘拼写。
