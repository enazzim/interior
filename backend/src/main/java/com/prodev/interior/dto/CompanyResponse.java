package com.prodev.interior.dto;

import com.prodev.interior.domain.Company;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CompanyResponse {
    private Long companyId;
    private String companyName;
    private String businessNumber;
    private String address;
    private String subscriptionPlan;
    private String businessType;
    private String businessItem;
    private String tel;
    private String fax;
    private String ceoName;

    public static CompanyResponse from(Company company) {
        return CompanyResponse.builder()
                .companyId(company.getCompanyId())
                .companyName(company.getCompanyName())
                .businessNumber(company.getBusinessNumber())
                .address(company.getAddress())
                .subscriptionPlan(company.getSubscriptionPlan())
                .businessType(company.getBusinessType())
                .businessItem(company.getBusinessItem())
                .tel(company.getTel())
                .fax(company.getFax())
                .ceoName(company.getCeoName())
                .build();
    }
}
