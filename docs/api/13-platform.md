[接口目录](../API.md) · [首页](../../README.md)

<a id="group-12"></a>

## 平台

- [`platform.me` · 当前用户](#platform-me)
- [`platform.quota` · 查询用户额度](#platform-quota)
- [`traffic.boosts` · 查询企微流量扩容](#traffic-boosts)
- [`traffic.preview` · 预览流量扩容](#traffic-preview)
- [`traffic.redeem` · 兑换流量扩容](#traffic-redeem)

<a id="platform-me"></a>

### 当前用户 · `platform.me`

`GET /v1/me`

查询当前 API Key 所属的用户，以及该用户的实例数量。

#### 请求参数

无需业务参数。

#### 响应参数

<details><summary>展开 data 响应字段（7 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `user_id` | string | 当前用户 ID |
| `nickname` | string | 用户昵称；历史账号为空时回退邮箱 |
| `email` | string | 当前用户账号 |
| `role` | string | 账号角色 |
| `accounts` | integer | 实例数量 |
| `accounts_online` | integer | 在线实例数量 |
| `created_at` | string | 用户创建时间 |

</details>

<details><summary>响应示例</summary>

```json
{
  "accounts": 0,
  "accounts_online": 0,
  "created_at": "",
  "email": "",
  "nickname": "",
  "role": "",
  "user_id": ""
}
```

</details>

<a id="platform-quota"></a>

### 查询用户额度 · `platform.quota`

`GET /v1/quota`

查询当前API Key所属用户的有效实例总额度、已占用、剩余可用、锁定实例数量，以及每笔有效额度的数量和到期时间。无需account_id，不支持查询其他用户。未删除且未锁定的实例均占额度，离线或未登录仍占用；删除后释放。多个套餐共享额度，不绑定具体企业微信，因此不返回每个套餐的已用/可用数。只列未到期套餐，额度到期或用完仍可查询；无有效额度时总额度及可用额度为0，packages为空数组，下一到期时间为null。days_left按剩余24小时向上取整，不按自然日计算。时间为UTC+8的RFC3339格式，expires_ts为Unix秒。

#### 请求参数

无需业务参数。

#### 响应参数

只查询平台套餐与实例资料，不查询消息、调用日志，也不访问微信服务。建议业务启动、兑换/续费/删除实例后刷新，常规监控可每分钟查询；结果为as_of时的快照，不预占额度，创建或恢复实例时仍会重新校验。

<details><summary>展开 data 响应字段（18 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `user_id` | string | 当前API Key所属用户，不能指定其他用户 |
| `as_of` | string | 本次一致性快照时点，UTC+8 |
| `account_quota` | integer | 未到期套餐叠加额度 |
| `accounts_used` | integer | 未删除且未锁定的实例占用数，离线和待扫码也占用 |
| `accounts_available` | integer | 可用额度，最小为0 |
| `accounts_locked` | integer | 因额度锁定的实例数 |
| `accounts_over_quota` | integer | 占用超过有效额度的数量，最小为0 |
| `expired` | boolean | 当前没有有效额度，用满额度不等于过期 |
| `next_expires_at` | string | 最近一笔有效额度到期时间，UTC+8；无有效额度为null |
| `next_expires_ts` | integer | 对应Unix秒；无有效额度为null |
| `next_expiring_accounts` | integer | 最近同一时刻到期的额度合计 |
| `packages` | array | 有效套餐，按到期时间升序；无有效套餐为[] |
| `packages[]` | object | 共享额度套餐 |
| `packages[].accounts` | integer | 该笔额度数量 |
| `packages[].expires_at` | string | UTC+8到期时间 |
| `packages[].expires_ts` | integer | 到期Unix秒 |
| `packages[].days_left` | integer | 剩余24小时向上取整 |
| `packages[].source` | string | 套餐来源；取值：trial, card, admin |

</details>

<details><summary>响应示例</summary>

```json
{
  "account_quota": 12,
  "accounts_available": 7,
  "accounts_locked": 1,
  "accounts_over_quota": 0,
  "accounts_used": 5,
  "as_of": "2026-11-08T12:00:00+08:00",
  "expired": false,
  "next_expires_at": "2026-11-15T12:00:00+08:00",
  "next_expires_ts": 1794715200,
  "next_expiring_accounts": 2,
  "packages": [
    {
      "accounts": 2,
      "days_left": 7,
      "expires_at": "2026-11-15T12:00:00+08:00",
      "expires_ts": 1794715200,
      "source": "trial"
    },
    {
      "accounts": 10,
      "days_left": 30,
      "expires_at": "2026-12-08T12:00:00+08:00",
      "expires_ts": 1796702400,
      "source": "card"
    }
  ],
  "user_id": "usr_xxx"
}
```

</details>

<a id="traffic-boosts"></a>

### 查询企微流量扩容 · `traffic.boosts`

`GET /v1/traffic/boosts`

查询当前企微基础及实际日/周上限、已用流量和扩容记录。上传下载合计，0上限表示不限；扩容绑定平台账号和企微身份，扩容过的同企微实例共享计量。已到期记录保留用于续期，不计入有效倍率。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | query | string | 是 | 自己的实例ID |

#### 响应参数

<details><summary>展开 data 响应字段（21 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `account_id` | string | 当前查询实例ID |
| `wxid` | string | 企微成员ID，十进制字符串 |
| `base_daily_bytes` | integer | 平台基础日上限字节，0不限 |
| `base_weekly_bytes` | integer | 平台基础周上限字节，0不限 |
| `multiplier` | integer | 总倍率：1加有效权益新增倍数之和 |
| `daily_limit_bytes` | integer | 实际日上限字节，0不限 |
| `weekly_limit_bytes` | integer | 实际周上限字节，0不限 |
| `daily_used_bytes` | integer | UTC+8今日上传下载合计字节 |
| `weekly_used_bytes` | integer | UTC+8本周一零点起上传下载合计字节 |
| `shared` | boolean | 是否按本平台用户与企微身份共享计量；曾扩容后即使权益全部到期也继续共享 |
| `next_expires_at` | string | 最近一组有效权益到期时间RFC3339；没有有效权益时null |
| `next_multiplier` | integer | 最近一组权益到期后的倍率 |
| `next_daily_limit_bytes` | integer | 最近一组到期后的日上限，0不限 |
| `next_weekly_limit_bytes` | integer | 最近一组到期后的周上限，0不限 |
| `grants` | array | 当前用户本企微身份的所有扩容权益，含可续期的已到期记录；按到期时间及ID升序 |
| `grants[]` | object | 扩容权益 |
| `grants[].id` | string | 权益ID，用于续期 |
| `grants[].wxid` | string | 企微成员ID |
| `grants[].extra` | integer | 新增基础倍数；不是总倍率 |
| `grants[].expires_at` | string | 到期时间RFC3339 |
| `grants[].created_at` | string | 权益创建时间RFC3339 |

</details>

<details><summary>响应示例</summary>

```json
{
  "account_id": "acc_xxx",
  "wxid": "1688855000000001",
  "base_daily_bytes": 1073741824,
  "base_weekly_bytes": 0,
  "multiplier": 1,
  "daily_limit_bytes": 1073741824,
  "weekly_limit_bytes": 0,
  "daily_used_bytes": 786432000,
  "weekly_used_bytes": 1572864000,
  "shared": false,
  "next_expires_at": null,
  "next_multiplier": 1,
  "next_daily_limit_bytes": 1073741824,
  "next_weekly_limit_bytes": 0,
  "grants": []
}
```

</details>

<a id="traffic-preview"></a>

### 预览流量扩容 · `traffic.preview`

`POST /v1/traffic/boosts/preview`

不消耗卡密。月卡按实例数×月数×30折算份天，旧天卡按实例数×天数；仅提供完整兑换的整数倍/整天组合。输入倍数或续期目标后计算时长，返回preview_token、可选组合和结果上限。最终确认前应再次预览。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | body | string | 是 | 自己的已确认企微身份的实例ID |
| `code` | body | string | 是 | 未使用卡密，所有原有卡型均可；不会同时增加实例额度 |
| `extra` | body | integer | 否 | 新增基础流量倍数，增加1倍代表合计2倍；续期时取目标权益档位 |
| `days` | body | integer | 否 | 天数，与增加倍数乘积必须等于卡内份天；预览可只填天数反推倍数，也可省略自动计算 |
| `target_id` | body | string | 否 | 不填为追加，填写当前企微已有扩容权益ID则续期 |

#### 响应参数

<details><summary>展开 data 响应字段（34 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `current` | object | 当前身份的流量权益及使用情况 |
| `current.account_id` | string | 当前查询实例ID |
| `current.wxid` | string | 企微成员ID，十进制字符串 |
| `current.base_daily_bytes` | integer | 平台基础日上限字节，0不限 |
| `current.base_weekly_bytes` | integer | 平台基础周上限字节，0不限 |
| `current.multiplier` | integer | 总倍率：1加有效权益新增倍数之和 |
| `current.daily_limit_bytes` | integer | 实际日上限字节，0不限 |
| `current.weekly_limit_bytes` | integer | 实际周上限字节，0不限 |
| `current.daily_used_bytes` | integer | UTC+8今日上传下载合计字节 |
| `current.weekly_used_bytes` | integer | UTC+8本周一零点起上传下载合计字节 |
| `current.shared` | boolean | 是否按本平台用户与企微身份共享计量；曾扩容后即使权益全部到期也继续共享 |
| `current.next_expires_at` | string | 最近一组有效权益到期时间RFC3339；没有有效权益时null |
| `current.next_multiplier` | integer | 最近一组权益到期后的倍率 |
| `current.next_daily_limit_bytes` | integer | 最近一组到期后的日上限，0不限 |
| `current.next_weekly_limit_bytes` | integer | 最近一组到期后的周上限，0不限 |
| `current.grants` | array | 当前用户本企微身份的所有扩容权益，含可续期的已到期记录；按到期时间及ID升序 |
| `current.grants[]` | object | 扩容权益 |
| `current.grants[].id` | string | 权益ID，用于续期 |
| `current.grants[].wxid` | string | 企微成员ID |
| `current.grants[].extra` | integer | 新增基础倍数；不是总倍率 |
| `current.grants[].expires_at` | string | 到期时间RFC3339 |
| `current.grants[].created_at` | string | 权益创建时间RFC3339 |
| `portion_days` | integer | 卡内完整份天：实例数×月数×30，旧天卡使用实例数×天数 |
| `options` | array | 全部完整兑换的整数方案，extra×days等于份天 |
| `options[]` | object | 可选组合 |
| `options[].extra` | integer | 新增基础倍数 |
| `options[].days` | integer | 有效天数 |
| `extra` | integer | 本次选定新增倍数 |
| `days` | integer | 本次选定天数 |
| `starts_at` | string | 预计生效/延长起点，RFC3339；实际以确认成功为准 |
| `expires_at` | string | 预计本笔到期时间，RFC3339 |
| `result_daily_bytes` | integer | 兑换后即时日上限，字节；0不限 |
| `result_weekly_bytes` | integer | 兑换后即时周上限，字节；0不限 |
| `preview_token` | string | 预览快照摘要，确认时原样传回；状态改变需重新预览 |

</details>

<details><summary>请求示例</summary>

```json
{
  "account_id": "acc_xxx",
  "code": "WL-QW-01M-XXXX-XXXX-XXXX",
  "days": 30,
  "extra": 1
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "current": {
    "account_id": "acc_xxx",
    "wxid": "1688855000000001",
    "base_daily_bytes": 1073741824,
    "base_weekly_bytes": 0,
    "multiplier": 1,
    "daily_limit_bytes": 1073741824,
    "weekly_limit_bytes": 0,
    "daily_used_bytes": 786432000,
    "weekly_used_bytes": 1572864000,
    "shared": false,
    "next_expires_at": null,
    "next_multiplier": 1,
    "next_daily_limit_bytes": 1073741824,
    "next_weekly_limit_bytes": 0,
    "grants": []
  },
  "portion_days": 30,
  "options": [
    {
      "extra": 1,
      "days": 30
    },
    {
      "extra": 2,
      "days": 15
    },
    {
      "extra": 3,
      "days": 10
    },
    {
      "extra": 5,
      "days": 6
    },
    {
      "extra": 6,
      "days": 5
    },
    {
      "extra": 10,
      "days": 3
    },
    {
      "extra": 15,
      "days": 2
    },
    {
      "extra": 30,
      "days": 1
    }
  ],
  "extra": 1,
  "days": 30,
  "starts_at": "2026-11-08T12:00:00+08:00",
  "expires_at": "2026-12-08T12:00:00+08:00",
  "result_daily_bytes": 2147483648,
  "result_weekly_bytes": 0,
  "preview_token": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
}
```

</details>

<a id="traffic-redeem"></a>

### 兑换流量扩容 · `traffic.redeem`

`POST /v1/traffic/boosts/redeem`

事务内消耗卡密并增加或续期扩容。重复request_key及完全相同参数返回原结果，不重复扣码。基础套餐须有效，企微身份须已确认，不支持锁定、拉黑或接口封禁实例。追加独立到期，续期从原到期或当前较晚时间延长；不清零已用流量，不增加带宽/并发/API次数。不接受过时预览。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | body | string | 是 | 自己的已确认企微身份的实例ID |
| `code` | body | string | 是 | 未使用卡密，所有原有卡型均可；不会同时增加实例额度 |
| `extra` | body | integer | 是 | 新增基础流量倍数，增加1倍代表合计2倍；续期时取目标权益档位 |
| `days` | body | integer | 是 | 天数，与增加倍数乘积必须等于卡内份天；预览可只填天数反推倍数，也可省略自动计算 |
| `target_id` | body | string | 否 | 不填为追加，填写当前企微已有扩容权益ID则续期 |
| `request_key` | body | string | 是 | 8至64字符，同一兑换重试必须复用；不同兑换必须更换 |
| `preview_token` | body | string | 是 | 原样传入预览返回值；extra和days也必须填写预览中的值 |

#### 响应参数

<details><summary>展开 data 响应字段（12 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `boost_id` | string | 扩容权益ID，可作为下次续期的target_id |
| `account_id` | string | 兑换时的实例ID |
| `wxid` | string | 权益绑定的企微成员十进制ID |
| `portion_days` | integer | 本次整张卡密折算的份天 |
| `rule_version` | integer | 换算规则版本，当前为1 |
| `mode` | string | 兑换方式；取值：add, extend |
| `starts_at` | string | 本笔起算时间RFC3339 |
| `expires_before` | string | 续期前到期时间RFC3339；追加时为null |
| `extra` | integer | 本笔新增基础倍数 |
| `days` | integer | 本笔兑换天数 |
| `expires_at` | string | 本次兑换完成后该权益到期时间RFC3339 |
| `created_at` | string | 本次兑换记录创建时间RFC3339 |

</details>

<details><summary>请求示例</summary>

```json
{
  "account_id": "acc_xxx",
  "code": "WL-QW-01M-XXXX-XXXX-XXXX",
  "days": 30,
  "extra": 1,
  "preview_token": "preview_token_example",
  "request_key": "b9dd2b8a-76c2-4d8d-a047-b610699eecf2"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "boost_id": "tfb_example",
  "account_id": "acc_xxx",
  "wxid": "1688855000000001",
  "portion_days": 30,
  "rule_version": 1,
  "mode": "add",
  "starts_at": "2026-11-08T12:00:00+08:00",
  "expires_before": null,
  "extra": 1,
  "days": 30,
  "expires_at": "2026-12-08T12:00:00+08:00",
  "created_at": "2026-11-08T12:00:00+08:00"
}
```

</details>
