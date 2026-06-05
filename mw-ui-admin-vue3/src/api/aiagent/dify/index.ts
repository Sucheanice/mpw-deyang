import request from '@/config/axios'

/** Dify 知识库信息 */
export interface DifyDataset {
  id?: number
  externalId?: string
  name?: string
  description?: string
  documentCount?: number
  chunkCount?: number
  tokenCount?: number
  createTime?: Date
  updateTime?: Date
  status?: number
}

/** Dify 文档信息 */
export interface DifyDocument {
  id?: number
  datasetId?: number
  externalId?: string
  name?: string
  size?: number
  status?: string
  statusText?: string
  tokenCount?: number
  chunkCount?: number
  createTime?: Date
  updateTime?: Date
  progress?: number
  progressMsg?: string
}

/** Dify Chunk 信息 */
export interface DifyChunk {
  id?: number
  documentId?: number
  externalId?: string
  content?: string
  tokens?: number
  index?: number
  createTime?: Date
  updateTime?: Date
}

/** 数据集分页请求 */
export interface DifyDatasetPageReqVO {
  pageNo?: number
  pageSize?: number
  name?: string
}

/** 文档分页请求 */
export interface DifyDocumentPageReqVO {
  pageNo?: number
  pageSize?: number
  datasetId?: number
  name?: string
  status?: string
}

/** Chunk 分页请求 */
export interface DifyChunkPageReqVO {
  pageNo?: number
  pageSize?: number
  datasetId?: number
  documentId?: number
}

/** 创建知识库请求 */
export interface DifyDatasetCreateReqVO {
  name: string
  description?: string
  embeddingModel?: string
  chunkMethod?: string
  parserConfig?: string
}

/** 更新知识库请求 */
export interface DifyDatasetUpdateReqVO {
  id: number
  externalId?: string
  name?: string
  description?: string
  status?: number
}

/** Dify API */
export const DifyApi = {
  // ==================== 数据集管理 ====================

  /** 获取数据集分页列表 */
  getDatasetPage: async (params: DifyDatasetPageReqVO) => {
    return await request.get({ url: '/aiagent/dify/dataset/page', params })
  },

  /** 获取数据集详情 */
  getDataset: async (id: string) => {
    return await request.get({ url: '/aiagent/dify/dataset/get', params: { id } })
  },

  /** 创建数据集 */
  createDataset: async (data: DifyDatasetCreateReqVO) => {
    return await request.post({ url: '/aiagent/dify/dataset/create', data })
  },

  /** 更新数据集 */
  updateDataset: async (data: DifyDatasetUpdateReqVO) => {
    return await request.put({ url: '/aiagent/dify/dataset/update', data })
  },

  /** 删除数据集 */
  deleteDataset: async (ids: string[]) => {
    return await request.delete({ url: '/aiagent/dify/dataset/delete', data: ids })
  },

  // ==================== 文档管理 ====================

  /** 获取文档分页列表 */
  getDocumentPage: async (params: DifyDocumentPageReqVO) => {
    return await request.get({ url: '/aiagent/dify/dataset/document/page', params })
  },

  /** 获取文档详情 */
  getDocument: async (datasetId: string, documentId: string) => {
    return await request.get({ url: `/aiagent/dify/dataset/document/${datasetId}/${documentId}` })
  },

  /** 上传文档 */
  uploadDocument: async (datasetId: string, file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return await request.post({ url: `/aiagent/dify/dataset/document/upload/${datasetId}`, data: formData })
  },

  /** 删除文档 */
  deleteDocument: async (datasetId: string, documentIds: string[]) => {
    return await request.delete({ url: `/aiagent/dify/dataset/document/${datasetId}`, data: documentIds })
  },

  /** 获取文档索引状态 */
  getDocumentIndexingStatus: async (datasetId: string, documentId: string) => {
    return await request.get({ url: `/aiagent/dify/dataset/document/${datasetId}/${documentId}/status` })
  },

  /** 批量更新文档状态 */
  batchUpdateDocumentStatus: async (datasetId: string, documentIds: string[], status: string) => {
    return await request.post({ 
      url: `/aiagent/dify/dataset/document/${datasetId}/batch-update-status`, 
      params: { documentIds, status } 
    })
  },

  // ==================== Chunk 管理 ====================

  /** 获取 Chunk 分页列表 */
  getChunkPage: async (params: DifyChunkPageReqVO) => {
    return await request.get({ url: '/aiagent/dify/dataset/chunk/page', params })
  },

  /** 更新 Chunk */
  updateChunk: async (datasetId: string, documentId: string, chunkId: string, content: string) => {
    return await request.put({ 
      url: `/aiagent/dify/dataset/chunk/${datasetId}/${documentId}/${chunkId}`, 
      data: { content } 
    })
  },

  /** 删除 Chunk */
  deleteChunk: async (datasetId: string, documentId: string, chunkIds: string[]) => {
    return await request.delete({ 
      url: `/aiagent/dify/dataset/chunk/${datasetId}/${documentId}`, 
      data: chunkIds 
    })
  },

  // ==================== 工具方法 ====================

  /** 获取 Dify 基础 URL */
  getBaseUrl: async () => {
    return await request.get({ url: '/aiagent/dify/dataset/base-url' })
  },

  /** 检索数据集 */
  retrieval: async (datasetId: string, query: string, topK: number = 10) => {
    return await request.post({ 
      url: `/aiagent/dify/dataset/retrieval/${datasetId}`, 
      params: { query, topK } 
    })
  }
}
