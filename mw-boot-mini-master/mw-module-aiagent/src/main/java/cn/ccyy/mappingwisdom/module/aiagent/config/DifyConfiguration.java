package cn.ccyy.mappingwisdom.module.aiagent.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Dify 配置类
 *
 * @author 超级管理员
 */
@Configuration
@EnableConfigurationProperties(DifyProperties.class)
public class DifyConfiguration {
}