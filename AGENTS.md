# jidu-car-sdk — 给 AI / 代码助手的入口

集成或修改本 SDK 时，请优先阅读下列**公开、静态**资料（无需克隆即可抓取）：

| 资源 | URL |
|------|-----|
| **文档索引（llms.txt）** | https://fyh1996.github.io/jidu-car-sdk/llms.txt |
| **在线文档（HTML）** | https://fyh1996.github.io/jidu-car-sdk/site/index.html |
| **结构化 API（JSON）** | https://fyh1996.github.io/jidu-car-sdk/site/api-index.json |
| **源码仓库** | https://github.com/fyh1996/jidu-car-sdk |

## 必读约定（摘要）

- 运行在**极越车机**上，通过 Binder 访问 `com.jidu.capservice` 与 `com.jidu.map`，不是 HTTP API。
- 依赖安装：`implementation 'com.github.fyh1996:jidu-car-sdk:2.1.0'`（见文档 `#install`）。
- `CapResponse` 成功：`ErrCode == "0"`；地图 String 空串表示无数据，勿当 JSON 解析。
- 行车记录仪：`CapSession.dvr()` → `com.jidu.carsdk.dvr`（CAP + `ROBOCAM` 存档扫描），协议见 `docs/protocol/行车记录仪接入.md`。
- 同步查询阻塞，勿在主线程调用；回调在主线程。
- 控车写操作会改变实车状态，自动化测试前需人工确认环境。

完整术语、章节锚点与 176 个类的索引见 **llms.txt**。协议原文在仓库 `docs/protocol/`。