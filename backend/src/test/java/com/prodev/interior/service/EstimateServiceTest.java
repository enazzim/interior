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
    @Mock private ProjectRepository projectRepository;
    @Mock private MaterialRepository materialRepository;
    @Mock private UserRepository userRepository;
    @Mock private VendorRepository vendorRepository;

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
                .build();

        // 일부 테스트(예: 조기 예외 발생)는 save()까지 도달하지 않으므로 lenient로 완화한다
        lenient().when(estimateRepository.save(any(Estimate.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(estimateItemRepository.save(any(EstimateItem.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private EstimateCreateRequest.EstimateItemRequest item(Long materialId, double inputArea) {
        EstimateCreateRequest.EstimateItemRequest item = new EstimateCreateRequest.EstimateItemRequest();
        item.setMaterialId(materialId);
        item.setInputArea(inputArea);
        return item;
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
