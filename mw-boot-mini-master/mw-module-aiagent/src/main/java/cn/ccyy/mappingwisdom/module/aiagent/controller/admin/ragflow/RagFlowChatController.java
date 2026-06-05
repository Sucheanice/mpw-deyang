package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow;

import cn.ccyy.mappingwisdom.framework.common.pojo.CommonResult;
import cn.ccyy.mappingwisdom.framework.security.core.util.SecurityFrameworkUtils;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowChatReqVO;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowChatRespVO;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow.ConversationDO;
import cn.ccyy.mappingwisdom.module.aiagent.service.ragflow.RagFlowService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static cn.ccyy.mappingwisdom.framework.common.pojo.CommonResult.success;

/**
 * RagFlow 聊天控制器
 * 处理与 RagFlow AI 服务的对话交互
 *
 * @author 超级管理员
 */
@Tag(name = "管理后台 - RagFlow 对话服务")
@RestController
@RequestMapping("/aiagent/ragflow/chat")
@Validated
@Slf4j
public class RagFlowChatController {

    @Resource
    private RagFlowService ragFlowService;

    @Resource
    private ObjectMapper objectMapper;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式对话（RagFlow）", description = "使用 EventSource 进行流式响应")
    public void streamChat(
            @RequestParam("message") String message,
            @RequestParam(value = "chat_assistant_id", required = false) String chatAssistantId,
            @RequestParam(value = "conversation_id", required = false) String conversationId,
            @RequestParam(value = "session_id", required = false) String sessionId,
            @RequestParam(value = "user", required = false) String user,
            @RequestParam(value = "first_message", required = false, defaultValue = "false") String firstMessage,
            @RequestParam(value = "token", required = false) String token,
            HttpServletResponse response) throws Exception {

        log.info("==========================================");
        log.info("[RagFlowChatController] streamChat 被调用!");
        log.info("[RagFlowChatController] message={}, chatAssistantId={}, conversationId={}, sessionId={}, user={}, firstMessage={}, token={}",
                message, chatAssistantId, conversationId, sessionId, user, firstMessage, 
                token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null");

        // 设置 SSE 响应头
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");

        // 获取用户标识（使用当前登录用户的 ID，或通过 sessionId 反查）
        Long loginUserId = SecurityFrameworkUtils.getLoginUserId();
        log.info("[RagFlowChatController] SecurityFrameworkUtils.getLoginUserId() = {}", loginUserId);
        
        String userId = null;
        
        // 优先使用登录上下文中的用户 ID
        if (loginUserId != null) {
            userId = loginUserId.toString();
            log.info("[RagFlowChatController] 使用登录用户ID: {}", userId);
        } else if (sessionId != null && !sessionId.isEmpty()) {
            // 如果没有登录上下文，尝试通过 sessionId 反查用户 ID
            userId = ragFlowService.getUserIdBySessionId(sessionId);
            log.info("[RagFlowChatController] 通过sessionId反查用户ID: {}", userId);
        }
        
        // 如果都无法获取，使用 anonymous
        if (userId == null) {
            userId = "anonymous";
            log.warn("[RagFlowChatController] 无法获取用户ID，使用 anonymous");
        }
        
        log.info("[RagFlowChatController] 获取到用户ID: {}", userId);
        
        // 优先使用 chatAssistantId
        String assistantId = chatAssistantId;

        // 存储完整回复（注意：RagFlow 返回的每个 chunk.answer 可能是完整累加内容，只保存最后一个即可）
        final String[] lastAnswer = {null};
        String finalSessionId = sessionId;

        // 如果是第一条消息且没有 sessionId，先创建会话
        boolean isFirstMessage = "true".equalsIgnoreCase(firstMessage);
        if (isFirstMessage && finalSessionId == null && assistantId != null) {
            try {
                log.info("[RagFlowChatController] 创建新会话...");
                RagFlowService.SessionInfo sessionInfo = ragFlowService.createSession(assistantId, userId, message);
                finalSessionId = sessionInfo.getSessionId();
                
                // 保存会话到数据库（包含第一条消息）
                ragFlowService.createAndSaveConversation(finalSessionId, assistantId, userId, message);
                
                log.info("[RagFlowChatController] 创建新会话成功: sessionId={}", finalSessionId);
                
                // 发送 sessionId 给前端
                response.getWriter().write("data: " + objectMapper.writeValueAsString(
                        Map.of("event", "session_created", "session_id", finalSessionId)) + "\n\n");
                response.getWriter().flush();
            } catch (Exception e) {
                log.warn("[RagFlowChatController] 创建会话失败，继续发送消息: {}", e.getMessage());
            }
        }

        // 构建请求对象
        RagFlowChatReqVO requestVO = new RagFlowChatReqVO();
        requestVO.setQuery(message);
        requestVO.setUser(userId);
        requestVO.setConversationId(finalSessionId);
        requestVO.setChatAssistantId(assistantId);

        // 存储完整回复和引用数据
        String[] lastReference = { null };

        // 流式回调 - 将 RagFlow 响应转发给前端，并收集完整回复
        Consumer<RagFlowChatRespVO> onChunk = chunk -> {
            try {
                String json = objectMapper.writeValueAsString(chunk);
                response.getWriter().write("data: " + json + "\n\n");
                response.getWriter().flush();
                
                // 只保存最后一个 answer（因为 RagFlow 返回的可能是完整累加内容）
                if (chunk.getAnswer() != null) {
                    lastAnswer[0] = chunk.getAnswer();
                }
                
                // 收集引用数据（从 message_end 或 done 事件）
                if (("message_end".equals(chunk.getEvent()) || "done".equals(chunk.getEvent()))
                        && chunk.getMetadata() != null) {
                    Object retrieverResources = chunk.getMetadata().get("retriever_resources");
                    if (retrieverResources != null) {
                        lastReference[0] = objectMapper.writeValueAsString(retrieverResources);
                        log.info("[RagFlowChatController] 收集到引用数据: {}", lastReference[0]);
                    }
                }
            } catch (Exception e) {
                log.error("[RagFlowChatController] 发送流式响应失败", e);
            }
        };

        try {
            ragFlowService.streamChat(requestVO, onChunk);
        } catch (Exception e) {
            log.error("[RagFlowChatController] RagFlow API 调用失败", e);
            RagFlowChatRespVO errorResp = new RagFlowChatRespVO();
            errorResp.setEvent("error");
            errorResp.setError("AI 服务调用失败: " + e.getMessage());
            errorResp.setStatus(500);
            try {
                response.getWriter().write("data: " + objectMapper.writeValueAsString(errorResp) + "\n\n");
                response.getWriter().flush();
            } catch (Exception ex) {
                log.error("[RagFlowChatController] 发送错误响应失败", ex);
            }
        }

        // 保存消息到会话记录
        if (finalSessionId != null && lastAnswer[0] != null && !lastAnswer[0].isEmpty()) {
            try {
                ragFlowService.saveConversationMessage(finalSessionId, message, lastAnswer[0], lastReference[0]);
            } catch (Exception e) {
                log.error("[RagFlowChatController] 保存会话消息失败", e);
            }
        }

        // 发送结束标记
        RagFlowChatRespVO endResp = new RagFlowChatRespVO();
        endResp.setEvent("done");
        if (finalSessionId != null) {
            endResp.setConversationId(finalSessionId);
        }
        try {
            response.getWriter().write("data: " + objectMapper.writeValueAsString(endResp) + "\n\n");
            response.getWriter().flush();
        } catch (Exception e) {
            log.error("[RagFlowChatController] 发送结束标记失败", e);
        }
        log.info("[RagFlowChatController] streamChat 完成!");
        log.info("==========================================");
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式对话（RagFlow）- POST 方式")
    public void streamChatPost(@RequestBody RagFlowChatReqVO request,
                               HttpServletResponse response) throws Exception {

        // 设置 SSE 响应头
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");

        log.info("[RagFlowChatController 流式对话 POST] query={}, chatAssistantId={}, conversationId={}, user={}",
                request.getQuery(), request.getChatAssistantId(), request.getConversationId(), request.getUser());

        // 存储完整回复（注意：RagFlow 返回的每个 chunk.answer 可能是完整累加内容，只保存最后一个即可）
        final String[] lastAnswer = {null};

        // 流式回调
        Consumer<RagFlowChatRespVO> onChunk = chunk -> {
            try {
                String json = objectMapper.writeValueAsString(chunk);
                response.getWriter().write("data: " + json + "\n\n");
                response.getWriter().flush();

                // 只保存最后一个 answer
                if (chunk.getAnswer() != null) {
                    lastAnswer[0] = chunk.getAnswer();
                }
            } catch (Exception e) {
                log.error("发送流式响应失败", e);
            }
        };

        try {
            ragFlowService.streamChat(request, onChunk);
        } catch (Exception e) {
            log.error("RagFlow API 调用失败", e);
            RagFlowChatRespVO errorResp = new RagFlowChatRespVO();
            errorResp.setEvent("error");
            errorResp.setError("AI 服务调用失败: " + e.getMessage());
            errorResp.setStatus(500);
            try {
                response.getWriter().write("data: " + objectMapper.writeValueAsString(errorResp) + "\n\n");
                response.getWriter().flush();
            } catch (Exception ex) {
                log.error("发送错误响应失败", ex);
            }
        }

        // 发送结束标记
        RagFlowChatRespVO endResp = new RagFlowChatRespVO();
        endResp.setEvent("done");
        try {
            response.getWriter().write("data: " + objectMapper.writeValueAsString(endResp) + "\n\n");
            response.getWriter().flush();
        } catch (Exception e) {
            log.error("发送结束标记失败", e);
        }
    }

    @GetMapping("/assistants")
    @Operation(summary = "获取聊天助手列表")
    public CommonResult<List<RagFlowChatRespVO>> getAssistants() {
        log.info("获取 RagFlow 聊天助手列表");
        return success(ragFlowService.getChatAssistants());
    }

    /**
     * 获取用户的会话列表
     */
    @GetMapping("/conversations")
    @Operation(summary = "获取会话列表")
    public CommonResult<List<ConversationVO>> getConversationList(
            @RequestParam(value = "assistant_id", required = false) String assistantId) {
        // 从登录上下文获取用户 ID
        Long loginUserId = SecurityFrameworkUtils.getLoginUserId();
        String userId = loginUserId != null ? loginUserId.toString() : null;
        
        log.info("获取会话列表: loginUserId={}, userId={}, assistantId={}", loginUserId, userId, assistantId);
        
        if (userId == null) {
            log.warn("用户未登���或无法获取用户ID");
            return success(List.of());
        }
        
        List<ConversationDO> conversations = ragFlowService.getConversationList(userId, assistantId);
        log.info("查询到的会话数量: {}", conversations.size());
        for (ConversationDO c : conversations) {
            log.info("  会话: id={}, name={}, dialogId={}, userId={}", c.getId(), c.getName(), c.getDialogId(), c.getUserId());
        }
        
        // 转换为 VO
        List<ConversationVO> result = conversations.stream().map(c -> {
            ConversationVO vo = new ConversationVO();
            vo.setId(c.getId());
            vo.setName(c.getName());
            vo.setAssistantId(c.getDialogId());
            vo.setUserId(c.getUserId());
            vo.setCreateTime(c.getCreateTime());
            vo.setCreateDate(c.getCreateDate() != null ? c.getCreateDate().toString() : null);
            vo.setUpdateTime(c.getUpdateTime());
            vo.setUpdateDate(c.getUpdateDate() != null ? c.getUpdateDate().toString() : null);
            return vo;
        }).toList();
        
        return success(result);
    }

    /**
     * 获取会话详情（包含历史消息）
     */
    @GetMapping("/conversations/{conversationId}")
    @Operation(summary = "获取会话详情")
    public CommonResult<ConversationDetailVO> getConversationDetail(
            @PathVariable("conversationId") String conversationId) {
        log.info("获取会话详情: conversationId={}", conversationId);
        
        ConversationDO conversation = ragFlowService.getConversationDetail(conversationId);
        if (conversation == null) {
            return success(null);
        }
        
        ConversationDetailVO vo = new ConversationDetailVO();
        vo.setId(conversation.getId());
        vo.setName(conversation.getName());
        vo.setAssistantId(conversation.getDialogId());
        vo.setUserId(conversation.getUserId());
        vo.setCreateTime(conversation.getCreateTime());
        vo.setCreateDate(conversation.getCreateDate() != null ? conversation.getCreateDate().toString() : null);
        vo.setUpdateTime(conversation.getUpdateTime());
        vo.setUpdateDate(conversation.getUpdateDate() != null ? conversation.getUpdateDate().toString() : null);
        vo.setReference(conversation.getReference());
        
        // 获取消息历史
        List<Map<String, Object>> messages = ragFlowService.getMessageHistory(conversationId);
        vo.setMessages(messages);
        
        // 构建消息引用 segments
        Map<Integer, List<Map<String, Object>>> messageSegments = 
                ragFlowService.buildMessageSegments(messages, conversation.getReference());
        vo.setMessageSegments(messageSegments);
        
        log.info("[RagFlowChatController] getConversationDetail: conversationId={}, 消息数={}, 有引用的消息数={}",
                conversationId, messages.size(), messageSegments.size());
        
        return success(vo);
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/conversations/{conversationId}")
    @Operation(summary = "删除会话")
    public CommonResult<Boolean> deleteConversation(
            @PathVariable("conversationId") String conversationId) {
        log.info("删除会话: conversationId={}", conversationId);
        boolean result = ragFlowService.deleteConversation(conversationId);
        return success(result);
    }

    /**
     * 测试端点 - 验证流式接口是否可达
     */
    @GetMapping("/test")
    @Operation(summary = "测试端点")
    public String test() {
        log.info("测试端点被调用！");
        return "OK - 测试成功";
    }

    /**
     * 简单的流式测试端点 - 不调用任何外部服务
     */
    @GetMapping(value = "/stream-test", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式测试端点")
    public void streamTest(HttpServletResponse response) throws Exception {
        log.info("stream-test 端点被调用！");

        response.setContentType("text/event-stream");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Cache-Control", "no-cache");

        for (int i = 0; i < 5; i++) {
            response.getWriter().write("data: {\"message\": \"测试消息 " + i + "\"}\n\n");
            response.getWriter().flush();
            Thread.sleep(500);
        }

        response.getWriter().write("data: {\"done\": true}\n\n");
        response.getWriter().flush();

        log.info("stream-test 端点完成！");
    }

    // ==================== 内部类：VO ====================

    /**
     * 会话列表项 VO
     */
    @lombok.Data
    public static class ConversationVO {
        private String id;
        private String name;
        private String assistantId;
        private String userId;
        private Long createTime;
        private String createDate;
        private Long updateTime;
        private String updateDate;
    }

    /**
     * 会话详情 VO
     */
    @lombok.Data
    public static class ConversationDetailVO {
        private String id;
        private String name;
        private String assistantId;
        private String userId;
        private Long createTime;
        private String createDate;
        private Long updateTime;
        private String updateDate;
        private String reference;
        private List<Map<String, Object>> messages;
        /**
         * 知识引用分段列表（按消息聚合）
         * key: 消息索引, value: 该消息引用的 segments 列表
         */
        private Map<Integer, List<Map<String, Object>>> messageSegments;
    }
}