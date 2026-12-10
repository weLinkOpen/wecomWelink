[接口目录](../API.md) · [首页](../../README.md)

<a id="group-5"></a>

## 联系人

- [`contacts.list` · 同步企业通讯录](#contacts-list)
- [`contacts.batch` · 批量读取成员资料](#contacts-batch)
- [`contacts.detail` · 联系人详情](#contacts-detail)
- [`contacts.corporations` · 企业资料](#contacts-corporations)
- [`contacts.external_list` · 外部联系人列表](#contacts-external_list)
- [`contacts.external` · 同步外部联系人](#contacts-external)
- [`contacts.search` · 手机号搜索](#contacts-search)
- [`contacts.add_wechat` · 添加个人微信联系人](#contacts-add_wechat)
- [`contacts.add_wecom` · 添加企业微信联系人](#contacts-add_wecom)
- [`contacts.add_qrcode` · 通过二维码添加联系人](#contacts-add_qrcode)
- [`contacts.from_card` · 通过名片添加联系人](#contacts-from_card)
- [`contacts.from_group` · 添加群内联系人](#contacts-from_group)
- [`contacts.accept` · 同意外部联系人申请](#contacts-accept)
- [`contacts.colleague_remark` · 设置同事备注](#contacts-colleague_remark)
- [`contacts.external_remark` · 设置外部联系人备注](#contacts-external_remark)
- [`contacts.delete` · 删除联系人](#contacts-delete)

<a id="contacts-list"></a>

### 同步企业通讯录 · `contacts.list`

`GET /v1/accounts/{account_id}/contacts`

按通讯录版本同步成员和部门节点。首次省略 version；后续将返回的 svr_version 原样传回。取得节点后可用批量读取成员资料接口补齐详情。

**缓存建议：** 保存通讯录快照及返回的 svr_version；首次全量同步，之后用 version 增量更新。不要每收到一条消息就全量拉取。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `version` | query | string | 否 | 上次返回的 svr_version 字符串；省略表示完整同步 |

#### 响应参数

<details><summary>展开 data 响应字段（10 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `change` | boolean | 是否有通讯录变化 |
| `need_full_update` | boolean | 协议是否要求重建通讯录快照 |
| `corp_scale` | integer | 协议企业规模值 |
| `svr_version` | string | 后续请求的通讯录 version，原样保存 |
| `node_list` | array | 变化的成员或部门节点 |
| `node_list[]` | object | 节点 |
| `node_list[].type` | integer | 1 成员、2 部门 |
| `node_list[].wxid` | string | 成员 ID，成员节点才提供 |
| `node_list[].party_id` | string | 部门 ID |
| `node_list[].seq` | string | 节点同步序号，批量读取时沿用 |

</details>

<details><summary>响应示例</summary>

```json
{
  "change": false,
  "corp_scale": 0,
  "need_full_update": false,
  "node_list": [
    {
      "party_id": "",
      "seq": "",
      "type": 0,
      "wxid": ""
    }
  ],
  "svr_version": ""
}
```

</details>

<a id="contacts-batch"></a>

### 批量读取成员资料 · `contacts.batch`

`POST /v1/accounts/{account_id}/contacts/batch`

使用通讯录同步返回的节点批量读取资料。nodes 是对象数组，成员节点 type=1，部门节点 type=2；保留各节点的 party_id、seq，成员 ID 使用 wxid。

**缓存建议：** 按实例及成员/部门 ID 缓存资料，建议 5–30 分钟；通讯录版本变化或资料修改后刷新对应节点。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `nodes` | body | array | 是 | 通讯录节点对象数组：type=1 成员（wxid、party_id、seq），type=2 部门（party_id、seq）；ID 用十进制字符串，seq 使用同步返回值，见示例 |

#### 响应参数

<details><summary>展开 data 响应字段（29 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `is_trim_user_info` | boolean | 是否精简了成员资料 |
| `patch_list` | array | 成员或部门资料补丁 |
| `patch_list[]` | object | 资料补丁 |
| `patch_list[].node_type` | integer | 节点类型：1 成员、2 部门 |
| `patch_list[].user_info` | object | 协议提供的成员资料 |
| `patch_list[].user_info.wxid` | string | 用户 ID，十进制字符串 |
| `patch_list[].user_info.name` | string | 昵称或姓名 |
| `patch_list[].user_info.alias` | string | 账号别名 |
| `patch_list[].user_info.avatar` | string | 头像地址 |
| `patch_list[].user_info.mobile` | string | 手机号，可能为空 |
| `patch_list[].user_info.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `patch_list[].user_info.corp_id` | string | 所属企业 ID |
| `patch_list[].user_info.department_id` | string | 所属部门 ID |
| `patch_list[].user_info.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `patch_list[].user_info.position` | string | 职位 |
| `patch_list[].user_info.english_name` | string | 英文名 |
| `patch_list[].user_info.real_name` | string | 协议提供的实名展示值 |
| `patch_list[].user_info.union_id` | string | 协议提供的用户联合标识 |
| `patch_list[].user_info.email_addr` | string | 协议邮箱字段 |
| `patch_list[].user_info.phone` | string | 联系电话 |
| `patch_list[].user_info.number` | string | 工号 |
| `patch_list[].user_info.job` | string | 职务 |
| `patch_list[].department` | object | 部门资料 |
| `patch_list[].department.party_id` | string | 部门 ID |
| `patch_list[].department.party_name` | string | 部门名称 |
| `patch_list[].department.parent_id` | string | 上级部门 ID |
| `patch_list[].department.corp_id` | string | 企业 ID |
| `patch_list[].department.status` | integer | 部门状态原值 |
| `patch_list[].department.disp_order` | integer | 排序值 |

</details>

<details><summary>请求示例</summary>

```json
{
  "nodes": [
    {
      "party_id": "1",
      "seq": 0,
      "type": 1,
      "wxid": "1688855000000001"
    },
    {
      "party_id": "1",
      "seq": 0,
      "type": 2
    }
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "is_trim_user_info": false,
  "patch_list": [
    {
      "department": {
        "corp_id": "",
        "disp_order": 0,
        "parent_id": "",
        "party_id": "",
        "party_name": "",
        "status": 0
      },
      "node_type": 0,
      "user_info": {
        "alias": "",
        "avatar": "",
        "corp_id": "",
        "department_id": "",
        "email": "",
        "email_addr": "",
        "english_name": "",
        "job": "",
        "mobile": "",
        "name": "企业成员",
        "number": "",
        "phone": "",
        "position": "",
        "real_name": "",
        "sex": 0,
        "union_id": "",
        "wxid": "1688855000000001"
      }
    }
  ]
}
```

</details>

<a id="contacts-detail"></a>

### 联系人详情 · `contacts.detail`

`POST /v1/accounts/{account_id}/contacts/detail`

读取一个或多个联系人的资料。wxid 与 wxids 二选一，不能同时填写；ID 来自当前实例的通讯录或客户同步结果。

**缓存建议：** 按实例及 wxid 缓存资料，建议 5–30 分钟；联系人修改、删除或资料变化后刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `wxid` | body | string | 否 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |
| `wxids` | body | array | 否 | 联系人用户 ID 的非空数组，元素是十进制字符串；联系人详情与 wxid 二选一 |

#### 响应参数

<details><summary>展开 data 响应字段（20 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `wxid` | string | 查询的用户 ID |
| `level` | integer | 协议资料级别原值 |
| `info` | object | 联系人详细资料，内外部联系人字段可能不同 |
| `info.wxid` | string | 用户 ID，十进制字符串 |
| `info.name` | string | 昵称或姓名 |
| `info.alias` | string | 账号别名 |
| `info.avatar` | string | 头像地址 |
| `info.mobile` | string | 手机号，可能为空 |
| `info.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `info.corp_id` | string | 所属企业 ID |
| `info.department_id` | string | 所属部门 ID |
| `info.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `info.position` | string | 职位 |
| `info.english_name` | string | 英文名 |
| `info.real_name` | string | 协议提供的实名展示值 |
| `info.union_id` | string | 协议提供的用户联合标识 |
| `info.email_addr` | string | 协议邮箱字段 |
| `info.phone` | string | 联系电话 |
| `info.number` | string | 工号 |
| `info.job` | string | 职务 |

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
  "info": {
    "alias": "",
    "avatar": "",
    "corp_id": "",
    "department_id": "",
    "email": "",
    "email_addr": "",
    "english_name": "",
    "job": "",
    "mobile": "",
    "name": "企业成员",
    "number": "",
    "phone": "",
    "position": "",
    "real_name": "",
    "sex": 0,
    "union_id": "",
    "wxid": "1688855000000001"
  },
  "level": 0,
  "wxid": ""
}
```

</details>

<a id="contacts-corporations"></a>

### 企业资料 · `contacts.corporations`

`POST /v1/accounts/{account_id}/contacts/corporations`

企业资料。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 按实例及 corp_id 缓存企业资料，建议 1 小时；重新登录、企业信息变化或业务要求最新资料时刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `corp_ids` | body | array | 是 | 企业 ID 的非空数组，每项是通讯录或用户资料返回的 corp_id 十进制字符串 |

#### 响应参数

<details><summary>展开 data 响应字段（11 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `corp_info` | array | 企业资料列表 |
| `corp_info[]` | object | 企业 |
| `corp_info[].corp_id` | string | 企业 ID |
| `corp_info[].corp_name` | string | 企业简称 |
| `corp_info[].corp_full_name` | string | 企业全称 |
| `corp_info[].corp_logo` | string | 企业标志 URL |
| `corp_info[].corp_desc` | string | 企业介绍 |
| `corp_info[].corp_type` | integer | 协议企业类型编码 |
| `corp_info[].staff_num` | integer | 员工数量 |
| `corp_info[].create_time` | integer | 创建时间 Unix 秒 |
| `corp_info[].b_authed_licence` | boolean | 是否有认证资质 |

</details>

<details><summary>请求示例</summary>

```json
{
  "corp_ids": [
    "1688855000000001"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "corp_info": [
    {
      "b_authed_licence": false,
      "corp_desc": "",
      "corp_full_name": "",
      "corp_id": "",
      "corp_logo": "",
      "corp_name": "",
      "corp_type": 0,
      "create_time": 0,
      "staff_num": 0
    }
  ]
}
```

</details>

<a id="contacts-external_list"></a>

### 外部联系人列表 · `contacts.external_list`

`GET /v1/accounts/{account_id}/contacts/external`

与 POST 联系人增量同步接口相同，仅请求方式为 GET。business_id 支持 1 外部联系人资料、2 好友申请、13 同事备注与描述。首次 seq=0，后续 seq 使用平台 next_seq（本页最后一条记录的 seq），不是本页最大 seq。各实例及 business_id 独立保存游标和快照，按 id 合并；空 list 保留本地快照。has_more=true 时继续，游标没有推进时先停止并检查，不能使用平台 cursor。

**缓存建议：** 保存客户快照与返回的同步序号；后续以 seq 增量同步，添加、删除联系人或收到 contact.external_changed 后刷新。不要长期复用一次同步响应。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `business_id` | query | string | 否 | 业务数据流：1 外部联系人资料变动（默认）；2 好友申请记录；13 同事备注与描述。按实例及业务流分别保存 seq 和快照，不是企业 corp_id；申请记录不等同于当前有效好友；取值：`1` 外部联系人资料变动；`2` 好友申请记录；`13` 同事备注与描述 |
| `limit` | query | integer | 否 | 每次读取条数，平台默认 100 |
| `seq` | query | string | 否 | 本实例及 business_id 独立的同步游标；首次 0，后续使用 next_seq（本页最后一条记录的 seq）。uint64 十进制字符串，不能使用其他业务流的游标 |

#### 响应参数

<details><summary>展开 data 响应字段（45 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `business_id` | string | 本次业务流：1 外部联系人资料、2 好友申请、13 同事备注与描述；与请求一致 |
| `list` | array | 本页变动记录；按 id 更新本地客户资料，空数组表示该游标后暂无变动，不清空本地快照 |
| `list[]` | object |  |
| `list[].id` | string | 记录 ID，按此 ID 合并同一业务流 |
| `list[].seq` | string | 该条变动的序号；不使用 create_seq 作为下一页游标 |
| `list[].item_flag` | integer | 原生记录标记：当前资料流观测为 0，申请流为 2；不作为好友关系或删除枚举 |
| `list[].content` | object | 本业务流的变动内容，原字段保持 snake_case；下列已知字段来自 1/2 流。13 的备注/描述字段按底层实际返回保留，不保证与客户资料结构相同 |
| `list[].content.flag` | integer | 资料流（business_id=1）的关系标记：2057 正常好友、2049 客户删除我、8 我删除客户、0 双方删除；其他值保留原值，不猜测。申请流的 flag 不是这套关系枚举 |
| `list[].content.user_info` | object | 用户资料 |
| `list[].content.user_info.wxid` | string | 用户 ID，十进制字符串 |
| `list[].content.user_info.name` | string | 昵称或姓名 |
| `list[].content.user_info.alias` | string | 账号别名 |
| `list[].content.user_info.avatar` | string | 头像地址 |
| `list[].content.user_info.mobile` | string | 手机号，可能为空 |
| `list[].content.user_info.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `list[].content.user_info.corp_id` | string | 所属企业 ID |
| `list[].content.user_info.department_id` | string | 所属部门 ID |
| `list[].content.user_info.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `list[].content.user_info.position` | string | 职位 |
| `list[].content.user_info.english_name` | string | 英文名 |
| `list[].content.user_info.real_name` | string | 协议提供的实名展示值 |
| `list[].content.user_info.union_id` | string | 协议提供的用户联合标识 |
| `list[].content.user_info.email_addr` | string | 协议邮箱字段 |
| `list[].content.user_info.phone` | string | 联系电话 |
| `list[].content.user_info.number` | string | 工号 |
| `list[].content.user_info.job` | string | 职务 |
| `list[].content.extra_info` | object | 客户备注等附加信息 |
| `list[].content.extra_info.real_remark` | string | 联系人备注名 |
| `list[].content.extra_info.remarks` | string | 联系人描述 |
| `list[].content.extra_info.company_remark` | string | 备注企业 |
| `list[].content.extra_info.remark_phone` | array | 备注电话 |
| `list[].content.extra_info.remark_phone[]` | object | 电话 |
| `list[].content.extra_info.remark_phone[].phone` | string | 号码 |
| `list[].content.extra_info.label_id` | array | 关联标签 |
| `list[].content.extra_info.label_id[]` | object | 标签引用 |
| `list[].content.extra_info.label_id[].label_id` | string | 标签 ID |
| `list[].content.corp_info` | object | 客户所属企业 |
| `list[].content.corp_info.corp_id` | string | 企业 ID |
| `list[].content.corp_info.corp_name` | string | 企业名称 |
| `list[].content.apply_reason` | string | 申请理由 |
| `list[].create_seq` | string | 创建时序号，十进制字符串，不作下一页游标 |
| `list[].create_time` | integer | 记录创建时间 Unix 秒 |
| `list[].update_time` | integer | 最近变更时间 Unix 秒 |
| `next_seq` | string | 本页最后一条记录的 seq，不计算本页最大值；空页、无效或回退的末条序号保留请求 seq。处理并保存本页记录后持久化，用于同一实例、business_id 的后续请求；十进制字符串避免精度丢失 |
| `has_more` | boolean | 按本页条数达到 limit 推断；true 时继续 next_seq，最终可能再返回一个空页。false 时结束本轮，等待下一次通知 |

</details>

<details><summary>请求示例</summary>

```json
{
  "business_id": "1",
  "limit": 100,
  "seq": "0"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "business_id": "1",
  "has_more": false,
  "list": [
    {
      "content": {
        "flag": 2057,
        "user_info": {
          "name": "示例客户",
          "wxid": "7881300000000001"
        }
      },
      "id": "7881300000000001",
      "item_flag": 0,
      "seq": "6533806"
    }
  ],
  "next_seq": "6533806"
}
```

</details>

<a id="contacts-external"></a>

### 同步外部联系人 · `contacts.external`

`POST /v1/accounts/{account_id}/contacts/external/sync`

按 seq 同步联系人变动。business_id=1 外部联系人资料（默认）、2 好友申请、13 同事的备注与描述，limit 默认 100。首次 seq=0；平台 next_seq 使用本页最后一条记录的 seq，不是本页最大值、create_seq 或联系人 ID。按 id 合并并保存 next_seq，has_more=true 时继续拉取。每个实例、business_id 独立保存游标和快照，切换业务流须使用该流自己的 seq。空 list 表示暂无变动，不清空本地快照。收到 contact.external_changed（2131）时可继续同步客户资料流；该通知不保证覆盖同事备注流。business_id=13 的 content 按底层实际字段保留，不保证具有资料流的 user_info/extra_info；目前真实接口已验证空页成功，备注内容样本仍待验证。

**缓存建议：** 保存客户快照与返回的同步序号；后续以 seq 增量同步，添加、删除联系人或收到 contact.external_changed 后刷新。不要长期复用一次同步响应。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `business_id` | body | string | 否 | 业务数据流：1 外部联系人资料变动（默认）；2 好友申请记录；13 同事备注与描述。按实例及业务流分别保存 seq 和快照，不是企业 corp_id；申请记录不等同于当前有效好友；取值：`1` 外部联系人资料变动；`2` 好友申请记录；`13` 同事备注与描述 |
| `limit` | body | integer | 否 | 每次读取条数，平台默认 100 |
| `seq` | body | string | 否 | 本实例及 business_id 独立的同步游标；首次 0，后续使用 next_seq（本页最后一条记录的 seq）。uint64 十进制字符串，不能使用其他业务流的游标 |

#### 响应参数

<details><summary>展开 data 响应字段（45 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `business_id` | string | 本次业务流：1 外部联系人资料、2 好友申请、13 同事备注与描述；与请求一致 |
| `list` | array | 本页变动记录；按 id 更新本地客户资料，空数组表示该游标后暂无变动，不清空本地快照 |
| `list[]` | object |  |
| `list[].id` | string | 记录 ID，按此 ID 合并同一业务流 |
| `list[].seq` | string | 该条变动的序号；不使用 create_seq 作为下一页游标 |
| `list[].item_flag` | integer | 原生记录标记：当前资料流观测为 0，申请流为 2；不作为好友关系或删除枚举 |
| `list[].content` | object | 本业务流的变动内容，原字段保持 snake_case；下列已知字段来自 1/2 流。13 的备注/描述字段按底层实际返回保留，不保证与客户资料结构相同 |
| `list[].content.flag` | integer | 资料流（business_id=1）的关系标记：2057 正常好友、2049 客户删除我、8 我删除客户、0 双方删除；其他值保留原值，不猜测。申请流的 flag 不是这套关系枚举 |
| `list[].content.user_info` | object | 用户资料 |
| `list[].content.user_info.wxid` | string | 用户 ID，十进制字符串 |
| `list[].content.user_info.name` | string | 昵称或姓名 |
| `list[].content.user_info.alias` | string | 账号别名 |
| `list[].content.user_info.avatar` | string | 头像地址 |
| `list[].content.user_info.mobile` | string | 手机号，可能为空 |
| `list[].content.user_info.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `list[].content.user_info.corp_id` | string | 所属企业 ID |
| `list[].content.user_info.department_id` | string | 所属部门 ID |
| `list[].content.user_info.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `list[].content.user_info.position` | string | 职位 |
| `list[].content.user_info.english_name` | string | 英文名 |
| `list[].content.user_info.real_name` | string | 协议提供的实名展示值 |
| `list[].content.user_info.union_id` | string | 协议提供的用户联合标识 |
| `list[].content.user_info.email_addr` | string | 协议邮箱字段 |
| `list[].content.user_info.phone` | string | 联系电话 |
| `list[].content.user_info.number` | string | 工号 |
| `list[].content.user_info.job` | string | 职务 |
| `list[].content.extra_info` | object | 客户备注等附加信息 |
| `list[].content.extra_info.real_remark` | string | 联系人备注名 |
| `list[].content.extra_info.remarks` | string | 联系人描述 |
| `list[].content.extra_info.company_remark` | string | 备注企业 |
| `list[].content.extra_info.remark_phone` | array | 备注电话 |
| `list[].content.extra_info.remark_phone[]` | object | 电话 |
| `list[].content.extra_info.remark_phone[].phone` | string | 号码 |
| `list[].content.extra_info.label_id` | array | 关联标签 |
| `list[].content.extra_info.label_id[]` | object | 标签引用 |
| `list[].content.extra_info.label_id[].label_id` | string | 标签 ID |
| `list[].content.corp_info` | object | 客户所属企业 |
| `list[].content.corp_info.corp_id` | string | 企业 ID |
| `list[].content.corp_info.corp_name` | string | 企业名称 |
| `list[].content.apply_reason` | string | 申请理由 |
| `list[].create_seq` | string | 创建时序号，十进制字符串，不作下一页游标 |
| `list[].create_time` | integer | 记录创建时间 Unix 秒 |
| `list[].update_time` | integer | 最近变更时间 Unix 秒 |
| `next_seq` | string | 本页最后一条记录的 seq，不计算本页最大值；空页、无效或回退的末条序号保留请求 seq。处理并保存本页记录后持久化，用于同一实例、business_id 的后续请求；十进制字符串避免精度丢失 |
| `has_more` | boolean | 按本页条数达到 limit 推断；true 时继续 next_seq，最终可能再返回一个空页。false 时结束本轮，等待下一次通知 |

</details>

<details><summary>请求示例</summary>

```json
{
  "business_id": "1",
  "limit": 100,
  "seq": "0"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "business_id": "1",
  "has_more": false,
  "list": [
    {
      "content": {
        "flag": 2057,
        "user_info": {
          "name": "示例客户",
          "wxid": "7881300000000001"
        }
      },
      "id": "7881300000000001",
      "item_flag": 0,
      "seq": "6533806"
    }
  ],
  "next_seq": "6533806"
}
```

</details>

<a id="contacts-search"></a>

### 手机号搜索 · `contacts.search`

`POST /v1/accounts/{account_id}/contacts/search`

按手机号搜索联系人。每个实际企微账号每日最多 20 次，按北京时间 0 点重置；通过参数、归属及在线/授权检查后，在请求底层前持久预占。未找到、底层失败或超时也计数；超限返回 HTTP 429 / 42900，不再访问底层，不封禁实例。重建实例、更换用户或密钥不重置当日次数，具体好友关系以查询结果为准。

**缓存建议：** 同一实例与手机号可短期缓存搜索结果；其中 contact_token 最多有效 15 分钟，过期后重新搜索，不能跨实例复用。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `phone` | body | string | 是 | 手机号字符串，例如 13800000000；个人资料更新时为手机号，搜索联系人时为待搜索号码 |

#### 响应参数

<details><summary>展开 data 响应字段（45 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `[]` | object | 搜索结果 |
| `[].contact_token` | string | 添加联系人用的账号绑定令牌，15 分钟有效；原生票据不公开 |
| `[].contact_info` | object | 企微用户资料 |
| `[].contact_info.wxid` | string | 用户 ID，十进制字符串 |
| `[].contact_info.name` | string | 昵称或姓名 |
| `[].contact_info.alias` | string | 账号别名 |
| `[].contact_info.avatar` | string | 头像地址 |
| `[].contact_info.mobile` | string | 手机号，可能为空 |
| `[].contact_info.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `[].contact_info.corp_id` | string | 所属企业 ID |
| `[].contact_info.department_id` | string | 所属部门 ID |
| `[].contact_info.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `[].contact_info.position` | string | 职位 |
| `[].contact_info.english_name` | string | 英文名 |
| `[].contact_info.real_name` | string | 协议提供的实名展示值 |
| `[].contact_info.union_id` | string | 协议提供的用户联合标识 |
| `[].contact_info.email_addr` | string | 协议邮箱字段 |
| `[].contact_info.phone` | string | 联系电话 |
| `[].contact_info.number` | string | 工号 |
| `[].contact_info.job` | string | 职务 |
| `[].contact_info_wx` | object | 个微用户资料 |
| `[].contact_info_wx.wxid` | string | 用户 ID，十进制字符串 |
| `[].contact_info_wx.name` | string | 昵称或姓名 |
| `[].contact_info_wx.alias` | string | 账号别名 |
| `[].contact_info_wx.avatar` | string | 头像地址 |
| `[].contact_info_wx.mobile` | string | 手机号，可能为空 |
| `[].contact_info_wx.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `[].contact_info_wx.corp_id` | string | 所属企业 ID |
| `[].contact_info_wx.department_id` | string | 所属部门 ID |
| `[].contact_info_wx.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `[].contact_info_wx.position` | string | 职位 |
| `[].contact_info_wx.english_name` | string | 英文名 |
| `[].contact_info_wx.real_name` | string | 协议提供的实名展示值 |
| `[].contact_info_wx.union_id` | string | 协议提供的用户联合标识 |
| `[].contact_info_wx.email_addr` | string | 协议邮箱字段 |
| `[].contact_info_wx.phone` | string | 联系电话 |
| `[].contact_info_wx.number` | string | 工号 |
| `[].contact_info_wx.job` | string | 职务 |
| `[].corp_info` | object | 所属企业资料 |
| `[].corp_info.corp_id` | string | 企业 ID |
| `[].corp_info.corp_name` | string | 企业名称 |
| `[].nick_name` | string | 搜索昵称 |
| `[].result_type` | integer | 协议搜索结果类型原值 |
| `[].search_status` | integer | 协议搜索状态原值 |
| `[].relation` | integer | 协议关系编码，不推断是否已成功添加 |

</details>

<details><summary>请求示例</summary>

```json
{
  "phone": "13800000000"
}
```

</details>

<details><summary>响应示例</summary>

```json
[
  {
    "contact_info": {
      "alias": "",
      "avatar": "",
      "corp_id": "",
      "department_id": "",
      "email": "",
      "email_addr": "",
      "english_name": "",
      "job": "",
      "mobile": "",
      "name": "企业成员",
      "number": "",
      "phone": "",
      "position": "",
      "real_name": "",
      "sex": 0,
      "union_id": "",
      "wxid": "1688855000000001"
    },
    "contact_info_wx": {
      "alias": "",
      "avatar": "",
      "corp_id": "",
      "department_id": "",
      "email": "",
      "email_addr": "",
      "english_name": "",
      "job": "",
      "mobile": "",
      "name": "企业成员",
      "number": "",
      "phone": "",
      "position": "",
      "real_name": "",
      "sex": 0,
      "union_id": "",
      "wxid": "1688855000000001"
    },
    "contact_token": "",
    "corp_info": {
      "corp_id": "",
      "corp_name": ""
    },
    "nick_name": "",
    "relation": 0,
    "result_type": 0,
    "search_status": 0
  }
]
```

</details>

<a id="contacts-add_wechat"></a>

### 添加个人微信联系人 · `contacts.add_wechat`

`POST /v1/accounts/{account_id}/contacts/add/wechat`

通过手机号搜索返回的个人微信 contact_token 发起添加。code=0 只表示底层接受请求，不能直接判定好友已建立。部分个人微信客户端需要识别企微二维码确认，按手机实际提示操作；最终核对外部联系人关系或手机好友状态。本轮已完成搜索、发起、个人微信扫码确认及关系回读。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `contact_token` | body | string | 是 | 手机号搜索返回的账号绑定令牌，有效期 15 分钟 |
| `content` | body | string | 否 | 可选好友验证文字 |
| `remark_phones` | body | array | 否 | 可选号码字符串数组，例如 ["13800000000"]；后台转换 remarkPhone=[{phone:号码}]。不填不修改；添加企微联系人当前底层未确认接收，见响应 warning |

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
  "contact_token": "当前实例对应接口返回的令牌",
  "content": "你好，请通过验证",
  "remark_phones": [
    "13800000000"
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

<a id="contacts-add_wecom"></a>

### 添加企业微信联系人 · `contacts.add_wecom`

`POST /v1/accounts/{account_id}/contacts/add/wecom`

通过手机号搜索返回的企微 contact_token 发起添加。code=0 只代表请求提交；好友关系仍需目标企微按实际提示确认。当前未完成真实新好友确认；remark_phones 的效果可能未被底层实现，查看响应 warning/remark_phones_status。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `contact_token` | body | string | 是 | 手机号搜索返回的账号绑定令牌，有效期 15 分钟 |
| `content` | body | string | 否 | 可选好友验证文字 |
| `remark_phones` | body | array | 否 | 可选号码字符串数组，例如 ["13800000000"]；后台转换 remarkPhone=[{phone:号码}]。不填不修改；添加企微联系人当前底层未确认接收，见响应 warning |

#### 响应参数

以外层 code=0 判断本次请求成功；data 可能为空对象或 success=true，不据此推断其他后续事件。

<details><summary>展开 data 响应字段（3 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层无业务数据时由平台返回 true；部分版本可能直接返回空对象 |
| `remark_phones_status` | string | 仅传非空 remark_phones 时返回；unverified 表示当前底层未确认接收，不能据成功推断写入；取值：unverified |
| `warning` | string | 手机号备注兼容性提示，仅传非空 remark_phones 时返回 |

</details>

<details><summary>请求示例</summary>

```json
{
  "contact_token": "当前实例对应接口返回的令牌",
  "content": "你好，请通过验证",
  "remark_phones": [
    "13800000000"
  ]
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "remark_phones_status": "unverified",
  "success": true,
  "warning": ""
}
```

</details>

<a id="contacts-add_qrcode"></a>

### 通过二维码添加联系人 · `contacts.add_qrcode`

`POST /v1/accounts/{account_id}/contacts/add/qrcode`

使用二维码识别得到的 url 添加联系人，content 为好友验证说明；不能上传二维码图片或传 Base64。后台调用 contact/qrCodeAdd，只提交当前实例的申请，不自动发送聊天文字，也不表示对方已同意。受当前账号权限及授权限制，建议使用 Idempotency-Key 避免重复申请。本轮已通过隔离接口契约测试，尚未对真实新联系人完成添加验收。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 否 | 好友申请附带的验证说明，可省略；普通聊天文字请单独调用发送文本接口 |
| `url` | body | string | 是 | 二维码扫描得到的原始 HTTP/HTTPS 链接；不是二维码图片 URL。链接是否可用由底层校验 |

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
  "url": "https://u.wechat.com/example"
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

<a id="contacts-from_card"></a>

### 通过名片添加联系人 · `contacts.from_card`

`POST /v1/accounts/{account_id}/contacts/add/card`

添加原名片中的联系人。使用 message_id 或原消息 source_token，后台还原名片用户、分享者和 ticket；不开放原始 ticket。cardToken/ticket 由后台条件回填，底层未提供时不编造；旧记录先重新同步。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 否 | 好友申请附带的验证说明，可省略；普通聊天文字请单独调用发送文本接口 |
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

<a id="contacts-from_group"></a>

### 添加群内联系人 · `contacts.from_group`

`POST /v1/accounts/{account_id}/contacts/add/group-member`

添加指定群内成员为联系人，content 为验证语。群 ID、成员 ID 分别传入，操作以当前企微权限为准。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `content` | body | string | 否 | 好友申请附带的验证说明，可省略；普通聊天文字请单独调用发送文本接口 |
| `group_id` | body | string | 是 | 群列表或回调返回的 group_id，十进制字符串，不是 account_id |
| `wxid` | body | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

</details>

<details><summary>请求示例</summary>

```json
{
  "group_id": "1688855000000001",
  "wxid": "1688855000000001"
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

<a id="contacts-accept"></a>

### 同意外部联系人申请 · `contacts.accept`

`POST /v1/accounts/{account_id}/contacts/requests/accept`

同意已有外部联系人申请，wxid 应来自外部联系人申请流 business_id=2。只代表提交同意操作，不制造新的申请。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `wxid` | body | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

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
  "success": false
}
```

</details>

<a id="contacts-colleague_remark"></a>

### 设置同事备注 · `contacts.colleague_remark`

`PUT /v1/accounts/{account_id}/contacts/{wxid}/remark`

设置同事的显示备注或描述。至少填写 remark/description 一项，省略项不提交；空串表示请求清空。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `description` | body | string | 否 | 对应备注文字或地址；省略不提交，空串表示请求清空 |
| `remark` | body | string | 否 | 对应备注文字或地址；省略不提交，空串表示请求清空 |
| `wxid` | path | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

</details>

<details><summary>响应示例</summary>

```json
{
  "success": false
}
```

</details>

<a id="contacts-external_remark"></a>

### 设置外部联系人备注 · `contacts.external_remark`

`PUT /v1/accounts/{account_id}/contacts/{wxid}/external-remark`

设置外部联系人的显示备注、真实备注、号码备注、公司备注或备注链接。至少填写一项；remark_phones 为字符串数组，后台转换为协议要求的号码对象。底层使用 userId，文档旧 vid 名称不生效。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `company_remark` | body | string | 否 | 对应备注文字或地址；省略不提交，空串表示请求清空 |
| `real_remark` | body | string | 否 | 对应备注文字或地址；省略不提交，空串表示请求清空 |
| `remark` | body | string | 否 | 对应备注文字或地址；省略不提交，空串表示请求清空 |
| `remark_phones` | body | array | 否 | 可选号码字符串数组，例如 ["13800000000"]；后台转换 remarkPhone=[{phone:号码}]。不填不修改；添加企微联系人当前底层未确认接收，见响应 warning |
| `remark_url` | body | string | 否 | 对应备注文字或地址；省略不提交，空串表示请求清空 |
| `wxid` | path | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `success` | boolean | 底层没有业务数据时返回 true；实际业务字段可能随版本增加 |

</details>

<details><summary>请求示例</summary>

```json
{
  "remark_phones": [
    "13800000000"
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

<a id="contacts-delete"></a>

### 删除联系人 · `contacts.delete`

`DELETE /v1/accounts/{account_id}/contacts/{wxid}`

删除联系人。企微用户、群和企业 ID 均使用十进制字符串。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `wxid` | path | string | 是 | 当前实例通讯录、客户或群成员返回的用户 ID，十进制字符串；联系人详情与 wxids 二选一 |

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
