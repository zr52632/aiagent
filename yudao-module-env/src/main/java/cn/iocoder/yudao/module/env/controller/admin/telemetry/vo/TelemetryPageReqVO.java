package cn.iocoder.yudao.module.env.controller.admin.telemetry.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 遥测数据分页查询请求 VO
 * 作用：承载设备+参数+时间范围的筛选条件
 */
@Schema(description = "管理后台 - 遥测数据分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class TelemetryPageReqVO extends PageParam {

    @Schema(description = "设备编号", example = "1")
    private Long deviceId;

    @Schema(description = "参数编码 temp/humidity/pm25/co2/sound/ph/level/flow", example = "temp")
    private String paramCode;

    @Schema(description = "起始时间", example = "2026-12-03T00:00:00")
    private LocalDateTime startTime;

    @Schema(description = "结束时间", example = "2026-12-03T23:59:59")
    private LocalDateTime endTime;
}
