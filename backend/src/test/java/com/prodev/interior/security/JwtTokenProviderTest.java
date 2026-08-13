package com.prodev.interior.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private final JwtTokenProvider provider = new JwtTokenProvider();

    @Test
    @DisplayName("발급한 토큰을 파싱하면 담았던 userId/loginId/role이 그대로 나온다")
    void generateAndParseToken() {
        String token = provider.generateToken(42L, "admin", "ADMIN");

        Claims claims = provider.parseClaims(token);

        assertThat(claims.getSubject()).isEqualTo("42");
        assertThat(claims.get("loginId", String.class)).isEqualTo("admin");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("위조되거나 형식이 다른 토큰은 파싱 시 예외가 발생한다")
    void parseInvalidToken_throws() {
        assertThatThrownBy(() -> provider.parseClaims("not-a-real-jwt"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("서로 다른 JwtTokenProvider 인스턴스(=재기동 후)는 서명 키가 달라 이전 토큰을 검증할 수 없다")
    void tokenFromPreviousServerInstance_isRejectedAfterRestart() {
        String tokenFromOldInstance = provider.generateToken(1L, "admin", "ADMIN");
        JwtTokenProvider newInstanceAfterRestart = new JwtTokenProvider();

        assertThatThrownBy(() -> newInstanceAfterRestart.parseClaims(tokenFromOldInstance))
                .isInstanceOf(JwtException.class);
    }
}
