package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 管理后台 - 智慧大屏 Chunk 和 Token 数据响应
 *
 * @author 超级管理员
 */
@Schema(description = "管理后台 - Chunk 和 Token 数据响应")
@Data
public class ChunkAndTokenDataRespVO {

    @Schema(description = "名称列表")
    private List<String> names;

    @Schema(description = "Token值列表")
    private List<Long> tokenValues;

    @Schema(description = "Chunk值列表")
    private List<Integer> chunkValues;

}
