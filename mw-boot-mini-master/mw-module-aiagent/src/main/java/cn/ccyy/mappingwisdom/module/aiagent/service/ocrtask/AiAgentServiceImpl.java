package cn.ccyy.mappingwisdom.module.aiagent.service.ocrtask;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ZipUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

import cn.ccyy.mappingwisdom.module.aiagent.client.MinerUClient;
import cn.ccyy.mappingwisdom.module.aiagent.client.MinerUClient.MinerUOptions;
import cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo.*;
import cn.ccyy.mappingwisdom.module.aiagent.dal.dataobject.ocrtask.AiAgentDO;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageResult;
import cn.ccyy.mappingwisdom.framework.common.pojo.PageParam;
import cn.ccyy.mappingwisdom.framework.common.util.object.BeanUtils;
import cn.ccyy.mappingwisdom.framework.security.core.util.SecurityFrameworkUtils;

import cn.ccyy.mappingwisdom.module.aiagent.dal.mysql.ocrtask.AiAgentMapper;

import static cn.ccyy.mappingwisdom.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.ccyy.mappingwisdom.framework.common.util.collection.CollectionUtils.convertList;
import static cn.ccyy.mappingwisdom.framework.common.util.collection.CollectionUtils.diffList;
import static cn.ccyy.mappingwisdom.module.aiagent.enums.ErrorCodeConstants.*;

/**
 * ocr文档解析任务 Service 实现类
 *
 * @author 超级管理员
 */
@Service
@Validated
@Slf4j
public class AiAgentServiceImpl implements AiAgentService {

    @Resource
    private AiAgentMapper aiAgentMapper;

    @Resource
    private MinerUClient minerUClient;

    @Value("${document.upload-dir:./data/upload}")
    private String uploadDir;

    @Value("${document.result-dir:./data/result}")
    private String resultDir;

    @Override
    public Long createAiAgent(AiAgentSaveReqVO createReqVO) {
        // 插入
        AiAgentDO aiAgent = BeanUtils.toBean(createReqVO, AiAgentDO.class);
        aiAgentMapper.insert(aiAgent);

        // 返回
        return aiAgent.getId();
    }

    @Override
    public void updateAiAgent(AiAgentSaveReqVO updateReqVO) {
        // 校验存在
        validateAiAgentExists(updateReqVO.getId());
        // 更新
        AiAgentDO updateObj = BeanUtils.toBean(updateReqVO, AiAgentDO.class);
        aiAgentMapper.updateById(updateObj);
    }

    @Override
    public void deleteAiAgent(Long id) {
        // 校验存在
        validateAiAgentExists(id);
        // 删除
        aiAgentMapper.deleteById(id);
    }

    @Override
        public void deleteAiAgentListByIds(List<Long> ids) {
        // 删除
        aiAgentMapper.deleteByIds(ids);
        }


    private void validateAiAgentExists(Long id) {
        if (aiAgentMapper.selectById(id) == null) {
            throw exception(AI_AGENT_NOT_EXISTS);
        }
    }

    @Override
    public AiAgentDO getAiAgent(Long id) {
        return aiAgentMapper.selectById(id);
    }

    @Override
    public PageResult<AiAgentDO> getAiAgentPage(AiAgentPageReqVO pageReqVO) {
        return aiAgentMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long uploadAndParseDocument(MultipartFile file, DocumentUploadReqVO optionsVO) throws IOException {
        // 1. 校验文件
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (StrUtil.isBlank(originalFilename)) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 2. 保存文件到本地
        String filePath = saveUploadFile(file);
        log.info("[uploadAndParseDocument][文件保存成功，filePath: {}]", filePath);

        // 3. 创建任务记录
        AiAgentDO task = new AiAgentDO();
        task.setFileName(originalFilename);
        task.setFilePath(filePath);
        task.setFileSize(file.getSize());
        task.setFileType(getFileType(originalFilename));
        task.setStatus(0); // 待处理
        task.setUserId(SecurityFrameworkUtils.getLoginUserId());
        aiAgentMapper.insert(task);

        log.info("[uploadAndParseDocument][任务创建成功，taskId: {}]", task.getId());

        // 4. 组装 MinerU 解析参数
        MinerUOptions options = buildOptions(optionsVO);

        // 5. 触发异步解析
        parseDocumentAsync(task.getId(), options);

        return task.getId();
    }

    @Override
    @Async
    public void parseDocumentAsync(Long taskId) {
        // 当前从任务中还拿不到用户当时选择的参数，这里先使用默认参数
        MinerUOptions options = new MinerUOptions();
        doParseDocument(taskId, options);
    }

    /**
     * 实际解析逻辑，支持自定义 MinerUOptions
     */
    public void parseDocumentAsync(Long taskId, MinerUOptions options) {
        doParseDocument(taskId, options);
    }

    private void doParseDocument(Long taskId, MinerUOptions options) {
        log.info("[parseDocumentAsync][开始异步解析，taskId: {}]", taskId);

        try {
            // 1. 读取任务信息
            AiAgentDO task = aiAgentMapper.selectById(taskId);
            if (task == null || task.getStatus() != 0) {
                log.warn("[parseDocumentAsync][任务不存在或已处理，taskId: {}]", taskId);
                return;
            }

            // 2. 更新状态为"处理中"
            task.setStatus(1);
            task.setStartTime(LocalDateTime.now());
            aiAgentMapper.updateById(task);
            log.info("[parseDocumentAsync][任务状态更新为处理中，taskId: {}]", taskId);

            // 3. 调用 MinerU API
            MinerUClient.MinerUResponse response = minerUClient.parseFile(
                    task.getFilePath(),
                    task.getFileName(),
                    options
            );

            // 4. 保存解析结果
            String mdPath = null;
            String jsonPath = null;
            String zipPath = null;
            String originalFileName = task.getFileName();

            if (Boolean.TRUE.equals(options.getResponseFormatZip())) {
                // ZIP 模式
                zipPath = saveResultFile(taskId, originalFileName, response.getZipBytes(), "zip");
            } else {
                // JSON 模式
                mdPath = saveResultFile(taskId, originalFileName, response.getMarkdown(), "md");
                jsonPath = saveResultFile(taskId, originalFileName, response.getMiddleJson(), "json");
            }

            // 5. 更新任务状态为"成功"
            task.setStatus(2);
            task.setResultMdPath(mdPath);
            task.setResultJsonPath(jsonPath);
            // 假设你已在 DO 和表中添加 resultZipPath 字段
            task.setResultZipPath(zipPath);
            task.setFinishTime(LocalDateTime.now());
            aiAgentMapper.updateById(task);

            log.info("[parseDocumentAsync][解析成功，taskId: {}, mdPath: {}, jsonPath: {}]", 
                    taskId, mdPath, jsonPath);

        } catch (Exception e) {
            // 6. 处理失败，更新状态为"失败"
            log.error("[parseDocumentAsync][解析失败，taskId: {}]", taskId, e);
            AiAgentDO task = aiAgentMapper.selectById(taskId);
            if (task != null) {
                task.setStatus(3);
                task.setErrorMsg(e.getMessage());
                task.setFinishTime(LocalDateTime.now());
                aiAgentMapper.updateById(task);
            }
        }
    }

    /**
     * 保存上传的文件
     */
    private String saveUploadFile(MultipartFile file) throws IOException {
        // 处理路径：如果是相对路径，转换为绝对路径（相对于项目根目录）
        String absoluteUploadDir = getAbsolutePath(uploadDir);
        
        // 确保上传目录存在
        FileUtil.mkdir(absoluteUploadDir);

        // 生成文件名（使用时间戳 + 原文件名）
        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);
        String baseName = FileUtil.mainName(originalFilename);
        String fileName = baseName + "_" + System.currentTimeMillis() + "." + extension;
        String filePath = absoluteUploadDir + File.separator + fileName;

        // 保存文件
        File targetFile = new File(filePath);
        file.transferTo(targetFile);
        
        log.info("[saveUploadFile][文件保存成功，filePath: {}]", filePath);

        return filePath;
    }

    /**
     * 保存解析结果文件
     */
    private String saveResultFile(Long taskId, String originalFileName, String content, String extension) throws IOException {
        if (StrUtil.isBlank(content)) {
            return null;
        }
        return saveResultFile(taskId, originalFileName, content.getBytes("UTF-8"), extension);
    }

    /**
     * 保存解析结果文件（字节流）
     * 文件名格式：{原始文件名主名}_{任务ID}.{扩展名}
     */
    private String saveResultFile(Long taskId, String originalFileName, byte[] content, String extension) throws IOException {
        if (content == null || content.length == 0) {
            return null;
        }

        // 处理路径：如果是相对路径，转换为绝对路径（相对于项目根目录）
        String absoluteResultDir = getAbsolutePath(resultDir);

        // 确保结果目录存在
        FileUtil.mkdir(absoluteResultDir);

        // 生成文件名：{原始文件名主名}_{任务ID}.{扩展名}
        String baseName = StrUtil.isNotBlank(originalFileName) ? 
            FileUtil.mainName(originalFileName) : "result";
        String fileName = baseName + "_" + taskId + "." + extension;
        String filePath = absoluteResultDir + File.separator + fileName;

        // 保存文件
        Files.write(Paths.get(filePath), content);

        log.info("[saveResultFile][结果文件保存成功，filePath: {}]", filePath);

        return filePath;
    }

    /**
     * 获取绝对路径
     * 如果是相对路径，转换为绝对路径（相对于项目根目录或系统临时目录）
     */
    private String getAbsolutePath(String path) {
        if (StrUtil.isBlank(path)) {
            return path;
        }
        File file = new File(path);
        if (file.isAbsolute()) {
            return path;
        }
        // 相对路径：去掉开头的 ./ 或 .\，然后使用项目根目录
        String normalizedPath = path.replaceAll("^[\\./\\\\]+", ""); // 去掉开头的 ./ 或 .\ 或 /
        String baseDir = System.getProperty("user.dir");
        return new File(baseDir, normalizedPath).getAbsolutePath();
    }

    /**
     * 获取文件类型
     */
    private String getFileType(String filename) {
        if (StrUtil.isBlank(filename)) {
            return "";
        }
        String extension = FileUtil.extName(filename).toLowerCase();
        return extension;
    }

    /**
     * 构建 MinerU 解析参数
     */
    private MinerUOptions buildOptions(DocumentUploadReqVO vo) {
        MinerUOptions options = new MinerUOptions();
        options.setLangList(StrUtil.emptyToDefault(vo.getLangList(), "ch"));
        options.setReturnMd(vo.getReturnMd());
        options.setReturnMiddleJson(vo.getReturnMiddleJson());
        options.setReturnModelOutput(vo.getReturnModelOutput());
        options.setReturnContentList(vo.getReturnContentList());
        options.setReturnImages(vo.getReturnImages());
        options.setResponseFormatZip(vo.getResponseFormatZip());
        options.setStartPageId(vo.getStartPageId());
        options.setEndPageId(vo.getEndPageId());
        return options;
    }

    @Override
    public void downloadResultFile(Long id, String fileType, javax.servlet.http.HttpServletResponse response) throws IOException {
        // 1. 查询任务
        AiAgentDO task = aiAgentMapper.selectById(id);
        if (task == null) {
            throw exception(AI_AGENT_NOT_EXISTS);
        }

        // 2. 智能合并下载逻辑
        byte[] content;
        String fileName;
        String baseName = StrUtil.isNotBlank(task.getFileName()) ? 
            FileUtil.mainName(task.getFileName()) : "result";

        // 2.1 如果有ZIP文件，直接下载ZIP
        if (StrUtil.isNotBlank(task.getResultZipPath())) {
            File zipFile = getNormalizedFile(task.getResultZipPath());
            if (zipFile.exists() && zipFile.isFile()) {
                content = Files.readAllBytes(zipFile.toPath());
                fileName = baseName + "_" + id + ".zip";
                log.info("[downloadResultFile][直接下载ZIP文件，filePath: {}, fileName: {}]", 
                    zipFile.getAbsolutePath(), fileName);
            } else {
                throw new IOException("ZIP文件不存在: " + zipFile.getAbsolutePath());
            }
        } 
        // 2.2 如果没有ZIP，动态打包所有可用文件
        else {
            List<String> filePaths = new ArrayList<>();
            List<ByteArrayInputStream> fileStreams = new ArrayList<>();
            
            // 收集所有可用的文件
            if (StrUtil.isNotBlank(task.getResultMdPath())) {
                File mdFile = getNormalizedFile(task.getResultMdPath());
                if (mdFile.exists() && mdFile.isFile()) {
                    filePaths.add(baseName + "_" + id + ".md");
                    fileStreams.add(new ByteArrayInputStream(Files.readAllBytes(mdFile.toPath())));
                }
            }
            
            if (StrUtil.isNotBlank(task.getResultJsonPath())) {
                File jsonFile = getNormalizedFile(task.getResultJsonPath());
                if (jsonFile.exists() && jsonFile.isFile()) {
                    filePaths.add(baseName + "_" + id + ".json");
                    fileStreams.add(new ByteArrayInputStream(Files.readAllBytes(jsonFile.toPath())));
                }
            }
            
            if (filePaths.isEmpty()) {
                throw new IOException("该任务没有可下载的解析结果");
            }
            
            // 动态打包为ZIP
            ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
            String[] paths = filePaths.toArray(new String[0]);
            ByteArrayInputStream[] streams = fileStreams.toArray(new ByteArrayInputStream[0]);
            ZipUtil.zip(zipOutputStream, paths, streams);
            content = zipOutputStream.toByteArray();
            fileName = baseName + "_" + id + ".zip";
            
            log.info("[downloadResultFile][动态打包下载，包含文件数: {}, fileName: {}]", 
                filePaths.size(), fileName);
        }

        // 3. 设置响应头并输出文件
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", 
            "attachment;filename=" + java.net.URLEncoder.encode(fileName, "UTF-8"));
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
        response.getOutputStream().flush();
    }

    /**
     * 规范化文件路径并返回File对象
     */
    private File getNormalizedFile(String filePath) throws IOException {
        // 处理文件路径：规范化路径（去掉多余的 ./ 或 .\）
        String normalizedFilePath = filePath.replaceAll("\\\\\\.\\\\", "\\\\").replaceAll("/\\./", "/");
        normalizedFilePath = normalizedFilePath.replaceAll("^[\\./\\\\]+", ""); // 去掉开头的 ./ 或 .\
        
        File file = new File(normalizedFilePath);
        if (!file.isAbsolute()) {
            // 如果是相对路径，转换为绝对路径
            file = new File(getAbsolutePath(resultDir), normalizedFilePath);
        }
        // 规范化路径（处理 Windows 路径中的 .\ 问题）
        file = file.getAbsoluteFile();
        String canonicalPath = file.getCanonicalPath();
        return new File(canonicalPath);
    }

}