package com.prodev.interior.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.util.List;

@Data
public class EstimateCreateRequest {
    @NotNull(message = "현장 ID는 필수입니다.")
    private Long projectId;

    private Long clientVendorId;

    @NotNull(message = "작성자 정보는 필수입니다.")
    private Long authorUserId;

    @DecimalMin(value = "0.0", message = "마진율은 0 이상이어야 합니다.")
    private Double marginRate; // 사용자가 동적으로 설정한 마진율

    private Boolean vatIncluded; // 부가세(VAT) 10% 포함 여부

    @NotEmpty(message = "견적 항목은 최소 1개 이상 필요합니다.")
    @Valid
    private List<EstimateItemRequest> items;

    @Data
    public static class EstimateItemRequest {
        @NotNull(message = "자재 ID는 필수입니다.")
        private Long materialId;

        @NotNull(message = "면적/수량은 필수입니다.")
        @Positive(message = "면적/수량은 0보다 커야 합니다.")
        private Double inputArea; // 현장 실측 면적 (㎡)
    }
}
