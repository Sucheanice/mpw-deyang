/**
 * 科学计数法格式化工具
 * 将指数表示（如 1.5e-3、2.3×10^5）转换为更友好的显示格式
 */

/**
 * 判断数字是否应以科学计数法形式显示
 * - 如果数字太小（绝对值 < 0.000001 且非零），用科学计数法
 * - 如果数字太大（绝对值 >= 1e6），用科学计数法
 * - 其他情况用小数形式
 */
function shouldUseScientific(value: number): boolean {
  const abs = Math.abs(value)
  // 改为 0.01，小数点后超过2位就显示为科学计数法
  return abs !== 0 && abs < 0.01
}

/**
 * 将单个数字转换为友好格式
 * @param value 数字值
 * @param forceScientific 强制使用科学计数法（用于指数形式输入）
 */
function formatNumber(value: number, forceScientific: boolean = false): string {
  // 处理无效值
  if (!isFinite(value)) return String(value)

  // 处理零
  if (value === 0) return '0'

  const abs = Math.abs(value)
  const sign = value < 0 ? '-' : ''

  // 如果强制使用科学计数法，或者数值太小/太大
  if (forceScientific || shouldUseScientific(abs)) {
    // 使用 toExponential 获取科学计数法表示
    const exp = abs.toExponential()
    const [mantissa, expStr] = exp.split('e')
    const exponent = parseInt(expStr, 10)

    // 格式化尾数（小数点后最多保留2位，去除无意义的尾零）
    const normalizedMantissa = parseFloat(mantissa).toFixed(2).replace(/\.?0+$/, '')

    return `${sign}${normalizedMantissa}×10${formatSuperscript(exponent)}`
  }

  // 普通数字，根据大小选择合适的小数位数
  if (abs >= 1000) {
    return `${sign}${parseFloat(abs.toPrecision(6)).toString()}`
  } else if (abs >= 1) {
    return `${sign}${parseFloat(abs.toFixed(4)).toString()}`
  } else {
    return `${sign}${parseFloat(abs.toFixed(6)).toString()}`
  }
}

/**
 * 将数字转换为上标形式
 */
function formatSuperscript(num: number): string {
  const superscriptMap: Record<string, string> = {
    '-': '⁻', '0': '⁰', '1': '¹', '2': '²', '3': '³', '4': '⁴',
    '5': '⁵', '6': '⁶', '7': '⁷', '8': '⁸', '9': '⁹'
  }
  return String(num).split('').map(ch => superscriptMap[ch] || ch).join('')
}

/**
 * 格式化文本中的科学计数法
 * 支持的格式：
 * - 纯小数：0.015, -0.020（超过2位小数自动转）
 * - 小数指数：1.5e-3, 2.3E+5, 1e10
 * - 乘方形式：3×10^5, 1.5×10^-3, 2.5*10^6
 * @param text 输入文本
 * @returns 格式化后的文本
 */
export function formatScientificNotation(text: string): string {
  if (!text) return text

  // 模式0：纯小数（小数点后2-6位，且绝对值 < 0.01）
  // 例如: 0.015 → 1.5×10⁻², 0.020 → 2×10⁻²
  // 排除日期（如 2024.01.15）、版本号（如 v1.23）、IP地址等
  text = text.replace(/-?\d+\.\d{2,6}\b/g, (match) => {
    const num = parseFloat(match)
    if (isNaN(num) || !shouldUseScientific(Math.abs(num))) return match
    return formatNumber(num, true)
  })

  // 模式1：小数指数形式  (e/E)  (符号) (数字)
  // 例如: 1.5e-3, 2.3E+5, 1e10, -3.14e-5
  text = text.replace(/(-?\d+\.?\d*)[eE]([+-]?\d+)/g, (match, mantissa, exponent) => {
    const num = parseFloat(match)
    if (isNaN(num)) return match
    return formatNumber(num, true)
  })

  // 模式2：乘方形式   (×10^) (符号) (数字)
  // 例如: 1.5×10^5, 2×10^-3, 3.14×10^12
  // 也兼容 * 符号和 _ 下标: 1.5*10^5, 1.5×10_5
  text = text.replace(/(-?\d+\.?\d*)\s*[×x*]\s*10\s*[\^_]?\s*([+-]?\d+)/gi, (match, mantissa, exponent) => {
    const num = parseFloat(mantissa) * Math.pow(10, parseInt(exponent, 10))
    if (isNaN(num)) return match
    return formatNumber(num, true)
  })

  return text
}

export default formatScientificNotation
