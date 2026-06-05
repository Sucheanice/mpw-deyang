import request from '@/config/axios'
import { getAccessToken } from '@/utils/auth'

/** RagFlow 助手信息 */
export interface RagFlowAssistant {
  id: string
  name: string
  mode?: string
  icon?: string
  description?: string
}

/** RagFlow 对话消息 */
export interface RagFlowMessage {
  id?: number
  role: 'user' | 'assistant' | 'system'
  content: string
  createdAt?: string
}

/** RagFlow 会话 */
export interface RagFlowConversation {
  id: string
  name: string
  assistantId?: string
  userId?: string
  createTime?: number
  createDate?: string
  updateTime?: number
  updateDate?: string
}

/** RagFlow 会话详情（包含消息历史） */
export interface RagFlowConversationDetail extends RagFlowConversation {
  reference?: string
  messages?: Array<{
    role: string
    content: string
    created_at?: number
  }>
  /**
   * 知识引用分段列表（按消息索引聚合）
   * key: 消息索引, value: 该消息引用的 segments 列表
   */
  messageSegments?: Record<string, Array<{
    id: number
    documentId: string
    documentName: string
    content: string
  }>>
}

/** RagFlow 流式响应 */
export interface RagFlowStreamResponse {
  event: string
  message_id?: string
  session_id?: string
  conversation_id?: string
  answer?: string
  created_at?: number
  task_id?: string
  error?: string
  code?: string
  status?: number
  done?: boolean
  metadata?: any
}

// RagFlow API
export const RagFlowApi = {
  /**
   * 获取助手列表
   */
  getAssistants: async () => {
    return await request.get({ url: '/aiagent/ragflow/chat/assistants' })
  },

  /**
   * 获取用户的会话列表（后端从登录上下文获取用户 ID）
   * @param assistantId 助手ID（可选，按助手筛选）
   */
  getConversationList: async (assistantId?: string) => {
    const params: Record<string, string> = {}
    if (assistantId) params['assistant_id'] = assistantId
    return await request.get({ url: '/aiagent/ragflow/chat/conversations', params })
  },

  /**
   * 获取会话详情（包含历史消息）
   * @param conversationId 会话ID
   */
  getConversationDetail: async (conversationId: string) => {
    return await request.get({ url: `/aiagent/ragflow/chat/conversations/${conversationId}` })
  },

  /**
   * 删除会话
   * @param conversationId 会话ID
   */
  deleteConversation: async (conversationId: string) => {
    return await request.delete({ url: `/aiagent/ragflow/chat/conversations/${conversationId}` })
  },

  /**
   * 流式对话（GET 方式）- 使用 fetch API 替代 EventSource 以支持携带 Token
   * @param message 用户消息
   * @param chatAssistantId 聊天助手ID（必填）
   * @param conversationId 会话ID（可选，用于继续对话）
   * @param user 用户标识
   * @param firstMessage 是否第一条消息
   */
  streamChat: async (
    message: string,
    chatAssistantId: string,
    conversationId?: string,
    user?: string,
    firstMessage: boolean = false
  ) => {
    const params = new URLSearchParams()
    params.append('message', message)
    params.append('chat_assistant_id', chatAssistantId)
    if (conversationId) params.append('session_id', conversationId)
    if (user) params.append('user', user)
    params.append('first_message', firstMessage.toString())

    // 从 wsCache 获取 token
    const token = getAccessToken()
    if (token) {
      params.append('token', token)
      console.log('[RagFlow] 已添加 token 到 URL 参数, token 前20位:', token.substring(0, 20))
    } else {
      console.warn('[RagFlow] 未获取到 token')
    }

    const baseUrl = import.meta.env.VITE_BASE_URL + import.meta.env.VITE_API_URL
    const url = baseUrl + `/aiagent/ragflow/chat/stream?${params.toString()}`
    console.log('[RagFlow] 请求 URL:', url)
    
    try {
      const response = await fetch(url, {
        method: 'GET',
        headers: {
          'Accept': 'text/event-stream',
          'Cache-Control': 'no-cache',
          'Connection': 'keep-alive'
        },
        credentials: 'include'  // 携带 Cookie
      })
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`)
      }
      
      // 返回 ReadableStream 让调用方处理
      return {
        response,
        reader: response.body?.getReader(),
        cancel: () => response.body?.cancel()
      }
    } catch (error) {
      console.error('[RagFlow] Fetch 请求失败:', error)
      throw error
    }
  },

  /**
   * 流式对话（POST 方式）
   */
  streamChatPost: (data: {
    query: string
    user: string
    chatAssistantId: string
    conversationId?: string
    inputs?: Record<string, any>
  }) => {
    return new EventSource(
      import.meta.env.VITE_BASE_URL +
        `/aiagent/ragflow/chat/stream?${new URLSearchParams({
          message: data.query,
          user: data.user,
          chat_assistant_id: data.chatAssistantId,
          conversation_id: data.conversationId || ''
        }).toString()}`
    )
  }
}