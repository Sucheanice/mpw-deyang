package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - 更新 RagFlow 文档请求")
@Data
public class RagFlowDocumentUpdateReqVO {

    @Schema(description = "文档名称", example = "工程测量规范.pdf")
    private String name;

    @Schema(description = "分块方法", example = "naive")
    private String chunkMethod;

    @Schema(description = "解析器配置")
    private Map<String, Object> parserConfig;

}
