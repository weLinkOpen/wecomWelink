/**
 * Webhook 签名与 /ping 演示：仅处理配置的实例和数字会话 ID。
 *
 * 演示事件回调怎么收、怎么验签、怎么回消息。用的是内置 http，
 * 生产上换成 express / koa 都一样，关键是别先把 body 解析掉。
 *
 *   node 2-echo-bot.mjs        # 监听 0.0.0.0:9000
 * 然后在控制台把实例的 Webhook 地址填成 http://你的地址:9000/hook
 */
import { createServer } from 'node:http'

import { WeLink, verifyWebhook } from '../../sdk/node/welink.js'

const wx = new WeLink({
  apiKey: process.env.WELINK_API_KEY,
  baseUrl: process.env.WELINK_BASE_URL,
})
const SECRET = process.env.WELINK_WEBHOOK_SECRET
const ACCOUNT = process.env.WELINK_ACCOUNT_ID, CHAT = process.env.WELINK_CHAT_ID
if (!SECRET || !ACCOUNT || !CHAT) throw new Error('请设置 WELINK_WEBHOOK_SECRET、WELINK_ACCOUNT_ID、WELINK_CHAT_ID')
const seen=new Set() // 演示用；重启可靠恢复使用完整案例

createServer(async (req, res) => {
  if (req.method !== 'POST') {
    res.writeHead(405).end()
    return
  }

  // 原始字节，验签要用。不能先 JSON.parse 再 stringify。
  const chunks = []
  for await (const chunk of req) chunks.push(chunk)
  const raw = Buffer.concat(chunks)

  const signature = req.headers['x-welink-signature'] || req.headers['x-orbit-signature'] || ''
  if (SECRET && !verifyWebhook(SECRET, raw, signature)) {
    res.writeHead(403).end()
    return
  }

  // 先回 2xx，再处理。平台只等 5 秒。
  res.writeHead(200).end('ok')

  try {
    await handle(JSON.parse(raw.toString('utf8')))
  } catch (e) {
    console.error('处理事件出错：', e.message)
  }
}).listen(9000, () => console.log('等事件中，Webhook 地址填 http://<你的地址>:9000/hook'))

async function handle(event) {
  if (event.type !== 'message.received' || event.account_id !== ACCOUNT) return
  const msg = event.data || {}

  // 自己发的不要回，不然两边会一直聊下去。
  if (msg.self !== false || msg.type !== 'text' || msg.chat_id !== CHAT || msg.text !== '/ping') return
  if (!event.event_id || seen.has(event.event_id)) return
  if (seen.size>=10000) throw new Error('演示去重容量已满，请改用持久化案例')
  seen.add(event.event_id)

  // 群消息里 from 是群，说话的人是 sender。回到 chat_id 就对了。
  console.log('收到测试命令，event_id:', event.event_id)
  await wx.messages.text(event.account_id, { to: msg.chat_id, content: 'pong' })
}
