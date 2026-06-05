import request from '@/config/axios'
import type { Dayjs } from 'dayjs';

/** 系统服务入口表（前端服务卡片/按钮）信息 */
export interface ServiceEntry {
          id: number; // ID
          name?: string; // 服务名称
          code?: string; // 内部编码
          category: string; // 服务分类
          icon: string; // 图标URL或图标类名
          description: string; // 描述
          enabled?: boolean; // 是否启用
          visibleRoles: string; // 可见角色
          sortOrder: number; // 排序号
          type?: string; // 服务行为类别
          targetUrl: string; // 外部URL
          openIn?: string; // 打开方式
          routePath: string; // 前端路由
          apiEndpoint: string; // 后端接口路径
          apiMethod: string; // HTTP方法
          apiDefaultParams: string; // 默认请求参数
          successBehavior?: string; // 成功行为
          successTarget: string; // 成功后跳转目标
          extConfig: string; // 扩展配置JSON
  }

// 系统服务入口表（前端服务卡片/按钮） API
export const ServiceEntryApi = {
  // 查询系统服务入口表（前端服务卡片/按钮）分页
  getServiceEntryPage: async (params: any) => {
    return await request.get({ url: `/system/service-entry/page`, params })
  },

  // 查询系统服务入口表（前端服务卡片/按钮）详情
  getServiceEntry: async (id: number) => {
    return await request.get({ url: `/system/service-entry/get?id=` + id })
  },

  // 新增系统服务入口表（前端服务卡片/按钮）
  createServiceEntry: async (data: ServiceEntry) => {
    return await request.post({ url: `/system/service-entry/create`, data })
  },

  // 修改系统服务入口表（前端服务卡片/按钮）
  updateServiceEntry: async (data: ServiceEntry) => {
    return await request.put({ url: `/system/service-entry/update`, data })
  },

  // 删除系统服务入口表（前端服务卡片/按钮）
  deleteServiceEntry: async (id: number) => {
    return await request.delete({ url: `/system/service-entry/delete?id=` + id })
  },

  /** 批量删除系统服务入口表（前端服务卡片/按钮） */
  deleteServiceEntryList: async (ids: number[]) => {
    return await request.delete({ url: `/system/service-entry/delete-list?ids=${ids.join(',')}` })
  },

  // 导出系统服务入口表（前端服务卡片/按钮） Excel
  exportServiceEntry: async (params) => {
    return await request.download({ url: `/system/service-entry/export-excel`, params })
  }
}