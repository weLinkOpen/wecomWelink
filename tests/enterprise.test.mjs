import test from 'node:test'
import assert from 'node:assert/strict'
import { createServer } from 'node:http'
import { once } from 'node:events'
import { WeLink } from '../sdk/node/welink.js'

test('企微上传、验证码、超长数字 ID 和 WebSocket 地址', async () => {
  let captured
  const server=createServer(async(req,res)=>{
    const chunks=[];for await (const chunk of req) chunks.push(chunk)
    captured={path:req.url,headers:req.headers,body:Buffer.concat(chunks)}
    res.writeHead(200,{'content-type':'application/json'});res.end('{"code":0,"data":{"ok":true}}')
  })
  server.listen(0,'127.0.0.1');await once(server,'listening')
  try {
    const wx=new WeLink({apiKey:'key_test',baseUrl:`http://127.0.0.1:${server.address().port}`})
    await wx.media.image('acc_test',Buffer.from('image-fixture'),{original:true})
    assert.match(captured.headers['content-type'],/multipart\/form-data/)
    assert.match(captured.body.toString(),/\r\n\r\ntrue\r\n/)
    await wx.media.video('acc_test',Buffer.from('video-fixture'),{thumbnail:Buffer.from('cover-fixture')})
    assert.match(captured.body.toString(),/name="thumbnail"/);assert.match(captured.body.toString(),/cover-fixture/)
    await wx.account.captcha('acc_test',{fields:{code:'012345'}})
    assert.equal(JSON.parse(captured.body).fields.code,'012345')
    await wx.messages.text('acc_test',{to:'9007199254740993',content:'test',is_group:false})
    assert.equal(JSON.parse(captured.body).to,'9007199254740993');assert.equal(JSON.parse(captured.body).is_group,false)
    const url=wx.platform.userWebsocket({cursor:'evt_a/b ?'})
    assert.equal(new URL(url).searchParams.get('cursor'),'evt_a/b ?');assert.ok(!url.includes('key_test'))
  } finally {server.closeAllConnections();await new Promise(resolve=>server.close(resolve))}
})
