package com.aquames.module.collection.adapter;

import com.aquames.common.Constants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Locale;

/**
 * 采集记录解析器（设计规格 CollectionService::parseCard/parseWeight/parseCount 的协议无关实现）。
 * <p>
 * 解析规则与初始化种子数据保持一致：
 * <ul>
 *     <li>卡号：原始值为 16 位寄存器整数（0x03E9 / 十进制 1001）→ 解析为十进制卡号 "1001"，无单位；</li>
 *     <li>重量：原始值为 16 位寄存器整数，单位克（0x092E=2350）→ 除以 1000，保留 3 位小数 "2.350"，单位 kg；</li>
 *     <li>盘数：原始值为 16 位寄存器整数（0x000C=12）→ 十进制整数 "12"，单位 盘。</li>
 * </ul>
 * 原始值支持十六进制串（0x 前缀或纯十六进制？统一要求 0x 前缀）与十进制串。
 */
@Component
public class RecordParser {

    private static final BigDecimal MAX_MANUAL_WEIGHT = new BigDecimal("999.999");
    private static final BigDecimal MIN_WEIGHT = BigDecimal.ZERO;
    private static final BigInteger MAX_REGISTER = BigInteger.valueOf(65535L);
    private static final BigInteger MAX_CARD = new BigInteger("9999999999");
    private static final long MAX_COUNT = 999999999L;

    public ParsedResult parseRaw(int collectType, String rawValue) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return ParsedResult.fail("原始值不能为空");
        }
        String text = rawValue.trim();
        BigInteger value;
        try {
            if (text.startsWith("0x") || text.startsWith("0X")) {
                String hex = text.substring(2);
                if (hex.isEmpty() || !hex.matches("[0-9a-fA-F]+")) {
                    return ParsedResult.fail("原始值十六进制格式不正确，应形如 0x03E9");
                }
                value = new BigInteger(hex, 16);
            } else if (text.matches("\\d+")) {
                value = new BigInteger(text);
            } else {
                return ParsedResult.fail("原始值应为十六进制（0x 开头，如 0x03E9）或十进制数字");
            }
        } catch (NumberFormatException e) {
            return ParsedResult.fail("原始值格式不正确");
        }

        switch (collectType) {
            case Constants.COLLECT_TYPE_CARD:
                if (value.compareTo(BigInteger.ZERO) <= 0) {
                    return ParsedResult.fail("卡号原始值必须大于 0");
                }
                if (value.compareTo(MAX_CARD) > 0) {
                    return ParsedResult.fail("卡号原始值不能超过 10 位十进制数");
                }
                return ParsedResult.ok(value.toString(), null);
            case Constants.COLLECT_TYPE_WEIGHT:
                if (value.compareTo(MAX_REGISTER) > 0) {
                    return ParsedResult.fail("重量原始值超出 16 位寄存器范围（0~65535 克）");
                }
                return ParsedResult.ok(BigDecimal.valueOf(value.longValue(), 3).toPlainString(), "kg");
            case Constants.COLLECT_TYPE_COUNT:
                if (value.compareTo(MAX_REGISTER) > 0) {
                    return ParsedResult.fail("盘数原始值超出 16 位寄存器范围（0~65535）");
                }
                return ParsedResult.ok(value.toString(), "盘");
            default:
                return ParsedResult.fail("采集类型只能为卡号(1)、重量(2)或盘数(3)");
        }
    }

    /**
     * 规范化手工只填解析值或 CSV 解析值列时使用。
     */
    public ParsedResult normalizeParsed(int collectType, String parsedValue) {
        if (parsedValue == null || parsedValue.trim().isEmpty()) {
            return ParsedResult.fail("解析值不能为空");
        }
        String text = parsedValue.trim();
        switch (collectType) {
            case Constants.COLLECT_TYPE_CARD:
                if (!text.matches("\\d{1,10}")) {
                    return ParsedResult.fail("卡号解析值应为 1~10 位数字");
                }
                BigInteger card = new BigInteger(text);
                if (card.compareTo(BigInteger.ZERO) <= 0) {
                    return ParsedResult.fail("卡号解析值必须大于 0");
                }
                return ParsedResult.ok(card.toString(), null);
            case Constants.COLLECT_TYPE_WEIGHT:
                BigDecimal weight;
                try {
                    weight = new BigDecimal(text);
                } catch (NumberFormatException e) {
                    return ParsedResult.fail("重量解析值应为数字，如 2.350");
                }
                if (weight.compareTo(MIN_WEIGHT) < 0) {
                    return ParsedResult.fail("重量解析值不能为负数");
                }
                if (weight.compareTo(MAX_MANUAL_WEIGHT) > 0) {
                    return ParsedResult.fail("重量解析值不能超过 999.999 kg");
                }
                BigDecimal stripped = weight.stripTrailingZeros();
                if (stripped.scale() > 3) {
                    return ParsedResult.fail("重量解析值最多保留 3 位小数");
                }
                return ParsedResult.ok(weight.setScale(3).toPlainString(), "kg");
            case Constants.COLLECT_TYPE_COUNT:
                if (!text.matches("\\d{1,9}")) {
                    return ParsedResult.fail("盘数解析值应为 0~999999999 的整数");
                }
                long count = Long.parseLong(text);
                if (count > MAX_COUNT) {
                    return ParsedResult.fail("盘数解析值不能超过 999999999");
                }
                return ParsedResult.ok(Long.toString(count), "盘");
            default:
                return ParsedResult.fail("采集类型只能为卡号(1)、重量(2)或盘数(3)");
        }
    }

    /** CSV 回放采集类型列兼容数字、英文与中文。 */
    public Integer parseTypeText(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim().toLowerCase(Locale.ROOT);
        if (t.isEmpty()) {
            return null;
        }
        if ("1".equals(t) || "card".equals(t) || "卡号".equals(t) || "刷卡".equals(t)) {
            return Constants.COLLECT_TYPE_CARD;
        }
        if ("2".equals(t) || "weight".equals(t) || "重量".equals(t) || "称重".equals(t)) {
            return Constants.COLLECT_TYPE_WEIGHT;
        }
        if ("3".equals(t) || "count".equals(t) || "盘数".equals(t) || "计数".equals(t)) {
            return Constants.COLLECT_TYPE_COUNT;
        }
        return null;
    }

    /** 配置 type（card/weight/count）→ col_record.collect_type。 */
    public Integer slaveTypeToCollectType(String type) {
        if (type == null) {
            return null;
        }
        String t = type.trim().toLowerCase(Locale.ROOT);
        if ("card".equals(t)) {
            return Constants.COLLECT_TYPE_CARD;
        }
        if ("weight".equals(t)) {
            return Constants.COLLECT_TYPE_WEIGHT;
        }
        if ("count".equals(t)) {
            return Constants.COLLECT_TYPE_COUNT;
        }
        return null;
    }

    public String typeLabel(Integer collectType) {
        if (collectType == null) {
            return "未知";
        }
        switch (collectType) {
            case Constants.COLLECT_TYPE_CARD:
                return "卡号";
            case Constants.COLLECT_TYPE_WEIGHT:
                return "重量";
            case Constants.COLLECT_TYPE_COUNT:
                return "盘数";
            default:
                return "未知";
        }
    }

    public static class ParsedResult {
        private final boolean success;
        private final String parsedValue;
        private final String parsedUnit;
        private final String error;

        private ParsedResult(boolean success, String parsedValue, String parsedUnit, String error) {
            this.success = success;
            this.parsedValue = parsedValue;
            this.parsedUnit = parsedUnit;
            this.error = error;
        }

        public static ParsedResult ok(String parsedValue, String parsedUnit) {
            return new ParsedResult(true, parsedValue, parsedUnit, null);
        }

        public static ParsedResult fail(String error) {
            return new ParsedResult(false, null, null, error);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getParsedValue() {
            return parsedValue;
        }

        public String getParsedUnit() {
            return parsedUnit;
        }

        public String getError() {
            return error;
        }
    }
}
