package cn.iocoder.yudao.module.env.service.telemetry;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.env.controller.admin.telemetry.vo.TelemetryPageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.telemetry.vo.TelemetrySaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.telemetry.TelemetryDataDO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 遥测 Service 接口
 * 作用：上报入库、分页查询、时序曲线、最新值
 */
public interface TelemetryService {

    /** 作用：保存一条遥测数据（Webhook 上报入口） */
    Long createTelemetry(TelemetrySaveReqVO reqVO);

    /** 作用：按设备+参数+时间范围分页查询 */
    PageResult<TelemetryDataDO> getTelemetryPage(TelemetryPageReqVO pageReqVO);

    /** 作用：时序曲线数据（时间升序） */
    List<TelemetryDataDO> getTelemetryChart(Long deviceId, String paramCode, LocalDateTime startTime, LocalDateTime endTime);

    /** 作用：取某设备某参数最新一条，告警判定用 */
    TelemetryDataDO getLatest(Long deviceId, String paramCode);
}
