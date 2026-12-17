package cn.iocoder.yudao.module.env.dal.dataobject.alert;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 告警记录 DO
 * 作用：映射 env_alert_record 表，存越限触发与恢复时间
 */
@TableName("env_alert_record")
@Data
public class AlertRecordDO {

    @TableId
    private Long id;
    /** 设备编号 */
    private Long deviceId;
    /** 设备名称（冗余） */
    private String deviceName;
    /** 参数编码 */
    private String paramCode;
    /** 触发值 */
    private BigDecimal triggerValue;
    /** 阈值描述 */
    private String thresholdDesc;
    /** 告警级别 1一般 2严重 */
    private Integer alertLevel;
    /** 状态 0未恢复 1已恢复 */
    private Integer alertStatus;
    /** 触发时间 */
    private LocalDateTime triggerTime;
    /** 恢复时间 */
    private LocalDateTime resolveTime;
    /** 入库时间 */
    private LocalDateTime createTime;
}
