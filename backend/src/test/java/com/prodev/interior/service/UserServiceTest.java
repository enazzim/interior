package com.prodev.interior.service;

import com.prodev.interior.domain.Company;
import com.prodev.interior.domain.User;
import com.prodev.interior.dto.UserDTO;
import com.prodev.interior.repository.CompanyRepository;
import com.prodev.interior.repository.ProjectStateHistoryRepository;
import com.prodev.interior.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private ProjectStateHistoryRepository projectStateHistoryRepository;

    // 실제 BCryptPasswordEncoder를 사용해 진짜 해시/검증 동작을 그대로 검증한다 (모킹하지 않음)
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, companyRepository, projectStateHistoryRepository, passwordEncoder);
    }

    private User userWithEncodedPassword(String rawPassword) {
        return User.builder()
                .userId(1L)
                .username("관리자")
                .loginId("admin")
                .password(passwordEncoder.encode(rawPassword))
                .role("ADMIN")
                .build();
    }

    @Test
    @DisplayName("올바른 비밀번호로 로그인하면 성공한다")
    void login_correctPassword_succeeds() {
        when(userRepository.findByLoginId("admin")).thenReturn(Optional.of(userWithEncodedPassword("1234")));

        User result = userService.login("admin", "1234");

        assertThat(result.getLoginId()).isEqualTo("admin");
    }

    @Test
    @DisplayName("틀린 비밀번호는 거부된다")
    void login_wrongPassword_fails() {
        when(userRepository.findByLoginId("admin")).thenReturn(Optional.of(userWithEncodedPassword("1234")));

        assertThatThrownBy(() -> userService.login("admin", "wrong"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("DB에 평문으로 저장된 비밀번호는 더 이상 통과되지 않는다 (과거 평문 폴백 제거됨)")
    void login_plaintextStoredPassword_isRejected() {
        User userWithPlaintextPassword = User.builder()
                .userId(1L).username("관리자").loginId("admin").password("1234").role("ADMIN").build();
        when(userRepository.findByLoginId("admin")).thenReturn(Optional.of(userWithPlaintextPassword));

        assertThatThrownBy(() -> userService.login("admin", "1234"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("비밀번호 없이 사용자를 생성하면 거부된다")
    void createUser_blankPassword_throws() {
        UserDTO dto = new UserDTO();
        dto.setUsername("신규직원");
        dto.setLoginId("newstaff");
        dto.setPassword("   ");
        dto.setRole("STAFF");

        assertThatThrownBy(() -> userService.createUser(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("수정 시 비밀번호를 비워두면 기존 비밀번호 해시가 그대로 유지된다")
    void updateUser_blankPassword_keepsExistingHash() {
        User existing = userWithEncodedPassword("originalPw");
        String originalHash = existing.getPassword();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        UserDTO dto = new UserDTO();
        dto.setUsername("이름변경");
        dto.setPassword(""); // 변경하지 않음
        dto.setRole("ADMIN");

        User updated = userService.updateUser(1L, dto);

        assertThat(updated.getPassword()).isEqualTo(originalHash);
        assertThat(passwordEncoder.matches("originalPw", updated.getPassword())).isTrue();
    }

    @Test
    @DisplayName("수정 시 새 비밀번호를 입력하면 새로 해시되어 교체된다")
    void updateUser_newPassword_isReEncoded() {
        User existing = userWithEncodedPassword("originalPw");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        UserDTO dto = new UserDTO();
        dto.setUsername("이름변경");
        dto.setPassword("newPw123");
        dto.setRole("ADMIN");

        User updated = userService.updateUser(1L, dto);

        assertThat(passwordEncoder.matches("newPw123", updated.getPassword())).isTrue();
        assertThat(passwordEncoder.matches("originalPw", updated.getPassword())).isFalse();
    }
}
