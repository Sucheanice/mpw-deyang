package cn.ccyy.mappingwisdom.module.aiagent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Neo4j 图数据库配置类
 *
 * @author 超级管理员
 */
@ConfigurationProperties(prefix = "neo4j")
@Data
public class Neo4jProperties {

    /**
     * Neo4j API 地址
     * 例如: http://10.62.11.15:7474
     */
    private String apiUrl;

    /**
     * Neo4j 用户名
     */
    private String username;

    /**
     * Neo4j 密码
     */
    private String password;

    /**
     * Neo4j 数据库名称（可选，默认为 neo4j）
     */
    private String database = "neo4j";

}
