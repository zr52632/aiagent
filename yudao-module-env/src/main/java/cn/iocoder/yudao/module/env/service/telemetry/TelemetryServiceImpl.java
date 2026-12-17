package cn.iocoder.yudao.module.env.service.telemetry;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.env.controller.admin.telemetry.vo.TelemetryPageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.telemetry.vo.TelemetrySaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.device.DeviceDO;
import cn.iocoder.yudao.module.env.dal.dataobject.telemetry.TelemetryDataDO;
import cn.iocoder.yudao.module.env.dal.mysql.telemetry.TelemetryDataMapper;
import cn.iocoder.yudao.module.env.enums.EnvParamEnum;
import cn.iocoder.yudao.module.env.service.alert.AlertService;
import cn.iocoder.yudao.module.env.service.device.DeviceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.DEVICE_NOT_EXISTS;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.TELEMETRY_PARAM_INVALID;

/**
 * 遥测 Service 实现类
 * 作用：入库前校验设备与参数编码，查询交给 Mapper
 */
@Service
@Validated
public class TelemetryServiceImpl implements TelemetryService {

    @Resource
    private TelemetryDataMapper telemetryDataMapper;

    @Resource
    private DeviceService deviceService;

    @Resource
    private AlertService alertService;

    @Override
    public Long createTelemetry(TelemetrySaveReqVO reqVO) {
        // 作用：校验参数编码合法，避免脏编码入库
        if (EnvParamEnum.valueOfCode(reqVO.getParamCode()) == null) {
            throw exception(TELEMETRY_PARAM_INVALID, reqVO.getParamCode());
        }
        // 作用：按设备名找到设备编号，找不到则该遥测数据无法归属，直接报错
        DeviceDO device = deviceService.getDeviceByName(reqVO.getDeviceName());
        if (device == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        // 作用：组装 DO 入库；单位取枚举默认值（前端传了则用前端的）
        TelemetryDataDO data = BeanUtils.toBean(reqVO, TelemetryDataDO.class);
        data.setDeviceId(device.getId());
        if (data.getReportTime() == null) {
            data.setReportTime(LocalDateTime.now());
        }
        if (data.getUnit() == null) {
            EnvParamEnum param = EnvParamEnum.valueOfCode(reqVO.getParamCode());
            data.setUnit(param.getUnit());
        }
        data.setCreateTime(LocalDateTime.now());
        telemetryDataMapper.insert(data);
        // 作用：上报即代表设备在线，刷新状态与最后活动时间（状态机刷新）
        deviceService.touchOnline(device.getId());
        // 作用：每上报一条就做阈值判定，越限生成告警、回到阈值内自动解除
        alertService.checkAndAlert(device.getId(), device.getDeviceName(), reqVO.getParamCode(),
                reqVO.getParamValue(), data.getReportTime());
        return data.getId();
    }

    @Override
    public PageResult<TelemetryDataDO> getTelemetryPage(TelemetryPageReqVO pageReqVO) {
        return telemetryDataMapper.selectPage(pageReqVO.getDeviceId(), pageReqVO.getParamCode(),
                pageReqVO.getStartTime(), pageReqVO.getEndTime(), pageReqVO);
    }

    @Override
    public List<TelemetryDataDO> getTelemetryChart(Long deviceId, String paramCode,
                                                   LocalDateTime startTime, LocalDateTime endTime) {
        return telemetryDataMapper.selectListForChart(deviceId, paramCode, startTime, endTime);
    }

    @Override
    public TelemetryDataDO getLatest(Long deviceId, String paramCode) {
        return telemetryDataMapper.selectLatest(deviceId, paramCode);
    }
}
