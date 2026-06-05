package cn.ccyy.mappingwisdom.module.system.service.serviceentry;

import java.util.*;
import javax.validation.*;
import cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry.vo.*;
import cn.ccyy.mappingwisdom.module.system.dal.dataobject.serviceentry.ServiceEntryDO;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;

/**
 * 系统服务入口表（前端服务卡片/按钮） Service 接口
 *
 * @author 超级管理员
 */
public interface ServiceEntryService {

    /**
     * 创建系统服务入口表（前端服务卡片/按钮）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createServiceEntry(@Valid ServiceEntrySaveReqVO createReqVO);

    /**
     * 更新系统服务入口表（前端服务卡片/按钮）
     *
     * @param updateReqVO 更新信息
     */
    void updateServiceEntry(@Valid ServiceEntrySaveReqVO updateReqVO);

    /**
     * 删除系统服务入口表（前端服务卡片/按钮）
     *
     * @param id 编号
     */
    void deleteServiceEntry(Long id);

    /**
    * 批量删除系统服务入口表（前端服务卡片/按钮）
    *
    * @param ids 编号
    */
    void deleteServiceEntryListByIds(List<Long> ids);

    /**
     * 获得系统服务入口表（前端服务卡片/按钮）
     *
     * @param id 编号
     * @return 系统服务入口表（前端服务卡片/按钮）
     */
    ServiceEntryDO getServiceEntry(Long id);

    /**
     * 获得系统服务入口表（前端服务卡片/按钮）分页
     *
     * @param pageReqVO 分页查询
     * @return 系统服务入口表（前端服务卡片/按钮）分页
     */
    PageResult<ServiceEntryDO> getServiceEntryPage(ServiceEntryPageReqVO pageReqVO);

}