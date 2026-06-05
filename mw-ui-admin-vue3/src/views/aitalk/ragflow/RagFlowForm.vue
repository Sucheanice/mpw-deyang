<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-form-item label="助手名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入助手名称" />
      </el-form-item>
      <el-form-item label="助手 ID" prop="assistantId">
        <el-input v-model="formData.assistantId" placeholder="请输入 RagFlow 助手 ID" />
      </el-form-item>
      <el-form-item label="知识库名称" prop="kmName">
        <el-input v-model="formData.kmName" placeholder="请输入知识库名称（可选）" />
      </el-form-item>
      <el-form-item label="结果类型" prop="resultType">
        <el-select v-model="formData.resultType" placeholder="请选择结果类型（可选）" clearable>
          <el-option label="质量评定" value="质量评定" />
          <el-option label="知识问答" value="知识问答" />
          <el-option label="摘要总结" value="摘要总结" />
          <el-option label="全文检索" value="全文检索" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitForm">确定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
const props = defineProps<{
  modelValue: boolean
  defaultAssistant?: {
    id: string
    name: string
    kmName?: string
    resultType?: string
  } | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  select: [assistant: any]
}>()

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const dialogTitle = '助手设置'
const formLoading = ref(false)
const formRef = ref()
const formData = ref({
  name: '',
  assistantId: '',
  kmName: '',
  resultType: ''
})
const formRules = {
  name: [{ required: true, message: '请输入助手名称', trigger: 'blur' }],
  assistantId: [{ required: true, message: '请输入助手 ID', trigger: 'blur' }]
}

// 初始化数据
watch(
  () => props.modelValue,
  (val) => {
    if (val) {
      if (props.defaultAssistant) {
        formData.value = {
          name: props.defaultAssistant.name,
          assistantId: props.defaultAssistant.id,
          kmName: props.defaultAssistant.kmName || '',
          resultType: props.defaultAssistant.resultType || ''
        }
      } else {
        formData.value = {
          name: '',
          assistantId: '',
          kmName: '',
          resultType: ''
        }
      }
    }
  }
)

// 提交表单
async function submitForm() {
  await formRef.value?.validate()
  emit('select', {
    id: formData.value.assistantId,
    name: formData.value.name,
    kmName: formData.value.kmName || undefined,
    resultType: formData.value.resultType || undefined
  })
  dialogVisible.value = false
}
</script>
