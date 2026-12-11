# SmallLee ADB Toolkit 使用指南

## 插件简介

**SmallLee ADB Toolkit** 将常用的 ADB（Android Debug Bridge）命令集成到 Android Studio 的菜单中，无需离开 IDE 即可完成设备管理、应用安装卸载、截图录屏、调试设置等操作。

- **插件 ID：** `com.smalllee.adbtoolkit`
- **兼容版本：** Android Studio Jellyfish（2023.3）及更新版本
- **前提条件：** ADB 可通过 `$ANDROID_HOME/platform-tools/adb` 或系统 `PATH` 访问

---

## 安装方式

### 方式一：从 JetBrains Marketplace 安装（推荐）

1. 打开 Android Studio
2. 进入 **Settings → Plugins → Marketplace**
3. 搜索 **SmallLee ADB Toolkit**（发布并通过插件市场审核后可搜索）
4. 点击 **Install**，安装完成后重启 IDE

   ![插件市场安装（旧版截图）](https://fe-static.hongsong.club/upload/image/2026-4-17/hs%20adb%20tools-1776440444107.png)

### 方式二：从本地 ZIP 文件安装

1. 获取插件包：`ADBToolkit-<version>-signed.zip`
2. 打开 Android Studio
3. 进入 **Settings → Plugins**
4. 点击齿轮图标 ⚙ → **Install Plugin from Disk...**
5. 选择下载好的 `.zip` 文件
6. 重启 IDE 
   ![从本地 ZIP 安装（旧版截图）](https://fe-static.hongsong.club/upload/image/2026-4-17/插件本地安装-1776440642228.png)

安装成功后，顶部菜单栏 **Tools** 菜单末尾会出现 **SmallLee ADB Toolkit** 子菜单。

---

## 多设备支持

当连接了多台设备或模拟器时，执行任何需要指定设备的命令都会自动弹出设备选择对话框，选择目标设备后再执行操作。只连接一台设备时会自动跳过选择步骤。

---

## 功能说明

所有命令位于菜单：**Tools → SmallLee ADB Toolkit**

### 一、Devices（设备）

#### 1. List Connected Devices — 列出已连接设备

显示当前通过 ADB 连接的所有设备和模拟器列表，结果输出到底部的 **ADB Output** 工具窗口。

- **对应命令：** `adb devices -l`
- **使用场景：** 确认设备连接状态

#### 2. Show Current App Package — 显示当前应用包名

自动检测设备前台应用的包名并显示，点击对话框的 **Copy** 按钮可复制到剪贴板。

- **对应命令：** `adb shell dumpsys activity activities`（解析 `mCurrentFocus`）
- **使用场景：** 快速获取当前运行应用的包名，用于后续操作

#### 3. Reboot Device... — 重启设备

弹出对话框选择重启模式：

| 选项 | 说明 | 对应命令 |
|------|------|----------|
| Normal | 正常重启 | `adb reboot` |
| Recovery | 重启到恢复模式 | `adb reboot recovery` |
| Bootloader | 重启到 Bootloader | `adb reboot bootloader` |

---

### 二、Application（应用管理）

#### 4. Install APK... — 安装 APK

弹出文件选择器，选择本地 `.apk` 文件安装到设备上。支持覆盖安装。

- **对应命令：** `adb install -r <apk路径>`
- **超时时间：** 120 秒

#### 5. Uninstall App... — 卸载应用

弹出输入框，输入要卸载的应用包名。

- **对应命令：** `adb uninstall <包名>`

#### 6. Clear App Data... — 清除应用数据

弹出输入框，输入目标包名，清除该应用的所有数据（等同于在系统设置中"清除数据"）。

- **对应命令：** `adb shell pm clear <包名>`
- **注意：** 此操作不可逆，应用的登录状态、缓存、数据库等将全部清除

#### 7. Reinstall Current App — 重新安装当前应用

自动检测前台应用 → 从设备拉取 APK → 重新安装。全程无需手动输入包名。

- **对应命令：** `adb shell pm path <包名>` → `adb pull` → `adb install -r`
- **使用场景：** 快速重置应用到当前安装状态（保留 APK 版本，清除运行时状态）

#### 8. Uninstall Current App — 卸载当前应用

自动检测前台应用并卸载，执行前会弹出确认对话框。

- **对应命令：** `adb uninstall <包名>`

#### 9. Clear Current App Data — 清除当前应用数据

自动检测前台应用并清除其数据，执行前会弹出确认对话框。

- **对应命令：** `adb shell pm clear <包名>`
- **注意：** 此操作不可逆

---

### 三、Debugging（调试）

#### Export Logcat... — 导出 Logcat 日志

选择设备后，在导出弹窗中配置日志范围和保存目录：

- **日志范围：** 默认“指定时间之后”，也可选择“全部缓存”。
- **快捷范围：** 支持“5分钟之内”“10分钟之内”“15分钟之内”“30分钟之内”，以设备当前时间向前推相应分钟数作为起始时间，导出该时间点之后的日志，无需手动输入时间。
- **起始时间：** 指定时间时必填，严格使用 `MM-dd HH:mm:ss.SSS` 格式，例如 `12-08 10:00:00.000`；同时校验日期和时间是否合法，按设备本地时间填写。
- **字段显示：** 仅选择“指定时间之后”时显示起始时间输入框，其他范围隐藏该行；切换回来会保留已输入的时间。
- **对应命令：** `adb -s <设备序列号> logcat -d -v threadtime [-T "<起始时间>"]`，输出直接保存到电脑文件。
- **默认保存目录：** 当前用户主目录（macOS 为 `/Users/用户名/`），支持选择其他已存在且可写的目录。
- **文件名：** `logcat_<设备序列号>_<导出时间>_<随机后缀>.log`。
- **导出过程：** 在后台执行，支持取消，超时时间为 120 秒。成功后可点击通知中的“打开所在目录”。
- **无匹配日志、失败或取消：** 提示原因并清理临时文件，不生成最终日志文件。

这里只导出设备 logcat 缓冲区中仍保留的日志，保留时长取决于缓冲区容量和日志产生速度；已被覆盖的历史日志无法恢复。

#### 10. Take Bug Report... — 生成 Bug 报告

弹出保存文件对话框，将设备的完整 Bug 报告保存为 `.zip` 文件。

- **对应命令：** `adb bugreport <保存路径>`
- **超时时间：** 300 秒
- **默认文件名：** `bugreport_<时间戳>.zip`
- **使用场景：** 收集系统日志、设备状态等信息用于问题排查

#### 11. Set Debug App (-w)... — 设置调试应用

设置指定应用在下次启动时暂停并等待调试器连接。会自动检测前台应用包名并预填到输入框中（可手动修改）。

- **对应命令：** `adb shell am set-debug-app -w <包名>`
- **使用场景：** 调试应用启动阶段的代码，需要在 Application.onCreate() 等早期阶段设断点时

#### 12. Clear Debug App — 清除调试应用设置

清除之前通过 `Set Debug App` 设置的调试标记，设备不再等待调试器。无需确认，直接执行。

- **对应命令：** `adb shell am clear-debug-app`

---

### 四、Screen Capture（屏幕捕获）

#### 13. Take Screenshot... — 截图

捕获设备当前屏幕并保存为 PNG 文件。

- **对应命令：** `adb exec-out screencap -p`
- **默认文件名：** `screenshot_<时间戳>.png`

#### 14. Start Screen Recording... — 录屏

开始录制设备屏幕，录制过程中会在 IDE 右下角显示通知气泡，点击 **Stop Recording** 停止录制。

- **对应命令：** `adb shell screenrecord /sdcard/adb_screenrecord.mp4`
- **最长录制时间：** 180 秒
- **输出格式：** MP4
- **使用场景：** 录制操作步骤用于 Bug 复现或演示

#### 15. Dump UI Hierarchy... — 导出 UI 层级

导出当前屏幕的 UI 控件树，保存为 XML 文件。

- **对应命令：** `adb shell uiautomator dump` → `adb pull`
- **默认文件名：** `window_dump_<时间戳>.xml`
- **使用场景：** 分析界面布局结构、定位 UI 自动化测试的控件

---

### 五、Shell & Server（Shell 与服务）

#### 16. Show Top Activity — 显示顶层 Activity

显示当前设备前台的 Activity 名称，结果输出到 **ADB Output** 工具窗口。

- **对应命令：** `adb shell dumpsys activity activities`（提取 `mCurrentFocus`）
- **使用场景：** 快速确认当前显示的是哪个 Activity

#### 17. Kill ADB Server — 终止 ADB 服务

终止本机的 ADB 服务进程。

- **对应命令：** `adb kill-server`
- **使用场景：** ADB 连接异常时尝试重置

#### 18. Restart ADB Server — 重启 ADB 服务

先终止再启动 ADB 服务。

- **对应命令：** `adb kill-server` → 等待 500ms → `adb start-server`
- **使用场景：** ADB 连接异常、设备无法识别时使用

---

## 输出窗口

插件在 IDE 底部提供 **ADB Output** 工具窗口，用于显示命令输出结果（如设备列表、Top Activity 等）。该窗口在首次使用时自动激活。

---

## 常见问题

**Q: 提示找不到 ADB？**
A: 确保已安装 Android SDK Platform-Tools，并且 `ANDROID_HOME` 环境变量已正确设置，或者 `adb` 命令在系统 `PATH` 中可用。

**Q: 执行命令无反应？**
A: 检查设备是否已通过 USB/WiFi 连接并启用了 USB 调试。可以先使用 **List Connected Devices** 确认设备状态。

**Q: 安装 APK 超时？**
A: 大型 APK 可能需要较长时间，默认超时为 120 秒。如果持续超时，请检查 USB 连接质量或尝试使用 WiFi ADB。
