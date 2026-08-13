package com.prodev.interior.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

    public static final long EXPIRATION_MS = 8 * 60 * 60 * 1000L; // 8시간

    // 서버 프로세스 내에서만 유효한 서명 키. 별도로 시크릿을 관리/유출할 필요가 없고,
    // 서버 재기동 시 발급된 토큰이 모두 자동 무효화된다 (기존 SERVER_BOOT_ID 정책과 동일한 취지).
    private final SecretKey signingKey = Jwts.SIG.HS256.key().build();

    public String generateToken(Long userId, String loginId, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + EXPIRATION_MS);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("loginId", loginId)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
