package cn.iocoder.yudao.module.env.controller.admin.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备响应 VO
 * 作用：Controller 返回给前端的设备数据，地图页需要经纬度与状态色
 */
@Schema(description = "管理后台 - 设备 Response VO")
@Data
public class DeviceRespVO {

    @Schema(description = "设备编号", example = "1")
    private Long id;

    @Schema(description = "设备名称（MQTT clientId）", example = "DEV001")
    private String deviceName;

    @Schema(description = "产品标识（MQTT username）", example = "ENV_PRODUCT")
    private String productKey;

    @Schema(description = "设备类型", example = "监测终端")
    private String deviceType;

    @Schema(description = "监测类型", example = "水质监测")
    private String monitorType;

    @Schema(description = "最后活动时间")
    private LocalDateTime lastActiveTime;

    @Schema(description = "MQTT 订阅主题", example = "env/DEV001/telemetry")
    private String topic;

    @Schema(description = "设备状态：0离线 1在线 2故障 3未知", example = "1")
    private Integer status;

    @Schema(description = "经度 WGS84", example = "114.3")
    private BigDecimal longitude;

    @Schema(description = "纬度 WGS84", example = "30.6")
    private BigDecimal latitude;

    @Schema(description = "安装位置名称", example = "汉阳江滩断面")
    private String locationName;

    @Schema(description = "备注", example = "水质监测点")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
