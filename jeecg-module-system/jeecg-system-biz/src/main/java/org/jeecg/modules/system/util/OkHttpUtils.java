package org.jeecg.modules.system.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import okio.Buffer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HTTP 请求工具类（基于 OkHttp3 + 连接池）
 */
public class OkHttpUtils {

    // 连接池（默认最大5个空闲连接，5分钟超时）
    private static final ConnectionPool CONNECTION_POOL = new ConnectionPool(5, 5, TimeUnit.MINUTES);
    // OkHttp 客户端
    private static final OkHttpClient HTTP_CLIENT;
    // JSON 序列化工具
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    // 超时配置（可根据业务调整）
    private static final int CONNECT_TIMEOUT = 5; // 连接超时（秒）
    private static final int READ_TIMEOUT = 10;    // 读取超时（秒）
    private static final int WRITE_TIMEOUT = 10;   // 写入超时（秒）
    private static final int MAX_RETRY_COUNT = 2;  // 最大重试次数

    static {
        // 初始化 OkHttp 客户端
        HTTP_CLIENT = new OkHttpClient.Builder()
                .connectionPool(CONNECTION_POOL)
                .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false) // 关闭默认重试（自定义重试更灵活）
                .build();
    }

    // ------------------------------ 公开 API ------------------------------

    /**
     * GET 请求（返回字符串）
     */
    public static String get(String url) throws HttpException {
        return get(url, new HashMap<>(), new HashMap<>());
    }

    /**
     * GET 请求（带请求头和查询参数）
     */
    public static String get(String url, Map<String, String> headers, Map<String, String> params) throws HttpException {
        try {
            // 构建带参数的请求
            HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();
            if (params != null && !params.isEmpty()) {
                params.forEach(urlBuilder::addQueryParameter);
            }
            Request request = new Request.Builder()
                    .url(urlBuilder.build())
                    .headers(buildHeaders(headers))
                    .get()
                    .build();

            // 执行请求（带重试）
            return executeWithRetry(request);
        } catch (Exception e) {
            throw new HttpException("GET 请求失败: " + url, e);
        }
    }

    /**
     * POST 表单请求
     */
    public static String postForm(String url, Map<String, String> headers, Map<String, String> formParams) throws HttpException {
        try {
            // 构建表单请求体
            FormBody.Builder formBuilder = new FormBody.Builder(StandardCharsets.UTF_8);
            if (formParams != null && !formParams.isEmpty()) {
                formParams.forEach(formBuilder::add);
            }

            Request request = new Request.Builder()
                    .url(url)
                    .headers(buildHeaders(headers))
                    .post(formBuilder.build())
                    .build();

            return executeWithRetry(request);
        } catch (Exception e) {
            throw new HttpException("POST 表单请求失败: " + url, e);
        }
    }

    /**
     * POST JSON 请求
     */
    public static String postJson(String url, Map<String, String> headers, Object jsonBody) throws HttpException {
        try {
            // 构建 JSON 请求体
            MediaType jsonType = MediaType.parse("application/json; charset=utf-8");
            String jsonStr = OBJECT_MAPPER.writeValueAsString(jsonBody);
            RequestBody body = RequestBody.create(jsonStr, jsonType);

            // 构建请求（默认添加 JSON 头，允许外部覆盖）
            Request.Builder requestBuilder = new Request.Builder()
                    .url(url)
                    .post(body);
            if (headers == null) headers = new HashMap<>();
            headers.putIfAbsent("Content-Type", "application/json; charset=utf-8");
            requestBuilder.headers(buildHeaders(headers));

            return executeWithRetry(requestBuilder.build());
        } catch (Exception e) {
            throw new HttpException("POST JSON 请求失败: " + url, e);
        }
    }

    /**
     * PUT 请求（JSON 体）
     */
    public static String putJson(String url, Map<String, String> headers, Object jsonBody) throws HttpException {
        try {
            MediaType jsonType = MediaType.parse("application/json; charset=utf-8");
            String jsonStr = OBJECT_MAPPER.writeValueAsString(jsonBody);
            RequestBody body = RequestBody.create(jsonStr, jsonType);

            Request.Builder requestBuilder = new Request.Builder()
                    .url(url)
                    .put(body);
            if (headers == null) headers = new HashMap<>();
            headers.putIfAbsent("Content-Type", "application/json; charset=utf-8");
            requestBuilder.headers(buildHeaders(headers));

            return executeWithRetry(requestBuilder.build());
        } catch (Exception e) {
            throw new HttpException("PUT 请求失败: " + url, e);
        }
    }

    /**
     * DELETE 请求
     */
    public static String delete(String url, Map<String, String> headers) throws HttpException {
        try {
            Request request = new Request.Builder()
                    .url(url)
                    .headers(buildHeaders(headers))
                    .delete()
                    .build();

            return executeWithRetry(request);
        } catch (Exception e) {
            throw new HttpException("DELETE 请求失败: " + url, e);
        }
    }

    /**
     * 请求并解析为 JSON 对象
     */
    public static <T> T getJson(String url, Class<T> clazz) throws HttpException {
        String json = get(url);
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (Exception e) {
            throw new HttpException("JSON 解析失败: " + json, e);
        }
    }

    /**
     * 请求并解析为复杂 JSON 类型（如 List<T>、Map<K,V>）
     */
    public static <T> T getJson(String url, TypeReference<T> typeReference) throws HttpException {
        String json = get(url);
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (Exception e) {
            throw new HttpException("JSON 解析失败: " + json, e);
        }
    }

    // ------------------------------ 内部工具方法 ------------------------------

    /**
     * 构建请求头
     */
    private static Headers buildHeaders(Map<String, String> headers) {
        Headers.Builder builder = new Headers.Builder();
        if (headers != null && !headers.isEmpty()) {
            headers.forEach((k, v) -> {
                if (v != null) builder.add(k, v);
            });
        }
        return builder.build();
    }

    /**
     * 执行请求并实现重试逻辑
     */
    private static String executeWithRetry(Request request) throws IOException, HttpException {
        int retryCount = 0;
        while (true) {
            try (Response response = HTTP_CLIENT.newCall(request).execute()) {
                ResponseBody body = response.body();
                String responseBody = body != null ? body.string() : "";

                // 成功响应（2xx）
                if (response.isSuccessful()) {
                    return responseBody;
                }

                // 失败响应：判断是否需要重试（如 503 服务不可用）
                if (shouldRetry(response.code(), retryCount)) {
                    retryCount++;
                    continue;
                }

                // 无需重试的失败
                throw new HttpException(
                        String.format("请求失败，状态码: %d, 响应: %s, URL: %s",
                                response.code(), responseBody, request.url())
                );
            } catch (IOException e) {
                // 网络异常：判断是否需要重试（如连接超时、DNS 失败）
                if (shouldRetryOnException(e, retryCount)) {
                    retryCount++;
                    continue;
                }
                throw e;
            }
        }
    }

    /**
     * 判断是否需要重试（基于状态码）
     */
    private static boolean shouldRetry(int statusCode, int currentRetryCount) {
        if (currentRetryCount >= MAX_RETRY_COUNT) {
            return false;
        }
        // 对 500/502/503/504 等服务器错误重试
        return statusCode == 500 || statusCode == 502 || statusCode == 503 || statusCode == 504;
    }

    /**
     * 判断是否需要重试（基于异常）
     */
    private static boolean shouldRetryOnException(IOException e, int currentRetryCount) {
        if (currentRetryCount >= MAX_RETRY_COUNT) {
            return false;
        }
        // 连接超时、Socket 超时、连接失败等瞬时错误重试
        return e instanceof java.net.ConnectException
                || e instanceof java.net.SocketTimeoutException
                || e.getMessage() != null && e.getMessage().contains("connection reset");
    }

    /**
     * 打印请求日志（调试用）
     */
    private static String requestToString(Request request) {
        try {
            Buffer buffer = new Buffer();
            request.body().writeTo(buffer);
            return String.format("Request: %s %s\nHeaders: %s\nBody: %s",
                    request.method(), request.url(), request.headers(), buffer.readUtf8());
        } catch (Exception e) {
            return "Request: " + request.method() + " " + request.url();
        }
    }

    /**
     * HTTP 异常封装类
     */
    public static class HttpException extends Exception {
        public HttpException(String message) {
            super(message);
        }

        public HttpException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
