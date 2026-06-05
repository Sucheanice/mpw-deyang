package cn.ccyy.mappingwisdom.module.aiagent.service.dify;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chunk.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.dataset.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document.*;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Dify 知识库服务接口
 *
 * @author 超级管理员
 */
public interface DifyDatasetService {

    // ==================== Dataset 数据集管理 ====================

    /**
     * 获取数据集分页列表
     *
     * @param pageReqVO 分页请求
     * @return 分页结果
     */
    PageResult<DifyDatasetRespVO> getDatasetPage(DifyDatasetPageReqVO pageReqVO);

    /**
     * 获取数据集详情
     *
     * @param datasetId 数据集ID
     * @return 数据集详情
     */
    DifyDatasetRespVO getDataset(String datasetId);

    /**
     * 创建数据集
     *
     * @param createReqVO 创建请求
     * @return 创建的数据集
     */
    DifyDatasetRespVO createDataset(DifyDatasetCreateReqVO createReqVO);

    /**
     * 更新数据集
     *
     * @param updateReqVO 更新请求
     * @return 更新后的数据集
     */
    DifyDatasetRespVO updateDataset(DifyDatasetUpdateReqVO updateReqVO);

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
    PageResult<DifyDocumentRespVO> getDocumentPage(DifyDocumentPageReqVO pageReqVO);

    /**
     * 获取文档详情
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @return 文档详情
     */
    DifyDocumentRespVO getDocument(String datasetId, String documentId);

    /**
     * 上传文档到数据集
     *
     * @param datasetId 数据集ID
     * @param file 文件
     * @return 上传结果
     */
    DifyDocumentRespVO uploadDocument(String datasetId, File file);

    /**
     * 更新文档
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @param updateReqVO 更新请求
     * @return 更新后的文档
     */
    DifyDocumentRespVO updateDocument(String datasetId, String documentId, DifyDocumentUpdateReqVO updateReqVO);

    /**
     * 删除文档
     *
     * @param datasetId 数据集ID
     * @param documentIds 文档ID列表
     */
    void deleteDocument(String datasetId, List<String> documentIds);

    /**
     * 获取文档索引状态
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @return 索引状态
     */
    DifyDocumentIndexingStatusRespVO getDocumentIndexingStatus(String datasetId, String documentId);

    /**
     * 批量更新文档状态
     *
     * @param datasetId 数据集ID
     * @param documentIds 文档ID列表
     * @param status 新状态
     */
    void batchUpdateDocumentStatus(String datasetId, List<String> documentIds, String status);

    // ==================== Chunk 分块管理 ====================

    /**
     * 获取 Chunk 列表
     *
     * @param pageReqVO 分页请求
     * @return 分页结果
     */
    PageResult<DifyChunkRespVO> getChunkPage(DifyChunkPageReqVO pageReqVO);

    /**
     * 更新 Chunk
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @param chunkId Chunk ID
     * @param updateReqVO 更新请求
     * @return 更新后的 Chunk
     */
    DifyChunkRespVO updateChunk(String datasetId, String documentId, String chunkId, DifyChunkUpdateReqVO updateReqVO);

    /**
     * 删除 Chunk
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @param chunkIds Chunk ID 列表
     */
    void deleteChunk(String datasetId, String documentId, List<String> chunkIds);

    /**
     * 添加 Chunk
     *
     * @param datasetId 数据集ID
     * @param documentId 文档ID
     * @param content 内容
     * @return 新增的 Chunk
     */
    DifyChunkRespVO addChunk(String datasetId, String documentId, String content);

    // ==================== 工具方法 ====================

    /**
     * 获取 Dify 基础 URL
     *
     * @return 基础 URL
     */
    String getBaseUrl();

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

}
