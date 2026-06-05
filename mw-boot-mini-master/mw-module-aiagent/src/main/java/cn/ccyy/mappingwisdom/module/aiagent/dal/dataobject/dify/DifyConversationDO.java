package cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.dify;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Dify 对话会话实体类
 * 存储本地管理的 Dify 对话会话映射信息
 */
@Data
@TableName("ai_dify_conversation")
public class DifyConversationDO {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Dify 会话外部ID
     */
    private String externalId;

    /**
     * Dify 应用ID
     */
    private String appId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 会话摘要
     */
    private String summary;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新者
     */
    private String updater;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除
     */
    private Boolean deleted;

    /**
     * 租户ID
     */
    private Long tenantId;
}
