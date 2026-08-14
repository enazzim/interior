package com.prodev.interior.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @Valid 어노테이션이 실제로 잘못된 입력(음수 금액, 빈 문자열 등)을 거부하는지 검증한다.
 * (전에는 이런 값이 검증 없이 그대로 서비스 계층까지 들어갔다.)
 */
class ValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    @DisplayName("자재 매입 단가가 음수면 검증에 실패한다")
    void materialCreateRequest_negativePrice_isInvalid() {
        MaterialCreateRequest request = new MaterialCreateRequest();
        request.setMaterialName("타일");
        request.setStandardUnit("EA");
        request.setDistributionUnit("EA");
        request.setConversionRate(1.0);
        request.setPurchasePrice(-5000);
        request.setLaborPrice(0);
        request.setProcessId(1L);

        Set<ConstraintViolation<MaterialCreateRequest>> violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("purchasePrice"));
    }

    @Test
    @DisplayName("자재명이 비어 있으면 검증에 실패한다")
    void materialCreateRequest_blankName_isInvalid() {
        MaterialCreateRequest request = new MaterialCreateRequest();
        request.setMaterialName("");
        request.setStandardUnit("EA");
        request.setDistributionUnit("EA");
        request.setConversionRate(1.0);
        request.setPurchasePrice(1000);
        request.setLaborPrice(0);
        request.setProcessId(1L);

        Set<ConstraintViolation<MaterialCreateRequest>> violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("materialName"));
    }

    @Test
    @DisplayName("유효한 자재 등록 요청은 검증을 통과한다")
    void materialCreateRequest_valid_hasNoViolations() {
        MaterialCreateRequest request = new MaterialCreateRequest();
        request.setMaterialName("타일");
        request.setStandardUnit("EA");
        request.setDistributionUnit("EA");
        request.setConversionRate(1.0);
        request.setPurchasePrice(1000);
        request.setLaborPrice(0);
        request.setProcessId(1L);

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    @DisplayName("견적 항목이 비어 있으면 검증에 실패한다")
    void estimateCreateRequest_emptyItems_isInvalid() {
        EstimateCreateRequest request = new EstimateCreateRequest();
        request.setProjectId(1L);
        request.setAuthorUserId(1L);
        request.setItems(java.util.List.of());

        Set<ConstraintViolation<EstimateCreateRequest>> violations = validator.validate(request);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("items"));
    }

    @Test
    @DisplayName("지출 금액이 0 이하이면 검증에 실패한다")
    void expenseDTO_zeroAmount_isInvalid() {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setProjectId(1L);
        dto.setVendorId(1L);
        dto.setAmount(0);
        dto.setExpenseDate(java.time.LocalDate.now());

        Set<ConstraintViolation<ExpenseDTO>> violations = validator.validate(dto);

        assertThat(violations)
                .anyMatch(v -> v.getPropertyPath().toString().equals("amount"));
    }
}
