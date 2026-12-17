package cn.iocoder.yudao.module.env.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 告警级别枚举：一般 / 严重
 * 作用：告警记录按级别区分展示，地图角标颜色按此区分
 */
@Getter
@AllArgsConstructor
public enum AlertLevelEnum implements ArrayValuable<Integer> {

    NORMAL(1, "一般"),
    SERIOUS(2, "严重");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(AlertLevelEnum::getLevel).toArray(Integer[]::new);

    /** 级别值，与数据库 alert_level 字段一致 */
    private final Integer level;
    /** 级别名，用于列表展示 */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }
}
