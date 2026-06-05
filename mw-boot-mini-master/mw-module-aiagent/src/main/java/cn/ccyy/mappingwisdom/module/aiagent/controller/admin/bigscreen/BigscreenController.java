package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen;

import cn.ccyy.mappingwisdom.framework.common.pojo.CommonResult;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.service.bigscreen.BigscreenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import static cn.ccyy.mappingwisdom.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理后台 - 智慧大屏控制器
 *
 * @author 超级管理员
 */
@Tag(name = "管理后台 - 智慧大屏", description = "智慧大屏数据统计接口")
@RestController
@RequestMapping("/aiagent/bigscreen")
@Validated
@Slf4j
public class BigscreenController {

    @Resource
    private BigscreenService bigscreenService;

    // ==================== 统计数据接口 ====================

    /**
     * 获取智慧大屏整体统计
     *
     * @return 统计数据
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取智慧大屏整体统计")
    public CommonResult<BigscreenStatisticsRespVO> getStatistics() {
        String tenantId = getCurrentTenantId();
        return CommonResult.success(bigscreenService.getStatistics(tenantId));
    }

    /**
     * 获取知识子库 Chunk 和 Token 数据
     *
     * @param limit 返回数量限制，默认7条
     * @return Chunk和Token数据
     */
    @GetMapping("/chunk-token-data")
    @Operation(summary = "获取知识子库 Chunk 和 Token 数据")
    @Parameters({
        @Parameter(name = "limit", description = "返回数量限制", required = false)
    })
    public CommonResult<ChunkAndTokenDataRespVO> getChunkAndTokenData(
            @RequestParam(required = false) Integer limit) {
        String tenantId = getCurrentTenantId();
        return CommonResult.success(bigscreenService.getChunkAndTokenData(tenantId, limit));
    }

    // ==================== 知识图谱接口 ====================

    /**
     * 获取知识图谱统计数据
     *
     * @return 各分类节点数量
     */
    @GetMapping("/knowledge-graph")
    @Operation(summary = "获取知识图谱统计数据")
    public CommonResult<List<KnowledgeGraphDataRespVO>> getKnowledgeGraphData() {
        return CommonResult.success(bigscreenService.getKnowledgeGraphData());
    }

    // ==================== 文档统计接口 ====================

    /**
     * 获取各类文档统计数据
     *
     * @return 文档分类统计
     */
    @GetMapping("/documents")
    @Operation(summary = "获取各类文档统计数据")
    public CommonResult<DocumentsDataRespVO> getDocumentsData() {
        String tenantId = getCurrentTenantId();
        return CommonResult.success(bigscreenService.getDocumentsData(tenantId));
    }

    // ==================== 知识库排行接口 ====================

    /**
     * 获取知识库 Token 排行
     *
     * @param limit 返回数量限制，默认5条
     * @return Token排行数据
     */
    @GetMapping("/kb-tokens")
    @Operation(summary = "获取知识库 Token 排行")
    @Parameters({
        @Parameter(name = "limit", description = "返回数量限制", required = false)
    })
    public CommonResult<DocumentsDataRespVO> getKbTokenData(
            @RequestParam(required = false) Integer limit) {
        String tenantId = getCurrentTenantId();
        return CommonResult.success(bigscreenService.getKbTokenData(tenantId, limit));
    }

    // ==================== 知识库详情接口 ====================

    /**
     * 获取知识库详情统计
     *
     * @return 知识库详情列表
     */
    @GetMapping("/kb-info")
    @Operation(summary = "获取知识库详情统计")
    public CommonResult<List<KbInfoRespVO>> getKbInfo() {
        String tenantId = getCurrentTenantId();
        return CommonResult.success(bigscreenService.getKbInfo(tenantId));
    }

    // ==================== 更新趋势接口 ====================

    /**
     * 获取近6个月知识更新趋势
     *
     * @return 更新趋势数据
     */
    @GetMapping("/update-trend")
    @Operation(summary = "获取近6个月知识更新趋势")
    public CommonResult<ChunkAndTokenDataRespVO> getUpdateInfo() {
        String tenantId = getCurrentTenantId();
        return CommonResult.success(bigscreenService.getUpdateInfo(tenantId));
    }

    // ==================== 私有方法 ====================

    /**
     * 获取当前租户ID
     * TODO: 请根据你的项目实际权限系统调整
     * 例如: return TenantContextHolder.getTenantId();
     */
    private String getCurrentTenantId() {
        // 方案1: 从 SecurityContext 获取
        // return SecurityFrameworkUtils.getCurrentTenantId();

        // 方案2: 固定值（测试用，请替换为真实实现）
        return "default";
    }

}
