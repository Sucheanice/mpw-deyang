package cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.ragflow;

import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow.ConversationDO;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * RagFlow conversation 表 Mapper
 * 直接使用 RagFlow 数据库的 conversation 表
 *
 * @author 超级管理员
 */
@Mapper
@DS("ragflow")  // 指定使用 RagFlow 数据源
public interface ConversationMapper {

    /**
     * 插入会话记录
     */
    @Insert("INSERT INTO conversation (id, create_time, create_date, update_time, update_date, dialog_id, name, message, reference, user_id) " +
            "VALUES (#{id}, #{createTime}, #{createDate}, #{updateTime}, #{updateDate}, #{dialogId}, #{name}, #{message}, #{reference}, #{userId})")
    int insert(ConversationDO conversation);

    /**
     * 更新会话记录
     */
    @Update("<script>" +
            "UPDATE conversation " +
            "<set>" +
            "  <if test='name != null'>name = #{name},</if>" +
            "  <if test='updateTime != null'>update_time = #{updateTime},</if>" +
            "  <if test='updateDate != null'>update_date = #{updateDate},</if>" +
            "  <if test='message != null'>message = #{message},</if>" +
            "  <if test='reference != null'>reference = #{reference},</if>" +
            "  <if test='userId != null'>user_id = #{userId},</if>" +
            "</set>" +
            "WHERE id = #{id}" +
            "</script>")
    int updateById(ConversationDO conversation);

    /**
     * 根据ID查询会话
     */
    @Select("SELECT * FROM conversation WHERE id = #{id}")
    ConversationDO selectById(@Param("id") String id);

    /**
     * 根据用户ID和助手ID查询会话列表（按更新时间倒序）
     */
    @Select("SELECT * FROM conversation WHERE user_id = #{userId} AND dialog_id = #{dialogId} ORDER BY update_time DESC")
    List<ConversationDO> selectByUserIdAndDialogId(@Param("userId") String userId, @Param("dialogId") String dialogId);

    /**
     * 根据用户ID查询会话列表（按更新时间倒序）
     */
    @Select("SELECT * FROM conversation WHERE user_id = #{userId} ORDER BY update_time DESC")
    List<ConversationDO> selectByUserId(@Param("userId") String userId);

    /**
     * 删除会话
     */
    @Delete("DELETE FROM conversation WHERE id = #{id}")
    int deleteById(@Param("id") String id);

    /**
     * 查询用户某个助手的最新的N条会话
     */
    @Select("SELECT * FROM conversation WHERE user_id = #{userId} AND dialog_id = #{dialogId} ORDER BY update_time DESC LIMIT #{limit}")
    List<ConversationDO> selectRecentByUserIdAndDialogId(@Param("userId") String userId, @Param("dialogId") String dialogId, @Param("limit") int limit);
}
