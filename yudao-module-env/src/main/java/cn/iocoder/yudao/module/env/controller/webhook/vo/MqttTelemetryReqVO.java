package cn.iocoder.yudao.module.env.controller.webhook.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * EMQX 遥测上报请求 VO
 * 作用：接收 EMQX 消息转发（Webhook/规则引擎）上报的遥测数据
 * 映射约定：clientId → deviceName，username → productKey，topic → 订阅主题
 * payload 为设备上报的 JSON 字符串，如 {"paramCode":"temp","paramValue":26.5}
 */
@Schema(description = "EMQX 遥测上报 Request VO")
@Data
public class MqttTelemetryReqVO {

    @Schema(description = "客户端ID（对应设备名）", example = "DEV001")
    private String clientid;

    @Schema(description = "用户名（对应产品标识）", example = "ENV_PRODUCT")
    private String username;

    @Schema(description = "MQTT 主题", example = "env/DEV001/telemetry")
    private String topic;

    @Schema(description = "消息体 JSON 字符串", example = "{\"paramCode\":\"temp\",\"paramValue\":26.5}")
    private String payload;
}
