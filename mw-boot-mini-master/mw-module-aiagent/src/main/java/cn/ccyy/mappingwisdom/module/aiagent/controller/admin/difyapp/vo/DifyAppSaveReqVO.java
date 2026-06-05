package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - Dify应用管理新增/修改 Request VO")
@Data
public class DifyAppSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11217")
    private Long id;

    @Schema(description = "应用名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "应用名称不能为空")
    private String name;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "应用类型")
    private Integer type;

    @Schema(description = "URL地址")
    private String url;

    @Schema(description = "嵌入代码")
    private String embedCode;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0-禁用 1-启用")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "是否首页展示", example = "0")
    private Integer showOnHome;

    @Schema(description = "备注")
    private String remark;

}
