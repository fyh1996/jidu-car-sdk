# docs 目录说明

| 路径 | 内容 |
|------|------|
| [`index.html`](index.html) | 站点首页 |
| [`site/`](site/index.html) | 在线使用文档（HTML、`api-index.json`、`llms.txt`、静态资源） |
| [`protocol/`](protocol/) | 车机协议原文（CAP / 地图 Markdown，开发与文档整理的依据） |

本地预览站点（首页和文档一起）：

```shell
cd docs && python3 -m http.server 8080
```

浏览器打开 <http://127.0.0.1:8080/> 看首页，<http://127.0.0.1:8080/site/index.html> 看文档。只预览文档时，仍可在 `site/` 里起服务。

GitHub Pages 从 `/docs` 发布时：

- 首页：<https://fyh1996.github.io/jidu-car-sdk/>
- 正文：<https://fyh1996.github.io/jidu-car-sdk/site/index.html>
- AI 索引：<https://fyh1996.github.io/jidu-car-sdk/llms.txt>（与 `docs/llms.txt` 同步维护）
- API JSON：`site/api-index.json`（`docs/api-index.json` 为指向它的符号链接）