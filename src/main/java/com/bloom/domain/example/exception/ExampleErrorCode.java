package com.bloom.domain.example.exception;

import com.bloom.global.apiPayLoad.code.BaseCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ExampleErrorCode implements BaseCode {

    EXAMPLE_NOT_FOUND(HttpStatus.NOT_FOUND, "EXAMPLE_404_01", "예제를 찾을 수 없습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
