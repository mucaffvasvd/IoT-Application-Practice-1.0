package com.aquames.framework.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 方法/类级“满足任一权限即可”校验注解，主要用于跨模块共用的下拉选项接口：
 * 调用方具备任一业务页面/按钮权限时放行，避免低权限账号枚举无关业务数据。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresAnyPerm {

    /** 任一满足即可的权限标识列表，例如 {"eqm:fault:list", "eqm:equipment:list"} */
    String[] value();
}
