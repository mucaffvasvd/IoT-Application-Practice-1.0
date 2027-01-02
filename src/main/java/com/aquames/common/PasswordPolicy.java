package com.aquames.common;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 密码强度策略（V3-05）：长度 8-32 位，必须同时包含字母和数字，禁止常见弱口令、空白字符与登录账号。
 * 仅用于新增密码（注册、管理员新增/重置、个人修改），不改变已有种子账号的登录校验。
 */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 32;

    private static final Set<String> COMMON_WEAK_PASSWORDS = new HashSet<>(Arrays.asList(
            "123456", "1234567", "12345678", "123456789", "1234567890",
            "11111111", "00000000", "88888888", "66666666", "87654321",
            "11223344", "12341234", "12344321", "abc12345", "abc123456",
            "a1234567", "a12345678", "aa123456", "abcd1234", "qwerty12", "qwerty123",
            "1q2w3e4r", "1qaz2wsx", "password", "password1", "password123",
            "pass1234", "admin123", "admin1234", "admin8888", "root1234",
            "test1234", "welcome1", "iloveyou", "letmein1", "aquames123"
    ));

    private PasswordPolicy() {
    }

    /**
     * 校验新密码是否满足强度要求，不满足时抛出 400 业务异常。
     *
     * @param password 明文新密码
     * @param username 登录账号（禁止密码包含账号，防止账号即密码）
     * @param label    提示名称，如“密码”“新密码”
     */
    public static void validate(String password, String username, String label) {
        String name = label == null || label.trim().isEmpty() ? "密码" : label.trim();
        String pwd = password == null ? "" : password;
        if (pwd.length() < MIN_LENGTH || pwd.length() > MAX_LENGTH) {
            throw new BusinessException(name + "长度须为 " + MIN_LENGTH + "-" + MAX_LENGTH + " 位");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < pwd.length(); i++) {
            char ch = pwd.charAt(i);
            if (Character.isWhitespace(ch)) {
                throw new BusinessException(name + "不能包含空格或空白字符");
            }
            if (Character.isLetter(ch)) {
                hasLetter = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            throw new BusinessException(name + "必须同时包含字母和数字");
        }
        String lower = pwd.toLowerCase(Locale.ROOT);
        if (COMMON_WEAK_PASSWORDS.contains(lower)) {
            throw new BusinessException(name + "过于简单，请勿使用常见弱口令");
        }
        if (username != null && !username.trim().isEmpty()) {
            String user = username.trim().toLowerCase(Locale.ROOT);
            if (lower.equals(user) || (user.length() >= 3 && lower.contains(user))) {
                throw new BusinessException(name + "不能包含登录账号");
            }
        }
    }
}
