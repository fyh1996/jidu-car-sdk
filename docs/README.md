# docs 目录说明

| 路径 | 内容 |
|------|------|
| [`site/`](site/index.html) | 在线使用文档（HTML、`api-index.json`、`llms.txt`、静态资源） |
| [`protocol/`](protocol/) | 车机协议原文（CAP / 地图 Markdown，开发与文档整理的依据） |

本地预览站点：

```shell
cd site && python3 -m http.server 8080
```

浏览器打开 <http://127.0.0.1:8080/index.html>。仓库 `docs/index.html` 会跳转到 `site/`。

GitHub Pages 从 `/docs` 发布时：

- 站点根：<https://fyh1996.github.io/jidu-car-sdk/>
- 正文：<https://fyh1996.github.io/jidu-car-sdk/site/index.html>
- AI 索引：<https://fyh1996.github.io/jidu-car-sdk/llms.txt>（与 `docs/llms.txt` 同步维护）
- API JSON：`site/api-index.json`（`docs/api-index.json` 为指向它的符号链接）