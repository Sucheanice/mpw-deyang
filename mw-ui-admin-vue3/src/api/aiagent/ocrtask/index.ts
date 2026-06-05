import request from '@/config/axios'

/** ocr文档解析任务信息（与后端 DO 对齐） */
export interface AiAgent {
  id?: number // 任务ID
  fileName?: string // 原始文件名
  filePath?: string // 上传文件路径
  fileSize?: number // 文件大小
  fileType?: string // 文件类型
  resultJsonPath?: string // 解析结果JSON路径
  resultMdPath?: string // 解析结果Markdown路径
  resultZipPath?: string // 解析结果ZIP路径
  status?: number // 任务状态
  userId?: number // 操作用户ID
  errorMsg?: string // 错误信息
  startTime?: string // 解析开始时间
  finishTime?: string // 解析完成时间
  createTime?: string // 创建时间
  deleted?: boolean // 是否删除
}

// ocr文档解析任务 API
export const AiAgentApi = {
  // 查询ocr文档解析任务分页
  getAiAgentPage: async (params: any) => {
    return await request.get({ url: `/aiagent/ai-agent/page`, params })
  },

  // 查询ocr文档解析任务详情
  getAiAgent: async (id: number) => {
    return await request.get({ url: `/aiagent/ai-agent/get?id=` + id })
  },

  // 删除ocr文档解析任务
  deleteAiAgent: async (id: number) => {
    return await request.delete({ url: `/aiagent/ai-agent/delete?id=` + id })
  },

  /** 批量删除ocr文档解析任务 */
  deleteAiAgentList: async (ids: number[]) => {
    return await request.delete({ url: `/aiagent/ai-agent/delete-list?ids=${ids.join(',')}` })
  },

  // 导出ocr文档解析任务 Excel
  exportAiAgent: async (params) => {
    return await request.download({ url: `/aiagent/ai-agent/export-excel`, params })
  },

  /** 上传文档并创建解析任务（调用后端 /upload 接口） */
  uploadDocument: async (formData: FormData) => {
    return await request.upload({ url: `/aiagent/ai-agent/upload`, data: formData })
  },

  /** 下载解析结果（智能合并：有ZIP直接下载，否则自动打包所有文件） */
  download: async (id: number) => {
    return await request.download({ url: `/aiagent/ai-agent/download?id=${id}` })
  },

  /** 下载解析结果 ZIP 文件（兼容接口，已统一为智能合并下载） */
  downloadZip: async (id: number) => {
    return await request.download({ url: `/aiagent/ai-agent/download-zip?id=${id}` })
  },

  /** 下载解析结果 Markdown 文件（兼容接口，已统一为智能合并下载） */
  downloadMd: async (id: number) => {
    return await request.download({ url: `/aiagent/ai-agent/download-md?id=${id}` })
  },

  /** 下载解析结果 JSON 文件（兼容接口，已统一为智能合并下载） */
  downloadJson: async (id: number) => {
    return await request.download({ url: `/aiagent/ai-agent/download-json?id=${id}` })
  }
}