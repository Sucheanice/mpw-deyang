<template>
  <Dialog v-model="visible" :title="title" width="600px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="120px"
    >
      <el-form-item label="知识库名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入知识库名称" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入描述" />
      </el-form-item>
      <el-form-item label="语言" prop="language">
        <el-select v-model="formData.language" placeholder="请选择语言" class="!w-full">
          <el-option label="English" value="English" />
          <el-option label="中文" value="Chinese" />
        </el-select>
      </el-form-item>
      <el-form-item label="嵌入模型" prop="embeddingModel">
        <el-input v-model="formData.embeddingModel" placeholder="请输入嵌入模型" disabled />
      </el-form-item>
      <el-form-item label="分块方法" prop="chunkMethod">
        <el-select v-model="formData.chunkMethod" placeholder="请选择分块方法" class="!w-full">
          <el-option label="Naive" value="naive" />
          <el-option label="Paper" value="paper" />
          <el-option label="Book" value="book" />
          <el-option label="Laws" value="laws" />
          <el-option label="Quote" value="quote" />
          <el-option label="Title" value="title" />
          <el-option label="Manual" value="manual" />
          <el-option label="Knowledge Graph" value="knowledge_graph" />
        </el-select>
      </el-form-item>
      <el-form-item label="权限" prop="permission">
        <el-select v-model="formData.permission" placeholder="请选择权限" class="!w-full">
          <el-option label="仅我" value="me" />
          <el-option label="团队" value="team" />
        </el-select>
      </el-form-item>
      <el-form-item label="相似度阈值" prop="similarityThreshold">
        <el-input-number v-model="formData.similarityThreshold" :min="0" :max="1" :step="0.1" />
      </el-form-item>
      <el-form-item label="向量相似度权重" prop="vectorSimilarityWeight">
        <el-input-number v-model="formData.vectorSimilarityWeight" :min="0" :max="1" :step="0.1" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="loading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { Dialog } from '@/components/Dialog'
import { RagFlowApi, RagFlowDataset } from '@/api/aiagent/ragflow'
import { FormInstance } from 'element-plus'

/** RAGFlow 知识库表单 */
defineOptions({ name: 'RagFlowDatasetForm' })

const message = useMessage()
const { t } = useI18n()

const visible = ref(false)
const loading = ref(false)
const title = ref('')
const formRef = ref<FormInstance>()

const formData = reactive({
  id: undefined as string | undefined,
  name: '',
  description: '',
  language: 'English',
  embeddingModel: 'bge-m3.',
  permission: 'me',
  chunkMethod: 'naive',
  similarityThreshold: 0.2,
  vectorSimilarityWeight: 0.3
})

const rules = reactive({
  name: [{ required: true, message: '请输入知识库名称', trigger: 'blur' }]
})

/** 打开弹窗 */
const open = async (type: string, id?: string) => {
  visible.value = true
  title.value = type === 'create' ? '新建知识库' : '编辑知识库'
  // 重置表单
  formRef.value?.resetFields()
  // 重置数据
  Object.assign(formData, {
    id: undefined,
    name: '',
    description: '',
    language: 'English',
    embeddingModel: 'bge-m3.',
    permission: 'me',
    chunkMethod: 'naive',
    similarityThreshold: 0.2,
    vectorSimilarityWeight: 0.3
  })
  // 如果是编辑，则获取详情
  if (type === 'update' && id) {
    try {
      const data = await RagFlowApi.getDataset(id)
      Object.assign(formData, data)
    } catch (error) {
      console.error('获取知识库详情失败', error)
    }
  }
}

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const data = { ...formData }
    if (data.id) {
      await RagFlowApi.updateDataset(data)
      message.success(t('common.updateSuccess'))
    } else {
      delete data.id
      await RagFlowApi.createDataset(data)
      message.success(t('common.createSuccess'))
    }
    visible.value = false
    emit('success')
  } catch {
  } finally {
    loading.value = false
  }
}

/** 暴露方法 */
defineExpose({ open })
</script>
