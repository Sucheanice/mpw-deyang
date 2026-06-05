import request from '@/config/axios'

/** 智慧大屏统计数据 */
export interface BigscreenStatisticsVO {
  knowledgeBaseCount: number // 知识库数量
  documentCount: number // 文档总数
  chunkCount: number // 知识块总数
  tokenCount: number // Token总数
  graphNodeCount: number // 知识图谱节点总数
  graphRelationCount: number // 知识图谱关系总数
}

/** Chunk 和 Token 数据 */
export interface ChunkAndTokenDataVO {
  names: string[] // 名称列表
  tokenValues: number[] // Token值列表
  chunkValues: number[] // Chunk值列表
}

/** 文档统计数据 */
export interface DocumentsDataVO {
  names: string[] // 名称列表
  values: number[] // 数值列表
}

/** 知识图谱数据 */
export interface KnowledgeGraphDataVO {
  name: string // 分类名称
  value: number // 节点数量
}

/** 知识库详情 */
export interface KbInfoVO {
  name: string // 知识库名称
  value: number // 知识块数量
  value1: number // Token数量
}

/** 智慧大屏 API */
export const BigscreenApi = {
  /**
   * 获取智慧大屏整体统计
   */
  getStatistics: async () => {
    return await request.get({ url: '/aiagent/bigscreen/statistics' })
  },

  /**
   * 获取知识子库 Chunk 和 Token 数据
   * @param limit 返回数量限制，默认7条
   */
  getChunkAndTokenData: async (limit?: number) => {
    return await request.get({ url: '/aiagent/bigscreen/chunk-token-data', params: { limit } })
  },

  /**
   * 获取知识图谱统计数据
   */
  getKnowledgeGraphData: async () => {
    return await request.get({ url: '/aiagent/bigscreen/knowledge-graph' })
  },

  /**
   * 获取各类文档统计数据
   */
  getDocumentsData: async () => {
    return await request.get({ url: '/aiagent/bigscreen/documents' })
  },

  /**
   * 获取知识库 Token 排行
   * @param limit 返回数量限制，默认5条
   */
  getKbTokenData: async (limit?: number) => {
    return await request.get({ url: '/aiagent/bigscreen/kb-tokens', params: { limit } })
  },

  /**
   * 获取知识库详情统计
   */
  getKbInfo: async () => {
    return await request.get({ url: '/aiagent/bigscreen/kb-info' })
  },

  /**
   * 获取近6个月知识更新趋势
   */
  getUpdateInfo: async () => {
    return await request.get({ url: '/aiagent/bigscreen/update-trend' })
  }
}
