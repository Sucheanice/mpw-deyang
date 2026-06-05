package cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.ragflow;

import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow.DialogExtensionDO;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * RagFlow Dialog Extension Mapper
 *
 * @author 超级管理员
 */
@Mapper
@DS("ragflow")  // 指定使用 RagFlow 数据源
public interface DialogExtensionMapper {

    /**
     * 根据 dialog_type 查询 dialog_id 列表
     *
     * @param dialogType Dialog 类型
     * @return dialogId 列表
     */
    @Select("SELECT dialog_id FROM dialog_extension WHERE dialog_type = #{dialogType}")
    List<String> selectDialogIdsByType(@Param("dialogType") Integer dialogType);

}
