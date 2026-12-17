package cn.iocoder.yudao.module.env.service.alert;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRecordPageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRuleSaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRecordDO;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRuleDO;
import cn.iocoder.yudao.module.env.dal.dataobject.device.DeviceDO;
import cn.iocoder.yudao.module.env.dal.mysql.alert.AlertRecordMapper;
import cn.iocoder.yudao.module.env.dal.mysql.alert.AlertRuleMapper;
import cn.iocoder.yudao.module.env.enums.AlertLevelEnum;
import cn.iocoder.yudao.module.env.service.device.DeviceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.ALERT_RULE_NOT_EXISTS;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.DEVICE_NOT_EXISTS;

/**
 * 告警 Service 实现类
 * 作用：规则增删改、越限判定生成记录、回到阈值内自动解除
 */
@Service
@Validated
public class AlertServiceImpl implements AlertService {

    @Resource
    private AlertRuleMapper alertRuleMapper;

    @Resource
    private AlertRecordMapper alertRecordMapper;

    @Resource
    private DeviceService deviceService;

    @Override
    public Long createAlertRule(AlertRuleSaveReqVO reqVO) {
        // 作用：校验设备存在
        if (deviceService.getDevice(reqVO.getDeviceId()) == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
        // 作用：规则 VO 转 DO 入库
        AlertRuleDO rule = BeanUtils.toBean(reqVO, AlertRuleDO.class);
        alertRuleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    public void updateAlertRule(AlertRuleSaveReqVO reqVO) {
        validateRuleExists(reqVO.getId());
        alertRuleMapper.updateById(BeanUtils.toBean(reqVO, AlertRuleDO.class));
    }

    @Override
    public void deleteAlertRule(Long id) {
        validateRuleExists(id);
        alertRuleMapper.deleteById(id);
    }

    @Override
    public AlertRuleDO getAlertRule(Long id) {
        return alertRuleMapper.selectById(id);
    }

    @Override
    public List<AlertRuleDO> getEnabledRulesByDevice(Long deviceId) {
        return alertRuleMapper.selectEnabledByDeviceId(deviceId);
    }

    @Override
    public PageResult<AlertRecordDO> getAlertRecordPage(AlertRecordPageReqVO pageReqVO) {
        return alertRecordMapper.selectPage(pageReqVO.getDeviceId(), pageReqVO.getAlertStatus(), pageReqVO);
    }

    @Override
    public void resolveAlert(Long id) {
        // 作用：手动解除告警，写恢复时间
        AlertRecordDO record = alertRecordMapper.selectById(id);
        if (record == null) {
            return;
        }
        AlertRecordDO update = new AlertRecordDO();
        update.setId(id);
        update.setAlertStatus(1);
        update.setResolveTime(LocalDateTime.now());
        alertRecordMapper.updateById(update);
    }

    @Override
    public boolean checkAndAlert(Long deviceId, String deviceName, String paramCode,
                                 BigDecimal value, LocalDateTime reportTime) {
        // 作用：取该设备启用的规则，只判定匹配参数
        List<AlertRuleDO> rules = alertRuleMapper.selectEnabledByDeviceId(deviceId);
        boolean triggered = false;
        for (AlertRuleDO rule : rules) {
            if (!paramCode.equals(rule.getParamCode())) {
                continue;
            }
            boolean overMax = rule.getThresholdMax() != null && value.compareTo(rule.getThresholdMax()) > 0;
            boolean underMin = rule.getThresholdMin() != null && value.compareTo(rule.getThresholdMin()) < 0;
            AlertRecordDO unresolved = alertRecordMapper.selectUnresolved(deviceId, paramCode);
            if (overMax || underMin) {
                // 越限且当前无未恢复记录 → 生成新告警，避免刷屏
                if (unresolved == null) {
                    AlertRecordDO record = new AlertRecordDO();
                    record.setDeviceId(deviceId);
                    record.setDeviceName(deviceName);
                    record.setParamCode(paramCode);
                    record.setTriggerValue(value);
                    record.setThresholdDesc(buildThresholdDesc(rule, overMax));
                    record.setAlertLevel(AlertLevelEnum.NORMAL.getLevel());
                    record.setAlertStatus(0);
                    record.setTriggerTime(reportTime == null ? LocalDateTime.now() : reportTime);
                    record.setCreateTime(LocalDateTime.now());
                    alertRecordMapper.insert(record);
                    triggered = true;
                }
            } else if (unresolved != null) {
                // 回到阈值内 → 自动解除未恢复告警
                AlertRecordDO update = new AlertRecordDO();
                update.setId(unresolved.getId());
                update.setAlertStatus(1);
                update.setResolveTime(reportTime == null ? LocalDateTime.now() : reportTime);
                alertRecordMapper.updateById(update);
            }
        }
        return triggered;
    }

    /** 作用：生成阈值描述文本，供告警列表展示 */
    private String buildThresholdDesc(AlertRuleDO rule, boolean overMax) {
        if (overMax) {
            return "高于上限 " + rule.getThresholdMax();
        }
        return "低于下限 " + rule.getThresholdMin();
    }

    /** 作用：校验规则存在 */
    private void validateRuleExists(Long id) {
        if (alertRuleMapper.selectById(id) == null) {
            throw exception(ALERT_RULE_NOT_EXISTS);
        }
    }
}
