package cn.ccyy.mappingwisdom.module.aiagent.service.difyapp;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.difyapp.DifyAppDO;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import cn.ccyy.mappingwisdom.framework.common.util.object.BeanUtils;

import cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.difyapp.DifyAppMapper;

import static cn.ccyy.mappingwisdom.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.ccyy.mappingwisdom.framework.common.util.collection.CollectionUtils.convertList;
import static cn.ccyy.mappingwisdom.framework.common.util.collection.CollectionUtils.diffList;
import static cn.ccyy.mappingwisdom.module.aiagent.enums.ErrorCodeConstants.*;

/**
 * Dify应用管理 Service 实现类
 */
@Service
@Validated
public class DifyAppServiceImpl implements DifyAppService {

    @Resource
    private DifyAppMapper difyAppMapper;

    @Override
    public Long createDifyApp(DifyAppSaveReqVO createReqVO) {
        // 插入
        DifyAppDO difyApp = BeanUtils.toBean(createReqVO, DifyAppDO.class);
        difyAppMapper.insert(difyApp);
        // 返回
        return difyApp.getId();
    }

    @Override
    public void updateDifyApp(DifyAppSaveReqVO updateReqVO) {
        // 校验存在
        validateDifyAppExists(updateReqVO.getId());
        // 更新
        DifyAppDO updateObj = BeanUtils.toBean(updateReqVO, DifyAppDO.class);
        difyAppMapper.updateById(updateObj);
    }

    @Override
    public void deleteDifyApp(Long id) {
        // 校验存在
        validateDifyAppExists(id);
        // 删除
        difyAppMapper.deleteById(id);
    }

    @Override
    public void deleteDifyAppListByIds(List<Long> ids) {
        // 删除
        difyAppMapper.deleteByIds(ids);
    }

    private void validateDifyAppExists(Long id) {
        if (difyAppMapper.selectById(id) == null) {
            throw exception(DIFY_APP_NOT_EXISTS);
        }
    }

    @Override
    public DifyAppDO getDifyApp(Long id) {
        return difyAppMapper.selectById(id);
    }

    @Override
    public PageResult<DifyAppDO> getDifyAppPage(DifyAppPageReqVO pageReqVO) {
        return difyAppMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DifyAppDO> getHomeDifyAppList() {
        return difyAppMapper.selectHomeList();
    }

}
