package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Dify 文档响应 VO
 */
@Schema(description = "管理后台 - Dify 文档响应")
@Data
public class DifyDocumentRespVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "所属知识库ID", example = "1")
    private Long datasetId;

    @Schema(description = "Dify 文档外部ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String externalId;

    @Schema(description = "文档名称", example = "技术文档.pdf")
    private String name;

    @Schema(description = "文件大小（字节）", example = "1024000")
    private Long size;

    @Schema(description = "索引状态", example = "completed")
    private String status;

    @Schema(description = "索引状态描述")
    private String statusText;

    @Schema(description = "Token 数量", example = "1024")
    private Integer tokenCount;

    @Schema(description = "分块数量", example = "128")
    private Integer chunkCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "解析进度（0-1）", example = "0.5")
    private Double progress;

    @Schema(description = "解析进度消息")
    private String progressMsg;
}
