package cn.ccyy.mappingwisdom.module.aiagent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * RagFlow AI 服务配置类
 *
 * @author 超级管理员
 */
@ConfigurationProperties(prefix = "ragflow")
@Data
public class RagFlowProperties {

    /**
     * RagFlow API 地址
     */
    private String apiUrl;

    /**
     * RagFlow API Key
     */
    private String apiKey;

    /**
     * RagFlow 基础地址（前端跳转用）
     */
    private String baseUrl;

}
