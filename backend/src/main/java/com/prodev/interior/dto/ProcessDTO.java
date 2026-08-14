package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProcessDTO {
    private Long processId;

    @NotBlank(message = "공정명은 필수입니다.")
    private String processName;

    private Integer sortOrder;
}
