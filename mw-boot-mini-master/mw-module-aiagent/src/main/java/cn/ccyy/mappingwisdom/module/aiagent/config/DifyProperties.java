package cn.ccyy.mappingwisdom.module.aiagent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Dify AI 服务配置类
 *
 * @author 超级管理员
 */
@ConfigurationProperties(prefix = "dify")
@Data
public class DifyProperties {

    /**
     * Dify API 地址
     */
    private String apiUrl;

    /**
     * Dify API Key
     */
    private String apiKey;

    /**
     * Dify 基础地址（前端跳转用）
     */
    private String baseUrl;

}