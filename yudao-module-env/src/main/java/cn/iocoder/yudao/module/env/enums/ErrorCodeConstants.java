package cn.iocoder.yudao.module.env.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * 排污管控模块错误码常量
 * 作用：集中定义业务异常码与提示，Service 抛异常时引用，避免硬编码
 * 错误码段：1_004_000 起（与芋道其他模块错开）
 */
public interface ErrorCodeConstants {

    ErrorCode DEVICE_NOT_EXISTS = new ErrorCode(1_004_001, "设备不存在");
    ErrorCode DEVICE_NAME_DUPLICATE = new ErrorCode(1_004_002, "设备名称已存在({})");
    ErrorCode ALERT_RULE_NOT_EXISTS = new ErrorCode(1_004_003, "告警规则不存在");
    ErrorCode TELEMETRY_PARAM_INVALID = new ErrorCode(1_004_004, "遥测参数编码无效({})");
    ErrorCode AGENT_FILE_INVALID = new ErrorCode(1_004_005, "上传文件无效：{}");
    ErrorCode AGENT_FILE_NOT_EXISTS = new ErrorCode(1_004_006, "附件不存在或无权访问");
}
