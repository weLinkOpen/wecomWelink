[接口目录](../API.md) · [首页](../../README.md)

<a id="group-7"></a>

## 群

- [`groups.list` · 客户群列表](#groups-list)
- [`groups.get` · 群资料与成员](#groups-get)
- [`groups.batch` · 批量群资料](#groups-batch)
- [`groups.members` · 群成员列表](#groups-members)
- [`groups.member_changes` · 同步成员变动](#groups-member_changes)
- [`groups.qrcode` · 群二维码](#groups-qrcode)
- [`groups.top_messages` · 群置顶消息](#groups-top_messages)
- [`groups.create` · 创建客户群](#groups-create)
- [`groups.join_invitation` · 同意他人邀请入群](#groups-join_invitation)
- [`groups.invite` · 添加群成员](#groups-invite)
- [`groups.invitation_accept` · 批准群成员邀请](#groups-invitation_accept)
- [`groups.remove` · 移除群成员](#groups-remove)
- [`groups.name` · 设置群名](#groups-name)
- [`groups.announcement` · 设置群公告](#groups-announcement)
- [`groups.remark` · 设置群备注](#groups-remark)
- [`groups.nickname` · 设置我的群昵称](#groups-nickname)
- [`groups.kept` · 保存到通讯录](#groups-kept)
- [`groups.pinned` · 群聊置顶](#groups-pinned)
- [`groups.admin` · 设置群管理员](#groups-admin)
- [`groups.invite_confirm` · 入群确认](#groups-invite_confirm)
- [`groups.forbid_rename` · 禁止修改群名](#groups-forbid_rename)
- [`groups.forbid_add` · 禁止群成员互加](#groups-forbid_add)
- [`groups.admin_only` · 仅群主或管理员管理群](#groups-admin_only)
- [`groups.at_all_admin_only` · 仅群主或管理员可提及所有人](#groups-at_all_admin_only)
- [`groups.top_add` · 添加群置顶消息](#groups-top_add)
- [`groups.top_delete` · 删除群置顶消息](#groups-top_delete)
- [`groups.owner` · 转让群主](#groups-owner)
- [`groups.quit` · 退出群聊](#groups-quit)
- [`groups.disband` · 解散群聊](#groups-disband)

<a id="groups-list"></a>

### 客户群列表 · `groups.list`

`GET /v1/accounts/{account_id}/groups`

分页读取协议提供的“我的客户群”列表，**不等于通讯录保存的群，也不保证覆盖所有已加入的群**。通讯录保存群请调用 GET /accounts/{account_id}/chats，取 collect_sessions 中 conversation_type=1 的 remote_id，再调用批量群资料接口。读取群会话可用 POST /accounts/{account_id}/chats/sync，同样筛选 conversation_type=1；会话历史不保证当前仍在群内，应按需核对群成员。start 首次为 0，后续原样使用 next_start；next_start=-1 或 has_more=false 时停止，不使用平台 cursor。total_count 是本客户群接口的数据总量，不是通讯录或全部群的总数。

**缓存建议：** 缓存客户群列表，建议 1–5 分钟；创建、退出、解散群或收到群变更回调后刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `limit` | query | integer | 否 | 每次读取条数，默认 20；协议是否有更多数据以实际响应为准 |
| `start` | query | integer | 否 | 客户群列表起始位置，首次 0，后续使用响应 next_start；范围 0–2147483647，后台传递为底层 startIndex |

#### 响应参数

<details><summary>展开 data 响应字段（10 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 客户群列表；底层空列表可能返回 null |
| `items[]` | object | 客户群 |
| `items[].group_id` | string | 群 ID |
| `items[].name` | string | 群名称 |
| `items[].room_url` | string | 群头像 URL，底层提供时返回；不是群二维码或入群链接 |
| `items[].owner_id` | string | 群主 ID |
| `items[].member_count` | integer | 协议提供的成员数量 |
| `next_start` | integer | 下一页起始位置；-1 表示结束，结合 has_more 判断，不能使用平台 cursor |
| `total_count` | integer | 本客户群接口的数据总量，不是通讯录保存群或全部已加入群的总数 |
| `has_more` | boolean | 是否还有下一页；底层未提供足够信息时为 null |

</details>

<details><summary>响应示例</summary>

```json
{
  "has_more": false,
  "items": [
    {
      "group_id": "",
      "member_count": 0,
      "name": "",
      "owner_id": "",
      "room_url": ""
    }
  ],
  "next_start": 0,
  "total_count": 0
}
```

</details>

<a id="groups-get"></a>

### 群资料与成员 · `groups.get`

`GET /v1/accounts/{account_id}/groups/{group_id}`

群资料与成员。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 按实例及 group_id 缓存群资料和成员，建议 1–5 分钟；收到群资料或成员变更回调、群管理成功后刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

#### 响应参数

<details><summary>展开 data 响应字段（27 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `room_info` | object | 协议群资料；不同底层版本可能省略部分字段 |
| `room_info.base_info` | object | 群基础资料 |
| `room_info.base_info.group_id` | string | 群 ID |
| `room_info.base_info.name` | string | 群名称 |
| `room_info.base_info.owner_id` | string | 当前群主 ID |
| `room_info.base_info.chat_id` | string | 协议关联会话 ID |
| `room_info.base_info.is_wx_room_admin` | boolean | 本账号是否为群管理员，协议提供时返回 |
| `room_info.base_info.old_owner_id` | string | 协议提供的原群主 ID |
| `room_info.base_info.create_time` | integer | 创建时间 Unix 秒 |
| `room_info.base_info.opr_flag` | integer | 群操作标志原值 |
| `room_info.base_info.opr_new_flag` | integer | 群操作附加标志原值 |
| `room_info.members` | array | 本次返回的群成员；不保证是完整名单 |
| `room_info.members[]` | object | 成员 |
| `room_info.members[].user_id` | string | 成员 ID；同步变动接口还提供统一 wxid |
| `room_info.members[].wxid` | string | 统一成员 ID，同步成员变动时提供 |
| `room_info.members[].nickname` | string | 群内昵称 |
| `room_info.members[].inviter_id` | string | 邀请人 ID |
| `room_info.members[].join_time` | integer | 入群时间 Unix 秒 |
| `room_info.members[].member_type` | integer | 当前实测 0 为默认角色、2 为管理员；群主以 room_info.base_info.owner_id 判断，群主的 member_type 也可能为 0；其他编码保留原值 |
| `room_info.members[].room_remark` | string | 协议提供的群内备注 |
| `room_info.members[].member_flag` | integer | 成员变动标记：0 正常、1 移除；可能缺失 |
| `room_info.members[].source` | integer | 原生入群来源编码 |
| `room_info.members[].status` | integer | 原生状态，不据此推断移除 |
| `room_info.members[].flag` | integer | 原生标记，不据此推断移除 |
| `room_info.version` | any | 协议版本信息；可能是游标字符串或客户端版本对象，不把对象当同步游标 |
| `room_info.is_reset` | boolean | 是否全量重置，仅协议提供时返回 |
| `room_info.is_end` | boolean | 是否本轮结束，仅协议提供时返回 |

</details>

<details><summary>响应示例</summary>

```json
{
  "room_info": {
    "base_info": {
      "chat_id": "",
      "create_time": 0,
      "group_id": "10750000000000001",
      "is_wx_room_admin": false,
      "name": "示例客户群",
      "old_owner_id": "",
      "opr_flag": 0,
      "opr_new_flag": 0,
      "owner_id": ""
    },
    "is_end": false,
    "is_reset": false,
    "members": [
      {
        "flag": 0,
        "inviter_id": "",
        "join_time": 0,
        "member_flag": 0,
        "member_type": 0,
        "nickname": "",
        "room_remark": "",
        "source": 0,
        "status": 0,
        "user_id": "",
        "wxid": ""
      }
    ],
    "version": "示例值"
  }
}
```

</details>

<a id="groups-batch"></a>

### 批量群资料 · `groups.batch`

`POST /v1/accounts/{account_id}/groups/batch`

批量群资料。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 按实例及 group_id 缓存批量返回的群资料，建议 1–5 分钟；对应群资料或成员变化后只刷新相关群。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_ids` | body | array | 是 | 群 ID 的非空数组，每项是当前实例可访问群的十进制字符串 ID |

#### 响应参数

<details><summary>展开 data 响应字段（28 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `room_infos` | array | 群资料列表 |
| `room_infos[]` | object | 协议群资料；不同底层版本可能省略部分字段 |
| `room_infos[].base_info` | object | 群基础资料 |
| `room_infos[].base_info.group_id` | string | 群 ID |
| `room_infos[].base_info.name` | string | 群名称 |
| `room_infos[].base_info.owner_id` | string | 当前群主 ID |
| `room_infos[].base_info.chat_id` | string | 协议关联会话 ID |
| `room_infos[].base_info.is_wx_room_admin` | boolean | 本账号是否为群管理员，协议提供时返回 |
| `room_infos[].base_info.old_owner_id` | string | 协议提供的原群主 ID |
| `room_infos[].base_info.create_time` | integer | 创建时间 Unix 秒 |
| `room_infos[].base_info.opr_flag` | integer | 群操作标志原值 |
| `room_infos[].base_info.opr_new_flag` | integer | 群操作附加标志原值 |
| `room_infos[].members` | array | 本次返回的群成员；不保证是完整名单 |
| `room_infos[].members[]` | object | 成员 |
| `room_infos[].members[].user_id` | string | 成员 ID；同步变动接口还提供统一 wxid |
| `room_infos[].members[].wxid` | string | 统一成员 ID，同步成员变动时提供 |
| `room_infos[].members[].nickname` | string | 群内昵称 |
| `room_infos[].members[].inviter_id` | string | 邀请人 ID |
| `room_infos[].members[].join_time` | integer | 入群时间 Unix 秒 |
| `room_infos[].members[].member_type` | integer | 当前实测 0 为默认角色、2 为管理员；群主以 room_info.base_info.owner_id 判断，群主的 member_type 也可能为 0；其他编码保留原值 |
| `room_infos[].members[].room_remark` | string | 协议提供的群内备注 |
| `room_infos[].members[].member_flag` | integer | 成员变动标记：0 正常、1 移除；可能缺失 |
| `room_infos[].members[].source` | integer | 原生入群来源编码 |
| `room_infos[].members[].status` | integer | 原生状态，不据此推断移除 |
| `room_infos[].members[].flag` | integer | 原生标记，不据此推断移除 |
| `room_infos[].version` | any | 协议版本信息；可能是游标字符串或客户端版本对象，不把对象当同步游标 |
| `room_infos[].is_reset` | boolean | 是否全量重置，仅协议提供时返回 |
| `room_infos[].is_end` | boolean | 是否本轮结束，仅协议提供时返回 |

</details>

<details><summary>请求示例</summary>

```json
{
  "group_ids": [
    "1688855000000001"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "room_infos": [
    {
      "base_info": {
        "chat_id": "",
        "create_time": 0,
        "group_id": "10750000000000001",
        "is_wx_room_admin": false,
        "name": "示例客户群",
        "old_owner_id": "",
        "opr_flag": 0,
        "opr_new_flag": 0,
        "owner_id": ""
      },
      "is_end": false,
      "is_reset": false,
      "members": [
        {
          "flag": 0,
          "inviter_id": "",
          "join_time": 0,
          "member_flag": 0,
          "member_type": 0,
          "nickname": "",
          "room_remark": "",
          "source": 0,
          "status": 0,
          "user_id": "",
          "wxid": ""
        }
      ],
      "version": "示例值"
    }
  ]
}
```

</details>

<a id="groups-members"></a>

### 群成员列表 · `groups.members`

`GET /v1/accounts/{account_id}/groups/{group_id}/members`

群成员列表。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 按实例及 group_id 缓存成员列表，建议 1–5 分钟；成员加入、退出、移除或群变更回调后刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

#### 响应参数

<details><summary>展开 data 响应字段（44 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `group_id` | string | 当前群 ID |
| `items` | array | 群成员列表，兼容新 room_info.members 与旧版本结构 |
| `items[]` | object | 成员 |
| `items[].user_id` | string | 成员 ID；同步变动接口还提供统一 wxid |
| `items[].wxid` | string | 统一成员 ID，同步成员变动时提供 |
| `items[].nickname` | string | 群内昵称 |
| `items[].inviter_id` | string | 邀请人 ID |
| `items[].join_time` | integer | 入群时间 Unix 秒 |
| `items[].member_type` | integer | 当前实测 0 为默认角色、2 为管理员；群主以 room_info.base_info.owner_id 判断，群主的 member_type 也可能为 0；其他编码保留原值 |
| `items[].room_remark` | string | 协议提供的群内备注 |
| `items[].member_flag` | integer | 成员变动标记：0 正常、1 移除；可能缺失 |
| `items[].source` | integer | 原生入群来源编码 |
| `items[].status` | integer | 原生状态，不据此推断移除 |
| `items[].flag` | integer | 原生标记，不据此推断移除 |
| `version` | string | 本群可用同步游标；只有底层提供时才有值 |
| `is_reset` | boolean | 是否完整重置；未提供时为 null |
| `has_more` | boolean | 是否还有成员；底层未提供时为 null |
| `room_info` | object | 协议群资料；不同底层版本可能省略部分字段 |
| `room_info.base_info` | object | 群基础资料 |
| `room_info.base_info.group_id` | string | 群 ID |
| `room_info.base_info.name` | string | 群名称 |
| `room_info.base_info.owner_id` | string | 当前群主 ID |
| `room_info.base_info.chat_id` | string | 协议关联会话 ID |
| `room_info.base_info.is_wx_room_admin` | boolean | 本账号是否为群管理员，协议提供时返回 |
| `room_info.base_info.old_owner_id` | string | 协议提供的原群主 ID |
| `room_info.base_info.create_time` | integer | 创建时间 Unix 秒 |
| `room_info.base_info.opr_flag` | integer | 群操作标志原值 |
| `room_info.base_info.opr_new_flag` | integer | 群操作附加标志原值 |
| `room_info.members` | array | 本次返回的群成员；不保证是完整名单 |
| `room_info.members[]` | object | 成员 |
| `room_info.members[].user_id` | string | 成员 ID；同步变动接口还提供统一 wxid |
| `room_info.members[].wxid` | string | 统一成员 ID，同步成员变动时提供 |
| `room_info.members[].nickname` | string | 群内昵称 |
| `room_info.members[].inviter_id` | string | 邀请人 ID |
| `room_info.members[].join_time` | integer | 入群时间 Unix 秒 |
| `room_info.members[].member_type` | integer | 当前实测 0 为默认角色、2 为管理员；群主以 room_info.base_info.owner_id 判断，群主的 member_type 也可能为 0；其他编码保留原值 |
| `room_info.members[].room_remark` | string | 协议提供的群内备注 |
| `room_info.members[].member_flag` | integer | 成员变动标记：0 正常、1 移除；可能缺失 |
| `room_info.members[].source` | integer | 原生入群来源编码 |
| `room_info.members[].status` | integer | 原生状态，不据此推断移除 |
| `room_info.members[].flag` | integer | 原生标记，不据此推断移除 |
| `room_info.version` | any | 协议版本信息；可能是游标字符串或客户端版本对象，不把对象当同步游标 |
| `room_info.is_reset` | boolean | 是否全量重置，仅协议提供时返回 |
| `room_info.is_end` | boolean | 是否本轮结束，仅协议提供时返回 |

</details>

<details><summary>响应示例</summary>

```json
{
  "group_id": "",
  "has_more": false,
  "is_reset": false,
  "items": [
    {
      "flag": 0,
      "inviter_id": "",
      "join_time": 0,
      "member_flag": 0,
      "member_type": 0,
      "nickname": "",
      "room_remark": "",
      "source": 0,
      "status": 0,
      "user_id": "",
      "wxid": ""
    }
  ],
  "room_info": {
    "base_info": {
      "chat_id": "",
      "create_time": 0,
      "group_id": "10750000000000001",
      "is_wx_room_admin": false,
      "name": "示例客户群",
      "old_owner_id": "",
      "opr_flag": 0,
      "opr_new_flag": 0,
      "owner_id": ""
    },
    "is_end": false,
    "is_reset": false,
    "members": [
      {
        "flag": 0,
        "inviter_id": "",
        "join_time": 0,
        "member_flag": 0,
        "member_type": 0,
        "nickname": "",
        "room_remark": "",
        "source": 0,
        "status": 0,
        "user_id": "",
        "wxid": ""
      }
    ],
    "version": "示例值"
  },
  "version": ""
}
```

</details>

<a id="groups-member_changes"></a>

### 同步成员变动 · `groups.member_changes`

`POST /v1/accounts/{account_id}/groups/{group_id}/members/sync`

同步指定群的成员变动。首次省略 version；后续将响应 version 字符串原样传回，不能填整数或客户端版本号。member_count 是同一份已缓存快照的成员数。items[].removed=true 表示移除，false 表示正常成员，null 表示底层未给明确标记，不应据此删除。is_reset=true 时按本轮分页重建快照；false 时按 wxid 合并变动，空增量保留原快照；has_more=true 时使用新 version 继续，全部成功后保存快照及版本。

**缓存建议：** 保存各群成员快照、版本及成员数；下一次提交 version/member_count 增量同步，合并变动后再保存新版本。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `member_count` | body | integer | 否 | 本群已缓存成员数；与 version 对应同一份群成员快照，首次可省略 |
| `version` | body | string | 否 | 本群上次同步返回的 version（Base64 不透明字符串）；首次省略或空串。原样保存回传，不解码、不填整数，不使用通讯录 svr_version 或客户端版本号 |

#### 响应参数

<details><summary>展开 data 响应字段（42 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `group_id` | string | 当前群 ID |
| `version` | string | 下一次请求使用的不透明 Base64 游标；无变化且底层省略时保留请求版本，底层只回客户端版本对象时不冒充同步游标 |
| `is_reset` | boolean | true 本轮为全量重置，收齐分页后替换快照；false 只合并变动；null 底层未提供，不能自动清空快照 |
| `has_more` | boolean | 原生 is_end 的反值；true 使用新 version 继续；false 本轮结束；null 底层未提供分页标记，保留快照并结合原始字段处理 |
| `items` | array | 成员变动记录；空数组不表示群成员全部退出。原始公开结构 room_info/room_infos 同时保留 |
| `items[]` | object |  |
| `items[].wxid` | string | 成员 ID，按此键合并/删除 |
| `items[].member_flag` | integer | 0 正常成员；1 移除成员；字段可缺失，未知值原样保留；取值：0, 1 |
| `items[].removed` | boolean | true 移除该成员；false 正常成员（新增或更新）；null 底层没有明确标记，不能当作删除。仅由 member_flag=0/1 转换，不从 status/flag 猜测 |
| `items[].status` | integer | 原生状态值，未作为移除枚举解释 |
| `items[].flag` | integer | 原生标记值，未作为移除枚举解释 |
| `items[].inviter_id` | string | 邀请人 ID |
| `items[].join_time` | integer | 入群时间 Unix 秒 |
| `items[].nickname` | string | 群内昵称 |
| `items[].source` | integer | 协议来源编码 |
| `room_info` | object | 协议群资料；不同底层版本可能省略部分字段 |
| `room_info.base_info` | object | 群基础资料 |
| `room_info.base_info.group_id` | string | 群 ID |
| `room_info.base_info.name` | string | 群名称 |
| `room_info.base_info.owner_id` | string | 当前群主 ID |
| `room_info.base_info.chat_id` | string | 协议关联会话 ID |
| `room_info.base_info.is_wx_room_admin` | boolean | 本账号是否为群管理员，协议提供时返回 |
| `room_info.base_info.old_owner_id` | string | 协议提供的原群主 ID |
| `room_info.base_info.create_time` | integer | 创建时间 Unix 秒 |
| `room_info.base_info.opr_flag` | integer | 群操作标志原值 |
| `room_info.base_info.opr_new_flag` | integer | 群操作附加标志原值 |
| `room_info.members` | array | 本次返回的群成员；不保证是完整名单 |
| `room_info.members[]` | object | 成员 |
| `room_info.members[].user_id` | string | 成员 ID；同步变动接口还提供统一 wxid |
| `room_info.members[].wxid` | string | 统一成员 ID，同步成员变动时提供 |
| `room_info.members[].nickname` | string | 群内昵称 |
| `room_info.members[].inviter_id` | string | 邀请人 ID |
| `room_info.members[].join_time` | integer | 入群时间 Unix 秒 |
| `room_info.members[].member_type` | integer | 当前实测 0 为默认角色、2 为管理员；群主以 room_info.base_info.owner_id 判断，群主的 member_type 也可能为 0；其他编码保留原值 |
| `room_info.members[].room_remark` | string | 协议提供的群内备注 |
| `room_info.members[].member_flag` | integer | 成员变动标记：0 正常、1 移除；可能缺失 |
| `room_info.members[].source` | integer | 原生入群来源编码 |
| `room_info.members[].status` | integer | 原生状态，不据此推断移除 |
| `room_info.members[].flag` | integer | 原生标记，不据此推断移除 |
| `room_info.version` | any | 协议版本信息；可能是游标字符串或客户端版本对象，不把对象当同步游标 |
| `room_info.is_reset` | boolean | 是否全量重置，仅协议提供时返回 |
| `room_info.is_end` | boolean | 是否本轮结束，仅协议提供时返回 |

</details>

<details><summary>请求示例</summary>

```json
{}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "group_id": "10750000000000001",
  "has_more": false,
  "is_reset": false,
  "items": [
    {
      "member_flag": 1,
      "removed": true,
      "wxid": "1688855000000001"
    },
    {
      "member_flag": 0,
      "removed": false,
      "wxid": "1688855000000002"
    }
  ],
  "version": "CPTWvgISDTUuMC4xMC4yMjkwNDM="
}
```

</details>

<a id="groups-qrcode"></a>

### 群二维码 · `groups.qrcode`

`GET /v1/accounts/{account_id}/groups/{group_id}/qrcode`

群二维码。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 按实例及 group_id 缓存二维码，建议 30 分钟；二维码失效、群解散或入群设置变化后重新获取，不能套用个微二维码有效期。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

#### 响应参数

<details><summary>展开 data 响应字段（4 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `qrcode` | string | 二维码图片 Data URL，底层 qrCode 有图片内容时提供 |
| `group_id` | string | 群 ID，部分底层版本提供 |
| `image_url` | string | 群头像 URL，部分底层版本提供；不是二维码图片 URL |
| `qr_code` | string | 底层提供的二维码图片内容，通常为 Base64；优先使用平台 qrcode |

</details>

<details><summary>响应示例</summary>

```json
{
  "group_id": "",
  "image_url": "",
  "qr_code": "",
  "qrcode": ""
}
```

</details>

<a id="groups-top_messages"></a>

### 群置顶消息 · `groups.top_messages`

`GET /v1/accounts/{account_id}/groups/{group_id}/top-messages`

群置顶消息。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 缓存群置顶消息，建议 1 分钟；删除置顶消息成功或群变更后刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

#### 响应参数

<details><summary>展开 data 响应字段（9 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `creator_id` | string | 置顶列表最近操作人 ID |
| `update_time` | integer | 最近更新时间 Unix 秒 |
| `msg_content` | object | 协议置顶消息内容，非平台消息对象 |
| `all_msg` | array | 置顶消息条目；空列表可能省略 |
| `all_msg[]` | object | 置顶消息 |
| `all_msg[].top_id` | string | 删除置顶时使用的标识 |
| `all_msg[].creator_id` | string | 置顶操作人 ID |
| `all_msg[].create_time` | integer | 置顶时间 Unix 秒 |
| `all_msg[].msg_content` | object | 协议原始公开消息内容 |

</details>

<details><summary>响应示例</summary>

```json
{
  "all_msg": [
    {
      "create_time": 0,
      "creator_id": "",
      "msg_content": {},
      "top_id": ""
    }
  ],
  "creator_id": "",
  "msg_content": {},
  "update_time": 0
}
```

</details>

<a id="groups-create"></a>

### 创建客户群 · `groups.create`

`POST /v1/accounts/{account_id}/groups`

创建客户群。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（6 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `group_id` | string | 创建的群 ID |
| `title` | string | 群邀请卡片标题 |
| `content` | string | 群邀请说明 |
| `url` | string | 邀请链接 |
| `image_url` | string | 邀请图片链接 |
| `first_we_chat_room` | boolean | 协议返回的首次建群标记 |

</details>

<details><summary>响应示例</summary>

```json
{
  "content": "",
  "first_we_chat_room": false,
  "group_id": "",
  "image_url": "",
  "title": "",
  "url": ""
}
```

</details>

<a id="groups-join_invitation"></a>

### 同意他人邀请入群 · `groups.join_invitation`

`POST /v1/accounts/{account_id}/groups/join-invitation`

同意别人邀请当前企微加入群聊。inviter_id 是发送原邀请卡片的成员 ID，不是群 ID；invitation 原样使用该卡片的 url、image_url、title、description，字段无需 Base64。后台调用 room/agreeToInviteToJoin；与群主批准成员邀请的 invitations/accept 接口不同。不自动同意全部邀请；请由接入方收到邀请后按需调用。code=0 仅表示提交成功，需结合群列表/成员变化确认是否已入群；失效邀请需让对方重新邀请。当前仅完成文档契约与隔离联调，真实邀请样本尚待验收。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `invitation` | body | object | 是 | 原入群邀请卡片，不接受普通网页链接或后台编造的入群参数 |
| `inviter_id` | body | string | 是 | 原邀请卡片发送者的成员 ID，非零 uint64 十进制字符串；不是目标群 ID |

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
  "invitation": {
    "description": "测试成员邀请你加入测试群",
    "image_url": "https://example.com/group.jpg",
    "title": "邀请你加入群聊",
    "url": "https://work.weixin.qq.com/wework_admin/external_room/join/exceed?vcode=example"
  },
  "inviter_id": "1688855000000001"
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

<a id="groups-invite"></a>

### 添加群成员 · `groups.invite`

`POST /v1/accounts/{account_id}/groups/{group_id}/invite`

添加群成员。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `members` | body | array | 是 | 待添加或移除的成员 ID 非空数组，元素使用十进制字符串；请从当前实例联系人/群资料获取 |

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
  "members": [
    "1688855000000001"
  ]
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

<a id="groups-invitation_accept"></a>

### 批准群成员邀请 · `groups.invitation_accept`

`POST /v1/accounts/{account_id}/groups/{group_id}/invitations/accept`

批准 group.join_requested 事件中的邀请。只接受当前实例及当前群的 invitation_token；后台还原 messageId/fromId/memberIds，将回调票据的原始文本字节编码后提交，不把票据本身当作 base64 解码。拒绝跨群、跨实例、过期或旧版本引用；旧版本凭据需让邀请人重新发起邀请，并使用新通知中的 invitation_token。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `invitation_token` | body | string | 是 | 本群 group.join_requested 事件返回的账号绑定邀请凭据，48 小时有效 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

</details>

<details><summary>请求示例</summary>

```json
{
  "invitation_token": "本群通知返回的 invitation_token"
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

<a id="groups-remove"></a>

### 移除群成员 · `groups.remove`

`POST /v1/accounts/{account_id}/groups/{group_id}/members/remove`

移除指定群成员。平台按 members 顺序逐个请求协议，遇到失败立即返回；此前已移除的成员不会回滚，重试前请刷新成员列表。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `members` | body | array | 是 | 待添加或移除的成员 ID 非空数组，元素使用十进制字符串；请从当前实例联系人/群资料获取 |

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
  "members": [
    "1688855000000001"
  ]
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

<a id="groups-name"></a>

### 设置群名 · `groups.name`

`PUT /v1/accounts/{account_id}/groups/{group_id}/name`

设置群名。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `name` | body | string | 是 | 新的群名称字符串 |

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
  "name": "name_example"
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

<a id="groups-announcement"></a>

### 设置群公告 · `groups.announcement`

`PUT /v1/accounts/{account_id}/groups/{group_id}/announcement`

设置群公告。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 是 | 消息或操作正文，结构见请求示例；嵌套字段使用 snake_case，不接受原生凭证字段 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "content": "群公告"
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

<a id="groups-remark"></a>

### 设置群备注 · `groups.remark`

`PUT /v1/accounts/{account_id}/groups/{group_id}/remark`

设置群备注。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `remark` | body | string | 是 | 新的群备注字符串 |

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
  "remark": "remark_example"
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

<a id="groups-nickname"></a>

### 设置我的群昵称 · `groups.nickname`

`PUT /v1/accounts/{account_id}/groups/{group_id}/nickname`

设置我的群昵称。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `nickname` | body | string | 是 | 新的昵称字符串（更新个人资料或我的群昵称） |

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
  "nickname": "nickname_example"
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

<a id="groups-kept"></a>

### 保存到通讯录 · `groups.kept`

`PUT /v1/accounts/{account_id}/groups/{group_id}/kept`

保存到通讯录。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | 布尔值 true 启用、false 取消；管理员接口表示设为管理员/取消管理员 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "enabled": true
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

<a id="groups-pinned"></a>

### 群聊置顶 · `groups.pinned`

`PUT /v1/accounts/{account_id}/groups/{group_id}/pinned`

群聊置顶。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | 布尔值 true 启用、false 取消；管理员接口表示设为管理员/取消管理员 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "enabled": true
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

<a id="groups-admin"></a>

### 设置群管理员 · `groups.admin`

`POST /v1/accounts/{account_id}/groups/{group_id}/admins`

设置群管理员。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | 布尔值 true 启用、false 取消；管理员接口表示设为管理员/取消管理员 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `wxid` | body | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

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
  "enabled": true,
  "wxid": "1688855000000001"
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

<a id="groups-invite_confirm"></a>

### 入群确认 · `groups.invite_confirm`

`PUT /v1/accounts/{account_id}/groups/{group_id}/invite-confirm`

入群确认。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | 布尔值 true 启用、false 取消；管理员接口表示设为管理员/取消管理员 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "enabled": true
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

<a id="groups-forbid_rename"></a>

### 禁止修改群名 · `groups.forbid_rename`

`PUT /v1/accounts/{account_id}/groups/{group_id}/forbid-rename`

禁止修改群名。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | 布尔值 true 启用、false 取消；管理员接口表示设为管理员/取消管理员 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "enabled": true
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

<a id="groups-forbid_add"></a>

### 禁止群成员互加 · `groups.forbid_add`

`PUT /v1/accounts/{account_id}/groups/{group_id}/forbid-add`

禁止群成员互加。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | 布尔值 true 启用、false 取消；管理员接口表示设为管理员/取消管理员 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "enabled": true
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

<a id="groups-admin_only"></a>

### 仅群主或管理员管理群 · `groups.admin_only`

`PUT /v1/accounts/{account_id}/groups/{group_id}/admin-only`

控制是否仅群主或管理员管理群。enabled=true 开启限制，false 解除本项限制；不会授予群主或管理员身份。权限和支持的群类型由底层判断，不把它等同于禁止改群名、入群确认或禁止互加。成功后可在手机群管理核对；当前仅完成隔离契约测试，尚未在真实群切换此设置。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | true 开启此限制，false 解除此限制；必须是 JSON 布尔值，不能使用 0/1 或字符串 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "enabled": true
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

<a id="groups-at_all_admin_only"></a>

### 仅群主或管理员可提及所有人 · `groups.at_all_admin_only`

`PUT /v1/accounts/{account_id}/groups/{group_id}/at-all-admin-only`

控制是否仅群主或管理员可 @所有人。enabled=true 开启限制，false 解除本项限制；不会改变成员身份，也不直接发送任何消息。限制的实际效果及账号权限由底层判断；当前仅完成隔离契约测试，尚未在真实群切换此设置。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `enabled` | body | boolean | 是 | true 开启此限制，false 解除此限制；必须是 JSON 布尔值，不能使用 0/1 或字符串 |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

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
  "enabled": true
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

<a id="groups-top_add"></a>

### 添加群置顶消息 · `groups.top_add`

`POST /v1/accounts/{account_id}/groups/{group_id}/top-messages`

把本群的一条原消息加入置顶。message_id 或 source_token 至少一个；必须来自本群，并带有原始消息引用。不会编造原始标识或用其他群消息替代。当前支持已验证的文字分段与协议明确提供的原始 Protobuf 字节；仅有解码 JSON 的图片/视频等返回明确不支持，不发送空置顶。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `message_id` | body | string | 否 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调/同步返回的账号绑定原消息引用，48 小时有效。关闭历史时不额外缓存正文，请由接入方保留此引用 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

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
  "success": false
}
```

</details>

<a id="groups-top_delete"></a>

### 删除群置顶消息 · `groups.top_delete`

`DELETE /v1/accounts/{account_id}/groups/{group_id}/top-messages/{top_id}`

删除群置顶消息。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `top_id` | path | integer | 是 | 群置顶消息列表返回的 top_id，非负整数；不是平台 message_id |

#### 响应参数

以外层 code=0 判断本次请求成功；data 可能为空对象或 success=true，不据此推断其他后续事件。

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层无业务数据时由平台返回 true；部分版本可能直接返回空对象 |

</details>

<details><summary>响应示例</summary>

```json
{
  "success": true
}
```

</details>

<a id="groups-owner"></a>

### 转让群主 · `groups.owner`

`PUT /v1/accounts/{account_id}/groups/{group_id}/owner`

转让群主。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `wxid` | body | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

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
  "wxid": "1688855000000001"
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

<a id="groups-quit"></a>

### 退出群聊 · `groups.quit`

`POST /v1/accounts/{account_id}/groups/{group_id}/quit`

退出群聊。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

#### 响应参数

以外层 code=0 判断本次请求成功；data 可能为空对象或 success=true，不据此推断其他后续事件。

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层无业务数据时由平台返回 true；部分版本可能直接返回空对象 |

</details>

<details><summary>响应示例</summary>

```json
{
  "success": true
}
```

</details>

<a id="groups-disband"></a>

### 解散群聊 · `groups.disband`

`DELETE /v1/accounts/{account_id}/groups/{group_id}`

解散群聊。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `group_id` | path | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |

#### 响应参数

以外层 code=0 判断本次请求成功；data 可能为空对象或 success=true，不据此推断其他后续事件。

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层无业务数据时由平台返回 true；部分版本可能直接返回空对象 |

</details>

<details><summary>响应示例</summary>

```json
{
  "success": true
}
```

</details>
