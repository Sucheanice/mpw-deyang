package cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.ocrtask;

import java.util.*;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.ccyy.mappingwisdom.framework.mybatis.core.mapper.BaseMapperX;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ocrtask.AiAgentDO;
import org.apache.ibatis.annotations.Mapper;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo.*;

/**
 * ocr文档解析任务 Mapper
 *
 * @author 超级管理员
 */
@Mapper
public interface AiAgentMapper extends BaseMapperX<AiAgentDO> {

    default PageResult<AiAgentDO> selectPage(AiAgentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AiAgentDO>()
                .likeIfPresent(AiAgentDO::getFileName, reqVO.getFileName())
                .eqIfPresent(AiAgentDO::getFilePath, reqVO.getFilePath())
                .eqIfPresent(AiAgentDO::getFileSize, reqVO.getFileSize())
                .eqIfPresent(AiAgentDO::getFileType, reqVO.getFileType())
                .eqIfPresent(AiAgentDO::getResultJsonPath, reqVO.getResultJsonPath())
                .eqIfPresent(AiAgentDO::getResultMdPath, reqVO.getResultMdPath())
                .eqIfPresent(AiAgentDO::getStatus, reqVO.getStatus())
                .eqIfPresent(AiAgentDO::getUserId, reqVO.getUserId())
                .eqIfPresent(AiAgentDO::getErrorMsg, reqVO.getErrorMsg())
                .betweenIfPresent(AiAgentDO::getStartTime, reqVO.getStartTime())
                .betweenIfPresent(AiAgentDO::getFinishTime, reqVO.getFinishTime())
                .betweenIfPresent(AiAgentDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(AiAgentDO::getId));
    }

}