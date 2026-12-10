# WeLink 企微 Node.js SDK

Node.js 18+，HTTP SDK 使用内置 fetch，不需要 npm 运行依赖。从仓库引入 `welink.js`；套件未发布到 npm。

```javascript
import { WeLink, WeLinkError, verifyWebhook } from './welink.js'
const wx = new WeLink({ apiKey: process.env.WELINK_API_KEY, baseUrl: process.env.WELINK_BASE_URL })
const account = await wx.account.get(process.env.WELINK_ACCOUNT_ID)
await wx.messages.text(account.account_id, {to: account.profile.wxid, content: '你好'})
const image = await wx.media.image(account.account_id, './cover.jpg', {original:true})
const video = await wx.media.video(account.account_id, './clip.mp4', {thumbnail:'./cover.jpg'})
```

按接口分组调用：`messages.rich-text` → `wx.messages.richText`；下划线也转为驼峰。路径参数在前，其余请求参数使用最后的 opts 对象。文件参数在路径参数之后，以文件路径、Buffer、Uint8Array 或 Blob 传入。所有企微 ID 保持字符串。

普通接口返回 data。错误抛出 `WeLinkError`，包含 code、status、requestId；默认 30 秒超时，不自动重发。

```javascript
for await (const event of wx.platform.stream('acc_example')) console.log(event.event_id)
const url = wx.platform.userWebsocket({cursor:'evt_example'})
```

WebSocket 方法只构建 URL，实际连接见 [Node.js 示例](../../examples/websocket/node/client.mjs)，鉴权使用握手请求头。完整参数与响应见 [API](../../docs/API.md)。
