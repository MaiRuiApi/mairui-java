package com.mairui.http;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mairui.exception.MairuiAuthException;
import com.mairui.exception.MairuiHttpException;
import com.mairui.exception.MairuiTimeoutException;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class HttpTransport {
    public static final String DEFAULT_BASE_URL = "https://api.mairuiapi.com";
    public static final String DEFAULT_UA = "mairui-java/1.0 (+https://www.mairuiapi.com)";

    private static final Set<Integer> RETRY_STATUSES = Set.of(429, 502, 503, 504);
    private static final Gson GSON = new Gson();

    private final String baseUrl;
    private final int maxRetries;
    private final OkHttpClient client;

    public HttpTransport(String baseUrl, int connectSec, int readSec, int maxRetries, Map<String, String> headers) {
        this.baseUrl = (baseUrl != null ? baseUrl : DEFAULT_BASE_URL).replaceAll("/+$", "");
        this.maxRetries = maxRetries <= 0 ? 3 : maxRetries;
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(connectSec <= 0 ? 5 : connectSec, TimeUnit.SECONDS)
                .readTimeout(readSec <= 0 ? 60 : readSec, TimeUnit.SECONDS)
                .writeTimeout(readSec <= 0 ? 60 : readSec, TimeUnit.SECONDS);
        this.client = builder.build();
    }

    public void close() {
        client.dispatcher().executorService().shutdown();
        client.connectionPool().evictAll();
    }

    public static String quotePath(String segment) {
        return URLEncoder.encode(segment.trim(), StandardCharsets.UTF_8)
                .replace("+", "%20")
                .replace("%2E", ".")
                .replace("%2D", "-")
                .replace("%5F", "_");
    }

    public static Map<String, String> buildQuery(String st, String et, Integer lt, Map<String, String> extra) {
        Map<String, String> q = new LinkedHashMap<>();
        if (st != null && !st.trim().isEmpty()) q.put("st", st.trim());
        if (et != null && !et.trim().isEmpty()) q.put("et", et.trim());
        if (lt != null) q.put("lt", String.valueOf(lt));
        if (extra != null) {
            extra.forEach((k, v) -> {
                if (v != null) q.put(k, v);
            });
        }
        return q;
    }

    public Object getJson(String path, Map<String, String> params) {
        if (!path.startsWith("/")) path = "/" + path;
        HttpUrl.Builder urlBuilder = HttpUrl.parse(baseUrl + path).newBuilder();
        if (params != null) {
            params.forEach(urlBuilder::addQueryParameter);
        }
        String url = urlBuilder.build().toString();

        IOException lastIo = null;
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            // 勿手动设置 Accept-Encoding：OkHttp 仅在未显式声明时才会自动加 gzip 并透明解压；
            // 手动声明会导致 body 仍为 gzip 二进制，按 UTF-8 解码即「乱码」。
            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .header("User-Agent", DEFAULT_UA)
                    .header("Accept", "application/json, text/plain, */*")
                    .build();
            try (Response resp = client.newCall(request).execute()) {
                int status = resp.code();
                if (attempt < maxRetries && RETRY_STATUSES.contains(status)) {
                    Thread.sleep((long) (400 * Math.pow(2, attempt)));
                    continue;
                }
                String body = resp.body() != null ? resp.body().string() : "";
                Object payload = safeJson(body);
                if (status == 401 || status == 403) {
                    throw new MairuiAuthException(
                            "鉴权失败 HTTP " + status + ": 请检查 licence 是否有效 / 是否欠费限流");
                }
                if (status == 404) {
                    throw new MairuiHttpException("资源不存在 HTTP 404: " + url, 404, payload);
                }
                if (status >= 400) {
                    throw new MairuiHttpException("HTTP " + status + ": " + url, status, payload);
                }
                return payload;
            } catch (IOException e) {
                lastIo = e;
                if (e.getMessage() != null && e.getMessage().toLowerCase().contains("timeout")) {
                    throw new MairuiTimeoutException("请求超时: " + url);
                }
                if (attempt >= maxRetries) {
                    throw new MairuiHttpException("网络错误: " + e.getMessage());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new MairuiHttpException("interrupted");
            }
        }
        throw new MairuiHttpException("网络错误: " + (lastIo != null ? lastIo.getMessage() : "unknown"));
    }

    private static Object safeJson(String body) {
        if (body == null || body.isEmpty()) return body;
        try {
            JsonElement el = GSON.fromJson(body, JsonElement.class);
            return GSON.fromJson(el, Object.class);
        } catch (Exception e) {
            return body.length() > 500 ? body.substring(0, 500) : body;
        }
    }
}
