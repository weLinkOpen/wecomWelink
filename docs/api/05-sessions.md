[接口目录](../API.md) · [首页](../../README.md)

<a id="group-4"></a>

## 会话

- [`sessions.list` · 会话配置与已保存群聊](#sessions-list)
- [`sessions.sync` · 同步会话](#sessions-sync)
- [`sessions.read` · 标记会话已读](#sessions-read)

<a id="sessions-list"></a>

### 会话配置与已保存群聊 · `sessions.list`

`GET /v1/accounts/{account_id}/chats`

读取置顶、免打扰、保存通讯录等会话配置。查找已保存到通讯录的群聊时，筛选 collect_sessions 中 conversation_type=1 的条目，remote_id 就是群 ID，可继续调用批量群资料接口；这里的会话类型与企业通讯录节点 type 不是同一组枚举。客户群列表只提供协议的“我的客户群”，不代替已保存群聊。

**缓存建议：** 缓存会话列表，建议 30–60 秒；新消息、会话或群变化后刷新，避免每条消息都全量查询。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（56 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `collect_sessions` | array | 通讯录保存的会话；筛选 conversation_type=1 即保存的群聊，与客户群列表范围不同；不同版本选择其中一套字段返回 |
| `collect_sessions[]` | object | 会话 |
| `collect_sessions[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `collect_sessions[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `collect_sessions[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `collect_sessions[].unread_count` | integer | 未读数量 |
| `collect_sessions[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `shield_sessions` | array | 免打扰会话；不同版本选择其中一套字段返回 |
| `shield_sessions[]` | object | 会话 |
| `shield_sessions[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `shield_sessions[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `shield_sessions[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `shield_sessions[].unread_count` | integer | 未读数量 |
| `shield_sessions[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `top_sessions` | array | 置顶会话；不同版本选择其中一套字段返回 |
| `top_sessions[]` | object | 会话 |
| `top_sessions[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `top_sessions[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `top_sessions[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `top_sessions[].unread_count` | integer | 未读数量 |
| `top_sessions[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `mark_sessions` | array | 标记会话；不同版本选择其中一套字段返回 |
| `mark_sessions[]` | object | 会话 |
| `mark_sessions[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `mark_sessions[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `mark_sessions[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `mark_sessions[].unread_count` | integer | 未读数量 |
| `mark_sessions[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `collect_list` | array | 旧版本保存会话；不同版本选择其中一套字段返回 |
| `collect_list[]` | object | 会话 |
| `collect_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `collect_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `collect_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `collect_list[].unread_count` | integer | 未读数量 |
| `collect_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `shield_list` | array | 旧版本免打扰会话；不同版本选择其中一套字段返回 |
| `shield_list[]` | object | 会话 |
| `shield_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `shield_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `shield_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `shield_list[].unread_count` | integer | 未读数量 |
| `shield_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `top_list` | array | 旧版本置顶会话；不同版本选择其中一套字段返回 |
| `top_list[]` | object | 会话 |
| `top_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `top_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `top_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `top_list[].unread_count` | integer | 未读数量 |
| `top_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `mark_session_list` | array | 旧版本标记会话；不同版本选择其中一套字段返回 |
| `mark_session_list[]` | object | 会话 |
| `mark_session_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `mark_session_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `mark_session_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `mark_session_list[].unread_count` | integer | 未读数量 |
| `mark_session_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |

</details>

<details><summary>响应示例</summary>

```json
{
  "collect_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "collect_sessions": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "mark_session_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "mark_sessions": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "shield_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "shield_sessions": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "top_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "top_sessions": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ]
}
```

</details>

<a id="sessions-sync"></a>

### 同步会话 · `sessions.sync`

`POST /v1/accounts/{account_id}/chats/sync`

使用 sync 增量同步会话，首次为 0，limit 默认 20；保存返回的新同步位置，不与消息 sync_key 混用。

**缓存建议：** 保存会话快照及同步游标；用 sync 增量更新，收到新消息或群变更后刷新相关会话。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `limit` | body | integer | 否 | 每次读取条数，默认 20；协议是否有更多数据以实际响应为准 |
| `sync` | body | integer | 否 | 会话同步游标，首次 0，后续沿用会话同步返回值；不是消息 sync_key |

#### 响应参数

<details><summary>展开 data 响应字段（31 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `sync_key` | string | 后续请求的 sync；与消息同步 sync_key 隔离保存 |
| `min_sequence` | integer | 协议最小序列值 |
| `is_end` | boolean | 本轮是否结束；false 时继续 sync_key |
| `session_list` | array | 变动的会话 |
| `session_list[]` | object | 会话 |
| `session_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `session_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `session_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `session_list[].unread_count` | integer | 未读数量 |
| `session_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `collection_list` | array | 协议收藏会话集合 |
| `collection_list[]` | object | 会话 |
| `collection_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `collection_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `collection_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `collection_list[].unread_count` | integer | 未读数量 |
| `collection_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `shield_list` | array | 协议免打扰集合 |
| `shield_list[]` | object | 会话 |
| `shield_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `shield_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `shield_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `shield_list[].unread_count` | integer | 未读数量 |
| `shield_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |
| `top_list` | array | 协议置顶集合 |
| `top_list[]` | object | 会话 |
| `top_list[].remote_id` | string | 会话对端 ID；conversation_type=1 时为群 ID，可直接用于 group_ids 或 group_id |
| `top_list[].conversation_type` | integer | 0 单聊、1 群聊、3 系统会话；其他协议值原样保留 |
| `top_list[].last_read_message_id` | string | 协议已读消息 ID，不是平台 message_id |
| `top_list[].unread_count` | integer | 未读数量 |
| `top_list[].message` | object | 协议会话最后消息，已过滤凭证；并非平台消息对象 |

</details>

<details><summary>请求示例</summary>

```json
{
  "limit": 20,
  "sync": 0
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "collection_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "is_end": false,
  "min_sequence": 0,
  "session_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "shield_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ],
  "sync_key": "",
  "top_list": [
    {
      "conversation_type": 0,
      "last_read_message_id": "",
      "message": {},
      "remote_id": "",
      "unread_count": 0
    }
  ]
}
```

</details>

<a id="sessions-read"></a>

### 标记会话已读 · `sessions.read`

`POST /v1/accounts/{account_id}/chats/{to}/read`

将指定会话标记为已读。to 为成员或群 ID，unread 是会话消息列表的未读数量，省略为 0；该接口不是标记未读、删除会话或清空聊天记录。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `to` | path | string | 是 | 接收成员或群的十进制字符串 ID |
| `unread` | body | integer | 否 | 会话消息列表未读数，uint32，默认 0；不用于标记未读 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

</details>

<details><summary>请求示例</summary>

```json
{
  "unread": 0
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
