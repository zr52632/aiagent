package cn.iocoder.yudao.module.env.dal.dataobject.device;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.env.enums.DeviceStatusEnum;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备主表 DO
 * 作用：映射 env_device 表，deviceName 存 MQTT clientId，productKey 存 username
 */
@TableName("env_device")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeviceDO extends BaseDO {

    /** 主键 */
    @TableId
    private Long id;
    /** 设备名称（MQTT clientId） */
    private String deviceName;
    /** 产品标识（MQTT username） */
    private String productKey;
    /** 设备类型 */
    private String deviceType;
    /** 监测类型 */
    private String monitorType;
    /** 最后活动时间（连接/遥测刷新，超时离线判定用） */
    private LocalDateTime lastActiveTime;
    /** MQTT 订阅主题 */
    private String topic;
    /** 设备状态：参见 DeviceStatusEnum */
    private Integer status;
    /** 经度 WGS84 */
    private BigDecimal longitude;
    /** 纬度 WGS84 */
    private BigDecimal latitude;
    /** 安装位置名称 */
    private String locationName;
    /** 备注 */
    private String remark;

    /** 作用：默认状态为未知，供 MQ 自动注册时使用 */
    public Integer getStatusOrDefault() {
        return status == null ? DeviceStatusEnum.UNKNOWN.getStatus() : status;
    }
}
