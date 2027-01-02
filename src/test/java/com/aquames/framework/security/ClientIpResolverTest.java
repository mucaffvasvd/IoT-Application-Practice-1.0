package com.aquames.framework.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * V3-03 客户端 IP 解析单元测试：默认不信任任何代理头，配置可信代理后从右向左取首个不可信地址。
 */
class ClientIpResolverTest {

    private MockHttpServletRequest request(String remoteAddr, String xff, String realIp) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(remoteAddr);
        if (xff != null) {
            request.addHeader("X-Forwarded-For", xff);
        }
        if (realIp != null) {
            request.addHeader("X-Real-IP", realIp);
        }
        return request;
    }

    @Test
    void defaultConfigIgnoresForwardedHeaders() {
        ClientIpResolver resolver = new ClientIpResolver("");
        assertEquals("10.0.0.9", resolver.resolve(request("10.0.0.9", "203.0.113.7", "203.0.113.8")));
        assertEquals("127.0.0.1", resolver.resolve(request("::1", "203.0.113.7", null)));
        assertEquals("127.0.0.1", resolver.resolve(request("0:0:0:0:0:0:0:1", null, null)));
    }

    @Test
    void untrustedRemoteIgnoresForwardedHeaders() {
        ClientIpResolver resolver = new ClientIpResolver("127.0.0.1, 10.0.0.0/8");
        assertEquals("192.168.1.50", resolver.resolve(request("192.168.1.50", "203.0.113.7", "203.0.113.8")));
    }

    @Test
    void trustedProxyExtractsRightmostUntrustedAddress() {
        ClientIpResolver resolver = new ClientIpResolver("127.0.0.1, 10.0.0.0/8");
        // 客户端伪造的最左端 198.51.100.1 不可信；从右往左：10.0.0.7 是可信代理，203.0.113.9 是代理追加的真实客户端
        assertEquals("203.0.113.9",
                resolver.resolve(request("127.0.0.1", "198.51.100.1, 203.0.113.9, 10.0.0.7", null)));
        assertEquals("203.0.113.9",
                resolver.resolve(request("10.1.2.3", "203.0.113.9", null)));
    }

    @Test
    void trustedProxyWithOnlyTrustedChainFallsBackToRemoteAddr() {
        ClientIpResolver resolver = new ClientIpResolver("127.0.0.1, 10.0.0.0/8");
        assertEquals("127.0.0.1", resolver.resolve(request("127.0.0.1", "10.0.0.1, 10.0.0.2", null)));
    }

    @Test
    void trustedProxyAcceptsXRealIpWithoutXff() {
        ClientIpResolver resolver = new ClientIpResolver("127.0.0.1");
        assertEquals("203.0.113.5", resolver.resolve(request("127.0.0.1", null, "203.0.113.5")));
        // 非法 X-Real-IP 回退到直连地址
        assertEquals("127.0.0.1", resolver.resolve(request("127.0.0.1", null, "not-an-ip")));
    }

    @Test
    void invalidEntriesInForwardedForAreSkipped() {
        ClientIpResolver resolver = new ClientIpResolver("127.0.0.1");
        assertEquals("203.0.113.9",
                resolver.resolve(request("127.0.0.1", "bad-value, 203.0.113.9", null)));
    }
}
