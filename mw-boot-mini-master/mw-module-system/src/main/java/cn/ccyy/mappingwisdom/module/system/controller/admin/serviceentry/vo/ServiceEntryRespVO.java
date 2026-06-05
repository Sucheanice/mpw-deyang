package cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;
import cn.ccyy.mappingwisdom.framework.excel.core.annotations.DictFormat;
import cn.ccyy.mappingwisdom.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 系统服务入口表（前端服务卡片/按钮） Response VO")
@Data
@ExcelIgnoreUnannotated
public class ServiceEntryRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2337")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "服务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "天气Agent")
    @ExcelProperty("服务名称")
    private String name;

    @Schema(description = "内部编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("内部编码")
    private String code;

    @Schema(description = "服务分类")
    @ExcelProperty("服务分类")
    private String category;

    @Schema(description = "图标URL或图标类名")
    @ExcelProperty("图标")
    private String icon;

    @Schema(description = "描述")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty(value = "是否启用", converter = DictConvert.class)
    @DictFormat("common_status")
    private Boolean enabled;

    @Schema(description = "可见角色", example = "[admin,editor]")
    @ExcelProperty("可见角色")
    private String visibleRoles;

    @Schema(description = "排序号")
    @ExcelProperty("排序号")
    private Integer sortOrder;

    @Schema(description = "服务行为类别", requiredMode = Schema.RequiredMode.REQUIRED, example = "external_url/internal_route/api_action")
    @ExcelProperty(value = "服务行为类别", converter = DictConvert.class)
    @DictFormat("system_service_entry_type")
    private String type;

    @Schema(description = "外部URL", example = "https://www.iocoder.cn")
    @ExcelProperty("外部URL")
    private String targetUrl;

    @Schema(description = "打开方式", example = "_blank")
    @ExcelProperty(value = "打开方式", converter = DictConvert.class)
    @DictFormat("system_service_entry_openin")
    private String openIn;

    @Schema(description = "前端路由")
    @ExcelProperty("前端路由")
    private String routePath;

    @Schema(description = "后端接口路径")
    @ExcelProperty("后端接口路径")
    private String apiEndpoint;

    @Schema(description = "HTTP方法", example = "GET")
    @ExcelProperty("HTTP方法")
    private String apiMethod;

    @Schema(description = "默认请求参数", example = "JSON")
    @ExcelProperty("默认请求参数")
    private String apiDefaultParams;

    @Schema(description = "成功行为", example = "message_only")
    @ExcelProperty(value = "成功行为", converter = DictConvert.class)
    @DictFormat("system_service_entry_success_behavior")
    private String successBehavior;

    @Schema(description = "成功后跳转目标")
    @ExcelProperty("成功后跳转目标")
    private String successTarget;

    @Schema(description = "扩展配置JSON")
    @ExcelProperty("扩展配置JSON")
    private String extConfig;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}