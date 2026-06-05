<template>
  <Dialog v-model="visible" title="文档管理" width="900px" class="dify-document-dialog">
    <div class="document-container">
      <!-- 文档列表 -->
      <div class="document-list">
        <div class="list-header">
          <span>文档列表 - {{ datasetName }}</span>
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
          <el-table-column label="文档ID" align="center" prop="externalId" min-width="150px" show-overflow-tooltip />
          <el-table-column label="文档名称" align="center" prop="name" min-width="150px" />
          <el-table-column label="分块数" align="center" prop="chunkCount" width="80px" />
          <el-table-column label="Token" align="center" prop="tokenCount" width="80px" />
          <el-table-column label="大小" align="center" prop="size" width="100px">
            <template #default="scope">
              {{ formatFileSize(scope.row.size) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" align="center" prop="status" width="120px">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
              <div v-if="scope.row.progress && scope.row.progress > 0 && scope.row.progress < 1" class="progress-text">
                <span>{{ Math.round(scope.row.progress * 100) }}%</span>
                <br />
                <span class="progress-msg">{{ scope.row.progressMsg }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" width="200px">
            <template #default="scope">
              <el-button link type="primary" @click.stop="handleViewChunks(scope.row)">
                分块
              </el-button>
              <el-button link type="primary" @click.stop="handleDownload(scope.row)" v-if="scope.row.status === 'completed'">
                下载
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
          <el-table-column label="分块ID" align="center" prop="externalId" min-width="150px" show-overflow-tooltip />
          <el-table-column label="内容" align="left" prop="content" min-width="300px" show-overflow-tooltip />
          <el-table-column label="Token" align="center" prop="tokens" width="80px" />
          <el-table-column label="序号" align="center" prop="index" width="80px" />
          <el-table-column label="操作" align="center" width="120px">
            <template #default="scope">
              <el-button link type="primary" @click.stop="handleEditChunk(scope.row)">
                编辑
              </el-button>
              <el-button link type="danger" @click.stop="handleDeleteChunk(scope.row)">
                删除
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

    <!-- Chunk 编辑弹窗 -->
    <Dialog v-model="chunkDialogVisible" title="编辑分块" width="600px">
      <el-form ref="chunkFormRef" :model="chunkFormData" label-width="80px">
        <el-form-item label="内容">
          <el-input v-model="chunkFormData.content" type="textarea" :rows="8" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="chunkDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitChunkForm" :disabled="chunkSubmitLoading">确 定</el-button>
      </template>
    </Dialog>

    <!-- 文件上传 -->
    <Dialog v-model="uploadDialogVisible" title="上传文档" width="400px">
      <el-form ref="uploadFormRef" label-width="80px">
        <el-form-item label="选择文件">
          <el-upload
            ref="uploadRef"
            :limit="1"
            :auto-upload="false"
            :on-change="handleFileChange"
            accept=".pdf,.doc,.docx,.txt,.md,.xlsx,.xls"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 PDF、Word、Excel、TXT、Markdown 格式</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitUpload" :disabled="uploadLoading">上 传</el-button>
      </template>
    </Dialog>
  </Dialog>
</template>

<script setup lang="ts">
import { DifyApi, DifyDataset, DifyDocument, DifyChunk } from '@/api/aiagent/dify'
import { formatFileSize } from '@/utils'

/** Dify 文档管理弹窗 */
defineOptions({ name: 'DifyDocumentDialog' })

const message = useMessage()

const visible = ref(false)
const datasetName = ref('')
const currentDataset = ref<DifyDataset>()

// 文档相关
const docLoading = ref(false)
const documentList = ref<DifyDocument[]>([])
const docTotal = ref(0)
const selectedDocument = ref<DifyDocument>()
const documentTableRef = ref()
const docQueryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  datasetId: undefined as number | undefined
})

// Chunk 相关
const chunkLoading = ref(false)
const chunkList = ref<DifyChunk[]>([])
const chunkTotal = ref(0)
const chunkDialogVisible = ref(false)
const chunkSubmitLoading = ref(false)
const chunkFormRef = ref()
const chunkFormData = reactive({
  id: '',
  externalId: '',
  content: ''
})
const chunkQueryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  datasetId: undefined as number | undefined,
  documentId: undefined as number | undefined
})

// 上传相关
const uploadDialogVisible = ref(false)
const uploadLoading = ref(false)
const uploadRef = ref()
const uploadFile = ref<File>()

/** 打开弹窗 */
const open = (dataset: DifyDataset) => {
  visible.value = true
  currentDataset.value = dataset
  datasetName.value = dataset.name || ''
  docQueryParams.datasetId = dataset.id
  getDocumentList()
}

/** 获取文档列表 */
const getDocumentList = async () => {
  if (!docQueryParams.datasetId) return
  docLoading.value = true
  try {
    const data = await DifyApi.getDocumentPage(docQueryParams)
    documentList.value = data.list
    docTotal.value = data.total
  } finally {
    docLoading.value = false
  }
}

/** 选中文档 */
const handleSelectDocument = (row: DifyDocument) => {
  selectedDocument.value = selectedDocument.value?.id === row.id ? null : row
  if (selectedDocument.value) {
    getChunkList()
  }
}

/** 表格行样式 */
const tableRowClassName = ({ row }: { row: DifyDocument }) => {
  return selectedDocument.value?.id === row.id ? 'selected-row' : ''
}

/** 获取 Chunk 列表 */
const getChunkList = async () => {
  if (!selectedDocument.value) return
  chunkLoading.value = true
  try {
    chunkQueryParams.datasetId = docQueryParams.datasetId
    chunkQueryParams.documentId = selectedDocument.value.id
    const data = await DifyApi.getChunkPage(chunkQueryParams)
    chunkList.value = data.list
    chunkTotal.value = data.total
  } finally {
    chunkLoading.value = false
  }
}

/** 获取状态类型 */
const getStatusType = (status?: string) => {
  switch (status) {
    case 'completed':
      return 'success'
    case 'pending':
    case 'indexing':
      return 'warning'
    case 'failed':
      return 'danger'
    default:
      return 'info'
  }
}

/** 获取状态文本 */
const getStatusText = (status?: string) => {
  switch (status) {
    case 'pending':
      return '等待中'
    case 'indexing':
      return '索引中'
    case 'completed':
      return '已完成'
    case 'failed':
      return '失败'
    default:
      return status || '未知'
  }
}

/** 查看分块 */
const handleViewChunks = (row: DifyDocument) => {
  selectedDocument.value = row
  getChunkList()
}

/** 编辑 Chunk */
const handleEditChunk = (row: DifyChunk) => {
  chunkDialogVisible.value = true
  Object.assign(chunkFormData, {
    id: row.id,
    externalId: row.externalId,
    content: row.content
  })
}

/** 提交 Chunk 编辑 */
const submitChunkForm = async () => {
  chunkSubmitLoading.value = true
  try {
    await DifyApi.updateChunk(
      docQueryParams.datasetId!.toString(),
      selectedDocument.value!.id!.toString(),
      chunkFormData.externalId,
      chunkFormData.content
    )
    message.success('更新成功')
    chunkDialogVisible.value = false
    getChunkList()
  } finally {
    chunkSubmitLoading.value = false
  }
}

/** 删除 Chunk */
const handleDeleteChunk = async (row: DifyChunk) => {
  try {
    await message.delConfirm()
    await DifyApi.deleteChunk(
      docQueryParams.datasetId!.toString(),
      selectedDocument.value!.id!.toString(),
      [row.externalId!]
    )
    message.success('删除成功')
    getChunkList()
  } catch {}
}

/** 下载文档 */
const handleDownload = (row: DifyDocument) => {
  message.info('下载功能待实现')
}

/** 删除文档 */
const handleDeleteDocument = async (row: DifyDocument) => {
  try {
    await message.delConfirm()
    await DifyApi.deleteDocument(docQueryParams.datasetId!.toString(), [row.externalId!])
    message.success('删除成功')
    getDocumentList()
  } catch {}
}

/** 上传文档 */
const handleUpload = () => {
  uploadDialogVisible.value = true
  uploadFile.value = undefined
}

const handleFileChange = (file: any) => {
  uploadFile.value = file.raw
}

const submitUpload = async () => {
  if (!uploadFile.value) {
    message.warning('请选择文件')
    return
  }
  uploadLoading.value = true
  try {
    await DifyApi.uploadDocument(docQueryParams.datasetId!.toString(), uploadFile.value)
    message.success('上传成功')
    uploadDialogVisible.value = false
    getDocumentList()
  } catch (e) {
    message.error('上传失败')
  } finally {
    uploadLoading.value = false
  }
}

/** 暴露方法 */
defineExpose({ open })
</script>

<style scoped>
.document-container {
  display: flex;
  gap: 16px;
  min-height: 400px;
}

.document-list {
  flex: 1;
  min-width: 0;
}

.chunk-list {
  width: 500px;
  border-left: 1px solid #ebeef5;
  padding-left: 16px;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-weight: 500;
  font-size: 14px;
}

.progress-text {
  font-size: 11px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.3;
}

.progress-text .progress-msg {
  color: #c0c4cc;
  font-size: 10px;
}

:deep(.selected-row) {
  background-color: #f5f7fa;
}
</style>
