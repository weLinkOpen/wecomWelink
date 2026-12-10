import welink.WeLink;
import java.util.Map;
/** 使用已有在线企微实例，向自己发送消息。 */
public class Quickstart {
 public static void main(String[] args) {
  WeLink wx=new WeLink(System.getenv("WELINK_API_KEY"),System.getenv("WELINK_BASE_URL"));
  String id=System.getenv("WELINK_ACCOUNT_ID");if(id==null||id.isEmpty())throw new IllegalArgumentException("请设置 WELINK_ACCOUNT_ID");
  Map<?,?> account=(Map<?,?>)wx.accountGet(id);Map<?,?> profile=(Map<?,?>)account.get("profile");
  if(!"online".equals(account.get("status"))||profile==null||profile.get("wxid")==null)throw new IllegalStateException("未确认企微实例在线");
  System.out.println(wx.messagesText(id,Map.of("to",String.valueOf(profile.get("wxid")),"content","Hello from WeLink 企微")));
 }
}
