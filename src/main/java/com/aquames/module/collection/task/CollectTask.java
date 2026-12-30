package com.aquames.module.collection.task;

import com.aquames.module.collection.service.CollectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 数据采集定时任务：仅当 aquames.collect.enabled=true 时注册并周期轮询 Modbus 从站。
 */
@Component
@ConditionalOnProperty(prefix = "aquames.collect", name = "enabled", havingValue = "true")
public class CollectTask {

    private static final Logger log = LoggerFactory.getLogger(CollectTask.class);

    private final CollectionService collectionService;

    public CollectTask(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @Scheduled(fixedDelayString = "${aquames.collect.poll-interval-ms:2000}")
    public void poll() {
        try {
            collectionService.pollOnce();
        } catch (Exception e) {
            log.warn("定时采集轮询失败: {}", e.getMessage());
        }
    }
}
