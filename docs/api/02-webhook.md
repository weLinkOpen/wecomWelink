[接口目录](../API.md) · [首页](../../README.md)

<a id="group-1"></a>

## 消息推送

- [`webhook.list` · Webhook 配置列表](#webhook-list)
- [`webhook.create` · 新增 Webhook 配置](#webhook-create)
- [`webhook.update` · 修改 Webhook 配置](#webhook-update)
- [`webhook.test` · 测试 Webhook 配置](#webhook-test)
- [`account.webhook_binding` · 选择 Webhook 配置](#account-webhook_binding)
- [`webhook.bind_accounts` · 批量选择 Webhook 配置](#webhook-bind_accounts)
- [`account.webhook` · 设置 Webhook](#account-webhook)
- [`webhook.delete` · 删除 Webhook 配置](#webhook-delete)
- [`platform.events` · 事件列表](#platform-events)
- [`platform.websocket` · WebSocket 事件推送](#platform-websocket)
- [`platform.user_websocket` · 账号级 WebSocket 推送](#platform-user_websocket)
- [`platform.stream` · 事件流](#platform-stream)

<a id="webhook-list"></a>

### Webhook 配置列表 · `webhook.list`

`GET /v1/webhooks`

列出独立维护的 Webhook 配置、已绑定企业微信及 push_status 推送状态（正常、异常、暂停、熔断、检测中），包含最近结果和下次检测时间。密钥仅返回是否设置。

#### 请求参数

无需业务参数。

#### 响应参数

<details><summary>展开 data 响应字段（14 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | Webhook 配置列表 |
| `items[]` | object | 配置 |
| `items[].webhook_id` | string | Webhook 配置 ID |
| `items[].name` | string | 配置名称 |
| `items[].url` | string | 接收地址 |
| `items[].has_secret` | boolean | 是否已设置签名密钥；不返回密钥明文 |
| `items[].events` | array | 订阅事件；空数组表示全部 |
| `items[].events[]` | string |  |
| `items[].account_ids` | array | 已绑定实例 ID |
| `items[].account_ids[]` | string |  |
| `items[].bound_count` | integer | 绑定实例数量 |
| `items[].created_at` | string | 创建时间 RFC3339 |
| `items[].push_status` | object | 列表接口提供的投递健康状态；字段随熔断阶段变化 |
| `total` | integer | 配置数量 |

</details>

<details><summary>响应示例</summary>

```json
{
  "items": [
    {
      "account_ids": [],
      "bound_count": 0,
      "created_at": "",
      "events": [],
      "has_secret": false,
      "name": "业务通知",
      "push_status": {},
      "url": "",
      "webhook_id": "wh_example"
    }
  ],
  "total": 0
}
```

</details>

<a id="webhook-create"></a>

### 新增 Webhook 配置 · `webhook.create`

`POST /v1/webhooks`

创建可被多个企业微信选择的回调配置。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `name` | body | string | 是 | 配置名称 |
| `url` | body | string | 是 | 接收地址 |
| `secret` | body | string | 否 | 签名密钥 |
| `events` | body | array | 否 | 订阅事件，留空为全部 |

#### 响应参数

<details><summary>展开 data 响应字段（11 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `webhook_id` | string | Webhook 配置 ID |
| `name` | string | 配置名称 |
| `url` | string | 接收地址 |
| `has_secret` | boolean | 是否已设置签名密钥；不返回密钥明文 |
| `events` | array | 订阅事件；空数组表示全部 |
| `events[]` | string |  |
| `account_ids` | array | 已绑定实例 ID |
| `account_ids[]` | string |  |
| `bound_count` | integer | 绑定实例数量 |
| `created_at` | string | 创建时间 RFC3339 |
| `push_status` | object | 列表接口提供的投递健康状态；字段随熔断阶段变化 |

</details>

<details><summary>请求示例</summary>

```json
{
  "events": [],
  "name": "业务回调",
  "url": "https://example.com/hook"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "account_ids": [],
  "bound_count": 0,
  "created_at": "",
  "events": [],
  "has_secret": false,
  "name": "业务通知",
  "push_status": {},
  "url": "",
  "webhook_id": "wh_example"
}
```

</details>

<a id="webhook-update"></a>

### 修改 Webhook 配置 · `webhook.update`

`PUT /v1/webhooks/{webhook_id}`

统一更新此配置及所有绑定企业微信，签名密钥省略或留空则保留。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `webhook_id` | path | string | 是 | 配置 ID |
| `name` | body | string | 是 | 配置名称 |
| `url` | body | string | 是 | 接收地址 |
| `secret` | body | string | 否 | 留空保留原密钥 |
| `events` | body | array | 否 | 订阅事件，留空为全部 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `updated` | boolean | 是否更新成功 |

</details>

<details><summary>请求示例</summary>

```json
{
  "events": [],
  "name": "业务回调",
  "url": "https://example.com/hook"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "updated": false
}
```

</details>

<a id="webhook-test"></a>

### 测试 Webhook 配置 · `webhook.test`

`POST /v1/webhooks/{webhook_id}/test`

使用已保存地址和密钥发送测试事件，不返回密钥。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `webhook_id` | path | string | 是 | 配置 ID |

#### 响应参数

<details><summary>展开 data 响应字段（4 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `ok` | boolean | 接收端是否返回 2xx |
| `status` | integer | 接收端 HTTP 状态码；无 HTTP 响应时为 0 |
| `elapsed_ms` | integer | 测试耗时，毫秒 |
| `error` | string | 测试失败说明，仅失败时提供 |

</details>

<details><summary>响应示例</summary>

```json
{
  "elapsed_ms": 0,
  "error": "",
  "ok": false,
  "status": 0
}
```

</details>

<a id="account-webhook_binding"></a>

### 选择 Webhook 配置 · `account.webhook_binding`

`PUT /v1/accounts/{account_id}/webhook-binding`

为实例选择已有配置；空字符串表示不使用 Webhook。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `webhook_id` | body | string | 是 | 配置 ID，空字符串表示解绑 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `webhook_id` | string | 保存的配置 ID；空串表示未绑定 |

</details>

<details><summary>请求示例</summary>

```json
{
  "webhook_id": "whk_example"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "webhook_id": ""
}
```

</details>

<a id="webhook-bind_accounts"></a>

### 批量选择 Webhook 配置 · `webhook.bind_accounts`

`PUT /v1/webhooks/{webhook_id}/accounts`

将此配置绑定到所选企业微信，一次最多 200 个；全部成功或全部不修改。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `webhook_id` | path | string | 是 | 配置 ID |
| `account_ids` | body | array | 是 | 本人未锁定的实例 ID |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `updated` | boolean | 是否更新成功 |

</details>

<details><summary>请求示例</summary>

```json
{
  "account_ids": [
    "acc_example"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "updated": false
}
```

</details>

<a id="account-webhook"></a>

### 设置 Webhook · `account.webhook`

`PUT /v1/accounts/{account_id}/webhook`

设置接收该实例事件的 Webhook 地址。每次推送都带有签名，可以用 secret 校验。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `url` | body | string | 是 | 接收事件的地址 |
| `secret` | body | string | 否 | 签名密钥，留空则保持不变 |
| `events` | body | array | 否 | 只推送这些类型的事件，留空则推送全部事件 |

#### 响应参数

<details><summary>展开 data 响应字段（3 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `url` | string | 保存的接收地址 |
| `events` | array | 保存的事件订阅集合 |
| `events[]` | string |  |

</details>

<details><summary>请求示例</summary>

```json
{
  "events": [],
  "url": "https://example.com/wechat/hook"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "events": [],
  "url": ""
}
```

</details>

<a id="webhook-delete"></a>

### 删除 Webhook 配置 · `webhook.delete`

`DELETE /v1/webhooks/{webhook_id}`

仅允许删除没有绑定企业微信的配置。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `webhook_id` | path | string | 是 | 配置 ID |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `deleted` | boolean | 是否删除成功 |

</details>

<details><summary>响应示例</summary>

```json
{
  "deleted": false
}
```

</details>

<a id="platform-events"></a>

### 事件列表 · `platform.events`

`GET /v1/events`

查询平台记录的事件，可以按实例、事件类型、消息类型和时间筛选。没有配置 Webhook 时，可以轮询这个接口获取事件。

轮询方法：第一次调用可以用 since 指定起始时间。之后每次调用都传入上一次返回的 next_cursor，从该位置之后继续读取。只要本页有事件，就一定会返回 next_cursor。没有新事件时 next_cursor 为空，此时请继续使用你已保存的上一个 next_cursor。has_more 为 true 表示后面还有事件，请立即继续读取；否则请等待几秒后再轮询。如果处理过程中程序重启，而最新的游标还没来得及保存，重新读取时会再次拿到相同的几条事件，因此建议按 event_id 去重。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | query | string | 否 | 只返回某个实例的事件 |
| `type` | query | string | 否 | 事件类型，可重复传入，省略返回全部；具体类型及触发条件见可选值。；取值：`contact.external_changed` 外部联系人变动通知；收到企微 2131 系统通知。scope=external，requires_sync=true 表示需要同步外部联系人；底层未提供变更联系人或增删标志，不能判断具体变更。10030 等系统会话不属于群聊；operator 为通知来源系统，不代表实际操作人。；`topic.changed` 话题变更；企微原生话题通知；command 和 protocol_sub_event 保留协议编码，不推断操作结果；`group.created` 群创建；企微原生建群通知，members 为通知携带的初始成员；`group.updated` 群信息变更；企微群变更通知；requires_sync=true 时需读取群详情，通知不保证包含具体变更字段；`group.dismissed` 群解散；企微原生群解散通知；`group.notice` 群操作提示；企微群操作明文或结构化提示；不将提示当成操作成功；`labels.changed` 标签变更；企微个人标签变更通知；需同步标签，不推断具体增加或删除的标签；`moments.changed` 朋友圈变更；企微朋友圈通知；change_type 保留原生编码，不推断点赞或评论含义；`media.uploaded` 大文件上传完成；大文件异步上传完成，media_id 可用于发送或下载；`media.failed` 大文件上传失败；大文件异步上传失败；`message.received` 收到消息；收到别人发来的一条消息；`message.sent` 自己发出的消息；本实例通过平台接口、手机或其他设备发送了消息；原生重复通知会去重；`message.revoked` 消息被撤回；平台撤回成功，或收到已验证的单聊 1011 撤回文字提示。message_id 是被撤回的原消息稳定 ID，事件按独立身份去重，不占用原消息 ID；不查询历史或 Redis。2063 二进制撤回目标尚未可靠解析时仍为 raw.unknown，不把它携带的引用块误当撤回目标；`account.scanned` 已扫码；扫码登录时，二维码已被手机扫描，但还没有在手机上确认登录；`account.online` 实例上线；扫码登录完成，或自动恢复连接成功；`account.offline` 实例掉线；会话失效、凭证刷新或其他非网络断连立即离线；网络故障恢复超时也会离线。reason 可为 connection_closed，detail 保留具体原因；`account.recovering` 正在自动恢复；仅代理不通、底层服务无法访问或明确的网络异常会自动恢复；其他原因直接离线。恢复中收到非网络错误立即停止，超时也会离线；`group.member_joined` 群成员加入；有成员加入群聊；`group.member_left` 群成员退出；有成员主动退出群聊，或被移出群聊；`group.renamed` 群名变更；群名称被修改；`raw.unknown` 未识别的事件；尚未识别的原生企微事件；提供安全过滤后的协议字段；`group.join_requested` 群成员邀请待审批；底层提供完整邀请成员、邀请人、群和票据时触发；不是成员已经入群 |
| `message_type` | query | string | 否 | 消息类型，可重复传入：text 文字；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接；location 位置；card 名片；miniapp 小程序；system 系统通知；revoke 撤回；unknown 未识别消息。设置后仅返回消息事件；取值：`text` 文字；`image` 图片；`file` 文件；`video` 视频；`voice` 语音；`emoji` 表情；`link` 链接；`location` 位置；`card` 名片；`miniapp` 小程序；`system` 系统通知；`revoke` 撤回；`unknown` 未识别消息 |
| `since` | query | string | 否 | 只返回这个时间之后的事件，格式为 RFC3339 或 Unix 秒级时间戳 |
| `until` | query | string | 否 | 只返回这个时间之前的事件，格式为 RFC3339 或 Unix 秒级时间戳 |
| `keyword` | query | string | 否 | 按事件内容搜索。需要同时指定时间范围，且范围不超过 1 小时 |
| `order` | query | string | 否 | oldest 按时间从早到晚返回（默认），newest 从最近发生的事件开始返回；取值：`oldest` 从早到晚；`newest` 最新优先 |
| `cursor` | query | string | 否 | 上一次返回的 next_cursor，从该位置之后继续读取。第一次调用时留空。如果返回的 next_cursor 为空，请继续使用上一次的值 |
| `limit` | query | integer | 否 | 每页条数，最多 200，超过按 200 处理 |

#### 响应参数

<details><summary>展开 data 响应字段（10 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 当前页事件信封，data 按事件 type 变化 |
| `items[]` | object | 事件 |
| `items[].event_id` | string | 事件 ID。重试时 ID 保持不变，可用于幂等处理 |
| `items[].type` | string | 事件类型，见下表 |
| `items[].account_id` | string | 事件所属的实例 ID |
| `items[].timestamp` | integer | 事件发生时间，Unix 秒级时间戳 |
| `items[].created_at` | string | 事件发生时间，ISO8601 格式，与 timestamp 是同一时刻 |
| `items[].data` | object | 事件内容，结构随 type 不同而不同 |
| `next_cursor` | string | 下一次读取的游标；空值时继续保留上一次已保存游标 |
| `has_more` | boolean | 是否可立即继续读取下一页 |

</details>

<details><summary>响应示例</summary>

```json
{
  "has_more": false,
  "items": [
    {
      "account_id": "示例值",
      "created_at": "示例值",
      "data": {},
      "event_id": "示例值",
      "timestamp": 0,
      "type": "示例值"
    }
  ],
  "next_cursor": ""
}
```

</details>

<a id="platform-websocket"></a>

### WebSocket 事件推送 · `platform.websocket`

`GET /v1/accounts/{account_id}/ws`

通过 WebSocket 实时接收实例事件，报文与 Webhook 一致。HTTPS 使用 wss，HTTP 使用 ws；握手使用 API Key 鉴权。连接教程和可下载的多语言示例见控制台「推送 → WebSocket」。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `cursor` | query | string | 否 | 上次处理完成的 event_id，省略只接收新事件 |

#### 响应参数

长连接推送事件信封，非普通 HTTP data 响应；事件字段和控制帧见下方回调与 WebSocket 说明。

见 [WebSocket](../WEBSOCKET.md) 与[事件信封](../WEBHOOK.md#报文结构)。

<a id="platform-user_websocket"></a>

### 账号级 WebSocket 推送 · `platform.user_websocket`

`GET /v1/ws`

一个平台用户账号只需一条连接，即可接收本人选择 WebSocket 的企业微信实例事件；按 account_id 区分来源。选择 WebSocket 的新增实例自动纳入，绑定 Webhook、锁定或删除的实例不推送，其余实例不受影响。鉴权、心跳、重连示例见「推送 → WebSocket」。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `cursor` | query | string | 否 | 该用户最后处理成功的 event_id，重连补齐可见历史 |

#### 响应参数

长连接推送事件信封，非普通 HTTP data 响应；事件字段和控制帧见下方回调与 WebSocket 说明。

见 [WebSocket](../WEBSOCKET.md) 与[事件信封](../WEBHOOK.md#报文结构)。

<a id="platform-stream"></a>

### 事件流 · `platform.stream`

`GET /v1/accounts/{account_id}/stream`

通过 SSE 长连接实时接收该实例的事件，事件内容与 Webhook 推送的相同。每条事件包含 id，重连可携带 Last-Event-ID 请求头或 cursor 参数，最多补齐 199 条可见历史。收到 gap 事件时应先同步消息或查询可见历史补齐，再重新连接；隐藏历史、游标过期或积压过多时也会返回 gap。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

长连接推送事件信封，非普通 HTTP data 响应；事件字段和控制帧见下方回调与 WebSocket 说明。

见 [WebSocket](../WEBSOCKET.md) 与[事件信封](../WEBHOOK.md#报文结构)。
