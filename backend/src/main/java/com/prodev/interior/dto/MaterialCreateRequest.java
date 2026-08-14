package com.prodev.interior.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class MaterialCreateRequest {
    @NotBlank(message = "자재명은 필수입니다.")
    private String materialName;

    @NotBlank(message = "기본 단위는 필수입니다.")
    private String standardUnit;

    @NotBlank(message = "유통 단위는 필수입니다.")
    private String distributionUnit;

    @NotNull(message = "환산 비율은 필수입니다.")
    @Positive(message = "환산 비율은 0보다 커야 합니다.")
    private Double conversionRate;

    @NotNull(message = "매입 단가는 필수입니다.")
    @PositiveOrZero(message = "매입 단가는 0 이상이어야 합니다.")
    private Integer purchasePrice;

    @NotNull(message = "노무 단가는 필수입니다.")
    @PositiveOrZero(message = "노무 단가는 0 이상이어야 합니다.")
    private Integer laborPrice;

    @NotNull(message = "공정 ID는 필수입니다.")
    private Long processId;

    private String specification;
    private com.prodev.interior.domain.ItemType itemType;

    // 이 항목의 VAT 과세 여부. 비워두면 자재=과세/노무=비과세로 기본 적용된다.
    private Boolean vatApplicable;
}
