package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CompanyDTO {
    private Long companyId;

    @NotBlank(message = "회사명은 필수입니다.")
    private String companyName;

    private String businessNumber;
    private String address;

    @NotBlank(message = "구독 플랜은 필수입니다.")
    private String subscriptionPlan;

    private String tel;
    private String fax;
    private String businessType;
    private String businessItem;
    private String ceoName;
}
