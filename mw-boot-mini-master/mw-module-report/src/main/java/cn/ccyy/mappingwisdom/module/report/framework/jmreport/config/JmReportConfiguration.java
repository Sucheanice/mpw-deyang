package cn.ccyy.mappingwisdom.module.report.framework.jmreport.config;

import cn.ccyy.mappingwisdom.framework.security.config.SecurityProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 积木报表的配置类
 *
 * @author 芋道源码
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(basePackages = "org.jeecg.modules.jmreport")
public class JmReportConfiguration {

    // 积木报表的基础配置已通过依赖自动加载

}