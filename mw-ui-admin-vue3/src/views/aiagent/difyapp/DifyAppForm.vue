<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-form-item label="应用名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入应用名称" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="formData.category" placeholder="请选择分类" class="!w-1/1">
          <el-option
            v-for="dict in categoryOptions"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="应用类型" prop="type">
        <el-select v-model="formData.type" placeholder="请选择应用类型" class="!w-1/1">
          <el-option
            v-for="dict in typeOptions"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="URL地址" prop="url">
        <el-input v-model="formData.url" placeholder="请输入URL地址" />
      </el-form-item>
      <el-form-item label="嵌入代码" prop="embedCode">
        <el-input v-model="formData.embedCode" placeholder="请输入嵌入代码" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="formData.description" placeholder="请输入描述" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="图标" prop="icon">
        <IconSelect v-model="formData.icon" clearable />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="formData.sort" :min="0" placeholder="请输入排序" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio
            v-for="dict in statusOptions"
            :key="dict.value"
            :label="dict.value"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { getIntDictOptions, getStrDictOptions } from '@/utils/dict'
import { DifyAppApi, DifyApp } from '@/api/aiagent/difyapp'
import IconSelect from '@/components/Icon/src/IconSelect.vue'

/** Dify应用管理 表单 */
defineOptions({ name: 'DifyAppForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中
const formType = ref('') // 表单的类型：create - 新增；update - 修改

// 使用 computed 缓存字典选项，避免无限递归
const categoryOptions = computed(() => getStrDictOptions('system_dify_app_category'))
const typeOptions = computed(() => getStrDictOptions('system_dify_app_type'))
const statusOptions = computed(() => getIntDictOptions('common_status'))

const formData = ref({
  id: undefined as number | undefined,
  name: '',
  category: '',
  type: '',
  url: '',
  embedCode: '',
  description: '',
  icon: '',
  sort: 0,
  status: 1,
  remark: ''
})

// 自定义校验：URL地址和嵌入代码至少要有一个不能为空
const validateUrlOrEmbed = (rule: any, value: any, callback: any) => {
  if (!formData.value.url && !formData.value.embedCode) {
    callback(new Error('URL地址和嵌入代码至少要填写一个'))
  } else {
    callback()
  }
}

const formRules = reactive({
  name: [{ required: true, message: '应用名称不能为空', trigger: 'blur' }],
  url: [{ validator: validateUrlOrEmbed, trigger: 'blur' }],
  embedCode: [{ validator: validateUrlOrEmbed, trigger: 'blur' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'blur' }]
})
const formRef = ref() // 表单 Ref

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      const data = await DifyAppApi.getDifyApp(id)
      formData.value = {
        id: data.id,
        name: data.name || '',
        category: data.category || '',
        type: data.type != null ? String(data.type) : '',
        url: data.url || '',
        embedCode: data.embedCode || '',
        description: data.description || '',
        icon: data.icon || '',
        sort: data.sort || 0,
        status: data.status ?? 1,
        remark: data.remark || ''
      }
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/** 提交表单 */
const emit = defineEmits(['success']) // 定义 success 事件，用于操作成功后的回调
const submitForm = async () => {
  // 校验表单
  await formRef.value.validate()
  // 提交请求
  formLoading.value = true
  try {
    const data: any = {
      ...formData.value,
      type: formData.value.type ? parseInt(formData.value.type) : null
    }
    if (formType.value === 'create') {
      await DifyAppApi.createDifyApp(data)
      message.success(t('common.createSuccess'))
    } else {
      await DifyAppApi.updateDifyApp(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    // 发送操作成功的事件
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    name: '',
    category: '',
    type: '',
    url: '',
    embedCode: '',
    description: '',
    icon: '',
    sort: 0,
    status: 1,
    remark: ''
  }
  formRef.value?.resetFields()
}
</script>
