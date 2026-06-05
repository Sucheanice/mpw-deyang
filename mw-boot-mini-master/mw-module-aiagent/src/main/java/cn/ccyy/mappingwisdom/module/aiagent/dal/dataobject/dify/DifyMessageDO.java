package cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.dify;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Dify 消息实体类
 * 存储本地管理的 Dify 对话消息映射信息
 */
@Data
@TableName("ai_dify_message")
public class DifyMessageDO {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Dify 消息外部ID
     */
    private String externalId;

    /**
     * 所属会话ID
     */
    private Long conversationId;

    /**
     * 角色：user/assistant/system
     */
    private String role;

    /**
     * 消息内容
     */
    private String content;

    /**
     * Token 数量
     */
    private Integer tokens;

    /**
     * 反馈评分
     */
    private String feedbackRating;

    /**
     * 反馈内容
     */
    private String feedbackContent;

    /**
     * 创建者
     */
    private String creator;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 是否删除
     */
    private Boolean deleted;

    /**
     * 租户ID
     */
    private Long tenantId;
}
