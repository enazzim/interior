package com.prodev.interior.exception;

import com.prodev.interior.dto.ErrorResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("IllegalArgumentException은 400과 원본 메시지를 그대로 반환한다")
    void illegalArgument_mapsTo400() {
        ResponseEntity<ErrorResponse> response = handler.handleIllegalArgument(
                new IllegalArgumentException("견적서를 찾을 수 없습니다: 999"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("견적서를 찾을 수 없습니다: 999");
    }

    @Test
    @DisplayName("IllegalStateException(상태 충돌)은 409로 반환한다")
    void illegalState_mapsTo409() {
        ResponseEntity<ErrorResponse> response = handler.handleIllegalState(
                new IllegalStateException("완료(정산) 상태의 현장은 삭제할 수 없습니다."));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getMessage()).contains("삭제할 수 없습니다");
    }

    @Test
    @DisplayName("예상 못한 예외는 500이면서 내부 메시지는 노출하지 않고 안전한 문구만 반환한다")
    void unexpectedException_mapsTo500WithSafeMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpected(
                new RuntimeException("Connection refused: SQLite lock file corrupted at /internal/path"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getMessage())
                .doesNotContain("SQLite")
                .doesNotContain("/internal/path");
    }
}
