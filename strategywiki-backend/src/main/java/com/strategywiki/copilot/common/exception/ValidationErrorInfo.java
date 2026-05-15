package com.strategywiki.copilot.common.exception;

public record ValidationErrorInfo(
        String field,
        String message
) {
}
