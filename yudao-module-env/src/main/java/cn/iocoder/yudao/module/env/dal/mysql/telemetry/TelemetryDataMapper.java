package cn.iocoder.yudao.module.env.dal.mysql.telemetry;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.env.dal.dataobject.telemetry.TelemetryDataDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 遥测数据 Mapper
 * 作用：按设备/参数/时间范围查询，供分页列表与时序曲线使用
 */
@Mapper
public interface TelemetryDataMapper extends BaseMapperX<TelemetryDataDO> {

    /** 作用：分页查询遥测数据，条件均可选，按上报时间倒序 */
    default PageResult<TelemetryDataDO> selectPage(Long deviceId, String paramCode,
                                                   LocalDateTime startTime, LocalDateTime endTime,
                                                   cn.iocoder.yudao.framework.common.pojo.PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<TelemetryDataDO>()
                .eqIfPresent(TelemetryDataDO::getDeviceId, deviceId)
                .eqIfPresent(TelemetryDataDO::getParamCode, paramCode)
                .betweenIfPresent(TelemetryDataDO::getReportTime, startTime, endTime)
                .orderByDesc(TelemetryDataDO::getReportTime));
    }

    /** 作用：时序曲线查询，按上报时间升序返回 */
    default List<TelemetryDataDO> selectListForChart(Long deviceId, String paramCode,
                                                     LocalDateTime startTime, LocalDateTime endTime) {
        return selectList(new LambdaQueryWrapperX<TelemetryDataDO>()
                .eqIfPresent(TelemetryDataDO::getDeviceId, deviceId)
                .eqIfPresent(TelemetryDataDO::getParamCode, paramCode)
                .betweenIfPresent(TelemetryDataDO::getReportTime, startTime, endTime)
                .orderByAsc(TelemetryDataDO::getReportTime));
    }

    /** 作用：取某设备某参数的最新一条，供告警判定恢复用 */
    default TelemetryDataDO selectLatest(Long deviceId, String paramCode) {
        return selectOne(new LambdaQueryWrapperX<TelemetryDataDO>()
                .eq(TelemetryDataDO::getDeviceId, deviceId)
                .eq(TelemetryDataDO::getParamCode, paramCode)
                .orderByDesc(TelemetryDataDO::getReportTime)
                .last("LIMIT 1"));
    }
}
