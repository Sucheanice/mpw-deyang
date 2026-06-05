package cn.ccyy.mappingwisdom.framework.datasource.core.dto;

import cn.ccyy.mappingwisdom.framework.datasource.core.enums.DataSourceHealthStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 数据源健康状态信息 DTO
 *
 * @author mappingwisdom
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataSourceHealthInfo {

    /**
     * 数据源名称
     */
    private String name;

    /**
     * 健康状态
     */
    private DataSourceHealthStatus status;

    /**
     * 最后检测时间
     */
    private LocalDateTime lastCheckTime;

    /**
     * 错误信息（如有）
     */
    private String errorMessage;

    /**
     * 连续失败次数
     */
    private int failCount;

}
