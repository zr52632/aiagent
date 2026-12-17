package cn.iocoder.yudao.module.env.controller.admin.agent.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 智能助手文件上传响应 VO
 * 作用：返回附件编号与解析结果概况，供前端展示与后续对话引用
 */
@Schema(description = "管理后台 - 智能助手文件上传 Response VO")
@Data
public class EnvAgentFileRespVO {

    @Schema(description = "附件编号，发起对话时作为 fileId 传入", example = "1")
    private Long id;

    @Schema(description = "文件名", example = "2026年11月排污月报.docx")
    private String filename;

    @Schema(description = "解析出的原始字符数", example = "3521")
    private Integer charCount;

    @Schema(description = "是否因超长被截断", example = "false")
    private Boolean truncated;

}
