package com.aquames.module.statistics.service;

import javax.servlet.http.HttpServletRequest;

/**
 * 成品溯源码服务：HMAC 签名 token（防猜测/防枚举）+ 纯 Java 二维码生成。
 */
public interface TraceCodeService {

    /** 根据工单号生成确定性的签名溯源码（不暴露数据库主键，无密钥无法伪造）。 */
    String createToken(String woNo);

    /** 校验签名并解析工单号；token 非法或签名不匹配时返回 null。 */
    String resolveWoNo(String token);

    /** 根据当前请求上下文生成完整公开溯源 URL（局域网访问时自动使用当前 Host）。 */
    String buildPublicUrl(HttpServletRequest request, String token);

    /** 生成 QR 二维码 PNG 字节数组。 */
    byte[] createQrPng(String content, int size);
}
