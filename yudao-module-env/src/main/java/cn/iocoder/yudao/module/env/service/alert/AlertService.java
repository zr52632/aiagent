package cn.iocoder.yudao.module.env.service.alert;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRecordPageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRuleSaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRecordDO;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRuleDO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 告警 Service 接口
 * 作用：规则 CRUD、告警判定（越限生成/恢复解除）、记录查询
 */
public interface AlertService {

    /** 作用：创建告警规则 */
    Long createAlertRule(AlertRuleSaveReqVO reqVO);

    /** 作用：修改告警规则 */
    void updateAlertRule(AlertRuleSaveReqVO reqVO);

    /** 作用：删除告警规则 */
    void deleteAlertRule(Long id);

    /** 作用：获取单条规则 */
    AlertRuleDO getAlertRule(Long id);

    /** 作用：按设备取启用规则列表 */
    List<AlertRuleDO> getEnabledRulesByDevice(Long deviceId);

    /** 作用：告警记录分页 */
    PageResult<AlertRecordDO> getAlertRecordPage(AlertRecordPageReqVO pageReqVO);

    /** 作用：手动解除告警 */
    void resolveAlert(Long id);

    /** 作用：核心判定——上报数值后检查越限/恢复，返回本次是否触发了新告警 */
    boolean checkAndAlert(Long deviceId, String deviceName, String paramCode, BigDecimal value, java.time.LocalDateTime reportTime);
}
