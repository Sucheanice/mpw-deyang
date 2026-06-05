package cn.ccyy.mappingwisdom.module.aiagent.service.ragflow;

import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowChatRespVO;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowChatReqVO;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow.ConversationDO;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * RagFlow AI 服务接口
 *
 * @author 超级管理员
 */
public interface RagFlowService {

    /**
     * 获取聊天助手列表
     */
    List<RagFlowChatRespVO> getChatAssistants();

    /**
     * 发送聊天消息
     */
    RagFlowChatRespVO sendChat(RagFlowChatReqVO request);

    /**
     * 流式发送聊天消息
     *
     * @param request 请求参数
     * @param onChunk 消息片段回调
     */
    void streamChat(RagFlowChatReqVO request, Consumer<RagFlowChatRespVO> onChunk);

    /**
     * 会话信息
     */
    class SessionInfo {
        private String sessionId;
        private String name;

        public SessionInfo() {}

        public SessionInfo(String sessionId, String name) {
            this.sessionId = sessionId;
            this.name = name;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    /**
     * 创建会话
     *
     * @param chatAssistantId 聊天助手ID
     * @param userId 用户ID
     * @param chatName 会话名称
     * @return 会话信息
     */
    SessionInfo createSession(String chatAssistantId, String userId, String chatName);

    // ==================== 会话管理方法 ====================

    /**
     * 获取用户的会话列表
     * @param userId 用户ID
     * @param dialogId 助手ID（可选）
     * @return 会话列表
     */
    List<ConversationDO> getConversationList(String userId, String dialogId);

    /**
     * 获取会话详情（包含历史消息）
     * @param conversationId 会话ID
     * @return 会话详情
     */
    ConversationDO getConversationDetail(String conversationId);

    /**
     * 保存会话消息到数据库
     * @param conversationId 会话ID
     * @param userMessage 用户消息
     * @param assistantAnswer AI 回复
     * @param reference 引用信息
     */
    void saveConversationMessage(String conversationId, String userMessage, String assistantAnswer, String reference);

    /**
     * 创建新会话并保存到数据库
     * @param sessionId 会话ID（来自 RagFlow API）
     * @param dialogId 助手ID
     * @param userId 用户ID
     * @param firstMessage 第一条消息
     * @return 创建的会话对象
     */
    ConversationDO createAndSaveConversation(String sessionId, String dialogId,
                                            String userId, String firstMessage);

    /**
     * 删除会话
     * @param conversationId 会话ID
     * @return 是否删除成功
     */
    boolean deleteConversation(String conversationId);

    /**
     * 获取消息历史
     * @param conversationId 会话ID
     * @return 消息列表
     */
    List<Map<String, Object>> getMessageHistory(String conversationId);

    /**
     * 根据消息内容中的引用标记（##数字$$）解析 reference，构建 segments
     * @param messages 消息列表
     * @param referenceJson reference JSON 字符串
     * @return 消息索引 -> segments 列表的映射
     */
    Map<Integer, List<Map<String, Object>>> buildMessageSegments(
            List<Map<String, Object>> messages, String referenceJson);

    /**
     * 通过会话ID获取用户ID
     * @param conversationId 会话ID
     * @return 用户ID，如果不存在则返回 null
     */
    String getUserIdBySessionId(String conversationId);

}