package cn.iocoder.yudao.module.env.dal.dataobject.agent;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智能助手会话消息 DO
 * 作用：映射 env_agent_message 表，一条记录 = 会话中的一条消息
 */
@TableName("env_agent_message")
@Data
public class EnvAgentMessageDO {

    /** 角色：用户提问 */
    public static final String ROLE_USER = "user";
    /** 角色：助手回答 */
    public static final String ROLE_ASSISTANT = "assistant";

    /** 主键 */
    @TableId
    private Long id;
    /** 会话编号（前端传入，缺省 default） */
    private String conversationId;
    /** 用户编号（登录用户，按用户隔离） */
    private Long userId;
    /** 角色：user 用户 / assistant 助手 */
    private String role;
    /** 消息内容 */
    private String content;
    /** 关联附件编号（env_agent_file.id，仅用户消息可能非空） */
    private Long fileId;
    /** 创建时间 */
    private LocalDateTime createTime;

}
