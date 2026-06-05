package cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.dify;

import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.dify.DifyConversationDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * Dify 对话会话 Mapper
 */
@Mapper
public interface DifyConversationMapper extends BaseMapper<DifyConversationDO> {
}
