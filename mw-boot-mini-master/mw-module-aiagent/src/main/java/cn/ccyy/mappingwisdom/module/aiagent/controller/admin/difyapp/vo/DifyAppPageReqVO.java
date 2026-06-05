package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.ccyy.mappingwisdom.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - Dify应用管理分页 Request VO")
@Data
public class DifyAppPageReqVO extends PageParam {

    @Schema(description = "应用名称")
    private String name;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "应用类型")
    private Integer type;

    @Schema(description = "状态", example = "0-禁用 1-启用")
    private Integer status;

}
