<template>
  <Dialog v-model="visible" :title="title" width="500px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="知识库名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入知识库名称" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="3"
          placeholder="请输入知识库描述"
        />
      </el-form-item>
      <el-form-item label="Embedding 模型" prop="embeddingModel">
        <el-input v-model="formData.embeddingModel" placeholder="请输入 Embedding 模型" />
      </el-form-item>
      <el-form-item label="分块方法" prop="chunkMethod">
        <el-select v-model="formData.chunkMethod" placeholder="请选择分块方法" clearable class="!w-1/1">
          <el-option label="Naive" value="naive" />
          <el-option label="Paper" value="paper" />
          <el-option label="Book" value="book" />
          <el-option label="Laws" value="laws" />
          <el-option label="Quote" value="quote" />
          <el-option label="Title" value="title" />
          <el-option label="QA" value="qa" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :disabled="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { DifyApi } from '@/api/aiagent/dify'

/** Dify 知识库表单 */
defineOptions({ name: 'DifyDatasetForm' })

const message = useMessage()

const visible = ref(false)
const title = ref('')
const formLoading = ref(false)
const formRef = ref()
const formData = reactive({
  name: '',
  description: '',
  embeddingModel: '',
  chunkMethod: ''
})
const formRules = {
  name: [{ required: true, message: '知识库名称不能为空', trigger: 'blur' }]
}

/** 获取标题 */
const getTitle = () => {
  title.value = formData.id ? '编辑知识库' : '创建知识库'
}

/** 打开弹窗 */
const open = async (type: 'create' | 'update', id?: number) => {
  visible.value = true
  getTitle()
  // 重置表单
  Object.assign(formData, {
    id: undefined,
    name: '',
    description: '',
    embeddingModel: '',
    chunkMethod: ''
  })
}

/** 提交表单 */
const emit = defineEmits(['success'])
const submitForm = async () => {
  // 校验表单
  if (!formRef.value) return
  const valid = await formRef.value.validate()
  if (!valid) return
  
  formLoading.value = true
  try {
    if (formData.id) {
      await DifyApi.updateDataset(formData)
      message.success('更新成功')
    } else {
      await DifyApi.createDataset(formData)
      message.success('创建成功')
    }
    visible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 暴露方法 */
defineExpose({ open })
</script>
