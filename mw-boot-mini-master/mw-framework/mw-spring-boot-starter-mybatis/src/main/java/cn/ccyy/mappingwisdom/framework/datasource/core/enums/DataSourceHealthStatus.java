package cn.ccyy.mappingwisdom.framework.datasource.core.enums;

/**
 * 数据源健康状态枚举
 *
 * @author mappingwisdom
 */
public enum DataSourceHealthStatus {

    /**
     * 健康 - 数据源可用
     */
    HEALTHY,

    /**
     * 不健康 - 数据源不可用
     */
    UNHEALTHY,

    /**
     * 未知 - 尚未检测
     */
    UNKNOWN

}
