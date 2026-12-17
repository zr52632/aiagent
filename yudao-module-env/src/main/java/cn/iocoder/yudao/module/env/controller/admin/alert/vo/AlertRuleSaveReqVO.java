package cn.iocoder.yudao.module.env.controller.admin.alert.vo;

import cn.iocoder.yudao.module.env.enums.EnvParamEnum;
import cn.iocoder.yudao.framework.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 告警规则创建/修改请求 VO
 * 作用：承载阈值规则的入参，字段对齐 env_alert_rule 表
 */
@Schema(description = "管理后台 - 告警规则创建/修改 Request VO")
@Data
public class AlertRuleSaveReqVO {

    @Schema(description = "规则编号（修改时必填，新增不填）", example = "1")
    private Long id;

    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "设备编号不能为空")
    private Long deviceId;

    @Schema(description = "参数编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "ph")
    @InEnum(EnvParamEnum.class)
    private String paramCode;

    @Schema(description = "下限（低于触发）", example = "6.5")
    private BigDecimal thresholdMin;

    @Schema(description = "上限（高于触发）", example = "8.5")
    private BigDecimal thresholdMax;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

    @Schema(description = "规则说明", example = "pH 正常范围 6.5~8.5")
    @Size(max = 255, message = "规则说明长度不能超过 255 个字符")
    private String remark;

}
