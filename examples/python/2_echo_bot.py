# -*- coding: utf-8 -*-
"""Webhook 签名与 /ping 回复演示：仅处理配置的企微实例和会话。

需要 WELINK_ACCOUNT_ID、WELINK_CHAT_ID、WELINK_WEBHOOK_SECRET。
内存去重不跨重启，可靠消费请使用 examples/websocket-echo 完整案例。

演示事件回调怎么收、怎么验签、怎么回消息。
标准库起的服务，生产上请换成你自己的框架。

    python 2_echo_bot.py          # 监听 0.0.0.0:9000
然后在控制台把实例的 Webhook 地址填成 http://你的地址:9000/hook
"""
import json
import os
import sys
from http.server import BaseHTTPRequestHandler, HTTPServer

sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', '..', 'sdk', 'python'))
from welink_wecom import WeLink, verify_webhook

wx = WeLink(api_key=os.environ["WELINK_API_KEY"], base_url=os.environ["WELINK_BASE_URL"])
SECRET = os.environ["WELINK_WEBHOOK_SECRET"]
ACCOUNT_ID = os.environ["WELINK_ACCOUNT_ID"]
CHAT_ID = os.environ["WELINK_CHAT_ID"]
SEEN = set()  # 演示用内存去重；重启后可靠恢复请使用完整 WebSocket 案例


class Hook(BaseHTTPRequestHandler):
    def do_POST(self):
        raw = self.rfile.read(int(self.headers.get("Content-Length", 0)))

        # 先验签再干活。没设密钥就没有这个头，那就没得验。
        signature = self.headers.get("X-WeLink-Signature") or self.headers.get("X-Orbit-Signature", "")
        if SECRET and not verify_webhook(SECRET, raw, signature):
            self.send_response(403)
            self.end_headers()
            return

        # 先回 2xx，再处理。平台只等 5 秒，重活要扔进队列。
        self.send_response(200)
        self.end_headers()
        self.wfile.write(b"ok")

        try:
            self.handle_event(json.loads(raw))
        except Exception as e:  # 处理失败也不能让回调挂掉
            print("处理事件出错：", e)

    def handle_event(self, event):
        if event.get("type") != "message.received" or event.get("account_id") != ACCOUNT_ID:
            return
        msg = event.get("data") or {}

        # 自己发的不要回，不然两边会一直聊下去。
        if msg.get("self") is not False or msg.get("type") != "text" or msg.get("chat_id") != CHAT_ID or msg.get("text") != "/ping":
            return

        event_id = event.get("event_id")
        if not event_id or event_id in SEEN: return
        if len(SEEN) >= 10000: raise RuntimeError("演示去重容量已满，请改用持久化案例")
        SEEN.add(event_id)  # 发送结果不确定时也不盲目重发
        print("收到测试命令，event_id:", event_id)
        wx.messages_text(event["account_id"], to=msg["chat_id"],
                        content="pong")

    def log_message(self, *args):
        pass  # 默认的访问日志太吵


if __name__ == "__main__":
    print("等事件中，Webhook 地址填 http://<你的地址>:9000/hook")
    HTTPServer(("0.0.0.0", 9000), Hook).serve_forever()
