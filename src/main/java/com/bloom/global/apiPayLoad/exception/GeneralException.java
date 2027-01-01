package com.bloom.global.apiPayLoad.exception;

import com.bloom.global.apiPayLoad.code.BaseCode;
import lombok.Getter;

@Getter
public class GeneralException extends RuntimeException {

    private final BaseCode errorCode;

    public GeneralException(BaseCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public GeneralException(BaseCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }
}
