package cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.ccyy.mappingwisdom.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 系统服务入口表（前端服务卡片/按钮）分页 Request VO")
@Data
public class ServiceEntryPageReqVO extends PageParam {

    @Schema(description = "服务名称", example = "天气Agent")
    private String name;

    @Schema(description = "服务分类")
    private String category;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}