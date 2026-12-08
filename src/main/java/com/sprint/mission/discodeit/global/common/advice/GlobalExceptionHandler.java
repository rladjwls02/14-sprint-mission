package com.sprint.mission.discodeit.global.common.advice;

import com.sprint.mission.discodeit.global.common.ErrorCode;
import com.sprint.mission.discodeit.global.common.CommonErrorCode;
import com.sprint.mission.discodeit.global.common.ErrorResponse;
import com.sprint.mission.discodeit.global.common.exception.DiscodeitException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<String> handleException(IllegalArgumentException e) {
    log.warn("잘못된 요청입니다.", e);
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(e.getMessage());
  }

  @ExceptionHandler(NoSuchElementException.class)
  public ResponseEntity<String> handleException(NoSuchElementException e) {
    log.warn("요청한 값을 찾을 수 없습니다.", e);
    return ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body(e.getMessage());
  }

  @ExceptionHandler(DiscodeitException.class)
  public ResponseEntity<ErrorResponse> handleDiscodeitException(DiscodeitException e) {
    ErrorCode errorCode = e.getErrorCode();
    log.atLevel(errorCode.getLevel())
        .setCause(e)
        .log("요청 처리 실패 - code: {}, details: {}", errorCode, e.getDetails());

    ErrorResponse errorResponse = new ErrorResponse(
        e.getTimestamp(),
        errorCode.toString(),
        errorCode.getMessage(),
        e.getDetails(),
        e.getClass().getSimpleName(),
        errorCode.getStatus()
    );
    return ResponseEntity
        .status(e.getErrorCode().getStatus())
        .body(errorResponse);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
    ErrorCode errorCode = CommonErrorCode.INCORRECT_REQUEST;
    Map<String, Object> details = new LinkedHashMap<>();
    e.getBindingResult().getFieldErrors()
        .forEach(fieldError -> details.put(fieldError.getField(), fieldError.getDefaultMessage()));
    log.atLevel(errorCode.getLevel())
        .log("유효성 검사 실패 - code: {}, errorCount: {}",
            errorCode, e.getBindingResult().getErrorCount());
    ErrorResponse errorResponse = new ErrorResponse(
        Instant.now(),
        errorCode.toString(),
        errorCode.getMessage(),
        details,
        e.getClass().getSimpleName(),
        errorCode.getStatus()
    );
    return ResponseEntity
        .status(errorCode.getStatus())
        .body(errorResponse);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
      HttpMessageNotReadableException e
  ) {
    ErrorCode errorCode = CommonErrorCode.INCORRECT_REQUEST;
    log.atLevel(errorCode.getLevel())
        .log("요청 본문 파싱 실패 - code: {}, message: {}", errorCode, e.getMessage());
    ErrorResponse errorResponse = new ErrorResponse(
        Instant.now(),
        errorCode.toString(),
        errorCode.getMessage(),
        Map.of(),
        e.getClass().getSimpleName(),
        errorCode.getStatus()
    );
    return ResponseEntity
        .status(errorCode.getStatus())
        .body(errorResponse);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e) {
    log.warn("권한 부족으로 접근 거부 (403) - {}: {}", e.getClass().getSimpleName(), e.getMessage());
    ErrorResponse errorResponse = new ErrorResponse(
        Instant.now(),
        "ACCESS_DENIED",
        e.getMessage(),
        Map.of(),
        e.getClass().getSimpleName(),
        HttpStatus.FORBIDDEN.value()
    );
    return ResponseEntity
        .status(HttpStatus.FORBIDDEN)
        .body(errorResponse);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<String> handleException(Exception e) {
    log.error("예상하지 못한 내부 오류", e);
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body("예상하지 못한 서버 오류가 발생했습니다.");
  }
}
