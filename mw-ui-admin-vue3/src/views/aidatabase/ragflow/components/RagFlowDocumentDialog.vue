<template>
  <Dialog v-model="visible" title="文档管理" width="1200px" class="ragflow-document-dialog">
    <div class="document-container">
      <!-- 文档列表 -->
      <div class="document-list">
        <div class="list-header">
          <span>文档列表</span>
          <el-button type="primary" size="small" @click="handleUpload">
            <Icon icon="ep:upload" class="mr-5px" />
            上传文档
          </el-button>
        </div>
        <el-table
          ref="documentTableRef"
          v-loading="docLoading"
          :data="documentList"
          :stripe="true"
          row-key="id"
          :show-overflow-tooltip="true"
          @row-click="handleSelectDocument"
          :row-class-name="tableRowClassName"
        >
          <el-table-column label="文档ID" align="center" prop="id" min-width="150px" />
          <el-table-column label="文档名称" align="center" prop="name" min-width="150px" />
          <el-table-column label="类型" align="center" prop="type" width="80px" />
          <el-table-column label="分块数" align="center" prop="chunkCount" width="80px" />
          <el-table-column label="Token" align="center" prop="tokenCount" width="80px" />
          <el-table-column label="大小" align="center" prop="size" width="100px">
            <template #default="scope">
              {{ formatFileSize(scope.row.size) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" align="center" prop="status" width="120px">
            <template #default="scope">
              <el-tag v-if="scope.row.status === '1'" type="success">就绪</el-tag>
              <el-tag v-else-if="scope.row.status === '0'" type="warning">处理中</el-tag>
              <el-tag v-else type="danger">失败</el-tag>
              <div v-if="scope.row.progress && scope.row.progress > 0 && scope.row.progress < 1" class="progress-text">
                <span>{{ Math.round(scope.row.progress * 100) }}%</span>
                <br />
                <span class="progress-msg">{{ scope.row.progressMsg }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="280px">
            <template #default="scope">
              <el-button link type="primary" @click.stop="handleViewChunks(scope.row)">
                分块
              </el-button>
              <el-button link type="primary" @click.stop="handleEditDocument(scope.row)">
                编辑
              </el-button>
              <el-button link type="primary" @click.stop="handleDownload(scope.row)" v-if="scope.row.status === '1'">
                下载
              </el-button>
              <el-button link type="primary" @click.stop="handleParse(scope.row)" v-if="scope.row.status === '0' || scope.row.run === '0' || scope.row.run === 'UNSTART'">
                解析
              </el-button>
              <el-button link type="warning" @click.stop="handleStopParse(scope.row)" v-if="scope.row.run === '1'">
                停止
              </el-button>
              <el-button link type="danger" @click.stop="handleDeleteDocument(scope.row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <Pagination
          :total="docTotal"
          v-model:page="docQueryParams.pageNo"
          v-model:limit="docQueryParams.pageSize"
          @pagination="getDocumentList"
        />
      </div>

      <!-- Chunk 列表 -->
      <div class="chunk-list" v-if="selectedDocument">
        <div class="list-header">
          <span>分块详情 - {{ selectedDocument.name }}</span>
          <el-button size="small" @click="selectedDocument = null">
            <Icon icon="ep:close" class="mr-5px" />
            关闭
          </el-button>
        </div>
        <el-table
          v-loading="chunkLoading"
          :data="chunkList"
          :stripe="true"
        >
          <el-table-column label="Chunk ID" align="center" prop="id" min-width="150px" />
          <el-table-column label="内容" align="left" prop="content" min-width="300px" show-overflow-tooltip />
          <el-table-column label="文档名称" align="center" prop="docnmKwd" width="120px" />
          <el-table-column label="可用" align="center" prop="availableInt" width="80px">
            <template #default="scope">
              <el-tag v-if="scope.row.availableInt === 1" type="success">可用</el-tag>
              <el-tag v-else type="info">不可用</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="120px">
            <template #default="scope">
              <el-button link type="primary" @click="handleEditChunk(scope.row)">
                编辑
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <Pagination
          :total="chunkTotal"
          v-model:page="chunkQueryParams.pageNo"
          v-model:limit="chunkQueryParams.pageSize"
          @pagination="getChunkList"
        />
      </div>
    </div>
  </Dialog>

  <!-- 上传文件 -->
  <el-dialog v-model="uploadVisible" title="上传文档" width="500px">
    <el-upload
      ref="uploadRef"
      class="upload-demo"
      drag
      :action="''"
      :auto-upload="false"
      :limit="1"
      accept=".txt,.pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.md"
      :on-change="handleFileChange"
    >
      <Icon icon="ep:upload-filled" size="50" color="var(--el-text-color-secondary)" />
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      <template #tip>
        <div class="el-upload__tip">支持 txt, pdf, doc, docx, xls, xlsx, ppt, pptx, md 格式</div>
      </template>
    </el-upload>
    <template #footer>
      <el-button @click="uploadVisible = false">取消</el-button>
      <el-button type="primary" @click="submitUpload" :loading="uploading">上传</el-button>
    </template>
  </el-dialog>

  <!-- 文档编辑弹窗 -->
  <Dialog v-model="docEditVisible" title="编辑文档" width="650px">
    <el-alert
      v-if="ragFlowBaseUrl"
      type="info"
      :closable="false"
      show-icon
      class="mb-16px"
    >
      <template #title>
        <span>如需更精细的切片方法配置（如 QA、论文、书籍等），请前往</span>
        <el-link type="primary" :href="ragFlowBaseUrl" target="_blank" class="ml-4px">
          RagFlow 服务器端
        </el-link>
        <span>进行操作</span>
      </template>
    </el-alert>
    <el-form :model="docEditForm" label-width="100px">
      <el-form-item label="文档名称">
        <el-input v-model="docEditForm.name" placeholder="请输入文档名称" />
      </el-form-item>
      <el-form-item label="分块方法">
        <el-select v-model="docEditForm.chunkMethod" placeholder="请选择分块方法" style="width: 100%">
          <el-option label="通用 (naive)" value="naive" />
          <el-option label="手动 (manual)" value="manual" />
          <el-option label="问答 (qa)" value="qa" />
          <el-option label="表格 (table)" value="table" />
          <el-option label="论文 (paper)" value="paper" />
          <el-option label="书籍 (book)" value="book" />
          <el-option label="法律 (laws)" value="laws" />
          <el-option label="演示文稿 (presentation)" value="presentation" />
          <el-option label="图片 (picture)" value="picture" />
          <el-option label="单一 (one)" value="one" />
          <el-option label="知识图谱 (knowledge_graph)" value="knowledge_graph" />
          <el-option label="电子邮件 (email)" value="email" />
        </el-select>
      </el-form-item>
      <el-form-item label="解析配置" v-if="docEditForm.chunkMethod === 'naive' || docEditForm.chunkMethod === 'knowledge_graph'">
        <el-input v-model="docEditForm.parserConfigStr" type="textarea" :rows="3" placeholder='{"chunk_token_count": 128}' />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="docEditVisible = false">取消</el-button>
      <el-button type="primary" @click="submitDocEdit" :loading="docEditLoading">保存</el-button>
    </template>
  </Dialog>

  <!-- Chunk 编辑弹窗 -->
  <Dialog v-model="chunkEditVisible" title="编辑分块" width="800px">
    <el-input
      v-model="chunkEditContent"
      type="textarea"
      :rows="10"
      placeholder="请输入分块内容"
    />
    <template #footer>
      <el-button @click="chunkEditVisible = false">取消</el-button>
      <el-button type="primary" @click="submitChunkEdit" :loading="chunkEditLoading">保存</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { Dialog } from '@/components/Dialog'
import download from '@/utils/download'
import { formatFileSize } from '@/utils/file'
import { RagFlowApi, RagFlowDataset, RagFlowDocument, RagFlowChunk } from '@/api/aiagent/ragflow'

/** RAGFlow 文档管理弹窗 */
defineOptions({ name: 'RagFlowDocumentDialog' })

const message = useMessage()
const { t } = useI18n()

const visible = ref(false)
const currentDataset = ref<RagFlowDataset | null>(null)
const ragFlowBaseUrl = ref<string>('')

// 文档列表相关
const docLoading = ref(false)
const documentList = ref<RagFlowDocument[]>([])
const docTotal = ref(0)
const docQueryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  datasetId: '',
  name: undefined
})
const documentTableRef = ref()
const selectedDocument = ref<RagFlowDocument | null>(null)

// Chunk 列表相关
const chunkLoading = ref(false)
const chunkList = ref<RagFlowChunk[]>([])
const chunkTotal = ref(0)
const chunkQueryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  datasetId: '',
  documentId: '',
  keywords: undefined
})

// 上传相关
const uploadVisible = ref(false)
const uploading = ref(false)
const uploadRef = ref()
const uploadFile = ref<File | null>(null)

// Chunk 编辑相关
const chunkEditVisible = ref(false)
const chunkEditLoading = ref(false)
const chunkEditContent = ref('')
const chunkEditId = ref('')

// 文档编辑相关
const docEditVisible = ref(false)
const docEditLoading = ref(false)
const docEditForm = reactive({
  id: '',
  name: '',
  chunkMethod: 'naive',
  parserConfigStr: '{"chunk_token_count": 128}'
})

/** 打开弹窗 */
const open = (dataset: RagFlowDataset) => {
  visible.value = true
  currentDataset.value = dataset
  docQueryParams.datasetId = dataset.id!
  selectedDocument.value = null
  getDocumentList()
  // 获取 RagFlow 服务器地址
  RagFlowApi.getBaseUrl().then(res => {
    ragFlowBaseUrl.value = res
  }).catch(() => {
    ragFlowBaseUrl.value = ''
  })
}

/** 获取文档列表 */
const getDocumentList = async () => {
  docLoading.value = true
  try {
    const data = await RagFlowApi.getDocumentPage(docQueryParams)
    documentList.value = data.list
    docTotal.value = data.total
  } finally {
    docLoading.value = false
  }
}

/** 选中文档行样式 */
const tableRowClassName = ({ row }: { row: RagFlowDocument }) => {
  return selectedDocument.value?.id === row.id ? 'selected-row' : ''
}

/** 选择文档 */
const handleSelectDocument = (row: RagFlowDocument) => {
  selectedDocument.value = row
  chunkQueryParams.datasetId = docQueryParams.datasetId
  chunkQueryParams.documentId = row.id!
  getChunkList()
}

/** 获取 Chunk 列表 */
const getChunkList = async () => {
  if (!chunkQueryParams.documentId) return
  chunkLoading.value = true
  try {
    const data = await RagFlowApi.getChunkPage(chunkQueryParams)
    chunkList.value = data.list
    chunkTotal.value = data.total
  } finally {
    chunkLoading.value = false
  }
}

/** 上传文档 */
const handleUpload = () => {
  uploadVisible.value = true
  uploadFile.value = null
}

const handleFileChange = (file: any) => {
  uploadFile.value = file.raw
}

const submitUpload = async () => {
  if (!uploadFile.value) {
    message.warning('请选择要上传的文件')
    return
  }
  uploading.value = true
  try {
    await RagFlowApi.uploadDocument(currentDataset.value!.id!, uploadFile.value)
    message.success('上传成功')
    uploadVisible.value = false
    getDocumentList()
  } catch {
  } finally {
    uploading.value = false
  }
}

/** 解析文档 */
const handleParse = async (row: RagFlowDocument) => {
  try {
    await message.confirm('确定要解析该文档吗？')
    await RagFlowApi.parseDocument(currentDataset.value!.id!, [row.id!])
    message.success('解析任务已提交，正在刷新进度...')
    // 定时刷新进度
    let refreshCount = 0
    const refreshTimer = setInterval(async () => {
      await getDocumentList()
      refreshCount++
      // 最多刷新 30 次（5分钟），或者文档状态变为就绪/失败时停止
      const doc = documentList.value.find(d => d.id === row.id)
      if (refreshCount >= 30 || !doc || doc.status === '1' || (doc.status !== '0' && doc.run !== '1')) {
        clearInterval(refreshTimer)
      }
    }, 10000) // 每 10 秒刷新一次
  } catch {}
}

/** 删除文档 */
const handleDeleteDocument = async (row: RagFlowDocument) => {
  try {
    await message.delConfirm()
    await RagFlowApi.deleteDocument(currentDataset.value!.id!, [row.id!])
    message.success(t('common.delSuccess'))
    if (selectedDocument.value?.id === row.id) {
      selectedDocument.value = null
    }
    getDocumentList()
  } catch {}
}

/** 编辑文档 */
const handleEditDocument = (row: RagFlowDocument) => {
  docEditForm.id = row.id!
  docEditForm.name = row.name || ''
  docEditForm.chunkMethod = row.chunkMethod || 'naive'
  docEditForm.parserConfigStr = row.parserConfig ? JSON.stringify(row.parserConfig, null, 2) : '{"chunk_token_count": 128}'
  docEditVisible.value = true
}

/** 提交文档编辑 */
const submitDocEdit = async () => {
  if (!docEditForm.name.trim()) {
    message.warning('文档名称不能为空')
    return
  }
  docEditLoading.value = true
  try {
    const data: any = {
      name: docEditForm.name,
      chunkMethod: docEditForm.chunkMethod
    }
    // 解析配置
    if (docEditForm.chunkMethod === 'naive' || docEditForm.chunkMethod === 'knowledge_graph') {
      try {
        data.parserConfig = JSON.parse(docEditForm.parserConfigStr)
      } catch {
        message.warning('解析配置格式错误，请输入正确的 JSON')
        return
      }
    }
    await RagFlowApi.updateDocument(currentDataset.value!.id!, docEditForm.id, data)
    message.success('保存成功')
    docEditVisible.value = false
    getDocumentList()
  } catch {
  } finally {
    docEditLoading.value = false
  }
}

/** 下载文档 */
const handleDownload = async (row: RagFlowDocument) => {
  try {
    await RagFlowApi.downloadDocument(currentDataset.value!.id!, row.id!)
    message.success('下载成功')
  } catch {
  }
}

/** 停止解析 */
const handleStopParse = async (row: RagFlowDocument) => {
  try {
    await message.confirm('确定要停止解析该文档吗？')
    await RagFlowApi.stopParseDocument(currentDataset.value!.id!, [row.id!])
    message.success('已停止解析')
    getDocumentList()
  } catch {
  }
}

/** 查看分块 */
const handleViewChunks = (row: RagFlowDocument) => {
  selectedDocument.value = row
  chunkQueryParams.datasetId = currentDataset.value!.id!
  chunkQueryParams.documentId = row.id!
  getChunkList()
}

/** 编辑分块 */
const handleEditChunk = (row: RagFlowChunk) => {
  chunkEditId.value = row.id!
  chunkEditContent.value = row.content || ''
  chunkEditVisible.value = true
}

/** 提交分块编辑 */
const submitChunkEdit = async () => {
  if (!chunkEditContent.value.trim()) {
    message.warning('内容不能为空')
    return
  }
  chunkEditLoading.value = true
  try {
    await RagFlowApi.updateChunk(
      currentDataset.value!.id!,
      selectedDocument.value!.id!,
      chunkEditId.value,
      chunkEditContent.value
    )
    message.success('保存成功')
    chunkEditVisible.value = false
    getChunkList()
  } catch {
  } finally {
    chunkEditLoading.value = false
  }
}

/** 暴露方法 */
defineExpose({ open })
</script>

<style scoped>
.document-container {
  display: flex;
  gap: 20px;
  min-height: 500px;
}

.document-list {
  flex: 1;
  min-width: 0;
}

.chunk-list {
  flex: 1;
  min-width: 0;
  border-left: 1px solid #ebeef5;
  padding-left: 20px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  font-size: 16px;
  font-weight: 500;
}

.upload-demo {
  width: 100%;
}

.progress-text {
  font-size: 11px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.3;
  word-break: break-word;
}

.progress-text .progress-msg {
  color: #c0c4cc;
  font-size: 10px;
}

:deep(.selected-row) {
  background-color: #f5f7fa;
}

:deep(.el-table__row) {
  cursor: pointer;
}
</style>
