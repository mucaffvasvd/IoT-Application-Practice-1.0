package com.aquames.module.system.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 操作日志切面。
 *
 * W07 公共平台模块实现 sys_oper_log 后，在此补充对登录、用户/角色授权、
 * 工单状态变更、库存扣减、设备派工等关键操作的拦截与落库。
 */
@Aspect
@Component
public class LogAspect {
}