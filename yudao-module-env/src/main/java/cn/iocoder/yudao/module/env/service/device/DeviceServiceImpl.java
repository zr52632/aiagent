package cn.iocoder.yudao.module.env.service.device;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DevicePageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DeviceSaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.device.DeviceDO;
import cn.iocoder.yudao.module.env.dal.mysql.device.DeviceMapper;
import cn.iocoder.yudao.module.env.enums.DeviceStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.DEVICE_NAME_DUPLICATE;
import static cn.iocoder.yudao.module.env.enums.ErrorCodeConstants.DEVICE_NOT_EXISTS;

/**
 * 设备 Service 实现类
 * 作用：设备业务规则（名称唯一、存在性校验）与 MQTT 自动注册
 */
@Service
@Validated
public class DeviceServiceImpl implements DeviceService {

    @Resource
    private DeviceMapper deviceMapper;

    /** 作用：超时未上报判离线的阈值（5 分钟，与用户确认口径一致） */
    private static final long OFFLINE_TIMEOUT_MINUTES = 5;

    @Override
    public Long createDevice(DeviceSaveReqVO createReqVO) {
        // 作用：校验设备名称唯一，避免 MQTT 连接识别时命中多条
        validateDeviceNameUnique(null, createReqVO.getDeviceName());
        // 作用：VO 转 DO 并入库，状态为空时默认未知
        DeviceDO device = BeanUtils.toBean(createReqVO, DeviceDO.class);
        if (device.getStatus() == null) {
            device.setStatus(DeviceStatusEnum.UNKNOWN.getStatus());
        }
        deviceMapper.insert(device);
        return device.getId();
    }

    @Override
    public void updateDevice(DeviceSaveReqVO updateReqVO) {
        // 作用：校验设备存在 + 改名后不与其他设备冲突
        validateDeviceExists(updateReqVO.getId());
        validateDeviceNameUnique(updateReqVO.getId(), updateReqVO.getDeviceName());
        // 作用：VO 转 DO 按主键更新
        DeviceDO updateObj = BeanUtils.toBean(updateReqVO, DeviceDO.class);
        deviceMapper.updateById(updateObj);
    }

    @Override
    public void deleteDevice(Long id) {
        validateDeviceExists(id);
        deviceMapper.deleteById(id);
    }

    @Override
    public DeviceDO getDevice(Long id) {
        return deviceMapper.selectById(id);
    }

    @Override
    public DeviceDO getDeviceByName(String deviceName) {
        return deviceMapper.selectByDeviceName(deviceName);
    }

    @Override
    public PageResult<DeviceDO> getDevicePage(DevicePageReqVO pageReqVO) {
        return deviceMapper.selectPage(pageReqVO);
    }

    @Override
    public List<DeviceDO> getDeviceListWithLocation() {
        return deviceMapper.selectListWithLocation();
    }

    @Override
    public DeviceDO registerOrUpdateByMqtt(String deviceName, String productKey, Integer status) {
        // 作用：MQTT 连接/断开事件按 clientId 找设备；找到则更新状态并刷新活动时间，找不到则自动注册
        Integer targetStatus = status == null ? DeviceStatusEnum.ONLINE.getStatus() : status;
        LocalDateTime now = LocalDateTime.now();
        DeviceDO device = deviceMapper.selectByDeviceName(deviceName);
        if (device != null) {
            DeviceDO updateObj = new DeviceDO();
            updateObj.setId(device.getId());
            updateObj.setStatus(targetStatus);
            // 作用：在线时刷新最后活动时间，供超时离线判定
            if (DeviceStatusEnum.ONLINE.getStatus().equals(targetStatus)) {
                updateObj.setLastActiveTime(now);
            }
            deviceMapper.updateById(updateObj);
            device.setStatus(targetStatus);
            if (updateObj.getLastActiveTime() != null) {
                device.setLastActiveTime(now);
            }
            return device;
        }
        DeviceDO newDevice = new DeviceDO();
        newDevice.setDeviceName(deviceName);
        newDevice.setProductKey(productKey);
        newDevice.setStatus(targetStatus);
        // 作用：自动注册的设备若为在线，记录活动时间起点
        if (DeviceStatusEnum.ONLINE.getStatus().equals(targetStatus)) {
            newDevice.setLastActiveTime(now);
        }
        deviceMapper.insert(newDevice);
        return newDevice;
    }

    @Override
    public void touchOnline(Long deviceId) {
        // 作用：遥测上报代表设备在线，状态置在线并刷新最后活动时间
        DeviceDO updateObj = new DeviceDO();
        updateObj.setId(deviceId);
        updateObj.setStatus(DeviceStatusEnum.ONLINE.getStatus());
        updateObj.setLastActiveTime(LocalDateTime.now());
        deviceMapper.updateById(updateObj);
    }

    @Override
    public int refreshTimeoutOffline() {
        // 作用：扫描在线设备，最后活动时间超过 5 分钟（或为空）的置为离线
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(OFFLINE_TIMEOUT_MINUTES);
        List<DeviceDO> onlineList = deviceMapper.selectOnlineList();
        int count = 0;
        for (DeviceDO device : onlineList) {
            LocalDateTime last = device.getLastActiveTime();
            if (last == null || last.isBefore(deadline)) {
                DeviceDO updateObj = new DeviceDO();
                updateObj.setId(device.getId());
                updateObj.setStatus(DeviceStatusEnum.OFFLINE.getStatus());
                deviceMapper.updateById(updateObj);
                count++;
            }
        }
        return count;
    }

    /** 作用：校验设备编号存在，否则抛业务异常 */
    private void validateDeviceExists(Long id) {
        if (deviceMapper.selectById(id) == null) {
            throw exception(DEVICE_NOT_EXISTS);
        }
    }

    /** 作用：校验设备名称不被其他设备占用（排除自身） */
    private void validateDeviceNameUnique(Long id, String deviceName) {
        DeviceDO exist = deviceMapper.selectByDeviceName(deviceName);
        if (exist == null || exist.getId().equals(id)) {
            return;
        }
        throw exception(DEVICE_NAME_DUPLICATE, deviceName);
    }
}
