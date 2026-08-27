# 发布到 JetBrains Marketplace 清单

## 一、发布前必须修复的问题

### 1. 修复插件图标（⚠️ 必须）

当前 `src/main/resources/icons/adb_tools.svg` 存在两个问题：

- IDE 运行时报告 `ToolWindow icons should be 13x13, but got: 1x1`
- SVG 内部坐标超出 `viewBox="0 0 13 13"` 范围（如 `y="14"`、`x="13.5"`），导致渲染失败

**修复要求：**
- ToolWindow icon：13×13 px，所有图形元素必须在 viewBox 内
- Action icon（菜单图标）：16×16 px
- 参考规范：https://plugins.jetbrains.com/docs/intellij/work-with-icons-and-images.html

### 2. 更新 DESCRIPTION.md（⚠️ 必须）

当前描述中提到了已删除的功能（Wi-Fi ADB、Logcat streaming），需要与实际功能保持一致。
新增功能也需补充：
- Show Current App Package
- Uninstall Current App
- Dump UI Hierarchy

### 3. 更新 CHANGELOG.md（建议）

补充实际发布内容，删除描述中已不存在的功能条目。

---

## 二、账号与证书准备

### 1. 注册 JetBrains 账号

前往 https://plugins.jetbrains.com 登录或注册，然后在个人中心创建 **Organization**（即使是个人开发者也建议创建）。

### 2. 获取发布 Token

路径：登录后 → 右上角头像 → **Tokens** → **Generate new token**

生成后保存，只显示一次。

### 3. 生成签名证书（可选但推荐）

JetBrains 从 2021 年起要求插件签名。执行以下命令生成自签名证书：

```bash
./gradlew signPlugin
```

首次运行前需先生成密钥对：

```bash
# 生成私钥
openssl genrsa -out private.pem 4096

# 生成证书链（自签名，有效期10年）
openssl req -newkey rsa:4096 -keyout chain_key.pem -x509 -days 3650 -out chain.pem -subj "/C=CN/ST=Beijing/O=LiXiaoniu/CN=ADB Plugin Tools"
```

---

## 三、配置环境变量

`build.gradle.kts` 已配置好从以下环境变量读取，发布前在终端设置：

```bash
export PUBLISH_TOKEN="perm:xxxxxxxx"           # JetBrains Marketplace token
export CERTIFICATE_CHAIN="$(cat chain.pem)"    # 证书链内容
export PRIVATE_KEY="$(cat private.pem)"        # 私钥内容
export PRIVATE_KEY_PASSWORD=""                  # 私钥密码（无密码则留空）
```

也可以写入 `~/.zshrc` / `~/.bash_profile` 永久保存。

---

## 四、构建与验证

```bash
# 1. 完整构建并打包
./gradlew buildPlugin

# 产物路径：build/distributions/AdbPluginTools-1.0.0.zip

# 2. 签名（需要上面的环境变量）
./gradlew signPlugin

# 签名后产物：build/distributions/AdbPluginTools-1.0.0-signed.zip
```

---

## 五、发布

### 方式 A：手动上传（第一次发布必须走这里）

1. 打开 https://plugins.jetbrains.com/manage → **Add new plugin**
2. 上传 `build/distributions/AdbPluginTools-1.0.0-signed.zip`
3. 填写：
   - **Category**：`Developer Tools`
   - **Tags**：`android`、`adb`、`debugging`
4. 提交后等待人工审核（通常 1~3 个工作日）

### 方式 B：Gradle 自动发布（第一次之后）

```bash
./gradlew publishPlugin
```

发布渠道由版本号决定：
- `1.0.0` → `default`（稳定渠道）
- `1.0.0-beta` → `beta`（测试渠道）

---

## 六、版本更新流程

每次发新版本：

1. 修改 `gradle.properties` 中的 `pluginVersion`
2. 更新 `CHANGELOG.md`（如有新功能也更新 `DESCRIPTION.md`）
3. 运行 `./gradlew buildPlugin signPlugin`
4. 运行 `./gradlew publishPlugin`

---

## 七、审核常见拒绝原因

| 原因 | 解决方式 |
|------|---------|
| 图标尺寸不符 | 修复 SVG，确保渲染尺寸正确 |
| 描述过短或质量低 | DESCRIPTION.md 补充使用场景、截图 |
| 插件启动报错 | 用 `./gradlew runIde` 完整测试后再提交 |
| 依赖的插件未声明 | 检查 plugin.xml 的 `<depends>` |
| since-build 范围过窄 | `pluginSinceBuild` 设置合理范围 |
