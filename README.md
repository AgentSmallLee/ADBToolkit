# SmallLee ADB Toolkit

## 插件简介

**SmallLee ADB Toolkit** 将常用的 ADB（Android Debug Bridge）命令集成到 Android Studio 的菜单中，无需离开 IDE 即可完成设备管理、应用安装卸载、截图录屏、调试设置等操作。

- **插件 ID：** `com.smalllee.adbtoolkit`
- **当前工程版本：** `1.0.0`，尚未发布的改动见 [CHANGELOG.md](CHANGELOG.md)
- **兼容范围：** IntelliJ Platform build `233` 及以上，需要安装 Android 插件；构建配置未设置兼容版本上限，具体 IDE 版本需安装验证
- **前提条件：** 安装 Android SDK Platform-Tools，打开 IDE 项目；设备已开启 USB 调试并完成授权，或已通过 ADB 连接模拟器/无线设备
- **项目地址：** https://github.com/AgentSmallLee/ADBToolkit

## 功能总览

所有功能位于 **Tools → SmallLee ADB Toolkit**。

| 菜单 | 功能 |
|------|------|
| Devices | 查看设备列表、获取前台应用包名、重启设备 |
| Application | 安装 APK、卸载应用、清除应用数据，以及对前台应用执行重装/卸载/清除数据 |
| Debugging | 生成 Bug Report、导出 Logcat、设置/清除等待调试器的应用 |
| Screen Capture | 截图、录屏、导出 UI 层级 |
| Shell & Server | 查看顶层 Activity、终止/重启 ADB 服务 |

详细操作见下文，也可查看 [使用指南](SmallLee%20ADB%20Toolkit%20使用指南.md)；构建与发布说明见 [BUILD.md](BUILD.md)。

---

## 安装方式

### 方式一：从 JetBrains Marketplace 安装（推荐）

1. 打开 Android Studio
2. 进入 **Settings → Plugins → Marketplace**
3. 搜索 **SmallLee ADB Toolkit**（发布并通过插件市场审核后可搜索）
4. 点击 **Install**，安装完成后重启 IDE

### 方式二：从本地 ZIP 文件安装

1. 获取插件包：本地构建产物为 `ADBToolkit-<version>.zip`，签名产物为 `ADBToolkit-<version>-signed.zip`，均可从磁盘安装
2. 打开 Android Studio
3. 进入 **Settings → Plugins**
4. 点击齿轮图标 ⚙ → **Install Plugin from Disk...**
5. 选择下载好的 `.zip` 文件
6. 重启 IDE 
   ![从本地 ZIP 安装（旧版截图）](https://fe-static.hongsong.club/upload/image/2026-4-17/插件本地安装-1776440642228.png)

安装成功后，顶部菜单栏 **Tools** 菜单末尾会出现 **SmallLee ADB Toolkit** 子菜单。

### 本地构建安装包

在项目根目录执行：

```bash
./gradlew buildPlugin
```

默认使用本机的 `/Applications/Android Studio Preview.app`。安装路径不同时指定实际路径：

```bash
./gradlew buildPlugin -PandroidStudioPath="/Applications/Android Studio.app"
```

当前版本产物为 `build/distributions/ADBToolkit-1.0.0.zip`，本地安装无需签名或发布 Token。项目使用 Java 17 工具链、Gradle 9.5.0、Kotlin 2.4.0 和 IntelliJ Platform Gradle Plugin 2.20.1。

---

## 多设备支持

需要指定设备的命令仅选择 ADB 状态为 `device` 的设备或模拟器；多台可用设备时弹出选择对话框，只有一台时直接使用，没有可用设备时显示提示。`offline` 和 `unauthorized` 的设备不会进入选择列表。

查看设备列表、终止和重启 ADB 服务不需要选择设备。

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

- **对应命令：** `adb shell dumpsys activity activities`（解析 `mCurrentFocus` 或 `mFocusedApp`）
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

自动检测前台应用 → 确认重装 → 从设备拉取 APK → 覆盖安装。全程无需手动输入包名。

- **对应命令：** `adb shell pm path <包名>` → `adb pull` → `adb install -r`
- **使用场景：** 使用设备上当前安装的 APK 重新安装应用；`install -r` 保留已有应用数据，清除数据请使用 **Clear Current App Data**
- **适用范围：** 当前实现按单个 APK 路径处理，未提供 split APK 的多包重装支持

#### 8. Uninstall Current App — 卸载当前应用

自动检测前台应用并卸载，执行前会弹出确认对话框。

- **对应命令：** `adb uninstall <包名>`

#### 9. Clear Current App Data — 清除当前应用数据

自动检测前台应用并清除其数据，执行前会弹出确认对话框。

- **对应命令：** `adb shell pm clear <包名>`
- **注意：** 此操作不可逆

---

### 三、Debugging（调试）

#### 10. Take Bug Report... — 生成 Bug 报告

弹出保存文件对话框，将设备的完整 Bug 报告保存为 `.zip` 文件。

- **对应命令：** `adb bugreport <保存路径>`
- **超时时间：** 300 秒
- **默认文件名：** `bugreport_<时间戳>.zip`
- **使用场景：** 收集系统日志、设备状态等信息用于问题排查

#### 11. Export Logcat... — 导出 Logcat 日志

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

#### 12. Set Debug App (-w)... — 设置调试应用

设置指定应用在下次启动时暂停并等待调试器连接。会自动检测前台应用包名并预填到输入框中（可手动修改）。

- **对应命令：** `adb shell am set-debug-app -w <包名>`
- **使用场景：** 调试应用启动阶段的代码，需要在 Application.onCreate() 等早期阶段设断点时

#### 13. Clear Debug App — 清除调试应用设置

清除之前通过 `Set Debug App` 设置的调试标记，设备不再等待调试器。无需确认，直接执行。

- **对应命令：** `adb shell am clear-debug-app`

---

### 四、Screen Capture（屏幕捕获）

#### 14. Take Screenshot... — 截图

捕获设备当前屏幕并保存为 PNG 文件。

- **对应命令：** `adb exec-out screencap -p`
- **默认文件名：** `screenshot_<时间戳>.png`

#### 15. Start Screen Recording... — 录屏

先选择电脑上的保存路径，再开始录制设备屏幕。录制过程中显示通知气泡，点击 **Stop Recording** 停止录制并将 MP4 拉取到所选路径。即使录制已达到时间上限，也需要点击该按钮完成文件拉取。

- **对应命令：** `adb shell screenrecord /sdcard/adb_screenrecord.mp4`
- **最长录制时间：** 180 秒
- **输出格式：** MP4
- **使用场景：** 录制操作步骤用于 Bug 复现或演示

#### 16. Dump UI Hierarchy... — 导出 UI 层级

导出当前屏幕的 UI 控件树，保存为 XML 文件。

- **对应命令：** `adb shell uiautomator dump` → `adb pull`
- **默认文件名：** `window_dump_<时间戳>.xml`
- **使用场景：** 分析界面布局结构、定位 UI 自动化测试的控件

---

### 五、Shell & Server（Shell 与服务）

#### 17. Show Top Activity — 显示顶层 Activity

显示当前设备前台的 Activity 名称，结果输出到 **ADB Output** 工具窗口。

- **对应命令：** `adb shell dumpsys activity activities`（提取 `mCurrentFocus` 或 `mFocusedApp`）
- **使用场景：** 快速确认当前显示的是哪个 Activity

#### 18. Kill ADB Server — 终止 ADB 服务

终止本机的 ADB 服务进程。

- **对应命令：** `adb kill-server`
- **使用场景：** ADB 连接异常时尝试重置

#### 19. Restart ADB Server — 重启 ADB 服务

先终止再启动 ADB 服务。

- **对应命令：** `adb kill-server` → 等待 500ms → `adb start-server`
- **使用场景：** ADB 连接异常、设备无法识别时使用

---

## 输出窗口

插件在 IDE 底部提供 **ADB Output** 工具窗口，用于显示命令输出结果（如设备列表、Top Activity 等）。该窗口在首次使用时自动激活。

---

## 常见问题

**Q: 提示找不到 ADB？**

A: 确保已安装 Android SDK Platform-Tools。插件依次尝试 IDE SDK 配置、`ANDROID_HOME`（未设置时使用 `ANDROID_SDK_ROOT`）、常见本机路径和系统 `PATH`。macOS 默认 SDK 路径为 `~/Library/Android/sdk/platform-tools/adb`；从 Dock 启动 IDE 时，请同时检查 IDE 能否获取到终端中的环境变量。

**Q: 执行命令无反应？**

A: 先打开 IDE 项目，再使用 **List Connected Devices** 确认设备状态。若显示 `unauthorized`，请在设备上接受 USB 调试授权；若显示 `offline`，请检查连接，必要时使用 **Restart ADB Server** 后重新连接。

**Q: 安装 APK 超时？**

A: 大型 APK 可能需要较长时间，默认超时为 120 秒。如果持续超时，请检查 USB 连接质量或尝试使用 WiFi ADB。

**Q: 为什么导出的 Logcat 不包含更早的日志？**

A: 导出读取设备当前的 Logcat 缓冲区，已被覆盖的日志无法恢复。“N分钟之内”按设备当前时间和时区计算；手动指定时间也应填写设备本地时间。

**Q: 重装当前应用后，为什么数据还在？**

A: 重装使用 `adb install -r`，会保留应用数据。需要清除登录状态、缓存和数据库时，使用 **Clear Current App Data**。
