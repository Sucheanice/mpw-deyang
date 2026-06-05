package cn.ccyy.mappingwisdom.module.aiagent.util;

import java.util.regex.Pattern;

/**
 * LaTeX 表达式清理工具
 * 用于将 AI 返回的 LaTeX 格式内容转换为普通文本格式
 *
 * @author 超级管理员
 */
public class LaTeXCleaner {

    // 匹配 $...$ 包裹的内容
    private static final Pattern DOLLAR_PATTERN = Pattern.compile("\\$([^$]*)\\$");

    // 匹配 {\sim}
    private static final Pattern BRACE_TILDE_PATTERN = Pattern.compile("\\{\\\\sim\\}");

    // 匹配 \sim（不在大括号中）
    private static final Pattern TILDE_PATTERN = Pattern.compile("\\\\sim");

    // 匹配 \mathrm{...}
    private static final Pattern MATHRM_PATTERN = Pattern.compile("\\\\mathrm\\{([^}]*)\\}");

    // 匹配 \ (反斜杠加空格)
    private static final Pattern BACKSLASH_SPACE_PATTERN = Pattern.compile("\\\\ ");

    // 匹配连续多个空格
    private static final Pattern MULTI_SPACE_PATTERN = Pattern.compile(" {2,}");

    /**
     * 清理 LaTeX 表达式，将数学格式转换为可读文本
     *
     * @param input 包含 LaTeX 表达式的输入文本
     * @return 清理后的普通文本
     */
    public static String clean(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        String result = input;

        // 1. 移除 $...$ 包裹符号
        result = DOLLAR_PATTERN.matcher(result).replaceAll("$1");

        // 2. 将 ~ (非断行空格) 转换为普通空格
        result = result.replace("~", " ");

        // 3. 将 {\sim} 转换为 – (en-dash)
        result = BRACE_TILDE_PATTERN.matcher(result).replaceAll("–");

        // 4. 将 \sim 转换为 – (en-dash)
        result = TILDE_PATTERN.matcher(result).replaceAll("–");

        // 5. 移除 \mathrm{...} 但保留内容
        result = MATHRM_PATTERN.matcher(result).replaceAll("$1");

        // 6. 将反斜杠加空格 (\ ) 转换为普通空格
        result = BACKSLASH_SPACE_PATTERN.matcher(result).replaceAll(" ");

        // 7. 清理多余的空格
        result = MULTI_SPACE_PATTERN.matcher(result).replaceAll(" ");

        return result.trim();
    }
}
