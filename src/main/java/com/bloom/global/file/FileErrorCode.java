package com.bloom.global.file;

import com.bloom.global.apiPayLoad.code.BaseCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum FileErrorCode implements BaseCode {

    EMPTY_FILE(HttpStatus.BAD_REQUEST, "FILE_400_01", "파일이 비어 있습니다."),
    UNSUPPORTED_EXTENSION(HttpStatus.BAD_REQUEST, "FILE_400_02", "지원하지 않는 파일 형식입니다."),
    FILE_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "FILE_413_01", "파일 크기가 허용 용량을 초과했습니다."),
    STORAGE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "FILE_500_01", "파일 처리에 실패했습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
