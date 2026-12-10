[接口目录](../API.md) · [首页](../../README.md)

<a id="group-10"></a>

## 朋友圈

- [`moments.list` · 客户朋友圈列表](#moments-list)
- [`moments.get` · 客户朋友圈详情](#moments-get)
- [`moments.publish` · 发布文字朋友圈](#moments-publish)
- [`moments.images` · 发布图片朋友圈](#moments-images)
- [`moments.video` · 发布视频朋友圈](#moments-video)
- [`moments.comment` · 评论客户朋友圈](#moments-comment)
- [`moments.comment_delete` · 删除评论](#moments-comment_delete)
- [`moments.like` · 点赞或取消点赞](#moments-like)
- [`moments.signature` · 设置朋友圈签名](#moments-signature)
- [`moments.delete` · 删除客户朋友圈](#moments-delete)

<a id="moments-list"></a>

### 客户朋友圈列表 · `moments.list`

`GET /v1/accounts/{account_id}/moments`

读取客户朋友圈列表，limit 默认 20，seq 首次为 0；下一页使用本页最后一条记录的 seq（不是 sid）。空页结束本轮。max_id 为旧版兼容别名，同样填写 seq；两者同时传入必须相同。各实例独立保存游标，建议以十进制字符串传入以避免精度丢失。

**缓存建议：** 缓存已读取的朋友圈及分页位置，建议 1–5 分钟；收到 moments.changed 或发布、删除、互动成功后刷新相关数据。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `limit` | query | integer | 否 | 每次读取条数，默认 20；协议是否有更多数据以实际响应为准 |
| `max_id` | query | string | 否 | 已弃用的朋友圈 seq 兼容别名；填写上页最后一条记录的 seq，不能填写 sid。建议改用 seq，与 seq 同传时必须一致 |
| `seq` | query | string | 否 | 朋友圈分页序号，首次为 0，之后填写本页最后一条记录的 seq；非负 uint64 十进制字符串（也兼容 JSON 整数），不是朋友圈 sid |

#### 响应参数

列表 data 是数组，不是 items 包装；下一次 seq 使用本页最后一条记录的 seq（不是 sid），max_id 为同一 seq 的兼容别名。空页结束本轮；底层空数据可能表现为 success 对象。

<details><summary>展开 data 响应字段（45 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `[]` | object | 朋友圈 |
| `[].sid` | string | 朋友圈 ID，用于后续详情/点赞/删除 |
| `[].post_id` | string | 协议帖子标识 |
| `[].author_vid` | string | 发布者 ID |
| `[].seq` | string | 朋友圈协议序号，不是外部联系人 seq |
| `[].content` | string | 协议朋友圈正文，可能包含编码后的结构化媒体内容 |
| `[].type` | integer | 协议朋友圈类型编码，不直接当发送接口枚举 |
| `[].time` | integer | 发布时间 Unix 秒 |
| `[].update_time` | integer | 更新时间 Unix 秒 |
| `[].visible_type` | integer | 原生可见范围编码 |
| `[].flag` | integer | 原生帖子标记 |
| `[].task_sid` | string | 关联群发/发布任务标识 |
| `[].xid` | array | 协议提供的可见成员范围，仅详情可能返回 |
| `[].xid[]` | string |  |
| `[].like_list` | array | 点赞记录 |
| `[].like_list[]` | object | 点赞 |
| `[].like_list[].xid` | string | 点赞成员 ID |
| `[].like_list[].sid` | string | 关联朋友圈 ID |
| `[].like_list[].time` | integer | 点赞时间 Unix 秒 |
| `[].media_list` | array | 底层实际提供的媒体元数据 |
| `[].media_list[]` | object | 媒体 |
| `[].media_list[].file_id` | string | SNS 业务媒体标识，不是聊天媒体令牌 |
| `[].media_list[].type` | integer | 1 图片、2 视频、3 封面；其他原值不推断 |
| `[].media_list[].size` | integer | 协议文件大小 |
| `[].media_list[].width` | integer | 宽度 |
| `[].media_list[].height` | integer | 高度 |
| `[].media_list[].duration` | integer | 协议媒体时长 |
| `[].media_list[].md5` | string | 协议摘要 |
| `[].media_list[].store_type` | integer | 协议存储类型 |
| `[].link_info` | object | 协议提供的朋友圈链接 |
| `[].link_info.title` | string | 标题 |
| `[].link_info.content_url` | string | 目标 URL |
| `[].comment_list` | array | 协议提供的评论集合 |
| `[].comment_list[]` | object | 评论 |
| `[].comment_list[].comment_id` | string | 评论 ID |
| `[].comment_list[].from_id` | string | 评论者 ID |
| `[].comment_list[].comment` | string | 评论正文 |
| `[].comment_list[].time` | integer | 评论时间 Unix 秒 |
| `[].comment_list[].sid` | string | 关联朋友圈 ID |
| `[].poi_info` | object | 协议提供的地点信息 |
| `[].poi_info.city` | string | 城市 |
| `[].poi_info.poi_name` | string | 地点名称 |
| `[].poi_info.poi_address` | string | 地点地址 |
| `[].poi_info.latitude` | string | 纬度原值 |
| `[].poi_info.longitude` | string | 经度原值 |

</details>

<details><summary>响应示例</summary>

```json
[
  {
    "author_vid": "",
    "comment_list": [
      {
        "comment": "",
        "comment_id": "",
        "from_id": "",
        "sid": "",
        "time": 0
      }
    ],
    "content": "示例朋友圈",
    "flag": 0,
    "like_list": [
      {
        "sid": "",
        "time": 0,
        "xid": ""
      }
    ],
    "link_info": {
      "content_url": "",
      "title": ""
    },
    "media_list": [
      {
        "duration": 0,
        "file_id": "",
        "height": 0,
        "md5": "",
        "size": 0,
        "store_type": 0,
        "type": 0,
        "width": 0
      }
    ],
    "poi_info": {
      "city": "",
      "latitude": "",
      "longitude": "",
      "poi_address": "",
      "poi_name": ""
    },
    "post_id": "",
    "seq": "",
    "sid": "7695000000000000001",
    "task_sid": "",
    "time": 0,
    "type": 0,
    "update_time": 0,
    "visible_type": 0,
    "xid": []
  }
]
```

</details>

<a id="moments-get"></a>

### 客户朋友圈详情 · `moments.get`

`GET /v1/accounts/{account_id}/moments/{moment_id}`

客户朋友圈详情。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 按实例及 moment_id 缓存详情，建议 1–5 分钟；评论、点赞、删除或 moments.changed 后刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `moment_id` | path | string | 是 | 客户朋友圈列表返回的朋友圈 ID，十进制字符串；不是 message_id |

#### 响应参数

<details><summary>展开 data 响应字段（44 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `sid` | string | 朋友圈 ID，用于后续详情/点赞/删除 |
| `post_id` | string | 协议帖子标识 |
| `author_vid` | string | 发布者 ID |
| `seq` | string | 朋友圈协议序号，不是外部联系人 seq |
| `content` | string | 协议朋友圈正文，可能包含编码后的结构化媒体内容 |
| `type` | integer | 协议朋友圈类型编码，不直接当发送接口枚举 |
| `time` | integer | 发布时间 Unix 秒 |
| `update_time` | integer | 更新时间 Unix 秒 |
| `visible_type` | integer | 原生可见范围编码 |
| `flag` | integer | 原生帖子标记 |
| `task_sid` | string | 关联群发/发布任务标识 |
| `xid` | array | 协议提供的可见成员范围，仅详情可能返回 |
| `xid[]` | string |  |
| `like_list` | array | 点赞记录 |
| `like_list[]` | object | 点赞 |
| `like_list[].xid` | string | 点赞成员 ID |
| `like_list[].sid` | string | 关联朋友圈 ID |
| `like_list[].time` | integer | 点赞时间 Unix 秒 |
| `media_list` | array | 底层实际提供的媒体元数据 |
| `media_list[]` | object | 媒体 |
| `media_list[].file_id` | string | SNS 业务媒体标识，不是聊天媒体令牌 |
| `media_list[].type` | integer | 1 图片、2 视频、3 封面；其他原值不推断 |
| `media_list[].size` | integer | 协议文件大小 |
| `media_list[].width` | integer | 宽度 |
| `media_list[].height` | integer | 高度 |
| `media_list[].duration` | integer | 协议媒体时长 |
| `media_list[].md5` | string | 协议摘要 |
| `media_list[].store_type` | integer | 协议存储类型 |
| `link_info` | object | 协议提供的朋友圈链接 |
| `link_info.title` | string | 标题 |
| `link_info.content_url` | string | 目标 URL |
| `comment_list` | array | 协议提供的评论集合 |
| `comment_list[]` | object | 评论 |
| `comment_list[].comment_id` | string | 评论 ID |
| `comment_list[].from_id` | string | 评论者 ID |
| `comment_list[].comment` | string | 评论正文 |
| `comment_list[].time` | integer | 评论时间 Unix 秒 |
| `comment_list[].sid` | string | 关联朋友圈 ID |
| `poi_info` | object | 协议提供的地点信息 |
| `poi_info.city` | string | 城市 |
| `poi_info.poi_name` | string | 地点名称 |
| `poi_info.poi_address` | string | 地点地址 |
| `poi_info.latitude` | string | 纬度原值 |
| `poi_info.longitude` | string | 经度原值 |

</details>

<details><summary>响应示例</summary>

```json
{
  "author_vid": "",
  "comment_list": [
    {
      "comment": "",
      "comment_id": "",
      "from_id": "",
      "sid": "",
      "time": 0
    }
  ],
  "content": "示例朋友圈",
  "flag": 0,
  "like_list": [
    {
      "sid": "",
      "time": 0,
      "xid": ""
    }
  ],
  "link_info": {
    "content_url": "",
    "title": ""
  },
  "media_list": [
    {
      "duration": 0,
      "file_id": "",
      "height": 0,
      "md5": "",
      "size": 0,
      "store_type": 0,
      "type": 0,
      "width": 0
    }
  ],
  "poi_info": {
    "city": "",
    "latitude": "",
    "longitude": "",
    "poi_address": "",
    "poi_name": ""
  },
  "post_id": "",
  "seq": "",
  "sid": "7695000000000000001",
  "task_sid": "",
  "time": 0,
  "type": 0,
  "update_time": 0,
  "visible_type": 0,
  "xid": []
}
```

</details>

<a id="moments-publish"></a>

### 发布文字朋友圈 · `moments.publish`

`POST /v1/accounts/{account_id}/moments`

发布客户朋友圈文字或链接。content 与 link_info.content_url 至少填写一项；可选 type、poi_info、link_info 见参数说明。图片、视频分别使用对应接口，不把原始媒体凭证作为公开参数。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 否 | 朋友圈文字；与 link_info.content_url 至少填写一项 |
| `link_info` | body | object | 否 | 可选朋友圈链接对象；当前底层已确认 title、content_url。非空对象必须提供有效 HTTP/HTTPS content_url；未知字段拒绝，不将未确认的 wx_finder_info 静默透传 |
| `poi_info` | body | object | 否 | 可选朋友圈位置对象，底层六个字段均为字符串；经纬度也可输入 JSON 数值，后台转为十进制字符串；不是客户可见范围 |
| `type` | body | integer | 否 | 可选底层朋友圈原始类型编码，0–4294967295；底层文档仅给出示例 1，未提供完整枚举，不推断其余编码含义。普通发布建议省略，不能用它替代图片/视频专用接口 |
| `visible_to` | body | array | 否 | 外部联系人同步返回的客户 wxid 数组；省略使用底层默认范围，指定时必须为非空数组，内部成员 ID 会被拒绝 |

#### 响应参数

<details><summary>展开 data 响应字段（52 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `post_info` | object | 已发布帖子信息 |
| `post_info.sid` | string | 朋友圈 ID，用于后续详情/点赞/删除 |
| `post_info.post_id` | string | 协议帖子标识 |
| `post_info.author_vid` | string | 发布者 ID |
| `post_info.seq` | string | 朋友圈协议序号，不是外部联系人 seq |
| `post_info.content` | string | 协议朋友圈正文，可能包含编码后的结构化媒体内容 |
| `post_info.type` | integer | 协议朋友圈类型编码，不直接当发送接口枚举 |
| `post_info.time` | integer | 发布时间 Unix 秒 |
| `post_info.update_time` | integer | 更新时间 Unix 秒 |
| `post_info.visible_type` | integer | 原生可见范围编码 |
| `post_info.flag` | integer | 原生帖子标记 |
| `post_info.task_sid` | string | 关联群发/发布任务标识 |
| `post_info.xid` | array | 协议提供的可见成员范围，仅详情可能返回 |
| `post_info.xid[]` | string |  |
| `post_info.like_list` | array | 点赞记录 |
| `post_info.like_list[]` | object | 点赞 |
| `post_info.like_list[].xid` | string | 点赞成员 ID |
| `post_info.like_list[].sid` | string | 关联朋友圈 ID |
| `post_info.like_list[].time` | integer | 点赞时间 Unix 秒 |
| `post_info.media_list` | array | 底层实际提供的媒体元数据 |
| `post_info.media_list[]` | object | 媒体 |
| `post_info.media_list[].file_id` | string | SNS 业务媒体标识，不是聊天媒体令牌 |
| `post_info.media_list[].type` | integer | 1 图片、2 视频、3 封面；其他原值不推断 |
| `post_info.media_list[].size` | integer | 协议文件大小 |
| `post_info.media_list[].width` | integer | 宽度 |
| `post_info.media_list[].height` | integer | 高度 |
| `post_info.media_list[].duration` | integer | 协议媒体时长 |
| `post_info.media_list[].md5` | string | 协议摘要 |
| `post_info.media_list[].store_type` | integer | 协议存储类型 |
| `post_info.link_info` | object | 协议提供的朋友圈链接 |
| `post_info.link_info.title` | string | 标题 |
| `post_info.link_info.content_url` | string | 目标 URL |
| `post_info.comment_list` | array | 协议提供的评论集合 |
| `post_info.comment_list[]` | object | 评论 |
| `post_info.comment_list[].comment_id` | string | 评论 ID |
| `post_info.comment_list[].from_id` | string | 评论者 ID |
| `post_info.comment_list[].comment` | string | 评论正文 |
| `post_info.comment_list[].time` | integer | 评论时间 Unix 秒 |
| `post_info.comment_list[].sid` | string | 关联朋友圈 ID |
| `post_info.poi_info` | object | 协议提供的地点信息 |
| `post_info.poi_info.city` | string | 城市 |
| `post_info.poi_info.poi_name` | string | 地点名称 |
| `post_info.poi_info.poi_address` | string | 地点地址 |
| `post_info.poi_info.latitude` | string | 纬度原值 |
| `post_info.poi_info.longitude` | string | 经度原值 |
| `base_rsp` | object | 协议业务结果 |
| `base_rsp.ret_code` | integer | 协议结果码，区别于外层平台 code |
| `total_send_cnt` | integer | 协议累计发送数量 |
| `corp_limit_line` | object | 协议企业发送限制信息 |
| `corp_limit_line.valid_time` | integer | 协议限制有效时间原值 |
| `limit_line` | object | 协议发送限制信息 |
| `limit_line.valid_time` | integer | 协议限制有效时间原值 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": "你好，来自 weLink 企微",
  "link_info": {
    "content_url": "https://example.com/article",
    "title": "示例文章"
  },
  "poi_info": {
    "city": "上海",
    "latitude": "31.2",
    "longitude": "121.4",
    "poi_address": "示例地址"
  },
  "type": 0,
  "visible_to": [
    "13102693795299138"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "base_rsp": {
    "ret_code": 0
  },
  "corp_limit_line": {
    "valid_time": 0
  },
  "limit_line": {
    "valid_time": 0
  },
  "post_info": {
    "author_vid": "",
    "comment_list": [
      {
        "comment": "",
        "comment_id": "",
        "from_id": "",
        "sid": "",
        "time": 0
      }
    ],
    "content": "示例朋友圈",
    "flag": 0,
    "like_list": [
      {
        "sid": "",
        "time": 0,
        "xid": ""
      }
    ],
    "link_info": {
      "content_url": "",
      "title": ""
    },
    "media_list": [
      {
        "duration": 0,
        "file_id": "",
        "height": 0,
        "md5": "",
        "size": 0,
        "store_type": 0,
        "type": 0,
        "width": 0
      }
    ],
    "poi_info": {
      "city": "",
      "latitude": "",
      "longitude": "",
      "poi_address": "",
      "poi_name": ""
    },
    "post_id": "",
    "seq": "",
    "sid": "7695000000000000001",
    "task_sid": "",
    "time": 0,
    "type": 0,
    "update_time": 0,
    "visible_type": 0,
    "xid": []
  },
  "total_send_cnt": 0
}
```

</details>

<a id="moments-images"></a>

### 发布图片朋友圈 · `moments.images`

`POST /v1/accounts/{account_id}/moments/images`

发布 1–9 张图片朋友圈。media_ids 使用本实例上传图片接口返回的 media_id。平台自动转换为朋友圈专用素材，等待底层上传完成并校验原图后才发布；失败或等待超时不会发布。首次转换最多等待 90 秒，建议调用方超时不少于 120 秒；重用同一素材会复用已完成的转换。旧的图片 media_id 无需更换。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 否 | 可选朋友圈文字，省略时只发布图片或视频 |
| `link_info` | body | object | 否 | 可选朋友圈链接对象；当前底层已确认 title、content_url。非空对象必须提供有效 HTTP/HTTPS content_url；未知字段拒绝，不将未确认的 wx_finder_info 静默透传 |
| `media_ids` | body | array | 是 | 图片 media_id 数组，按展示顺序填写；使用当前实例的上传图片接口返回值 |
| `poi_info` | body | object | 否 | 可选朋友圈位置对象，底层六个字段均为字符串；经纬度也可输入 JSON 数值，后台转为十进制字符串；不是客户可见范围 |
| `type` | body | integer | 否 | 可选底层朋友圈原始类型编码，0–4294967295；底层文档仅给出示例 1，未提供完整枚举，不推断其余编码含义。普通发布建议省略，不能用它替代图片/视频专用接口 |
| `visible_to` | body | array | 否 | 外部联系人同步返回的客户 wxid 数组；省略使用底层默认范围，指定时必须为非空数组，内部成员 ID 会被拒绝 |

#### 响应参数

<details><summary>展开 data 响应字段（52 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `post_info` | object | 已发布帖子信息 |
| `post_info.sid` | string | 朋友圈 ID，用于后续详情/点赞/删除 |
| `post_info.post_id` | string | 协议帖子标识 |
| `post_info.author_vid` | string | 发布者 ID |
| `post_info.seq` | string | 朋友圈协议序号，不是外部联系人 seq |
| `post_info.content` | string | 协议朋友圈正文，可能包含编码后的结构化媒体内容 |
| `post_info.type` | integer | 协议朋友圈类型编码，不直接当发送接口枚举 |
| `post_info.time` | integer | 发布时间 Unix 秒 |
| `post_info.update_time` | integer | 更新时间 Unix 秒 |
| `post_info.visible_type` | integer | 原生可见范围编码 |
| `post_info.flag` | integer | 原生帖子标记 |
| `post_info.task_sid` | string | 关联群发/发布任务标识 |
| `post_info.xid` | array | 协议提供的可见成员范围，仅详情可能返回 |
| `post_info.xid[]` | string |  |
| `post_info.like_list` | array | 点赞记录 |
| `post_info.like_list[]` | object | 点赞 |
| `post_info.like_list[].xid` | string | 点赞成员 ID |
| `post_info.like_list[].sid` | string | 关联朋友圈 ID |
| `post_info.like_list[].time` | integer | 点赞时间 Unix 秒 |
| `post_info.media_list` | array | 底层实际提供的媒体元数据 |
| `post_info.media_list[]` | object | 媒体 |
| `post_info.media_list[].file_id` | string | SNS 业务媒体标识，不是聊天媒体令牌 |
| `post_info.media_list[].type` | integer | 1 图片、2 视频、3 封面；其他原值不推断 |
| `post_info.media_list[].size` | integer | 协议文件大小 |
| `post_info.media_list[].width` | integer | 宽度 |
| `post_info.media_list[].height` | integer | 高度 |
| `post_info.media_list[].duration` | integer | 协议媒体时长 |
| `post_info.media_list[].md5` | string | 协议摘要 |
| `post_info.media_list[].store_type` | integer | 协议存储类型 |
| `post_info.link_info` | object | 协议提供的朋友圈链接 |
| `post_info.link_info.title` | string | 标题 |
| `post_info.link_info.content_url` | string | 目标 URL |
| `post_info.comment_list` | array | 协议提供的评论集合 |
| `post_info.comment_list[]` | object | 评论 |
| `post_info.comment_list[].comment_id` | string | 评论 ID |
| `post_info.comment_list[].from_id` | string | 评论者 ID |
| `post_info.comment_list[].comment` | string | 评论正文 |
| `post_info.comment_list[].time` | integer | 评论时间 Unix 秒 |
| `post_info.comment_list[].sid` | string | 关联朋友圈 ID |
| `post_info.poi_info` | object | 协议提供的地点信息 |
| `post_info.poi_info.city` | string | 城市 |
| `post_info.poi_info.poi_name` | string | 地点名称 |
| `post_info.poi_info.poi_address` | string | 地点地址 |
| `post_info.poi_info.latitude` | string | 纬度原值 |
| `post_info.poi_info.longitude` | string | 经度原值 |
| `base_rsp` | object | 协议业务结果 |
| `base_rsp.ret_code` | integer | 协议结果码，区别于外层平台 code |
| `total_send_cnt` | integer | 协议累计发送数量 |
| `corp_limit_line` | object | 协议企业发送限制信息 |
| `corp_limit_line.valid_time` | integer | 协议限制有效时间原值 |
| `limit_line` | object | 协议发送限制信息 |
| `limit_line.valid_time` | integer | 协议限制有效时间原值 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": "你好，来自 weLink 企微",
  "link_info": {
    "content_url": "https://example.com/article",
    "title": "示例文章"
  },
  "media_ids": [
    "上传图片返回的 media_id"
  ],
  "poi_info": {
    "city": "上海",
    "latitude": "31.2",
    "longitude": "121.4",
    "poi_address": "示例地址"
  },
  "type": 0,
  "visible_to": [
    "13102693795299138"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "base_rsp": {
    "ret_code": 0
  },
  "corp_limit_line": {
    "valid_time": 0
  },
  "limit_line": {
    "valid_time": 0
  },
  "post_info": {
    "author_vid": "",
    "comment_list": [
      {
        "comment": "",
        "comment_id": "",
        "from_id": "",
        "sid": "",
        "time": 0
      }
    ],
    "content": "示例朋友圈",
    "flag": 0,
    "like_list": [
      {
        "sid": "",
        "time": 0,
        "xid": ""
      }
    ],
    "link_info": {
      "content_url": "",
      "title": ""
    },
    "media_list": [
      {
        "duration": 0,
        "file_id": "",
        "height": 0,
        "md5": "",
        "size": 0,
        "store_type": 0,
        "type": 0,
        "width": 0
      }
    ],
    "poi_info": {
      "city": "",
      "latitude": "",
      "longitude": "",
      "poi_address": "",
      "poi_name": ""
    },
    "post_id": "",
    "seq": "",
    "sid": "7695000000000000001",
    "task_sid": "",
    "time": 0,
    "type": 0,
    "update_time": 0,
    "visible_type": 0,
    "xid": []
  },
  "total_send_cnt": 0
}
```

</details>

<a id="moments-video"></a>

### 发布视频朋友圈 · `moments.video`

`POST /v1/accounts/{account_id}/moments/video`

发布视频朋友圈。media_id 使用上传视频返回的令牌，thumbnail_media_id 使用上传图片返回的封面令牌；duration 为正整数秒。平台分别转换视频和封面为朋友圈专用素材，全部上传完成后才发布；首次转换最多等待 90 秒，建议调用方超时不少于 120 秒。
同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 否 | 可选朋友圈文字，省略时只发布图片或视频 |
| `duration` | body | integer | 是 | 视频时长，单位秒，正整数 |
| `link_info` | body | object | 否 | 可选朋友圈链接对象；当前底层已确认 title、content_url。非空对象必须提供有效 HTTP/HTTPS content_url；未知字段拒绝，不将未确认的 wx_finder_info 静默透传 |
| `media_id` | body | string | 是 | 上传或回调返回的账号绑定媒体令牌，有效期 48 小时 |
| `poi_info` | body | object | 否 | 可选朋友圈位置对象，底层六个字段均为字符串；经纬度也可输入 JSON 数值，后台转为十进制字符串；不是客户可见范围 |
| `thumbnail_media_id` | body | string | 是 | 当前实例上传图片接口返回的封面 media_id |
| `type` | body | integer | 否 | 可选底层朋友圈原始类型编码，0–4294967295；底层文档仅给出示例 1，未提供完整枚举，不推断其余编码含义。普通发布建议省略，不能用它替代图片/视频专用接口 |
| `visible_to` | body | array | 否 | 外部联系人同步返回的客户 wxid 数组；省略使用底层默认范围，指定时必须为非空数组，内部成员 ID 会被拒绝 |

#### 响应参数

<details><summary>展开 data 响应字段（52 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `post_info` | object | 已发布帖子信息 |
| `post_info.sid` | string | 朋友圈 ID，用于后续详情/点赞/删除 |
| `post_info.post_id` | string | 协议帖子标识 |
| `post_info.author_vid` | string | 发布者 ID |
| `post_info.seq` | string | 朋友圈协议序号，不是外部联系人 seq |
| `post_info.content` | string | 协议朋友圈正文，可能包含编码后的结构化媒体内容 |
| `post_info.type` | integer | 协议朋友圈类型编码，不直接当发送接口枚举 |
| `post_info.time` | integer | 发布时间 Unix 秒 |
| `post_info.update_time` | integer | 更新时间 Unix 秒 |
| `post_info.visible_type` | integer | 原生可见范围编码 |
| `post_info.flag` | integer | 原生帖子标记 |
| `post_info.task_sid` | string | 关联群发/发布任务标识 |
| `post_info.xid` | array | 协议提供的可见成员范围，仅详情可能返回 |
| `post_info.xid[]` | string |  |
| `post_info.like_list` | array | 点赞记录 |
| `post_info.like_list[]` | object | 点赞 |
| `post_info.like_list[].xid` | string | 点赞成员 ID |
| `post_info.like_list[].sid` | string | 关联朋友圈 ID |
| `post_info.like_list[].time` | integer | 点赞时间 Unix 秒 |
| `post_info.media_list` | array | 底层实际提供的媒体元数据 |
| `post_info.media_list[]` | object | 媒体 |
| `post_info.media_list[].file_id` | string | SNS 业务媒体标识，不是聊天媒体令牌 |
| `post_info.media_list[].type` | integer | 1 图片、2 视频、3 封面；其他原值不推断 |
| `post_info.media_list[].size` | integer | 协议文件大小 |
| `post_info.media_list[].width` | integer | 宽度 |
| `post_info.media_list[].height` | integer | 高度 |
| `post_info.media_list[].duration` | integer | 协议媒体时长 |
| `post_info.media_list[].md5` | string | 协议摘要 |
| `post_info.media_list[].store_type` | integer | 协议存储类型 |
| `post_info.link_info` | object | 协议提供的朋友圈链接 |
| `post_info.link_info.title` | string | 标题 |
| `post_info.link_info.content_url` | string | 目标 URL |
| `post_info.comment_list` | array | 协议提供的评论集合 |
| `post_info.comment_list[]` | object | 评论 |
| `post_info.comment_list[].comment_id` | string | 评论 ID |
| `post_info.comment_list[].from_id` | string | 评论者 ID |
| `post_info.comment_list[].comment` | string | 评论正文 |
| `post_info.comment_list[].time` | integer | 评论时间 Unix 秒 |
| `post_info.comment_list[].sid` | string | 关联朋友圈 ID |
| `post_info.poi_info` | object | 协议提供的地点信息 |
| `post_info.poi_info.city` | string | 城市 |
| `post_info.poi_info.poi_name` | string | 地点名称 |
| `post_info.poi_info.poi_address` | string | 地点地址 |
| `post_info.poi_info.latitude` | string | 纬度原值 |
| `post_info.poi_info.longitude` | string | 经度原值 |
| `base_rsp` | object | 协议业务结果 |
| `base_rsp.ret_code` | integer | 协议结果码，区别于外层平台 code |
| `total_send_cnt` | integer | 协议累计发送数量 |
| `corp_limit_line` | object | 协议企业发送限制信息 |
| `corp_limit_line.valid_time` | integer | 协议限制有效时间原值 |
| `limit_line` | object | 协议发送限制信息 |
| `limit_line.valid_time` | integer | 协议限制有效时间原值 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": "你好，来自 weLink 企微",
  "duration": 5,
  "link_info": {
    "content_url": "https://example.com/article",
    "title": "示例文章"
  },
  "media_id": "当前实例上传或回调返回的 media_id",
  "poi_info": {
    "city": "上海",
    "latitude": "31.2",
    "longitude": "121.4",
    "poi_address": "示例地址"
  },
  "thumbnail_media_id": "上传封面图片返回的 media_id",
  "type": 0,
  "visible_to": [
    "13102693795299138"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "base_rsp": {
    "ret_code": 0
  },
  "corp_limit_line": {
    "valid_time": 0
  },
  "limit_line": {
    "valid_time": 0
  },
  "post_info": {
    "author_vid": "",
    "comment_list": [
      {
        "comment": "",
        "comment_id": "",
        "from_id": "",
        "sid": "",
        "time": 0
      }
    ],
    "content": "示例朋友圈",
    "flag": 0,
    "like_list": [
      {
        "sid": "",
        "time": 0,
        "xid": ""
      }
    ],
    "link_info": {
      "content_url": "",
      "title": ""
    },
    "media_list": [
      {
        "duration": 0,
        "file_id": "",
        "height": 0,
        "md5": "",
        "size": 0,
        "store_type": 0,
        "type": 0,
        "width": 0
      }
    ],
    "poi_info": {
      "city": "",
      "latitude": "",
      "longitude": "",
      "poi_address": "",
      "poi_name": ""
    },
    "post_id": "",
    "seq": "",
    "sid": "7695000000000000001",
    "task_sid": "",
    "time": 0,
    "type": 0,
    "update_time": 0,
    "visible_type": 0,
    "xid": []
  },
  "total_send_cnt": 0
}
```

</details>

<a id="moments-comment"></a>

### 评论客户朋友圈 · `moments.comment`

`POST /v1/accounts/{account_id}/moments/{moment_id}/comments`

评论客户朋友圈。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 是 | 消息或操作正文，结构见请求示例；嵌套字段使用 snake_case，不接受原生凭证字段 |
| `moment_id` | path | string | 是 | 客户朋友圈列表返回的朋友圈 ID，十进制字符串；不是 message_id |
| `reply_to` | body | string | 否 | 可选，被回复评论的 ID，十进制字符串；省略表示直接评论朋友圈 |

#### 响应参数

<details><summary>展开 data 响应字段（3 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `comment_id` | string | 新评论 ID |
| `base_rsp` | object | 协议业务结果 |
| `base_rsp.ret_code` | integer | 协议结果码 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": "你好，来自 weLink 企微",
  "reply_to": "1688855000000001"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "base_rsp": {
    "ret_code": 0
  },
  "comment_id": ""
}
```

</details>

<a id="moments-comment_delete"></a>

### 删除评论 · `moments.comment_delete`

`DELETE /v1/accounts/{account_id}/moments/{moment_id}/comments/{comment_id}`

删除评论。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `comment_id` | path | string | 是 | 客户朋友圈详情返回的评论 ID，十进制字符串 |
| `moment_id` | path | string | 是 | 客户朋友圈列表返回的朋友圈 ID，十进制字符串；不是 message_id |

#### 响应参数

<details><summary>展开 data 响应字段（2 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `base_rsp` | object | 协议业务结果 |
| `base_rsp.ret_code` | integer | 协议结果码 |

</details>

<details><summary>响应示例</summary>

```json
{
  "base_rsp": {
    "ret_code": 0
  }
}
```

</details>

<a id="moments-like"></a>

### 点赞或取消点赞 · `moments.like`

`PUT /v1/accounts/{account_id}/moments/{moment_id}/like`

点赞或取消点赞。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `cancel` | body | boolean | 是 | 布尔值 false 点赞、true 取消点赞 |
| `moment_id` | path | string | 是 | 客户朋友圈列表返回的朋友圈 ID，十进制字符串；不是 message_id |

#### 响应参数

<details><summary>展开 data 响应字段（2 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `base_rsp` | object | 协议业务结果 |
| `base_rsp.ret_code` | integer | 协议结果码 |

</details>

<details><summary>请求示例</summary>

```json
{
  "cancel": true
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "base_rsp": {
    "ret_code": 0
  }
}
```

</details>

<a id="moments-signature"></a>

### 设置朋友圈签名 · `moments.signature`

`PUT /v1/accounts/{account_id}/moments/signature`

设置朋友圈签名。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 是 | 消息或操作正文，结构见请求示例；嵌套字段使用 snake_case，不接受原生凭证字段 |

#### 响应参数

以外层 code=0 判断本次请求成功；data 可能为空对象或 success=true，不据此推断其他后续事件。

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层无业务数据时由平台返回 true；部分版本可能直接返回空对象 |

</details>

<details><summary>请求示例</summary>

```json
{
  "content": "你好，来自 weLink 企微"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "success": true
}
```

</details>

<a id="moments-delete"></a>

### 删除客户朋友圈 · `moments.delete`

`DELETE /v1/accounts/{account_id}/moments/{moment_id}`

删除客户朋友圈。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `moment_id` | path | string | 是 | 客户朋友圈列表返回的朋友圈 ID，十进制字符串；不是 message_id |

#### 响应参数

<details><summary>展开 data 响应字段（2 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `base_rsp` | object | 协议业务结果 |
| `base_rsp.ret_code` | integer | 协议结果码 |

</details>

<details><summary>响应示例</summary>

```json
{
  "base_rsp": {
    "ret_code": 0
  }
}
```

</details>
