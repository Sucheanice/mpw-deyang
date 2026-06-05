package cn.ccyy.mappingwisdom.module.system.service.serviceentry;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry.vo.*;
import cn.ccyy.mappingwisdom.module.system.dal.dataobject.serviceentry.ServiceEntryDO;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import cn.ccyy.mappingwisdom.framework.common.util.object.BeanUtils;

import cn.ccyy.mappingwisdom.module.system.dal.mysql.serviceentry.ServiceEntryMapper;

import static cn.ccyy.mappingwisdom.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.ccyy.mappingwisdom.framework.common.util.collection.CollectionUtils.convertList;
import static cn.ccyy.mappingwisdom.framework.common.util.collection.CollectionUtils.diffList;
import static cn.ccyy.mappingwisdom.module.system.enums.ErrorCodeConstants.*;

/**
 * 系统服务入口表（前端服务卡片/按钮） Service 实现类
 *
 * @author 超级管理员
 */
@Service
@Validated
public class ServiceEntryServiceImpl implements ServiceEntryService {

    @Resource
    private ServiceEntryMapper serviceEntryMapper;

    @Override
    public Long createServiceEntry(ServiceEntrySaveReqVO createReqVO) {
        // 插入
        ServiceEntryDO serviceEntry = BeanUtils.toBean(createReqVO, ServiceEntryDO.class);
        serviceEntryMapper.insert(serviceEntry);

        // 返回
        return serviceEntry.getId();
    }

    @Override
    public void updateServiceEntry(ServiceEntrySaveReqVO updateReqVO) {
        // 校验存在
        validateServiceEntryExists(updateReqVO.getId());
        // 更新
        ServiceEntryDO updateObj = BeanUtils.toBean(updateReqVO, ServiceEntryDO.class);
        serviceEntryMapper.updateById(updateObj);
    }

    @Override
    public void deleteServiceEntry(Long id) {
        // 校验存在
        validateServiceEntryExists(id);
        // 删除
        serviceEntryMapper.deleteById(id);
    }

    @Override
        public void deleteServiceEntryListByIds(List<Long> ids) {
        // 删除
        serviceEntryMapper.deleteByIds(ids);
        }


    private void validateServiceEntryExists(Long id) {
        if (serviceEntryMapper.selectById(id) == null) {
            throw exception(SERVICE_ENTRY_NOT_EXISTS);
        }
    }

    @Override
    public ServiceEntryDO getServiceEntry(Long id) {
        return serviceEntryMapper.selectById(id);
    }

    @Override
    public PageResult<ServiceEntryDO> getServiceEntryPage(ServiceEntryPageReqVO pageReqVO) {
        return serviceEntryMapper.selectPage(pageReqVO);
    }

}