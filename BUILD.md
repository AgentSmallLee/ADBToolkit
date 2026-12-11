# 打包发布流程

## 本地安装验证（无需签名）

在项目根目录执行：

```bash
./gradlew buildPlugin
```

默认使用 `/Applications/Android Studio Preview.app`。安装路径不同时，传入
`-PandroidStudioPath="/Applications/Android Studio.app"` 等实际路径。
构建工具为 Gradle 9.5.0、IntelliJ Platform Gradle Plugin 2.20.1、Kotlin 2.4.0。
首次构建需要下载 Gradle、构建插件和编译依赖。

当前版本的安装包为 `build/distributions/ADBToolkit-1.0.0.zip`。
本地验证只需执行 `buildPlugin`，不需要签名证书、发布 Token 或 `publishPlugin`。

安装步骤：

1. 打开 Android Studio 的 **Settings → Plugins**。
2. 点击齿轮菜单中的 **Install Plugin from Disk…**，选择生成的 ZIP。
3. 按提示重启 IDE。
4. 连接已开启 USB 调试的设备，打开 **Tools → SmallLee ADB Toolkit → Debugging → Export Logcat…**。
5. 先选择“全部缓存”验证导出，再用设备日志中的时间验证“指定时间之后”；输入 `04-31 10:00:00.000` 等非法时间验证校验提示。

默认保存到用户主目录，导出成功后可通过通知中的“打开所在目录”查看文件。

## 改动后打包（不发布）

```bash
# 1. 关闭 runIde 启动的沙盒 IDE（否则 buildSearchableOptions 会因多实例报错）

# 2. 打包 + 签名
CERTIFICATE_CHAIN="$(cat secrets/chain.pem)" \
PRIVATE_KEY="$(cat secrets/private.pem)" \
PRIVATE_KEY_PASSWORD="" \
./gradlew buildPlugin signPlugin
```

产物：`build/distributions/ADBToolkit-<version>-signed.zip`

---

## 打包 + 发布到 Marketplace

```bash
# 1. 修改版本号（每次发布必须递增）
# 编辑 gradle.properties，更新 pluginVersion = x.x.x

# 2. 更新 CHANGELOG.md，补充本次改动内容

# 3. 关闭沙盒 IDE

# 4. 打包、签名、发布
CERTIFICATE_CHAIN="$(cat secrets/chain.pem)" \
PRIVATE_KEY="$(cat secrets/private.pem)" \
PRIVATE_KEY_PASSWORD="" \
PUBLISH_TOKEN="perm:xxxxxxxx" \
./gradlew buildPlugin signPlugin publishPlugin
```

---

## 注意事项

- 默认使用 `/Applications/Android Studio Preview.app` 构建；安装路径不同时可传入 `-PandroidStudioPath="实际安装路径"`。
- `secrets/` 目录已加入 `.gitignore`，私钥不会被提交
- 沙盒 IDE（`./gradlew runIde`）运行期间**不能执行打包**，两者都会启动 Android Studio，只能同时运行一个实例
- 版本号格式：稳定版用 `1.0.0`，测试版用 `1.0.0-beta`（发布渠道由版本号自动决定）
