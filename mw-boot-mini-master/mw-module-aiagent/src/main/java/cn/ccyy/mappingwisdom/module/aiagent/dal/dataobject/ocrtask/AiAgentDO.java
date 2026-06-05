package cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ocrtask;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.ccyy.mappingwisdom.framework.mybatis.core.dataobject.BaseDO;

/**
 * ocr文档解析任务 DO
 *
 * @author 超级管理员
 */
@TableName("document_task")
@KeySequence("document_task_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAgentDO extends BaseDO {

    /**
     * 任务ID
     */
    @TableId
    private Long id;
    /**
     * 原始文件名
     */
    private String fileName;
    /**
     * 上传文件路径
     */
    private String filePath;
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    /**
     * 文件类型（pdf/png/jpg等）
     */
    private String fileType;
    /**
     * 解析结果JSON路径
     */
    private String resultJsonPath;
    /**
     * 解析结果Markdown路径
     */
    private String resultMdPath;
    /**
     * 解析结果 ZIP 路径
     */
    private String resultZipPath;
    /**
     * 任务状态（0=待处理，1=处理中，2=解析成功，3=解析失败）
     */
    private Integer status;
    /**
     * 操作用户ID
     */
    private Long userId;
    /**
     * 错误信息
     */
    private String errorMsg;
    /**
     * 解析开始时间
     */
    private LocalDateTime startTime;
    /**
     * 解析完成时间
     */
    private LocalDateTime finishTime;


}