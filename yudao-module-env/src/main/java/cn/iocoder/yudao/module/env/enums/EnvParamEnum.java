package cn.iocoder.yudao.module.env.enums;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 监测参数枚举：遥测表 param_code 的取值来源
 * 作用：统一 7 类参数的编码、名称、单位，前端时序曲线按此下拉选择
 */
@Getter
@AllArgsConstructor
public enum EnvParamEnum implements ArrayValuable<String> {

    TEMPERATURE("temp", "温度", "℃"),
    HUMIDITY("humidity", "湿度", "%RH"),
    PM25("pm25", "PM2.5", "μg/m³"),
    CO2("co2", "CO2当量", "ppm"),
    SOUND("sound", "声音强度", "等级"),
    PH("ph", "水质pH", ""),
    LEVEL("level", "液位", "m"),
    FLOW("flow", "流量", "m³/s");

    public static final String[] ARRAYS = Arrays.stream(values()).map(EnvParamEnum::getCode).toArray(String[]::new);

    /** 参数编码，与数据库 param_code 字段一致 */
    private final String code;
    /** 参数名，用于下拉框展示 */
    private final String name;
    /** 单位，用于曲线与列表展示 */
    private final String unit;

    @Override
    public String[] array() {
        return ARRAYS;
    }

    /** 作用：按编码找枚举，找不到返回 null（由调用方决定是否忽略该参数） */
    public static EnvParamEnum valueOfCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }
}
