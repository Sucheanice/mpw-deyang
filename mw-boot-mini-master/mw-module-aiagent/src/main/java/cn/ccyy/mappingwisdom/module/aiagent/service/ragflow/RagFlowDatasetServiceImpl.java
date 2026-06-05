package cn.ccyy.mappingwisdom.module.aiagent.service.ragflow;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.module.aiagent.client.RagFlowHttpClient;
import cn.ccyy.mappingwisdom.module.aiagent.client.RagFlowRequestBuilder;
import cn.ccyy.mappingwisdom.module.aiagent.config.RagFlowProperties;
import cn.ccyy.mappingwisdom.module.aiagent.convert.ragflow.RagFlowConvert;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.enums.ErrorCodeConstants;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

import static cn.ccyy.mappingwisdom.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.ccyy.mappingwisdom.module.aiagent.enums.ErrorCodeConstants.*;

/**
 * RagFlow 数据集管理服务实现
 *
 * @author 超级管理员
 */
@Service
@Slf4j
public class RagFlowDatasetServiceImpl implements RagFlowDatasetService {

    // ==================== API 路径常量 ====================
    private static final String API_DATASETS = "/datasets";
    private static final String API_DOCUMENTS = "/datasets/%s/documents";
    private static final String API_CHUNKS = "/datasets/%s/documents/%s/chunks";
    private static final String API_DOCUMENT_CHUNKS = "/datasets/%s/chunks";
    private static final String API_RETRIEVAL = "/datasets/%s/retrieval";

    @Resource
    private RagFlowHttpClient ragFlowHttpClient;

    @Resource
    private RagFlowProperties ragFlowProperties;

    // ==================== Dataset 数据集管理 ====================

    @Override
    public PageResult<RagFlowDatasetRespVO> getDatasetPage(RagFlowDatasetPageReqVO pageReqVO) {
        // 获取分页参数
        int pageNo = pageReqVO.getPageNo() != null ? pageReqVO.getPageNo() : 1;
        int pageSize = pageReqVO.getPageSize() != null ? pageReqVO.getPageSize() : 10;

        // 构建查询参数
        Map<String, Object> params = RagFlowRequestBuilder.builder()
                .putIfNotBlank("name", pageReqVO.getName())
                .putIfNotBlank("language", pageReqVO.getLanguage())
                .put("page", pageNo)
                .put("page_size", pageSize);

        // 调用 API
        JSONObject response = ragFlowHttpClient.get(API_DATASETS, params);
        checkRagFlowResponse(response);

        // 解析数据
        JSONArray data = response.getJSONArray("data");
        List<RagFlowDatasetRespVO> list = RagFlowConvert.INSTANCE.convertDatasetList(data);

        // RagFlow datasets API 不返回 total，设置为 data 长度表示可能有下一页
        long total = response.containsKey("total") ? response.getLong("total") : (long) data.size();
        if (total == data.size() && data.size() == pageSize) {
            total = (long) pageNo * pageSize + 1;
        }

        return new PageResult<>(list, total);
    }

    @Override
    public RagFlowDatasetRespVO getDataset(String datasetId) {
        log.info("[RagFlow] getDataset: datasetId={}", datasetId);

        // 构建查询参数（使用 RequestMap 支持链式调用）
        RagFlowRequestBuilder.RequestMap params = RagFlowRequestBuilder.builder()
                .put("id", datasetId)
                .put("page", 1)
                .put("page_size", 1);

        // 调用 API
        JSONObject response = ragFlowHttpClient.get(API_DATASETS, params);
        log.info("[RagFlow] getDataset response: code={}, data={}", response.getInt("code"), response.get("data"));

        checkRagFlowResponse(response);

        // 解析返回的数据集列表
        JSONArray data = response.getJSONArray("data");
        if (data == null || data.isEmpty()) {
            throw exception(RAGFLOW_DATASET_NOT_EXISTS, datasetId);
        }

        // 返回第一个匹配的数据集
        return RagFlowConvert.INSTANCE.convertDataset(data.getJSONObject(0));
    }

    private static final String DEFAULT_EMBEDDING_MODEL = "bge-m3.";

    @Override
    public RagFlowDatasetRespVO createDataset(RagFlowDatasetCreateReqVO createReqVO) {
        // 确保嵌入模型有默认值
        String embeddingModel = createReqVO.getEmbeddingModel();
        if (StrUtil.isBlank(embeddingModel)) {
            embeddingModel = DEFAULT_EMBEDDING_MODEL;
        }
        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildCreateDatasetBody(
                createReqVO.getName(),
                createReqVO.getDescription(),
                createReqVO.getLanguage(),
                embeddingModel,
                createReqVO.getPermission(),
                createReqVO.getChunkMethod(),
                createReqVO.getParserConfig()
        );

        // 调用 API
        JSONObject response = ragFlowHttpClient.post(API_DATASETS, body);
        checkRagFlowResponse(response);
        return RagFlowConvert.INSTANCE.convertDataset(response.getJSONObject("data"));
    }

    @Override
    public RagFlowDatasetRespVO updateDataset(RagFlowDatasetUpdateReqVO updateReqVO) {
        String datasetId = updateReqVO.getId();

        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildUpdateDatasetBody(
                updateReqVO.getName(),
                updateReqVO.getDescription(),
                updateReqVO.getLanguage(),
                updateReqVO.getEmbeddingModel(),
                updateReqVO.getPermission(),
                updateReqVO.getChunkMethod(),
                updateReqVO.getParserConfig(),
                updateReqVO.getSimilarityThreshold(),
                updateReqVO.getVectorSimilarityWeight()
        );

        // 调用 API
        String path = API_DATASETS + "/" + datasetId;
        JSONObject response = ragFlowHttpClient.put(path, body);
        checkRagFlowResponse(response);
        return RagFlowConvert.INSTANCE.convertDataset(response.getJSONObject("data"));
    }

    @Override
    public void deleteDataset(List<String> datasetIds) {
        if (CollUtil.isEmpty(datasetIds)) {
            return;
        }
        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildDeleteIdsBody(datasetIds);

        // 调用 API
        JSONObject response = ragFlowHttpClient.delete(API_DATASETS, body);
        checkRagFlowResponse(response);
    }

    // ==================== Document 文档管理 ====================

    @Override
    public PageResult<RagFlowDocumentRespVO> getDocumentPage(RagFlowDocumentPageReqVO pageReqVO) {
        // 构建查询参数
        Map<String, Object> params = RagFlowRequestBuilder.buildDocumentPageParams(
                pageReqVO.getPageNo(), pageReqVO.getPageSize());
        RagFlowRequestBuilder.putIfNotBlank(params, "id", pageReqVO.getId());
        RagFlowRequestBuilder.putIfNotBlank(params, "name", pageReqVO.getName());

        // 调用 API
        String path = String.format(API_DOCUMENTS, pageReqVO.getDatasetId());
        JSONObject response = ragFlowHttpClient.get(path, params);
        return parseDocumentPageResponse(response);
    }

    @Override
    public RagFlowDocumentRespVO getDocument(String datasetId, String documentId) {
        String path = String.format(API_DOCUMENTS, datasetId) + "/" + documentId;
        JSONObject response = ragFlowHttpClient.get(path);
        checkRagFlowResponse(response);
        return RagFlowConvert.INSTANCE.convertDocument(response.getJSONObject("data"));
    }

    @Override
    public RagFlowDocumentRespVO updateDocument(String datasetId, String documentId, RagFlowDocumentUpdateReqVO updateReqVO) {
        String path = String.format(API_DOCUMENTS, datasetId) + "/" + documentId;

        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildUpdateDocumentBody(
                updateReqVO.getName(),
                updateReqVO.getChunkMethod(),
                updateReqVO.getParserConfig()
        );

        // 调用 API
        JSONObject response = ragFlowHttpClient.put(path, body);
        checkRagFlowResponse(response);
        return RagFlowConvert.INSTANCE.convertDocument(response.getJSONObject("data"));
    }

    @Override
    public void deleteDocument(String datasetId, List<String> documentIds) {
        if (CollUtil.isEmpty(documentIds)) {
            return;
        }
        String path = String.format(API_DOCUMENTS, datasetId);
        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildDeleteIdsBody(documentIds);

        // 调用 API
        JSONObject response = ragFlowHttpClient.delete(path, body);
        checkRagFlowResponse(response);
    }

    @Override
    public void parseDocument(String datasetId, List<String> documentIds) {
        if (CollUtil.isEmpty(documentIds)) {
            return;
        }
        String path = String.format(API_DOCUMENT_CHUNKS, datasetId);
        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildParseDocumentBody(documentIds);

        // 调用 API
        JSONObject response = ragFlowHttpClient.post(path, body);
        checkRagFlowResponse(response);
    }

    @Override
    public void stopParseDocument(String datasetId, List<String> documentIds) {
        if (CollUtil.isEmpty(documentIds)) {
            return;
        }
        String path = String.format(API_DOCUMENT_CHUNKS, datasetId);
        // 构建请求体（停止解析也用同样的 document_ids）
        Map<String, Object> body = RagFlowRequestBuilder.buildParseDocumentBody(documentIds);

        // 调用 API（DELETE 方法）
        JSONObject response = ragFlowHttpClient.delete(path, body);
        checkRagFlowResponse(response);
    }

    // ==================== Chunk 分块管理 ====================

    @Override
    public PageResult<RagFlowChunkRespVO> getChunkPage(RagFlowChunkPageReqVO pageReqVO) {
        // 构建查询参数
        Map<String, Object> params = RagFlowRequestBuilder.buildPageParams(
                pageReqVO.getPageNo(), pageReqVO.getPageSize());
        RagFlowRequestBuilder.putIfNotBlank(params, "keywords", pageReqVO.getKeywords());

        // 调用 API
        String path = String.format(API_CHUNKS, pageReqVO.getDatasetId(), pageReqVO.getDocumentId());
        JSONObject response = ragFlowHttpClient.get(path, params);
        return parseChunkPageResponse(response);
    }

    @Override
    public RagFlowChunkRespVO updateChunk(String datasetId, String documentId, String chunkId, String content) {
        String path = String.format(API_CHUNKS, datasetId, documentId) + "/" + chunkId;
        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildUpdateChunkBody(content);

        // 调用 API
        JSONObject response = ragFlowHttpClient.put(path, body);
        checkRagFlowResponse(response);
        return RagFlowConvert.INSTANCE.convertChunk(response.getJSONObject("data"));
    }

    @Override
    public void deleteChunk(String datasetId, String documentId, List<String> chunkIds) {
        if (CollUtil.isEmpty(chunkIds)) {
            return;
        }
        String path = String.format(API_CHUNKS, datasetId, documentId);
        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildDeleteIdsBody(chunkIds);

        // 调用 API
        JSONObject response = ragFlowHttpClient.delete(path, body);
        checkRagFlowResponse(response);
    }

    // ==================== 文件上传 ====================

    /**
     * 上传文档到数据集
     *
     * @param datasetId 数据集ID
     * @param file      文件
     * @return 上传结果
     */
    public List<RagFlowDocumentRespVO> uploadDocument(String datasetId, File file) {
        String path = String.format(API_DOCUMENTS, datasetId);
        JSONObject response = ragFlowHttpClient.uploadFile(path, file, "file");
        checkRagFlowResponse(response);

        // 转换结果
        JSONArray data = response.getJSONArray("data");
        return RagFlowConvert.INSTANCE.convertDocumentList(data);
    }

    /**
     * 上传文档到数据集（带参数）
     *
     * @param datasetId 数据集ID
     * @param file      文件
     * @param params    额外参数
     * @return 上传结果
     */
    public List<RagFlowDocumentRespVO> uploadDocument(String datasetId, File file, Map<String, Object> params) {
        String path = String.format(API_DOCUMENTS, datasetId);
        JSONObject response = ragFlowHttpClient.uploadFile(path, file, "file", params);
        checkRagFlowResponse(response);

        // 转换结果
        JSONArray data = response.getJSONArray("data");
        return RagFlowConvert.INSTANCE.convertDocumentList(data);
    }

    /**
     * 下载文档
     *
     * @param datasetId  数据集ID
     * @param documentId 文档ID
     * @return 文档内容流
     */
    public java.io.InputStream downloadDocument(String datasetId, String documentId) {
        String path = String.format(API_DOCUMENTS, datasetId) + "/" + documentId;
        return ragFlowHttpClient.downloadFile(path);
    }

    // ==================== 工具方法 ====================

    @Override
    public String getBaseUrl() {
        return ragFlowProperties.getBaseUrl();
    }

    /**
     * 检索数据集
     *
     * @param datasetId 数据集ID
     * @param query     检索内容
     * @param topK      返回数量
     * @return 检索结果
     */
    public List<Map<String, Object>> retrieval(String datasetId, String query, int topK) {
        String path = String.format(API_RETRIEVAL, datasetId);
        // 构建请求体
        Map<String, Object> body = RagFlowRequestBuilder.buildRetrievalBody(query, topK);

        // 调用 API
        JSONObject response = ragFlowHttpClient.post(path, body);
        checkRagFlowResponse(response);

        // 解析结果
        JSONObject dataObj = response.getJSONObject("data");
        JSONArray chunks = dataObj.getJSONArray("chunks");
        if (chunks == null) {
            return new ArrayList<>();
        }
        List<Map<String, Object>> results = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            results.add(chunks.getJSONObject(i));
        }
        return results;
    }

    // ==================== Bigscreen 辅助方法 ====================

    /**
     * 根据前缀获取数据集ID列表
     */
    @Override
    public List<String> getDatasetIdsByPrefix(String prefix) {
        PageResult<RagFlowDatasetRespVO> page = getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());
        return page.getList().stream()
                .filter(d -> StrUtil.isNotBlank(d.getName()) && d.getName().startsWith(prefix))
                .map(RagFlowDatasetRespVO::getId)
                .collect(Collectors.toList());
    }

    /**
     * 根据精确名称获取数据集ID列表
     */
    @Override
    public List<String> getDatasetIdsByExactNames(String... names) {
        if (names == null || names.length == 0) {
            return Collections.emptyList();
        }
        PageResult<RagFlowDatasetRespVO> page = getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());
        Set<String> nameSet = new HashSet<>(Arrays.asList(names));
        return page.getList().stream()
                .filter(d -> StrUtil.isNotBlank(d.getName()) && nameSet.contains(d.getName()))
                .map(RagFlowDatasetRespVO::getId)
                .collect(Collectors.toList());
    }

    /**
     * 获取指定数据集的文档总数
     */
    @Override
    public int getTotalDocumentCount(List<String> datasetIds) {
        if (CollUtil.isEmpty(datasetIds)) {
            return 0;
        }
        PageResult<RagFlowDatasetRespVO> page = getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());
        return page.getList().stream()
                .filter(d -> datasetIds.contains(d.getId()))
                .mapToInt(d -> d.getDocumentCount() != null ? d.getDocumentCount() : 0)
                .sum();
    }

    /**
     * 获取所有数据集的文档总数
     */
    @Override
    public int getAllDocumentCount() {
        PageResult<RagFlowDatasetRespVO> page = getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());
        return page.getList().stream()
                .mapToInt(d -> d.getDocumentCount() != null ? d.getDocumentCount() : 0)
                .sum();
    }

    // ==================== 私有方法 ====================

    /**
     * 检查 RagFlow 响应是否成功
     */
    private void checkRagFlowResponse(JSONObject response) {
        if (response == null) {
            throw exception(RAGFLOW_API_RESPONSE_NULL);
        }
        int code = response.getInt("code", -1);
        if (code != 0) {
            String message = response.getStr("message", "未知错误");
            log.error("[RagFlow] API 调用失败: code={}, message={}", code, message);
            throw exception(RAGFLOW_API_ERROR, message);
        }
    }

    /**
     * 解析数据集分页响应
     */
    private PageResult<RagFlowDatasetRespVO> parseDatasetPageResponse(JSONObject response) {
        checkRagFlowResponse(response);
        JSONArray data = response.getJSONArray("data");
        List<RagFlowDatasetRespVO> list = RagFlowConvert.INSTANCE.convertDatasetList(data);

        // 获取总数（如果 API 返回）
        long total = response.containsKey("total") ? response.getLong("total") : list.size();
        return new PageResult<>(list, total);
    }

    /**
     * 解析文档分页响应
     */
    private PageResult<RagFlowDocumentRespVO> parseDocumentPageResponse(JSONObject response) {
        checkRagFlowResponse(response);
        JSONObject dataObj = response.getJSONObject("data");
        JSONArray docs = dataObj.getJSONArray("docs");
        List<RagFlowDocumentRespVO> list = RagFlowConvert.INSTANCE.convertDocumentList(docs);

        long total = dataObj.containsKey("total") ? dataObj.getLong("total") : list.size();
        return new PageResult<>(list, total);
    }

    /**
     * 解析 Chunk 分页响应
     */
    private PageResult<RagFlowChunkRespVO> parseChunkPageResponse(JSONObject response) {
        checkRagFlowResponse(response);
        JSONObject dataObj = response.getJSONObject("data");
        JSONArray chunks = dataObj.getJSONArray("chunks");
        List<RagFlowChunkRespVO> list = RagFlowConvert.INSTANCE.convertChunkList(chunks);

        long total = dataObj.containsKey("total") ? dataObj.getLong("total") : list.size();
        return new PageResult<>(list, total);
    }

}
