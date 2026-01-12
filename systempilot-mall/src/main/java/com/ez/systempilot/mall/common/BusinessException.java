package com.ez.systempilot.mall.common;

/**
 * 业务异常，承载错误码，便于上层定位与诊断。
 */
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
