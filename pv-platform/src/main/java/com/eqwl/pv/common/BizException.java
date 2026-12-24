package com.eqwl.pv.common;

/**
 * 业务异常（方案 5.2 common/BizException.java）。
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(R.CODE_ERROR, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}