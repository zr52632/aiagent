package cn.iocoder.yudao.module.env.controller.webhook.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * EMQX 认证请求 VO
 * 作用：接收 EMQX http_auth 转发的客户端连接参数
 * 映射约定：clientId → deviceName，username → productKey
 */
@Schema(description = "EMQX 认证 Request VO")
@Data
public class MqttAuthReqVO {

    @Schema(description = "客户端ID（对应设备名）", example = "DEV001")
    private String clientid;

    @Schema(description = "用户名（对应产品标识）", example = "ENV_PRODUCT")
    private String username;

    @Schema(description = "密码", example = "xxx")
    private String password;

    @Schema(description = "客户端IP")
    private String peerhost;
}
