package com.bloom.global.apiPayLoad.code;

import org.springframework.http.HttpStatus;

/**
 * 응답 코드 공통 인터페이스. 도메인별 enum이 구현합니다.
 * 에러 코드 형식: {DOMAIN}_{HTTP_STATUS}_{SEQ} (예: AUTH_400_07)
 */
public interface BaseCode {

    HttpStatus getStatus();

    String getCode();

    String getMessage();
}
