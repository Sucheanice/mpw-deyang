package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - RagFlow 数据集分页请求")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RagFlowDatasetPageReqVO extends cn.ccyy.mappingwisdom.framework.common.pojo.PageParam {

    @Schema(description = "数据集名称", example = "测绘知识库")
    private String name;

    @Schema(description = "语言", example = "Chinese")
    private String language;

}
