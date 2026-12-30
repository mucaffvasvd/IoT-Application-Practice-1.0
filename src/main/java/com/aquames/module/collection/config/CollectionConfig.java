package com.aquames.module.collection.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 数据采集模块配置：启用 Spring 定时任务（CollectTask 仅在 aquames.collect.enabled=true 时注册）。
 */
@Configuration
@EnableScheduling
public class CollectionConfig {
}
