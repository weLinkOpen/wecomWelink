"""Generate readable enterprise API, event and error docs from the snapshot."""
import json,html
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
R=json.loads((ROOT/'docs/reference.json').read_text(encoding='utf8'))

def write_utf8(path,text):
    with path.open('w',encoding='utf8',newline='\n') as f:f.write(text.rstrip()+'\n')

def cell(v):return str(v).replace('|','\\|').replace('\n','<br>')
def fields(rows):
    return '\n'.join(['| 字段 | 类型 | 说明 |','| --- | --- | --- |']+['| `%s` | %s | %s |'%(cell(x['name']),cell(x['type']),cell(x.get('note',x.get('description','')))) for x in rows])
def json_block(v):return '```json\n'+json.dumps(v,ensure_ascii=False,indent=2)+'\n```'
def type_note(p):
    note=p.get('description','')
    values=p.get('enum',[])
    meanings=p.get('enum_descriptions',{})
    if values:note+='；取值：'+'；'.join('`%s` %s'%(v,meanings.get(str(v),'')) for v in values)
    return note
def schema_rows(node,path='',required=False):
    out=[]
    if not isinstance(node,dict):return out
    if path:out.append({'name':path,'type':node.get('type','object'),'description':node.get('description','')+('；取值：'+', '.join(map(str,node['enum'])) if node.get('enum') else '')})
    properties=node.get('properties',{})
    children=properties.items() if isinstance(properties,dict) else ((p['name'],p) for p in properties)
    for name,child in children:out.extend(schema_rows(child,path+'.'+name if path else name))
    if node.get('items'):out.extend(schema_rows(node['items'],path+'[]'))
    for key in ['oneOf','anyOf','allOf']:
        for i,child in enumerate(node.get(key,[])):out.extend(schema_rows(child,path+'（分支%d）'%(i+1)))
    return out

intro='四语言 SDK 均由企微公开清单生成；ID 使用字符串，文件使用 multipart/form-data。接口说明不代表所有操作已做过真实账号验收，请保留各接口列出的限制。'
parts=['# 企业微信 API 接口参考',intro,
       '[首页](../README.md) · [快速开始](QUICKSTART.md) · [消息与媒体](MEDIA.md) · [Webhook](WEBHOOK.md) · [WebSocket](WEBSOCKET.md) · [错误码](ERRORS.md)',
       '共 **%d 项操作**，其中 %d 项普通 HTTP、%d 项流式入口。统一前缀 `/v1`，使用 `Authorization: Bearer <API_KEY>`。'%(len(R['endpoints']),sum(not e.get('streaming') for e in R['endpoints']),sum(bool(e.get('streaming')) for e in R['endpoints'])),
       '## 统一响应',json_block({'code':0,'message':'ok','data':{},'request_id':'req_example'}),
       '普通接口返回业务内容 `data`；错误时同时核对 HTTP 状态、`code` 和 `request_id`。WebSocket/SSE 返回事件流，不是普通 JSON 响应。写请求超时可能已执行，SDK 不会自动重发。']
groups={}
for e in R['endpoints']:groups.setdefault(e['group'],[]).append(e)
parts+=['## 目录','\n'.join('- [%s](#group-%d) · %d 项'%(g,i,len(es)) for i,(g,es) in enumerate(groups.items()))]
for i,(group,entries) in enumerate(groups.items()):
    parts+=['<a id="group-%d"></a>\n\n## %s'%(i,group), '\n'.join('- [`%s` · %s](#%s)'%(e['id'],e['name'],e['id'].replace('.','-')) for e in entries)]
    for e in entries:
        parts+=['<a id="%s"></a>\n\n### %s · `%s`'%(e['id'].replace('.','-'),e['name'],e['id']), '`%s /v1%s`'%(e['method'],e['path']),e.get('description','')]
        if e.get('cache_advice'):parts+=['**缓存建议：** '+e['cache_advice']]
        if e.get('caution'):parts+=['**调用限制：** '+e['caution']]
        ps=e.get('params',[])
        parts+=['#### 请求参数']
        parts+=['\n'.join(['| 参数 | 位置 | 类型 | 必填 | 说明 |','| --- | --- | --- | --- | --- |']+['| `%s` | %s | %s | %s | %s |'%(cell(p['name']),p['in'],p['type'],'是' if p.get('required') else '否',cell(type_note(p))) for p in ps])] if ps else ['无需业务参数。']
        nested=[]
        for p in ps:
            if p.get('schema'):nested+=schema_rows(p['schema'],p['name'])
        if nested:parts+=['<details><summary>展开嵌套请求字段与类型</summary>\n\n'+fields(nested)+'\n\n</details>']
        parts+=['#### 响应参数',e.get('response_note','')]
        rows=schema_rows(e.get('response_schema',{})) or e.get('response_fields',[])
        if rows:parts+=['<details><summary>展开 data 响应字段（%d 项）</summary>\n\n%s\n\n</details>'%(len(rows),fields(rows))]
        elif e.get('streaming'):parts+=['见 [WebSocket](WEBSOCKET.md) 与[事件信封](WEBHOOK.md#报文结构)。']
        else:parts+=['操作结果随 `data` 返回，完整结构见 [OpenAPI](openapi.json)。']
        ex=e.get('example') or {}
        if ex.get('request') is not None and not any(p['type']=='file' for p in ps):parts+=['<details><summary>请求示例</summary>\n\n'+json_block(ex['request'])+'\n\n</details>']
        if ex.get('response') is not None:parts+=['<details><summary>响应示例</summary>\n\n'+json_block(ex['response'])+'\n\n</details>']
full='\n\n'.join(p for p in parts if p)+'\n'
index=full.split('<a id="group-0">')[0]
directory=ROOT/'docs/api';directory.mkdir(exist_ok=True)
for i,(group,entries) in enumerate(groups.items()):
    filename='%02d-%s.md'%(i+1,entries[0]['id'].split('.')[0])
    start=full.index('<a id="group-%d">'%i)
    end=full.index('<a id="group-%d">'%(i+1)) if i+1<len(groups) else len(full)
    content=full[start:end].replace('](openapi.json)','](../openapi.json)').replace('](WEBSOCKET.md)','](../WEBSOCKET.md)').replace('](WEBHOOK.md#','](../WEBHOOK.md#')
    write_utf8(directory/filename,'[接口目录](../API.md) · [首页](../../README.md)\n\n'+content)
    index+='<a id="group-%d"></a>\n\n## %s\n\n'%(i,group)
    for e in entries:
        anchor=e['id'].replace('.','-')
        index+='<a id="%s"></a>\n\n**[%s · %s](api/%s#%s)**\n\n`%s /v1%s`\n\n'%(anchor,e['id'],e['name'],filename,anchor,e['method'],e['path'])
write_utf8(ROOT/'docs/API.md',index)

ev=R['events'];parts=['# 企业微信事件回调','[首页](../README.md) · [WebSocket](WEBSOCKET.md) · [接口参考](API.md)',
    '## 接入顺序','1. 在控制台创建 Webhook 配置，并绑定到实例；或选择 WebSocket。\n2. 使用原始请求体校验 Webhook 签名，再解析 JSON。\n3. 以 event_id 去重，持久化后快速返回 2xx，业务处理放入队列。\n4. 消息与事件先记录，投递失败或熔断不表示事件不存在。Webhook 重试不计入每日主动接口调用次数。',
    '## 请求头',fields(ev['headers']),
    '新接入使用 `X-WeLink-*`。兼容旧版本时可读取 `X-Orbit-*`，密钥和验签算法保持一致。',
    '## 报文结构',fields(ev['envelope']),
    '## 验签','签名为 `sha256=` 加上 HMAC-SHA256（密钥、原始请求字节）的小写十六进制。不要解析后重新序列化 JSON。',
    '```python\nfrom welink_wecom import verify_webhook\nvalid = verify_webhook(secret, raw_body, signature)\n```',
    '## 事件类型','| 类型 | 名称 | 触发条件 |\n| --- | --- | --- |\n'+'\n'.join('| `%s` | %s | %s |'%(e['type'],cell(e['name']),cell(e['when'])) for e in ev['events']),
    '## 消息公共字段',fields(ev['message']['common']),
    '## 消息类型','| type | 名称 | 附带对象 |\n| --- | --- | --- |\n'+'\n'.join('| `%s` | %s | %s |'%(e['kind'],e['name'],e.get('carries','')) for e in ev['message']['kinds'])]
for obj in ev['message']['objects']:
    parts+=['## %s：%s'%(obj['name'],obj['title']),obj.get('note',''),fields(obj['fields'])]
    if obj.get('example'):parts+=[json_block(obj['example'])]
parts+=['## 关联与重复','`event_id` 用于投递去重；`message_id` 用于业务消息关联。重复事件不应重复执行回复、开卡或其他写操作。引用关系以 `quoted.message_id` 关联，不靠正文猜测；不同实例的可见历史和媒体令牌不能混用。',
    '## 轮询与 SSE','轮询保留 `next_cursor`，只有完成处理后才落盘。空页不得清空上次游标。SSE 仅用于实时消费，不承诺断线补发；需要回放时使用账号级 WebSocket 与其 cursor，或在保留范围内查询事件列表。']
write_utf8(ROOT/'docs/WEBHOOK.md','\n\n'.join(p for p in parts if p)+'\n')
rows=['# 企微平台错误码','HTTP 状态与业务 code 都要判断。以下是当前企微平台公开错误，不是微信官方错误码全集，也不是个微协议错误码。SDK 异常保留 HTTP 状态、code 与 request_id。',
    R['errors']['description'],
    '| code | HTTP | 名称 | 说明 |\n| --- | --- | --- | --- |\n'+'\n'.join('| `%s` | %s | %s | %s |'%(e['code'],e['http_status'],e['name'],cell(e['message'])) for e in R['errors']['items']),
    '## 超时与重试','SDK 普通请求默认 30 秒超时，不会自动重发。发送消息等写操作超时后可能已经执行，应先核对消息/调用记录；不要使用新的幂等标识盲目重试。HTTP 429 的频率限制和每日调用封禁按具体错误说明处理；Webhook 投递与重试不占主动接口次数。']
write_utf8(ROOT/'docs/ERRORS.md','\n\n'.join(rows)+'\n')
print('Generated enterprise API, response parameters, callbacks and errors')
