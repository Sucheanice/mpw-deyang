package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Dify 对话发送请求 VO
 */
@Schema(description = "管理后台 - Dify 对话发送请求")
@Data
public class DifyChatSendReqVO {

    @Schema(description = "查询内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "什么是RAG技术？")
    private String query;

    @Schema(description = "用户ID", example = "user123")
    private String userId;

    @Schema(description = "会话ID（可选，用于继续对话）")
    private String conversationId;

    @Schema(description = "应用ID")
    private String appId;

    @Schema(description = "输入变量")
    private java.util.Map<String, Object> inputs;

    @Schema(description = "文件ID列表（用于文件对话）")
    private java.util.List<String> fileIds;
}
