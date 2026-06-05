package cn.ccyy.mappingwisdom.framework.datasource.core.registry;

import cn.ccyy.mappingwisdom.framework.datasource.core.dto.DataSourceHealthInfo;
import cn.ccyy.mappingwisdom.framework.datasource.core.enums.DataSourceHealthStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据源健康状态注册中心
 * <p>
 * 维护各外部数据源的健康状态，提供状态查询接口
 *
 * @author mappingwisdom
 */
@Component
@Slf4j
public class DataSourceHealthRegistry {

    /**
     * 数据源名称 -> 健康信息
     */
    private final Map<String, DataSourceHealthInfo> healthMap = new ConcurrentHashMap<>();

    /**
     * 注册数据源健康信息
     *
     * @param name         数据源名称
     * @param status       健康状态
     * @param errorMessage 错误信息（如有）
     */
    public void register(String name, DataSourceHealthStatus status, String errorMessage) {
        DataSourceHealthInfo existingInfo = healthMap.get(name);
        int failCount = existingInfo != null ? existingInfo.getFailCount() : 0;
        
        // 如果之前是健康的，现在变不健康，failCount 从 1 开始
        // 如果之前就不健康，继续累加
        if (status == DataSourceHealthStatus.UNHEALTHY) {
            if (existingInfo == null || existingInfo.getStatus() == DataSourceHealthStatus.HEALTHY) {
                failCount = 1;
            } else {
                failCount++;
            }
        } else {
            // 状态恢复健康时，重置失败计数
            failCount = 0;
        }

        DataSourceHealthInfo healthInfo = DataSourceHealthInfo.builder()
                .name(name)
                .status(status)
                .lastCheckTime(LocalDateTime.now())
                .errorMessage(errorMessage)
                .failCount(failCount)
                .build();

        healthMap.put(name, healthInfo);
        log.debug("[DataSourceHealthRegistry] 数据源 {} 状态更新为 {}", name, status);
    }

    /**
     * 初始化数据源的初始状态为 UNKNOWN
     *
     * @param name 数据源名称
     */
    public void initUnknown(String name) {
        if (!healthMap.containsKey(name)) {
            DataSourceHealthInfo healthInfo = DataSourceHealthInfo.builder()
                    .name(name)
                    .status(DataSourceHealthStatus.UNKNOWN)
                    .lastCheckTime(null)
                    .errorMessage(null)
                    .failCount(0)
                    .build();
            healthMap.put(name, healthInfo);
        }
    }

    /**
     * 获取数据源健康状态
     *
     * @param name 数据源名称
     * @return 健康状态
     */
    public DataSourceHealthStatus getStatus(String name) {
        DataSourceHealthInfo info = healthMap.get(name);
        return info != null ? info.getStatus() : DataSourceHealthStatus.UNKNOWN;
    }

    /**
     * 获取数据源健康信息
     *
     * @param name 数据源名称
     * @return 健康信息
     */
    public DataSourceHealthInfo getHealthInfo(String name) {
        return healthMap.get(name);
    }

    /**
     * 获取所有数据源健康信息
     *
     * @return 健康信息 Map
     */
    public Map<String, DataSourceHealthInfo> getAllHealthInfo() {
        return Collections.unmodifiableMap(healthMap);
    }

    /**
     * 获取所有数据源健康信息列表
     *
     * @return 健康信息列表
     */
    public List<DataSourceHealthInfo> getAllHealthInfoList() {
        return List.copyOf(healthMap.values());
    }

    /**
     * 检查数据源是否可用（健康）
     *
     * @param name 数据源名称
     * @return 是否可用
     */
    public boolean isHealthy(String name) {
        return getStatus(name) == DataSourceHealthStatus.HEALTHY;
    }

    /**
     * 检查数据源是否已知存在（至少检测过一次）
     *
     * @param name 数据源名称
     * @return 是否已知
     */
    public boolean isKnown(String name) {
        return healthMap.containsKey(name);
    }

}
