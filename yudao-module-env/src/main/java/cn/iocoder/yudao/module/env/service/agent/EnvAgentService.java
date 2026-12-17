package cn.iocoder.yudao.module.env.service.agent;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.module.env.controller.admin.agent.vo.EnvAgentChatReqVO;
import cn.iocoder.yudao.module.env.controller.admin.agent.vo.EnvAgentFileRespVO;
import cn.iocoder.yudao.module.env.dal.dataobject.agent.EnvAgentFileDO;
import cn.iocoder.yudao.module.env.dal.dataobject.agent.EnvAgentMessageDO;
import cn.iocoder.yudao.module.env.dal.mysql.agent.EnvAgentFileMapper;
import cn.iocoder.yudao.module.env.dal.mysql.agent.EnvAgentMessageMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.AGENT_FILE_INVALID;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.AGENT_FILE_NOT_EXISTS;

/**
 * 排污智能助手 Service
 * 作用：编排“用户提问（可带 Word/Excel 附件）→ LLM 决定调用只读工具 → 流式回答”的 Agent 循环，通过 SSE 推给前端
 * 说明：会话历史落库 env_agent_message，附件文本落库 env_agent_file；均按 user_id 做归属校验
 */
@Slf4j
@Service
public class EnvAgentService {

    /** 系统提示词：限定只读问答边界，禁止编造数据 */
    private static final String SYSTEM_PROMPT = """
            你是“城市排污管控平台”的内置智能助手，负责回答设备状态、遥测数据、告警记录以及用户上传文档（Word/Excel）的分析问题。
            必须遵守：
            1. 涉及设备状态、遥测数值、告警记录的问题，必须先调用对应工具查询，再基于工具返回结果回答；
            2. 严禁编造设备名称、数值或告警记录，工具没有返回数据时明确说明“未查询到相关数据”；
            3. 回答使用简体中文，先给结论，再列关键数据（带单位和时间范围），保持简洁；
            4. 你没有修改任何数据的能力，只能做只读查询；与排污监测和上传文档无关的问题礼貌说明能力范围；
            5. 当用户消息带有【附件】内容时，严格基于附件文本作答，不得编造附件中没有的数据；汇总类内容优先用 Markdown 表格呈现。
            """;
    /** 每次对话携带的历史消息条数上限（一问一答算 2 条），控制回灌给模型的上下文体积 */
    private static final int MAX_HISTORY_MESSAGES = 8;
    /** SSE 连接超时时间（毫秒） */
    private static final long SSE_TIMEOUT_MILLIS = 180_000L;
    /** 上传文件大小上限：10MB */
    private static final long MAX_UPLOAD_SIZE = 10L * 1024 * 1024;
    /** 支持解析的附件扩展名（小写） */
    private static final Set<String> SUPPORTED_FILE_TYPES = Set.of("docx", "xlsx", "xls", "csv", "txt");

    @Resource
    private ChatModel chatModel;
    @Resource
    private EnvAgentTools envAgentTools;
    @Resource
    private EnvAgentMessageMapper envAgentMessageMapper;
    @Resource
    private EnvAgentFileMapper envAgentFileMapper;
    @Resource
    private EnvAgentFileParser envAgentFileParser;

    /**
     * 作用：上传并解析 Word/Excel/csv/txt 文件，解析文本存库后返回附件编号
     * 文件格式不支持、内容为空、超限等抛业务异常（消息可直接展示给用户）
     */
    public EnvAgentFileRespVO uploadFile(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw exception(AGENT_FILE_INVALID, "上传文件不能为空");
        }
        if (file.getSize() > MAX_UPLOAD_SIZE) {
            throw exception(AGENT_FILE_INVALID, "文件大小不能超过 10MB");
        }
        // 只取文件名本身，兼容浏览器传入的 Windows / Unix 路径
        String originalFilename = StrUtil.blankToDefault(file.getOriginalFilename(), "未命名文件");
        String filename = StrUtil.subAfter(originalFilename.replace('\\', '/'), "/", true);
        String fileType = StrUtil.subAfter(filename, ".", true).toLowerCase(Locale.ROOT);
        if (!SUPPORTED_FILE_TYPES.contains(fileType)) {
            throw exception(AGENT_FILE_INVALID, "仅支持 .docx / .xlsx / .xls / .csv / .txt 文件");
        }
        // 解析文件为文本，解析异常统一转成可读提示
        EnvAgentFileParser.ParsedFile parsed;
        try {
            parsed = envAgentFileParser.parse(fileType, file.getBytes());
        } catch (IOException e) {
            log.warn("[uploadFile][用户({}) 读取上传文件失败]", userId, e);
            throw exception(AGENT_FILE_INVALID, "读取上传文件失败");
        } catch (IllegalArgumentException e) {
            throw exception(AGENT_FILE_INVALID, e.getMessage());
        }
        // 解析结果落库，后续对话凭 fileId 引用
        EnvAgentFileDO record = new EnvAgentFileDO()
                .setUserId(userId)
                .setFilename(filename)
                .setFileType(fileType)
                .setCharCount(parsed.charCount())
                .setContent(parsed.content())
                .setCreateTime(LocalDateTime.now());
        envAgentFileMapper.insert(record);
        EnvAgentFileRespVO resp = new EnvAgentFileRespVO();
        resp.setId(record.getId());
        resp.setFilename(filename);
        resp.setCharCount(parsed.charCount());
        resp.setTruncated(parsed.truncated());
        return resp;
    }

    /**
     * 作用：发起一轮流式对话，返回 SSE 连接
     * 事件约定：delta（JSON 文本增量）、error（JSON 错误信息）、done（正常结束）
     */
    public SseEmitter chat(Long userId, EnvAgentChatReqVO reqVO) {
        // 会话编号缺省为 default：同一用户的多轮对话归到同一组
        String conversationId = StrUtil.blankToDefault(reqVO.getConversationId(), "default");
        String question = StrUtil.trim(reqVO.getQuestion());

        // 附件校验：只能引用自己上传的附件
        EnvAgentFileDO file = null;
        if (reqVO.getFileId() != null) {
            file = envAgentFileMapper.selectById(reqVO.getFileId());
            if (file == null || !userId.equals(file.getUserId())) {
                throw exception(AGENT_FILE_NOT_EXISTS);
            }
        }

        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MILLIS);
        // 从数据库读取最近的历史消息，组装多轮上下文
        List<Message> history = loadHistory(userId, conversationId);
        StringBuilder answer = new StringBuilder();

        // 每次请求构建轻量 ChatClient，工具由工具集实例提供（Spring AI 负责执行工具调用循环）
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                .user(buildUserContent(question, file))
                .toolCallbacks(ToolCallbacks.from(envAgentTools))
                .stream()
                .content()
                .subscribeOn(Schedulers.boundedElastic()) // 流式调用放到弹性线程池，避免阻塞 Servlet 请求线程
                .subscribe(
                        chunk -> {
                            if (chunk == null) {
                                return;
                            }
                            // 文本增量实时推给前端，同时累积成完整回答用于写库
                            answer.append(chunk);
                            sendEvent(emitter, "delta", JSONUtil.toJsonStr(Map.of("content", chunk)));
                        },
                        error -> {
                            // 模型或网络异常：发 error 事件并关闭连接，不向调用方抛 500
                            log.error("[chat][用户({}) 会话({}) 调用失败]", userId, conversationId, error);
                            sendEvent(emitter, "error", JSONUtil.toJsonStr(Map.of("message", "智能助手暂时不可用，请稍后重试")));
                            emitter.complete();
                        },
                        () -> {
                            // 正常结束：问答落库后再通知前端结束，保证前端刷新能读到本轮记录
                            saveMessages(userId, conversationId, question, reqVO.getFileId(), answer.toString());
                            sendEvent(emitter, "done", "{}");
                            emitter.complete();
                        }
                );
        return emitter;
    }

    /** 作用：拼装发给模型的用户消息；带附件时把附件文本前置，便于模型依据附件作答 */
    private static String buildUserContent(String question, EnvAgentFileDO file) {
        if (file == null) {
            return question;
        }
        return "【附件：" + file.getFilename() + "（解析字符数 " + file.getCharCount() + "，以下为文件文本内容）】\n"
                + file.getContent()
                + "\n【用户问题】\n" + question;
    }

    /** 作用：按用户+会话从数据库读最近 MAX_HISTORY_MESSAGES 条消息，反转成时间正序的模型消息 */
    private List<Message> loadHistory(Long userId, String conversationId) {
        List<EnvAgentMessageDO> recentList = envAgentMessageMapper.selectRecentList(
                userId, conversationId, MAX_HISTORY_MESSAGES);
        List<Message> messages = new ArrayList<>();
        // 查询结果是新→旧，倒序遍历还原为时间正序
        for (int i = recentList.size() - 1; i >= 0; i--) {
            EnvAgentMessageDO record = recentList.get(i);
            if (EnvAgentMessageDO.ROLE_USER.equals(record.getRole())) {
                // 历史消息若带附件，重新拼上附件文本，保证追问时模型仍能看到文件内容
                String content = record.getContent();
                if (record.getFileId() != null) {
                    content = buildUserContent(content, envAgentFileMapper.selectById(record.getFileId()));
                }
                messages.add(new UserMessage(content));
            } else if (EnvAgentMessageDO.ROLE_ASSISTANT.equals(record.getRole())) {
                messages.add(new AssistantMessage(record.getContent()));
            }
        }
        return messages;
    }

    /** 作用：把本轮提问与回答写入 env_agent_message，写库失败只记日志不影响已推送的回答 */
    private void saveMessages(Long userId, String conversationId, String question, Long fileId, String answer) {
        if (StrUtil.isBlank(answer)) {
            return;
        }
        try {
            envAgentMessageMapper.insert(new EnvAgentMessageDO()
                    .setConversationId(conversationId)
                    .setUserId(userId)
                    .setRole(EnvAgentMessageDO.ROLE_USER)
                    .setContent(question)
                    .setFileId(fileId)
                    .setCreateTime(LocalDateTime.now()));
            envAgentMessageMapper.insert(new EnvAgentMessageDO()
                    .setConversationId(conversationId)
                    .setUserId(userId)
                    .setRole(EnvAgentMessageDO.ROLE_ASSISTANT)
                    .setContent(answer)
                    .setCreateTime(LocalDateTime.now()));
        } catch (Exception e) {
            log.error("[saveMessages][用户({}) 会话({}) 会话消息落库失败]", userId, conversationId, e);
        }
    }

    /** 作用：发送一条 SSE 事件，客户端断开导致的失败只记日志不抛出 */
    private static void sendEvent(SseEmitter emitter, String eventName, String jsonData) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(jsonData));
        } catch (Exception e) {
            log.debug("[sendEvent][SSE 发送失败，事件={}]", eventName, e);
        }
    }

}
