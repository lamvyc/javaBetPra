package com.admin.backend.common;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 加了 @RestControllerAdvice 后，所有 Controller 抛出的异常都会被这里捕获
 * 这样就不用在每个接口里写 try-catch 了
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 处理 @Valid 校验失败：取第一条错误信息返回给前端
    // MethodArgumentNotValidException 是 Spring 校验失败时抛出的标准异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldErrors().get(0);
        return Result.fail(400, fieldError.getDefaultMessage());
    }

    // 业务异常：比如"用户名已存在"、"商品不存在"等
    // 我们用 RuntimeException 传递业务错误信息
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)  // HTTP 状态码 400
    public Result<Void> handleRuntimeException(RuntimeException e) {
        return Result.fail(400, e.getMessage());
    }

    // 兜底：其他未预料的异常，返回 500
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        return Result.fail(500, "服务器内部错误：" + e.getMessage());
    }
}
