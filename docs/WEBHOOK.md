# 企业微信事件回调

[首页](../README.md) · [WebSocket](WEBSOCKET.md) · [接口参考](API.md)

## 接入顺序

1. 在控制台创建 Webhook 配置，并绑定到实例；或选择 WebSocket。
2. 使用原始请求体校验 Webhook 签名，再解析 JSON。
3. 以 event_id 去重，持久化后快速返回 2xx，业务处理放入队列。
4. 消息与事件先记录，投递失败或熔断不表示事件不存在。Webhook 重试不计入每日主动接口调用次数。

## 请求头

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `X-WeLink-Event` | string | 事件类型。无需解析 body 即可按类型分发处理 |
| `X-WeLink-Delivery` | string | 本次投递的 ID，重试时保持不变 |
| `X-WeLink-Timestamp` | integer | 发出时间，Unix 秒级时间戳 |
| `X-WeLink-Attempt` | integer | 第几次投递尝试，首次为 1 |
| `X-WeLink-Signature` | string | sha256=HMAC-SHA256(密钥, 原始 body)，仅在设置了密钥时才有 |

新接入使用 `X-WeLink-*`。兼容旧版本时可读取 `X-Orbit-*`，密钥和验签算法保持一致。

## 报文结构

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `event_id` | string | 事件 ID。重试时 ID 保持不变，可用于幂等处理 |
| `type` | string | 事件类型，见下表 |
| `account_id` | string | 事件所属的实例 ID |
| `timestamp` | integer | 事件发生时间，Unix 秒级时间戳 |
| `created_at` | string | 事件发生时间，ISO8601 格式，与 timestamp 是同一时刻 |
| `data` | object | 事件内容，结构随 type 不同而不同 |

## 验签

签名为 `sha256=` 加上 HMAC-SHA256（密钥、原始请求字节）的小写十六进制。不要解析后重新序列化 JSON。

```python
from welink_wecom import verify_webhook
valid = verify_webhook(secret, raw_body, signature)
```

## 事件类型

| 类型 | 名称 | 触发条件 |
| --- | --- | --- |
| `contact.external_changed` | 外部联系人变动通知 | 收到企微 2131 系统通知。scope=external，requires_sync=true 表示需要同步外部联系人；底层未提供变更联系人或增删标志，不能判断具体变更。10030 等系统会话不属于群聊；operator 为通知来源系统，不代表实际操作人。 |
| `topic.changed` | 话题变更 | 企微原生话题通知；command 和 protocol_sub_event 保留协议编码，不推断操作结果 |
| `group.created` | 群创建 | 企微原生建群通知，members 为通知携带的初始成员 |
| `group.updated` | 群信息变更 | 企微群变更通知；requires_sync=true 时需读取群详情，通知不保证包含具体变更字段 |
| `group.dismissed` | 群解散 | 企微原生群解散通知 |
| `group.notice` | 群操作提示 | 企微群操作明文或结构化提示；不将提示当成操作成功 |
| `labels.changed` | 标签变更 | 企微个人标签变更通知；需同步标签，不推断具体增加或删除的标签 |
| `moments.changed` | 朋友圈变更 | 企微朋友圈通知；change_type 保留原生编码，不推断点赞或评论含义 |
| `media.uploaded` | 大文件上传完成 | 大文件异步上传完成，media_id 可用于发送或下载 |
| `media.failed` | 大文件上传失败 | 大文件异步上传失败 |
| `message.received` | 收到消息 | 收到别人发来的一条消息 |
| `message.sent` | 自己发出的消息 | 本实例通过平台接口、手机或其他设备发送了消息；原生重复通知会去重 |
| `message.revoked` | 消息被撤回 | 平台撤回成功，或收到已验证的单聊 1011 撤回文字提示。message_id 是被撤回的原消息稳定 ID，事件按独立身份去重，不占用原消息 ID；不查询历史或 Redis。2063 二进制撤回目标尚未可靠解析时仍为 raw.unknown，不把它携带的引用块误当撤回目标 |
| `account.scanned` | 已扫码 | 扫码登录时，二维码已被手机扫描，但还没有在手机上确认登录 |
| `account.online` | 实例上线 | 扫码登录完成，或自动恢复连接成功 |
| `account.offline` | 实例掉线 | 会话失效、凭证刷新或其他非网络断连立即离线；网络故障恢复超时也会离线。reason 可为 connection_closed，detail 保留具体原因 |
| `account.recovering` | 正在自动恢复 | 仅代理不通、底层服务无法访问或明确的网络异常会自动恢复；其他原因直接离线。恢复中收到非网络错误立即停止，超时也会离线 |
| `group.member_joined` | 群成员加入 | 有成员加入群聊 |
| `group.member_left` | 群成员退出 | 有成员主动退出群聊，或被移出群聊 |
| `group.renamed` | 群名变更 | 群名称被修改 |
| `raw.unknown` | 未识别的事件 | 尚未识别的原生企微事件；提供安全过滤后的协议字段 |
| `group.join_requested` | 群成员邀请待审批 | 底层提供完整邀请成员、邀请人、群和票据时触发；不是成员已经入群 |

## 消息公共字段

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `source_token` | string | 可选；账号绑定原消息引用，48 小时内用于收藏、置顶或名片添加。关闭历史时不额外缓存正文，由接入方保留此引用；不包含明文原始密钥 |
| `sender_name` | string | 底层提供的发送者展示名，可省略 |
| `summary` | string | 底层提供的预览摘要，可省略，不作为正文或系统通知原因的替代 |
| `reference_id` | string | 协议提供的关联消息引用，非平台 message_id；省略或 0 不显示，不推断引用类型 |
| `unread_user_count` | integer | 底层提供的未读人数；不代表已读回执的完整名单 |
| `message_id` | string | 由当前实例、会话及底层唯一标识稳定生成的 weLink 消息 ID；原消息、引用、发送结果及同步使用同一规则，计算不依赖数据库或 Redis。普通消息不按正文或时间去重；非撤回 1011 会话提示使用独立通知命名空间。类型 6 且 roomId=0 不当作群 0 |
| `stable_message_id` | string | 仅升级前的旧随机 ID 历史记录可能提供；由其仍有效的原生来源计算，与新引用的 message_id 对应；旧 message_id 保留供既有接口使用 |
| `quoted` | object | 可选；当前消息引用的原消息。解析 extraData 的已验证引用块；不把顶层 reference_id 当作引用目标，也不改变当前消息 type/text |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并 |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

## 消息类型

| type | 名称 | 附带对象 |
| --- | --- | --- |
| `text` | text |  |
| `image` | image | attachment |
| `file` | file | attachment |
| `video` | video | attachment |
| `voice` | voice | attachment |
| `emoji` | emoji |  |
| `link` | 链接卡片 | link |
| `location` | location |  |
| `card` | card |  |
| `miniapp` | miniapp |  |
| `system` | 企微系统通知 | system |
| `revoke` | revoke |  |
| `unknown` | unknown |  |
| `rich_text` | 富文本 | content |
| `mixed` | 混合消息 | items |
| `forwarded` | 合并聊天记录 | items |
| `service_card` | 客服名片 | content |

## attachment：媒体附件

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `filename` | string | 协议提供的文件名 |
| `size` | integer | 文件字节数 |
| `width` | integer | 图片或视频宽度 |
| `height` | integer | 图片或视频高度 |
| `duration` | integer | 协议提供的秒级时长 |

## quoted：被引用的原消息

message_id 直接按引用块中的底层原消息唯一标识生成，与该原消息的新回调、发送结果、同步 ID 一致。不查询数据库，不建立 Redis 映射；即使原文已清理、引用先到或缓存丢失，ID 仍相同。ID 不能恢复已删正文或媒体凭证；无历史时操作原消息应保留并提供 48 小时内有效的 source_token。旧已投递随机 ID 无法反推：可重新同步原文取得稳定 ID；旧历史如来源仍有效会额外返回 stable_message_id。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |

```json
{
  "message_id": "msg_original"
}
```

## system：企微系统通知

原生系统提示与已解析业务卡片；38/502 支持 Protobuf 与新版结构化形状；573/561/145 模板 JSON 过滤上报键和内部动作数据。1011 仅非撤回会话提示进入 system。不会从通知文案推断账号离线/封禁状态

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `title` | string | 协议提供的通知标题；没有时不返回 |
| `text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `url` | string | 协议提供的详情链接；没有链接时不返回 |
| `action_text` | string | 详情操作文案；没有时不返回 |
| `protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |

```json
{
  "action_text": "点击详情",
  "protocol_subtype": 0,
  "text": "部分功能已被限制使用，请查看详情。",
  "title": "企业微信安全提醒",
  "url": "https://work.weixin.qq.com/webapp/spam/info"
}
```

## link：文章与功能介绍卡片

31/35 的新版多图文结构同时提供 articles；顶层 link 字段镜像首篇用于展示，不代表只收到一篇。单篇有效 HTTP/HTTPS 图文可按普通 link 转发，多篇不会只发送首篇

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `title` | string | 卡片标题，也在顶层 text 返回 |
| `url` | string | 协议主跳转地址 |
| `alternate_url` | string | 协议另行提供的跳转地址 |
| `image_url` | string | 卡片图片地址；没有时不返回 |
| `description` | string | 协议提供的描述 |
| `source` | string | 协议提供的来源名称 |
| `articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |

## items：混合与合并转发子消息

子项有可信的原始会话及 appInfo 时才提供稳定 message_id/quoted；原会话缺失时省略 ID，不按数组下标、正文或父会话造 ID。嵌套 ID 用于关联，并不代表本站已保存独立历史；附件 media_id 可直接下载，但不保证整个混合消息可再次发送。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `type` | string | 按内容识别的消息类型，与父消息 type 可不同 |
| `protocol_type` | integer | 子项的原始内容类型编码 |
| `message_id` | string | 可选；仅原始会话和唯一标识充分时返回 |
| `chat_id` | string | 可选；明确提供的原始会话 ID，不是合并记录被转发到的会话 |
| `text` | string | 子项文字 |
| `sender` | string | 协议明确提供的原发送者 ID |
| `sender_name` | string | 原发送者显示名 |
| `created_ts` | integer | 原时间，Unix 秒；未提供时省略，不补当前时间 |
| `parts` | array | 顺序文字、表情及提及片段 |
| `attachment` | object | 媒体元数据及当前实例绑定的 48 小时 media_id；不返回 AES/传输密钥 |
| `quoted` | object | 可选；具备原始会话和有效引用块时包含原消息稳定 message_id |
| `items` | array | 更深层混合/合并内容，受相同的展开限制 |

## 关联与重复

`event_id` 用于投递去重；`message_id` 用于业务消息关联。重复事件不应重复执行回复、开卡或其他写操作。引用关系以 `quoted.message_id` 关联，不靠正文猜测；不同实例的可见历史和媒体令牌不能混用。

## 轮询与 SSE

轮询保留 `next_cursor`，只有完成处理后才落盘。空页不得清空上次游标。SSE 仅用于实时消费，不承诺断线补发；需要回放时使用账号级 WebSocket 与其 cursor，或在保留范围内查询事件列表。
