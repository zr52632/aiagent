package cn.iocoder.yudao.module.env.controller.admin.alert.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 告警记录分页请求 VO
 * 作用：承载设备与状态筛选条件
 */
@Schema(description = "管理后台 - 告警记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AlertRecordPageReqVO extends PageParam {

    @Schema(description = "设备编号", example = "1")
    private Long deviceId;

    @Schema(description = "状态：0未恢复 1已恢复", example = "0")
    private Integer alertStatus;
}
