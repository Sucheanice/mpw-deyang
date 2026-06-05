package cn.ccyy.mappingwisdom.module.aiagent.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Neo4j 配置启用类
 *
 * @author 超级管理员
 */
@Configuration
@EnableConfigurationProperties(Neo4jProperties.class)
public class Neo4jConfiguration {
}
