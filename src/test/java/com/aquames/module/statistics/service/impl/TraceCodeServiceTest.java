package com.aquames.module.statistics.service.impl;

import com.aquames.common.BusinessException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 成品溯源码单元测试：HMAC 签名、篡改拒绝、非法工单号与二维码 PNG 输出。
 */
class TraceCodeServiceTest {

    private final TraceCodeServiceImpl service = new TraceCodeServiceImpl("unit-test-secret-2027");

    @Test
    void tokenRoundTripAndTamperRejected() {
        String token = service.createToken("WO20261220001");
        assertTrue(token.contains("."));
        assertEquals("WO20261220001", service.resolveWoNo(token));

        // 篡改签名
        String tamperedSig = token.substring(0, token.length() - 1)
                + (token.endsWith("A") ? "B" : "A");
        assertNull(service.resolveWoNo(tamperedSig));

        // 篡改工单号载荷（签名不匹配）
        String other = service.createToken("WO20261220002");
        String mixed = other.substring(0, other.indexOf('.')) + token.substring(token.indexOf('.'));
        assertNull(service.resolveWoNo(mixed));

        // 非法输入
        assertNull(service.resolveWoNo(null));
        assertNull(service.resolveWoNo(""));
        assertNull(service.resolveWoNo("abc"));
        assertNull(service.resolveWoNo("a.b.c"));
        assertNull(service.resolveWoNo(token + "."));
    }

    @Test
    void differentSecretsProduceDifferentTokens() {
        TraceCodeServiceImpl other = new TraceCodeServiceImpl("another-secret");
        String t1 = service.createToken("WO20261220001");
        String t2 = other.createToken("WO20261220001");
        assertTrue(!t1.equals(t2));
        assertNull(other.resolveWoNo(t1));
    }

    @Test
    void invalidWorkOrderNoRejected() {
        assertThrows(BusinessException.class, () -> service.createToken(null));
        assertThrows(BusinessException.class, () -> service.createToken(""));
        assertThrows(BusinessException.class, () -> service.createToken("../../etc/passwd"));
        assertThrows(BusinessException.class, () -> service.createToken("WO 2026"));
    }

    @Test
    void qrPngHasValidHeader() {
        byte[] png = service.createQrPng("http://192.168.1.10:8080/trace/" + service.createToken("WO20261220001"), 240);
        assertTrue(png.length > 100);
        byte[] header = Arrays.copyOf(png, 8);
        assertArrayEquals(new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}, header);
    }
}
