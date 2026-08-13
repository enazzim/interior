package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {
    private Long userId;

    @NotBlank(message = "이름은 필수입니다.")
    private String username;

    @NotBlank(message = "로그인 아이디는 필수입니다.")
    private String loginId;

    // 수정 시에는 비밀번호를 변경하지 않을 경우 비워서 보낼 수 있으므로 필수로 강제하지 않는다
    private String password;

    @NotBlank(message = "권한은 필수입니다.")
    private String role; // ADMIN, STAFF
}
