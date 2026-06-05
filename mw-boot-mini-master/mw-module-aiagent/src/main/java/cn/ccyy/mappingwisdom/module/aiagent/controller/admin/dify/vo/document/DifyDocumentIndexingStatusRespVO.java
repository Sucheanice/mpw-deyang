package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Dify 文档索引状态响应 VO
 */
@Schema(description = "管理后台 - Dify 文档索引状态响应")
@Data
public class DifyDocumentIndexingStatusRespVO {

    @Schema(description = "文档ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String documentId;

    @Schema(description = "索引状态", example = "completed")
    private String status;

    @Schema(description = "分块数量", example = "128")
    private Integer chunkCount;

    @Schema(description = "Token 数量", example = "1024")
    private Integer tokens;

    @Schema(description = "停止原因", example = "null")
    private String stopReason;

    @Schema(description = "错误信息")
    private String error;

    @Schema(description = "完成时间")
    private LocalDateTime completedAt;

    @Schema(description = "进度详情列表")
    private java.util.List<IndexingDetail> details;

    /**
     * 索引进度详情
     */
    @Data
    public static class IndexingDetail {

        @Schema(description = "文档ID")
        private String documentId;

        @Schema(description = "文档名称")
        private String name;

        @Schema(description = "状态", example = "indexing")
        private String status;

        @Schema(description = "进度（0-1）", example = "0.5")
        private Double progress;

        @Schema(description = "进度消息")
        private String message;

        @Schema(description = "错误信息")
        private String error;

        @Schema(description = "完成时间")
        private LocalDateTime completedAt;

        @Schema(description = "开始时间")
        private LocalDateTime startedAt;
    }
}
