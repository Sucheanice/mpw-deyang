package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 知识图谱数据响应
 *
 * @author 超级管理员
 */
@Schema(description = "管理后台 - 知识图谱数据响应")
@Data
public class KnowledgeGraphDataRespVO {

    @Schema(description = "分类名称", example = "大地测量")
    private String name;

    @Schema(description = "节点数量", example = "100")
    private Integer value;

}
