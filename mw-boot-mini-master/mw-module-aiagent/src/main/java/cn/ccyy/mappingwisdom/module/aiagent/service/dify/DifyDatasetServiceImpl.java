package cn.ccyy.mappingwisdom.module.aiagent.service.dify;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.module.aiagent.client.dify.DifyHttpClient;
import cn.ccyy.mappingwisdom.module.aiagent.config.DifyProperties;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chunk.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.dataset.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document.*;
import cn.ccyy.mappingwisdom.module.aiagent.convert.dify.DifyConvert;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.dify.DifyDocumentDO;
import cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.dify.DifyDocumentMapper;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.InputStream;
import java.util.*;

import static cn.ccyy.mappingwisdom.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.ccyy.mappingwisdom.module.aiagent.enums.ErrorCodeConstants.*;

/**
 * Dify 知识库服务实现
 *
 * @author 超级管理员
 */
@Service
@Slf4j
public class DifyDatasetServiceImpl implements DifyDatasetService {

    // ==================== API 路径常量 ====================
    private static final String API_DATASETS = "/datasets";
    private static final String API_DOCUMENTS = "/datasets/%s/documents";
    private static final String API_DOCUMENT = "/datasets/%s/documents/%s";
    private static final String API_DOCUMENT_STATUS = "/datasets/%s/documents/%s";
    private static final String API_CHUNKS = "/datasets/%s/documents/%s/chunks";
    private static final String API_CHUNK = "/datasets/%s/documents/%s/chunks/%s";
    private static final String API_RETRIEVAL = "/datasets/%s/retrieval";

    @Resource
    private DifyHttpClient difyHttpClient;

    @Resource
    private DifyProperties difyProperties;

    @Resource
    private DifyDocumentMapper difyDocumentMapper;

    // ==================== Dataset 数据集管理 ====================

    @Override
    public PageResult<DifyDatasetRespVO> getDatasetPage(DifyDatasetPageReqVO pageReqVO) {
        // 获取分页参数
        int pageNo = pageReqVO.getPageNo() != null ? pageReqVO.getPageNo() : 1;
        int pageSize = pageReqVO.getPageSize() != null ? pageReqVO.getPageSize() : 10;

        // 构建查询参数
        Map<String, Object> params = new HashMap<>();
        params.put("page", pageNo);
        params.put("limit", pageSize);
        if (StrUtil.isNotBlank(pageReqVO.getName())) {
            params.put("name", pageReqVO.getName());
        }

        // 调用 Dify API
        JSONObject response = difyHttpClient.get(API_DATASETS, params);
        checkDifyResponse(response);

        // 解析数据
        JSONArray data = response.getJSONArray("data");
        List<DifyDatasetRespVO> list = DifyConvert.INSTANCE.convertDatasetList(data);

        // 解析分页信息
        JSONObject pagination = response.getJSONObject("pagination");
        long total = pagination != null ? pagination.getLong("total", (long) data.size()) : data.size();

        return new PageResult<>(list, total);
    }

    @Override
    public DifyDatasetRespVO getDataset(String datasetId) {
        log.info("[Dify] getDataset: datasetId={}", datasetId);

        String path = String.format(API_DATASETS + "/%s", datasetId);
        JSONObject response = difyHttpClient.get(path);
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertDatasetFromApi(response.getJSONObject("data"));
    }

    @Override
    public DifyDatasetRespVO createDataset(DifyDatasetCreateReqVO createReqVO) {
        log.info("[Dify] createDataset: name={}", createReqVO.getName());

        // 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("name", createReqVO.getName());
        if (StrUtil.isNotBlank(createReqVO.getDescription())) {
            body.put("description", createReqVO.getDescription());
        }
        if (StrUtil.isNotBlank(createReqVO.getEmbeddingModel())) {
            body.put("embedding_model", createReqVO.getEmbeddingModel());
        }
        if (StrUtil.isNotBlank(createReqVO.getChunkMethod())) {
            body.put("chunk_method", createReqVO.getChunkMethod());
        }
        if (StrUtil.isNotBlank(createReqVO.getParserConfig())) {
            body.put("parser_config", JSONUtil.parseObj(createReqVO.getParserConfig()));
        }

        // 调用 Dify API
        JSONObject response = difyHttpClient.post(API_DATASETS, body);
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertDatasetFromApi(response.getJSONObject("data"));
    }

    @Override
    public DifyDatasetRespVO updateDataset(DifyDatasetUpdateReqVO updateReqVO) {
        log.info("[Dify] updateDataset: id={}", updateReqVO.getId());

        // 构建请求体
        Map<String, Object> body = new HashMap<>();
        if (StrUtil.isNotBlank(updateReqVO.getName())) {
            body.put("name", updateReqVO.getName());
        }
        if (StrUtil.isNotBlank(updateReqVO.getDescription())) {
            body.put("description", updateReqVO.getDescription());
        }

        String path = String.format(API_DATASETS + "/%s", updateReqVO.getId());
        JSONObject response = difyHttpClient.put(path, body);
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertDatasetFromApi(response.getJSONObject("data"));
    }

    @Override
    public void deleteDataset(List<String> datasetIds) {
        if (CollUtil.isEmpty(datasetIds)) {
            return;
        }
        log.info("[Dify] deleteDataset: ids={}", datasetIds);

        String path = API_DATASETS + "?ids=" + String.join(",", datasetIds);
        JSONObject response = difyHttpClient.delete(path, null);
        checkDifyResponse(response);
    }

    // ==================== Document 文档管理 ====================

    @Override
    public PageResult<DifyDocumentRespVO> getDocumentPage(DifyDocumentPageReqVO pageReqVO) {
        if (pageReqVO.getDatasetId() == null) {
            throw exception(DIFY_DATASET_NOT_EXISTS);
        }

        // 获取分页参数
        int pageNo = pageReqVO.getPageNo() != null ? pageReqVO.getPageNo() : 1;
        int pageSize = pageReqVO.getPageSize() != null ? pageReqVO.getPageSize() : 10;

        // 构建查询参数
        Map<String, Object> params = new HashMap<>();
        params.put("page", pageNo);
        params.put("limit", pageSize);
        if (StrUtil.isNotBlank(pageReqVO.getName())) {
            params.put("keyword", pageReqVO.getName());
        }
        if (StrUtil.isNotBlank(pageReqVO.getStatus())) {
            params.put("status", pageReqVO.getStatus());
        }

        // 调用 Dify API
        String path = String.format(API_DOCUMENTS, pageReqVO.getDatasetId());
        JSONObject response = difyHttpClient.get(path, params);
        checkDifyResponse(response);

        // 解析数据
        JSONArray data = response.getJSONArray("data");
        List<DifyDocumentRespVO> list = DifyConvert.INSTANCE.convertDocumentList(data);

        // 解析分页信息
        JSONObject pagination = response.getJSONObject("pagination");
        long total = pagination != null ? pagination.getLong("total", (long) data.size()) : data.size();

        return new PageResult<>(list, total);
    }

    @Override
    public DifyDocumentRespVO getDocument(String datasetId, String documentId) {
        log.info("[Dify] getDocument: datasetId={}, documentId={}", datasetId, documentId);

        String path = String.format(API_DOCUMENT, datasetId, documentId);
        JSONObject response = difyHttpClient.get(path);
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertDocumentFromApi(response.getJSONObject("data"));
    }

    @Override
    public DifyDocumentRespVO uploadDocument(String datasetId, File file) {
        log.info("[Dify] uploadDocument: datasetId={}, fileName={}", datasetId, file.getName());

        String path = String.format(API_DOCUMENTS + "/upload", datasetId);
        JSONObject response = difyHttpClient.uploadFile(path, file, "file");
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertDocumentFromApi(response.getJSONObject("data"));
    }

    @Override
    public DifyDocumentRespVO updateDocument(String datasetId, String documentId, DifyDocumentUpdateReqVO updateReqVO) {
        log.info("[Dify] updateDocument: datasetId={}, documentId={}", datasetId, documentId);

        // 构建请求体
        Map<String, Object> body = new HashMap<>();
        if (StrUtil.isNotBlank(updateReqVO.getChunkMethod())) {
            body.put("chunk_method", updateReqVO.getChunkMethod());
        }
        if (StrUtil.isNotBlank(updateReqVO.getParserConfig())) {
            body.put("parser_config", JSONUtil.parseObj(updateReqVO.getParserConfig()));
        }
        if (updateReqVO.getReIndex() != null) {
            body.put("re_index", updateReqVO.getReIndex());
        }

        String path = String.format(API_DOCUMENT_STATUS, datasetId, documentId);
        JSONObject response = difyHttpClient.post(path, body);
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertDocumentFromApi(response.getJSONObject("data"));
    }

    @Override
    public void deleteDocument(String datasetId, List<String> documentIds) {
        if (CollUtil.isEmpty(documentIds)) {
            return;
        }
        log.info("[Dify] deleteDocument: datasetId={}, documentIds={}", datasetId, documentIds);

        String path = String.format(API_DOCUMENTS, datasetId) + "?ids=" + String.join(",", documentIds);
        JSONObject response = difyHttpClient.delete(path, null);
        checkDifyResponse(response);
    }

    @Override
    public DifyDocumentIndexingStatusRespVO getDocumentIndexingStatus(String datasetId, String documentId) {
        log.info("[Dify] getDocumentIndexingStatus: datasetId={}, documentId={}", datasetId, documentId);

        String path = String.format(API_DOCUMENT, datasetId, documentId) + "/indexing-status";
        JSONObject response = difyHttpClient.get(path);
        checkDifyResponse(response);

        JSONObject data = response.getJSONObject("data");
        DifyDocumentIndexingStatusRespVO vo = new DifyDocumentIndexingStatusRespVO();
        vo.setDocumentId(documentId);
        vo.setStatus(data.getStr("status"));
        vo.setChunkCount(data.getInt("completed_chunks"));
        vo.setTokens(data.getInt("total_chunks"));

        return vo;
    }

    @Override
    public void batchUpdateDocumentStatus(String datasetId, List<String> documentIds, String status) {
        if (CollUtil.isEmpty(documentIds)) {
            return;
        }
        log.info("[Dify] batchUpdateDocumentStatus: datasetId={}, documentIds={}, status={}", datasetId, documentIds, status);

        Map<String, Object> body = new HashMap<>();
        body.put("ids", documentIds);
        body.put("action", "update_status");
        body.put("status", status);

        String path = String.format(API_DOCUMENTS, datasetId);
        JSONObject response = difyHttpClient.post(path, body);
        checkDifyResponse(response);
    }

    // ==================== Chunk 分块管理 ====================

    @Override
    public PageResult<DifyChunkRespVO> getChunkPage(DifyChunkPageReqVO pageReqVO) {
        if (pageReqVO.getDatasetId() == null || pageReqVO.getDocumentId() == null) {
            throw exception(DIFY_DOCUMENT_NOT_EXISTS);
        }

        // 获取分页参数
        int pageNo = pageReqVO.getPageNo() != null ? pageReqVO.getPageNo() : 1;
        int pageSize = pageReqVO.getPageSize() != null ? pageReqVO.getPageSize() : 10;

        // 构建查询参数
        Map<String, Object> params = new HashMap<>();
        params.put("page", pageNo);
        params.put("limit", pageSize);

        // 调用 Dify API
        String path = String.format(API_CHUNKS, pageReqVO.getDatasetId(), pageReqVO.getDocumentId());
        JSONObject response = difyHttpClient.get(path, params);
        checkDifyResponse(response);

        // 解析数据
        JSONArray data = response.getJSONArray("data");
        List<DifyChunkRespVO> list = DifyConvert.INSTANCE.convertChunkList(data);

        // 解析分页信息
        JSONObject pagination = response.getJSONObject("pagination");
        long total = pagination != null ? pagination.getLong("total", (long) data.size()) : data.size();

        return new PageResult<>(list, total);
    }

    @Override
    public DifyChunkRespVO updateChunk(String datasetId, String documentId, String chunkId, DifyChunkUpdateReqVO updateReqVO) {
        log.info("[Dify] updateChunk: datasetId={}, documentId={}, chunkId={}", datasetId, documentId, chunkId);

        Map<String, Object> body = new HashMap<>();
        if (StrUtil.isNotBlank(updateReqVO.getContent())) {
            body.put("content", updateReqVO.getContent());
        }
        if (StrUtil.isNotBlank(updateReqVO.getKeywords())) {
            body.put("keywords", Arrays.asList(updateReqVO.getKeywords().split(",")));
        }

        String path = String.format(API_CHUNK, datasetId, documentId, chunkId);
        JSONObject response = difyHttpClient.put(path, body);
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertChunkFromApi(response.getJSONObject("data"));
    }

    @Override
    public void deleteChunk(String datasetId, String documentId, List<String> chunkIds) {
        if (CollUtil.isEmpty(chunkIds)) {
            return;
        }
        log.info("[Dify] deleteChunk: datasetId={}, documentId={}, chunkIds={}", datasetId, documentId, chunkIds);

        Map<String, Object> body = new HashMap<>();
        body.put("ids", chunkIds);

        String path = String.format(API_CHUNKS, datasetId, documentId);
        JSONObject response = difyHttpClient.delete(path, body);
        checkDifyResponse(response);
    }

    @Override
    public DifyChunkRespVO addChunk(String datasetId, String documentId, String content) {
        log.info("[Dify] addChunk: datasetId={}, documentId={}", datasetId, documentId);

        Map<String, Object> body = new HashMap<>();
        body.put("content", content);

        String path = String.format(API_CHUNKS, datasetId, documentId);
        JSONObject response = difyHttpClient.post(path, body);
        checkDifyResponse(response);

        return DifyConvert.INSTANCE.convertChunkFromApi(response.getJSONObject("data"));
    }

    // ==================== 工具方法 ====================

    @Override
    public String getBaseUrl() {
        String apiUrl = difyProperties.getApiUrl();
        if (StrUtil.isBlank(apiUrl)) {
            return "http://10.62.11.15";
        }
        // 去掉 /v1 后缀
        if (apiUrl.endsWith("/v1")) {
            return apiUrl.substring(0, apiUrl.length() - 3);
        }
        return apiUrl;
    }

    @Override
    public InputStream downloadDocument(String datasetId, String documentId) {
        log.info("[Dify] downloadDocument: datasetId={}, documentId={}", datasetId, documentId);

        String path = String.format(API_DOCUMENT, datasetId, documentId) + "/download";
        return difyHttpClient.downloadFile(path);
    }

    @Override
    public List<Map<String, Object>> retrieval(String datasetId, String query, int topK) {
        log.info("[Dify] retrieval: datasetId={}, query={}, topK={}", datasetId, query, topK);

        Map<String, Object> body = new HashMap<>();
        body.put("query", query);
        body.put("topk", topK);

        String path = String.format(API_RETRIEVAL, datasetId);
        JSONObject response = difyHttpClient.post(path, body);
        checkDifyResponse(response);

        // 解析返回结果
        JSONArray records = response.getJSONArray("records");
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            JSONObject record = records.getJSONObject(i);
            result.add(record);
        }
        return result;
    }

    // ==================== 私有方法 ====================

    /**
     * 检查 Dify API 响应
     */
    private void checkDifyResponse(JSONObject response) {
        if (response == null) {
            throw new RuntimeException("Dify API 响应为空");
        }
        Integer code = response.getInt("code");
        if (code == null || code != 0) {
            String message = response.getStr("message");
            log.error("[Dify] API 调用失败: code={}, message={}", code, message);
            throw new RuntimeException("Dify API 调用失败: " + message);
        }
    }
}
