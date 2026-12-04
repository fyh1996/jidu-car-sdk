# jidu-car-sdk

极越车机上的车况、控车和地图导航客户端。协议以 `docs/protocol/车况与控车接入.md` 和 `docs/protocol/地图导航接入.md` 为准。这是一个 Android library，`minSdk` 30。

- 源码：https://github.com/fyh1996/jidu-car-sdk
- 文档：https://fyh1996.github.io/jidu-car-sdk/site/index.html · AI 索引：[llms.txt](https://fyh1996.github.io/jidu-car-sdk/llms.txt)

极越名称、标识和「创造汽车机器人新物种」归上海集度汽车有限公司所有。本仓库是独立的车机接入客户端。

车况走 `com.jidu.capservice`，地图走 `com.jidu.map`。库的 `AndroidManifest` 已经声明 `CAP_SERVICE`、定位权限，以及这两个包的查询。

## 依赖接入

推荐通过 [JitPack](https://jitpack.io) 从 GitHub 拉取 release 构件（与前端 `npm install` 类似，Android 侧用 Gradle 坐标）。

**1. 仓库**（Gradle 8+，`settings.gradle.kts` 示例）：

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Groovy `settings.gradle` 则在 `repositories` 中增加 `maven { url 'https://jitpack.io' }`。

**2. 依赖**（`app/build.gradle`）：

```gradle
dependencies {
    implementation 'com.github.fyh1996:jidu-car-sdk:1.1.0'
}
```

版本号与 [GitHub Releases](https://github.com/fyh1996/jidu-car-sdk/releases) / 仓库 tag 一致（可带或不带 `v` 前缀，与 JitPack 上该 tag 保持一致即可）。发新版时在 `gradle.properties` 调整 `VERSION_NAME`，打 tag 并 push，JitPack 会按 tag 构建。

**备选**

| 方式 | 适用场景 |
|------|----------|
| [Release 附件 AAR](https://github.com/fyh1996/jidu-car-sdk/releases) | 内网、不便访问 JitPack |
| `implementation files('libs/sdk-release.aar')` | 离线集成 |
| `include ':sdk'` 引入本仓库子模块 | 需改 SDK 源码联调 |

Maven 坐标（`maven-publish` 生成）：`io.github.fyh1996:jidu-car-sdk:<版本>`。后续若上架 Maven Central，group 已按 GitHub 命名空间预留；Java API 包名仍为 `com.jidu.carsdk`。

## 构建

需要 JDK 17 和已安装的 Android SDK 35。在工程根目录写 `local.properties`：

```properties
sdk.dir=/path/to/android-sdk
```

然后：

```shell
export JAVA_HOME=/path/to/jdk-17
./gradlew :sdk:assembleRelease
```

本地验证发布构件：

```shell
./gradlew :sdk:publishToMavenLocal
```

## 发版（维护者）

1. 更新 `gradle.properties` 中的 `VERSION_NAME`。
2. 提交并打 tag（示例：`git tag 1.1.0 && git push origin 1.1.0`）。
3. GitHub Actions 会构建测试并附 `sdk-release.aar` 到 Release。
4. 在 [jitpack.io](https://jitpack.io/#fyh1996/jidu-car-sdk) 查看该 tag 的构建状态（首次可点 *Get it* 触发）。

## 车况和控车

`CapConnection` 显式绑定 `com.jidu.capservice.CapService`。连上之后：

- `session.readSignals(...)` 或 `session.readBulk()` 批量读信号。超过 15 个会分段再合并。
- `session.status()` 按语义动作读电量、续航、门窗、灯光等。取值用返回对象的 `text()` / `number()`。
- `session.control()` 写车门、儿童锁、车窗、外部灯光和自动远光。布尔开关下发 `"1"` / `"0"`。
- `session.cameraPhoto()` 获取指定摄像头的一张照片，再下载返回的 JPEG。
- `session.subscribe(signal, type, listener)` 登记变化。退出时 `unsubscribe`，再 `unbind`。

读和写都会等到车机返回，不要在主线程调用。回调在主线程，里面不要做耗时工作。`ErrCode` 为 `"0"` 才算成功；批量读时某一路还要看 `ErrJson`。

## 地图导航

`MapConnection` 显式绑定 `com.jidu.map.voice.service.MapService`。连上之后先 `setClientId(包名)`，再 `setGuidanceListener`。剩余距离的展示文案用 `guidance()`，导航过程中的米和秒在监听器的 `onRemainInfoUpdated`。定位用 `lastPoint()`，终点用 `endPoint()`，途经点用 `wayPoints()`。

查询返回空串时，解析方法给出 null，不要再当 JSON 解析。页面退出时 `unbind`，会话会反注册监听。

## 许可

[Apache License 2.0](LICENSE)。
