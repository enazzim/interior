package com.prodev.interior.dto;

import com.prodev.interior.domain.CommonCode;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CommonCodeResponse {
    private Long codeId;
    private String codeGroup;
    private String codeKey;
    private String codeValue;
    private Integer sortOrder;
    private Boolean vatApplicable;

    public static CommonCodeResponse from(CommonCode commonCode) {
        return CommonCodeResponse.builder()
                .codeId(commonCode.getCodeId())
                .codeGroup(commonCode.getCodeGroup())
                .codeKey(commonCode.getCodeKey())
                .codeValue(commonCode.getCodeValue())
                .sortOrder(commonCode.getSortOrder())
                .vatApplicable(commonCode.getVatApplicable())
                .build();
    }
}
