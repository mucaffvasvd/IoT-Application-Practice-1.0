package com.aquames.module.collection.task;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 采集任务运行状态（内存快照，供采集配置页展示最后一次轮询结果）。
 */
@Component
public class CollectRuntime {

    private volatile LocalDateTime lastPollTime;
    private volatile Boolean lastSuccess;
    private volatile String lastMessage = "尚未执行轮询";
    private volatile Integer lastSuccessCount = 0;
    private volatile Integer lastFailCount = 0;
    private volatile long pollCount = 0L;

    public synchronized void record(LocalDateTime time, int successCount, int failCount, String message) {
        this.lastPollTime = time;
        this.lastSuccessCount = successCount;
        this.lastFailCount = failCount;
        this.lastSuccess = failCount == 0 && successCount > 0;
        this.lastMessage = message;
        this.pollCount++;
    }

    public synchronized void recordFailure(String message) {
        this.lastPollTime = LocalDateTime.now();
        this.lastSuccess = false;
        this.lastSuccessCount = 0;
        this.lastFailCount = 0;
        this.lastMessage = message;
        this.pollCount++;
    }

    public LocalDateTime getLastPollTime() {
        return lastPollTime;
    }

    public Boolean getLastSuccess() {
        return lastSuccess;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public Integer getLastSuccessCount() {
        return lastSuccessCount;
    }

    public Integer getLastFailCount() {
        return lastFailCount;
    }

    public long getPollCount() {
        return pollCount;
    }
}
