package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommonCodeDTO {
    @NotBlank(message = "코드 그룹은 필수입니다.")
    private String codeGroup;

    @NotBlank(message = "코드 키는 필수입니다.")
    private String codeKey;

    @NotBlank(message = "표시 명칭은 필수입니다.")
    private String codeValue;

    private Integer sortOrder;

    private Boolean vatApplicable;
}
