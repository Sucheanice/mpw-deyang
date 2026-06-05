package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import cn.hutool.json.JSONObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - RagFlow 数据集响应")
@Data
public class RagFlowDatasetRespVO {

    @Schema(description = "数据集ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "527fa74891e811ef9c650242ac120006")
    private String id;

    @Schema(description = "数据集名称", example = "test_1")
    private String name;

    @Schema(description = "数据集描述")
    private String description;

    @Schema(description = "语言", example = "English")
    private String language;

    @Schema(description = "嵌入模型", example = "BAAI/bge-large-zh-v1.5")
    private String embeddingModel;

    @Schema(description = "权限（me 或 team）", example = "me")
    private String permission;

    @Schema(description = "分块方法", example = "naive")
    private String chunkMethod;

    @Schema(description = "文档数量", example = "5")
    private Integer documentCount;

    @Schema(description = "分块数量", example = "128")
    private Integer chunkCount;

    @Schema(description = "Token 数量", example = "1024")
    private Integer tokenNum;

    @Schema(description = "创建时间")
    private Long createTime;

    @Schema(description = "创建时间格式化", example = "Thu, 24 Oct 2024 09:14:07 GMT")
    private String createDate;

    @Schema(description = "更新时间")
    private Long updateTime;

    @Schema(description = "更新时间格式化", example = "Thu, 24 Oct 2024 09:14:07 GMT")
    private String updateDate;

    @Schema(description = "创建者ID")
    private String createdBy;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "相似度阈值", example = "0.2")
    private Double similarityThreshold;

    @Schema(description = "向量相似度权重", example = "0.3")
    private Double vectorSimilarityWeight;

    @Schema(description = "解析器配置")
    private JSONObject parserConfig;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "状态", example = "1")
    private String status;

}
