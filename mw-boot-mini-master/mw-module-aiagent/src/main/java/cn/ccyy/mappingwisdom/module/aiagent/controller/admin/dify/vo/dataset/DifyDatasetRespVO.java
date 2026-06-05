package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.dataset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Dify 知识库响应 VO
 */
@Schema(description = "管理后台 - Dify 知识库响应")
@Data
public class DifyDatasetRespVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "Dify 知识库外部ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String externalId;

    @Schema(description = "知识库名称", example = "技术文档知识库")
    private String name;

    @Schema(description = "知识库描述")
    private String description;

    @Schema(description = "文档数量", example = "10")
    private Integer documentCount;

    @Schema(description = "分块数量", example = "128")
    private Integer chunkCount;

    @Schema(description = "Token 数量", example = "1024")
    private Integer tokenCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "状态：0-禁用 1-启用", example = "1")
    private Integer status;
}
