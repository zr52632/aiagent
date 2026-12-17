package cn.iocoder.yudao.module.env.controller.admin.alert;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRecordPageReqVO;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRecordRespVO;
import cn.iocoder.yudao.module.env.controller.admin.alert.vo.AlertRuleSaveReqVO;
import cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRecordDO;
import cn.iocoder.yudao.module.env.service.alert.AlertService;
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

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 告警管理 Controller
 * 作用：阈值规则 CRUD、告警记录分页、手动解除（路径 /env/alert/*）
 */
@Tag(name = "管理后台 - 告警")
@RestController
@RequestMapping("/env/alert")
@Validated
public class AlertController {

    @Resource
    private AlertService alertService;

    @PostMapping("/rule/create")
    @Operation(summary = "创建告警规则")
    public CommonResult<Long> createAlertRule(@Valid @RequestBody AlertRuleSaveReqVO reqVO) {
        return success(alertService.createAlertRule(reqVO));
    }

    @PutMapping("/rule/update")
    @Operation(summary = "修改告警规则")
    public CommonResult<Boolean> updateAlertRule(@Valid @RequestBody AlertRuleSaveReqVO reqVO) {
        alertService.updateAlertRule(reqVO);
        return success(true);
    }

    @DeleteMapping("/rule/delete")
    @Operation(summary = "删除告警规则")
    public CommonResult<Boolean> deleteAlertRule(@RequestParam("id") Long id) {
        alertService.deleteAlertRule(id);
        return success(true);
    }

    @GetMapping("/rule/page")
    @Operation(summary = "告警规则分页列表")
    public CommonResult<PageResult<cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRuleDO>> getAlertRulePage(
            @RequestParam(value = "deviceId", required = false) Long deviceId) {
        // 作用：按设备返回启用规则；不传设备则返回空列表（规则页按设备筛选）
        if (deviceId == null) {
            return success(new PageResult<>(java.util.Collections.emptyList(), 0L));
        }
        java.util.List<cn.iocoder.yudao.module.env.dal.dataobject.alert.AlertRuleDO> rules =
                alertService.getEnabledRulesByDevice(deviceId);
        return success(new PageResult<>(rules, (long) rules.size()));
    }

    @GetMapping("/record/page")
    @Operation(summary = "告警记录分页列表")
    public CommonResult<PageResult<AlertRecordRespVO>> getAlertRecordPage(@Valid AlertRecordPageReqVO pageReqVO) {
        PageResult<AlertRecordDO> page = alertService.getAlertRecordPage(pageReqVO);
        return success(BeanUtils.toBean(page, AlertRecordRespVO.class));
    }

    @PutMapping("/record/resolve")
    @Operation(summary = "手动解除告警")
    public CommonResult<Boolean> resolveAlert(@RequestParam("id") Long id) {
        alertService.resolveAlert(id);
        return success(true);
    }
}
