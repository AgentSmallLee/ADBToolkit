# JetBrains Marketplace 插件发布填写说明

本文整理自 JetBrains Marketplace 上传插件页面中两张截图里涉及的字段，说明每一项的含义、什么时候选它、以及一般怎么填。

## 1. Vendor Details

这一部分不是在填插件本身，而是在填插件的发布者信息。

### Public Vendor Name

- 含义：发布者的公开显示名称。
- 用途：用户在 Marketplace 上看到的作者名、团队名或公司名。
- 一般怎么填：
  - 个人开发者：填你的名字、英文名、昵称或个人品牌名。
  - 团队/公司：填对外展示的公司名或团队名。
- 示例：
  - `SmallLee`
  - `Lee Studio`
  - `Acme Tech`

说明：
- 这是给用户看的名字，重点是容易识别。
- 可以和 Vendor ID 不一样。

### Vendor ID

- 含义：发布者的唯一标识。
- 用途：平台内部识别发布者，并生成 vendor 页面地址。
- 一般怎么填：
  - 建议使用稳定的英文、拼音或品牌缩写。
  - 尽量简短、固定、便于长期使用。
- 推荐写法：
  - `smalllee`
  - `lee-studio`
  - `acmetech`

说明：
- 更像“账号标识”或“slug”，不是展示给用户看的主标题。
- 尽量不要用中文、空格或随意变化的名字。

### Vendor Status

- 含义：发布者身份类型。
- 用途：用于合规展示，尤其和欧盟消费者保护信息相关。

可选项有两个：

#### Non-trader

- 含义：非经营者。
- 适合：
  - 个人业余开发
  - 免费开源项目
  - 非商业用途发布
  - 不以公司、工作室、职业经营身份发布

一般可理解为：
- “我只是个人开发者，不是以商业经营主体身份在卖这个插件。”

#### Trader

- 含义：经营者、商业发布者。
- 适合：
  - 公司、工作室、团队发布
  - 插件属于商业产品或商业服务的一部分
  - 你是以职业、业务、收费服务身份提供插件

一般可理解为：
- “我是以公司或商业经营主体身份发布这个插件。”

### Vendor Status 怎么选

- 如果你是个人开发者，插件只是自己做、免费分享、不是商业经营行为：选 `Non-trader`
- 如果你用公司名发布、插件收费、插件属于业务产品的一部分：选 `Trader`

## 2. Vendor Profile

这一项出现在第二张图里。

### Vendor Profile

- 含义：当前上传插件时使用哪个 Vendor。
- 用途：如果你已经创建过多个发布者身份，就从下拉框选择一个。
- 你截图里的值：`SmallLee`

一般怎么选：
- 如果你已经创建好发布者资料，直接选择对应的 Vendor。
- 如果还没有，就点 `Create new Vendor` 新建。

说明：
- 这个不是新填的自由文本，而是“从已有发布者资料里选择一个”。
- 如果你只有一个 Vendor，通常默认选它即可。

## 3. Plugin Details

这一部分是在填本次要上传的插件内容和展示信息。

### Plugin For IntelliJ-based IDEs

- 含义：插件适用的平台类型。
- 用途：告诉 Marketplace 这是给哪一类 JetBrains IDE 用的插件。
- 你截图中显示的是：`Plugin For IntelliJ-based IDEs`

一般怎么选：
- 普通 IntelliJ 平台插件，保持这个默认选项即可。
- 只有当你发布的是其他类型扩展，并且页面提供别的类型时，才改成对应项。

### Plugin file

- 含义：上传插件安装包。
- 支持格式：`.jar` 或 `.zip`
- 正确上传内容：
  - JetBrains 插件构建后的产物
  - 通常是 `build/distributions/xxx.zip`

常见做法：
1. 在项目里执行 `./gradlew buildPlugin`
2. 到 `build/distributions/` 找生成的 `.zip`
3. 上传这个 `.zip`

不要上传：
- 整个项目源码压缩包
- `src` 目录
- 普通导出的工程 zip

说明：
- 这里要上传的是 IDE 能识别并安装的插件包，不是源码备份。

### License

- 含义：插件的使用协议。
- 用途：告诉用户这个插件是否开源、能不能修改、能不能商用、有没有担保等。

常见选择：

#### MIT

- 适合：个人或团队开源项目，想尽量宽松地允许别人使用。
- 特点：宽松、常见、易理解。

#### Apache 2.0

- 适合：开源项目，且希望在专利授权等方面更规范。
- 特点：同样宽松，企业接受度较高。

#### GPL

- 适合：希望衍生作品继续以 GPL 方式开源。
- 特点：限制更强，不适合所有项目。

#### EULA / Proprietary / 自定义商业协议

- 适合：闭源插件、收费插件、公司内部或商业发布插件。
- 特点：不是开源协议，由你自己定义使用规则。

怎么选：
- 开源仓库公开发布：选与你仓库一致的协议，比如 `MIT` 或 `Apache 2.0`
- 不公开源码、保留商业权利：选 `EULA` 或类似专有协议

注意：
- Marketplace 中选择的 License，最好和仓库里的 `LICENSE` 文件保持一致。

### Source code URL

- 含义：插件源码地址。
- 用途：告诉用户插件源码放在哪里。

一般怎么填：
- 开源插件：填 GitHub、GitLab 或其他代码仓库地址
- 闭源插件：通常可以留空，或者按页面要求填写官网地址

示例：
- `https://github.com/yourname/your-plugin`
- `https://gitlab.com/yourteam/your-plugin`

说明：
- 如果你填的是源码地址，最好能真实访问到项目代码。
- 如果项目并不开源，就不要硬填源码仓库链接。

### Tags

- 含义：插件标签。
- 用途：方便用户搜索、分类和发现插件。

一般怎么选：
- 选和插件功能最相关的 3 到 5 个。
- 优先选用户会拿来搜索你插件的词。

示例：

如果你的插件和 AI 有关：
- `AI`
- `Productivity`
- `Code Tools`

如果是 Android 相关：
- `Android`
- `Kotlin`
- `Tools`

如果是 Git/VCS 相关：
- `Git`
- `VCS`
- `Productivity`

如果是主题或界面：
- `Theme`
- `UI`

注意：
- 不要为了曝光随便乱选无关标签。
- 标签越准确，越利于被真正需要的人找到。

## 4. 最常见的填写组合

### 场景一：个人开源插件

- Public Vendor Name：你的名字或昵称
- Vendor ID：稳定的英文标识，如 `smalllee`
- Vendor Status：`Non-trader`
- Vendor Profile：选择你已创建的个人 Vendor
- Plugin file：构建产物 `.zip`
- License：`MIT` 或 `Apache 2.0`
- Source code URL：你的 GitHub 仓库地址
- Tags：按功能选 3 到 5 个

### 场景二：个人闭源插件

- Public Vendor Name：你的名字、品牌名或昵称
- Vendor ID：固定英文标识
- Vendor Status：通常 `Non-trader`
- Vendor Profile：选择已创建的个人 Vendor
- Plugin file：构建产物 `.zip`
- License：`EULA` 或其他专有协议
- Source code URL：通常留空
- Tags：按功能选择

### 场景三：公司或商业插件

- Public Vendor Name：公司名或团队名
- Vendor ID：公司英文名、品牌缩写或固定标识
- Vendor Status：`Trader`
- Vendor Profile：选择公司对应 Vendor
- Plugin file：正式发布包 `.zip`
- License：商业协议、EULA 或与你业务一致的协议
- Source code URL：开源才填，否则一般不填
- Tags：选择业务和功能相关标签

## 5. 你这两张图里最容易填错的地方

### Plugin file

最容易错。

正确做法：
- 上传插件打包后的 `.zip` 或 `.jar`

错误做法：
- 上传源码 zip
- 上传整个项目目录压缩包
- 上传普通导出的工程文件

### License

第二容易错。

正确原则：
- 开源项目选与你仓库一致的开源协议
- 闭源项目不要乱选 `MIT`、`Apache 2.0`

### Vendor Status

容易在 `Non-trader` 和 `Trader` 间犹豫。

简单判断：
- 个人、免费、非商业：`Non-trader`
- 公司、收费、商业业务相关：`Trader`

## 6. 一句话速查

- `Public Vendor Name`：公开显示的发布者名字
- `Vendor ID`：发布者唯一标识
- `Vendor Status`：发布者是个人非经营者还是商业经营者
- `Vendor Profile`：选择已有的发布者身份
- `Plugin file`：上传插件安装包，不是源码
- `License`：选择插件使用协议
- `Source code URL`：源码仓库地址
- `Tags`：插件功能标签

## 7. 推荐的最小提交方案

如果你是个人开发者、当前只是正常发布一个个人插件，可以按下面填：

- Public Vendor Name：`SmallLee`
- Vendor ID：`smalllee`
- Vendor Status：`Non-trader`
- Vendor Profile：`SmallLee`
- Plugin file：项目构建产物 `.zip`
- License：
  - 开源：`MIT` 或 `Apache 2.0`
  - 闭源：`EULA`
- Source code URL：
  - 开源：填代码仓库
  - 闭源：留空
- Tags：按插件实际功能选 3 到 5 个

