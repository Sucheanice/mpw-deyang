package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Dify 文档分页请求 VO
 */
@Schema(description = "管理后台 - Dify 文档分页请求")
@Data
public class DifyDocumentPageReqVO {

    @Schema(description = "知识库ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasetId;

    @Schema(description = "页码", example = "1")
    private Integer pageNo = 1;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "文档名称", example = "技术文档")
    private String name;

    @Schema(description = "索引状态", example = "completed")
    private String status;
}
