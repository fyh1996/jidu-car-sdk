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
    implementation 'com.github.fyh1996:jidu-car-sdk:2.1.0'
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
2. 提交并打 tag（示例：`git tag 2.0.0 && git push github 2.0.0`）。
3. GitHub Actions 会构建测试并附 `sdk-release.aar` 到 Release。
4. 在 [jitpack.io](https://jitpack.io/#fyh1996/jidu-car-sdk) 查看该 tag 的构建状态（首次可点 *Get it* 触发）。

## 车况和控车

`CapConnection` 显式绑定 `com.jidu.capservice.CapService`。连上之后：

- `session.readSignals(...)` 或 `session.readBulk()` 批量读信号。超过 15 个会分段再合并。
- `session.status()` 按语义动作读电量、续航、门窗、灯光等。取值用返回对象的 `text()` / `number()`。
- `session.control()` 写车门、儿童锁、车窗、外部灯光和自动远光。布尔开关下发 `"1"` / `"0"`。
- `session.cameraPhoto()` 获取指定摄像头的一张照片，再下载返回的 JPEG。
- `session.dvr()` 行车记录仪：CAP 读 U 盘/配置、订阅 DVR 信号，并在 `ROBOCAM` / `la_urgentmedia` 目录只读列举录像文件（与拍照 API 分开）。见 `docs/protocol/行车记录仪接入.md`。
- `session.subscribe(signal, type, listener)` 登记变化。退出时 `unsubscribe`，再 `unbind`。

读和写都会等到车机返回，不要在主线程调用。回调在主线程，里面不要做耗时工作。`ErrCode` 为 `"0"` 才算成功；批量读时某一路还要看 `ErrJson`。

## 地图导航

地图 APK 导出三个无权限服务，都能在同一个进程里同时绑定。

### MapService（`IMapBinder`）

`MapConnection` 显式绑定 `com.jidu.map.voice.service.MapService`。连上之后先 `setClientId(包名)`，再 `setGuidanceListener`。剩余距离的展示文案用 `guidance()`，导航过程中的米和秒在监听器的 `onRemainInfoUpdated`。定位用 `lastPoint()`，终点用 `endPoint()`，途经点用 `wayPoints()`。

查询返回空串时，解析方法给出 null，不要再当 JSON 解析。页面退出时 `unbind`，会话会反注册监听。

### VoiceService（`IVoiceBinder`，127 个事务）

`VoiceConnection` 绑定 `com.jidu.map.voice.service.VoiceService`。覆盖面比 `IMapBinder` 大得多：缩放、全屏、离线地图、收藏、历史、路线偏好、路况、播报、限行、途经点、剩余红绿灯、下一条路、限速、补能、回家/去公司、泊车状态。

两个坑：监听器注册要求引擎就绪，未就绪时**静默失效**，要先查 `getEngineStatus()` 或监听引擎状态后重试；事务 39 `getCurrentSpeedLimit()` 服务端硬编码返回 0，真实限速读事务 76。

### MapAPIService（八模块 / 109 个事务）

`MapApiSession` 绑定 `com.jidu.map.mapservice.MapAPIService`。这是功能最完整的一条通道：强类型 Parcelable 参数、专用监听器、`MSResult` 结构化返回。`getAPIBinder(模块名)` 是二级网关，取到 8 个模块：

| 模块 | 事务 | 用途 |
|---|---:|---|
| `IMapGuidanceService` | 47 | 导航状态、路况、转向、安全设施、行程总结 |
| `IMapSearchService` | 17 | 联想词、区域、POI 详情、逆地理、周边、沿途搜索 |
| `IMSMapView` | 13 | 视图状态、日志、收藏 |
| `IMSEventManager` | 11 | 按事件类型订阅 |
| `IMapLocationService` | 8 | 定位、区县、TCAM 定位 |
| `IMSMapAPIProxy` | 9 | 网关、版本登记、命令通道 |
| `IMSMapInitService` | 2 | 引擎初始化状态 |
| `IMSNoaService` | 2 | NOA 消息 |

**摄像头坐标只有这条路有**：`guidance().addGuideInfoListener(...)` 监听器事务 20 的 `MSForwardCameraInfo.position`（`MSGeoPoint`，四套坐标系），或主动查事务 25 `getRouteSafetyInfoList(int)`。`IMapBinder` 的 `IGuidanceListener` 事务 14 服务端是空实现，永远不派发。

接入顺序上先调 `MapApiSession.registerVersion(包名)` 登记协议版本，再使用带 `MSToken` 的方法——服务端按调用方 pid 查登记版本决定 Token 读几个字段，不登记会回退到地图 APK 自己的版本，两端形状可能不一致。

阻塞查询走 5 秒硬超时，不要放主线程；回调在主线程。写操作（`startGuidance` / `sendCommand`）会改变实车导航状态。

## 许可

[Apache License 2.0](LICENSE)。
