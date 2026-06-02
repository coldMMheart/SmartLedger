# 常见问题

## 1. PowerShell 提示 profile.ps1 无法加载

如果看到类似错误：

```text
无法加载文件 C:\Users\ASUS\Documents\WindowsPowerShell\profile.ps1
```

这是 PowerShell 执行策略阻止加载个人配置文件。它通常不影响项目文件本身。Codex 执行命令时会尽量使用不加载 profile 的方式。

## 2. 本机没有 Gradle

本项目不要求在 Windows 全局安装 Gradle。Docker 镜像里已经包含 Gradle。使用：

```powershell
docker compose run --rm app gradle build
```

或者生成 Wrapper 后使用：

```powershell
docker compose run --rm app ./gradlew build
```

## 3. java 和 javac 版本不一致

当前曾发现本机 `java` 是 1.8，而 `javac` 是 21。Android 项目使用 Docker 构建时不受这个问题影响，因为容器里固定使用 JDK 17。

如果使用 Android Studio，需要确保 Android Studio 使用的 JDK 版本兼容 Android Gradle Plugin。

## 4. Docker 下载 Android SDK 很慢

第一次构建 Docker 镜像会下载 Android Command Line Tools、Platform SDK 和 Build Tools，耗时可能较长。下载完成后会缓存，后续构建会快很多。

如果 Docker Hub 拉取基础镜像失败，例如：

```text
failed to fetch anonymous token
connectex: A connection attempt failed
```

说明 Docker 当前访问 Docker Hub 不稳定。可以稍后重试，或给 Docker Desktop 配置可用的镜像加速服务。本项目代码本身不依赖某个特殊镜像，Dockerfile 使用的是标准 `gradle:8.7-jdk17`。

## 5. Room 提示需要启用 AndroidX

Room 属于 AndroidX 库。如果构建时报错：

```text
android.useAndroidX property is not enabled
```

需要在 `gradle.properties` 中加入：

```properties
android.useAndroidX=true
```

本项目已经配置好这个选项。

## 6. Windows 没有 yes 命令

Linux / Docker 中可以用：

```bash
yes | sdkmanager --licenses
```

Windows PowerShell 没有内置 `yes` 命令。如果在 Windows 上临时安装 Android SDK，可以用多行 `y` 输入接受许可证。项目正式推荐还是用 Docker 执行构建。

## 7. 本机临时 Android SDK

为了验证项目已经能编译，本次在 `.docker-cache/android-sdk` 临时安装了 Android SDK，并生成了 `local.properties`。

`local.properties` 记录的是本机路径，例如：

```properties
sdk.dir=D:/.../.docker-cache/android-sdk
```

这个文件不应该提交到 Git，因为每个人电脑上的 SDK 路径都不一样。
