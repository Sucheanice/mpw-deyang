package cn.ccyy.mappingwisdom.module.aiagent.service.ocrtask;

import java.util.*;
import javax.validation.*;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ocrtask.AiAgentDO;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

/**
 * ocr文档解析任务 Service 接口
 *
 * @author 超级管理员
 */
public interface AiAgentService {

    /**
     * 创建ocr文档解析任务
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAiAgent(@Valid AiAgentSaveReqVO createReqVO);

    /**
     * 更新ocr文档解析任务
     *
     * @param updateReqVO 更新信息
     */
    void updateAiAgent(@Valid AiAgentSaveReqVO updateReqVO);

    /**
     * 删除ocr文档解析任务
     *
     * @param id 编号
     */
    void deleteAiAgent(Long id);

    /**
    * 批量删除ocr文档解析任务
    *
    * @param ids 编号
    */
    void deleteAiAgentListByIds(List<Long> ids);

    /**
     * 获得ocr文档解析任务
     *
     * @param id 编号
     * @return ocr文档解析任务
     */
    AiAgentDO getAiAgent(Long id);

    /**
     * 获得ocr文档解析任务分页
     *
     * @param pageReqVO 分页查询
     * @return ocr文档解析任务分页
     */
    PageResult<AiAgentDO> getAiAgentPage(AiAgentPageReqVO pageReqVO);

    /**
     * 上传文档并创建解析任务
     *
     * @param file 文件
     * @return 任务ID
     */
    Long uploadAndParseDocument(MultipartFile file, DocumentUploadReqVO optionsVO) throws IOException;

    /**
     * 异步解析文档
     *
     * @param taskId 任务ID
     */
    void parseDocumentAsync(Long taskId);

    /**
     * 下载解析结果文件
     *
     * @param id 任务ID
     * @param fileType 文件类型（zip/md/json）
     * @param response HTTP 响应
     * @throws IOException 文件操作异常
     */
    void downloadResultFile(Long id, String fileType, javax.servlet.http.HttpServletResponse response) throws IOException;

}