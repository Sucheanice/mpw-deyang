package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * RagFlow 流式对话请求
 * 用于前端与 RagFlow AI 服务交互
 */
@Schema(description = "管理后台 - RagFlow 流式对话请求")
@Data
public class RagFlowChatReqVO {

    @Schema(description = "用户问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "请帮我评判这个测绘成果的质量")
    @NotBlank(message = "用户问题不能为空")
    private String query;

    @Schema(description = "用户标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "user123")
    @NotBlank(message = "用户标识不能为空")
    private String user;

    @Schema(description = "会话ID（可选，用于继续对话）", example = "conv-xxx")
    private String conversationId;

    @Schema(description = "聊天助手ID", example = "chat-xxx")
    private String chatAssistantId;

    @Schema(description = "App 变量（可选）", example = "{\"km_name\": \"地形图\"}")
    private Map<String, Object> inputs;

    @Schema(description = "文件列表（可选）")
    private String files;

}