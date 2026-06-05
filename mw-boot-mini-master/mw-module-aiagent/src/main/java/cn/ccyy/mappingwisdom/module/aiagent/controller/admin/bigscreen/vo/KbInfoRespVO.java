package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 知识库详情响应
 *
 * @author 超级管理员
 */
@Schema(description = "管理后台 - 知识库详情响应")
@Data
public class KbInfoRespVO {

    @Schema(description = "知识库名称", example = "标准规范")
    private String name;

    @Schema(description = "知识块数量", example = "1000")
    private Integer value;

    @Schema(description = "Token数量", example = "50000")
    private Integer value1;

}
