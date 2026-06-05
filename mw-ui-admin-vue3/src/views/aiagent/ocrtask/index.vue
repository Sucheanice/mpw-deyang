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
      <el-form-item label="文件类型" prop="fileType">
        <el-select
          v-model="queryParams.fileType"
          placeholder="请选择文件类型"
          clearable
          class="!w-240px"
        >
          <el-option
            v-for="dict in getStrDictOptions('aiagent_ocr_file_type')"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="任务状态" prop="status">
        <el-select
          v-model="queryParams.status"
          placeholder="请选择任务状态"
          clearable
          class="!w-240px"
        >
          <el-option
            v-for="dict in getIntDictOptions('aiagent_ocr_status')"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="操作用户ID" prop="userId">
        <el-input
          v-model="queryParams.userId"
          placeholder="请输入操作用户ID"
          clearable
          @keyup.enter="handleQuery"
          class="!w-300px"
        />
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          value-format="YYYY-MM-DD HH:mm:ss"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-220px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['aiagent:ai-agent:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['aiagent:ai-agent:export']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
        <el-button
            type="danger"
            plain
            :disabled="isEmpty(checkedIds)"
            @click="handleDeleteBatch"
            v-hasPermi="['aiagent:ai-agent:delete']"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 批量删除
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
        row-key="id"
        v-loading="loading"
        :data="list"
        :stripe="true"
        :show-overflow-tooltip="true"
        @selection-change="handleRowCheckboxChange"
    >
    <el-table-column type="selection" width="55" />
      <el-table-column label="任务ID" align="center" prop="id" min-width="60px"/>
      <el-table-column label="原始文件名" align="center" prop="fileName" min-width="210px" />
      <el-table-column label="文件大小" align="center" prop="fileSize">
        <template #default="scope">
          {{ scope.row.fileSize != null ? (scope.row.fileSize / 1024 / 1024).toFixed(2) + ' MB' : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="文件类型" align="center" prop="fileType">
        <template #default="scope">
          <dict-tag type="aiagent_ocr_file_type" :value="scope.row.fileType" />
        </template>
      </el-table-column>
      <el-table-column label="JSON路径" align="center" prop="resultJsonPath" />
      <el-table-column label="Markdown路径" align="center" prop="resultMdPath" />
      <el-table-column label="任务状态" align="center" prop="status">
        <template #default="scope">
          <dict-tag type="aiagent_ocr_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="错误信息" align="center" prop="errorMsg" />
      <el-table-column
        label="解析开始时间"
        align="center"
        prop="startTime"
        :formatter="dateFormatter"
        width="150px"
      />
      <el-table-column
        label="解析完成时间"
        align="center"
        prop="finishTime"
        :formatter="dateFormatter"
        width="150px"
      />
      <!-- 创建时间、是否删除等内部字段暂不展示 -->
      <el-table-column label="操作" align="center" min-width="200px">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="handleDownload(scope.row)"
            v-hasPermi="['aiagent:ai-agent:query']"
            :disabled="!scope.row.resultZipPath && !scope.row.resultMdPath && !scope.row.resultJsonPath"
          >
            下载结果
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['aiagent:ai-agent:delete']"
          >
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

  <!-- 表单弹窗：添加/修改 -->
  <AiAgentForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts">
import { getIntDictOptions, getStrDictOptions } from '@/utils/dict'
import { isEmpty } from '@/utils/is'
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import { AiAgentApi, AiAgent } from '@/api/aiagent/ocrtask'
import AiAgentForm from './AiAgentForm.vue'

/** ocr文档解析任务 列表 */
defineOptions({ name: 'AiAgent' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const list = ref<AiAgent[]>([]) // 列表的数据
const total = ref(0) // 列表的总页数
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  fileType: undefined,
  status: undefined,
  userId: undefined,
  createTime: []
})
const queryFormRef = ref() // 搜索的表单
const exportLoading = ref(false) // 导出的加载中

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await AiAgentApi.getAiAgentPage(queryParams)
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
  queryFormRef.value.resetFields()
  handleQuery()
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await AiAgentApi.deleteAiAgent(id)
    message.success(t('common.delSuccess'))
    // 刷新列表
    await getList()
  } catch {}
}

/** 批量删除ocr文档解析任务 */
const handleDeleteBatch = async () => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    await AiAgentApi.deleteAiAgentList(checkedIds.value);
    checkedIds.value = [];
    message.success(t('common.delSuccess'))
    await getList();
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (records: AiAgent[]) => {
  checkedIds.value = records.map((item) => item.id!);
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    // 导出的二次确认
    await message.exportConfirm()
    // 发起导出
    exportLoading.value = true
    const data = await AiAgentApi.exportAiAgent(queryParams)
    download.excel(data, 'ocr文档解析任务.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 下载解析结果 */
const handleDownload = async (row: AiAgent) => {
  try {
    // 检查是否有可下载的结果
    if (!row.resultZipPath && !row.resultMdPath && !row.resultJsonPath) {
      message.warning('该任务暂无可下载的解析结果')
      return
    }

    // 统一调用智能合并下载接口（后端会自动处理：有ZIP直接下载，否则打包所有文件）
    const data = await AiAgentApi.download(row.id!)
    
    // 生成文件名：{原始文件名主名}_{任务ID}.zip
    const baseName = row.fileName ? row.fileName.replace(/\.[^/.]+$/, '') : 'result'
    const fileName = `${baseName}_${row.id}.zip`
    
    // 统一使用 ZIP 下载（后端现在统一返回ZIP格式）
    download.zip(data, fileName)
    message.success('解析结果下载成功')
  } catch (error: any) {
    console.error('下载失败:', error)
    // 404 错误提示
    if (error.response && error.response.status === 404) {
      message.error('下载接口未找到，请确认后端服务已重启，或联系管理员检查接口配置')
    } else if (error.response && error.response.data instanceof Blob) {
      // 如果是 blob 响应但返回了 JSON 错误，尝试解析
      try {
        const text = await error.response.data.text()
        const json = JSON.parse(text)
        message.error(json.msg || '下载失败')
      } catch {
        message.error('下载失败：' + (error.message || '未知错误'))
      }
    } else {
      message.error(error.message || '下载失败')
    }
  }
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
