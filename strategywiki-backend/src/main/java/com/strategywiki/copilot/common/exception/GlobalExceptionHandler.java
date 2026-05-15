package com.strategywiki.copilot.common.exception;

import com.strategywiki.copilot.common.response.ApiResponse;
import com.strategywiki.copilot.common.response.ErrorCode;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException ex) {
        return ApiResponse.fail(ex.getErrorCode(), ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<List<ValidationErrorInfo>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        return validationFailed(ex.getBindingResult().getFieldErrors());
    }

    @ExceptionHandler(BindException.class)
    public ApiResponse<List<ValidationErrorInfo>> handleBindException(BindException ex) {
        return validationFailed(ex.getBindingResult().getFieldErrors());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse<List<ValidationErrorInfo>> handleConstraintViolation(ConstraintViolationException ex) {
        List<ValidationErrorInfo> errors = ex.getConstraintViolations().stream()
                .map(violation -> new ValidationErrorInfo(
                        violation.getPropertyPath().toString(),
                        violation.getMessage()
                ))
                .toList();
        return ApiResponse.fail(ErrorCode.VALIDATION_FAILED, ErrorCode.VALIDATION_FAILED.getMessage(), errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            IllegalArgumentException.class
    })
    public ApiResponse<Void> handleBadRequest(Exception ex) {
        return ApiResponse.fail(ErrorCode.BAD_REQUEST, ex.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception ex) {
        log.error("Unhandled request exception", ex);
        return ApiResponse.fail(ErrorCode.INTERNAL_ERROR);
    }

    private ApiResponse<List<ValidationErrorInfo>> validationFailed(List<FieldError> fieldErrors) {
        List<ValidationErrorInfo> errors = fieldErrors.stream()
                .map(error -> new ValidationErrorInfo(error.getField(), error.getDefaultMessage()))
                .toList();
        return ApiResponse.fail(ErrorCode.VALIDATION_FAILED, ErrorCode.VALIDATION_FAILED.getMessage(), errors);
    }
}
