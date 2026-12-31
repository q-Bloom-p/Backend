package com.bloom.global.apiPayLoad;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.bloom.global.apiPayLoad.code.BaseCode;
import com.bloom.global.apiPayLoad.code.CommonSuccessCode;

@JsonPropertyOrder({"isSuccess", "code", "message", "data"})
public record ApiResponse<T>(
        @JsonProperty("isSuccess") boolean isSuccess,
        String code,
        String message,
        T data
) {

    public static <T> ApiResponse<T> onSuccess(T data) {
        return onSuccess(CommonSuccessCode.OK, data);
    }

    public static <T> ApiResponse<T> onSuccess(BaseCode code, T data) {
        return new ApiResponse<>(true, code.getCode(), code.getMessage(), data);
    }

    public static <T> ApiResponse<T> onFailure(BaseCode code) {
        return onFailure(code, code.getMessage());
    }

    public static <T> ApiResponse<T> onFailure(BaseCode code, String message) {
        return new ApiResponse<>(false, code.getCode(), message, null);
    }
}
