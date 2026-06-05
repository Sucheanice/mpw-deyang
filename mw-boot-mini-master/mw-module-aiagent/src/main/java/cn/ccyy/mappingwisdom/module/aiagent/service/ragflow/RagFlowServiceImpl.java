package cn.ccyy.mappingwisdom.module.aiagent.service.ragflow;

import cn.ccyy.mappingwisdom.module.aiagent.config.RagFlowProperties;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowChatReqVO;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowChatRespVO;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow.ConversationDO;
import cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.ragflow.DialogExtensionMapper;
import cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.ragflow.ConversationMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.function.Consumer;

/**
 * RagFlow AI 服务实现
 *
 * @author 超级管理员
 */
@Service
@Slf4j
public class RagFlowServiceImpl implements RagFlowService {

    private final RagFlowProperties properties;
    private final DialogExtensionMapper dialogExtensionMapper;
    private final ConversationMapper conversationMapper;
    private final ObjectMapper objectMapper;
    private final WebClient webClient;

    // Dialog 类型常量
    private static final int DIALOG_TYPE_CHAT = 1;

    public RagFlowServiceImpl(RagFlowProperties properties, DialogExtensionMapper dialogExtensionMapper,
                              ConversationMapper conversationMapper) {
        this.properties = properties;
        this.dialogExtensionMapper = dialogExtensionMapper;
        this.conversationMapper = conversationMapper;
        this.objectMapper = new ObjectMapper();
        this.webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * 获取 SSE 流的解码器配置
     */
    private Flux<String> parseSseStream(Flux<DataBuffer> bodyFlux) {
        return bodyFlux
                .map(buffer -> {
                    byte[] bytes = new byte[buffer.readableByteCount()];
                    buffer.read(bytes);
                    DataBufferUtils.release(buffer);
                    return new String(bytes, StandardCharsets.UTF_8);
                })
                .windowUntil(string -> string.endsWith("\n\n"))
                .flatMap(window -> window.reduce((s1, s2) -> s1 + s2));
    }

    /**
     * 获取 API URL
     */
    private String getApiUrl() {
        String apiUrl = properties.getApiUrl();
        if (apiUrl == null || apiUrl.isEmpty()) {
            apiUrl = "http://10.62.11.15:8080/api/v1";
        }
        return apiUrl;
    }

    /**
     * 获取 API Key
     */
    private String getApiKey() {
        String apiKey = properties.getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = "ragflow-NkOTU4NzhlMWE2YjExZjBiZDc0Y2FkYT";
        }
        return apiKey;
    }

    /**
     * 构建授权请求头
     */
    private HttpHeaders buildAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + getApiKey());
        return headers;
    }

    @Override
    public List<RagFlowChatRespVO> getChatAssistants() {
        try {
            String apiUrl = getApiUrl();
            String url = apiUrl + "/chats?page=1&page_size=100&desc=true";
            log.info("请求 RagFlow API: {}, 配置的apiUrl={}", url, properties.getApiUrl());

            HttpHeaders headers = buildAuthHeaders();

            Map<String, Object> response = webClient.get()
                    .uri(url)
                    .headers(h -> h.addAll(headers))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) {
                log.error("获取 RagFlow 聊天助手列表返回空响应");
                return Collections.emptyList();
            }

            Integer code = (Integer) response.get("code");
            if (code != null && code != 0) {
                String msg = (String) response.get("message");
                log.error("获取 RagFlow 聊天助手列表失败: code={}, message={}", code, msg);
                return Collections.emptyList();
            }

            List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");

            // 从数据库获取 dialog_type = 1 的 dialog_id 列表
            List<String> chatDialogIds = dialogExtensionMapper.selectDialogIdsByType(DIALOG_TYPE_CHAT);
            Set<String> chatDialogIdSet = new HashSet<>(chatDialogIds);
            log.info("数据库中 dialog_type={} 的助手数量: {}", DIALOG_TYPE_CHAT, chatDialogIdSet.size());

            List<RagFlowChatRespVO> assistants = new ArrayList<>();
            if (data != null) {
                for (Map<String, Object> chatData : data) {
                    String dialogId = (String) chatData.get("id");
                    // 只添加 dialog_type = 1 的助手
                    if (chatDialogIdSet.contains(dialogId)) {
                        RagFlowChatRespVO assistant = new RagFlowChatRespVO();
                        assistant.setId(dialogId);
                        assistant.setName((String) chatData.get("name"));
                        assistant.setIcon((String) chatData.get("avatar"));
                        assistant.setDescription((String) chatData.get("description"));
                        assistants.add(assistant);
                    }
                }
            }
            log.info("过滤后（dialog_type={}）的助手数量: {}", DIALOG_TYPE_CHAT, assistants.size());
            return assistants;
        } catch (Exception e) {
            log.error("获取 RagFlow 聊天助手列表失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public RagFlowChatRespVO sendChat(RagFlowChatReqVO request) {
        // TODO: 实现 RagFlow 聊天消息发送
        throw new UnsupportedOperationException("RagFlow 聊天功能待实现");
    }

    /**
     * 创建会话
     * API: POST /chats/{chat_id}/sessions
     */
    @Override
    public SessionInfo createSession(String chatAssistantId, String userId, String chatName) {
        try {
            String apiUrl = getApiUrl();
            String url = apiUrl + "/chats/" + chatAssistantId + "/sessions";

            log.info("[RagFlow] 创建会话: chatAssistantId={}, userId={}, chatName={}", chatAssistantId, userId, chatName);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("user_id", userId);
            requestBody.put("name", chatName != null ? chatName : "新会话");

            Map<String, Object> response = webClient.post()
                    .uri(url)
                    .headers(h -> h.addAll(buildAuthHeaders()))
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null) {
                throw new RuntimeException("创建会话返回数据为空");
            }

            Integer code = (Integer) response.get("code");
            if (code != null && code != 0) {
                String msg = (String) response.get("message");
                log.error("创建会话失败: code={}, message={}", code, msg);
                throw new RuntimeException("创建会话失败: " + msg);
            }

            Map<String, Object> data = (Map<String, Object>) response.get("data");
            if (data != null) {
                String sessionId = (String) data.get("id");
                String name = (String) data.get("name");
                log.info("[RagFlow] 创建会话成功: sessionId={}, name={}", sessionId, name);
                return new SessionInfo(sessionId, name);
            }

            throw new RuntimeException("创建会话返回数据为空");
        } catch (Exception e) {
            log.error("[RagFlow] 创建会话失败", e);
            throw new RuntimeException("创建会话失败: " + e.getMessage(), e);
        }
    }

    /**
     * 流式发送聊天消息
     * API: POST /chats/{chat_id}/completions
     * 使用阻塞方式等待 RagFlow API 响应，然后逐行发送
     */
    @Override
    public void streamChat(RagFlowChatReqVO request, Consumer<RagFlowChatRespVO> onChunk) {
        try {
            String chatAssistantId = request.getChatAssistantId();
            if (chatAssistantId == null || chatAssistantId.isEmpty()) {
                throw new IllegalArgumentException("chatAssistantId 不能为空");
            }

            String apiUrl = getApiUrl();
            String url = apiUrl + "/chats/" + chatAssistantId + "/completions";

            log.info("[RagFlow] 流式对话: url={}, query={}, sessionId={}, user={}",
                    url, request.getQuery(), request.getConversationId(), request.getUser());

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("question", request.getQuery());
            requestBody.put("stream", true);
            if (request.getConversationId() != null) {
                requestBody.put("session_id", request.getConversationId());
            }
            requestBody.put("user_id", request.getUser());

            // 使用 block() 获取完整响应（先测试 RagFlow API 是否正常）
            log.info("[RagFlow] 发送请求到 RagFlow...");

            try {
                // 尝试获取 SSE 流
                StringBuilder fullResponse = new StringBuilder();

                Flux<String> flux = webClient.post()
                        .uri(url)
                        .headers(h -> h.addAll(buildAuthHeaders()))
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToFlux(String.class);

                // 使用 CountDownLatch 等待流完成
                java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);

                flux.subscribe(
                        line -> {
                            log.info("[RagFlow] 收到数据: {}", line);
                            fullResponse.append(line).append("\n");
                            parseStreamLine(line, onChunk);
                        },
                        error -> {
                            log.error("[RagFlow] 流错误: {}", error.getMessage());
                            RagFlowChatRespVO errorResp = new RagFlowChatRespVO();
                            errorResp.setEvent("error");
                            errorResp.setError(error.getMessage());
                            onChunk.accept(errorResp);
                            latch.countDown();
                        },
                        () -> {
                            log.info("[RagFlow] 流结束");
                            latch.countDown();
                        }
                );

                // 等待流完成，最多等待 60 秒
                latch.await(60, java.util.concurrent.TimeUnit.SECONDS);
                log.info("[RagFlow] 完整响应: {}", fullResponse);

            } catch (Exception e) {
                log.error("[RagFlow] 调用失败: {}", e.getMessage(), e);
                throw new RuntimeException("RagFlow API 调用失败: " + e.getMessage(), e);
            }

        } catch (Exception e) {
            log.error("[RagFlow] 流式对话失败", e);
            RagFlowChatRespVO errorResp = new RagFlowChatRespVO();
            errorResp.setEvent("error");
            errorResp.setError("AI 服务调用失败: " + e.getMessage());
            onChunk.accept(errorResp);
        }
    }

    /**
     * 解析流式响应行
     */
    private void parseStreamLine(String line, Consumer<RagFlowChatRespVO> onChunk) {
        if (line == null || line.isEmpty()) {
            return;
        }

        // 处理 SSE 格式：data: xxx
        String jsonData = line;
        if (line.startsWith("data: ")) {
            jsonData = line.substring(6);
        } else if (line.startsWith("data:")) {
            jsonData = line.substring(5);
        }

        if (jsonData.trim().isEmpty()) {
            return;
        }

        try {
            Map<String, Object> data = objectMapper.readValue(jsonData, Map.class);

            // 检查错误
            if (data.containsKey("code") && (Integer) data.get("code") != 0) {
                String msg = (String) data.getOrDefault("message", "未知错误");
                RagFlowChatRespVO errorResp = new RagFlowChatRespVO();
                errorResp.setEvent("error");
                errorResp.setError(msg);
                onChunk.accept(errorResp);
                return;
            }

            // 提取答案
            if (data.containsKey("data")) {
                Object dataObjRaw = data.get("data");
                
                // 处理 RagFlow 返回格式：data 是对象（包含 answer, reference）
                if (dataObjRaw instanceof Map) {
                    Map<String, Object> dataObj = (Map<String, Object>) dataObjRaw;
                    
                    // 提取引用数据（RagFlow 在最后一个数据块中返回完整的 reference）
                    if (dataObj.containsKey("reference")) {
                        Object reference = dataObj.get("reference");
                        log.info("[RagFlow] 收到 reference: {}", reference);
                        if (reference instanceof Map) {
                            Map<String, Object> refMap = (Map<String, Object>) reference;
                            if (refMap.containsKey("chunks")) {
                                Object chunks = refMap.get("chunks");
                                if (chunks instanceof java.util.List && ((java.util.List) chunks).size() > 0) {
                                    // 有 chunks 数据，发送引用结束事件
                                    RagFlowChatRespVO endChunk = new RagFlowChatRespVO();
                                    endChunk.setEvent("message_end");
                                    
                                    Map<String, Object> metadata = new java.util.HashMap<>();
                                    metadata.put("retriever_resources", chunks);
                                    endChunk.setMetadata(metadata);
                                    log.info("[RagFlow] 发送引用数据: {} 条", ((java.util.List) chunks).size());
                                    
                                    // 同时提取 conversation_id
                                    if (dataObj.containsKey("conversation_id")) {
                                        endChunk.setConversationId((String) dataObj.get("conversation_id"));
                                    }
                                    
                                    onChunk.accept(endChunk);
                                }
                            }
                        }
                    }
                    
                    // 提取 answer
                    if (dataObj.containsKey("answer")) {
                        String answer = (String) dataObj.get("answer");
                        if (answer != null && !answer.isEmpty()) {
                            // 清理 LaTeX 表达式
                            String cleanedAnswer = cn.ccyy.mappingwisdom.module.aiagent.util.LaTeXCleaner.clean(answer);
                            RagFlowChatRespVO chunk = new RagFlowChatRespVO();
                            chunk.setEvent("message");
                            chunk.setAnswer(cleanedAnswer);
                            if (dataObj.containsKey("conversation_id")) {
                                chunk.setConversationId((String) dataObj.get("conversation_id"));
                            }
                            onChunk.accept(chunk);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("[RagFlow] 解析流式响应行失败: {}, error: {}", jsonData, e.getMessage());
        }
    }

    // ==================== 会话管理方法 ====================

    /**
     * 获取用户的会话列表
     * @param userId 用户ID
     * @param dialogId 助手ID（可选）
     * @return 会话列表
     */
    public List<ConversationDO> getConversationList(String userId, String dialogId) {
        try {
            log.info("[RagFlow] getConversationList: userId={}, dialogId={}", userId, dialogId);
            List<ConversationDO> result;
            if (dialogId != null && !dialogId.isEmpty()) {
                result = conversationMapper.selectByUserIdAndDialogId(userId, dialogId);
            } else {
                result = conversationMapper.selectByUserId(userId);
            }
            log.info("[RagFlow] 查询到 {} 条会话记录", result.size());
            return result;
        } catch (Exception e) {
            log.error("[RagFlow] 获取会话列表失败: userId={}, dialogId={}", userId, dialogId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取会话详情（包含历史消息）
     * @param conversationId 会话ID
     * @return 会话详情
     */
    public ConversationDO getConversationDetail(String conversationId) {
        try {
            return conversationMapper.selectById(conversationId);
        } catch (Exception e) {
            log.error("[RagFlow] 获取会话详情失败: conversationId={}", conversationId, e);
            return null;
        }
    }

    /**
     * 保存会话消息到数据库
     * @param conversationId 会话ID
     * @param userMessage 用户消息
     * @param assistantAnswer AI 回复
     * @param reference 引用信息
     */
    public void saveConversationMessage(String conversationId, String userMessage, String assistantAnswer, String reference) {
        try {
            ConversationDO conversation = conversationMapper.selectById(conversationId);
            if (conversation == null) {
                log.warn("[RagFlow] 保存消息失败，会话不存在: conversationId={}", conversationId);
                return;
            }

            // 解析现有消息
            List<Map<String, Object>> messages = new ArrayList<>();
            if (conversation.getMessage() != null && !conversation.getMessage().isEmpty()) {
                try {
                    messages = objectMapper.readValue(conversation.getMessage(), new TypeReference<List<Map<String, Object>>>() {});
                } catch (Exception e) {
                    log.warn("[RagFlow] 解析现有消息失败，使用空列表: {}", e.getMessage());
                }
            }

            long now = Instant.now().getEpochSecond();

            // 先清理 AI 回复（用于去重比较和保存）
            String cleanedAnswer = cleanAssistantAnswer(assistantAnswer);

            // 调试日志：输出清理前后的内容
            log.info("[RagFlow] ========== 消息保存调试 ==========");
            log.info("[RagFlow] conversationId={}", conversationId);
            log.info("[RagFlow] userMessage={}", userMessage);
            log.info("[RagFlow] 原始 assistantAnswer 长度={}", assistantAnswer.length());
            log.info("[RagFlow] 清理后 cleanedAnswer 长度={}", cleanedAnswer.length());
            log.info("[RagFlow] ====================================");

            // 检查是否需要添加消息（去重）
            // 注意：必须使用清理后的版本来比较，否则会因为清理前后内容不同而重复保存
            boolean shouldAdd = true;
            if (!messages.isEmpty()) {
                Map<String, Object> lastMsg = messages.get(messages.size() - 1);
                String lastRole = (String) lastMsg.get("role");
                String lastContent = (String) lastMsg.get("content");

                // 如果最后一条是相同的 user 消息，检查前一条是否是相同的 assistant 消息
                if ("user".equals(lastRole) && userMessage.equals(lastContent)) {
                    if (messages.size() >= 2) {
                        Map<String, Object> secondLastMsg = messages.get(messages.size() - 2);
                        String secondLastRole = (String) secondLastMsg.get("role");
                        String secondLastContent = (String) secondLastMsg.get("content");

                        // 使用清理后的版本来比较
                        if ("assistant".equals(secondLastRole) && cleanedAnswer.equals(secondLastContent)) {
                            shouldAdd = false;
                            log.info("[RagFlow] 跳过重复消息保存: conversationId={}", conversationId);
                        }
                    }
                }
            }

            if (!shouldAdd) {
                return;
            }

            // 添加用户消息
            Map<String, Object> userMsg = new LinkedHashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            userMsg.put("created_at", now);
            messages.add(userMsg);

            // 添加 AI 回复
            Map<String, Object> assistantMsg = new LinkedHashMap<>();
            assistantMsg.put("role", "assistant");
            assistantMsg.put("content", cleanedAnswer);
            assistantMsg.put("created_at", now);
            messages.add(assistantMsg);

            // 更新会话
            conversation.setMessage(objectMapper.writeValueAsString(messages));
            conversation.setReference(reference);
            conversation.setUpdateTime(now);
            conversation.setUpdateDate(LocalDateTime.now());
            conversationMapper.updateById(conversation);

            log.info("[RagFlow] 保存消息成功: conversationId={}, userMessage={}, answerLength={}",
                    conversationId, userMessage.length(), cleanedAnswer.length());
        } catch (Exception e) {
            log.error("[RagFlow] 保存会话消息失败: conversationId={}", conversationId, e);
        }
    }

    /**
     * 清理 AI 回复中的重复内容和引用标记
     * @param answer 原始 AI 回复
     * @return 清理后的回复
     */
    private String cleanAssistantAnswer(String answer) {
        if (answer == null || answer.isEmpty()) {
            return answer;
        }

        String result = answer;

        // 1. 移除引用标记 ##数字$$
        result = result.replaceAll("##\\d+\\$\\$", "");

        // 2. 清理重复的<think>...</think>块和内容
        if (result.contains("<think>")) {
            // 数据格式：<think>\n\n</think>\n\n答案片段\n\n\n\n.repeat
            // 策略：提取最后一个完整的答案片段（在最后一个<think>之前的内容）

            // 找到最后一个</think>的位置
            int lastThinkClose = result.lastIndexOf("</think>");
            if (lastThinkClose != -1) {
                // 找到最后一个</think>之前的最后一个\n\n\n\n
                String beforeLastThink = result.substring(0, lastThinkClose);
                int lastSeparator = beforeLastThink.lastIndexOf("\n\n\n\n");

                String finalContent;
                if (lastSeparator != -1) {
                    // 取最后一个分隔符之后的内容（即最后一个完整答案片段）
                    finalContent = beforeLastThink.substring(lastSeparator + 4);
                } else {
                    // 没有分隔符，从最后一个</think>之后提取
                    finalContent = result.substring(lastThinkClose + 8);
                }

                result = finalContent.trim();
            } else {
                // 没有找到</think>标签，移除所有<think>块
                result = result.replaceAll("<think>[\\s\\S]*?</think>", "");
            }
        }

        // 3. 清理多余空行（超过2个连续换行的）
        result = result.replaceAll("\n{3,}", "\n\n");

        return result.trim();
    }

    /**
     * 用于流式传输过程中的实时清理
     *
     * @param answer 原始答案片段
     * @return 清理后的答案
     */
    private String cleanAnswerContent(String answer) {
        if (answer == null || answer.isEmpty()) {
            return answer;
        }

        // 1. 移除流中可能出现的开始标签（只移除开头的）
        if (answer.startsWith("<think>")) {
            int closeIndex = answer.indexOf("</think>");
            if (closeIndex != -1) {
                // 如果开始和结束标签在同一个片段中，整个片段可能都是思考过程
                String content = answer.substring(closeIndex + 8);
                if (content.trim().isEmpty()) {
                    return ""; // 整个片段都是思考过程
                }
                return content;
            } else {
                // 只有开始标签，说明这是思考过程片段，丢弃
                return "";
            }
        }

        // 2. 移除片段中的结束标签
        answer = answer.replace("</think>", "");

        // 3. 移除片段中的开始标签（中间可能出现的）
        answer = answer.replace("<think>", "");

        // 4. 清理多余空白
        answer = answer.replaceAll("\\s+", " ");

        return answer;
    }

    /**
     * 创建新会话并保存到数据库
     * @param sessionId 会话ID（来自 RagFlow API）
     * @param dialogId 助手ID
     * @param userId 用户ID
     * @param firstMessage 第一条消息
     * @return 创建的会话对象
     */
    public ConversationDO createAndSaveConversation(String sessionId, String dialogId,
                                                     String userId, String firstMessage) {
        try {
            long now = Instant.now().getEpochSecond();
            LocalDateTime nowDate = LocalDateTime.now();

            log.info("[RagFlow] createAndSaveConversation: sessionId={}, dialogId={}, userId={}, firstMessage={}",
                    sessionId, dialogId, userId, firstMessage);

            // 先检查会话是否已存在
            ConversationDO existing = conversationMapper.selectById(sessionId);
            if (existing != null) {
                log.info("[RagFlow] 会话已存在，更新: sessionId={}", sessionId);
                // 更新现有会话的 userId（以防之前是 anonymous）
                existing.setUserId(userId);
                existing.setUpdateTime(now);
                existing.setUpdateDate(nowDate);
                // 更新第一条消息
                List<Map<String, Object>> messages = new ArrayList<>();
                Map<String, Object> userMsg = new LinkedHashMap<>();
                userMsg.put("role", "user");
                userMsg.put("content", firstMessage);
                userMsg.put("created_at", now);
                messages.add(userMsg);
                existing.setMessage(objectMapper.writeValueAsString(messages));
                conversationMapper.updateById(existing);
                return existing;
            }

            // 构建会话名称（取第一条消息的前20个字符）
            String chatName = firstMessage;
            if (chatName.length() > 20) {
                chatName = chatName.substring(0, 20) + "...";
            }

            // 构建初始消息
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> userMsg = new LinkedHashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", firstMessage);
            userMsg.put("created_at", now);
            messages.add(userMsg);

            // 创建会话对象
            ConversationDO conversation = new ConversationDO();
            conversation.setId(sessionId);
            conversation.setDialogId(dialogId);
            conversation.setName(chatName);
            conversation.setUserId(userId);
            conversation.setCreateTime(now);
            conversation.setCreateDate(nowDate);
            conversation.setUpdateTime(now);
            conversation.setUpdateDate(nowDate);
            conversation.setMessage(objectMapper.writeValueAsString(messages));

            conversationMapper.insert(conversation);

            log.info("[RagFlow] 创建并保存会话成功: sessionId={}, dialogId={}, name={}, userId={}", sessionId, dialogId, chatName, userId);
            return conversation;
        } catch (Exception e) {
            log.error("[RagFlow] 创建会话失败: sessionId={}, dialogId={}", sessionId, dialogId, e);
            return null;
        }
    }

    /**
     * 删除会话
     * @param conversationId 会话ID
     * @return 是否删除成功
     */
    public boolean deleteConversation(String conversationId) {
        try {
            return conversationMapper.deleteById(conversationId) > 0;
        } catch (Exception e) {
            log.error("[RagFlow] 删除会话失败: conversationId={}", conversationId, e);
            return false;
        }
    }

    /**
     * 获取消息历史（用于前端展示）
     * @param conversationId 会话ID
     * @return 消息列表，格式为 [{role: 'user'|'assistant', content: 'xxx'}, ...]
     */
    @Override
    public List<Map<String, Object>> getMessageHistory(String conversationId) {
        try {
            ConversationDO conversation = conversationMapper.selectById(conversationId);
            if (conversation == null || conversation.getMessage() == null) {
                return Collections.emptyList();
            }

            List<Map<String, Object>> messages = objectMapper.readValue(
                conversation.getMessage(), new TypeReference<List<Map<String, Object>>>() {});

            // 过滤重复消息：用 created_at 整数版本替换浮点数版本
            messages = filterDuplicateMessages(messages);

            // 记录日志
            log.info("[RagFlow] getMessageHistory: conversationId={}, 返回 {} 条消息",
                    conversationId, messages.size());

            return messages;
        } catch (Exception e) {
            log.error("[RagFlow] 获取消息历史失败: conversationId={}", conversationId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 过滤消息：只返回有效对话（以浮点数 created_at 为入口，取其整数部分的 created_at）
     * 
     * 过滤策略：
     * 1. 扫描所有 created_at 为浮点数的消息，取其整数部分加入 validIntegers 集合
     * 2. 返回所有 created_at 整数值在 validIntegers 集合中的消息
     * 
     * 例如：
     * - created_at = 1773911726.6635835（浮点数）→ 整数部分 1773911726 → 加入集合
     * - created_at = 1773911726（整数）→ 检查是否在集合中 → 是则返回
     * - created_at = 1773911986.432884（浮点数）→ 整数部分 1773911986 → 加入集合
     * - created_at = 1773911986（整数）→ 检查是否在集合中 → 是则返回
     *
     * @param messages 原始消息列表
     * @return 过滤后的消息列表
     */
    private List<Map<String, Object>> filterDuplicateMessages(List<Map<String, Object>> messages) {
        if (messages == null || messages.isEmpty()) {
            return messages;
        }

        // 第一步：扫描所有浮点数 created_at，取其整数部分加入集合
        Set<Long> validIntegers = new HashSet<>();
        for (Map<String, Object> msg : messages) {
            Object createdAtObj = msg.get("created_at");
            if (createdAtObj instanceof Number) {
                double doubleVal = ((Number) createdAtObj).doubleValue();
                // 判断是否为浮点数（有小数部分）
                if (doubleVal != (long) doubleVal) {
                    long integerPart = (long) doubleVal;
                    validIntegers.add(integerPart);
                    log.debug("[RagFlow] 发现浮点数 created_at={}, 整数部分={}", doubleVal, integerPart);
                }
            }
        }

        log.info("[RagFlow] filterDuplicateMessages: 原始 {} 条, 有效 created_at 整数集合={}", 
                messages.size(), validIntegers);

        // 第二步：只返回 created_at 为整数且整数值在 validIntegers 集合中的消息
        // 注意：浮点数的消息直接过滤掉（它们是思考过程，不需要）
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> msg : messages) {
            Object createdAtObj = msg.get("created_at");
            if (createdAtObj instanceof Number) {
                double doubleVal = ((Number) createdAtObj).doubleValue();
                // 必须是整数（小数部分为0）且在 validIntegers 集合中
                if (doubleVal == (long) doubleVal && validIntegers.contains((long) doubleVal)) {
                    result.add(msg);
                }
            }
        }

        log.info("[RagFlow] filterDuplicateMessages: 过滤后 {} 条", result.size());

        // 打印过滤后的消息内容
        for (int i = 0; i < result.size(); i++) {
            Map<String, Object> msg = result.get(i);
            log.info("[RagFlow] 过滤后消息[{}]: role={}, created_at={}, content={}", 
                    i, msg.get("role"), msg.get("created_at"), msg.get("content"));
        }

        return result;
    }

    /**
     * 通过会话ID获取用户ID
     * @param conversationId 会话ID
     * @return 用户ID，如果不存在则返回 null
     */
    @Override
    public String getUserIdBySessionId(String conversationId) {
        try {
            ConversationDO conversation = conversationMapper.selectById(conversationId);
            if (conversation != null && conversation.getUserId() != null) {
                return conversation.getUserId();
            }
        } catch (Exception e) {
            log.error("[RagFlow] 通过会话ID获取用户ID失败: conversationId={}", conversationId, e);
        }
        return null;
    }

    /**
     * 根据消息内容中的引用标记（##数字$$）解析 reference，构建 segments
     * 
     * 逻辑：
     * 1. 解析 reference JSON，获取 chunks 数组
     * 2. 遍历消息列表，对于每条 assistant 消息，提取其 content 中的 ##数字$$ 标记
     * 3. 根据数字索引，从 chunks 数组中获取对应的 chunk 信息
     * 4. 构建 segment：{ id, documentId, documentName, content }
     *
     * @param messages 消息列表
     * @param referenceJson reference JSON 字符串
     * @return 消息索引 -> segments 列表的映射
     */
    @Override
    public Map<Integer, List<Map<String, Object>>> buildMessageSegments(
            List<Map<String, Object>> messages, String referenceJson) {
        Map<Integer, List<Map<String, Object>>> result = new HashMap<>();
        
        if (messages == null || messages.isEmpty() || referenceJson == null || referenceJson.isEmpty()) {
            return result;
        }
        
        try {
            // 解析 reference JSON（可能是三种格式）
            // 格式1: [{ chunks: [...] }] - 旧格式
            // 格式2: [{ id, document_id, document_name, content, ... }] - 数组格式
            // 格式3: { total: N, chunks: [...] } - 对象格式（retriever_resources 原始格式）
            
            List<Map<String, Object>> chunks;
            
            // 先尝试按对象格式解析（包含 total 和 chunks 字段）
            try {
                Map<String, Object> refObj = objectMapper.readValue(
                        referenceJson, new TypeReference<Map<String, Object>>() {});
                
                if (refObj != null && refObj.containsKey("chunks")) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> chunksList = (List<Map<String, Object>>) refObj.get("chunks");
                    chunks = chunksList;
                    log.info("[RagFlow] 使用对象格式解析，找到 {} 个 chunks", chunks != null ? chunks.size() : 0);
                } else {
                    chunks = null;
                }
            } catch (Exception e1) {
                // 对象格式解析失败，尝试按数组格式解析
                try {
                    List<Map<String, Object>> referenceList = objectMapper.readValue(
                            referenceJson, new TypeReference<List<Map<String, Object>>>() {});
                    
                    if (referenceList == null || referenceList.isEmpty()) {
                        return result;
                    }
                    
                    Map<String, Object> firstRef = referenceList.get(0);
                    if (firstRef != null && firstRef.containsKey("chunks")) {
                        // 旧格式 [{ chunks: [...] }]
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> rawChunks = (List<Map<String, Object>>) firstRef.get("chunks");
                        chunks = rawChunks;
                    } else {
                        // 数组格式
                        chunks = referenceList;
                    }
                    log.info("[RagFlow] 使用数组格式解析，找到 {} 个 chunks", chunks != null ? chunks.size() : 0);
                } catch (Exception e2) {
                    log.warn("[RagFlow] referenceJson 解析失败，两种格式都不匹配: {}", e2.getMessage());
                    return result;
                }
            }
            
            log.info("[RagFlow] buildMessageSegments: 共有 {} 条消息, referenceJson 长度={}",
                    messages.size(), referenceJson != null ? referenceJson.length() : 0);
            
            if (chunks == null || chunks.isEmpty()) {
                log.debug("[RagFlow] reference chunks 为空");
                return result;
            }
            
            log.info("[RagFlow] 解析到 {} 个 chunks", chunks.size());
            
            // 遍历消息，构建引用映射
            // 同时兼容 ##数字$$ 与 $$数字$$ 两种格式
            Pattern pattern = Pattern.compile("(?:##|\\$\\$)(\\d+)\\$\\$");
            for (int i = 0; i < messages.size(); i++) {
                Map<String, Object> msg = messages.get(i);
                String role = String.valueOf(msg.get("role"));
                
                // 只处理 assistant 消息
                if (!"assistant".equals(role)) {
                    continue;
                }
                
                String content = String.valueOf(msg.get("content"));
                if (content == null || content.isEmpty() || "null".equals(content)) {
                    continue;
                }
                
                // DEBUG：打印前150字符，看看有没有引用标记
                log.info("[RagFlow] buildMessageSegments 消息[{}] content 前150: {}", i, 
                        content.length() > 150 ? content.substring(0, 150) : content);
                
                // 提取所有引用标记（##数字$$ 或 $$数字$$）
                Set<Integer> refIndices = new HashSet<>();
                Matcher matcher = pattern.matcher(content);
                while (matcher.find()) {
                    try {
                        refIndices.add(Integer.parseInt(matcher.group(1)));
                    } catch (NumberFormatException e) {
                        log.warn("[RagFlow] 无效的引用索引: {}", matcher.group(1));
                    }
                }
                
                if (!refIndices.isEmpty()) {
                    List<Map<String, Object>> segments = new ArrayList<>();
                    for (Integer idx : refIndices) {
                        if (idx >= 0 && idx < chunks.size()) {
                            Map<String, Object> chunk = chunks.get(idx);
                            Map<String, Object> segment = new HashMap<>();
                            segment.put("id", idx);
                            segment.put("documentId", chunk.get("document_id"));
                            segment.put("documentName", chunk.get("document_name"));
                            segment.put("content", chunk.get("content"));
                            segments.add(segment);
                            
                            log.debug("[RagFlow] 消息[{}] 引用 chunk[{}]: {} - {}",
                                    i, idx, chunk.get("document_name"), 
                                    truncate((String) chunk.get("content"), 50));
                        } else {
                            log.warn("[RagFlow] 引用索引超出范围: {} (共 {} 个 chunks)", idx, chunks.size());
                        }
                    }
                    
                    if (!segments.isEmpty()) {
                        result.put(i, segments);
                        log.info("[RagFlow] 消息[{}] 包含 {} 个引用", i, segments.size());
                    }
                }
            }
            
        } catch (Exception e) {
            log.error("[RagFlow] 解析 reference JSON 失败", e);
        }
        
        return result;
    }
    
    /**
     * 截断字符串
     */
    private String truncate(String str, int maxLen) {
        if (str == null) return "";
        if (str.length() <= maxLen) return str;
        return str.substring(0, maxLen) + "...";
    }

}
