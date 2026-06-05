package cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import javax.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.CommonResult;
import cn.ccyy.mappingwisdom.framework.common.util.object.BeanUtils;
import static cn.ccyy.mappingwisdom.framework.common.pojo.CommonResult.success;

import cn.ccyy.mappingwisdom.framework.excel.core.util.ExcelUtils;

import cn.ccyy.mappingwisdom.framework.apilog.core.annotation.ApiAccessLog;
import static cn.ccyy.mappingwisdom.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.ccyy.mappingwisdom.module.system.controller.admin.serviceentry.vo.*;
import cn.ccyy.mappingwisdom.module.system.dal.dataobject.serviceentry.ServiceEntryDO;
import cn.ccyy.mappingwisdom.module.system.service.serviceentry.ServiceEntryService;

@Tag(name = "管理后台 - 系统服务入口表（前端服务卡片/按钮）")
@RestController
@RequestMapping("/system/service-entry")
@Validated
public class ServiceEntryController {

    @Resource
    private ServiceEntryService serviceEntryService;

    @PostMapping("/create")
    @Operation(summary = "创建系统服务入口表（前端服务卡片/按钮）")
    @PreAuthorize("@ss.hasPermission('system:service-entry:create')")
    public CommonResult<Long> createServiceEntry(@Valid @RequestBody ServiceEntrySaveReqVO createReqVO) {
        return success(serviceEntryService.createServiceEntry(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新系统服务入口表（前端服务卡片/按钮）")
    @PreAuthorize("@ss.hasPermission('system:service-entry:update')")
    public CommonResult<Boolean> updateServiceEntry(@Valid @RequestBody ServiceEntrySaveReqVO updateReqVO) {
        serviceEntryService.updateServiceEntry(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除系统服务入口表（前端服务卡片/按钮）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:service-entry:delete')")
    public CommonResult<Boolean> deleteServiceEntry(@RequestParam("id") Long id) {
        serviceEntryService.deleteServiceEntry(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除系统服务入口表（前端服务卡片/按钮）")
                @PreAuthorize("@ss.hasPermission('system:service-entry:delete')")
    public CommonResult<Boolean> deleteServiceEntryList(@RequestParam("ids") List<Long> ids) {
        serviceEntryService.deleteServiceEntryListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得系统服务入口表（前端服务卡片/按钮）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:service-entry:query')")
    public CommonResult<ServiceEntryRespVO> getServiceEntry(@RequestParam("id") Long id) {
        ServiceEntryDO serviceEntry = serviceEntryService.getServiceEntry(id);
        return success(BeanUtils.toBean(serviceEntry, ServiceEntryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得系统服务入口表（前端服务卡片/按钮）分页")
    @PreAuthorize("@ss.hasPermission('system:service-entry:query')")
    public CommonResult<PageResult<ServiceEntryRespVO>> getServiceEntryPage(@Valid ServiceEntryPageReqVO pageReqVO) {
        PageResult<ServiceEntryDO> pageResult = serviceEntryService.getServiceEntryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ServiceEntryRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出系统服务入口表（前端服务卡片/按钮） Excel")
    @PreAuthorize("@ss.hasPermission('system:service-entry:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportServiceEntryExcel(@Valid ServiceEntryPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ServiceEntryDO> list = serviceEntryService.getServiceEntryPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "系统服务入口表（前端服务卡片/按钮）.xls", "数据", ServiceEntryRespVO.class,
                        BeanUtils.toBean(list, ServiceEntryRespVO.class));
    }

}