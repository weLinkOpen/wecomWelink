[接口目录](../API.md) · [首页](../../README.md)

<a id="group-6"></a>

## 标签

- [`labels.list` · 同步标签](#labels-list)
- [`labels.operate` · 管理标签及标签组](#labels-operate)
- [`contacts.labels` · 更新联系人标签](#contacts-labels)

<a id="labels-list"></a>

### 同步标签 · `labels.list`

`GET /v1/accounts/{account_id}/labels`

增量同步标签与标签组。sync_type=1 企业标签、2 个人标签（默认）。操作时保留标签对象返回的 label_type，不自动翻转类型值。每种类型独立保存 seq，首次 0，后续沿用响应 seq，has_next=true 时继续。

**缓存建议：** 保存标签快照及同步序号；收到 labels.changed 或管理标签成功后增量刷新。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `seq` | query | integer | 否 | 本接口的增量同步序号，首次 0，后续沿用响应中的新序号；不同接口/实例的序号不能混用 |
| `sync_type` | query | integer | 否 | 标签同步类型：1 企业标签；2 个人标签（默认）。每个流独立保存 seq；操作时保留返回 label.label_type，不按旧文档自动翻转；取值：`1` 企业标签；`2` 个人标签 |

#### 响应参数

<details><summary>展开 data 响应字段（16 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `seq` | string | 下一次标签同步序号；按 sync_type 分别保存 |
| `has_next` | boolean | 是否还有标签更新需要继续同步 |
| `label_items` | array | 标签或组变动 |
| `label_items[]` | object |  |
| `label_items[].op` | integer | 1 新增；2 删除；3 修改；修改只变更 name，其他字段保留；取值：1, 2, 3 |
| `label_items[].label` | object | 标签同步返回的完整 label 对象；下表以外的原字段也应保留 |
| `label_items[].label.id` | string | 标签或标签组 ID；新增时为字符串 0 |
| `label_items[].label.name` | string | 标签或组名称 |
| `label_items[].label.data_type` | integer | 1 标签；2 标签组。组操作范围受当前底层权限与版本限制，本轮未实测；取值：1, 2 |
| `label_items[].label.label_type` | integer | 保留同步对象原值：1 企业同步流中的类型（写操作未实测）；2 个人标签（当前生产已实测），不自动翻转；取值：1, 2 |
| `label_items[].label.b_deleted` | integer | 0 未删除；1 已删除。操作请求沿用同步值，删除操作由外层 op=2 表达；取值：0, 1 |
| `label_items[].label.label_group_id` | string | 所属组 ID；新增标签组时为 0 |
| `label_items[].label.create_time` | integer | 创建时间，Unix 秒；新增为 0，修改/删除保留 |
| `label_items[].label.business_type` | integer | 协议业务字段，原样保留同步值；不用于选择个人/企业标签 |
| `label_items[].label.order` | integer | 标签排序值，保留原值 |
| `label_items[].label.service_group_id` | string | 协议服务组 ID，保留同步值 |

</details>

<details><summary>响应示例</summary>

```json
{
  "has_next": false,
  "label_items": [
    {
      "label": {
        "b_deleted": 0,
        "business_type": 0,
        "create_time": 0,
        "data_type": 1,
        "id": "1407375000000001",
        "label_group_id": "1407375000000002",
        "label_type": 1,
        "name": "示例标签",
        "order": 0,
        "service_group_id": "0"
      },
      "op": 1
    }
  ],
  "seq": ""
}
```

</details>

<a id="labels-operate"></a>

### 管理标签及标签组 · `labels.operate`

`POST /v1/accounts/{account_id}/labels/operations`

管理标签及标签组。label_type 以同步返回的完整 label 对象为准：当前生产 2 已实测创建、赋予和删除个人标签，1 出现在企业同步流对象中但写操作尚未实测。底层旧文档的取值说明与当前实测不一致，不能按旧说明反转。scene=2 用于本轮普通标签操作；1 是底层文档声明的新建企业组场景，本轮未实测。operations 每项包含 op 和完整 label，op：1 新增、2 删除、3 修改。新增时 id/create_time=0；修改名称时保留其他原字段。标签组新增、删除的支持范围由当前底层版本与权限决定，本轮未作组操作验收。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `label_type` | body | integer | 是 | 按 operations[].label.label_type 原样传入；1 出现在企业同步流对象中，写操作未实测；2 当前生产已实测为个人标签操作。旧底层文档的相反说明不适用于本轮实测；取值：`1` 企业同步流类型（写入未实测）；`2` 个人标签（当前生产已实测） |
| `operations` | body | array | 是 | 对象数组，每项包含 op 与 label；op=1 新增、2 删除、3 修改。label 使用同步返回的完整字段；data_type=1 标签、2 标签组，label_group_id 为所属组 ID，新增标签组时为 0。新增 id/create_time=0，删除和修改保留其他字段，见示例 |
| `scene` | body | integer | 是 | 操作场景：1 底层文档定义的新建企业标签组（本轮未实测）；2 常规标签操作，本轮个人标签新增、删除使用 2。组操作支持范围需按当前权限验证；取值：`1` 新增企业标签组；`2` 其他标签操作 |

#### 响应参数

<details><summary>展开 data 响应字段（15 项）</summary>

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `seq` | string | 操作后的协议序号 |
| `oper_items` | array | 协议返回的操作结果，保留完整标签对象 |
| `oper_items[]` | object |  |
| `oper_items[].op` | integer | 1 新增；2 删除；3 修改；修改只变更 name，其他字段保留；取值：1, 2, 3 |
| `oper_items[].label` | object | 标签同步返回的完整 label 对象；下表以外的原字段也应保留 |
| `oper_items[].label.id` | string | 标签或标签组 ID；新增时为字符串 0 |
| `oper_items[].label.name` | string | 标签或组名称 |
| `oper_items[].label.data_type` | integer | 1 标签；2 标签组。组操作范围受当前底层权限与版本限制，本轮未实测；取值：1, 2 |
| `oper_items[].label.label_type` | integer | 保留同步对象原值：1 企业同步流中的类型（写操作未实测）；2 个人标签（当前生产已实测），不自动翻转；取值：1, 2 |
| `oper_items[].label.b_deleted` | integer | 0 未删除；1 已删除。操作请求沿用同步值，删除操作由外层 op=2 表达；取值：0, 1 |
| `oper_items[].label.label_group_id` | string | 所属组 ID；新增标签组时为 0 |
| `oper_items[].label.create_time` | integer | 创建时间，Unix 秒；新增为 0，修改/删除保留 |
| `oper_items[].label.business_type` | integer | 协议业务字段，原样保留同步值；不用于选择个人/企业标签 |
| `oper_items[].label.order` | integer | 标签排序值，保留原值 |
| `oper_items[].label.service_group_id` | string | 协议服务组 ID，保留同步值 |

</details>

<details><summary>请求示例</summary>

```json
{
  "label_type": 2,
  "operations": [
    {
      "label": {
        "b_deleted": 0,
        "business_type": 0,
        "create_time": 0,
        "data_type": 1,
        "id": "1407375000000001",
        "label_group_id": "1407375000000002",
        "label_type": 2,
        "name": "示例标签",
        "order": 0,
        "service_group_id": "0"
      },
      "op": 3
    }
  ],
  "scene": 2
}
```

</details>

<details><summary>响应示例</summary>

```json
{
  "oper_items": [
    {
      "label": {
        "b_deleted": 0,
        "business_type": 0,
        "create_time": 0,
        "data_type": 1,
        "id": "1407375000000001",
        "label_group_id": "1407375000000002",
        "label_type": 1,
        "name": "示例标签",
        "order": 0,
        "service_group_id": "0"
      },
      "op": 1
    }
  ],
  "seq": ""
}
```

</details>

<a id="contacts-labels"></a>

### 更新联系人标签 · `contacts.labels`

`PUT /v1/accounts/{account_id}/contacts/labels`

整体覆盖一个联系人的标签集合。operations 是最终完整标签集合，每项 op=3 并包含完整 label；空数组会清空标签。不能把它当作单条添加/删除接口；先同步现有标签再合并目标集合。

#### 请求参数

| 参数 | 位置 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- | --- |
| `account_id` | path | string | 是 | 实例 ID，形如 acc_xxx |
| `operations` | body | array | 是 | 整体覆盖一个联系人的标签集合。operations 是最终完整标签集合，每项 op=3 并包含完整 label；空数组会清空标签。不能把它当作单条添加/删除接口；先同步现有标签再合并目标集合。 |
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
  "operations": [
    {
      "label": {
        "b_deleted": 0,
        "business_type": 0,
        "create_time": 0,
        "data_type": 1,
        "id": "1407375000000001",
        "label_group_id": "1407375000000002",
        "label_type": 2,
        "name": "示例标签",
        "order": 0,
        "service_group_id": "0"
      },
      "op": 3
    }
  ],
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
