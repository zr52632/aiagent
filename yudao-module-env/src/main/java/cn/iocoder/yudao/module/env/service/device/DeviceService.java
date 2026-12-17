package cn.iocoder.yudao.module.env.service.device;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DevicePageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DeviceSaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.device.DeviceDO;

import java.util.List;

/**
 * 设备 Service 接口
 * 作用：定义设备增删改查与地图点位的业务方法
 */
public interface DeviceService {

    /** 作用：创建设备，返回设备编号 */
    Long createDevice(DeviceSaveReqVO createReqVO);

    /** 作用：修改设备 */
    void updateDevice(DeviceSaveReqVO updateReqVO);

    /** 作用：删除设备 */
    void deleteDevice(Long id);

    /** 作用：按编号获取设备，不存在返回 null */
    DeviceDO getDevice(Long id);

    /** 作用：按设备名称获取设备（MQTT 连接识别用） */
    DeviceDO getDeviceByName(String deviceName);

    /** 作用：设备分页列表 */
    PageResult<DeviceDO> getDevicePage(DevicePageReqVO pageReqVO);

    /** 作用：地图点位列表（有坐标的设备） */
    List<DeviceDO> getDeviceListWithLocation();

    /** 作用：MQTT 连接时自动注册设备，已存在则更新状态为在线；返回设备 DO */
    DeviceDO registerOrUpdateByMqtt(String deviceName, String productKey, Integer status);

    /** 作用：遥测上报时刷新设备为在线并更新最后活动时间（状态机：有数据即在线） */
    void touchOnline(Long deviceId);

    /** 作用：扫描超时未上报的设备，把在线且超过 5 分钟无活动的置为离线；返回置离线数量 */
    int refreshTimeoutOffline();
}
