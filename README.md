# jidu-car-sdk

极越车机上的车况、控车和地图导航客户端。协议以 `docs/车况与控车接入.md` 和 `docs/地图导航接入.md` 为准。这是一个 Android library，`minSdk` 30。

- 源码：https://github.com/fyh1996/jidu-car-sdk
- 文档：https://fyh1996.github.io/jidu-car-sdk/

极越名称、标识和「创造汽车机器人新物种」归上海集度汽车有限公司所有。本仓库是独立的车机接入客户端。

车况走 `com.jidu.capservice`，地图走 `com.jidu.map`。库的 `AndroidManifest` 已经声明 `CAP_SERVICE`、定位权限，以及这两个包的查询。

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

## 车况和控车

`CapConnection` 显式绑定 `com.jidu.capservice.CapService`。连上之后：

- `session.readSignals(...)` 或 `session.readBulk()` 批量读信号。超过 15 个会分段再合并。
- `session.status()` 按语义动作读电量、续航、门窗、灯光等。取值用返回对象的 `text()` / `number()`。
- `session.control()` 写车门、儿童锁、车窗、外部灯光和自动远光。布尔开关下发 `"1"` / `"0"`。
- `session.subscribe(signal, type, listener)` 登记变化。退出时 `unsubscribe`，再 `unbind`。

读和写都会等到车机返回，不要在主线程调用。回调在主线程，里面不要做耗时工作。`ErrCode` 为 `"0"` 才算成功；批量读时某一路还要看 `ErrJson`。

## 地图导航

`MapConnection` 显式绑定 `com.jidu.map.voice.service.MapService`。连上之后先 `setClientId(包名)`，再 `setGuidanceListener`。剩余距离的展示文案用 `guidance()`，导航过程中的米和秒在监听器的 `onRemainInfoUpdated`。定位用 `lastPoint()`，终点用 `endPoint()`，途经点用 `wayPoints()`。

查询返回空串时，解析方法给出 null，不要再当 JSON 解析。页面退出时 `unbind`，会话会反注册监听。

## 许可

[Apache License 2.0](LICENSE)。
