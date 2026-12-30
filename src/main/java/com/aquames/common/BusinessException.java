package com.aquames.common;

/**
 * 业务异常，由 GlobalExceptionHandler 统一转换为 Result。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(String message) {
        this(Result.CODE_FAIL, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}