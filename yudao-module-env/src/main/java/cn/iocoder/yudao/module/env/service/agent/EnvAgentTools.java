package cn.iocoder.yudao.module.env.service.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRecordPageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DevicePageReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRecordDO;
import cn.iocoder.yudao.module.env.dal.dataobject.device.DeviceDO;
import cn.iocoder.yudao.module.env.dal.dataobject.telemetry.TelemetryDataDO;
import cn.iocoder.yudao.module.env.enums.AlertLevelEnum;
import cn.iocoder.yudao.module.env.enums.DeviceStatusEnum;
import cn.iocoder.yudao.module.env.enums.EnvParamEnum;
import cn.iocoder.yudao.module.env.service.alert.AlertService;
import cn.iocoder.yudao.module.env.service.device.DeviceService;
import cn.iocoder.yudao.module.env.service.telemetry.TelemetryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 排污智能助手的只读工具集
 * 作用：供 LLM 调用查询设备状态 / 遥测统计 / 告警记录；全部复用现有 Service，只读不改库
 * 说明：工具在 Reactor 线程执行，拿不到请求线程的登录态，故不做按用户过滤（平台内设备数据全员可见）
 */
@Slf4j
@Component
public class EnvAgentTools {

    /** 单次工具调用最多返回的记录条数，控制回灌给模型的上下文体积 */
    private static final int MAX_ROWS = 20;
    /** 单次遥测统计最多参与的原始采样点数，防止一次拉取过多数据 */
    private static final int MAX_POINTS = 10000;
    /** 遥测统计默认/最大小时数 */
    private static final int DEFAULT_HOURS = 24;
    private static final int MAX_HOURS = 168;
    /** 告警查询默认/最大小时数 */
    private static final int DEFAULT_ALERT_HOURS = 72;
    private static final int MAX_ALERT_HOURS = 720;
    /** 趋势桶最多展示的条数 */
    private static final int MAX_BUCKETS = 24;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter HOUR_FORMATTER = DateTimeFormatter.ofPattern("MM-dd HH:mm");
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private DeviceService deviceService;
    @Resource
    private TelemetryService telemetryService;
    @Resource
    private AlertService alertService;

    /**
     * 作用：查询设备当前状态（只读）
     */
    @Tool(name = "queryDeviceStatus", description = "查询排污设备当前状态（在线/离线/故障/未知）。可按设备名称模糊过滤、按状态过滤，返回设备名称、状态、安装位置、最后活动时间。")
    public String queryDeviceStatus(
            @ToolParam(description = "设备名称，支持模糊匹配，不传则查询全部设备", required = false) String deviceName,
            @ToolParam(description = "设备状态：0-离线 1-在线 2-故障 3-未知，不传则不过滤", required = false) Integer status) {
        try {
            // 复用现有设备分页查询，限制条数防止结果过长
            DevicePageReqVO reqVO = new DevicePageReqVO();
            reqVO.setPageNo(1);
            reqVO.setPageSize(MAX_ROWS);
            reqVO.setDeviceName(StrUtil.trimToNull(deviceName));
            reqVO.setStatus(status);
            PageResult<DeviceDO> page = deviceService.getDevicePage(reqVO);
            if (CollUtil.isEmpty(page.getList())) {
                return "未找到符合条件的设备。";
            }
            // 拼成模型易读的逐行摘要，最多返回 MAX_ROWS 条
            StringBuilder sb = new StringBuilder("共 " + page.getTotal() + " 台设备（最多展示 " + MAX_ROWS + " 台）：\n");
            for (DeviceDO device : page.getList()) {
                sb.append("- 设备：").append(device.getDeviceName())
                        .append("，状态：").append(DeviceStatusEnum.valueOfStatus(device.getStatus()).getName())
                        .append("，位置：").append(StrUtil.blankToDefault(device.getLocationName(), "未填写"))
                        .append("，最后活动：").append(formatTime(device.getLastActiveTime()))
                        .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            // 工具内部异常转成文字结果，让模型能继续组织兜底回答
            log.warn("[queryDeviceStatus][查询设备状态失败]", e);
            return "查询设备状态失败：" + e.getMessage();
        }
    }

    /**
     * 作用：按设备+参数+时间窗聚合遥测数据（只读）
     */
    @Tool(name = "queryTelemetryStats", description = "分析某台设备某个监测参数在最近 N 小时内的遥测数据，返回样本数、最小值、最大值、平均值，以及按小时（超过 48 小时按天）分组的均值趋势。参数编码可选：temp(温度℃)、humidity(湿度%RH)、pm25(PM2.5 μg/m³)、co2(CO2当量 ppm)、sound(声音强度)、ph(水质pH)、level(液位 m)、flow(流量 m³/s)。")
    public String queryTelemetryStats(
            @ToolParam(description = "设备名称（精确匹配，来自 queryDeviceStatus 的查询结果）") String deviceName,
            @ToolParam(description = "参数编码，如 temp、pm25、ph、flow") String paramCode,
            @ToolParam(description = "统计最近多少小时，范围 1-168，默认 24", required = false) Integer hours) {
        try {
            // 先定位设备与参数，找不到返回明确提示让模型纠正
            DeviceDO device = deviceService.getDeviceByName(StrUtil.trim(deviceName));
            if (device == null) {
                return "未找到设备【" + deviceName + "】，请先调用 queryDeviceStatus 确认设备名称。";
            }
            EnvParamEnum param = EnvParamEnum.valueOfCode(StrUtil.trim(paramCode));
            if (param == null) {
                return "不支持的参数编码【" + paramCode + "】，可选值：" + StrUtil.join("、", EnvParamEnum.ARRAYS);
            }
            int hour = hours == null ? DEFAULT_HOURS : Math.max(1, Math.min(hours, MAX_HOURS));
            LocalDateTime startTime = LocalDateTime.now().minusHours(hour);

            // 取原始采样点后在内存聚合，避免让模型接触全量明细
            List<TelemetryDataDO> rawList = telemetryService.getTelemetryChart(device.getId(), param.getCode(), startTime, null);
            if (CollUtil.isEmpty(rawList)) {
                return "设备【" + device.getDeviceName() + "】的参数 " + param.getName() + " 在最近 " + hour + " 小时内没有遥测记录。";
            }
            // 超出上限时只保留最近 MAX_POINTS 条参与统计
            List<TelemetryDataDO> list = rawList.size() > MAX_POINTS
                    ? rawList.subList(rawList.size() - MAX_POINTS, rawList.size()) : rawList;

            // 一次遍历同时算总量指标与时间桶
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            double sum = 0;
            int count = 0;
            boolean hourly = hour <= 48;
            Map<LocalDateTime, double[]> buckets = new TreeMap<>();
            for (TelemetryDataDO data : list) {
                if (data.getParamValue() == null || data.getReportTime() == null) {
                    continue;
                }
                double value = data.getParamValue().doubleValue();
                min = Math.min(min, value);
                max = Math.max(max, value);
                sum += value;
                count++;
                // 桶的 key 截断到小时或天，值为 [求和, 条数]
                LocalDateTime bucketKey = hourly
                        ? data.getReportTime().truncatedTo(ChronoUnit.HOURS)
                        : data.getReportTime().truncatedTo(ChronoUnit.DAYS);
                double[] agg = buckets.computeIfAbsent(bucketKey, k -> new double[2]);
                agg[0] += value;
                agg[1]++;
            }
            if (count == 0) {
                return "设备【" + device.getDeviceName() + "】的参数 " + param.getName() + " 在最近 " + hour + " 小时内的记录数值为空。";
            }

            // 组装摘要：整体指标 + 最近 MAX_BUCKETS 个时段的均值趋势
            StringBuilder sb = new StringBuilder();
            sb.append("设备【").append(device.getDeviceName()).append("】参数 ").append(param.getName())
                    .append("（").append(param.getCode()).append("，单位 ").append(param.getUnit()).append("）最近 ")
                    .append(hour).append(" 小时统计（样本 ").append(count).append(" 条）：\n");
            sb.append("- 最小值：").append(formatNumber(min)).append("\n");
            sb.append("- 最大值：").append(formatNumber(max)).append("\n");
            sb.append("- 平均值：").append(formatNumber(sum / count)).append("\n");
            sb.append("- 趋势（").append(hourly ? "按小时均值" : "按天均值").append("）：\n");
            List<Map.Entry<LocalDateTime, double[]>> entries = new ArrayList<>(buckets.entrySet());
            int fromIndex = Math.max(0, entries.size() - MAX_BUCKETS);
            DateTimeFormatter formatter = hourly ? HOUR_FORMATTER : DAY_FORMATTER;
            for (Map.Entry<LocalDateTime, double[]> entry : entries.subList(fromIndex, entries.size())) {
                double[] agg = entry.getValue();
                sb.append("  - ").append(entry.getKey().format(formatter))
                        .append(" 均值 ").append(formatNumber(agg[0] / agg[1]))
                        .append("（").append((int) agg[1]).append(" 条）\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("[queryTelemetryStats][遥测统计失败]", e);
            return "遥测统计分析失败：" + e.getMessage();
        }
    }

    /**
     * 作用：查询告警记录（只读）
     */
    @Tool(name = "queryAlertRecords", description = "查询告警记录，可按设备名称模糊匹配、告警状态过滤，并只看最近 N 小时内的告警。返回设备、参数、告警级别、触发值、阈值描述、触发时间、恢复时间。")
    public String queryAlertRecords(
            @ToolParam(description = "设备名称，模糊匹配，不传查全部设备", required = false) String deviceName,
            @ToolParam(description = "告警状态：0-未恢复 1-已恢复，不传则不过滤", required = false) Integer alertStatus,
            @ToolParam(description = "只看最近多少小时内的告警，范围 1-720，默认 72", required = false) Integer hours) {
        try {
            // 现有告警分页只支持 deviceId 精确过滤，先按设备名解析出编号
            AlertRecordPageReqVO reqVO = new AlertRecordPageReqVO();
            reqVO.setPageNo(1);
            reqVO.setPageSize(MAX_ROWS);
            reqVO.setAlertStatus(alertStatus);
            String name = StrUtil.trimToNull(deviceName);
            if (name != null) {
                DeviceDO device = deviceService.getDeviceByName(name);
                if (device == null) {
                    return "未找到设备【" + deviceName + "】，请先调用 queryDeviceStatus 确认设备名称。";
                }
                reqVO.setDeviceId(device.getId());
            }
            int hour = hours == null ? DEFAULT_ALERT_HOURS : Math.max(1, Math.min(hours, MAX_ALERT_HOURS));
            LocalDateTime startTime = LocalDateTime.now().minusHours(hour);

            // 分页按触发时间倒序，取最新 MAX_ROWS 条后再按时间窗过滤
            PageResult<AlertRecordDO> page = alertService.getAlertRecordPage(reqVO);
            List<AlertRecordDO> list = new ArrayList<>();
            for (AlertRecordDO record : page.getList()) {
                if (record.getTriggerTime() != null && !record.getTriggerTime().isBefore(startTime)) {
                    list.add(record);
                }
            }
            if (CollUtil.isEmpty(list)) {
                return "未查询到符合条件的告警记录（最近 " + hour + " 小时）。";
            }
            StringBuilder sb = new StringBuilder("共查询到 " + list.size() + " 条告警记录（最近 " + hour + " 小时）：\n");
            for (AlertRecordDO record : list) {
                sb.append("- 设备：").append(record.getDeviceName())
                        .append("，参数：").append(record.getParamCode())
                        .append("，级别：").append(record.getAlertLevel() != null && record.getAlertLevel().equals(AlertLevelEnum.SERIOUS.getLevel()) ? "严重" : "一般")
                        .append("，触发值：").append(formatNumber(record.getTriggerValue()))
                        .append("，阈值：").append(StrUtil.blankToDefault(record.getThresholdDesc(), "未填写"))
                        .append("，状态：").append(Integer.valueOf(1).equals(record.getAlertStatus()) ? "已恢复" : "未恢复")
                        .append("，触发时间：").append(formatTime(record.getTriggerTime()))
                        .append("，恢复时间：").append(formatTime(record.getResolveTime()))
                        .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("[queryAlertRecords][查询告警记录失败]", e);
            return "查询告警记录失败：" + e.getMessage();
        }
    }

    /** 作用：时间统一格式化，空值返回“无” */
    private static String formatTime(LocalDateTime time) {
        return time == null ? "无" : time.format(TIME_FORMATTER);
    }

    /** 作用：数值保留两位小数并去掉多余的 0，空值返回“无” */
    private static String formatNumber(BigDecimal value) {
        if (value == null) {
            return "无";
        }
        return formatNumber(value.doubleValue());
    }

    private static String formatNumber(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

}
