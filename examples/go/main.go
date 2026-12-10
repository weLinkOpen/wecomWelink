// 使用已有在线企微实例，向当前企微自己发送消息。
package main

import (
	"context"
	"encoding/json"
	"fmt"
	"github.com/weLinkOpen/wecomWelink/sdk/go/welink"
	"os"
)

func main() {
	wx := welink.New(os.Getenv("WELINK_API_KEY"), os.Getenv("WELINK_BASE_URL"))
	id := os.Getenv("WELINK_ACCOUNT_ID")
	if id == "" {
		panic("请先设置 WELINK_ACCOUNT_ID，并在控制台扫码登录")
	}
	ctx := context.Background()
	raw, err := wx.AccountGet(ctx, id)
	if err != nil {
		panic(err)
	}
	var account struct {
		Status  string `json:"status"`
		Profile struct {
			WXID string `json:"wxid"`
		} `json:"profile"`
	}
	if err = json.Unmarshal(raw, &account); err != nil {
		panic(err)
	}
	if account.Status != "online" || account.Profile.WXID == "" {
		panic("未确认企微实例在线")
	}
	out, err := wx.MessagesText(ctx, id, welink.M{"to": account.Profile.WXID, "content": "Hello from WeLink 企微"})
	if err != nil {
		panic(err)
	}
	fmt.Println(string(out))
}
