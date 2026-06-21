package com.campus.im.protocol;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * <p>
 * 用于 REST 接口的统一返回格式，包含状态码、消息和数据。
 * </p>
 * <p>
 * 负责人：岳涛
 * </p>
 *
 * @param <T> 数据类型
 * @author 岳涛
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码：200成功，其他失败
     */
    private int code;

    /**
     * 提示消息
     */
    private String msg;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 成功响应（无数据）
     *
     * @return 成功结果
     */
    public static <T> Result<T> success() {
        return Result.<T>builder().code(200).msg("success").build();
    }

    /**
     * 成功响应（带数据）
     *
     * @param data 数据
     * @return 成功结果
     */
    public static <T> Result<T> success(T data) {
        return Result.<T>builder().code(200).msg("success").data(data).build();
    }

    /**
     * 成功响应（带消息和数据）
     *
     * @param msg  消息
     * @param data 数据
     * @return 成功结果
     */
    public static <T> Result<T> success(String msg, T data) {
        return Result.<T>builder().code(200).msg(msg).data(data).build();
    }

    /**
     * 失败响应
     *
     * @param msg 错误消息
     * @return 失败结果
     */
    public static <T> Result<T> error(String msg) {
        return Result.<T>builder().code(500).msg(msg).build();
    }

    /**
     * 失败响应（带状态码）
     *
     * @param code 状态码
     * @param msg  错误消息
     * @return 失败结果
     */
    public static <T> Result<T> error(int code, String msg) {
        return Result.<T>builder().code(code).msg(msg).build();
    }

    /**
     * 判断是否成功
     *
     * @return true 表示成功
     */
    public boolean isSuccess() {
        return code == 200;
    }
}
