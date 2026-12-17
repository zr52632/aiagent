package cn.iocoder.yudao.module.env.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 设备状态枚举：四态（离线灰/在线绿/故障红/未知橙）
 * 作用：统一状态值与颜色的映射，Controller 返回状态名、前端按此上色
 */
@Getter
@AllArgsConstructor
public enum DeviceStatusEnum implements ArrayValuable<Integer> {

    OFFLINE(0, "离线", "gray"),
    ONLINE(1, "在线", "green"),
    FAULT(2, "故障", "red"),
    UNKNOWN(3, "未知", "orange");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(DeviceStatusEnum::getStatus).toArray(Integer[]::new);

    /** 状态值，与数据库 status 字段一致 */
    private final Integer status;
    /** 状态名，用于列表展示 */
    private final String name;
    /** 状态色，用于地图标注 */
    private final String color;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    /** 作用：把数字状态转成枚举，供 service 判色用；找不到返回 UNKNOWN */
    public static DeviceStatusEnum valueOfStatus(Integer status) {
        return Arrays.stream(values())
                .filter(e -> e.getStatus().equals(status))
                .findFirst()
                .orElse(UNKNOWN);
    }
}
