package welink;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * WeLink —— 企业微信 HTTP API 客户端。
 *
 * <pre>
 * WeLink wx = new WeLink("key_xxx", "https://api.example.com");
 * wx.messagesText("acc_xxx", Map.of("to", "1688855000000001", "content", "你好"));
 * </pre>
 *
 * 每个方法对应一个接口，返回的是响应里 data 字段的内容：JSON 对象是
 * {@code Map<String,Object>}，数组是 {@code List<Object>}，其余是
 * String / BigDecimal / Boolean / null。
 *
 * 调用失败抛 {@link WeLinkException}，上面带平台错误码和 requestId。
 *
 * 不依赖任何第三方库，JDK 11 以上即可。
 *
 * 接口方法按接口清单整理；请求、验签和事件流逻辑在本文件维护。
 */
public class WeLink {

    private final String apiKey;
    private final String baseUrl;
    private final HttpClient http;
    private final Duration timeout;

    public WeLink(String apiKey, String baseUrl) {
        this(apiKey, baseUrl, Duration.ofSeconds(30));
    }

    public WeLink(String apiKey, String baseUrl, Duration timeout) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalArgumentException("apiKey 不能为空");
        }
        if (baseUrl == null || baseUrl.isEmpty()) {
            throw new IllegalArgumentException("baseUrl 不能为空，填你拿到的服务地址");
        }
        this.timeout = timeout;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.http = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    /** 一次失败的调用。 */
    public static class WeLinkException extends RuntimeException {
        public final int code;
        public final String requestId;
        public final int status;

        public WeLinkException(int code, String message, String requestId, int status) {
            super("[" + code + "] " + message);
            this.code = code;
            this.requestId = requestId;
            this.status = status;
        }
    }

    /**
     * 校验事件回调的签名。
     *
     * 必须拿原始请求体来算 —— 先反序列化再重新序列化，字段顺序和空格都会变，
     * 算出来的签名就对不上了。
     */
    public static boolean verifyWebhook(String secret, byte[] body, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            StringBuilder hex = new StringBuilder("sha256=");
            for (byte b : mac.doFinal(body)) {
                hex.append(String.format("%02x", b));
            }
            byte[] want = hex.toString().getBytes(StandardCharsets.UTF_8);
            byte[] got = (signature == null ? "" : signature).getBytes(StandardCharsets.UTF_8);
            if (want.length != got.length) {
                return false;
            }
            int diff = 0;
            for (int i = 0; i < want.length; i++) {
                diff |= want[i] ^ got[i];
            }
            return diff == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** 直接调用一个接口。清单里还没有的新接口可以用它。 */
    public Object call(String method, String path, Map<String, Object> query, Map<String, Object> body) {
        StringBuilder target = new StringBuilder(baseUrl).append("/v1").append(path);
        if (query != null && !query.isEmpty()) {
            StringBuilder q = new StringBuilder();
            for (Map.Entry<String, Object> entry : query.entrySet()) {
                Object value = entry.getValue();
                if (value == null || "".equals(value)) {
                    continue;
                }
                Iterable<?> values = value instanceof Iterable ? (Iterable<?>) value : java.util.Collections.singletonList(value);
                for (Object one : values) {
                    if (one == null) continue;
                    if (q.length() > 0) q.append('&');
                    q.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8)).append('=')
                            .append(URLEncoder.encode(String.valueOf(one), StandardCharsets.UTF_8));
                }
            }
            if (q.length() > 0) {
                target.append('?').append(q);
            }
        }

        HttpRequest.BodyPublisher payload = HttpRequest.BodyPublishers.noBody();
        boolean hasBody = false;
        if (body != null) {
            // 没填的参数不发出去，免得把服务端的默认值覆盖掉。
            Map<String, Object> clean = new LinkedHashMap<>();
            for (Map.Entry<String, Object> entry : body.entrySet()) {
                if (entry.getValue() != null) {
                    clean.put(entry.getKey(), entry.getValue());
                }
            }
            payload = HttpRequest.BodyPublishers.ofString(Json.write(clean), StandardCharsets.UTF_8);
            hasBody = true;
        }

        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(target.toString()))
                .timeout(timeout)
                .header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json")
                .method(method, payload);
        if (hasBody) {
            builder.header("Content-Type", "application/json");
        }

        HttpResponse<String> response;
        try {
            response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeLinkException(0, "请求已中断", "", 0);
        } catch (IOException e) {
            throw new WeLinkException(0, "连不上服务：" + e.getMessage(), "", 0);
        }

        Object parsed;
        try {
            parsed = Json.read(response.body());
        } catch (RuntimeException e) {
            throw new WeLinkException(0, "服务返回的不是 JSON（HTTP " + response.statusCode() + "）",
                    "", response.statusCode());
        }
        if (!(parsed instanceof Map)) {
            throw new WeLinkException(0, "服务返回的不是预期的结构", "", response.statusCode());
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> envelope = (Map<String, Object>) parsed;
        if (!(envelope.get("code") instanceof BigDecimal)) {
            throw new WeLinkException(0, "服务返回的不是预期的结构", "", response.statusCode());
        }
        int code;
        try { code = ((BigDecimal) envelope.get("code")).intValueExact(); }
        catch (ArithmeticException e) { throw new WeLinkException(0, "响应错误码不是整数", "", response.statusCode()); }
        if (response.statusCode() < 200 || response.statusCode() >= 300 || code != 0) {
            throw new WeLinkException(code, String.valueOf(envelope.get("message")),
                    String.valueOf(envelope.getOrDefault("request_id", "")), response.statusCode());
        }
        return envelope.get("data");
    }

    /**
     * 以 multipart/form-data 上传一个文件。
     *
     * <p>JDK 自己不带 multipart，所以这里手工拼；好处是这个 SDK 依然只依赖 JDK。
     *
     * @param path    接口路径，例如 /accounts/acc_xxx/media/upload
     * @param name    文件名，影响对端认出来的类型
     * @param content 文件内容
     * @param fields  同时要带的普通表单字段，可以为 null
     */
    public Object upload(String path, String name, byte[] content, Map<String, Object> fields) {
        return uploadFiles(path,name,content,fields,null);
    }

    public static final class UploadFile {
        public final String name; public final byte[] content;
        public UploadFile(String name, byte[] content) {this.name=name;this.content=content;}
    }

    public Object uploadFiles(String path, String name, byte[] content, Map<String,Object> fields, Map<String,Object> extras) {
        if (content == null || content.length == 0) {
            throw new WeLinkException(0, "文件是空的", "", 0);
        }
        String filename = (name == null || name.isEmpty()) ? "file" : name;
        String boundary = "----welink" + java.util.UUID.randomUUID().toString().replace("-", "");
        String crlf = "\r\n";

        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        try {
            if (fields != null) {
                for (Map.Entry<String, Object> entry : fields.entrySet()) {
                    Object value = entry.getValue();
                    if (value == null || String.valueOf(value).isEmpty()) {
                        continue;
                    }
                    buf.write(("--" + boundary + crlf).getBytes(StandardCharsets.UTF_8));
                    buf.write(("Content-Disposition: form-data; name=\"" + entry.getKey()
                            + "\"" + crlf + crlf).getBytes(StandardCharsets.UTF_8));
                    buf.write((String.valueOf(value) + crlf).getBytes(StandardCharsets.UTF_8));
                }
            }
            buf.write(("--" + boundary + crlf).getBytes(StandardCharsets.UTF_8));
            buf.write(("Content-Disposition: form-data; name=\"file\"; filename=\""
                    + filename + "\"" + crlf).getBytes(StandardCharsets.UTF_8));
            buf.write(("Content-Type: application/octet-stream" + crlf + crlf)
                    .getBytes(StandardCharsets.UTF_8));
            buf.write(content);
            buf.write(crlf.getBytes(StandardCharsets.UTF_8));
            if (extras!=null && extras.get("thumbnail")!=null) {
                Object v=extras.get("thumbnail");
                UploadFile file=v instanceof UploadFile?(UploadFile)v:new UploadFile("thumbnail.jpg",(byte[])v);
                String extraName=file.name.replace("\r", "").replace("\n", "").replace("\"", "");
                buf.write(("--"+boundary+crlf+"Content-Disposition: form-data; name=\"thumbnail\"; filename=\""+extraName+"\""+crlf+"Content-Type: application/octet-stream"+crlf+crlf).getBytes(StandardCharsets.UTF_8));
                buf.write(file.content);buf.write(crlf.getBytes(StandardCharsets.UTF_8));
            }
            buf.write(("--" + boundary + "--" + crlf).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new WeLinkException(0, "拼装上传内容失败：" + e.getMessage(), "", 0);
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/v1" + path))
                .timeout(timeout)
                .header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(buf.toByteArray()))
                .build();

        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeLinkException(0, "请求已中断", "", 0);
        } catch (IOException e) {
            throw new WeLinkException(0, "连不上服务：" + e.getMessage(), "", 0);
        }

        Object parsed;
        try {
            parsed = Json.read(response.body());
        } catch (RuntimeException e) {
            throw new WeLinkException(0, "服务返回的不是 JSON（HTTP " + response.statusCode() + "）",
                    "", response.statusCode());
        }
        if (!(parsed instanceof Map)) {
            throw new WeLinkException(0, "服务返回的不是预期的结构", "", response.statusCode());
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> envelope = (Map<String, Object>) parsed;
        if (!(envelope.get("code") instanceof BigDecimal)) {
            throw new WeLinkException(0, "服务返回的不是预期的结构", "", response.statusCode());
        }
        int code;
        try { code = ((BigDecimal) envelope.get("code")).intValueExact(); }
        catch (ArithmeticException e) { throw new WeLinkException(0, "响应错误码不是整数", "", response.statusCode()); }
        if (response.statusCode() < 200 || response.statusCode() >= 300 || code != 0) {
            throw new WeLinkException(code, String.valueOf(envelope.get("message")),
                    String.valueOf(envelope.getOrDefault("request_id", "")), response.statusCode());
        }
        return envelope.get("data");
    }

    private static String pathSegment(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /** 从参数里挑出这个接口认识的那几个，其余忽略。 */
    private static Map<String, Object> take(Map<String, Object> args, String... keys) {
        if (args == null) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        for (String key : keys) {
            if (args.containsKey(key)) {
                out.put(key, args.get(key));
            }
        }
        return out;
    }


    private static String withQuery(String path, Map<String,Object> args) {
        if (args==null) return path;
        StringBuilder query=new StringBuilder();
        for (Map.Entry<String,Object> entry:args.entrySet()) {
            if (entry.getValue()==null || "".equals(entry.getValue())) continue;
            Iterable<?> values=entry.getValue() instanceof Iterable?(Iterable<?>)entry.getValue():java.util.Collections.singletonList(entry.getValue());
            for (Object value:values) {
                if (query.length()>0) query.append('&');
                query.append(URLEncoder.encode(entry.getKey(),StandardCharsets.UTF_8)).append('=').append(URLEncoder.encode(String.valueOf(value),StandardCharsets.UTF_8));
            }
        }
        return path+(query.length()>0?"?"+query:"");
    }

    private String websocketUrl(String path, Map<String,Object> args) {
        return baseUrl.replaceFirst("^http", "ws")+"/v1"+withQuery(path,args);
    }

    /** 实例列表。列出你的全部实例及其状态。
     * GET /v1/accounts */
    public Object accountList() {
        return call("GET", "/accounts", null, null);
    }

    /** 创建实例。创建一个实例。每个实例占用一个额度，删除实例后额度归还。实例创建后需要扫码登录才会上线。
     * POST /v1/accounts */
    public Object accountCreate(Map<String, Object> args) {
        return call("POST", "/accounts", null, take(args, "platform", "name", "proxy", "webhook_url", "webhook_id", "keep_history"));
    }

    /** 实例详情。查询一个实例的详情。实例不在线时，reason 字段说明原因：manual 表示主动退出，kicked 表示因其他设备登录而被挤下线，relogin_required 表示需要重新扫码登录，recover_timeout 表示自动恢复超时，expired 表示授权到期。status 为 recovering 时，recovering 字段给出恢复方式和放弃恢复的时间。
     * GET /v1/accounts/{account_id} */
    public Object accountGet(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId), null, null);
    }

    /** 获取登录二维码。使用当前选择的代理获取企微登录二维码。
     *
     * ### 调用说明
     *
     * - 先校验代理可达性，再取码；底层明确提示消息连接未激活时，后台沿用本次所选代理恢复连接，确认消息连接就绪并同步运行中代理后再次取码。
     * - 登录成功满 30 分钟后取消运行中代理，保留本地选择供下次扫码；后台另按每 30 分钟巡检已在线满 30 分钟实例的实际设备代理，发现残留时再次取消。
     *
     *
     * ### 返回说明
     *
     * - 省略 proxy 沿用实例选择，重新扫码仍需有效代理。
     *
     *
     * ### 限制与异常
     *
     * - 恢复失败不会继续取码，也不会自动切为直连；超时或结果不明确时不重复申请二维码。
     * POST /v1/accounts/{account_id}/login/qrcode */
    public Object accountQrcode(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/login/qrcode", null, take(args, "webhook_id", "proxy"));
    }

    /** 登录状态。查询企微扫码登录进度，持续轮询并按 status 与 notice 更新界面。waiting 等待扫码，scanned 已扫码待确认，verify 等待验证码或安全验证；notice 提示六位验证码时调用提交登录验证码接口。confirming 表示验证码已提交或会话正在确认，继续等待，不要当作登录完成。online 表示会话已登录；expired、cancelled、offline 时停止本轮轮询并展示 notice。二维码或安全验证的剩余有效期以 expires_in 为准，提交验证码不会延长有效期。当前企微客户端为 iPad。
     * GET /v1/accounts/{account_id}/login/status */
    public Object accountLoginStatus(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/login/status", null, null);
    }

    /** 提交登录验证码。扫码登录状态为 verify 且 notice 提示六位验证码时调用。请求只需 fields.code，必须是六位数字字符串，前导零不能省略；不填写二维码凭据或代理，后台沿用当前扫码会话。提交成功不等于登录完成，响应可能为 confirming；继续 GET /accounts/{account_id}/login/status，直到 online、expired、cancelled 或 offline，并查看 notice。没有进行中的扫码登录或会话已结束时不能提交；同一扫码会话已接受的验证码不会重复提交底层。
     * POST /v1/accounts/{account_id}/login/captcha */
    public Object accountCaptcha(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/login/captcha", null, take(args, "fields"));
    }

    /** 重新连接。尝试恢复当前企微登录会话，通常无需重新扫码。
     *
     * ### 调用说明
     *
     * - 激活后核对企微身份并登记回调，这些步骤完成后才标记在线。
     * - 恢复成功保留原登录时间和本地扫码代理选择，不重新开始 30 分钟代理清理窗口，也不把已过清理时间当作清理成功。
     * - 原登录代理定时清理和每 30 分钟的在线设备代理巡检独立执行。
     *
     *
     * ### 返回说明
     *
     * - 自动恢复、手动重连及底层重启后的会话恢复均不向 restoreLong 传 proxy 字段，也不在恢复流程中设置代理、查询网络助手或刷新本地登录线路；仅扫码重新登录时使用所选代理。
     *
     *
     * ### 限制与异常
     *
     * - 可恢复的网络异常由后台每 30 秒检查重试，累计最多 10 分钟；登录失效、被踢等业务错误停止恢复并展示原因。
     * - 锁定或未登录过的实例不能通过此接口绕过授权或扫码要求。
     * POST /v1/accounts/{account_id}/reconnect */
    public Object accountReconnect(String accountId) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/reconnect", null, null);
    }

    /** 恢复锁定实例。释放额度或续费后，选择恢复已锁定的企业微信。仍持有会话的实例会尝试恢复连接；已退出的实例需要扫码登录。 额度不足时，新增锁定优先选择离线实例，再选择未登录实例，最后选择其他状态；同一优先级按实例创建时间从旧到新选择，尽量保留在线的新实例。已锁定的对象保持稳定，续费或释放名额后不会自动换绑，须由用户选择需要恢复的实例。
     * POST /v1/accounts/{account_id}/unlock */
    public Object accountUnlock(String accountId) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/unlock", null, null);
    }

    /** 历史展示设置。设置用户后台历史记录的显示开关。关闭后隐藏历史；重新开启只显示本次开启之后的记录。管理员仍可查询保留期内的全部记录，实时消息能力不受影响。
     * PUT /v1/accounts/{account_id}/history */
    public Object accountHistory(String accountId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/history", null, take(args, "keep"));
    }

    /** 退出登录。让实例下线。实例和额度都会保留，之后可以重新扫码上线。
     * POST /v1/accounts/{account_id}/logout */
    public Object accountLogout(String accountId) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/logout", null, null);
    }

    /** 删除实例。删除实例并归还额度。历史消息不会立即清除。在线的实例不能直接删除，请先调用「退出登录」。如果直接删除，企业微信端的登录会话会继续保持，而平台已经无法再关闭它。
     * DELETE /v1/accounts/{account_id} */
    public Object accountDelete(String accountId) {
        return call("DELETE", "/accounts/" + pathSegment(accountId), null, null);
    }

    /** 已删除实例列表。列出当前账号最近删除的最多20个实例，按删除时间倒序。不包含其他用户的实例；signed_in表示曾登录过企业微信，不表示目前在线。
     * GET /v1/accounts-removed */
    public Object accountRemoved() {
        return call("GET", "/accounts-removed", null, null);
    }

    /** 恢复已删除实例。从回收站恢复本人实例，保留实例ID和已有配置，重新占用一个额度，额度不足时拒绝。恢复后状态为offline，需要重新扫码；不是恢复锁定实例的unlock，也不自动恢复已清理的消息或附件。未删除实例重复调用返回状态冲突。
     * POST /v1/accounts/{account_id}/restore */
    public Object accountRestore(String accountId) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/restore", null, null);
    }

    /** Webhook 配置列表。列出独立维护的 Webhook 配置、已绑定企业微信及 push_status 推送状态（正常、异常、暂停、熔断、检测中），包含最近结果和下次检测时间。密钥仅返回是否设置。
     * GET /v1/webhooks */
    public Object webhookList() {
        return call("GET", "/webhooks", null, null);
    }

    /** 新增 Webhook 配置。创建可被多个企业微信选择的回调配置。
     * POST /v1/webhooks */
    public Object webhookCreate(Map<String, Object> args) {
        return call("POST", "/webhooks", null, take(args, "name", "url", "secret", "events"));
    }

    /** 修改 Webhook 配置。统一更新此配置及所有绑定企业微信，签名密钥省略或留空则保留。
     * PUT /v1/webhooks/{webhook_id} */
    public Object webhookUpdate(String webhookId, Map<String, Object> args) {
        return call("PUT", "/webhooks/" + pathSegment(webhookId), null, take(args, "name", "url", "secret", "events"));
    }

    /** 测试 Webhook 配置。使用已保存地址和密钥发送测试事件，不返回密钥。
     * POST /v1/webhooks/{webhook_id}/test */
    public Object webhookTest(String webhookId) {
        return call("POST", "/webhooks/" + pathSegment(webhookId) + "/test", null, null);
    }

    /** 选择 Webhook 配置。为实例选择已有配置；空字符串表示不使用 Webhook。
     * PUT /v1/accounts/{account_id}/webhook-binding */
    public Object accountWebhookBinding(String accountId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/webhook-binding", null, take(args, "webhook_id"));
    }

    /** 批量选择 Webhook 配置。将此配置绑定到所选企业微信，一次最多 200 个；全部成功或全部不修改。
     * PUT /v1/webhooks/{webhook_id}/accounts */
    public Object webhookBindAccounts(String webhookId, Map<String, Object> args) {
        return call("PUT", "/webhooks/" + pathSegment(webhookId) + "/accounts", null, take(args, "account_ids"));
    }

    /** 设置 Webhook。设置接收该实例事件的 Webhook 地址。每次推送都带有签名，可以用 secret 校验。
     * PUT /v1/accounts/{account_id}/webhook */
    public Object accountWebhook(String accountId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/webhook", null, take(args, "url", "secret", "events"));
    }

    /** 删除 Webhook 配置。仅允许删除没有绑定企业微信的配置。
     * DELETE /v1/webhooks/{webhook_id} */
    public Object webhookDelete(String webhookId) {
        return call("DELETE", "/webhooks/" + pathSegment(webhookId), null, null);
    }

    /** 事件列表。查询平台记录的事件，可以按实例、事件类型、消息类型和时间筛选。没有配置 Webhook 时，可以轮询这个接口获取事件。
     *
     * 轮询方法：第一次调用可以用 since 指定起始时间。之后每次调用都传入上一次返回的 next_cursor，从该位置之后继续读取。只要本页有事件，就一定会返回 next_cursor。没有新事件时 next_cursor 为空，此时请继续使用你已保存的上一个 next_cursor。has_more 为 true 表示后面还有事件，请立即继续读取；否则请等待几秒后再轮询。如果处理过程中程序重启，而最新的游标还没来得及保存，重新读取时会再次拿到相同的几条事件，因此建议按 event_id 去重。
     * GET /v1/events */
    public Object platformEvents(Map<String, Object> args) {
        return call("GET", "/events", take(args, "account_id", "type", "message_type", "since", "until", "keyword", "order", "cursor", "limit"), null);
    }

    /** WebSocket 事件推送。通过 WebSocket 实时接收实例事件，报文与 Webhook 一致。HTTPS 使用 wss，HTTP 使用 ws；握手使用 API Key 鉴权。连接教程和可下载的多语言示例见控制台「推送 → WebSocket」。
     * GET /v1/accounts/{account_id}/ws */
    public String platformWebsocket(String accountId, Map<String, Object> args) {
        return websocketUrl("/accounts/" + pathSegment(accountId) + "/ws", take(args, "cursor"));
    }

    /** 账号级 WebSocket 推送。一个平台用户账号只需一条连接，即可接收本人选择 WebSocket 的企业微信实例事件；按 account_id 区分来源。选择 WebSocket 的新增实例自动纳入，绑定 Webhook、锁定或删除的实例不推送，其余实例不受影响。鉴权、心跳、重连示例见「推送 → WebSocket」。
     * GET /v1/ws */
    public String platformUserWebsocket(Map<String, Object> args) {
        return websocketUrl("/ws", take(args, "cursor"));
    }

    /** 事件流。通过 SSE 长连接实时接收该实例的事件，事件内容与 Webhook 推送的相同。每条事件包含 id，重连可携带 Last-Event-ID 请求头或 cursor 参数，最多补齐 199 条可见历史。收到 gap 事件时应先同步消息或查询可见历史补齐，再重新连接；隐藏历史、游标过期或积压过多时也会返回 gap。
     * GET /v1/accounts/{account_id}/stream */
    public EventStream platformStream(String accountId) {
        return streamEvents(withQuery("/accounts/" + pathSegment(accountId) + "/stream", null));
    }

    /** 同步消息。从 sync_key 同步消息，首次为 0。返回 items、next_sync_key、has_more；has_more=true 时继续提交新游标。同步不重复推送历史回调；message_id 按实例、会话和底层唯一标识稳定生成，不因历史清理或来源到期而变化。source_token 和附件凭据有效 48 小时，历史缺失时由接入方保留并提供有效来源。同步媒体会更新附件令牌，并为已入库的同一条消息补齐附件，保留原 message_id；旧个微媒体缺少凭据时需重新同步，底层已不可同步的消息需重新发送。
     * POST /v1/accounts/{account_id}/messages/sync */
    public Object messagesSync(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/sync", null, take(args, "limit", "sync_key"));
    }

    /** 消息历史。
     * GET /v1/accounts/{account_id}/messages */
    public Object messagesHistory(String accountId, Map<String, Object> args) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/messages", take(args, "cursor", "limit"), null);
    }

    /** 消息详情。
     * GET /v1/accounts/{account_id}/messages/{message_id} */
    public Object messagesGet(String accountId, String messageId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/messages/" + pathSegment(messageId), null, null);
    }

    /** 发送文本。发送文本。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/messages/text */
    public Object messagesText(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/text", null, take(args, "content", "is_group", "mentions", "to"));
    }

    /** 发送富文本与提及。发送富文本与提及。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/messages/rich-text */
    public Object messagesRichText(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/rich-text", null, take(args, "content", "is_group", "to"));
    }

    /** 发送引用回复。引用同一实例、同一会话的原消息并发送回复。to 必须等于原消息 chat_id，不接受 is_group；后台根据原消息识别群聊。message_id 使用回调、同步或消息详情的平台 ID，不能填写底层编号。content 可为非空文字或富文本分段数组（text 文字、emoji 表情文本、mention 提及成员、mention_all 提及所有人）；提及所有人仅支持群聊，权限由协议判断。后台传递原消息完整协议对象，保持原 appInfo、内容和数字精度，不会拼造引用或降级为普通文字。可引用的原消息类型取决于底层版本和客户端，媒体能否打开还取决于原附件有效性。当前真实接口已验证文字、图片、视频原消息的引用；文件（协议类型 15）、名片（41）、小程序（78）在当前底层版本返回 unsupported rich text part type，直接调用底层也相同，尚未支持；平台不伪造原消息类型绕过，底层升级后按实际返回处理。可选 sender_avatar_url 是被引用消息发送者的头像，不是回复者头像；引用自己默认使用实例头像，引用他人可填原发送者头像，省略不额外读取联系人。原始来源有效期 48 小时，清理历史或关闭用户历史时可同时提供有效 source_token，无须数据库或 Redis 保存原文；稳定 message_id 本身不会过期，但它不能还原已清理的内容，来源失效须重新同步。响应与 message.sent、message.received 使用统一 text 消息对象，quoted.message_id 为原消息稳定 ID；接收回调与同步沿用相同引用关联规则。客户端仅在本地仍保留原消息时才保证能点击定位，不保证跨会话或超出客户端保留期的定位能力。受授权锁定和调用额度限制，建议使用 Idempotency-Key；超时不能自动换新键重发。
     * POST /v1/accounts/{account_id}/messages/quote */
    public Object messagesQuote(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/quote", null, take(args, "content", "message_id", "sender_avatar_url", "source_token", "to"));
    }

    /** 发送图片。使用 media_id 或 url 发送图片，至少填写一项，同时填写优先 media_id。url 上传时可选 original=true 请求原图；默认 false。media_id 已确定上传质量，不能再传 original=true 修改，需重新上传图片。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/messages/image */
    public Object messagesImage(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/image", null, take(args, "filename", "is_group", "media_id", "original", "to", "url"));
    }

    /** 发送视频。发送视频。企微用户、群和企业 ID 均使用十进制字符串。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/messages/video */
    public Object messagesVideo(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/video", null, take(args, "filename", "is_group", "media_id", "to", "url"));
    }

    /** 发送语音。发送语音。企微用户、群和企业 ID 均使用十进制字符串。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/messages/voice */
    public Object messagesVoice(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/voice", null, take(args, "duration", "is_group", "media_id", "to"));
    }

    /** 发送文件。发送文件。企微用户、群和企业 ID 均使用十进制字符串。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/messages/file */
    public Object messagesFile(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/file", null, take(args, "filename", "is_group", "media_id", "to", "url"));
    }

    /** 发送大文件。发送大文件。企微用户、群和企业 ID 均使用十进制字符串。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/messages/big-file */
    public Object messagesBigFile(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/big-file", null, take(args, "filename", "is_group", "media_id", "to", "url"));
    }

    /** 发送表情。发送表情。企微用户、群和企业 ID 均使用十进制字符串。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/messages/sticker */
    public Object messagesSticker(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/sticker", null, take(args, "content", "is_group", "to"));
    }

    /** 发送链接。发送链接。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/messages/link */
    public Object messagesLink(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/link", null, take(args, "content", "is_group", "to"));
    }

    /** 发送位置。发送位置。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/messages/location */
    public Object messagesLocation(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/location", null, take(args, "content", "is_group", "to"));
    }

    /** 发送名片。发送名片。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/messages/card */
    public Object messagesCard(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/card", null, take(args, "is_group", "to", "wxid"));
    }

    /** 发送小程序。发送小程序。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/messages/miniapp */
    public Object messagesMiniapp(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/miniapp", null, take(args, "content", "is_group", "to"));
    }

    /** 转发消息。接受 message_id、to 和可选 source_token；按当前实例的 message_id 将单条消息发送给 to。目标群聊/私聊由后台根据当前实例的群资料、通讯录、已确认私聊历史、会话同步及目标缓存自动识别；不沿用旧请求标记，缺少记录时先只读查询底层群资料，识别失败不发送。不接受 is_group 请求参数，响应和事件仍返回后台识别的 is_group。支持 text 文字、image 图片、video 视频、file 文件（含有完整凭据的大文件）、link 普通链接及 H5 视频号卡片、miniapp 小程序、card 名片；另支持 voice 语音（按原秒级时长发送）、emoji 表情和 location 位置；系统通知、rich_text 富文本、mixed 混合消息、forwarded 合并聊天记录及 service_card 客服名片暂不支持再次发送，返回 40000，不转换成其他类型。多篇图文不会只发送首篇；嵌套媒体的 attachment.media_id 可直接下载，并不代表整条混合消息可再次发送。文字保留正文但不沿用原群的 @ 通知。企微附件复用有效凭据；个微发来的图片（101）、视频（103）和文件（102）由后台下载后重新上传为企微附件再发送，普通转发最大 20 MB，视频使用独立封面。转换结果按实例缓存 48 小时并统计实际下载、上传流量，重复转发优先复用；原凭据有效期不延长，能否使用以底层实际返回为准。返回新发出的统一消息对象，产生 message.sent；不会覆盖原消息。仅同步或历史已清理的文字、链接、小程序和名片，可保留并提供 48 小时有效的 source_token；稳定 message_id 本身不因其过期而改变；小程序保留已提供的小程序 ID、路径、标题和封面媒体令牌，miniapp_id 缺失或为空也可转发，仍须有有效 username、标题、页面路径和封面令牌；不会补造应用 ID，名片使用原名片用户 ID；视频号保留 sph_feed_h5_message 的作者、描述、封面和含 eid 的原链接，字符串为明文，当前仅支持 use_h5=true 的完整 H5 卡片。旧小程序记录缺少封面令牌时需重新同步补齐，不使用原始密钥作为公开参数，关闭历史时不额外缓存正文，转发时可提供回调/同步返回的 source_token 读取原公开内容。跨实例或消息不存在返回 40400，缺少正文、卡片字段或媒体凭据失效返回 40000。受日调用额度和授权锁定限制，可使用 Idempotency-Key 避免重复请求发送。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/messages/forward */
    public Object messagesForward(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/forward", null, take(args, "message_id", "source_token", "to"));
    }

    /** 撤回消息。撤回本实例发出的消息。message_id 使用发送结果、回调或消息同步给出的平台 ID；to 可省略，填写时必须与原消息 chat_id 一致。能否撤回及期限由协议决定。
     * POST /v1/accounts/{account_id}/messages/{message_id}/recall */
    public Object messagesRecall(String accountId, String messageId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/" + pathSegment(messageId) + "/recall", null, take(args, "source_token", "to"));
    }

    /** 创建语音转文字任务。为 voice 语音消息创建转写任务，只接受当前实例的 message_id。返回账号绑定 task_id，有效 30 分钟；创建成功不等于已经完成。
     * POST /v1/accounts/{account_id}/messages/{message_id}/transcription */
    public Object transcriptionsCreate(String accountId, String messageId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/messages/" + pathSegment(messageId) + "/transcription", null, take(args, "source_token"));
    }

    /** 查询语音转文字结果。查询转写结果。使用创建任务返回的 task_id；seqId=0、scene=2 由后台处理。status=completed 时读取 text；processing 时按 query_interval_ms 间隔重试，不重复创建任务。
     * POST /v1/accounts/{account_id}/transcriptions/query */
    public Object transcriptionsQuery(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/transcriptions/query", null, take(args, "task_id"));
    }

    /** 上传图片。使用 multipart/form-data 上传图片文件，最大 20 MB。original 为布尔值：true 请求原图上传，false（默认）沿用底层普通上传。返回绑定当前实例、有效 48 小时的 media_id，可用于发送图片或发布图片朋友圈；客户端无需 Base64。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/media/image */
    public Object mediaImage(String accountId, String filename, byte[] file, Map<String, Object> args) {
        return uploadFiles("/accounts/" + pathSegment(accountId) + "/media/image", filename, file, take(args, "filename", "original"), args);
    }

    /** 上传视频。使用 multipart/form-data 上传视频，file 最大 20 MB；thumbnail 为可选封面文件，最大 2 MB，省略时通过 ffmpeg 提取首帧。返回 48 小时 media_id，发送视频使用此令牌。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/media/video */
    public Object mediaVideo(String accountId, String filename, byte[] file, Map<String, Object> args) {
        return uploadFiles("/accounts/" + pathSegment(accountId) + "/media/video", filename, file, take(args, "filename"), args);
    }

    /** 上传文件。使用 multipart/form-data 上传普通文件，最大 20 MB。返回绑定当前实例、有效 48 小时的 media_id，可用于发送文件；重复发送同一资源可复用有效令牌。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/media/file */
    public Object mediaFile(String accountId, String filename, byte[] file, Map<String, Object> args) {
        return uploadFiles("/accounts/" + pathSegment(accountId) + "/media/file", filename, file, take(args, "filename"), args);
    }

    /** 上传已编码语音。上传已经编码为企微支持格式的语音文件，最大 20 MB；不自动转码任意音频。返回 48 小时 media_id；发送语音时另填 duration 秒级时长（1–600）。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/media/voice */
    public Object mediaVoice(String accountId, String filename, byte[] file, Map<String, Object> args) {
        return uploadFiles("/accounts/" + pathSegment(accountId) + "/media/voice", filename, file, take(args, "filename"), args);
    }

    /** 上传大文件。让协议节点从 url 上传大文件，立即返回 request_id/status，不代表上传完成；等待 media.uploaded 回调中的 attachment.media_id 后再发送。失败通过 media.failed 回调通知。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。异步上传仅提交HTTP请求期间持有名额，返回request_id后释放；最终结果以回调为准。
     * POST /v1/accounts/{account_id}/media/big-file */
    public Object mediaBigFile(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/media/big-file", null, take(args, "url"));
    }

    /** 下载媒体。使用 media_id 或 message_id 下载媒体，至少提供一个；同时填写时以 message_id 对应的附件为准。同时支持企微附件与个微发来的图片（101）、视频（103）、文件（102），由后台识别并选择底层下载接口，公开参数不接收原始 URL、AES 或鉴权密钥。file_type 通常省略，由媒体令牌推断；手动指定只接受 1–5 且需匹配附件类型。返回签名 url、expires_at、content_type、size、filename，不返回 Base64。企微文件底层返回加密字节时，后台只在解密后的 MD5 与附件凭据一致时采用解密结果；调用方无需自行解密。下载响应 size 为实际文件字节数；个微回调的 size、md5 可能与底层实际下载版本不同，不作为下载文件一致性的保证。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/media/download */
    public Object mediaDownload(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/media/download", null, take(args, "file_type", "media_id", "message_id", "source_token"));
    }

    /** 下载消息缩略图。下载图片/视频的底层缩略图，或为本实例已保存的本地图片生成最长边320像素的独立JPEG缩略图；message_id与本地素材media_id必须且只能提供一个。视频不做本地截帧，不覆盖原附件。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/media/thumbnail */
    public Object mediaThumbnail(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/media/thumbnail", null, take(args, "media_id", "message_id", "source_token"));
    }

    /** 大文件下载地址。获取腾讯大文件下载 URL，平台不抓取或缓存文件、不扣平台媒体下载流量。media_id 或 message_id 至少填写一个；filename 省略时使用附件文件名，附件无名称时必须补填。仅支持 attachment.is_big_file=true 的企微专用大文件，个微大附件仍使用普通媒体下载。地址有效期由腾讯决定，失效后重新获取。
     * POST /v1/accounts/{account_id}/media/big-file/url */
    public Object mediaBigUrl(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/media/big-file/url", null, take(args, "filename", "media_id", "message_id", "source_token"));
    }

    /** 会话配置与已保存群聊。读取置顶、免打扰、保存通讯录等会话配置。查找已保存到通讯录的群聊时，筛选 collect_sessions 中 conversation_type=1 的条目，remote_id 就是群 ID，可继续调用批量群资料接口；这里的会话类型与企业通讯录节点 type 不是同一组枚举。客户群列表只提供协议的“我的客户群”，不代替已保存群聊。
     * GET /v1/accounts/{account_id}/chats */
    public Object sessionsList(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/chats", null, null);
    }

    /** 同步会话。使用 sync 增量同步会话，首次为 0，limit 默认 20；保存返回的新同步位置，不与消息 sync_key 混用。
     * POST /v1/accounts/{account_id}/chats/sync */
    public Object sessionsSync(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/chats/sync", null, take(args, "limit", "sync"));
    }

    /** 标记会话已读。将指定会话标记为已读。to 为成员或群 ID，unread 是会话消息列表的未读数量，省略为 0；该接口不是标记未读、删除会话或清空聊天记录。
     * POST /v1/accounts/{account_id}/chats/{to}/read */
    public Object sessionsRead(String accountId, String to, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/chats/" + pathSegment(to) + "/read", null, take(args, "unread"));
    }

    /** 同步企业通讯录。按通讯录版本同步成员和部门节点。首次省略 version；后续将返回的 svr_version 原样传回。取得节点后可用批量读取成员资料接口补齐详情。
     * GET /v1/accounts/{account_id}/contacts */
    public Object contactsList(String accountId, Map<String, Object> args) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/contacts", take(args, "version"), null);
    }

    /** 批量读取成员资料。使用通讯录同步返回的节点批量读取资料。nodes 是对象数组，成员节点 type=1，部门节点 type=2；保留各节点的 party_id、seq，成员 ID 使用 wxid。
     * POST /v1/accounts/{account_id}/contacts/batch */
    public Object contactsBatch(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/batch", null, take(args, "nodes"));
    }

    /** 联系人详情。读取一个或多个联系人的资料。wxid 与 wxids 二选一，不能同时填写；ID 来自当前实例的通讯录或客户同步结果。
     * POST /v1/accounts/{account_id}/contacts/detail */
    public Object contactsDetail(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/detail", null, take(args, "wxid", "wxids"));
    }

    /** 企业资料。企业资料。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/contacts/corporations */
    public Object contactsCorporations(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/corporations", null, take(args, "corp_ids"));
    }

    /** 外部联系人列表。与 POST 联系人增量同步接口相同，仅请求方式为 GET。business_id 支持 1 外部联系人资料、2 好友申请、13 同事备注与描述。首次 seq=0，后续 seq 使用平台 next_seq（本页最后一条记录的 seq），不是本页最大 seq。各实例及 business_id 独立保存游标和快照，按 id 合并；空 list 保留本地快照。has_more=true 时继续，游标没有推进时先停止并检查，不能使用平台 cursor。
     * GET /v1/accounts/{account_id}/contacts/external */
    public Object contactsExternalList(String accountId, Map<String, Object> args) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/contacts/external", take(args, "business_id", "limit", "seq"), null);
    }

    /** 同步外部联系人。按 seq 同步联系人变动。business_id=1 外部联系人资料（默认）、2 好友申请、13 同事的备注与描述，limit 默认 100。首次 seq=0；平台 next_seq 使用本页最后一条记录的 seq，不是本页最大值、create_seq 或联系人 ID。按 id 合并并保存 next_seq，has_more=true 时继续拉取。每个实例、business_id 独立保存游标和快照，切换业务流须使用该流自己的 seq。空 list 表示暂无变动，不清空本地快照。收到 contact.external_changed（2131）时可继续同步客户资料流；该通知不保证覆盖同事备注流。business_id=13 的 content 按底层实际字段保留，不保证具有资料流的 user_info/extra_info；目前真实接口已验证空页成功，备注内容样本仍待验证。
     * POST /v1/accounts/{account_id}/contacts/external/sync */
    public Object contactsExternal(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/external/sync", null, take(args, "business_id", "limit", "seq"));
    }

    /** 手机号搜索。按手机号搜索联系人。每个实际企微账号每日最多 20 次，按北京时间 0 点重置；通过参数、归属及在线/授权检查后，在请求底层前持久预占。未找到、底层失败或超时也计数；超限返回 HTTP 429 / 42900，不再访问底层，不封禁实例。重建实例、更换用户或密钥不重置当日次数，具体好友关系以查询结果为准。
     * POST /v1/accounts/{account_id}/contacts/search */
    public Object contactsSearch(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/search", null, take(args, "phone"));
    }

    /** 添加个人微信联系人。通过手机号搜索返回的个人微信 contact_token 发起添加。code=0 只表示底层接受请求，不能直接判定好友已建立。部分个人微信客户端需要识别企微二维码确认，按手机实际提示操作；最终核对外部联系人关系或手机好友状态。本轮已完成搜索、发起、个人微信扫码确认及关系回读。
     * POST /v1/accounts/{account_id}/contacts/add/wechat */
    public Object contactsAddWechat(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/add/wechat", null, take(args, "contact_token", "content", "remark_phones"));
    }

    /** 添加企业微信联系人。通过手机号搜索返回的企微 contact_token 发起添加。code=0 只代表请求提交；好友关系仍需目标企微按实际提示确认。当前未完成真实新好友确认；remark_phones 的效果可能未被底层实现，查看响应 warning/remark_phones_status。
     * POST /v1/accounts/{account_id}/contacts/add/wecom */
    public Object contactsAddWecom(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/add/wecom", null, take(args, "contact_token", "content", "remark_phones"));
    }

    /** 通过二维码添加联系人。使用二维码识别得到的 url 添加联系人，content 为好友验证说明；不能上传二维码图片或传 Base64。后台调用 contact/qrCodeAdd，只提交当前实例的申请，不自动发送聊天文字，也不表示对方已同意。受当前账号权限及授权限制，建议使用 Idempotency-Key 避免重复申请。本轮已通过隔离接口契约测试，尚未对真实新联系人完成添加验收。
     * POST /v1/accounts/{account_id}/contacts/add/qrcode */
    public Object contactsAddQrcode(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/add/qrcode", null, take(args, "content", "url"));
    }

    /** 通过名片添加联系人。添加原名片中的联系人。使用 message_id 或原消息 source_token，后台还原名片用户、分享者和 ticket；不开放原始 ticket。cardToken/ticket 由后台条件回填，底层未提供时不编造；旧记录先重新同步。
     * POST /v1/accounts/{account_id}/contacts/add/card */
    public Object contactsFromCard(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/add/card", null, take(args, "content", "message_id", "source_token"));
    }

    /** 添加群内联系人。添加指定群内成员为联系人，content 为验证语。群 ID、成员 ID 分别传入，操作以当前企微权限为准。
     * POST /v1/accounts/{account_id}/contacts/add/group-member */
    public Object contactsFromGroup(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/add/group-member", null, take(args, "content", "group_id", "wxid"));
    }

    /** 同意外部联系人申请。同意已有外部联系人申请，wxid 应来自外部联系人申请流 business_id=2。只代表提交同意操作，不制造新的申请。
     * POST /v1/accounts/{account_id}/contacts/requests/accept */
    public Object contactsAccept(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/contacts/requests/accept", null, take(args, "wxid"));
    }

    /** 设置同事备注。设置同事的显示备注或描述。至少填写 remark/description 一项，省略项不提交；空串表示请求清空。
     * PUT /v1/accounts/{account_id}/contacts/{wxid}/remark */
    public Object contactsColleagueRemark(String accountId, String wxid, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/contacts/" + pathSegment(wxid) + "/remark", null, take(args, "description", "remark"));
    }

    /** 设置外部联系人备注。设置外部联系人的显示备注、真实备注、号码备注、公司备注或备注链接。至少填写一项；remark_phones 为字符串数组，后台转换为协议要求的号码对象。底层使用 userId，文档旧 vid 名称不生效。
     * PUT /v1/accounts/{account_id}/contacts/{wxid}/external-remark */
    public Object contactsExternalRemark(String accountId, String wxid, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/contacts/" + pathSegment(wxid) + "/external-remark", null, take(args, "company_remark", "real_remark", "remark", "remark_phones", "remark_url"));
    }

    /** 删除联系人。删除联系人。企微用户、群和企业 ID 均使用十进制字符串。
     * DELETE /v1/accounts/{account_id}/contacts/{wxid} */
    public Object contactsDelete(String accountId, String wxid) {
        return call("DELETE", "/accounts/" + pathSegment(accountId) + "/contacts/" + pathSegment(wxid), null, null);
    }

    /** 同步标签。增量同步标签与标签组。sync_type=1 企业标签、2 个人标签（默认）。操作时保留标签对象返回的 label_type，不自动翻转类型值。每种类型独立保存 seq，首次 0，后续沿用响应 seq，has_next=true 时继续。
     * GET /v1/accounts/{account_id}/labels */
    public Object labelsList(String accountId, Map<String, Object> args) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/labels", take(args, "seq", "sync_type"), null);
    }

    /** 管理标签及标签组。管理标签及标签组。label_type 以同步返回的完整 label 对象为准：当前生产 2 已实测创建、赋予和删除个人标签，1 出现在企业同步流对象中但写操作尚未实测。底层旧文档的取值说明与当前实测不一致，不能按旧说明反转。scene=2 用于本轮普通标签操作；1 是底层文档声明的新建企业组场景，本轮未实测。operations 每项包含 op 和完整 label，op：1 新增、2 删除、3 修改。新增时 id/create_time=0；修改名称时保留其他原字段。标签组新增、删除的支持范围由当前底层版本与权限决定，本轮未作组操作验收。
     * POST /v1/accounts/{account_id}/labels/operations */
    public Object labelsOperate(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/labels/operations", null, take(args, "label_type", "operations", "scene"));
    }

    /** 更新联系人标签。整体覆盖一个联系人的标签集合。operations 是最终完整标签集合，每项 op=3 并包含完整 label；空数组会清空标签。不能把它当作单条添加/删除接口；先同步现有标签再合并目标集合。
     * PUT /v1/accounts/{account_id}/contacts/labels */
    public Object contactsLabels(String accountId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/contacts/labels", null, take(args, "operations", "wxid"));
    }

    /** 客户群列表。分页读取协议提供的“我的客户群”列表，**不等于通讯录保存的群，也不保证覆盖所有已加入的群**。通讯录保存群请调用 GET /accounts/{account_id}/chats，取 collect_sessions 中 conversation_type=1 的 remote_id，再调用批量群资料接口。读取群会话可用 POST /accounts/{account_id}/chats/sync，同样筛选 conversation_type=1；会话历史不保证当前仍在群内，应按需核对群成员。start 首次为 0，后续原样使用 next_start；next_start=-1 或 has_more=false 时停止，不使用平台 cursor。total_count 是本客户群接口的数据总量，不是通讯录或全部群的总数。
     * GET /v1/accounts/{account_id}/groups */
    public Object groupsList(String accountId, Map<String, Object> args) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/groups", take(args, "limit", "start"), null);
    }

    /** 群资料与成员。群资料与成员。企微用户、群和企业 ID 均使用十进制字符串。
     * GET /v1/accounts/{account_id}/groups/{group_id} */
    public Object groupsGet(String accountId, String groupId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId), null, null);
    }

    /** 批量群资料。批量群资料。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/groups/batch */
    public Object groupsBatch(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/batch", null, take(args, "group_ids"));
    }

    /** 群成员列表。群成员列表。企微用户、群和企业 ID 均使用十进制字符串。
     * GET /v1/accounts/{account_id}/groups/{group_id}/members */
    public Object groupsMembers(String accountId, String groupId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/members", null, null);
    }

    /** 同步成员变动。同步指定群的成员变动。首次省略 version；后续将响应 version 字符串原样传回，不能填整数或客户端版本号。member_count 是同一份已缓存快照的成员数。items[].removed=true 表示移除，false 表示正常成员，null 表示底层未给明确标记，不应据此删除。is_reset=true 时按本轮分页重建快照；false 时按 wxid 合并变动，空增量保留原快照；has_more=true 时使用新 version 继续，全部成功后保存快照及版本。
     * POST /v1/accounts/{account_id}/groups/{group_id}/members/sync */
    public Object groupsMemberChanges(String accountId, String groupId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/members/sync", null, take(args, "member_count", "version"));
    }

    /** 群二维码。群二维码。企微用户、群和企业 ID 均使用十进制字符串。
     * GET /v1/accounts/{account_id}/groups/{group_id}/qrcode */
    public Object groupsQrcode(String accountId, String groupId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/qrcode", null, null);
    }

    /** 群置顶消息。群置顶消息。企微用户、群和企业 ID 均使用十进制字符串。
     * GET /v1/accounts/{account_id}/groups/{group_id}/top-messages */
    public Object groupsTopMessages(String accountId, String groupId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/top-messages", null, null);
    }

    /** 创建客户群。创建客户群。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/groups */
    public Object groupsCreate(String accountId) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups", null, null);
    }

    /** 同意他人邀请入群。同意别人邀请当前企微加入群聊。inviter_id 是发送原邀请卡片的成员 ID，不是群 ID；invitation 原样使用该卡片的 url、image_url、title、description，字段无需 Base64。后台调用 room/agreeToInviteToJoin；与群主批准成员邀请的 invitations/accept 接口不同。不自动同意全部邀请；请由接入方收到邀请后按需调用。code=0 仅表示提交成功，需结合群列表/成员变化确认是否已入群；失效邀请需让对方重新邀请。当前仅完成文档契约与隔离联调，真实邀请样本尚待验收。
     * POST /v1/accounts/{account_id}/groups/join-invitation */
    public Object groupsJoinInvitation(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/join-invitation", null, take(args, "invitation", "inviter_id"));
    }

    /** 添加群成员。添加群成员。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/groups/{group_id}/invite */
    public Object groupsInvite(String accountId, String groupId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/invite", null, take(args, "members"));
    }

    /** 批准群成员邀请。批准 group.join_requested 事件中的邀请。只接受当前实例及当前群的 invitation_token；后台还原 messageId/fromId/memberIds，将回调票据的原始文本字节编码后提交，不把票据本身当作 base64 解码。拒绝跨群、跨实例、过期或旧版本引用；旧版本凭据需让邀请人重新发起邀请，并使用新通知中的 invitation_token。
     * POST /v1/accounts/{account_id}/groups/{group_id}/invitations/accept */
    public Object groupsInvitationAccept(String accountId, String groupId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/invitations/accept", null, take(args, "invitation_token"));
    }

    /** 移除群成员。移除指定群成员。平台按 members 顺序逐个请求协议，遇到失败立即返回；此前已移除的成员不会回滚，重试前请刷新成员列表。
     * POST /v1/accounts/{account_id}/groups/{group_id}/members/remove */
    public Object groupsRemove(String accountId, String groupId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/members/remove", null, take(args, "members"));
    }

    /** 设置群名。设置群名。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/name */
    public Object groupsName(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/name", null, take(args, "name"));
    }

    /** 设置群公告。设置群公告。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/announcement */
    public Object groupsAnnouncement(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/announcement", null, take(args, "content"));
    }

    /** 设置群备注。设置群备注。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/remark */
    public Object groupsRemark(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/remark", null, take(args, "remark"));
    }

    /** 设置我的群昵称。设置我的群昵称。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/nickname */
    public Object groupsNickname(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/nickname", null, take(args, "nickname"));
    }

    /** 保存到通讯录。保存到通讯录。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/kept */
    public Object groupsKept(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/kept", null, take(args, "enabled"));
    }

    /** 群聊置顶。群聊置顶。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/pinned */
    public Object groupsPinned(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/pinned", null, take(args, "enabled"));
    }

    /** 设置群管理员。设置群管理员。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/groups/{group_id}/admins */
    public Object groupsAdmin(String accountId, String groupId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/admins", null, take(args, "enabled", "wxid"));
    }

    /** 入群确认。入群确认。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/invite-confirm */
    public Object groupsInviteConfirm(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/invite-confirm", null, take(args, "enabled"));
    }

    /** 禁止修改群名。禁止修改群名。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/forbid-rename */
    public Object groupsForbidRename(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/forbid-rename", null, take(args, "enabled"));
    }

    /** 禁止群成员互加。禁止群成员互加。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/forbid-add */
    public Object groupsForbidAdd(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/forbid-add", null, take(args, "enabled"));
    }

    /** 仅群主或管理员管理群。控制是否仅群主或管理员管理群。enabled=true 开启限制，false 解除本项限制；不会授予群主或管理员身份。权限和支持的群类型由底层判断，不把它等同于禁止改群名、入群确认或禁止互加。成功后可在手机群管理核对；当前仅完成隔离契约测试，尚未在真实群切换此设置。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/admin-only */
    public Object groupsAdminOnly(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/admin-only", null, take(args, "enabled"));
    }

    /** 仅群主或管理员可提及所有人。控制是否仅群主或管理员可 @所有人。enabled=true 开启限制，false 解除本项限制；不会改变成员身份，也不直接发送任何消息。限制的实际效果及账号权限由底层判断；当前仅完成隔离契约测试，尚未在真实群切换此设置。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/at-all-admin-only */
    public Object groupsAtAllAdminOnly(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/at-all-admin-only", null, take(args, "enabled"));
    }

    /** 添加群置顶消息。把本群的一条原消息加入置顶。message_id 或 source_token 至少一个；必须来自本群，并带有原始消息引用。不会编造原始标识或用其他群消息替代。当前支持已验证的文字分段与协议明确提供的原始 Protobuf 字节；仅有解码 JSON 的图片/视频等返回明确不支持，不发送空置顶。
     * POST /v1/accounts/{account_id}/groups/{group_id}/top-messages */
    public Object groupsTopAdd(String accountId, String groupId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/top-messages", null, take(args, "message_id", "source_token"));
    }

    /** 删除群置顶消息。删除群置顶消息。企微用户、群和企业 ID 均使用十进制字符串。
     * DELETE /v1/accounts/{account_id}/groups/{group_id}/top-messages/{top_id} */
    public Object groupsTopDelete(String accountId, String groupId, String topId) {
        return call("DELETE", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/top-messages/" + pathSegment(topId), null, null);
    }

    /** 转让群主。转让群主。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/groups/{group_id}/owner */
    public Object groupsOwner(String accountId, String groupId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/owner", null, take(args, "wxid"));
    }

    /** 退出群聊。退出群聊。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/groups/{group_id}/quit */
    public Object groupsQuit(String accountId, String groupId) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId) + "/quit", null, null);
    }

    /** 解散群聊。解散群聊。企微用户、群和企业 ID 均使用十进制字符串。
     * DELETE /v1/accounts/{account_id}/groups/{group_id} */
    public Object groupsDisband(String accountId, String groupId) {
        return call("DELETE", "/accounts/" + pathSegment(accountId) + "/groups/" + pathSegment(groupId), null, null);
    }

    /** 实例资料。查询这个实例自己的昵称、头像、地区等资料。
     * GET /v1/accounts/{account_id}/profile */
    public Object accountProfile(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/profile", null, null);
    }

    /** 个人二维码。个人二维码。企微用户、群和企业 ID 均使用十进制字符串。
     * GET /v1/accounts/{account_id}/profile/qrcode */
    public Object profileQrcode(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/profile/qrcode", null, null);
    }

    /** 更新企微个人资料。按填写字段更新个人资料；未填写字段不修改。email 对应底层 email，address 对应 xcxCorpAddress；空字符串表示请求清空，能否修改以账号权限和底层结果为准。读取个人资料可能不返回 address，不据此推断地址为空。
     * PUT /v1/accounts/{account_id}/profile */
    public Object profileUpdate(String accountId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/profile", null, take(args, "address", "alias", "email", "nickname", "phone", "position", "sex"));
    }

    /** 同步收藏。使用 seq 增量同步收藏，首次为 0，limit 默认 20；保存返回的新同步序号，不能用平台 cursor。
     * POST /v1/accounts/{account_id}/collections/sync */
    public Object collectionsSync(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/collections/sync", null, take(args, "business_id", "limit", "seq"));
    }

    /** 收藏消息。收藏原消息。message_id 或 source_token 至少一个，后台按原始内容类型提交整条消息。当前支持已验证的文字分段与协议明确提供的原始 Protobuf 字节；仅有解码 JSON 的媒体明确拒绝，等待底层补充完整定义。普通消息成功可能只返回 ack，submitted 表示已提交；提供 item 时同时返回新项，保存结果可通过同步回读确认。底层没有可靠的删除收藏接口，删除请在企微客户端操作。
     * POST /v1/accounts/{account_id}/collections */
    public Object collectionsAdd(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/collections", null, take(args, "message_id", "source_token"));
    }

    /** 客户朋友圈列表。读取客户朋友圈列表，limit 默认 20，seq 首次为 0；下一页使用本页最后一条记录的 seq（不是 sid）。空页结束本轮。max_id 为旧版兼容别名，同样填写 seq；两者同时传入必须相同。各实例独立保存游标，建议以十进制字符串传入以避免精度丢失。
     * GET /v1/accounts/{account_id}/moments */
    public Object momentsList(String accountId, Map<String, Object> args) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/moments", take(args, "limit", "max_id", "seq"), null);
    }

    /** 客户朋友圈详情。客户朋友圈详情。企微用户、群和企业 ID 均使用十进制字符串。
     * GET /v1/accounts/{account_id}/moments/{moment_id} */
    public Object momentsGet(String accountId, String momentId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/moments/" + pathSegment(momentId), null, null);
    }

    /** 发布文字朋友圈。发布客户朋友圈文字或链接。content 与 link_info.content_url 至少填写一项；可选 type、poi_info、link_info 见参数说明。图片、视频分别使用对应接口，不把原始媒体凭证作为公开参数。
     * POST /v1/accounts/{account_id}/moments */
    public Object momentsPublish(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/moments", null, take(args, "content", "link_info", "poi_info", "type", "visible_to"));
    }

    /** 发布图片朋友圈。发布 1–9 张图片朋友圈。media_ids 使用本实例上传图片接口返回的 media_id。平台自动转换为朋友圈专用素材，等待底层上传完成并校验原图后才发布；失败或等待超时不会发布。首次转换最多等待 90 秒，建议调用方超时不少于 120 秒；重用同一素材会复用已完成的转换。旧的图片 media_id 无需更换。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/moments/images */
    public Object momentsImages(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/moments/images", null, take(args, "content", "link_info", "media_ids", "poi_info", "type", "visible_to"));
    }

    /** 发布视频朋友圈。发布视频朋友圈。media_id 使用上传视频返回的令牌，thumbnail_media_id 使用上传图片返回的封面令牌；duration 为正整数秒。平台分别转换视频和封面为朋友圈专用素材，全部上传完成后才发布；首次转换最多等待 90 秒，建议调用方超时不少于 120 秒。
     * 同一微信实例的上传和下载共用1个传输名额，媒体发送请求也占用此名额。已有任务时返回HTTP 429、code=42900及Retry-After: 2；请在当前任务结束后重试，不会自动排队。不同实例可以并行。
     * POST /v1/accounts/{account_id}/moments/video */
    public Object momentsVideo(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/moments/video", null, take(args, "content", "duration", "link_info", "media_id", "poi_info", "thumbnail_media_id", "type", "visible_to"));
    }

    /** 评论客户朋友圈。评论客户朋友圈。企微用户、群和企业 ID 均使用十进制字符串。
     * POST /v1/accounts/{account_id}/moments/{moment_id}/comments */
    public Object momentsComment(String accountId, String momentId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/moments/" + pathSegment(momentId) + "/comments", null, take(args, "content", "reply_to"));
    }

    /** 删除评论。删除评论。企微用户、群和企业 ID 均使用十进制字符串。
     * DELETE /v1/accounts/{account_id}/moments/{moment_id}/comments/{comment_id} */
    public Object momentsCommentDelete(String accountId, String commentId, String momentId) {
        return call("DELETE", "/accounts/" + pathSegment(accountId) + "/moments/" + pathSegment(momentId) + "/comments/" + pathSegment(commentId), null, null);
    }

    /** 点赞或取消点赞。点赞或取消点赞。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/moments/{moment_id}/like */
    public Object momentsLike(String accountId, String momentId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/moments/" + pathSegment(momentId) + "/like", null, take(args, "cancel"));
    }

    /** 设置朋友圈签名。设置朋友圈签名。企微用户、群和企业 ID 均使用十进制字符串。
     * PUT /v1/accounts/{account_id}/moments/signature */
    public Object momentsSignature(String accountId, Map<String, Object> args) {
        return call("PUT", "/accounts/" + pathSegment(accountId) + "/moments/signature", null, take(args, "content"));
    }

    /** 删除客户朋友圈。删除客户朋友圈。企微用户、群和企业 ID 均使用十进制字符串。
     * DELETE /v1/accounts/{account_id}/moments/{moment_id} */
    public Object momentsDelete(String accountId, String momentId) {
        return call("DELETE", "/accounts/" + pathSegment(accountId) + "/moments/" + pathSegment(momentId), null, null);
    }

    /** 群发规则及额度。读取当前账号适用的客户/客户群群发规则、额度和提示文案；以底层返回为准，未返回的额度不推断为无限。
     * GET /v1/accounts/{account_id}/broadcasts/rules */
    public Object broadcastsRules(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/broadcasts/rules", null, null);
    }

    /** 群发素材库。分页读取群发素材库。保存 next_cursor，has_more=true 时继续；material_token 封装原始素材，48 小时内可用于群发，不开放底层附件密钥。
     * GET /v1/accounts/{account_id}/broadcasts/materials */
    public Object broadcastsMaterials(String accountId, Map<String, Object> args) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/broadcasts/materials", take(args, "cursor"), null);
    }

    /** 待发送群发任务。读取当前账号待发送的群发任务，返回 items 和底层提供的分页标志。每条 task_id 同时封装原内容与会话类型，用于后续执行。空 items 表示本次未返回待执行任务。
     * GET /v1/accounts/{account_id}/broadcasts/pending */
    public Object broadcastsPending(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/broadcasts/pending", null, null);
    }

    /** 群发记录。读取当前账号的群发记录，返回 items；task_id 可用于查询状态。协议状态编码保留原值，不把提交成功等同于每个客户都已收到。
     * GET /v1/accounts/{account_id}/broadcasts/records */
    public Object broadcastsRecords(String accountId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/broadcasts/records", null, null);
    }

    /** 创建群发任务。创建群发任务。receivers 为去重后的接收 ID 数组，后台识别客户/客户群，同一次不可混用。messages 与 material_token 二选一；支持文字、图片、视频、文件、普通链接、位置、表情。媒体使用当前实例 media_id；个微媒体自动转换。返回 submitted 表示底层接受任务，实际状态通过 task_id 查询；不自动重试发送，建议使用 Idempotency-Key。
     * POST /v1/accounts/{account_id}/broadcasts */
    public Object broadcastsCreate(String accountId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/broadcasts", null, take(args, "material_token", "messages", "receivers"));
    }

    /** 查询群发状态。查询 task_id 对应的群发任务；后台还原底层任务 ID 和会话类型，不接受调用方伪造类型。记录中的状态、人数等字段按底层返回保留。
     * GET /v1/accounts/{account_id}/broadcasts/{task_id} */
    public Object broadcastsStatus(String accountId, String taskId) {
        return call("GET", "/accounts/" + pathSegment(accountId) + "/broadcasts/" + pathSegment(taskId), null, null);
    }

    /** 执行待发送任务。执行待发送列表返回的 task_id，后台校验其确为待发送任务并使用原内容；可传 messages 替换本次内容。普通群发记录的 task_id 不能再次执行。调用成功不等于所有接收人均成功，建议使用 Idempotency-Key 防止重复提交。
     * POST /v1/accounts/{account_id}/broadcasts/{task_id}/send */
    public Object broadcastsSendPending(String accountId, String taskId, Map<String, Object> args) {
        return call("POST", "/accounts/" + pathSegment(accountId) + "/broadcasts/" + pathSegment(taskId) + "/send", null, take(args, "messages"));
    }

    /** 当前用户。查询当前 API Key 所属的用户，以及该用户的实例数量。
     * GET /v1/me */
    public Object platformMe() {
        return call("GET", "/me", null, null);
    }

    /** 查询用户额度。查询当前API Key所属用户的有效实例总额度、已占用、剩余可用、锁定实例数量，以及每笔有效额度的数量和到期时间。无需account_id，不支持查询其他用户。未删除且未锁定的实例均占额度，离线或未登录仍占用；删除后释放。多个套餐共享额度，不绑定具体企业微信，因此不返回每个套餐的已用/可用数。只列未到期套餐，额度到期或用完仍可查询；无有效额度时总额度及可用额度为0，packages为空数组，下一到期时间为null。days_left按剩余24小时向上取整，不按自然日计算。时间为UTC+8的RFC3339格式，expires_ts为Unix秒。
     * GET /v1/quota */
    public Object platformQuota() {
        return call("GET", "/quota", null, null);
    }

    /** 查询企微流量扩容。查询当前企微基础及实际日/周上限、已用流量和扩容记录。上传下载合计，0上限表示不限；扩容绑定平台账号和企微身份，扩容过的同企微实例共享计量。已到期记录保留用于续期，不计入有效倍率。
     * GET /v1/traffic/boosts */
    public Object trafficBoosts(Map<String, Object> args) {
        return call("GET", "/traffic/boosts", take(args, "account_id"), null);
    }

    /** 预览流量扩容。不消耗卡密。月卡按实例数×月数×30折算份天，旧天卡按实例数×天数；仅提供完整兑换的整数倍/整天组合。输入倍数或续期目标后计算时长，返回preview_token、可选组合和结果上限。最终确认前应再次预览。
     * POST /v1/traffic/boosts/preview */
    public Object trafficPreview(Map<String, Object> args) {
        return call("POST", "/traffic/boosts/preview", null, take(args, "account_id", "code", "extra", "days", "target_id"));
    }

    /** 兑换流量扩容。事务内消耗卡密并增加或续期扩容。重复request_key及完全相同参数返回原结果，不重复扣码。基础套餐须有效，企微身份须已确认，不支持锁定、拉黑或接口封禁实例。追加独立到期，续期从原到期或当前较晚时间延长；不清零已用流量，不增加带宽/并发/API次数。不接受过时预览。
     * POST /v1/traffic/boosts/redeem */
    public Object trafficRedeem(Map<String, Object> args) {
        return call("POST", "/traffic/boosts/redeem", null, take(args, "account_id", "code", "extra", "days", "target_id", "request_key", "preview_token"));
    }


    private EventStream streamEvents(String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/v1" + path))
                .timeout(timeout).header("Authorization", "Bearer " + apiKey)
                .header("Accept", "text/event-stream").GET().build();
        try {
            HttpResponse<java.io.InputStream> response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                try (java.io.InputStream body = response.body()) {
                    Object parsed;
                    try { parsed = Json.read(new String(body.readAllBytes(), StandardCharsets.UTF_8)); }
                    catch (RuntimeException e) { parsed = null; }
                    Map<?, ?> envelope = parsed instanceof Map ? (Map<?, ?>) parsed : Map.of();
                    Object code = envelope.get("code");
                    throw new WeLinkException(code instanceof BigDecimal ? ((BigDecimal) code).intValue() : 0,
                            envelope.get("message") == null ? "无法打开事件流" : String.valueOf(envelope.get("message")),
                            envelope.get("request_id") == null ? "" : String.valueOf(envelope.get("request_id")), response.statusCode());
                }
            }
            if (!response.headers().firstValue("Content-Type").orElse("").startsWith("text/event-stream")) {
                response.body().close();
                throw new WeLinkException(0, "服务没有返回事件流", "", response.statusCode());
            }
            return new EventStream(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeLinkException(0, "请求已中断", "", 0);
        } catch (IOException e) {
            throw new WeLinkException(0, "无法打开事件流：" + e.getMessage(), "", 0);
        }
    }

    /** SSE 连接，须使用 try-with-resources 关闭；next() 在连接结束时返回 null。 */
    public static final class EventStream implements AutoCloseable {
        private final java.io.BufferedReader reader;
        EventStream(java.io.InputStream body) {
            reader = new java.io.BufferedReader(new java.io.InputStreamReader(body, StandardCharsets.UTF_8));
        }
        public Map<String, Object> next() {
            try {
                java.util.List<String> data = new java.util.ArrayList<>();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isEmpty() && !data.isEmpty()) {
                        Object parsed = Json.read(String.join("\n", data));
                        if (!(parsed instanceof Map)) throw new WeLinkException(0, "事件内容不是 JSON 对象", "", 0);
                        @SuppressWarnings("unchecked") Map<String, Object> event = (Map<String, Object>) parsed;
                        return event;
                    }
                    if (line.startsWith("data:")) {
                        String value = line.substring(5);
                        data.add(value.startsWith(" ") ? value.substring(1) : value);
                    }
                }
                return null;
            } catch (IOException e) {
                throw new WeLinkException(0, "事件流连接中断：" + e.getMessage(), "", 0);
            } catch (RuntimeException e) {
                if (e instanceof WeLinkException) throw e;
                throw new WeLinkException(0, "事件内容不是 JSON", "", 0);
            }
        }
        public void close() throws IOException { reader.close(); }
    }


    /** 够用就好的 JSON 读写，省掉一个依赖。 */
    static final class Json {

        static String write(Object value) {
            StringBuilder out = new StringBuilder();
            writeTo(value, out);
            return out.toString();
        }

        private static void writeTo(Object value, StringBuilder out) {
            if (value == null) {
                out.append("null");
            } else if (value instanceof String) {
                quote((String) value, out);
            } else if (value instanceof Number || value instanceof Boolean) {
                out.append(value);
            } else if (value instanceof Map) {
                out.append('{');
                boolean first = true;
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                    if (!first) {
                        out.append(',');
                    }
                    first = false;
                    quote(String.valueOf(entry.getKey()), out);
                    out.append(':');
                    writeTo(entry.getValue(), out);
                }
                out.append('}');
            } else if (value instanceof Iterable) {
                out.append('[');
                boolean first = true;
                for (Object item : (Iterable<?>) value) {
                    if (!first) {
                        out.append(',');
                    }
                    first = false;
                    writeTo(item, out);
                }
                out.append(']');
            } else if (value instanceof Object[]) {
                writeTo(List.of((Object[]) value), out);
            } else {
                quote(String.valueOf(value), out);
            }
        }

        private static void quote(String s, StringBuilder out) {
            out.append('"');
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"': out.append("\\\""); break;
                    case '\\': out.append("\\\\"); break;
                    case '\n': out.append("\\n"); break;
                    case '\r': out.append("\\r"); break;
                    case '\t': out.append("\\t"); break;
                    default:
                        if (c < 0x20) {
                            out.append(String.format("\\u%04x", (int) c));
                        } else {
                            out.append(c);
                        }
                }
            }
            out.append('"');
        }

        static Object read(String text) {
            Reader reader = new Reader(text);
            reader.skipSpace();
            Object value = reader.value();
            reader.skipSpace();
            if (!reader.done()) {
                throw new IllegalArgumentException("JSON 后面还有多余的内容");
            }
            return value;
        }

        private static final class Reader {
            private final String s;
            private int i;

            Reader(String s) {
                this.s = s;
            }

            boolean done() {
                return i >= s.length();
            }

            void skipSpace() {
                while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                    i++;
                }
            }

            Object value() {
                skipSpace();
                if (done()) {
                    throw new IllegalArgumentException("JSON 不完整");
                }
                char c = s.charAt(i);
                switch (c) {
                    case '{': return object();
                    case '[': return array();
                    case '"': return string();
                    case 't': expect("true"); return Boolean.TRUE;
                    case 'f': expect("false"); return Boolean.FALSE;
                    case 'n': expect("null"); return null;
                    default: return number();
                }
            }

            private void expect(String word) {
                if (!s.startsWith(word, i)) {
                    throw new IllegalArgumentException("第 " + i + " 个字符处不认识");
                }
                i += word.length();
            }

            private Map<String, Object> object() {
                Map<String, Object> out = new LinkedHashMap<>();
                i++;
                skipSpace();
                if (i < s.length() && s.charAt(i) == '}') {
                    i++;
                    return out;
                }
                while (true) {
                    skipSpace();
                    String key = string();
                    skipSpace();
                    if (s.charAt(i) != ':') {
                        throw new IllegalArgumentException("第 " + i + " 个字符处缺少冒号");
                    }
                    i++;
                    out.put(key, value());
                    skipSpace();
                    char c = s.charAt(i++);
                    if (c == '}') {
                        return out;
                    }
                    if (c != ',') {
                        throw new IllegalArgumentException("第 " + (i - 1) + " 个字符处缺少逗号");
                    }
                }
            }

            private List<Object> array() {
                List<Object> out = new ArrayList<>();
                i++;
                skipSpace();
                if (i < s.length() && s.charAt(i) == ']') {
                    i++;
                    return out;
                }
                while (true) {
                    out.add(value());
                    skipSpace();
                    char c = s.charAt(i++);
                    if (c == ']') {
                        return out;
                    }
                    if (c != ',') {
                        throw new IllegalArgumentException("第 " + (i - 1) + " 个字符处缺少逗号");
                    }
                }
            }

            private String string() {
                if (s.charAt(i) != '"') {
                    throw new IllegalArgumentException("第 " + i + " 个字符处缺少引号");
                }
                i++;
                StringBuilder out = new StringBuilder();
                while (true) {
                    char c = s.charAt(i++);
                    if (c == '"') {
                        return out.toString();
                    }
                    if (c != '\\') {
                        out.append(c);
                        continue;
                    }
                    char esc = s.charAt(i++);
                    switch (esc) {
                        case 'n': out.append('\n'); break;
                        case 'r': out.append('\r'); break;
                        case 't': out.append('\t'); break;
                        case 'b': out.append('\b'); break;
                        case 'f': out.append('\f'); break;
                        case 'u':
                            out.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                            i += 4;
                            break;
                        default: out.append(esc);
                    }
                }
            }

            private BigDecimal number() {
                int start = i;
                while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
                    i++;
                }
                return new BigDecimal(s.substring(start, i));
            }
        }
    }
}
