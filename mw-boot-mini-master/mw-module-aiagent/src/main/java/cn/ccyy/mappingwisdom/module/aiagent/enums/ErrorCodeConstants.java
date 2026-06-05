package cn.ccyy.mappingwisdom.module.aiagent.enums;

import cn.ccyy.mappingwisdom.framework.common.exception.ErrorCode;

/**
 * AiAgent 模块 错误码枚举类
 * <p>
 * 约定：aiagent 模块，使用 1-020-000-000 ~ 1-020-999-999 段
 * 为避免和已有模块冲突，这里从 1-020-000-000 开始，后续新增时依次递增或按功能预留区间。
 */
public interface ErrorCodeConstants {

    // ========== OCR 文档解析任务 1-020-000-000 ==========
    /**
     * OCR 文档解析任务不存在
     * 使用在根据任务 ID / 编号查询、更新、删除时找不到记录的场景。
     */
    ErrorCode AI_AGENT_NOT_EXISTS = new ErrorCode(1_020_000_000, "ocr文档解析任务不存在");

    // ========== RagFlow 数据集管理 1-020-010-000 ==========
    /**
     * RagFlow API 调用失败
     */
    ErrorCode RAGFLOW_API_ERROR = new ErrorCode(1_020_010_000, "RagFlow API 调用失败：{0}");

    /**
     * RagFlow 数据集不存在
     */
    ErrorCode RAGFLOW_DATASET_NOT_EXISTS = new ErrorCode(1_020_010_001, "RagFlow 数据集不存在：{0}");

    /**
     * RagFlow 文档不存在
     */
    ErrorCode RAGFLOW_DOCUMENT_NOT_EXISTS = new ErrorCode(1_020_010_002, "RagFlow 文档不存在：{0}");

    /**
     * RagFlow 上传文件失败
     */
    ErrorCode RAGFLOW_UPLOAD_FILE_ERROR = new ErrorCode(1_020_010_003, "RagFlow 上传文件失败：{0}");

    /**
     * RagFlow 下载文件失败
     */
    ErrorCode RAGFLOW_DOWNLOAD_FILE_ERROR = new ErrorCode(1_020_010_004, "RagFlow 下载文件失败：{0}");

    /**
     * RagFlow API 返回为空
     */
    ErrorCode RAGFLOW_API_RESPONSE_NULL = new ErrorCode(1_020_010_005, "RagFlow API 返回为空");

    // ========== Dify 数据集管理 1-020-020-000 ==========

    /**
     * Dify API 调用失败
     */
    ErrorCode DIFY_API_ERROR = new ErrorCode(1_020_020_000, "Dify API 调用失败：{0}");

    /**
     * Dify 数据集不存在
     */
    ErrorCode DIFY_DATASET_NOT_EXISTS = new ErrorCode(1_020_020_001, "Dify 知识库不存在：{0}");

    /**
     * Dify 文档不存在
     */
    ErrorCode DIFY_DOCUMENT_NOT_EXISTS = new ErrorCode(1_020_020_002, "Dify 文档不存在：{0}");

    /**
     * Dify 上传文件失败
     */
    ErrorCode DIFY_UPLOAD_FILE_ERROR = new ErrorCode(1_020_020_003, "Dify 上传文件失败：{0}");

    /**
     * Dify 下载文件失败
     */
    ErrorCode DIFY_DOWNLOAD_FILE_ERROR = new ErrorCode(1_020_020_004, "Dify 下载文件失败：{0}");

    /**
     * Dify API 返回为空
     */
    ErrorCode DIFY_API_RESPONSE_NULL = new ErrorCode(1_020_020_005, "Dify API 返回为空");

    /**
     * Dify API 未配置
     */
    ErrorCode DIFY_NOT_CONFIGURED = new ErrorCode(1_020_020_006, "Dify API 未配置，请联系管理员");

    // ========== Dify 应用管理 1-020-030-000 ==========

    /**
     * Dify 应用不存在
     */
    ErrorCode DIFY_APP_NOT_EXISTS = new ErrorCode(1_020_030_000, "Dify 应用不存在");

    // ========== 智慧大屏 1-020-040-000 ==========

    /**
     * Neo4j API 调用失败
     */
    ErrorCode BIGSCREEN_NEO4J_ERROR = new ErrorCode(1_020_040_000, "Neo4j API 调用失败：{0}");

    /**
     * RagFlow 知识库不存在
     */
    ErrorCode BIGSCREEN_KNOWLEDGE_BASE_NOT_EXISTS = new ErrorCode(1_020_040_001, "知识库不存在：{0}");

    /**
     * 智慧大屏查询参数错误
     */
    ErrorCode BIGSCREEN_PARAM_ERROR = new ErrorCode(1_020_040_002, "智慧大屏查询参数错误：{0}");

}
