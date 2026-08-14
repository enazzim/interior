package com.prodev.interior.controller;

import com.prodev.interior.dto.CommonCodeDTO;
import com.prodev.interior.dto.CommonCodeResponse;
import com.prodev.interior.service.CommonCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/common-codes")
@RequiredArgsConstructor
public class CommonCodeController {

    private final CommonCodeService commonCodeService;

    @GetMapping
    public ResponseEntity<List<CommonCodeResponse>> getAllCommonCodes() {
        List<CommonCodeResponse> codes = commonCodeService.getAllCommonCodes().stream()
                .map(CommonCodeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(codes);
    }

    @GetMapping("/group/{group}")
    public ResponseEntity<List<CommonCodeResponse>> getCommonCodesByGroup(@PathVariable String group) {
        List<CommonCodeResponse> codes = commonCodeService.getCommonCodesByGroup(group).stream()
                .map(CommonCodeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(codes);
    }

    @PostMapping
    public ResponseEntity<CommonCodeResponse> createCommonCode(@Valid @RequestBody CommonCodeDTO dto) {
        return ResponseEntity.ok(CommonCodeResponse.from(commonCodeService.createCommonCode(dto)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommonCodeResponse> updateCommonCode(@PathVariable Long id, @Valid @RequestBody CommonCodeDTO dto) {
        return ResponseEntity.ok(CommonCodeResponse.from(commonCodeService.updateCommonCode(id, dto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCommonCode(@PathVariable Long id) {
        commonCodeService.deleteCommonCode(id);
        return ResponseEntity.noContent().build();
    }
}
