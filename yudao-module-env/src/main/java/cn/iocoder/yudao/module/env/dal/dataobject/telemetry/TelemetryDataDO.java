package cn.iocoder.yudao.module.env.dal.dataobject.telemetry;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 遥测数据 DO
 * 作用：映射 env_telemetry_data 表，一条记录 = 一个设备某参数某时刻的值
 */
@TableName("env_telemetry_data")
@Data
public class TelemetryDataDO {

    /** 主键 */
    @TableId
    private Long id;
    /** 设备ID */
    private Long deviceId;
    /** 设备名称（冗余） */
    private String deviceName;
    /** 参数编码 */
    private String paramCode;
    /** 参数数值 */
    private BigDecimal paramValue;
    /** 单位 */
    private String unit;
    /** 上报时间 */
    private LocalDateTime reportTime;
    /** 入库时间 */
    private LocalDateTime createTime;
}
