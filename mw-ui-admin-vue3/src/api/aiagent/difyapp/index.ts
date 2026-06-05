import request from '@/config/axios'

/** Dify应用管理信息 */
export interface DifyApp {
  id: number // ID
  name?: string // 应用名称
  category: string // 分类
  type: number // 应用类型
  url: string // URL地址
  embedCode: string // 嵌入代码
  description: string // 描述
  icon: string // 图标
  sort: number // 排序
  status?: number // 状态
  showOnHome?: number // 是否首页展示
  remark: string // 备注
}

// Dify应用管理 API
export const DifyAppApi = {
  // 查询Dify应用管理分页
  getDifyAppPage: async (params: any) => {
    return await request.get({ url: `/aiagent/dify-app/page`, params })
  },

  // 查询Dify应用管理详情
  getDifyApp: async (id: number) => {
    return await request.get({ url: `/aiagent/dify-app/get?id=` + id })
  },

  // 新增Dify应用管理
  createDifyApp: async (data: DifyApp) => {
    return await request.post({ url: `/aiagent/dify-app/create`, data })
  },

  // 修改Dify应用管理
  updateDifyApp: async (data: DifyApp) => {
    return await request.put({ url: `/aiagent/dify-app/update`, data })
  },

  // 删除Dify应用管理
  deleteDifyApp: async (id: number) => {
    return await request.delete({ url: `/aiagent/dify-app/delete?id=` + id })
  },

  /** 批量删除Dify应用管理 */
  deleteDifyAppList: async (ids: number[]) => {
    return await request.delete({ url: `/aiagent/dify-app/delete-list?ids=${ids.join(',')}` })
  },

  // 导出Dify应用管理 Excel
  exportDifyApp: async (params) => {
    return await request.download({ url: `/aiagent/dify-app/export-excel`, params })
  },

  // 获取首页展示的 Dify 应用列表
  getHomeList: async () => {
    return await request.get({ url: `/aiagent/dify-app/home-list` })
  }

}
