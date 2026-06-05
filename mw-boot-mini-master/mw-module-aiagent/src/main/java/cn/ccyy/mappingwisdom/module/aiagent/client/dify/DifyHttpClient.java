package cn.ccyy.mappingwisdom.module.aiagent.client.dify;

import cn.ccyy.mappingwisdom.module.aiagent.config.DifyProperties;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Dify HTTP API 客户端
 *
 * @author 超级管理员
 */
@Component
@Slf4j
public class DifyHttpClient {

    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String CONTENT_TYPE_MULTIPART = "multipart/form-data";
    private static final String API_VERSION = "/v1";

    @Resource
    private DifyProperties difyProperties;

    /**
     * 执行 GET 请求
     *
     * @param path API 路径
     * @return 响应 JSON 对象
     */
    public JSONObject get(String path) {
        return get(path, new HashMap<>());
    }

    /**
     * 执行 GET 请求
     *
     * @param path    API 路径
     * @param params  查询参数
     * @return 响应 JSON 对象
     */
    public JSONObject get(String path, Map<String, Object> params) {
        String url = buildUrl(path);
        log.debug("[Dify] GET: {}, params: {}", url, params);

        HttpRequest request = HttpUtil.createGet(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());
        request.header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);

        if (params != null && !params.isEmpty()) {
            params.forEach((key, value) -> {
                if (value != null) {
                    request.form(key, value);
                }
            });
        }

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 执行 POST 请求（JSON body）
     *
     * @param path    API 路径
     * @param body    请求体
     * @return 响应 JSON 对象
     */
    public JSONObject post(String path, Map<String, Object> body) {
        String url = buildUrl(path);
        log.debug("[Dify] POST: {}, body: {}", url, body);

        HttpRequest request = HttpUtil.createPost(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());
        request.header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);

        if (body != null && !body.isEmpty()) {
            request.body(JSONUtil.toJsonStr(body));
        }

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 执行 PUT 请求
     *
     * @param path    API 路径
     * @param body    请求体
     * @return 响应 JSON 对象
     */
    public JSONObject put(String path, Map<String, Object> body) {
        String url = buildUrl(path);
        log.debug("[Dify] PUT: {}, body: {}", url, body);

        HttpRequest request = HttpRequest.put(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());
        request.header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);

        if (body != null && !body.isEmpty()) {
            request.body(JSONUtil.toJsonStr(body));
        }

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 执行 DELETE 请求
     *
     * @param path    API 路径
     * @param body    请求体（可选）
     * @return 响应 JSON 对象
     */
    public JSONObject delete(String path, Map<String, Object> body) {
        String url = buildUrl(path);
        log.debug("[Dify] DELETE: {}, body: {}", url, body);

        HttpRequest request = HttpRequest.delete(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());
        request.header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);

        if (body != null && !body.isEmpty()) {
            request.body(JSONUtil.toJsonStr(body));
        }

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 上传文件到 Dify
     *
     * @param path     API 路径
     * @param file     要上传的文件
     * @param fieldName 表单字段名
     * @return 响应 JSON 对象
     */
    public JSONObject uploadFile(String path, java.io.File file, String fieldName) {
        String url = buildUrl(path);
        log.debug("[Dify] UPLOAD: {}, file: {}", url, file.getName());

        HttpRequest request = HttpUtil.createPost(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());

        request.form(fieldName, file);

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 上传文件到 Dify（带额外参数）
     *
     * @param path     API 路径
     * @param file     要上传的文件
     * @param fieldName 表单字段名
     * @param params   额外参数
     * @return 响应 JSON 对象
     */
    public JSONObject uploadFile(String path, java.io.File file, String fieldName, Map<String, Object> params) {
        String url = buildUrl(path);
        log.debug("[Dify] UPLOAD: {}, file: {}, params: {}", url, file.getName(), params);

        HttpRequest request = HttpUtil.createPost(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());

        request.form(fieldName, file);
        if (params != null) {
            params.forEach((key, value) -> {
                if (value != null) {
                    request.form(key, value);
                }
            });
        }

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 下载文件
     *
     * @param path    API 路径
     * @return 输入流
     */
    public InputStream downloadFile(String path) {
        String url = buildUrl(path);
        log.debug("[Dify] DOWNLOAD: {}", url);

        HttpRequest request = HttpUtil.createGet(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());

        HttpResponse response = request.execute();
        if (!response.isOk()) {
            throw new RuntimeException("下载文件失败: " + response.getStatus());
        }
        return response.bodyStream();
    }

    /**
     * 构建完整的 API URL
     */
    private String buildUrl(String path) {
        String apiUrl = difyProperties.getApiUrl();
        if (StrUtil.isBlank(apiUrl)) {
            throw new IllegalStateException("Dify API 地址未配置");
        }
        // 移除末尾的斜杠
        apiUrl = StrUtil.removeSuffix(apiUrl, "/");
        // 确保 path 以斜杠开头
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        // 添加 API 版本
        return apiUrl + API_VERSION + path;
    }

    /**
     * 构建认证头
     */
    private String buildAuthHeader() {
        String apiKey = difyProperties.getApiKey();
        if (StrUtil.isBlank(apiKey)) {
            throw new IllegalStateException("Dify API Key 未配置");
        }
        return "Bearer " + apiKey;
    }

    /**
     * 解析响应
     */
    private JSONObject parseResponse(HttpResponse response) {
        if (!response.isOk()) {
            log.error("[Dify] 请求失败: status={}, body={}", response.getStatus(), response.body());
            throw new RuntimeException("Dify API 请求失败: HTTP " + response.getStatus());
        }

        String body = response.body();
        if (StrUtil.isBlank(body)) {
            return new JSONObject();
        }

        try {
            return JSONUtil.parseObj(body);
        } catch (Exception e) {
            log.error("[Dify] 解析响应失败: {}", body, e);
            throw new RuntimeException("Dify API 响应格式错误");
        }
    }
}
