package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VendorDTO {
    private Long vendorId;

    @NotBlank(message = "거래처 구분은 필수입니다.")
    private String vendorType;

    @NotBlank(message = "사업자 구분은 필수입니다.")
    private String businessType;

    @NotBlank(message = "거래처명은 필수입니다.")
    private String vendorName;

    private String businessNumber;
    private String address;
    private String contactPerson;
    private String accountInfo;
}
