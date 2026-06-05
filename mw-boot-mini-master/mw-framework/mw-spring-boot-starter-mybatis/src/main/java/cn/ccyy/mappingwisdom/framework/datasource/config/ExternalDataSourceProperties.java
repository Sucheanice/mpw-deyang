package cn.ccyy.mappingwisdom.framework.datasource.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

/**
 * 外部数据源健康检测配置属性
 *
 * @author mappingwisdom
 */
@Data
@ConfigurationProperties(prefix = "spring.datasource.dynamic.external")
public class ExternalDataSourceProperties {

    /**
     * 是否启用外部数据源健康检测
     */
    private boolean enabled = true;

    /**
     * 健康检测间隔时间，单位：毫秒
     */
    private int checkInterval = 30000;

    /**
     * 连接超时时间，单位：毫秒
     */
    private int connectTimeout = 5000;

    /**
     * 需要检测的外部数据源名称列表
     */
    private List<String> datasources = Arrays.asList("dify", "ragflow");

}
