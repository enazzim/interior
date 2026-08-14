package com.prodev.interior.dto;

import com.prodev.interior.domain.Vendor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VendorResponse {
    private Long vendorId;
    private String vendorName;
    private String vendorType;
    private String businessType;
    private String businessNumber;
    private String address;
    private String contactPerson;
    private String accountInfo;

    public static VendorResponse from(Vendor vendor) {
        return VendorResponse.builder()
                .vendorId(vendor.getVendorId())
                .vendorName(vendor.getVendorName())
                .vendorType(vendor.getVendorType())
                .businessType(vendor.getBusinessType())
                .businessNumber(vendor.getBusinessNumber())
                .address(vendor.getAddress())
                .contactPerson(vendor.getContactPerson())
                .accountInfo(vendor.getAccountInfo())
                .build();
    }
}
