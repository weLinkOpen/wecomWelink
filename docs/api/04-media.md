[接口目录](../API.md) · [首页](../../README.md)

<a id="group-3"></a>

## 媒体

- [`media.image` · 上传图片](#media-image)
- [`media.video` · 上传视频](#media-video)
- [`media.file` · 上传文件](#media-file)
- [`media.voice` · 上传已编码语音](#media-voice)
- [`media.big_file` · 上传大文件](#media-big_file)
- [`media.download` · 下载媒体](#media-download)
- [`media.thumbnail` · 下载消息缩略图](#media-thumbnail)
- [`media.big_url` · 大文件下载地址](#media-big_url)

<a id="media-image"></a>

### 上传图片 · `media.image`

`POST /v1/accounts/{account_id}/media/image`

使用 multipart/form-data 上传图片文件，最大 20 MB。original 为布尔值：true 请求原图上传，false（默认）沿用底层普通上传。返回绑定当前实例、有效 48 小时的 media_id，可用于发送图片或发布图片朋友圈；客户端无需 Base64。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `file` | body | file | 是 | 上传文件，multipart/form-data，最大 20 MB；后台转换协议所需格式 |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |
| `original` | body | boolean | 否 | 是否请求原图上传：true 原图、false 普通上传（默认）。multipart 表单填写字符串 true/false；JSON 填写布尔值。仅图片上传及图片 URL 发送支持 |

#### 响应参数

<details><summary>展开 data 响应字段（9 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 账号绑定媒体令牌，有效 48 小时 |
| `kind` | string | image 图片、file 文件、voice 语音、video 视频 |
| `size` | integer | 协议返回的文件大小，字节 |
| `width` | integer | 图片或视频宽度，像素 |
| `height` | integer | 图片或视频高度，像素 |
| `filename` | string | 协议提供的文件名 |
| `md5` | string | 协议返回的摘要，不保证与其他规格下载相同 |
| `duration` | integer | 协议视频/语音时长，单位与具体上传类型一致 |
| `status` | any | 协议上传状态原值，类型由底层版本决定，可能为 null |

</details>

<details><summary>响应示例</summary>

```json
{
  "duration": 0,
  "filename": "",
  "height": 0,
  "kind": "image",
  "md5": "",
  "media_id": "media_example",
  "size": 0,
  "status": null,
  "width": 0
}
```

</details>

<a id="media-video"></a>

### 上传视频 · `media.video`

`POST /v1/accounts/{account_id}/media/video`

使用 multipart/form-data 上传视频，file 最大 20 MB；thumbnail 为可选封面文件，最大 2 MB，省略时通过 ffmpeg 提取首帧。返回 48 小时 media_id，发送视频使用此令牌。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `file` | body | file | 是 | 上传文件，multipart/form-data，最大 20 MB；后台转换协议所需格式 |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |
| `thumbnail` | body | file | 否 | 可选视频封面图片文件，最大 2 MB；省略时由服务端提取首帧 |

#### 响应参数

<details><summary>展开 data 响应字段（9 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 账号绑定媒体令牌，有效 48 小时 |
| `kind` | string | image 图片、file 文件、voice 语音、video 视频 |
| `size` | integer | 协议返回的文件大小，字节 |
| `width` | integer | 图片或视频宽度，像素 |
| `height` | integer | 图片或视频高度，像素 |
| `filename` | string | 协议提供的文件名 |
| `md5` | string | 协议返回的摘要，不保证与其他规格下载相同 |
| `duration` | integer | 协议视频/语音时长，单位与具体上传类型一致 |
| `status` | any | 协议上传状态原值，类型由底层版本决定，可能为 null |

</details>

<details><summary>响应示例</summary>

```json
{
  "duration": 0,
  "filename": "",
  "height": 0,
  "kind": "video",
  "md5": "",
  "media_id": "media_example",
  "size": 0,
  "status": null,
  "width": 0
}
```

</details>

<a id="media-file"></a>

### 上传文件 · `media.file`

`POST /v1/accounts/{account_id}/media/file`

使用 multipart/form-data 上传普通文件，最大 20 MB。返回绑定当前实例、有效 48 小时的 media_id，可用于发送文件；重复发送同一资源可复用有效令牌。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `file` | body | file | 是 | 上传文件，multipart/form-data，最大 20 MB；后台转换协议所需格式 |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |

#### 响应参数

<details><summary>展开 data 响应字段（9 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 账号绑定媒体令牌，有效 48 小时 |
| `kind` | string | image 图片、file 文件、voice 语音、video 视频 |
| `size` | integer | 协议返回的文件大小，字节 |
| `width` | integer | 图片或视频宽度，像素 |
| `height` | integer | 图片或视频高度，像素 |
| `filename` | string | 协议提供的文件名 |
| `md5` | string | 协议返回的摘要，不保证与其他规格下载相同 |
| `duration` | integer | 协议视频/语音时长，单位与具体上传类型一致 |
| `status` | any | 协议上传状态原值，类型由底层版本决定，可能为 null |

</details>

<details><summary>响应示例</summary>

```json
{
  "duration": 0,
  "filename": "",
  "height": 0,
  "kind": "file",
  "md5": "",
  "media_id": "media_example",
  "size": 0,
  "status": null,
  "width": 0
}
```

</details>

<a id="media-voice"></a>

### 上传已编码语音 · `media.voice`

`POST /v1/accounts/{account_id}/media/voice`

上传已经编码为企微支持格式的语音文件，最大 20 MB；不自动转码任意音频。返回 48 小时 media_id；发送语音时另填 duration 秒级时长（1–600）。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `file` | body | file | 是 | 上传文件，multipart/form-data，最大 20 MB；后台转换协议所需格式 |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |

#### 响应参数

<details><summary>展开 data 响应字段（9 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 账号绑定媒体令牌，有效 48 小时 |
| `kind` | string | image 图片、file 文件、voice 语音、video 视频 |
| `size` | integer | 协议返回的文件大小，字节 |
| `width` | integer | 图片或视频宽度，像素 |
| `height` | integer | 图片或视频高度，像素 |
| `filename` | string | 协议提供的文件名 |
| `md5` | string | 协议返回的摘要，不保证与其他规格下载相同 |
| `duration` | integer | 协议视频/语音时长，单位与具体上传类型一致 |
| `status` | any | 协议上传状态原值，类型由底层版本决定，可能为 null |

</details>

<details><summary>响应示例</summary>

```json
{
  "duration": 0,
  "filename": "",
  "height": 0,
  "kind": "voice",
  "md5": "",
  "media_id": "media_example",
  "size": 0,
  "status": null,
  "width": 0
}
```

</details>

<a id="media-big_file"></a>

### 上传大文件 · `media.big_file`

`POST /v1/accounts/{account_id}/media/big-file`

让协议节点从 url 上传大文件，立即返回 request_id/status，不代表上传完成；等待 media.uploaded 回调中的 attachment.media_id 后再发送。失败通过 media.failed 回调通知。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。异步上传仅提交HTTP请求期间持有名额，返回request_id后释放；最终结果以回调为准。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `url` | body | string | 是 | 协议或平台可读取的文件 URL；发送媒体与 media_id 至少提供一个，同时提供优先 media_id。大文件上传由协议节点读取 URL |

#### 响应参数

等待 media.uploaded 回调中的 attachment.media_id 后再发送；失败查看 media.failed。

<details><summary>展开 data 响应字段（4 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `request_id` | string | 异步上传任务 ID |
| `status` | any | 上传任务状态原值；返回不代表文件已上传完成 |
| `filename` | string | 协议文件名，可能为空 |
| `size` | integer | 协议文件字节数，可能为空 |

</details>

<details><summary>请求示例</summary>

```json
{
  "url": "https://example.com/file.txt"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "filename": "",
  "request_id": "",
  "size": 0,
  "status": null
}
```

</details>

<a id="media-download"></a>

### 下载媒体 · `media.download`

`POST /v1/accounts/{account_id}/media/download`

使用 media_id 或 message_id 下载媒体，至少提供一个；同时填写时以 message_id 对应的附件为准。同时支持企微附件与个微发来的图片（101）、视频（103）、文件（102），由后台识别并选择底层下载接口，公开参数不接收原始 URL、AES 或鉴权密钥。file_type 通常省略，由媒体令牌推断；手动指定只接受 1–5 且需匹配附件类型。返回签名 url、expires_at、content_type、size、filename，不返回 Base64。企微文件底层返回加密字节时，后台只在解密后的 MD5 与附件凭据一致时采用解密结果；调用方无需自行解密。下载响应 size 为实际文件字节数；个微回调的 size、md5 可能与底层实际下载版本不同，不作为下载文件一致性的保证。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

**缓存建议：** 下载成功后将文件保存到自己的存储；重复使用签名 URL 时以 expires_at 为准，过期重新获取。media_id 的 48 小时有效期与 URL 有效期不同。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `file_type` | body | integer | 否 | 可省略；1 原图片、2 压缩图片、3 封面图片、4 视频、5 文件。省略时图片默认 2、视频 4、文件/大文件/语音 5；指定类型需与原资源匹配，0 无效。个微图片 1 使用消息主图、2 优先使用中图（未提供则使用主图）、3 使用独立缩略图；个微视频仅支持 4 视频或 3 封面，个微文件仅支持 5。主图不保证是高清原图，取决于原消息是否提供；缺少缩略图/封面凭据返回 40000，不下载原附件替代；取值：`1` 原图片；`2` 压缩图片；`3` 封面图片；`4` 视频；`5` 文件 |
| `media_id` | body | string | 否 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `message_id` | body | string | 否 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调或同步返回的账号绑定原消息引用，48 小时有效；关闭历史时可配合 message_id 提供原公开内容，不跨实例复用 |

#### 响应参数

<details><summary>展开 data 响应字段（6 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 请求使用的媒体令牌；仅使用 message_id 请求时可为 null |
| `url` | string | 平台签名下载地址 |
| `expires_at` | string | 签名 URL 过期时间 RFC3339 |
| `content_type` | string | 文件 MIME 类型 |
| `size` | integer | 已保存文件的字节数 |
| `filename` | string | 实际保存的文件名 |

</details>

<details><summary>请求示例</summary>

```json
{
  "media_id": "当前实例上传或回调返回的 media_id"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "content_type": "image/png",
  "expires_at": "2026-10-13T12:00:00+08:00",
  "filename": "example.png",
  "media_id": "账号绑定媒体令牌",
  "size": 1024,
  "url": "https://wecom.welinkopen.com/media/example?expires=1791864000&sig=example"
}
```

</details>

<a id="media-thumbnail"></a>

### 下载消息缩略图 · `media.thumbnail`

`POST /v1/accounts/{account_id}/media/thumbnail`

下载图片/视频的底层缩略图，或为本实例已保存的本地图片生成最长边320像素的独立JPEG缩略图；message_id与本地素材media_id必须且只能提供一个。视频不做本地截帧，不覆盖原附件。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

**缓存建议：** 平台按实例和消息独立缓存预览图 7 天，命中后刷新签名 URL；接入方可缓存图片字节，链接到期后重新获取。首次下载需原附件令牌仍在 48 小时有效期内。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `media_id` | body | string | 否 | 本实例上传/下载后保存的本地图片med_素材ID，不接受原生加密附件令牌 |
| `message_id` | body | string | 否 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调或同步返回的账号绑定原消息引用，48 小时有效；关闭历史时可配合 message_id 提供原公开内容，不跨实例复用 |

#### 响应参数

<details><summary>展开 data 响应字段（7 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 独立缓存的缩略图资源 ID，不是原附件发送令牌 |
| `url` | string | 缩略图签名下载地址 |
| `expires_at` | string | 地址到期时间 RFC3339 |
| `expires_ts` | integer | 到期时间 Unix 秒 |
| `content_type` | string | 图片 MIME 类型 |
| `size` | integer | 缩略图字节数 |
| `filename` | string | 图片文件名 |

</details>

<details><summary>请求示例</summary>

```json
{
  "message_id": "msg_example"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "content_type": "image/jpeg",
  "expires_at": "2026-10-25T14:00:00+08:00",
  "expires_ts": 1792908000,
  "filename": "preview.jpg",
  "media_id": "med_preview_example",
  "size": 1024,
  "url": "https://wecom.welinkopen.com/media/preview-example?expires=1792908000&sig=example"
}
```

</details>

<a id="media-big_url"></a>

### 大文件下载地址 · `media.big_url`

`POST /v1/accounts/{account_id}/media/big-file/url`

获取腾讯大文件下载 URL，平台不抓取或缓存文件、不扣平台媒体下载流量。media_id 或 message_id 至少填写一个；filename 省略时使用附件文件名，附件无名称时必须补填。仅支持 attachment.is_big_file=true 的企微专用大文件，个微大附件仍使用普通媒体下载。地址有效期由腾讯决定，失效后重新获取。

**缓存建议：** 短期复用下载地址并尽快保存文件；协议未提供固定地址有效期，地址失效后重新获取，不要把 URL 当成永久资源。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `filename` | body | string | 否 | 文件名（含扩展名）；上传省略时使用原文件名，大文件获取地址可省略并使用附件文件名，附件无名称时必须填写与资源匹配的文件名。使用已上传 media_id 发送时不会重命名 |
| `media_id` | body | string | 否 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `message_id` | body | string | 否 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调或同步返回的账号绑定原消息引用，48 小时有效；关闭历史时可配合 message_id 提供原公开内容，不跨实例复用 |

#### 响应参数

<details><summary>展开 data 响应字段（3 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `media_id` | string | 请求中的媒体令牌 |
| `url` | string | 协议大文件下载地址，尽快保存到自己存储 |
| `filename` | string | 文件名 |

</details>

<details><summary>请求示例</summary>

```json
{
  "filename": "example.txt",
  "media_id": "当前实例上传或回调返回的 media_id"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "filename": "file.zip",
  "media_id": "账号绑定媒体令牌",
  "url": "https://example.com/cdn/file.zip"
}
```

</details>
