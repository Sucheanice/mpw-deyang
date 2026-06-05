package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - RagFlow 文档响应")
@Data
public class RagFlowDocumentRespVO {

    @Schema(description = "文档ID", example = "doc-xxx")
    private String id;

    @Schema(description = "知识库ID", example = "dataset-xxx")
    private String knowledgebaseId;

    @Schema(description = "文档名称", example = "工程测量规范.pdf")
    private String name;

    @Schema(description = "文档类型", example = "doc")
    private String type;

    @Schema(description = "分块方法", example = "naive")
    private String chunkMethod;

    @Schema(description = "分块数量", example = "25")
    private Integer chunkCount;

    @Schema(description = "Token 数量", example = "512")
    private Integer tokenCount;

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

    @Schema(description = "解析器配置")
    private Object parserConfig;

    @Schema(description = "状态", example = "1")
    private String status;

    @Schema(description = "文件位置")
    private String location;

    @Schema(description = "文件大小(字节)")
    private Long size;

    @Schema(description = "来源类型", example = "local")
    private String sourceType;

    @Schema(description = "处理进度 (0.0-1.0)")
    private Double progress;

    @Schema(description = "处理进度消息")
    private String progressMsg;

    @Schema(description = "解析任务运行标识")
    private String run;

}
