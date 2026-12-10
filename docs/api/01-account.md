[接口目录](../API.md) · [首页](../../README.md)

<a id="group-0"></a>

## 实例

- [`account.list` · 实例列表](#account-list)
- [`account.create` · 创建实例](#account-create)
- [`account.get` · 实例详情](#account-get)
- [`account.qrcode` · 获取登录二维码](#account-qrcode)
- [`account.login_status` · 登录状态](#account-login_status)
- [`account.captcha` · 提交登录验证码](#account-captcha)
- [`account.reconnect` · 重新连接](#account-reconnect)
- [`account.unlock` · 恢复锁定实例](#account-unlock)
- [`account.history` · 历史展示设置](#account-history)
- [`account.logout` · 退出登录](#account-logout)
- [`account.delete` · 删除实例](#account-delete)
- [`account.removed` · 已删除实例列表](#account-removed)
- [`account.restore` · 恢复已删除实例](#account-restore)

<a id="account-list"></a>

### 实例列表 · `account.list`

`GET /v1/accounts`

列出你的全部实例及其状态。

#### 请求参数

无需业务参数。

#### 响应参数

<details><summary>展开 data 响应字段（86 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 当前用户的实例列表 |
| `items[]` | object | 实例 |
| `items[].account_id` | string | 平台实例 ID |
| `items[].name` | string | 实例名称 |
| `items[].platform` | string | 客户端类型，企微固定 wecom |
| `items[].status` | string | 实例状态；登录流程状态见登录状态接口；取值：created, waiting_scan, scanned, online, recovering, offline, suspended |
| `items[].call_usage` | object | 实例列表与详情的每日调用额度；UTC+8 自然日，封禁不影响消息推送及退出 |
| `items[].call_usage.account_id` | string | 实例 ID |
| `items[].call_usage.day` | string | 统计日期 YYYY-MM-DD |
| `items[].call_usage.calls` | integer | 今日调用次数 |
| `items[].call_usage.daily_limit` | integer | 实际每日上限，0 不限 |
| `items[].call_usage.limit_override` | integer | 实例独立上限；null 继承平台默认，0 豁免 |
| `items[].call_usage.enabled` | boolean | 是否启用自动超限封禁 |
| `items[].call_usage.banned` | boolean | 主动接口是否已封禁 |
| `items[].call_usage.warning` | boolean | 是否达到每日上限的 80% |
| `items[].call_usage.ban` | object | 持久化封禁报告；跨日不会自动解除 |
| `items[].call_usage.ban.id` | integer | 报告 ID |
| `items[].call_usage.ban.account_id` | string | 实例 ID |
| `items[].call_usage.ban.day` | string | 触发封禁的 UTC+8 日期 |
| `items[].call_usage.ban.calls` | integer | 触发时累计调用次数 |
| `items[].call_usage.ban.daily_limit` | integer | 触发时上限 |
| `items[].call_usage.ban.top_interfaces` | array | 触发时调用最多的五个接口 |
| `items[].call_usage.ban.top_interfaces[]` | object | 接口调用汇总 |
| `items[].call_usage.ban.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `items[].call_usage.ban.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `items[].call_usage.ban.top_interfaces[].calls` | integer | 调用次数 |
| `items[].call_usage.ban.created_at` | string | 封禁时间 RFC3339 |
| `items[].call_usage.ban.released_at` | string | 解封时间，未解封时省略 |
| `items[].call_usage.ban.released_by` | string | 解封管理员 ID |
| `items[].call_usage.ban.reset_calls` | boolean | 解封时是否重置了当天计数 |
| `items[].call_usage.top_interfaces` | array | 当日调用最多的接口，详情查询时提供 |
| `items[].call_usage.top_interfaces[]` | object | 接口调用汇总 |
| `items[].call_usage.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `items[].call_usage.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `items[].call_usage.top_interfaces[].calls` | integer | 调用次数 |
| `items[].call_usage.history` | array | 最近十次封禁报告，详情查询时提供 |
| `items[].call_usage.history[]` | object | 持久化封禁报告；跨日不会自动解除 |
| `items[].call_usage.history[].id` | integer | 报告 ID |
| `items[].call_usage.history[].account_id` | string | 实例 ID |
| `items[].call_usage.history[].day` | string | 触发封禁的 UTC+8 日期 |
| `items[].call_usage.history[].calls` | integer | 触发时累计调用次数 |
| `items[].call_usage.history[].daily_limit` | integer | 触发时上限 |
| `items[].call_usage.history[].top_interfaces` | array | 触发时调用最多的五个接口 |
| `items[].call_usage.history[].top_interfaces[]` | object | 接口调用汇总 |
| `items[].call_usage.history[].top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `items[].call_usage.history[].top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `items[].call_usage.history[].top_interfaces[].calls` | integer | 调用次数 |
| `items[].call_usage.history[].created_at` | string | 封禁时间 RFC3339 |
| `items[].call_usage.history[].released_at` | string | 解封时间，未解封时省略 |
| `items[].call_usage.history[].released_by` | string | 解封管理员 ID |
| `items[].call_usage.history[].reset_calls` | boolean | 解封时是否重置了当天计数 |
| `items[].blacklisted` | boolean | 是否被管理员按企微身份永久拉黑 |
| `items[].blacklist_reason` | string | 管理员填写的用户可见原因 |
| `items[].blacklist_logout_pending` | boolean | 拦截已生效，底层退出是否仍待重试 |
| `items[].requires_logout` | boolean | 是否需要先退出；锁定或其他不可用状态下按此值提供退出操作 |
| `items[].profile` | object | 登录后可用的账号资料 |
| `items[].profile.wxid` | string | 用户 ID，十进制字符串 |
| `items[].profile.nickname` | string | 昵称或姓名 |
| `items[].profile.alias` | string | 账号别名 |
| `items[].profile.avatar` | string | 头像地址 |
| `items[].profile.mobile` | string | 手机号，可能为空 |
| `items[].profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `items[].profile.corp_id` | string | 所属企业 ID |
| `items[].profile.department_id` | string | 所属部门 ID |
| `items[].profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `items[].profile.position` | string | 职位 |
| `items[].profile.region` | object | 账号地区 |
| `items[].profile.region.country` | string | 国家 |
| `items[].profile.region.province` | string | 省份 |
| `items[].profile.region.city` | string | 城市 |
| `items[].proxy` | string | 用户选择的线路标识；未设置时省略，不返回解析出的代理凭证 |
| `items[].webhook_url` | string | 回调地址，未设置时省略 |
| `items[].webhook_id` | string | 已绑定 Webhook 配置 ID |
| `items[].webhook_events` | array | 订阅的事件类型；空集合表示全部 |
| `items[].webhook_events[]` | string |  |
| `items[].keep_history` | boolean | 是否向用户保留历史展示 |
| `items[].online_since` | string | 本次登录开始时间，RFC3339；恢复成功不重置 |
| `items[].online_since_ts` | integer | 本次登录开始时间，Unix 秒 |
| `items[].reason` | string | 不可用原因说明；正常在线时可省略 |
| `items[].recovering` | object | 恢复进行中才出现 |
| `items[].recovering.mode` | string | 恢复方式 reopen（恢复连接）或 full（恢复会话） |
| `items[].recovering.deadline_at` | string | 恢复截止时间 RFC3339 |
| `items[].recovering.deadline_ts` | integer | 恢复截止时间 Unix 秒 |
| `items[].created_at` | string | 创建时间 RFC3339 |
| `items[].created_ts` | integer | 创建时间 Unix 秒 |
| `total` | integer | 实例总数 |

</details>

<details><summary>响应示例</summary>

```json
{
  "items": [
    {
      "account_id": "acc_example",
      "blacklist_logout_pending": false,
      "blacklist_reason": "",
      "blacklisted": false,
      "call_usage": {
        "account_id": "",
        "ban": {
          "account_id": "",
          "calls": 0,
          "created_at": "",
          "daily_limit": 0,
          "day": "",
          "id": 0,
          "released_at": "",
          "released_by": "",
          "reset_calls": false,
          "top_interfaces": []
        },
        "banned": false,
        "calls": 0,
        "daily_limit": 0,
        "day": "",
        "enabled": false,
        "history": [
          {}
        ],
        "limit_override": 0,
        "top_interfaces": [
          {}
        ],
        "warning": false
      },
      "created_at": "",
      "created_ts": 0,
      "keep_history": false,
      "name": "企微客服",
      "online_since": "",
      "online_since_ts": 0,
      "platform": "wecom",
      "profile": {
        "alias": "",
        "avatar": "",
        "corp_id": "",
        "department_id": "",
        "email": "",
        "mobile": "",
        "nickname": "企业成员",
        "position": "",
        "region": {
          "city": "",
          "country": "",
          "province": ""
        },
        "sex": 0,
        "wxid": "1688855000000001"
      },
      "proxy": "",
      "reason": "",
      "recovering": {
        "deadline_at": "",
        "deadline_ts": 0,
        "mode": ""
      },
      "requires_logout": false,
      "status": "created",
      "webhook_events": [],
      "webhook_id": "",
      "webhook_url": ""
    }
  ],
  "total": 0
}
```

</details>

<a id="account-create"></a>

### 创建实例 · `account.create`

`POST /v1/accounts`

创建一个实例。每个实例占用一个额度，删除实例后额度归还。实例创建后需要扫码登录才会上线。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `platform` | body | string | 否 | 企业微信客户端；取值：`wecom` 企业微信 |
| `name` | body | string | 否 | 备注名称，仅自己可见 |
| `proxy` | body | string | 是 | 代理网络支持地区代理、网络助手 ID 和自有 socks5/socks5h/http/https 地址，不能直连。地区代理使用 proxy 字段，例如 area:江苏；仅接受下列地区名称，不传内部数字代码。重新取码省略 proxy 表示沿用所选代理，地区线路会重新分配并检查可达性；没有可用线路时明确报错，不退回直连。<br><br>支持的地区参数值：`area:北京`、`area:天津`、`area:河北`、`area:山西`、`area:内蒙古`、`area:辽宁`、`area:吉林`、`area:黑龙江`、`area:上海`、`area:江苏`、`area:浙江`、`area:安徽`、`area:福建`、`area:江西`、`area:山东`、`area:河南`、`area:湖北`、`area:湖南`、`area:广东`、`area:广西`、`area:海南`、`area:重庆`、`area:四川`、`area:贵州`、`area:云南`、`area:西藏`、`area:陕西`、`area:甘肃`、`area:青海`、`area:宁夏`、`area:新疆`。<br><br>已有登录后30分钟取消代理的规则不变，仅影响当前登录连接；重新扫码时重新使用所选地区。 |
| `webhook_url` | body | string | 否 | 兼容旧调用的回调地址，与 webhook_id 二选一 |
| `webhook_id` | body | string | 否 | 已创建的 Webhook 配置 ID |
| `keep_history` | body | boolean | 否 | 是否在用户后台显示消息、事件和推送记录，默认 true。关闭后用户不可查询历史，重新开启仅显示本次开启后的记录；管理员仍可查询保留期内全部记录。实时推送、同步、撤回和转发不受影响 |

#### 响应参数

<details><summary>展开 data 响应字段（83 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `account_id` | string | 平台实例 ID |
| `name` | string | 实例名称 |
| `platform` | string | 客户端类型，企微固定 wecom |
| `status` | string | 实例状态；登录流程状态见登录状态接口；取值：created, waiting_scan, scanned, online, recovering, offline, suspended |
| `call_usage` | object | 实例列表与详情的每日调用额度；UTC+8 自然日，封禁不影响消息推送及退出 |
| `call_usage.account_id` | string | 实例 ID |
| `call_usage.day` | string | 统计日期 YYYY-MM-DD |
| `call_usage.calls` | integer | 今日调用次数 |
| `call_usage.daily_limit` | integer | 实际每日上限，0 不限 |
| `call_usage.limit_override` | integer | 实例独立上限；null 继承平台默认，0 豁免 |
| `call_usage.enabled` | boolean | 是否启用自动超限封禁 |
| `call_usage.banned` | boolean | 主动接口是否已封禁 |
| `call_usage.warning` | boolean | 是否达到每日上限的 80% |
| `call_usage.ban` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.ban.id` | integer | 报告 ID |
| `call_usage.ban.account_id` | string | 实例 ID |
| `call_usage.ban.day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.ban.calls` | integer | 触发时累计调用次数 |
| `call_usage.ban.daily_limit` | integer | 触发时上限 |
| `call_usage.ban.top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.ban.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.ban.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.ban.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.ban.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.ban.created_at` | string | 封禁时间 RFC3339 |
| `call_usage.ban.released_at` | string | 解封时间，未解封时省略 |
| `call_usage.ban.released_by` | string | 解封管理员 ID |
| `call_usage.ban.reset_calls` | boolean | 解封时是否重置了当天计数 |
| `call_usage.top_interfaces` | array | 当日调用最多的接口，详情查询时提供 |
| `call_usage.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history` | array | 最近十次封禁报告，详情查询时提供 |
| `call_usage.history[]` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.history[].id` | integer | 报告 ID |
| `call_usage.history[].account_id` | string | 实例 ID |
| `call_usage.history[].day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.history[].calls` | integer | 触发时累计调用次数 |
| `call_usage.history[].daily_limit` | integer | 触发时上限 |
| `call_usage.history[].top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.history[].top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.history[].top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.history[].top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.history[].top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history[].created_at` | string | 封禁时间 RFC3339 |
| `call_usage.history[].released_at` | string | 解封时间，未解封时省略 |
| `call_usage.history[].released_by` | string | 解封管理员 ID |
| `call_usage.history[].reset_calls` | boolean | 解封时是否重置了当天计数 |
| `blacklisted` | boolean | 是否被管理员按企微身份永久拉黑 |
| `blacklist_reason` | string | 管理员填写的用户可见原因 |
| `blacklist_logout_pending` | boolean | 拦截已生效，底层退出是否仍待重试 |
| `requires_logout` | boolean | 是否需要先退出；锁定或其他不可用状态下按此值提供退出操作 |
| `profile` | object | 登录后可用的账号资料 |
| `profile.wxid` | string | 用户 ID，十进制字符串 |
| `profile.nickname` | string | 昵称或姓名 |
| `profile.alias` | string | 账号别名 |
| `profile.avatar` | string | 头像地址 |
| `profile.mobile` | string | 手机号，可能为空 |
| `profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `profile.corp_id` | string | 所属企业 ID |
| `profile.department_id` | string | 所属部门 ID |
| `profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `profile.position` | string | 职位 |
| `profile.region` | object | 账号地区 |
| `profile.region.country` | string | 国家 |
| `profile.region.province` | string | 省份 |
| `profile.region.city` | string | 城市 |
| `proxy` | string | 用户选择的线路标识；未设置时省略，不返回解析出的代理凭证 |
| `webhook_url` | string | 回调地址，未设置时省略 |
| `webhook_id` | string | 已绑定 Webhook 配置 ID |
| `webhook_events` | array | 订阅的事件类型；空集合表示全部 |
| `webhook_events[]` | string |  |
| `keep_history` | boolean | 是否向用户保留历史展示 |
| `online_since` | string | 本次登录开始时间，RFC3339；恢复成功不重置 |
| `online_since_ts` | integer | 本次登录开始时间，Unix 秒 |
| `reason` | string | 不可用原因说明；正常在线时可省略 |
| `recovering` | object | 恢复进行中才出现 |
| `recovering.mode` | string | 恢复方式 reopen（恢复连接）或 full（恢复会话） |
| `recovering.deadline_at` | string | 恢复截止时间 RFC3339 |
| `recovering.deadline_ts` | integer | 恢复截止时间 Unix 秒 |
| `created_at` | string | 创建时间 RFC3339 |
| `created_ts` | integer | 创建时间 Unix 秒 |

</details>

<details><summary>请求示例</summary>

```json
{
  "name": "企微客服",
  "platform": "wecom",
  "proxy": "area:江苏"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "account_id": "acc_xxx",
  "status": "created"
}
```

</details>

<a id="account-get"></a>

### 实例详情 · `account.get`

`GET /v1/accounts/{account_id}`

查询一个实例的详情。实例不在线时，reason 字段说明原因：manual 表示主动退出，kicked 表示因其他设备登录而被挤下线，relogin_required 表示需要重新扫码登录，recover_timeout 表示自动恢复超时，expired 表示授权到期。status 为 recovering 时，recovering 字段给出恢复方式和放弃恢复的时间。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（83 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `account_id` | string | 平台实例 ID |
| `name` | string | 实例名称 |
| `platform` | string | 客户端类型，企微固定 wecom |
| `status` | string | 实例状态；登录流程状态见登录状态接口；取值：created, waiting_scan, scanned, online, recovering, offline, suspended |
| `call_usage` | object | 实例列表与详情的每日调用额度；UTC+8 自然日，封禁不影响消息推送及退出 |
| `call_usage.account_id` | string | 实例 ID |
| `call_usage.day` | string | 统计日期 YYYY-MM-DD |
| `call_usage.calls` | integer | 今日调用次数 |
| `call_usage.daily_limit` | integer | 实际每日上限，0 不限 |
| `call_usage.limit_override` | integer | 实例独立上限；null 继承平台默认，0 豁免 |
| `call_usage.enabled` | boolean | 是否启用自动超限封禁 |
| `call_usage.banned` | boolean | 主动接口是否已封禁 |
| `call_usage.warning` | boolean | 是否达到每日上限的 80% |
| `call_usage.ban` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.ban.id` | integer | 报告 ID |
| `call_usage.ban.account_id` | string | 实例 ID |
| `call_usage.ban.day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.ban.calls` | integer | 触发时累计调用次数 |
| `call_usage.ban.daily_limit` | integer | 触发时上限 |
| `call_usage.ban.top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.ban.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.ban.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.ban.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.ban.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.ban.created_at` | string | 封禁时间 RFC3339 |
| `call_usage.ban.released_at` | string | 解封时间，未解封时省略 |
| `call_usage.ban.released_by` | string | 解封管理员 ID |
| `call_usage.ban.reset_calls` | boolean | 解封时是否重置了当天计数 |
| `call_usage.top_interfaces` | array | 当日调用最多的接口，详情查询时提供 |
| `call_usage.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history` | array | 最近十次封禁报告，详情查询时提供 |
| `call_usage.history[]` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.history[].id` | integer | 报告 ID |
| `call_usage.history[].account_id` | string | 实例 ID |
| `call_usage.history[].day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.history[].calls` | integer | 触发时累计调用次数 |
| `call_usage.history[].daily_limit` | integer | 触发时上限 |
| `call_usage.history[].top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.history[].top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.history[].top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.history[].top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.history[].top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history[].created_at` | string | 封禁时间 RFC3339 |
| `call_usage.history[].released_at` | string | 解封时间，未解封时省略 |
| `call_usage.history[].released_by` | string | 解封管理员 ID |
| `call_usage.history[].reset_calls` | boolean | 解封时是否重置了当天计数 |
| `blacklisted` | boolean | 是否被管理员按企微身份永久拉黑 |
| `blacklist_reason` | string | 管理员填写的用户可见原因 |
| `blacklist_logout_pending` | boolean | 拦截已生效，底层退出是否仍待重试 |
| `requires_logout` | boolean | 是否需要先退出；锁定或其他不可用状态下按此值提供退出操作 |
| `profile` | object | 登录后可用的账号资料 |
| `profile.wxid` | string | 用户 ID，十进制字符串 |
| `profile.nickname` | string | 昵称或姓名 |
| `profile.alias` | string | 账号别名 |
| `profile.avatar` | string | 头像地址 |
| `profile.mobile` | string | 手机号，可能为空 |
| `profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `profile.corp_id` | string | 所属企业 ID |
| `profile.department_id` | string | 所属部门 ID |
| `profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `profile.position` | string | 职位 |
| `profile.region` | object | 账号地区 |
| `profile.region.country` | string | 国家 |
| `profile.region.province` | string | 省份 |
| `profile.region.city` | string | 城市 |
| `proxy` | string | 用户选择的线路标识；未设置时省略，不返回解析出的代理凭证 |
| `webhook_url` | string | 回调地址，未设置时省略 |
| `webhook_id` | string | 已绑定 Webhook 配置 ID |
| `webhook_events` | array | 订阅的事件类型；空集合表示全部 |
| `webhook_events[]` | string |  |
| `keep_history` | boolean | 是否向用户保留历史展示 |
| `online_since` | string | 本次登录开始时间，RFC3339；恢复成功不重置 |
| `online_since_ts` | integer | 本次登录开始时间，Unix 秒 |
| `reason` | string | 不可用原因说明；正常在线时可省略 |
| `recovering` | object | 恢复进行中才出现 |
| `recovering.mode` | string | 恢复方式 reopen（恢复连接）或 full（恢复会话） |
| `recovering.deadline_at` | string | 恢复截止时间 RFC3339 |
| `recovering.deadline_ts` | integer | 恢复截止时间 Unix 秒 |
| `created_at` | string | 创建时间 RFC3339 |
| `created_ts` | integer | 创建时间 Unix 秒 |

</details>

<details><summary>响应示例</summary>

```json
{
  "account_id": "acc_xxx",
  "reason": "连接中断，正在重新建立",
  "recovering": {
    "deadline_at": "2026-08-31T19:22:13+08:00",
    "mode": "reopen"
  },
  "status": "recovering"
}
```

</details>

<a id="account-qrcode"></a>

### 获取登录二维码 · `account.qrcode`

`POST /v1/accounts/{account_id}/login/qrcode`

使用当前选择的代理获取企微登录二维码。

### 调用说明

- 先校验代理可达性，再取码；底层明确提示消息连接未激活时，后台沿用本次所选代理恢复连接，确认消息连接就绪并同步运行中代理后再次取码。
- 登录成功满 30 分钟后取消运行中代理，保留本地选择供下次扫码；后台另按每 30 分钟巡检已在线满 30 分钟实例的实际设备代理，发现残留时再次取消。


### 返回说明

- 省略 proxy 沿用实例选择，重新扫码仍需有效代理。


### 限制与异常

- 恢复失败不会继续取码，也不会自动切为直连；超时或结果不明确时不重复申请二维码。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `webhook_id` | body | string | 否 | 选择已有配置，省略保留原绑定，空字符串表示不使用 |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `proxy` | body | string | 否 | 代理网络支持地区代理、网络助手 ID 和自有 socks5/socks5h/http/https 地址，不能直连。地区代理使用 proxy 字段，例如 area:江苏；仅接受下列地区名称，不传内部数字代码。重新取码省略 proxy 表示沿用所选代理，地区线路会重新分配并检查可达性；没有可用线路时明确报错，不退回直连。<br><br>支持的地区参数值：`area:北京`、`area:天津`、`area:河北`、`area:山西`、`area:内蒙古`、`area:辽宁`、`area:吉林`、`area:黑龙江`、`area:上海`、`area:江苏`、`area:浙江`、`area:安徽`、`area:福建`、`area:江西`、`area:山东`、`area:河南`、`area:湖北`、`area:湖南`、`area:广东`、`area:广西`、`area:海南`、`area:重庆`、`area:四川`、`area:贵州`、`area:云南`、`area:西藏`、`area:陕西`、`area:甘肃`、`area:青海`、`area:宁夏`、`area:新疆`。<br><br>已有登录后30分钟取消代理的规则不变，仅影响当前登录连接；重新扫码时重新使用所选地区。 |

#### 响应参数

<details><summary>展开 data 响应字段（2 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `qrcode` | string | 二维码图片 Data URL，可直接用于 img.src |
| `expires_in` | integer | 二维码剩余有效秒数 |

</details>

<details><summary>请求示例</summary>

```json
{
  "proxy": "area:江苏"
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "expires_in": 86,
  "qrcode": "data:image/png;base64,..."
}
```

</details>

<a id="account-login_status"></a>

### 登录状态 · `account.login_status`

`GET /v1/accounts/{account_id}/login/status`

查询企微扫码登录进度，持续轮询并按 status 与 notice 更新界面。waiting 等待扫码，scanned 已扫码待确认，verify 等待验证码或安全验证；notice 提示六位验证码时调用提交登录验证码接口。confirming 表示验证码已提交或会话正在确认，继续等待，不要当作登录完成。online 表示会话已登录；expired、cancelled、offline 时停止本轮轮询并展示 notice。二维码或安全验证的剩余有效期以 expires_in 为准，提交验证码不会延长有效期。当前企微客户端为 iPad。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（20 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `status` | string | 登录流程状态，与实例详情 status 的枚举不同；取值：waiting, scanned, verify, confirming, online, expired, cancelled, offline |
| `notice` | string | 当前步骤的提示或失败说明，可省略 |
| `expires_in` | integer | 剩余有效秒数，可省略 |
| `nickname` | string | 扫码账号昵称，可省略 |
| `avatar` | string | 扫码账号头像，可省略 |
| `profile` | object | 登录成功后提供 |
| `profile.wxid` | string | 用户 ID，十进制字符串 |
| `profile.nickname` | string | 昵称或姓名 |
| `profile.alias` | string | 账号别名 |
| `profile.avatar` | string | 头像地址 |
| `profile.mobile` | string | 手机号，可能为空 |
| `profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `profile.corp_id` | string | 所属企业 ID |
| `profile.department_id` | string | 所属部门 ID |
| `profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `profile.position` | string | 职位 |
| `profile.region` | object | 账号地区 |
| `profile.region.country` | string | 国家 |
| `profile.region.province` | string | 省份 |
| `profile.region.city` | string | 城市 |

</details>

<details><summary>响应示例</summary>

```json
{
  "avatar": "",
  "expires_in": 0,
  "nickname": "",
  "notice": "",
  "profile": {
    "alias": "",
    "avatar": "",
    "corp_id": "",
    "department_id": "",
    "email": "",
    "mobile": "",
    "nickname": "企业成员",
    "position": "",
    "region": {
      "city": "",
      "country": "",
      "province": ""
    },
    "sex": 0,
    "wxid": "1688855000000001"
  },
  "status": "waiting"
}
```

</details>

<a id="account-captcha"></a>

### 提交登录验证码 · `account.captcha`

`POST /v1/accounts/{account_id}/login/captcha`

扫码登录状态为 verify 且 notice 提示六位验证码时调用。请求只需 fields.code，必须是六位数字字符串，前导零不能省略；不填写二维码凭据或代理，后台沿用当前扫码会话。提交成功不等于登录完成，响应可能为 confirming；继续 GET /accounts/{account_id}/login/status，直到 online、expired、cancelled 或 offline，并查看 notice。没有进行中的扫码登录或会话已结束时不能提交；同一扫码会话已接受的验证码不会重复提交底层。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `fields` | body | object | 是 | 验证码对象，只填写 code |

#### 响应参数

<details><summary>展开 data 响应字段（20 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `status` | string | 登录流程状态，与实例详情 status 的枚举不同；取值：waiting, scanned, verify, confirming, online, expired, cancelled, offline |
| `notice` | string | 当前步骤的提示或失败说明，可省略 |
| `expires_in` | integer | 剩余有效秒数，可省略 |
| `nickname` | string | 扫码账号昵称，可省略 |
| `avatar` | string | 扫码账号头像，可省略 |
| `profile` | object | 登录成功后提供 |
| `profile.wxid` | string | 用户 ID，十进制字符串 |
| `profile.nickname` | string | 昵称或姓名 |
| `profile.alias` | string | 账号别名 |
| `profile.avatar` | string | 头像地址 |
| `profile.mobile` | string | 手机号，可能为空 |
| `profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `profile.corp_id` | string | 所属企业 ID |
| `profile.department_id` | string | 所属部门 ID |
| `profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `profile.position` | string | 职位 |
| `profile.region` | object | 账号地区 |
| `profile.region.country` | string | 国家 |
| `profile.region.province` | string | 省份 |
| `profile.region.city` | string | 城市 |

</details>

<details><summary>请求示例</summary>

```json
{
  "fields": {
    "code": "012345"
  }
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "notice": "验证已提交，正在等待企业微信登录会话就绪",
  "status": "confirming"
}
```

</details>

<a id="account-reconnect"></a>

### 重新连接 · `account.reconnect`

`POST /v1/accounts/{account_id}/reconnect`

尝试恢复当前企微登录会话，通常无需重新扫码。

### 调用说明

- 激活后核对企微身份并登记回调，这些步骤完成后才标记在线。
- 恢复成功保留原登录时间和本地扫码代理选择，不重新开始 30 分钟代理清理窗口，也不把已过清理时间当作清理成功。
- 原登录代理定时清理和每 30 分钟的在线设备代理巡检独立执行。


### 返回说明

- 自动恢复、手动重连及底层重启后的会话恢复均不向 restoreLong 传 proxy 字段，也不在恢复流程中设置代理、查询网络助手或刷新本地登录线路；仅扫码重新登录时使用所选代理。


### 限制与异常

- 可恢复的网络异常由后台每 30 秒检查重试，累计最多 10 分钟；登录失效、被踢等业务错误停止恢复并展示原因。
- 锁定或未登录过的实例不能通过此接口绕过授权或扫码要求。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `status` | string | 恢复请求成功后的状态 |

</details>

<details><summary>响应示例</summary>

```json
{
  "status": "online"
}
```

</details>

<a id="account-unlock"></a>

### 恢复锁定实例 · `account.unlock`

`POST /v1/accounts/{account_id}/unlock`

释放额度或续费后，选择恢复已锁定的企业微信。仍持有会话的实例会尝试恢复连接；已退出的实例需要扫码登录。 额度不足时，新增锁定优先选择离线实例，再选择未登录实例，最后选择其他状态；同一优先级按实例创建时间从旧到新选择，尽量保留在线的新实例。已锁定的对象保持稳定，续费或释放名额后不会自动换绑，须由用户选择需要恢复的实例。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（83 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `account_id` | string | 平台实例 ID |
| `name` | string | 实例名称 |
| `platform` | string | 客户端类型，企微固定 wecom |
| `status` | string | 实例状态；登录流程状态见登录状态接口；取值：created, waiting_scan, scanned, online, recovering, offline, suspended |
| `call_usage` | object | 实例列表与详情的每日调用额度；UTC+8 自然日，封禁不影响消息推送及退出 |
| `call_usage.account_id` | string | 实例 ID |
| `call_usage.day` | string | 统计日期 YYYY-MM-DD |
| `call_usage.calls` | integer | 今日调用次数 |
| `call_usage.daily_limit` | integer | 实际每日上限，0 不限 |
| `call_usage.limit_override` | integer | 实例独立上限；null 继承平台默认，0 豁免 |
| `call_usage.enabled` | boolean | 是否启用自动超限封禁 |
| `call_usage.banned` | boolean | 主动接口是否已封禁 |
| `call_usage.warning` | boolean | 是否达到每日上限的 80% |
| `call_usage.ban` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.ban.id` | integer | 报告 ID |
| `call_usage.ban.account_id` | string | 实例 ID |
| `call_usage.ban.day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.ban.calls` | integer | 触发时累计调用次数 |
| `call_usage.ban.daily_limit` | integer | 触发时上限 |
| `call_usage.ban.top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.ban.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.ban.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.ban.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.ban.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.ban.created_at` | string | 封禁时间 RFC3339 |
| `call_usage.ban.released_at` | string | 解封时间，未解封时省略 |
| `call_usage.ban.released_by` | string | 解封管理员 ID |
| `call_usage.ban.reset_calls` | boolean | 解封时是否重置了当天计数 |
| `call_usage.top_interfaces` | array | 当日调用最多的接口，详情查询时提供 |
| `call_usage.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history` | array | 最近十次封禁报告，详情查询时提供 |
| `call_usage.history[]` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.history[].id` | integer | 报告 ID |
| `call_usage.history[].account_id` | string | 实例 ID |
| `call_usage.history[].day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.history[].calls` | integer | 触发时累计调用次数 |
| `call_usage.history[].daily_limit` | integer | 触发时上限 |
| `call_usage.history[].top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.history[].top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.history[].top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.history[].top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.history[].top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history[].created_at` | string | 封禁时间 RFC3339 |
| `call_usage.history[].released_at` | string | 解封时间，未解封时省略 |
| `call_usage.history[].released_by` | string | 解封管理员 ID |
| `call_usage.history[].reset_calls` | boolean | 解封时是否重置了当天计数 |
| `blacklisted` | boolean | 是否被管理员按企微身份永久拉黑 |
| `blacklist_reason` | string | 管理员填写的用户可见原因 |
| `blacklist_logout_pending` | boolean | 拦截已生效，底层退出是否仍待重试 |
| `requires_logout` | boolean | 是否需要先退出；锁定或其他不可用状态下按此值提供退出操作 |
| `profile` | object | 登录后可用的账号资料 |
| `profile.wxid` | string | 用户 ID，十进制字符串 |
| `profile.nickname` | string | 昵称或姓名 |
| `profile.alias` | string | 账号别名 |
| `profile.avatar` | string | 头像地址 |
| `profile.mobile` | string | 手机号，可能为空 |
| `profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `profile.corp_id` | string | 所属企业 ID |
| `profile.department_id` | string | 所属部门 ID |
| `profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `profile.position` | string | 职位 |
| `profile.region` | object | 账号地区 |
| `profile.region.country` | string | 国家 |
| `profile.region.province` | string | 省份 |
| `profile.region.city` | string | 城市 |
| `proxy` | string | 用户选择的线路标识；未设置时省略，不返回解析出的代理凭证 |
| `webhook_url` | string | 回调地址，未设置时省略 |
| `webhook_id` | string | 已绑定 Webhook 配置 ID |
| `webhook_events` | array | 订阅的事件类型；空集合表示全部 |
| `webhook_events[]` | string |  |
| `keep_history` | boolean | 是否向用户保留历史展示 |
| `online_since` | string | 本次登录开始时间，RFC3339；恢复成功不重置 |
| `online_since_ts` | integer | 本次登录开始时间，Unix 秒 |
| `reason` | string | 不可用原因说明；正常在线时可省略 |
| `recovering` | object | 恢复进行中才出现 |
| `recovering.mode` | string | 恢复方式 reopen（恢复连接）或 full（恢复会话） |
| `recovering.deadline_at` | string | 恢复截止时间 RFC3339 |
| `recovering.deadline_ts` | integer | 恢复截止时间 Unix 秒 |
| `created_at` | string | 创建时间 RFC3339 |
| `created_ts` | integer | 创建时间 Unix 秒 |

</details>

<details><summary>响应示例</summary>

```json
{
  "account_id": "acc_example",
  "blacklist_logout_pending": false,
  "blacklist_reason": "",
  "blacklisted": false,
  "call_usage": {
    "account_id": "",
    "ban": {
      "account_id": "",
      "calls": 0,
      "created_at": "",
      "daily_limit": 0,
      "day": "",
      "id": 0,
      "released_at": "",
      "released_by": "",
      "reset_calls": false,
      "top_interfaces": [
        {
          "calls": 0,
          "endpoint": "",
          "name": ""
        }
      ]
    },
    "banned": false,
    "calls": 0,
    "daily_limit": 0,
    "day": "",
    "enabled": false,
    "history": [
      {
        "account_id": "",
        "calls": 0,
        "created_at": "",
        "daily_limit": 0,
        "day": "",
        "id": 0,
        "released_at": "",
        "released_by": "",
        "reset_calls": false,
        "top_interfaces": [
          {}
        ]
      }
    ],
    "limit_override": 0,
    "top_interfaces": [
      {
        "calls": 0,
        "endpoint": "",
        "name": ""
      }
    ],
    "warning": false
  },
  "created_at": "",
  "created_ts": 0,
  "keep_history": false,
  "name": "企微客服",
  "online_since": "",
  "online_since_ts": 0,
  "platform": "wecom",
  "profile": {
    "alias": "",
    "avatar": "",
    "corp_id": "",
    "department_id": "",
    "email": "",
    "mobile": "",
    "nickname": "企业成员",
    "position": "",
    "region": {
      "city": "",
      "country": "",
      "province": ""
    },
    "sex": 0,
    "wxid": "1688855000000001"
  },
  "proxy": "",
  "reason": "",
  "recovering": {
    "deadline_at": "",
    "deadline_ts": 0,
    "mode": ""
  },
  "requires_logout": false,
  "status": "created",
  "webhook_events": [],
  "webhook_id": "",
  "webhook_url": ""
}
```

</details>

<a id="account-history"></a>

### 历史展示设置 · `account.history`

`PUT /v1/accounts/{account_id}/history`

设置用户后台历史记录的显示开关。关闭后隐藏历史；重新开启只显示本次开启之后的记录。管理员仍可查询保留期内的全部记录，实时消息能力不受影响。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `keep` | body | boolean | 是 | true 显示历史，false 隐藏历史 |

#### 响应参数

<details><summary>展开 data 响应字段（83 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `account_id` | string | 平台实例 ID |
| `name` | string | 实例名称 |
| `platform` | string | 客户端类型，企微固定 wecom |
| `status` | string | 实例状态；登录流程状态见登录状态接口；取值：created, waiting_scan, scanned, online, recovering, offline, suspended |
| `call_usage` | object | 实例列表与详情的每日调用额度；UTC+8 自然日，封禁不影响消息推送及退出 |
| `call_usage.account_id` | string | 实例 ID |
| `call_usage.day` | string | 统计日期 YYYY-MM-DD |
| `call_usage.calls` | integer | 今日调用次数 |
| `call_usage.daily_limit` | integer | 实际每日上限，0 不限 |
| `call_usage.limit_override` | integer | 实例独立上限；null 继承平台默认，0 豁免 |
| `call_usage.enabled` | boolean | 是否启用自动超限封禁 |
| `call_usage.banned` | boolean | 主动接口是否已封禁 |
| `call_usage.warning` | boolean | 是否达到每日上限的 80% |
| `call_usage.ban` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.ban.id` | integer | 报告 ID |
| `call_usage.ban.account_id` | string | 实例 ID |
| `call_usage.ban.day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.ban.calls` | integer | 触发时累计调用次数 |
| `call_usage.ban.daily_limit` | integer | 触发时上限 |
| `call_usage.ban.top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.ban.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.ban.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.ban.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.ban.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.ban.created_at` | string | 封禁时间 RFC3339 |
| `call_usage.ban.released_at` | string | 解封时间，未解封时省略 |
| `call_usage.ban.released_by` | string | 解封管理员 ID |
| `call_usage.ban.reset_calls` | boolean | 解封时是否重置了当天计数 |
| `call_usage.top_interfaces` | array | 当日调用最多的接口，详情查询时提供 |
| `call_usage.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history` | array | 最近十次封禁报告，详情查询时提供 |
| `call_usage.history[]` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.history[].id` | integer | 报告 ID |
| `call_usage.history[].account_id` | string | 实例 ID |
| `call_usage.history[].day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.history[].calls` | integer | 触发时累计调用次数 |
| `call_usage.history[].daily_limit` | integer | 触发时上限 |
| `call_usage.history[].top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.history[].top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.history[].top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.history[].top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.history[].top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history[].created_at` | string | 封禁时间 RFC3339 |
| `call_usage.history[].released_at` | string | 解封时间，未解封时省略 |
| `call_usage.history[].released_by` | string | 解封管理员 ID |
| `call_usage.history[].reset_calls` | boolean | 解封时是否重置了当天计数 |
| `blacklisted` | boolean | 是否被管理员按企微身份永久拉黑 |
| `blacklist_reason` | string | 管理员填写的用户可见原因 |
| `blacklist_logout_pending` | boolean | 拦截已生效，底层退出是否仍待重试 |
| `requires_logout` | boolean | 是否需要先退出；锁定或其他不可用状态下按此值提供退出操作 |
| `profile` | object | 登录后可用的账号资料 |
| `profile.wxid` | string | 用户 ID，十进制字符串 |
| `profile.nickname` | string | 昵称或姓名 |
| `profile.alias` | string | 账号别名 |
| `profile.avatar` | string | 头像地址 |
| `profile.mobile` | string | 手机号，可能为空 |
| `profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `profile.corp_id` | string | 所属企业 ID |
| `profile.department_id` | string | 所属部门 ID |
| `profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `profile.position` | string | 职位 |
| `profile.region` | object | 账号地区 |
| `profile.region.country` | string | 国家 |
| `profile.region.province` | string | 省份 |
| `profile.region.city` | string | 城市 |
| `proxy` | string | 用户选择的线路标识；未设置时省略，不返回解析出的代理凭证 |
| `webhook_url` | string | 回调地址，未设置时省略 |
| `webhook_id` | string | 已绑定 Webhook 配置 ID |
| `webhook_events` | array | 订阅的事件类型；空集合表示全部 |
| `webhook_events[]` | string |  |
| `keep_history` | boolean | 是否向用户保留历史展示 |
| `online_since` | string | 本次登录开始时间，RFC3339；恢复成功不重置 |
| `online_since_ts` | integer | 本次登录开始时间，Unix 秒 |
| `reason` | string | 不可用原因说明；正常在线时可省略 |
| `recovering` | object | 恢复进行中才出现 |
| `recovering.mode` | string | 恢复方式 reopen（恢复连接）或 full（恢复会话） |
| `recovering.deadline_at` | string | 恢复截止时间 RFC3339 |
| `recovering.deadline_ts` | integer | 恢复截止时间 Unix 秒 |
| `created_at` | string | 创建时间 RFC3339 |
| `created_ts` | integer | 创建时间 Unix 秒 |

</details>

<details><summary>请求示例</summary>

```json
{
  "keep": false
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "account_id": "acc_xxx",
  "keep_history": false
}
```

</details>

<a id="account-logout"></a>

### 退出登录 · `account.logout`

`POST /v1/accounts/{account_id}/logout`

让实例下线。实例和额度都会保留，之后可以重新扫码上线。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（2 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `status` | string | 退出后的实例状态 |
| `requires_logout` | boolean | 退出后是否仍需继续退出/清理 |

</details>

<details><summary>响应示例</summary>

```json
{
  "requires_logout": false,
  "status": ""
}
```

</details>

<a id="account-delete"></a>

### 删除实例 · `account.delete`

`DELETE /v1/accounts/{account_id}`

删除实例并归还额度。历史消息不会立即清除。在线的实例不能直接删除，请先调用「退出登录」。如果直接删除，企业微信端的登录会话会继续保持，而平台已经无法再关闭它。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（1 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `deleted` | boolean | 是否已删除实例 |

</details>

<details><summary>响应示例</summary>

```json
{
  "deleted": false
}
```

</details>

<a id="account-removed"></a>

### 已删除实例列表 · `account.removed`

`GET /v1/accounts-removed`

列出当前账号最近删除的最多20个实例，按删除时间倒序。不包含其他用户的实例；signed_in表示曾登录过企业微信，不表示目前在线。

#### 请求参数

无需业务参数。

#### 响应参数

<details><summary>展开 data 响应字段（11 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `items` | array | 本人最近删除的最多20个实例，按删除时间倒序 |
| `items[]` | object | 已删除实例 |
| `items[].account_id` | string | 实例ID，用于恢复 |
| `items[].name` | string | 实例备注名称 |
| `items[].platform` | string | 企微固定wecom |
| `items[].wxid` | string | 曾登录的成员ID，可省略 |
| `items[].nickname` | string | 曾登录的昵称，可省略 |
| `items[].avatar` | string | 头像，可省略 |
| `items[].signed_in` | boolean | 是否曾登录，不代表当前在线 |
| `items[].deleted_at` | string | 删除时间RFC3339 |
| `items[].deleted_ts` | integer | 删除时间Unix秒 |

</details>

<details><summary>响应示例</summary>

```json
{
  "items": [
    {
      "account_id": "",
      "avatar": "",
      "deleted_at": "",
      "deleted_ts": 0,
      "name": "",
      "nickname": "",
      "platform": "",
      "signed_in": false,
      "wxid": ""
    }
  ]
}
```

</details>

<a id="account-restore"></a>

### 恢复已删除实例 · `account.restore`

`POST /v1/accounts/{account_id}/restore`

从回收站恢复本人实例，保留实例ID和已有配置，重新占用一个额度，额度不足时拒绝。恢复后状态为offline，需要重新扫码；不是恢复锁定实例的unlock，也不自动恢复已清理的消息或附件。未删除实例重复调用返回状态冲突。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 先通过已删除实例列表取得本人的实例ID；在线联调时手动填写 |

#### 响应参数

<details><summary>展开 data 响应字段（83 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `account_id` | string | 平台实例 ID |
| `name` | string | 实例名称 |
| `platform` | string | 客户端类型，企微固定 wecom |
| `status` | string | 实例状态；登录流程状态见登录状态接口；取值：created, waiting_scan, scanned, online, recovering, offline, suspended |
| `call_usage` | object | 实例列表与详情的每日调用额度；UTC+8 自然日，封禁不影响消息推送及退出 |
| `call_usage.account_id` | string | 实例 ID |
| `call_usage.day` | string | 统计日期 YYYY-MM-DD |
| `call_usage.calls` | integer | 今日调用次数 |
| `call_usage.daily_limit` | integer | 实际每日上限，0 不限 |
| `call_usage.limit_override` | integer | 实例独立上限；null 继承平台默认，0 豁免 |
| `call_usage.enabled` | boolean | 是否启用自动超限封禁 |
| `call_usage.banned` | boolean | 主动接口是否已封禁 |
| `call_usage.warning` | boolean | 是否达到每日上限的 80% |
| `call_usage.ban` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.ban.id` | integer | 报告 ID |
| `call_usage.ban.account_id` | string | 实例 ID |
| `call_usage.ban.day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.ban.calls` | integer | 触发时累计调用次数 |
| `call_usage.ban.daily_limit` | integer | 触发时上限 |
| `call_usage.ban.top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.ban.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.ban.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.ban.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.ban.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.ban.created_at` | string | 封禁时间 RFC3339 |
| `call_usage.ban.released_at` | string | 解封时间，未解封时省略 |
| `call_usage.ban.released_by` | string | 解封管理员 ID |
| `call_usage.ban.reset_calls` | boolean | 解封时是否重置了当天计数 |
| `call_usage.top_interfaces` | array | 当日调用最多的接口，详情查询时提供 |
| `call_usage.top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history` | array | 最近十次封禁报告，详情查询时提供 |
| `call_usage.history[]` | object | 持久化封禁报告；跨日不会自动解除 |
| `call_usage.history[].id` | integer | 报告 ID |
| `call_usage.history[].account_id` | string | 实例 ID |
| `call_usage.history[].day` | string | 触发封禁的 UTC+8 日期 |
| `call_usage.history[].calls` | integer | 触发时累计调用次数 |
| `call_usage.history[].daily_limit` | integer | 触发时上限 |
| `call_usage.history[].top_interfaces` | array | 触发时调用最多的五个接口 |
| `call_usage.history[].top_interfaces[]` | object | 接口调用汇总 |
| `call_usage.history[].top_interfaces[].endpoint` | string | 归一化的方法和接口路径 |
| `call_usage.history[].top_interfaces[].name` | string | 接口名称，详情查询时提供 |
| `call_usage.history[].top_interfaces[].calls` | integer | 调用次数 |
| `call_usage.history[].created_at` | string | 封禁时间 RFC3339 |
| `call_usage.history[].released_at` | string | 解封时间，未解封时省略 |
| `call_usage.history[].released_by` | string | 解封管理员 ID |
| `call_usage.history[].reset_calls` | boolean | 解封时是否重置了当天计数 |
| `blacklisted` | boolean | 是否被管理员按企微身份永久拉黑 |
| `blacklist_reason` | string | 管理员填写的用户可见原因 |
| `blacklist_logout_pending` | boolean | 拦截已生效，底层退出是否仍待重试 |
| `requires_logout` | boolean | 是否需要先退出；锁定或其他不可用状态下按此值提供退出操作 |
| `profile` | object | 登录后可用的账号资料 |
| `profile.wxid` | string | 用户 ID，十进制字符串 |
| `profile.nickname` | string | 昵称或姓名 |
| `profile.alias` | string | 账号别名 |
| `profile.avatar` | string | 头像地址 |
| `profile.mobile` | string | 手机号，可能为空 |
| `profile.sex` | integer | 性别：0 未设置、1 男、2 女 |
| `profile.corp_id` | string | 所属企业 ID |
| `profile.department_id` | string | 所属部门 ID |
| `profile.email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `profile.position` | string | 职位 |
| `profile.region` | object | 账号地区 |
| `profile.region.country` | string | 国家 |
| `profile.region.province` | string | 省份 |
| `profile.region.city` | string | 城市 |
| `proxy` | string | 用户选择的线路标识；未设置时省略，不返回解析出的代理凭证 |
| `webhook_url` | string | 回调地址，未设置时省略 |
| `webhook_id` | string | 已绑定 Webhook 配置 ID |
| `webhook_events` | array | 订阅的事件类型；空集合表示全部 |
| `webhook_events[]` | string |  |
| `keep_history` | boolean | 是否向用户保留历史展示 |
| `online_since` | string | 本次登录开始时间，RFC3339；恢复成功不重置 |
| `online_since_ts` | integer | 本次登录开始时间，Unix 秒 |
| `reason` | string | 不可用原因说明；正常在线时可省略 |
| `recovering` | object | 恢复进行中才出现 |
| `recovering.mode` | string | 恢复方式 reopen（恢复连接）或 full（恢复会话） |
| `recovering.deadline_at` | string | 恢复截止时间 RFC3339 |
| `recovering.deadline_ts` | integer | 恢复截止时间 Unix 秒 |
| `created_at` | string | 创建时间 RFC3339 |
| `created_ts` | integer | 创建时间 Unix 秒 |

</details>

<details><summary>响应示例</summary>

```json
{
  "account_id": "acc_example",
  "blacklist_logout_pending": false,
  "blacklist_reason": "",
  "blacklisted": false,
  "call_usage": {
    "account_id": "",
    "ban": {
      "account_id": "",
      "calls": 0,
      "created_at": "",
      "daily_limit": 0,
      "day": "",
      "id": 0,
      "released_at": "",
      "released_by": "",
      "reset_calls": false,
      "top_interfaces": [
        {
          "calls": 0,
          "endpoint": "",
          "name": ""
        }
      ]
    },
    "banned": false,
    "calls": 0,
    "daily_limit": 0,
    "day": "",
    "enabled": false,
    "history": [
      {
        "account_id": "",
        "calls": 0,
        "created_at": "",
        "daily_limit": 0,
        "day": "",
        "id": 0,
        "released_at": "",
        "released_by": "",
        "reset_calls": false,
        "top_interfaces": [
          {}
        ]
      }
    ],
    "limit_override": 0,
    "top_interfaces": [
      {
        "calls": 0,
        "endpoint": "",
        "name": ""
      }
    ],
    "warning": false
  },
  "created_at": "",
  "created_ts": 0,
  "keep_history": false,
  "name": "企微客服",
  "online_since": "",
  "online_since_ts": 0,
  "platform": "wecom",
  "profile": {
    "alias": "",
    "avatar": "",
    "corp_id": "",
    "department_id": "",
    "email": "",
    "mobile": "",
    "nickname": "企业成员",
    "position": "",
    "region": {
      "city": "",
      "country": "",
      "province": ""
    },
    "sex": 0,
    "wxid": "1688855000000001"
  },
  "proxy": "",
  "reason": "",
  "recovering": {
    "deadline_at": "",
    "deadline_ts": 0,
    "mode": ""
  },
  "requires_logout": false,
  "status": "created",
  "webhook_events": [],
  "webhook_id": "",
  "webhook_url": ""
}
```

</details>
