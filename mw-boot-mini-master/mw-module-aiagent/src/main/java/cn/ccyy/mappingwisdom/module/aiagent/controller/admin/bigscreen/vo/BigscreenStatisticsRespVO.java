package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 管理后台 - 智慧大屏统计响应
 *
 * @author 超级管理员
 */
@Schema(description = "管理后台 - 智慧大屏统计响应")
@Data
public class BigscreenStatisticsRespVO {

    @Schema(description = "知识库数量")
    private Integer knowledgeBaseCount;

    @Schema(description = "文档总数")
    private Integer documentCount;

    @Schema(description = "知识块(Chunk)总数")
    private Long chunkCount;

    @Schema(description = "Token总数")
    private Long tokenCount;

    @Schema(description = "知识图谱节点总数")
    private Long graphNodeCount;

    @Schema(description = "知识图谱关系总数")
    private Long graphRelationCount;

}
