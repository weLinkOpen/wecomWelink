# 企业微信 API 接口参考

四语言 SDK 均由企微公开清单生成；ID 使用字符串，文件使用 multipart/form-data。接口说明不代表所有操作已做过真实账号验收，请保留各接口列出的限制。

[首页](../README.md) · [快速开始](QUICKSTART.md) · [消息与媒体](MEDIA.md) · [Webhook](WEBHOOK.md) · [WebSocket](WEBSOCKET.md) · [错误码](ERRORS.md)

共 **131 项操作**，其中 128 项普通 HTTP、3 项流式入口。统一前缀 `/v1`，使用 `Authorization: Bearer <API_KEY>`。

## 统一响应

```json
{
  "code": 0,
  "message": "ok",
  "data": {},
  "request_id": "req_example"
}
```

普通接口返回业务内容 `data`；错误时同时核对 HTTP 状态、`code` 和 `request_id`。WebSocket/SSE 返回事件流，不是普通 JSON 响应。写请求超时可能已执行，SDK 不会自动重发。

## 目录

- [实例](#group-0) · 13 项
- [消息推送](#group-1) · 12 项
- [消息](#group-2) · 20 项
- [媒体](#group-3) · 8 项
- [会话](#group-4) · 3 项
- [联系人](#group-5) · 16 项
- [标签](#group-6) · 3 项
- [群](#group-7) · 29 项
- [个人资料](#group-8) · 3 项
- [收藏](#group-9) · 2 项
- [朋友圈](#group-10) · 10 项
- [群发助手](#group-11) · 7 项
- [平台](#group-12) · 5 项

<a id="group-0"></a>

## 实例

<a id="account-list"></a>

**[account.list · 实例列表](api/01-account.md#account-list)**

`GET /v1/accounts`

<a id="account-create"></a>

**[account.create · 创建实例](api/01-account.md#account-create)**

`POST /v1/accounts`

<a id="account-get"></a>

**[account.get · 实例详情](api/01-account.md#account-get)**

`GET /v1/accounts/{account_id}`

<a id="account-qrcode"></a>

**[account.qrcode · 获取登录二维码](api/01-account.md#account-qrcode)**

`POST /v1/accounts/{account_id}/login/qrcode`

<a id="account-login_status"></a>

**[account.login_status · 登录状态](api/01-account.md#account-login_status)**

`GET /v1/accounts/{account_id}/login/status`

<a id="account-captcha"></a>

**[account.captcha · 提交登录验证码](api/01-account.md#account-captcha)**

`POST /v1/accounts/{account_id}/login/captcha`

<a id="account-reconnect"></a>

**[account.reconnect · 重新连接](api/01-account.md#account-reconnect)**

`POST /v1/accounts/{account_id}/reconnect`

<a id="account-unlock"></a>

**[account.unlock · 恢复锁定实例](api/01-account.md#account-unlock)**

`POST /v1/accounts/{account_id}/unlock`

<a id="account-history"></a>

**[account.history · 历史展示设置](api/01-account.md#account-history)**

`PUT /v1/accounts/{account_id}/history`

<a id="account-logout"></a>

**[account.logout · 退出登录](api/01-account.md#account-logout)**

`POST /v1/accounts/{account_id}/logout`

<a id="account-delete"></a>

**[account.delete · 删除实例](api/01-account.md#account-delete)**

`DELETE /v1/accounts/{account_id}`

<a id="account-removed"></a>

**[account.removed · 已删除实例列表](api/01-account.md#account-removed)**

`GET /v1/accounts-removed`

<a id="account-restore"></a>

**[account.restore · 恢复已删除实例](api/01-account.md#account-restore)**

`POST /v1/accounts/{account_id}/restore`

<a id="group-1"></a>

## 消息推送

<a id="webhook-list"></a>

**[webhook.list · Webhook 配置列表](api/02-webhook.md#webhook-list)**

`GET /v1/webhooks`

<a id="webhook-create"></a>

**[webhook.create · 新增 Webhook 配置](api/02-webhook.md#webhook-create)**

`POST /v1/webhooks`

<a id="webhook-update"></a>

**[webhook.update · 修改 Webhook 配置](api/02-webhook.md#webhook-update)**

`PUT /v1/webhooks/{webhook_id}`

<a id="webhook-test"></a>

**[webhook.test · 测试 Webhook 配置](api/02-webhook.md#webhook-test)**

`POST /v1/webhooks/{webhook_id}/test`

<a id="account-webhook_binding"></a>

**[account.webhook_binding · 选择 Webhook 配置](api/02-webhook.md#account-webhook_binding)**

`PUT /v1/accounts/{account_id}/webhook-binding`

<a id="webhook-bind_accounts"></a>

**[webhook.bind_accounts · 批量选择 Webhook 配置](api/02-webhook.md#webhook-bind_accounts)**

`PUT /v1/webhooks/{webhook_id}/accounts`

<a id="account-webhook"></a>

**[account.webhook · 设置 Webhook](api/02-webhook.md#account-webhook)**

`PUT /v1/accounts/{account_id}/webhook`

<a id="webhook-delete"></a>

**[webhook.delete · 删除 Webhook 配置](api/02-webhook.md#webhook-delete)**

`DELETE /v1/webhooks/{webhook_id}`

<a id="platform-events"></a>

**[platform.events · 事件列表](api/02-webhook.md#platform-events)**

`GET /v1/events`

<a id="platform-websocket"></a>

**[platform.websocket · WebSocket 事件推送](api/02-webhook.md#platform-websocket)**

`GET /v1/accounts/{account_id}/ws`

<a id="platform-user_websocket"></a>

**[platform.user_websocket · 账号级 WebSocket 推送](api/02-webhook.md#platform-user_websocket)**

`GET /v1/ws`

<a id="platform-stream"></a>

**[platform.stream · 事件流](api/02-webhook.md#platform-stream)**

`GET /v1/accounts/{account_id}/stream`

<a id="group-2"></a>

## 消息

<a id="messages-sync"></a>

**[messages.sync · 同步消息](api/03-messages.md#messages-sync)**

`POST /v1/accounts/{account_id}/messages/sync`

<a id="messages-history"></a>

**[messages.history · 消息历史](api/03-messages.md#messages-history)**

`GET /v1/accounts/{account_id}/messages`

<a id="messages-get"></a>

**[messages.get · 消息详情](api/03-messages.md#messages-get)**

`GET /v1/accounts/{account_id}/messages/{message_id}`

<a id="messages-text"></a>

**[messages.text · 发送文本](api/03-messages.md#messages-text)**

`POST /v1/accounts/{account_id}/messages/text`

<a id="messages-rich-text"></a>

**[messages.rich-text · 发送富文本与提及](api/03-messages.md#messages-rich-text)**

`POST /v1/accounts/{account_id}/messages/rich-text`

<a id="messages-quote"></a>

**[messages.quote · 发送引用回复](api/03-messages.md#messages-quote)**

`POST /v1/accounts/{account_id}/messages/quote`

<a id="messages-image"></a>

**[messages.image · 发送图片](api/03-messages.md#messages-image)**

`POST /v1/accounts/{account_id}/messages/image`

<a id="messages-video"></a>

**[messages.video · 发送视频](api/03-messages.md#messages-video)**

`POST /v1/accounts/{account_id}/messages/video`

<a id="messages-voice"></a>

**[messages.voice · 发送语音](api/03-messages.md#messages-voice)**

`POST /v1/accounts/{account_id}/messages/voice`

<a id="messages-file"></a>

**[messages.file · 发送文件](api/03-messages.md#messages-file)**

`POST /v1/accounts/{account_id}/messages/file`

<a id="messages-big-file"></a>

**[messages.big-file · 发送大文件](api/03-messages.md#messages-big-file)**

`POST /v1/accounts/{account_id}/messages/big-file`

<a id="messages-sticker"></a>

**[messages.sticker · 发送表情](api/03-messages.md#messages-sticker)**

`POST /v1/accounts/{account_id}/messages/sticker`

<a id="messages-link"></a>

**[messages.link · 发送链接](api/03-messages.md#messages-link)**

`POST /v1/accounts/{account_id}/messages/link`

<a id="messages-location"></a>

**[messages.location · 发送位置](api/03-messages.md#messages-location)**

`POST /v1/accounts/{account_id}/messages/location`

<a id="messages-card"></a>

**[messages.card · 发送名片](api/03-messages.md#messages-card)**

`POST /v1/accounts/{account_id}/messages/card`

<a id="messages-miniapp"></a>

**[messages.miniapp · 发送小程序](api/03-messages.md#messages-miniapp)**

`POST /v1/accounts/{account_id}/messages/miniapp`

<a id="messages-forward"></a>

**[messages.forward · 转发消息](api/03-messages.md#messages-forward)**

`POST /v1/accounts/{account_id}/messages/forward`

<a id="messages-recall"></a>

**[messages.recall · 撤回消息](api/03-messages.md#messages-recall)**

`POST /v1/accounts/{account_id}/messages/{message_id}/recall`

<a id="transcriptions-create"></a>

**[transcriptions.create · 创建语音转文字任务](api/03-messages.md#transcriptions-create)**

`POST /v1/accounts/{account_id}/messages/{message_id}/transcription`

<a id="transcriptions-query"></a>

**[transcriptions.query · 查询语音转文字结果](api/03-messages.md#transcriptions-query)**

`POST /v1/accounts/{account_id}/transcriptions/query`

<a id="group-3"></a>

## 媒体

<a id="media-image"></a>

**[media.image · 上传图片](api/04-media.md#media-image)**

`POST /v1/accounts/{account_id}/media/image`

<a id="media-video"></a>

**[media.video · 上传视频](api/04-media.md#media-video)**

`POST /v1/accounts/{account_id}/media/video`

<a id="media-file"></a>

**[media.file · 上传文件](api/04-media.md#media-file)**

`POST /v1/accounts/{account_id}/media/file`

<a id="media-voice"></a>

**[media.voice · 上传已编码语音](api/04-media.md#media-voice)**

`POST /v1/accounts/{account_id}/media/voice`

<a id="media-big_file"></a>

**[media.big_file · 上传大文件](api/04-media.md#media-big_file)**

`POST /v1/accounts/{account_id}/media/big-file`

<a id="media-download"></a>

**[media.download · 下载媒体](api/04-media.md#media-download)**

`POST /v1/accounts/{account_id}/media/download`

<a id="media-thumbnail"></a>

**[media.thumbnail · 下载消息缩略图](api/04-media.md#media-thumbnail)**

`POST /v1/accounts/{account_id}/media/thumbnail`

<a id="media-big_url"></a>

**[media.big_url · 大文件下载地址](api/04-media.md#media-big_url)**

`POST /v1/accounts/{account_id}/media/big-file/url`

<a id="group-4"></a>

## 会话

<a id="sessions-list"></a>

**[sessions.list · 会话配置与已保存群聊](api/05-sessions.md#sessions-list)**

`GET /v1/accounts/{account_id}/chats`

<a id="sessions-sync"></a>

**[sessions.sync · 同步会话](api/05-sessions.md#sessions-sync)**

`POST /v1/accounts/{account_id}/chats/sync`

<a id="sessions-read"></a>

**[sessions.read · 标记会话已读](api/05-sessions.md#sessions-read)**

`POST /v1/accounts/{account_id}/chats/{to}/read`

<a id="group-5"></a>

## 联系人

<a id="contacts-list"></a>

**[contacts.list · 同步企业通讯录](api/06-contacts.md#contacts-list)**

`GET /v1/accounts/{account_id}/contacts`

<a id="contacts-batch"></a>

**[contacts.batch · 批量读取成员资料](api/06-contacts.md#contacts-batch)**

`POST /v1/accounts/{account_id}/contacts/batch`

<a id="contacts-detail"></a>

**[contacts.detail · 联系人详情](api/06-contacts.md#contacts-detail)**

`POST /v1/accounts/{account_id}/contacts/detail`

<a id="contacts-corporations"></a>

**[contacts.corporations · 企业资料](api/06-contacts.md#contacts-corporations)**

`POST /v1/accounts/{account_id}/contacts/corporations`

<a id="contacts-external_list"></a>

**[contacts.external_list · 外部联系人列表](api/06-contacts.md#contacts-external_list)**

`GET /v1/accounts/{account_id}/contacts/external`

<a id="contacts-external"></a>

**[contacts.external · 同步外部联系人](api/06-contacts.md#contacts-external)**

`POST /v1/accounts/{account_id}/contacts/external/sync`

<a id="contacts-search"></a>

**[contacts.search · 手机号搜索](api/06-contacts.md#contacts-search)**

`POST /v1/accounts/{account_id}/contacts/search`

<a id="contacts-add_wechat"></a>

**[contacts.add_wechat · 添加个人微信联系人](api/06-contacts.md#contacts-add_wechat)**

`POST /v1/accounts/{account_id}/contacts/add/wechat`

<a id="contacts-add_wecom"></a>

**[contacts.add_wecom · 添加企业微信联系人](api/06-contacts.md#contacts-add_wecom)**

`POST /v1/accounts/{account_id}/contacts/add/wecom`

<a id="contacts-add_qrcode"></a>

**[contacts.add_qrcode · 通过二维码添加联系人](api/06-contacts.md#contacts-add_qrcode)**

`POST /v1/accounts/{account_id}/contacts/add/qrcode`

<a id="contacts-from_card"></a>

**[contacts.from_card · 通过名片添加联系人](api/06-contacts.md#contacts-from_card)**

`POST /v1/accounts/{account_id}/contacts/add/card`

<a id="contacts-from_group"></a>

**[contacts.from_group · 添加群内联系人](api/06-contacts.md#contacts-from_group)**

`POST /v1/accounts/{account_id}/contacts/add/group-member`

<a id="contacts-accept"></a>

**[contacts.accept · 同意外部联系人申请](api/06-contacts.md#contacts-accept)**

`POST /v1/accounts/{account_id}/contacts/requests/accept`

<a id="contacts-colleague_remark"></a>

**[contacts.colleague_remark · 设置同事备注](api/06-contacts.md#contacts-colleague_remark)**

`PUT /v1/accounts/{account_id}/contacts/{wxid}/remark`

<a id="contacts-external_remark"></a>

**[contacts.external_remark · 设置外部联系人备注](api/06-contacts.md#contacts-external_remark)**

`PUT /v1/accounts/{account_id}/contacts/{wxid}/external-remark`

<a id="contacts-delete"></a>

**[contacts.delete · 删除联系人](api/06-contacts.md#contacts-delete)**

`DELETE /v1/accounts/{account_id}/contacts/{wxid}`

<a id="group-6"></a>

## 标签

<a id="labels-list"></a>

**[labels.list · 同步标签](api/07-labels.md#labels-list)**

`GET /v1/accounts/{account_id}/labels`

<a id="labels-operate"></a>

**[labels.operate · 管理标签及标签组](api/07-labels.md#labels-operate)**

`POST /v1/accounts/{account_id}/labels/operations`

<a id="contacts-labels"></a>

**[contacts.labels · 更新联系人标签](api/07-labels.md#contacts-labels)**

`PUT /v1/accounts/{account_id}/contacts/labels`

<a id="group-7"></a>

## 群

<a id="groups-list"></a>

**[groups.list · 客户群列表](api/08-groups.md#groups-list)**

`GET /v1/accounts/{account_id}/groups`

<a id="groups-get"></a>

**[groups.get · 群资料与成员](api/08-groups.md#groups-get)**

`GET /v1/accounts/{account_id}/groups/{group_id}`

<a id="groups-batch"></a>

**[groups.batch · 批量群资料](api/08-groups.md#groups-batch)**

`POST /v1/accounts/{account_id}/groups/batch`

<a id="groups-members"></a>

**[groups.members · 群成员列表](api/08-groups.md#groups-members)**

`GET /v1/accounts/{account_id}/groups/{group_id}/members`

<a id="groups-member_changes"></a>

**[groups.member_changes · 同步成员变动](api/08-groups.md#groups-member_changes)**

`POST /v1/accounts/{account_id}/groups/{group_id}/members/sync`

<a id="groups-qrcode"></a>

**[groups.qrcode · 群二维码](api/08-groups.md#groups-qrcode)**

`GET /v1/accounts/{account_id}/groups/{group_id}/qrcode`

<a id="groups-top_messages"></a>

**[groups.top_messages · 群置顶消息](api/08-groups.md#groups-top_messages)**

`GET /v1/accounts/{account_id}/groups/{group_id}/top-messages`

<a id="groups-create"></a>

**[groups.create · 创建客户群](api/08-groups.md#groups-create)**

`POST /v1/accounts/{account_id}/groups`

<a id="groups-join_invitation"></a>

**[groups.join_invitation · 同意他人邀请入群](api/08-groups.md#groups-join_invitation)**

`POST /v1/accounts/{account_id}/groups/join-invitation`

<a id="groups-invite"></a>

**[groups.invite · 添加群成员](api/08-groups.md#groups-invite)**

`POST /v1/accounts/{account_id}/groups/{group_id}/invite`

<a id="groups-invitation_accept"></a>

**[groups.invitation_accept · 批准群成员邀请](api/08-groups.md#groups-invitation_accept)**

`POST /v1/accounts/{account_id}/groups/{group_id}/invitations/accept`

<a id="groups-remove"></a>

**[groups.remove · 移除群成员](api/08-groups.md#groups-remove)**

`POST /v1/accounts/{account_id}/groups/{group_id}/members/remove`

<a id="groups-name"></a>

**[groups.name · 设置群名](api/08-groups.md#groups-name)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/name`

<a id="groups-announcement"></a>

**[groups.announcement · 设置群公告](api/08-groups.md#groups-announcement)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/announcement`

<a id="groups-remark"></a>

**[groups.remark · 设置群备注](api/08-groups.md#groups-remark)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/remark`

<a id="groups-nickname"></a>

**[groups.nickname · 设置我的群昵称](api/08-groups.md#groups-nickname)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/nickname`

<a id="groups-kept"></a>

**[groups.kept · 保存到通讯录](api/08-groups.md#groups-kept)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/kept`

<a id="groups-pinned"></a>

**[groups.pinned · 群聊置顶](api/08-groups.md#groups-pinned)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/pinned`

<a id="groups-admin"></a>

**[groups.admin · 设置群管理员](api/08-groups.md#groups-admin)**

`POST /v1/accounts/{account_id}/groups/{group_id}/admins`

<a id="groups-invite_confirm"></a>

**[groups.invite_confirm · 入群确认](api/08-groups.md#groups-invite_confirm)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/invite-confirm`

<a id="groups-forbid_rename"></a>

**[groups.forbid_rename · 禁止修改群名](api/08-groups.md#groups-forbid_rename)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/forbid-rename`

<a id="groups-forbid_add"></a>

**[groups.forbid_add · 禁止群成员互加](api/08-groups.md#groups-forbid_add)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/forbid-add`

<a id="groups-admin_only"></a>

**[groups.admin_only · 仅群主或管理员管理群](api/08-groups.md#groups-admin_only)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/admin-only`

<a id="groups-at_all_admin_only"></a>

**[groups.at_all_admin_only · 仅群主或管理员可提及所有人](api/08-groups.md#groups-at_all_admin_only)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/at-all-admin-only`

<a id="groups-top_add"></a>

**[groups.top_add · 添加群置顶消息](api/08-groups.md#groups-top_add)**

`POST /v1/accounts/{account_id}/groups/{group_id}/top-messages`

<a id="groups-top_delete"></a>

**[groups.top_delete · 删除群置顶消息](api/08-groups.md#groups-top_delete)**

`DELETE /v1/accounts/{account_id}/groups/{group_id}/top-messages/{top_id}`

<a id="groups-owner"></a>

**[groups.owner · 转让群主](api/08-groups.md#groups-owner)**

`PUT /v1/accounts/{account_id}/groups/{group_id}/owner`

<a id="groups-quit"></a>

**[groups.quit · 退出群聊](api/08-groups.md#groups-quit)**

`POST /v1/accounts/{account_id}/groups/{group_id}/quit`

<a id="groups-disband"></a>

**[groups.disband · 解散群聊](api/08-groups.md#groups-disband)**

`DELETE /v1/accounts/{account_id}/groups/{group_id}`

<a id="group-8"></a>

## 个人资料

<a id="account-profile"></a>

**[account.profile · 实例资料](api/09-account.md#account-profile)**

`GET /v1/accounts/{account_id}/profile`

<a id="profile-qrcode"></a>

**[profile.qrcode · 个人二维码](api/09-account.md#profile-qrcode)**

`GET /v1/accounts/{account_id}/profile/qrcode`

<a id="profile-update"></a>

**[profile.update · 更新企微个人资料](api/09-account.md#profile-update)**

`PUT /v1/accounts/{account_id}/profile`

<a id="group-9"></a>

## 收藏

<a id="collections-sync"></a>

**[collections.sync · 同步收藏](api/10-collections.md#collections-sync)**

`POST /v1/accounts/{account_id}/collections/sync`

<a id="collections-add"></a>

**[collections.add · 收藏消息](api/10-collections.md#collections-add)**

`POST /v1/accounts/{account_id}/collections`

<a id="group-10"></a>

## 朋友圈

<a id="moments-list"></a>

**[moments.list · 客户朋友圈列表](api/11-moments.md#moments-list)**

`GET /v1/accounts/{account_id}/moments`

<a id="moments-get"></a>

**[moments.get · 客户朋友圈详情](api/11-moments.md#moments-get)**

`GET /v1/accounts/{account_id}/moments/{moment_id}`

<a id="moments-publish"></a>

**[moments.publish · 发布文字朋友圈](api/11-moments.md#moments-publish)**

`POST /v1/accounts/{account_id}/moments`

<a id="moments-images"></a>

**[moments.images · 发布图片朋友圈](api/11-moments.md#moments-images)**

`POST /v1/accounts/{account_id}/moments/images`

<a id="moments-video"></a>

**[moments.video · 发布视频朋友圈](api/11-moments.md#moments-video)**

`POST /v1/accounts/{account_id}/moments/video`

<a id="moments-comment"></a>

**[moments.comment · 评论客户朋友圈](api/11-moments.md#moments-comment)**

`POST /v1/accounts/{account_id}/moments/{moment_id}/comments`

<a id="moments-comment_delete"></a>

**[moments.comment_delete · 删除评论](api/11-moments.md#moments-comment_delete)**

`DELETE /v1/accounts/{account_id}/moments/{moment_id}/comments/{comment_id}`

<a id="moments-like"></a>

**[moments.like · 点赞或取消点赞](api/11-moments.md#moments-like)**

`PUT /v1/accounts/{account_id}/moments/{moment_id}/like`

<a id="moments-signature"></a>

**[moments.signature · 设置朋友圈签名](api/11-moments.md#moments-signature)**

`PUT /v1/accounts/{account_id}/moments/signature`

<a id="moments-delete"></a>

**[moments.delete · 删除客户朋友圈](api/11-moments.md#moments-delete)**

`DELETE /v1/accounts/{account_id}/moments/{moment_id}`

<a id="group-11"></a>

## 群发助手

<a id="broadcasts-rules"></a>

**[broadcasts.rules · 群发规则及额度](api/12-broadcasts.md#broadcasts-rules)**

`GET /v1/accounts/{account_id}/broadcasts/rules`

<a id="broadcasts-materials"></a>

**[broadcasts.materials · 群发素材库](api/12-broadcasts.md#broadcasts-materials)**

`GET /v1/accounts/{account_id}/broadcasts/materials`

<a id="broadcasts-pending"></a>

**[broadcasts.pending · 待发送群发任务](api/12-broadcasts.md#broadcasts-pending)**

`GET /v1/accounts/{account_id}/broadcasts/pending`

<a id="broadcasts-records"></a>

**[broadcasts.records · 群发记录](api/12-broadcasts.md#broadcasts-records)**

`GET /v1/accounts/{account_id}/broadcasts/records`

<a id="broadcasts-create"></a>

**[broadcasts.create · 创建群发任务](api/12-broadcasts.md#broadcasts-create)**

`POST /v1/accounts/{account_id}/broadcasts`

<a id="broadcasts-status"></a>

**[broadcasts.status · 查询群发状态](api/12-broadcasts.md#broadcasts-status)**

`GET /v1/accounts/{account_id}/broadcasts/{task_id}`

<a id="broadcasts-send_pending"></a>

**[broadcasts.send_pending · 执行待发送任务](api/12-broadcasts.md#broadcasts-send_pending)**

`POST /v1/accounts/{account_id}/broadcasts/{task_id}/send`

<a id="group-12"></a>

## 平台

<a id="platform-me"></a>

**[platform.me · 当前用户](api/13-platform.md#platform-me)**

`GET /v1/me`

<a id="platform-quota"></a>

**[platform.quota · 查询用户额度](api/13-platform.md#platform-quota)**

`GET /v1/quota`

<a id="traffic-boosts"></a>

**[traffic.boosts · 查询企微流量扩容](api/13-platform.md#traffic-boosts)**

`GET /v1/traffic/boosts`

<a id="traffic-preview"></a>

**[traffic.preview · 预览流量扩容](api/13-platform.md#traffic-preview)**

`POST /v1/traffic/boosts/preview`

<a id="traffic-redeem"></a>

**[traffic.redeem · 兑换流量扩容](api/13-platform.md#traffic-redeem)**

`POST /v1/traffic/boosts/redeem`
