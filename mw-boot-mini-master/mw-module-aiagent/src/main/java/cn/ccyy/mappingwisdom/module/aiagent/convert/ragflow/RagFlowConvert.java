package cn.ccyy.mappingwisdom.module.aiagent.convert.ragflow;

import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ragflow.vo.*;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;

/**
 * RagFlow 数据转换器
 * <p>
 * 负责 JSONObject（来自 RagFlow API）到 RespVO 的转换
 */
@Mapper
public interface RagFlowConvert {

    RagFlowConvert INSTANCE = Mappers.getMapper(RagFlowConvert.class);

    // ========== Dataset 转换 ==========

    /**
     * 将 JSONObject 转换为 Dataset RespVO
     */
    default RagFlowDatasetRespVO convertDataset(JSONObject json) {
        if (json == null) {
            return null;
        }
        RagFlowDatasetRespVO vo = new RagFlowDatasetRespVO();
        vo.setId(json.getStr("id"));
        vo.setName(json.getStr("name"));
        vo.setDescription(json.getStr("description"));
        vo.setLanguage(json.getStr("language"));
        vo.setEmbeddingModel(json.getStr("embedding_model"));
        vo.setPermission(json.getStr("permission"));
        vo.setChunkMethod(json.getStr("chunk_method"));
        vo.setDocumentCount(json.getInt("document_count"));
        vo.setChunkCount(json.getInt("chunk_count"));
        vo.setTokenNum(json.getInt("token_num"));
        vo.setCreateTime(json.getLong("create_time"));
        vo.setCreateDate(json.getStr("create_date"));
        vo.setUpdateTime(json.getLong("update_time"));
        vo.setUpdateDate(json.getStr("update_date"));
        vo.setCreatedBy(json.getStr("created_by"));
        vo.setTenantId(json.getStr("tenant_id"));
        vo.setSimilarityThreshold(json.getDouble("similarity_threshold"));
        vo.setVectorSimilarityWeight(json.getDouble("vector_similarity_weight"));
        vo.setParserConfig(json.getJSONObject("parser_config"));
        vo.setAvatar(json.getStr("avatar"));
        vo.setStatus(json.getStr("status"));
        return vo;
    }

    /**
     * 将 JSONArray 转换为 Dataset 列表
     */
    default List<RagFlowDatasetRespVO> convertDatasetList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<RagFlowDatasetRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertDataset(array.getJSONObject(i)));
        }
        return list;
    }

    // ========== Document 转换 ==========

    /**
     * 将 JSONObject 转换为 Document RespVO
     */
    default RagFlowDocumentRespVO convertDocument(JSONObject json) {
        if (json == null) {
            return null;
        }
        RagFlowDocumentRespVO vo = new RagFlowDocumentRespVO();
        vo.setId(json.getStr("id"));
        vo.setKnowledgebaseId(json.getStr("knowledgebase_id"));
        vo.setName(json.getStr("name"));
        vo.setType(json.getStr("type"));
        vo.setChunkMethod(json.getStr("chunk_method"));
        vo.setChunkCount(json.getInt("chunk_count"));
        vo.setTokenCount(json.getInt("token_count"));
        vo.setCreateTime(json.getLong("create_time"));
        vo.setCreateDate(json.getStr("create_date"));
        vo.setUpdateTime(json.getLong("update_time"));
        vo.setUpdateDate(json.getStr("update_date"));
        vo.setCreatedBy(json.getStr("created_by"));
        vo.setParserConfig(json.get("parser_config"));
        vo.setStatus(json.getStr("status"));
        vo.setLocation(json.getStr("location"));
        vo.setSize(json.getLong("size"));
        vo.setSourceType(json.getStr("source_type"));
        vo.setProgress(json.getDouble("progress"));
        vo.setProgressMsg(json.getStr("progress_msg"));
        vo.setRun(json.getStr("run"));
        return vo;
    }

    /**
     * 将 JSONArray 转换为 Document 列表
     */
    default List<RagFlowDocumentRespVO> convertDocumentList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<RagFlowDocumentRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertDocument(array.getJSONObject(i)));
        }
        return list;
    }

    // ========== Chunk 转换 ==========

    /**
     * 将 JSONObject 转换为 Chunk RespVO
     */
    default RagFlowChunkRespVO convertChunk(JSONObject json) {
        if (json == null) {
            return null;
        }
        RagFlowChunkRespVO vo = new RagFlowChunkRespVO();
        vo.setId(json.getStr("id"));
        vo.setDocumentId(json.getStr("document_id"));
        vo.setContent(json.getStr("content"));
        vo.setDocnmKwd(json.getStr("docnm_kwd"));
        vo.setAvailableInt(json.getInt("available_int"));
        vo.setImageId(json.getStr("image_id"));
        vo.setImportantKeywords(json.getStr("important_keywords"));
        vo.setPositions(json.get("positions"));
        return vo;
    }

    /**
     * 将 JSONArray 转换为 Chunk 列表
     */
    default List<RagFlowChunkRespVO> convertChunkList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<RagFlowChunkRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertChunk(array.getJSONObject(i)));
        }
        return list;
    }

}
