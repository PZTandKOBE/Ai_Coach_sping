package org.coach.ai_coach_spring.common.api;

import lombok.Data;
import java.io.Serializable;

/**
 * 全局统一返回结果体
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码：200 成功，其他失败
     */
    private Integer code;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 返回的具体数据
     */
    private T data;

    protected Result() {
    }

    protected Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功返回 (无数据)
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 成功返回 (带数据)
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功返回 (自定义提示与数据)
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 失败返回 (默认错误)
     */
    public static <T> Result<T> error() {
        return new Result<>(500, "系统繁忙，请稍后再试", null);
    }

    /**
     * 失败返回 (自定义错误信息)
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败返回 (自定义状态码与错误信息)
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}