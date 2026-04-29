package com.jade.dto;

import lombok.ToString;

/**
 * description
 *
 * @author shandianlala@gmail.com
 * @version 1.0
 * @date 2025-09-07 16:51
 */
@ToString
public class ResultDO<T> {
    private boolean success;
    private String errorMsg;
    private T data;

    public ResultDO() {
    }

    public ResultDO(boolean success, String errorMsg, T data) {
        this.success = success;
        this.errorMsg = errorMsg;
        this.data = data;
    }

    public static <T> ResultDO<T> success(T data) {
        return new ResultDO<>(true, null, data);
    }

    public static <T> ResultDO<T> failure(String errorMsg) {
        return new ResultDO<>(false, errorMsg, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}

