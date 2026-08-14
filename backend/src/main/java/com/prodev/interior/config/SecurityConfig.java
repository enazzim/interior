package com.prodev.interior.config;

import com.prodev.interior.security.JwtAuthenticationFilter;
import com.prodev.interior.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configure(http))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 로그인, 서버 세션 상태 조회, 정적 이미지 리소스는 인증 없이 허용
                .requestMatchers(HttpMethod.POST, "/api/users/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/users/session-check").permitAll()
                .requestMatchers(HttpMethod.GET, "/images/**").permitAll()
                // 사용자 계정 관리, 마스터 데이터(자재/거래처/공정/공통코드) 변경은 ADMIN 전용
                .requestMatchers(HttpMethod.POST, "/api/users/**", "/api/materials/**", "/api/vendors/**", "/api/processes/**", "/api/common-codes/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/users/**", "/api/materials/**", "/api/vendors/**", "/api/processes/**", "/api/common-codes/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/users/**", "/api/materials/**", "/api/vendors/**", "/api/processes/**", "/api/common-codes/**").hasRole("ADMIN")
                // 그 외 API는 로그인한 사용자면 누구나 호출 가능
                .anyRequest().authenticated()
            )
            .addFilterBefore(new JwtAuthenticationFilter(jwtTokenProvider), UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }
}
