package cn.iocoder.yudao.module.env.controller.admin.telemetry;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.env.controller.admin.telemetry.vo.TelemetryPageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.telemetry.vo.TelemetryRespVO;
import cn.iocoder.yudao.module.env.dal.dataobject.telemetry.TelemetryDataDO;
import cn.iocoder.yudao.module.env.service.telemetry.TelemetryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 遥测数据管理 Controller
 * 作用：给前端提供分页查询与时序曲线接口（路径 /env/telemetry/*）
 */
@Tag(name = "管理后台 - 遥测数据")
@RestController
@RequestMapping("/env/telemetry")
@Validated
public class TelemetryController {

    @Resource
    private TelemetryService telemetryService;

    @GetMapping("/page")
    @Operation(summary = "遥测数据分页列表")
    public CommonResult<PageResult<TelemetryRespVO>> getTelemetryPage(@Valid TelemetryPageReqVO pageReqVO) {
        return success(BeanUtils.toBean(telemetryService.getTelemetryPage(pageReqVO), TelemetryRespVO.class));
    }

    @GetMapping("/chart")
    @Operation(summary = "时序曲线数据")
    public CommonResult<List<TelemetryRespVO>> getTelemetryChart(
            @RequestParam("deviceId") Long deviceId,
            @RequestParam("paramCode") String paramCode,
            @RequestParam(value = "startTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(value = "endTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        List<TelemetryDataDO> list = telemetryService.getTelemetryChart(deviceId, paramCode, startTime, endTime);
        return success(BeanUtils.toBean(list, TelemetryRespVO.class));
    }
}
