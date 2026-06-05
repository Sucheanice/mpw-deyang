package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - RagFlow Chunk 分页请求")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RagFlowChunkPageReqVO extends cn.ccyy.mappingwisdom.framework.common.pojo.PageParam {

    @Schema(description = "数据集ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "527fa74891e811ef9c650242ac120006")
    private String datasetId;

    @Schema(description = "文档ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "doc-xxx")
    private String documentId;

    @Schema(description = "关键词搜索", example = "测量")
    private String keywords;

}
