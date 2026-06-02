# Docker 学习记录

## 1. Docker 在本项目中的作用

Docker 用来固定“构建环境”。构建环境指的是编译 App 时需要的工具集合，例如：

- JDK 17：编译 Java 代码。
- Android SDK：编译 Android App。
- Gradle：执行构建任务。

Docker 不负责 Android Studio 图形界面、模拟器和真机调试。这些仍然在 Windows 宿主机上完成。

## 2. Dockerfile 是什么

`Dockerfile` 是镜像说明书。它告诉 Docker：

1. 从哪个基础镜像开始。
2. 安装哪些系统工具。
3. 下载并安装 Android SDK。
4. 默认进入哪个目录。

本项目使用 `gradle:8.7-jdk17` 作为基础镜像，因为它已经包含 Gradle 和 JDK 17。

## 3. docker-compose.yml 是什么

`docker-compose.yml` 用来保存较长的 Docker 运行参数。本项目把当前目录挂载到容器的 `/workspace`，这样容器里执行构建时可以看到项目代码。

## 4. 常用命令

构建镜像：

```powershell
docker compose build
```

进入容器查看环境：

```powershell
docker compose run --rm app bash
```

生成 Gradle Wrapper：

```powershell
docker compose run --rm app gradle wrapper --gradle-version 8.7
```

构建项目：

```powershell
docker compose run --rm app ./gradlew build
```

执行单元测试：

```powershell
docker compose run --rm app ./gradlew test
```

清理构建产物：

```powershell
docker compose run --rm app ./gradlew clean
```

## 5. 本次实际遇到的问题

执行：

```powershell
docker compose build
```

时，Docker Hub 拉取基础镜像 `gradle:8.7-jdk17` 失败，错误核心是匿名 token 获取连接超时。这不是 Android 项目代码错误，而是 Docker Hub 网络访问问题。

临时验证方式是：

1. 直接从 Gradle 官网下载 Gradle 8.7。
2. 使用本机 JDK 21 生成 Gradle Wrapper。
3. 直接从 Google 下载 Windows 版 Android Command Line Tools。
4. 在 `.docker-cache/android-sdk` 中安装 Android SDK。
5. 写入本机专用 `local.properties`。
6. 执行 `.\gradlew.bat build --no-daemon`。

这些临时文件不会提交到 Git。正式开发仍推荐 Docker 构建，因为 Dockerfile 能固定环境。

## 6. 新手需要理解的词

- 镜像：一份固定好的环境模板。
- 容器：由镜像启动出来的临时运行环境。
- 挂载：把电脑上的项目目录映射到容器里。
- Gradle 缓存：下载过的依赖会保存起来，下次构建更快。
