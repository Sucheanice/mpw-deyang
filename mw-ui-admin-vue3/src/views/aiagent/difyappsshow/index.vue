<template>
  <ContentWrap>
    <!-- 工具栏 -->
    <div class="mb-16px">
      <el-button @click="handleBack" :icon="ArrowLeft">
        返回 Dify 应用管理
      </el-button>
    </div>

    <el-row :gutter="16">
      <el-col
        v-for="app in enabledApps"
        :key="app.id"
        :xl="8"
        :lg="8"
        :md="8"
        :sm="24"
        :xs="24"
      >
        <el-card
          shadow="hover"
          class="dify-app-card cursor-pointer"
          @click="handleCardClick(app)"
        >
          <div class="flex items-start">
            <div class="app-icon-wrap">
              <Icon :icon="app.icon || 'ep:document'" :size="28" :style="{ color: '#409EFF' }" />
            </div>
            <div class="app-info">
              <div class="app-name">{{ app.name }}</div>
              <div class="app-desc">{{ app.description || '暂无描述' }}</div>
              <div class="app-url text-12px text-blue-500 mt-5px" v-if="app.url">
                <Icon icon="ep:link" class="mr-3px" />
                {{ app.url }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="!loading && enabledApps.length === 0" description="暂无启用的 Dify 应用" />

    <!-- Dify 应用弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="currentApp?.name || 'Dify 应用'"
      width="90%"
      :close-on-click-modal="false"
      class="dify-app-dialog"
      :destroy-on-close="true"
    >
      <div class="dialog-content" v-if="currentApp">
        <!-- 有嵌入代码：直接渲染 -->
        <div v-if="currentApp.embedCode" v-html="currentApp.embedCode" class="embed-container"></div>
        <!-- 无嵌入代码但有 URL：用 iframe 加载 URL -->
        <iframe
          v-else-if="currentApp.url"
          :src="currentApp.url"
          class="iframe-container"
          frameborder="0"
          sandbox="allow-scripts allow-same-origin allow-forms allow-popups allow-modals"
        ></iframe>
        <!-- 都没有 -->
        <el-empty v-else description="该应用未配置访问地址" />
      </div>
    </el-dialog>
  </ContentWrap>
</template>

<script setup lang="ts">
import { DifyAppApi, DifyApp } from '@/api/aiagent/difyapp'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

defineOptions({ name: 'DifyAppsShow' })

const router = useRouter()
const loading = ref(true)
const enabledApps = ref<DifyApp[]>([])

// 弹窗状态
const dialogVisible = ref(false)
const currentApp = ref<DifyApp | null>(null)

/** 获取启用的 Dify 应用列表 */
const getEnabledApps = async () => {
  loading.value = true
  try {
    const res = await DifyAppApi.getDifyAppPage({
      pageNo: 1,
      pageSize: 100,
      status: 0 // 只获取启用的应用（0=启用，1=禁用）
    })
    const list = res?.list || []
    // 按排序字段排序
    enabledApps.value = list.sort((a: DifyApp, b: DifyApp) => (a.sort || 0) - (b.sort || 0))
  } catch (error) {
    console.error('获取 Dify 应用列表失败:', error)
  } finally {
    loading.value = false
  }
}

/** 处理卡片点击 - 打开弹窗 */
const handleCardClick = (app: DifyApp) => {
  console.log('当前应用数据:', app)
  currentApp.value = app
  dialogVisible.value = true
}

/** 返回列表 */
const handleBack = () => {
  router.push('/aidatabase/dify/dify-app')
}

onMounted(() => {
  getEnabledApps()
})
</script>

<style lang="scss" scoped>
.dify-app-card {
  min-height: 100px;
  margin-bottom: 16px;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  .app-icon-wrap {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ed 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .app-info {
    flex: 1;
    min-width: 0;
    margin-left: 12px;

    .app-name {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 6px;
    }

    .app-desc {
      font-size: 12px;
      color: #909399;
      line-height: 1.6;
      max-height: 40px;
      overflow: hidden;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .app-url {
      display: flex;
      align-items: center;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
}

// 弹窗样式
.dify-app-dialog {
  :deep(.el-dialog__body) {
    padding: 0;
  }

  .dialog-content {
    min-height: 600px;
  }

  .embed-container {
    width: 100%;
    min-height: 600px;

    :deep(iframe) {
      width: 100% !important;
      height: 700px !important;
      border: none;
    }
  }

  .iframe-container {
    width: 100%;
    min-height: 700px;
    border: none;
  }
}
</style>
