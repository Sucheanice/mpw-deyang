<template>
  <div>
    <!-- 顶部欢迎卡片 -->
    <el-card shadow="never">
      <el-skeleton :loading="loading" animated>
        <el-row :gutter="16" justify="space-between">
          <el-col :xl="12" :lg="12" :md="12" :sm="24" :xs="24">
            <div class="flex items-center">
              <el-avatar :src="avatar" :size="70" class="mr-16px">
                <img src="@/assets/imgs/avatar.gif" alt="" />
              </el-avatar>
              <div>
                <div class="text-20px">
                  {{ t('workplace.welcome') }} {{ username }} {{ t('workplace.happyDay') }}
                </div>
                <div class="mt-10px text-14px text-gray-500">
                  {{ t('workplace.toady') }}，20℃ - 32℃！
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-skeleton>
    </el-card>

    <el-row class="mt-8px" :gutter="8" justify="space-between">
      <!-- 左侧区域 -->
      <el-col :xl="16" :lg="16" :md="24" :sm="24" :xs="24" class="mb-8px">

        <!-- Dify 应用卡片区域 -->
        <el-card shadow="never" class="mt-8px">
          <template #header>
            <div class="h-3 flex justify-between">
              <span>智能应用</span>
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <el-row>
              <el-col
                v-for="(app, index) in difyApps"
                :key="`dify-${index}`"
                :xl="8"
                :lg="8"
                :md="8"
                :sm="12"
                :xs="24"
              >
                <el-card
                  shadow="hover"
                  class="mr-5px mt-5px cursor-pointer dify-app-card"
                  @click="openDifyApp(app)"
                >
                  <div class="flex items-start">
                    <div class="dify-icon-wrap">
                      <img
                        v-if="app.icon && app.icon.startsWith('http')"
                        :src="app.icon"
                        class="dify-icon-img"
                      />
                      <Icon
                        v-else
                        :icon="app.icon || 'ep:folder'"
                        :size="28"
                        :style="{ color: '#7c3aed' }"
                      />
                    </div>
                    <div class="dify-info">
                      <div class="dify-name">{{ app.name }}</div>
                      <div class="dify-desc" v-html="app.description || '暂无描述'"></div>
                      <div class="dify-type" v-if="app.type">
                        <el-tag size="small" effect="plain">
                          {{ app.type === 1 ? '对话' : app.type === 2 ? '工作流' : app.type === 3 ? '智能体' : '' }}
                        </el-tag>
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-skeleton>
        </el-card>

        <!-- 项目卡片区域 -->
        <el-card shadow="never" class="mt-8px">
          <template #header>
            <div class="h-3 flex justify-between">
              <span>AI 智能基座</span>
              <el-link type="primary" :underline="false" @click="router.push('/system/service-entry')">
                {{ t('action.more') }}
              </el-link>
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <el-row>
              <el-col
                v-for="(item, index) in projects"
                :key="`card-${index}`"
                :xl="8"
                :lg="8"
                :md="8"
                :sm="24"
                :xs="24"
              >
                <el-card
                  shadow="hover"
                  class="mr-5px mt-5px cursor-pointer project-card"
                  @click="handleProjectClick(item)"
                >
                  <div class="flex items-start">
                    <div class="project-icon-wrap">
                      <Icon
                        :icon="item.icon"
                        :size="28"
                        :style="{ color: item.color }"
                      />
                    </div>
                    <div class="project-info">
                      <div class="project-name">{{ item.name }}</div>
                      <div class="project-desc" v-html="item.description || '暂无描述'"></div>
                      <div class="project-url text-12px text-blue-500 mt-5px" v-if="item.targetUrl">
                        <Icon icon="ep:link" class="mr-3px" />
                        {{ item.targetUrl }}
                      </div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-skeleton>
        </el-card>

        <!-- 图表区域 -->
        <el-card shadow="never" class="mt-8px">
          <el-skeleton :loading="loading" animated>
            <el-row :gutter="20" justify="space-between">
              <el-col :xl="10" :lg="10" :md="24" :sm="24" :xs="24">
                <el-card shadow="hover" class="mb-8px">
                  <template #header>
                    <div class="card-header">
                      <span>文档分类统计</span>
                    </div>
                  </template>
                  <el-skeleton :loading="loading" animated>
                    <Echart :options="pieOptionsData" :height="280" />
                  </el-skeleton>
                </el-card>
              </el-col>
              <el-col :xl="14" :lg="14" :md="24" :sm="24" :xs="24">
                <el-card shadow="hover" class="mb-8px">
                  <template #header>
                    <div class="card-header">
                      <span>知识库Token排行</span>
                    </div>
                  </template>
                  <el-skeleton :loading="loading" animated>
                    <Echart :options="barOptionsData" :height="280" />
                  </el-skeleton>
                </el-card>
              </el-col>
            </el-row>
          </el-skeleton>
        </el-card>
      </el-col>

      <!-- 右侧区域 -->
      <el-col :xl="8" :lg="8" :md="24" :sm="24" :xs="24" class="mb-8px">
        <el-card shadow="never">
          <template #header>
            <div class="h-3 flex justify-between">
              <span>{{ t('workplace.shortcutOperation') }}</span>
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <el-row>
              <el-col v-for="item in shortcut" :key="`team-${item.name}`" :span="8" class="mb-8px">
                <div class="flex items-center">
                  <Icon :icon="item.icon" class="mr-8px" :style="{ color: item.color }" />
                  <el-link type="default" :underline="false" @click="handleShortcutClick(item.url)">
                    {{ item.name }}
                  </el-link>
                </div>
              </el-col>
            </el-row>
          </el-skeleton>
        </el-card>
        <el-card shadow="never" class="mt-8px">
          <template #header>
            <div class="h-3 flex justify-between">
              <span>{{ t('workplace.notice') }}</span>
              <el-link type="primary" :underline="false" @click="router.push('/system/notice')">
                {{ t('action.more') }}
              </el-link>
            </div>
          </template>
          <el-skeleton :loading="loading" animated>
            <div v-if="notice.length === 0" class="text-center text-gray-400 py-20px">
              暂无通知公告
            </div>
            <div v-for="(item, index) in notice" :key="`dynamics-${index}`" class="notice-item">
              <div class="flex items-center cursor-pointer" @click="openNoticeDetail(item)">
                <div class="notice-icon-wrap" :class="item.type === 1 ? 'notice-icon-info' : 'notice-icon-warning'">
                  <Icon v-if="item.type === 1" icon="ep:bell" class="notice-icon" />
                  <Icon v-else icon="ep:megaphone" class="notice-icon" />
                </div>
                <div class="notice-info">
                  <div class="notice-title">
                    <el-tag :type="item.type === 1 ? 'success' : 'warning'" size="small" class="mr-8px">
                      {{ item.typeText }}
                    </el-tag>
                    <span class="title-text">{{ item.title }}</span>
                  </div>
                  <div class="mt-8px text-12px text-gray-400">
                    {{ formatTime(item.date, 'yyyy-MM-dd') }}
                  </div>
                </div>
              </div>
              <el-divider />
            </div>
          </el-skeleton>
        </el-card>
      </el-col>
    </el-row>
  </div>

  <!-- Dify 应用弹窗 -->
  <el-dialog
    v-model="difyDialogVisible"
    :title="difyCurrentApp?.name || '智能应用'"
    width="80%"
    class="dify-dialog"
    destroy-on-close
  >
    <div v-if="difyCurrentApp" class="dify-dialog-content">
      <!-- embedCode 优先显示 -->
      <iframe
        v-if="difyCurrentApp.embedCode && difyCurrentApp.embedCode.includes('<iframe')"
        :srcdoc="difyCurrentApp.embedCode"
        class="dify-iframe"
        sandbox="allow-scripts allow-same-origin allow-forms"
      ></iframe>
      <!-- embedCode 是 JS 代码 -->
      <div
        v-else-if="difyCurrentApp.embedCode && difyCurrentApp.embedCode.includes('<script')"
        class="dify-script-content"
        v-html="difyCurrentApp.embedCode"
      ></div>
      <!-- URL 链接 -->
      <iframe
        v-else-if="difyCurrentApp.url"
        :src="difyCurrentApp.url"
        class="dify-iframe"
      ></iframe>
      <!-- 无内容提示 -->
      <el-empty v-else description="暂无可展示的内容" />
    </div>
    <template #footer>
      <div class="dify-dialog-footer">
        <el-button type="primary" @click="openInNewWindow">
          <Icon icon="ep:link" />
          <span class="ml-5px">新窗口打开</span>
        </el-button>
        <el-button @click="closeDifyApp">关闭</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 通知公告详情弹窗 -->
  <el-dialog v-model="noticeDialogVisible" :title="currentNotice?.title || '通知公告'" width="600px" destroy-on-close>
    <div v-if="currentNotice" class="notice-detail">
      <div class="notice-meta mb-16px">
        <el-tag :type="currentNotice.type === 1 ? 'success' : 'warning'" size="small">
          {{ currentNotice.typeText }}
        </el-tag>
        <span class="ml-16px text-gray-400 text-12px">
          {{ formatTime(currentNotice.date, 'yyyy-MM-dd HH:mm:ss') }}
        </span>
      </div>
      <div class="notice-content" v-html="currentNotice.content"></div>
    </div>
    <template #footer>
      <el-button @click="noticeDialogVisible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>
<script lang="ts" setup>
import { set } from 'lodash-es'
import { EChartsOption } from 'echarts'
import { formatTime } from '@/utils'

import { useUserStore } from '@/store/modules/user'
// import { useWatermark } from '@/hooks/web/useWatermark'
import type { WorkplaceTotal, Project, Notice, Shortcut } from './types'
import { pieOptions, barOptions } from './echarts-data'
import { useRouter } from 'vue-router'
import { ServiceEntryApi, type ServiceEntry } from '@/api/system/serviceentry/index'
import { DifyAppApi, type DifyApp } from '@/api/aiagent/difyapp'
import { BigscreenApi } from '@/api/aiagent/bigscreen'
import { getNoticePage } from '@/api/system/notice'
import { ElMessage } from 'element-plus'
import { Icon } from '@/components/Icon'

defineOptions({ name: 'Index' })

const { t } = useI18n()
const router = useRouter()
const userStore = useUserStore()
// const { setWatermark } = useWatermark()
const loading = ref(true)
const avatar = userStore.getUser.avatar
const username = userStore.getUser.nickname
const pieOptionsData = reactive<EChartsOption>(pieOptions) as EChartsOption
// 获取统计数（项目数从 ServiceEntry 获取）
let totalSate = reactive<WorkplaceTotal>({
  project: 0,
  access: 0,
  todo: 0
})

const getCount = async () => {
  try {
    // 从 ServiceEntry 获取启用的项目数量
    const res = await ServiceEntryApi.getServiceEntryPage({
      pageNo: 1,
      pageSize: 1,
      category: 'project'
    })
    totalSate.project = res?.total || 0
  } catch (error) {
    console.error('获取项目数量失败:', error)
    totalSate.project = 40 // 失败时使用默认值
  }
  // 其他统计数据暂时写死
  totalSate.access = 2340
  totalSate.todo = 10
}

// 获取项目数（从 ServiceEntry 服务入口配置获取）
let projects = reactive<Project[]>([])

/** 获取 Dify 应用列表 */
let difyApps = ref<DifyApp[]>([])
const difyDialogVisible = ref(false)
const difyCurrentApp = ref<DifyApp | null>(null)

const getDifyApps = async () => {
  try {
    // 使用分页接口，筛选启用的应用
    const res = await DifyAppApi.getDifyAppPage({
      pageNo: 1,
      pageSize: 100,
      status: 0 // 0=启用
    })
    const list = res?.list || []
    // 按排序字段排序
    difyApps.value = list.sort((a: DifyApp, b: DifyApp) => (a.sort || 0) - (b.sort || 0))
  } catch (error) {
    console.error('获取 Dify 应用列表失败:', error)
  }
}

/** 打开 Dify 应用弹窗 */
const openDifyApp = (app: DifyApp) => {
  difyCurrentApp.value = app
  difyDialogVisible.value = true
}

/** 关闭 Dify 应用弹窗 */
const closeDifyApp = () => {
  difyDialogVisible.value = false
  difyCurrentApp.value = null
}

/** 在新窗口打开应用 */
const openInNewWindow = () => {
  if (difyCurrentApp.value?.url) {
    window.open(difyCurrentApp.value.url, '_blank')
  } else if (difyCurrentApp.value?.embedCode && !difyCurrentApp.value.embedCode.includes('<iframe') && !difyCurrentApp.value.embedCode.includes('<script')) {
    // 如果 embedCode 只是一个 URL
    window.open(difyCurrentApp.value.embedCode, '_blank')
  } else {
    ElMessage.warning('该应用没有可访问的 URL 地址')
  }
}

/** 将 ServiceEntry 转换为 Project 格式（保留所有字段用于调试） */
const convertServiceEntryToProject = (entry: ServiceEntry): Project => {
  // 从 extConfig 中解析颜色配置
  let color = '#409EFF' // 默认颜色
  try {
    if (entry.extConfig) {
      const extConfig = JSON.parse(entry.extConfig)
      color = extConfig.color || color
    }
  } catch (e) {
    // 解析失败，使用默认值
  }

  return {
    // 基础信息
    id: entry.id,
    name: entry.name || '',
    code: entry.code,
    category: entry.category,
    icon: entry.icon || 'ep:folder',
    description: entry.description || '',
    enabled: entry.enabled,
    visibleRoles: entry.visibleRoles,
    sortOrder: entry.sortOrder,
    type: entry.type,

    // 行为相关
    targetUrl: entry.targetUrl,
    openIn: entry.openIn,
    routePath: entry.routePath,
    apiEndpoint: entry.apiEndpoint,
    apiMethod: entry.apiMethod,
    apiDefaultParams: entry.apiDefaultParams,
    successBehavior: entry.successBehavior,
    successTarget: entry.successTarget,
    extConfig: entry.extConfig,

    // 兼容字段
    message: entry.targetUrl || entry.routePath || '',
    personal: entry.description || '',
    time: new Date(),
    color: color
  }
}

const getProject = async () => {
  try {
    // 调用 ServiceEntry API 获取分页数据（按分类筛选）
    const res = await ServiceEntryApi.getServiceEntryPage({
      pageNo: 1,
      pageSize: 100, // 获取足够多的项目
      category: 'project' // 按分类筛选
    })

    const list = res?.list
    if (list && list.length > 0) {
      // 只显示 enabled 为 true（或 1）的项目
      const enabledList = list
        .filter((item: ServiceEntry) => item.enabled === true)
        .sort((a: ServiceEntry, b: ServiceEntry) => (a.sortOrder || 0) - (b.sortOrder || 0))
        .map((item: ServiceEntry) => convertServiceEntryToProject(item))

      if (enabledList.length > 0) {
        projects = Object.assign(projects, enabledList)
      }
    }
  } catch (error) {
    console.error('获取 ServiceEntry 失败:', error)
  }
}

// 获取通知公告
let notice = reactive<Notice[]>([])
const noticeDialogVisible = ref(false)
const currentNotice = ref<any>(null)

const getNotice = async () => {
  try {
    // 使用通知公告 API，获取已启用的公告列表
    const res = await getNoticePage({
      pageNo: 1,
      pageSize: 5,
      status: 0 // 0=启用
    })
    const list = res?.list || []
    // 映射后端数据到前端格式
    notice = Object.assign(
      notice,
      list.map((item: any) => ({
        id: item.id,
        title: item.title || '暂无标题',
        type: item.type, // 1=通知, 2=公告
        typeText: item.type === 1 ? '通知' : item.type === 2 ? '公告' : '其他',
        content: item.content || '',
        keys: [],
        date: item.createTime || new Date()
      }))
    )
  } catch (error) {
    console.error('获取通知公告失败:', error)
    notice = Object.assign(notice, [])
  }
}

/** 打开通知公告详情 */
const openNoticeDetail = (item: any) => {
  currentNotice.value = item
  noticeDialogVisible.value = true
}

// 获取快捷入口
let shortcut = reactive<Shortcut[]>([])

const getShortcut = async () => {
  const data = [
    {
      name: '首页',
      icon: 'ion:home-outline',
      url: '/',
      color: '#1fdaca'
    },
    {
      name: 'wx小程序管理',
      icon: 'ep:shop',
      url: '/mall/home',
      color: '#ff6b6b'
    },
    {
      name: 'AI 大模型管理',
      icon: 'tabler:ai',
      url: '/ai/chat',
      color: '#7c3aed'
    },
    {
      name: 'oa 系统',
      icon: 'simple-icons:erpnext',
      url: '/erp/home',
      color: '#3fb27f'
    },
    {
      name: '内控 系统',
      icon: 'simple-icons:civicrm',
      url: '/crm/backlog',
      color: '#4daf1bc9'
    },
    {
      name: 'IoT 物联网',
      icon: 'fa-solid:hdd',
      url: '/iot/home',
      color: '#1a73e8'
    }
  ]
  shortcut = Object.assign(shortcut, data)
}

// 文档分类统计
const getUserAccessSource = async () => {
  try {
    const res = await BigscreenApi.getDocumentsData()
    console.log('[Bigscreen] 文档分类数据响应:', res)
    // 兼容两种响应格式：res.data 或直接是 res
    const data = res.data || res
    if (data && data.names && data.names.length > 0) {
      set(pieOptionsData, 'legend.data', data.names)
      pieOptionsData!.series![0].data = data.names.map((name: string, i: number) => {
        return {
          name: name,
          value: data.values?.[i] || 0
        }
      })
    } else {
      set(pieOptionsData, 'legend.data', ['暂无数据'])
      pieOptionsData!.series![0].data = []
    }
  } catch (error) {
    console.error('[Bigscreen] 获取文档分类数据失败:', error)
  }
}
const barOptionsData = reactive<EChartsOption>(barOptions) as EChartsOption

// 知识库Token排行
const getWeeklyUserActivity = async () => {
  try {
    const res = await BigscreenApi.getKbTokenData(8)
    console.log('[Bigscreen] 知识库Token排行响应:', res)
    // 兼容两种响应格式：res.data 或直接是 res
    const data = res.data || res
    if (data && data.names && data.names.length > 0) {
      // Y轴显示知识库名称
      set(barOptionsData, 'yAxis.data', data.names.reverse())
      // X轴显示Token数（横向柱状图）
      set(barOptionsData, 'series', [
        {
          name: 'Token数',
          data: data.values?.reverse() || [],
          type: 'bar',
          itemStyle: { color: '#4facfe' },
          label: {
            show: true,
            position: 'right',
            formatter: (params: any) => {
              const value = params.value || 0
              if (value >= 10000) return (value / 10000).toFixed(1) + 'w'
              if (value >= 1000) return (value / 1000).toFixed(1) + 'k'
              return value.toString()
            }
          }
        }
      ])
    } else {
      set(barOptionsData, 'yAxis.data', [])
      set(barOptionsData, 'series', [])
    }
  } catch (error) {
    console.error('[Bigscreen] 获取知识库Token排行失败:', error)
  }
}

const getAllApi = async () => {
  await Promise.all([
    getCount(),
    getProject(),
    getNotice(),
    getShortcut(),
    getUserAccessSource(),
    getWeeklyUserActivity(),
    getDifyApps()
  ])
  loading.value = false
}

/** 处理项目卡片点击事件 */
const handleProjectClick = (item: Project) => {
  console.log('点击项目:', item)

  // 根据成功行为类型处理跳转
  const behavior = item.successBehavior
  const target = item.successTarget

  if (behavior === 'redirect') {
    // 跳转到目标 URL（外部）
    if (item.targetUrl) {
      const openIn = item.openIn || '_blank'
      window.open(item.targetUrl, openIn)
    }
  } else if (behavior === 'route') {
    // 前端路由跳转
    if (item.routePath) {
      router.push(item.routePath)
    }
  } else if (behavior === 'api') {
    // 调用 API 后跳转
    console.log('需要调用 API:', item.apiEndpoint, item.apiMethod, item.apiDefaultParams)
    // TODO: 实现 API 调用逻辑
    alert(`即将调用 API: ${item.apiEndpoint}\n方法: ${item.apiMethod}\n参数: ${item.apiDefaultParams}\n成功后跳转: ${target}`)
  } else {
    // 默认行为：优先 targetUrl，然后 routePath
    if (item.targetUrl) {
      window.open(item.targetUrl, '_blank')
    } else if (item.routePath) {
      router.push(item.routePath)
    }
  }
}

const handleShortcutClick = (url: string) => {
  router.push(url)
}

getAllApi()
</script>

<style lang="scss" scoped>
.project-card {
  min-height: 100px;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  .project-icon-wrap {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ed 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .project-info {
    flex: 1;
    min-width: 0;
    margin-left: 12px;

    .project-name {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 6px;
    }

    .project-desc {
      font-size: 12px;
      color: #909399;
      line-height: 1.6;
      max-height: 40px;
      overflow: hidden;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;

      :deep(p) {
        margin: 0;
        padding: 0;
      }

      :deep(span) {
        font-size: inherit;
        color: inherit;
      }

      :deep(font) {
        font-size: inherit;
        color: inherit;
      }
    }

    .project-url {
      display: flex;
      align-items: center;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
}

// Dify 应用卡片样式
.dify-app-card {
  height: 120px;
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(124, 58, 237, 0.15);
    border-color: #7c3aed;
  }

  .dify-icon-wrap {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    background: linear-gradient(135deg, #f3e8ff 0%, #e9d5ff 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;

    .dify-icon-img {
      width: 28px;
      height: 28px;
      border-radius: 6px;
    }
  }

  .dify-info {
    flex: 1;
    min-width: 0;
    margin-left: 12px;
    overflow: hidden;

    .dify-name {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .dify-desc {
      font-size: 12px;
      color: #909399;
      line-height: 1.4;
      max-height: 32px;
      overflow: hidden;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;

      :deep(p) {
        margin: 0;
        padding: 0;
      }

      :deep(span) {
        font-size: inherit;
        color: inherit;
      }
    }

    .dify-type {
      margin-top: 4px;
    }
  }
}

.dify-dialog {
  .dify-dialog-content {
    width: 100%;
    min-height: 500px;

    .dify-iframe {
      width: 100%;
      height: 70vh;
      border: none;
      border-radius: 8px;
      background: #fff;
    }

    .dify-script-content {
      width: 100%;
      min-height: 500px;
      padding: 20px;
      background: #fff;
      border-radius: 8px;
    }
  }

  .dify-dialog-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%;
  }
}

// 图表卡片样式
.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

// 通知公告样式
.notice-item {
  &:hover {
    background-color: #f5f7fa;
    border-radius: 4px;
    padding: 8px;
    margin: -8px;
    transition: background-color 0.3s;
  }
}

.notice-icon-wrap {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;

  &.notice-icon-info {
    background: linear-gradient(135deg, #e8f8f5 0%, #d1f2eb 100%);
    color: #1abc9c;
  }

  &.notice-icon-warning {
    background: linear-gradient(135deg, #fef9e7 0%, #fcf3cf 100%);
    color: #f39c12;
  }

  .notice-icon {
    font-size: 20px;
  }
}

.notice-info {
  flex: 1;
  min-width: 0;

  .notice-title {
    display: flex;
    align-items: center;
    font-size: 14px;
    color: #303133;

    .title-text {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
}

.notice-detail {
  .notice-content {
    line-height: 1.8;
    color: #303133;
    max-height: 400px;
    overflow-y: auto;

    :deep(p) {
      margin: 8px 0;
    }

    :deep(img) {
      max-width: 100%;
      height: auto;
    }

    :deep(table) {
      border-collapse: collapse;
      width: 100%;
      margin: 8px 0;

      td, th {
        border: 1px solid #e4e7ed;
        padding: 8px;
      }
    }
  }
}
</style>
