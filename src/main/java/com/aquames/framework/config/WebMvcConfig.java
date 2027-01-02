package com.aquames.framework.config;

import com.aquames.framework.interceptor.LoginInterceptor;
import com.aquames.framework.interceptor.PermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：注册登录拦截器与权限拦截器。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private static final String[] STATIC_EXCLUDES = {
            "/css/**", "/js/**", "/lib/**", "/images/**", "/favicon.ico"
    };

    private static final String[] PUBLIC_PATHS = {
            "/", "/login", "/register", "/error", "/error/**", "/trace/**"
    };

    private final LoginInterceptor loginInterceptor;
    private final PermissionInterceptor permissionInterceptor;

    public WebMvcConfig(LoginInterceptor loginInterceptor, PermissionInterceptor permissionInterceptor) {
        this.loginInterceptor = loginInterceptor;
        this.permissionInterceptor = permissionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(STATIC_EXCLUDES)
                .excludePathPatterns(PUBLIC_PATHS);

        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(STATIC_EXCLUDES)
                .excludePathPatterns(PUBLIC_PATHS);
    }
}
