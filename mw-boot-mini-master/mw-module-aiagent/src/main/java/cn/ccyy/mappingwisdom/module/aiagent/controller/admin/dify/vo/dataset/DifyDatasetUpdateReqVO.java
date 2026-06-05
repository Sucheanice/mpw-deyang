package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.dataset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

/**
 * Dify 知识库更新请求 VO
 */
@Schema(description = "管理后台 - Dify 知识库更新请求")
@Data
public class DifyDatasetUpdateReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "主键ID不能为空")
    private Long id;

    @Schema(description = "Dify 知识库外部ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String externalId;

    @Schema(description = "知识库名称", example = "技术文档知识库")
    @Length(max = 255, message = "知识库名称长度不能超过 255")
    private String name;

    @Schema(description = "知识库描述")
    @Length(max = 1000, message = "知识库描述长度不能超过 1000")
    private String description;

    @Schema(description = "embedding 模型", example = "text-embedding-3-small")
    @Length(max = 64, message = "embedding 模型长度不能超过 64")
    private String embeddingModel;

    @Schema(description = "分块方法", example = "naive")
    @Length(max = 32, message = "分块方法长度不能超过 32")
    private String chunkMethod;

    @Schema(description = "解析规则配置（JSON 格式）")
    private String parserConfig;

    @Schema(description = "状态：0-禁用 1-启用", example = "1")
    private Integer status;
}
