package cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.difyapp;

import java.util.*;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.ccyy.mappingwisdom.framework.mybatis.core.mapper.BaseMapperX;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.difyapp.DifyAppDO;
import org.apache.ibatis.annotations.Mapper;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp.vo.*;

/**
 * Dify应用管理 Mapper
 */
@Mapper
public interface DifyAppMapper extends BaseMapperX<DifyAppDO> {

    default PageResult<DifyAppDO> selectPage(DifyAppPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DifyAppDO>()
                .likeIfPresent(DifyAppDO::getName, reqVO.getName())
                .eqIfPresent(DifyAppDO::getCategory, reqVO.getCategory())
                .eqIfPresent(DifyAppDO::getType, reqVO.getType())
                .eqIfPresent(DifyAppDO::getStatus, reqVO.getStatus())
                .orderByDesc(DifyAppDO::getId));
    }

    /**
     * 获取首页展示的 Dify 应用列表
     */
    default List<DifyAppDO> selectHomeList() {
        return selectList(new LambdaQueryWrapperX<DifyAppDO>()
                .eq(DifyAppDO::getStatus, 1)
                .eq(DifyAppDO::getShowOnHome, 1)
                .orderByAsc(DifyAppDO::getSort)
                .orderByDesc(DifyAppDO::getId));
    }

}
