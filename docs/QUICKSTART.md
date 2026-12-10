# 企业微信快速开始

## 准备

在 [WeLink 企微平台](https://wecom.welinkopen.com) 准备可用额度和 API Key。API Key 不是企业微信密码。创建实例时选择 `platform=wecom`，使用控制台提供的地区代理、网络助手 ID 或自有代理；地区参数的完整取值见 [account.create](API.md#account-create)。

下载源码，安装 Python 3.8+。HTTP SDK 只用标准库；完整 WebSocket 案例另需 Python 3.10+ 和依赖。

## 使用已在线实例

在控制台复制 `account_id`，不要用企微成员 ID 代替平台实例 ID。

```powershell
$env:WELINK_BASE_URL='https://wecom.welinkopen.com'
$env:WELINK_API_KEY='填写自己的API Key'
$env:WELINK_ACCOUNT_ID='acc_自己的实例ID'
python examples/python/1_quickstart.py
```

脚本确认实例在线后给该企微自己发送文字，不使用个微文件传输助手，也不会默认向其他联系人发消息。Linux/macOS 使用 `export WELINK_BASE_URL=...` 等设置相同环境变量。

## 由 Python 示例创建并扫码登录

不设置 `WELINK_ACCOUNT_ID`，额外配置 `WELINK_PROXY`：可填网络助手网络 ID、自有代理或平台支持的地区，例如 `area:江苏`。

```powershell
$env:WELINK_PROXY='填写可用的网络ID、地区或自有代理'
python examples/python/1_quickstart.py
```

1. 创建企微实例，二维码保存为 `welink-login.png`。
2. 使用企业微信扫码并按手机提示确认。
3. 如需六位验证码，脚本提示输入；以字符串提交，保留前导零。
4. 只有变为 online 才发送自聊消息。二维码过期或确认超时会停止，请按提示重新操作。

再次运行设置刚创建的 `WELINK_ACCOUNT_ID`，避免重复占用额度。取码或提交验证码成功不等于已登录。

## 接收与回复

推荐 [WebSocket 收消息并回复完整案例](../examples/websocket-echo/README.md)。同一平台账号使用一条 `/v1/ws`，按 account_id 区分企微实例；实例选择 WebSocket 推送后才能收到对应事件。

案例只在指定实例与会话回复 `/ping`、`/echo 内容`、`/help`，包含 SQLite 去重、游标落盘、断线重连和发送结果不明确时停止处理。

其他入口：[四语言 WebSocket](../examples/websocket/README.md)、[Webhook 验签](WEBHOOK.md)、[参数与响应](API.md)、[媒体与封面](MEDIA.md)。
