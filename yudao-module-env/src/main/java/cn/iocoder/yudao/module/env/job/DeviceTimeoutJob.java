package cn.iocoder.yudao.module.env.job;

import cn.iocoder.yudao.module.env.service.device.DeviceService;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 设备状态刷新定时任务
 * 作用：固定间隔扫描在线设备，超过 5 分钟无遥测/连接活动的置为离线，实现"超时未上报"状态刷新
 */
@Component
public class DeviceTimeoutJob {

    @Resource
    private DeviceService deviceService;

    /** 作用：定时执行超时离线判定（固定间隔 60 秒） */
    @Scheduled(fixedDelay = 60_000)
    public void refreshTimeoutDevices() {
        deviceService.refreshTimeoutOffline();
    }
}
