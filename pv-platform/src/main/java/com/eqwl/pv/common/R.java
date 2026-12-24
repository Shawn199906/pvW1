package com.eqwl.pv.common;

import org.slf4j.MDC;

import java.util.UUID;

/**
 * 统一响应体：{code,msg,data,traceId}。
 * <p>依据：《光伏模块开发实施方案 V1.0》5.2（common/R.java）与 5.4.1 接口返回示例：
 * 成功时 code=0、msg="ok"。</p>
 * <p>说明：文档未定义错误码取值，本实现约定 400 参数错误 / 401 未认证 / 403 无权限 /
 * 404 接口不存在 / 500 系统异常，属实现约定。</p>
 */
public class R<T> {

    public static final int CODE_OK = 0;
    public static final int CODE_BAD_REQUEST = 400;
    public static final int CODE_UNAUTHORIZED = 401;
    public static final int CODE_FORBIDDEN = 403;
    public static final int CODE_NOT_FOUND = 404;
    public static final int CODE_ERROR = 500;

    public static final String TRACE_ID_MDC_KEY = "traceId";

    private int code;
    private String msg;
    private T data;
    private String traceId;

    public R() {
    }

    public R(int code, String msg, T data, String traceId) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.traceId = traceId;
    }

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        return new R<>(CODE_OK, "ok", data, currentTraceId());
    }

    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null, currentTraceId());
    }

    private static String currentTraceId() {
        String traceId = MDC.get(TRACE_ID_MDC_KEY);
        return traceId != null ? traceId : UUID.randomUUID().toString();
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }
}