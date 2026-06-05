package cn.ccyy.mappingwisdom.module.aiagent.client;

import cn.ccyy.mappingwisdom.module.aiagent.config.RagFlowProperties;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * RagFlow HTTP API 客户端
 *
 * @author 超级管理员
 */
@Component
@Slf4j
public class RagFlowHttpClient {

    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String CONTENT_TYPE_MULTIPART = "multipart/form-data";

    @Resource
    private RagFlowProperties ragFlowProperties;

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
        log.debug("[RagFlow] GET: {}, params: {}", url, params);

        HttpRequest request = HttpUtil.createGet(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());
        request.header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);

        if (!params.isEmpty()) {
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
        log.debug("[RagFlow] POST: {}, body: {}", url, body);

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
        log.debug("[RagFlow] PUT: {}, body: {}", url, body);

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
        log.debug("[RagFlow] DELETE: {}, body: {}", url, body);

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
     * 上传文件到 RagFlow
     *
     * @param path     API 路径
     * @param file     要上传的文件
     * @param fieldName 表单字段名
     * @return 响应 JSON 对象
     */
    public JSONObject uploadFile(String path, File file, String fieldName) {
        String url = buildUrl(path);
        log.debug("[RagFlow] UPLOAD: {}, file: {}", url, file.getName());

        HttpRequest request = HttpUtil.createPost(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());

        request.form(fieldName, file);

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 上传文件到 RagFlow（带额外参数）
     *
     * @param path     API 路径
     * @param file     要上传的文件
     * @param fieldName 表单字段名
     * @param params   额外参数
     * @return 响应 JSON 对象
     */
    public JSONObject uploadFile(String path, File file, String fieldName, Map<String, Object> params) {
        String url = buildUrl(path);
        log.debug("[RagFlow] UPLOAD: {}, file: {}, params: {}", url, file.getName(), params);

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
        log.debug("[RagFlow] DOWNLOAD: {}", url);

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
        String apiUrl = ragFlowProperties.getApiUrl();
        if (StrUtil.isBlank(apiUrl)) {
            throw new IllegalStateException("RagFlow API 地址未配置");
        }
        // 移除末尾的斜杠
        apiUrl = StrUtil.removeSuffix(apiUrl, "/");
        // 确保 path 以斜杠开头
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        return apiUrl + path;
    }

    /**
     * 构建认证头
     */
    private String buildAuthHeader() {
        String apiKey = ragFlowProperties.getApiKey();
        if (StrUtil.isBlank(apiKey)) {
            throw new IllegalStateException("RagFlow API Key 未配置");
        }
        return "Bearer " + apiKey;
    }

    /**
     * 解析响应
     */
    private JSONObject parseResponse(HttpResponse response) {
        if (!response.isOk()) {
            log.error("[RagFlow] 请求失败: status={}, body={}", response.getStatus(), response.body());
            throw new RuntimeException("RagFlow API 请求失败: HTTP " + response.getStatus());
        }

        String body = response.body();
        if (StrUtil.isBlank(body)) {
            return new JSONObject();
        }

        try {
            return JSONUtil.parseObj(body);
        } catch (Exception e) {
            log.error("[RagFlow] 解析响应失败: {}", body, e);
            throw new RuntimeException("RagFlow API 响应格式错误");
        }
    }
}
