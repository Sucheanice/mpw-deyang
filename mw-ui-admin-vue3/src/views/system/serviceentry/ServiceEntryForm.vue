<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      v-loading="formLoading"
    >
      <el-form-item label="服务名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入服务名称" />
      </el-form-item>
      <el-form-item label="内部编码" prop="code">
        <el-input v-model="formData.code" placeholder="请输入内部编码" />
      </el-form-item>
      <el-form-item label="服务分类" prop="category">
        <el-select v-model="formData.category" placeholder="请选择服务分类" clearable>
          <el-option label="项目" value="project" />
          <el-option label="AI服务" value="AI服务" />
          <el-option label="数据管理" value="数据管理" />
          <el-option label="系统工具" value="系统工具" />
          <el-option label="业务功能" value="业务功能" />
          <el-option label="第三方集成" value="第三方集成" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="图标" prop="icon">
        <IconSelect v-model="formData.icon" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <Editor v-model="formData.description" height="150px" />
      </el-form-item>
      <el-form-item label="是否启用" prop="enabled">
        <el-radio-group v-model="formData.enabled">
          <el-radio :value="true">开启</el-radio>
          <el-radio :value="false">关闭</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="可见角色" prop="visibleRoles">
        <el-input v-model="formData.visibleRoles" placeholder="请输入可见角色，逗号分隔，如: admin,editor" />
      </el-form-item>
      <el-form-item label="排序号" prop="sortOrder">
        <el-input-number v-model="formData.sortOrder" :min="0" placeholder="请输入排序号" />
      </el-form-item>
      <el-form-item label="服务行为类别" prop="type">
        <el-select v-model="formData.type" placeholder="请选择服务行为类别">
          <el-option
            v-for="dict in getStrDictOptions(DICT_TYPE.SYSTEM_SERVICE_ENTRY_TYPE)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="外部URL" prop="targetUrl">
        <el-input v-model="formData.targetUrl" placeholder="请输入外部URL" />
      </el-form-item>
      <el-form-item label="打开方式" prop="openIn">
        <el-select v-model="formData.openIn" placeholder="请选择打开方式">
          <el-option
            v-for="dict in getStrDictOptions(DICT_TYPE.SYSTEM_SERVICE_ENTRY_OPENIN)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="前端路由" prop="routePath">
        <el-input v-model="formData.routePath" placeholder="请输入前端路由" />
      </el-form-item>
      <el-form-item label="后端接口路径" prop="apiEndpoint">
        <el-input v-model="formData.apiEndpoint" placeholder="请输入后端接口路径" />
      </el-form-item>
      <el-form-item label="HTTP方法" prop="apiMethod">
        <el-select v-model="formData.apiMethod" placeholder="请选择HTTP方法" clearable>
          <el-option label="GET" value="GET" />
          <el-option label="POST" value="POST" />
          <el-option label="PUT" value="PUT" />
          <el-option label="DELETE" value="DELETE" />
        </el-select>
      </el-form-item>
      <el-form-item label="默认请求参数" prop="apiDefaultParams">
        <el-input v-model="formData.apiDefaultParams" placeholder="请输入默认请求参数JSON" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="成功行为" prop="successBehavior">
        <el-select v-model="formData.successBehavior" placeholder="请选择成功行为">
          <el-option
            v-for="dict in getStrDictOptions(DICT_TYPE.SYSTEM_SERVICE_ENTRY_SUCCESS_BEHAVIOR)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="成功后跳转目标" prop="successTarget">
        <el-input v-model="formData.successTarget" placeholder="请输入成功后跳转目标" />
      </el-form-item>
      <el-form-item label="扩展配置JSON" prop="extConfig">
        <el-input v-model="formData.extConfig" placeholder="请输入扩展配置JSON" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { getStrDictOptions, DICT_TYPE } from '@/utils/dict'
import { ServiceEntryApi, ServiceEntry } from '@/api/system/serviceentry'
import IconSelect from '@/components/Icon/src/IconSelect.vue'

/** 系统服务入口表（前端服务卡片/按钮） 表单 */
defineOptions({ name: 'ServiceEntryForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formType = ref('') // 表单的类型：create - 新增；update - 修改
const formData = ref({
  id: undefined,
  name: undefined,
  code: undefined,
  category: undefined,
  icon: undefined,
  description: undefined,
  enabled: true,
  visibleRoles: undefined,
  sortOrder: 0,
  type: undefined,
  targetUrl: undefined,
  openIn: undefined,
  routePath: undefined,
  apiEndpoint: undefined,
  apiMethod: undefined,
  apiDefaultParams: undefined,
  successBehavior: undefined,
  successTarget: undefined,
  extConfig: undefined
})
const formRules = reactive({
  name: [{ required: true, message: '服务名称不能为空', trigger: 'blur' }],
  code: [{ required: true, message: '内部编码不能为空', trigger: 'blur' }],
  enabled: [{ required: true, message: '是否启用不能为空', trigger: 'change' }],
  type: [{ required: true, message: '服务行为类别不能为空', trigger: 'change' }],
  openIn: [{ required: true, message: '打开方式不能为空', trigger: 'change' }],
  successBehavior: [{ required: true, message: '成功行为不能为空', trigger: 'change' }]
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
      formData.value = await ServiceEntryApi.getServiceEntry(id)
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
    const data = formData.value as unknown as ServiceEntry
    if (formType.value === 'create') {
      await ServiceEntryApi.createServiceEntry(data)
      message.success(t('common.createSuccess'))
    } else {
      await ServiceEntryApi.updateServiceEntry(data)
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
    name: undefined,
    code: undefined,
    category: undefined,
    icon: undefined,
    description: undefined,
    enabled: true,
    visibleRoles: undefined,
    sortOrder: 0,
    type: undefined,
    targetUrl: undefined,
    openIn: undefined,
    routePath: undefined,
    apiEndpoint: undefined,
    apiMethod: undefined,
    apiDefaultParams: undefined,
    successBehavior: undefined,
    successTarget: undefined,
    extConfig: undefined
  }
  formRef.value?.resetFields()
}
</script>