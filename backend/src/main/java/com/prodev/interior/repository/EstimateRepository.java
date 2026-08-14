package com.prodev.interior.repository;
import com.prodev.interior.domain.Estimate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EstimateRepository extends JpaRepository<Estimate, Long> {
    List<Estimate> findByProjectProjectIdOrderByCreatedAtDesc(Long projectId);
    void deleteByProjectProjectId(Long projectId);

    // N+1 방지: 여러 현장의 견적을 한 번의 쿼리로 조회 (프로젝트별 최신순은 그룹핑 후에도 유지됨)
    List<Estimate> findByProjectProjectIdInOrderByCreatedAtDesc(List<Long> projectIds);

    // N+1 방지: project/company/clientVendor를 한 번의 쿼리로 함께 로딩
    @Query("SELECT e FROM Estimate e " +
           "LEFT JOIN FETCH e.project p " +
           "LEFT JOIN FETCH p.company " +
           "LEFT JOIN FETCH e.clientVendor " +
           "WHERE p.projectId = :projectId " +
           "ORDER BY e.createdAt DESC")
    List<Estimate> findByProjectIdWithDetails(@Param("projectId") Long projectId);
}
