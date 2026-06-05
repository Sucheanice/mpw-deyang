package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chunk;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Dify 分块响应 VO
 */
@Schema(description = "管理后台 - Dify 分块响应")
@Data
public class DifyChunkRespVO {

    @Schema(description = "分块ID", example = "1")
    private Long id;

    @Schema(description = "文档ID", example = "1")
    private Long documentId;

    @Schema(description = "Dify 分块外部ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String externalId;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "Token 数量", example = "512")
    private Integer tokens;

    @Schema(description = "分块序号", example = "1")
    private Integer index;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
