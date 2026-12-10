/** 使用已有在线企微实例，向自己发送一条消息。扫码完整流程见 Python 示例。 */
import { WeLink } from '../../sdk/node/welink.js'
const wx=new WeLink({apiKey:process.env.WELINK_API_KEY,baseUrl:process.env.WELINK_BASE_URL})
const accountId=process.env.WELINK_ACCOUNT_ID
if (!accountId) throw new Error('先在控制台扫码登录，并设置 WELINK_ACCOUNT_ID')
const account=await wx.account.get(accountId)
const own=account.profile?.wxid
if (account.status!=='online'||!own) throw new Error('未确认实例在线或未获取到自己的成员 ID')
console.log(await wx.messages.text(accountId,{to:own,content:'Hello from WeLink 企微'}))
