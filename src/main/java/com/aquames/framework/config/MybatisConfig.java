package com.aquames.framework.config;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 配置：只扫描带 @Mapper 注解的接口，避免把 service 接口误注册为 Mapper。
 */
@Configuration
@MapperScan(basePackages = "com.aquames.module", annotationClass = Mapper.class)
public class MybatisConfig {
}