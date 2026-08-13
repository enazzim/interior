package com.prodev.interior.repository;

import com.prodev.interior.domain.Income;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {
    List<Income> findByProjectProjectIdOrderByIncomeDateDesc(Long projectId);
    void deleteByProjectProjectId(Long projectId);

    // N+1 방지: 여러 현장의 수입 내역을 한 번의 쿼리로 조회
    List<Income> findByProjectProjectIdIn(List<Long> projectIds);
}
