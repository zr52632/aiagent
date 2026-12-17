package cn.iocoder.yudao.module.env.job;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 排污管控模块定时任务配置
 * 作用：显式开启 Spring @Scheduled（local 环境排除了 Quartz 自动配置，避免定时任务不生效）
 */
@Configuration
@EnableScheduling
public class SchedulingConfiguration {
}
