package cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.dify;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Dify 文档实体类
 * 存储本地管理的 Dify 文档映射信息
 */
@Data
@TableName("ai_dify_document")
public class DifyDocumentDO {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属知识库ID
     */
    private Long datasetId;

    /**
     * Dify 文档外部ID
     */
    private String externalId;

    /**
     * 文档名称
     */
    private String name;

    /**
     * 文件大小（字节）
     */
    private Long size;

    /**
     * 索引状态：pending/indexing/completed/failed
     */
    private String status;

    /**
     * Token 数量
     */
    private Integer tokenCount;

    /**
     * 分块数量
     */
    private Integer chunkCount;

    /**
     * 文件存储路径
     */
    private String filePath;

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
