package com.prodev.interior.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "common_codes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class CommonCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codeId;

    @Column(nullable = false)
    private String codeGroup; // 예: EST_EXTRA_COST_TYPE

    @Column(nullable = false)
    private String codeKey; // 예: DEMOLITION

    @Column(nullable = false)
    private String codeValue; // 예: 철거비 (화면 표시명)

    private Integer sortOrder;

    // 이 코드로 등록되는 견적 항목이 VAT 과세 대상인지 여부
    private Boolean vatApplicable;

    @PrePersist
    public void prePersist() {
        if (this.sortOrder == null) {
            this.sortOrder = 0;
        }
        if (this.vatApplicable == null) {
            this.vatApplicable = false;
        }
    }

    public void updateCode(String codeGroup, String codeKey, String codeValue, Integer sortOrder, Boolean vatApplicable) {
        this.codeGroup = codeGroup;
        this.codeKey = codeKey;
        this.codeValue = codeValue;
        this.sortOrder = sortOrder != null ? sortOrder : 0;
        this.vatApplicable = vatApplicable != null ? vatApplicable : false;
    }
}
