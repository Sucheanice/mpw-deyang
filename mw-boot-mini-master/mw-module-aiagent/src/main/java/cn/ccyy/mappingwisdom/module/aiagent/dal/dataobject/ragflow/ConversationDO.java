package cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * RagFlow conversation 表对应的实体类
 * 存储用户与 AI 助手的对话会话记录
 */
@Data
@TableName("conversation")
public class ConversationDO {

    /**
     * 会话ID（对应 RagFlow 的 session_id）
     */
    @TableId(type = IdType.INPUT)
    private String id;

    /**
     * 创建时间（Unix 时间戳，秒）
     */
    private Long createTime;

    /**
     * 创建日期
     */
    private LocalDateTime createDate;

    /**
     * 更新时间（Unix 时间戳，秒）
     */
    private Long updateTime;

    /**
     * 更新日期
     */
    private LocalDateTime updateDate;

    /**
     * Dialog ID（对应 RagFlow 的 chat_id / 助手ID）
     */
    private String dialogId;

    /**
     * 会话名称（取自用户第一条消息）
     */
    private String name;

    /**
     * 消息历史（JSON 格式存储）
     * 格式: [{"role": "user", "content": "xxx", "created_at": 1234567890}, {"role": "assistant", "content": "xxx", "created_at": 1234567890}]
     */
    private String message;

    /**
     * 引用信息（JSON 格式存储）
     */
    private String reference;

    /**
     * 用户ID
     */
    private String userId;
}
