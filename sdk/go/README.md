# WeLink 企微 Go SDK

Go 1.21+，HTTP SDK 仅用标准库。模块路径为 `github.com/weLinkOpen/wecomWelink/sdk/go/welink`。从源码运行时，可用 go.mod replace 指向本仓库，参考 [Go 示例](../../examples/go)。

```go
wx := welink.New(os.Getenv("WELINK_API_KEY"), os.Getenv("WELINK_BASE_URL"))
raw, err := wx.MessagesText(ctx, accountID, welink.M{"to": ownWXID, "content": "你好"})
image, err := wx.MediaImage(ctx, accountID, "cover.jpg", imageBytes, welink.M{"original": true})
video, err := wx.MediaVideo(ctx, accountID, "clip.mp4", videoBytes, welink.M{
    "thumbnail": welink.UploadFile{Name: "cover.jpg", Content: imageBytes},
})
```

方法为接口 ID 的大驼峰：`groups.member_changes` → `GroupsMemberChanges`。ctx、路径参数在前；普通请求的其他参数使用 M；上传额外使用文件名和 []byte。返回 json.RawMessage 和 error，按需反序列化。错误可断言 `*welink.Error`，保留 Code、Status、RequestID。HTTP 默认 30 秒超时。

SSE 使用 `PlatformStream(ctx, accountID)`，关闭 EventStream 或取消 context。`PlatformUserWebsocket(args)`、`PlatformWebsocket(accountID,args)` 仅生成 URL；[Go WebSocket 示例](../../examples/websocket/go)使用独立的 gorilla/websocket 依赖。

全部 131 项公开操作、枚举和响应见 [API](../../docs/API.md)。
