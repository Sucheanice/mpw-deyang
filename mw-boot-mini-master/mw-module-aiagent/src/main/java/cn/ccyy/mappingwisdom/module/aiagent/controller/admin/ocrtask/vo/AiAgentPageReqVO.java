package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.ccyy.mappingwisdom.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - ocr文档解析任务分页 Request VO")
@Data
public class AiAgentPageReqVO extends PageParam {

    @Schema(description = "原始文件名", example = "张三")
    private String fileName;

    @Schema(description = "上传文件路径")
    private String filePath;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件类型（pdf/png/jpg等）", example = "1")
    private String fileType;

    @Schema(description = "解析结果JSON路径")
    private String resultJsonPath;

    @Schema(description = "解析结果Markdown路径")
    private String resultMdPath;

    @Schema(description = "任务状态（0=待处理，1=处理中，2=解析成功，3=解析失败）", example = "2")
    private Integer status;

    @Schema(description = "操作用户ID", example = "192")
    private Long userId;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "解析开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] startTime;

    @Schema(description = "解析完成时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] finishTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}