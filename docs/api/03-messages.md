[接口目录](../API.md) · [首页](../../README.md)

<a id="group-2"></a>

## 消息

- [`messages.sync` · 同步消息](#messages-sync)
- [`messages.history` · 消息历史](#messages-history)
- [`messages.get` · 消息详情](#messages-get)
- [`messages.text` · 发送文本](#messages-text)
- [`messages.rich-text` · 发送富文本与提及](#messages-rich-text)
- [`messages.quote` · 发送引用回复](#messages-quote)
- [`messages.image` · 发送图片](#messages-image)
- [`messages.video` · 发送视频](#messages-video)
- [`messages.voice` · 发送语音](#messages-voice)
- [`messages.file` · 发送文件](#messages-file)
- [`messages.big-file` · 发送大文件](#messages-big-file)
- [`messages.sticker` · 发送表情](#messages-sticker)
- [`messages.link` · 发送链接](#messages-link)
- [`messages.location` · 发送位置](#messages-location)
- [`messages.card` · 发送名片](#messages-card)
- [`messages.miniapp` · 发送小程序](#messages-miniapp)
- [`messages.forward` · 转发消息](#messages-forward)
- [`messages.recall` · 撤回消息](#messages-recall)
- [`transcriptions.create` · 创建语音转文字任务](#transcriptions-create)
- [`transcriptions.query` · 查询语音转文字结果](#transcriptions-query)

<a id="messages-sync"></a>

### 同步消息 · `messages.sync`

`POST /v1/accounts/{account_id}/messages/sync`

从 sync_key 同步消息，首次为 0。返回 items、next_sync_key、has_more；has_more=true 时继续提交新游标。同步不重复推送历史回调；message_id 按实例、会话和底层唯一标识稳定生成，不因历史清理或来源到期而变化。source_token 和附件凭据有效 48 小时，历史缺失时由接入方保留并提供有效来源。同步媒体会更新附件令牌，并为已入库的同一条消息补齐附件，保留原 message_id；旧个微媒体缺少凭据时需重新同步，底层已不可同步的消息需重新发送。

**缓存建议：** 保存同步消息并按 message_id 去重，同时保存 next_sync_key；has_more=true 时继续拉取，随后从新游标继续同步。message_id 按实例、会话及底层唯一标识稳定生成，无令牌式过期；source_token 及媒体凭据仍各有有效期。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `limit` | body | integer | 否 | 每次读取条数，默认 20；协议是否有更多数据以实际响应为准 |
| `sync_key` | body | integer | 否 | 消息增量游标，首次 0，后续使用上次响应的 next_sync_key；has_more=true 时继续请求 |

#### 响应参数

<details><summary>展开 data 响应字段（209 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 同步到的统一消息对象 |
| `items[]` | object | 消息 |
| `items[].source_token` | string | 可选；账号绑定原消息引用，48 小时内用于收藏、置顶或名片添加。关闭历史时不额外缓存正文，由接入方保留此引用；不包含明文原始密钥 |
| `items[].sender_name` | string | 底层提供的发送者展示名，可省略 |
| `items[].summary` | string | 底层提供的预览摘要，可省略，不作为正文或系统通知原因的替代 |
| `items[].reference_id` | string | 协议提供的关联消息引用，非平台 message_id；省略或 0 不显示，不推断引用类型 |
| `items[].unread_user_count` | integer | 底层提供的未读人数；不代表已读回执的完整名单 |
| `items[].message_id` | string | 由当前实例、会话及底层唯一标识稳定生成的 weLink 消息 ID；原消息、引用、发送结果及同步使用同一规则，计算不依赖数据库或 Redis。普通消息不按正文或时间去重；非撤回 1011 会话提示使用独立通知命名空间。类型 6 且 roomId=0 不当作群 0 |
| `items[].stable_message_id` | string | 仅升级前的旧随机 ID 历史记录可能提供；由其仍有效的原生来源计算，与新引用的 message_id 对应；旧 message_id 保留供既有接口使用 |
| `items[].quoted` | object | 可选；当前消息引用的原消息。解析 extraData 的已验证引用块；不把顶层 reference_id 当作引用目标，也不改变当前消息 type/text |
| `items[].quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `items[].chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `items[].is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `items[].is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `items[].from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `items[].to` | string | 接收方的十进制 ID 字符串 |
| `items[].sender` | string | 发送成员 ID |
| `items[].self` | boolean | 是否本账号发送 |
| `items[].type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `items[].text` | string | 文本正文或已解析的企微系统通知原文 |
| `items[].mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `items[].mentions[]` | string |  |
| `items[].mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `items[].parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `items[].parts[]` | any |  |
| `items[].protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `items[].content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `items[].content.title` | string | 小程序卡片正文标题 |
| `items[].content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `items[].content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `items[].content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `items[].content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `items[].content.we_app_message.title` | string | 卡片正文标题 |
| `items[].content.we_app_message.app_name` | string | 小程序名称 |
| `items[].content.we_app_message.desc` | string | 原生小程序说明 |
| `items[].content.we_app_message.icon_url` | string | 原生图标 URL |
| `items[].content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `items[].content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `items[].content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `items[].content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `items[].content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `items[].content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `items[].content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `items[].content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `items[].content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `items[].content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `items[].content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `items[].content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `items[].content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `items[].content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `items[].content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `items[].content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `items[].content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `items[].content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `items[].content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `items[].content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `items[].content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `items[].content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `items[].content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `items[].content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `items[].content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `items[].content.service_id` | string | service_card 客服标识，十进制字符串 |
| `items[].content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `items[].content.name` | string | 客服名称 |
| `items[].content.corp_name` | string | 企业展示名 |
| `items[].content.avatar` | string | 客服头像 |
| `items[].content.url` | string | 客服卡片链接 |
| `items[].content.verified` | boolean | 协议认证标志 |
| `items[].attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `items[].attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `items[].attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `items[].attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `items[].attachment.filename` | string | 协议提供的文件名 |
| `items[].attachment.size` | integer | 文件字节数 |
| `items[].attachment.width` | integer | 图片或视频宽度 |
| `items[].attachment.height` | integer | 图片或视频高度 |
| `items[].attachment.duration` | integer | 协议提供的秒级时长 |
| `items[].created_at` | string | RFC3339 消息时间 |
| `items[].created_ts` | integer | Unix 秒级消息时间 |
| `items[].system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `items[].system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `items[].system.title` | string | 协议提供的通知标题；没有时不返回 |
| `items[].system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `items[].system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `items[].system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `items[].system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `items[].system.action_text` | string | 详情操作文案；没有时不返回 |
| `items[].system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `items[].system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `items[].system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `items[].system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `items[].system.details.wx_transid` | string | 交易标识 |
| `items[].system.details.out_trade_no` | string | 商户订单号 |
| `items[].system.details.recv_vid` | string | 收款成员标识 |
| `items[].system.details.pay_time` | integer | 协议支付时间原值 |
| `items[].system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `items[].system.details.pay_type_word` | string | 协议支付类型文案 |
| `items[].system.details.mch_info` | object | 商户展示信息 |
| `items[].system.details.mch_info.mch_id` | string | 商户 ID |
| `items[].system.details.mch_info.mch_name` | string | 商户名称 |
| `items[].system.details.sid` | string | 朋友圈通知标识 |
| `items[].system.details.author_vid` | string | 朋友圈作者 ID |
| `items[].system.details.seq` | string | 朋友圈协议序号 |
| `items[].system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `items[].system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `items[].system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `items[].system.details.date` | string | 行程日期原文 |
| `items[].system.details.temperature` | string | 天气温度原文 |
| `items[].system.details.weather_type_description` | string | 天气说明 |
| `items[].system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `items[].system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `items[].system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `items[].system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `items[].system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `items[].system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `items[].system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `items[].system.details.travel_suggest.suggest` | string | 建议文字 |
| `items[].system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `items[].link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `items[].link.title` | string | 卡片标题，也在顶层 text 返回 |
| `items[].link.url` | string | 协议主跳转地址 |
| `items[].link.alternate_url` | string | 协议另行提供的跳转地址 |
| `items[].link.image_url` | string | 卡片图片地址；没有时不返回 |
| `items[].link.description` | string | 协议提供的描述 |
| `items[].link.source` | string | 协议提供的来源名称 |
| `items[].link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `items[].link.articles[]` | object | 顺序图文 |
| `items[].link.articles[].title` | string | 标题 |
| `items[].link.articles[].url` | string | 主链接 |
| `items[].link.articles[].alternate_url` | string | 备用链接 |
| `items[].link.articles[].image_url` | string | 图片 |
| `items[].link.articles[].description` | string | 描述 |
| `items[].title` | string | 可选；合并聊天记录的原始标题 |
| `items[].items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items[].items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |
| `next_sync_key` | string | 下一次消息同步游标 |
| `has_more` | boolean | 是否继续使用 next_sync_key 拉取 |

</details>

<details><summary>请求示例</summary>

```json
{
  "limit": 20,
  "sync_key": 0
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "has_more": false,
  "items": [],
  "next_sync_key": "123"
}
```

</details>

<a id="messages-history"></a>

### 消息历史 · `messages.history`

`GET /v1/accounts/{account_id}/messages`

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `cursor` | query | string | 否 | 上一页返回的 next_cursor，首页留空 |
| `limit` | query | integer | 否 | 每页条数，最多 200，超过按 200 处理 |

#### 响应参数

<details><summary>展开 data 响应字段（209 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 用户可见的历史消息 |
| `items[]` | object | 消息 |
| `items[].source_token` | string | 可选；账号绑定原消息引用，48 小时内用于收藏、置顶或名片添加。关闭历史时不额外缓存正文，由接入方保留此引用；不包含明文原始密钥 |
| `items[].sender_name` | string | 底层提供的发送者展示名，可省略 |
| `items[].summary` | string | 底层提供的预览摘要，可省略，不作为正文或系统通知原因的替代 |
| `items[].reference_id` | string | 协议提供的关联消息引用，非平台 message_id；省略或 0 不显示，不推断引用类型 |
| `items[].unread_user_count` | integer | 底层提供的未读人数；不代表已读回执的完整名单 |
| `items[].message_id` | string | 由当前实例、会话及底层唯一标识稳定生成的 weLink 消息 ID；原消息、引用、发送结果及同步使用同一规则，计算不依赖数据库或 Redis。普通消息不按正文或时间去重；非撤回 1011 会话提示使用独立通知命名空间。类型 6 且 roomId=0 不当作群 0 |
| `items[].stable_message_id` | string | 仅升级前的旧随机 ID 历史记录可能提供；由其仍有效的原生来源计算，与新引用的 message_id 对应；旧 message_id 保留供既有接口使用 |
| `items[].quoted` | object | 可选；当前消息引用的原消息。解析 extraData 的已验证引用块；不把顶层 reference_id 当作引用目标，也不改变当前消息 type/text |
| `items[].quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `items[].chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `items[].is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `items[].is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `items[].from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `items[].to` | string | 接收方的十进制 ID 字符串 |
| `items[].sender` | string | 发送成员 ID |
| `items[].self` | boolean | 是否本账号发送 |
| `items[].type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `items[].text` | string | 文本正文或已解析的企微系统通知原文 |
| `items[].mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `items[].mentions[]` | string |  |
| `items[].mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `items[].parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `items[].parts[]` | any |  |
| `items[].protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `items[].content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `items[].content.title` | string | 小程序卡片正文标题 |
| `items[].content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `items[].content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `items[].content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `items[].content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `items[].content.we_app_message.title` | string | 卡片正文标题 |
| `items[].content.we_app_message.app_name` | string | 小程序名称 |
| `items[].content.we_app_message.desc` | string | 原生小程序说明 |
| `items[].content.we_app_message.icon_url` | string | 原生图标 URL |
| `items[].content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `items[].content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `items[].content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `items[].content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `items[].content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `items[].content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `items[].content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `items[].content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `items[].content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `items[].content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `items[].content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `items[].content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `items[].content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `items[].content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `items[].content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `items[].content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `items[].content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `items[].content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `items[].content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `items[].content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `items[].content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `items[].content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `items[].content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `items[].content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `items[].content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `items[].content.service_id` | string | service_card 客服标识，十进制字符串 |
| `items[].content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `items[].content.name` | string | 客服名称 |
| `items[].content.corp_name` | string | 企业展示名 |
| `items[].content.avatar` | string | 客服头像 |
| `items[].content.url` | string | 客服卡片链接 |
| `items[].content.verified` | boolean | 协议认证标志 |
| `items[].attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `items[].attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `items[].attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `items[].attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `items[].attachment.filename` | string | 协议提供的文件名 |
| `items[].attachment.size` | integer | 文件字节数 |
| `items[].attachment.width` | integer | 图片或视频宽度 |
| `items[].attachment.height` | integer | 图片或视频高度 |
| `items[].attachment.duration` | integer | 协议提供的秒级时长 |
| `items[].created_at` | string | RFC3339 消息时间 |
| `items[].created_ts` | integer | Unix 秒级消息时间 |
| `items[].system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `items[].system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `items[].system.title` | string | 协议提供的通知标题；没有时不返回 |
| `items[].system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `items[].system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `items[].system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `items[].system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `items[].system.action_text` | string | 详情操作文案；没有时不返回 |
| `items[].system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `items[].system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `items[].system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `items[].system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `items[].system.details.wx_transid` | string | 交易标识 |
| `items[].system.details.out_trade_no` | string | 商户订单号 |
| `items[].system.details.recv_vid` | string | 收款成员标识 |
| `items[].system.details.pay_time` | integer | 协议支付时间原值 |
| `items[].system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `items[].system.details.pay_type_word` | string | 协议支付类型文案 |
| `items[].system.details.mch_info` | object | 商户展示信息 |
| `items[].system.details.mch_info.mch_id` | string | 商户 ID |
| `items[].system.details.mch_info.mch_name` | string | 商户名称 |
| `items[].system.details.sid` | string | 朋友圈通知标识 |
| `items[].system.details.author_vid` | string | 朋友圈作者 ID |
| `items[].system.details.seq` | string | 朋友圈协议序号 |
| `items[].system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `items[].system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `items[].system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `items[].system.details.date` | string | 行程日期原文 |
| `items[].system.details.temperature` | string | 天气温度原文 |
| `items[].system.details.weather_type_description` | string | 天气说明 |
| `items[].system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `items[].system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `items[].system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `items[].system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `items[].system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `items[].system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `items[].system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `items[].system.details.travel_suggest.suggest` | string | 建议文字 |
| `items[].system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `items[].link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `items[].link.title` | string | 卡片标题，也在顶层 text 返回 |
| `items[].link.url` | string | 协议主跳转地址 |
| `items[].link.alternate_url` | string | 协议另行提供的跳转地址 |
| `items[].link.image_url` | string | 卡片图片地址；没有时不返回 |
| `items[].link.description` | string | 协议提供的描述 |
| `items[].link.source` | string | 协议提供的来源名称 |
| `items[].link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `items[].link.articles[]` | object | 顺序图文 |
| `items[].link.articles[].title` | string | 标题 |
| `items[].link.articles[].url` | string | 主链接 |
| `items[].link.articles[].alternate_url` | string | 备用链接 |
| `items[].link.articles[].image_url` | string | 图片 |
| `items[].link.articles[].description` | string | 描述 |
| `items[].title` | string | 可选；合并聊天记录的原始标题 |
| `items[].items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items[].items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |
| `has_more` | boolean | 是否还有更早的消息 |
| `next_cursor` | string | 还有下一页时提供；关闭历史展示时不提供 |

</details>

<details><summary>响应示例</summary>

```json
{
  "has_more": false,
  "items": [
    {
      "attachment": {
        "download_method": "示例值",
        "duration": 0,
        "filename": "示例值",
        "height": 0,
        "is_big_file": false,
        "media_id": "示例值",
        "size": 0,
        "width": 0
      },
      "chat_id": "1688855000000001",
      "content": {
        "avatar": "",
        "card_user_id": "",
        "corp_id": "",
        "corp_name": "",
        "name": "",
        "sections": {},
        "service_id": "",
        "sph_feed_h5_message": {
          "auth_icon_url": "",
          "avatar": "",
          "cover_url": "",
          "desc": "",
          "export_new_url": "",
          "feed_type": 0,
          "height": 0,
          "image_count": 0,
          "is_horizontal": false,
          "nickname": "",
          "object_id": "",
          "object_nonce_id": "",
          "url": "",
          "use_h5": false,
          "width": 0
        },
        "title": "",
        "url": "",
        "verified": false,
        "we_app_message": {
          "app_media_url": "",
          "app_name": "",
          "app_service_type": 0,
          "cover_media_id": "",
          "desc": "",
          "icon_url": "",
          "miniapp_id": "",
          "page_path": "",
          "pkginfo_type": 0,
          "title": "",
          "type": 0,
          "username": "",
          "version": 0
        },
        "wxid": ""
      },
      "created_at": "示例值",
      "created_ts": 0,
      "from": "示例值",
      "is_group": false,
      "is_system": false,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "link": {
        "alternate_url": "示例值",
        "articles": [
          {}
        ],
        "description": "示例值",
        "image_url": "示例值",
        "source": "示例值",
        "title": "示例值",
        "url": "示例值"
      },
      "mentions": [],
      "mentions_all": false,
      "message_id": "msg_example",
      "parts": [],
      "protocol_type": 0,
      "quoted": {
        "message_id": "示例值"
      },
      "reference_id": "示例值",
      "self": false,
      "sender": "示例值",
      "sender_name": "示例值",
      "source_token": "示例值",
      "stable_message_id": "示例值",
      "summary": "示例值",
      "system": {
        "action_text": "示例值",
        "card": {},
        "details": {
          "author_vid": "",
          "date": "",
          "mch_info": {},
          "order_amount": 0,
          "out_trade_no": "",
          "pay_time": 0,
          "pay_type": 0,
          "pay_type_word": "",
          "recv_amount": 0,
          "recv_vid": "",
          "seq": "",
          "sid": "",
          "temperature": "",
          "time": 0,
          "travel_suggest": {},
          "type": 0,
          "update_time": 0,
          "weather_type_description": "",
          "wx_transid": ""
        },
        "kind": "示例值",
        "protocol_subtype": 0,
        "summary": "示例值",
        "text": "示例值",
        "title": "示例值",
        "url": "示例值"
      },
      "text": "你好",
      "title": "示例值",
      "to": "示例值",
      "type": "text",
      "unread_user_count": 0
    }
  ],
  "next_cursor": ""
}
```

</details>

<a id="messages-get"></a>

### 消息详情 · `messages.get`

`GET /v1/accounts/{account_id}/messages/{message_id}`

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `message_id` | path | string | 是 | 消息 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-text"></a>

### 发送文本 · `messages.text`

`POST /v1/accounts/{account_id}/messages/text`

发送文本。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 是 | 消息或操作正文，结构见请求示例；嵌套字段使用 snake_case，不接受原生凭证字段 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `mentions` | body | array | 否 | 需要提及的成员 ID 数组，元素使用十进制字符串；群聊同时指定 is_group=true |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": "你好，来自 weLink 企微",
  "is_group": true,
  "mentions": [],
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-rich-text"></a>

### 发送富文本与提及 · `messages.rich-text`

`POST /v1/accounts/{account_id}/messages/rich-text`

发送富文本与提及。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | array | 是 | 按顺序填写 text 文字、emoji 表情文本、mention 指定成员、mention_all 提及所有人。mention 必须提供非零成员 ID；mention_all 不传 user_id，后台验证目标为群后才发送，不信任请求 is_group 标记；权限由底层判断。转发文字不会继承 @ 通知 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": [
    {
      "text": "你好 ",
      "type": "text"
    },
    {
      "name": "成员",
      "type": "mention",
      "user_id": "1688855000000001"
    }
  ],
  "is_group": true,
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-quote"></a>

### 发送引用回复 · `messages.quote`

`POST /v1/accounts/{account_id}/messages/quote`

引用同一实例、同一会话的原消息并发送回复。to 必须等于原消息 chat_id，不接受 is_group；后台根据原消息识别群聊。message_id 使用回调、同步或消息详情的平台 ID，不能填写底层编号。content 可为非空文字或富文本分段数组（text 文字、emoji 表情文本、mention 提及成员、mention_all 提及所有人）；提及所有人仅支持群聊，权限由协议判断。后台传递原消息完整协议对象，保持原 appInfo、内容和数字精度，不会拼造引用或降级为普通文字。可引用的原消息类型取决于底层版本和客户端，媒体能否打开还取决于原附件有效性。当前真实接口已验证文字、图片、视频原消息的引用；文件（协议类型 15）、名片（41）、小程序（78）在当前底层版本返回 unsupported rich text part type，直接调用底层也相同，尚未支持；平台不伪造原消息类型绕过，底层升级后按实际返回处理。可选 sender_avatar_url 是被引用消息发送者的头像，不是回复者头像；引用自己默认使用实例头像，引用他人可填原发送者头像，省略不额外读取联系人。原始来源有效期 48 小时，清理历史或关闭用户历史时可同时提供有效 source_token，无须数据库或 Redis 保存原文；稳定 message_id 本身不会过期，但它不能还原已清理的内容，来源失效须重新同步。响应与 message.sent、message.received 使用统一 text 消息对象，quoted.message_id 为原消息稳定 ID；接收回调与同步沿用相同引用关联规则。客户端仅在本地仍保留原消息时才保证能点击定位，不保证跨会话或超出客户端保留期的定位能力。受授权锁定和调用额度限制，建议使用 Idempotency-Key；超时不能自动换新键重发。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | any | 是 | 非空回复文字或富文本分段数组，最多 10000 个字符、100 项；分段 type：text 文字、emoji 表情文本、mention 提及成员（user_id、name）、mention_all 提及所有人（仅群聊，不传 user_id） |
| `message_id` | body | string | 是 | 原消息的平台消息 ID，必须属于当前实例和 to 对应的会话；不能填写底层编号或事件 ID |
| `sender_avatar_url` | body | string | 否 | 被引用消息发送者的 HTTP/HTTPS 头像，可省略；引用自己默认使用实例头像，引用他人不自动请求联系人接口 |
| `source_token` | body | string | 否 | 回调或同步返回的账号绑定原消息引用，48 小时有效；关闭历史时可配合 message_id 提供原公开内容，不跨实例复用 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": "收到，我来处理",
  "message_id": "msg_original",
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "chat_id": "1688855000000001",
  "is_group": false,
  "message_id": "msg_reply",
  "quoted": {
    "message_id": "msg_original"
  },
  "self": true,
  "text": "收到，我来处理",
  "type": "text"
}
```

</details>

<a id="messages-image"></a>

### 发送图片 · `messages.image`

`POST /v1/accounts/{account_id}/messages/image`

使用 media_id 或 url 发送图片，至少填写一项，同时填写优先 media_id。url 上传时可选 original=true 请求原图；默认 false。media_id 已确定上传质量，不能再传 original=true 修改，需重新上传图片。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `media_id` | body | string | 否 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `original` | body | boolean | 否 | 是否请求原图上传：true 原图、false 普通上传（默认）。multipart 表单填写字符串 true/false；JSON 填写布尔值。仅图片上传及图片 URL 发送支持 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |
| `url` | body | string | 否 | 协议或平台可读取的文件 URL；发送媒体与 media_id 至少提供一个，同时提供优先 media_id。大文件上传由协议节点读取 URL |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "media_id": "当前实例上传返回的 media_id",
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-video"></a>

### 发送视频 · `messages.video`

`POST /v1/accounts/{account_id}/messages/video`

发送视频。企微用户、群和企业 ID 均使用十进制字符串。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `media_id` | body | string | 否 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |
| `url` | body | string | 否 | 协议或平台可读取的文件 URL；发送媒体与 media_id 至少提供一个，同时提供优先 media_id。大文件上传由协议节点读取 URL |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "media_id": "当前实例上传返回的 media_id",
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-voice"></a>

### 发送语音 · `messages.voice`

`POST /v1/accounts/{account_id}/messages/voice`

发送语音。企微用户、群和企业 ID 均使用十进制字符串。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `duration` | body | integer | 是 | 已编码语音时长，单位秒，1–600 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `media_id` | body | string | 是 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "duration": 5,
  "is_group": true,
  "media_id": "当前实例上传或回调返回的 media_id",
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-file"></a>

### 发送文件 · `messages.file`

`POST /v1/accounts/{account_id}/messages/file`

发送文件。企微用户、群和企业 ID 均使用十进制字符串。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `media_id` | body | string | 否 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |
| `url` | body | string | 否 | 协议或平台可读取的文件 URL；发送媒体与 media_id 至少提供一个，同时提供优先 media_id。大文件上传由协议节点读取 URL |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "media_id": "当前实例上传返回的 media_id",
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-big-file"></a>

### 发送大文件 · `messages.big-file`

`POST /v1/accounts/{account_id}/messages/big-file`

发送大文件。企微用户、群和企业 ID 均使用十进制字符串。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `media_id` | body | string | 否 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |
| `url` | body | string | 否 | 协议或平台可读取的文件 URL；发送媒体与 media_id 至少提供一个，同时提供优先 media_id。大文件上传由协议节点读取 URL |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "media_id": "当前实例上传返回的 media_id",
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-sticker"></a>

### 发送表情 · `messages.sticker`

`POST /v1/accounts/{account_id}/messages/sticker`

发送表情。企微用户、群和企业 ID 均使用十进制字符串。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | object | 是 | 表情对象：url 原图地址、thumb_url 缩略图地址、md5 文件摘要、size 字节数、width/height 像素尺寸、name 名称；不等同于普通图片 media_id |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": {
    "height": 100,
    "md5": "0123456789abcdef0123456789abcdef",
    "name": "示例表情",
    "size": 1024,
    "thumb_url": "https://example.com/sticker.png",
    "url": "https://example.com/sticker.gif",
    "width": 100
  },
  "is_group": true,
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-link"></a>

### 发送链接 · `messages.link`

`POST /v1/accounts/{account_id}/messages/link`

发送链接。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | object | 是 | 普通链接卡片填写 title、url、description、image_url；兼容旧 link_url/source，别名冲突会拒绝。视频号卡片额外保留 sph_feed_h5_message，内部字符串均为明文；use_h5=true，url 为含 eid 的视频号链接，cover_url 为原封面地址。视频号不转换为普通链接，具体字段见下方；建议直接按原 message_id 调用转发接口 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": {
    "description": "示例",
    "image_url": "https://example.com/image.png",
    "title": "weLink",
    "url": "https://example.com/"
  },
  "is_group": true,
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-location"></a>

### 发送位置 · `messages.location`

`POST /v1/accounts/{account_id}/messages/location`

发送位置。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | object | 是 | 位置对象：latitude 纬度、longitude 经度（数值），address 地址、title 名称 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": {
    "address": "示例地址",
    "latitude": 31.2,
    "longitude": 121.4,
    "title": "位置"
  },
  "is_group": true,
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-card"></a>

### 发送名片 · `messages.card`

`POST /v1/accounts/{account_id}/messages/card`

发送名片。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |
| `wxid` | body | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "is_group": true,
  "to": "1688855000000001",
  "wxid": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-miniapp"></a>

### 发送小程序 · `messages.miniapp`

`POST /v1/accounts/{account_id}/messages/miniapp`

发送小程序。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | object | 是 | 小程序卡片对象：title 及 we_app_message；其中 miniapp_id 可省略或传空字符串；非空时须为 wx 加16位十六进制字符，未提供时不向底层发送该字段。username 必填且为 gh_...@app，page_path 必传但可为空字符串表示默认页面；title 为卡片正文，外层 title 与 we_app_message.title 至少一处非空；app_name 为小程序名，cover_media_id 必填且为本实例有效的封面图片令牌。type 为底层小程序类型（已验证 2），version 为版本号，app_service_type/pkginfo_type 为原生扩展编码，缺省为 0，不推断其他编码业务含义。兼容旧 mini_program_details 及 path；输出和底层发送统一为新版结构，不接受原始封面密钥 |
| `is_group` | body | boolean | 否 | 群聊请传 true，使返回的消息类型准确 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": {
    "title": "小程序",
    "we_app_message": {
      "app_name": "示例",
      "cover_media_id": "上传图片返回的 media_id",
      "page_path": "pages/index",
      "title": "小程序",
      "username": "gh_example@app"
    }
  },
  "is_group": true,
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-forward"></a>

### 转发消息 · `messages.forward`

`POST /v1/accounts/{account_id}/messages/forward`

接受 message_id、to 和可选 source_token；按当前实例的 message_id 将单条消息发送给 to。目标群聊/私聊由后台根据当前实例的群资料、通讯录、已确认私聊历史、会话同步及目标缓存自动识别；不沿用旧请求标记，缺少记录时先只读查询底层群资料，识别失败不发送。不接受 is_group 请求参数，响应和事件仍返回后台识别的 is_group。支持 text 文字、image 图片、video 视频、file 文件（含有完整凭据的大文件）、link 普通链接及 H5 视频号卡片、miniapp 小程序、card 名片；另支持 voice 语音（按原秒级时长发送）、emoji 表情和 location 位置；系统通知、rich_text 富文本、mixed 混合消息、forwarded 合并聊天记录及 service_card 客服名片暂不支持再次发送，返回 40000，不转换成其他类型。多篇图文不会只发送首篇；嵌套媒体的 attachment.media_id 可直接下载，并不代表整条混合消息可再次发送。文字保留正文但不沿用原群的 @ 通知。企微附件复用有效凭据；个微发来的图片（101）、视频（103）和文件（102）由后台下载后重新上传为企微附件再发送，普通转发最大 20 MB，视频使用独立封面。转换结果按实例缓存 48 小时并统计实际下载、上传流量，重复转发优先复用；原凭据有效期不延长，能否使用以底层实际返回为准。返回新发出的统一消息对象，产生 message.sent；不会覆盖原消息。仅同步或历史已清理的文字、链接、小程序和名片，可保留并提供 48 小时有效的 source_token；稳定 message_id 本身不因其过期而改变；小程序保留已提供的小程序 ID、路径、标题和封面媒体令牌，miniapp_id 缺失或为空也可转发，仍须有有效 username、标题、页面路径和封面令牌；不会补造应用 ID，名片使用原名片用户 ID；视频号保留 sph_feed_h5_message 的作者、描述、封面和含 eid 的原链接，字符串为明文，当前仅支持 use_h5=true 的完整 H5 卡片。旧小程序记录缺少封面令牌时需重新同步补齐，不使用原始密钥作为公开参数，关闭历史时不额外缓存正文，转发时可提供回调/同步返回的 source_token 读取原公开内容。跨实例或消息不存在返回 40400，缺少正文、卡片字段或媒体凭据失效返回 40000。受日调用额度和授权锁定限制，可使用 Idempotency-Key 避免重复请求发送。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `message_id` | body | string | 是 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调或同步返回的账号绑定原消息引用，48 小时有效；关闭历史时可配合 message_id 提供原公开内容，不跨实例复用 |
| `to` | body | string | 是 | 接收成员或群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（205 项）</summary>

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
| `quoted.message_id` | string | 原消息的稳定 weLink ID；由引用唯一标识直接计算，不填协议数值 ID 或当前回复 ID |
| `chat_id` | string | 私聊对方或群的十进制 ID 字符串 |
| `is_system` | boolean | 可选；true 表示系统会话，不对应真实群聊 |
| `is_group` | boolean | 是否真实群聊；10030 等系统会话为 false，is_system=true 标识系统会话 |
| `from` | string | 发送方；群聊为群 ID，实际成员见 sender |
| `to` | string | 接收方的十进制 ID 字符串 |
| `sender` | string | 发送成员 ID |
| `self` | boolean | 是否本账号发送 |
| `type` | string | text 文字；rich_text 富文本；image 图片；file 文件；video 视频；voice 语音；emoji 表情；link 链接/图文；location 位置；card 联系人名片；miniapp 小程序；mixed 混合消息；forwarded 合并聊天记录；service_card 客服名片；system 系统通知；unknown 未识别内容。撤回通过 message.revoked 单独推送，不与原消息去重合并；取值：text, image, file, video, voice, emoji, link, location, card, miniapp, system, unknown, rich_text, mixed, forwarded, service_card |
| `text` | string | 文本正文或已解析的企微系统通知原文 |
| `mentions` | array | 被提及成员的 ID 字符串，不用 0 或 all 表示所有人 |
| `mentions[]` | string |  |
| `mentions_all` | boolean | true 明确提及所有人；缺失不代表提及所有人 |
| `parts` | array | 顺序保留 text/emoji/mention/mention_all；底层 type=3 为表情文本，type=5 无成员 ID 为所有人，type=10 编码提及转为 mention，未知二进制部件标记 opaque |
| `parts[]` | any |  |
| `protocol_type` | integer | 底层消息类型编号，所有回调消息均保留 |
| `content` | object | 消息公开内容；emoji 的个微 104 原始字节可解析为 url/md5/width/height/name，未识别扩展保留为不透明内容；miniapp 统一为 title 及 we_app_message（miniapp_id（可选，底层未给出时省略，缺失也可发送/转发）、username、page_path、title、app_name、desc、icon_url、cover_media_id 和协议类型/版本）。封面令牌绑定实例且有效 48 小时，不暴露原始密钥；card 的被分享者为 card_user_id，本站发送记录使用 wxid。视频号 H5 卡片仍为 link，content.sph_feed_h5_message 保留作者、描述、封面、原链接及类型编码，字符串为明文。其他协议内容统一 snake_case；已解析的 system/link 不重复返回 content，空二进制标记 empty，未解码非空内容标记 opaque。rich_text 的 content.sections 是已解析展示结构，顶层 text 是本地提取的纯文字，不执行 HTML。service_card 字段为 service_id、corp_id、name、corp_name、avatar、url、verified；前两项为字符串标识。mixed/forwarded 改用 items，不公开原始嵌套凭据 |
| `content.title` | string | 小程序卡片正文标题 |
| `content.we_app_message` | object | 小程序信息；新旧底层结构统一到此对象 |
| `content.we_app_message.miniapp_id` | string | 可选的小程序应用 ID；缺失时省略。发送/转发可不填或传空字符串，非空须为 wx 加16位十六进制字符；不是登录设备 ID |
| `content.we_app_message.username` | string | 小程序原始用户名，gh_...@app |
| `content.we_app_message.page_path` | string | 原页面路径及查询参数；空字符串表示默认页面 |
| `content.we_app_message.title` | string | 卡片正文标题 |
| `content.we_app_message.app_name` | string | 小程序名称 |
| `content.we_app_message.desc` | string | 原生小程序说明 |
| `content.we_app_message.icon_url` | string | 原生图标 URL |
| `content.we_app_message.app_media_url` | string | 协议提供的回退地址 |
| `content.we_app_message.cover_media_id` | string | 绑定当前实例的封面图片令牌，48 小时有效；转发不延长有效期 |
| `content.we_app_message.type` | integer | 原生小程序类型；已验证 2，其他值保留原值不推断含义 |
| `content.we_app_message.version` | integer | 原生版本号；缺省 0 |
| `content.we_app_message.app_service_type` | integer | 原生服务类型编码；缺省 0 |
| `content.we_app_message.pkginfo_type` | integer | 原生包类型编码；缺省 0 |
| `content.wxid` | string | 本站发送的名片中，被分享者的十进制 ID |
| `content.card_user_id` | string | 收到的名片中，被分享者的十进制 ID；转发使用此 ID |
| `content.sph_feed_h5_message` | object | H5 视频号卡片；消息类型仍为 link。字符串均为明文，不使用 Base64 |
| `content.sph_feed_h5_message.url` | string | 原视频号链接，HTTPS channels.weixin.qq.com 且包含 eid；必填 |
| `content.sph_feed_h5_message.export_new_url` | string | 协议提供的备用视频号链接，须保留原 eid |
| `content.sph_feed_h5_message.cover_url` | string | 原封面 HTTP/HTTPS 地址；必填，地址失效需重新同步 |
| `content.sph_feed_h5_message.avatar` | string | 作者头像 URL |
| `content.sph_feed_h5_message.nickname` | string | 作者原昵称 |
| `content.sph_feed_h5_message.desc` | string | 原视频描述 |
| `content.sph_feed_h5_message.use_h5` | boolean | 当前仅支持 true，表示 H5 卡片 |
| `content.sph_feed_h5_message.feed_type` | integer | 原生内容类型编码；生产观察到 4，不推断其他编码业务含义 |
| `content.sph_feed_h5_message.object_id` | string | 可选视频对象标识，按原字符串保留，不转浮点数 |
| `content.sph_feed_h5_message.object_nonce_id` | string | 可选视频对象关联标识，非登录认证凭证；按原字符串保留 |
| `content.sph_feed_h5_message.width` | integer | 协议提供的宽度（像素） |
| `content.sph_feed_h5_message.height` | integer | 协议提供的高度（像素） |
| `content.sph_feed_h5_message.image_count` | integer | 协议提供的图片数量 |
| `content.sph_feed_h5_message.is_horizontal` | boolean | 协议提供的横向展示标记 |
| `content.sph_feed_h5_message.auth_icon_url` | string | 协议提供的认证图标 URL，可为空 |
| `content.sections` | object | rich_text 的已解析展示结构，不含内部映射或上报键 |
| `content.service_id` | string | service_card 客服标识，十进制字符串 |
| `content.corp_id` | string | 客服所属企业标识，十进制字符串 |
| `content.name` | string | 客服名称 |
| `content.corp_name` | string | 企业展示名 |
| `content.avatar` | string | 客服头像 |
| `content.url` | string | 客服卡片链接 |
| `content.verified` | boolean | 协议认证标志 |
| `attachment` | object | 媒体句柄和可用元数据；media_id 可直接用于下载 |
| `attachment.media_id` | string | 绑定当前实例的加密句柄；48 小时内可用于下载 |
| `attachment.is_big_file` | boolean | 文件附件：true 为企微专用大文件，按底层标识判断而非文件大小；false 为普通文件或个微文件 |
| `attachment.download_method` | string | 文件下载方式：big_file_url 调用 /media/big-file/url；media_download 调用 /media/download。个微大附件仍为 media_download |
| `attachment.filename` | string | 协议提供的文件名 |
| `attachment.size` | integer | 文件字节数 |
| `attachment.width` | integer | 图片或视频宽度 |
| `attachment.height` | integer | 图片或视频高度 |
| `attachment.duration` | integer | 协议提供的秒级时长 |
| `created_at` | string | RFC3339 消息时间 |
| `created_ts` | integer | Unix 秒级消息时间 |
| `system` | object | type=system 的系统通知，包含标题、正文及协议提供的详情链接 |
| `system.kind` | string | account_notice 账号提醒；security_notice 安全提示；template_card 业务模板卡片；mail_notice 邮件；chat_notice 会话提示；payment_receipt 收款通知；travel_notice 出行通知；moments_notice 朋友圈通知 |
| `system.title` | string | 协议提供的通知标题；没有时不返回 |
| `system.text` | string | 通知完整原文，也在消息顶层 text 返回 |
| `system.summary` | string | 502 协议另行提供的简短提示，与详细正文不同时返回 |
| `system.card` | object | 573 卡片 JSON 的展示字段，包含标题、数据行、按钮和跳转信息；过滤上报键和内部元数据，数据行的 title/sub_title 保留协议原值，不推断数值单位 |
| `system.url` | string | 协议提供的详情链接；没有链接时不返回 |
| `system.action_text` | string | 详情操作文案；没有时不返回 |
| `system.protocol_subtype` | integer | 协议原始子类型编码，不作为固定业务枚举 |
| `system.details` | object | 通知原始业务字段，按 kind 区分；payment_receipt 的 recv_amount/order_amount 为协议整数原值，金额单位及币种未验证，不擅自除以 100；保留 pay_time、wx_transid、out_trade_no、recv_vid、pay_type 等。travel_notice 保留日期/天气/行程建议及原坐标，坐标单位未验证。moments_notice 保留 sid/author_vid/seq/time/update_time/type，不公开原始媒体传输凭据 |
| `system.details.recv_amount` | integer | 收款协议整数原值；单位/币种未验证 |
| `system.details.order_amount` | integer | 订单协议整数原值；不换算元/分 |
| `system.details.wx_transid` | string | 交易标识 |
| `system.details.out_trade_no` | string | 商户订单号 |
| `system.details.recv_vid` | string | 收款成员标识 |
| `system.details.pay_time` | integer | 协议支付时间原值 |
| `system.details.pay_type` | integer | 支付类型原始编码，不猜测其他枚举 |
| `system.details.pay_type_word` | string | 协议支付类型文案 |
| `system.details.mch_info` | object | 商户展示信息 |
| `system.details.mch_info.mch_id` | string | 商户 ID |
| `system.details.mch_info.mch_name` | string | 商户名称 |
| `system.details.sid` | string | 朋友圈通知标识 |
| `system.details.author_vid` | string | 朋友圈作者 ID |
| `system.details.seq` | string | 朋友圈协议序号 |
| `system.details.time` | integer | 朋友圈时间 Unix 秒 |
| `system.details.update_time` | integer | 朋友圈更新时间 Unix 秒 |
| `system.details.type` | integer | 朋友圈原始通知类型，不当发送接口枚举 |
| `system.details.date` | string | 行程日期原文 |
| `system.details.temperature` | string | 天气温度原文 |
| `system.details.weather_type_description` | string | 天气说明 |
| `system.details.travel_suggest` | object | 行程建议；坐标保留协议整数原值，单位未验证 |
| `system.details.travel_suggest.from_location_title` | string | 出发地名称 |
| `system.details.travel_suggest.to_location_title` | string | 目的地名称 |
| `system.details.travel_suggest.from_longitude` | integer | 出发地经度原值 |
| `system.details.travel_suggest.from_latitude` | integer | 出发地纬度原值 |
| `system.details.travel_suggest.to_longitude` | integer | 目的地经度原值 |
| `system.details.travel_suggest.to_latitude` | integer | 目的地纬度原值 |
| `system.details.travel_suggest.suggest` | string | 建议文字 |
| `system.details.travel_suggest.suggest3024` | string | 协议扩展建议文字 |
| `link` | object | 原生 31 文章卡片；已解析时不重复返回 content |
| `link.title` | string | 卡片标题，也在顶层 text 返回 |
| `link.url` | string | 协议主跳转地址 |
| `link.alternate_url` | string | 协议另行提供的跳转地址 |
| `link.image_url` | string | 卡片图片地址；没有时不返回 |
| `link.description` | string | 协议提供的描述 |
| `link.source` | string | 协议提供的来源名称 |
| `link.articles` | array | 协议顺序的图文列表，每篇包含 title、url、image_url、description、alternate_url；协议未提供的字段省略 |
| `link.articles[]` | object | 顺序图文 |
| `link.articles[].title` | string | 标题 |
| `link.articles[].url` | string | 主链接 |
| `link.articles[].alternate_url` | string | 备用链接 |
| `link.articles[].image_url` | string | 图片 |
| `link.articles[].description` | string | 描述 |
| `title` | string | 可选；合并聊天记录的原始标题 |
| `items` | array | mixed/forwarded 的顺序子消息。每层最多 128 项，最多嵌套 4 层；未完整展开时 items_truncated=true。子项不是新的回调事件 |
| `items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].chat_id` | string | 可选的原始会话 ID |
| `items[].type` | string | 子项消息类型 |
| `items[].protocol_type` | integer | 协议内容类型 |
| `items[].text` | string | 子项文字 |
| `items[].sender` | string | 原发送者 ID |
| `items[].sender_name` | string | 发送者展示名 |
| `items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].parts` | array | 文字/表情/提及片段 |
| `items[].parts[]` | object |  |
| `items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].attachment.filename` | string | 文件名 |
| `items[].attachment.size` | integer | 字节数 |
| `items[].attachment.width` | integer | 宽度 |
| `items[].attachment.height` | integer | 高度 |
| `items[].attachment.duration` | integer | 秒级时长 |
| `items[].content` | object | 小程序/链接等规范化内容 |
| `items[].item_count` | integer | 该层原始子项数 |
| `items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].type` | string | 子项消息类型 |
| `items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].text` | string | 子项文字 |
| `items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].parts[]` | object |  |
| `items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `items[].items[].items` | array | 嵌套子消息，运行时最多 4 层/每层 128 项 |
| `items[].items[].items[]` | object | 顺序子消息；缺少可信原始会话/唯一标识时不提供 message_id |
| `items[].items[].items[].message_id` | string | 可选的原消息稳定 ID，仅供关联；不代表存在独立历史 |
| `items[].items[].items[].chat_id` | string | 可选的原始会话 ID |
| `items[].items[].items[].type` | string | 子项消息类型 |
| `items[].items[].items[].protocol_type` | integer | 协议内容类型 |
| `items[].items[].items[].text` | string | 子项文字 |
| `items[].items[].items[].sender` | string | 原发送者 ID |
| `items[].items[].items[].sender_name` | string | 发送者展示名 |
| `items[].items[].items[].created_ts` | integer | 原消息时间，Unix 秒；缺失不补当前时间 |
| `items[].items[].items[].parts` | array | 文字/表情/提及片段 |
| `items[].items[].items[].parts[]` | object |  |
| `items[].items[].items[].quoted` | object | 具备原始会话和有效引用块时提供 |
| `items[].items[].items[].quoted.message_id` | string | 引用目标的稳定 ID |
| `items[].items[].items[].attachment` | object | 当前实例绑定附件；可直接调用媒体下载 |
| `items[].items[].items[].attachment.media_id` | string | 48 小时有效的加密句柄 |
| `items[].items[].items[].attachment.filename` | string | 文件名 |
| `items[].items[].items[].attachment.size` | integer | 字节数 |
| `items[].items[].items[].attachment.width` | integer | 宽度 |
| `items[].items[].items[].attachment.height` | integer | 高度 |
| `items[].items[].items[].attachment.duration` | integer | 秒级时长 |
| `items[].items[].items[].content` | object | 小程序/链接等规范化内容 |
| `items[].items[].items[].item_count` | integer | 该层原始子项数 |
| `items[].items[].items[].items_truncated` | boolean | 展开受限时为 true |
| `item_count` | integer | 该层协议原始子项总数，可能大于实际展开的 items 数量 |
| `items_truncated` | boolean | 达到项数/嵌套限制时为 true，不应将此时的 items 当作完整聊天记录 |

</details>

<details><summary>请求示例</summary>

```json
{
  "message_id": "msg_example",
  "to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "attachment": {
    "download_method": "示例值",
    "duration": 0,
    "filename": "示例值",
    "height": 0,
    "is_big_file": false,
    "media_id": "示例值",
    "size": 0,
    "width": 0
  },
  "chat_id": "1688855000000001",
  "content": {
    "avatar": "",
    "card_user_id": "",
    "corp_id": "",
    "corp_name": "",
    "name": "",
    "sections": {},
    "service_id": "",
    "sph_feed_h5_message": {
      "auth_icon_url": "",
      "avatar": "",
      "cover_url": "",
      "desc": "",
      "export_new_url": "",
      "feed_type": 0,
      "height": 0,
      "image_count": 0,
      "is_horizontal": false,
      "nickname": "",
      "object_id": "",
      "object_nonce_id": "",
      "url": "",
      "use_h5": false,
      "width": 0
    },
    "title": "",
    "url": "",
    "verified": false,
    "we_app_message": {
      "app_media_url": "",
      "app_name": "",
      "app_service_type": 0,
      "cover_media_id": "",
      "desc": "",
      "icon_url": "",
      "miniapp_id": "",
      "page_path": "",
      "pkginfo_type": 0,
      "title": "",
      "type": 0,
      "username": "",
      "version": 0
    },
    "wxid": ""
  },
  "created_at": "示例值",
  "created_ts": 0,
  "from": "示例值",
  "is_group": false,
  "is_system": false,
  "item_count": 0,
  "items": [
    {
      "attachment": {
        "duration": 0,
        "filename": "",
        "height": 0,
        "media_id": "",
        "size": 0,
        "width": 0
      },
      "chat_id": "",
      "content": {},
      "created_ts": 0,
      "item_count": 0,
      "items": [
        {
          "attachment": {},
          "chat_id": "",
          "content": {},
          "created_ts": 0,
          "item_count": 0,
          "items": [],
          "items_truncated": false,
          "message_id": "",
          "parts": [],
          "protocol_type": 0,
          "quoted": {},
          "sender": "",
          "sender_name": "",
          "text": "",
          "type": ""
        }
      ],
      "items_truncated": false,
      "message_id": "",
      "parts": [
        {}
      ],
      "protocol_type": 0,
      "quoted": {
        "message_id": ""
      },
      "sender": "",
      "sender_name": "",
      "text": "",
      "type": ""
    }
  ],
  "items_truncated": false,
  "link": {
    "alternate_url": "示例值",
    "articles": [
      {
        "alternate_url": "",
        "description": "",
        "image_url": "",
        "title": "",
        "url": ""
      }
    ],
    "description": "示例值",
    "image_url": "示例值",
    "source": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "mentions": [],
  "mentions_all": false,
  "message_id": "msg_example",
  "parts": [],
  "protocol_type": 0,
  "quoted": {
    "message_id": "示例值"
  },
  "reference_id": "示例值",
  "self": false,
  "sender": "示例值",
  "sender_name": "示例值",
  "source_token": "示例值",
  "stable_message_id": "示例值",
  "summary": "示例值",
  "system": {
    "action_text": "示例值",
    "card": {},
    "details": {
      "author_vid": "",
      "date": "",
      "mch_info": {
        "mch_id": "",
        "mch_name": ""
      },
      "order_amount": 0,
      "out_trade_no": "",
      "pay_time": 0,
      "pay_type": 0,
      "pay_type_word": "",
      "recv_amount": 0,
      "recv_vid": "",
      "seq": "",
      "sid": "",
      "temperature": "",
      "time": 0,
      "travel_suggest": {
        "from_latitude": 0,
        "from_location_title": "",
        "from_longitude": 0,
        "suggest": "",
        "suggest3024": "",
        "to_latitude": 0,
        "to_location_title": "",
        "to_longitude": 0
      },
      "type": 0,
      "update_time": 0,
      "weather_type_description": "",
      "wx_transid": ""
    },
    "kind": "示例值",
    "protocol_subtype": 0,
    "summary": "示例值",
    "text": "示例值",
    "title": "示例值",
    "url": "示例值"
  },
  "text": "你好",
  "title": "示例值",
  "to": "示例值",
  "type": "text",
  "unread_user_count": 0
}
```

</details>

<a id="messages-recall"></a>

### 撤回消息 · `messages.recall`

`POST /v1/accounts/{account_id}/messages/{message_id}/recall`

撤回本实例发出的消息。message_id 使用发送结果、回调或消息同步给出的平台 ID；to 可省略，填写时必须与原消息 chat_id 一致。能否撤回及期限由协议决定。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `message_id` | path | string | 是 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调或同步返回的账号绑定原消息引用，48 小时有效；关闭历史时可配合 message_id 提供原公开内容，不跨实例复用 |
| `to` | body | string | 否 | 可省略，由原消息解析接收人/群；填写时必须等于原消息 chat_id |

#### 响应参数

<details><summary>展开 data 响应字段（2 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `message_id` | string | 被撤回的平台消息 ID |
| `recalled` | boolean | 是否撤回成功 |

</details>

<details><summary>请求示例</summary>

```json
{}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "message_id": "",
  "recalled": false
}
```

</details>

<a id="transcriptions-create"></a>

### 创建语音转文字任务 · `transcriptions.create`

`POST /v1/accounts/{account_id}/messages/{message_id}/transcription`

为 voice 语音消息创建转写任务，只接受当前实例的 message_id。返回账号绑定 task_id，有效 30 分钟；创建成功不等于已经完成。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `message_id` | path | string | 是 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调/同步返回的账号绑定原消息引用，48 小时有效。关闭历史时不额外缓存正文，请由接入方保留此引用 |

#### 响应参数

<details><summary>展开 data 响应字段（5 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `task_id` | string | 账号绑定转写任务引用 |
| `message_id` | string | 原平台语音消息 ID |
| `status` | string | processing 表示正在转写；取值：processing |
| `query_interval_ms` | integer | 建议查询间隔，毫秒 |
| `expires_in` | integer | 任务引用有效秒数，1800 |

</details>

<details><summary>请求示例</summary>

```json
{
  "source_token": "当前实例原消息返回的 source_token"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "expires_in": 0,
  "message_id": "",
  "query_interval_ms": 0,
  "status": "processing",
  "task_id": ""
}
```

</details>

<a id="transcriptions-query"></a>

### 查询语音转文字结果 · `transcriptions.query`

`POST /v1/accounts/{account_id}/transcriptions/query`

查询转写结果。使用创建任务返回的 task_id；seqId=0、scene=2 由后台处理。status=completed 时读取 text；processing 时按 query_interval_ms 间隔重试，不重复创建任务。

**缓存建议：** 建议缓存业务列表和增量游标；根据返回的变动刷新，不在每条消息后全量调用。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `task_id` | body | string | 是 | 当前实例返回的账号绑定任务引用；语音任务 30 分钟，群发任务 48 小时 |

#### 响应参数

<details><summary>展开 data 响应字段（5 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `task_id` | string | 原任务引用 |
| `status` | string | processing 处理中；completed 已完成；取值：processing, completed |
| `is_end` | boolean | 是否完成 |
| `text` | string | 转写文字，未完成时可能为空 |
| `query_interval_ms` | integer | 底层建议轮询间隔，毫秒 |

</details>

<details><summary>请求示例</summary>

```json
{
  "task_id": "当前实例返回的 task_id"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "is_end": false,
  "query_interval_ms": 0,
  "status": "processing",
  "task_id": "",
  "text": ""
}
```

</details>
