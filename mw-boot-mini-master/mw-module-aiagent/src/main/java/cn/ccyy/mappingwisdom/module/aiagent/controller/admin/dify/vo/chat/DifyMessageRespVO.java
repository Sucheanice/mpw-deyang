package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Dify 消息响应 VO
 */
@Schema(description = "管理后台 - Dify 消息响应")
@Data
public class DifyMessageRespVO {

    @Schema(description = "消息ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String messageId;

    @Schema(description = "会话ID", example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    private String conversationId;

    @Schema(description = "角色", example = "user")
    private String role;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "Token 数量", example = "512")
    private Integer tokens;

    @Schema(description = "引用列表")
    private List<Map<String, Object>> citation;

    @Schema(description = "建议问题列表")
    private List<String> suggested;
}
