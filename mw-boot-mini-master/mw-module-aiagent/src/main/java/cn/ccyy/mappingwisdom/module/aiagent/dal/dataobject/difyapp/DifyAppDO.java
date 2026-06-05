package cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.difyapp;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.ccyy.mappingwisdom.framework.mybatis.core.dataobject.BaseDO;

/**
 * Dify应用管理 DO
 */
@TableName("system_dify_app")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DifyAppDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;

    /**
     * 应用名称
     */
    private String name;

    /**
     * 分类
     */
    private String category;

    /**
     * 应用类型
     */
    private Integer type;

    /**
     * URL地址
     */
    private String url;

    /**
     * 嵌入代码
     */
    private String embedCode;

    /**
     * 描述
     */
    private String description;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 是否首页展示
     */
    private Integer showOnHome;

    /**
     * 备注
     */
    private String remark;

}
