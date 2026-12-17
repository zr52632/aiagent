package cn.iocoder.yudao.module.env.controller.admin.device.vo;

import cn.iocoder.yudao.module.env.enums.DeviceStatusEnum;
import cn.iocoder.yudao.framework.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 设备创建/修改请求 VO
 * 作用：承载新增和修改设备的入参，字段对齐 env_device 表
 */
@Schema(description = "管理后台 - 设备创建/修改 Request VO")
@Data
public class DeviceSaveReqVO {

    @Schema(description = "设备编号（修改时必填，新增不填）", example = "1")
    private Long id;

    @Schema(description = "设备名称（MQTT clientId）", requiredMode = Schema.RequiredMode.REQUIRED, example = "DEV001")
    @NotBlank(message = "设备名称不能为空")
    @Size(max = 64, message = "设备名称长度不能超过 64 个字符")
    private String deviceName;

    @Schema(description = "产品标识（MQTT username）", requiredMode = Schema.RequiredMode.REQUIRED, example = "ENV_PRODUCT")
    @NotBlank(message = "产品标识不能为空")
    @Size(max = 64, message = "产品标识长度不能超过 64 个字符")
    private String productKey;

    @Schema(description = "设备类型", example = "监测终端")
    @Size(max = 64, message = "设备类型长度不能超过 64 个字符")
    private String deviceType;

    @Schema(description = "监测类型", example = "水质监测")
    @Size(max = 64, message = "监测类型长度不能超过 64 个字符")
    private String monitorType;

    @Schema(description = "MQTT 订阅主题", example = "env/DEV001/telemetry")
    @Size(max = 128, message = "订阅主题长度不能超过 128 个字符")
    private String topic;

    @Schema(description = "设备状态：0离线 1在线 2故障 3未知", example = "1")
    @InEnum(DeviceStatusEnum.class)
    private Integer status;

    @Schema(description = "经度 WGS84", example = "114.3")
    private java.math.BigDecimal longitude;

    @Schema(description = "纬度 WGS84", example = "30.6")
    private java.math.BigDecimal latitude;

    @Schema(description = "安装位置名称", example = "汉阳江滩断面")
    @Size(max = 128, message = "位置名称长度不能超过 128 个字符")
    private String locationName;

    @Schema(description = "备注", example = "水质监测点")
    @Size(max = 255, message = "备注长度不能超过 255 个字符")
    private String remark;

}
