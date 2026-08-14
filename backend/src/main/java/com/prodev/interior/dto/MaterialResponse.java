package com.prodev.interior.dto;

import com.prodev.interior.domain.Material;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MaterialResponse {
    private Long materialId;
    private String materialName;
    private String standardUnit;
    private String distributionUnit;
    private Double conversionRate;
    private Integer purchasePrice;
    private Integer laborPrice;
    private ProcessResponse process;
    private String specification;
    private String itemType;
    private Boolean vatApplicable;

    public static MaterialResponse from(Material material) {
        return MaterialResponse.builder()
                .materialId(material.getMaterialId())
                .materialName(material.getMaterialName())
                .standardUnit(material.getStandardUnit())
                .distributionUnit(material.getDistributionUnit())
                .conversionRate(material.getConversionRate())
                .purchasePrice(material.getPurchasePrice())
                .laborPrice(material.getLaborPrice())
                .process(ProcessResponse.from(material.getProcess()))
                .specification(material.getSpecification())
                .itemType(material.getItemType() != null ? material.getItemType().name() : null)
                .vatApplicable(material.getVatApplicable())
                .build();
    }
}
