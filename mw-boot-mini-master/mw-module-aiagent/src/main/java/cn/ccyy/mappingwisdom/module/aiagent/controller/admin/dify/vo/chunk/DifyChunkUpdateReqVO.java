package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chunk;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Dify 分块更新请求 VO
 */
@Schema(description = "管理后台 - Dify 分块更新请求")
@Data
public class DifyChunkUpdateReqVO {

    @Schema(description = "分块ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "新的内容")
    private String content;

    @Schema(description = "关键词")
    private String keywords;
}
