package cn.ccyy.mappingwisdom.module.aiagent.service.bigscreen;

import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.util.collection.CollectionUtils;
import cn.ccyy.mappingwisdom.module.aiagent.client.Neo4jHttpClient;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.bigscreen.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetRespVO;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDocumentRespVO;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ragflow.ConversationDO;
import cn.ccyy.mappingwisdom.module.aiagent.enums.ErrorCodeConstants;
import cn.ccyy.mappingwisdom.module.aiagent.service.ragflow.RagFlowDatasetService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.ccyy.mappingwisdom.module.aiagent.enums.ErrorCodeConstants.*;

/**
 * 智慧大屏服务实现类
 *
 * @author 超级管理员
 */
@Service
@Slf4j
public class BigscreenServiceImpl implements BigscreenService {

    /**
     * 知识图谱节点类型 - 测绘成果类型
     */
    private static final String GRAPH_NODE_TYPE = "测绘成果类型";

    /**
     * 默认返回数量限制
     */
    private static final int DEFAULT_LIMIT = 7;

    @Resource
    private RagFlowDatasetService ragFlowDatasetService;

    @Resource
    private Neo4jHttpClient neo4jHttpClient;

    // ==================== 私有工具方法 ====================

    /**
     * 获取当前租户ID
     * 注意：根据你的项目实际权限系统调整此方法
     * 如果你有租户上下文，使用 TenantContextHolder.getTenantId()
     */
    private String getCurrentTenantId() {
        // TODO: 根据你的项目获取租户ID
        // 方案1: 从 SecurityContext 获取
        // return SecurityFrameworkUtils.getCurrentTenantId();
        // 方案2: 从 ThreadLocal 获取
        // return TenantContextHolder.getTenantId();
        // 方案3: 固定值（测试用）
        return "default";
    }

    /**
     * 计算近6个月的时间范围
     */
    private LocalDateTime[] getLast6MonthsRange() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfLastMonth = now.withDayOfMonth(now.getMonth().length(now.toLocalDate().isLeapYear()))
                .withHour(23).withMinute(59).withSecond(59);
        LocalDateTime startOf6MonthsAgo = endOfLastMonth.minusMonths(5).withDayOfMonth(1)
                .withHour(0).withMinute(0).withSecond(0);
        return new LocalDateTime[]{startOf6MonthsAgo, endOfLastMonth};
    }

    /**
     * 判断日期是否在时间范围内
     */
    private boolean isInDateRange(LocalDateTime date, LocalDateTime start, LocalDateTime end) {
        return date != null && !date.isBefore(start) && !date.isAfter(end);
    }

    // ==================== Service 接口实现 ====================

    @Override
    public BigscreenStatisticsRespVO getStatistics(String tenantId) {
        BigscreenStatisticsRespVO vo = new BigscreenStatisticsRespVO();

        // 1. 获取所有数据集
        PageResult<RagFlowDatasetRespVO> datasetPage = ragFlowDatasetService.getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());
        List<RagFlowDatasetRespVO> allDatasets = datasetPage.getList();

        // 2. 计算知识库总数
        vo.setKnowledgeBaseCount(allDatasets.size());

        // 3. 计算文档总数、Chunk总数、Token总数
        long totalDocs = 0;
        long totalChunks = 0;
        long totalTokens = 0;

        for (RagFlowDatasetRespVO dataset : allDatasets) {
            totalDocs += dataset.getDocumentCount() != null ? dataset.getDocumentCount() : 0;
            totalChunks += dataset.getChunkCount() != null ? dataset.getChunkCount() : 0;
            totalTokens += dataset.getTokenNum() != null ? dataset.getTokenNum() : 0;
        }

        vo.setDocumentCount((int) totalDocs);
        vo.setChunkCount(totalChunks);
        vo.setTokenCount(totalTokens);

        // 4. 获取知识图谱统计数据
        JSONArray graphStats = getKnowledgeGraphNodeStats();
        vo.setGraphNodeCount(graphStats != null ? graphStats.size() : 0L);
        vo.setGraphRelationCount(0L);  // Neo4j HTTP API 统计关系数较复杂，暂设为0

        return vo;
    }

    @Override
    public ChunkAndTokenDataRespVO getChunkAndTokenData(String tenantId, Integer limit) {
        ChunkAndTokenDataRespVO vo = new ChunkAndTokenDataRespVO();

        int maxSize = limit != null ? limit : DEFAULT_LIMIT;

        // 1. 查询数据集（按Token数降序）
        PageResult<RagFlowDatasetRespVO> datasetPage = ragFlowDatasetService.getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());

        List<RagFlowDatasetRespVO> allDatasets = datasetPage.getList();

        // 2. 过滤：名称包含"知识子库"的数据集
        List<RagFlowDatasetRespVO> filteredDatasets = allDatasets.stream()
                .filter(dataset -> StrUtil.isNotBlank(dataset.getName())
                        && dataset.getName().contains("知识子库"))
                .sorted((a, b) -> {
                    Integer tokenA = a.getTokenNum() != null ? a.getTokenNum() : 0;
                    Integer tokenB = b.getTokenNum() != null ? b.getTokenNum() : 0;
                    return tokenB.compareTo(tokenA);  // 降序
                })
                .limit(maxSize)
                .collect(Collectors.toList());

        // 3. 提取名称（提取 "_" 和 "知识子库" 之间的部分）
        List<String> names = new ArrayList<>();
        List<Long> tokenValues = new ArrayList<>();
        List<Integer> chunkValues = new ArrayList<>();

        for (RagFlowDatasetRespVO dataset : filteredDatasets) {
            String name = dataset.getName();
            if (StrUtil.isNotBlank(name) && name.contains("_")) {
                String[] parts = name.split("_");
                if (parts.length > 1) {
                    String extracted = parts[1].replace("知识子库", "").trim();
                    names.add(extracted);
                } else {
                    names.add(name);
                }
            } else {
                names.add(name != null ? name : "未知");
            }

            tokenValues.add(dataset.getTokenNum() != null ? dataset.getTokenNum() : 0L);
            chunkValues.add(dataset.getChunkCount() != null ? dataset.getChunkCount() : 0);
        }

        vo.setNames(names);
        vo.setTokenValues(tokenValues);
        vo.setChunkValues(chunkValues);

        return vo;
    }

    @Override
    public List<KnowledgeGraphDataRespVO> getKnowledgeGraphData() {
        List<KnowledgeGraphDataRespVO> result = new ArrayList<>();

        // 定义测绘成果类型列表（与原项目一致）
        List<String> categories = Arrays.asList(
                "大地测量", "遥感数据获取", "摄影测量", "工程测量",
                "界线与不动产测绘", "海洋测绘", "地图编制", "地理信息系统"
        );

        for (String category : categories) {
            // Cypher 查询：统计从该类别节点出发，通过任意关系可达的非自身节点数量
            String cypher = String.format(
                    "MATCH (start:%s {name: '%s'})-[*]->(n) WHERE n <> start RETURN COUNT(DISTINCT n) AS total_followees",
                    GRAPH_NODE_TYPE, category
            );

            try {
                Object value = neo4jHttpClient.executeCypherForSingle(cypher, Collections.emptyMap());
                int count = value instanceof Number ? ((Number) value).intValue() : 0;

                KnowledgeGraphDataRespVO item = new KnowledgeGraphDataRespVO();
                item.setName(category);
                item.setValue(count);
                result.add(item);
            } catch (Exception e) {
                log.error("[Bigscreen] 查询知识图谱数据失败: category={}, cypher={}", category, cypher, e);
                // 失败时添加默认值0
                KnowledgeGraphDataRespVO item = new KnowledgeGraphDataRespVO();
                item.setName(category);
                item.setValue(0);
                result.add(item);
            }
        }

        return result;
    }

    @Override
    public DocumentsDataRespVO getDocumentsData(String tenantId) {
        DocumentsDataRespVO vo = new DocumentsDataRespVO();
        List<String> names = new ArrayList<>();
        List<Integer> values = new ArrayList<>();

        // 1. 标准规范 - 通过 RagFlow 数据集名称前缀匹配
        List<String> standardSpecIds = ragFlowDatasetService.getDatasetIdsByPrefix("标准规范");
        int standardDocCount = ragFlowDatasetService.getTotalDocumentCount(standardSpecIds);
        names.add("标准规范");
        values.add(standardDocCount);

        // 2. 设计书大纲
        List<String> designBookIds = ragFlowDatasetService.getDatasetIdsByPrefix("文档处理_设计书大纲");
        int designBookCount = ragFlowDatasetService.getTotalDocumentCount(designBookIds);
        names.add("设计书大纲");
        values.add(designBookCount);

        // 3. 成本核算
        List<String> costAccountingIds = ragFlowDatasetService.getDatasetIdsByExactNames(
                "测绘生产成本费用定额(2009年版)",
                "测绘类项目支出标准(2023年)",
                "成本核算"
        );
        int costCount = ragFlowDatasetService.getTotalDocumentCount(costAccountingIds);
        names.add("成本核算");
        values.add(costCount);

        // 4. 其他知识库 = 总数 - 前三项之和
        int totalDocs = ragFlowDatasetService.getAllDocumentCount();
        int otherCount = totalDocs - standardDocCount - designBookCount - costCount;
        names.add("其他知识库");
        values.add(otherCount);

        vo.setNames(names);
        vo.setValues(values);
        return vo;
    }

    @Override
    public DocumentsDataRespVO getKbTokenData(String tenantId, Integer limit) {
        DocumentsDataRespVO vo = new DocumentsDataRespVO();
        int maxSize = limit != null ? limit : 5;

        // 查询所有数据集
        PageResult<RagFlowDatasetRespVO> datasetPage = ragFlowDatasetService.getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());
        List<RagFlowDatasetRespVO> allDatasets = datasetPage.getList();

        // 过滤：有Token数的数据集，并按Token数降序排列（多的在前）
        List<RagFlowDatasetRespVO> filtered = allDatasets.stream()
                .filter(dataset -> dataset.getTokenNum() != null && dataset.getTokenNum() > 0)
                .sorted((a, b) -> {
                    Integer tokenA = a.getTokenNum() != null ? a.getTokenNum() : 0;
                    Integer tokenB = b.getTokenNum() != null ? b.getTokenNum() : 0;
                    return tokenB.compareTo(tokenA);  // 降序排列
                })
                .limit(maxSize)
                .collect(Collectors.toList());

        List<String> names = new ArrayList<>();
        List<Integer> tokenValues = new ArrayList<>();

        for (RagFlowDatasetRespVO dataset : filtered) {
            // 使用原始名称，或提取更友好的名称
            String name = dataset.getName();
            if (StrUtil.isNotBlank(name)) {
                // 如果名称包含 "_知识子库"，提取后面部分
                if (name.contains("_知识子库")) {
                    int idx = name.indexOf("_知识子库");
                    String extracted = name.substring(0, idx).trim();
                    names.add(extracted);
                } else {
                    names.add(name);
                }
            } else {
                names.add("未知知识库");
            }
            tokenValues.add(dataset.getTokenNum() != null ? dataset.getTokenNum() : 0);
        }

        vo.setNames(names);
        vo.setValues(tokenValues);
        return vo;
    }

    @Override
    public List<KbInfoRespVO> getKbInfo(String tenantId) {
        List<KbInfoRespVO> result = new ArrayList<>();

        PageResult<RagFlowDatasetRespVO> datasetPage = ragFlowDatasetService.getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());
        List<RagFlowDatasetRespVO> allDatasets = datasetPage.getList();

        // 1. 标准规范
        List<RagFlowDatasetRespVO> standardDatasets = allDatasets.stream()
                .filter(d -> StrUtil.isNotBlank(d.getName()) && d.getName().startsWith("标准规范"))
                .collect(Collectors.toList());
        result.add(createKbInfo("标准规范", standardDatasets));

        // 2. 设计书大纲
        List<RagFlowDatasetRespVO> designDatasets = allDatasets.stream()
                .filter(d -> StrUtil.isNotBlank(d.getName()) && d.getName().startsWith("文档处理_设计书大纲"))
                .collect(Collectors.toList());
        result.add(createKbInfo("设计书大纲", designDatasets));

        // 3. 成本核算（精确匹配三个名称）
        List<RagFlowDatasetRespVO> costDatasets = allDatasets.stream()
                .filter(d -> {
                    String name = d.getName();
                    return StrUtil.isNotBlank(name) && (
                            "测绘生产成本费用定额(2009年版)".equals(name) ||
                                    "测绘类项目支出标准(2023年)".equals(name) ||
                                    "成本核算".equals(name)
                    );
                })
                .collect(Collectors.toList());
        result.add(createKbInfo("成本核算", costDatasets));

        // 4. 其他 = 总数 - 前三项
        int totalChunk = allDatasets.stream()
                .mapToInt(d -> d.getChunkCount() != null ? d.getChunkCount() : 0)
                .sum();
        int totalToken = allDatasets.stream()
                .mapToInt(d -> d.getTokenNum() != null ? d.getTokenNum() : 0)
                .sum();

        int usedChunk = standardDatasets.stream().mapToInt(d -> d.getChunkCount() != null ? d.getChunkCount() : 0).sum()
                + designDatasets.stream().mapToInt(d -> d.getChunkCount() != null ? d.getChunkCount() : 0).sum()
                + costDatasets.stream().mapToInt(d -> d.getChunkCount() != null ? d.getChunkCount() : 0).sum();
        int usedToken = standardDatasets.stream().mapToInt(d -> d.getTokenNum() != null ? d.getTokenNum() : 0).sum()
                + designDatasets.stream().mapToInt(d -> d.getTokenNum() != null ? d.getTokenNum() : 0).sum()
                + costDatasets.stream().mapToInt(d -> d.getTokenNum() != null ? d.getTokenNum() : 0).sum();

        KbInfoRespVO other = new KbInfoRespVO();
        other.setName("其他知识库");
        other.setValue(totalChunk - usedChunk);
        other.setValue1(totalToken - usedToken);
        result.add(other);

        return result;
    }

    /**
     * 辅助方法：根据数据集列表创建 KbInfoRespVO
     */
    private KbInfoRespVO createKbInfo(String name, List<RagFlowDatasetRespVO> datasets) {
        KbInfoRespVO vo = new KbInfoRespVO();
        vo.setName(name);
        int chunkSum = datasets.stream()
                .mapToInt(d -> d.getChunkCount() != null ? d.getChunkCount() : 0)
                .sum();
        int tokenSum = datasets.stream()
                .mapToInt(d -> d.getTokenNum() != null ? d.getTokenNum() : 0)
                .sum();
        vo.setValue(chunkSum);
        vo.setValue1(tokenSum);
        return vo;
    }

    @Override
    public ChunkAndTokenDataRespVO getUpdateInfo(String tenantId) {
        ChunkAndTokenDataRespVO vo = new ChunkAndTokenDataRespVO();

        List<String> times = new ArrayList<>();
        List<Long> tokenValues = new ArrayList<>();
        List<Integer> chunkValues = new ArrayList<>();

        LocalDate now = LocalDate.now();

        // 获取近6个月的时间范围
        for (int i = 5; i >= 0; i--) {
            LocalDate targetMonth = now.minusMonths(i);
            String monthStr = targetMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            times.add(monthStr);
        }

        // 由于 RagFlow API 不直接支持按创建时间筛选文档，
        // 这里简化实现：获取所有标准规范数据集的文档总数，按月统计
        List<String> standardSpecIds = ragFlowDatasetService.getDatasetIdsByPrefix("标准规范");

        // 获取所有数据集的统计数据
        PageResult<RagFlowDatasetRespVO> datasetPage = ragFlowDatasetService.getDatasetPage(
                new cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.RagFlowDatasetPageReqVO());

        List<RagFlowDatasetRespVO> standardDatasets = datasetPage.getList().stream()
                .filter(d -> StrUtil.isNotBlank(d.getName()) && d.getName().startsWith("标准规范"))
                .collect(Collectors.toList());

        // 计算标准规范的总 Token 和 Chunk
        int totalToken = standardDatasets.stream()
                .mapToInt(d -> d.getTokenNum() != null ? d.getTokenNum() : 0)
                .sum();
        int totalChunk = standardDatasets.stream()
                .mapToInt(d -> d.getChunkCount() != null ? d.getChunkCount() : 0)
                .sum();

        // 按月平均分配（简化实现，实际应按创建时间筛选）
        int avgToken = totalToken / 6;
        int avgChunk = totalChunk / 6;

        for (int i = 0; i < 6; i++) {
            // 原项目乘以4，保持一致性
            tokenValues.add((long) avgToken * 4);
            chunkValues.add(avgChunk * 4);
        }

        vo.setNames(times);
        vo.setTokenValues(tokenValues);
        vo.setChunkValues(chunkValues);
        return vo;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取知识图谱节点统计
     *
     * @return 各分类节点数量数组
     */
    private JSONArray getKnowledgeGraphNodeStats() {
        // 批量查询以提高性能
        List<String> cyphers = new ArrayList<>();
        List<String> categories = Arrays.asList(
                "大地测量", "遥感数据获取", "摄影测量", "工程测量",
                "界线与不动产测绘", "海洋测绘", "地图编制", "地理信息系统"
        );

        for (String category : categories) {
            String cypher = String.format(
                    "MATCH (start:%s {name: '%s'})-[*]->(n) WHERE n <> start RETURN COUNT(DISTINCT n) AS total_followees",
                    GRAPH_NODE_TYPE, category
            );
            cyphers.add(cypher);
        }

        try {
            List<JSONArray> results = neo4jHttpClient.executeBatch(cyphers);
            JSONArray aggregated = new JSONArray();
            for (int i = 0; i < results.size() && i < categories.size(); i++) {
                JSONArray data = results.get(i);
                int count = 0;
                if (!data.isEmpty()) {
                    Object val = data.getJSONArray(0).get(0);
                    count = val instanceof Number ? ((Number) val).intValue() : 0;
                }
                aggregated.add(count);
            }
            return aggregated;
        } catch (Exception e) {
            log.error("[Bigscreen] 批量查询知识图谱统计失败", e);
            return new JSONArray();
        }
    }

}
