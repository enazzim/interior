package com.prodev.interior.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ExpenseDTO {
    private Long expenseId;

    @NotNull(message = "현장 ID는 필수입니다.")
    private Long projectId;

    private Long processId;
    private String processName;

    @NotNull(message = "거래처 ID는 필수입니다.")
    private Long vendorId;

    private String vendorName;

    @NotNull(message = "금액은 필수입니다.")
    @Positive(message = "금액은 0보다 커야 합니다.")
    private Integer amount;

    @NotNull(message = "지출일은 필수입니다.")
    private LocalDate expenseDate;
}
