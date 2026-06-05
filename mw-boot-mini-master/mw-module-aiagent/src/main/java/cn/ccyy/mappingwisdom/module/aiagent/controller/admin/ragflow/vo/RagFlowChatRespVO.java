package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * RagFlow AI 对话响应消息
 * 用于接收和解析 RagFlow 的流式响应
 */
@Schema(description = "管理后台 - RagFlow AI 对话响应消息")
@Data
public class RagFlowChatRespVO {

    @Schema(description = "ID", example = "msg-xxx")
    private String id;

    @Schema(description = "名称", example = "智能助手")
    private String name;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "事件类型: message, message_end, error, done", example = "message")
    private String event;

    @Schema(description = "消息ID", example = "msg-xxx")
    @JsonProperty("message_id")
    private String messageId;

    @Schema(description = "会话ID", example = "conv-xxx")
    @JsonProperty("conversation_id")
    private String conversationId;

    @Schema(description = "回答内容（增量）", example = "根据质量检查标准...")
    private String answer;

    @Schema(description = "创建时间戳")
    @JsonProperty("created_at")
    private Long createdAt;

    @Schema(description = "任务ID，用于停止生成")
    @JsonProperty("task_id")
    private String taskId;

    @Schema(description = "错误信息")
    private String error;

    @Schema(description = "错误代码")
    private String code;

    @Schema(description = "响应状态码")
    private Integer status;

    @Schema(description = "是否完成", example = "false")
    private Boolean done;

    @Schema(description = "元数据")
    private Map<String, Object> metadata;

    @Schema(description = "引用数据")
    private Map<String, Object> reference;

}