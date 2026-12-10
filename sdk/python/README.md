# WeLink 企微 Python SDK

Python 3.8+，HTTP SDK 仅使用标准库。下载仓库后把 `sdk/python` 加到 PYTHONPATH，或在本机执行 `python -m pip install ./sdk/python`。本套件未发布到 PyPI。

```python
from welink_wecom import WeLink, WeLinkError, verify_webhook
wx = WeLink(api_key="key_example", base_url="https://wecom.welinkopen.com")
account = wx.account_get("acc_example")
wx.messages_text("acc_example", to=account["profile"]["wxid"], content="你好")
image = wx.media_image("acc_example", file="cover.jpg", original=True)
video = wx.media_video("acc_example", file="clip.mp4", thumbnail="cover.jpg")
```

方法命名：接口 ID 中的点和短横线改成下划线。例如 `messages.rich-text` 对应 `messages_rich_text`，`groups.member_changes` 对应 `groups_member_changes`。路径参数按位置传入，其余参数按名称传入。全部 131 项操作见 [API](../../docs/API.md)；`welink_wecom/__init__.py` 内附接口说明。

普通方法返回 data。错误抛出 `WeLinkError`，包含 `code`、`status`、`request_id`。默认超时 30 秒，不自动重发。

```python
for event in wx.platform_stream("acc_example"):
    print(event["event_id"])
url = wx.platform_user_websocket(cursor="evt_example")
```

后者只构建 URL；WebSocket 建连时在 Authorization 头填写 Bearer API Key。不要放入 URL。实际连接、游标与重连见 [WebSocket 示例](../../examples/websocket/README.md)。[完整接入案例](../../examples/websocket-echo/README.md)另需 Python 3.10+。
