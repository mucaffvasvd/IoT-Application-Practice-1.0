package com.aquames.common;

/**
 * 业务异常，由 GlobalExceptionHandler 统一转换为 Result 与对应 HTTP 状态。
 * <p>
 * 未显式指定错误码时按语义归类：资源不存在 → 404，状态/唯一性等冲突 → 409，
 * 其余可预期的业务校验失败 → 400，不再笼统使用 500。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(String message) {
        this(classify(message), message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    private static int classify(String message) {
        if (message == null) {
            return Result.CODE_BAD_REQUEST;
        }
        if (message.contains("不存在")) {
            return Result.CODE_NOT_FOUND;
        }
        if (message.contains("已存在") || message.contains("不能重复") || message.contains("已有")
                || message.contains("重复") || message.contains("状态非法") || message.contains("状态不是")
                || message.contains("已停用") || message.contains("已报废") || message.contains("已关闭")
                || message.contains("已完工") || message.contains("已派工") || message.contains("维修中，不能")
                || message.contains("已被")) {
            return Result.CODE_CONFLICT;
        }
        return Result.CODE_BAD_REQUEST;
    }
}
