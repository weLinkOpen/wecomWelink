# WeLink 企微接入套件 · 2026.12.10

从 [SDK 与示例源码归档](https://github.com/weLinkOpen/wecomWelink/archive/refs/heads/main.zip)下载。首次接入看 [快速开始](docs/QUICKSTART.md)，自动回复看 [完整案例](examples/websocket-echo/README.md)。

本仓库包含四语言 SDK、128 项普通 HTTP 操作与 3 项流式入口、22 种事件文档、OpenAPI 和本地模拟测试。它是企微套件版本，不是服务端部署版本；并不表示已向语言包仓库发布，也不表示已经创建 GitHub Release 标签。

事件回放受服务端保留与可见性限制；发送成功不代表对方已读，超时写请求需要核对结果。媒体和原消息令牌遵守实例绑定和有效期，不能作为永久存储。

维护与构建见 [tools](tools/README.md)，接口与手机实测边界保留在 [API](docs/API.md) 和[媒体说明](docs/MEDIA.md)。
