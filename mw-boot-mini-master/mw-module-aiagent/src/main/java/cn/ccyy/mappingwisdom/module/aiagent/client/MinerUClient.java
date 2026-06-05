package cn.ccyy.mappingwisdom.module.aiagent.client;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;

/**
 * MinerU API 客户端
 *
 * @author 超级管理员
 */
@Component
@Slf4j
public class MinerUClient {

    @Value("${mineru.base-url:http://localhost:8000}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 解析文件
     *
     * @param filePath 文件路径
     * @param fileName 文件名
     * @param options  MinerU 解析参数
     * @return 解析结果
     */
    public MinerUResponse parseFile(String filePath, String fileName, MinerUOptions options) throws IOException {
        log.info("[parseFile][开始解析文件，filePath: {}, fileName: {}, options: {}]", filePath, fileName, options);

        // 1. 构建请求
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // 添加文件
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("文件不存在: " + filePath);
        }
        body.add("files", new FileSystemResource(file));

        // 添加通用参数
        body.add("lang_list", options.getLangList());
        body.add("backend", "hybrid-auto-engine"); // 固定使用混合后端
        body.add("table_enable", String.valueOf(true));
        body.add("formula_enable", String.valueOf(true));
        body.add("start_page_id", String.valueOf(options.getStartPageId()));
        body.add("end_page_id", String.valueOf(options.getEndPageId()));

        // 根据是否返回 ZIP，走不同模式
        if (Boolean.TRUE.equals(options.getResponseFormatZip())) {
            // ZIP 模式：同样传递 return_*，让 MinerU 在 ZIP 中包含更多内容
            body.add("response_format_zip", String.valueOf(true));
            body.add("return_md", String.valueOf(Boolean.TRUE.equals(options.getReturnMd())));
            body.add("return_middle_json", String.valueOf(Boolean.TRUE.equals(options.getReturnMiddleJson())));
            body.add("return_model_output", String.valueOf(Boolean.TRUE.equals(options.getReturnModelOutput())));
            body.add("return_content_list", String.valueOf(Boolean.TRUE.equals(options.getReturnContentList())));
            body.add("return_images", String.valueOf(Boolean.TRUE.equals(options.getReturnImages())));

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            String url = baseUrl + "/file_parse";
            log.info("[parseFile][调用 MinerU API（ZIP 模式），url: {}]", url);

            ResponseEntity<byte[]> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    byte[].class
            );
            if (response.getStatusCode() != HttpStatus.OK) {
                throw new IOException("MinerU API 调用失败，状态码: " + response.getStatusCode());
            }
            byte[] bytes = response.getBody();
            log.info("[parseFile][MinerU API ZIP 响应成功，字节长度: {}]", bytes != null ? bytes.length : 0);

            MinerUResponse result = new MinerUResponse();
            result.setZipBytes(bytes);
            return result;
        } else {
            // JSON 模式
            body.add("response_format_zip", String.valueOf(false));
            body.add("return_md", String.valueOf(Boolean.TRUE.equals(options.getReturnMd())));
            body.add("return_middle_json", String.valueOf(Boolean.TRUE.equals(options.getReturnMiddleJson())));
            body.add("return_model_output", String.valueOf(Boolean.TRUE.equals(options.getReturnModelOutput())));
            body.add("return_content_list", String.valueOf(Boolean.TRUE.equals(options.getReturnContentList())));
            body.add("return_images", String.valueOf(Boolean.TRUE.equals(options.getReturnImages())));

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            String url = baseUrl + "/file_parse";
            log.info("[parseFile][调用 MinerU API（JSON 模式），url: {}]", url);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new IOException("MinerU API 调用失败，状态码: " + response.getStatusCode());
            }

            String responseBody = response.getBody();
            log.info("[parseFile][MinerU API JSON 响应成功，响应长度: {}]",
                    responseBody != null ? responseBody.length() : 0);

            JSONObject root = JSONUtil.parseObj(responseBody);

            MinerUResponse result = new MinerUResponse();

            // MinerU 的结构：{ backend, version, results: { filename: { md_content, model_output, content_list, images... } } }
            JSONObject results = root.getJSONObject("results");
            if (results != null && !results.isEmpty()) {
                // 取第一个文件的结果
                String firstKey = results.keySet().iterator().next();
                JSONObject singleResult = results.getJSONObject(firstKey);
                if (singleResult != null) {
                    // Markdown 内容
                    String mdContent = singleResult.getStr("md_content");
                    result.setMarkdown(mdContent);
                    // 我们将整个 singleResult 作为 JSON 存储，方便后续做知识库/搜索等
                    result.setMiddleJson(singleResult.toString());
                }
            } else {
                // 兼容旧结构：直接在根上找 markdown/middle_json
                String markdown = root.getStr("markdown");
                if (markdown == null) {
                    markdown = root.getStr("md");
                }
                result.setMarkdown(markdown);

                String middleJson = root.getStr("middle_json");
                if (middleJson == null) {
                    middleJson = root.getStr("model_output");
                }
                result.setMiddleJson(middleJson);
            }

            log.info("[parseFile][解析完成，markdown长度: {}, json长度: {}]",
                    result.getMarkdown() != null ? result.getMarkdown().length() : 0,
                    result.getMiddleJson() != null ? result.getMiddleJson().length() : 0);

            return result;
        }
    }

    /**
     * MinerU 响应结果
     */
    @Data
    public static class MinerUResponse {
        /**
         * Markdown 内容
         */
        private String markdown;

        /**
         * 中间 JSON 内容
         */
        private String middleJson;

        /**
         * ZIP 二进制内容（仅在 ZIP 模式下使用）
         */
        private byte[] zipBytes;
    }

    /**
     * MinerU 解析参数
     */
    @Data
    public static class MinerUOptions {
        private String langList = "ch";
        private Boolean returnMd = true;
        private Boolean returnMiddleJson = true;
        private Boolean returnModelOutput = true;
        private Boolean returnContentList = false;
        private Boolean returnImages = true;
        private Boolean responseFormatZip = false;
        private Integer startPageId = 0;
        private Integer endPageId = 99999;
    }
}
