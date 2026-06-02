# SmartLedger 智能记账助手

SmartLedger 是一个 Android 原生 Java 单机记账 App。第一版先实现手动记账、自动规则分类、待分类确认、多账本和周 / 月 / 年统计。

这个项目同时作为学习项目维护详细文档：不仅写代码，也记录开发流程、技术选择、文件结构、调试方法和常见问题。

## 当前版本

- 形态：Android 单机 App
- 语言：Java
- 数据库：Room + SQLite
- 构建环境：Docker 固定 JDK 17、Android SDK、Gradle
- 调试方式：Windows 宿主机 Android Studio / 模拟器 / 真机

## 快速运行

第一次使用 Docker 构建镜像：

```powershell
docker compose build
```

生成或更新 Gradle Wrapper：

```powershell
docker compose run --rm app gradle wrapper --gradle-version 8.7
```

构建 App：

```powershell
docker compose run --rm app ./gradlew build
```

如果在 Windows PowerShell 里 `./gradlew` 权限或换行异常，可以在容器中使用：

```powershell
docker compose run --rm app gradle build
```

当前项目已经生成 Gradle Wrapper。本机 Android SDK 配置正确时，也可以直接运行：

```powershell
.\gradlew.bat build --no-daemon
```

构建成功后，Debug APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 文档入口

- [项目计划](docs/project-plan.md)
- [开发进度](docs/progress.md)
- [Docker 学习记录](docs/docker-guide.md)
- [Android 新手说明](docs/android-guide.md)
- [数据模型](docs/data-model.md)
- [功能实现说明](docs/feature-notes.md)
- [常见问题](docs/troubleshooting.md)
