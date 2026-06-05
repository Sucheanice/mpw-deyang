package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify;

import cn.ccyy.mappingwisdom.framework.common.pojo.CommonResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chunk.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.dataset.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document.*;
import cn.ccyy.mappingwisdom.module.aiagent.service.dify.DifyDatasetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Tag(name = "管理后台 - Dify 知识库管理")
@RestController
@RequestMapping("/aiagent/dify/dataset")
@Validated
@Slf4j
public class DifyDatasetController {

    @Resource
    private DifyDatasetService difyDatasetService;

    // ==================== Dataset 数据集管理 ====================

    @Operation(summary = "获取数据集分页列表")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:query')")
    @GetMapping("/page")
    public CommonResult<PageResult<DifyDatasetRespVO>> getDatasetPage(DifyDatasetPageReqVO pageReqVO) {
        PageResult<DifyDatasetRespVO> pageResult = difyDatasetService.getDatasetPage(pageReqVO);
        return CommonResult.success(pageResult);
    }

    @Operation(summary = "获取数据集详情")
    @Parameter(name = "id", description = "数据集ID", required = true, example = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx")
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:read')")
    public CommonResult<DifyDatasetRespVO> getDataset(@RequestParam("id") String id) {
        DifyDatasetRespVO dataset = difyDatasetService.getDataset(id);
        return CommonResult.success(dataset);
    }

    @Operation(summary = "创建数据集")
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:create')")
    public CommonResult<DifyDatasetRespVO> createDataset(@Validated @RequestBody DifyDatasetCreateReqVO createReqVO) {
        log.info("[Dify] 创建数据集: name={}", createReqVO.getName());
        DifyDatasetRespVO dataset = difyDatasetService.createDataset(createReqVO);
        return CommonResult.success(dataset);
    }

    @Operation(summary = "更新数据集")
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:update')")
    public CommonResult<DifyDatasetRespVO> updateDataset(@Validated @RequestBody DifyDatasetUpdateReqVO updateReqVO) {
        log.info("[Dify] 更新数据集: id={}", updateReqVO.getId());
        DifyDatasetRespVO dataset = difyDatasetService.updateDataset(updateReqVO);
        return CommonResult.success(dataset);
    }

    @Operation(summary = "删除数据集")
    @DeleteMapping("/delete")
    @Parameters({
        @Parameter(name = "datasetIds", description = "数据集ID列表", required = true, example = "[\"id1\",\"id2\"]")
    })
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:delete')")
    public CommonResult<Boolean> deleteDataset(@RequestBody List<String> datasetIds) {
        log.info("[Dify] 删除数据集: ids={}", datasetIds);
        difyDatasetService.deleteDataset(datasetIds);
        return CommonResult.success(true);
    }

    // ==================== Document 文档管理 ====================

    @Operation(summary = "获取文档分页列表")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:query')")
    @GetMapping("/document/page")
    public CommonResult<PageResult<DifyDocumentRespVO>> getDocumentPage(DifyDocumentPageReqVO pageReqVO) {
        PageResult<DifyDocumentRespVO> pageResult = difyDatasetService.getDocumentPage(pageReqVO);
        return CommonResult.success(pageResult);
    }

    @Operation(summary = "获取文档详情")
    @GetMapping("/document/{datasetId}/{documentId}")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:read')")
    public CommonResult<DifyDocumentRespVO> getDocument(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId) {
        DifyDocumentRespVO document = difyDatasetService.getDocument(datasetId, documentId);
        return CommonResult.success(document);
    }

    @Operation(summary = "上传文档到数据集")
    @PostMapping("/document/upload/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "file", description = "文件", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:upload')")
    public CommonResult<DifyDocumentRespVO> uploadDocument(
            @PathVariable("datasetId") String datasetId,
            @RequestParam("file") MultipartFile file) throws IOException {
        log.info("[Dify] 上传文档到数据集: datasetId={}, fileName={}", datasetId, file.getOriginalFilename());
        
        // 将 MultipartFile 转换为 File
        java.io.File tempFile = java.io.File.createTempFile("upload_", "_" + file.getOriginalFilename());
        file.transferTo(tempFile);
        tempFile.deleteOnExit();
        
        DifyDocumentRespVO document = difyDatasetService.uploadDocument(datasetId, tempFile);
        return CommonResult.success(document);
    }

    @Operation(summary = "更新文档")
    @PutMapping("/document/{datasetId}/{documentId}")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:update')")
    public CommonResult<DifyDocumentRespVO> updateDocument(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            @Validated @RequestBody DifyDocumentUpdateReqVO updateReqVO) {
        log.info("[Dify] 更新文档: datasetId={}, documentId={}", datasetId, documentId);
        DifyDocumentRespVO document = difyDatasetService.updateDocument(datasetId, documentId, updateReqVO);
        return CommonResult.success(document);
    }

    @Operation(summary = "删除文档")
    @DeleteMapping("/document/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "documentIds", description = "文档ID列表", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:delete')")
    public CommonResult<Boolean> deleteDocument(
            @PathVariable("datasetId") String datasetId,
            @RequestBody List<String> documentIds) {
        log.info("[Dify] 删除文档: datasetId={}, documentIds={}", datasetId, documentIds);
        difyDatasetService.deleteDocument(datasetId, documentIds);
        return CommonResult.success(true);
    }

    @Operation(summary = "获取文档索引状态")
    @GetMapping("/document/{datasetId}/{documentId}/status")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:query')")
    public CommonResult<DifyDocumentIndexingStatusRespVO> getDocumentIndexingStatus(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId) {
        DifyDocumentIndexingStatusRespVO status = difyDatasetService.getDocumentIndexingStatus(datasetId, documentId);
        return CommonResult.success(status);
    }

    @Operation(summary = "批量更新文档状态")
    @PostMapping("/document/{datasetId}/batch-update-status")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:update')")
    public CommonResult<Boolean> batchUpdateDocumentStatus(
            @PathVariable("datasetId") String datasetId,
            @RequestParam("documentIds") List<String> documentIds,
            @RequestParam("status") String status) {
        log.info("[Dify] 批量更新文档状态: datasetId={}, documentIds={}, status={}", datasetId, documentIds, status);
        difyDatasetService.batchUpdateDocumentStatus(datasetId, documentIds, status);
        return CommonResult.success(true);
    }

    @Operation(summary = "下载文档")
    @GetMapping("/document/download/{datasetId}/{documentId}")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:read')")
    public void downloadDocument(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            HttpServletResponse response) throws IOException {
        log.info("[Dify] 下载文档: datasetId={}, documentId={}", datasetId, documentId);
        
        try (java.io.InputStream inputStream = difyDatasetService.downloadDocument(datasetId, documentId)) {
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + documentId + "\"");
            org.apache.tomcat.util.http.fileupload.IOUtils.copy(inputStream, response.getOutputStream());
            response.flushBuffer();
        }
    }

    // ==================== Chunk 分块管理 ====================

    @Operation(summary = "获取 Chunk 分页列表")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:query')")
    @GetMapping("/chunk/page")
    public CommonResult<PageResult<DifyChunkRespVO>> getChunkPage(DifyChunkPageReqVO pageReqVO) {
        PageResult<DifyChunkRespVO> pageResult = difyDatasetService.getChunkPage(pageReqVO);
        return CommonResult.success(pageResult);
    }

    @Operation(summary = "更新 Chunk")
    @PutMapping("/chunk/{datasetId}/{documentId}/{chunkId}")
    @Parameters({
        @Parameter(name = "chunkId", description = "Chunk ID", required = true),
        @Parameter(name = "content", description = "新的内容", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:update')")
    public CommonResult<DifyChunkRespVO> updateChunk(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            @PathVariable("chunkId") String chunkId,
            @Validated @RequestBody DifyChunkUpdateReqVO updateReqVO) {
        log.info("[Dify] 更新 Chunk: datasetId={}, documentId={}, chunkId={}", datasetId, documentId, chunkId);
        DifyChunkRespVO chunk = difyDatasetService.updateChunk(datasetId, documentId, chunkId, updateReqVO);
        return CommonResult.success(chunk);
    }

    @Operation(summary = "删除 Chunk")
    @DeleteMapping("/chunk/{datasetId}/{documentId}")
    @Parameters({
        @Parameter(name = "chunkIds", description = "Chunk ID 列表", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:delete')")
    public CommonResult<Boolean> deleteChunk(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            @RequestBody List<String> chunkIds) {
        log.info("[Dify] 删除 Chunk: datasetId={}, documentId={}, chunkIds={}", datasetId, documentId, chunkIds);
        difyDatasetService.deleteChunk(datasetId, documentId, chunkIds);
        return CommonResult.success(true);
    }

    @Operation(summary = "添加 Chunk")
    @PostMapping("/chunk/{datasetId}/{documentId}")
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:create')")
    public CommonResult<DifyChunkRespVO> addChunk(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            @RequestParam("content") String content) {
        log.info("[Dify] 添加 Chunk: datasetId={}, documentId={}", datasetId, documentId);
        DifyChunkRespVO chunk = difyDatasetService.addChunk(datasetId, documentId, content);
        return CommonResult.success(chunk);
    }

    // ==================== 工具接口 ====================

    @Operation(summary = "获取 Dify 基础 URL")
    @GetMapping("/base-url")
    public CommonResult<String> getBaseUrl() {
        return CommonResult.success(difyDatasetService.getBaseUrl());
    }

    @Operation(summary = "检索数据集")
    @PostMapping("/retrieval/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "query", description = "检索内容", required = true),
        @Parameter(name = "topK", description = "返回数量", example = "10")
    })
    @PreAuthorize("@ss.hasPermission('aiagent:dify-dataset:read')")
    public CommonResult<List<Map<String, Object>>> retrieval(
            @PathVariable("datasetId") String datasetId,
            @RequestParam("query") String query,
            @RequestParam(value = "topK", defaultValue = "10") Integer topK) {
        log.info("[Dify] 检索数据集: datasetId={}, query={}, topK={}", datasetId, query, topK);
        List<Map<String, Object>> results = difyDatasetService.retrieval(datasetId, query, topK);
        return CommonResult.success(results);
    }

}
