package com.prodev.interior.exception;

import com.prodev.interior.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

/**
 * 잘못된 요청 파라미터, 지원하지 않는 HTTP 메서드, 파싱 불가능한 JSON 본문 등 표준 Spring MVC
 * 예외는 상위 클래스(ResponseEntityExceptionHandler)가 이미 올바른 상태 코드로 처리해 준다.
 * 여기서는 이 프로젝트의 서비스 계층이 던지는 예외와, 그 외 예기치 못한 오류만 별도로 처리한다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // 잘못된 요청 / 존재하지 않는 리소스 (예: "견적서를 찾을 수 없습니다")
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(e.getMessage()));
    }

    // 현재 상태에서는 허용되지 않는 요청 (예: "완료 상태의 현장은 삭제할 수 없습니다")
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
    }

    // 그 외 예상하지 못한 오류: 상세 내용은 서버 로그에만 남기고, 클라이언트에는 안전한 메시지만 반환
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("처리되지 않은 서버 오류가 발생했습니다.", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("서버 내부 오류가 발생했습니다. 잠시 후 다시 시도해주세요."));
    }

    // @Valid 요청 바디 검증 실패 시, 상위 클래스의 기본 응답 대신 어떤 필드가 왜 잘못됐는지 알려준다
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(message));
    }
}
