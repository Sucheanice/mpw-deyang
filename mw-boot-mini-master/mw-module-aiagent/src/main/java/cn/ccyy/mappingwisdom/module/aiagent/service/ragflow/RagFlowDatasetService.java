package cn.ccyy.mappingwisdom.module.aiagent.service.ragflow;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.*;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * RagFlow 数据集管理服务接口
 *
 * @author 超级管理员
 */
public interface RagFlowDatasetService {

    // ==================== Dataset 数据集管理 ====================

    /**
     * 获取数据集列表
     *
     * @param pageReqVO 分页请求
     * @return 分页结果
     */
    PageResult<RagFlowDatasetRespVO> getDatasetPage(RagFlowDatasetPageReqVO pageReqVO);

    /**
     * 获取数据集详情
     *
     * @param datasetId 数据集ID
     * @return 数据集详情
     */
    RagFlowDatasetRespVO getDataset(String datasetId);

    /**
     * 创建数据集
     *
     * @param createReqVO 创建请求
     * @return 创建的数据集
     */
    RagFlowDatasetRespVO createDataset(RagFlowDatasetCreateReqVO createReqVO);

    /**
     * 更新数据集
     *
     * @param updateReqVO 更新请求
     * @return 更新后的数据集
     */
    RagFlowDatasetRespVO updateDataset(RagFlowDatasetUpdateReqVO updateReqVO);

    /**
     * 删除数据集
     *
     * @param datasetIds 数据集ID列表
     */
    void deleteDataset(List<String> datasetIds);

    // ==================== Document 文档管理 ====================

    /**
     * 获取文档列表
     *
     * @param pageReqVO 分页请求
     * @return 分页结果
     */
    PageResult<RagFlowDocumentRespVO> getDocumentPage(RagFlowDocumentPageReqVO pageReqVO);

    /**
     * 获取文档详情
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @return 文档详情
     */
    RagFlowDocumentRespVO getDocument(String datasetId, String documentId);

    /**
     * 更新文档
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @param updateReqVO 更新请求
     * @return 更新后的文档
     */
    RagFlowDocumentRespVO updateDocument(String datasetId, String documentId, RagFlowDocumentUpdateReqVO updateReqVO);

    /**
     * 删除文档
     *
     * @param datasetId 数据集ID
     * @param documentIds 文档ID列表
     */
    void deleteDocument(String datasetId, List<String> documentIds);

    /**
     * 解析文档（异步触发）
     *
     * @param datasetId 数据集ID
     * @param documentIds 文档ID列表
     */
    void parseDocument(String datasetId, List<String> documentIds);

    /**
     * 停止解析文档
     *
     * @param datasetId 数据集ID
     * @param documentIds 文档ID列表
     */
    void stopParseDocument(String datasetId, List<String> documentIds);

    // ==================== Chunk 分块管理 ====================

    /**
     * 获取 Chunk 列表
     *
     * @param pageReqVO 分页请求
     * @return 分页结果
     */
    PageResult<RagFlowChunkRespVO> getChunkPage(RagFlowChunkPageReqVO pageReqVO);

    /**
     * 更新 Chunk
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @param chunkId Chunk ID
     * @param content 新的内容
     * @return 更新后的 Chunk
     */
    RagFlowChunkRespVO updateChunk(String datasetId, String documentId, String chunkId, String content);

    /**
     * 删除 Chunk
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @param chunkIds Chunk ID 列表
     */
    void deleteChunk(String datasetId, String documentId, List<String> chunkIds);

    // ==================== 工具方法 ====================

    /**
     * 获取 RagFlow 基础 URL
     *
     * @return 基础 URL
     */
    String getBaseUrl();

    /**
     * 上传文档到数据集
     *
     * @param datasetId 数据集ID
     * @param file 文件
     * @return 上传结果
     */
    List<RagFlowDocumentRespVO> uploadDocument(String datasetId, File file);

    /**
     * 上传文档到数据集（带参数）
     *
     * @param datasetId 数据集ID
     * @param file 文件
     * @param params 额外参数
     * @return 上传结果
     */
    List<RagFlowDocumentRespVO> uploadDocument(String datasetId, File file, Map<String, Object> params);

    /**
     * 下载文档
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @return 文档内容流
     */
    java.io.InputStream downloadDocument(String datasetId, String documentId);

    /**
     * 检索数据集
     *
     * @param datasetId 数据集ID
     * @param query 检索内容
     * @param topK 返回数量
     * @return 检索结果
     */
    List<Map<String, Object>> retrieval(String datasetId, String query, int topK);

    // ==================== Bigscreen 辅助方法 ====================

    /**
     * 根据前缀获取数据集ID列表
     *
     * @param prefix 名称前缀
     * @return 数据集ID列表
     */
    List<String> getDatasetIdsByPrefix(String prefix);

    /**
     * 根据精确名称获取数据集ID列表
     *
     * @param names 名称列表
     * @return 数据集ID列表
     */
    List<String> getDatasetIdsByExactNames(String... names);

    /**
     * 获取指定数据集的文档总数
     *
     * @param datasetIds 数据集ID列表
     * @return 文档总数
     */
    int getTotalDocumentCount(List<String> datasetIds);

    /**
     * 获取所有数据集的文档总数
     *
     * @return 文档总数
     */
    int getAllDocumentCount();

}
