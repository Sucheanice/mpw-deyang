package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import cn.idev.excel.annotation.*;
import cn.ccyy.mappingwisdom.framework.excel.core.annotations.DictFormat;
import cn.ccyy.mappingwisdom.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - Dify应用管理 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DifyAppRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11217")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "应用名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("应用名称")
    private String name;

    @Schema(description = "分类")
    @ExcelProperty(value = "分类", converter = DictConvert.class)
    @DictFormat("system_dify_app_category")
    private String category;

    @Schema(description = "应用类型")
    @ExcelProperty(value = "应用类型", converter = DictConvert.class)
    @DictFormat("system_dify_app_type")
    private Integer type;

    @Schema(description = "URL地址")
    @ExcelProperty("URL地址")
    private String url;

    @Schema(description = "嵌入代码")
    @ExcelProperty("嵌入代码")
    private String embedCode;

    @Schema(description = "描述")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "图标")
    @ExcelProperty("图标")
    private String icon;

    @Schema(description = "是否首页展示", example = "0")
    @ExcelProperty("是否首页展示")
    private Integer showOnHome;

    @Schema(description = "排序")
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0-禁用 1-启用")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status")
    private Integer status;

}
