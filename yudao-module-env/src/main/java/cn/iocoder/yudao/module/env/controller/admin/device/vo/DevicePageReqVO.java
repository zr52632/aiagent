package cn.iocoder.yudao.module.env.controller.admin.device.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备分页查询请求 VO
 * 作用：承载设备列表的筛选条件（名称/状态模糊与精确匹配）
 */
@Schema(description = "管理后台 - 设备分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DevicePageReqVO extends PageParam {

    @Schema(description = "设备名称，模糊匹配", example = "DEV001")
    private String deviceName;

    @Schema(description = "设备状态：0离线 1在线 2故障 3未知", example = "1")
    private Integer status;

}
