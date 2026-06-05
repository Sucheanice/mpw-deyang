package cn.ccyy.mappingwisdom.module.aiagent.client;

import cn.hutool.core.util.StrUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RagFlow API 请求体构建工具类
 * <p>
 * 封装 Map 构建逻辑，减少代码重复，统一请求体构建方式
 * <p>
 * 支持链式调用，例如：
 * <pre>
 * Map&lt;String, Object&gt; params = RagFlowRequestBuilder.builder()
 *     .put("id", "xxx")
 *     .put("page", 1)
 *     .put("name", null);  // null 值会被忽略
 * </pre>
 */
public class RagFlowRequestBuilder {

    /**
     * 支持链式调用的 Map 实现
     * <p>
     * put 方法返回 this，支持链式调用
     * putIfNotNull 和 putIfNotBlank 方法在值为空时不会添加到 Map 中
     */
    public static class RequestMap extends HashMap<String, Object> {

        public RequestMap() {
            super();
        }

        public RequestMap(int initialCapacity) {
            super(initialCapacity);
        }

        /**
         * 添加键值对，返回 this 支持链式调用
         */
        @Override
        public RequestMap put(String key, Object value) {
            super.put(key, value);
            return this;
        }

        /**
         * 当值不为 null 时添加键值对，返回 this 支持链式调用
         */
        public <T> RequestMap putIfNotNull(String key, T value) {
            if (value != null) {
                super.put(key, value);
            }
            return this;
        }

        /**
         * 当值不为空（String 不为 blank，Collection 不为 empty）时添加键值对，返回 this 支持链式调用
         */
        @SuppressWarnings("unchecked")
        public <T> RequestMap putIfNotBlank(String key, T value) {
            if (value instanceof String && StrUtil.isBlank((String) value)) {
                return this;
            }
            if (value instanceof List && ((List<?>) value).isEmpty()) {
                return this;
            }
            if (value != null) {
                super.put(key, value);
            }
            return this;
        }
    }

    // ==================== 基础构建 ====================

    /**
     * 创建支持链式调用的请求 Map
     */
    public static RequestMap builder() {
        return new RequestMap();
    }

    /**
     * 创建请求 Map 并添加初始键值对
     */
    public static RequestMap builder(String key, Object value) {
        RequestMap map = new RequestMap();
        map.put(key, value);
        return map;
    }

    // ==================== 条件赋值方法（静态工具方法，兼容旧代码） ====================

    /**
     * 当值不为 null 时添加键值对
     */
    public static <T> Map<String, Object> putIfNotNull(Map<String, Object> map, String key, T value) {
        if (value != null) {
            map.put(key, value);
        }
        return map;
    }

    /**
     * 当值不为空（String 不为 blank，Collection 不为 empty）时添加键值对
     */
    public static <T> Map<String, Object> putIfNotBlank(Map<String, Object> map, String key, T value) {
        if (value instanceof String && StrUtil.isBlank((String) value)) {
            return map;
        }
        if (value instanceof List && ((List<?>) value).isEmpty()) {
            return map;
        }
        if (value != null) {
            map.put(key, value);
        }
        return map;
    }

    // ==================== 分页参数构建 ====================

    /**
     * 构建分页查询参数
     *
     * @param pageNo   页码（从 1 开始）
     * @param pageSize 每页数量
     */
    public static Map<String, Object> buildPageParams(Integer pageNo, Integer pageSize) {
        return builder()
                .put("page", pageNo)
                .put("size", pageSize);
    }

    /**
     * 构建 RagFlow 风格的分页参数（使用 page_size）
     *
     * @param pageNo   页码（从 1 开始）
     * @param pageSize 每页数量
     */
    public static Map<String, Object> buildDocumentPageParams(Integer pageNo, Integer pageSize) {
        return builder()
                .put("page", pageNo)
                .put("page_size", pageSize);
    }

    // ==================== 数据集相关请求体 ====================

    /**
     * 构建创建数据集的请求体
     */
    public static Map<String, Object> buildCreateDatasetBody(String name, String description, String language,
            String embeddingModel, String permission, String chunkMethod, Object parserConfig) {
        return builder()
                .putIfNotBlank("name", name)
                .putIfNotBlank("description", description)
                .putIfNotBlank("language", language)
                .putIfNotBlank("embedding_model", embeddingModel)
                .putIfNotBlank("permission", permission)
                .putIfNotBlank("chunk_method", chunkMethod)
                .putIfNotNull("parser_config", parserConfig);
    }

    /**
     * 构建更新数据集的请求体
     */
    public static Map<String, Object> buildUpdateDatasetBody(String name, String description, String language,
            String embeddingModel, String permission, String chunkMethod, Object parserConfig,
            Double similarityThreshold, Double vectorSimilarityWeight) {
        return builder()
                .putIfNotBlank("name", name)
                .putIfNotBlank("description", description)
                .putIfNotBlank("language", language)
                .putIfNotBlank("embedding_model", embeddingModel)
                .putIfNotBlank("permission", permission)
                .putIfNotBlank("chunk_method", chunkMethod)
                .putIfNotNull("parser_config", parserConfig)
                .putIfNotNull("similarity_threshold", similarityThreshold)
                .putIfNotNull("vector_similarity_weight", vectorSimilarityWeight);
    }

    // ==================== 文档相关请求体 ====================

    /**
     * 构建更新文档的请求体
     */
    public static Map<String, Object> buildUpdateDocumentBody(String name, String chunkMethod, Object parserConfig) {
        return builder()
                .putIfNotBlank("name", name)
                .putIfNotBlank("chunk_method", chunkMethod)
                .putIfNotNull("parser_config", parserConfig);
    }

    /**
     * 构建删除 ID 列表的请求体
     */
    public static Map<String, Object> buildDeleteIdsBody(List<String> ids) {
        return builder()
                .putIfNotNull("ids", ids);
    }

    /**
     * 构建解析文档的请求体
     */
    public static Map<String, Object> buildParseDocumentBody(List<String> documentIds) {
        return builder()
                .put("document_ids", documentIds);
    }

    // ==================== Chunk 相关请求体 ====================

    /**
     * 构建更新 Chunk 的请求体
     */
    public static Map<String, Object> buildUpdateChunkBody(String content) {
        return builder()
                .putIfNotBlank("content", content);
    }

    // ==================== 检索相关请求体 ====================

    /**
     * 构建检索请求体
     */
    public static Map<String, Object> buildRetrievalBody(String query, Integer topK) {
        return builder()
                .putIfNotBlank("query", query)
                .putIfNotNull("topk", topK);
    }

}
