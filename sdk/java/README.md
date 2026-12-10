# WeLink 企微 Java SDK

JDK 11+，HTTP SDK 不依赖第三方库。复制 `src/welink/WeLink.java`，或直接编译仓库示例；套件未发布到 Maven。

```java
WeLink wx = new WeLink(System.getenv("WELINK_API_KEY"), System.getenv("WELINK_BASE_URL"));
Object result = wx.messagesText(accountId, Map.of("to", ownWxid, "content", "你好"));
Object image = wx.mediaImage(accountId, "cover.jpg", imageBytes, Map.of("original", true));
Object video = wx.mediaVideo(accountId, "clip.mp4", videoBytes,
    Map.of("thumbnail", new WeLink.UploadFile("cover.jpg", imageBytes)));
```

接口 ID 转为小驼峰：`groups.member_changes` → `groupsMemberChanges`。路径参数在前，其他字段用 Map；上传使用文件名和 byte[]。返回值按 JSON 类型为 Map、List、String、BigDecimal、Boolean 或 null。企微 ID 由调用方传 String，不转换为 double。

错误抛出 `WeLink.WeLinkException`，保留 code、status、requestId。默认超时 30 秒，不自动重发写请求。SSE 的 `EventStream` 必须使用 try-with-resources 关闭；`platformUserWebsocket(Map)` 只生成 URL，实际连接见 [Java WebSocket 示例](../../examples/websocket/java)。

```bash
javac -encoding UTF-8 --release 11 -d out sdk/java/src/welink/WeLink.java examples/java/Quickstart.java
java -cp out Quickstart
```

全部 131 项操作、请求和响应见 [API](../../docs/API.md)。
