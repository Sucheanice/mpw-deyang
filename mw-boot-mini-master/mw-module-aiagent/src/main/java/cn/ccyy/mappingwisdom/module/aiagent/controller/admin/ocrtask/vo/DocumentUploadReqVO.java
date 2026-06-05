package cn.ccyy.mappingwisdom.module.aiagent.controller.admin.ocrtask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 上传文档 Request VO")
@Data
public class DocumentUploadReqVO {

    @Schema(description = "文件附件（支持 PDF、PNG、JPG 等格式）", requiredMode = Schema.RequiredMode.REQUIRED,
            type = "string", format = "binary")
    @NotNull(message = "文件附件不能为空")
    private MultipartFile file;

    // ===== MinerU 解析参数（提供给用户配置，已设置合理默认值） =====

    @Schema(description = "语言列表（对应 MinerU 的 lang_list）", example = "ch")
    private String langList = "ch";

    @Schema(description = "是否返回 Markdown（对应 return_md）", example = "true")
    private Boolean returnMd = true;

    @Schema(description = "是否返回中间 JSON（对应 return_middle_json）", example = "true")
    private Boolean returnMiddleJson = true;

    @Schema(description = "是否返回模型输出 JSON（对应 return_model_output）", example = "true")
    private Boolean returnModelOutput = true;

    @Schema(description = "是否返回 content list JSON（对应 return_content_list）", example = "false")
    private Boolean returnContentList = false;

    @Schema(description = "是否返回提取图片（对应 return_images）", example = "true")
    private Boolean returnImages = true;

    @Schema(description = "是否以 ZIP 形式返回结果（对应 response_format_zip）", example = "false")
    private Boolean responseFormatZip = false;

    @Schema(description = "起始页（从 0 开始，对应 start_page_id）", example = "0")
    private Integer startPageId = 0;

    @Schema(description = "结束页（从 0 开始，对应 end_page_id）", example = "99999")
    private Integer endPageId = 99999;

}
