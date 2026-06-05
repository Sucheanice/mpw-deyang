/**
 * LaTeX 表达式清理工具
 * 将 AI 返回的 LaTeX 格式内容转换为普通文本格式
 */

/**
 * 清理 LaTeX 表达式，将数学格式转换为可读文本
 * @param input 包含 LaTeX 表达式的输入文本
 * @returns 清理后的普通文本
 */
export function cleanLatex(input: string): string {
  if (!input) return input

  let result = input

  // 1. 移除 $...$ 包裹符号（保留内容）
  result = result.replace(/\$([^$]*)\$/g, '$1')

  // 2. 将 ~ (非断行空格) 转换为普通空格
  result = result.replace(/~/g, ' ')

  // 3. 将 {\sim} 转换为 – (en-dash)
  result = result.replace(/\{\\sim\}/g, '–')

  // 4. 将 \sim 转换为 – (en-dash)
  result = result.replace(/\\sim/g, '–')

  // 5. 移除 \mathrm{...} 但保留内容
  result = result.replace(/\\mathrm\{([^}]*)\}/g, '$1')

  // 6. 将反斜杠加空格 (\ ) 转换为普通空格
  result = result.replace(/\\ /g, ' ')

  // 7. 清理多余的空格（连续多个空格变为一个）
  result = result.replace(/ {2,}/g, ' ')

  return result.trim()
}
