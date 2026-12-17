package cn.iocoder.yudao.module.env.dal.mysql.device;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.env.controller.admin.device.vo.DevicePageReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.device.DeviceDO;
import cn.iocoder.yudao.module.env.enums.DeviceStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 设备 Mapper
 * 作用：封装设备表的分页、按名称查询、地图点位查询
 */
@Mapper
public interface DeviceMapper extends BaseMapperX<DeviceDO> {

    /** 作用：按设备名精确查询，用于 MQTT 连接时识别设备与自动注册 */
    default DeviceDO selectByDeviceName(String deviceName) {
        return selectOne(DeviceDO::getDeviceName, deviceName);
    }

    /** 作用：设备列表分页，名称模糊匹配 + 状态精确匹配 */
    default PageResult<DeviceDO> selectPage(DevicePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DeviceDO>()
                .likeIfPresent(DeviceDO::getDeviceName, reqVO.getDeviceName())
                .eqIfPresent(DeviceDO::getStatus, reqVO.getStatus())
                .orderByDesc(DeviceDO::getId));
    }

    /** 作用：地图点位查询，只取有坐标的设备；状态色由前端按 status 计算 */
    default List<DeviceDO> selectListWithLocation() {
        return selectList(new LambdaQueryWrapperX<DeviceDO>()
                .isNotNull(DeviceDO::getLongitude)
                .isNotNull(DeviceDO::getLatitude));
    }

    /** 作用：查询全部在线设备，供超时未上报判离线扫描 */
    default List<DeviceDO> selectOnlineList() {
        return selectList(new LambdaQueryWrapperX<DeviceDO>()
                .eq(DeviceDO::getStatus, DeviceStatusEnum.ONLINE.getStatus()));
    }
}
