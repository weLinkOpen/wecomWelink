# 文档、SDK 与验证

`docs/reference.json` 是企微公开清单快照，`docs/openapi.json` 为对应规范。不得用个微快照覆盖，也不将内部服务代码或运行数据导入本仓库。

更新清单后：

```bash
python tools/generate_sdk.py
gofmt -w sdk/go/welink/welink.go
python tools/refresh_docs.py
python tools/check_reference.py
```

SDK 方法从同一份清单生成；请求、验签、流和 multipart 传输模板位于 templates。修改传输逻辑应同时更新模板与生成结果，避免下次生成丢失。

```bash
python -m unittest discover -s tests -p test_python.py
python -m unittest discover -s tests -p test_enterprise.py
node --test tests/node.test.mjs tests/enterprise.test.mjs
go -C sdk/go/welink test ./...
go -C examples/go test ./...
javac -encoding UTF-8 --release 11 -d tests/out sdk/java/src/welink/WeLink.java tests/JavaSDKTest.java tests/JavaRouteTest.java examples/java/Quickstart.java
java -cp tests/out JavaSDKTest
java -cp tests/out welink.JavaRouteTest
```

Python/Node/Go/Java 覆盖 128 项普通 HTTP 方法与参数；流接口单独检查 URL、鉴权和 SSE。额外测试原图布尔值、视频多文件、验证码前导零及超长数字 ID。

WebSocket 集成依赖与运行步骤见 [四语言接收示例](../examples/websocket/README.md)和[完整回复案例](../examples/websocket-echo/README.md)。CI 为 Python 3.8/3.12、Node 18/22、Go 1.21、Java 11 及完整 WebSocket 场景提供 7 个检查任务。本地模拟不替代实际部署版本的受控手机联调。
