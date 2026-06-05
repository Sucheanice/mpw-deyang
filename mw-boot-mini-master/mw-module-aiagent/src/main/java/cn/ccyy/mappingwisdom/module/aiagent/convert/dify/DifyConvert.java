package cn.ccyy.mappingwisdom.module.aiagent.convert.dify;

import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chat.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.chunk.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.dataset.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.dify.vo.document.*;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.dify.*;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;

/**
 * Dify 数据转换器
 * <p>
 * 负责 JSONObject（来自 Dify API）到 RespVO 的转换
 */
@Mapper
public interface DifyConvert {

    DifyConvert INSTANCE = Mappers.getMapper(DifyConvert.class);

    // ========== Dataset 转换 ==========

    /**
     * 将 DO 转换为 RespVO
     */
    default DifyDatasetRespVO convertDataset(DifyDatasetDO dto) {
        if (dto == null) {
            return null;
        }
        DifyDatasetRespVO vo = new DifyDatasetRespVO();
        vo.setId(dto.getId());
        vo.setExternalId(dto.getExternalId());
        vo.setName(dto.getName());
        vo.setDescription(dto.getDescription());
        vo.setStatus(dto.getStatus());
        vo.setCreateTime(dto.getCreateTime());
        vo.setUpdateTime(dto.getUpdateTime());
        return vo;
    }

    /**
     * 将 JSONObject（Dify API 响应）转换为 Dataset RespVO
     */
    default DifyDatasetRespVO convertDatasetFromApi(JSONObject json) {
        if (json == null) {
            return null;
        }
        DifyDatasetRespVO vo = new DifyDatasetRespVO();
        vo.setExternalId(json.getStr("id"));
        vo.setName(json.getStr("name"));
        vo.setDescription(json.getStr("description"));
        return vo;
    }

    /**
     * 将 JSONArray 转换为 Dataset 列表
     */
    default List<DifyDatasetRespVO> convertDatasetList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<DifyDatasetRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertDatasetFromApi(array.getJSONObject(i)));
        }
        return list;
    }

    // ========== Document 转换 ==========

    /**
     * 将 DO 转换为 RespVO
     */
    default DifyDocumentRespVO convertDocument(DifyDocumentDO dto) {
        if (dto == null) {
            return null;
        }
        DifyDocumentRespVO vo = new DifyDocumentRespVO();
        vo.setId(dto.getId());
        vo.setDatasetId(dto.getDatasetId());
        vo.setExternalId(dto.getExternalId());
        vo.setName(dto.getName());
        vo.setSize(dto.getSize());
        vo.setStatus(dto.getStatus());
        vo.setTokenCount(dto.getTokenCount());
        vo.setChunkCount(dto.getChunkCount());
        vo.setCreateTime(dto.getCreateTime());
        vo.setUpdateTime(dto.getUpdateTime());
        return vo;
    }

    /**
     * 将 JSONObject（Dify API 响应）转换为 Document RespVO
     */
    default DifyDocumentRespVO convertDocumentFromApi(JSONObject json) {
        if (json == null) {
            return null;
        }
        DifyDocumentRespVO vo = new DifyDocumentRespVO();
        vo.setExternalId(json.getStr("id"));
        vo.setName(json.getStr("name"));
        vo.setSize(json.getLong("size"));
        vo.setStatus(json.getStr("status"));
        vo.setTokenCount(json.getInt("token_count"));
        vo.setChunkCount(json.getInt("chunk_count"));
        
        // 解析进度信息
        JSONObject statistics = json.getJSONObject("statistics");
        if (statistics != null) {
            vo.setTokenCount(statistics.getInt("token_count"));
            vo.setChunkCount(statistics.getInt("chunk_count"));
        }
        
        // 设置状态文本
        String status = json.getStr("status");
        vo.setStatusText(convertStatusText(status));
        
        return vo;
    }

    /**
     * 转换状态文本
     */
    default String convertStatusText(String status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case "pending" -> "等待中";
            case "indexing" -> "索引中";
            case "completed" -> "已完成";
            case "failed" -> "失败";
            default -> status;
        };
    }

    /**
     * 将 JSONArray 转换为 Document 列表
     */
    default List<DifyDocumentRespVO> convertDocumentList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<DifyDocumentRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertDocumentFromApi(array.getJSONObject(i)));
        }
        return list;
    }

    // ========== Chunk 转换 ==========

    /**
     * 将 JSONObject（Dify API 响应）转换为 Chunk RespVO
     */
    default DifyChunkRespVO convertChunkFromApi(JSONObject json) {
        if (json == null) {
            return null;
        }
        DifyChunkRespVO vo = new DifyChunkRespVO();
        vo.setExternalId(json.getStr("id"));
        vo.setContent(json.getStr("content"));
        vo.setTokens(json.getInt("tokens"));
        vo.setIndex(json.getInt("index"));
        return vo;
    }

    /**
     * 将 JSONArray 转换为 Chunk 列表
     */
    default List<DifyChunkRespVO> convertChunkList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<DifyChunkRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertChunkFromApi(array.getJSONObject(i)));
        }
        return list;
    }

    // ========== Conversation 转换 ==========

    /**
     * 将 JSONObject（Dify API 响应）转换为 Conversation RespVO
     */
    default DifyConversationRespVO convertConversationFromApi(JSONObject json) {
        if (json == null) {
            return null;
        }
        DifyConversationRespVO vo = new DifyConversationRespVO();
        vo.setExternalId(json.getStr("id"));
        vo.setSummary(json.getStr("summary"));
        vo.setUserId(json.getStr("user_id"));
        return vo;
    }

    /**
     * 将 JSONArray 转换为 Conversation 列表
     */
    default List<DifyConversationRespVO> convertConversationList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<DifyConversationRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertConversationFromApi(array.getJSONObject(i)));
        }
        return list;
    }

    // ========== Message 转换 ==========

    /**
     * 将 JSONObject（Dify API 响应）转换为 Message RespVO
     */
    default DifyMessageRespVO convertMessageFromApi(JSONObject json) {
        if (json == null) {
            return null;
        }
        DifyMessageRespVO vo = new DifyMessageRespVO();
        vo.setMessageId(json.getStr("id"));
        vo.setConversationId(json.getStr("conversation_id"));
        vo.setRole(json.getStr("role"));
        vo.setContent(json.getStr("answer"));
        vo.setTokens(json.getInt("tokens"));
        
        // 解析引用
        JSONArray citation = json.getJSONArray("citation");
        if (citation != null && !citation.isEmpty()) {
            List<Object> citationList = new ArrayList<>();
            for (int i = 0; i < citation.size(); i++) {
                citationList.add(citation.get(i));
            }
        }
        
        return vo;
    }

    /**
     * 将 JSONArray 转换为 Message 列表
     */
    default List<DifyMessageRespVO> convertMessageList(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return new ArrayList<>();
        }
        List<DifyMessageRespVO> list = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            list.add(convertMessageFromApi(array.getJSONObject(i)));
        }
        return list;
    }

}
