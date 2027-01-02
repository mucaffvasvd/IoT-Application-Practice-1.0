package com.aquames.framework.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 客户端 IP 解析器（V3-03）：
 * 仅当直连对端属于 aquames.security.trusted-proxies 配置的可信反向代理时，才采信 X-Forwarded-For / X-Real-IP；
 * 默认不信任任何代理头，直接使用 request.getRemoteAddr()，防止客户端伪造 XFF 绕过 IP 限流或污染审计 IP。
 * 配置可信代理后，按 X-Forwarded-For 从右向左跳过可信代理，取第一个不可信地址作为真实客户端 IP。
 */
@Component
public class ClientIpResolver {

    private final List<Cidr> trustedProxies;

    public ClientIpResolver(@Value("${aquames.security.trusted-proxies:}") String trustedProxiesConfig) {
        List<Cidr> list = new ArrayList<>();
        if (trustedProxiesConfig != null) {
            for (String raw : trustedProxiesConfig.split(",")) {
                String entry = raw.trim();
                if (entry.isEmpty()) {
                    continue;
                }
                Cidr cidr = Cidr.parse(entry);
                if (cidr != null) {
                    list.add(cidr);
                }
            }
        }
        this.trustedProxies = Collections.unmodifiableList(list);
    }

    public String resolve(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String remote = normalize(request.getRemoteAddr());
        if (!isTrusted(remote)) {
            return clip(remote);
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            String[] parts = forwarded.split(",");
            for (int i = parts.length - 1; i >= 0; i--) {
                String candidate = normalize(parts[i]);
                if (!isValidIp(candidate)) {
                    continue;
                }
                if (!isTrusted(candidate)) {
                    return clip(candidate);
                }
            }
            // 全部跳均为可信代理时不采用最左端（可能被客户端伪造）地址，回退到直连对端
            return clip(remote);
        }
        String realIp = normalize(request.getHeader("X-Real-IP"));
        if (isValidIp(realIp)) {
            return clip(realIp);
        }
        return clip(remote);
    }

    private boolean isTrusted(String ip) {
        if (!isValidIp(ip) || trustedProxies.isEmpty()) {
            return false;
        }
        InetAddress address = toInetAddress(ip);
        if (address == null) {
            return false;
        }
        for (Cidr cidr : trustedProxies) {
            if (cidr.contains(address)) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        String ip = value.trim();
        if (ip.startsWith("[") && ip.endsWith("]") && ip.length() > 2) {
            ip = ip.substring(1, ip.length() - 1);
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            return "127.0.0.1";
        }
        return ip;
    }

    private static boolean isValidIp(String ip) {
        if (ip == null || ip.isEmpty() || ip.length() > 45) {
            return false;
        }
        if (ip.indexOf(':') >= 0) {
            if (!ip.matches("^[0-9a-fA-F:]+$") || ip.indexOf(":::") >= 0) {
                return false;
            }
            return toInetAddress(ip) != null;
        }
        if (!ip.matches("^\\d{1,3}(\\.\\d{1,3}){3}$")) {
            return false;
        }
        String[] parts = ip.split("\\.");
        for (String part : parts) {
            try {
                int n = Integer.parseInt(part);
                if (n < 0 || n > 255) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    private static InetAddress toInetAddress(String ip) {
        try {
            // 已经过字符白名单校验，不会触发 DNS 解析
            return InetAddress.getByName(ip);
        } catch (Exception e) {
            return null;
        }
    }

    private static String clip(String ip) {
        if (ip == null || ip.isEmpty()) {
            return "unknown";
        }
        return ip.length() > 64 ? ip.substring(0, 64) : ip;
    }

    private static final class Cidr {
        private final byte[] network;
        private final int prefix;

        private Cidr(byte[] network, int prefix) {
            this.network = network;
            this.prefix = prefix;
        }

        static Cidr parse(String entry) {
            String ipPart = entry;
            Integer prefix = null;
            int slash = entry.indexOf('/');
            if (slash >= 0) {
                ipPart = entry.substring(0, slash);
                try {
                    prefix = Integer.parseInt(entry.substring(slash + 1));
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            String ip = normalize(ipPart);
            if (!isValidIp(ip)) {
                return null;
            }
            InetAddress addr = toInetAddress(ip);
            if (addr == null) {
                return null;
            }
            byte[] bytes = addr.getAddress();
            int maxBits = bytes.length * 8;
            if (prefix == null) {
                prefix = maxBits;
            }
            if (prefix < 0 || prefix > maxBits) {
                return null;
            }
            return new Cidr(bytes, prefix);
        }

        boolean contains(InetAddress address) {
            byte[] candidate = address.getAddress();
            if (candidate.length != network.length) {
                return false;
            }
            int fullBytes = prefix / 8;
            int remainingBits = prefix % 8;
            for (int i = 0; i < fullBytes; i++) {
                if (candidate[i] != network[i]) {
                    return false;
                }
            }
            if (remainingBits > 0) {
                int mask = 0xFF << (8 - remainingBits);
                if ((candidate[fullBytes] & mask) != (network[fullBytes] & mask)) {
                    return false;
                }
            }
            return true;
        }
    }
}
