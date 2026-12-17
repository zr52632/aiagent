package cn.iocoder.yudao.module.env.controller.admin.agent;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.env.controller.admin.agent.vo.EnvAgentChatReqVO;
import cn.iocoder.yudao.module.env.controller.admin.agent.vo.EnvAgentFileRespVO;
import cn.iocoder.yudao.module.env.service.agent.EnvAgentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 排污智能助手 Controller
 * 作用：对外提供平台内嵌对话与附件上传接口（路径 /env/agent/*），回答设备状态、遥测分析、告警查询及 Word/Excel 文档分析（只读）
 */
@Tag(name = "管理后台 - 排污智能助手")
@RestController
@RequestMapping("/env/agent")
@Validated
public class EnvAgentController {

    @Resource
    private EnvAgentService envAgentService;

    /** 作用：流式对话入口，SSE 事件 delta（文本增量）/ done（结束）/ error（错误）；可带 fileId 引用已上传附件 */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "对话（流式）", description = "SSE 事件：delta 文本增量（JSON：{\"content\":\"...\"}）、done 结束、error 错误（JSON：{\"message\":\"...\"}）")
    public SseEmitter chat(@Valid @RequestBody EnvAgentChatReqVO reqVO) {
        return envAgentService.chat(getLoginUserId(), reqVO);
    }

    /** 作用：上传 Word/Excel/csv/txt 附件并解析为文本，返回附件编号供对话引用 */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传附件（解析文本）", description = "支持 .docx / .xlsx / .xls / .csv / .txt，最大 10MB；返回附件编号后随 /chat 的 fileId 传入")
    public CommonResult<EnvAgentFileRespVO> upload(@RequestParam("file") MultipartFile file) {
        return success(envAgentService.uploadFile(getLoginUserId(), file));
    }

}
