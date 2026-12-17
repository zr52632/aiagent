package cn.iocoder.yudao.module.env.controller.admin.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 告警记录响应 VO
 * 作用：给前端告警列表与地图角标返回统一结构
 */
@Schema(description = "管理后台 - 告警记录 Response VO")
@Data
public class AlertRecordRespVO {

    @Schema(description = "记录编号", example = "1")
    private Long id;

    @Schema(description = "设备编号", example = "1")
    private Long deviceId;

    @Schema(description = "设备名称", example = "DEV001")
    private String deviceName;

    @Schema(description = "参数编码", example = "ph")
    private String paramCode;

    @Schema(description = "触发值", example = "9.2")
    private BigDecimal triggerValue;

    @Schema(description = "阈值描述", example = "上限 8.5")
    private String thresholdDesc;

    @Schema(description = "告警级别 1一般 2严重", example = "1")
    private Integer alertLevel;

    @Schema(description = "状态 0未恢复 1已恢复", example = "0")
    private Integer alertStatus;

    @Schema(description = "触发时间")
    private LocalDateTime triggerTime;

    @Schema(description = "恢复时间")
    private LocalDateTime resolveTime;
}
