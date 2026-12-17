package cn.iocoder.yudao.module.env.controller.admin.telemetry.vo;

import cn.iocoder.yudao.module.env.enums.EnvParamEnum;
import cn.iocoder.yudao.framework.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 遥测数据上报请求 VO
 * 作用：承载 EMQX Webhook 或手动模拟上报的入参，字段对齐 env_telemetry_data 表
 */
@Schema(description = "管理后台 - 遥测数据上报 Request VO")
@Data
public class TelemetrySaveReqVO {

    @Schema(description = "设备名称（MQTT clientId）", requiredMode = Schema.RequiredMode.REQUIRED, example = "DEV001")
    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    @Schema(description = "参数编码 temp/humidity/pm25/co2/sound/ph/level/flow", requiredMode = Schema.RequiredMode.REQUIRED, example = "temp")
    @NotBlank(message = "参数编码不能为空")
    @InEnum(EnvParamEnum.class)
    private String paramCode;

    @Schema(description = "参数数值", requiredMode = Schema.RequiredMode.REQUIRED, example = "26.5")
    @NotNull(message = "参数数值不能为空")
    private BigDecimal paramValue;

    @Schema(description = "单位", example = "℃")
    private String unit;

    @Schema(description = "MQTT 主题（Webhook 上报时记录原始主题）", example = "env/DEV001/telemetry")
    private String topic;

    @Schema(description = "上报时间（不填取当前时间）", example = "2026-12-03T14:00:00")
    private LocalDateTime reportTime;

}
