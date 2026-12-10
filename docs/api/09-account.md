[接口目录](../API.md) · [首页](../../README.md)

<a id="group-8"></a>

## 个人资料

- [`account.profile` · 实例资料](#account-profile)
- [`profile.qrcode` · 个人二维码](#profile-qrcode)
- [`profile.update` · 更新企微个人资料](#profile-update)

<a id="account-profile"></a>

### 实例资料 · `account.profile`

`GET /v1/accounts/{account_id}/profile`

查询这个实例自己的昵称、头像、地区等资料。

**缓存建议：** 按 account_id 缓存个人资料，建议 5–30 分钟；修改资料或重新登录后刷新。本接口会请求协议并更新平台保存的资料。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

<details><summary>展开 data 响应字段（45 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `wxid` | string | 用户 ID，十进制字符串 |
| `nickname` | string | 昵称或姓名 |
| `alias` | string | 账号别名 |
| `avatar` | string | 头像地址 |
| `mobile` | string | 手机号，可能为空 |
| `sex` | integer | 性别：0 未设置、1 男、2 女 |
| `corp_id` | string | 所属企业 ID |
| `department_id` | string | 所属部门 ID |
| `email` | string | 个人邮箱 emailAddr 非空时优先，否则使用企业邮箱 bizMail |
| `position` | string | 职位 |
| `region` | object | 账号地区 |
| `region.country` | string | 国家 |
| `region.province` | string | 省份 |
| `region.city` | string | 城市 |
| `details` | object | 实时读取的企微扩展资料；实例列表及上线事件不保证包含此对象 |
| `details.english_name` | string | 英文名 |
| `details.real_name` | string | 协议实名展示值 |
| `details.birthday` | string | 协议生日字符串 |
| `details.phone` | string | 联系电话 |
| `details.job` | string | 职务 |
| `details.number` | string | 工号 |
| `details.personal_email` | string | 个人邮箱，与企业邮箱分开 |
| `details.enterprise_email` | string | 企业邮箱 |
| `details.address` | string | 个人对外地址 |
| `details.union_id` | string | 用户联合标识 |
| `details.international_code` | string | 国际区号 |
| `details.mobile_area_code` | integer | 手机号地区码原值 |
| `details.is_name_verified` | boolean | 姓名是否认证 |
| `details.name_verify_status` | integer | 姓名认证状态编码，保留原值 |
| `details.email_binding_status` | integer | 邮箱绑定状态编码，保留原值 |
| `details.sync_internal_position` | boolean | 是否同步内部职位 |
| `details.custom_info` | object | 企业自定义资料 |
| `details.external_custom_info` | object | 对外自定义资料 |
| `details.holiday_info` | object | 休假/工作状态资料 |
| `details.video_channel` | object | 视频号公开资料 |
| `details.video_channel.finder_id` | string | 视频号标识 |
| `details.video_channel.finder_int_id` | string | 协议视频号整数标识 |
| `details.video_channel.nick_name` | string | 视频号昵称 |
| `details.video_channel.image` | string | 视频号头像 |
| `details.video_channel.status` | integer | 协议状态原值 |
| `details.superior_ids` | array | 上级成员 ID |
| `details.superior_ids[]` | string |  |
| `details.company_description` | object | 企业介绍字段配置 |
| `details.business_description` | object | 业务介绍字段配置 |
| `details.company_profile` | object | 企业对外资料链接 |

</details>

<details><summary>响应示例</summary>

```json
{
  "alias": "",
  "avatar": "",
  "corp_id": "",
  "department_id": "",
  "details": {
    "address": "",
    "birthday": "",
    "business_description": {},
    "company_description": {},
    "company_profile": {},
    "custom_info": {},
    "email_binding_status": 0,
    "english_name": "",
    "enterprise_email": "",
    "external_custom_info": {},
    "holiday_info": {},
    "international_code": "",
    "is_name_verified": false,
    "job": "",
    "mobile_area_code": 0,
    "name_verify_status": 0,
    "number": "",
    "personal_email": "",
    "phone": "",
    "real_name": "",
    "superior_ids": [],
    "sync_internal_position": false,
    "union_id": "",
    "video_channel": {
      "finder_id": "",
      "finder_int_id": "",
      "image": "",
      "nick_name": "",
      "status": 0
    }
  },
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
}
```

</details>

<a id="profile-qrcode"></a>

### 个人二维码 · `profile.qrcode`

`GET /v1/accounts/{account_id}/profile/qrcode`

个人二维码。企微用户、群和企业 ID 均使用十进制字符串。

**缓存建议：** 缓存当前实例的二维码，建议 30 分钟；重新登录、二维码失效或资料变更后重新获取，不保证协议二维码永久有效。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |

#### 响应参数

二维码可能以 Data URL 或协议 URL/内容字段返回，按实际存在字段读取。

<details><summary>展开 data 响应字段（4 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `qrcode` | string | 二维码图片 Data URL，存在图片内容时提供 |
| `group_id` | string | 群 ID（群二维码的部分底层版本提供） |
| `image_url` | string | 协议提供的二维码图片 URL（部分版本） |
| `qr_code` | string | 协议提供的二维码内容（部分版本） |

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

<a id="profile-update"></a>

### 更新企微个人资料 · `profile.update`

`PUT /v1/accounts/{account_id}/profile`

按填写字段更新个人资料；未填写字段不修改。email 对应底层 email，address 对应 xcxCorpAddress；空字符串表示请求清空，能否修改以账号权限和底层结果为准。读取个人资料可能不返回 address，不据此推断地址为空。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `address` | body | string | 否 | 个人名片企业地址字符串，对应底层 xcxCorpAddress；空字符串请求清空，读取资料未必返回该字段 |
| `alias` | body | string | 否 | 企微个人资料的账号别名字符串 |
| `email` | body | string | 否 | 个人邮箱字符串，对应底层 email；不是企业邮箱 bizMail，空字符串请求清空 |
| `nickname` | body | string | 否 | 新的昵称字符串（更新个人资料或我的群昵称） |
| `phone` | body | string | 否 | 手机号字符串，例如 13800000000；个人资料更新时为手机号，搜索联系人时为待搜索号码 |
| `position` | body | string | 否 | 企微个人资料的职位字符串 |
| `sex` | body | integer | 否 | 性别，1 男、2 女；取值：`1` 男；`2` 女 |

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
  "nickname": "企业成员"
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
