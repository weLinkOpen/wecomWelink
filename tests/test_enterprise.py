"""Enterprise wire contracts against a local HTTP server, with no real account."""
import sys,json,threading,unittest,urllib.parse
from pathlib import Path
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'sdk/python'))
from welink_wecom import WeLink

class Handler(BaseHTTPRequestHandler):
    received=None
    def log_message(self,*args):pass
    def do_POST(self):
        Handler.received=(self.path,dict(self.headers),self.rfile.read(int(self.headers.get('Content-Length','0'))))
        self.send_response(200);self.send_header('Content-Type','application/json');self.end_headers();self.wfile.write(b'{"code":0,"data":{"ok":true}}')

class EnterpriseTest(unittest.TestCase):
    def setUp(self):
        self.server=ThreadingHTTPServer(('127.0.0.1',0),Handler)
        threading.Thread(target=self.server.serve_forever,daemon=True).start()
        self.wx=WeLink('key_test','http://127.0.0.1:'+str(self.server.server_port))
    def tearDown(self):self.server.shutdown();self.server.server_close()
    def test_multipart_original_and_video_thumbnail(self):
        for original in [True,False]:
            self.wx.media_image('acc_test',file=b'JPEG-fixture',original=original)
            path,headers,body=Handler.received
            self.assertIn('multipart/form-data; boundary=',headers['Content-Type'])
            self.assertIn(('\r\n\r\n'+str(original).lower()+'\r\n').encode(),body)
            self.assertNotIn(b'base64',body)
        self.wx.media_video('acc_test',file=b'video-fixture',thumbnail=b'cover-fixture')
        body=Handler.received[2]
        self.assertIn(b'name="file";',body);self.assertIn(b'name="thumbnail";',body)
        self.assertIn(b'video-fixture',body);self.assertIn(b'cover-fixture',body)
    def test_captcha_and_incremental_fields(self):
        self.wx.account_captcha('acc_test',fields={'code':'012345'})
        self.assertEqual(json.loads(Handler.received[2]),{'fields':{'code':'012345'}})
        self.wx.contacts_external('acc_test',seq='9007199254740993')
        self.assertEqual(json.loads(Handler.received[2])['seq'],'9007199254740993')
    def test_websocket_urls_keep_auth_out_of_query(self):
        for url in [self.wx.platform_user_websocket(cursor='evt_a/b ?'),self.wx.platform_websocket('acc a/b',cursor='evt_test')]:
            self.assertTrue(url.startswith('ws://'))
            self.assertNotIn('key_test',url)
            self.assertNotIn('api_key',url)
        self.assertEqual(urllib.parse.parse_qs(urllib.parse.urlsplit(self.wx.platform_user_websocket(cursor='evt_a/b ?')).query)['cursor'],['evt_a/b ?'])

if __name__=='__main__':unittest.main()
