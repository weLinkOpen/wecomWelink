# 企微消息、媒体与增量同步

## ID 与消息关联

企业成员、联系人、群、企业和部门 ID 均作为十进制**字符串**保存和传递。不要用 JavaScript Number 或把个微的 `filehelper`、`wxid_`、`@chatroom` 套入企微请求。实例 ID 形如 `acc_example`，平台消息 ID 形如 `msg_example`，两者用途不同。

Webhook 用 `event_id` 去重，消息业务用 `message_id` 关联。原消息和引用消息按底层唯一信息生成稳定消息 ID；稳定不等于永久保存正文。媒体与原消息引用令牌有自己的有效期和实例绑定，不能跨实例复用。

## 上传文件，不上传 base64

四语言 SDK 的图片、语音、视频、文件方法发送 multipart/form-data。平台后台负责转换底层需要的格式。

```python
image = wx.media_image(account_id, file="cover.jpg", original=True)
video = wx.media_video(account_id, file="clip.mp4", thumbnail="cover.jpg")
wx.messages_image(account_id, to=own_wxid, media_id=image["media_id"])
```

视频可显式上传 `thumbnail`。不上传时能否自动提取由部署环境决定，不能假设每台网关都已安装相应工具。Node.js 文件参数支持路径、Buffer、Uint8Array、Blob；Python 支持路径、bytes、二进制文件对象；Go/Java 使用文件字节。

### 小程序封面

**新上传的封面必须按原图上传：`original=true`。** 已验证压缩图令牌可能使发送接口返回成功，但手机不显示封面；仅替换缩略图信息不能解决。已有压缩图令牌需要重新上传。收到的小程序消息可复用其有效的 `cover_media_id`，不自行拼接底层密钥。

```python
cover = wx.media_image(account_id, file="cover.jpg", original=True)
wx.messages_miniapp(account_id, to=own_wxid, content={
    "title": "我的小程序",
    "we_app_message": {
        "username": "gh_example@app",
        "page_path": "pages/index/index",
        "title": "我的小程序",
        "cover_media_id": cover["media_id"],
    },
})
```

`miniapp_id` 可省略或传空字符串，非空时必须符合 `wx` 加 16 位十六进制字符的格式。username、标题、page_path 和有效封面令牌仍按接口要求填写。不要把应用图标 `icon_url` 当作卡片封面。

## 下载与大文件

普通媒体用 `media.download`，按具体媒体及回调信息选择 `file_type`。图片的 1 为原图/大图、2 为压缩图、3 为缩略图；不同类型不一定同时存在，不要固定传 1。对于本仓库已核对的图片样本，3 的字节数最小，但不承诺所有媒体规格的大小关系。

遇到附件 `attachment.is_big_file=true`，使用 `media.big_url` 获取腾讯临时下载地址，传有效的 `media_id` 或 `message_id`；filename 省略时使用附件名称，无名称时必须补填。此操作不抓取或缓存文件、不扣平台媒体下载流量。个微大附件仍走普通媒体下载，不能仅按字节数猜测。腾讯地址有效期由腾讯决定，失效后重新获取，不作为永久公开资源。

## 转发与引用

```python
wx.messages_forward(account_id, to=own_wxid, message_id="msg_example")
wx.messages_quote(account_id, to=own_wxid, message_id="msg_example", content="收到")
```

转发目标是否群组由后台识别，不添加旧的转发 `is_group` 参数。消息类型、媒体有效期和原消息的可用范围按 [API 参考](API.md) 为准；不要将接口返回成功等同于所有类型都在手机端完成验收。

## 增量同步

- 外部联系人：保留 `seq`；后续按响应的 `next_seq` 拉取变动，不应每次从头扫。
- 群成员：保留当前 `version`，用新版本继续同步；明确处理响应中的 `removed` 标志，不能只合并新增成员。
- 普通通讯录的 type、业务流 business_id 等按各接口枚举说明使用，不能照搬个微或官方通讯录编码。

完整枚举、嵌套字段、响应和缓存建议见 [API 参考](API.md)；实时事件见 [Webhook](WEBHOOK.md)。
