package com.aquames.framework.security;

import com.aquames.common.BusinessException;
import com.aquames.common.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * V3-06 注册开关与 IP 限流单元测试。
 */
class RegisterGuardTest {

    @Test
    void limitsPerIpWithinWindowAndLocksTemporarily() {
        RegisterGuard guard = new RegisterGuard(true, 2, 600, 600);
        assertDoesNotThrow(() -> guard.checkAndRecord("127.0.0.1"));
        assertDoesNotThrow(() -> guard.checkAndRecord("127.0.0.1"));
        BusinessException blocked = assertThrows(BusinessException.class, () -> guard.checkAndRecord("127.0.0.1"));
        assertEquals(Result.CODE_TOO_MANY_REQUESTS, blocked.getCode());
        assertTrue(blocked.getMessage().contains("注册操作过于频繁"));
        // 其他 IP 不受影响
        assertDoesNotThrow(() -> guard.checkAndRecord("203.0.113.9"));
        // 锁定期间继续提交仍被拒绝
        BusinessException stillBlocked = assertThrows(BusinessException.class, () -> guard.checkAndRecord("127.0.0.1"));
        assertEquals(Result.CODE_TOO_MANY_REQUESTS, stillBlocked.getCode());
    }

    @Test
    void disabledSwitchRejectsWithForbidden() {
        RegisterGuard guard = new RegisterGuard(false, 5, 600, 600);
        BusinessException e = assertThrows(BusinessException.class, () -> guard.checkAndRecord("127.0.0.1"));
        assertEquals(Result.CODE_FORBIDDEN, e.getCode());
        assertTrue(e.getMessage().contains("暂未开放自助注册"));
    }

    @Test
    void blankIpFallsBackToUnknownBucket() {
        RegisterGuard guard = new RegisterGuard(true, 1, 600, 600);
        assertDoesNotThrow(() -> guard.checkAndRecord(null));
        BusinessException e = assertThrows(BusinessException.class, () -> guard.checkAndRecord("  "));
        assertEquals(Result.CODE_TOO_MANY_REQUESTS, e.getCode());
    }
}
