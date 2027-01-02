package com.aquames.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * V3-05 密码强度策略单元测试。
 */
class PasswordPolicyTest {

    @Test
    void acceptsStrongPasswords() {
        assertDoesNotThrow(() -> PasswordPolicy.validate("StrongPass123", "admin", "密码"));
        assertDoesNotThrow(() -> PasswordPolicy.validate("GoodPass246", "planner", "新密码"));
        assertDoesNotThrow(() -> PasswordPolicy.validate("Xy987654321", "qc_user", "密码"));
    }

    @Test
    void rejectsLengthOutOfRange() {
        BusinessException e1 = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("123456", "admin", "密码"));
        assertTrue(e1.getMessage().contains("8-32"));
        BusinessException e2 = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate(null, "admin", "密码"));
        assertTrue(e2.getMessage().contains("8-32"));
        BusinessException e3 = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("A123456789012345678901234567890123", "admin", "密码"));
        assertTrue(e3.getMessage().contains("8-32"));
    }

    @Test
    void rejectsPasswordsWithoutLetterAndDigit() {
        BusinessException digits = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("12345678", "admin", "密码"));
        assertTrue(digits.getMessage().contains("同时包含字母和数字"));
        BusinessException letters = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("abcdefgh", "admin", "密码"));
        assertTrue(letters.getMessage().contains("同时包含字母和数字"));
    }

    @Test
    void rejectsCommonWeakPasswords() {
        BusinessException e1 = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("password1", "admin", "密码"));
        assertTrue(e1.getMessage().contains("过于简单"));
        BusinessException e2 = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("Admin1234", "admin", "密码"));
        assertTrue(e2.getMessage().contains("过于简单"));
    }

    @Test
    void rejectsPasswordContainingUsernameAndWhitespace() {
        BusinessException e1 = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("myplanner123", "planner", "密码"));
        assertTrue(e1.getMessage().contains("不能包含登录账号"));
        BusinessException e2 = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("Abcd 1234", "admin", "密码"));
        assertTrue(e2.getMessage().contains("空白字符"));
    }

    @Test
    void businessExceptionCodeIs400ByDefault() {
        BusinessException e = assertThrows(BusinessException.class,
                () -> PasswordPolicy.validate("12345678", "admin", "密码"));
        assertEquals(Result.CODE_BAD_REQUEST, e.getCode());
    }
}
