package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - ocr文档解析任务 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AiAgentRespVO {

    @Schema(description = "任务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20087")
    @ExcelProperty("任务ID")
    private Long id;

    @Schema(description = "原始文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("原始文件名")
    private String fileName;

    @Schema(description = "上传文件路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("上传文件路径")
    private String filePath;

    @Schema(description = "文件大小（字节）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件类型（pdf/png/jpg等）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("文件类型（pdf/png/jpg等）")
    private String fileType;

    @Schema(description = "解析结果JSON路径")
    @ExcelProperty("解析结果JSON路径")
    private String resultJsonPath;

    @Schema(description = "解析结果Markdown路径")
    @ExcelProperty("解析结果Markdown路径")
    private String resultMdPath;

    @Schema(description = "任务状态（0=待处理，1=处理中，2=解析成功，3=解析失败）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("任务状态（0=待处理，1=处理中，2=解析成功，3=解析失败）")
    private Integer status;

    @Schema(description = "操作用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "192")
    @ExcelProperty("操作用户ID")
    private Long userId;

    @Schema(description = "错误信息")
    @ExcelProperty("错误信息")
    private String errorMsg;

    @Schema(description = "解析开始时间")
    @ExcelProperty("解析开始时间")
    private LocalDateTime startTime;

    @Schema(description = "解析完成时间")
    @ExcelProperty("解析完成时间")
    private LocalDateTime finishTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}