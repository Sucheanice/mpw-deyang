package cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * RagFlow Dialog Extension 实体类
 * 用于关联 Dialog 和业务类型
 */
@Data
@TableName("dialog_extension")
public class DialogExtensionDO {

    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * Dialog 类型：1=Chat, 2=CostAccounting
     */
    private Integer dialogType;

    /**
     * Dialog ID（关联 dialog 表的主键）
     */
    private String dialogId;
}
