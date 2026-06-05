package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp;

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

import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.difyapp.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.difyapp.DifyAppDO;
import cn.ccyy.mappingwisdom.module.aiagent.service.difyapp.DifyAppService;

@Tag(name = "管理后台 - Dify应用管理")
@RestController
@RequestMapping("/aiagent/dify-app")
@Validated
public class DifyAppController {

    @Resource
    private DifyAppService difyAppService;

    @PostMapping("/create")
    @Operation(summary = "创建Dify应用管理")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-app:create')")
    public CommonResult<Long> createDifyApp(@Valid @RequestBody DifyAppSaveReqVO createReqVO) {
        return success(difyAppService.createDifyApp(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新Dify应用管理")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-app:update')")
    public CommonResult<Boolean> updateDifyApp(@Valid @RequestBody DifyAppSaveReqVO updateReqVO) {
        difyAppService.updateDifyApp(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除Dify应用管理")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('aiagent:dify-app:delete')")
    public CommonResult<Boolean> deleteDifyApp(@RequestParam("id") Long id) {
        difyAppService.deleteDifyApp(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除Dify应用管理")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-app:delete')")
    public CommonResult<Boolean> deleteDifyAppList(@RequestParam("ids") List<Long> ids) {
        difyAppService.deleteDifyAppListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得Dify应用管理")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-app:query')")
    public CommonResult<DifyAppRespVO> getDifyApp(@RequestParam("id") Long id) {
        DifyAppDO difyApp = difyAppService.getDifyApp(id);
        return success(BeanUtils.toBean(difyApp, DifyAppRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得Dify应用管理分页")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-app:query')")
    public CommonResult<PageResult<DifyAppRespVO>> getDifyAppPage(@Valid DifyAppPageReqVO pageReqVO) {
        PageResult<DifyAppDO> pageResult = difyAppService.getDifyAppPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DifyAppRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出Dify应用管理 Excel")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-app:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDifyAppExcel(@Valid DifyAppPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DifyAppDO> list = difyAppService.getDifyAppPage(pageReqVO).getList();
        ExcelUtils.write(response, "Dify应用管理.xls", "数据", DifyAppRespVO.class,
                        BeanUtils.toBean(list, DifyAppRespVO.class));
    }

    @GetMapping("/home-list")
    @Operation(summary = "获取首页展示的 Dify 应用列表")
    public CommonResult<List<DifyAppRespVO>> getHomeDifyAppList() {
        List<DifyAppDO> list = difyAppService.getHomeDifyAppList();
        return success(BeanUtils.toBean(list, DifyAppRespVO.class));
    }

}
