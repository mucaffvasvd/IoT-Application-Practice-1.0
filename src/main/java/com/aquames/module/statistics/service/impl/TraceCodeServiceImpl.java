package com.aquames.module.statistics.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.module.statistics.service.TraceCodeService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 溯源码实现：
 * token = base64url(工单号) + "." + base64url(HMAC-SHA256(工单号))，
 * 公开页仅凭 token 解析只读追溯信息，不暴露自增 ID，签名错误统一按无效追溯码处理。
 */
@Service
public class TraceCodeServiceImpl implements TraceCodeService {

    private static final Pattern WO_NO_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,40}$");
    private static final String HMAC_ALG = "HmacSHA256";

    private final byte[] secretBytes;
    private final Base64.Encoder urlEncoder = Base64.getUrlEncoder().withoutPadding();
    private final Base64.Decoder urlDecoder = Base64.getUrlDecoder();

    public TraceCodeServiceImpl(
            @Value("${aquames.trace.secret:aquames-trace-dev-secret-please-change-in-prod-2027}") String secret) {
        String s = secret == null || secret.trim().isEmpty()
                ? "aquames-trace-dev-secret-please-change-in-prod-2027" : secret.trim();
        this.secretBytes = s.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String createToken(String woNo) {
        if (woNo == null || !WO_NO_PATTERN.matcher(woNo.trim()).matches()) {
            throw new BusinessException("工单号格式不正确，无法生成溯源码");
        }
        String no = woNo.trim();
        return urlEncoder.encodeToString(no.getBytes(StandardCharsets.UTF_8)) + "." + urlEncoder.encodeToString(sign(no));
    }

    @Override
    public String resolveWoNo(String token) {
        if (token == null) {
            return null;
        }
        String t = token.trim();
        if (t.isEmpty() || t.length() > 256) {
            return null;
        }
        int dot = t.lastIndexOf('.');
        if (dot <= 0 || dot != t.indexOf('.') || dot == t.length() - 1) {
            return null;
        }
        try {
            byte[] payload = urlDecoder.decode(t.substring(0, dot));
            byte[] sig = urlDecoder.decode(t.substring(dot + 1));
            if (payload.length == 0 || payload.length > 80) {
                return null;
            }
            String woNo = new String(payload, StandardCharsets.UTF_8);
            if (!WO_NO_PATTERN.matcher(woNo).matches()) {
                return null;
            }
            byte[] expected = sign(woNo);
            if (sig.length != expected.length || !MessageDigest.isEqual(sig, expected)) {
                return null;
            }
            return woNo;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public String buildPublicUrl(HttpServletRequest request, String token) {
        return ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString() + "/trace/" + token;
    }

    @Override
    public byte[] createQrPng(String content, int size) {
        int px = Math.max(Math.min(size, 1200), 160);
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, px, px, hints);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("生成溯源二维码失败，请稍后重试");
        }
    }

    private byte[] sign(String woNo) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
            byte[] full = mac.doFinal(woNo.getBytes(StandardCharsets.UTF_8));
            // 截取 128 位签名，足以防止枚举且保持 token 简短
            byte[] part = new byte[16];
            System.arraycopy(full, 0, part, 0, part.length);
            return part;
        } catch (Exception e) {
            throw new IllegalStateException("无法计算溯源码签名", e);
        }
    }
}
