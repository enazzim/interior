package com.prodev.interior.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "estimate_extra_costs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class EstimateExtraCost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long extraCostId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estimate_id", nullable = false)
    private Estimate estimate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "common_code_id", nullable = false)
    private CommonCode commonCode;

    @Column(nullable = false)
    private Integer amount;
}
