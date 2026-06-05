package cn.ccyy.mappingwisdom.module.system.dal.dataobject.serviceentry;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.ccyy.mappingwisdom.framework.mybatis.core.dataobject.BaseDO;

/**
 * 系统服务入口表（前端服务卡片/按钮） DO
 *
 * @author 超级管理员
 */
@TableName("system_service_entry")
@KeySequence("system_service_entry_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceEntryDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 服务名称
     */
    private String name;
    /**
     * 内部编码
     */
    private String code;
    /**
     * 服务分类
     */
    private String category;
    /**
     * 图标URL或图标类名
     */
    private String icon;
    /**
     * 描述
     */
    private String description;
    /**
     * 是否启用
     *
     * 枚举 {@link TODO common_status 对应的类}
     */
    private Boolean enabled;
    /**
     * 可见角色
     */
    private String visibleRoles;
    /**
     * 排序号
     */
    private Integer sortOrder;
    /**
     * 服务行为类别
     *
     * 枚举 {@link TODO system_service_entry_type 对应的类}
     */
    private String type;
    /**
     * 外部URL
     */
    private String targetUrl;
    /**
     * 打开方式
     *
     * 枚举 {@link TODO system_service_entry_openin 对应的类}
     */
    private String openIn;
    /**
     * 前端路由
     */
    private String routePath;
    /**
     * 后端接口路径
     */
    private String apiEndpoint;
    /**
     * HTTP方法
     */
    private String apiMethod;
    /**
     * 默认请求参数
     */
    private String apiDefaultParams;
    /**
     * 成功行为
     *
     * 枚举 {@link TODO system_service_entry_success_behavior 对应的类}
     */
    private String successBehavior;
    /**
     * 成功后跳转目标
     */
    private String successTarget;
    /**
     * 扩展配置JSON
     */
    private String extConfig;


}