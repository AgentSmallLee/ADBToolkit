# 打包发布流程

## 改动后打包（不发布）

```bash
# 1. 关闭 runIde 启动的沙盒 IDE（否则 buildSearchableOptions 会因多实例报错）

# 2. 打包 + 签名
CERTIFICATE_CHAIN="$(cat secrets/chain.pem)" \
PRIVATE_KEY="$(cat secrets/private.pem)" \
PRIVATE_KEY_PASSWORD="" \
./gradlew buildPlugin signPlugin
```

产物：`build/distributions/AdbPluginTools-<version>-signed.zip`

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

- `secrets/` 目录已加入 `.gitignore`，私钥不会被提交
- 沙盒 IDE（`./gradlew runIde`）运行期间**不能执行打包**，两者都会启动 Android Studio，只能同时运行一个实例
- 版本号格式：稳定版用 `1.0.0`，测试版用 `1.0.0-beta`（发布渠道由版本号自动决定）
