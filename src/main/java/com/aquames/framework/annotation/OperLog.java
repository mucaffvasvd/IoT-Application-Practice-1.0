package com.aquames.framework.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标注在 Controller 方法上，由 LogAspect 拦截并写入 sys_oper_log。
 * businessType 取值见 Constants.LOG_BIZ_*：0 其它 / 1 新增 / 2 修改 / 3 删除 / 4 授权 / 5 出库。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /** 模块标题，如“用户管理” */
    String title();

    /** 业务类型，默认 0 其它 */
    int businessType() default 0;
}
