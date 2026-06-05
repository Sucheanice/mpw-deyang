package cn.ccyy.mappingwisdom.module.aiagent.service.bigscreen;

import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo.*;

import java.util.List;

/**
 * 智慧大屏服务接口
 *
 * @author 超级管理员
 */
public interface BigscreenService {

    /**
     * 获取智慧大屏首页统计数据
     *
     * @param tenantId 租户ID
     * @return 统计数据
     */
    BigscreenStatisticsRespVO getStatistics(String tenantId);

    /**
     * 获取知识子库的 Chunk 和 Token 数据
     *
     * @param tenantId 租户ID
     * @param limit 返回数量限制，默认7
     * @return Chunk和Token数据
     */
    ChunkAndTokenDataRespVO getChunkAndTokenData(String tenantId, Integer limit);

    /**
     * 获取知识图谱数据
     *
     * @return 知识图谱分类统计数据
     */
    List<KnowledgeGraphDataRespVO> getKnowledgeGraphData();

    /**
     * 获取各类文档统计数据
     *
     * @param tenantId 租户ID
     * @return 文档分类统计数据
     */
    DocumentsDataRespVO getDocumentsData(String tenantId);

    /**
     * 获取知识库 Token 排行
     *
     * @param tenantId 租户ID
     * @param limit 返回数量限制，默认5
     * @return 知识库Token排行数据
     */
    DocumentsDataRespVO getKbTokenData(String tenantId, Integer limit);

    /**
     * 获取知识库详情
     *
     * @param tenantId 租户ID
     * @return 知识库详情列表
     */
    List<KbInfoRespVO> getKbInfo(String tenantId);

    /**
     * 获取近6个月更新趋势
     *
     * @param tenantId 租户ID
     * @return 更新趋势数据
     */
    ChunkAndTokenDataRespVO getUpdateInfo(String tenantId);

}