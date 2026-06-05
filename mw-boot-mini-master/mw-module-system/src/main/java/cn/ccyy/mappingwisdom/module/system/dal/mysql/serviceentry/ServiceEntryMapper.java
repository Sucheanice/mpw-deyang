package cn.ccyy.mappingwisdom.module.system.dal.mysql.serviceentry;

import java.util.*;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.ccyy.mappingwisdom.framework.mybatis.core.mapper.BaseMapperX;
import cn.ccyy.mappingwisdom.module.system.dal.dataobject.serviceentry.ServiceEntryDO;
import org.apache.ibatis.annotations.Mapper;
import cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry.vo.*;

/**
 * 系统服务入口表（前端服务卡片/按钮） Mapper
 *
 * @author 超级管理员
 */
@Mapper
public interface ServiceEntryMapper extends BaseMapperX<ServiceEntryDO> {

    default PageResult<ServiceEntryDO> selectPage(ServiceEntryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ServiceEntryDO>()
                .likeIfPresent(ServiceEntryDO::getName, reqVO.getName())
                .eqIfPresent(ServiceEntryDO::getCategory, reqVO.getCategory())
                .eqIfPresent(ServiceEntryDO::getEnabled, reqVO.getEnabled())
                .eqIfPresent(ServiceEntryDO::getSortOrder, reqVO.getSortOrder())
                .betweenIfPresent(ServiceEntryDO::getCreateTime, reqVO.getCreateTime())
                .orderByAsc(ServiceEntryDO::getSortOrder)  // 按排序号升序排列
                .orderByDesc(ServiceEntryDO::getId));     // 同排序号时按ID倒序
    }

}