package com.prodev.interior.repository;
import com.prodev.interior.domain.EstimateExtraCost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EstimateExtraCostRepository extends JpaRepository<EstimateExtraCost, Long> {
    void deleteByEstimateEstimateId(Long estimateId);

    // N+1 방지: 여러 견적의 추가경비와 공통코드 정보를 한 번의 쿼리로 함께 로딩
    @Query("SELECT ec FROM EstimateExtraCost ec JOIN FETCH ec.commonCode WHERE ec.estimate.estimateId IN :estimateIds")
    List<EstimateExtraCost> findByEstimateEstimateIdInWithCommonCode(@Param("estimateIds") List<Long> estimateIds);
}
