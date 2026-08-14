package com.prodev.interior.service;

import com.prodev.interior.domain.*;
import com.prodev.interior.dto.EstimateCreateRequest;
import com.prodev.interior.dto.EstimateResponse;
import com.prodev.interior.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EstimateService {

    private final EstimateRepository estimateRepository;
    private final EstimateItemRepository estimateItemRepository;
    private final EstimateExtraCostRepository estimateExtraCostRepository;
    private final ProjectRepository projectRepository;
    private final MaterialRepository materialRepository;
    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final CommonCodeRepository commonCodeRepository;

    private static final double DEFAULT_MARGIN_RATE = 0.20; // 20% 마진율

    @Transactional
    public EstimateResponse createEstimate(EstimateCreateRequest request) {
        // 1. 엔티티 조회
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid project ID"));
        User user = userRepository.findById(request.getAuthorUserId())
                .orElseThrow(() -> new IllegalArgumentException("작성자 정보를 찾을 수 없습니다. 먼저 사용자를 등록해주세요."));
        Vendor clientVendor = request.getClientVendorId() != null ? 
                vendorRepository.findById(request.getClientVendorId()).orElse(null) : null;

        // 2. 마진율 확인 및 설정
        double marginRate = request.getMarginRate() != null ? request.getMarginRate() / 100.0 : DEFAULT_MARGIN_RATE;

        // 3. 견적 마스터 생성
        Estimate estimate = Estimate.builder()
                .project(project)
                .authorUser(user)
                .clientVendor(clientVendor)
                .version(1)
                .isFinal(false)
                .marginRate(marginRate)
                .totalAmount(0) // 아래에서 누적 후 업데이트
                .build();
        estimate = estimateRepository.save(estimate);

        int preMarginSubtotal = 0; // 자재비+노무비+추가경비 세전 합계 (마진 적용 대상)
        int vatBase = 0; // VAT 과세 대상 금액: 항목별 vatApplicable=true 인 것만 누적 (마진 제외)
        List<EstimateItem> savedItems = new ArrayList<>();
        List<EstimateExtraCost> savedExtraCosts = new ArrayList<>();

        // 4. 견적 항목(Item) 자동 계산 및 저장
        for (EstimateCreateRequest.EstimateItemRequest itemReq : request.getItems()) {
            Material material = materialRepository.findById(itemReq.getMaterialId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid material ID"));

            // [핵심 로직 1] 단위 환산 (올림 처리)
            double calculatedQty = Math.ceil(itemReq.getInputArea() / material.getConversionRate());

            // [핵심 로직 2 & 3] 사내 원가 및 고객 청구 단가 계산 (자재비 vs 인건비 분리)
            int materialCost = 0;
            int laborCost = 0;
            int customerUnitPrice = 0;

            if (material.getItemType() == com.prodev.interior.domain.ItemType.LABOR) {
                laborCost = material.getLaborPrice();
                customerUnitPrice = laborCost;
            } else {
                materialCost = (int) (calculatedQty * material.getPurchasePrice());
                customerUnitPrice = material.getPurchasePrice();
            }

            // 엔티티 생성
            EstimateItem estimateItem = EstimateItem.builder()
                    .estimate(estimate)
                    .material(material)
                    .inputArea(itemReq.getInputArea())
                    .calculatedQty(calculatedQty)
                    .materialCost(materialCost)
                    .laborCost(laborCost)
                    .customerUnitPrice(customerUnitPrice)
                    .build();
            estimateItemRepository.save(estimateItem);
            savedItems.add(estimateItem);

            int itemAmount = (int) (customerUnitPrice * calculatedQty);
            preMarginSubtotal += itemAmount;
            if (Boolean.TRUE.equals(material.getVatApplicable())) {
                vatBase += itemAmount;
            }
        }

        // 5. 추가경비(철거비/운반비 등) 자동 계산 및 저장
        if (request.getExtraCosts() != null) {
            for (EstimateCreateRequest.ExtraCostItemRequest ecReq : request.getExtraCosts()) {
                CommonCode commonCode = commonCodeRepository.findById(ecReq.getCommonCodeId())
                        .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 추가경비 항목입니다: " + ecReq.getCommonCodeId()));
                int amount = ecReq.getAmount() != null ? ecReq.getAmount() : 0;

                EstimateExtraCost extraCost = EstimateExtraCost.builder()
                        .estimate(estimate)
                        .commonCode(commonCode)
                        .amount(amount)
                        .build();
                estimateExtraCostRepository.save(extraCost);
                savedExtraCosts.add(extraCost);

                preMarginSubtotal += amount;
                if (Boolean.TRUE.equals(commonCode.getVatApplicable())) {
                    vatBase += amount;
                }
            }
        }

        // 마진율을 전체 합계(자재비+노무비+추가경비)에 일괄 적용
        int totalAmount = (int) (preMarginSubtotal * (1 + marginRate));

        // 부가세(VAT) 10% 계산: vatApplicable=true 인 항목(자재/추가경비)에만 적용, 마진은 항상 제외 (요청 시에만)
        boolean vatIncluded = Boolean.TRUE.equals(request.getVatIncluded());
        int vatAmount = vatIncluded ? Math.round(vatBase * 0.10f) : 0;

        // 총 금액 업데이트 및 DB 반영
        estimate.updateTotalAmount(totalAmount);
        estimate.updateVat(vatIncluded, vatAmount);
        estimateRepository.save(estimate);

        return convertToResponse(estimate, savedItems, savedExtraCosts);
    }

    @Transactional(readOnly = true)
    public List<EstimateResponse> getEstimatesByProject(Long projectId) {
        List<Estimate> estimates = estimateRepository.findByProjectIdWithDetails(projectId);
        if (estimates.isEmpty()) {
            return List.of();
        }

        List<Long> estimateIds = estimates.stream().map(Estimate::getEstimateId).collect(Collectors.toList());
        List<EstimateItem> allItems = estimateItemRepository.findByEstimateEstimateIdInWithMaterial(estimateIds);
        Map<Long, List<EstimateItem>> itemsByEstimateId = allItems.stream()
                .collect(Collectors.groupingBy(item -> item.getEstimate().getEstimateId()));

        List<EstimateExtraCost> allExtraCosts = estimateExtraCostRepository.findByEstimateEstimateIdInWithCommonCode(estimateIds);
        Map<Long, List<EstimateExtraCost>> extraCostsByEstimateId = allExtraCosts.stream()
                .collect(Collectors.groupingBy(ec -> ec.getEstimate().getEstimateId()));

        return estimates.stream()
                .map(estimate -> convertToResponse(
                        estimate,
                        itemsByEstimateId.getOrDefault(estimate.getEstimateId(), List.of()),
                        extraCostsByEstimateId.getOrDefault(estimate.getEstimateId(), List.of())))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EstimateResponse getEstimateById(Long estimateId) {
        Estimate estimate = estimateRepository.findById(estimateId)
                .orElseThrow(() -> new IllegalArgumentException("견적서를 찾을 수 없습니다: " + estimateId));
        List<EstimateItem> items = estimateItemRepository.findByEstimateEstimateIdInWithMaterial(List.of(estimateId));
        List<EstimateExtraCost> extraCosts = estimateExtraCostRepository.findByEstimateEstimateIdInWithCommonCode(List.of(estimateId));
        return convertToResponse(estimate, items, extraCosts);
    }

    @Transactional
    public void deleteEstimate(Long estimateId) {
        Estimate estimate = estimateRepository.findById(estimateId)
                .orElseThrow(() -> new IllegalArgumentException("견적서를 찾을 수 없습니다: " + estimateId));
        estimateExtraCostRepository.deleteByEstimateEstimateId(estimateId);
        estimateItemRepository.deleteByEstimateEstimateId(estimateId);
        estimateRepository.delete(estimate);
    }

    private EstimateResponse convertToResponse(Estimate estimate, List<EstimateItem> items, List<EstimateExtraCost> extraCosts) {
        List<EstimateResponse.EstimateItemResponse> itemResponses = items.stream()
                .map(item -> EstimateResponse.EstimateItemResponse.builder()
                        .itemId(item.getItemId())
                        .materialId(item.getMaterial().getMaterialId())
                        .materialName(item.getMaterial().getMaterialName())
                        .inputArea(item.getInputArea())
                        .calculatedQty(item.getCalculatedQty())
                        .distributionUnit(item.getMaterial().getDistributionUnit())
                        .materialCost(item.getMaterialCost())
                        .laborCost(item.getLaborCost())
                        .customerUnitPrice(item.getCustomerUnitPrice())
                        .specification(item.getMaterial().getSpecification())
                        .itemType(item.getMaterial().getItemType() != null ? item.getMaterial().getItemType().name() : "MATERIAL")
                        .vatApplicable(item.getMaterial().getVatApplicable())
                        .build())
                .collect(Collectors.toList());

        List<EstimateResponse.ExtraCostResponse> extraCostResponses = extraCosts.stream()
                .map(ec -> EstimateResponse.ExtraCostResponse.builder()
                        .extraCostId(ec.getExtraCostId())
                        .commonCodeId(ec.getCommonCode().getCodeId())
                        .categoryName(ec.getCommonCode().getCodeValue())
                        .amount(ec.getAmount())
                        .vatApplicable(ec.getCommonCode().getVatApplicable())
                        .build())
                .collect(Collectors.toList());

        com.prodev.interior.domain.Company comp = estimate.getProject().getCompany();
        boolean vatIncluded = Boolean.TRUE.equals(estimate.getVatIncluded());
        int vatAmount = estimate.getVatAmount() != null ? estimate.getVatAmount() : 0;

        return EstimateResponse.builder()
                .estimateId(estimate.getEstimateId())
                .projectId(estimate.getProject().getProjectId())
                .projectName(estimate.getProject().getProjectName())
                .clientVendorId(estimate.getClientVendor() != null ? estimate.getClientVendor().getVendorId() : null)
                .clientVendorName(estimate.getClientVendor() != null ? estimate.getClientVendor().getVendorName() : null)
                .version(estimate.getVersion())
                .isFinal(estimate.getIsFinal())
                .totalAmount(estimate.getTotalAmount())
                .marginRate(estimate.getMarginRate() != null ? estimate.getMarginRate() * 100.0 : 20.0)
                .vatIncluded(vatIncluded)
                .vatAmount(vatAmount)
                .grandTotal(estimate.getTotalAmount() + vatAmount)
                .createdAt(estimate.getCreatedAt())
                .companyName(comp != null ? comp.getCompanyName() : null)
                .companyBusinessNumber(comp != null ? comp.getBusinessNumber() : null)
                .companyAddress(comp != null ? comp.getAddress() : null)
                .companyTel(comp != null ? comp.getTel() : null)
                .companyFax(comp != null ? comp.getFax() : null)
                .companyBusinessType(comp != null ? comp.getBusinessType() : null)
                .companyBusinessItem(comp != null ? comp.getBusinessItem() : null)
                .companyCeoName(comp != null ? comp.getCeoName() : null)
                .items(itemResponses)
                .extraCosts(extraCostResponses)
                .build();
    }
}
