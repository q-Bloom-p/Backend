package com.bloom.global.apiPayLoad.handler;

import com.bloom.global.apiPayLoad.ApiResponse;
import com.bloom.global.apiPayLoad.code.BaseCode;
import com.bloom.global.apiPayLoad.code.CommonErrorCode;
import com.bloom.global.apiPayLoad.exception.GeneralException;
import com.bloom.global.file.FileErrorCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GeneralException.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(GeneralException e) {
        BaseCode code = e.getErrorCode();
        if (code.getStatus().is5xxServerError()) {
            log.error("[{}] {}", code.getCode(), code.getMessage(), e);
        } else {
            log.warn("[{}] {}", code.getCode(), code.getMessage());
        }
        return toResponse(code, code.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> "[%s] %s".formatted(error.getField(), error.getDefaultMessage()))
                .collect(Collectors.joining(", "));
        return toResponse(CommonErrorCode.INVALID_INPUT, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        return toResponse(CommonErrorCode.INVALID_INPUT, message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return toResponse(CommonErrorCode.TYPE_MISMATCH, "'%s' 값의 타입이 올바르지 않습니다.".formatted(e.getName()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException e) {
        // 예외 메시지에 비밀번호 등 요청 본문의 값이 섞일 수 있어 원문은 기록하지 않음
        log.warn("요청 본문 파싱 실패");
        return toResponse(CommonErrorCode.BODY_NOT_READABLE);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoResourceFoundException e) {
        return toResponse(CommonErrorCode.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return toResponse(CommonErrorCode.METHOD_NOT_ALLOWED, e.getHeaders());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        return toResponse(CommonErrorCode.UNSUPPORTED_MEDIA_TYPE, e.getHeaders());
    }

    // 서비스에서 도메인 예외로 변환하지 않은 DB 제약조건 위반 (중복 값 등)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException e) {
        log.warn("DB 제약조건 위반", e);
        return toResponse(CommonErrorCode.DATA_CONFLICT);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return toResponse(FileErrorCode.FILE_TOO_LARGE);
    }

    // 로그인 처리 등 컨트롤러 안에서 발생하는 인증 실패
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException e) {
        return toResponse(CommonErrorCode.UNAUTHORIZED);
    }

    // @PreAuthorize 등 컨트롤러 호출 시점에 발생하는 권한 오류
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException e) {
        return toResponse(CommonErrorCode.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        // 필수 파라미터 누락 등 위에서 다루지 않은 Spring MVC의 4xx 예외는 500이 아닌 400으로 응답
        if (e instanceof ErrorResponse error && error.getStatusCode().is4xxClientError()) {
            log.warn("잘못된 요청: {}", e.getMessage());
            return toResponse(CommonErrorCode.INVALID_INPUT);
        }
        log.error("처리되지 않은 예외", e);
        return toResponse(CommonErrorCode.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ApiResponse<Void>> toResponse(BaseCode code) {
        return toResponse(code, code.getMessage());
    }

    private ResponseEntity<ApiResponse<Void>> toResponse(BaseCode code, HttpHeaders headers) {
        return ResponseEntity.status(code.getStatus()).headers(headers).body(ApiResponse.onFailure(code));
    }

    private ResponseEntity<ApiResponse<Void>> toResponse(BaseCode code, String message) {
        return ResponseEntity.status(code.getStatus()).body(ApiResponse.onFailure(code, message));
    }
}
