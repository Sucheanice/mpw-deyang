package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow;

import cn.ccyy.mappingwisdom.framework.common.pojo.CommonResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.service.ragflow.RagFlowDatasetService;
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
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Tag(name = "管理后台 - RagFlow 数据集管理")
@RestController
@RequestMapping("/aiagent/ragflow/dataset")
@Validated
@Slf4j
public class RagFlowDatasetController {

    @Resource
    private RagFlowDatasetService ragFlowDatasetService;

    // ==================== Dataset 数据集管理 ====================

    @Operation(summary = "获取数据集分页列表")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:query')")
    @GetMapping("/page")
    public CommonResult<PageResult<RagFlowDatasetRespVO>> getDatasetPage(RagFlowDatasetPageReqVO pageReqVO) {
        PageResult<RagFlowDatasetRespVO> pageResult = ragFlowDatasetService.getDatasetPage(pageReqVO);
        return CommonResult.success(pageResult);
    }

    @Operation(summary = "获取数据集详情")
    @Parameter(name = "id", description = "数据集ID", required = true, example = "527fa74891e811ef9c650242ac120006")
    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:read')")
    public CommonResult<RagFlowDatasetRespVO> getDataset(@RequestParam("id") String id) {
        RagFlowDatasetRespVO dataset = ragFlowDatasetService.getDataset(id);
        return CommonResult.success(dataset);
    }

    @Operation(summary = "创建数据集")
    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:create')")
    public CommonResult<RagFlowDatasetRespVO> createDataset(@Validated @RequestBody RagFlowDatasetCreateReqVO createReqVO) {
        log.info("[RagFlow] 创建数据集: name={}", createReqVO.getName());
        RagFlowDatasetRespVO dataset = ragFlowDatasetService.createDataset(createReqVO);
        return CommonResult.success(dataset);
    }

    @Operation(summary = "更新数据集")
    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:update')")
    public CommonResult<RagFlowDatasetRespVO> updateDataset(@Validated @RequestBody RagFlowDatasetUpdateReqVO updateReqVO) {
        log.info("[RagFlow] 更新数据集: id={}", updateReqVO.getId());
        RagFlowDatasetRespVO dataset = ragFlowDatasetService.updateDataset(updateReqVO);
        return CommonResult.success(dataset);
    }

    @Operation(summary = "删除数据集")
    @DeleteMapping("/delete")
    @Parameters({
        @Parameter(name = "datasetIds", description = "数据集ID列表", required = true, example = "[\"id1\",\"id2\"]")
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:delete')")
    public CommonResult<Boolean> deleteDataset(@RequestBody List<String> datasetIds) {
        log.info("[RagFlow] 删除数据集: ids={}", datasetIds);
        ragFlowDatasetService.deleteDataset(datasetIds);
        return CommonResult.success(true);
    }

    // ==================== Document 文档管理 ====================

    @Operation(summary = "获取文档分页列表")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:query')")
    @GetMapping("/document/page")
    public CommonResult<PageResult<RagFlowDocumentRespVO>> getDocumentPage(RagFlowDocumentPageReqVO pageReqVO) {
        PageResult<RagFlowDocumentRespVO> pageResult = ragFlowDatasetService.getDocumentPage(pageReqVO);
        return CommonResult.success(pageResult);
    }

    @Operation(summary = "获取文档详情")
    @GetMapping("/document/{datasetId}/{documentId}")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:read')")
    public CommonResult<RagFlowDocumentRespVO> getDocument(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId) {
        RagFlowDocumentRespVO document = ragFlowDatasetService.getDocument(datasetId, documentId);
        return CommonResult.success(document);
    }

    @Operation(summary = "上传文档到数据集")
    @PostMapping("/document/upload/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "file", description = "文件", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:upload')")
    public CommonResult<List<RagFlowDocumentRespVO>> uploadDocument(
            @PathVariable("datasetId") String datasetId,
            @RequestParam("file") MultipartFile file) throws IOException {
        log.info("[RagFlow] 上传文档到数据集: datasetId={}, fileName={}", datasetId, file.getOriginalFilename());
        
        // 将 MultipartFile 转换为 File
        File tempFile = File.createTempFile("upload_", "_" + file.getOriginalFilename());
        file.transferTo(tempFile);
        tempFile.deleteOnExit();
        
        List<RagFlowDocumentRespVO> documents = ragFlowDatasetService.uploadDocument(datasetId, tempFile);
        return CommonResult.success(documents);
    }

    @Operation(summary = "更新文档")
    @PutMapping("/document/{datasetId}/{documentId}")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:update')")
    public CommonResult<RagFlowDocumentRespVO> updateDocument(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            @Validated @RequestBody RagFlowDocumentUpdateReqVO updateReqVO) {
        log.info("[RagFlow] 更新文档: datasetId={}, documentId={}", datasetId, documentId);
        RagFlowDocumentRespVO document = ragFlowDatasetService.updateDocument(datasetId, documentId, updateReqVO);
        return CommonResult.success(document);
    }

    @Operation(summary = "删除文档")
    @DeleteMapping("/document/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "documentIds", description = "文档ID列表", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:delete')")
    public CommonResult<Boolean> deleteDocument(
            @PathVariable("datasetId") String datasetId,
            @RequestBody List<String> documentIds) {
        log.info("[RagFlow] 删除文档: datasetId={}, documentIds={}", datasetId, documentIds);
        ragFlowDatasetService.deleteDocument(datasetId, documentIds);
        return CommonResult.success(true);
    }

    @Operation(summary = "触发文档解析")
    @PostMapping("/document/parse/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "documentIds", description = "文档ID列表", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:update')")
    public CommonResult<Boolean> parseDocument(
            @PathVariable("datasetId") String datasetId,
            @RequestBody List<String> documentIds) {
        log.info("[RagFlow] 触发文档解析: datasetId={}, documentIds={}", datasetId, documentIds);
        ragFlowDatasetService.parseDocument(datasetId, documentIds);
        return CommonResult.success(true);
    }

    @Operation(summary = "停止文档解析")
    @DeleteMapping("/document/parse/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "documentIds", description = "文档ID列表", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:update')")
    public CommonResult<Boolean> stopParseDocument(
            @PathVariable("datasetId") String datasetId,
            @RequestBody List<String> documentIds) {
        log.info("[RagFlow] 停止文档解析: datasetId={}, documentIds={}", datasetId, documentIds);
        ragFlowDatasetService.stopParseDocument(datasetId, documentIds);
        return CommonResult.success(true);
    }

    @Operation(summary = "下载文档")
    @GetMapping("/document/download/{datasetId}/{documentId}")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:read')")
    public void downloadDocument(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            HttpServletResponse response) throws IOException {
        log.info("[RagFlow] 下载文档: datasetId={}, documentId={}", datasetId, documentId);
        
        try (java.io.InputStream inputStream = ragFlowDatasetService.downloadDocument(datasetId, documentId)) {
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + documentId + "\"");
            org.apache.tomcat.util.http.fileupload.IOUtils.copy(inputStream, response.getOutputStream());
            response.flushBuffer();
        }
    }

    // ==================== Chunk 分块管理 ====================

    @Operation(summary = "获取 Chunk 分页列表")
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:query')")
    @GetMapping("/chunk/page")
    public CommonResult<PageResult<RagFlowChunkRespVO>> getChunkPage(RagFlowChunkPageReqVO pageReqVO) {
        PageResult<RagFlowChunkRespVO> pageResult = ragFlowDatasetService.getChunkPage(pageReqVO);
        return CommonResult.success(pageResult);
    }

    @Operation(summary = "更新 Chunk")
    @PutMapping("/chunk/{datasetId}/{documentId}/{chunkId}")
    @Parameters({
        @Parameter(name = "chunkId", description = "Chunk ID", required = true),
        @Parameter(name = "content", description = "新的内容", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:update')")
    public CommonResult<RagFlowChunkRespVO> updateChunk(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            @PathVariable("chunkId") String chunkId,
            @Validated @RequestBody RagFlowChunkUpdateReqVO updateReqVO) {
        log.info("[RagFlow] 更新 Chunk: datasetId={}, documentId={}, chunkId={}", datasetId, documentId, chunkId);
        RagFlowChunkRespVO chunk = ragFlowDatasetService.updateChunk(datasetId, documentId, chunkId, updateReqVO.getContent());
        return CommonResult.success(chunk);
    }

    @Operation(summary = "删除 Chunk")
    @DeleteMapping("/chunk/{datasetId}/{documentId}")
    @Parameters({
        @Parameter(name = "chunkIds", description = "Chunk ID 列表", required = true)
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:delete')")
    public CommonResult<Boolean> deleteChunk(
            @PathVariable("datasetId") String datasetId,
            @PathVariable("documentId") String documentId,
            @RequestBody List<String> chunkIds) {
        log.info("[RagFlow] 删除 Chunk: datasetId={}, documentId={}, chunkIds={}", datasetId, documentId, chunkIds);
        ragFlowDatasetService.deleteChunk(datasetId, documentId, chunkIds);
        return CommonResult.success(true);
    }

    // ==================== 工具接口 ====================

    @Operation(summary = "获取 RagFlow 基础 URL")
    @GetMapping("/base-url")
    public CommonResult<String> getBaseUrl() {
        return CommonResult.success(ragFlowDatasetService.getBaseUrl());
    }

    @Operation(summary = "检索数据集")
    @PostMapping("/retrieval/{datasetId}")
    @Parameters({
        @Parameter(name = "datasetId", description = "数据集ID", required = true),
        @Parameter(name = "query", description = "检索内容", required = true),
        @Parameter(name = "topK", description = "返回数量", example = "10")
    })
    @PreAuthorize("@ss.hasPermission('aiagent:ragflow-dataset:read')")
    public CommonResult<List<Map<String, Object>>> retrieval(
            @PathVariable("datasetId") String datasetId,
            @RequestParam("query") String query,
            @RequestParam(value = "topK", defaultValue = "10") Integer topK) {
        log.info("[RagFlow] 检索数据集: datasetId={}, query={}, topK={}", datasetId, query, topK);
        List<Map<String, Object>> results = ragFlowDatasetService.retrieval(datasetId, query, topK);
        return CommonResult.success(results);
    }

}
