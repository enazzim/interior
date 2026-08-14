package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectUpdateRequest {
    @NotBlank(message = "현장명은 필수입니다.")
    private String projectName;

    private String address;
    private Long clientVendorId;
}
