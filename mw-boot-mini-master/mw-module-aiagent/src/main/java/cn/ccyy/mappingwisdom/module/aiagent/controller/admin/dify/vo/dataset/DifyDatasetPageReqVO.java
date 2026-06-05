package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.dataset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Dify 知识库分页请求 VO
 */
@Schema(description = "管理后台 - Dify 知识库分页请求")
@Data
public class DifyDatasetPageReqVO {

    @Schema(description = "页码", example = "1")
    private Integer pageNo = 1;

    @Schema(description = "每页条数", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "知识库名称", example = "技术文档")
    private String name;
}
