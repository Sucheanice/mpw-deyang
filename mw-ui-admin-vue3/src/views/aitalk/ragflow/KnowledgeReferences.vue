<template>
  <div class="knowledge-references">
    <!-- 引用头部 -->
    <div 
      class="flex items-center gap-8px cursor-pointer text-13px text-gray-500 hover:text-blue-500 transition-colors py-6px"
      @click="toggleExpanded"
    >
      <Icon :icon="isExpanded ? 'ep:caret-bottom' : 'ep:caret-right'" class="text-12px" />
      <Icon icon="ep:document" class="text-14px" />
      <span>知识引用</span>
      <span class="text-gray-400">({{ segments.length }} 条)</span>
    </div>
    
    <!-- 展开的引用列表 -->
    <div v-if="isExpanded" class="reference-content">
      <!-- 按文档分组展示 -->
      <div 
        v-for="(group, docIndex) in groupedSegments" 
        :key="docIndex" 
        class="reference-group mb-10px"
      >
        <!-- 文档标题 -->
        <div class="text-12px text-gray-600 mb-6px flex items-center font-medium">
          <Icon icon="ep:folder-opened" class="mr-4px text-12px text-yellow-500" />
          <span class="truncate max-w-[250px]" :title="group.docName">{{ group.docName }}</span>
        </div>
        
        <!-- 该文档的引用内容 -->
        <div 
          v-for="segment in group.segments" 
          :key="segment.id"
          class="segment-card mb-6px"
          @click="showDetail(segment)"
        >
          <div class="flex items-start gap-8px">
            <span class="segment-badge">{{ segment.id }}</span>
            <div class="flex-1 min-w-0">
              <div class="text-gray-700 line-clamp-2 leading-5 text-13px">
                {{ truncateText(segment.content, 120) }}
              </div>
            </div>
            <Icon icon="ep:view" class="text-gray-400 text-14px flex-shrink-0 mt-2px" />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      :title="currentSegment?.documentName || '引用详情'"
      width="800px"
      :append-to-body="true"
      class="reference-dialog"
    >
      <div v-if="currentSegment" class="reference-html-content" v-html="currentSegment.content"></div>
      <template #footer>
        <div class="flex items-center justify-between">
          <span class="text-12px text-gray-400">
            来源: {{ currentSegment?.documentName }}
          </span>
          <el-button size="small" @click="copyContent">复制内容</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { Icon } from '@/components/Icon'
import { useMessage } from '@/hooks/web/useMessage'
import { useClipboard } from '@vueuse/core'

interface Segment {
  id: number
  documentId: string
  documentName: string
  content: string
}

const props = defineProps<{
  segments: Segment[]
}>()

const message = useMessage()
const isExpanded = ref(true)
const detailVisible = ref(false)
const currentSegment = ref<Segment | null>(null)

/** 按文档分组 */
const groupedSegments = computed(() => {
  const groups: Map<string, { docName: string; segments: Segment[] }> = new Map()
  
  props.segments.forEach(segment => {
    const key = segment.documentId || segment.documentName
    if (!groups.has(key)) {
      groups.set(key, {
        docName: segment.documentName || '未知文档',
        segments: []
      })
    }
    groups.get(key)!.segments.push(segment)
  })
  
  return Array.from(groups.values())
})

/** 切换展开/收起 */
function toggleExpanded() {
  isExpanded.value = !isExpanded.value
}

/** 截断文本（保留 HTML 标签的纯文本内容） */
function truncateText(text: string, maxLen: number): string {
  if (!text) return ''
  // 移除 HTML 标签，只保留文本内容
  const plainText = text.replace(/<[^>]*>/g, '').replace(/\s+/g, ' ').trim()
  if (plainText.length <= maxLen) return plainText
  return plainText.substring(0, maxLen) + '...'
}

/** 显示详情 */
function showDetail(segment: Segment) {
  currentSegment.value = segment
  detailVisible.value = true
}

/** 复制内容 */
async function copyContent() {
  if (currentSegment.value?.content) {
    const { copy, isSupported } = useClipboard({ legacy: true, source: currentSegment.value.content })
    if (!isSupported) {
      message.error('复制功能不支持')
      return
    }
    await copy()
    message.success('复制成功')
  }
}
</script>

<style scoped>
/* 引用内容区域 */
.reference-content {
  padding: 10px 12px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

/* 引用分组 */
.reference-group {
  padding-bottom: 8px;
  border-bottom: 1px dashed #e2e8f0;
}
.reference-group:last-child {
  padding-bottom: 0;
  border-bottom: none;
}

/* 引用卡片 */
.segment-card {
  background: white;
  border-radius: 6px;
  padding: 8px 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid #f1f5f9;
}
.segment-card:hover {
  background: #f0f9ff;
  border-color: #bfdbfe;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.1);
}

/* 索引徽章 */
.segment-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  flex-shrink: 0;
}

/* 文本截断 */
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* HTML 内容展示区域 */
.reference-html-content {
  max-height: 65vh;
  overflow-y: auto;
  font-size: 14px;
  line-height: 1.8;
  color: #374151;
}

/* HTML 内容内部样式 */
.reference-html-content :deep(h1),
.reference-html-content :deep(h2),
.reference-html-content :deep(h3),
.reference-html-content :deep(h4),
.reference-html-content :deep(h5),
.reference-html-content :deep(h6) {
  margin-top: 16px;
  margin-bottom: 8px;
  font-weight: 600;
  color: #1f2937;
}

.reference-html-content :deep(p) {
  margin: 12px 0;
}

.reference-html-content :deep(ul),
.reference-html-content :deep(ol) {
  margin: 12px 0;
  padding-left: 24px;
}

.reference-html-content :deep(li) {
  margin: 6px 0;
}

.reference-html-content :deep(table) {
  border-collapse: collapse;
  margin: 16px 0;
  width: 100%;
}

.reference-html-content :deep(th),
.reference-html-content :deep(td) {
  border: 1px solid #e5e7eb;
  padding: 8px 12px;
  text-align: left;
}

.reference-html-content :deep(th) {
  background: #f9fafb;
  font-weight: 600;
}

.reference-html-content :deep(code) {
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Fira Code', 'Consolas', monospace;
  font-size: 13px;
}

.reference-html-content :deep(pre) {
  background: #1f2937;
  color: #e5e7eb;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 16px 0;
}

.reference-html-content :deep(pre) code {
  background: transparent;
  padding: 0;
  color: inherit;
}

.reference-html-content :deep(blockquote) {
  border-left: 4px solid #3b82f6;
  padding-left: 16px;
  margin: 16px 0;
  color: #6b7280;
  font-style: italic;
}

.reference-html-content :deep(a) {
  color: #3b82f6;
  text-decoration: none;
}

.reference-html-content :deep(a:hover) {
  text-decoration: underline;
}

.reference-html-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 12px 0;
}

.reference-html-content :deep(hr) {
  border: none;
  border-top: 1px solid #e5e7eb;
  margin: 24px 0;
}
</style>

<style>
/* Dialog 样式覆盖 */
.reference-dialog .el-dialog__body {
  padding: 16px 20px;
}
</style>
