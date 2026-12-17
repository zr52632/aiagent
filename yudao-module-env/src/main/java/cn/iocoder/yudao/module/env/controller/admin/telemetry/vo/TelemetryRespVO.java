package cn.iocoder.yudao.module.env.controller.admin.telemetry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 遥测数据响应 VO
 * 作用：给前端列表与时序曲线返回统一结构
 */
@Schema(description = "管理后台 - 遥测数据 Response VO")
@Data
public class TelemetryRespVO {

    @Schema(description = "记录编号", example = "1")
    private Long id;

    @Schema(description = "设备编号", example = "1")
    private Long deviceId;

    @Schema(description = "设备名称", example = "DEV001")
    private String deviceName;

    @Schema(description = "参数编码", example = "temp")
    private String paramCode;

    @Schema(description = "参数数值", example = "26.5")
    private BigDecimal paramValue;

    @Schema(description = "单位", example = "℃")
    private String unit;

    @Schema(description = "上报时间")
    private LocalDateTime reportTime;
}
