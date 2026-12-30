package com.aquames.framework.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 方法/类级权限校验注解，由 PermissionInterceptor 解析。
 * 权限标识格式：模块:实体:动作，如 prod:wo:publish。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPerm {

    /** 权限标识，例如 prod:wo:publish */
    String value();
}