export type WorkplaceTotal = {
  project: number
  access: number
  todo: number
}

// Project 类型扩展了 ServiceEntry 的所有字段，用于首页展示
export type Project = {
  // 基础信息
  id?: number
  name: string
  code?: string
  category?: string
  icon: string
  description: string
  enabled?: boolean
  visibleRoles?: string
  sortOrder?: number
  type?: string

  // 行为相关
  targetUrl: string
  openIn?: string
  routePath: string
  apiEndpoint: string
  apiMethod: string
  apiDefaultParams: string
  successBehavior?: string
  successTarget: string
  extConfig: string

  // 兼容旧字段（从 extConfig 解析）
  message?: string
  personal?: string
  time?: Date | number | string
  color?: string
}

export type Notice = {
  title: string
  type: string
  keys: string[]
  date: Date | number | string
}

export type Shortcut = {
  name: string
  icon: string
  url: string
  color: string
}

export type RadarData = {
  personal: number
  team: number
  max: number
  name: string
}
export type AnalysisTotalTypes = {
  users: number
  messages: number
  moneys: number
  shoppings: number
}

export type UserAccessSource = {
  value: number
  name: string
}

export type WeeklyUserActivity = {
  value: number
  name: string
}

export type MonthlySales = {
  name: string
  estimate: number
  actual: number
}

// Dify 应用类型
export type DifyApp = {
  id: number
  name: string
  category: string
  type: number
  url: string
  embedCode: string
  description: string
  icon: string
  sort: number
  status: number
  showOnHome: number
  remark: string
}
