<template>
  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="90px"
    >
      <el-form-item label="知识库名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入知识库名称"
          clearable
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="语言" prop="language">
        <el-select
          v-model="queryParams.language"
          placeholder="请选择语言"
          clearable
          class="!w-200px"
        >
          <el-option label="English" value="English" />
          <el-option label="中文" value="Chinese" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleCreate" v-hasPermi="['aiagent:ragflow-dataset:create']">
          <Icon icon="ep:plus" class="mr-5px" />
          新建
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
      v-loading="loading"
      :data="filteredList"
      :stripe="true"
      row-key="id"
    >
      <el-table-column label="序号" align="center" width="80px">
        <template #default="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="知识库ID" align="center" prop="id" min-width="180px" />
      <el-table-column label="名称" align="center" prop="name" min-width="150px" />
      <el-table-column label="描述" align="center" prop="description" min-width="200px" show-overflow-tooltip />
      <el-table-column label="语言" align="center" prop="language" width="100px" />
      <el-table-column label="嵌入模型" align="center" prop="embeddingModel" min-width="150px" />
      <el-table-column label="文档数" align="center" prop="documentCount" width="90px" />
      <el-table-column label="分块数" align="center" prop="chunkCount" width="90px" />
      <el-table-column label="分块方法" align="center" prop="chunkMethod" width="120px" />
      <el-table-column label="状态" align="center" prop="status" width="80px">
        <template #default="scope">
          <el-tag v-if="scope.row.status === '1'" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="创建时间"
        align="center"
        prop="createDate"
        width="180px"
      />
      <el-table-column label="操作" align="center" width="280px" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="handleDocuments(scope.row)" v-hasPermi="['aiagent:ragflow-dataset:query']">
            文档
          </el-button>
          <el-button link type="primary" @click="handleUpdate(scope.row)" v-hasPermi="['aiagent:ragflow-dataset:update']">
            编辑
          </el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)" v-hasPermi="['aiagent:ragflow-dataset:delete']">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </ContentWrap>

  <!-- 表单弹窗 -->
  <RagFlowDatasetForm ref="formRef" @success="getList" />

  <!-- 文档管理弹窗 -->
  <RagFlowDocumentDialog ref="documentDialogRef" />
</template>

<script setup lang="ts">
import { RagFlowApi, RagFlowDataset } from '@/api/aiagent/ragflow'
import RagFlowDatasetForm from './components/RagFlowDatasetForm.vue'
import RagFlowDocumentDialog from './components/RagFlowDocumentDialog.vue'

/** RAGFlow 知识库管理 */
defineOptions({ name: 'RagFlowDataset' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const allData = ref<RagFlowDataset[]>([])
const queryParams = reactive({
  name: '',
  language: ''
})

/** 前端筛选后的列表 */
const filteredList = computed(() => {
  return allData.value.filter(item => {
    const matchName = !queryParams.name || item.name?.toLowerCase().includes(queryParams.name.toLowerCase())
    const matchLang = !queryParams.language || item.language === queryParams.language
    return matchName && matchLang
  })
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await RagFlowApi.getDatasetPage({
      pageNo: 1,
      pageSize: 9999
    })
    allData.value = data.list
  } finally {
    loading.value = false
  }
}

/** 添加/修改操作 */
const formRef = ref()
const handleCreate = () => {
  formRef.value.open('create')
}
const handleUpdate = (row: RagFlowDataset) => {
  formRef.value.open('update', row.id)
}

/** 删除按钮操作 */
const handleDelete = async (row: RagFlowDataset) => {
  try {
    await message.delConfirm()
    await RagFlowApi.deleteDataset([row.id!])
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 文档管理 */
const documentDialogRef = ref()
const handleDocuments = (row: RagFlowDataset) => {
  documentDialogRef.value.open(row)
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
