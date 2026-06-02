# 开发进度

## 阶段 1：项目初始化、Docker 环境和文档骨架

### 目标

从空目录创建 Android Java 项目，并规定统一开发环境。因为本机没有全局 Gradle，也没有发现 Android SDK，所以项目使用 Docker 作为标准构建环境。

### 已完成

- 创建 Gradle Android 项目结构。
- 创建 Dockerfile 和 docker-compose.yml。
- 生成 Gradle Wrapper。
- 创建新手文档目录。
- 选择 Room 作为本地数据库。
- 选择单 Activity V1 架构，降低第一版复杂度。
- 初始化 Git 仓库。

### 使用的技术

- Gradle：Android 项目的构建工具。
- Android Gradle Plugin：让 Gradle 能编译 Android App。
- Docker：提供固定版本 JDK、Android SDK 和 Gradle。
- Room：把 Java 类映射成本地 SQLite 表。

### 为什么这样做

第一版最重要的是做出能运行、能保存数据、能统计的完整闭环。单 Activity 可以减少页面跳转复杂度；Room 可以避免手写大量 SQL；Docker 可以让构建命令更可重复。

### 验证方式

```powershell
docker compose build
docker compose run --rm app gradle wrapper --gradle-version 8.7
docker compose run --rm app ./gradlew build
```

### 实际验证结果

- `docker compose build` 因 Docker Hub 匿名鉴权连接超时失败，属于基础镜像拉取网络问题。
- 已通过直接下载 Gradle 和 Android Command Line Tools 的方式，在本机缓存目录完成临时验证。
- `.\gradlew.bat build --no-daemon` 已构建成功。
- 已生成 Debug APK：`app/build/outputs/apk/debug/app-debug.apk`。

## 阶段 2：本地数据库和业务闭环

### 目标

实现账单、账本、分类、规则四类核心数据，并让新增账单时可以自动套用分类规则。

### 已完成

- 建立 Room Entity / DAO / Database。
- 建立 Repository 封装数据访问。
- 建立自动分类服务。
- 首次启动时写入默认账本和默认分类。

### 验证方式

运行 App 后：

1. 进入“新增”，输入商家和金额。
2. 如果分类选择“自动判断 / 待分类”，系统会尝试匹配规则。
3. 如果没有规则，账单显示为“待分类”。
4. 添加规则后，再新增同类商家会自动分类。

## 阶段 3：界面、规则和统计

### 目标

完成 V1 的可用界面：账单列表、新增 / 编辑、分类管理、规则管理、统计。

### 已完成

- 单 Activity 多视图切换。
- 动态生成表单、列表和统计结果。
- 支持新增、编辑、删除账单。
- 支持新增 / 删除分类。
- 支持新增 / 删除 / 启用禁用规则。
- 支持周 / 月 / 年统计。

### 当前限制

- V1 界面偏功能型，后续可以拆分为多个 Activity 或 Fragment。
- 分类删除只在没有账单引用时允许。
- 账本删除只允许删除没有账单和规则引用的非默认账本。
- 图表先用文字和进度条表达，复杂图表后续再加入。

## 阶段 4：手机试用反馈后的 V1.1 调整

### 目标

根据首次手机试用反馈，改进分类初始化、分类管理、自动分类规则和统计展示。

### 已完成

- App 第一次启动时不再直接创建默认分类，而是让用户选择：
  - 使用默认分类开始。
  - 从空分类开始，自己建立分类。
- 如果是旧版覆盖安装且还没有账单和规则，选择“从空分类开始”会清空旧版自动生成的默认分类。
- 分类管理改成可展开列表：
  - 平时只显示一级分类。
  - 点击“展开”后显示二级分类。
- 自动分类规则新增“匹配内容”：
  - 备注规则。
  - 商户规则。
- 新增账单时分类优先级调整为：
  - 先按备注规则匹配。
  - 备注未命中时，再按商户规则匹配。
  - 仍然未命中时，进入待分类。
- 统计页面调整为：
  - 先选择账本。
  - 再选择分类。
  - 再选择日 / 周 / 年。
  - 日统计显示上午、下午、晚上。
  - 周统计显示周一到周日。
  - 年统计显示 1 月到 12 月。
  - 柱状图用不同颜色表示不同分类。

### 使用的技术

- Room 数据库迁移：从版本 1 升级到版本 2，为自动分类规则增加 `matchField` 字段。
- 自定义 View：`StackedBarChartView` 用 Canvas 绘制堆叠柱状图。
- SharedPreferences：记录用户是否已经完成分类初始化选择。

### 验证方式

```powershell
.\gradlew.bat build --no-daemon
```

验证结果：构建成功，包含 Java 编译、Room 注解处理、单元测试、Lint 和 APK 打包。
