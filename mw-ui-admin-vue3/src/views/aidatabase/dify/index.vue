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
      <el-form-item>
        <el-button type="primary" @click="handleCreate" v-hasPermi="['aiagent:dify-dataset:create']">
          <Icon icon="ep:plus" class="mr-5px" />
          新建
        </el-button>
        <el-button @click="handleQuery">
          <Icon icon="ep:search" class="mr-5px" />
          搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" class="mr-5px" />
          重置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
      v-loading="loading"
      :data="list"
      :stripe="true"
      row-key="id"
    >
      <el-table-column label="序号" align="center" width="80px">
        <template #default="scope">
          {{ scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="知识库ID" align="center" prop="externalId" min-width="180px" show-overflow-tooltip />
      <el-table-column label="名称" align="center" prop="name" min-width="150px" />
      <el-table-column label="描述" align="center" prop="description" min-width="200px" show-overflow-tooltip />
      <el-table-column label="文档数" align="center" prop="documentCount" width="90px" />
      <el-table-column label="分块数" align="center" prop="chunkCount" width="90px" />
      <el-table-column label="状态" align="center" prop="status" width="80px">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="创建时间"
        align="center"
        prop="createTime"
        width="180px"
        :formatter="dateFormatter"
      />
      <el-table-column label="操作" align="center" width="200px" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="handleDocuments(scope.row)" v-hasPermi="['aiagent:dify-dataset:query']">
            文档
          </el-button>
          <el-button link type="primary" @click="handleUpdate(scope.row)" v-hasPermi="['aiagent:dify-dataset:update']">
            编辑
          </el-button>
          <el-button link type="danger" @click="handleDelete(scope.row)" v-hasPermi="['aiagent:dify-dataset:delete']">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗 -->
  <DifyDatasetForm ref="formRef" @success="getList" />

  <!-- 文档管理弹窗 -->
  <DifyDocumentDialog ref="documentDialogRef" />
</template>

<script setup lang="ts">
import { DifyApi, DifyDataset } from '@/api/aiagent/dify'
import DifyDatasetForm from './components/DifyDatasetForm.vue'
import DifyDocumentDialog from './components/DifyDocumentDialog.vue'

/** Dify 知识库管理 */
defineOptions({ name: 'DifyDataset' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<DifyDataset[]>([])
const total = ref(0)
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: ''
})

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await DifyApi.getDatasetPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryParams.name = ''
  queryParams.pageNo = 1
  getList()
}

/** 添加/修改操作 */
const formRef = ref()
const handleCreate = () => {
  formRef.value.open('create')
}
const handleUpdate = (row: DifyDataset) => {
  formRef.value.open('update', row.id)
}

/** 删除按钮操作 */
const handleDelete = async (row: DifyDataset) => {
  try {
    await message.delConfirm()
    await DifyApi.deleteDataset([row.externalId!])
    message.success(t('common.delSuccess'))
    getList()
  } catch {}
}

/** 文档管理 */
const documentDialogRef = ref()
const handleDocuments = (row: DifyDataset) => {
  documentDialogRef.value.open(row)
}

/** 初始化 */
onMounted(() => {
  getList()
})
</script>
