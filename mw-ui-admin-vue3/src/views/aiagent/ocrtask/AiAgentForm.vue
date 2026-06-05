<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible">
    <el-form
      ref="formRef"
      :model="formData"
      label-width="120px"
      v-loading="formLoading"
    >
      <!-- 文件上传 -->
      <el-form-item label="上传文档" prop="file">
        <el-upload
          ref="uploadRef"
          v-model:file-list="fileList"
          :auto-upload="false"
          :disabled="formLoading"
          :limit="1"
          :on-exceed="handleExceed"
          accept=".pdf,.png,.jpg,.jpeg"
          action="none"
          drag
        >
          <Icon icon="ep:upload" />
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">
              仅允许上传 PDF、PNG、JPG 等文档。
            </div>
          </template>
        </el-upload>
      </el-form-item>

      <!-- MinerU 解析参数 -->
      <el-form-item label="语言列表" prop="langList">
        <el-input v-model="formData.langList" placeholder="例如：ch" />
        <div class="text-xs text-gray-500 mt-1">指定文档的语言，例如：ch（中文）、en（英文）</div>
      </el-form-item>

      <el-form-item label="返回 Markdown">
        <el-switch v-model="formData.returnMd" />
        <div class="text-xs text-blue-500 mt-1">✓ 返回解析后的 Markdown 格式文本内容</div>
      </el-form-item>

      <el-form-item label="返回中间 JSON">
        <el-switch v-model="formData.returnMiddleJson" />
        <div class="text-xs text-gray-500 mt-1">返回解析过程中的中间 JSON 数据（RAG 知识库通常不需要）</div>
      </el-form-item>

      <el-form-item label="返回模型输出 JSON">
        <el-switch v-model="formData.returnModelOutput" />
        <div class="text-xs text-green-500 mt-1">✓ 返回模型输出的完整 JSON 数据，包含详细的解析信息</div>
      </el-form-item>

      <el-form-item label="返回提取的图片">
        <el-switch v-model="formData.returnImages" />
        <div class="text-xs text-green-500 mt-1">✓ 返回文档中提取的图片（Base64 编码，<strong>RAG 知识库推荐开启</strong>：支持多模态检索，保持知识库完整性）</div>
      </el-form-item>

      <el-form-item label="返回内容列表 JSON">
        <el-switch v-model="formData.returnContentList" />
        <div class="text-xs text-green-500 mt-1">✓ 返回结构化的内容列表 JSON，便于后续处理（<strong>RAG 知识库推荐开启</strong>：提供结构化文本块，含位置、页码等元数据，便于精确分块）</div>
      </el-form-item>

      <el-form-item label="返回 ZIP 打包结果">
        <el-switch v-model="formData.responseFormatZip" />
        <div class="text-xs text-orange-500 mt-1">⚠ 以 ZIP 压缩包形式返回所有解析结果（包含 Markdown、图片、JSON 等）</div>
      </el-form-item>

      <el-form-item label="起始页码" prop="startPageId">
        <el-input-number v-model="formData.startPageId" :min="0" :max="99999" />
        <div class="text-xs text-gray-500 mt-1">从第几页开始解析（从 0 开始计数）</div>
      </el-form-item>

      <el-form-item label="结束页码" prop="endPageId">
        <el-input-number v-model="formData.endPageId" :min="0" :max="99999" />
        <div class="text-xs text-gray-500 mt-1">解析到第几页结束（从 0 开始计数，99999 表示解析到最后）</div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import type { UploadUserFile } from 'element-plus'
import { AiAgentApi } from '@/api/aiagent/ocrtask'

/** ocr文档解析任务 表单 */
defineOptions({ name: 'AiAgentForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formType = ref('') // 表单的类型：create - 新增；update - 修改（目前仅支持新增）
const formData = ref({
  langList: 'ch',
  returnMd: true, // ✅ RAG 知识库：提供纯文本内容，便于直接分块和 embedding
  returnMiddleJson: false, // ❌ RAG 知识库：中间数据，对知识库构建价值不大
  returnModelOutput: true, // ✅ RAG 知识库：提供详细解析信息，便于提取元数据（页码、位置等）
  returnContentList: true, // ✅ RAG 知识库：提供结构化文本块，便于精确分块和检索（推荐）
  returnImages: true, // ✅ RAG 知识库：返回提取的图片，支持多模态检索和知识库完整性
  responseFormatZip: false, // ❌ RAG 知识库：JSON 模式更适合程序处理
  startPageId: 0,
  endPageId: 99999
})
const formRules = reactive({
  // 暂无必填项，主要依赖文件上传校验
})
const formRef = ref() // 表单 Ref
const uploadRef = ref()
const fileList = ref<UploadUserFile[]>([]) // 文件列表

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  // 新增时显示"新增解析"，其他情况使用默认翻译
  dialogTitle.value = type === 'create' ? '新增解析' : t('action.' + type)
  formType.value = type
  resetForm()
  // 目前仅支持新增
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/** 提交表单 */
const emit = defineEmits(['success']) // 定义 success 事件，用于操作成功后的回调
const submitForm = async () => {
  // 1. 校验必选文件
  if (fileList.value.length === 0) {
    message.error('请先上传文件')
    return
  }

  // 2. 提交请求
  formLoading.value = true
  try {
    const fd = new FormData()
    fd.append('file', fileList.value[0].raw as Blob)
    fd.append('langList', formData.value.langList)
    fd.append('returnMd', String(formData.value.returnMd))
    fd.append('returnMiddleJson', String(formData.value.returnMiddleJson))
    fd.append('returnModelOutput', String(formData.value.returnModelOutput))
    fd.append('returnContentList', String(formData.value.returnContentList))
    fd.append('returnImages', String(formData.value.returnImages))
    fd.append('responseFormatZip', String(formData.value.responseFormatZip))
    fd.append('startPageId', String(formData.value.startPageId))
    fd.append('endPageId', String(formData.value.endPageId))

    await AiAgentApi.uploadDocument(fd)
    message.success('解析任务创建成功')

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
    langList: 'ch',
    returnMd: true, // ✅ RAG 知识库：提供纯文本内容
    returnMiddleJson: false, // ❌ RAG 知识库：中间数据，价值不大
    returnModelOutput: true, // ✅ RAG 知识库：提供详细解析信息
    returnContentList: true, // ✅ RAG 知识库：提供结构化文本块（推荐）
    returnImages: true, // ✅ RAG 知识库：返回提取的图片，支持多模态检索
    responseFormatZip: false, // ❌ RAG 知识库：JSON 模式更适合程序处理
    startPageId: 0,
    endPageId: 99999
  }
  fileList.value = []
  formRef.value?.resetFields()
}

// 处理文件超出限制
const handleExceed = () => {
  message.warning('最多只能上传 1 个文件')
}
</script>