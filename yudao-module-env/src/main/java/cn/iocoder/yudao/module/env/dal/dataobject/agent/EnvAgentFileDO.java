package cn.iocoder.yudao.module.env.dal.dataobject.agent;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智能助手上传文件 DO
 * 作用：映射 env_agent_file 表，保存上传文件解析出的文本，供模型分析与后续追问复用
 */
@TableName("env_agent_file")
@Data
public class EnvAgentFileDO {

    /** 主键 */
    @TableId
    private Long id;
    /** 上传用户编号 */
    private Long userId;
    /** 原始文件名 */
    private String filename;
    /** 文件类型：docx/xlsx/xls/csv/txt */
    private String fileType;
    /** 解析出的原始字符数（截断前） */
    private Integer charCount;
    /** 解析并截断后的文本内容（供模型分析） */
    private String content;
    /** 上传时间 */
    private LocalDateTime createTime;

}
