package cn.iocoder.yudao.module.env.controller.webhook.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * EMQX 事件请求 VO
 * 作用：接收设备上下线事件，驱动设备四态状态变更
 * EMQX action 取值：client_connected / client_disconnected
 */
@Schema(description = "EMQX 事件 Request VO")
@Data
public class MqttEventReqVO {

    @Schema(description = "事件动作", example = "client_connected")
    private String action;

    @Schema(description = "客户端ID（对应设备名）", example = "DEV001")
    private String clientid;

    @Schema(description = "用户名（对应产品标识）", example = "ENV_PRODUCT")
    private String username;

    @Schema(description = "断开原因（仅下线时有）")
    private String reason;
}
