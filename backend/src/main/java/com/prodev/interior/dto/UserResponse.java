package com.prodev.interior.dto;

import com.prodev.interior.domain.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {
    private Long userId;
    private String username;
    private String loginId;
    private String role;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .loginId(user.getLoginId())
                .role(user.getRole())
                .build();
    }
}
