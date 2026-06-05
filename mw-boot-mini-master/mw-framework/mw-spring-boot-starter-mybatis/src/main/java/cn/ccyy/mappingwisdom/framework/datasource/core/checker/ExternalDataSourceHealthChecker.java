package cn.ccyy.mappingwisdom.framework.datasource.core.checker;

import cn.ccyy.mappingwisdom.framework.datasource.config.ExternalDataSourceProperties;
import cn.ccyy.mappingwisdom.framework.datasource.core.enums.DataSourceHealthStatus;
import cn.ccyy.mappingwisdom.framework.datasource.core.registry.DataSourceHealthRegistry;
import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 外部数据源健康检测器
 * <p>
 * 定时检测外部数据源（Dify、RagFlow）的连通性，维护健康状态
 *
 * @author mappingwisdom
 */
@Component
@Slf4j
public class ExternalDataSourceHealthChecker implements ApplicationListener<ContextRefreshedEvent> {

    @Resource
    private ExternalDataSourceProperties properties;

    @Resource
    private DataSourceHealthRegistry registry;

    @Resource
    private DynamicDataSourceProperties dynamicDataSourceProperties;

    private DataSource dynamicDataSource;

    private volatile boolean initialized = false;
    private volatile boolean shuttingDown = false;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (event.getApplicationContext().getParent() == null) {
            // 只在根容器初始化时执行
            this.dynamicDataSource = event.getApplicationContext().getBean(DataSource.class);
            if (dynamicDataSource instanceof DynamicRoutingDataSource) {
                initialized = true;
                log.info("[ExternalDataSourceHealthChecker] 动态数据源初始化完成，开始首次健康检测");
                // 启动时执行一次检测
                checkAllAsync();
            } else {
                log.warn("[ExternalDataSourceHealthChecker] 数据源类型不是 DynamicRoutingDataSource，无法执行健康检测");
            }
        }
    }

    /**
     * 异步执行所有数据源的健康检测
     */
    public void checkAllAsync() {
        if (!properties.isEnabled()) {
            log.info("[ExternalDataSourceHealthChecker] 外部数据源健康检测已禁用");
            return;
        }

        ExecutorService executor = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "datasource-health-checker");
            t.setDaemon(true);
            return t;
        });

        executor.submit(() -> {
            try {
                // 等待一小段时间确保数据源完全初始化
                Thread.sleep(1000);
                checkAll();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("[ExternalDataSourceHealthChecker] 健康检测被中断");
            }
        });
    }

    /**
     * 检测所有配置的外部数据源
     */
    public void checkAll() {
        if (!properties.isEnabled()) {
            return;
        }

        List<String> datasources = properties.getDatasources();
        if (datasources == null || datasources.isEmpty()) {
            log.debug("[ExternalDataSourceHealthChecker] 未配置需要检测的数据源");
            return;
        }

        log.debug("[ExternalDataSourceHealthChecker] 开始检测 {} 个数据源", datasources.size());

        for (String dsName : datasources) {
            try {
                checkDataSource(dsName);
            } catch (Exception e) {
                log.error("[ExternalDataSourceHealthChecker] 检测数据源 {} 时发生异常", dsName, e);
                registry.register(dsName, DataSourceHealthStatus.UNHEALTHY, "检测异常: " + e.getMessage());
            }
        }

        log.debug("[ExternalDataSourceHealthChecker] 数据源健康检测完成");
    }

    /**
     * 检测单个数据源的连通性
     *
     * @param name 数据源名称
     */
    public void checkDataSource(String name) {
        if (dynamicDataSource == null || !(dynamicDataSource instanceof DynamicRoutingDataSource)) {
            registry.register(name, DataSourceHealthStatus.UNKNOWN, "数据源未初始化");
            return;
        }

        DynamicRoutingDataSource routingDataSource = (DynamicRoutingDataSource) dynamicDataSource;
        DataSource ds = routingDataSource.getDataSource(name);

        if (ds == null) {
            // 数据源不存在，可能配置了懒加载还未创建
            // 先尝试从配置中获取
            Map<String, DataSourceProperty> datasource = dynamicDataSourceProperties.getDatasource();
            if (datasource != null && datasource.containsKey(name)) {
                // 配置存在但未创建，标记为未知状态，等待下次检测
                registry.initUnknown(name);
                log.debug("[ExternalDataSourceHealthChecker] 数据源 {} 尚未创建，标记为 UNKNOWN", name);
            } else {
                // 配置不存在
                registry.register(name, DataSourceHealthStatus.UNKNOWN, "数据源配置不存在");
                log.warn("[ExternalDataSourceHealthChecker] 数据源 {} 配置不存在", name);
            }
            return;
        }

        // 执行连通性检测
        try (Connection conn = ds.getConnection()) {
            if (conn.isValid(properties.getConnectTimeout() / 1000)) {
                registry.register(name, DataSourceHealthStatus.HEALTHY, null);
                log.debug("[ExternalDataSourceHealthChecker] 数据源 {} 健康", name);
            } else {
                registry.register(name, DataSourceHealthStatus.UNHEALTHY, "连接无效");
                log.warn("[ExternalDataSourceHealthChecker] 数据源 {} 连接无效", name);
            }
        } catch (SQLException e) {
            registry.register(name, DataSourceHealthStatus.UNHEALTHY, e.getMessage());
            log.warn("[ExternalDataSourceHealthChecker] 数据源 {} 连通性检测失败: {}", name, e.getMessage());
        }
    }

    /**
     * 定时健康检测任务
     * 默认每 30 秒执行一次
     */
    @Scheduled(fixedDelayString = "${spring.datasource.dynamic.external.check-interval:30000}")
    public void scheduledHealthCheck() {
        if (shuttingDown || !initialized) {
            return;
        }
        checkAll();
    }

    /**
     * 手动触发一次健康检测
     *
     * @return 检测结果描述
     */
    public String triggerCheck() {
        checkAll();
        return "健康检测已完成";
    }

    /**
     * 关闭时停止定时任务
     */
    public void shutdown() {
        shuttingDown = true;
    }

}
