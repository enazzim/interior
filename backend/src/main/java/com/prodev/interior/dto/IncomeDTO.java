package com.prodev.interior.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import java.time.LocalDate;

@Data
public class IncomeDTO {
    private Long incomeId;

    @NotNull(message = "현장 ID는 필수입니다.")
    private Long projectId;

    @NotNull(message = "금액은 필수입니다.")
    @Positive(message = "금액은 0보다 커야 합니다.")
    private Integer amount;

    @PositiveOrZero(message = "할인 금액은 0 이상이어야 합니다.")
    private Integer discount;

    @NotNull(message = "수입일은 필수입니다.")
    private LocalDate incomeDate;

    private String type; // 계약금, 중도금, 잔금 등
}
