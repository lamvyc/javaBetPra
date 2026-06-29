package com.admin.backend.common;

/**
 * 统一响应格式
 * 所有接口都返回这个格式：{ code, data, message }
 * code: 200=成功, 其他=失败（见下面的静态方法）
 */
public class Result<T> {

    private int code;
    private T data;
    private String message;

    // 私有构造，强制用下面的静态方法创建
    private Result(int code, T data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }

    // 成功，带数据
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, data, "success");
    }

    // 成功，无数据（比如删除、更新）
    public static <T> Result<T> ok(String message) {
        return new Result<>(200, null, message);
    }

    // 失败
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, null, message);
    }

    public int getCode() { return code; }
    public T getData() { return data; }
    public String getMessage() { return message; }
}
