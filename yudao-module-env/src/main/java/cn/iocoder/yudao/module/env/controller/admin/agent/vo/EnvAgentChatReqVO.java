package cn.iocoder.yudao.module.env.controller.admin.agent.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 排污智能助手对话请求 VO
 * 作用：承载前端一次提问的内容与会话编号
 */
@Schema(description = "管理后台 - 排污智能助手对话 Request VO")
@Data
public class EnvAgentChatReqVO {

    @Schema(description = "会话编号，同一编号保持多轮上下文；不传则每次独立", example = "conv-001")
    @Size(max = 64, message = "会话编号长度不能超过 64")
    private String conversationId;

    @Schema(description = "用户问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "DEV001 现在在线吗，最近 24 小时温度多少")
    @NotBlank(message = "问题不能为空")
    @Size(max = 500, message = "问题长度不能超过 500")
    private String question;

    @Schema(description = "附件编号（先调用 /upload 上传 Word/Excel 得到，不传则纯文本对话）", example = "1")
    private Long fileId;

}
