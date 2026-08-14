package com.prodev.interior.repository;
import com.prodev.interior.domain.EstimateItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EstimateItemRepository extends JpaRepository<EstimateItem, Long> {
    void deleteByEstimateProjectProjectId(Long projectId);
    void deleteByEstimateEstimateId(Long estimateId);

    // N+1 방지: 여러 견적의 항목과 자재 정보를 한 번의 쿼리로 함께 로딩
    @Query("SELECT ei FROM EstimateItem ei JOIN FETCH ei.material WHERE ei.estimate.estimateId IN :estimateIds")
    List<EstimateItem> findByEstimateEstimateIdInWithMaterial(@Param("estimateIds") List<Long> estimateIds);
}
