package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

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

import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ocrtask.AiAgentDO;
import cn.ccyy.mappingwisdom.module.aiagent.service.ocrtask.AiAgentService;

@Tag(name = "管理后台 - ocr文档解析任务")
@RestController
@RequestMapping("/aiagent/ai-agent")
@Validated
public class AiAgentController {

    @Resource
    private AiAgentService aiAgentService;

    @PostMapping("/create")
    @Operation(summary = "创建ocr文档解析任务")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:create')")
    public CommonResult<Long> createAiAgent(@Valid @RequestBody AiAgentSaveReqVO createReqVO) {
        return success(aiAgentService.createAiAgent(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新ocr文档解析任务")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:update')")
    public CommonResult<Boolean> updateAiAgent(@Valid @RequestBody AiAgentSaveReqVO updateReqVO) {
        aiAgentService.updateAiAgent(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除ocr文档解析任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:delete')")
    public CommonResult<Boolean> deleteAiAgent(@RequestParam("id") Long id) {
        aiAgentService.deleteAiAgent(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除ocr文档解析任务")
                @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:delete')")
    public CommonResult<Boolean> deleteAiAgentList(@RequestParam("ids") List<Long> ids) {
        aiAgentService.deleteAiAgentListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得ocr文档解析任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:query')")
    public CommonResult<AiAgentRespVO> getAiAgent(@RequestParam("id") Long id) {
        AiAgentDO aiAgent = aiAgentService.getAiAgent(id);
        return success(BeanUtils.toBean(aiAgent, AiAgentRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得ocr文档解析任务分页")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:query')")
    public CommonResult<PageResult<AiAgentRespVO>> getAiAgentPage(@Valid AiAgentPageReqVO pageReqVO) {
        PageResult<AiAgentDO> pageResult = aiAgentService.getAiAgentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AiAgentRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出ocr文档解析任务 Excel")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportAiAgentExcel(@Valid AiAgentPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AiAgentDO> list = aiAgentService.getAiAgentPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "ocr文档解析任务.xls", "数据", AiAgentRespVO.class,
                        BeanUtils.toBean(list, AiAgentRespVO.class));
    }

    @PostMapping("/upload")
    @Operation(summary = "上传文档并创建解析任务", description = "上传 PDF 或图片文件，系统会自动创建解析任务并异步处理")
    @Parameter(name = "file", description = "文件附件（支持 PDF、PNG、JPG 等格式）", required = true,
            schema = @Schema(type = "string", format = "binary"))
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:create')")
    public CommonResult<Long> uploadDocument(@Valid DocumentUploadReqVO uploadReqVO) throws IOException {
        return success(aiAgentService.uploadAndParseDocument(uploadReqVO.getFile(), uploadReqVO));
    }

    @GetMapping("/download")
    @Operation(summary = "下载解析结果（智能合并）", 
               description = "智能下载：如果有ZIP文件则直接下载，否则自动打包所有可用文件（MD、JSON等）为ZIP")
    @Parameter(name = "id", description = "任务编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:query')")
    @ApiAccessLog(operateType = EXPORT)
    public void download(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        aiAgentService.downloadResultFile(id, "all", response);
    }

    @GetMapping("/download-zip")
    @Operation(summary = "下载解析结果 ZIP 文件（兼容接口）", 
               description = "已统一为智能合并下载，建议使用 /download 接口")
    @Parameter(name = "id", description = "任务编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:query')")
    @ApiAccessLog(operateType = EXPORT)
    public void downloadZip(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        aiAgentService.downloadResultFile(id, "all", response);
    }

    @GetMapping("/download-md")
    @Operation(summary = "下载解析结果 Markdown 文件（兼容接口）", 
               description = "已统一为智能合并下载，建议使用 /download 接口")
    @Parameter(name = "id", description = "任务编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:query')")
    @ApiAccessLog(operateType = EXPORT)
    public void downloadMd(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        aiAgentService.downloadResultFile(id, "all", response);
    }

    @GetMapping("/download-json")
    @Operation(summary = "下载解析结果 JSON 文件（兼容接口）", 
               description = "已统一为智能合并下载，建议使用 /download 接口")
    @Parameter(name = "id", description = "任务编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('aiagent:ai-agent:query')")
    @ApiAccessLog(operateType = EXPORT)
    public void downloadJson(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        aiAgentService.downloadResultFile(id, "all", response);
    }

}