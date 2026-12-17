package cn.iocoder.yudao.module.env.controller.webhook;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.env.controller.admin.telemetry.vo.TelemetrySaveReqVO;
import cn.iocoder.yudao.module.env.controller.webhook.vo.MqttAuthReqVO;
import cn.iocoder.yudao.module.env.controller.webhook.vo.MqttEventReqVO;
import cn.iocoder.yudao.module.env.controller.webhook.vo.MqttTelemetryReqVO;
import cn.iocoder.yudao.module.env.enums.DeviceStatusEnum;
import cn.iocoder.yudao.module.env.service.device.DeviceService;
import cn.iocoder.yudao.module.env.service.telemetry.TelemetryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * EMQX Webhook 接收 Controller
 * 作用：接收 EMQX 的认证/上下线/遥测回调，全部免登录（@PermitAll）
 * 路径约定：/env/webhook/auth、/event、/telemetry
 */
@Tag(name = "开放接口 - EMQX Webhook")
@RestController
@RequestMapping("/env/webhook")
public class MqttWebhookController {

    @Resource
    private DeviceService deviceService;

    @Resource
    private TelemetryService telemetryService;

    /** 作用：EMQX 客户端认证。未登记设备也放行，由 event 回调自动注册（无则新建、有则更新） */
    @PostMapping("/auth")
    @PermitAll
    @Operation(summary = "MQTT 连接认证")
    public Map<String, Object> auth(@RequestBody MqttAuthReqVO req) {
        Map<String, Object> result = new HashMap<>();
        // 作用：clientId 为空直接拒绝；已登记/未登记均放行，未登记的由事件回调自动入库
        if (req.getClientid() == null || req.getClientid().isBlank()) {
            result.put("result", "deny");
            return result;
        }
        result.put("result", "allow");
        return result;
    }

    /** 作用：EMQX 上下线事件 → 更新设备四态状态 */
    @PostMapping("/event")
    @PermitAll
    @Operation(summary = "MQTT 上下线事件")
    public Map<String, Object> event(@RequestBody MqttEventReqVO req) {
        Map<String, Object> result = new HashMap<>();
        if (req.getClientid() == null) {
            result.put("code", 0);
            return result;
        }
        Integer status = null;
        if ("client_connected".equals(req.getAction())) {
            status = DeviceStatusEnum.ONLINE.getStatus();
        } else if ("client_disconnected".equals(req.getAction())) {
            status = DeviceStatusEnum.OFFLINE.getStatus();
        }
        // 作用：设备不存在时自动注册（MQTT 自动注册），存在时更新状态
        deviceService.registerOrUpdateByMqtt(req.getClientid(), req.getUsername(), status);
        result.put("code", 0);
        return result;
    }

    /** 作用：EMQX 消息上报 → 解析 payload 入遥测表 */
    @PostMapping("/telemetry")
    @PermitAll
    @Operation(summary = "MQTT 遥测数据上报")
    public Map<String, Object> telemetry(@RequestBody MqttTelemetryReqVO req) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 作用：解析设备 payload JSON，取 paramCode 与 paramValue 两个字段
            Map<String, Object> payload = JsonUtils.parseMap(req.getPayload());
            if (payload == null || payload.get("paramCode") == null || payload.get("paramValue") == null) {
                result.put("code", 1);
                result.put("msg", "payload 缺少 paramCode 或 paramValue");
                return result;
            }
            TelemetrySaveReqVO saveReq = new TelemetrySaveReqVO();
            // 映射约定：deviceName = clientId
            saveReq.setDeviceName(req.getClientid());
            saveReq.setParamCode(String.valueOf(payload.get("paramCode")));
            saveReq.setParamValue(new BigDecimal(String.valueOf(payload.get("paramValue"))));
            saveReq.setUnit(payload.get("unit") == null ? null : String.valueOf(payload.get("unit")));
            saveReq.setTopic(req.getTopic());
            telemetryService.createTelemetry(saveReq);
            result.put("code", 0);
        } catch (Exception ex) {
            // 作用：上报失败不让 EMQX 重试刷屏，返回明确错误码与原因
            result.put("code", 1);
            result.put("msg", ex.getMessage() == null ? "解析失败" : ex.getMessage());
        }
        return result;
    }
}
