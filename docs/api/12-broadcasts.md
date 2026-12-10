[接口目录](../API.md) · [首页](../../README.md)

<a id="group-11"></a>

## 群发助手

- [`broadcasts.rules` · 群发规则及额度](#broadcasts-rules)
- [`broadcasts.materials` · 群发素材库](#broadcasts-materials)
- [`broadcasts.pending` · 待发送群发任务](#broadcasts-pending)
- [`broadcasts.records` · 群发记录](#broadcasts-records)
- [`broadcasts.create` · 创建群发任务](#broadcasts-create)
- [`broadcasts.status` · 查询群发状态](#broadcasts-status)
- [`broadcasts.send_pending` · 执行待发送任务](#broadcasts-send_pending)

<a id="broadcasts-rules"></a>

### 群发规则及额度 · `broadcasts.rules`

`GET /v1/accounts/{account_id}/broadcasts/rules`

读取当前账号适用的客户/客户群群发规则、额度和提示文案；以底层返回为准，未返回的额度不推断为无限。

**缓存建议：** 建议缓存业务列表和增量游标；根据返回的变动刷新，不在每条消息后全量调用。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（21 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `person_group_send` | object | 个人客户群发规则 |
| `person_group_send.group_send_wording` | string | 底层规则文案 |
| `person_group_send.limit` | integer | 底层提供的额度；未返回不作推断 |
| `room_group_send` | object | 客户群群发规则 |
| `room_group_send.group_send_wording` | string | 底层规则文案 |
| `room_group_send.limit` | integer | 底层提供的额度；未返回不作推断 |
| `official_person_group_send` | object | 企业客户群发规则 |
| `official_person_group_send.group_send_wording` | string | 底层规则文案 |
| `official_person_group_send.limit` | integer | 底层提供的额度；未返回不作推断 |
| `official_room_group_send` | object | 企业客户群规则 |
| `official_room_group_send.group_send_wording` | string | 底层规则文案 |
| `official_room_group_send.limit` | integer | 底层提供的额度；未返回不作推断 |
| `room_group_send_batch_limit` | object | 客户群批次数量限制 |
| `room_group_send_batch_limit.group_send_wording` | string | 底层规则文案 |
| `room_group_send_batch_limit.limit` | integer | 底层提供的额度；未返回不作推断 |
| `new_group_send_limit` | object | 新版群发提示 |
| `new_group_send_limit.b_open` | boolean | 是否开放 |
| `new_group_send_limit.single_group_send_create_wording` | string | 客户群发创建提示 |
| `new_group_send_limit.single_group_send_intro_wording` | string | 客户群发介绍 |
| `new_group_send_limit.room_group_send_create_wording` | string | 客户群创建提示 |
| `new_group_send_limit.room_group_send_intro_wording` | string | 客户群介绍 |

</details>

<details><summary>响应示例</summary>

```json
{
  "new_group_send_limit": {
    "b_open": false,
    "room_group_send_create_wording": "",
    "room_group_send_intro_wording": "",
    "single_group_send_create_wording": "",
    "single_group_send_intro_wording": ""
  },
  "official_person_group_send": {
    "group_send_wording": "",
    "limit": 0
  },
  "official_room_group_send": {
    "group_send_wording": "",
    "limit": 0
  },
  "person_group_send": {
    "group_send_wording": "",
    "limit": 0
  },
  "room_group_send": {
    "group_send_wording": "",
    "limit": 0
  },
  "room_group_send_batch_limit": {
    "group_send_wording": "",
    "limit": 0
  }
}
```

</details>

<a id="broadcasts-materials"></a>

### 群发素材库 · `broadcasts.materials`

`GET /v1/accounts/{account_id}/broadcasts/materials`

分页读取群发素材库。保存 next_cursor，has_more=true 时继续；material_token 封装原始素材，48 小时内可用于群发，不开放底层附件密钥。

**缓存建议：** 建议缓存业务列表和增量游标；根据返回的变动刷新，不在每条消息后全量调用。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `cursor` | query | string | 否 | 上一页 next_cursor 不透明字符串；首次省略 |

#### 响应参数

<details><summary>展开 data 响应字段（15 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 素材库记录 |
| `items[]` | object | 素材 |
| `items[].id` | string | 素材 ID |
| `items[].material_token` | string | 48 小时账号绑定素材引用 |
| `items[].create_uin` | string | 创建人 ID |
| `items[].update_uin` | string | 更新人 ID |
| `items[].create_ts` | integer | 创建时间 Unix 秒 |
| `items[].update_ts` | integer | 更新时间 Unix 秒 |
| `items[].use_cnt` | integer | 使用次数 |
| `items[].content_list` | array | 原始公开素材内容 |
| `items[].content_list[]` | object | 素材 |
| `items[].content_list[].content_type` | integer | 原生内容类型 |
| `items[].content_list[].content` | any | 已过滤凭据的原生对象或分段数组 |
| `next_cursor` | string | 下一页素材游标 |
| `has_more` | boolean | 是否继续读取 |

</details>

<details><summary>响应示例</summary>

```json
{
  "has_more": false,
  "items": [
    {
      "content_list": [
        {
          "content": null,
          "content_type": 0
        }
      ],
      "create_ts": 0,
      "create_uin": "",
      "id": "",
      "material_token": "",
      "update_ts": 0,
      "update_uin": "",
      "use_cnt": 0
    }
  ],
  "next_cursor": ""
}
```

</details>

<a id="broadcasts-pending"></a>

### 待发送群发任务 · `broadcasts.pending`

`GET /v1/accounts/{account_id}/broadcasts/pending`

读取当前账号待发送的群发任务，返回 items 和底层提供的分页标志。每条 task_id 同时封装原内容与会话类型，用于后续执行。空 items 表示本次未返回待执行任务。

**缓存建议：** 建议缓存业务列表和增量游标；根据返回的变动刷新，不在每条消息后全量调用。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（18 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 群发任务记录 |
| `items[]` | object | 任务 |
| `items[].id` | string | 任务 ID |
| `items[].task_id` | string | 状态查询及待发送执行使用的账号绑定引用 |
| `items[].seq` | string | 记录序号 |
| `items[].time_stamp` | integer | 创建时间 Unix 秒 |
| `items[].total_cnt` | integer | 目标总数 |
| `items[].now_cnt` | integer | 当前处理数量 |
| `items[].confirm_cnt` | integer | 确认数量 |
| `items[].status` | integer | 协议任务状态编码，当前没有完整枚举，不以单个状态推断送达 |
| `items[].conversation_type` | integer | 0 客户；1 客户群 |
| `items[].content_list` | array | 原始公开内容，不用于直接构造发送凭据 |
| `items[].content_list[]` | object | 素材 |
| `items[].content_list[].content_type` | integer | 原生内容类型编码 |
| `items[].content_list[].content` | any | 原生内容对象或分段数组，敏感字段已过滤 |
| `has_more` | boolean | 底层是否声明还有待发送任务 |
| `next_key` | object | 底层原始位置元数据，不冒充可使用的请求游标 |
| `next_key.msg_id` | string | 原始任务位置 |

</details>

<details><summary>响应示例</summary>

```json
{
  "has_more": false,
  "items": [
    {
      "confirm_cnt": 0,
      "content_list": [
        {
          "content": null,
          "content_type": 0
        }
      ],
      "conversation_type": 0,
      "id": "",
      "now_cnt": 0,
      "seq": "",
      "status": 0,
      "task_id": "",
      "time_stamp": 0,
      "total_cnt": 0
    }
  ],
  "next_key": {
    "msg_id": ""
  }
}
```

</details>

<a id="broadcasts-records"></a>

### 群发记录 · `broadcasts.records`

`GET /v1/accounts/{account_id}/broadcasts/records`

读取当前账号的群发记录，返回 items；task_id 可用于查询状态。协议状态编码保留原值，不把提交成功等同于每个客户都已收到。

**缓存建议：** 建议缓存业务列表和增量游标；根据返回的变动刷新，不在每条消息后全量调用。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（18 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 群发任务记录 |
| `items[]` | object | 任务 |
| `items[].id` | string | 任务 ID |
| `items[].task_id` | string | 状态查询及待发送执行使用的账号绑定引用 |
| `items[].seq` | string | 记录序号 |
| `items[].time_stamp` | integer | 创建时间 Unix 秒 |
| `items[].total_cnt` | integer | 目标总数 |
| `items[].now_cnt` | integer | 当前处理数量 |
| `items[].confirm_cnt` | integer | 确认数量 |
| `items[].status` | integer | 协议任务状态编码，当前没有完整枚举，不以单个状态推断送达 |
| `items[].conversation_type` | integer | 0 客户；1 客户群 |
| `items[].content_list` | array | 原始公开内容，不用于直接构造发送凭据 |
| `items[].content_list[]` | object | 素材 |
| `items[].content_list[].content_type` | integer | 原生内容类型编码 |
| `items[].content_list[].content` | any | 原生内容对象或分段数组，敏感字段已过滤 |
| `has_more` | boolean | 底层是否声明还有待发送任务 |
| `next_key` | object | 底层原始位置元数据，不冒充可使用的请求游标 |
| `next_key.msg_id` | string | 原始任务位置 |

</details>

<details><summary>响应示例</summary>

```json
{
  "has_more": false,
  "items": [
    {
      "confirm_cnt": 0,
      "content_list": [
        {
          "content": null,
          "content_type": 0
        }
      ],
      "conversation_type": 0,
      "id": "",
      "now_cnt": 0,
      "seq": "",
      "status": 0,
      "task_id": "",
      "time_stamp": 0,
      "total_cnt": 0
    }
  ],
  "next_key": {
    "msg_id": ""
  }
}
```

</details>

<a id="broadcasts-create"></a>

### 创建群发任务 · `broadcasts.create`

`POST /v1/accounts/{account_id}/broadcasts`

创建群发任务。receivers 为去重后的接收 ID 数组，后台识别客户/客户群，同一次不可混用。messages 与 material_token 二选一；支持文字、图片、视频、文件、普通链接、位置、表情。媒体使用当前实例 media_id；个微媒体自动转换。返回 submitted 表示底层接受任务，实际状态通过 task_id 查询；不自动重试发送，建议使用 Idempotency-Key。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `material_token` | body | string | 否 | 素材库接口返回的账号绑定素材引用，48 小时有效，与 messages 二选一 |
| `messages` | body | array | 否 | 群发消息内容数组；文件先上传，不接收 Base64 或原始附件密钥 |
| `receivers` | body | array | 是 | ID 十进制字符串数组，禁止重复值 |

#### 响应参数

<details><summary>展开 data 响应字段（4 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `task_id` | string | 账号绑定任务引用 |
| `broadcast_id` | string | 底层群发任务 ID，十进制字符串 |
| `conversation_type` | integer | 0 客户；1 客户群 |
| `submitted` | boolean | 底层是否已接受本次任务，不代表全部送达 |

</details>

<details><summary>请求示例</summary>

```json
{
  "material_token": "素材库返回的 material_token",
  "messages": [
    {
      "content": "群发示例",
      "type": "text"
    }
  ],
  "receivers": [
    "1688855000000001"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "broadcast_id": "",
  "conversation_type": 0,
  "submitted": false,
  "task_id": ""
}
```

</details>

<a id="broadcasts-status"></a>

### 查询群发状态 · `broadcasts.status`

`GET /v1/accounts/{account_id}/broadcasts/{task_id}`

查询 task_id 对应的群发任务；后台还原底层任务 ID 和会话类型，不接受调用方伪造类型。记录中的状态、人数等字段按底层返回保留。

**缓存建议：** 建议缓存业务列表和增量游标；根据返回的变动刷新，不在每条消息后全量调用。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `task_id` | path | string | 是 | 当前实例返回的账号绑定任务引用；语音任务 30 分钟，群发任务 48 小时 |

#### 响应参数

<details><summary>展开 data 响应字段（7 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `status` | integer | 底层任务状态编码，按实际返回保留 |
| `total_cnt` | integer | 目标数量 |
| `now_cnt` | integer | 已处理数量 |
| `list` | array | 底层提供的逐项结果 |
| `list[]` | object | 接收结果 |
| `list[].user_id` | string | 接收者 ID |
| `list[].status` | integer | 单项状态原值 |

</details>

<details><summary>响应示例</summary>

```json
{
  "list": [
    {
      "status": 0,
      "user_id": ""
    }
  ],
  "now_cnt": 0,
  "status": 0,
  "total_cnt": 0
}
```

</details>

<a id="broadcasts-send_pending"></a>

### 执行待发送任务 · `broadcasts.send_pending`

`POST /v1/accounts/{account_id}/broadcasts/{task_id}/send`

执行待发送列表返回的 task_id，后台校验其确为待发送任务并使用原内容；可传 messages 替换本次内容。普通群发记录的 task_id 不能再次执行。调用成功不等于所有接收人均成功，建议使用 Idempotency-Key 防止重复提交。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `messages` | body | array | 否 | 群发消息内容数组；文件先上传，不接收 Base64 或原始附件密钥 |
| `task_id` | path | string | 是 | 当前实例返回的账号绑定任务引用；语音任务 30 分钟，群发任务 48 小时 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

</details>

<details><summary>请求示例</summary>

```json
{
  "messages": [
    {
      "content": "群发示例",
      "type": "text"
    }
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "success": false
}
```

</details>
