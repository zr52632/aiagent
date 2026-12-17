package cn.iocoder.yudao.module.env.controller.admin.device;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DevicePageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DeviceRespVO;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DeviceSaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.device.DeviceDO;
import cn.iocoder.yudao.module.env.service.device.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 设备管理 Controller
 * 作用：对外提供设备增删改查与地图点位接口（路径 /env/device/*）
 */
@Tag(name = "管理后台 - 排污设备")
@RestController
@RequestMapping("/env/device")
@Validated
public class DeviceController {

    @Resource
    private DeviceService deviceService;

    @PostMapping("/create")
    @Operation(summary = "创建设备")
    public CommonResult<Long> createDevice(@Valid @RequestBody DeviceSaveReqVO createReqVO) {
        return success(deviceService.createDevice(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "修改设备")
    public CommonResult<Boolean> updateDevice(@Valid @RequestBody DeviceSaveReqVO updateReqVO) {
        deviceService.updateDevice(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除设备")
    public CommonResult<Boolean> deleteDevice(@RequestParam("id") Long id) {
        deviceService.deleteDevice(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取设备详情")
    public CommonResult<DeviceRespVO> getDevice(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(deviceService.getDevice(id), DeviceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "设备分页列表")
    public CommonResult<PageResult<DeviceRespVO>> getDevicePage(@Valid DevicePageReqVO pageReqVO) {
        PageResult<DeviceDO> page = deviceService.getDevicePage(pageReqVO);
        return success(BeanUtils.toBean(page, DeviceRespVO.class));
    }

    @GetMapping("/map")
    @Operation(summary = "地图点位列表（有坐标的设备）")
    public CommonResult<List<DeviceRespVO>> getDeviceMap() {
        return success(BeanUtils.toBean(deviceService.getDeviceListWithLocation(), DeviceRespVO.class));
    }
}
