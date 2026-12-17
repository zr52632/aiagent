package cn.iocoder.yudao.module.env.dal.mysql.alert;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 告警规则 Mapper
 * 作用：按设备/启用状态查询规则，供告警判定使用
 */
@Mapper
public interface AlertRuleMapper extends BaseMapperX<AlertRuleDO> {

    /** 作用：取某设备所有启用的规则，判定上报数据是否越限 */
    default List<AlertRuleDO> selectEnabledByDeviceId(Long deviceId) {
        return selectList(new LambdaQueryWrapperX<AlertRuleDO>()
                .eq(AlertRuleDO::getDeviceId, deviceId)
                .eq(AlertRuleDO::getEnabled, true));
    }

    /** 作用：取某设备某参数的规则，供增删改查校验唯一性 */
    default AlertRuleDO selectByDeviceAndParam(Long deviceId, String paramCode) {
        return selectOne(new LambdaQueryWrapperX<AlertRuleDO>()
                .eq(AlertRuleDO::getDeviceId, deviceId)
                .eq(AlertRuleDO::getParamCode, paramCode));
    }
}
