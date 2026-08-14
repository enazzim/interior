package com.prodev.interior.controller;

import com.prodev.interior.domain.User;
import com.prodev.interior.dto.UserDTO;
import com.prodev.interior.dto.UserResponse;
import com.prodev.interior.security.JwtTokenProvider;
import com.prodev.interior.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.prodev.interior.dto.LoginRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    // 서버가 재부팅/재빌드될 때마다 새로 생성되는 서버 고유 구동 토큰
    private static final String SERVER_BOOT_ID = UUID.randomUUID().toString();

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(UserResponse.from(userService.getUserById(id)));
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserDTO dto) {
        return ResponseEntity.ok(UserResponse.from(userService.createUser(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO dto) {
        return ResponseEntity.ok(UserResponse.from(userService.updateUser(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/session-check")
    public ResponseEntity<?> checkSession() {
        Map<String, Object> res = new HashMap<>();
        res.put("bootId", SERVER_BOOT_ID);
        res.put("serverTime", System.currentTimeMillis());
        res.put("sessionTimeoutMs", JwtTokenProvider.EXPIRATION_MS);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            User user = userService.login(loginRequest.getLoginId(), loginRequest.getPassword());
            String token = jwtTokenProvider.generateToken(user.getUserId(), user.getLoginId(), user.getRole());

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", UserResponse.from(user));
            response.put("bootId", SERVER_BOOT_ID);
            response.put("loginTimestamp", System.currentTimeMillis());
            response.put("expiresIn", JwtTokenProvider.EXPIRATION_MS);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}
