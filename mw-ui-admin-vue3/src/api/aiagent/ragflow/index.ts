import request from '@/config/axios'

/** RAGFlow 数据集信息 */
export interface RagFlowDataset {
  id?: string
  name?: string
  description?: string
  language?: string
  embeddingModel?: string
  permission?: string
  chunkMethod?: string
  documentCount?: number
  chunkCount?: number
  tokenNum?: number
  createTime?: number
  createDate?: string
  updateTime?: number
  updateDate?: string
  createdBy?: string
  tenantId?: string
  similarityThreshold?: number
  vectorSimilarityWeight?: number
  parserConfig?: any
  avatar?: string
  status?: string
}

/** RAGFlow 文档信息 */
export interface RagFlowDocument {
  id?: string
  knowledgebaseId?: string
  name?: string
  type?: string
  chunkMethod?: string
  chunkCount?: number
  tokenCount?: number
  createTime?: number
  createDate?: string
  updateTime?: number
  updateDate?: string
  createdBy?: string
  parserConfig?: any
  status?: string
  location?: string
  size?: number
  sourceType?: string
  progress?: number
  progressMsg?: string
  run?: string
}

/** RAGFlow Chunk 信息 */
export interface RagFlowChunk {
  id?: string
  documentId?: string
  content?: string
  docnmKwd?: string
  availableInt?: number
  imageId?: string
  importantKeywords?: string
  positions?: any
}

/** 数据集分页请求 */
export interface DatasetPageReqVO {
  pageNo?: number
  pageSize?: number
  name?: string
  language?: string
}

/** 文档分页请求 */
export interface DocumentPageReqVO {
  pageNo?: number
  pageSize?: number
  datasetId?: string
  id?: string
  name?: string
}

/** Chunk 分页请求 */
export interface ChunkPageReqVO {
  pageNo?: number
  pageSize?: number
  datasetId?: string
  documentId?: string
  keywords?: string
}

/** RAGFlow API */
export const RagFlowApi = {
  // ==================== 数据集管理 ====================

  /** 获取数据集分页列表 */
  getDatasetPage: async (params: DatasetPageReqVO) => {
    return await request.get({ url: '/aiagent/ragflow/dataset/page', params })
  },

  /** 获取数据集详情 */
  getDataset: async (id: string) => {
    return await request.get({ url: `/aiagent/ragflow/dataset/get?id=${id}` })
  },

  /** 创建数据集 */
  createDataset: async (data: Partial<RagFlowDataset>) => {
    return await request.post({ url: '/aiagent/ragflow/dataset/create', data })
  },

  /** 更新数据集 */
  updateDataset: async (data: Partial<RagFlowDataset>) => {
    return await request.put({ url: '/aiagent/ragflow/dataset/update', data })
  },

  /** 删除数据集 */
  deleteDataset: async (ids: string[]) => {
    return await request.delete({ url: '/aiagent/ragflow/dataset/delete', data: ids })
  },

  // ==================== 文档管理 ====================

  /** 获取文档分页列表 */
  getDocumentPage: async (params: DocumentPageReqVO) => {
    return await request.get({ url: '/aiagent/ragflow/dataset/document/page', params })
  },

  /** 获取文档详情 */
  getDocument: async (datasetId: string, documentId: string) => {
    return await request.get({ url: `/aiagent/ragflow/dataset/document/${datasetId}/${documentId}` })
  },

  /** 上传文档到数据集 */
  uploadDocument: async (datasetId: string, file: File, params?: Record<string, any>) => {
    const formData = new FormData()
    formData.append('file', file)
    if (params) {
      Object.entries(params).forEach(([key, value]) => {
        formData.append(key, value as string)
      })
    }
    return await request.upload({ url: `/aiagent/ragflow/dataset/document/upload/${datasetId}`, data: formData })
  },

  /** 更新文档 */
  updateDocument: async (datasetId: string, documentId: string, data: Partial<RagFlowDocument>) => {
    return await request.put({ url: `/aiagent/ragflow/dataset/document/${datasetId}/${documentId}`, data })
  },

  /** 删除文档 */
  deleteDocument: async (datasetId: string, ids: string[]) => {
    return await request.delete({ url: `/aiagent/ragflow/dataset/document/${datasetId}`, data: ids })
  },

  /** 解析文档 */
  parseDocument: async (datasetId: string, documentIds: string[]) => {
    return await request.post({ url: `/aiagent/ragflow/dataset/document/parse/${datasetId}`, data: documentIds })
  },

  /** 停止解析文档 */
  stopParseDocument: async (datasetId: string, documentIds: string[]) => {
    return await request.delete({ url: `/aiagent/ragflow/dataset/document/parse/${datasetId}`, data: documentIds })
  },

  /** 下载文档 */
  downloadDocument: async (datasetId: string, documentId: string) => {
    return await request.download({ url: `/aiagent/ragflow/dataset/document/download/${datasetId}/${documentId}` })
  },

  getBaseUrl: async () => {
    return await request.get({ url: '/aiagent/ragflow/dataset/base-url' })
  },

  // ==================== Chunk 管理 ====================

  /** 获取 Chunk 分页列表 */
  getChunkPage: async (params: ChunkPageReqVO) => {
    return await request.get({ url: '/aiagent/ragflow/dataset/chunk/page', params })
  },

  /** 更新 Chunk */
  updateChunk: async (datasetId: string, documentId: string, chunkId: string, content: string) => {
    return await request.put({
      url: `/aiagent/ragflow/dataset/chunk/${datasetId}/${documentId}/${chunkId}`,
      data: { content }
    })
  },

  /** 删除 Chunk */
  deleteChunk: async (datasetId: string, documentId: string, ids: string[]) => {
    return await request.delete({ url: `/aiagent/ragflow/dataset/chunk/${datasetId}/${documentId}`, data: ids })
  }
}
