package cn.ccyy.mappingwisdom.module.aiagent.service.difyapp;

import java.util.*;
import javax.validation.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.difyapp.DifyAppDO;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;

/**
 * Dify应用管理 Service 接口
 */
public interface DifyAppService {

    /**
     * 创建Dify应用管理
     */
    Long createDifyApp(@Valid DifyAppSaveReqVO createReqVO);

    /**
     * 更新Dify应用管理
     */
    void updateDifyApp(@Valid DifyAppSaveReqVO updateReqVO);

    /**
     * 删除Dify应用管理
     */
    void deleteDifyApp(Long id);

    /**
     * 批量删除Dify应用管理
     */
    void deleteDifyAppListByIds(List<Long> ids);

    /**
     * 获得Dify应用管理
     */
    DifyAppDO getDifyApp(Long id);

    /**
     * 获得Dify应用管理分页
     */
    PageResult<DifyAppDO> getDifyAppPage(DifyAppPageReqVO pageReqVO);

    /**
     * 获取首页展示的Dify应用列表（status=1 且 show_on_home=1）
     */
    List<DifyAppDO> getHomeDifyAppList();

}
