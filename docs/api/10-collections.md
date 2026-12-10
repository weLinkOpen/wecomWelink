[接口目录](../API.md) · [首页](../../README.md)

<a id="group-9"></a>

## 收藏

- [`collections.sync` · 同步收藏](#collections-sync)
- [`collections.add` · 收藏消息](#collections-add)

<a id="collections-sync"></a>

### 同步收藏 · `collections.sync`

`POST /v1/accounts/{account_id}/collections/sync`

使用 seq 增量同步收藏，首次为 0，limit 默认 20；保存返回的新同步序号，不能用平台 cursor。

**缓存建议：** 保存收藏快照及返回的同步序号；使用 seq 继续增量同步，合并新增、修改及删除记录。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `business_id` | body | string | 否 | 可省略。按响应 business_id 指定收藏业务流；当前实测 10002 为个人收藏流。非负 int32 十进制字符串，不使用联系人接口的 1/2/13 枚举，其他值不推断含义 |
| `limit` | body | integer | 否 | 每次读取条数，默认 20；协议是否有更多数据以实际响应为准 |
| `seq` | body | integer | 否 | 本接口的增量同步序号，首次 0，后续沿用响应中的新序号；不同接口/实例的序号不能混用 |

#### 响应参数

<details><summary>展开 data 响应字段（18 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `[]` | object | 收藏 |
| `[].id` | string | 收藏 ID |
| `[].business_id` | string | 业务 ID |
| `[].item_flag` | integer | 记录标记原值 |
| `[].create_seq` | string | 创建序号，十进制字符串 |
| `[].update_seq` | string | 本条更新序号，用于后续请求 seq，十进制字符串 |
| `[].create_time` | integer | 创建时间 Unix 秒 |
| `[].update_time` | integer | 更新时间 Unix 秒 |
| `[].app_info` | string | 协议收藏引用 |
| `[].sender_name` | string | 收藏来源显示名 |
| `[].content` | object | 收藏内容，内层消息仍是协议公开结构 |
| `[].content.op_type` | integer | 协议操作类型原值 |
| `[].content.fav_map` | object | 收藏媒体公开信息 |
| `[].content.fav_map.cover_pic_url` | string | 封面地址 |
| `[].content.fav_map.org_pic_url` | string | 原图地址 |
| `[].content.data` | object | 内容数据 |
| `[].content.data.content_type` | integer | 收藏项类型，观测 1 消息、9 表情；与消息类型不同 |
| `[].content.data.content` | object | 协议消息内容，已过滤凭证 |

</details>

<details><summary>请求示例</summary>

```json
{
  "business_id": "10002",
  "limit": 20,
  "seq": 0
}
```

</details>

<details><summary>响应示例</summary>

```json
[
  {
    "app_info": "",
    "business_id": "",
    "content": {
      "data": {
        "content": {},
        "content_type": 0
      },
      "fav_map": {
        "cover_pic_url": "",
        "org_pic_url": ""
      },
      "op_type": 0
    },
    "create_seq": "",
    "create_time": 0,
    "id": "",
    "item_flag": 0,
    "sender_name": "",
    "update_seq": "",
    "update_time": 0
  }
]
```

</details>

<a id="collections-add"></a>

### 收藏消息 · `collections.add`

`POST /v1/accounts/{account_id}/collections`

收藏原消息。message_id 或 source_token 至少一个，后台按原始内容类型提交整条消息。当前支持已验证的文字分段与协议明确提供的原始 Protobuf 字节；仅有解码 JSON 的媒体明确拒绝，等待底层补充完整定义。普通消息成功可能只返回 ack，submitted 表示已提交；提供 item 时同时返回新项，保存结果可通过同步回读确认。底层没有可靠的删除收藏接口，删除请在企微客户端操作。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `message_id` | body | string | 否 | 发送、回调和同步返回的稳定 message_id，由实例、会话和底层唯一标识直接生成；原消息与 quoted.message_id 一致。ID 不过期但不包含正文/凭据；历史缺失时配合有效 source_token。旧随机历史 ID 仍兼容，不直接传协议 serverMsgId |
| `source_token` | body | string | 否 | 回调/同步返回的账号绑定原消息引用，48 小时有效。关闭历史时不额外缓存正文，请由接入方保留此引用 |

#### 响应参数

<details><summary>展开 data 响应字段（6 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `item` | object | 底层确认写入的收藏条目 |
| `item.id` | string | 收藏 ID |
| `item.update_seq` | string | 更新位置 |
| `item.create_seq` | string | 创建位置 |
| `ack` | any | 底层确认信息，普通消息提交确认，不等于所有类型都提供新项 |
| `submitted` | boolean | 底层已接受请求；可同步回读确认保存内容 |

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
  "ack": null,
  "item": {
    "create_seq": "",
    "id": "",
    "update_seq": ""
  },
  "submitted": false
}
```

</details>
