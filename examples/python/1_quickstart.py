"""企业微信：已有实例自聊，或创建实例后扫码/验证码登录。"""
import os,sys,time,base64,re
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[2]/'sdk/python'))
from welink_wecom import WeLink

wx=WeLink(api_key=os.environ['WELINK_API_KEY'],base_url=os.environ['WELINK_BASE_URL'])
account_id=os.environ.get('WELINK_ACCOUNT_ID')
if not account_id:
    account_id=wx.account_create(proxy=os.environ['WELINK_PROXY'],platform='wecom',name='企微接入自检')['account_id']
    print('保存此实例 ID，下次设置 WELINK_ACCOUNT_ID：',account_id)
account=wx.account_get(account_id)
if account.get('status')!='online':
    code=wx.account_qrcode(account_id)
    target=Path('welink-login.png')
    target.write_bytes(base64.b64decode(code['qrcode'].split(',',1)[1]))
    print('使用企业微信扫描：',target.resolve())
    deadline=time.monotonic()+300
    while time.monotonic()<deadline:
        status=wx.account_login_status(account_id)
        print(status.get('status'),status.get('notice',''))
        if status.get('status')=='online':break
        if status.get('status') in ['expired','cancelled','offline']:
            raise SystemExit('本次扫码已结束；保留实例 ID，确认原因后重新运行')
        if status.get('status')=='verify':
            value=input('输入手机提示的六位验证码（保留前导零）：').strip()
            if not re.fullmatch(r'[0-9]{6}',value):raise SystemExit('验证码应为六位数字')
            wx.account_captcha(account_id,fields={'code':value})
        time.sleep(3)
    else:raise SystemExit('等待登录超时，请在控制台核对状态')
account=wx.account_get(account_id)
own=(account.get('profile') or {}).get('wxid')
if account.get('status')!='online' or not own:raise SystemExit('未确认实例在线或未获取到自己的成员 ID')
print(wx.messages_text(account_id,to=own,content='Hello from WeLink 企微'))
