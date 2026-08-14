package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectStatusUpdateRequest {
    @NotBlank(message = "상태 값은 필수입니다.")
    private String status;
}
