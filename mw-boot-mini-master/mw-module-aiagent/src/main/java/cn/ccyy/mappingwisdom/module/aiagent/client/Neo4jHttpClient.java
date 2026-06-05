package cn.ccyy.mappingwisdom.module.aiagent.client;

import cn.ccyy.mappingwisdom.module.aiagent.config.Neo4jProperties;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Neo4j HTTP API 客户端（用于执行 Cypher 查询）
 *
 * @author 超级管理员
 */
@Component
@Slf4j
public class Neo4jHttpClient {

    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String CONTENT_TYPE_JSON = "application/json";

    @Resource
    private Neo4jProperties neo4jProperties;

    /**
     * 执行 Cypher 查询
     *
     * @param cypher Cypher 查询语句
     * @return 查询结果
     */
    public JSONArray executeCypher(String cypher) {
        return executeCypher(cypher, new JSONObject());
    }

    /**
     * 执行带参数的 Cypher 查询
     *
     * @param cypher  Cypher 查询语句
     * @param params  查询参数
     * @return 查询结果
     */
    public JSONArray executeCypher(String cypher, Map<String, Object> params) {
        String url = buildUrl("/cypher");
        log.debug("[Neo4j] Execute cypher: {}", cypher);

        // 构建请求体
        JSONObject body = new JSONObject();
        body.set("statement", cypher);
        body.set("parameters", new JSONObject(params));
        body.set("database", neo4jProperties.getDatabase());

        HttpRequest request = HttpUtil.createPost(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());
        request.header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);
        request.body(body.toString());

        HttpResponse response = request.execute();
        return parseResponse(response);
    }

    /**
     * 执行带参数的 Cypher 查询，返回单值
     *
     * @param cypher  Cypher 查询语句
     * @param params  查询参数
     * @return 查询结果的第一行的第一个值
     */
    public Object executeCypherForSingle(String cypher, Map<String, Object> params) {
        JSONArray results = executeCypher(cypher, params);
        if (results.isEmpty()) {
            return null;
        }
        JSONArray firstRow = results.getJSONArray(0);
        if (firstRow.isEmpty()) {
            return null;
        }
        return firstRow.get(0);
    }

    /**
     * 批量执行多个查询
     *
     * @param cyphers Cypher 查询语句列表
     * @return 批量结果
     */
    public List<JSONArray> executeBatch(List<String> cyphers) {
        String url = buildUrl("/batch");
        log.debug("[Neo4j] Execute batch, count: {}", cyphers.size());

        JSONArray statements = new JSONArray();
        for (int i = 0; i < cyphers.size(); i++) {
            JSONObject stmt = new JSONObject();
            stmt.set("statement", cyphers.get(i));
            stmt.set("parameters", new JSONObject());
            stmt.set("database", neo4jProperties.getDatabase());
            stmt.set("id", i);
            stmt.set("type", "r");
            statements.add(stmt);
        }

        JSONObject body = new JSONObject();
        body.set("statements", statements);

        HttpRequest request = HttpUtil.createPost(url);
        request.header(HEADER_AUTHORIZATION, buildAuthHeader());
        request.header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON);
        request.body(body.toString());

        HttpResponse response = request.execute();
        return parseBatchResponse(response);
    }

    /**
     * 检查连接是否正常
     *
     * @return 是否连接成功
     */
    public boolean healthCheck() {
        try {
            String url = buildUrl("/");
            HttpRequest request = HttpUtil.createGet(url);
            request.header(HEADER_AUTHORIZATION, buildAuthHeader());
            HttpResponse response = request.execute();
            return response.isOk();
        } catch (Exception e) {
            log.error("[Neo4j] Health check failed", e);
            return false;
        }
    }

    /**
     * 构建完整的 API URL
     */
    private String buildUrl(String path) {
        String apiUrl = neo4jProperties.getApiUrl();
        if (StrUtil.isBlank(apiUrl)) {
            throw new IllegalStateException("Neo4j API 地址未配置");
        }
        // 移除末尾的斜杠
        apiUrl = StrUtil.removeSuffix(apiUrl, "/");
        // 确保 path 以斜杠开头
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        // 移除可能的 /browser 后缀
        apiUrl = StrUtil.removeSuffix(apiUrl, "/browser");
        return apiUrl + "/db/neo4j/tx" + path;
    }

    /**
     * 构建认证头（Basic Auth）
     */
    private String buildAuthHeader() {
        String username = neo4jProperties.getUsername();
        String password = neo4jProperties.getPassword();
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new IllegalStateException("Neo4j 用户名或密码未配置");
        }
        String auth = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(auth.getBytes());
    }

    /**
     * 解析响应（单个查询）
     */
    private JSONArray parseResponse(HttpResponse response) {
        if (!response.isOk()) {
            log.error("[Neo4j] 请求失败: status={}, body={}", response.getStatus(), response.body());
            throw new RuntimeException("Neo4j API 请求失败: HTTP " + response.getStatus());
        }

        String body = response.body();
        if (StrUtil.isBlank(body)) {
            return new JSONArray();
        }

        try {
            JSONObject result = JSONUtil.parseObj(body);
            JSONArray errors = result.getJSONArray("errors");
            if (errors != null && !errors.isEmpty()) {
                String errorMsg = errors.getJSONObject(0).getStr("message");
                log.error("[Neo4j] Cypher 执行错误: {}", errorMsg);
                throw new RuntimeException("Neo4j Cypher 执行错误: " + errorMsg);
            }

            JSONArray results = result.getJSONArray("results");
            if (results == null || results.isEmpty()) {
                return new JSONArray();
            }

            // 返回第一个结果的数据
            return results.getJSONObject(0).getJSONArray("data");
        } catch (Exception e) {
            log.error("[Neo4j] 解析响应失败: {}", body, e);
            throw new RuntimeException("Neo4j API 响应格式错误");
        }
    }

    /**
     * 解析批量响应
     */
    private List<JSONArray> parseBatchResponse(HttpResponse response) {
        if (!response.isOk()) {
            log.error("[Neo4j] 批量请求失败: status={}, body={}", response.getStatus(), response.body());
            throw new RuntimeException("Neo4j API 批量请求失败: HTTP " + response.getStatus());
        }

        String body = response.body();
        if (StrUtil.isBlank(body)) {
            throw new RuntimeException("Neo4j API 响应为空");
        }

        try {
            JSONObject result = JSONUtil.parseObj(body);
            JSONArray errors = result.getJSONArray("errors");
            if (errors != null && !errors.isEmpty()) {
                String errorMsg = errors.getJSONObject(0).getStr("message");
                log.error("[Neo4j] 批量 Cypher 执行错误: {}", errorMsg);
                throw new RuntimeException("Neo4j 批量 Cypher 执行错误: " + errorMsg);
            }

            JSONArray results = result.getJSONArray("results");
            return results.stream()
                    .map(r -> ((JSONObject) r).getJSONArray("data"))
                    .toList();
        } catch (Exception e) {
            log.error("[Neo4j] 解析批量响应失败: {}", body, e);
            throw new RuntimeException("Neo4j API 批量响应格式错误");
        }
    }
}
