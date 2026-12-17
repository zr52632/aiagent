package cn.iocoder.yudao.module.env.dal.mysql.alert;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRecordDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警记录 Mapper
 * 作用：分页查询告警记录、查未恢复记录、地图角标计数
 */
@Mapper
public interface AlertRecordMapper extends BaseMapperX<AlertRecordDO> {

    /** 作用：分页查询告警记录（按设备/状态筛选），时间倒序 */
    default PageResult<AlertRecordDO> selectPage(Long deviceId, Integer alertStatus,
                                                 cn.iocoder.yudao.framework.common.pojo.PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<AlertRecordDO>()
                .eqIfPresent(AlertRecordDO::getDeviceId, deviceId)
                .eqIfPresent(AlertRecordDO::getAlertStatus, alertStatus)
                .orderByDesc(AlertRecordDO::getTriggerTime));
    }

    /** 作用：查某设备某参数未恢复的告警记录，供越限恢复判定 */
    default AlertRecordDO selectUnresolved(Long deviceId, String paramCode) {
        return selectOne(new LambdaQueryWrapperX<AlertRecordDO>()
                .eq(AlertRecordDO::getDeviceId, deviceId)
                .eq(AlertRecordDO::getParamCode, paramCode)
                .eq(AlertRecordDO::getAlertStatus, 0)
                .orderByDesc(AlertRecordDO::getTriggerTime)
                .last("LIMIT 1"));
    }
}
