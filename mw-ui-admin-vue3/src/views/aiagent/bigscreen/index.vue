<!-- 智慧大屏页面 -->
<template>
  <div class="bigscreen-container">
    <!-- 顶部标题 -->
    <div class="bigscreen-header">
      <div class="header-title">
        <span class="title-text">测绘知识智能管理平台 - 智慧大屏</span>
      </div>
      <div class="header-time">{{ currentTime }}</div>
    </div>

    <!-- 主要内容区域 -->
    <div class="bigscreen-content">
      <!-- 第一行：统计卡片 -->
      <div class="statistics-row">
        <div v-for="stat in statistics" :key="stat.label" class="stat-card">
          <div class="stat-icon" :style="{ background: stat.bgColor }">
            <Icon :icon="stat.icon" :size="28" color="#fff" />
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>

      <!-- 第二行：知识子库数据 + 文档分类 -->
      <div class="chart-row">
        <!-- 知识子库 Chunk/Token 柱状图 -->
        <div class="chart-card">
          <div class="card-title">知识子库数据统计</div>
          <el-skeleton :loading="loading.chunkToken" animated>
            <Echart :height="300" :options="chunkTokenOptions" />
          </el-skeleton>
        </div>

        <!-- 文档分类饼图 -->
        <div class="chart-card">
          <div class="card-title">文档分类统计</div>
          <el-skeleton :loading="loading.documents" animated>
            <Echart :height="300" :options="documentsOptions" />
          </el-skeleton>
        </div>
      </div>

      <!-- 第三行：知识库 Token 排行 + 更新趋势 -->
      <div class="chart-row">
        <!-- 知识库 Token 排行 -->
        <div class="chart-card">
          <div class="card-title">知识库 Token 排行 TOP5</div>
          <el-skeleton :loading="loading.kbTokens" animated>
            <Echart :height="300" :options="kbTokensOptions" />
          </el-skeleton>
        </div>

        <!-- 近6个月更新趋势 -->
        <div class="chart-card">
          <div class="card-title">近6个月更新趋势</div>
          <el-skeleton :loading="loading.updateTrend" animated>
            <Echart :height="300" :options="updateTrendOptions" />
          </el-skeleton>
        </div>
      </div>

      <!-- 第四行：知识库详情 + 知识图谱 -->
      <div class="chart-row">
        <!-- 知识库详情列表 -->
        <div class="chart-card">
          <div class="card-title">知识库详情统计</div>
          <el-table :data="kbInfoList" v-loading="loading.kbInfo" stripe border size="small">
            <el-table-column prop="name" label="知识库名称" align="center" />
            <el-table-column prop="value" label="Chunk数量" align="center">
              <template #default="{ row }">
                {{ formatNumber(row.value) }}
              </template>
            </el-table-column>
            <el-table-column prop="value1" label="Token数量" align="center">
              <template #default="{ row }">
                {{ formatNumber(row.value1) }}
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 知识图谱统计（暂时占位） -->
        <div class="chart-card">
          <div class="card-title">知识图谱分类统计</div>
          <el-skeleton :loading="loading.knowledgeGraph" animated>
            <Echart :height="300" :options="knowledgeGraphOptions" />
          </el-skeleton>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { BigscreenApi, type BigscreenStatisticsVO, type ChunkAndTokenDataVO, type DocumentsDataVO, type KnowledgeGraphDataVO, type KbInfoVO } from '@/api/aiagent/bigscreen'
import { EChartsOption } from 'echarts'
import { formatNumber } from '@/utils'

defineOptions({ name: 'AIAgentBigscreen' })

// 响应式数据
const currentTime = ref('')
const loading = reactive({
  statistics: false,
  chunkToken: false,
  documents: false,
  kbTokens: false,
  kbInfo: false,
  updateTrend: false,
  knowledgeGraph: false
})

const statistics = ref<Array<{
  label: string
  value: string
  icon: string
  bgColor: string
}>>([])

const kbInfoList = ref<KbInfoVO[]>([])

// ECharts 配置
const chunkTokenOptions = reactive<EChartsOption>({})
const documentsOptions = reactive<EChartsOption>({})
const kbTokensOptions = reactive<EChartsOption>({})
const updateTrendOptions = reactive<EChartsOption>({})
const knowledgeGraphOptions = reactive<EChartsOption>({})

// 更新当前时间
const updateTime = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  currentTime.value = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 获取统计数据
const fetchStatistics = async () => {
  loading.statistics = true
  try {
    const res = await BigscreenApi.getStatistics()
    const data: BigscreenStatisticsVO = res.data
    statistics.value = [
      { label: '知识库数量', value: data.knowledgeBaseCount?.toString() || '0', icon: 'ep:folder', bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { label: '文档总数', value: data.documentCount?.toString() || '0', icon: 'ep:document', bgColor: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
      { label: '知识块总数', value: formatNumber(data.chunkCount) || '0', icon: 'ep:box', bgColor: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { label: 'Token总数', value: formatNumber(data.tokenCount) || '0', icon: 'ep:magic-stick', bgColor: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
      { label: '图谱节点', value: formatNumber(data.graphNodeCount) || '0', icon: 'ep:connection', bgColor: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
      { label: '图谱关系', value: formatNumber(data.graphRelationCount) || '0', icon: 'ep:guide', bgColor: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' }
    ]
  } catch (error) {
    console.error('获取统计数据失败:', error)
  } finally {
    loading.statistics = false
  }
}

// 获取知识子库数据
const fetchChunkTokenData = async () => {
  loading.chunkToken = true
  try {
    const res = await BigscreenApi.getChunkAndTokenData(7)
    const data: ChunkAndTokenDataVO = res.data
    
    chunkTokenOptions.value = {
      grid: { left: 50, right: 20, bottom: 30, containLabel: true },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      legend: { data: ['Token数量', 'Chunk数量'], bottom: 0 },
      xAxis: { type: 'category', data: data.names, axisLabel: { rotate: 30 } },
      yAxis: [
        { type: 'value', name: 'Token', position: 'left' },
        { type: 'value', name: 'Chunk', position: 'right' }
      ],
      series: [
        { name: 'Token数量', type: 'bar', data: data.tokenValues, itemStyle: { color: '#4facfe' } },
        { name: 'Chunk数量', type: 'bar', yAxisIndex: 1, data: data.chunkValues, itemStyle: { color: '#f5576c' } }
      ]
    }
  } catch (error) {
    console.error('获取知识子库数据失败:', error)
  } finally {
    loading.chunkToken = false
  }
}

// 获取文档分类数据
const fetchDocumentsData = async () => {
  loading.documents = true
  try {
    const res = await BigscreenApi.getDocumentsData()
    const data: DocumentsDataVO = res.data
    
    documentsOptions.value = {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', right: 10, top: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' }
        },
        data: data.names?.map((name, i) => ({
          name,
          value: data.values?.[i] || 0,
          itemStyle: { color: ['#4facfe', '#f5576c', '#43e97b', '#fa709a', '#fee140'][i % 5] }
        })) || []
      }]
    }
  } catch (error) {
    console.error('获取文档分类数据失败:', error)
  } finally {
    loading.documents = false
  }
}

// 获取知识库 Token 排行
const fetchKbTokensData = async () => {
  loading.kbTokens = true
  try {
    const res = await BigscreenApi.getKbTokenData(5)
    const data: DocumentsDataVO = res.data
    
    kbTokensOptions.value = {
      grid: { left: 100, right: 30, bottom: 20, containLabel: true },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: data.names?.reverse() || [] },
      series: [{
        type: 'bar',
        data: data.values?.reverse() || [],
        itemStyle: {
          color: (params: any) => {
            const colors = ['#667eea', '#4facfe', '#43e97b', '#fa709a', '#fee140']
            return colors[params.dataIndex % colors.length]
          }
        },
        barWidth: '50%'
      }]
    }
  } catch (error) {
    console.error('获取知识库Token排行失败:', error)
  } finally {
    loading.kbTokens = false
  }
}

// 获取知识库详情
const fetchKbInfo = async () => {
  loading.kbInfo = true
  try {
    const res = await BigscreenApi.getKbInfo()
    kbInfoList.value = res.data || []
  } catch (error) {
    console.error('获取知识库详情失败:', error)
  } finally {
    loading.kbInfo = false
  }
}

// 获取更新趋势
const fetchUpdateTrend = async () => {
  loading.updateTrend = true
  try {
    const res = await BigscreenApi.getUpdateInfo()
    const data: ChunkAndTokenDataVO = res.data
    
    updateTrendOptions.value = {
      grid: { left: 50, right: 20, bottom: 30, containLabel: true },
      tooltip: { trigger: 'axis' },
      legend: { data: ['Token增长', 'Chunk增长'], bottom: 0 },
      xAxis: { type: 'category', data: data.names },
      yAxis: [
        { type: 'value', name: 'Token' },
        { type: 'value', name: 'Chunk' }
      ],
      series: [
        { name: 'Token增长', type: 'line', smooth: true, data: data.tokenValues, itemStyle: { color: '#4facfe' }, areaStyle: { color: 'rgba(79, 172, 254, 0.2)' } },
        { name: 'Chunk增长', type: 'line', smooth: true, yAxisIndex: 1, data: data.chunkValues, itemStyle: { color: '#43e97b' }, areaStyle: { color: 'rgba(67, 233, 123, 0.2)' } }
      ]
    }
  } catch (error) {
    console.error('获取更新趋势失败:', error)
  } finally {
    loading.updateTrend = false
  }
}

// 获取知识图谱数据
const fetchKnowledgeGraph = async () => {
  loading.knowledgeGraph = true
  try {
    const res = await BigscreenApi.getKnowledgeGraphData()
    const data: KnowledgeGraphDataVO[] = res.data || []
    
    knowledgeGraphOptions.value = {
      tooltip: { trigger: 'item', formatter: '{b}: {c}' },
      series: [{
        type: 'pie',
        radius: [50, 120],
        center: ['50%', '50%'],
        roseType: 'area',
        itemStyle: { borderRadius: 5 },
        label: { show: true, formatter: '{b}: {c}' },
        data: data.map((item, i) => ({
          name: item.name,
          value: item.value,
          itemStyle: { color: ['#667eea', '#4facfe', '#43e97b', '#fa709a', '#fee140', '#f093fb', '#a8edea'][i % 7] }
        }))
      }]
    }
  } catch (error) {
    console.error('获取知识图谱数据失败:', error)
    knowledgeGraphOptions.value = {
      title: { text: '暂无数据', left: 'center', top: 'center', textStyle: { color: '#999', fontSize: 16 } },
      series: []
    }
  } finally {
    loading.knowledgeGraph = false
  }
}

// 初始化
onMounted(() => {
  updateTime()
  setInterval(updateTime, 1000)
  
  fetchStatistics()
  fetchChunkTokenData()
  fetchDocumentsData()
  fetchKbTokensData()
  fetchKbInfo()
  fetchUpdateTrend()
  fetchKnowledgeGraph()
})
</script>

<style lang="scss" scoped>
.bigscreen-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 0;
}

.bigscreen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 40px;
  background: rgba(0, 0, 0, 0.3);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);

  .header-title {
    .title-text {
      font-size: 28px;
      font-weight: bold;
      color: #fff;
      text-shadow: 0 0 10px rgba(79, 172, 254, 0.5);
      letter-spacing: 4px;
    }
  }

  .header-time {
    font-size: 18px;
    color: #4facfe;
    font-weight: 500;
  }
}

.bigscreen-content {
  padding: 20px;
  max-width: 1600px;
  margin: 0 auto;
}

.statistics-row {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  transition: transform 0.3s, box-shadow 0.3s;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16px;
  }

  .stat-info {
    flex: 1;

    .stat-value {
      font-size: 28px;
      font-weight: bold;
      color: #fff;
      line-height: 1.2;
    }

    .stat-label {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.7);
      margin-top: 4px;
    }
  }
}

.chart-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);

  .card-title {
    font-size: 18px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 16px;
    padding-left: 12px;
    border-left: 4px solid #4facfe;
  }
}

// 响应式调整
@media (max-width: 1200px) {
  .statistics-row {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .statistics-row {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-row {
    grid-template-columns: 1fr;
  }

  .bigscreen-header {
    flex-direction: column;
    gap: 10px;
    padding: 15px 20px;

    .header-title .title-text {
      font-size: 20px;
    }
  }
}
</style>
