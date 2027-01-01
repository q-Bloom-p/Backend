package com.bloom.global.file;

import com.bloom.global.apiPayLoad.exception.GeneralException;

public class FileException extends GeneralException {

    public FileException(FileErrorCode errorCode) {
        super(errorCode);
    }

    public FileException(FileErrorCode errorCode, Throwable cause) {
        super(errorCode, cause);
    }
}
