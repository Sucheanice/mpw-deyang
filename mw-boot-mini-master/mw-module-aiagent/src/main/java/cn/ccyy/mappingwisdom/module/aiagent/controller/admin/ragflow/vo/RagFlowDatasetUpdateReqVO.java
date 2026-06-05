package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - 更新 RagFlow 数据集请求")
@Data
public class RagFlowDatasetUpdateReqVO {

    @Schema(description = "数据集ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "xxx")
    @NotBlank(message = "数据集ID不能为空")
    private String id;

    @Schema(description = "数据集名称", example = "测绘知识库")
    private String name;

    @Schema(description = "数据集描述", example = "包含工程测量、地籍调查等相关知识")
    private String description;

    @Schema(description = "语言", example = "Chinese")
    private String language;

    @Schema(description = "使用的嵌入模型（需要数据集无文档时才能修改）", example = "BAAI/bge-large-zh-v1.5")
    private String embeddingModel;

    @Schema(description = "权限（me 或 team）", example = "me")
    private String permission;

    @Schema(description = "分块方法", example = "naive")
    private String chunkMethod;

    @Schema(description = "解析器配置")
    private Map<String, Object> parserConfig;

    @Schema(description = "相似度阈值", example = "0.2")
    private Double similarityThreshold;

    @Schema(description = "向量相似度权重", example = "0.3")
    private Double vectorSimilarityWeight;

}
