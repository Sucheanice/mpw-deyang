<template>
  <div class="h-full flex" style="margin: 0 -20px -20px 0;">
    <!-- 左侧会话列表 -->
    <div
      class="w-240px border-r border-gray-200 bg-white flex flex-col"
      :class="{ 'hidden-md-and-down': currentConversationId }"
    >
      <!-- 标题区域 -->
      <div class="p-15px border-b border-gray-200">
        <div class="flex items-center justify-between mb-10px">
          <span class="text-16px font-bold">AI 对话</span>
          <el-button type="primary" size="small" @click="createNewChat">
            <Icon icon="ep:plus" class="mr-5px" />
            新建对话
          </el-button>
        </div>
      </div>

      <!-- 会话列表 -->
      <div class="flex-1 overflow-y-auto">
        <div
          v-for="chat in conversationList"
          :key="chat.id"
          class="px-15px py-12px cursor-pointer hover:bg-gray-50 transition-colors flex items-center justify-between group"
          :class="{
            'bg-blue-50 border-l-3 border-l-blue-500': currentConversationId === chat.id
          }"
          @click="selectConversation(chat)"
        >
          <div class="flex-1 min-w-0">
            <div class="text-14px truncate">{{ chat.name || '新对话' }}</div>
            <div class="text-12px text-gray-400 mt-2px">
              {{ chat.updateDate || chat.createDate }}
            </div>
          </div>
          <el-button
            v-if="currentConversationId === chat.id"
            type="danger"
            size="small"
            text
            @click.stop="handleDeleteConversation(chat.id)"
          >
            <Icon icon="ep:delete" />
          </el-button>
        </div>

        <div v-if="conversationList.length === 0" class="p-20px text-center text-gray-400">
          暂无对话记录
        </div>
      </div>
    </div>

    <!-- 右侧对话区域 -->
    <div class="flex-1 flex flex-col min-h-0 bg-gray-50">
      <!-- 顶部助手选择 -->
      <div class="bg-white border-b border-gray-200 px-20px py-12px flex items-center justify-between">
        <div class="flex items-center gap-10px">
          <Icon icon="ep:chat-line-round" class="text-18px" />
          <span class="font-medium">{{ currentAssistant?.name || '请选择助手' }}</span>
        </div>
        <el-select
          v-model="currentAssistantId"
          placeholder="选择助手"
          size="small"
          style="width: 200px"
          @change="handleAssistantChange"
        >
          <el-option
            v-for="assistant in assistantList"
            :key="assistant.id"
            :label="assistant.name"
            :value="assistant.id"
          >
            <div class="flex items-center justify-between">
              <span>{{ assistant.name }}</span>
              <span class="text-gray-400 text-12px">{{ assistant.mode }}</span>
            </div>
          </el-option>
        </el-select>
      </div>

      <!-- 消息列表 -->
      <div ref="messageContainerRef" class="flex-1 overflow-y-auto p-20px min-h-0">
        <div v-if="messageList.length === 0" class="h-full min-h-[400px] flex flex-col items-center justify-center text-gray-400">
          <Icon icon="ep:chat-line-round" class="text-60px mb-20px" />
          <div class="text-16px mb-10px">开始一段对话吧</div>
          <div class="text-14px mb-20px">请先选择助手，然后输入消息开始对话</div>
        </div>

        <div v-for="(msg, index) in messageList" :key="index" class="mb-20px">
          <!-- 用户消息 -->
          <div v-if="msg.role === 'user'" class="flex items-start justify-end">
            <div class="flex items-start gap-10px max-w-[80%]">
              <div
                class="bg-blue-500 text-white rounded-2xl px-20px py-12px text-14px leading-relaxed"
                style="border-radius: 16px 16px 4px 16px; max-width: 100%;"
              >
                {{ msg.content }}
              </div>
              <div class="w-32px h-32px rounded-full bg-blue-500 flex items-center justify-center text-white text-12px flex-shrink-0">
                你
              </div>
            </div>
          </div>

          <!-- AI 消息 -->
          <div v-else class="flex items-start gap-10px">
            <div class="w-32px h-32px rounded-full bg-green-500 flex items-center justify-center text-white text-12px">
              AI
            </div>
            <div class="flex-1 min-w-0">
              <!-- 思考中状态 -->
              <div v-if="isReceiving && index === messageList.length - 1" class="flex items-center gap-5px text-gray-400">
                <div class="w-6px h-6px bg-gray-400 rounded-full animate-bounce" style="animation-delay: 0ms"></div>
                <div class="w-6px h-6px bg-gray-400 rounded-full animate-bounce" style="animation-delay: 150ms"></div>
                <div class="w-6px h-6px bg-gray-400 rounded-full animate-bounce" style="animation-delay: 300ms"></div>
              </div>
              <!-- 消息内容 -->
              <div
                v-else
                class="bg-white rounded-lg px-15px py-10px text-14px whitespace-pre-wrap"
                style="border-radius: 12px 12px 12px 4px; box-shadow: 0 1px 4px rgba(0,0,0,0.05)"
                v-html="renderMarkdown(msg.content)"
              ></div>
              
              <!-- 知识引用 -->
              <div v-if="msg.segments && msg.segments.length > 0" class="mt-10px">
                <KnowledgeReferences :segments="msg.segments" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部输入区 -->
      <div class="bg-white border-t border-gray-200 p-15px">
        <div class="flex items-end gap-10px">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="请输入消息，按 Ctrl+Enter 发送"
            resize="none"
            :disabled="!currentAssistant"
            @keydown.enter.ctrl="sendMessage"
          />
          <el-button
            type="primary"
            :loading="isReceiving"
            :disabled="!inputMessage.trim() || !currentAssistant"
            @click="sendMessage"
          >
            <Icon icon="ep:promotion" class="mr-5px" />
            发送
          </el-button>
        </div>
      </div>
    </div>

    <!-- 助手选择弹窗 -->
    <RagFlowForm
      v-model="showAssistantForm"
      :defaultAssistant="currentAssistant"
      @select="handleAssistantSelect"
    />
  </div>
</template>

<script setup lang="ts">
import { RagFlowApi, RagFlowConversation, RagFlowConversationDetail, RagFlowAssistant } from '@/api/aitalk/ragflow'
import RagFlowForm from './RagFlowForm.vue'
import KnowledgeReferences from './KnowledgeReferences.vue'
import MarkdownIt from 'markdown-it'
import { formatScientificNotation } from '@/utils/scientificNotation'
import { cleanLatex } from '@/utils/latexCleaner'

// 助手列表
const assistantList = ref<RagFlowAssistant[]>([])
const assistantLoading = ref(false)

// 会话列表
const conversationList = ref<RagFlowConversation[]>([])
const currentConversationId = ref<string | null>(null)
const currentConversationName = ref<string>('')

// 消息列表
interface MessageItem {
  role: 'user' | 'assistant'
  content: string
  segments?: Array<{
    id: number
    documentId: string
    documentName: string
    content: string
  }>
}
const messageList = ref<MessageItem[]>([])
const isReceiving = ref(false)
const inputMessage = ref('')
const messageContainerRef = ref<HTMLElement>()

// 助手设置
const showAssistantForm = ref(false)
const currentAssistant = ref<{
  id: string
  name: string
  kmName?: string
  resultType?: string
} | null>(null)
const currentAssistantId = ref<string>('')

// 加载会话列表
async function loadConversationList() {
  if (!currentAssistant.value) return
  
  try {
    const res = await RagFlowApi.getConversationList(currentAssistant.value.id)
    
    // axios 拦截器在 code=200 时直接返回 data，所以 res 可能直接就是数组
    let dataArray: any[] = []
    if (res) {
      if (Array.isArray(res)) {
        dataArray = res
      } else if (res?.data) {
        dataArray = Array.isArray(res.data) ? res.data : [res.data]
      }
    }
    
    conversationList.value = dataArray.map((item: any) => ({
      id: item.id,
      name: item.name,
      assistantId: item.assistantId,
      userId: item.userId,
      createTime: item.createTime,
      createDate: item.createDate,
      updateTime: item.updateTime,
      updateDate: item.updateDate
    }))
  } catch (e) {
    console.error('[RagFlow] 获取会话列表失败:', e)
  }
}

// 加载会话详情（历史消息）
async function loadConversationDetail(conversationId: string) {
  try {
    const res = await RagFlowApi.getConversationDetail(conversationId)
    
    // axios 拦截器在 code=200 时直接返回 data，所以 res 可能直接就是对象
    const detail = res?.data || res
    
    if (detail && typeof detail === 'object') {
      currentConversationName.value = detail.name || '未命名会话'
      
      if (detail.messages && Array.isArray(detail.messages)) {
        // 获取 messageSegments 映射
        const segmentsMap = detail.messageSegments || {}
        
        // 解析 reference 中的 chunks
        let referenceChunks: any[] = []
        if (detail.reference) {
          try {
            let refData = detail.reference
            // 如果是字符串，解析 JSON
            if (typeof refData === 'string') {
              refData = JSON.parse(refData)
            }
            
            // 支持两种格式：
            // 格式1: [{ total, chunks: [...], doc_aggs }] - chunks 嵌套在第一个对象的 chunks 字段中
            // 格式2: [{ id, content, document_id, ... }, ...] - chunks 直接是数组元素
            if (Array.isArray(refData) && refData.length > 0) {
              const firstItem = refData[0]
              if (firstItem?.chunks && Array.isArray(firstItem.chunks)) {
                // 格式1: 取数组第一个元素的 chunks
                referenceChunks = firstItem.chunks
              } else if (firstItem?.id && firstItem?.content) {
                // 格式2: 直接是 chunks 数组
                referenceChunks = refData
              }
            }
            
            console.log('[RagFlow] 解析 reference 结果:', referenceChunks.length, '条 chunks')
            if (referenceChunks.length > 0) {
              console.log('[RagFlow] 第一个 chunk:', JSON.stringify(referenceChunks[0]))
            }
          } catch (e) {
            console.error('[RagFlow] 解析 reference 失败:', e)
          }
        }
        
        // 构建消息列表，找到最后一条 assistant 消息的索引
        let lastAssistantIndex = -1
        const messages = detail.messages.map((msg: any, index: number) => {
          if (msg.role === 'assistant') {
            lastAssistantIndex = index
          }
          // 从 messageSegments 中获取该消息的引用
          let segments = segmentsMap[String(index)] || []
          return {
            role: msg.role as 'user' | 'assistant',
            content: cleanLatex(msg.content || ''),
            segments: segments.length > 0 ? segments : undefined,
            _index: index // 内部索引，用于后续处理
          }
        })
        
        // 如果有 reference chunks（且 messageSegments 为空或没有对应的 segments），附加到最后的 assistant 消息
        if (lastAssistantIndex >= 0 && referenceChunks.length > 0) {
          const lastMsg = messages[lastAssistantIndex]
          if (!lastMsg.segments || lastMsg.segments.length === 0) {
            lastMsg.segments = referenceChunks.map((chunk: any, idx: number) => ({
              id: chunk.id ?? idx,
              documentId: chunk.document_id ?? '',
              documentName: chunk.document_name ?? '未知文档',
              content: chunk.content ?? ''
            }))
            console.log('[RagFlow] 使用 reference chunks 更新最后消息的引用')
          }
        }
        
        // 移除内部索引
        messageList.value = messages.map(m => {
          const { _index, ...rest } = m as any
          return rest
        })
        
        console.log('[RagFlow] 加载消息详情:', messageList.value.length, '条消息')
        console.log('[RagFlow] 引用分布:', 
          messageList.value.filter(m => m.segments?.length).length, '条消息有引用')
      } else {
        messageList.value = []
      }
    }
  } catch (e) {
    console.error('[RagFlow] 获取会话详情失败:', e)
    messageList.value = []
  }
}

// 助手选择变化处理
async function handleAssistantChange(assistantId: string) {
  const assistant = assistantList.value.find(a => a.id === assistantId)
  if (assistant) {
    selectAssistant(assistant)
    // 切换助手后加载该助手的会话列表
    await loadConversationList()
    // 清空当前会话
    currentConversationId.value = null
    messageList.value = []
    currentConversationName.value = ''
  }
}

// 加载助手列表
async function loadAssistants() {
  assistantLoading.value = true
  try {
    const res = await RagFlowApi.getAssistants()
    
    // axios 拦截器在 code=200 时直接返回 data，所以 res 可能直接就是数组
    if (Array.isArray(res)) {
      assistantList.value = res
    } else if (res?.data) {
      assistantList.value = Array.isArray(res.data) ? res.data : [res.data]
    } else {
      assistantList.value = []
    }
    
    // 如果有助手且当前没有选中助手，自动选中第一个
    if (assistantList.value.length > 0 && !currentAssistant.value) {
      selectAssistant(assistantList.value[0])
      currentAssistantId.value = assistantList.value[0].id
    }
  } catch (e) {
    console.error('[RagFlow] 获取助手列表失败:', e)
  } finally {
    assistantLoading.value = false
  }
}

// 选择助手
function selectAssistant(assistant: RagFlowAssistant) {
  currentAssistant.value = {
    id: assistant.id,
    name: assistant.name,
    kmName: undefined,
    resultType: undefined
  }
  localStorage.setItem('ragflow_current_assistant', JSON.stringify(currentAssistant.value))
}

// 初始化
onMounted(async () => {
  // 从 localStorage 恢复当前助手
  const savedAssistant = localStorage.getItem('ragflow_current_assistant')
  if (savedAssistant) {
    try {
      currentAssistant.value = JSON.parse(savedAssistant)
      if (currentAssistant.value?.id) {
        currentAssistantId.value = currentAssistant.value.id
      }
    } catch (e) {
      console.error('[RagFlow] 解析保存的助手失败:', e)
    }
  }
  
  // 加载助手列表
  await loadAssistants()
  
  // 加载当前助手的会话列表
  if (currentAssistant.value) {
    await loadConversationList()
  }
})

// 保存当前助手到 localStorage
watch(currentAssistant, (val) => {
  if (val) {
    localStorage.setItem('ragflow_current_assistant', JSON.stringify(val))
  }
})

// 创建新对话（本地创建，不请求后端）
function createNewChat() {
  const newChat: RagFlowConversation = {
    id: '',  // 空 ID，等待发送消息后由后端返回
    name: '新对话',
    createDate: new Date().toLocaleString(),
    updateDate: new Date().toLocaleString()
  }
  conversationList.value.unshift(newChat)
  currentConversationId.value = newChat.id
  messageList.value = []
  currentConversationName.value = '新对话'
}

// 选择会话
async function selectConversation(chat: RagFlowConversation) {
  currentConversationId.value = chat.id
  currentConversationName.value = chat.name || '未命名会话'
  
  // 从后端加载历史消息
  if (chat.id) {
    await loadConversationDetail(chat.id)
  } else {
    messageList.value = []
  }
}

// 删除会话
async function handleDeleteConversation(id: string) {
  if (!id) return
  
  try {
    await ElMessageBox.confirm('确定要删除这个会话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await RagFlowApi.deleteConversation(id)
    
    // 从本地列表移除
    const index = conversationList.value.findIndex((c) => c.id === id)
    if (index > -1) {
      conversationList.value.splice(index, 1)
    }
    
    // 如果删除的是当前会话，清空
    if (currentConversationId.value === id) {
      currentConversationId.value = null
      messageList.value = []
      currentConversationName.value = ''
    }
    
    ElMessage.success('删除成功')
  } catch (e: any) {
    if (e !== 'cancel') {
      console.error('[RagFlow] 删除会话失败:', e)
      ElMessage.error('删除失败')
    }
  }
}

// 打开助手设置
function openAssistantForm() {
  showAssistantForm.value = true
}

// 处理助手选择
function handleAssistantSelect(assistant: any) {
  currentAssistant.value = assistant
  showAssistantForm.value = false
}

// 发送消息
async function sendMessage() {
  if (!inputMessage.value.trim() || !currentAssistant.value) return

  const userMessage = inputMessage.value.trim()
  inputMessage.value = ''

  // 添加用户消息
  messageList.value.push({ role: 'user', content: userMessage })

  // 更新会话名称（如果是新对话）
  if (!currentConversationId.value || currentConversationName.value === '新对话') {
    currentConversationName.value = userMessage.slice(0, 20) + (userMessage.length > 20 ? '...' : '')
  }

  // 添加空的消息占位
  messageList.value.push({ role: 'assistant', content: '' })
  isReceiving.value = true

  // 滚动到底部
  nextTick(() => {
    scrollToBottom()
  })

  try {
    const isFirstMessage = !currentConversationId.value
    const { response, reader, cancel } = await RagFlowApi.streamChat(
      userMessage,
      currentAssistant.value.id,
      currentConversationId.value || undefined,
      undefined,  // user 参数已废弃，后端从登录上下文获取
      isFirstMessage
    )

    const decoder = new TextDecoder()
    let buffer = ''
    let hasReceivedContent = false  // 是否已收到有效内容
    let streamEnded = false  // 流是否已结束

    // 使用 ReadableStream 处理 SSE
    const readStream = async () => {
      try {
        while (true) {
          const { done, value } = await reader!.read()
          if (done) {
            streamEnded = true
            break
          }

          buffer += decoder.decode(value, { stream: true })
          const lines = buffer.split('\n')
          buffer = lines.pop() || '' // 保留不完整的行

          for (const line of lines) {
            console.log('[RagFlow] 收到数据行:', line)
            
            if (line.startsWith('data: ')) {
              try {
                const data = JSON.parse(line.substring(6))
                
                if (data.event === 'session_created') {
                  // 新会话创建成功，保存 session_id
                  const newSessionId = data.session_id
                  if (newSessionId) {
                    currentConversationId.value = newSessionId
                    
                    // 添加到会话列表
                    const newChat: RagFlowConversation = {
                      id: newSessionId,
                      name: currentConversationName.value,
                      assistantId: currentAssistant.value?.id,
                      createDate: new Date().toLocaleString(),
                      updateDate: new Date().toLocaleString()
                    }
                    conversationList.value.unshift(newChat)
                  }
                } else if (data.event === 'message' && data.answer) {
                  // 追加回答，并清理 LaTeX 表达式
                  const lastMsg = messageList.value[messageList.value.length - 1]
                  if (lastMsg.role === 'assistant') {
                    // 清除可能存在的错误消息
                    if (lastMsg.content.startsWith('抱歉，发生了错误')) {
                      lastMsg.content = ''
                    }
                    lastMsg.content += cleanLatex(data.answer)
                    hasReceivedContent = true
                  }
                } else if (data.event === 'done' || data.event === 'message_end') {
                  // 消息结束，提取引用数据
                  console.log('[RagFlow] 收到消息结束事件:', data)
                  if (data.metadata?.retriever_resources) {
                    console.log('[RagFlow] 收到引用数据:', data.metadata.retriever_resources)
                    const lastMsg = messageList.value[messageList.value.length - 1]
                    if (lastMsg && lastMsg.role === 'assistant') {
                      lastMsg.segments = data.metadata.retriever_resources.map((res: any) => ({
                        id: res.doc_id || res.id,
                        documentId: res.doc_id,
                        documentName: res.document_name,
                        content: res.content || res.text
                      }))
                    }
                  }
                  isReceiving.value = false
                  return
                } else if (data.event === 'error') {
                  // 只有在没有收到任何有效内容时才显示错误
                  if (!hasReceivedContent) {
                    console.error('[RagFlow] 服务器错误:', data.error)
                    const lastMsg = messageList.value[messageList.value.length - 1]
                    if (lastMsg && lastMsg.role === 'assistant') {
                      lastMsg.content = '抱歉，发生了错误：' + (data.error || '请稍后重试')
                    }
                  }
                  isReceiving.value = false
                  return
                }
              } catch (e) {
                console.error('[RagFlow] 解析数据失败:', e, line)
              }
            }
          }
        }
      } catch (e) {
        console.error('[RagFlow] 读取流失败:', e)
        // 只有在没有收到任何有效内容时才显示错误
        if (!hasReceivedContent) {
          const lastMsg = messageList.value[messageList.value.length - 1]
          if (lastMsg && lastMsg.role === 'assistant' && !lastMsg.content) {
            lastMsg.content = '抱歉，发生了网络错误，请稍后重试。'
          }
        }
        isReceiving.value = false
      }
    }

    readStream().catch(e => {
      console.error('[RagFlow] 流处理异常:', e)
      isReceiving.value = false
    })
  } catch (e) {
    console.error('[RagFlow] 发送消息失败:', e)
    isReceiving.value = false
    const lastMsg = messageList.value[messageList.value.length - 1]
    if (lastMsg && lastMsg.role === 'assistant' && !lastMsg.content) {
      lastMsg.content = '抱歉，发生了错误，请稍后重试。'
    }
  }
}

// 滚动到底部
function scrollToBottom() {
  if (messageContainerRef.value) {
    messageContainerRef.value.scrollTop = messageContainerRef.value.scrollHeight
  }
}

// 监听消息变化自动滚动
watch(messageList, () => {
  nextTick(() => {
    scrollToBottom()
  })
}, { deep: true })

// Markdown 渲染器
const md = new MarkdownIt({
  html: false,
  linkify: true,
  typographer: true
})

// 渲染 Markdown
function renderMarkdown(content: string): string {
  if (!content) return ''
  
  // 处理重复的<think>标签问题
  // RagFlow 返回的数据中，<think>标签内为空，文本在每个标签后重复
  // 这里清理多余的重复内容
  let processedContent = cleanDuplicateThinkTags(content)
  
  processedContent = formatScientificNotation(processedContent)

  return md.render(processedContent)
}

// 清理重复的<think>标签和内容
function cleanDuplicateThinkTags(content: string): string {
  if (!content) return content
  
  // 如果没有<think>标签，直接返回并清理引用标记（支持 $$数字$$ 和 ##数字$$ 两种格式）
  if (!content.includes('<think>')) {
    return content.replace(/\$\$\d+\$\$/g, '📚').replace(/##\d+\$\$/g, '📚').trim()
  }
  
  // RagFlow 数据格式：
  // 每个<think>...</think>块后跟着逐渐增长的内容片段
  // 最后有一个完整的内容块
  // 我们需要提取最后一段完整内容
  
  // 策略：找到最后一个</think>，然后往前找最近的\n\n\n\n模式（多个空行）
  // 在这之后的内容就是最终答案
  
  const lastThinkClose = content.lastIndexOf('</think>')
  if (lastThinkClose === -1) {
    return content.replace(/\$\$\d+\$\$/g, '📚').replace(/##\d+\$\$/g, '📚').trim()
  }
  
  // 从最后一个</think>位置往前搜索
  const beforeLastThink = content.substring(0, lastThinkClose)
  
  // 找到最后一个</think>之前的最后一个\n\n\n\n（多个连续换行）
  const lastMultiNewline = beforeLastThink.lastIndexOf('\n\n\n\n')
  
  let finalContent: string
  if (lastMultiNewline !== -1) {
    // 提取多个换行之后的内容（这就是最终答案）
    finalContent = content.substring(lastMultiNewline + 4)
  } else {
    // 没有找到多个换行，直接取最后一个</think>之后的内容
    finalContent = content.substring(lastThinkClose + 6)
  }
  
  // 清理引用标记，将 $$数字$$ 和 ##数字$$ 替换为 📚
  finalContent = finalContent.replace(/\$\$\d+\$\$/g, '📚').replace(/##\d+\$\$/g, '📚')
  
  // 清理多余空行
  return finalContent.replace(/\n{3,}/g, '\n\n').trim()
}
</script>

<style scoped>
/* 隐藏滚动条但保持滚动功能 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: transparent;
}
::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: #c0c4cc;
}

/* Markdown 样式 */
:deep(.markdown-body) {
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
}
:deep(.markdown-body p) {
  margin: 0 0 10px;
}
:deep(.markdown-body p:last-child) {
  margin-bottom: 0;
}
:deep(.markdown-body code) {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
}
:deep(.markdown-body pre) {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 6px;
  overflow-x: auto;
}
:deep(.markdown-body pre code) {
  background: transparent;
  padding: 0;
}
</style>
