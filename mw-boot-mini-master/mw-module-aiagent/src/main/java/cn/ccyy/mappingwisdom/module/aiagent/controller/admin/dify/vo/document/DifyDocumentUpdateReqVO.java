package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

/**
 * Dify 文档更新请求 VO
 */
@Schema(description = "管理后台 - Dify 文档更新请求")
@Data
public class DifyDocumentUpdateReqVO {

    @Schema(description = "分块方法", example = "naive")
    @Length(max = 32, message = "分块方法长度不能超过 32")
    private String chunkMethod;

    @Schema(description = "解析规则配置（JSON 格式）")
    private String parserConfig;

    @Schema(description = "重新索引", example = "true")
    private Boolean reIndex;
}
