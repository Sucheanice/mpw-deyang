package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 更新 RagFlow Chunk 请求")
@Data
public class RagFlowChunkUpdateReqVO {

    @Schema(description = "Chunk 内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "内容不能为空")
    private String content;

    @Schema(description = "重要度分数", example = "0.8")
    private Double importance;

}
