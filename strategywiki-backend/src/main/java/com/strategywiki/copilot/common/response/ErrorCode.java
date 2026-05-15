package com.strategywiki.copilot.common.response;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SUCCESS(0, "ok"),
    BAD_REQUEST(400, "请求参数错误"),
    VALIDATION_FAILED(422, "参数校验失败"),
    NOT_FOUND(404, "资源不存在"),
    BUSINESS_ERROR(1000, "业务处理失败"),
    INTERNAL_ERROR(500, "系统内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
