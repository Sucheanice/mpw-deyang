package cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 系统服务入口表（前端服务卡片/按钮）新增/修改 Request VO")
@Data
public class ServiceEntrySaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2337")
    private Long id;

    @Schema(description = "服务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "天气Agent")
    @NotEmpty(message = "服务名称不能为空")
    private String name;

    @Schema(description = "内部编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内部编码不能为空")
    private String code;

    @Schema(description = "服务分类")
    private String category;

    @Schema(description = "图标URL或图标类名")
    private String icon;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否启用不能为空")
    private Boolean enabled;

    @Schema(description = "可见角色", example ="[admin,editor]")
    private String visibleRoles;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "服务行为类别", requiredMode = Schema.RequiredMode.REQUIRED, example = "external_url/internal_route/api_action")
    @NotEmpty(message = "服务行为类别不能为空")
    private String type;

    @Schema(description = "外部URL", example = "https://www.iocoder.cn")
    private String targetUrl;

    @Schema(description = "打开方式", example = "_blank")
    private String openIn;

    @Schema(description = "前端路由")
    private String routePath;

    @Schema(description = "后端接口路径")
    private String apiEndpoint;

    @Schema(description = "HTTP方法", example = "GET")
    private String apiMethod;

    @Schema(description = "默认请求参数", example = "JSON")
    private String apiDefaultParams;

    @Schema(description = "成功行为", example = "message_only")
    private String successBehavior;

    @Schema(description = "成功后跳转目标")
    private String successTarget;

    @Schema(description = "扩展配置JSON")
    private String extConfig;

}