package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Dify 会话响应 VO
 */
@Schema(description = "管理后台 - Dify 会话响应")
@Data
public class DifyConversationRespVO {

    @Schema(description = "主键ID", example = "1")
    private Long id;

    @Schema(description = "Dify 会话外部ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String externalId;

    @Schema(description = "会话摘要", example = "用户询问关于XXX的问题")
    private String summary;

    @Schema(description = "用户ID", example = "user123")
    private String userId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
