package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ocr文档解析任务新增/修改 Request VO")
@Data
public class AiAgentSaveReqVO {

    @Schema(description = "任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20087")
    private Long id;

    @Schema(description = "原始文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "原始文件名不能为空")
    private String fileName;

    @Schema(description = "上传文件路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "上传文件路径不能为空")
    private String filePath;

    @Schema(description = "文件大小（字节）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "文件大小（字节）不能为空")
    private Long fileSize;

    @Schema(description = "文件类型（pdf/png/jpg等）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "文件类型（pdf/png/jpg等）不能为空")
    private String fileType;

    @Schema(description = "解析结果JSON路径")
    private String resultJsonPath;

    @Schema(description = "解析结果Markdown路径")
    private String resultMdPath;

    @Schema(description = "任务状态（0=待处理，1=处理中，2=解析成功，3=解析失败）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "任务状态（0=待处理，1=处理中，2=解析成功，3=解析失败）不能为空")
    private Integer status;

    @Schema(description = "操作用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "192")
    @NotNull(message = "操作用户ID不能为空")
    private Long userId;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "解析开始时间")
    private LocalDateTime startTime;

    @Schema(description = "解析完成时间")
    private LocalDateTime finishTime;

}