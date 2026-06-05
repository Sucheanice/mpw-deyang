package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chunk;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Dify 分块分页请求 VO
 */
@Schema(description = "管理后台 - Dify 分块分页请求")
@Data
public class DifyChunkPageReqVO {

    @Schema(description = "知识库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasetId;

    @Schema(description = "文档ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long documentId;

    @Schema(description = "页码", example = "1")
    private Integer pageNo = 1;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize = 10;
}
