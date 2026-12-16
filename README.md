<div align="center">
    
<img src="assets/logo.svg" width="76" alt="WeLink 企业微信">

# WeLink · 企业微信 API 与多语言 SDK

**企微消息收发、客户与群聊、客户朋友圈、媒体文件及实时事件推送。**

128 个 HTTP 接口 · 3 个流式入口 · 22 种事件 · Python / Node.js / Go / Java

[**开始接入**](docs/QUICKSTART.md) · [**下载 SDK 与示例**](https://github.com/weLinkOpen/wecomWelink/archive/refs/heads/main.zip) · [**个微版**](https://github.com/weLinkOpen/welink)

<sub>企业微信 API · 企微协议 · 企业微信 SDK · WeCom API · 企业微信机器人 · 消息推送 · 客户联系人 · 客户群管理</sub>

</div>

---

## 这是什么

WeLink 将企业微信的登录、消息、联系人、客户群、朋友圈及媒体能力整理为 HTTP API。本仓库提供**企微接入文档、四语言 SDK 和可运行案例**；网关服务端与底层协议程序由服务部署提供。

扫码登录企微后，程序通过 API 发送请求，通过 WebSocket 或 Webhook 接收事件。路径统一为 `/v1`，字段采用 `snake_case`，错误响应附带 `request_id`。

这是企微专用套件。成员、联系人、群和企业 ID 均用十进制字符串；接口及消息结构与[个微版](https://github.com/weLinkOpen/welink)有区别，不能直接替换 SDK 后沿用原参数。

## 仓库内容

| 目录 | 内容 |
| --- | --- |
| `sdk/` | Python、Node.js、Go、Java 客户端源码，用于调用企微 HTTP API |
| `examples/` | 扫码登录、自聊、Webhook 验签和 WebSocket 收消息/回复案例 |
| `docs/` | 接口请求与响应、回调字段、OpenAPI 及接入教程 |
| `tools/` | SDK 方法与文档生成、覆盖检查和打包工具 |
| `tests/` | 使用本地模拟 HTTP/WebSocket 服务的验证代码 |

下载按钮获取的是这套 **SDK、示例与文档源码**。企微平台后端、管理前端和底层协议程序不在本仓库；运行接入示例需要自行配置可用的 API 服务地址和密钥。

## 能做什么

| 模块 | 能力 |
| --- | --- |
| 实例与登录 | 创建实例、扫码与六位验证码登录、状态查询、重连、退出、额度解锁与删除恢复 |
| 消息 | 文本、富文本、引用、图片、视频、语音、文件、大文件、表情、链接、位置、名片、小程序、转发与撤回 |
| 媒体 | 文件直接上传、视频封面、原图、下载与缩略图、大文件下载地址 |
| 会话与通讯录 | 会话查询与已读、企业联系人、同事、外部联系人增量同步、搜索与好友申请、备注及标签 |
| 群聊 | 群资料、成员与增量变动、入群邀请、群公告、管理员、群主、成员权限及置顶消息 |
| 客户朋友圈 | 文字、图片与视频、列表与详情、评论、点赞、删除 |
| 收藏与群发任务 | 按接口限制提交已验证内容；查询群发规则、素材、待发送任务与状态 |
| 推送与额度 | Webhook 配置和验签、账号级 WebSocket、SSE、历史事件、流量扩容 |

支持类型、具体限制、缓存建议、枚举取值及响应字段见[接口参考](docs/API.md)。底层权限、账号状态、企业设置和内容类型会影响结果；接口已接入不代表每项操作都已做过手机端验收。

## 五分钟上手

已有在线企微实例时：

```powershell
$env:WELINK_BASE_URL='https://api.example.com'
$env:WELINK_API_KEY='填写自己的API Key'
$env:WELINK_ACCOUNT_ID='acc_自己的实例ID'
python examples/python/1_quickstart.py
```

脚本确认实例在线后，给当前企微自己发一条文字。也支持创建实例、显示二维码并提交验证码，详见[快速开始](docs/QUICKSTART.md)。

```python
from welink_wecom import WeLink

wx = WeLink(api_key="key_example", base_url="https://api.example.com")
account = wx.account_get("acc_example")
own_wxid = account["profile"]["wxid"]
wx.messages_text("acc_example", to=own_wxid, content="你好，WeLink 企微")
```

## 四语言 SDK

HTTP SDK 不需要第三方运行时库，每种语言都覆盖 **131 项公开操作**。WebSocket 的两个方法生成连接地址，实际连接使用[四语言接收示例](examples/websocket/README.md)；SSE 方法返回事件迭代流。

| 语言 | SDK | 最低版本 | 发送文字 |
| --- | --- | --- | --- |
| Python | [源码与用法](sdk/python/README.md) | 3.8 | `wx.messages_text(account_id, to=own_wxid, content="你好")` |
| Node.js | [源码与用法](sdk/node/README.md) | 18 | `wx.messages.text(accountId, {to: ownWxid, content: '你好'})` |
| Go | [源码与用法](sdk/go/README.md) | 1.21 | `wx.MessagesText(ctx, accountID, welink.M{...})` |
| Java | [源码与用法](sdk/java/README.md) | JDK 11 | `wx.messagesText(accountId, Map.of(...))` |

SDK 返回普通接口的 `data`，错误保留业务 code、HTTP 状态和 request_id。SDK 不自动重发写请求，避免超时后的重复发送。

## 收到消息再回复：完整案例

[WebSocket 收消息并回复](examples/websocket-echo/README.md)包括安装、配置、启动、去重、断线游标恢复，以及本地 HTTP/WebSocket 模拟集成测试。

```text
指定测试联系人发送 /ping
  → 企业微信收到消息
  → WeLink 推送 message.received
  → 程序核对实例、数字会话 ID、self 与去重状态
  → HTTP messages.text 回复 pong
  → 保存已处理状态和游标
```

其他示例：[Python](examples/python) · [Node.js](examples/node) · [Go](examples/go) · [Java](examples/java) · [四语言 WebSocket](examples/websocket/README.md)。

## 用 AI 开发自己的功能

不会写代码也可以从[企微 AI 接入指南](docs/AI_INTEGRATION.md)开始：准备平台地址、API Key 和实例 ID，把企微 OpenAPI、SDK 与示例交给 AI，再按步骤验证收发。指南提供可复制的需求模板，以及去重、游标、数字 ID 和超时处理要求。

## 企微接入时重点看

- **验证码**：`account.captcha` 的 `fields.code` 是六位数字字符串，`012345` 不能转成整数。
- **数字 ID**：成员、客户和群 ID 都用字符串，不使用个微的文件传输助手或群后缀判断。
- **文件**：直接上传；视频封面使用 `thumbnail`。小程序新封面按 `original=true` 原图上传，压缩图可能发送成功但没有封面。
- **引用与转发**：使用平台消息 ID 或受支持的原消息引用；转发目标是否群组由后台识别。
- **增量同步**：外部联系人保存 seq，群成员保存 version，并处理 removed 标志，避免频繁全量轮询。
- **推送**：同一实例按配置选择 Webhook 或 WebSocket。Webhook 重试不占每日主动接口次数，收到推送后主动下载、回复等调用会计数。

[消息、媒体与增量同步](docs/MEDIA.md) · [事件字段](docs/WEBHOOK.md) · [错误码](docs/ERRORS.md) · [OpenAPI](docs/openapi.json)

## 开发与验证

```bash
python tools/refresh_docs.py
python tools/check_reference.py
python -m pip install -r examples/websocket/python/requirements.txt
python -m unittest discover -s tests -p 'test_*.py'
node --test tests/*.test.mjs
go -C sdk/go/welink test ./...
```

完整 Java、WebSocket 和跨语言检查见[维护说明](tools/README.md)与 [GitHub Actions](.github/workflows/sdk-check.yml)。测试使用本地模拟服务，不需要生产密钥。未向 PyPI、npm 或 Maven 发布包，请使用仓库源码或固定提交。

## 可申请试用与长期维护

**可申请试用，先验证接入效果，再决定是否使用。项目长期维护，持续更新接口、SDK 与接入案例。**

适用用途：合法合规的接口对接、消息通知、客户服务和业务系统集成。申请试用时请说明实际业务场景。

> 禁止用于黑灰产及违法违规业务，包括色情、赌博、诈骗、洗钱、非法交易及恶意骚扰等。一经发现并核实，永久封禁相关平台账号及实例，停止提供服务。

<div align="center">

<a href="https://qm.qq.com/q/Tl63AoN4ku"><img src="assets/qq-contact-3871905248.svg" width="280" alt="WeLink QQ 联系二维码"></a>

QQ：**3871905248** · [点击添加](https://qm.qq.com/q/Tl63AoN4ku)

</div>

SDK 与示例按 [MIT License](LICENSE) 提供。服务接入请使用自己的可用账号、额度与 API Key。
