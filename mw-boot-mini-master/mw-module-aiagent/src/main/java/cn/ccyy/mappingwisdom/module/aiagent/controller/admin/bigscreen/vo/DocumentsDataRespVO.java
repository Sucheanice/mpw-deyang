package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 管理后台 - 文档统计数据响应
 *
 * @author 超级管理员
 */
@Schema(description = "管理后台 - 文档统计数据响应")
@Data
public class DocumentsDataRespVO {

    @Schema(description = "名称列表", example = "['标准规范', '设计书大纲']")
    private List<String> names;

    @Schema(description = "数值列表", example = "[100, 50]")
    private List<Integer> values;

}
