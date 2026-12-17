package cn.iocoder.yudao.module.env.dal.dataobject.alert;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 告警规则 DO
 * 作用：映射 env_alert_rule 表，定义每个设备某参数的阈值上下限
 */
@TableName("env_alert_rule")
@Data
@EqualsAndHashCode(callSuper = true)
public class AlertRuleDO extends BaseDO {

    @TableId
    private Long id;
    /** 设备编号 */
    private Long deviceId;
    /** 参数编码 */
    private String paramCode;
    /** 下限（低于触发） */
    private BigDecimal thresholdMin;
    /** 上限（高于触发） */
    private BigDecimal thresholdMax;
    /** 是否启用 */
    private Boolean enabled;
    /** 规则说明 */
    private String remark;
}
