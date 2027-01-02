package com.aquames.framework.security;

import com.aquames.common.BusinessException;
import com.aquames.common.Result;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败限流与临时锁定（进程内实现，适合单机课程项目部署）：
 * 1. 同一账号 10 分钟窗口内连续失败 5 次 → 临时锁定 2 分钟，继续失败则按 2× 递增，最长 15 分钟；
 * 2. 同一 IP 10 分钟窗口内累计失败 20 次 → 临时锁定 5 分钟；
 * 3. 登录成功后清空该账号与 IP 的失败计数；
 * 4. 每次失败/锁定仍由 AuthService 写入 sys_oper_log，形成安全审计记录。
 */
@Component
public class LoginAttemptService {

    private static final int USER_MAX_FAILURES = 5;
    private static final int IP_MAX_FAILURES = 20;
    private static final long WINDOW_MILLIS = 10 * 60 * 1000L;
    private static final long USER_BASE_LOCK_SECONDS = 120L;
    private static final long IP_LOCK_SECONDS = 300L;
    private static final long MAX_LOCK_SECONDS = 900L;
    private static final long CLEAN_TTL_MILLIS = 24 * 60 * 60 * 1000L;

    private final Map<String, Attempt> userAttempts = new ConcurrentHashMap<>();
    private final Map<String, Attempt> ipAttempts = new ConcurrentHashMap<>();

    /**
     * 登录前检查账号/IP 是否处于锁定状态；锁定时抛出 429 业务异常。
     */
    public void checkBlocked(String username, String ip) {
        long now = System.currentTimeMillis();
        long lockedSeconds = Math.max(remainingSeconds(userAttempts.get(userKey(username)), now),
                remainingSeconds(ipAttempts.get(ipKey(ip)), now));
        if (lockedSeconds > 0) {
            throw new BusinessException(Result.CODE_TOO_MANY_REQUESTS,
                    "登录失败次数过多，请 " + lockedSeconds + " 秒后再试");
        }
    }

    /**
     * 记录一次账号或密码错误；若本次触发锁定，则抛出 429 业务异常。
     */
    public void recordFailure(String username, String ip) {
        long now = System.currentTimeMillis();
        long userLock = registerFailure(userAttempts, userKey(username), now,
                USER_MAX_FAILURES, USER_BASE_LOCK_SECONDS, true);
        long ipLock = registerFailure(ipAttempts, ipKey(ip), now,
                IP_MAX_FAILURES, IP_LOCK_SECONDS, false);
        long lockedSeconds = Math.max(userLock, ipLock);
        if (lockedSeconds > 0) {
            throw new BusinessException(Result.CODE_TOO_MANY_REQUESTS,
                    "登录失败次数过多，请 " + lockedSeconds + " 秒后再试");
        }
        cleanupIfNeeded(now);
    }

    /**
     * 登录成功后清除该账号与 IP 的失败记录。
     */
    public void reset(String username, String ip) {
        if (username != null && !username.trim().isEmpty()) {
            userAttempts.remove(userKey(username));
        }
        if (ip != null && !ip.trim().isEmpty()) {
            ipAttempts.remove(ipKey(ip));
        }
    }

    private long registerFailure(Map<String, Attempt> attempts, String key, long now,
                                 int maxFailures, long baseLockSeconds, boolean exponential) {
        Attempt attempt = attempts.computeIfAbsent(key, k -> new Attempt());
        synchronized (attempt) {
            if (attempt.lockedUntil > now) {
                return (attempt.lockedUntil - now + 999) / 1000;
            }
            if (attempt.lockedUntil > 0 && attempt.lockedUntil <= now) {
                // 上一次锁定已过期，重新开始计数但保留锁定次数以延续退避梯度
                attempt.lockedUntil = 0;
                attempt.failures = 0;
                attempt.windowStart = now;
            }
            if (attempt.windowStart == 0 || now - attempt.windowStart > WINDOW_MILLIS) {
                attempt.windowStart = now;
                attempt.failures = 0;
            }
            attempt.failures++;
            if (attempt.failures >= maxFailures) {
                attempt.lockCount++;
                long lockSeconds = baseLockSeconds;
                if (exponential && attempt.lockCount > 1) {
                    lockSeconds = Math.min(MAX_LOCK_SECONDS, baseLockSeconds * (1L << Math.min(attempt.lockCount - 1, 3)));
                }
                attempt.lockedUntil = now + lockSeconds * 1000L;
                attempt.failures = 0;
                attempt.lastUpdated = now;
                return lockSeconds;
            }
            attempt.lastUpdated = now;
            return 0;
        }
    }

    private long remainingSeconds(Attempt attempt, long now) {
        if (attempt == null) {
            return 0;
        }
        synchronized (attempt) {
            return attempt.lockedUntil > now ? (attempt.lockedUntil - now + 999) / 1000 : 0;
        }
    }

    private void cleanupIfNeeded(long now) {
        long total = (long) userAttempts.size() + ipAttempts.size();
        if (total < 500 || now % 100 != 0) {
            return;
        }
        removeExpired(userAttempts, now);
        removeExpired(ipAttempts, now);
    }

    private void removeExpired(Map<String, Attempt> attempts, long now) {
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

    private String userKey(String username) {
        return "u:" + (username == null ? "" : username.trim().toLowerCase());
    }

    private String ipKey(String ip) {
        return "ip:" + (ip == null || ip.trim().isEmpty() ? "unknown" : ip.trim());
    }

    private static class Attempt {
        private int failures;
        private long windowStart;
        private long lockedUntil;
        private int lockCount;
        private long lastUpdated = System.currentTimeMillis();
    }
}
