"""Generate enterprise-only methods from docs/reference.json; no server access."""
import json,re,keyword
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
REF=json.loads((ROOT/'docs/reference.json').read_text(encoding='utf8'))
ENDPOINTS=REF['endpoints']

def snake(v): return re.sub(r'[.\-]', '_',v)
def camel(v,upper=False):
    p=re.split(r'[._\-]',v)
    return (p[0][0].upper()+p[0][1:] if upper else p[0])+''.join(x[0].upper()+x[1:] for x in p[1:])
def q(v):return json.dumps(v,ensure_ascii=False)
def params(e,kind):return [p for p in e.get('params',[]) if p['in']==kind]
def path_expr(path,lang):
    out=[]
    for part in re.split(r'(\{[^}]+\})',path):
        if not part:continue
        if part.startswith('{'):
            name=part[1:-1]
            out.append('urllib.parse.quote(str('+name+'), safe="")' if lang=='py' else 'encodeURIComponent('+camel(name)+')' if lang=='js' else 'url.PathEscape('+camel(name)+')' if lang=='go' else 'pathSegment('+camel(name)+')')
        else:out.append(q(part))
    return ' + '.join(out)
def comment(e):return (e['name']+'。'+e.get('description','')).replace('*/','* /').replace('\r','')

py=[];node={};go=[];java=[]
for e in ENDPOINTS:
    ident=e['id'];method=e['method'];route=e['path'];pp=params(e,'path');qp=params(e,'query');bp=params(e,'body');files=[p for p in bp if p['type']=='file'];fields=[p for p in bp if p['type']!='file'];ws=e.get('websocket',False);sse=e.get('streaming',False) and not ws
    # Python: actual named arguments, no conversion of IDs to numbers.
    signature=['self']+[p['name']+': str' for p in pp]
    rest=qp+bp
    if rest:signature+=['*']+[p['name']+': Any'+('' if p.get('required') else ' = None') for p in sorted(rest,key=lambda p:not p.get('required'))]
    doc=comment(e)+'\n\n'+method+' /v1'+route
    py+=['    def '+snake(ident)+'('+', '.join(signature)+') -> Any:', '        """'+doc.replace('"""', '\\"\\"\\"').replace('\n','\n        ')+'\n        """']
    path=path_expr(route,'py');query='{'+', '.join(q(p['name'])+': '+p['name'] for p in qp)+'}'
    if ws:py+=['        return self.websocket_url('+path+', '+query+')']
    elif sse:py+=['        return self._stream_events(self._query_path('+path+', '+query+'))']
    elif files:
        extra='{'+', '.join(q(p['name'])+': '+p['name'] for p in files if p['name']!='file')+'}'
        form='{'+', '.join(q(p['name'])+': '+p['name'] for p in fields)+'}'
        py+=['        return self.upload('+path+', file, filename='+('filename' if any(p['name']=='filename' for p in fields) else 'None')+', fields='+form+', files='+extra+')']
    else:
        body='{'+', '.join(q(p['name'])+': '+p['name'] for p in bp)+'}' if bp else 'None'
        py+=['        return self.call('+q(method)+', '+path+', query='+query+', body='+body+')']
    py+=['']
    # JavaScript: namespaced methods and explicit query/body filtering.
    group,name=ident.split('.',1);args=[camel(p['name']) for p in pp]+(['file'] if files else [])+(['opts = {}'] if qp or fields or len(files)>1 or sse else [])
    chunk=['    /** '+comment(e).replace('\n','\n     * ')+'\n     * '+method+' /v1'+route+' */', '    '+camel(name)+'('+', '.join(args)+') {']
    path=path_expr(route,'js');query='pick(opts, '+q([p['name'] for p in qp])+')'
    if ws:chunk+=['      return self.websocketUrl('+path+', '+query+')']
    elif sse:chunk+=['      return self.streamEvents(queryPath('+path+', '+query+'), opts)']
    elif files:chunk+=['      return self.upload('+path+', file, { filename: opts.filename, fields: pick(opts, '+q([p['name'] for p in fields])+'), files: pick(opts, '+q([p['name'] for p in files if p['name']!='file'])+') })']
    else:
        body='pick(opts, '+q([p['name'] for p in bp])+')' if bp else 'undefined'
        chunk+=['      return self.call('+q(method)+', '+path+', { query: '+query+', body: '+body+' })'] if qp or bp else ['      return self.call('+q(method)+', '+path+')']
    chunk+=['    },'];node.setdefault(group,[]).extend(chunk)
    # Go: callers keep JSON values as strings/maps and file content as bytes.
    args=['ctx context.Context']+[camel(p['name'])+' string' for p in pp]
    if files:args+=['filename string','file []byte']
    opts=bool(qp or fields or len(files)>1)
    if opts:args+=['args M']
    if ws:args=[camel(p['name'])+' string' for p in pp]+['args M']
    if sse:args=['ctx context.Context']+[camel(p['name'])+' string' for p in pp]+['options ...M']
    rt='string' if ws else '(*EventStream, error)' if sse else '(json.RawMessage, error)'
    go+=['// '+camel(ident,True)+' '+comment(e).replace('\n','\n// ')+'\n// '+method+' /v1'+route,'func (c *Client) '+camel(ident,True)+'('+', '.join(args)+') '+rt+' {']
    path=path_expr(route,'go');keys=lambda ps: 'take(args, '+', '.join(q(p['name']) for p in ps)+')' if ps else 'nil'
    if ws:go+=['return c.WebSocketURL('+path+', '+keys(qp)+')']
    elif sse:
        if qp:go+=['var args M; if len(options)>0 { args=options[0] }']
        go+=['return c.streamEvents(ctx, withQuery('+path+', '+keys(qp)+'))']
    elif files:go+=['return c.UploadFiles(ctx, '+path+', filename, file, '+keys(fields)+', uploadFiles('+('args' if opts else 'nil')+'))']
    else:go+=['return c.Call(ctx, '+q(method)+', '+path+', '+keys(qp)+', '+keys(bp)+')']
    go+=['}','']
    # Java: Map arguments retain nested objects, booleans, and decimal ID strings.
    args=['String '+camel(p['name']) for p in pp]
    if files:args+=['String filename','byte[] file']
    if opts:args+=['Map<String, Object> args']
    rt='String' if ws else 'EventStream' if sse else 'Object'
    java+=['    /** '+comment(e).replace('\n','\n     * ')+'\n     * '+method+' /v1'+route+' */','    public '+rt+' '+camel(ident)+'('+', '.join(args)+') {']
    path=path_expr(route,'java');keys=lambda ps:'take(args, '+', '.join(q(p['name']) for p in ps)+')' if ps else 'null'
    if ws:java+=['        return websocketUrl('+path+', '+keys(qp)+');']
    elif sse:java+=['        return streamEvents(withQuery('+path+', '+keys(qp)+'));']
    elif files:java+=['        return uploadFiles('+path+', filename, file, '+keys(fields)+', '+('args' if opts else 'null')+');']
    else:java+=['        return call('+q(method)+', '+path+', '+keys(qp)+', '+keys(bp)+');']
    java+=['    }','']
    if sse and opts:
        java+=['    public EventStream '+camel(ident)+'('+', '.join('String '+camel(p['name']) for p in pp)+') { return '+camel(ident)+'('+', '.join([camel(p['name']) for p in pp]+['Map.of()'])+'); }','']

for lang,dest,body in [('python','sdk/python/welink_wecom/__init__.py','\n'.join(py)),('node','sdk/node/welink.js','\n'.join('  self.'+g+' = {\n'+'\n'.join(chunks)+'\n  }' for g,chunks in node.items())),('go','sdk/go/welink/welink.go','\n'.join(go)),('java','sdk/java/src/welink/WeLink.java','\n'.join(java))]:
    source=(ROOT/('tools/templates/'+lang+'.txt')).read_text(encoding='utf8')
    source=source.replace('    # GENERATED_METHODS' if lang=='python' else '    // GENERATED_METHODS' if lang=='java' else '// GENERATED_METHODS',body)
    p=ROOT/dest;p.parent.mkdir(parents=True,exist_ok=True)
    source='\n'.join(line.rstrip() for line in source.splitlines()).rstrip()+'\n'
    with p.open('w',encoding='utf8',newline='\n') as f:f.write(source)
print('Generated four enterprise SDKs for %d operations'%len(ENDPOINTS))
