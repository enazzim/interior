package com.prodev.interior.service;

import com.prodev.interior.domain.*;
import com.prodev.interior.dto.EstimateCreateRequest;
import com.prodev.interior.dto.EstimateResponse;
import com.prodev.interior.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * 견적 금액/VAT 계산 로직 회귀 테스트.
 * 자재비 245,000원(35,000원 x 7 Box) + 노무비 500,000원(250,000원 x 2일), 마진 20%, VAT 포함 시
 * totalAmount=894,000 / vatAmount=24,500(자재비에만 10%) / grandTotal=918,500 이 되는 것이
 * 실제 운영 환경에서 curl로 검증된 값이며, 이 테스트는 그 값을 고정한다.
 */
@ExtendWith(MockitoExtension.class)
class EstimateServiceTest {

    @Mock private EstimateRepository estimateRepository;
    @Mock private EstimateItemRepository estimateItemRepository;
    @Mock private EstimateExtraCostRepository estimateExtraCostRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private MaterialRepository materialRepository;
    @Mock private UserRepository userRepository;
    @Mock private VendorRepository vendorRepository;
    @Mock private CommonCodeRepository commonCodeRepository;

    @InjectMocks
    private EstimateService estimateService;

    private Project project;
    private User author;
    private Material tileMaterial;
    private Material laborMaterial;

    @BeforeEach
    void setUp() {
        project = Project.builder()
                .projectId(1L)
                .projectName("테스트 현장")
                .status("견적중")
                .build();

        author = User.builder()
                .userId(1L)
                .username("관리자")
                .loginId("admin")
                .password("encoded")
                .role("ADMIN")
                .build();

        tileMaterial = Material.builder()
                .materialId(1L)
                .materialName("포세린 타일")
                .standardUnit("㎡")
                .distributionUnit("Box")
                .conversionRate(1.44)
                .purchasePrice(35000)
                .laborPrice(0)
                .itemType(ItemType.MATERIAL)
                .vatApplicable(true) // 자재비: VAT 과세 대상
                .build();

        laborMaterial = Material.builder()
                .materialId(3L)
                .materialName("타일공 시공 인건비")
                .standardUnit("일")
                .distributionUnit("일")
                .conversionRate(1.0)
                .purchasePrice(0)
                .laborPrice(250000)
                .itemType(ItemType.LABOR)
                .vatApplicable(false) // 노무비: VAT 비과세
                .build();

        // 일부 테스트(예: 조기 예외 발생)는 save()까지 도달하지 않으므로 lenient로 완화한다
        lenient().when(estimateRepository.save(any(Estimate.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(estimateItemRepository.save(any(EstimateItem.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(estimateExtraCostRepository.save(any(EstimateExtraCost.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private EstimateCreateRequest.EstimateItemRequest item(Long materialId, double inputArea) {
        EstimateCreateRequest.EstimateItemRequest item = new EstimateCreateRequest.EstimateItemRequest();
        item.setMaterialId(materialId);
        item.setInputArea(inputArea);
        return item;
    }

    private EstimateCreateRequest.ExtraCostItemRequest extraCost(Long commonCodeId, int amount) {
        EstimateCreateRequest.ExtraCostItemRequest ec = new EstimateCreateRequest.ExtraCostItemRequest();
        ec.setCommonCodeId(commonCodeId);
        ec.setAmount(amount);
        return ec;
    }

    @Test
    @DisplayName("VAT 미포함: 총액만 계산되고 vatAmount는 0이다")
    void createEstimate_withoutVat() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(materialRepository.findById(1L)).thenReturn(Optional.of(tileMaterial));

        EstimateCreateRequest request = new EstimateCreateRequest();
        request.setProjectId(1L);
        request.setAuthorUserId(1L);
        request.setMarginRate(20.0);
        request.setVatIncluded(false);
        request.setItems(List.of(item(1L, 10.0)));

        EstimateResponse response = estimateService.createEstimate(request);

        // 7 Box(ceil(10/1.44)) * 35,000 = 245,000 -> 마진 20% 적용 -> 294,000
        assertThat(response.getTotalAmount()).isEqualTo(294000);
        assertThat(response.getVatIncluded()).isFalse();
        assertThat(response.getVatAmount()).isEqualTo(0);
        assertThat(response.getGrandTotal()).isEqualTo(294000);
    }

    @Test
    @DisplayName("VAT 포함: 노무비는 제외하고 자재비에만 10%가 적용된다")
    void createEstimate_withVat_excludesLaborAndMargin() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(materialRepository.findById(1L)).thenReturn(Optional.of(tileMaterial));
        when(materialRepository.findById(3L)).thenReturn(Optional.of(laborMaterial));

        EstimateCreateRequest request = new EstimateCreateRequest();
        request.setProjectId(1L);
        request.setAuthorUserId(1L);
        request.setMarginRate(20.0);
        request.setVatIncluded(true);
        request.setItems(List.of(item(1L, 10.0), item(3L, 2.0)));

        EstimateResponse response = estimateService.createEstimate(request);

        // 자재비 245,000 + 노무비 500,000 = 745,000 -> 마진 20% -> 894,000
        assertThat(response.getTotalAmount()).isEqualTo(894000);
        // VAT는 자재비(245,000)의 10%만 = 24,500 (노무비/마진 제외)
        assertThat(response.getVatIncluded()).isTrue();
        assertThat(response.getVatAmount()).isEqualTo(24500);
        assertThat(response.getGrandTotal()).isEqualTo(918500);
    }

    @Test
    @DisplayName("추가경비: 비과세 항목은 마진 적용 후 총액에는 더해지지만 VAT 대상에서는 제외된다")
    void createEstimate_withExtraCosts_nonVatCategory() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(materialRepository.findById(1L)).thenReturn(Optional.of(tileMaterial));

        CommonCode demolition = CommonCode.builder()
                .codeId(1L).codeGroup("EST_EXTRA_COST_TYPE").codeKey("DEMOLITION").codeValue("철거비")
                .sortOrder(1).vatApplicable(false)
                .build();
        when(commonCodeRepository.findById(1L)).thenReturn(Optional.of(demolition));

        EstimateCreateRequest request = new EstimateCreateRequest();
        request.setProjectId(1L);
        request.setAuthorUserId(1L);
        request.setMarginRate(20.0);
        request.setVatIncluded(true);
        request.setItems(List.of(item(1L, 10.0)));
        request.setExtraCosts(List.of(extraCost(1L, 100000)));

        EstimateResponse response = estimateService.createEstimate(request);

        // 자재비 245,000 + 철거비 100,000 = 345,000 -> 마진 20% -> 414,000
        assertThat(response.getTotalAmount()).isEqualTo(414000);
        // VAT는 자재비(245,000)에만 적용, 철거비는 vatApplicable=false라 제외 -> 24,500
        assertThat(response.getVatAmount()).isEqualTo(24500);
        assertThat(response.getExtraCosts()).hasSize(1);
        assertThat(response.getExtraCosts().get(0).getCategoryName()).isEqualTo("철거비");
        assertThat(response.getExtraCosts().get(0).getAmount()).isEqualTo(100000);
    }

    @Test
    @DisplayName("추가경비: VAT 과세 항목으로 등록되면 그 금액도 VAT 대상에 포함된다")
    void createEstimate_withExtraCosts_vatCategory() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(materialRepository.findById(1L)).thenReturn(Optional.of(tileMaterial));

        CommonCode facility = CommonCode.builder()
                .codeId(4L).codeGroup("EST_EXTRA_COST_TYPE").codeKey("FACILITY").codeValue("설비비")
                .sortOrder(4).vatApplicable(true)
                .build();
        when(commonCodeRepository.findById(4L)).thenReturn(Optional.of(facility));

        EstimateCreateRequest request = new EstimateCreateRequest();
        request.setProjectId(1L);
        request.setAuthorUserId(1L);
        request.setMarginRate(0.0);
        request.setVatIncluded(true);
        request.setItems(List.of(item(1L, 10.0)));
        request.setExtraCosts(List.of(extraCost(4L, 50000)));

        EstimateResponse response = estimateService.createEstimate(request);

        // 마진 0% -> 총액 = 자재비 245,000 + 설비비 50,000 = 295,000
        assertThat(response.getTotalAmount()).isEqualTo(295000);
        // VAT 과세 대상 = 자재비 245,000 + 설비비 50,000 = 295,000 -> 10% = 29,500
        assertThat(response.getVatAmount()).isEqualTo(29500);
    }

    @Test
    @DisplayName("작성자 ID가 존재하지 않으면 명확한 오류로 실패한다 (평문 admin123 계정을 자동 생성하지 않는다)")
    void createEstimate_missingAuthor_throws() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        EstimateCreateRequest request = new EstimateCreateRequest();
        request.setProjectId(1L);
        request.setAuthorUserId(999L);
        request.setItems(List.of(item(1L, 10.0)));

        assertThatThrownBy(() -> estimateService.createEstimate(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("작성자");
    }
}
