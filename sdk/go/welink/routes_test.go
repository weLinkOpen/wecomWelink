package welink

import (
	"context"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"net/http/httptest"
	"net/url"
	"os"
	"reflect"
	"regexp"
	"strings"
	"testing"
)

func TestAllEnterpriseHTTPRoutes(t *testing.T) {
	raw, err := os.ReadFile("../../../docs/reference.json")
	if err != nil {
		t.Fatal(err)
	}
	var ref struct {
		Endpoints []struct {
			ID, Method, Path string
			Streaming        bool
			Params           []struct{ Name, In, Type string }
		}
	}
	if err = json.Unmarshal(raw, &ref); err != nil {
		t.Fatal(err)
	}
	var gotMethod, gotPath string
	var query url.Values
	var body M
	var form url.Values
	var uploaded map[string]string
	server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		gotMethod, gotPath = r.Method, r.URL.EscapedPath()
		query = r.URL.Query()
		body = nil
		form = nil
		uploaded = nil
		if strings.HasPrefix(r.Header.Get("Content-Type"), "multipart/") {
			if err := r.ParseMultipartForm(1 << 20); err != nil {
				t.Error(err)
			}
			defer r.MultipartForm.RemoveAll()
			form = r.MultipartForm.Value
			uploaded = map[string]string{}
			for key, files := range r.MultipartForm.File {
				f, err := files[0].Open()
				if err != nil {
					t.Error(err)
					continue
				}
				data, _ := io.ReadAll(f)
				f.Close()
				uploaded[key] = string(data)
			}
		} else if r.Body != nil {
			_ = json.NewDecoder(r.Body).Decode(&body)
		}
		w.Header().Set("Content-Type", "application/json")
		fmt.Fprint(w, `{"code":0,"data":{"ok":true}}`)
	}))
	defer server.Close()
	wx := New("key_test", server.URL)
	sep := regexp.MustCompile(`[._-]`)
	for _, e := range ref.Endpoints {
		if e.Streaming {
			continue
		}
		t.Run(e.ID, func(t *testing.T) {
			words := sep.Split(e.ID, -1)
			for i := range words {
				words[i] = strings.ToUpper(words[i][:1]) + words[i][1:]
			}
			fn := reflect.ValueOf(wx).MethodByName(strings.Join(words, ""))
			if !fn.IsValid() {
				t.Fatal("missing SDK method")
			}
			args := []reflect.Value{reflect.ValueOf(context.Background())}
			opts := M{}
			path := e.Path
			upload := false
			for _, p := range e.Params {
				var value any = "fixture"
				switch p.Type {
				case "boolean":
					value = false
				case "integer":
					value = 0
				case "array":
					value = []string{"a", "b"}
				case "object", "any":
					value = M{"fixture": true}
				case "file":
					value = []byte("file-fixture")
				}
				if p.In == "path" {
					args = append(args, reflect.ValueOf("a/b ?"))
					path = strings.ReplaceAll(path, "{"+p.Name+"}", url.PathEscape("a/b ?"))
				} else {
					opts[p.Name] = value
				}
				if p.Name == "file" && p.Type == "file" {
					upload = true
				}
			}
			if upload {
				args = append(args, reflect.ValueOf("fixture.bin"), reflect.ValueOf([]byte("file-fixture")))
			}
			if len(args) < fn.Type().NumIn() {
				args = append(args, reflect.ValueOf(opts))
			}
			result := fn.Call(args)
			if !result[1].IsNil() {
				t.Fatal(result[1].Interface())
			}
			if gotMethod != e.Method || gotPath != "/v1"+path {
				t.Fatalf("wire route=%s %s", gotMethod, gotPath)
			}
			for _, p := range e.Params {
				if p.In == "path" {
					continue
				}
				value := opts[p.Name]
				if p.Type == "file" {
					if uploaded[p.Name] != "file-fixture" {
						t.Fatal("lost multipart file", p.Name)
					}
					continue
				}
				if p.In == "query" {
					if query.Get(p.Name) == "" {
						t.Fatal("lost query", p.Name)
					}
				} else if upload {
					if form.Get(p.Name) != fmt.Sprint(value) {
						t.Fatal("lost multipart value", p.Name, form)
					}
				} else if fmt.Sprint(body[p.Name]) != fmt.Sprint(value) {
					t.Fatal("lost JSON value", p.Name, body)
				}
			}
		})
	}
	if got := wx.PlatformUserWebsocket(M{"cursor": "evt_a/b ?"}); !strings.HasPrefix(got, "ws://") || strings.Contains(got, "key_test") {
		t.Fatal("invalid WebSocket URL", got)
	}
}
