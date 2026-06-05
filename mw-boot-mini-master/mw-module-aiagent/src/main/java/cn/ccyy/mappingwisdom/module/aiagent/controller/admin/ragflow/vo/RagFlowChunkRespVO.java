package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - RagFlow Chunk 响应")
@Data
public class RagFlowChunkRespVO {

    @Schema(description = "Chunk ID", example = "chunk-xxx")
    private String id;

    @Schema(description = "文档ID", example = "doc-xxx")
    private String documentId;

    @Schema(description = "内容", example = "工程测量是...")
    private String content;

    @Schema(description = "文档名称关键词")
    private String docnmKwd;

    @Schema(description = "可用状态 (1=可用, 0=不可用)")
    private Integer availableInt;

    @Schema(description = "图片ID")
    private String imageId;

    @Schema(description = "重要关键词")
    private String importantKeywords;

    @Schema(description = "位置信息")
    private Object positions;

}
