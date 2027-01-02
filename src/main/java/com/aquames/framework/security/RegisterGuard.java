package com.aquames.framework.security;

import com.aquames.common.BusinessException;
import com.aquames.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 注册开关与按来源 IP 的频率限制（V3-06）：
 * 1. aquames.register.enabled=false 时关闭公开自助注册；
 * 2. 同一 IP 在统计窗口内最多提交 N 次注册请求，超出后临时锁定一段时间；
 * 3. 进程内实现，适合单机课程项目部署；多实例部署应改用网关限流或 Redis。
 */
@Component
public class RegisterGuard {

    private static final long CLEAN_TTL_MILLIS = 24 * 60 * 60 * 1000L;

    private final boolean enabled;
    private final int maxPerWindow;
    private final long windowMillis;
    private final long lockMillis;

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public RegisterGuard(@Value("${aquames.register.enabled:true}") boolean enabled,
                         @Value("${aquames.register.ip-max-per-window:5}") int maxPerWindow,
                         @Value("${aquames.register.window-seconds:600}") long windowSeconds,
                         @Value("${aquames.register.lock-seconds:600}") long lockSeconds) {
        this.enabled = enabled;
        this.maxPerWindow = Math.max(1, maxPerWindow);
        this.windowMillis = Math.max(1L, windowSeconds) * 1000L;
        this.lockMillis = Math.max(1L, lockSeconds) * 1000L;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void checkAndRecord(String ip) {
        if (!enabled) {
            throw new BusinessException(Result.CODE_FORBIDDEN, "系统暂未开放自助注册，请联系管理员");
        }
        long now = System.currentTimeMillis();
        String key = ip == null || ip.trim().isEmpty() ? "unknown" : ip.trim();
        Attempt attempt = attempts.computeIfAbsent(key, k -> new Attempt());
        synchronized (attempt) {
            if (attempt.lockedUntil > now) {
                long seconds = (attempt.lockedUntil - now + 999) / 1000;
                throw new BusinessException(Result.CODE_TOO_MANY_REQUESTS,
                        "注册操作过于频繁，请 " + seconds + " 秒后再试");
            }
            if (attempt.lockedUntil > 0 && attempt.lockedUntil <= now) {
                attempt.lockedUntil = 0;
                attempt.count = 0;
                attempt.windowStart = 0;
            }
            if (attempt.windowStart == 0 || now - attempt.windowStart > windowMillis) {
                attempt.windowStart = now;
                attempt.count = 0;
            }
            attempt.count++;
            attempt.lastUpdated = now;
            if (attempt.count > maxPerWindow) {
                attempt.lockedUntil = now + lockMillis;
                attempt.count = 0;
                long seconds = Math.max(1L, lockMillis / 1000L);
                throw new BusinessException(Result.CODE_TOO_MANY_REQUESTS,
                        "注册操作过于频繁，请 " + seconds + " 秒后再试");
            }
        }
        cleanupIfNeeded(now);
    }

    private void cleanupIfNeeded(long now) {
        if (attempts.size() < 500) {
            return;
        }
        Iterator<Map.Entry<String, Attempt>> it = attempts.entrySet().iterator();
        while (it.hasNext()) {
            Attempt a = it.next().getValue();
            synchronized (a) {
                if (a.lockedUntil <= now && now - a.lastUpdated > CLEAN_TTL_MILLIS) {
                    it.remove();
                }
            }
        }
    }

    private static class Attempt {
        private long windowStart;
        private int count;
        private long lockedUntil;
        private long lastUpdated = System.currentTimeMillis();
    }
}
